package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.calculator.HijriCalendarHelper
import java.io.File
import java.io.FileOutputStream

/**
 * Generates crisp, vector-sharp A4 printable PDF documents for Ramadan Imsakiya
 * and any Hijri month's full prayer timetable in the target city's local timezone.
 * Uses Android's native PdfDocument (zero third-party dependencies, zero storage permissions).
 */
object MonthlySchedulePdfExporter {

    private const val PAGE_WIDTH_PT = 595   // Standard A4 portrait width (72 DPI points)
    private const val PAGE_HEIGHT_PT = 842  // Standard A4 portrait height (72 DPI points)

    fun generateMonthlySchedulePdfBytes(
        cityNameAr: String,
        hijriYear: Int,
        hijriMonth1Based: Int,
        imsakOffsetMinutes: Int,
        includeImsakColumn: Boolean,
        localTimeZoneLabel: String,
        rows: List<ImsakiyaExportRow>
    ): ByteArray {
        val safeMonth = hijriMonth1Based.coerceIn(1, 12)
        val isRamadan = safeMonth == 9
        val effectiveIncludeImsak = isRamadan && includeImsakColumn
        val monthNameAr = HijriCalendarHelper.getHijriMonthNameAr(safeMonth)

        val pdf = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            // Crisp print-friendly white background (saves printer ink while preserving luxury Islamic border)
            canvas.drawColor(Color.WHITE)

            val emeraldDark = Color.parseColor("#0D4A3A")
            val emeraldLight = Color.parseColor("#EBF5F1")
            val goldAccent = Color.parseColor("#B8892B")
            val oddNightBg = Color.parseColor("#FEF8E7")
            val inkDark = Color.parseColor("#111827")
            val inkMuted = Color.parseColor("#4B5563")
            val gridLineColor = Color.parseColor("#CBD5E1")

            // Outer & inner decorative Islamic border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = emeraldDark
                strokeWidth = 2.0f
            }
            canvas.drawRoundRect(RectF(18f, 18f, PAGE_WIDTH_PT - 18f, PAGE_HEIGHT_PT - 18f), 10f, 10f, borderPaint)
            borderPaint.color = goldAccent
            borderPaint.strokeWidth = 0.9f
            canvas.drawRoundRect(RectF(23f, 23f, PAGE_WIDTH_PT - 23f, PAGE_HEIGHT_PT - 23f), 7f, 7f, borderPaint)

