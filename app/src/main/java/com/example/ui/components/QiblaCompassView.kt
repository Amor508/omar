package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.theme.GoldAccent
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaCompassView(
    sensorAzimuth: Float,
    qiblaBearing: Double,
    distanceKm: Double,
    accuracyStatus: Int,
    language: AppLanguage
) {
    val isArabic = language == AppLanguage.ARABIC

    // Relative angle between device heading and Qibla
    val relativeQiblaAngle = ((qiblaBearing - sensorAzimuth + 360) % 360).toFloat()
    val isAligned = abs(relativeQiblaAngle) < 4f || abs(relativeQiblaAngle - 360f) < 4f

    val alignmentColor by animateColorAsState(
        targetValue = if (isAligned) Color(0xFF2ECC71) else GoldAccent,
        label = "alignmentColor"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compass Canvas Container
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(1f)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Rotating Compass Outer Dial
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(-sensorAzimuth)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f - 12.dp.toPx()

                // Outer Ring
                drawCircle(
                    color = alignmentColor,
                    center = center,
                    radius = radius,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Inner Disc
                drawCircle(
                    color = alignmentColor.copy(alpha = 0.08f),
                    center = center,
                    radius = radius - 8.dp.toPx()
                )

                // Ticks and Cardinal Directions
                for (angle in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(angle.toDouble())
                    val isMajor = angle % 90 == 0
                    val isMedium = angle % 30 == 0

                    val tickLength = if (isMajor) 18.dp.toPx() else if (isMedium) 12.dp.toPx() else 6.dp.toPx()
                    val strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()

                    val startX = center.x + (radius - tickLength) * sin(angleRad).toFloat()
                    val startY = center.y - (radius - tickLength) * cos(angleRad).toFloat()
                    val endX = center.x + radius * sin(angleRad).toFloat()
                    val endY = center.y - radius * cos(angleRad).toFloat()

                    drawLine(
                        color = if (isMajor) alignmentColor else alignmentColor.copy(alpha = 0.5f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = strokeWidth
                    )
                }

                // Qibla Pointer Arrow (towards Kaaba)
                rotate(degrees = qiblaBearing.toFloat(), pivot = center) {
                    val arrowPath = Path().apply {
                        moveTo(center.x, center.y - radius + 20.dp.toPx())
                        lineTo(center.x - 14.dp.toPx(), center.y - radius + 55.dp.toPx())
                        lineTo(center.x + 14.dp.toPx(), center.y - radius + 55.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = arrowPath,
                        color = alignmentColor
                    )
                }
            }

            // Fixed Center Kaaba Badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(alignmentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = "Kaaba Qibla Center",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Alignment Status Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isAligned) Color(0xFF2ECC71).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Default.CheckCircle else Icons.Default.Mosque,
                        contentDescription = "Qibla Status",
                        tint = if (isAligned) Color(0xFF2ECC71) else GoldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAligned) {
                            if (isArabic) "أنت الآن باتجاه القبلة الشريفة تماماً!" else "You are perfectly aligned with Qibla!"
                        } else {
                            val deg = qiblaBearing.toInt()
                            if (isArabic) "اتجاه القبلة: $deg° من الشمال" else "Qibla Direction: $deg° N"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isAligned) Color(0xFF2ECC71) else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isArabic) "المسافة إلى مكة المكرمة: ${distanceKm.toInt()} كم" else "Distance to Makkah: ${distanceKm.toInt()} km",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Calibration Tip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Calibration Tip",
                tint = GoldAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isArabic) "للحصول على أدق نتيجة، حرك الهاتف على شكل رقم 8 لمعايرة البوصلة بعيداً عن المعادن" else "For maximum accuracy, move phone in a figure-8 motion away from metallic objects",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            )
        }
    }
}
