package com.example.utils

import android.content.Context
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.HalaqahLevel
import com.example.data.model.SantriMonthlySummary
import com.example.data.model.SantriReportSummary
import com.opencsv.CSVWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object SpreadsheetExporter {

    private fun timestampNow(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy HH:mm:ss 'WIB'", Locale("id", "ID"))
        return sdf.format(Date())
    }

    private fun getExportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    fun exportSheetTerpaduCsv(
        context: Context,
        profile: InstitutionProfileEntity,
        guruList: List<GuruEntity>,
        santriList: List<SantriEntity>
    ): File {
        val file = File(getExportsDir(context), "Sheet_Terpadu_Baitul_Quran_${System.currentTimeMillis()}.csv")
        CSVWriter(OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8)).use { writer ->
            writer.writeNext(arrayOf(profile.namaLembaga))
            writer.writeNext(arrayOf(profile.alamat))
            writer.writeNext(arrayOf("Stempel Waktu Ekspor", timestampNow()))
            writer.writeNext(arrayOf())
            writer.writeNext(arrayOf("DATA GURU"))
            writer.writeNext(arrayOf("No", "NIG", "Nama Guru", "Tanggal Lahir", "Barcode", "No. WA", "Halaqah Utama", "Alamat"))
            guruList.forEachIndexed { index, g ->
                writer.writeNext(
                    arrayOf(
                        "${index + 1}",
                        g.nig,
                        g.nama,
                        g.tanggalLahir,
                        g.barcodeValue,
                        g.noWa,
                        HalaqahLevel.fromString(g.halaqahUtama).displayName,
                        g.alamat
                    )
                )
            }
            writer.writeNext(arrayOf())
            writer.writeNext(arrayOf("DATA SANTRI"))
            writer.writeNext(arrayOf("No", "NIS", "Nama Santri", "Tanggal Lahir", "Barcode", "Halaqah", "Nama Wali", "No. WA Wali", "Alamat"))
            santriList.forEachIndexed { index, s ->
                writer.writeNext(
                    arrayOf(
                        "${index + 1}",
                        s.nis,
                        s.nama,
                        s.tanggalLahir,
                        s.barcodeValue,
                        HalaqahLevel.fromString(s.halaqahLevel).displayName,
                        s.namaWali,
                        s.noWaWali,
                        s.alamat
                    )
                )
            }
        }
        return file
    }

    fun exportSheetTerpaduXlsx(
        context: Context,
        profile: InstitutionProfileEntity,
        guruList: List<GuruEntity>,
        santriList: List<SantriEntity>
    ): File {
        val file = File(getExportsDir(context), "Sheet_Terpadu_Baitul_Quran_${System.currentTimeMillis()}.xlsx")
        val guruRows = mutableListOf<List<String>>()
        guruRows += listOf(profile.namaLembaga)
        guruRows += listOf(profile.alamat)
        guruRows += listOf("Stempel Waktu Ekspor:", timestampNow())
        guruRows.add(emptyList())
        guruRows += listOf("No", "NIG", "Nama Guru", "Tanggal Lahir", "Barcode", "No. WA", "Halaqah Utama", "Alamat")
        guruList.forEachIndexed { idx, g ->
            guruRows += listOf(
                "${idx + 1}",
                g.nig,
                g.nama,
                g.tanggalLahir,
                g.barcodeValue,
                g.noWa,
                HalaqahLevel.fromString(g.halaqahUtama).displayName,
                g.alamat
            )
        }

        val santriRows = mutableListOf<List<String>>()
        santriRows += listOf(profile.namaLembaga)
        santriRows += listOf("Stempel Waktu Ekspor:", timestampNow())
        santriRows.add(emptyList())
        santriRows += listOf("No", "NIS", "Nama Santri", "Tanggal Lahir", "Barcode", "Halaqah", "Nama Wali", "No. WA Wali", "Alamat")
        santriList.forEachIndexed { idx, s ->
            santriRows += listOf(
                "${idx + 1}",
                s.nis,
                s.nama,
                s.tanggalLahir,
                s.barcodeValue,
                HalaqahLevel.fromString(s.halaqahLevel).displayName,
                s.namaWali,
                s.noWaWali,
                s.alamat
            )
        }

        writeXlsxWorkbook(
            file,
            listOf(
                "Data Guru" to guruRows,
                "Data Santri" to santriRows
            )
        )
        return file
    }

    fun exportMonthlyHalaqahXlsx(
        context: Context,
        profile: InstitutionProfileEntity,
        halaqahLevel: HalaqahLevel,
        monthLabel: String,
        summaries: List<SantriMonthlySummary>
    ): File {
        val file = File(getExportsDir(context), "Rekap_${halaqahLevel.name}_${System.currentTimeMillis()}.xlsx")
        val rows = mutableListOf<List<String>>()
        rows += listOf(profile.namaLembaga)
        rows += listOf("Rekap Bulanan ${halaqahLevel.displayName} - $monthLabel")
        rows += listOf("Stempel Waktu Ekspor:", timestampNow())
        rows.add(emptyList())
        rows += listOf("No", "NIS", "Nama Santri", "Hadir", "Sakit", "Izin", "Alpa", "Total Pertemuan", "Capaian Terakhir", "Rata-rata Adab")
        summaries.forEachIndexed { idx, s ->
            rows += listOf(
                "${idx + 1}",
                s.santri.nis,
                s.santri.nama,
                "${s.hadir}",
                "${s.sakit}",
                "${s.izin}",
                "${s.alpa}",
                "${s.totalPertemuan}",
                s.capaianTerakhir,
                s.rataRataAdab
            )
        }
        writeXlsxWorkbook(file, listOf("Rekap ${halaqahLevel.shortName}" to rows))
        return file
    }

    fun exportSantriReportCsv(
        context: Context,
        profile: InstitutionProfileEntity,
        report: SantriReportSummary
    ): File {
        val safeName = report.santri.nama.replace(Regex("[^A-Za-z0-9]"), "_")
        val file = File(getExportsDir(context), "Rapor_${safeName}_${System.currentTimeMillis()}.csv")
        CSVWriter(OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8)).use { writer ->
            writer.writeNext(arrayOf(profile.namaLembaga))
            writer.writeNext(arrayOf(profile.alamat))
            writer.writeNext(arrayOf("Stempel Waktu", timestampNow()))
            writer.writeNext(arrayOf("Periode Rapor", report.periodLabel))
            writer.writeNext(arrayOf("NIS", report.santri.nis, "Nama Santri", report.santri.nama))
            writer.writeNext(arrayOf("Halaqah", HalaqahLevel.fromString(report.santri.halaqahLevel).displayName, "Wali", report.santri.namaWali))
            writer.writeNext(arrayOf("Hadir", "${report.hadir}", "Sakit", "${report.sakit}", "Izin", "${report.izin}", "Alpa", "${report.alpa}"))
            writer.writeNext(arrayOf("Kelancaran", report.rataRataKelancaran, "Tilawah", report.rataRataTilawah, "Kaligrafi", report.rataRataKaligrafi, "Adab", report.rataRataAdab))
            writer.writeNext(arrayOf())
            writer.writeNext(arrayOf("Tanggal", "Status", "Surat", "Ayat", "Indikator", "Catatan", "Tilawah", "Kaligrafi", "Adab"))
            report.records.forEach { r ->
                writer.writeNext(
                    arrayOf(
                        r.dateIso,
                        r.attendanceStatus,
                        r.setorSurat,
                        r.setorAyat,
                        r.hafalanIndicator,
                        r.hafalanNote,
                        r.tilawahCapaian,
                        r.kaligrafiCapaian,
                        r.adabAkhlak
                    )
                )
            }
        }
        return file
    }

    fun exportSantriReportXlsx(
        context: Context,
        profile: InstitutionProfileEntity,
        report: SantriReportSummary
    ): File {
        val safeName = report.santri.nama.replace(Regex("[^A-Za-z0-9]"), "_")
        val file = File(getExportsDir(context), "Rapor_${safeName}_${System.currentTimeMillis()}.xlsx")
        val rows = mutableListOf<List<String>>()
        rows += listOf(profile.namaLembaga)
        rows += listOf(profile.alamat)
        rows += listOf("Stempel Waktu:", timestampNow())
        rows += listOf("Periode Rapor:", report.periodLabel)
        rows += listOf("Nama Santri:", report.santri.nama, "NIS:", report.santri.nis)
        rows += listOf("Halaqah:", HalaqahLevel.fromString(report.santri.halaqahLevel).displayName, "Wali:", report.santri.namaWali)
        rows += listOf("Hadir", "${report.hadir}", "Sakit", "${report.sakit}", "Izin", "${report.izin}", "Alpa", "${report.alpa}")
        rows += listOf("Rata-rata Kelancaran", report.rataRataKelancaran, "Tilawah", report.rataRataTilawah, "Kaligrafi", report.rataRataKaligrafi, "Adab", report.rataRataAdab)
        rows.add(emptyList())
        rows += listOf("Tanggal", "Status", "Surat", "Ayat", "Indikator Hafalan", "Catatan", "Tilawah", "Kaligrafi", "Adab/Akhlak")
        report.records.forEach { r ->
            rows += listOf(
                r.dateIso,
                r.attendanceStatus,
                r.setorSurat,
                r.setorAyat,
                r.hafalanIndicator,
                r.hafalanNote,
                r.tilawahCapaian,
                r.kaligrafiCapaian,
                r.adabAkhlak
            )
        }
        writeXlsxWorkbook(file, listOf("Rapor Santri" to rows))
        return file
    }

    private fun writeXlsxWorkbook(file: File, sheets: List<Pair<String, List<List<String>>>>) {
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            // [Content_Types].xml
            val sheetOverrides = sheets.indices.joinToString("\n") { i ->
                """<Override PartName="/xl/worksheets/sheet${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
            }
            putZipEntry(
                zip,
                "[Content_Types].xml",
                """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                  $sheetOverrides
                </Types>
                """.trimIndent()
            )

            // _rels/.rels
            putZipEntry(
                zip,
                "_rels/.rels",
                """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                </Relationships>
                """.trimIndent()
            )

            // xl/workbook.xml
            val sheetTags = sheets.mapIndexed { idx, (name, _) ->
                val safeTitle = escapeXml(name.take(31))
                """<sheet name="$safeTitle" sheetId="${idx + 1}" r:id="rId${idx + 1}"/>"""
            }.joinToString("\n")
            putZipEntry(
                zip,
                "xl/workbook.xml",
                """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets>
                    $sheetTags
                  </sheets>
                </workbook>
                """.trimIndent()
            )

            // xl/_rels/workbook.xml.rels
            val sheetRels = sheets.indices.joinToString("\n") { i ->
                """<Relationship Id="rId${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${i + 1}.xml"/>"""
            }
            putZipEntry(
                zip,
                "xl/_rels/workbook.xml.rels",
                """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  $sheetRels
                  <Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
                </Relationships>
                """.trimIndent()
            )

            // xl/styles.xml
            putZipEntry(
                zip,
                "xl/styles.xml",
                """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <fonts count="2">
                    <font><sz val="11"/><name val="Calibri"/></font>
                    <font><b/><sz val="11"/><name val="Calibri"/></font>
                  </fonts>
                  <fills count="2">
                    <fill><patternFill patternType="none"/></fill>
                    <fill><patternFill patternType="gray125"/></fill>
                  </fills>
                  <borders count="1"><border/></borders>
                  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
                  <cellXfs count="2">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
                  </cellXfs>
                </styleSheet>
                """.trimIndent()
            )

            // xl/worksheets/sheetN.xml
            sheets.forEachIndexed { idx, (_, rows) ->
                val rowsXml = buildString {
                    rows.forEachIndexed { rIdx, cols ->
                        append("<row r=\"${rIdx + 1}\">")
                        cols.forEachIndexed { cIdx, cellVal ->
                            val colRef = "${columnLetter(cIdx)}${rIdx + 1}"
                            val styleAttr = if (rIdx == 0) " s=\"1\"" else ""
                            append("<c r=\"$colRef\" t=\"inlineStr\"$styleAttr><is><t>${escapeXml(cellVal)}</t></is></c>")
                        }
                        append("</row>")
                    }
                }
                putZipEntry(
                    zip,
                    "xl/worksheets/sheet${idx + 1}.xml",
                    """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                      <sheetData>$rowsXml</sheetData>
                    </worksheet>
                    """.trimIndent()
                )
            }
        }
    }

    private fun putZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private fun columnLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = n / 26 - 1
        }
        return sb.toString()
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
