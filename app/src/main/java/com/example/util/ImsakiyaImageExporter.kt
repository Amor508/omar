package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.SacredMonthsPosterBundle
import java.io.File
import java.io.FileOutputStream

data class ImsakiyaExportRow(
    val dayNumber: Int,
    val gregorianDateAr: String = "",
    val weekdayShortAr: String = "",
    val imsakTimeAr: String,
    val fajrTimeAr: String,
    val sunriseTimeAr: String = "",
    val dhuhrTimeAr: String = "",
    val asrTimeAr: String = "",
    val maghribTimeAr: String,
    val ishaTimeAr: String = "",
    val isOddLastTen: Boolean
)

enum class ImsakiyaTableMode(val labelAr: String) {
    IMSAK_FAJR_MAGHRIB("الإمساك والفجر والمغرب"),
    ALL_PRAYERS("مواقيت الصلوات كاملة")
}

enum class SocialPosterType(val labelAr: String) {
    RAMADAN_IMSAKIYA("إمساكية شهرية / رمضان"),
    SACRED_MONTHS("الأشهر الحرم")
}

enum class SocialPosterFormat(
    val labelAr: String,
    val shortBadgeAr: String,
    val widthPx: Int,
    val heightPx: Int
) {
    STORY_9_16("ستوري (واتساب / تيك توك)", "9:16", 1080, 1920),
    POST_4_5("منشور (إنستغرام / فيسبوك)", "4:5", 1080, 1350)
}

enum class SocialPosterTheme(
    val labelAr: String,
    val previewColorHex: Long
) {
    MIDNIGHT_SAPPHIRE("ياقوت الليل", 0xFF0B2442),
    ROYAL_EMERALD("الزمرد الملكي", 0xFF0A332B),
    WARM_PARCHMENT("المخطوط الذهبي", 0xFFF5ECD7)
}

private data class PosterColorScheme(
    val bgColors: IntArray,
    val haloInner: Int,
    val haloMid: Int,
    val cutoutBg: Int,
    val borderGold: Int,
    val borderGoldMuted: Int,
    val accentPrimary: Int,
    val accentSecondary: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val headerRowBg: Int,
    val cardBg: Int,
    val cardHighlightBg: Int,
    val rowAltBg: Int,
    val rowOddBg: Int,
    val dividerColor: Int
)

/**
 * High-resolution social media poster engine for «مؤذن عمر»:
 * Exports both the 30-day Ramadan Imsakiya (Hijri + Gregorian) and the
 * Sacred Months Calendar & Fasting Milestones poster in Story (9:16) and Post (4:5) formats.
 */
object ImsakiyaImageExporter {

    private fun resolveScheme(theme: SocialPosterTheme): PosterColorScheme = when (theme) {
        SocialPosterTheme.MIDNIGHT_SAPPHIRE -> PosterColorScheme(
            bgColors = intArrayOf(
                Color.parseColor("#04101F"),
                Color.parseColor("#0B2442"),
                Color.parseColor("#081B32"),
                Color.parseColor("#040E1C")
            ),
            haloInner = Color.argb(68, 45, 212, 191),
            haloMid = Color.argb(30, 212, 175, 55),
            cutoutBg = Color.parseColor("#06172C"),
            borderGold = Color.parseColor("#D4AF37"),
            borderGoldMuted = Color.argb(120, 212, 175, 55),
            accentPrimary = Color.parseColor("#F5DF9B"),
            accentSecondary = Color.parseColor("#5EEAD4"),
            textPrimary = Color.WHITE,
            textSecondary = Color.argb(225, 203, 213, 225),
            headerRowBg = Color.parseColor("#133B5E"),
            cardBg = Color.argb(175, 13, 39, 71),
            cardHighlightBg = Color.argb(215, 20, 58, 96),
            rowAltBg = Color.argb(20, 255, 255, 255),
            rowOddBg = Color.argb(44, 212, 175, 55),
            dividerColor = Color.argb(28, 255, 255, 255)
        )

        SocialPosterTheme.ROYAL_EMERALD -> PosterColorScheme(
            bgColors = intArrayOf(
                Color.parseColor("#031915"),
                Color.parseColor("#0A332B"),
                Color.parseColor("#072620"),
                Color.parseColor("#031410")
            ),
            haloInner = Color.argb(65, 212, 175, 55),
            haloMid = Color.argb(32, 16, 185, 129),
            cutoutBg = Color.parseColor("#05211C"),
            borderGold = Color.parseColor("#D8B44B"),
            borderGoldMuted = Color.argb(125, 216, 180, 75),
            accentPrimary = Color.parseColor("#F9E5A5"),
            accentSecondary = Color.parseColor("#6EE7B7"),
            textPrimary = Color.WHITE,
            textSecondary = Color.argb(225, 209, 250, 229),
            headerRowBg = Color.parseColor("#124A3E"),
            cardBg = Color.argb(175, 11, 56, 46),
            cardHighlightBg = Color.argb(220, 17, 78, 63),
            rowAltBg = Color.argb(20, 255, 255, 255),
            rowOddBg = Color.argb(46, 216, 180, 75),
            dividerColor = Color.argb(30, 255, 255, 255)
        )

        SocialPosterTheme.WARM_PARCHMENT -> PosterColorScheme(
            bgColors = intArrayOf(
                Color.parseColor("#FCF7EA"),
                Color.parseColor("#F4E9D2"),
                Color.parseColor("#EFE1C2"),
                Color.parseColor("#F8F1E1")
            ),
            haloInner = Color.argb(55, 180, 134, 34),
            haloMid = Color.argb(25, 15, 118, 110),
            cutoutBg = Color.parseColor("#F7EEDB"),
            borderGold = Color.parseColor("#A87C22"),
            borderGoldMuted = Color.argb(135, 168, 124, 34),
            accentPrimary = Color.parseColor("#7C580B"),
            accentSecondary = Color.parseColor("#0F766E"),
            textPrimary = Color.parseColor("#10223A"),
            textSecondary = Color.parseColor("#334155"),
            headerRowBg = Color.parseColor("#112B4A"),
            cardBg = Color.argb(225, 255, 252, 245),
            cardHighlightBg = Color.argb(245, 254, 243, 199),
            rowAltBg = Color.argb(16, 16, 34, 58),
            rowOddBg = Color.argb(42, 180, 134, 34),
            dividerColor = Color.argb(35, 16, 34, 58)
        )
    }

