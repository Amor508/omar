package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveIslamicSeason
import com.example.model.AlertScreenType
import com.example.model.PrayerType
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class AlertSkyPalette(
    val skyTop: Color,
    val skyMiddle: Color,
    val skyHorizon: Color,
    val cardSurface: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val horizonGlow: Color,
    val isNightScene: Boolean
)

fun resolveAlertSkyPalette(
    prayerType: PrayerType,
    screenType: AlertScreenType,
    isFridayToday: Boolean,
    activeSeason: ActiveIslamicSeason
): AlertSkyPalette {
    return when (screenType) {
        AlertScreenType.QIYAM_ALARM -> AlertSkyPalette(
            // Night Comfort Mode: deep velvety navy with warm soothing gold
            skyTop = Color(0xFF040914),
            skyMiddle = Color(0xFF0B1730),
            skyHorizon = Color(0xFF132544),
            cardSurface = Color(0xFF071022),
            primaryAccent = Color(0xFFF3C663),
            secondaryAccent = Color(0xFF93C5FD),
            horizonGlow = Color(0xFFD97706).copy(alpha = 0.25f),
            isNightScene = true
        )
        AlertScreenType.IQAMA -> AlertSkyPalette(
            skyTop = Color(0xFF140B06),
            skyMiddle = Color(0xFF28160C),
            skyHorizon = Color(0xFF1B1009),
            cardSurface = Color(0xFF170D07),
            primaryAccent = Color(0xFFF59E0B),
            secondaryAccent = Color(0xFF34D399),
            horizonGlow = Color(0xFFF59E0B).copy(alpha = 0.24f),
            isNightScene = prayerType == PrayerType.FAJR || prayerType == PrayerType.ISHA || prayerType == PrayerType.MAGHRIB
        )
        AlertScreenType.APPROACHING_PRAYER -> when (prayerType) {
            PrayerType.FAJR -> AlertSkyPalette(
                skyTop = Color(0xFF061224),
                skyMiddle = Color(0xFF0D2744),
                skyHorizon = Color(0xFF1A3A54),
                cardSurface = Color(0xFF071728),
                primaryAccent = Color(0xFF38BDF8),
                secondaryAccent = GoldAccentLight,
                horizonGlow = Color(0xFFF59E0B).copy(alpha = 0.22f),
                isNightScene = true
            )
            PrayerType.MAGHRIB -> AlertSkyPalette(
                skyTop = Color(0xFF160B1E),
                skyMiddle = Color(0xFF2E1636),
                skyHorizon = Color(0xFF4A202A),
                cardSurface = Color(0xFF180D20),
                primaryAccent = Color(0xFFFBBF24),
                secondaryAccent = Color(0xFFFB7185),
                horizonGlow = Color(0xFFF97316).copy(alpha = 0.30f),
                isNightScene = true
            )
            else -> AlertSkyPalette(
                skyTop = Color(0xFF061826),
                skyMiddle = Color(0xFF0C3144),
                skyHorizon = Color(0xFF092232),
                cardSurface = Color(0xFF071B2A),
                primaryAccent = Color(0xFF38BDF8),
                secondaryAccent = GoldAccentLight,
                horizonGlow = Color(0xFF38BDF8).copy(alpha = 0.22f),
                isNightScene = prayerType == PrayerType.ISHA
            )
        }
        AlertScreenType.ATHAN -> when (prayerType) {
            PrayerType.FAJR -> AlertSkyPalette(
                skyTop = Color(0xFF061124),
                skyMiddle = Color(0xFF102A49),
                skyHorizon = Color(0xFF283A52),
                cardSurface = Color(0xFF071526),
                primaryAccent = GoldAccent,
                secondaryAccent = Color(0xFF7DD3FC),
                horizonGlow = Color(0xFFFBBF24).copy(alpha = 0.28f),
                isNightScene = true
            )
            PrayerType.MAGHRIB -> AlertSkyPalette(
                skyTop = Color(0xFF190A16),
                skyMiddle = Color(0xFF361424),
                skyHorizon = Color(0xFF4F2418),
                cardSurface = Color(0xFF1A0C16),
                primaryAccent = GoldAccent,
                secondaryAccent = Color(0xFFFDBA74),
                horizonGlow = Color(0xFFF97316).copy(alpha = 0.35f),
                isNightScene = true
            )
            PrayerType.ISHA -> AlertSkyPalette(
                skyTop = Color(0xFF040F1A),
                skyMiddle = Color(0xFF0A2338),
                skyHorizon = Color(0xFF081B2B),
                cardSurface = Color(0xFF051320),
                primaryAccent = GoldAccent,
                secondaryAccent = Color(0xFF34D399),
                horizonGlow = GoldAccent.copy(alpha = 0.22f),
                isNightScene = true
            )
            else -> AlertSkyPalette(
                // Dhuhr / Asr / Friday Jumu'ah — Celestial Sapphire & Luminous Teal
                skyTop = Color(0xFF06192C),
                skyMiddle = if (isFridayToday || activeSeason != ActiveIslamicSeason.NONE) Color(0xFF104157) else Color(0xFF0D384D),
                skyHorizon = Color(0xFF082438),
                cardSurface = Color(0xFF061626),
                primaryAccent = GoldAccent,
                secondaryAccent = Color(0xFF33B2C4),
                horizonGlow = Color(0xFF33B2C4).copy(alpha = 0.26f),
                isNightScene = false
            )
        }
    }
}

