package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Live AR Camera Qibla View powered by CameraX + Device Azimuth Sensor.
 * Displays a dynamic Kaaba beacon aligned to the real-world Qibla bearing.
 */
@Composable
fun ArQiblaCameraView(
    sensorAzimuth: Float,
    qiblaBearing: Double,
    distanceKm: Double,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Signed angular difference in [-180, +180]: positive means turn right, negative means turn left
    val signedDelta = remember(sensorAzimuth, qiblaBearing) {
        var diff = (qiblaBearing.toFloat() - sensorAzimuth) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        diff
    }
    val absDelta = abs(signedDelta)
    val isLockedOn = absDelta <= 4.5f

    if (!hasCameraPermission) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isArabic) "إذن الكاميرا للقبلة بالواقع المعزز (AR)" else "Camera Permission for AR Qibla",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isArabic) {
                        "تُستخدم الكاميرا فقط لعرض اتجاه الكعبة المشرفة مباشرة فوق المشهد الحقيقي دون التقاط أو حفظ أي صور."
                    } else {
                        "Camera is used solely to overlay the Kaaba direction on the live view. No photos or videos are recorded."
                    },
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ar_qibla_request_camera_btn")
                ) {
                    Text(
                        text = if (isArabic) "السماح بالكاميرا وتشغيل AR" else "Grant Camera & Start AR",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0A1412))
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val previewView = remember {
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        }

        DisposableEffect(lifecycleOwner) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            val executor = ContextCompat.getMainExecutor(context)
            var providerRef: ProcessCameraProvider? = null
            cameraProviderFuture.addListener({
                try {
                    val provider = cameraProviderFuture.get()
                    providerRef = provider
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                    cameraError = null
                } catch (e: Exception) {
                    cameraError = e.localizedMessage
                }
            }, executor)
            onDispose {
                try {
                    providerRef?.unbindAll()
                } catch (_: Throwable) {}
            }
        }

        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle Center Reticle & Horizon Ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val ringColor = if (isLockedOn) Color(0xFF10B981) else GoldAccent.copy(alpha = 0.7f)
            drawCircle(
                color = ringColor,
                radius = 52.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = if (isLockedOn) 3.5.dp.toPx() else 2.dp.toPx())
            )
            // Horizon guide line
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(24.dp.toPx(), cy),
                end = Offset(size.width - 24.dp.toPx(), cy),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Top HUD Status Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isLockedOn) Color(0xDD065F46) else Color(0xCC0D1B17),
            border = BorderStroke(1.dp, if (isLockedOn) Color(0xFF34D399) else GoldAccent.copy(alpha = 0.55f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp, start = 14.dp, end = 14.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    tint = if (isLockedOn) Color(0xFF34D399) else GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when {
                        isLockedOn -> if (isArabic) "🕋 الكعبة المشرفة أمامك مباشرة ✓" else "🕋 Holy Kaaba Directly Ahead ✓"
                        signedDelta > 0f -> if (isArabic) "اتجه يميناً بمقدار ${absDelta.roundToInt()}° →" else "Turn Right ${absDelta.roundToInt()}° →"
                        else -> if (isArabic) "← اتجه يساراً بمقدار ${absDelta.roundToInt()}°" else "← Turn Left ${absDelta.roundToInt()}°"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }

        // Dynamic Floating Kaaba Beacon positioned horizontally inside camera FOV (±45°)
        val normalizedX = (signedDelta / 45f).coerceIn(-1f, 1f)
        val xOffsetPx = (normalizedX * (widthPx * 0.36f)).roundToInt()

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isLockedOn) Color(0xEE065F46) else Color(0xDD111827),
            border = BorderStroke(2.dp, if (isLockedOn) Color(0xFF34D399) else GoldAccent),
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(xOffsetPx, 0) }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🕋", fontSize = 30.sp)
                Text(
                    text = if (isArabic) "القبلة" else "Qibla",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Text(
                    text = String.format(Locale.US, "%.0f°", qiblaBearing),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Left / Right Out-of-FOV Turn Indicators
        if (signedDelta < -25f) {
            Surface(
                shape = CircleShape,
                color = GoldAccent,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color(0xFF0A1914), modifier = Modifier.size(28.dp))
                }
            }
        } else if (signedDelta > 25f) {
            Surface(
                shape = CircleShape,
                color = GoldAccent,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF0A1914), modifier = Modifier.size(28.dp))
                }
            }
        }

        // Bottom Telemetry Bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xCC0D1B17),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp, start = 14.dp, end = 14.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) {
                        "المسافة لمكة: ${String.format(Locale.US, "%,.0f", distanceKm)} كم"
                    } else {
                        "To Makkah: ${String.format(Locale.US, "%,.0f", distanceKm)} km"
                    },
                    color = GoldAccentLight,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) {
                        "زاوية الهاتف: ${sensorAzimuth.roundToInt()}°"
                    } else {
                        "Heading: ${sensorAzimuth.roundToInt()}°"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (cameraError != null) {
            Text(
                text = if (isArabic) "تعذر فتح الكاميرا على هذا الجهاز، يمكنك استخدام البوصلة التقليدية" else "Camera unavailable on this device",
                color = Color(0xFFFCA5A5),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 58.dp)
                    .background(Color(0xCC000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
