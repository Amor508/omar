package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.data.ActiveIslamicSeason
import com.example.data.SacredSeasonsDatabase
import com.example.model.AlertScreenType
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.DevicePerformanceTier
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import com.example.model.SeasonalDecorationMode
import com.example.model.SoundType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.Duration
import java.time.LocalTime

/**
 * Renders hanging Ramadan Lanterns (فوانيس رمضان), Golden Crescent, Twinkling Stars,
 * or Sacred Months Islamic Arch & Kaaba Geometric Ornaments at the top of the screen.
 */
@Composable
fun SeasonalHangingOrnamentsCanvas(
    season: ActiveIslamicSeason,
    isLiteMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (season == ActiveIslamicSeason.NONE) return

    val infiniteTransition = rememberInfiniteTransition(label = "seasonalOrnaments")
    val swingAngle by infiniteTransition.animateFloat(
        initialValue = if (isLiteMode) 0f else -4.5f,
        targetValue = if (isLiteMode) 0f else 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lanternSwing"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starGlow"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val w = size.width
        val h = size.height
        val gold = Color(0xFFD4AF37)
        val warmGold = Color(0xFFFFE082)

        // Top ornamental golden festoon garland line
        val garlandPath = Path().apply {
            moveTo(0f, 2f)
            quadraticTo(w * 0.25f, h * 0.34f, w * 0.5f, 4f)
            quadraticTo(w * 0.75f, h * 0.34f, w, 2f)
        }
        drawPath(
            path = garlandPath,
            color = gold.copy(alpha = 0.45f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Twinkling stars across the top
        val starPositions = listOf(
            Offset(w * 0.18f, h * 0.28f),
            Offset(w * 0.35f, h * 0.18f),
            Offset(w * 0.50f, h * 0.36f),
            Offset(w * 0.65f, h * 0.18f),
            Offset(w * 0.82f, h * 0.28f)
        )
        starPositions.forEachIndexed { idx, pos ->
            val a = if (idx % 2 == 0) glowAlpha else (1.3f - glowAlpha).coerceIn(0.3f, 0.95f)
            drawCircle(
                color = warmGold.copy(alpha = a * 0.35f),
                radius = 6.dp.toPx(),
                center = pos
            )
            drawCircle(
                color = Color.White.copy(alpha = a),
                radius = 2.2.dp.toPx(),
                center = pos
            )
        }

        if (season == ActiveIslamicSeason.RAMADAN || season == ActiveIslamicSeason.SHABAN_PREP) {
            // Left and Right Hanging Ramadan Lanterns (فوانيس رمضان المعلقة)
            drawHangingLantern(
                anchorX = w * 0.11f,
                cordLength = h * 0.30f,
                lanternScale = 1.0f,
                swingDegrees = swingAngle,
                glowAlpha = glowAlpha
            )
            drawHangingLantern(
                anchorX = w * 0.89f,
                cordLength = h * 0.30f,
                lanternScale = 1.0f,
                swingDegrees = -swingAngle,
                glowAlpha = glowAlpha
            )
            drawHangingLantern(
                anchorX = w * 0.27f,
                cordLength = h * 0.18f,
                lanternScale = 0.76f,
                swingDegrees = swingAngle * 0.7f,
                glowAlpha = glowAlpha
            )
            // Golden Crescent Moon on the right-center with luminous sapphire halo
            val crescentCenter = Offset(w * 0.73f, h * 0.44f)
            drawCircle(
                color = Color(0xFF2DD4BF).copy(alpha = 0.18f * glowAlpha),
                radius = 20.dp.toPx(),
                center = crescentCenter
            )
            drawCircle(
                color = gold,
                radius = 11.dp.toPx(),
                center = crescentCenter
            )
            drawCircle(
                color = Color(0xFF081B30),
                radius = 9.5.dp.toPx(),
                center = Offset(crescentCenter.x - 4.5.dp.toPx(), crescentCenter.y - 2.dp.toPx())
            )
        } else if (season == ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS) {
            // 10 Days of Dhul-Hijjah: Stylized Golden Kaaba Emblem & Radiant Stars
            val cx = w * 0.50f
            val cy = h * 0.52f
            val kSize = 20.dp.toPx()
            drawCircle(
                color = warmGold.copy(alpha = 0.22f * glowAlpha),
                radius = kSize * 1.15f,
                center = Offset(cx, cy)
            )
            drawRect(
                color = Color(0xFF0B1320),
                topLeft = Offset(cx - kSize / 2f, cy - kSize / 2f),
                size = Size(kSize, kSize)
            )
            drawRect(
                color = gold,
                topLeft = Offset(cx - kSize / 2f, cy - kSize / 2f),
                size = Size(kSize, kSize),
                style = Stroke(width = 1.8.dp.toPx())
            )
            // Golden Kiswah belt
            drawRect(
                color = gold,
                topLeft = Offset(cx - kSize / 2f, cy - kSize * 0.22f),
                size = Size(kSize, 3.2.dp.toPx())
            )
            // Flanking golden hanging medallions
            listOf(w * 0.12f, w * 0.88f).forEachIndexed { i, ax ->
                val deg = if (i == 0) swingAngle * 0.55f else -swingAngle * 0.55f
                rotate(degrees = deg, pivot = Offset(ax, 0f)) {
                    val my = h * 0.50f
                    drawLine(
                        color = gold.copy(alpha = 0.85f),
                        start = Offset(ax, 0f),
                        end = Offset(ax, my - 9.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(color = warmGold.copy(alpha = 0.25f * glowAlpha), radius = 14.dp.toPx(), center = Offset(ax, my))
                    drawCircle(color = Color(0xFF103454), radius = 9.dp.toPx(), center = Offset(ax, my))
                    drawCircle(color = gold, radius = 9.dp.toPx(), center = Offset(ax, my), style = Stroke(width = 1.8.dp.toPx()))
                    drawCircle(color = warmGold, radius = 3.5.dp.toPx(), center = Offset(ax, my))
                }
            }
        } else {
            // Sacred Months Ornaments (Luminous Teal & Gold Hanging Medallions)
            val anchors = listOf(w * 0.12f, w * 0.88f)
            anchors.forEachIndexed { i, ax ->
                val deg = if (i == 0) swingAngle * 0.6f else -swingAngle * 0.6f
                rotate(degrees = deg, pivot = Offset(ax, 0f)) {
                    val cy = h * 0.52f
                    drawLine(
                        color = gold.copy(alpha = 0.8f),
                        start = Offset(ax, 0f),
                        end = Offset(ax, cy - 10.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(
                        color = Color(0xFF2DD4BF).copy(alpha = 0.20f * glowAlpha),
                        radius = 15.dp.toPx(),
                        center = Offset(ax, cy)
                    )
                    drawCircle(
                        color = Color(0xFF0E3454),
                        radius = 10.dp.toPx(),
                        center = Offset(ax, cy)
                    )
                    drawCircle(
                        color = gold,
                        radius = 10.dp.toPx(),
                        center = Offset(ax, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = warmGold,
                        radius = 4.dp.toPx(),
                        center = Offset(ax, cy)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHangingLantern(
    anchorX: Float,
    cordLength: Float,
    lanternScale: Float,
    swingDegrees: Float,
    glowAlpha: Float
) {
    val gold = Color(0xFFD4AF37)
    val warmFlame = Color(0xFFFFD54F)
    rotate(degrees = swingDegrees, pivot = Offset(anchorX, 0f)) {
        // Hanging chain
        drawLine(
            color = gold,
            start = Offset(anchorX, 0f),
            end = Offset(anchorX, cordLength),
            strokeWidth = 1.6.dp.toPx()
        )
        val topY = cordLength
        val bodyW = 16.dp.toPx() * lanternScale
        val bodyH = 22.dp.toPx() * lanternScale

        // Outer warm lantern halo
        drawCircle(
            color = warmFlame.copy(alpha = 0.28f * glowAlpha),
            radius = bodyH * 0.85f,
            center = Offset(anchorX, topY + bodyH * 0.55f)
        )

        // Lantern dome cap
        val domePath = Path().apply {
            moveTo(anchorX - bodyW * 0.45f, topY + bodyH * 0.2f)
            quadraticTo(anchorX, topY - 2.dp.toPx(), anchorX + bodyW * 0.45f, topY + bodyH * 0.2f)
            close()
        }
        drawPath(domePath, color = gold)

        // Lantern hexagonal glass body
        val glassPath = Path().apply {
            moveTo(anchorX - bodyW * 0.45f, topY + bodyH * 0.2f)
            lineTo(anchorX - bodyW * 0.62f, topY + bodyH * 0.55f)
            lineTo(anchorX - bodyW * 0.38f, topY + bodyH * 0.9f)
            lineTo(anchorX + bodyW * 0.38f, topY + bodyH * 0.9f)
            lineTo(anchorX + bodyW * 0.62f, topY + bodyH * 0.55f)
            lineTo(anchorX + bodyW * 0.45f, topY + bodyH * 0.2f)
            close()
        }
        drawPath(glassPath, color = warmFlame.copy(alpha = 0.85f * glowAlpha))
        drawPath(glassPath, color = gold, style = Stroke(width = 1.5.dp.toPx()))

        // Bottom tassel base
        drawRect(
            color = gold,
            topLeft = Offset(anchorX - bodyW * 0.35f, topY + bodyH * 0.9f),
            size = Size(bodyW * 0.7f, 3.dp.toPx() * lanternScale)
        )
    }
}

/**
 * Seasonal Banner Card displayed on HomeScreen:
 * - Automatically detects Ramadan, Ten Days of Dhul-Hijjah, the 4 Sacred Months, or countdown to next season
 * - Shows live Iftar Cannon / Suhoor countdown
 * - Quick sound triggers for Iftar Cannon (مدفع الإفطار), Suhoor Mesaharaty (المسحراتي), and Takbeerat (تكبيرات العشر)
 * - Direct button to open the full Sacred Months & Ramadan Tab
 */
@Composable
fun SeasonalHomeBannerCard(
    settings: AppSettings,
    schedule: PrayerDaySchedule,
    currentTime: LocalTime,
    isArabic: Boolean,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySeasonalSound: (SoundType) -> Unit,
    onUpdateDecorationMode: (SeasonalDecorationMode) -> Unit,
    onOpenSacredSeasonsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSeason = remember(settings.seasonalDecorationMode, settings.hijriDateOffset) {
        SacredSeasonsDatabase.resolveActiveSeason(settings)
    }
    val (hijriYear, hijriMonth, hijriDay) = remember(settings.hijriDateOffset) {
        SacredSeasonsDatabase.getCurrentHijriTriple(settings.hijriDateOffset)
    }
    val currentMonthNameAr = SacredSeasonsDatabase.hijriMonthNamesAr.getOrElse(hijriMonth - 1) { "رمضان" }
    val isCurrentlySacredMonth = hijriMonth in listOf(1, 7, 11, 12)
    val isRamadanMode = activeSeason == ActiveIslamicSeason.RAMADAN || hijriMonth == 9

    val fajrTime = schedule.prayers.find { it.type == PrayerType.FAJR }?.time ?: LocalTime.of(4, 30)
    val maghribTime = schedule.prayers.find { it.type == PrayerType.MAGHRIB }?.time ?: LocalTime.of(18, 0)

    val isFastingWindowNow = !currentTime.isBefore(fajrTime) && currentTime.isBefore(maghribTime)
    val targetTime = if (isFastingWindowNow) maghribTime else fajrTime
    val remainingDuration = remember(currentTime, targetTime) {
        val d = Duration.between(currentTime, targetTime)
        if (d.isNegative) d.plusHours(24) else d
    }
    val remHours = remainingDuration.toHours()
    val remMins = remainingDuration.toMinutes() % 60

    val bannerTitle = when (activeSeason) {
        ActiveIslamicSeason.RAMADAN -> if (isArabic) "🌙 نفحات شهر رمضان المبارك • $hijriDay $currentMonthNameAr" else "🌙 Blessed Month of Ramadan"
        ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS -> if (isArabic) "🕋 ليالي عشر ذي الحجة المباركة • شهرٌ حرام" else "🕋 Blessed 10 Days of Dhul-Hijjah"
        ActiveIslamicSeason.SACRED_MONTH -> if (isArabic) "🕋 شهر $currentMonthNameAr الحرام • ﴿فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾" else "🕋 Sacred Month of $currentMonthNameAr"
        ActiveIslamicSeason.SHABAN_PREP -> if (isArabic) "✨ شهر شعبان المبارك • اللهم بلغنا رمضان" else "✨ Blessed Month of Sha'ban"
        ActiveIslamicSeason.NONE -> if (isCurrentlySacredMonth) {
            if (isArabic) "🕋 نحن في شهر $currentMonthNameAr (من الأشهر الحرم الأربعة)" else "🕋 Sacred Month of $currentMonthNameAr"
        } else {
            if (isArabic) "🌙 واحة شهر رمضان والأشهر الحرم (مواسم الطاعات)" else "🌙 Ramadan & Sacred Months Hub"
        }
    }

    val bannerSubtitle = if (isFastingWindowNow) {
        if (isArabic) {
            "⏳ متبقي على مدفع الإفطار وأذان المغرب: ${if (remHours > 0) "${remHours}س و " else ""}${remMins} دقيقة"
        } else {
            "⏳ Time until Iftar & Maghrib: ${remHours}h ${remMins}m"
        }
    } else {
        if (isArabic) {
            "⏳ متبقي على الإمساك وأذان الفجر: ${if (remHours > 0) "${remHours}س و " else ""}${remMins} دقيقة • تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً"
        } else {
            "⏳ Time until Suhoor & Fajr: ${remHours}h ${remMins}m"
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenSacredSeasonsTab() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = if (isRamadanMode) {
                            listOf(Color(0xFF081B30), Color(0xFF134663), Color(0xFF061322))
                        } else {
                            listOf(Color(0xFF0B1E34), Color(0xFF194168), Color(0xFF071628))
                        }
                    )
                )
        ) {
            // Top Hanging Seasonal Ornaments (Lanterns / Crescent / Sacred Months Medallions)
            SeasonalHangingOrnamentsCanvas(
                season = if (activeSeason != ActiveIslamicSeason.NONE) activeSeason else ActiveIslamicSeason.RAMADAN,
                isLiteMode = settings.devicePerformanceTier == DevicePerformanceTier.WEAK
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (isRamadanMode) "🌙 أجواء وزينة رمضان" else "🕋 الأشهر الحرم ورمضان",
                            color = GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenSacredSeasonsTab() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isArabic) "فتح التبويب والإمساكية" else "Open Hub",
                                color = Color(0xFF061628),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF061628),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = bannerTitle,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )

                Text(
                    text = bannerSubtitle,
                    color = GoldAccentLight,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )

                var showThemeSwitcher by remember { mutableStateOf(false) }

                // Compact toggle pill for Seasonal Decoration Mode + Quick Audio Preview Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val seasonalSounds = listOf(
                        Triple(SoundType.IFTAR_CANNON, "💥 مدفع الإفطار", "Iftar Cannon"),
                        Triple(SoundType.SUHOOR_MESAHARATY, "🥁 المسحراتي", "Mesaharaty"),
                        Triple(SoundType.EID_TAKBEERAT, "🕋 التكبيرات", "Takbeerat")
                    )
                    seasonalSounds.forEach { (sound, labelAr, labelEn) ->
                        val isThisPlaying = isAudioPlaying && currentlyPlayingSound == sound
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isThisPlaying) GoldAccent else Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(
                                1.dp,
                                if (isThisPlaying) Color.White else GoldAccent.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onPlaySeasonalSound(sound) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isThisPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = if (isThisPlaying) Color(0xFF061628) else GoldAccentLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isArabic) labelAr else labelEn,
                                    color = if (isThisPlaying) Color(0xFF061628) else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showThemeSwitcher) GoldAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showThemeSwitcher = !showThemeSwitcher }
                    ) {
                        Text(
                            text = if (showThemeSwitcher) "✨ إخفاء الزينة ▲" else "✨ زينة التطبيق ▾",
                            color = GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (showThemeSwitcher) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val modes = listOf(
                            SeasonalDecorationMode.AUTO_HIJRI to "تلقائي 📅",
                            SeasonalDecorationMode.ALWAYS_RAMADAN to "رمضان 🌙",
                            SeasonalDecorationMode.ALWAYS_SACRED_MONTHS to "الأشهر الحرم 🕋",
                            SeasonalDecorationMode.ALWAYS_DHUL_HIJJAH to "عشر ذي الحجة 🕋",
                            SeasonalDecorationMode.OFF to "إيقاف"
                        )
                        modes.forEach { (mode, label) ->
                            val selected = settings.seasonalDecorationMode == mode
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) GoldAccent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) GoldAccent else Color.White.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onUpdateDecorationMode(mode) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) GoldAccentLight else Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Seasonal Banner & Spiritual Card displayed directly on the Adhan, Iqama, Approaching Prayer,
 * and Suhoor/Qiyam Alert Screen (PrayerAlertOverlayDialog & LockScreenActivity).
 */
@Composable
fun SeasonalAlertScreenCard(
    settings: AppSettings,
    prayerType: PrayerType,
    screenType: AlertScreenType,
    isArabic: Boolean,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeSeason = remember(settings.seasonalDecorationMode, settings.hijriDateOffset) {
        SacredSeasonsDatabase.resolveActiveSeason(settings)
    }
    val (_, hijriMonth, hijriDay) = remember(settings.hijriDateOffset) {
        SacredSeasonsDatabase.getCurrentHijriTriple(settings.hijriDateOffset)
    }
    val isRamadanOrPreview = activeSeason == ActiveIslamicSeason.RAMADAN || hijriMonth == 9
    val isSacredOrDhulHijjah = activeSeason == ActiveIslamicSeason.SACRED_MONTH ||
        activeSeason == ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS ||
        hijriMonth in listOf(1, 7, 11, 12)

    // Show on Maghrib (Iftar), Fajr/Qiyam (Suhoor/Imsak), or whenever Ramadan / Sacred Months decoration is active
    if (!isRamadanOrPreview && !isSacredOrDhulHijjah && screenType != AlertScreenType.QIYAM_ALARM) {
        return
    }

    val (cardBadge, cardTitle, cardDuaOrVirtue, actionSound, actionLabel) = when {
        // 1. Maghrib Adhan or Approaching Maghrib -> Iftar Cannon & Prophetic Iftar Dua
        prayerType == PrayerType.MAGHRIB && (screenType == AlertScreenType.ATHAN || screenType == AlertScreenType.APPROACHING_PRAYER) -> {
            Quintuple(
                "🌙 مدفع الإفطار ودعاء الصائم عند الفطر",
                if (screenType == AlertScreenType.ATHAN) "حان الآن موعد الإفطار • تقبل الله صيامكم" else "اقترب موعد الإفطار وأذان المغرب • دعاء الصائم لا يُرد",
                "«ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ»",
                SoundType.IFTAR_CANNON,
                "💥 تشغيل مدفع الإفطار"
            )
        }
        // 2. Suhoor / Qiyam Alarm or Approaching Fajr -> Suhoor Mesaharaty & Blessing of Suhoor
        screenType == AlertScreenType.QIYAM_ALARM || (prayerType == PrayerType.FAJR && screenType == AlertScreenType.APPROACHING_PRAYER) -> {
            Quintuple(
                "🥁 منبه السحور ونفحات الأسحار",
                "«تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً»",
                "﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾ • جدد نية الصيام وأكثر من الاستغفار قبل أذان الفجر",
                SoundType.SUHOOR_MESAHARATY,
                "🥁 سماع نداء المسحراتي"
            )
        }
        // 3. Fajr Adhan -> Beginning of Fasting Day (Imsak)
        prayerType == PrayerType.FAJR && screenType == AlertScreenType.ATHAN && isRamadanOrPreview -> {
            Quintuple(
                "🌙 بداية الإمساك وصيام يوم مبارك",
                "اللهم بارك لنا في صيام هذا اليوم وتقبله منا",
                "﴿وَكُلُوا وَاشْرَبُوا حَتَّىٰ يَتَبَيَّنَ لَكُمُ الْخَيْطُ الْأَبْيَضُ مِنَ الْخَيْطِ الْأَسْوَدِ مِنَ الْفَجْرِ ثُمَّ أَتِمُّوا الصِّيَامَ إِلَى اللَّيْلِ﴾",
                SoundType.RAMADAN_WELCOME_AYAH,
                "📖 آية شهر رمضان"
            )
        }
        // 4. Iqama Screen in Ramadan or Sacred Months
        screenType == AlertScreenType.IQAMA -> {
            if (isRamadanOrPreview) {
                Quintuple(
                    "🌙 إقامة الصلاة في شهر رمضان المبارك",
                    "فضل صلاة الجماعة والصف الأول في رمضان",
                    "«مَنْ قَامَ مَعَ الإِمَامِ حَتَّى يَنْصَرِفَ كُتِبَ لَهُ قِيَامُ لَيْلَةٍ» • أدرك تكبيرة الإحرام",
                    null,
                    ""
                )
            } else {
                Quintuple(
                    "🕋 إقامة الصلاة في الأشهر الحرم",
                    "تعظيم شعائر الله ومضاعفة الحسنات في الشهر الحرام",
                    "﴿ذَٰلِكَ وَمَن يُعَظِّمْ شَعَائِرَ اللَّهِ فَإِنَّهَا مِن تَقْوَى الْقُلُوبِ﴾",
                    SoundType.EID_TAKBEERAT,
                    "🕋 تكبيرات الموسم"
                )
            }
        }
        // 5. Ten Days of Dhul-Hijjah or Sacred Months general prayers
        activeSeason == ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS || hijriMonth == 12 -> {
            Quintuple(
                "🕋 نفحات عشر ذي الحجة المباركة",
                "«ما من أيامٍ العملُ الصالحُ فيهنَّ أحبُّ إلى اللهِ من هذه الأيامِ العشرِ»",
                "الله أكبر الله أكبر الله أكبر، لا إله إلا الله، الله أكبر الله أكبر ولله الحمد",
                SoundType.EID_TAKBEERAT,
                "🕋 تشغيل التكبيرات"
            )
        }
        // 6. General Ramadan or Sacred Month badge on Adhan screen
        isRamadanOrPreview -> {
            Quintuple(
                "🌙 نفحات شهر رمضان المبارك ($hijriDay رمضان)",
                "شهر القرآن والرحمة ومضاعفة الأجور والعتق من النار",
                "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي»",
                SoundType.RAMADAN_WELCOME_AYAH,
                "📖 تلاوة آية رمضان"
            )
        }
        else -> {
            val monthName = SacredSeasonsDatabase.hijriMonthNamesAr.getOrElse(hijriMonth - 1) { "الحرام" }
            Quintuple(
                "🕋 شهر $monthName من الأشهر الحرم الأربعة",
                "تضاعف فيه الحسنات ويعظم فيه أجر الطاعات",
                "﴿إِنَّ عِدَّةَ الشُّهُورِ عِندَ اللَّهِ اثْنَا عَشَرَ شَهْرًا... مِنْهَا أَرْبَعَةٌ حُرُمٌ ۚ فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾",
                SoundType.HAJJ_TALBIYAH,
                "🕋 نداء الأشهر الحرم"
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF081D33).copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = cardBadge,
                        color = GoldAccentLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                if (actionSound != null && actionLabel.isNotBlank()) {
                    val isPlayingThis = isAudioPlaying && currentlyPlayingSound == actionSound
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPlayingThis) GoldAccent else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (isPlayingThis) {
                                    AudioSynthService.stopSoundWithContext(context)
                                } else {
                                    AudioSynthService.playSoundWithContext(
                                        context.applicationContext,
                                        actionSound,
                                        settings.azanVolume
                                    )
                                }
                            }
                    ) {
                        Text(
                            text = if (isPlayingThis) "⏹ إيقاف الصوت" else actionLabel,
                            color = if (isPlayingThis) Color(0xFF061628) else GoldAccentLight,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = cardTitle,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = cardDuaOrVirtue,
                color = GoldAccentLight,
                fontFamily = AmiriFontFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
