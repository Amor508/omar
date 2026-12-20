package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.theme.GoldAccent
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KaabaRadarMapView(
    userLat: Double,
    userLng: Double,
    qiblaBearing: Double,
    distanceKm: Double,
    language: AppLanguage
) {
    val isArabic = language == AppLanguage.ARABIC

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Radar Map",
                        tint = GoldAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "خريطة القبلة التفاعلية (الموقع والرادار)" else "Interactive Kaaba Qibla Radar Map",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Radar Map Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width.coerceAtMost(size.height) / 2f - 10.dp.toPx()

                    // Radar Concentric Circles
                    drawCircle(color = GoldAccent.copy(alpha = 0.2f), center = center, radius = radius, style = Stroke(2.dp.toPx()))
                    drawCircle(color = GoldAccent.copy(alpha = 0.15f), center = center, radius = radius * 0.66f, style = Stroke(1.5.dp.toPx()))
                    drawCircle(color = GoldAccent.copy(alpha = 0.1f), center = center, radius = radius * 0.33f, style = Stroke(1.dp.toPx()))

                    // Radar Grid Crosshair
                    drawLine(color = GoldAccent.copy(alpha = 0.2f), start = Offset(center.x, 0f), end = Offset(center.x, size.height), strokeWidth = 1.dp.toPx())
                    drawLine(color = GoldAccent.copy(alpha = 0.2f), start = Offset(0f, center.y), end = Offset(size.width, center.y), strokeWidth = 1.dp.toPx())

                    // Direction Line to Kaaba
                    val bearingRad = Math.toRadians(qiblaBearing)
                    val targetX = center.x + radius * sin(bearingRad).toFloat()
                    val targetY = center.y - radius * cos(bearingRad).toFloat()

                    drawLine(
                        color = GoldAccent,
                        start = center,
                        end = Offset(targetX, targetY),
                        strokeWidth = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )

                    // User Location Center Dot
                    drawCircle(color = Color(0xFF2ECC71), center = center, radius = 8.dp.toPx())
                    drawCircle(color = Color.White, center = center, radius = 4.dp.toPx())

                    // Kaaba Destination Dot
                    drawCircle(color = GoldAccent, center = Offset(targetX, targetY), radius = 12.dp.toPx())
                }

                // Overlay Labels: User Position & Kaaba
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    // User Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isArabic) "موقعك الحالي" else "Your Location",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.sp)
                        )
                    }

                    // Kaaba Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldAccent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Mosque, contentDescription = "Kaaba", tint = Color.Black, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "الكعبة المشرفة (مكة)" else "Kaaba (Makkah)",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = if (isArabic) "خط العرض" else "Latitude", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(text = "${String.format("%.4f", userLat)}°", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = if (isArabic) "خط الطول" else "Longitude", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(text = "${String.format("%.4f", userLng)}°", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = if (isArabic) "المسافة إلى الكعبة" else "Distance", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text(text = "${distanceKm.toInt()} كم", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = GoldAccent))
                }
            }
        }
    }
}
