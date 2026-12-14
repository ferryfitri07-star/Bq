package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.HalaqahLevel
import com.example.data.model.SantriMonthlySummary
import com.example.data.model.SantriReportSummary
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private fun currentTimestampText(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss", Locale("id", "ID"))
        return "Stempel Waktu Cetak: ${sdf.format(Date())} WIB"
    }

    private fun getExportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun drawKopSurat(
        context: Context,
        canvas: Canvas,
        profile: InstitutionProfileEntity,
        documentTitle: String,
        timestampText: String
    ): Float {
        val emeraldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00A859")
            style = Paint.Style.FILL
        }
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 15f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#333333")
            textSize = 9.5f
        }
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#007D42")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        // Top emerald accent bar
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 8f, emeraldPaint)

        // Official circular logo ic_logo_baitul_quran
        val logoRaw = BitmapFactory.decodeResource(context.resources, R.drawable.ic_logo_baitul_quran)
        if (logoRaw != null) {
            val logoRect = RectF(MARGIN, 22f, MARGIN + 58f, 80f)
            val save = canvas.save()
            val clipPath = Path().apply {
                addOval(logoRect, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(logoRaw, null, logoRect, null)
            canvas.restoreToCount(save)
        }

        val textLeft = MARGIN + 68f
        canvas.drawText(profile.namaLembaga.uppercase(Locale.getDefault()), textLeft, 38f, darkPaint)
        drawWrappedText(canvas, profile.alamat, textLeft, 52f, PAGE_WIDTH - MARGIN - textLeft, subPaint, 12f)
        canvas.drawText("Telp/WA: ${profile.noTelepon} | Email: ${profile.email}", textLeft, 76f, subPaint)

        // Divider line
        val linePaint = Paint().apply {
            color = Color.parseColor("#141414")
            strokeWidth = 1.6f
        }
        val thinEmerald = Paint().apply {
            color = Color.parseColor("#00A859")
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN, 88f, PAGE_WIDTH - MARGIN, 88f, linePaint)
        canvas.drawLine(MARGIN, 91f, PAGE_WIDTH - MARGIN, 91f, thinEmerald)

        // Document title + automatic timestamp stamp
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(documentTitle, MARGIN, 110f, titlePaint)
        canvas.drawText(timestampText, MARGIN, 124f, stampPaint)

        return 138f
    }

    fun generateSheetTerpaduPdf(
        context: Context,
        profile: InstitutionProfileEntity,
        guruList: List<GuruEntity>,
        santriList: List<SantriEntity>
    ): File {
        val doc = PdfDocument()
        val timestamp = currentTimestampText()
        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = drawKopSurat(context, canvas, profile, "SHEET TERPADU DATA GURU & SANTRI", timestamp)

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00A859")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerBg = Paint().apply { color = Color.parseColor("#00A859") }
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 8.5f
        }
        val rowAltBg = Paint().apply { color = Color.parseColor("#F4F6F5") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#DCE3DF")
            strokeWidth = 0.6f
        }

        fun nextPageIfNeeded(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN) {
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                y = drawKopSurat(context, canvas, profile, "SHEET TERPADU DATA GURU & SANTRI (Hal. $pageNumber)", timestamp)
            }
        }

        // Section 1: Data Guru
        canvas.drawText("A. DATA GURU / PENGajar (${guruList.size} Orang)", MARGIN, y, sectionPaint)
        y += 8f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 18f, headerBg)
        canvas.drawText("No", MARGIN + 4f, y + 12f, headerText)
        canvas.drawText("NIG", MARGIN + 26f, y + 12f, headerText)
        canvas.drawText("Nama Guru", MARGIN + 90f, y + 12f, headerText)
        canvas.drawText("Tgl Lahir", MARGIN + 235f, y + 12f, headerText)
        canvas.drawText("No. WA", MARGIN + 305f, y + 12f, headerText)
        canvas.drawText("Halaqah Utama", MARGIN + 395f, y + 12f, headerText)
        y += 18f

        guruList.forEachIndexed { idx, g ->
            nextPageIfNeeded(18f)
            if (idx % 2 == 1) canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 16f, rowAltBg)
            canvas.drawLine(MARGIN, y + 16f, PAGE_WIDTH - MARGIN, y + 16f, borderPaint)
            canvas.drawText("${idx + 1}", MARGIN + 4f, y + 11f, rowText)
            canvas.drawText(g.nig.take(12), MARGIN + 26f, y + 11f, rowText)
            canvas.drawText(g.nama.take(26), MARGIN + 90f, y + 11f, rowText)
            canvas.drawText(g.tanggalLahir, MARGIN + 235f, y + 11f, rowText)
            canvas.drawText(g.noWa.take(14), MARGIN + 305f, y + 11f, rowText)
            canvas.drawText(HalaqahLevel.fromString(g.halaqahUtama).shortName, MARGIN + 395f, y + 11f, rowText)
            y += 16f
        }

        y += 18f
        nextPageIfNeeded(44f)

        // Section 2: Data Santri
        canvas.drawText("B. DATA SANTRI (${santriList.size} Orang)", MARGIN, y, sectionPaint)
        y += 8f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 18f, headerBg)
        canvas.drawText("No", MARGIN + 4f, y + 12f, headerText)
        canvas.drawText("NIS", MARGIN + 26f, y + 12f, headerText)
        canvas.drawText("Nama Santri", MARGIN + 88f, y + 12f, headerText)
        canvas.drawText("Tgl Lahir", MARGIN + 215f, y + 12f, headerText)
        canvas.drawText("Halaqah", MARGIN + 282f, y + 12f, headerText)
        canvas.drawText("Wali & No. WA", MARGIN + 368f, y + 12f, headerText)
        y += 18f

        santriList.forEachIndexed { idx, s ->
            nextPageIfNeeded(18f)
            if (idx % 2 == 1) canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 16f, rowAltBg)
            canvas.drawLine(MARGIN, y + 16f, PAGE_WIDTH - MARGIN, y + 16f, borderPaint)
            canvas.drawText("${idx + 1}", MARGIN + 4f, y + 11f, rowText)
            canvas.drawText(s.nis.take(11), MARGIN + 26f, y + 11f, rowText)
            canvas.drawText(s.nama.take(22), MARGIN + 88f, y + 11f, rowText)
            canvas.drawText(s.tanggalLahir, MARGIN + 215f, y + 11f, rowText)
            canvas.drawText(HalaqahLevel.fromString(s.halaqahLevel).shortName, MARGIN + 282f, y + 11f, rowText)
            canvas.drawText("${s.namaWali.take(14)} (${s.noWaWali.take(12)})", MARGIN + 368f, y + 11f, rowText)
            y += 16f
        }

        doc.finishPage(page)
        val outFile = File(getExportsDir(context), "Sheet_Terpadu_Baitul_Quran_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun generateMonthlyHalaqahRecapPdf(
        context: Context,
        profile: InstitutionProfileEntity,
        halaqahLevel: HalaqahLevel,
        monthLabel: String,
        summaries: List<SantriMonthlySummary>
    ): File {
        val doc = PdfDocument()
        val timestamp = currentTimestampText()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawKopSurat(
            context,
            canvas,
            profile,
            "REKAP BULANAN ${halaqahLevel.displayName.uppercase(Locale.getDefault())} - $monthLabel",
            timestamp
        )

        val headerBg = Paint().apply { color = Color.parseColor("#00A859") }
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 8.5f
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#DCE3DF")
            strokeWidth = 0.6f
        }

        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 18f, headerBg)
        canvas.drawText("No", MARGIN + 4f, y + 12f, headerText)
        canvas.drawText("Nama Santri", MARGIN + 26f, y + 12f, headerText)
        canvas.drawText("H / S / I / A", MARGIN + 175f, y + 12f, headerText)
        canvas.drawText("Capaian Terakhir", MARGIN + 260f, y + 12f, headerText)
        canvas.drawText("Adab", MARGIN + 465f, y + 12f, headerText)
        y += 18f

        summaries.forEachIndexed { idx, item ->
            if (y + 20f > PAGE_HEIGHT - MARGIN) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = drawKopSurat(context, canvas, profile, "REKAP BULANAN ${halaqahLevel.displayName}", timestamp)
            }
            canvas.drawLine(MARGIN, y + 17f, PAGE_WIDTH - MARGIN, y + 17f, borderPaint)
            canvas.drawText("${idx + 1}", MARGIN + 4f, y + 12f, rowText)
            canvas.drawText(item.santri.nama.take(24), MARGIN + 26f, y + 12f, rowText)
            canvas.drawText("${item.hadir}/${item.sakit}/${item.izin}/${item.alpa}", MARGIN + 175f, y + 12f, rowText)
            canvas.drawText(item.capaianTerakhir.take(34), MARGIN + 260f, y + 12f, rowText)
            canvas.drawText(item.rataRataAdab, MARGIN + 465f, y + 12f, rowText)
            y += 17f
        }

        doc.finishPage(page)
        val outFile = File(getExportsDir(context), "Rekap_Bulanan_${halaqahLevel.name}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun generateIndividualRaporPdf(
        context: Context,
        profile: InstitutionProfileEntity,
        report: SantriReportSummary
    ): File {
        val doc = PdfDocument()
        val timestamp = currentTimestampText()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        val canvas = page.canvas

        var y = drawKopSurat(
            context,
            canvas,
            profile,
            "RAPOR CAPAIAN SANTRI - ${report.periodLabel.uppercase(Locale.getDefault())}",
            timestamp
        )

        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5563")
            textSize = 9.5f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boxBorder = Paint().apply {
            color = Color.parseColor("#DCE3DF")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val emeraldFill = Paint().apply {
            color = Color.parseColor("#D9F5E6")
            style = Paint.Style.FILL
        }

        // Photo & Identity Card
        val cardTop = y
        val cardBottom = y + 96f
        canvas.drawRoundRect(RectF(MARGIN, cardTop, PAGE_WIDTH - MARGIN, cardBottom), 8f, 8f, boxBorder)

        val photoRect = RectF(MARGIN + 10f, cardTop + 10f, MARGIN + 78f, cardTop + 86f)
        val santriPhoto = loadLocalPhoto(report.santri.fotoUri)
        if (santriPhoto != null) {
            canvas.drawBitmap(santriPhoto, null, photoRect, null)
        } else {
            canvas.drawRect(photoRect, emeraldFill)
            canvas.drawText("FOTO", photoRect.centerX() - 14f, photoRect.centerY() + 4f, boldPaint)
        }

        val infoX = MARGIN + 90f
        canvas.drawText("Nama Santri : ${report.santri.nama}", infoX, cardTop + 22f, boldPaint)
        canvas.drawText("NIS : ${report.santri.nis}   |   Tgl Lahir : ${report.santri.tanggalLahir}", infoX, cardTop + 38f, labelPaint)
        canvas.drawText("Halaqah : ${HalaqahLevel.fromString(report.santri.halaqahLevel).displayName}", infoX, cardTop + 54f, labelPaint)
        canvas.drawText("Wali : ${report.santri.namaWali} (${report.santri.noWaWali})", infoX, cardTop + 70f, labelPaint)

        // Barcode Tanggal Lahir inside identity box on right
        val barcodeBmp = BarcodeGenerator.generateBirthDateBarcodeBitmap(
            report.santri.barcodeValue.ifBlank { report.santri.tanggalLahir },
            widthPx = 220,
            heightPx = 70
        )
        canvas.drawBitmap(barcodeBmp, null, RectF(PAGE_WIDTH - MARGIN - 145f, cardTop + 20f, PAGE_WIDTH - MARGIN - 10f, cardTop + 82f), null)

        y = cardBottom + 18f

        // Attendance Summary Table
        canvas.drawText("1. REKAPITULASI KEHADIRAN", MARGIN, y, boldPaint)
        y += 8f
        val colWidth = (PAGE_WIDTH - 2 * MARGIN) / 5f
        val attHeaders = listOf("Hadir (H)", "Sakit (S)", "Izin (I)", "Alpa (A)", "Persentase")
        val attValues = listOf("${report.hadir}", "${report.sakit}", "${report.izin}", "${report.alpa}", "${report.persentaseKehadiran}%")

        val headerBg = Paint().apply { color = Color.parseColor("#00A859") }
        val headerWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 11f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 20f, headerBg)
        attHeaders.forEachIndexed { idx, h ->
            canvas.drawText(h, MARGIN + colWidth * idx + colWidth / 2f, y + 14f, headerWhite)
        }
        y += 20f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f, boxBorder)
        attValues.forEachIndexed { idx, v ->
            canvas.drawText(v, MARGIN + colWidth * idx + colWidth / 2f, y + 16f, cellCenter)
        }

        y += 42f
        canvas.drawText("2. EVALUASI CAPAIAN & AKHLAK", MARGIN, y, boldPaint)
        y += 14f
        val evalItems = listOf(
            "Rata-rata Kelancaran Hafalan" to report.rataRataKelancaran,
            "Rata-rata Capaian Tilawah" to report.rataRataTilawah,
            "Rata-rata Kaligrafi & B. Arab" to report.rataRataKaligrafi,
            "Rata-rata Adab & Akhlak" to report.rataRataAdab
        )
        evalItems.forEach { (k, v) ->
            canvas.drawText("• $k", MARGIN + 8f, y, labelPaint)
            canvas.drawText(": $v", MARGIN + 195f, y, valuePaint)
            y += 16f
        }

        y += 10f
        canvas.drawText("3. AKUMULASI SETORAN SURAT / AYAT HAFALAN", MARGIN, y, boldPaint)
        y += 14f
        if (report.daftarSetoranHafalan.isEmpty()) {
            canvas.drawText("- Belum ada setoran hafalan tercatat pada periode ini.", MARGIN + 8f, y, labelPaint)
            y += 16f
        } else {
            report.daftarSetoranHafalan.take(10).forEach { line ->
                canvas.drawText("• $line", MARGIN + 8f, y, labelPaint)
                y += 14f
            }
        }

        // Signature section (3 columns)
        val sigY = (PAGE_HEIGHT - 135f).coerceAtLeast(y + 24f)
        val sigWidth = (PAGE_WIDTH - 2 * MARGIN) / 3f
        val sigAlign = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }
        val sigBold = Paint(sigAlign).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val sigLabels = listOf("Guru Halaqah", "Pimpinan Rumah Tahfizh", "Orang Tua / Wali")
        val sigNames = listOf(report.namaGuruHalaqah, profile.pimpinan, report.santri.namaWali)

        sigLabels.forEachIndexed { idx, title ->
            val cx = MARGIN + sigWidth * idx + sigWidth / 2f
            canvas.drawText(title, cx, sigY, sigAlign)
            canvas.drawLine(cx - 65f, sigY + 56f, cx + 65f, sigY + 56f, Paint().apply {
                color = Color.parseColor("#141414")
                strokeWidth = 0.8f
            })
            canvas.drawText(sigNames[idx].take(26), cx, sigY + 69f, sigBold)
        }

        doc.finishPage(page)
        val safeName = report.santri.nama.replace(Regex("[^A-Za-z0-9]"), "_")
        val outFile = File(getExportsDir(context), "Rapor_${safeName}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    private fun loadLocalPhoto(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ) {
        val words = text.split(" ")
        var line = ""
        var y = startY
        words.forEach { word ->
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) > maxWidth) {
                canvas.drawText(line, x, y, paint)
                line = word
                y += lineHeight
            } else {
                line = test
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
        }
    }

    fun printPdfWithPrintManager(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
