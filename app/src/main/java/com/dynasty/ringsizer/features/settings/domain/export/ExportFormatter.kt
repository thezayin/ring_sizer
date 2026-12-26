package com.dynasty.ringsizer.features.settings.domain.export

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportFormatter {

    private const val FONT_SIZE_BODY = 12f
    private const val FONT_SIZE_TITLE = 24f
    private const val FONT_SIZE_ITEM = 14f
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val LEFT_MARGIN = 40f
    private const val RIGHT_MARGIN = 555f
    private const val TOP_MARGIN = 50f
    private const val BOTTOM_MARGIN = 780f
    private const val LINE_HEIGHT = 16f
    private const val ITEM_HEADER_HEIGHT = 20f
    private const val ITEM_SPACING = 20f

    fun toText(
        items: List<ExportItem>,
        includeNotes: Boolean,
        includeAccuracy: Boolean
    ): String {
        if (items.isEmpty()) return ""
        return if (items.size == 1) {
            singleItemText(items.first(), includeNotes, includeAccuracy)
        } else {
            multiItemText(items, includeNotes, includeAccuracy)
        }
    }

    fun toCsv(
        items: List<ExportItem>,
        includeNotes: Boolean,
        includeAccuracy: Boolean
    ): String {
        val header = buildList {
            add("name"); add("person"); add("hand"); add("finger")
            add("us"); add("uk"); add("eu"); add("jp")
            add("diameter_mm"); add("circumference_mm")
            add("method"); add("band_width")
            if (includeAccuracy) {
                add("accuracy_label"); add("accuracy_mm")
            }
            add("date")
            if (includeNotes) add("note")
        }.joinToString(",")

        val rows = items.map { item ->
            buildList {
                add(csvEscape(item.name))
                add(csvEscape(item.personName))
                add(csvEscape(item.handLabel))
                add(csvEscape(item.fingerLabel))
                add(csvEscape(item.usLabel))
                add(csvEscape(item.ukLabel))
                add(csvEscape(item.euLabel))
                add(csvEscape(item.jpLabel))
                add(fmtMm(item.diameterMm))
                add(fmtMm(item.circumferenceMm))
                add(csvEscape(item.methodLabel))
                add(csvEscape(item.bandWidthLabel))
                if (includeAccuracy) {
                    add(if (item.isCalibrated) "Calibrated" else "Estimated")
                    add(fmtMm(item.accuracyMm))
                }
                add(fmtDateIso(item.dateMillis))
                if (includeNotes) add(csvEscape(item.note))
            }.joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun toPdf(
        items: List<ExportItem>,
        includeNotes: Boolean,
        includeAccuracy: Boolean
    ): ByteArray {
        val document = PdfDocument()
        val titlePaint = Paint().apply {
            textSize = FONT_SIZE_TITLE
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyPaint = Paint().apply {
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        val itemPaint = Paint().apply {
            textSize = FONT_SIZE_ITEM
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
        }

        val maxWidth = RIGHT_MARGIN - LEFT_MARGIN
        var pageNumber = 1
        var page = startPage(document, pageNumber)
        var canvas = page.canvas
        var y = TOP_MARGIN

        canvas.drawText("Ring Sizer", LEFT_MARGIN, y, titlePaint)
        y += 30f
        canvas.drawText(
            "Exported ${fmtDate(System.currentTimeMillis())}",
            LEFT_MARGIN,
            y,
            bodyPaint
        )
        y += 30f

        items.forEachIndexed { index, item ->
            val headerLine = "${index + 1}. ${item.name}" +
                    if (item.personName.isNotBlank() && item.personName != "Me") {
                        " — ${item.personName}"
                    } else ""

            val wrappedHeader = wrapLine(headerLine, maxWidth, itemPaint)
            val detailLines = buildPdfDetailLines(item, includeAccuracy)
                .flatMap { wrapLine(it, maxWidth, bodyPaint) }
            val noteLines = if (includeNotes && item.note.isNotBlank()) {
                wrapLine("Note: ${item.note}", maxWidth, bodyPaint)
            } else {
                emptyList()
            }

            val bodyLines = detailLines + noteLines
            val neededHeight =
                (wrappedHeader.size * ITEM_HEADER_HEIGHT) +
                        (bodyLines.size * LINE_HEIGHT) +
                        ITEM_SPACING

            if (y > TOP_MARGIN && y + neededHeight > BOTTOM_MARGIN) {
                document.finishPage(page)
                pageNumber++
                page = startPage(document, pageNumber)
                canvas = page.canvas
                y = TOP_MARGIN
            }

            wrappedHeader.forEach { line ->
                if (y + ITEM_HEADER_HEIGHT > BOTTOM_MARGIN) {
                    document.finishPage(page)
                    pageNumber++
                    page = startPage(document, pageNumber)
                    canvas = page.canvas
                    y = TOP_MARGIN
                }
                canvas.drawText(line, LEFT_MARGIN, y, itemPaint)
                y += ITEM_HEADER_HEIGHT
            }

            bodyLines.forEach { line ->
                if (y + LINE_HEIGHT > BOTTOM_MARGIN) {
                    document.finishPage(page)
                    pageNumber++
                    page = startPage(document, pageNumber)
                    canvas = page.canvas
                    y = TOP_MARGIN
                }
                canvas.drawText(line, LEFT_MARGIN, y, bodyPaint)
                y += LINE_HEIGHT
            }
            y += ITEM_SPACING
        }

        document.finishPage(page)
        val bytes = ByteArrayOutputStream()
        document.writeTo(bytes)
        document.close()
        return bytes.toByteArray()
    }

    private fun singleItemText(
        item: ExportItem,
        includeNotes: Boolean,
        includeAccuracy: Boolean
    ): String {
        val sb = StringBuilder()
        sb.append("Ring size: US ${item.usLabel}")
        sb.append(" (UK ${item.ukLabel}, EU ${item.euLabel}, JP ${item.jpLabel}). ")
        sb.append("Inside diameter ${fmtMm(item.diameterMm)} mm. ")
        if (includeAccuracy) {
            sb.append("${accuracyLabel(item)}. ")
        }
        sb.append("Measured ${fmtDate(item.dateMillis)} with Ring Sizer.")
        if (includeNotes && item.note.isNotBlank()) {
            sb.append("\n\nNote: ${item.note}")
        }
        return sb.toString()
    }

    private fun multiItemText(
        items: List<ExportItem>,
        includeNotes: Boolean,
        includeAccuracy: Boolean
    ): String {
        val sb = StringBuilder()
        sb.append("Ring Sizer — ${items.size} sizes\n\n")
        items.forEachIndexed { index, item ->
            sb.append("${index + 1}. ${item.name}")
            if (item.personName.isNotBlank() && item.personName != "Me") {
                sb.append(" — ${item.personName}")
            }
            sb.append("\n")
            sb.append("   US ${item.usLabel}")
            sb.append(" (UK ${item.ukLabel}, EU ${item.euLabel}, JP ${item.jpLabel})")
            sb.append(" · ${fmtMm(item.diameterMm)} mm")
            if (includeAccuracy) {
                sb.append(" · ${accuracyLabel(item)}")
            }
            sb.append(" · ${fmtDate(item.dateMillis)}")
            sb.append("\n")
            if (includeNotes && item.note.isNotBlank()) {
                sb.append("   Note: ${item.note}\n")
            }
            if (index < items.size - 1) sb.append("\n")
        }
        return sb.toString()
    }

    private fun startPage(document: PdfDocument, pageNumber: Int): PdfDocument.Page {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        return document.startPage(pageInfo)
    }

    private fun buildPdfDetailLines(item: ExportItem, includeAccuracy: Boolean): List<String> {
        return buildList {
            add("US ${item.usLabel} · UK ${item.ukLabel} · EU ${item.euLabel} · JP ${item.jpLabel}")
            val parts = mutableListOf(
                "${fmtMm(item.diameterMm)} mm diameter",
                "${fmtMm(item.circumferenceMm)} mm circumference",
                item.methodLabel
            )
            if (includeAccuracy) parts.add(accuracyLabel(item))
            parts.add(fmtDate(item.dateMillis))
            add(parts.joinToString(" · "))
        }
    }

    private fun wrapLine(
        text: String,
        maxWidth: Float,
        paint: Paint
    ): List<String> {
        val result = mutableListOf<String>()
        text.split('\n').forEach { paragraph ->
            if (paragraph.isEmpty()) {
                result.add("")
                return@forEach
            }
            val words = paragraph.split(" ")
            var currentLine = ""
            words.forEach { word ->
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    currentLine = candidate
                } else {
                    if (currentLine.isNotEmpty()) {
                        result.add(currentLine)
                    }
                    currentLine = word
                }
            }
            if (currentLine.isNotEmpty()) {
                result.add(currentLine)
            }
        }
        return result
    }

    private fun accuracyLabel(item: ExportItem): String =
        if (item.isCalibrated) "Calibrated, ±${fmtMm(item.accuracyMm)} mm"
        else "Estimated, ±${fmtMm(item.accuracyMm)} mm"

    private fun fmtMm(mm: Double): String =
        String.format(Locale.US, "%.1f", mm)

    private fun fmtDate(millis: Long): String =
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))

    private fun fmtDateIso(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    private fun csvEscape(value: String): String {
        val neutralized = if (value.isNotEmpty() && value[0] in FORMULA_PREFIXES) {
            "'$value"
        } else {
            value
        }
        return if (
            neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        ) {
            "\"" + neutralized.replace("\"", "\"\"") + "\""
        } else {
            neutralized
        }
    }

    private val FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')
}