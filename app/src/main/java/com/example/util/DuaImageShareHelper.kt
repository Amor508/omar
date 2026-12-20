package com.example.util

import android.content.ClipData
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
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.style.ReplacementSpan
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.cos
import kotlin.math.sin

enum class CardTheme(
    val titleAr: String,
    val titleEn: String,
    val bgColors: IntArray,
    val goldColor: Int,
    val goldLightColor: Int,
    val textColor: Int,
    val sourceColor: Int,
    val watermarkColor: Int,
    val glowColor: Int,
    val badgeBgColor: Int,
    val plaqueBgColor: Int,
    val plaqueBorderColor: Int,
    val isLightTheme: Boolean = false
) {
    EMERALD_ROYAL(
        "الزمرد الملكي", "Royal Emerald",
        intArrayOf(
            Color.parseColor("#01110A"),
            Color.parseColor("#05291C"),
            Color.parseColor("#0A3D2C"),
            Color.parseColor("#05291C"),
            Color.parseColor("#01110A")
        ),
        Color.parseColor("#D4AF37"),
        Color.parseColor("#FFE485"),
        Color.parseColor("#FFFDF5"),
        Color.parseColor("#A7F3D0"),
        Color.parseColor("#16D4AF37"),
        Color.parseColor("#0F4F39"),
        Color.parseColor("#2EEAB308"),
        Color.parseColor("#55031810"),
        Color.parseColor("#88D4AF37"),
        isLightTheme = false
    ),
    ROYAL_PARCHMENT(
        "الرقّ الملكي الفاخر", "Royal Parchment",
        intArrayOf(
            Color.parseColor("#F5EFE0"),
            Color.parseColor("#FBF8F1"),
            Color.parseColor("#FFFDF9"),
            Color.parseColor("#F9F4E8"),
            Color.parseColor("#EFE6D1")
        ),
        Color.parseColor("#9A7117"),
        Color.parseColor("#78550B"),
        Color.parseColor("#14261D"),
        Color.parseColor("#0E5438"),
        Color.parseColor("#149A7117"),
        Color.parseColor("#FFF9E6"),
        Color.parseColor("#1F9A7117"),
        Color.parseColor("#CCFDFBF5"),
        Color.parseColor("#999A7117"),
        isLightTheme = true
    ),
    MIDNIGHT_BLUE(
        "الكحلي السماوي", "Midnight Sapphire",
        intArrayOf(
            Color.parseColor("#020814"),
            Color.parseColor("#071B38"),
            Color.parseColor("#0E3161"),
            Color.parseColor("#071B38"),
            Color.parseColor("#020814")
        ),
        Color.parseColor("#F5D061"),
        Color.parseColor("#FFF0A8"),
        Color.parseColor("#F8FAFC"),
        Color.parseColor("#BAE6FD"),
        Color.parseColor("#16F5D061"),
        Color.parseColor("#153B75"),
        Color.parseColor("#29F5D061"),
        Color.parseColor("#55041024"),
        Color.parseColor("#88F5D061"),
        isLightTheme = false
    ),
    NOBLE_ONYX(
        "الأسود المذهب", "Noble Onyx",
        intArrayOf(
            Color.parseColor("#050507"),
            Color.parseColor("#12131A"),
            Color.parseColor("#1C1E28"),
            Color.parseColor("#12131A"),
            Color.parseColor("#050507")
        ),
        Color.parseColor("#FFDF6D"),
        Color.parseColor("#FFF2B8"),
        Color.parseColor("#FFFDF7"),
        Color.parseColor("#FDE68A"),
        Color.parseColor("#18FFDF6D"),
        Color.parseColor("#2D2B24"),
        Color.parseColor("#29FFDF6D"),
        Color.parseColor("#660A0B0F"),
        Color.parseColor("#88FFDF6D"),
        isLightTheme = false
    ),
    WARM_AMBER(
        "الكهرمان الأندلسي", "Andalusian Amber",
        intArrayOf(
            Color.parseColor("#140804"),
            Color.parseColor("#2A1408"),
            Color.parseColor("#42200E"),
            Color.parseColor("#2A1408"),
            Color.parseColor("#140804")
        ),
        Color.parseColor("#FBBF24"),
        Color.parseColor("#FDE68A"),
        Color.parseColor("#FFFBEB"),
        Color.parseColor("#FED7AA"),
        Color.parseColor("#16FBBF24"),
        Color.parseColor("#5A2F17"),
        Color.parseColor("#29FBBF24"),
        Color.parseColor("#551A0A04"),
        Color.parseColor("#88FBBF24"),
        isLightTheme = false
    )
}

/**
 * Each classical Arabic font has different intrinsic ascent/descent padding for harakat.
 * `baseLineMultiplier` normalizes them so lines sit close and harmoniously together without large vertical gaps.
 */
