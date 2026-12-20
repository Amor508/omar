package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CairoFontFamily
import com.example.util.AppShareHelper
import com.example.util.AppShareType

private val EmeraldPrimary = Color(0xFF155E75)
private val EmeraldDark = Color(0xFF0A1D33)
private val EmeraldCard = Color(0xFF103552)
private val GoldAccent = Color(0xFFD4AF37)
private val GoldAccentLight = Color(0xFFFFDF6D)

@Composable
fun AppShareDialog(
    isArabic: Boolean = true,
    downloadUrl: String = AppShareHelper.DEFAULT_DOWNLOAD_URL,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(AppShareType.COMPREHENSIVE) }
    var currentUrl by remember { mutableStateOf(downloadUrl.ifBlank { AppShareHelper.DEFAULT_DOWNLOAD_URL }) }

    val currentText = remember(selectedType, currentUrl) {
        when (selectedType) {
            AppShareType.COMPREHENSIVE -> AppShareHelper.getComprehensiveMessage(currentUrl)
            AppShareType.QUICK_STATUS -> AppShareHelper.getQuickStatusMessage(currentUrl)
            AppShareType.ENGLISH -> AppShareHelper.getEnglishMessage(currentUrl)
            AppShareType.IMAGE_CARD -> ""
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF071628),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.2f))
                                .border(1.dp, GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isArabic) "مشاركة التطبيق كصدقة جارية 📲" else "Share App as Ongoing Sadaqah 📲",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = CairoFontFamily
                                )
                            )
                            Text(
                                text = if (isArabic) "«مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ» 🌟" else "Share and multiply your rewards 🌟",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccentLight.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontFamily = CairoFontFamily
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Format Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF051120))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabChip(
                        title = if (isArabic) "الشاملة 📜" else "Full 📜",
                        isSelected = selectedType == AppShareType.COMPREHENSIVE,
                        onClick = { selectedType = AppShareType.COMPREHENSIVE },
                        modifier = Modifier.weight(1f)
                    )
                    TabChip(
                        title = if (isArabic) "للحالات ⚡" else "Status ⚡",
                        isSelected = selectedType == AppShareType.QUICK_STATUS,
                        onClick = { selectedType = AppShareType.QUICK_STATUS },
                        modifier = Modifier.weight(1f)
                    )
                    TabChip(
                        title = if (isArabic) "بطاقة مصورة 🖼️" else "Image 🖼️",
                        isSelected = selectedType == AppShareType.IMAGE_CARD,
                        onClick = { selectedType = AppShareType.IMAGE_CARD },
                        modifier = Modifier.weight(1f)
                    )
                    TabChip(
                        title = "English 🌐",
                        isSelected = selectedType == AppShareType.ENGLISH,
                        onClick = { selectedType = AppShareType.ENGLISH },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Content / Preview Section (Scrollable)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmeraldDark)
                        .border(1.dp, GoldAccent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    if (selectedType == AppShareType.IMAGE_CARD) {
                        // Visual Card Preview
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .padding(vertical = 8.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldCard),
                                border = BorderStroke(1.5.dp, GoldAccent)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        color = GoldAccentLight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = CairoFontFamily
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "«مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ»",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        fontFamily = CairoFontFamily
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "[رواه الإمام مسلم في صحيحه]",
                                        color = GoldAccent.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        fontFamily = CairoFontFamily
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "🕌 مُؤَذِّنُ عُمَرْ للمواقيت والقرآن والأذكار\n✨ صدقة جارية مجانية 100% وخالٍ تماماً من الإعلانات",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp,
                                        fontFamily = CairoFontFamily
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (isArabic)
                                    "✨ سيتم توليد بطاقة دعوية ملكية عالية الدقة ومشاركتها مباشرة كصورة (PNG) عبر واتساب وحالات التواصل."
                                else
                                    "✨ A high-resolution Royal Islamic card will be generated and shared as an image.",
                                color = GoldAccentLight.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center,
                                fontFamily = CairoFontFamily,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        // Text Preview
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = currentText,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                lineHeight = 21.sp,
                                fontFamily = if (selectedType == AppShareType.ENGLISH) FontFamily.Default else CairoFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedType != AppShareType.IMAGE_CARD) {
                        OutlinedButton(
                            onClick = {
                                AppShareHelper.copyToClipboard(
                                    context = context,
                                    text = currentText,
                                    toastMessage = if (isArabic) "تم نسخ نص الرسالة بنجاح 📋" else "Share message copied to clipboard 📋"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = GoldAccentLight
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "نسخ النص 📋" else "Copy Text 📋",
                                fontWeight = FontWeight.Bold,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedType == AppShareType.IMAGE_CARD) {
                                AppShareHelper.shareAsImageCard(context, currentUrl)
                            } else {
                                AppShareHelper.shareText(
                                    context = context,
                                    text = currentText,
                                    chooserTitle = if (isArabic) "مشاركة تطبيق مُؤَذِّنُ عُمَرْ عبر" else "Share Muezzin Omar via"
                                )
                            }
                        },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = Color(0xFF061628)
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedType == AppShareType.IMAGE_CARD) Icons.Default.Image else Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedType == AppShareType.IMAGE_CARD) {
                                if (isArabic) "مشاركة الصورة 🖼️" else "Share Image 🖼️"
                            } else {
                                if (isArabic) "مشاركة الرسالة 🚀" else "Share Message 🚀"
                            },
                            fontWeight = FontWeight.Black,
                            fontFamily = CairoFontFamily,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (isSelected) Modifier.background(Brush.horizontalGradient(listOf(EmeraldPrimary, EmeraldCard)))
                else Modifier.background(Color.Transparent)
            )
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) GoldAccent else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) GoldAccentLight else Color.White.copy(alpha = 0.65f),
                fontFamily = CairoFontFamily,
                fontSize = 11.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}