            // Header Banner
            val headerRect = RectF(32f, 32f, PAGE_WIDTH_PT - 32f, 118f)
            val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = emeraldDark
            }
            canvas.drawRoundRect(headerRect, 8f, 8f, headerBgPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 20f
            }
            val mainTitle = if (isRamadan) {
                "إمساكية شهر رمضان المبارك $hijriYear هـ"
            } else {
                "مواقيت الصلاة لشهر $monthNameAr $hijriYear هـ"
            }
            canvas.drawText(mainTitle, PAGE_WIDTH_PT / 2f, 62f, titlePaint)

            val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDE68A")
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 11.5f
            }
            val tzNote = if (localTimeZoneLabel.isNotBlank()) " • التوقيت المحلي ($localTimeZoneLabel)" else " • بالتوقيت المحلي"
            val imsakNote = when {
                !effectiveIncludeImsak -> ""
                imsakOffsetMinutes == 0 -> " • الإمساك مع الفجر"
                else -> " • الإمساك قبل الفجر بـ $imsakOffsetMinutes د"
            }
            canvas.drawText("مدينة $cityNameAr$tzNote$imsakNote", PAGE_WIDTH_PT / 2f, 84f, subTitlePaint)

            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D1FAE5")
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 9.5f
            }
            canvas.drawText("تطبيق مؤذن عمر • نسخة مهيأة للطباعة والتوزيع (A4)", PAGE_WIDTH_PT / 2f, 104f, brandPaint)

            // Table geometry (RTL layout: Day/Date on the right, Isha on the left)
            val tableLeft = 32f
            val tableRight = PAGE_WIDTH_PT - 32f
            val tableWidth = tableRight - tableLeft
            val tableTop = 128f
            val tableBottom = PAGE_HEIGHT_PT - 48f

            val headers = if (effectiveIncludeImsak) {
                listOf("العشاء", "المغرب", "العصر", "الظهر", "الشروق", "الفجر", "الإمساك", "الميلادي", "اليوم")
            } else {
                listOf("العشاء", "المغرب", "العصر", "الظهر", "الشروق", "الفجر", "الميلادي", "اليوم")
            }
            val weights = if (effectiveIncludeImsak) {
                floatArrayOf(1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.25f, 1.05f)
            } else {
                floatArrayOf(1.05f, 1.05f, 1.05f, 1.05f, 1.05f, 1.05f, 1.35f, 1.15f)
            }
            val weightSum = weights.sum()
            val colXs = FloatArray(headers.size + 1)
            var curX = tableLeft
            for (i in headers.indices) {
                colXs[i] = curX
                curX += tableWidth * (weights[i] / weightSum)
            }
            colXs[headers.size] = tableRight

            val headerRowH = 24f
            val rowCount = rows.size.coerceAtLeast(1)
            val availableRowsH = (tableBottom - tableTop - headerRowH).coerceAtLeast(100f)
            val rowH = (availableRowsH / rowCount).coerceIn(16f, 22f)

            // Draw table header row
            val thBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = emeraldDark
            }
            canvas.drawRoundRect(RectF(tableLeft, tableTop, tableRight, tableTop + headerRowH), 4f, 4f, thBgPaint)

            val thTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 9.5f
            }
            val thBaseline = tableTop + headerRowH / 2f + 3.5f
            for (i in headers.indices) {
                val cx = (colXs[i] + colXs[i + 1]) / 2f
                canvas.drawText(headers[i], cx, thBaseline, thTextPaint)
            }

            // Draw data rows
            val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = gridLineColor
                strokeWidth = 0.6f
            }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 8.6f
            }
            val boldCellPaint = Paint(cellPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            var y = tableTop + headerRowH
            rows.forEachIndexed { idx, row ->
                val rowTop = y
                val rowBottom = y + rowH
                rowBgPaint.color = when {
                    isRamadan && row.isOddLastTen -> oddNightBg
                    idx % 2 == 1 -> emeraldLight
                    else -> Color.WHITE
                }
                canvas.drawRect(tableLeft, rowTop, tableRight, rowBottom, rowBgPaint)
                canvas.drawLine(tableLeft, rowBottom, tableRight, rowBottom, linePaint)

                val dayLabel = "${row.dayNumber} ${row.weekdayShortAr}"
                val values = if (effectiveIncludeImsak) {
                    listOf(
                        row.ishaTimeAr,
                        row.maghribTimeAr,
                        row.asrTimeAr,
                        row.dhuhrTimeAr,
                        row.sunriseTimeAr,
                        row.fajrTimeAr,
                        row.imsakTimeAr,
                        row.gregorianDateAr,
                        dayLabel
                    )
                } else {
                    listOf(
                        row.ishaTimeAr,
                        row.maghribTimeAr,
                        row.asrTimeAr,
                        row.dhuhrTimeAr,
                        row.sunriseTimeAr,
                        row.fajrTimeAr,
                        row.gregorianDateAr,
                        dayLabel
                    )
                }

                val baseline = rowTop + rowH / 2f + 3f
                for (c in values.indices) {
                    val cx = (colXs[c] + colXs[c + 1]) / 2f
                    val isDayCol = c == values.lastIndex
                    val isHighlightCol = isDayCol || (isRamadan && (c == 1 || c == 5)) // Maghrib or Fajr
                    val paintToUse = if (isHighlightCol) boldCellPaint else cellPaint
                    paintToUse.color = when {
                        isDayCol && isRamadan && row.isOddLastTen -> goldAccent
                        isDayCol -> emeraldDark
                        c == values.lastIndex - 1 -> inkMuted
                        else -> inkDark
                    }
                    canvas.drawText(values[c], cx, baseline, paintToUse)
                }
                y = rowBottom
            }

            // Vertical column dividers + outer table outline
            val actualTableBottom = y
            for (i in colXs.indices) {
                canvas.drawLine(colXs[i], tableTop, colXs[i], actualTableBottom, linePaint)
            }
            linePaint.color = emeraldDark
            linePaint.strokeWidth = 0.9f
            canvas.drawRect(tableLeft, tableTop, tableRight, actualTableBottom, linePaint)

            // Footer note
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkMuted
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 8.5f
            }
            val footerNote = if (isRamadan) {
                "ملاحظة: الصفوف المظللة بالذهبي تمثّل ليالي الوتر من العشر الأواخر • تقبّل الله صيامكم وقيامكم"
            } else {
                "مواقيت الصلاة محسوبة بالتوقيت المحلي لمدينة $cityNameAr • تطبيق مؤذن عمر"
            }
            canvas.drawText(footerNote, PAGE_WIDTH_PT / 2f, PAGE_HEIGHT_PT - 28f, footerPaint)

            pdf.finishPage(page)

            val out = java.io.ByteArrayOutputStream()
            pdf.writeTo(out)
            return out.toByteArray()
        } finally {
            pdf.close()
        }
    }

    fun shareMonthlySchedulePdf(
        context: Context,
        cityNameAr: String,
        hijriYear: Int,
        hijriMonth1Based: Int,
        imsakOffsetMinutes: Int,
        includeImsakColumn: Boolean,
        localTimeZoneLabel: String,
        rows: List<ImsakiyaExportRow>
    ): Boolean {
        return try {
            val bytes = generateMonthlySchedulePdfBytes(
                cityNameAr = cityNameAr,
                hijriYear = hijriYear,
                hijriMonth1Based = hijriMonth1Based,
                imsakOffsetMinutes = imsakOffsetMinutes,
                includeImsakColumn = includeImsakColumn,
                localTimeZoneLabel = localTimeZoneLabel,
                rows = rows
            )
            val safeMonth = hijriMonth1Based.coerceIn(1, 12)
            val monthNameAr = HijriCalendarHelper.getHijriMonthNameAr(safeMonth)
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val pdfFile = File(cacheDir, "omar_schedule_m${safeMonth}_${hijriYear}.pdf")
            FileOutputStream(pdfFile).use { it.write(bytes) }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val titleLabel = if (safeMonth == 9) "إمساكية شهر $monthNameAr" else "مواقيت الصلاة لشهر $monthNameAr"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "$titleLabel $hijriYear هـ — مدينة $cityNameAr ($localTimeZoneLabel) • نسخة PDF جاهزة للطباعة من تطبيق مؤذن عمر"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "مشاركة أو طباعة ملف PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        } catch (e: Throwable) {
            e.printStackTrace()
            false
        }
    }

    fun saveMonthlySchedulePdfToDownloads(
        context: Context,
        cityNameAr: String,
        hijriYear: Int,
        hijriMonth1Based: Int,
        imsakOffsetMinutes: Int,
        includeImsakColumn: Boolean,
        localTimeZoneLabel: String,
        rows: List<ImsakiyaExportRow>
    ): Boolean {
        return try {
            val bytes = generateMonthlySchedulePdfBytes(
                cityNameAr = cityNameAr,
                hijriYear = hijriYear,
                hijriMonth1Based = hijriMonth1Based,
                imsakOffsetMinutes = imsakOffsetMinutes,
                includeImsakColumn = includeImsakColumn,
                localTimeZoneLabel = localTimeZoneLabel,
                rows = rows
            )
            val safeMonth = hijriMonth1Based.coerceIn(1, 12)
            val fileName = "Omar_Schedule_M${safeMonth}_${hijriYear}_${System.currentTimeMillis()}.pdf"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MuezzinOmar")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "MuezzinOmar").apply { mkdirs() }
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { it.write(bytes) }
                true
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            false
        }
    }
}
