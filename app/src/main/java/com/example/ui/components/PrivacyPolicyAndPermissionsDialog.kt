package com.example.ui.components

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper

private data class PermissionDisclosureItem(
    val id: String,
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val purposeAr: String,
    val purposeEn: String,
    val isOptional: Boolean,
    val isGranted: Boolean
)

/**
 * Google Play Policy compliant in-app Privacy Policy, Data Safety pledge,
 * and live Permissions Transparency Dashboard for «مؤذن عمر».
 */
@Composable
fun PrivacyPolicyAndPermissionsDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val permissionsList = remember(context) { buildLivePermissionDisclosures(context) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0030B16))
                .padding(horizontal = 12.dp, vertical = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .fillMaxHeight(0.92f)
                    .testTag("privacy_policy_permissions_dialog")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0A243F), Color(0xFF0E3A3A))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.22f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = GoldAccentLight,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) "سياسة الخصوصية وشفافية الأذونات" else "Privacy Policy & Permissions",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.5.sp
                                    )
                                    Text(
                                        text = if (isArabic) "تطبيق مؤذن عمر • صدقة جارية بدون إعلانات أو تتبع" else "Muezzin Omar • Ad-Free & Privacy-First",
                                        color = GoldAccentLight.copy(alpha = 0.9f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .testTag("close_privacy_policy_dialog_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Close",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Scrollable Policy & Live Permission Inspector
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Data Safety Pledge Card
                        item(key = "data_safety_pledge") {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = EmeraldPrimary.copy(alpha = 0.12f)
                                ),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.GppGood,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (isArabic) "التزامنا بحماية خصوصيتك وأمان بياناتك" else "Our Data Safety & Privacy Commitment",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    val pledges = if (isArabic) {
                                        listOf(
                                            "• لا توجد أي إعلانات أو شبكات تتبع تسويقية داخل التطبيق نهائياً.",
                                            "• لا يتم بيع أو مشاركة بيانات موقعك أو عباداتك مع أي طرف ثالث.",
                                            "• جميع بياناتك (المواقيت، الأذكار، الختمة، التسبيح، الصيام) محفوظة محلياً على جهازك أولاً.",
                                            "• تسجيل الدخول بحساب جوجل اختياري تماماً ويُستخدم فقط عند رغبتك في مزامنة الختمة السحابية.",
                                            "• يمكنك حذف كافة بياناتك المحلية في أي وقت عبر زر «استعادة الضبط الافتراضي» في الإعدادات."
                                        )
                                    } else {
                                        listOf(
                                            "• Zero advertisements and zero marketing or ad-tracking SDKs.",
                                            "• Your location and worship records are never sold or shared with third parties.",
                                            "• All prayer settings, Khatmah, Azkar, Tasbih, and fasting logs stay stored locally on your device.",
                                            "• Google Sign-In is strictly optional and used only if you choose cloud Khatmah sync.",
                                            "• You can erase all local data anytime using Reset to Default Settings."
                                        )
                                    }
                                    pledges.forEach { line ->
                                        Text(
                                            text = line,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Permissions Section Title
                        item(key = "permissions_header") {
                            Text(
                                text = if (isArabic) "لماذا يطلب التطبيق هذه الأذونات؟ (الحالة المباشرة)" else "Why These Permissions Are Used (Live Status)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // 3. Live Permission Disclosure Cards
                        items(permissionsList, key = { it.id }) { perm ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (perm.isGranted) EmeraldPrimary.copy(alpha = 0.4f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (perm.isGranted) EmeraldPrimary.copy(alpha = 0.16f)
                                                else GoldAccent.copy(alpha = 0.16f)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = perm.icon,
                                            contentDescription = null,
                                            tint = if (perm.isGranted) EmeraldPrimary else GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isArabic) perm.titleAr else perm.titleEn,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (perm.isGranted) EmeraldPrimary.copy(alpha = 0.18f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                ) {
                                                    if (perm.isGranted) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = EmeraldPrimary,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = when {
                                                            perm.isGranted -> if (isArabic) "مفعّل" else "Granted"
                                                            perm.isOptional -> if (isArabic) "اختياري" else "Optional"
                                                            else -> if (isArabic) "غير مفعّل" else "Not Granted"
                                                        },
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (perm.isGranted) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = if (isArabic) perm.purposeAr else perm.purposeEn,
                                            fontSize = 11.5.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Terms & Network Disclosure
                        item(key = "terms_and_network") {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(13.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isArabic) "شروط الاستخدام والاتصال بالإنترنت" else "Terms of Use & Network Access",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = if (isArabic) {
                                            "يُستخدم الاتصال بالإنترنت فقط لتحميل صفحات المصحف والتلاوات الصوتية وبث إذاعات القرآن والبحث عن المساجد القريبة، بينما تعمل مواقيت الصلاة والأذان والأذكار والقبلة دون إنترنت تماماً. التطبيق وقفٌ رقمي مجاني للاستخدام الشخصي والدعوي."
                                        } else {
                                            "Internet access is used solely for downloading Quran pages, audio recitations, live Quran radio streams, and nearby mosque lookups. Prayer times, Adhan, Azkar, and Qibla work 100% offline. This app is provided free as an ad-free charitable project."
                                        },
                                        fontSize = 11.5.sp,
                                        lineHeight = 17.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Footer Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                HapticHelper.vibrateTick(context)
                                try {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                    context.startActivity(intent)
                                } catch (_: Throwable) {}
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1.15f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_app_system_permissions_button")
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "إدارة أذونات النظام" else "Manage Permissions",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .minimumInteractiveComponentSize()
                                .testTag("accept_close_privacy_policy_button")
                        ) {
                            Text(
                                text = if (isArabic) "فهمت" else "Got It",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildLivePermissionDisclosures(context: Context): List<PermissionDisclosureItem> {
    val hasLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val hasNotifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else true

    val hasExactAlarm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.canScheduleExactAlarms() == true
        } catch (_: Throwable) { true }
    } else true

    val hasBatteryExemption = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } catch (_: Throwable) { false }
    } else true

    val hasCamera = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    val hasMic = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    val hasDnd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.isNotificationPolicyAccessGranted == true
        } catch (_: Throwable) { false }
    } else true

    return listOf(
        PermissionDisclosureItem(
            id = "location",
            icon = Icons.Default.LocationOn,
            titleAr = "الموقع الجغرافي (أثناء الاستخدام فقط)",
            titleEn = "Location (While Using the App)",
            purposeAr = "لحساب مواقيت الصلاة بدقة حسب مدينتك، وتحديد اتجاه القبلة، وإظهار المساجد القريبة. يمكنك أيضاً اختيار مدينتك يدوياً دون منح الإذن.",
            purposeEn = "Calculates accurate prayer times, Qibla direction, and nearby mosques. You can also select any city manually without granting GPS.",
            isOptional = true,
            isGranted = hasLocation
        ),
        PermissionDisclosureItem(
            id = "notifications",
            icon = Icons.Default.NotificationsActive,
            titleAr = "الإشعارات وتنبيهات الأذان",
            titleEn = "Notifications & Adhan Alerts",
            purposeAr = "لعرض تنبيهات دخول وقت الصلاة، الإقامة، الأذكار اليومية، وتذكير الورد القرآني.",
            purposeEn = "Displays timely Adhan, Iqama, daily Athkar, and Quran reading reminders.",
            isOptional = false,
            isGranted = hasNotifications
        ),
        PermissionDisclosureItem(
            id = "exact_alarm",
            icon = Icons.Default.Alarm,
            titleAr = "التنبيهات الدقيقة (Exact Alarms)",
            titleEn = "Exact Alarms",
            purposeAr = "لضمان رفع الأذان في اللحظة الشرعية الدقيقة دون تأخير من نظام توفير الطاقة.",
            purposeEn = "Ensures Adhan fires at the exact minute without Android Doze deferral.",
            isOptional = false,
            isGranted = hasExactAlarm
        ),
        PermissionDisclosureItem(
            id = "battery",
            icon = Icons.Default.BatteryChargingFull,
            titleAr = "استثناء تحسين البطارية",
            titleEn = "Battery Optimization Exemption",
            purposeAr = "اختياري لضمان استمرار منبهات الفجر والأذان في الخلفية على الأجهزة ذات القيود الصارمة.",
            purposeEn = "Optional safeguard to prevent background Adhan alerts from being killed in deep sleep.",
            isOptional = true,
            isGranted = hasBatteryExemption
        ),
        PermissionDisclosureItem(
            id = "camera",
            icon = Icons.Default.CameraAlt,
            titleAr = "الكاميرا (للقبلة بالواقع المعزز فقط)",
            titleEn = "Camera (AR Qibla Mode Only)",
            purposeAr = "تُستخدم فقط لعرض اتجاه الكعبة المشرفة مباشرة عبر الكاميرا. لا يلتقط التطبيق أو يحفظ أو يرسل أي صور مطلقاً.",
            purposeEn = "Used exclusively to overlay the Kaaba direction in AR Qibla view. No photos or videos are captured, saved, or uploaded.",
            isOptional = true,
            isGranted = hasCamera
        ),
        PermissionDisclosureItem(
            id = "microphone",
            icon = Icons.Default.Mic,
            titleAr = "الميكروفون (لمعلّم التجويد والتسميع فقط)",
            titleEn = "Microphone (Tajweed & Hifz Practice)",
            purposeAr = "يُستخدم محلياً فقط أثناء تدريبك الصوتي في قسم التسميع ومعلّم التجويد، ولا يتم إرسال أي صوت لخوادم خارجية.",
            purposeEn = "Used strictly on-device while practicing Quran memorization or Tajweed. No audio is transmitted externally.",
            isOptional = true,
            isGranted = hasMic
        ),
        PermissionDisclosureItem(
            id = "dnd",
            icon = Icons.Default.DoNotDisturbOn,
            titleAr = "الوصول لوضع عدم الإزعاج (المسجد الصامت)",
            titleEn = "Do Not Disturb Access (Mosque Silent Mode)",
            purposeAr = "اختياري لتفعيل وضع الصامت تلقائياً أثناء الصلاة في المسجد ثم إعادة صوت الهاتف بعد انتهائها.",
            purposeEn = "Optional feature to automatically silence your phone during Mosque prayer time and restore ringer afterward.",
            isOptional = true,
            isGranted = hasDnd
        )
    )
}