    private fun loadTypefaces(context: Context): Pair<Typeface, Typeface> {
        val amiri = try {
            ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.DEFAULT_BOLD
        } catch (_: Throwable) {
            Typeface.DEFAULT_BOLD
        }
        val cairo = try {
            ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        } catch (_: Throwable) {
            Typeface.DEFAULT_BOLD
        }
        return amiri to cairo
    }

    private fun drawPosterBackdropAndFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        scheme: PosterColorScheme
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                scheme.bgColors,
                floatArrayOf(0f, 0.30f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width / 2f, 140f, 440f,
                intArrayOf(scheme.haloInner, scheme.haloMid, Color.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width / 2f, 140f, 440f, haloPaint)

        // Subtle geometric corner arcs for Islamic visual depth
        val geoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(22, Color.red(scheme.borderGold), Color.green(scheme.borderGold), Color.blue(scheme.borderGold))
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawCircle(width / 2f, -40f, 250f, geoPaint)
        canvas.drawCircle(width / 2f, -40f, 320f, geoPaint)

        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.borderGold
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
        }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.borderGoldMuted
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, height - 24f), 32f, 32f, outerBorderPaint)
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 26f, 26f, innerBorderPaint)

        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.borderGold
            style = Paint.Style.FILL
        }
        listOf(
            Pair(56f, 56f), Pair(width - 56f, 56f),
            Pair(56f, height - 56f), Pair(width - 56f, height - 56f)
        ).forEach { (dx, dy) ->
            val p = Path().apply {
                moveTo(dx, dy - 10f)
                lineTo(dx + 10f, dy)
                lineTo(dx, dy + 10f)
                lineTo(dx - 10f, dy)
                close()
            }
            canvas.drawPath(p, diamondPaint)
        }

        // Top Crescent Emblem
        val crescentX = width / 2f
        val crescentY = 86f
        val crescentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.borderGold }
        val cutoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.cutoutBg }
        canvas.drawCircle(crescentX, crescentY, 24f, crescentPaint)
        canvas.drawCircle(crescentX - 10f, crescentY - 5f, 20f, cutoutPaint)
        canvas.drawCircle(
            crescentX + 32f,
            crescentY - 11f,
            5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.accentPrimary }
        )
    }

    private fun createCrispTextPaint(): TextPaint {
        return TextPaint(
            Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.DITHER_FLAG
        )
    }

    private fun drawPillBadge(
        canvas: Canvas,
        centerX: Float,
        topY: Float,
        halfWidth: Float,
        height: Float,
        text: String,
        scheme: PosterColorScheme,
        cairoTypeface: Typeface,
        textSizePx: Float = 22.5f
    ) {
        val pillRect = RectF(centerX - halfWidth, topY, centerX + halfWidth, topY + height)
        canvas.drawRoundRect(
            pillRect,
            height / 2f,
            height / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(36, Color.red(scheme.borderGold), Color.green(scheme.borderGold), Color.blue(scheme.borderGold))
            }
        )
        canvas.drawRoundRect(
            pillRect,
            height / 2f,
            height / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.borderGoldMuted
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            }
        )
        val subPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = textSizePx
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text, centerX, topY + height * 0.68f, subPaint)
    }

    private fun drawFooterSignature(
        canvas: Canvas,
        width: Int,
        height: Int,
        scheme: PosterColorScheme,
        amiriTypeface: Typeface,
        cairoTypeface: Typeface,
        duaLine: String
    ) {
        val footerY = height - 92f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.borderGoldMuted
            strokeWidth = 1.6f
        }
        canvas.drawLine(140f, footerY - 30f, width - 140f, footerY - 30f, linePaint)

        val footerDuaPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = 24.5f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(duaLine, width / 2f, footerY + 2f, footerDuaPaint)

        val brandPaint = createCrispTextPaint().apply {
            color = scheme.accentSecondary
            textSize = 21f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق مؤذن عمر • واحة رمضان والأشهر الحرم", width / 2f, footerY + 38f, brandPaint)
    }

    private fun shortHijriMonthLabel(hijriMonth1Based: Int): String = when (hijriMonth1Based.coerceIn(1, 12)) {
        1 -> "محرم"
        2 -> "صفر"
        3 -> "ربيع ١"
        4 -> "ربيع ٢"
        5 -> "جمادى ١"
        6 -> "جمادى ٢"
        7 -> "رجب"
        8 -> "شعبان"
        9 -> "رمضان"
        10 -> "شوال"
        11 -> "ذو القعدة"
        else -> "ذو الحجة"
    }

    // =========================================================================
    // 1. FLEXIBLE HIJRI MONTH / RAMADAN IMSAKIYA POSTER (STORY 9:16 & POST 4:5)
    // =========================================================================
    fun renderImsakiyaBitmap(
        context: Context,
        cityNameAr: String,
        hijriYear: Int,
        imsakOffsetMinutes: Int,
        rows: List<ImsakiyaExportRow>,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE,
        scaleFactor: Float = 2f,
        hijriMonth1Based: Int = 9,
        tableMode: ImsakiyaTableMode = ImsakiyaTableMode.IMSAK_FAJR_MAGHRIB,
        includeImsakColumn: Boolean = true,
        localTimeZoneLabel: String = ""
    ): Bitmap {
        val width = format.widthPx
        val height = format.heightPx
        val safeScale = scaleFactor.coerceIn(1f, 2.5f)
        val bitmap = Bitmap.createBitmap(
            (width * safeScale).toInt(),
            (height * safeScale).toInt(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        canvas.scale(safeScale, safeScale)
        val scheme = resolveScheme(theme)
        val (amiriTypeface, cairoTypeface) = loadTypefaces(context)

        drawPosterBackdropAndFrame(canvas, width, height, scheme)

        val safeMonth = hijriMonth1Based.coerceIn(1, 12)
        val monthNameAr = com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(safeMonth)
        val shortMonthAr = shortHijriMonthLabel(safeMonth)
        val isRamadan = safeMonth == 9
        val effectiveIncludeImsak = isRamadan && includeImsakColumn

        val titleText = when {
            isRamadan && tableMode == ImsakiyaTableMode.ALL_PRAYERS -> "إمساكية ومواقيت رمضان المبارك • $hijriYear هـ"
            isRamadan -> "إمساكية شهر رمضان المبارك • $hijriYear هـ"
            else -> "مواقيت الصلاة لشهر $monthNameAr • $hijriYear هـ"
        }

        val titlePaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = if (titleText.length > 34) 37f else 42f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(titleText, width / 2f, 162f, titlePaint)

        val tzSuffix = if (localTimeZoneLabel.isNotBlank()) " (التوقيت المحلي $localTimeZoneLabel)" else " (بالتوقيت المحلي)"
        val subtitleText = when {
            !effectiveIncludeImsak -> "مدينة $cityNameAr$tzSuffix"
            imsakOffsetMinutes <= 0 -> "مدينة $cityNameAr$tzSuffix • الإمساك مع الفجر"
            else -> "مدينة $cityNameAr$tzSuffix • الإمساك -$imsakOffsetMinutes د"
        }
        drawPillBadge(
            canvas = canvas,
            centerX = width / 2f,
            topY = 184f,
            halfWidth = 455f,
            height = 46f,
            text = subtitleText,
            scheme = scheme,
            cairoTypeface = cairoTypeface,
            textSizePx = if (subtitleText.length > 44) 18.5f else 20.5f
        )

        if (tableMode == ImsakiyaTableMode.ALL_PRAYERS) {
            drawAllPrayersTable(
                canvas = canvas,
                width = width,
                height = height,
                scheme = scheme,
                cairoTypeface = cairoTypeface,
                rows = rows,
                shortMonthAr = shortMonthAr,
                includeImsakColumn = effectiveIncludeImsak
            )
        } else if (format == SocialPosterFormat.STORY_9_16) {
            drawRamadanStoryTable(
                canvas = canvas,
                width = width,
                scheme = scheme,
                cairoTypeface = cairoTypeface,
                rows = rows,
                monthNameAr = monthNameAr,
                shortMonthAr = shortMonthAr,
                isRamadan = isRamadan,
                includeImsakColumn = effectiveIncludeImsak
            )
        } else {
            drawRamadanTwoColumnPostTable(
                canvas = canvas,
                width = width,
                scheme = scheme,
                cairoTypeface = cairoTypeface,
                rows = rows,
                shortMonthAr = shortMonthAr,
                isRamadan = isRamadan,
                includeImsakColumn = effectiveIncludeImsak
            )
        }

        val duaLine = if (isRamadan) {
            "★ الليالي الوترية من العشر الأواخر • تقبّل الله صيامكم وقيامكم"
        } else {
            "﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾ • تقبّل الله طاعاتكم"
        }
        drawFooterSignature(
            canvas = canvas,
            width = width,
            height = height,
            scheme = scheme,
            amiriTypeface = amiriTypeface,
            cairoTypeface = cairoTypeface,
            duaLine = duaLine
        )

        return bitmap
    }

    private fun stripPeriod(t: String): String = t.replace(" ص", "").replace(" م", "").replace(" AM", "").replace(" PM", "").trim()

    /**
     * Full-prayers crisp table (Day + Gregorian + [Imsak] + Fajr + Sunrise + Dhuhr + Asr + Maghrib + Isha)
     * adapting row height dynamically for both Story (9:16) and Post (4:5).
     */
    private fun drawAllPrayersTable(
        canvas: Canvas,
        width: Int,
        height: Int,
        scheme: PosterColorScheme,
        cairoTypeface: Typeface,
        rows: List<ImsakiyaExportRow>,
        shortMonthAr: String,
        includeImsakColumn: Boolean
    ) {
        val isPost = height < 1500
        val tableLeft = 42f
        val tableRight = width - 42f
        val tableWidth = tableRight - tableLeft
        val headerTop = if (isPost) 244f else 252f
        val headerHeight = if (isPost) 42f else 52f
        val visibleRows = rows.take(30)
        val rowCount = visibleRows.size.coerceAtLeast(1)
        val availableHeight = (height - 134f) - (headerTop + headerHeight + 8f)
        val rowHeight = (availableHeight / rowCount.toFloat()).coerceIn(26f, 49f)

        canvas.drawRoundRect(
            RectF(tableLeft, headerTop, tableRight, headerTop + headerHeight),
            12f, 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.headerRowBg }
        )
        canvas.drawRoundRect(
            RectF(tableLeft, headerTop, tableRight, headerTop + headerHeight),
            12f, 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.borderGoldMuted
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
        )

        val headers = if (includeImsakColumn) {
            listOf("اليوم", "الميلادي", "الإمساك", "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
        } else {
            listOf("اليوم", "الميلادي", "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
        }
        val weights = if (includeImsakColumn) {
            floatArrayOf(0.115f, 0.145f, 0.106f, 0.106f, 0.106f, 0.106f, 0.106f, 0.105f, 0.105f)
        } else {
            floatArrayOf(0.13f, 0.17f, 0.117f, 0.117f, 0.117f, 0.117f, 0.116f, 0.116f)
        }
        // Compute RTL column center X positions from right to left
        val colCenters = FloatArray(headers.size)
        var cursorX = tableRight
        for (i in headers.indices) {
            val w = tableWidth * weights[i]
            colCenters[i] = cursorX - w / 2f
            cursorX -= w
        }

        val colHeaderPaint = createCrispTextPaint().apply {
            color = Color.parseColor("#F5DF9B")
            textSize = if (isPost) 16.5f else 19f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val headerBase = headerTop + headerHeight * 0.67f
        headers.forEachIndexed { idx, label ->
            canvas.drawText(label, colCenters[idx], headerBase, colHeaderPaint)
        }

        val rowStartY = headerTop + headerHeight + 6f
        val rowTextSize = if (isPost) 14.5f else 17.5f
        val dayPaint = createCrispTextPaint().apply {
            textSize = rowTextSize
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val gregPaint = createCrispTextPaint().apply {
            color = scheme.textSecondary
            textSize = rowTextSize - 1.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val imsakPaint = createCrispTextPaint().apply {
            color = scheme.accentSecondary
            textSize = rowTextSize
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val normalTimePaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = rowTextSize
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val maghribPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = rowTextSize
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val oddPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowOddBg }
        val altPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowAltBg }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.dividerColor; strokeWidth = 0.9f }

        visibleRows.forEachIndexed { idx, row ->
            val top = rowStartY + idx * rowHeight
            val bottom = top + rowHeight
            val rowRect = RectF(tableLeft, top + 1.5f, tableRight, bottom - 1.5f)
            when {
                row.isOddLastTen -> canvas.drawRoundRect(rowRect, 8f, 8f, oddPaint)
                idx % 2 == 0 -> canvas.drawRoundRect(rowRect, 6f, 6f, altPaint)
            }
            val baseline = top + rowHeight * 0.68f
            dayPaint.color = if (row.isOddLastTen) scheme.accentPrimary else scheme.textPrimary
            val dayLabel = if (row.isOddLastTen) "★ ${row.dayNumber}" else "${row.dayNumber} $shortMonthAr"
            canvas.drawText(dayLabel, colCenters[0], baseline, dayPaint)
            canvas.drawText(row.gregorianDateAr, colCenters[1], baseline, gregPaint)

            var c = 2
            if (includeImsakColumn) {
                canvas.drawText(stripPeriod(row.imsakTimeAr), colCenters[c++], baseline, imsakPaint)
            }
            canvas.drawText(stripPeriod(row.fajrTimeAr), colCenters[c++], baseline, normalTimePaint)
            canvas.drawText(stripPeriod(row.sunriseTimeAr), colCenters[c++], baseline, normalTimePaint)
            canvas.drawText(stripPeriod(row.dhuhrTimeAr), colCenters[c++], baseline, normalTimePaint)
            canvas.drawText(stripPeriod(row.asrTimeAr), colCenters[c++], baseline, normalTimePaint)
            canvas.drawText(stripPeriod(row.maghribTimeAr), colCenters[c++], baseline, maghribPaint)
            canvas.drawText(stripPeriod(row.ishaTimeAr), colCenters[c], baseline, normalTimePaint)

            if (idx < visibleRows.lastIndex) {
                canvas.drawLine(tableLeft + 10f, bottom, tableRight - 10f, bottom, dividerPaint)
            }
        }
    }

    private fun drawRamadanStoryTable(
        canvas: Canvas,
        width: Int,
        scheme: PosterColorScheme,
        cairoTypeface: Typeface,
        rows: List<ImsakiyaExportRow>,
        monthNameAr: String = "رمضان",
        shortMonthAr: String = "رمضان",
        isRamadan: Boolean = true,
        includeImsakColumn: Boolean = true
    ) {
        val tableLeft = 52f
        val tableRight = width - 52f
        val headerTop = 256f
        val headerHeight = 52f

        val colDayX = tableRight - 96f
        val colGregX = if (includeImsakColumn) tableRight - 278f else tableRight - 315f
        val colImsakX = tableRight - 472f
        val colFajrX = if (includeImsakColumn) tableRight - 664f else tableRight - 575f
        val colMaghribX = if (includeImsakColumn) tableLeft + 114f else tableLeft + 155f

        canvas.drawRoundRect(
            RectF(tableLeft, headerTop, tableRight, headerTop + headerHeight),
            14f, 14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.headerRowBg }
        )
        canvas.drawRoundRect(
            RectF(tableLeft, headerTop, tableRight, headerTop + headerHeight),
            14f, 14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.borderGoldMuted
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
        )

        val colHeaderPaint = createCrispTextPaint().apply {
            color = Color.parseColor("#F5DF9B")
            textSize = 22.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val headerBaseline = headerTop + 34f
        canvas.drawText(if (isRamadan) "رمضان" else monthNameAr, colDayX, headerBaseline, colHeaderPaint)
        canvas.drawText("الميلادي", colGregX, headerBaseline, colHeaderPaint)
        if (includeImsakColumn) {
            canvas.drawText("الإمساك", colImsakX, headerBaseline, colHeaderPaint)
        }
        canvas.drawText("الفجر", colFajrX, headerBaseline, colHeaderPaint)
        canvas.drawText(if (isRamadan) "الإفطار" else "المغرب", colMaghribX, headerBaseline, colHeaderPaint)

        val rowStartY = headerTop + headerHeight + 10f
        val visibleRows = rows.take(30)
        val rowHeight = 48f
        val dayTextPaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = 21.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val gregTextPaint = createCrispTextPaint().apply {
            color = scheme.textSecondary
            textSize = 19f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val imsakTextPaint = createCrispTextPaint().apply {
            color = scheme.accentSecondary
            textSize = 21f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fajrTextPaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = 21f
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val maghribTextPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = 21.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val oddHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowOddBg }
        val evenRowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowAltBg }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.dividerColor; strokeWidth = 1f }

        visibleRows.forEachIndexed { idx, row ->
            val top = rowStartY + idx * rowHeight
            val bottom = top + rowHeight
            val rowRect = RectF(tableLeft, top + 2f, tableRight, bottom - 2f)

            when {
                row.isOddLastTen -> canvas.drawRoundRect(rowRect, 10f, 10f, oddHighlightPaint)
                idx % 2 == 0 -> canvas.drawRoundRect(rowRect, 8f, 8f, evenRowPaint)
            }

            val baseline = top + 32f
            val dayLabel = if (row.isOddLastTen) "★ ${row.dayNumber} رمضان" else "${row.dayNumber} $shortMonthAr"
            dayTextPaint.color = if (row.isOddLastTen) scheme.accentPrimary else scheme.textPrimary
            val gregLabel = if (row.weekdayShortAr.isNotBlank()) {
                "${row.gregorianDateAr} • ${row.weekdayShortAr}"
            } else {
                row.gregorianDateAr
            }

            canvas.drawText(dayLabel, colDayX, baseline, dayTextPaint)
            canvas.drawText(gregLabel, colGregX, baseline, gregTextPaint)
            if (includeImsakColumn) {
                canvas.drawText(row.imsakTimeAr, colImsakX, baseline, imsakTextPaint)
            }
            canvas.drawText(row.fajrTimeAr, colFajrX, baseline, fajrTextPaint)
            canvas.drawText(row.maghribTimeAr, colMaghribX, baseline, maghribTextPaint)

            if (idx < visibleRows.lastIndex) {
                canvas.drawLine(tableLeft + 14f, bottom, tableRight - 14f, bottom, dividerPaint)
            }
        }
    }

    /**
     * Split 2-column compact table (Right: Days 1-15, Left: Days 16-30) tailored for 4:5 Instagram/Facebook posts.
     */
    private fun drawRamadanTwoColumnPostTable(
        canvas: Canvas,
        width: Int,
        scheme: PosterColorScheme,
        cairoTypeface: Typeface,
        rows: List<ImsakiyaExportRow>,
        shortMonthAr: String = "رمضان",
        isRamadan: Boolean = true,
        includeImsakColumn: Boolean = true
    ) {
        val margin = 48f
        val gap = 18f
        val colWidth = (width - margin * 2 - gap) / 2f
        val rightHalfLeft = margin + colWidth + gap
        val rightHalfRight = width - margin
        val leftHalfLeft = margin
        val leftHalfRight = margin + colWidth

        val headerTop = 250f
        val headerHeight = 46f
        val rowStartY = headerTop + headerHeight + 8f
        val rowHeight = 58f

        val halves = listOf(
            Triple(rightHalfLeft, rightHalfRight, rows.take(15)),
            Triple(leftHalfLeft, leftHalfRight, rows.drop(15).take(15))
        )

        val colHeaderPaint = createCrispTextPaint().apply {
            color = Color.parseColor("#F5DF9B")
            textSize = 18.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val dayPaint = createCrispTextPaint().apply {
            textSize = 18f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val gregPaint = createCrispTextPaint().apply {
            color = scheme.textSecondary
            textSize = 14.5f
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        val imsakPaint = createCrispTextPaint().apply {
            color = scheme.accentSecondary
            textSize = 16.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fajrPaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = 16.5f
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val maghribPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = 17f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val oddPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowOddBg }
        val altPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.rowAltBg }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.dividerColor; strokeWidth = 1f }

        halves.forEach { (hLeft, hRight, halfRows) ->
            canvas.drawRoundRect(
                RectF(hLeft, headerTop, hRight, headerTop + headerHeight),
                12f, 12f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.headerRowBg }
            )
            canvas.drawRoundRect(
                RectF(hLeft, headerTop, hRight, headerTop + headerHeight),
                12f, 12f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = scheme.borderGoldMuted
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f
                }
            )

            val xDayRight = hRight - 14f
            val xImsak = hLeft + colWidth * 0.56f
            val xFajr = if (includeImsakColumn) hLeft + colWidth * 0.35f else hLeft + colWidth * 0.45f
            val xMaghrib = if (includeImsakColumn) hLeft + colWidth * 0.14f else hLeft + colWidth * 0.18f

            val hb = headerTop + 30f
            canvas.drawText("اليوم", hRight - 68f, hb, colHeaderPaint)
            if (includeImsakColumn) {
                canvas.drawText("الإمساك", xImsak, hb, colHeaderPaint)
            }
            canvas.drawText("الفجر", xFajr, hb, colHeaderPaint)
            canvas.drawText(if (isRamadan) "الإفطار" else "المغرب", xMaghrib, hb, colHeaderPaint)

            halfRows.forEachIndexed { idx, row ->
                val top = rowStartY + idx * rowHeight
                val bottom = top + rowHeight
                val rowRect = RectF(hLeft, top + 2f, hRight, bottom - 2f)

                when {
                    row.isOddLastTen -> canvas.drawRoundRect(rowRect, 8f, 8f, oddPaint)
                    idx % 2 == 0 -> canvas.drawRoundRect(rowRect, 8f, 8f, altPaint)
                }

                dayPaint.color = if (row.isOddLastTen) scheme.accentPrimary else scheme.textPrimary
                val dayTitle = if (row.isOddLastTen) "★ ${row.dayNumber} رمضان" else "${row.dayNumber} $shortMonthAr"
                canvas.drawText(dayTitle, xDayRight, top + 26f, dayPaint)
                canvas.drawText(row.gregorianDateAr, xDayRight, top + 47f, gregPaint)

                val timeBase = top + 36f
                val shortImsak = stripPeriod(row.imsakTimeAr)
                val shortFajr = stripPeriod(row.fajrTimeAr)
                val shortMaghrib = stripPeriod(row.maghribTimeAr)
                if (includeImsakColumn) {
                    canvas.drawText(shortImsak, xImsak, timeBase, imsakPaint)
                }
                canvas.drawText(shortFajr, xFajr, timeBase, fajrPaint)
                canvas.drawText(shortMaghrib, xMaghrib, timeBase, maghribPaint)

                if (idx < halfRows.size - 1) {
                    canvas.drawLine(hLeft + 10f, bottom, hRight - 10f, bottom, dividerPaint)
                }
            }
        }
    }

    // =========================================================================
    // 2. SACRED MONTHS CALENDAR & MILESTONES POSTER (الأشهر الحرم)
    // =========================================================================
    fun renderSacredMonthsPosterBitmap(
        context: Context,
        cityNameAr: String,
        bundle: SacredMonthsPosterBundle,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE,
        scaleFactor: Float = 2f
    ): Bitmap {
        val width = format.widthPx
        val height = format.heightPx
        val safeScale = scaleFactor.coerceIn(1f, 2.5f)
        val bitmap = Bitmap.createBitmap(
            (width * safeScale).toInt(),
            (height * safeScale).toInt(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        canvas.scale(safeScale, safeScale)
        val scheme = resolveScheme(theme)
        val (amiriTypeface, cairoTypeface) = loadTypefaces(context)

        drawPosterBackdropAndFrame(canvas, width, height, scheme)

        // Header Title
        val titlePaint = createCrispTextPaint().apply {
            color = scheme.textPrimary
            textSize = 44f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تقويم وإمساكية الأشهر الحرم • ${bundle.hijriYear} هـ", width / 2f, 162f, titlePaint)

        // Quranic Ayah Subtitle
        val ayahPaint = createCrispTextPaint().apply {
            color = scheme.accentPrimary
            textSize = 27f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("﴿مِنْهَا أَرْبَعَةٌ حُرُمٌ ذَٰلِكَ الدِّينُ الْقَيِّمُ فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾", width / 2f, 206f, ayahPaint)

        drawPillBadge(
            canvas = canvas,
            centerX = width / 2f,
            topY = 224f,
            halfWidth = 370f,
            height = 44f,
            text = "مدينة $cityNameAr • ذو القعدة • ذو الحجة • المحرّم • رجب",
            scheme = scheme,
            cairoTypeface = cairoTypeface,
            textSizePx = 21f
        )

        val margin = 56f
        val contentWidth = width - margin * 2

        if (format == SocialPosterFormat.STORY_9_16) {
            // Vertical 4 luxury cards for the 4 Sacred Months + Milestones box below
            var cursorY = 296f
            val cardHeight = 250f
            val cardGap = 20f

            bundle.months.take(4).forEachIndexed { idx, m ->
                val rect = RectF(margin, cursorY, width - margin, cursorY + cardHeight)
                drawSacredMonthPosterCard(
                    canvas = canvas,
                    rect = rect,
                    indexNum = idx + 1,
                    month = m,
                    scheme = scheme,
                    amiriTypeface = amiriTypeface,
                    cairoTypeface = cairoTypeface,
                    compact = false
                )
                cursorY += cardHeight + cardGap
            }

            // Milestones Section (4 top fasting dates with exact Gregorian calendar)
            val mileTop = cursorY + 14f
            val mileBottom = height - 156f
            drawSacredMilestonesSection(
                canvas = canvas,
                rect = RectF(margin, mileTop, width - margin, mileBottom),
                bundle = bundle,
                scheme = scheme,
                cairoTypeface = cairoTypeface,
                compact = false
            )
        } else {
            // 4:5 Social Post: Clean 2x2 grid for the 4 Sacred Months + Milestones strip below
            val gridGap = 18f
            val cardW = (contentWidth - gridGap) / 2f
            val cardH = 310f
            val startY = 294f

            bundle.months.take(4).forEachIndexed { idx, m ->
                val row = idx / 2
                // RTL placement: even indices on right, odd on left
                val colRight = (idx % 2 == 0)
                val left = if (colRight) margin + cardW + gridGap else margin
                val top = startY + row * (cardH + gridGap)
                drawSacredMonthPosterCard(
                    canvas = canvas,
                    rect = RectF(left, top, left + cardW, top + cardH),
                    indexNum = idx + 1,
                    month = m,
                    scheme = scheme,
                    amiriTypeface = amiriTypeface,
                    cairoTypeface = cairoTypeface,
                    compact = true
                )
            }

            val mileTop = startY + 2 * cardH + gridGap + 18f
            val mileBottom = height - 144f
            drawSacredMilestonesSection(
                canvas = canvas,
                rect = RectF(margin, mileTop, width - margin, mileBottom),
                bundle = bundle,
                scheme = scheme,
                cairoTypeface = cairoTypeface,
                compact = true
            )
        }

        drawFooterSignature(
            canvas = canvas,
            width = width,
            height = height,
            scheme = scheme,
            amiriTypeface = amiriTypeface,
            cairoTypeface = cairoTypeface,
            duaLine = "اللهم بارك لنا في الأشهر الحرم وتقبّل منا الصيام والقيام وصالح الأعمال"
        )

        return bitmap
    }

    private fun drawSacredMonthPosterCard(
        canvas: Canvas,
        rect: RectF,
        indexNum: Int,
        month: com.example.data.SacredMonthPosterEntry,
        scheme: PosterColorScheme,
        amiriTypeface: Typeface,
        cairoTypeface: Typeface,
        compact: Boolean
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (month.isCurrentMonth) scheme.cardHighlightBg else scheme.cardBg
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (month.isCurrentMonth) scheme.borderGold else scheme.borderGoldMuted
            style = Paint.Style.STROKE
            strokeWidth = if (month.isCurrentMonth) 2.8f else 1.5f
        }
        canvas.drawRoundRect(rect, 24f, 24f, bgPaint)
        canvas.drawRoundRect(rect, 24f, 24f, strokePaint)

        // Right-aligned ordinal golden circle badge
        val badgeRadius = if (compact) 22f else 26f
        val badgeCx = rect.right - 38f
        val badgeCy = rect.top + 44f
        canvas.drawCircle(badgeCx, badgeCy, badgeRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.borderGold })
        val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#08192E")
            textSize = if (compact) 22f else 26f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$indexNum", badgeCx, badgeCy + 8f, numPaint)

        // Month Name & Hijri Year
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.textPrimary
            textSize = if (compact) 31f else 36f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val titleRightX = badgeCx - badgeRadius - 14f
        canvas.drawText("شهر ${month.nameAr} (${month.hijriYear} هـ)", titleRightX, rect.top + 52f, namePaint)

        // Badge / Current Month Pill on left
        if (month.isCurrentMonth) {
            val tagRect = RectF(rect.left + 18f, rect.top + 22f, rect.left + 132f, rect.top + 54f)
            canvas.drawRoundRect(tagRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.borderGold })
            val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#08192E")
                textSize = 16f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("الشهر الحالي", tagRect.centerX(), tagRect.top + 22f, tagPaint)
        } else if (!compact) {
            val subBadgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.accentPrimary
                textSize = 20f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(month.badgeAr, rect.left + 24f, rect.top + 50f, subBadgePaint)
        }

        val innerRightX = rect.right - 26f
        val dividerY = rect.top + if (compact) 78f else 84f
        canvas.drawLine(
            rect.left + 22f,
            dividerY,
            rect.right - 22f,
            dividerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.dividerColor; strokeWidth = 1.4f }
        )

        // Gregorian Range Highlight
        val gregLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.accentSecondary
            textSize = if (compact) 20f else 23.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("الميلادي: ${month.gregorianRangeAr}", innerRightX, dividerY + if (compact) 38f else 42f, gregLabelPaint)

        // Key Fasting Days
        val fastingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.accentPrimary
            textSize = if (compact) 18.5f else 22f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("أبرز الصيام: ${month.keyFastingDaysAr}", innerRightX, dividerY + if (compact) 80f else 88f, fastingPaint)

        // Virtue / Spiritual Focus
        val virtuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.textSecondary
            textSize = if (compact) 18f else 21.5f
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        val virtueLine = if (compact) month.badgeAr else month.virtueShortAr
        canvas.drawText(virtueLine, innerRightX, dividerY + if (compact) 122f else 132f, virtuePaint)

        if (compact) {
            val detailPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.textPrimary
                textSize = 17f
                typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(month.virtueShortAr, innerRightX, dividerY + 162f, detailPaint)
        }
    }

    private fun drawSacredMilestonesSection(
        canvas: Canvas,
        rect: RectF,
        bundle: SacredMonthsPosterBundle,
        scheme: PosterColorScheme,
        cairoTypeface: Typeface,
        compact: Boolean
    ) {
        canvas.drawRoundRect(
            rect,
            22f, 22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = scheme.headerRowBg }
        )
        canvas.drawRoundRect(
            rect,
            22f, 22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.borderGold
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
        )

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5DF9B")
            textSize = if (compact) 22f else 25f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("مواعيد أعظم أيام الصيام في الأشهر الحرم (هجرياً وميلادياً)", rect.centerX(), rect.top + if (compact) 36f else 44f, headerPaint)

        val innerPad = 20f
        val gap = 14f
        val startY = rect.top + if (compact) 54f else 66f
        val tileW = (rect.width() - innerPad * 2 - gap) / 2f
        val tileH = ((rect.bottom - startY - innerPad - gap) / 2f).coerceAtLeast(62f)

        val tileBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (compact) 18.5f else 22f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5EEAD4")
            textSize = if (compact) 16.5f else 19.5f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val hijriPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5DF9B")
            textSize = if (compact) 15.5f else 18f
            typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }

        bundle.keyMilestones.take(4).forEachIndexed { idx, m ->
            val r = idx / 2
            val isRightCol = (idx % 2 == 0)
            val tLeft = if (isRightCol) rect.left + innerPad + tileW + gap else rect.left + innerPad
            val tTop = startY + r * (tileH + gap)
            val tRect = RectF(tLeft, tTop, tLeft + tileW, tTop + tileH)
            canvas.drawRoundRect(tRect, 14f, 14f, tileBgPaint)

            canvas.drawText(m.titleAr, tRect.right - 16f, tTop + tileH * 0.42f, titlePaint)
            canvas.drawText(m.hijriDateAr, tRect.left + 14f, tTop + tileH * 0.42f, hijriPaint)
            canvas.drawText("${m.weekdayAr} • ${m.gregorianDateAr}", tRect.right - 16f, tTop + tileH * 0.80f, datePaint)
        }
    }

    // =========================================================================
    // 3. SHARE & GALLERY SAVE HELPERS (UNIFIED FOR ALL POSTERS)
    // =========================================================================
    fun sharePosterBitmap(
        context: Context,
        bitmap: Bitmap,
        cacheFileName: String,
        shareCaptionAr: String,
        chooserTitleAr: String
    ) {
        try {
            val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val file = File(cacheDir, cacheFileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = android.content.ClipData.newUri(context.contentResolver, "poster_image", uri)
                putExtra(Intent.EXTRA_TEXT, AppShareHelper.appendDownloadLinkToCaption(shareCaptionAr, isArabic = true))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitleAr)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Throwable) {
            e.printStackTrace()
            Toast.makeText(context, "تعذّر تجهيز الصورة للمشاركة", Toast.LENGTH_SHORT).show()
        }
    }

    fun savePosterBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String,
        successToastAr: String
    ): Boolean {
        return try {
            val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MuezzinOmar")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            } else {
                val picturesDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "MuezzinOmar"
                ).apply { mkdirs() }
                val outFile = File(picturesDir, fileName)
                FileOutputStream(outFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
            Toast.makeText(context, successToastAr, Toast.LENGTH_SHORT).show()
            true
        } catch (e: Throwable) {
            e.printStackTrace()
            Toast.makeText(context, "تعذّر حفظ الصورة في معرض الصور", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun shareImsakiyaImage(
        context: Context,
        cityNameAr: String,
        hijriYear: Int,
        imsakOffsetMinutes: Int,
        rows: List<ImsakiyaExportRow>,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE
    ) {
        val bitmap = renderImsakiyaBitmap(context, cityNameAr, hijriYear, imsakOffsetMinutes, rows, format, theme)
        sharePosterBitmap(
            context = context,
            bitmap = bitmap,
            cacheFileName = "imsakiya_ramadan_${hijriYear}_${format.name.lowercase()}.png",
            shareCaptionAr = "إمساكية شهر رمضان المبارك $hijriYear هـ — مدينة $cityNameAr (بالتقويم الهجري والميلادي) • من تطبيق مؤذن عمر 🌙",
            chooserTitleAr = "مشاركة إمساكية رمضان كصورة"
        )
        bitmap.recycle()
    }

    fun saveImsakiyaToGallery(
        context: Context,
        cityNameAr: String,
        hijriYear: Int,
        imsakOffsetMinutes: Int,
        rows: List<ImsakiyaExportRow>,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE
    ) {
        val bitmap = renderImsakiyaBitmap(context, cityNameAr, hijriYear, imsakOffsetMinutes, rows, format, theme)
        savePosterBitmapToGallery(
            context = context,
            bitmap = bitmap,
            fileNamePrefix = "MuezzinOmar_Imsakiya_${hijriYear}",
            successToastAr = "تم حفظ إمساكية رمضان في معرض الصور ✓"
        )
        bitmap.recycle()
    }

    fun shareSacredMonthsPoster(
        context: Context,
        cityNameAr: String,
        bundle: SacredMonthsPosterBundle,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE
    ) {
        val bitmap = renderSacredMonthsPosterBitmap(context, cityNameAr, bundle, format, theme)
        sharePosterBitmap(
            context = context,
            bitmap = bitmap,
            cacheFileName = "sacred_months_${bundle.hijriYear}_${format.name.lowercase()}.png",
            shareCaptionAr = "تقويم وإمساكية الأشهر الحرم ${bundle.hijriYear} هـ (ذو القعدة، ذو الحجة، المحرّم، رجب) بالتقويم الهجري والميلادي • من تطبيق مؤذن عمر ✨",
            chooserTitleAr = "مشاركة تقويم الأشهر الحرم كصورة"
        )
        bitmap.recycle()
    }

    fun saveSacredMonthsPosterToGallery(
        context: Context,
        cityNameAr: String,
        bundle: SacredMonthsPosterBundle,
        format: SocialPosterFormat = SocialPosterFormat.STORY_9_16,
        theme: SocialPosterTheme = SocialPosterTheme.MIDNIGHT_SAPPHIRE
    ) {
        val bitmap = renderSacredMonthsPosterBitmap(context, cityNameAr, bundle, format, theme)
        savePosterBitmapToGallery(
            context = context,
            bitmap = bitmap,
            fileNamePrefix = "MuezzinOmar_SacredMonths_${bundle.hijriYear}",
            successToastAr = "تم حفظ تقويم الأشهر الحرم في معرض الصور ✓"
        )
        bitmap.recycle()
    }
}
