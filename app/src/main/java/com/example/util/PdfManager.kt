package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.data.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfManager {
    fun createSamplePdfFile(context: Context, book: Book): File {
        val fileName = "book_${book.id}.pdf"
        val file = File(context.filesDir, fileName)
        if (file.exists() && file.length() > 0) {
            return file
        }

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size in points (595x842)

        // Cover Page (Page 1)
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        drawCoverPage(canvas, book)
        pdfDocument.finishPage(page)

        // Introduction / Summary Page (Page 2)
        val pageInfo2 = PdfDocument.PageInfo.Builder(595, 842, 2).create()
        page = pdfDocument.startPage(pageInfo2)
        canvas = page.canvas
        drawIntroPage(canvas, book)
        pdfDocument.finishPage(page)

        // Chapter 1 / Content Page (Page 3)
        val pageInfo3 = PdfDocument.PageInfo.Builder(595, 842, 3).create()
        page = pdfDocument.startPage(pageInfo3)
        canvas = page.canvas
        drawContentPage(canvas, book, pageNum = 3)
        pdfDocument.finishPage(page)

        // Chapter 2 / Content Page (Page 4)
        val pageInfo4 = PdfDocument.PageInfo.Builder(595, 842, 4).create()
        page = pdfDocument.startPage(pageInfo4)
        canvas = page.canvas
        drawContentPage2(canvas, book, pageNum = 4)
        pdfDocument.finishPage(page)

        // Save to file
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return file
    }

    private fun drawCoverPage(canvas: Canvas, book: Book) {
        val bgPaint = Paint().apply {
            color = Color.parseColor("#0F1424")
        }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        // Gold border
        val borderPaint = Paint().apply {
            color = Color.parseColor("#D4AF37")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(30f, 30f, 565f, 812f, borderPaint)
        canvas.drawRect(36f, 36f, 559f, 806f, borderPaint)

        // Title
        val titlePaint = Paint().apply {
            color = Color.parseColor("#F5E6BE")
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("KHITER DIGITAL LIBRARY", 595f / 2, 140f, titlePaint)

        val goldDivider = Paint().apply {
            color = Color.parseColor("#D4AF37")
            strokeWidth = 2f
        }
        canvas.drawLine(150f, 160f, 445f, 160f, goldDivider)

        // Book Title
        val bookTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val lines = wrapText(book.title, 35)
        var y = 280f
        for (line in lines) {
            canvas.drawText(line, 595f / 2, y, bookTitlePaint)
            y += 34f
        }

        if (book.titleArabic.isNotBlank()) {
            val arTitlePaint = Paint().apply {
                color = Color.parseColor("#D4AF37")
                textSize = 22f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(book.titleArabic, 595f / 2, y + 20f, arTitlePaint)
            y += 50f
        }

        // Author
        val authorPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("By ${book.author}", 595f / 2, y + 40f, authorPaint)

        // Category & Format Pill
        val tagPaint = Paint().apply {
            color = Color.parseColor("#D4AF37")
            textSize = 14f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Format: PDF Edition • ${book.category}", 595f / 2, 700f, tagPaint)

        val pubPaint = Paint().apply {
            color = Color.parseColor("#9E9E9E")
            textSize = 12f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Published by ${book.publisher} • ${book.publishYear}", 595f / 2, 740f, pubPaint)
    }

    private fun drawIntroPage(canvas: Canvas, book: Book) {
        val bgPaint = Paint().apply { color = Color.parseColor("#FAF8F5") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply {
            color = Color.parseColor("#1B233D")
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("About This Work", 50f, 70f, headerPaint)

        val goldDivider = Paint().apply {
            color = Color.parseColor("#C69214")
            strokeWidth = 1.5f
        }
        canvas.drawLine(50f, 82f, 545f, 82f, goldDivider)

        val bodyPaint = Paint().apply {
            color = Color.parseColor("#2C2C2C")
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        var currentY = 115f
        val descLines = wrapText(book.description, 65)
        for (l in descLines) {
            canvas.drawText(l, 50f, currentY, bodyPaint)
            currentY += 20f
        }

        if (book.descriptionArabic.isNotBlank()) {
            currentY += 15f
            val arPaint = Paint().apply {
                color = Color.parseColor("#1A3038")
                textSize = 14f
                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            }
            val arLines = wrapText(book.descriptionArabic, 55)
            for (l in arLines) {
                canvas.drawText(l, 50f, currentY, arPaint)
                currentY += 22f
            }
        }

        currentY += 25f
        val summaryHeader = Paint().apply {
            color = Color.parseColor("#8C6207")
            textSize = 15f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("AI Synthesis & Key Takeaways", 50f, currentY, summaryHeader)
        currentY += 20f

        val summaryText = if (book.aiSummary.isNotBlank()) book.aiSummary else "Comprehensive digital edition preserved with fidelity by Khiter Store."
        val summaryLines = wrapText(summaryText, 65)
        for (l in summaryLines) {
            canvas.drawText(l, 50f, currentY, bodyPaint)
            currentY += 19f
        }

        // Footer
        val footerPaint = Paint().apply {
            color = Color.parseColor("#757575")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Khiter Store • Page 2 of 4", 595f / 2, 810f, footerPaint)
    }

    private fun drawContentPage(canvas: Canvas, book: Book, pageNum: Int) {
        val bgPaint = Paint().apply { color = Color.parseColor("#FAF8F5") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply {
            color = Color.parseColor("#1B233D")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Chapter I: Selected Excerpts", 50f, 70f, headerPaint)

        val goldDivider = Paint().apply {
            color = Color.parseColor("#C69214")
            strokeWidth = 1.5f
        }
        canvas.drawLine(50f, 82f, 545f, 82f, goldDivider)

        var currentY = 120f
        if (book.contentArabicSample.isNotBlank()) {
            val arVersePaint = Paint().apply {
                color = Color.parseColor("#0D1B2A")
                textSize = 15f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val arVerses = book.contentArabicSample.split("\n")
            for (verse in arVerses) {
                if (verse.isBlank()) {
                    currentY += 12f
                } else {
                    canvas.drawText(verse, 595f / 2, currentY, arVersePaint)
                    currentY += 26f
                }
            }
            currentY += 20f
        }

        val enTextPaint = Paint().apply {
            color = Color.parseColor("#333333")
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val sample = if (book.contentSample.isNotBlank()) book.contentSample else "In the realm of literature and wisdom, every page turns into an expedition across human thought, history, and emotion."
        val enLines = wrapText(sample, 65)
        for (l in enLines) {
            canvas.drawText(l, 50f, currentY, enTextPaint)
            currentY += 22f
        }

        // Footer
        val footerPaint = Paint().apply {
            color = Color.parseColor("#757575")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Khiter Store • Page $pageNum of 4", 595f / 2, 810f, footerPaint)
    }

    private fun drawContentPage2(canvas: Canvas, book: Book, pageNum: Int) {
        val bgPaint = Paint().apply { color = Color.parseColor("#FAF8F5") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply {
            color = Color.parseColor("#1B233D")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Chapter II: Critical Commentary & Notes", 50f, 70f, headerPaint)

        val goldDivider = Paint().apply {
            color = Color.parseColor("#C69214")
            strokeWidth = 1.5f
        }
        canvas.drawLine(50f, 82f, 545f, 82f, goldDivider)

        val bodyPaint = Paint().apply {
            color = Color.parseColor("#333333")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        var currentY = 115f
        val commentary = """
            Scholarly analysis of "${book.title}" demonstrates its profound contribution to ${book.category}.
            
            1. Literary Structure & Meter:
            The text exhibits classic compositional rhythm, balancing rhetorical imagery with clear didactic purpose.
            
            2. Cultural Significance:
            Preserved across generations, it provides valuable historical perspective on language, governance, philosophy, and human perseverance.
            
            3. Digital Archiving Notes:
            This interactive PDF reproduction includes high-precision typography rendering, vector zooming, and nocturnal reading filters integrated into the Khiter Store ecosystem.
        """.trimIndent()

        for (line in commentary.split("\n")) {
            if (line.isBlank()) {
                currentY += 10f
            } else {
                val wrapped = wrapText(line.trim(), 65)
                for (w in wrapped) {
                    canvas.drawText(w, 50f, currentY, bodyPaint)
                    currentY += 19f
                }
            }
        }

        // Footer
        val footerPaint = Paint().apply {
            color = Color.parseColor("#757575")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Khiter Store • Page $pageNum of 4", 595f / 2, 810f, footerPaint)
    }

    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            if (currentLine.length + word.length + 1 > maxCharsPerLine) {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder()
                }
            }
            if (currentLine.isNotEmpty()) {
                currentLine.append(" ")
            }
            currentLine.append(word)
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }

    suspend fun renderPdfPageToBitmap(file: File, pageIndex: Int, targetWidth: Int = 1080): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(fileDescriptor)
            if (pageIndex < 0 || pageIndex >= renderer.pageCount) {
                renderer.close()
                fileDescriptor.close()
                return@withContext null
            }
            val page = renderer.openPage(pageIndex)
            val aspectRatio = page.height.toFloat() / page.width.toFloat()
            val targetHeight = (targetWidth * aspectRatio).toInt()

            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            page.close()
            renderer.close()
            fileDescriptor.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getPdfPageCount(file: File): Int {
        return try {
            val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(fileDescriptor)
            val count = renderer.pageCount
            renderer.close()
            fileDescriptor.close()
            count
        } catch (e: Exception) {
            4
        }
    }

    suspend fun savePdfFromUri(context: Context, bookId: String, uri: android.net.Uri): File? = withContext(Dispatchers.IO) {
        try {
            val fileName = "book_${bookId}.pdf"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun saveCoverImageFromUri(context: Context, bookId: String, uri: android.net.Uri): File? = withContext(Dispatchers.IO) {
        try {
            val fileName = "cover_${bookId}.jpg"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun savePdfPageAsCover(context: Context, bookId: String, pdfFile: File): File? = withContext(Dispatchers.IO) {
        try {
            val bitmap = renderPdfPageToBitmap(pdfFile, pageIndex = 0, targetWidth = 600) ?: return@withContext null
            val coverFile = File(context.filesDir, "cover_${bookId}.jpg")
            FileOutputStream(coverFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            coverFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun saveAudioFileFromUri(context: Context, bookId: String, uri: android.net.Uri, originalFileName: String): File? = withContext(Dispatchers.IO) {
        try {
            val extension = when {
                originalFileName.endsWith(".m3u8", ignoreCase = true) -> "m3u8"
                originalFileName.endsWith(".m3u", ignoreCase = true) -> "m3u"
                originalFileName.endsWith(".m4a", ignoreCase = true) -> "m4a"
                originalFileName.endsWith(".aac", ignoreCase = true) -> "aac"
                originalFileName.endsWith(".wav", ignoreCase = true) -> "wav"
                else -> "mp3"
            }
            val fileName = "audio_${bookId}.${extension}"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getFileNameFromUri(context: Context, uri: android.net.Uri): String {
        var name = "uploaded_book.pdf"
        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        name = it.getString(nameIndex)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return name
    }
}
