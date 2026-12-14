package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.AdabLevel
import com.example.data.model.AttendanceStatus
import com.example.data.model.HafalanIndicator
import com.example.data.model.HalaqahCategory
import com.example.data.model.HalaqahLevel
import com.example.data.model.KaligrafiLevel
import com.example.data.model.ReportPeriod
import com.example.data.model.SantriMonthlySummary
import com.example.data.model.SantriReportSummary
import com.example.data.model.TilawahLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BaitulQuranRepository(private val database: AppDatabase) {

    private val institutionDao = database.institutionDao()
    private val guruDao = database.guruDao()
    private val santriDao = database.santriDao()
    private val attendanceDao = database.attendanceDao()

    fun observeProfile(): Flow<InstitutionProfileEntity?> = institutionDao.observeProfile()
    fun observeAllGuru(): Flow<List<GuruEntity>> = guruDao.observeAllGuru()
    fun observeAllSantri(): Flow<List<SantriEntity>> = santriDao.observeAllSantri()
    fun observeSantriByHalaqah(level: HalaqahLevel): Flow<List<SantriEntity>> =
        santriDao.observeSantriByHalaqah(level.name)

    fun observeDailyEvaluations(dateIso: String, level: HalaqahLevel): Flow<List<AttendanceEvaluationEntity>> =
        attendanceDao.observeDailyByHalaqah(dateIso, level.name)

    fun observeAllAttendanceForDate(dateIso: String): Flow<List<AttendanceEvaluationEntity>> =
        attendanceDao.observeAllForDate(dateIso)

    fun observeMonthlyHalaqahRecap(monthKey: String, level: HalaqahLevel): Flow<List<SantriMonthlySummary>> {
        return combine(
            santriDao.observeSantriByHalaqah(level.name),
            attendanceDao.observeMonthlyRecapByHalaqah(monthKey, level.name)
        ) { santriList, evaluations ->
            santriList.map { santri ->
                val list = evaluations.filter { it.santriId == santri.id }
                val hadir = list.count { it.attendanceStatus == AttendanceStatus.HADIR.name }
                val sakit = list.count { it.attendanceStatus == AttendanceStatus.SAKIT.name }
                val izin = list.count { it.attendanceStatus == AttendanceStatus.IZIN.name }
                val alpa = list.count { it.attendanceStatus == AttendanceStatus.ALPA.name }

                val latest = list.firstOrNull()
                val capaianText = when (level.category) {
                    HalaqahCategory.HAFALAN -> {
                        if (latest != null && latest.setorSurat.isNotBlank()) {
                            "${latest.setorSurat} (${latest.setorAyat.ifBlank { "-" }}) • ${
                                HafalanIndicator.fromString(latest.hafalanIndicator)?.label ?: "-"
                            }"
                        } else "Belum ada setoran"
                    }
                    HalaqahCategory.TILAWAH -> {
                        TilawahLevel.fromString(latest?.tilawahCapaian ?: "")?.label ?: "Belum dinilai"
                    }
                    HalaqahCategory.KALIGRAFI_ARAB -> {
                        KaligrafiLevel.fromString(latest?.kaligrafiCapaian ?: "")?.label ?: "Belum dinilai"
                    }
                }

                val adabAvg = averageLabel(
                    list.mapNotNull { AdabLevel.fromString(it.adabAkhlak)?.score }
                ) { avg ->
                    when {
                        avg >= 2.5 -> "Baik"
                        avg >= 1.6 -> "Kurang Baik"
                        else -> "Tidak Baik"
                    }
                }

                SantriMonthlySummary(
                    santri = santri,
                    hadir = hadir,
                    sakit = sakit,
                    izin = izin,
                    alpa = alpa,
                    totalPertemuan = list.size,
                    capaianTerakhir = capaianText,
                    rataRataAdab = adabAvg
                )
            }
        }
    }

    fun observeSantriReport(
        santri: SantriEntity,
        anchorMonthKey: String,
        period: ReportPeriod
    ): Flow<SantriReportSummary> {
        val monthKeys = buildMonthKeysForPeriod(anchorMonthKey, period)
        return combine(
            attendanceDao.observeSantriRecordsForMonths(santri.id, monthKeys),
            guruDao.observeAllGuru()
        ) { records, gurus ->
            buildReportSummary(santri, period, monthKeys, records, gurus)
        }
    }

    suspend fun getSantriReportOnce(
        santri: SantriEntity,
        anchorMonthKey: String,
        period: ReportPeriod
    ): SantriReportSummary {
        val monthKeys = buildMonthKeysForPeriod(anchorMonthKey, period)
        val records = attendanceDao.getSantriRecordsForMonthsOnce(santri.id, monthKeys)
        val gurus = guruDao.getAllGuruOnce()
        return buildReportSummary(santri, period, monthKeys, records, gurus)
    }

    private fun buildReportSummary(
        santri: SantriEntity,
        period: ReportPeriod,
        monthKeys: List<String>,
        records: List<AttendanceEvaluationEntity>,
        gurus: List<GuruEntity>
    ): SantriReportSummary {
        val hadir = records.count { it.attendanceStatus == AttendanceStatus.HADIR.name }
        val sakit = records.count { it.attendanceStatus == AttendanceStatus.SAKIT.name }
        val izin = records.count { it.attendanceStatus == AttendanceStatus.IZIN.name }
        val alpa = records.count { it.attendanceStatus == AttendanceStatus.ALPA.name }
        val total = records.size
        val pct = if (total > 0) ((hadir * 100f) / total).toInt() else 0

        val setoranList = records
            .filter { it.setorSurat.isNotBlank() }
            .map { "${it.dateIso}: ${it.setorSurat} Ayat ${it.setorAyat.ifBlank { "-" }}" }
            .distinct()

        val kelancaranAvg = averageLabel(
            records.mapNotNull { HafalanIndicator.fromString(it.hafalanIndicator)?.score }
        ) { avg ->
            when {
                avg >= 2.5 -> "Lancar Sekali"
                avg >= 1.6 -> "Lancar"
                else -> "Tidak Lancar"
            }
        }

        val tilawahAvg = averageLabel(
            records.mapNotNull { TilawahLevel.fromString(it.tilawahCapaian)?.score }
        ) { avg ->
            when {
                avg >= 3.5 -> "Pandai"
                avg >= 2.5 -> "Bisa"
                avg >= 1.6 -> "Kurang Bisa"
                else -> "Tidak Bisa"
            }
        }

        val kaligrafiAvg = averageLabel(
            records.mapNotNull { KaligrafiLevel.fromString(it.kaligrafiCapaian)?.score }
        ) { avg ->
            when {
                avg >= 2.5 -> "Sangat Bisa"
                avg >= 1.6 -> "Bisa"
                else -> "Kurang"
            }
        }

        val adabAvg = averageLabel(
            records.mapNotNull { AdabLevel.fromString(it.adabAkhlak)?.score }
        ) { avg ->
            when {
                avg >= 2.5 -> "Baik"
                avg >= 1.6 -> "Kurang Baik"
                else -> "Tidak Baik"
            }
        }

        val matchedGuru = records.firstOrNull { it.guruNamaSnapshot.isNotBlank() }?.guruNamaSnapshot
            ?: gurus.firstOrNull { it.halaqahUtama == santri.halaqahLevel }?.nama
            ?: gurus.firstOrNull()?.nama
            ?: "Guru Halaqah"

        val periodTitle = if (period == ReportPeriod.BULANAN) {
            "Bulanan (${formatMonthLabel(monthKeys.first())})"
        } else {
            "Semester (${formatMonthLabel(monthKeys.last())} - ${formatMonthLabel(monthKeys.first())})"
        }

        return SantriReportSummary(
            santri = santri,
            periodLabel = periodTitle,
            monthKeys = monthKeys,
            hadir = hadir,
            sakit = sakit,
            izin = izin,
            alpa = alpa,
            totalHari = total,
            persentaseKehadiran = pct,
            daftarSetoranHafalan = setoranList,
            rataRataKelancaran = kelancaranAvg,
            rataRataTilawah = tilawahAvg,
            rataRataKaligrafi = kaligrafiAvg,
            rataRataAdab = adabAvg,
            namaGuruHalaqah = matchedGuru,
            records = records
        )
    }

    private fun averageLabel(scores: List<Int>, mapper: (Double) -> String): String {
        if (scores.isEmpty()) return "-"
        return mapper(scores.average())
    }

    suspend fun saveProfile(profile: InstitutionProfileEntity) {
        institutionDao.upsertProfile(profile.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateAppsScriptUrl(url: String) {
        if (institutionDao.getProfileOnce() == null) {
            institutionDao.upsertProfile(InstitutionProfileEntity(appsScriptUrl = url))
        } else {
            institutionDao.updateAppsScriptUrl(url)
        }
    }

    suspend fun updateFormLinks(santriUrl: String, guruUrl: String) {
        if (institutionDao.getProfileOnce() == null) {
            institutionDao.upsertProfile(
                InstitutionProfileEntity(formSantriUrl = santriUrl, formGuruUrl = guruUrl)
            )
        } else {
            institutionDao.updateFormLinks(santriUrl, guruUrl)
        }
    }

    suspend fun updateBackupTimestamp(timestamp: String) {
        institutionDao.updateBackupTimestamp(timestamp)
    }

    suspend fun saveGuru(guru: GuruEntity): Long {
        val normalizedBarcode = guru.barcodeValue.ifBlank { guru.tanggalLahir.trim() }
        val clean = guru.copy(barcodeValue = normalizedBarcode)
        return if (clean.id == 0L) {
            guruDao.insertGuru(clean)
        } else {
            guruDao.updateGuru(clean)
            clean.id
        }
    }

    suspend fun deleteGuru(guru: GuruEntity) = guruDao.deleteGuru(guru)

    suspend fun saveSantri(santri: SantriEntity): Long {
        val normalizedBarcode = santri.barcodeValue.ifBlank { santri.tanggalLahir.trim() }
        val clean = santri.copy(barcodeValue = normalizedBarcode)
        return if (clean.id == 0L) {
            santriDao.insertSantri(clean)
        } else {
            santriDao.updateSantri(clean)
            clean.id
        }
    }

    suspend fun deleteSantri(santri: SantriEntity) = santriDao.deleteSantri(santri)

    suspend fun findGuruByBarcode(scannedCode: String): GuruEntity? =
        guruDao.findGuruByBarcodeOrBirthDate(scannedCode.trim())

    suspend fun upsertAttendanceEvaluation(evaluation: AttendanceEvaluationEntity): Long =
        attendanceDao.upsertEvaluation(evaluation.copy(updatedAt = System.currentTimeMillis()))

    suspend fun upsertSyncedGuru(guru: GuruEntity) {
        val existing = guruDao.findByNig(guru.nig)
        if (existing != null) {
            guruDao.updateGuru(
                existing.copy(
                    nama = guru.nama,
                    tanggalLahir = guru.tanggalLahir,
                    barcodeValue = guru.barcodeValue.ifBlank { guru.tanggalLahir },
                    noWa = guru.noWa,
                    halaqahUtama = guru.halaqahUtama,
                    alamat = guru.alamat
                )
            )
        } else {
            guruDao.insertGuru(guru)
        }
    }

    suspend fun upsertSyncedSantri(santri: SantriEntity) {
        val existing = santriDao.findByNis(santri.nis)
        if (existing != null) {
            santriDao.updateSantri(
                existing.copy(
                    nama = santri.nama,
                    tanggalLahir = santri.tanggalLahir,
                    barcodeValue = santri.barcodeValue.ifBlank { santri.tanggalLahir },
                    namaWali = santri.namaWali,
                    noWaWali = santri.noWaWali,
                    halaqahLevel = santri.halaqahLevel,
                    alamat = santri.alamat
                )
            )
        } else {
            santriDao.insertSantri(santri)
        }
    }

    suspend fun getAllGuruOnce(): List<GuruEntity> = guruDao.getAllGuruOnce()
    suspend fun getAllSantriOnce(): List<SantriEntity> = santriDao.getAllSantriOnce()
    suspend fun getProfileOnce(): InstitutionProfileEntity =
        institutionDao.getProfileOnce() ?: InstitutionProfileEntity()

    suspend fun checkpointDatabase() = database.checkpointWal()

    suspend fun persistPickedImageToInternal(
        context: Context,
        sourceUri: Uri,
        prefix: String
    ): String = withContext(Dispatchers.IO) {
        val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
        val fileName = "${prefix}_${System.currentTimeMillis()}.jpg"
        val destFile = File(photosDir, fileName)
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    }

    companion object {
        fun buildMonthKeysForPeriod(anchorMonthKey: String, period: ReportPeriod): List<String> {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
            val cal = Calendar.getInstance()
            val parsed = runCatching { sdf.parse(anchorMonthKey) }.getOrNull()
            if (parsed != null) cal.time = parsed
            return (0 until period.monthsCount).map { offset ->
                val c = cal.clone() as Calendar
                c.add(Calendar.MONTH, -offset)
                sdf.format(c.time)
            }
        }

        fun formatMonthLabel(monthKey: String): String {
            return runCatching {
                val parser = SimpleDateFormat("yyyy-MM", Locale.US)
                val formatter = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
                val date = parser.parse(monthKey) ?: return monthKey
                formatter.format(date)
            }.getOrDefault(monthKey)
        }
    }
}
