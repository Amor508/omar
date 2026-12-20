package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.CairoFontFamily

/**
 * Dialog shown ONLY to users who updated the app from a previous version.
 */
@Composable
fun WhatsNewV16Dialog(
    isArabic: Boolean,
    previousVersionName: String = "1.8",
    currentVersionName: String = BuildConfig.VERSION_NAME,
    onDismiss: () -> Unit
) {
    val sapphireDark = Color(0xFF0A1D33)
    val sapphireMid = Color(0xFF15455C)
    val goldBright = Color(0xFFF9E29C)
    val goldRich = Color(0xFFE9C46A)

    val improvements = if (isArabic) {
        listOf(
            "⏱️ تنبيه ما قبل الأذان مباشرة (0–45 ثانية): تحكم دقيق بالثواني مع أصوات بشرية مخصصة لكل صلاة أو التناوب بينها.",
            "🌙 إمساكية ذكية لأي دولة وشهر هجري: حفظ ومشاركة الإمساكية بتوقيت الدولة المختارة وطريقة حسابها المحلية، مع ظهور صف «الإمساك» في رمضان فقط.",
            "⚙️ إعدادات مطوّرة ومُنسّقة بالكامل: تنظيم شامل بلا تكرار مع البحث السريع ومعالج التهيئة، وضبط مذهب العصر الافتراضي على المذاهب الثلاثة.",
            "🤍 دعاء يومي لطيف (مرة واحدة يومياً): رسالة دعاء يومية منبثقة داخل التطبيق وإشعار يومي هادئ دون إزعاج أو تكرار.",
            "🛡️ استقرار وحفظ متكاملان: توحيد التخزين المباشر بعد إعادة التشغيل، تحسين النسخ الاحتياطي، ومواءمة الأذونات مع سياسات متجر Google Play."
        )
    } else {
        listOf(
            "⏱️ Immediate Pre-Adhan Call (0–45s): Fine second-level timing before Adhan with per-prayer human voices and multi-sound rotation.",
            "🌙 Smart Multi-Country Imsakiya: Export & share schedules in each city's local timezone and calculation method, showing the Imsak row only in Ramadan.",
            "⚙️ Redesigned Unified Settings: Clean layout free of duplicates with instant search, Quick Setup Wizard, and Three-Madhabs default for Asr.",
            "🤍 Gentle Once-Daily Dua: A serene daily Dua popup and once-daily notification with strict once-per-day deduplication.",
            "🛡️ Stronger Reliability & Store Compliance: Unified Direct Boot storage, seamless backup/restore, and Google Play policy-aligned permissions."
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = sapphireDark),
                border = BorderStroke(1.5.dp, goldRich.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 24.dp)
                    .testTag("whats_new_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = goldRich.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, goldBright),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.NewReleases,
                                contentDescription = null,
                                tint = goldBright,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isArabic) "الجديد في «مؤذن عمر» الإصدار $currentVersionName ✨"
                        else "What's New in Muezzin Omar v$currentVersionName ✨",
                        fontFamily = CairoFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = sapphireMid,
                        border = BorderStroke(1.dp, goldRich.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = goldBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) {
                                    "من ($previousVersionName) ⬅ الإصدار الجديد ($currentVersionName)"
                                } else {
                                    "From v$previousVersionName ➔ New in v$currentVersionName"
                                },
                                fontFamily = CairoFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            improvements.forEach { item ->
                                Text(
                                    text = item,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.5.sp,
                                    color = Color.White.copy(alpha = 0.92f),
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = goldRich,
                            contentColor = Color(0xFF071324)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("whats_new_dismiss_button")
                    ) {
                        Text(
                            text = if (isArabic) "بدء استخدام مؤذن عمر $currentVersionName" else "Start Using Muezzin Omar v$currentVersionName",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
