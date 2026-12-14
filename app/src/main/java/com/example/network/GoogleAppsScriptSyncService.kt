package com.example.network

import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.HalaqahLevel
import com.example.data.repository.BaitulQuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppsScriptSyncResult(
    val importedSantri: Int,
    val importedGuru: Int,
    val message: String
)

class GoogleAppsScriptSyncService(private val repository: BaitulQuranRepository) {

    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    suspend fun syncFromWebAppUrl(webAppUrl: String): Result<AppsScriptSyncResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = webAppUrl.trim()
                require(trimmed.startsWith("https://")) {
                    "URL Google Apps Script harus diawali https://"
                }

                val request = Request.Builder()
                    .url(trimmed)
                    .get()
                    .build()

                val rawJson = client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Gagal mengambil data (${response.code}): ${body.take(140)}")
                    }
                    body.trim()
                }

                var santriCount = 0
                var guruCount = 0

                if (rawJson.startsWith("[")) {
                    val array = JSONArray(rawJson)
                    val counts = importArray(array)
                    santriCount += counts.first
                    guruCount += counts.second
                } else if (rawJson.startsWith("{")) {
                    val obj = JSONObject(rawJson)
                    if (obj.has("santri")) {
                        val counts = importArray(obj.getJSONArray("santri"), defaultRole = "SANTRI")
                        santriCount += counts.first
                        guruCount += counts.second
                    }
                    if (obj.has("guru")) {
                        val counts = importArray(obj.getJSONArray("guru"), defaultRole = "GURU")
                        santriCount += counts.first
                        guruCount += counts.second
                    }
                    if (obj.has("data")) {
                        val counts = importArray(obj.getJSONArray("data"))
                        santriCount += counts.first
                        guruCount += counts.second
                    }
                } else {
                    throw IllegalStateException("Format respon bukan JSON valid dari Google Apps Script.")
                }

                AppsScriptSyncResult(
                    importedSantri = santriCount,
                    importedGuru = guruCount,
                    message = "Sinkronisasi selesai: $santriCount Santri & $guruCount Guru diperbarui."
                )
            }
        }

    private suspend fun importArray(array: JSONArray, defaultRole: String = ""): Pair<Int, Int> {
        var santriCount = 0
        var guruCount = 0
        for (i in 0 until array.length()) {
            val row = array.optJSONObject(i) ?: continue
            val role = firstNonBlank(row, "role", "peran", "jenis", "kategori")
                .ifBlank { defaultRole }
                .uppercase()

            val nama = firstNonBlank(row, "nama", "nama_lengkap", "name", "Nama")
            if (nama.isBlank()) continue

            val tglLahir = firstNonBlank(row, "tanggal_lahir", "tanggalLahir", "tgl_lahir", "dob", "Tanggal Lahir")
                .ifBlank { "01-01-2012" }
            val halaqahRaw = firstNonBlank(row, "halaqah", "halaqah_level", "halaqahLevel", "tingkatan", "Halaqah")
            val halaqah = HalaqahLevel.fromString(halaqahRaw).name
            val alamat = firstNonBlank(row, "alamat", "address", "Alamat")
            val noWa = firstNonBlank(row, "no_wa", "noWa", "no_wa_wali", "noWaWali", "whatsapp", "hp", "No WA")

            val isGuru = role.contains("GURU") || role.contains("USTADZ") || row.has("nig")
            if (isGuru) {
                val nig = firstNonBlank(row, "nig", "NIG", "id_guru")
                    .ifBlank { "BQ-G-${100 + i}" }
                repository.upsertSyncedGuru(
                    GuruEntity(
                        nig = nig,
                        nama = nama,
                        tanggalLahir = tglLahir,
                        barcodeValue = firstNonBlank(row, "barcode", "barcodeValue").ifBlank { tglLahir },
                        noWa = noWa,
                        halaqahUtama = halaqah,
                        alamat = alamat
                    )
                )
                guruCount++
            } else {
                val nis = firstNonBlank(row, "nis", "NIS", "id_santri")
                    .ifBlank { "BQ-S-${100 + i}" }
                val namaWali = firstNonBlank(row, "nama_wali", "namaWali", "wali", "orang_tua", "Nama Wali")
                    .ifBlank { "Orang Tua/Wali" }
                repository.upsertSyncedSantri(
                    SantriEntity(
                        nis = nis,
                        nama = nama,
                        tanggalLahir = tglLahir,
                        barcodeValue = firstNonBlank(row, "barcode", "barcodeValue").ifBlank { tglLahir },
                        namaWali = namaWali,
                        noWaWali = noWa,
                        halaqahLevel = halaqah,
                        alamat = alamat
                    )
                )
                santriCount++
            }
        }
        return santriCount to guruCount
    }

    private fun firstNonBlank(obj: JSONObject, vararg keys: String): String {
        for (key in keys) {
            if (obj.has(key)) {
                val v = obj.optString(key, "").trim()
                if (v.isNotBlank() && v != "null") return v
            }
        }
        return ""
    }

    companion object {
        val APPS_SCRIPT_TEMPLATE = """
            function doGet() {
              var ss = SpreadsheetApp.getActiveSpreadsheet();
              var sheetSantri = ss.getSheetByName("Santri");
              var sheetGuru = ss.getSheetByName("Guru");
              return ContentService.createTextOutput(JSON.stringify({
                santri: sheetToObjects(sheetSantri),
                guru: sheetToObjects(sheetGuru)
              })).setMimeType(ContentService.MimeType.JSON);
            }
            function sheetToObjects(sheet) {
              if (!sheet) return [];
              var values = sheet.getDataRange().getValues();
              if (values.length < 2) return [];
              var headers = values[0];
              return values.slice(1).map(function(row) {
                var obj = {};
                headers.forEach(function(h, idx) { obj[String(h).trim()] = row[idx]; });
                return obj;
              });
            }
        """.trimIndent()
    }
}
