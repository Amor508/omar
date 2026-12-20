package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.QuranAyahMeta
import com.example.data.QuranOfflineRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@Composable
fun UthmaniAyahActionDialog(
    surahNameAr: String,
    surahNameEn: String,
    ayahNumber: Int,
    ayahText: String,
    ayahMeta: QuranAyahMeta?,
    isArabic: Boolean,
    isDark: Boolean,
    isRecitingThisAyah: Boolean,
    isBookmarked: Boolean,
    isSavedReadingMark: Boolean,
    isSajdahAyah: Boolean,
    activeFontFamily: FontFamily,
    onPlayOrPause: () -> Unit,
    onOpenTafseer: () -> Unit,
    onSaveReadingMark: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenSajdahDua: () -> Unit,
    onCopyAyah: () -> Unit,
    onShareAyahCard: () -> Unit,
    onDismiss: () -> Unit,
    existingNote: String = "",
    onSaveNote: ((String) -> Unit)? = null
) {
    val containerColor = if (isDark) Color(0xFF0A1D28) else Color(0xFFFFFBF0)
    val textColor = if (isDark) Color.White else Color(0xFF1A2421)
    val subtitleColor = if (isDark) GoldAccentLight else Color(0xFF6B531B)
    var isNoteEditorExpanded by remember(ayahNumber) { mutableStateOf(existingNote.isNotBlank()) }
    var noteDraft by remember(ayahNumber, existingNote) { mutableStateOf(existingNote) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.5.dp, GoldAccent),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("uthmani_ayah_action_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) {
                                "سورة $surahNameAr • الآية ${QuranOfflineRepository.toArabicDigits(ayahNumber)}"
                            } else {
                                "$surahNameEn • Ayah $ayahNumber"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                fontSize = 18.sp
                            )
                        )
                        ayahMeta?.let { meta ->
                            val hizbLabel = QuranOfflineRepository.formatHizbRubLabel(meta.hizbQuarter, isArabic)
                            Text(
                                text = if (isArabic) {
                                    "الجزء ${QuranOfflineRepository.toArabicDigits(meta.juz)} • $hizbLabel • ص ${QuranOfflineRepository.toArabicDigits(meta.page)}"
                                } else {
                                    "Juz ${meta.juz} • $hizbLabel • p.${meta.page}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = subtitleColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ayah_action_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = subtitleColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Ayah Preview Frame
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF10281E) else Color(0xFFF5EBD7),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ayahText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = activeFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            letterSpacing = 0.sp,
                            color = textColor,
                            textAlign = TextAlign.Center,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Row: Play + Tafseer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPlayOrPause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("ayah_action_play_btn")
                    ) {
                        Icon(
                            imageVector = if (isRecitingThisAyah) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRecitingThisAyah) {
                                if (isArabic) "إيقاف التلاوة" else "Pause"
                            } else {
                                if (isArabic) "استماع من الآية" else "Play Ayah"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Button(
                        onClick = onOpenTafseer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF081C32),
                            contentColor = GoldAccentLight
                        ),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("ayah_action_tafseer_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تفسير الآية" else "Tafseer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Actions Grid: Reading Mark + Bookmark + Copy + Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AyahActionTile(
                        icon = Icons.Default.PushPin,
                        label = if (isSavedReadingMark) {
                            if (isArabic) "موضعك الحالي ✓" else "Current Mark ✓"
                        } else {
                            if (isArabic) "حفظ موضع الوقوف" else "Reading Mark"
                        },
                        highlighted = isSavedReadingMark,
                        isDark = isDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ayah_action_save_mark_btn"),
                        onClick = onSaveReadingMark
                    )
                    AyahActionTile(
                        icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        label = if (isBookmarked) {
                            if (isArabic) "محفوظة ★" else "Saved ★"
                        } else {
                            if (isArabic) "إشارة مرجعية" else "Bookmark"
                        },
                        highlighted = isBookmarked,
                        isDark = isDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ayah_action_bookmark_btn"),
                        onClick = onToggleBookmark
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AyahActionTile(
                        icon = Icons.Default.ContentCopy,
                        label = if (isArabic) "نسخ الآية" else "Copy",
                        highlighted = false,
                        isDark = isDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ayah_action_copy_btn"),
                        onClick = onCopyAyah
                    )
                    AyahActionTile(
                        icon = Icons.Default.Share,
                        label = if (isArabic) "مشاركة كبطاقة" else "Share Card",
                        highlighted = false,
                        isDark = isDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ayah_action_share_btn"),
                        onClick = onShareAyahCard
                    )
                }

                if (onSaveNote != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AyahActionTile(
                        icon = Icons.Default.EditNote,
                        label = if (existingNote.isNotBlank()) {
                            if (isArabic) "ملاحظة وتدبّر محفوظ 📝" else "Saved Note 📝"
                        } else {
                            if (isArabic) "إضافة ملاحظة أو تدبّر 📝" else "Add Personal Note 📝"
                        },
                        highlighted = existingNote.isNotBlank() || isNoteEditorExpanded,
                        isDark = isDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_action_note_toggle_btn"),
                        onClick = { isNoteEditorExpanded = !isNoteEditorExpanded }
                    )

                    AnimatedVisibility(visible = isNoteEditorExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { noteDraft = it },
                                label = {
                                    Text(
                                        if (isArabic) "اكتب تدبّرك أو خاطرتك حول الآية"
                                        else "Write your reflection on this Ayah"
                                    )
                                },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ayah_action_note_input")
                            )
                            Button(
                                onClick = {
                                    onSaveNote(noteDraft.trim())
                                    if (noteDraft.isBlank()) isNoteEditorExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("ayah_action_note_save_btn")
                            ) {
                                Text(
                                    text = if (isArabic) "حفظ الملاحظة في المحفوظات ✓" else "Save Note ✓",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }

                if (isSajdahAyah) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenSajdahDua,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFD97706)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("ayah_action_sajdah_btn")
                    ) {
                        Text(
                            text = if (isArabic) "۩ عرض دعاء سجود التلاوة" else "۩ Prostration Dua",
                            color = Color(0xFFD97706),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahActionTile(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) {
            GoldAccent.copy(alpha = if (isDark) 0.24f else 0.18f)
        } else {
            if (isDark) Color(0xFF102430) else Color(0xFFF3EFE3)
        },
        border = BorderStroke(
            width = if (highlighted) 1.2.dp else 0.8.dp,
            color = if (highlighted) GoldAccent else GoldAccent.copy(alpha = 0.35f)
        ),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) GoldAccent else (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                maxLines = 1
            )
        }
    }
}