/**
 * Full-bleed architectural canvas drawing:
 * 1. Dynamic sky & horizon glow based on prayer time (Fajr dawn, Dhuhr/Asr golden rays, Maghrib sunset, Isha/Qiyam starry night).
 * 2. Rotating Islamic 8-pointed star (Octagram) behind the upper Mihrab arch.
 * 3. Architectural Mosque Silhouette (domes, minarets, illuminated windows) at the bottom horizon.
 * 4. Grand Pointed Islamic Mihrab Frame with double gold-leaf borders and 4 corner arabesque ornaments.
 */
@Composable
fun AlertLivingSkyAndMihrabBackdrop(
    palette: AlertSkyPalette,
    prayerType: PrayerType,
    screenType: AlertScreenType,
    activeSeason: ActiveIslamicSeason,
    isAudioPlaying: Boolean,
    isLiteMode: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mihrabBackdrop")
    val starTwinkle by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isLiteMode) 3200 else 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTwinkle"
    )
    val rosetteRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isLiteMode) 0f else 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rosetteRotation"
    )
    val audioPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = if (isAudioPlaying && !isLiteMode) 1.18f else 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAudioPlaying) 950 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "audioPulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val gold = palette.primaryAccent

        // 1. Sky Vertical Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.skyTop, palette.skyMiddle, palette.skyHorizon)
            ),
            size = size
        )

        // 2. Horizon Radial Glow (Dawn / Sunset / Dome Light)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.horizonGlow,
                    palette.horizonGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.84f),
                radius = w * 0.85f
            ),
            center = Offset(w * 0.5f, h * 0.84f),
            radius = w * 0.85f
        )

        // 3. Upper Mihrab Halo & Rotating Islamic Octagram Rosette
        val archCenter = Offset(w * 0.5f, h * 0.19f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    gold.copy(alpha = 0.16f * audioPulse.coerceIn(0.7f, 1.2f)),
                    gold.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = archCenter,
                radius = w * 0.55f
            ),
            center = archCenter,
            radius = w * 0.55f
        )

        if (!isLiteMode) {
            rotate(degrees = rosetteRotation, pivot = archCenter) {
                val rOuter = w * 0.30f
                for (angle in listOf(0f, 45f)) {
                    rotate(degrees = angle, pivot = archCenter) {
                        drawRoundRect(
                            color = gold.copy(alpha = 0.07f),
                            topLeft = Offset(archCenter.x - rOuter * 0.5f, archCenter.y - rOuter * 0.5f),
                            size = Size(rOuter, rOuter),
                            cornerRadius = CornerRadius(8.dp.toPx()),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }
            }
        }

        // 4. Celestial Elements: Stars & Crescent for Night/Dawn/Sunset, or Soft Sunbeams for Dhuhr/Asr
        if (palette.isNightScene || activeSeason == ActiveIslamicSeason.RAMADAN) {
            val stars = listOf(
                Offset(w * 0.14f, h * 0.11f) to 2.1f,
                Offset(w * 0.26f, h * 0.07f) to 1.6f,
                Offset(w * 0.42f, h * 0.12f) to 1.8f,
                Offset(w * 0.61f, h * 0.08f) to 2.2f,
                Offset(w * 0.77f, h * 0.13f) to 1.7f,
                Offset(w * 0.88f, h * 0.09f) to 2.0f,
                Offset(w * 0.12f, h * 0.28f) to 1.5f,
                Offset(w * 0.89f, h * 0.26f) to 1.6f,
                Offset(w * 0.20f, h * 0.42f) to 1.4f,
                Offset(w * 0.82f, h * 0.44f) to 1.4f
            )
            stars.forEachIndexed { idx, (pos, radDp) ->
                val a = if (idx % 2 == 0) starTwinkle else (1.25f - starTwinkle).coerceIn(0.3f, 0.95f)
                drawCircle(
                    color = GoldAccentLight.copy(alpha = a * 0.28f),
                    radius = (radDp * 2.4f).dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = Color.White.copy(alpha = a * 0.85f),
                    radius = radDp.dp.toPx(),
                    center = pos
                )
            }
        } else {
            // Soft Golden Rays from Upper Mihrab for Daytime Prayers (Dhuhr / Asr / Jumu'ah)
            for (i in -3..3) {
                val rayAngle = i * 16f
                rotate(degrees = rayAngle, pivot = Offset(w * 0.5f, 0f)) {
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(gold.copy(alpha = 0.09f * starTwinkle), Color.Transparent)
                        ),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h * 0.55f),
                        strokeWidth = 18.dp.toPx()
                    )
                }
            }
        }

        // Special Ramadan Maghrib Iftar Cannon golden bursts
        if (activeSeason == ActiveIslamicSeason.RAMADAN &&
            prayerType == PrayerType.MAGHRIB &&
            screenType == AlertScreenType.ATHAN
        ) {
            val burstCenters = listOf(Offset(w * 0.22f, h * 0.17f), Offset(w * 0.78f, h * 0.17f))
            burstCenters.forEach { bc ->
                val burstR = 16.dp.toPx() * audioPulse
                for (ray in 0 until 8) {
                    val rad = Math.toRadians((ray * 45).toDouble())
                    val endX = bc.x + (cos(rad) * burstR).toFloat()
                    val endY = bc.y + (sin(rad) * burstR).toFloat()
                    drawLine(
                        color = GoldAccentLight.copy(alpha = 0.45f * starTwinkle),
                        start = bc,
                        end = Offset(endX, endY),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 5. Architectural Mosque Silhouette at the Bottom Horizon
        drawMosqueHorizonSilhouette(w = w, h = h, gold = gold, glowAlpha = starTwinkle)

        // 6. Grand Pointed Islamic Mihrab Arch Frame + 4 Corner Arabesque Medallions
        drawGrandMihrabFrame(w = w, h = h, gold = gold, glowAlpha = starTwinkle)
    }
}

private fun DrawScope.drawMosqueHorizonSilhouette(
    w: Float,
    h: Float,
    gold: Color,
    glowAlpha: Float
) {
    val baseLineY = h * 0.94f
    val silhouetteColor = Color.Black.copy(alpha = 0.34f)
    val outlineGold = gold.copy(alpha = 0.24f)

    // Central Grand Dome
    val domeRadius = w * 0.19f
    val domeCenterX = w * 0.5f
    val domeBaseY = baseLineY - h * 0.04f

    val domePath = Path().apply {
        moveTo(domeCenterX - domeRadius, baseLineY)
        lineTo(domeCenterX - domeRadius, domeBaseY)
        quadraticTo(
            domeCenterX - domeRadius * 0.85f,
            domeBaseY - domeRadius * 0.95f,
            domeCenterX,
            domeBaseY - domeRadius * 1.18f
        )
        quadraticTo(
            domeCenterX + domeRadius * 0.85f,
            domeBaseY - domeRadius * 0.95f,
            domeCenterX + domeRadius,
            domeBaseY
        )
        lineTo(domeCenterX + domeRadius, baseLineY)
        close()
    }
    drawPath(path = domePath, color = silhouetteColor)
    drawPath(path = domePath, color = outlineGold, style = Stroke(width = 1.2.dp.toPx()))

    // Spire & Finial atop Central Dome
    val finialTopY = domeBaseY - domeRadius * 1.18f - 12.dp.toPx()
    drawLine(
        color = outlineGold,
        start = Offset(domeCenterX, domeBaseY - domeRadius * 1.18f),
        end = Offset(domeCenterX, finialTopY),
        strokeWidth = 1.6.dp.toPx()
    )
    drawCircle(
        color = gold.copy(alpha = 0.45f * glowAlpha),
        radius = 3.5.dp.toPx(),
        center = Offset(domeCenterX, finialTopY)
    )

    // Left & Right Minarets
    val minaretXPositions = listOf(w * 0.16f, w * 0.84f)
    val minaretW = w * 0.045f
    val minaretH = h * 0.16f
    minaretXPositions.forEach { mx ->
        val mPath = Path().apply {
            moveTo(mx - minaretW * 0.5f, baseLineY)
            lineTo(mx - minaretW * 0.42f, baseLineY - minaretH * 0.78f)
            lineTo(mx, baseLineY - minaretH)
            lineTo(mx + minaretW * 0.42f, baseLineY - minaretH * 0.78f)
            lineTo(mx + minaretW * 0.5f, baseLineY)
            close()
        }
        drawPath(path = mPath, color = silhouetteColor)
        drawPath(path = mPath, color = outlineGold, style = Stroke(width = 1.dp.toPx()))

        // Illuminated Minaret Balcony Window
        drawCircle(
            color = GoldAccentLight.copy(alpha = 0.38f * glowAlpha),
            radius = 2.5.dp.toPx(),
            center = Offset(mx, baseLineY - minaretH * 0.58f)
        )
    }

    // Warm Illuminated Arched Windows across the Mosque Base
    for (idx in -2..2) {
        val wx = domeCenterX + idx * (domeRadius * 0.36f)
        val wy = domeBaseY - domeRadius * 0.22f
        drawRoundRect(
            color = GoldAccentLight.copy(alpha = 0.28f * glowAlpha),
            topLeft = Offset(wx - 3.dp.toPx(), wy - 6.dp.toPx()),
            size = Size(6.dp.toPx(), 11.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}

private fun DrawScope.drawGrandMihrabFrame(
    w: Float,
    h: Float,
    gold: Color,
    glowAlpha: Float
) {
    val margin = 8.dp.toPx()
    val archShoulderY = margin + h * 0.065f
    val archApexY = margin + 4.dp.toPx()
    val bottomY = h - margin

    val outerMihrab = Path().apply {
        moveTo(margin, bottomY - 18.dp.toPx())
        lineTo(margin, archShoulderY)
        quadraticTo(margin, margin + 10.dp.toPx(), w * 0.5f, archApexY)
        quadraticTo(w - margin, margin + 10.dp.toPx(), w - margin, archShoulderY)
        lineTo(w - margin, bottomY - 18.dp.toPx())
        quadraticTo(w - margin, bottomY, w - margin - 18.dp.toPx(), bottomY)
        lineTo(margin + 18.dp.toPx(), bottomY)
        quadraticTo(margin, bottomY, margin, bottomY - 18.dp.toPx())
        close()
    }

    drawPath(
        path = outerMihrab,
        brush = Brush.verticalGradient(
            colors = listOf(
                gold.copy(alpha = 0.52f * glowAlpha.coerceIn(0.6f, 1f)),
                gold.copy(alpha = 0.22f),
                gold.copy(alpha = 0.40f)
            )
        ),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // 4 Corner Arabesque Medallions
    val corners = listOf(
        Offset(margin + 14.dp.toPx(), margin + 18.dp.toPx()),
        Offset(w - margin - 14.dp.toPx(), margin + 18.dp.toPx()),
        Offset(margin + 14.dp.toPx(), bottomY - 14.dp.toPx()),
        Offset(w - margin - 14.dp.toPx(), bottomY - 14.dp.toPx())
    )
    corners.forEach { c ->
        drawCircle(
            color = gold.copy(alpha = 0.35f),
            radius = 5.dp.toPx(),
            center = c,
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = gold.copy(alpha = 0.65f * glowAlpha),
            radius = 2.dp.toPx(),
            center = c
        )
    }
}

/**
 * Audio-Reactive Mihrab Emblem with breathing concentric golden halos and optional circular countdown ring.
 */
@Composable
fun AudioReactiveMihrabEmblem(
    icon: ImageVector,
    accentColor: Color,
    isAudioPlaying: Boolean,
    countdownProgress: Float? = null,
    isLiteMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "emblemHalo")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isAudioPlaying && !isLiteMode) 1.24f else 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAudioPlaying) 750 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = if (isAudioPlaying && !isLiteMode) 0.58f else 0.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAudioPlaying) 750 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )

    Box(
        modifier = modifier.size(64.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.38f

            // Outer breathing audio halo
            drawCircle(
                color = accentColor.copy(alpha = haloAlpha * 0.45f),
                radius = baseRadius * pulseScale * 1.25f,
                center = center
            )
            // Inner breathing audio halo
            drawCircle(
                color = accentColor.copy(alpha = haloAlpha),
                radius = baseRadius * pulseScale,
                center = center
            )

            // Circular countdown arc for Approaching Prayer & Qiyam/Suhoor
            if (countdownProgress != null) {
                val ringRadius = size.minDimension * 0.46f
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = 360f * countdownProgress.coerceIn(0.03f, 1f),
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.78f))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF061622),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

/**
 * Computes the great-circle Qibla bearing in degrees (0..360) from user coordinates to the Holy Kaaba.
 */
fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Int {
    val kaabaLat = Math.toRadians(21.422487)
    val kaabaLon = Math.toRadians(39.826206)
    val userLat = Math.toRadians(latitude)
    val userLon = Math.toRadians(longitude)
    val dLon = kaabaLon - userLon

    val y = sin(dLon) * cos(kaabaLat)
    val x = cos(userLat) * sin(kaabaLat) - sin(userLat) * cos(kaabaLat) * cos(dLon)
    val bearingRad = atan2(y, x)
    val bearingDeg = (Math.toDegrees(bearingRad) + 360.0) % 360.0
    return bearingDeg.toInt()
}

fun formatQiblaCardinalDirection(degrees: Int, isArabic: Boolean): String {
    val dirsAr = listOf("شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب")
    val dirsEn = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val idx = (((degrees + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
    return if (isArabic) "${degrees}° ${dirsAr[idx]}" else "${degrees}° ${dirsEn[idx]}"
}

@Composable
fun MiniQiblaCompassChip(
    latitude: Double,
    longitude: Double,
    accentColor: Color,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val qiblaDeg = remember(latitude, longitude) {
        calculateQiblaBearingDegrees(latitude, longitude)
    }
    val qiblaText = remember(qiblaDeg, isArabic) {
        formatQiblaCardinalDirection(qiblaDeg, isArabic)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = if (isArabic) "اتجاه القبلة" else "Qibla Direction",
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isArabic) "القبلة $qiblaText" else "Qibla $qiblaText",
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
