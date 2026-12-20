package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.ArQiblaCameraView
import com.example.ui.components.KaabaRadarMapView
import com.example.ui.components.QiblaCompassView
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun QiblaScreen(
    sensorAzimuth: Float,
    qiblaBearing: Double,
    distanceKm: Double,
    accuracyStatus: Int,
    settings: AppSettings,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenCitySelector: () -> Unit,
    onBack: () -> Unit = {}
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val context = androidx.compose.ui.platform.LocalContext.current
    var wasAligned by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var isArCameraMode by remember { mutableStateOf(false) }

    val diffAngle = kotlin.math.abs(sensorAzimuth - qiblaBearing.toFloat())
    val isAligned = diffAngle <= 3.0f || diffAngle >= 357.0f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            com.example.util.HapticHelper.vibrateQiblaLock(context)
        }
        wasAligned = isAligned
    }

    DisposableEffect(Unit) {
        onStartCompass()
        onDispose {
            onStopCompass()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "اتجاه القبلة والكعبة" else "Qibla Direction",
            subtitle = (if (isArabic) settings.customCityNameAr else settings.customCityNameEn).ifBlank { null },
            isArabic = isArabic,
            isDark = settings.isDarkTheme,
            leadingIcon = Icons.Default.CompassCalibration,
            onBack = onBack,
            backTestTag = "qibla_back_button",
            trailingContent = {
                IconButton(
                    onClick = onOpenCitySelector,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = if (isArabic) "تغيير المدينة" else "Select City",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode Switcher: Compass vs AR Camera Qibla
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { isArCameraMode = false },
                    shape = RoundedCornerShape(12.dp),
                    color = if (!isArCameraMode) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = if (!isArCameraMode) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "البوصلة والخريطة" else "Compass & Map",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isArCameraMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { isArCameraMode = true },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isArCameraMode) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = if (isArCameraMode) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "الكاميرا AR 🕋" else "AR Camera 🕋",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isArCameraMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isArCameraMode) {
                ArQiblaCameraView(
                    sensorAzimuth = sensorAzimuth,
                    qiblaBearing = qiblaBearing,
                    distanceKm = distanceKm,
                    isArabic = isArabic
                )
            } else {
                // Qibla Alignment Banner
                if (isAligned) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0F4738))
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "🕋 أنت الآن في اتجاه الكعبة المشرفة مباشرة ✓" else "🕋 You are directly facing the Holy Kaaba ✓",
                            style = MaterialTheme.typography.titleSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Visual Compass Canvas
                QiblaCompassView(
                    sensorAzimuth = sensorAzimuth,
                    qiblaBearing = qiblaBearing,
                    distanceKm = distanceKm,
                    accuracyStatus = accuracyStatus,
                    language = settings.language
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Kaaba Radar Map
                KaabaRadarMapView(
                    userLat = settings.customLatitude,
                    userLng = settings.customLongitude,
                    qiblaBearing = qiblaBearing,
                    distanceKm = distanceKm,
                    language = settings.language
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Location Controls Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (isArabic) "إعدادات موقع القبلة والبوصلة" else "Location & Compass Calibration",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRequestLocation,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(
                                text = if (isArabic) "تحديد الموقع GPS" else "GPS Location",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenCitySelector,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = if (isArabic) "اختر مدينة" else "Select City",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showCalibrationDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.CompassCalibration, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "معايرة الحساس (حركة رقم 8)" else "Calibrate Compass Sensor (Figure 8)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }
    }

    if (showCalibrationDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showCalibrationDialog = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(GoldAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♾️", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isArabic) "معايرة بوصلة القبلة" else "Compass Calibration",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isArabic)
                            "قم بتحريك هاتفك في الهواء على شكل رقم 8 بالإنجليزي (∞) ثلاث مرات متتالية، لضبط حساس المجال المغناطيسي وضمان دقة اتجاه القبلة بنسبة 100%."
                        else
                            "Wave your phone in a figure-8 motion (∞) three times in the air to calibrate the magnetometer sensor and achieve 100% compass accuracy.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { showCalibrationDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isArabic) "تمت المعايرة ✓" else "Done ✓", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