enum class CardFont(
    val titleAr: String,
    val fontResId: Int?,
    val baseLineMultiplier: Float,
    val sizeCompensation: Float
) {
    UTHMANI_MADINAH("مصحف المدينة العثماني", R.font.madinah_uthmani_hafs, baseLineMultiplier = 0.80f, sizeCompensation = 1.02f),
    AMIRI_QURAN("خط المصحف الشريف", R.font.amiri_quran, baseLineMultiplier = 0.76f, sizeCompensation = 1.08f),
    AMIRI("خط الحديث الشريف", R.font.amiri, baseLineMultiplier = 0.84f, sizeCompensation = 1.04f),
    SCHEHERAZADE("خط النسخ (شهرزاد)", R.font.scheherazade_new, baseLineMultiplier = 0.85f, sizeCompensation = 1.08f),
    CAIRO("الخط المعاصر (القاهرة)", R.font.cairo, baseLineMultiplier = 1.06f, sizeCompensation = 0.92f)
}

object DuaImageShareHelper {

    fun shareDuaAsImage(
        context: Context,
        title: String,
        arabicText: String,
        sourceOrVirtue: String = "",
        translation: String = "",
        theme: CardTheme = CardTheme.MIDNIGHT_BLUE,
        font: CardFont = CardFont.AMIRI_QURAN,
        showBismillah: Boolean = true,
        showFrame: Boolean = true,
        fontScale: Float = 1.0f,
        lineSpacingScale: Float = 1.0f
    ) {
        try {
            val bitmap = generateDuaCardBitmap(
                context = context,
                title = title,
                arabicText = arabicText,
                sourceOrVirtue = sourceOrVirtue,
                translation = translation,
                theme = theme,
                font = font,
                showBismillah = showBismillah,
                showFrame = showFrame,
                fontScale = fontScale,
                lineSpacingScale = lineSpacingScale
            )

            val sharedFolder = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val imageFile = File(sharedFolder, "omar_card_${System.currentTimeMillis()}.png")

            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                clipData = ClipData.newUri(context.contentResolver, "dua_image", contentUri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    AppShareHelper.buildCardShareCaption(
                        mainText = "«${cleanHadithText(arabicText)}»",
                        source = sourceOrVirtue,
                        isArabic = true
                    )
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "مشاركة بطاقة الحديث والذكر")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "تعذر إنشاء الصورة، جاري المشاركة كنص...", Toast.LENGTH_SHORT).show()
            shareDuaAsText(context, arabicText, sourceOrVirtue)
        }
    }

    fun saveDuaCardToGallery(context: Context, bitmap: Bitmap): Boolean {
        return try {
            val filename = "Omar_Card_${System.currentTimeMillis()}.png"
            val outputStream: OutputStream?
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MuezzinOmar")
                }
                val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                outputStream = imageUri?.let { resolver.openOutputStream(it) }
            } else {
                @Suppress("DEPRECATION")
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString() + "/MuezzinOmar"
                val fileDir = File(imagesDir).apply { mkdirs() }
                val file = File(fileDir, filename)
                outputStream = FileOutputStream(file)
            }
            outputStream?.use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun shareDuaAsText(
        context: Context,
        arabicText: String,
        sourceOrVirtue: String = ""
    ) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            val textToShare = buildString {
                append("«${cleanHadithText(arabicText)}»\n")
                if (sourceOrVirtue.isNotEmpty()) {
                    append("\nالمصدر / الفضل: $sourceOrVirtue\n")
                }
                append("\n— مُؤَذِّنُ عُمَرْ • مواقيت الصلاة والقرآن والأذكار 🕌\n📲 حمّل التطبيق الآن:\n${AppShareHelper.DEFAULT_DOWNLOAD_URL}")
            }
            putExtra(Intent.EXTRA_TEXT, textToShare)
        }
        val chooser = Intent.createChooser(shareIntent, "مشاركة الذكر")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Normalizes Hadith/Dua/Ayah text while preserving intentional paragraph breaks
     * so Quranic verses stay on their own dedicated lines and verse numbers stay at the end of the verse.
     */
    private fun cleanHadithText(raw: String): String {
        return raw.trim()
            .replace(Regex("[ \\t]*\\n+[ \\t]*"), "\n")
            .replace(Regex("[ \\t]{2,}"), " ")
    }

    /**
     * Converts Western digits (0-9) to Eastern Arabic-Indic digits (٠-٩).
     */
    fun toArabicDigits(input: String): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arabicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Generates a high-resolution, illuminated Islamic Hadith/Dua/Quran manuscript card bitmap.
     * Features tight, harmonious Arabic line spacing, an ornate inner medallion plaque,
     * authentic inline golden Quranic Ayah number rosettes, wrapped narrator/virtue box,
     * architectural Mihrab arch, and geometric girih watermarks.
     */
    fun generateDuaCardBitmap(
        context: Context,
        title: String,
        arabicText: String,
        sourceOrVirtue: String = "",
        translation: String = "",
        theme: CardTheme = CardTheme.MIDNIGHT_BLUE,
        font: CardFont = CardFont.AMIRI_QURAN,
        showBismillah: Boolean = true,
        showFrame: Boolean = true,
        fontScale: Float = 1.0f,
        lineSpacingScale: Float = 1.0f
    ): Bitmap {
        val width = 1080
        // Inner plaque geometry
        val plaqueHorizontalMargin = 88f
        val plaqueWidth = width - (plaqueHorizontalMargin * 2)
        val plaqueInnerPaddingH = 54f
        val textWidth = (plaqueWidth - (plaqueInnerPaddingH * 2)).toInt()

        // Resolve Authentic Typefaces
        val primaryTypeface = try {
            font.fontResId?.let { ResourcesCompat.getFont(context, it) }
                ?: Typeface.create(Typeface.SERIF, Typeface.BOLD)
        } catch (_: Exception) {
            Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        val cairoTypeface = try {
            ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }

        val normalizedRaw = cleanHadithText(arabicText)
        val normalizedArabic = if (font == CardFont.UTHMANI_MADINAH) {
            com.example.data.QuranOfflineRepository.formatUthmaniForFont(normalizedRaw, "uthmani")
        } else {
            normalizedRaw
        }

        // 1. DYNAMIC TYPOGRAPHY SCALING BASED ON TEXT LENGTH + FONT COMPENSATION + USER SCALE
        val baseSize = when {
            normalizedArabic.length > 420 -> 36f
            normalizedArabic.length > 280 -> 41f
            normalizedArabic.length > 170 -> 46f
            normalizedArabic.length > 85 -> 52f
            else -> 58f
        }
        val mainTextSize = (baseSize * font.sizeCompensation * fontScale).coerceIn(30f, 72f)

        val textShadowColor = if (theme.isLightTheme) {
            Color.argb(35, 154, 113, 23)
        } else {
            Color.argb(175, 0, 0, 0)
        }

        val arabicPaint = TextPaint().apply {
            color = theme.textColor
            textSize = mainTextSize
            isAntiAlias = true
            isSubpixelText = true
            isDither = true
            typeface = primaryTypeface
            setShadowLayer(if (theme.isLightTheme) 3f else 8f, 0f, 3f, textShadowColor)
        }

        val formattedArabicSpannable = prepareArabicSpannable(
            normalizedArabic = normalizedArabic,
            sourceOrVirtue = sourceOrVirtue,
            title = title,
            theme = theme,
            cairoTypeface = cairoTypeface
        )

        // Tight, balanced line multiplier calibrated for each Arabic font's internal metrics
        val effectiveLineMultiplier = (font.baseLineMultiplier * lineSpacingScale).coerceIn(0.68f, 1.25f)

        val arabicLayout = buildStaticLayout(
            text = formattedArabicSpannable,
            paint = arabicPaint,
            width = textWidth,
            lineMultiplier = effectiveLineMultiplier,
            extraSpacing = 0f,
            isRtl = true
        )

        // Pre-calculate wrapped Source / Virtue layout (fixes single-line clipping and formats nicely in RTL)
        val rawCleanSource = sourceOrVirtue.trim().replace(Regex("\\s*\\n+\\s*"), " • ")
        val cleanSource = if (rawCleanSource.any { it in '\u0600'..'\u06FF' }) {
            toArabicDigits(rawCleanSource)
        } else {
            rawCleanSource
        }
        val sourceLayout = if (cleanSource.isNotEmpty()) {
            val sourcePaint = TextPaint().apply {
                color = theme.sourceColor
                textSize = 25f
                isAntiAlias = true
                typeface = cairoTypeface
                if (!theme.isLightTheme) {
                    setShadowLayer(5f, 0f, 2f, Color.argb(150, 0, 0, 0))
                }
            }
            buildStaticLayout(
                text = "\u200F«\u00A0$cleanSource\u00A0»\u200F",
                paint = sourcePaint,
                width = textWidth - 24,
                lineMultiplier = 1.05f,
                extraSpacing = 0f,
                isRtl = true
            )
        } else null

        // Translation layout pre-calculation (if enabled/present)
        val transLayout = if (translation.isNotBlank()) {
            val transPaint = TextPaint().apply {
                color = if (theme.isLightTheme) Color.parseColor("#475569") else Color.parseColor("#CBD5E1")
                textSize = 24f
                isAntiAlias = true
                typeface = cairoTypeface
            }
            buildStaticLayout(
                text = translation.trim(),
                paint = transPaint,
                width = textWidth - 20,
                lineMultiplier = 1.12f,
                extraSpacing = 0f,
                isRtl = false
            )
        } else null

        // 2. DYNAMIC CARD & PLAQUE HEIGHT CALCULATION
        val bismillahHeight = if (showBismillah) 66f else 0f
        val plaqueTopOrnamentSpace = if (title.isNotEmpty()) 58f else 36f
        val textHeight = arabicLayout.height.toFloat()
        val sourceSectionHeight = if (sourceLayout != null) (sourceLayout.height + 58f) else 0f
        val transSectionHeight = if (transLayout != null) (transLayout.height + 36f) else 0f
        val plaqueBottomSpace = 44f

        val plaqueHeight = plaqueTopOrnamentSpace + textHeight + sourceSectionHeight + transSectionHeight + plaqueBottomSpace
        val totalContentHeight = bismillahHeight + plaqueHeight + 30f

        val cardHeight = if (totalContentHeight + 250f > 1350f) {
            (totalContentHeight + 260f).toInt().coerceIn(1350, 2100)
        } else {
            1350 // Standard 4:5 Instagram / WhatsApp Portrait Card
        }

        val bitmap = Bitmap.createBitmap(width, cardHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 3. BASE BACKGROUND LAYER & MULTI-STOP VERTICAL GRADIENT
        canvas.drawColor(theme.bgColors[0])
        val bgPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
            shader = LinearGradient(
                0f, 0f, 0f, cardHeight.toFloat(),
                theme.bgColors,
                floatArrayOf(0f, 0.22f, 0.50f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), cardHeight.toFloat(), bgPaint)

        // 4. RADIANT CENTRAL AMBIENT GLOW
        val glowPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
            shader = RadialGradient(
                width / 2f, cardHeight * 0.48f,
                width * 0.62f,
                intArrayOf(theme.glowColor, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), cardHeight.toFloat(), glowPaint)

        // 5. ISLAMIC STAR GEOMETRIC WATERMARK (Subtle decorative girih)
        drawIslamicStarMandala(canvas, width, cardHeight, theme.watermarkColor)

        // 6. ARCHITECTURAL MIHRAB & GOLD OUTER FRAMING
        if (showFrame) {
            drawMihrabFraming(canvas, width.toFloat(), cardHeight.toFloat(), theme.goldColor, theme.goldLightColor)
        }

        // 7. VERTICAL CENTERING OF CONTENT
        val innerTopMargin = 84f
        val footerY = cardHeight - 76f
        val availableSpace = (footerY - 48f) - innerTopMargin
        val startY = innerTopMargin + ((availableSpace - totalContentHeight) / 2f).coerceAtLeast(28f)
        var currentY = startY

        // 8. BISMILLAH HEADER
        if (showBismillah) {
            val bismillahPaint = TextPaint().apply {
                color = theme.goldLightColor
                textSize = 40f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = primaryTypeface
                if (!theme.isLightTheme) {
                    setShadowLayer(8f, 0f, 3f, Color.argb(160, 0, 0, 0))
                }
            }
            canvas.drawText(
                "— بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ —",
                width / 2f,
                currentY + 34f,
                bismillahPaint
            )
            currentY += bismillahHeight
        }

        // 9. ILLUMINATED HADITH PLAQUE (اللوحة المذهّبة للحديث الشريف)
        val plaqueTop = currentY + (if (title.isNotEmpty()) 18f else 0f)
        val plaqueBottom = plaqueTop + plaqueHeight
        val plaqueRect = RectF(
            plaqueHorizontalMargin,
            plaqueTop,
            width - plaqueHorizontalMargin,
            plaqueBottom
        )

        drawHadithRoyalPlaque(
            canvas = canvas,
            rect = plaqueRect,
            theme = theme
        )

        // 10. FLOATING TOP RIBBON BADGE FOR CATEGORY / TITLE ON PLAQUE BORDER
        if (title.isNotEmpty()) {
            val titleTextPaint = TextPaint().apply {
                color = if (theme.isLightTheme) Color.parseColor("#FFFFFF") else theme.goldLightColor
                textSize = 25f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = cairoTypeface
            }
            val ribbonText = title.trim()
            val measuredTitleWidth = titleTextPaint.measureText(ribbonText) + 76f
            val badgeWidth = measuredTitleWidth.coerceIn(320f, plaqueWidth - 80f)
            val badgeHeight = 50f
            val badgeRect = RectF(
                (width - badgeWidth) / 2f,
                plaqueTop - (badgeHeight / 2f),
                (width + badgeWidth) / 2f,
                plaqueTop + (badgeHeight / 2f)
            )

            // Solid backdrop behind ribbon so border line doesn't bleed through
            val badgeBackdropPaint = Paint().apply {
                color = if (theme.isLightTheme) theme.goldColor else theme.bgColors[1]
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawRoundRect(badgeRect, 25f, 25f, badgeBackdropPaint)

            val badgeFillPaint = Paint().apply {
                color = theme.badgeBgColor
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawRoundRect(badgeRect, 25f, 25f, badgeFillPaint)

            val badgeOutlinePaint = Paint().apply {
                color = theme.goldColor
                style = Paint.Style.STROKE
                strokeWidth = 2.4f
                isAntiAlias = true
            }
            canvas.drawRoundRect(badgeRect, 25f, 25f, badgeOutlinePaint)

            canvas.drawText(ribbonText, width / 2f, badgeRect.centerY() + 9f, titleTextPaint)
        }

        // 11. MAIN HADITH / DUA CALLIGRAPHY INSIDE THE PLAQUE
        var innerY = plaqueTop + plaqueTopOrnamentSpace
        canvas.save()
        canvas.translate(plaqueHorizontalMargin + plaqueInnerPaddingH, innerY)
        arabicLayout.draw(canvas)
        canvas.restore()

        innerY += textHeight

        // 12. SOURCE / NARRATOR / VIRTUE BOX INSIDE THE PLAQUE
        if (sourceLayout != null) {
            innerY += 22f
            drawSubtlePlaqueDivider(canvas, width / 2f, innerY, plaqueWidth * 0.55f, theme.goldColor)
            innerY += 20f

            // Subtle pill box around narrator/virtue
            val sourceBoxPaddingH = 36f
            val sourceBoxRect = RectF(
                plaqueHorizontalMargin + sourceBoxPaddingH,
                innerY - 10f,
                width - plaqueHorizontalMargin - sourceBoxPaddingH,
                innerY + sourceLayout.height + 14f
            )
            val sourceBoxPaint = Paint().apply {
                color = if (theme.isLightTheme) Color.parseColor("#140E5438") else Color.parseColor("#1FFFFFFF")
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawRoundRect(sourceBoxRect, 18f, 18f, sourceBoxPaint)

            canvas.save()
            canvas.translate((width - sourceLayout.width) / 2f, innerY)
            sourceLayout.draw(canvas)
            canvas.restore()

            innerY += sourceLayout.height + 16f
        }

        // 13. TRANSLATION (IF PRESENT)
        if (transLayout != null) {
            innerY += 20f
            canvas.save()
            canvas.translate((width - transLayout.width) / 2f, innerY)
            transLayout.draw(canvas)
            canvas.restore()
        }

        // 14. LOWER ORNAMENT & APP SIGNATURE ANCHORED AT BOTTOM
        drawOrnamentalDivider(canvas, width / 2f, footerY - 34f, theme.goldColor, theme.goldLightColor)

        val footerPaint = TextPaint().apply {
            color = theme.goldLightColor
            textSize = 23f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = cairoTypeface
            if (!theme.isLightTheme) {
                setShadowLayer(6f, 0f, 2f, Color.argb(170, 0, 0, 0))
            }
        }
        canvas.drawText(
            "مُؤَذِّنُ عُمَرْ • مواقيت الصلاة والقرآن الكريم والأذكار 🕌",
            width / 2f,
            footerY,
            footerPaint
        )

        return bitmap
    }

    private fun buildStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        lineMultiplier: Float,
        extraSpacing: Float,
        isRtl: Boolean = true
    ): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(
                    if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
                )
                .setLineSpacing(extraSpacing, lineMultiplier)
                .setIncludePad(false)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(
                text,
                paint,
                width.coerceAtLeast(100),
                Layout.Alignment.ALIGN_CENTER,
                lineMultiplier,
                extraSpacing,
                false
            )
        }
    }

    /**
     * Prepares the Arabic text as a SpannableStringBuilder where every Quranic verse number
     * (whether written as ۝٥, ﴿٥﴾, or extracted from the Surah reference) is rendered inside
     * an authentic golden Quranic Ayah medallion at the exact RTL end of the verse, glued to
     * the last word with a non-breaking space so it never wraps alone or flips in BiDi.
     */
    private fun prepareArabicSpannable(
        normalizedArabic: String,
        sourceOrVirtue: String,
        title: String,
        theme: CardTheme,
        cairoTypeface: Typeface
    ): CharSequence {
        val isQuranContext = normalizedArabic.contains("﴿") ||
            normalizedArabic.contains("۝") ||
            sourceOrVirtue.contains("سورة") ||
            sourceOrVirtue.contains("آية") ||
            sourceOrVirtue.contains("الآية") ||
            title.contains("آية") ||
            title.contains("سورة")

        var working = when {
            normalizedArabic.contains("﴿") ||
                normalizedArabic.contains("«") ||
                normalizedArabic.startsWith("\"") -> normalizedArabic
            isQuranContext -> "﴿ $normalizedArabic ﴾"
            else -> "« $normalizedArabic »"
        }

        // 1. If a verse number appears right AFTER a closing ﴾ (e.g. "﴿ ... ﴾ ﴿٢٨﴾"), move it inside before ﴾
        working = working.replace(
            Regex("﴾[ \\t\\u00A0\\u200F]*(?:﴿|۝|\\()[ \\t]*([٠-٩0-9]+)[ \\t]*(?:﴾|\\))?")
        ) { match ->
            " ۝${match.groupValues[1]} ﴾"
        }

        // 2. Convert any ornate brackets containing ONLY digits (e.g. "﴿٥﴾" or "﴿٢٨﴾") into "۝٥" / "۝٢٨"
        working = working.replace(
            Regex("﴿[ \\t\\u00A0\\u200F]*([٠-٩0-9]+)[ \\t\\u00A0\\u200F]*﴾")
        ) { match ->
            "۝${match.groupValues[1]}"
        }

        // 3. If this is a Quranic verse with ﴿ ... ﴾ and has no inline verse number yet, extract from sourceOrVirtue / title
        val hasInlineAyahNum = Regex("۝[ \\t]*[٠-٩0-9]+").containsMatchIn(working)
        if (!hasInlineAyahNum && working.contains("﴿") && working.contains("﴾")) {
            val combinedMeta = "$sourceOrVirtue • $title"
            val metaMatch = Regex(
                "(?:الآية|الآيتان|آية|البقرة|الرعد|الأنعام|الطلاق|آل عمران|الفرقان|الأحقاف|الحشر|طه|الشرح|الضحى|الزمر|الإسراء|ق|:|\\()[ \\t]*([٠-٩0-9]+)(?:[ \\t]*[-–][ \\t]*([٠-٩0-9]+))?"
            ).find(combinedMeta)
            val extractedNum = metaMatch?.let { m ->
                m.groupValues[2].ifEmpty { m.groupValues[1] }
            }
            if (!extractedNum.isNullOrEmpty()) {
                val firstCloseIdx = working.indexOf('﴾')
                if (firstCloseIdx > 0) {
                    working = working.substring(0, firstCloseIdx).trimEnd() +
                        " ۝$extractedNum " +
                        working.substring(firstCloseIdx)
                }
            }
        }

        // 4. Glue opening ﴿ to the first word with RLM + Non-Breaking Space so ﴿ is locked on the right
        working = working.replace(Regex("﴿[ \\t]+"), "\u200F﴿\u00A0")
        working = working.replace(Regex("[ \\t]+﴾"), "\u00A0﴾\u200F")

        // 5. Replace every ۝<digits> token with a strong RTL character (\u0640) backed by AyahNumberMedallionSpan
        val ssb = SpannableStringBuilder()
        val tokenRegex = Regex("[ \\t\\u00A0\\u200F]*۝[ \\t]*([٠-٩0-9]+)[ \\t\\u00A0\\u200F]*(﴾)?")
        var lastIndex = 0

        for (match in tokenRegex.findAll(working)) {
            if (match.range.first > lastIndex) {
                ssb.append(working.substring(lastIndex, match.range.first))
            }
            val digitsAr = toArabicDigits(match.groupValues[1])
            val hasClosingBracket = match.groupValues[2].isNotEmpty()

            // Non-breaking space glues the medallion to the last word of the Ayah so it never wraps alone
            if (ssb.isNotEmpty() && ssb[ssb.length - 1] != '\n') {
                ssb.append('\u00A0')
            }
            val spanStart = ssb.length
            // \u0640 (Arabic Tatweel) has Unicode Bidi_Class = AL (Strong RTL Arabic Letter)
            ssb.append('\u0640')
            val spanEnd = ssb.length

            ssb.setSpan(
                AyahNumberMedallionSpan(
                    digitsAr = digitsAr,
                    goldColor = theme.goldColor,
                    lightGoldColor = theme.goldLightColor,
                    numberColor = if (theme.isLightTheme) theme.textColor else theme.goldLightColor,
                    fillBgColor = theme.badgeBgColor,
                    cairoTypeface = cairoTypeface
                ),
                spanStart,
                spanEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            if (hasClosingBracket) {
                ssb.append("\u00A0﴾\u200F")
            } else {
                ssb.append('\u200F')
            }

            lastIndex = match.range.last + 1
        }

        if (lastIndex < working.length) {
            ssb.append(working.substring(lastIndex))
        }

        return ssb
    }

    /**
     * Draws an authentic, ornate 8-pointed Islamic golden Ayah rosette medallion (وسام الآية القرآنية)
     * with the Arabic-Indic verse number dead-center inside the medallion.
     */
    private class AyahNumberMedallionSpan(
        private val digitsAr: String,
        private val goldColor: Int,
        private val lightGoldColor: Int,
        private val numberColor: Int,
        private val fillBgColor: Int,
        private val cairoTypeface: Typeface
    ) : ReplacementSpan() {

        override fun getSize(
            paint: Paint,
            text: CharSequence?,
            start: Int,
            end: Int,
            fm: Paint.FontMetricsInt?
        ): Int {
            val diameter = (paint.textSize * 0.90f).coerceIn(34f, 64f)
            return (diameter + 16f).toInt()
        }

        override fun draw(
            canvas: Canvas,
            text: CharSequence?,
            start: Int,
            end: Int,
            x: Float,
            top: Int,
            y: Int,
            bottom: Int,
            paint: Paint
        ) {
            val diameter = (paint.textSize * 0.90f).coerceIn(34f, 64f)
            val radius = diameter / 2f
            val centerX = x + (diameter / 2f) + 8f
            val centerY = y + (paint.ascent() + paint.descent()) / 2f

            // 1. Subtle 8-pointed Islamic Star Rosette outer silhouette
            val starPath = Path()
            val outerR = radius * 1.04f
            val midR = radius * 0.88f
            val points = 8
            for (i in 0 until points * 2) {
                val r = if (i % 2 == 0) outerR else midR
                val angle = (i * Math.PI / points).toFloat()
                val px = centerX + r * cos(angle)
                val py = centerY + r * sin(angle)
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillBgColor
                style = Paint.Style.FILL
            }
            canvas.drawPath(starPath, fillPaint)

            val starStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = goldColor
                style = Paint.Style.STROKE
                strokeWidth = 2.0f
            }
            canvas.drawPath(starPath, starStrokePaint)

            // 2. Inner Concentric Medallion Ring
            val innerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = lightGoldColor
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
            }
            canvas.drawCircle(centerX, centerY, radius * 0.76f, innerRingPaint)

            // 3. Four Cardinal Decorative Pearls
            val pearlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = lightGoldColor
                style = Paint.Style.FILL
            }
            val pearlDist = radius * 0.96f
            canvas.drawCircle(centerX, centerY - pearlDist, 2.2f, pearlPaint)
            canvas.drawCircle(centerX, centerY + pearlDist, 2.2f, pearlPaint)
            canvas.drawCircle(centerX - pearlDist, centerY, 2.2f, pearlPaint)
            canvas.drawCircle(centerX + pearlDist, centerY, 2.2f, pearlPaint)

            // 4. Draw the Arabic-Indic Verse Number Dead-Center Inside the Medallion
            val numScale = when {
                digitsAr.length >= 3 -> 0.50f
                digitsAr.length == 2 -> 0.62f
                else -> 0.74f
            }
            val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = numberColor
                textSize = diameter * numScale
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isSubpixelText = true
            }

            val bounds = Rect()
            numPaint.getTextBounds(digitsAr, 0, digitsAr.length, bounds)
            val exactBaselineY = centerY - bounds.exactCenterY()
            canvas.drawText(digitsAr, centerX, exactBaselineY, numPaint)
        }
    }

    /**
     * Draws an illuminated manuscript plaque around the Hadith with double gold borders and corner rosettes.
     */
    private fun drawHadithRoyalPlaque(
        canvas: Canvas,
        rect: RectF,
        theme: CardTheme
    ) {
        // Soft translucent fill
        val fillPaint = Paint().apply {
            color = theme.plaqueBgColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(rect, 32f, 32f, fillPaint)

        // Outer plaque gold stroke
        val borderPaint = Paint().apply {
            color = theme.plaqueBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRoundRect(rect, 32f, 32f, borderPaint)

        // Inner hairline gold stroke
        val inset = 10f
        val innerRect = RectF(
            rect.left + inset,
            rect.top + inset,
            rect.right - inset,
            rect.bottom - inset
        )
        val innerBorderPaint = Paint().apply {
            color = Color.argb(
                90,
                Color.red(theme.goldColor),
                Color.green(theme.goldColor),
                Color.blue(theme.goldColor)
            )
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(innerRect, 24f, 24f, innerBorderPaint)

        // Corner accents inside the plaque
        val jewelPaint = Paint().apply {
            color = theme.goldColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val cornerOffset = 22f
        val corners = listOf(
            Pair(rect.left + cornerOffset, rect.top + cornerOffset),
            Pair(rect.right - cornerOffset, rect.top + cornerOffset),
            Pair(rect.left + cornerOffset, rect.bottom - cornerOffset),
            Pair(rect.right - cornerOffset, rect.bottom - cornerOffset)
        )
        for ((cx, cy) in corners) {
            canvas.drawCircle(cx, cy, 3.5f, jewelPaint)
        }
    }

    private fun drawSubtlePlaqueDivider(
        canvas: Canvas,
        centerX: Float,
        y: Float,
        totalWidth: Float,
        goldColor: Int
    ) {
        val half = totalWidth / 2f
        val paint = Paint().apply {
            color = Color.argb(120, Color.red(goldColor), Color.green(goldColor), Color.blue(goldColor))
            strokeWidth = 1.8f
            isAntiAlias = true
        }
        canvas.drawLine(centerX - half, y, centerX - 18f, y, paint)
        canvas.drawLine(centerX + 18f, y, centerX + half, y, paint)

        val dotPaint = Paint().apply {
            color = goldColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(centerX, y, 4.5f, dotPaint)
        canvas.drawCircle(centerX - 12f, y, 2.5f, dotPaint)
        canvas.drawCircle(centerX + 12f, y, 2.5f, dotPaint)
    }

    private fun drawMihrabFraming(canvas: Canvas, width: Float, height: Float, goldColor: Int, lightGoldColor: Int) {
        val outerMargin = 38f
        val innerMargin = 52f

        // Outer Majestic Gold Border
        val outerGoldPaint = Paint().apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(
            RectF(outerMargin, outerMargin, width - outerMargin, height - outerMargin),
            32f, 32f, outerGoldPaint
        )

        // Inner Delicate Gold Border with Filigree
        val innerGoldPaint = Paint().apply {
            color = Color.argb(120, Color.red(goldColor), Color.green(goldColor), Color.blue(goldColor))
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawRoundRect(
            RectF(innerMargin, innerMargin, width - innerMargin, height - innerMargin),
            22f, 22f, innerGoldPaint
        )

        // Pointed Arch (Mihrab) at Top
        val archPaint = Paint().apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            isAntiAlias = true
        }
        val archPath = Path().apply {
            val archLeft = width * 0.28f
            val archRight = width * 0.72f
            val archApexY = innerMargin + 6f
            val archBaseY = innerMargin + 30f

            moveTo(archLeft, archBaseY)
            quadTo(width * 0.38f, archApexY, width / 2f, archApexY)
            quadTo(width * 0.62f, archApexY, archRight, archBaseY)
        }
        canvas.drawPath(archPath, archPaint)

        // Keystone Jewel on top of arch
        val jewelPaint = Paint().apply {
            color = lightGoldColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(width / 2f, innerMargin + 6f, 5f, jewelPaint)

        // Corner Ornamental Rosettes
        val cornerPaint = Paint().apply {
            color = lightGoldColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        val len = 46f
        val offset = innerMargin + 8f

        // Top Left
        canvas.drawLine(offset, offset, offset + len, offset, cornerPaint)
        canvas.drawLine(offset, offset, offset, offset + len, cornerPaint)
        canvas.drawCircle(offset + len, offset, 4f, jewelPaint)
        canvas.drawCircle(offset, offset + len, 4f, jewelPaint)
        canvas.drawCircle(offset, offset, 6f, jewelPaint)

        // Top Right
        canvas.drawLine(width - offset, offset, width - offset - len, offset, cornerPaint)
        canvas.drawLine(width - offset, offset, width - offset, offset + len, cornerPaint)
        canvas.drawCircle(width - offset - len, offset, 4f, jewelPaint)
        canvas.drawCircle(width - offset, offset + len, 4f, jewelPaint)
        canvas.drawCircle(width - offset, offset, 6f, jewelPaint)

        // Bottom Left
        canvas.drawLine(offset, height - offset, offset + len, height - offset, cornerPaint)
        canvas.drawLine(offset, height - offset, offset, height - offset - len, cornerPaint)
        canvas.drawCircle(offset + len, height - offset, 4f, jewelPaint)
        canvas.drawCircle(offset, height - offset - len, 4f, jewelPaint)
        canvas.drawCircle(offset, height - offset, 6f, jewelPaint)

        // Bottom Right
        canvas.drawLine(width - offset, height - offset, width - offset - len, height - offset, cornerPaint)
        canvas.drawLine(width - offset, height - offset, width - offset, height - offset - len, cornerPaint)
        canvas.drawCircle(width - offset - len, height - offset, 4f, jewelPaint)
        canvas.drawCircle(width - offset, height - offset - len, 4f, jewelPaint)
        canvas.drawCircle(width - offset, height - offset, 6f, jewelPaint)
    }

    private fun drawIslamicStarMandala(canvas: Canvas, width: Int, height: Int, watermarkColor: Int) {
        val watermarkPaint = Paint().apply {
            color = watermarkColor
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            isAntiAlias = true
        }

        val centerX = width / 2f
        val centerY = height * 0.48f

        for (radius in listOf(160f, 290f, 440f)) {
            val path = Path()
            val points = 8
            val innerRadius = radius * 0.73f
            for (i in 0 until points * 2) {
                val r = if (i % 2 == 0) radius else innerRadius
                val angle = (i * Math.PI / points).toFloat()
                val x = centerX + r * cos(angle)
                val y = centerY + r * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            canvas.drawPath(path, watermarkPaint)
            canvas.drawCircle(centerX, centerY, radius, watermarkPaint)
        }
    }

    private fun drawOrnamentalDivider(canvas: Canvas, centerX: Float, y: Float, goldColor: Int, lightGoldColor: Int) {
        val linePaint = Paint().apply {
            color = goldColor
            strokeWidth = 2.2f
            isAntiAlias = true
        }
        val halfWidth = 200f
        canvas.drawLine(centerX - halfWidth, y, centerX - 26f, y, linePaint)
        canvas.drawLine(centerX + 26f, y, centerX + halfWidth, y, linePaint)

        // Center Golden Rosette Motif
        val centerPaint = Paint().apply {
            color = lightGoldColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(centerX, y, 5.5f, centerPaint)

        // Side Pearls
        canvas.drawCircle(centerX - 38f, y, 3.5f, centerPaint)
        canvas.drawCircle(centerX + 38f, y, 3.5f, centerPaint)
        canvas.drawCircle(centerX - 52f, y, 2.5f, centerPaint)
        canvas.drawCircle(centerX + 52f, y, 2.5f, centerPaint)
    }
}
