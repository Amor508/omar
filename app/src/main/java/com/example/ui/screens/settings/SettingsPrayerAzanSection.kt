package com.example.ui.screens.settings

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.JuristicMethod
import com.example.model.PrayerType
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.model.TawashihRepeatMode
import com.example.service.PrayerAlarmScheduler
import com.example.ui.components.ImmediatePreAdhanSettingsCard
import com.example.ui.components.MinuteDurationControl
import com.example.ui.screens.SettingsCategory
import com.example.ui.screens.SettingsItemRow
import com.example.ui.screens.SettingsSectionCard
import com.example.ui.screens.SettingsToggleRow
import com.example.ui.theme.GoldAccent
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

@Composable
fun PrayerAzanSettingsSections(
    context: Context,
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    isLocating: Boolean,
    isSearching: Boolean,
    showCategory: (SettingsCategory, Array<out String>) -> Boolean,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenCitySelector: () -> Unit,
    onRequestLocation: () -> Unit,
    onPlaySoundPreview: (SoundType) -> Unit,
    onOpenCalcMethodDialog: () -> Unit,
    onOpenManualOffsetDialog: () -> Unit,
    onOpenMuezzinDialog: () -> Unit,
    onOpenAudioLibraryDialog: () -> Unit,
    onOpenTawashihDialog: () -> Unit,
    onSelectPrayerCustomization: (PrayerType) -> Unit,
    onTestAzanOverlay: () -> Unit
) {
    // 1. الموقع وطريقة حساب المواقيت
    if (showCategory(
            SettingsCategory.PRAYER_AZAN,
            arrayOf("موقع", "مدينة", "مواقيت", "حساب", "مذهب", "عصر", "تعديل", "دقائق", "جغرافي", "أوفلاين", "gps", "location", "city", "method", "asr", "offset")
        )
    ) {
        val cityBadge = if (isArabic) settings.customCityNameAr else settings.customCityNameEn
        SettingsSectionCard(
            badgeIcon = Icons.Default.LocationOn,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "الموقع وطريقة حساب المواقيت" else "Location & Calculation Method",
            subtitle = if (isArabic) "اختيار المدينة أو GPS والهيئة الفلكية والتعديلات" else "Offline city, live GPS, authority & offsets",
            statusBadge = cityBadge,
            statusBadgeActive = true
        ) {
            // 1. Offline Location Selection Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("offline_location_selector")
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF0F7F4))
                    .clickable { onOpenCitySelector() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Offline Location", tint = accentColor, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "المدينة النشطة (${settings.customCityNameAr})" else "Active City (${settings.customCityNameEn})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (isArabic) "اختيار مدينة من قاعدة البيانات أوفلاين" else "Select city manually from offline database",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenCitySelector,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor
                ) {
                    Text(
                        text = if (isArabic) "تغيير" else "Change",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF051324) else Color.White,
                            fontSize = 11.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. GPS Update Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_current_location_setting")
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF0B223C) else Color(0xFFE5F3F8))
                    .border(0.8.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable(enabled = !isLocating) { onRequestLocation() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Sync, contentDescription = "GPS", tint = accentColor, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "تحديث الموقع الجغرافي (GPS)" else "Update GPS Location",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        val coordsFormatted = String.format(Locale.US, "%.3f, %.3f", settings.customLatitude, settings.customLongitude)
                        Text(
                            text = if (isLocating) {
                                if (isArabic) "جاري التقاط الإحداثيات..." else "Locating..."
                            } else {
                                if (isArabic) "الإحداثيات: $coordsFormatted • اضغط للتحديث" else "Coords: $coordsFormatted • Tap to update"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = { if (!isLocating) onRequestLocation() },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLocating) accentColor.copy(alpha = 0.6f) else accentColor
                ) {
                    Text(
                        text = if (isLocating) (if (isArabic) "جاري..." else "...") else (if (isArabic) "تحديث GPS" else "Update GPS"),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF061529) else Color.White,
                            fontSize = 11.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            SettingsItemRow(
                icon = Icons.Default.Tune,
                title = if (isArabic) "طريقة الحساب الفلكي" else "Calculation Method",
                subtitle = if (isArabic) settings.calculationMethod.titleAr else settings.calculationMethod.titleEn,
                onClick = onOpenCalcMethodDialog
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsItemRow(
                icon = Icons.Default.Tune,
                title = if (isArabic) "المذهب الفقهي لصلاة العصر" else "Asr Juristic Method",
                subtitle = if (isArabic) settings.juristicMethod.titleAr else settings.juristicMethod.titleEn,
                onClick = {
                    val nextJuristic = if (settings.juristicMethod == JuristicMethod.STANDARD) JuristicMethod.HANAFI else JuristicMethod.STANDARD
                    onUpdateSettings(settings.copy(juristicMethod = nextJuristic))
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsItemRow(
                icon = Icons.Default.Edit,
                title = if (isArabic) "التعديل اليدوي لدقائق الصلوات (±15 د)" else "Manual Time Offsets (±15m)",
                subtitle = if (isArabic) "تقديم أو تأخير دقائق أي صلاة يدوياً" else "Fine-tune minutes per prayer",
                onClick = onOpenManualOffsetDialog
            )
        }
    }

    // 2. المؤذن الموحّد + تخصيص الصلوات الخمس + الإقامة + شاشة الأذان (دمج الكارتين المتداخلين في كارت منسّق بدون تكرار!)
    if (showCategory(
            SettingsCategory.PRAYER_AZAN,
            arrayOf("أذان", "مؤذن", "صوت", "الفجر", "مكتبة", "متنوع", "تنوع", "تخصيص", "صلوات", "ظهر", "جمعة", "عصر", "مغرب", "عشاء", "إقامة", "كلمات", "شاشة الأذان", "دعاء", "بعد الأذان", "azan", "muezzin", "iqama", "prayer", "lyrics")
        )
    ) {
        val enabledPrayersCount = listOf(
            settings.fajrSettings, settings.dhuhrSettings, settings.asrSettings,
            settings.maghribSettings, settings.ishaSettings
        ).count { it.enabled }

        SettingsSectionCard(
            badgeIcon = Icons.Default.Mosque,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "المؤذن والصلوات الخمس والإقامة" else "Muezzin, 5 Prayers & Iqama",
            subtitle = if (isArabic) "المؤذن الافتراضي أو المتنوع، مستوى الصوت، التخصيص المستقل لكل صلاة، والإقامة"
            else "Default/rotating Muezzin, volume, per-prayer setup & Iqama",
            statusBadge = if (isArabic) "$enabledPrayersCount/5 صلوات • ${(settings.azanVolume * 100).toInt()}%"
            else "$enabledPrayersCount/5 • ${(settings.azanVolume * 100).toInt()}%",
            statusBadgeActive = enabledPrayersCount > 0
        ) {
            // 1. Default Muezzin (Single OR Multi-Select — Single Consolidated Entry!)
            val defaultMuezzinSubtitle = if (settings.isVariedAthanEnabled && settings.getVariedAthanPool().size > 1) {
                if (isArabic) "تحديد متعدد • متنوع بين ${settings.getVariedAthanPool().size} مؤذنين"
                else "Multi-select • Rotating ${settings.getVariedAthanPool().size} Muezzins"
            } else {
                if (isArabic) settings.selectedAthanSound.titleAr else settings.selectedAthanSound.titleEn
            }
            SettingsItemRow(
                icon = Icons.Default.Mosque,
                title = if (isArabic) "المؤذن الافتراضي والتنويع (فردي أو متعدد)" else "Default Muezzin & Rotation (Single / Multi)",
                subtitle = defaultMuezzinSubtitle,
                onClick = onOpenMuezzinDialog
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.NightsStay,
                title = if (isArabic) "احترام مؤذني المخصص في مغرب رمضان" else "Keep Custom Muezzin on Ramadan Maghrib",
                subtitle = if (settings.preserveCustomMuezzinInRamadanMaghrib) {
                    if (isArabic) "يؤذن المؤذن الذي اخترته لمغرب رمضان (بدلاً من التبديل التلقائي للشيخ محمد رفعت)" else "Uses your custom Maghrib Muezzin during Ramadan"
                } else {
                    if (isArabic) "تلقائياً يرفع أذان الشيخ محمد رفعت التراثي مع مدفع الإفطار في رمضان" else "Uses classic Sheikh Rifat + Iftar Cannon in Ramadan"
                },
                checked = settings.preserveCustomMuezzinInRamadanMaghrib,
                onCheckedChange = { enabled ->
                    onUpdateSettings(settings.copy(preserveCustomMuezzinInRamadanMaghrib = enabled))
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 2. Full Audio Library
            SettingsItemRow(
                icon = Icons.Default.MusicNote,
                title = if (isArabic) "مكتبة الأصوات والتواشيح الشاملة" else "Full Audio & Tawashih Library",
                subtitle = if (isArabic) "استمع وجرّب كافة أصوات الأذان والإقامة والابتهالات" else "Preview all Athan, Iqama & Tawashih voices",
                onClick = onOpenAudioLibraryDialog
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 3. Azan Master Volume Slider
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isArabic) "مستوى صوت الأذان" else "Azan Master Volume",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            )
                        )
                    }
                    Text(
                        text = "${(settings.azanVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, color = accentColor)
                    )
                }
                Slider(
                    value = settings.azanVolume,
                    onValueChange = { onUpdateSettings(settings.copy(azanVolume = it)) },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 4. Dedicated Fajr Tathweeb Rotation / Quick Voice Chips
            val activeFajrSound = if (settings.fajrSettings.selectedAthanSound.isFajrOnlyAthan) {
                settings.fajrSettings.selectedAthanSound
            } else {
                SoundType.ATHAN_FAJR
            }
            SettingsToggleRow(
                icon = Icons.Default.NightsStay,
                title = if (isArabic) "تنوع مؤذني أذان الفجر بالتثويب" else "Rotate Fajr Tathweeb Muezzins",
                subtitle = if (settings.isVariedFajrAthanEnabled) {
                    if (isArabic) "تبديل يومي تلقائي بين مؤذني الفجر بالتثويب" else "Daily rotation across Fajr Muezzins"
                } else {
                    if (isArabic) "مثبّت على: ${activeFajrSound.titleAr}" else "Fixed: ${activeFajrSound.titleEn}"
                },
                checked = settings.isVariedFajrAthanEnabled,
                onCheckedChange = { variedFajr ->
                    val updatedFajr = settings.fajrSettings.copy(selectedAthanSound = activeFajrSound, enabled = true)
                    onUpdateSettings(settings.copy(isVariedFajrAthanEnabled = variedFajr, fajrSettings = updatedFajr))
                }
            )
            val fajrOnlySounds = remember { SoundType.getByCategory(SoundCategory.ATHAN).filter { it.isFajrOnlyAthan } }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fajrOnlySounds.forEach { fajrSound ->
                    val isChosen = !settings.isVariedFajrAthanEnabled && activeFajrSound == fajrSound
                    Surface(
                        onClick = {
                            val updatedFajr = settings.fajrSettings.copy(selectedAthanSound = fajrSound, enabled = true)
                            onUpdateSettings(settings.copy(isVariedFajrAthanEnabled = false, fajrSettings = updatedFajr))
                            onPlaySoundPreview(fajrSound)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isChosen) accentColor else Color.Transparent,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = if (isArabic) fajrSound.titleAr else fajrSound.titleEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChosen) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 5. Global Iqama Master Toggle
            SettingsToggleRow(
                icon = Icons.Default.Alarm,
                title = if (isArabic) "تفعيل تنبيهات الإقامة للصلوات" else "Enable Iqama Alerts",
                subtitle = if (settings.isIqamaEnabled) {
                    if (isArabic) "مفعّلة • يمكنك إيقافها أو تخصيص وقتها لكل صلاة بالأسفل" else "Enabled • Customize per prayer below"
                } else {
                    if (isArabic) "متوقفة لجميع الصلوات" else "Disabled for all prayers"
                },
                checked = settings.isIqamaEnabled,
                onCheckedChange = { enabled ->
                    onUpdateSettings(
                        settings.copy(
                            isIqamaEnabled = enabled,
                            fajrSettings = settings.fajrSettings.copy(iqamaNotificationEnabled = enabled),
                            dhuhrSettings = settings.dhuhrSettings.copy(iqamaNotificationEnabled = enabled),
                            asrSettings = settings.asrSettings.copy(iqamaNotificationEnabled = enabled),
                            maghribSettings = settings.maghribSettings.copy(iqamaNotificationEnabled = enabled),
                            ishaSettings = settings.ishaSettings.copy(iqamaNotificationEnabled = enabled)
                        )
                    )
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 6. Five Daily Prayers Per-Prayer Customization List
            val isTodayFriday = remember { LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY }
            val mainPrayers = listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
            mainPrayers.forEachIndexed { idx, prayer ->
                val pSetting = settings.getSettingForPrayer(prayer)
                val prayerName = when {
                    prayer == PrayerType.DHUHR && isArabic -> if (isTodayFriday) "صلاة الجمعة (الظهر)" else "الظهر (وصلاة الجمعة)"
                    prayer == PrayerType.DHUHR && !isArabic -> if (isTodayFriday) "Jumu'ah (Dhuhr)" else "Dhuhr & Jumu'ah"
                    isArabic -> prayer.nameAr
                    else -> prayer.nameEn
                }
                val athanPoolCount = pSetting.getAthanPool().size
                val athanTitle = when {
                    !pSetting.customAthanAudioName.isNullOrBlank() -> "🎵 ${pSetting.customAthanAudioName}"
                    athanPoolCount > 1 -> if (isArabic) "متنوع ($athanPoolCount أصوات)" else "Varied ($athanPoolCount voices)"
                    isArabic -> pSetting.selectedAthanSound.titleAr
                    else -> pSetting.selectedAthanSound.titleEn
                }
                val iqamaPoolCount = pSetting.getIqamaPool().size
                val isIqamaActiveForPrayer = settings.isIqamaEnabled && pSetting.iqamaNotificationEnabled && pSetting.selectedIqamaSound != SoundType.MUTE
                val iqamaStatusText = if (isIqamaActiveForPrayer) {
                    val iqamaCountNote = if (iqamaPoolCount > 1) (if (isArabic) " • $iqamaPoolCount أصوات" else " • $iqamaPoolCount") else ""
                    if (isArabic) "إقامة +${pSetting.iqamaMinutesAfter}د$iqamaCountNote" else "Iqama +${pSetting.iqamaMinutesAfter}m$iqamaCountNote"
                } else {
                    if (isArabic) "بدون إقامة" else "No Iqama"
                }

                val immediateStatusText = if (settings.isImmediatePreAdhanEnabledFor(prayer)) {
                    val immBadge = settings.formatImmediatePreAdhanShortBadge(prayer, isArabic)
                    val customImm = pSetting.customImmediateAudioName
                    if (!customImm.isNullOrBlank()) {
                        if (isArabic) " • قبيل الأذان: $immBadge ($customImm)" else " • Direct: $immBadge ($customImm)"
                    } else {
                        if (isArabic) " • قبيل الأذان: $immBadge" else " • Direct: $immBadge"
                    }
                } else ""

                val prayerRowBg = if (pSetting.enabled) {
                    if (isDark) Color(0xFF14271E) else Color(0xFFF0F7F4)
                } else {
                    if (isDark) Color(0xFF111A16) else Color(0xFFF8FAFC)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(prayerRowBg)
                        .border(1.dp, if (pSetting.enabled) accentColor.copy(alpha = 0.22f) else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { onSelectPrayerCustomization(prayer) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = pSetting.enabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings(settings.updateSettingForPrayer(prayer, pSetting.copy(enabled = enabled)))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDark) Color(0xFF061529) else Color.White,
                                checkedTrackColor = accentColor
                            ),
                            modifier = Modifier.height(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = prayerName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "$athanTitle • $iqamaStatusText$immediateStatusText",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = { onSelectPrayerCustomization(prayer) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = if (isArabic) "تخصيص" else "Edit",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF0F2634) else Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
                if (idx < mainPrayers.lastIndex) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // 7. Adhan Live Screen Options
            SettingsToggleRow(
                icon = Icons.Default.GraphicEq,
                title = if (isArabic) "كلمات الأذان والترديد المسنون المتزامنة" else "Live Synchronized Adhan & Sunnah Lyrics",
                subtitle = if (isArabic) "عرض جمل الأذان والترديد خلف المؤذن لحظة بلحظة" else "Show synchronized phrases during Adhan",
                checked = settings.isLiveAthanLyricsEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(isLiveAthanLyricsEnabled = it, isSunnahResponseShown = it)) }
            )

            SettingsToggleRow(
                icon = Icons.Default.Mosque,
                title = if (isArabic) "تشغيل دعاء أو ذكر تلقائياً بعد الأذان" else "Auto-Play Dua After Adhan",
                subtitle = if (isArabic) "الحالي: ${settings.postAthanSound.titleAr}" else "Current: ${settings.postAthanSound.titleEn}",
                checked = settings.playDuaAfterAthanAutomatically,
                onCheckedChange = { onUpdateSettings(settings.copy(playDuaAfterAthanAutomatically = it)) }
            )

            AnimatedVisibility(visible = settings.playDuaAfterAthanAutomatically) {
                val postAthanSounds = remember {
                    (listOf(
                        SoundType.DUA_AFTER_ATHAN,
                        SoundType.DHIKR_HOURLY,
                        SoundType.AZKAR_AFTER_PRAYER,
                        SoundType.ALERT_ISTIGHFAR_TASBIH,
                        SoundType.ALERT_VOICE_ALA_BIDHIKRILLAH,
                        SoundType.ALERT_VOICE_UDHKURUNI,
                        SoundType.ALERT_VOICE_RABBANA_AQIM
                    ) + SoundType.getByCategory(SoundCategory.TAWASHIH) +
                        SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                        listOf(SoundType.MUTE)).distinct()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isArabic) "صوت ما بعد انتهاء الأذان:" else "Post-Adhan Voice:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, color = accentColor)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        postAthanSounds.forEach { soundOption ->
                            val isSelected = settings.postAthanSound == soundOption
                            Surface(
                                onClick = {
                                    onUpdateSettings(settings.copy(postAthanSound = soundOption))
                                    if (soundOption != SoundType.MUTE) onPlaySoundPreview(soundOption)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentColor else Color.Transparent,
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (isArabic) soundOption.titleAr else soundOption.titleEn,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            SettingsToggleRow(
                icon = Icons.Default.Alarm,
                title = if (isArabic) "إبقاء الشاشة مضاءة أثناء الأذان وإغلاقها تلقائياً" else "Keep Screen On & Auto-Dismiss",
                subtitle = if (isArabic) "تبقى الشاشة مضاءة طوال الأذان وتُغلق تلقائياً عند الانتهاء" else "Keep awake during Adhan and close afterward",
                checked = settings.isKeepScreenOnDuringAlert,
                onCheckedChange = {
                    onUpdateSettings(settings.copy(isKeepScreenOnDuringAlert = it, isAutoDismissAthanScreenEnabled = it))
                }
            )

            SettingsToggleRow(
                icon = Icons.Default.Sync,
                title = if (isArabic) "استئناف التلاوة والإذاعة تلقائياً بعد الأذان" else "Auto-Resume Quran/Radio After Adhan",
                subtitle = if (isArabic) "يوقف السورة أو المصحف أو الإذاعة مؤقتاً عند الأذان ثم يكمل التشغيل تلقائياً بعد انتهائه"
                else "Pauses Quran or Radio for Adhan and resumes when it finishes",
                checked = settings.autoResumeQuranAfterAdhan,
                onCheckedChange = { enabled ->
                    onUpdateSettings(settings.copy(autoResumeQuranAfterAdhan = enabled))
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = onTestAzanOverlay,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "معاينة شاشة الأذان الحية الآن" else "Preview Live Adhan Screen",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isArabic) "معاينة جميع شاشات التنبيه:" else "Preview All Alert Screens:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, color = accentColor)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val previewTargets = listOf(
                    Triple("preview_approaching", if (isArabic) "⏳ الاقتراب + الإشعار" else "⏳ Approaching + Notif", AlertScreenType.APPROACHING_PRAYER),
                    Triple("preview_adhan", if (isArabic) "🕌 الأذان" else "🕌 Adhan", AlertScreenType.ATHAN),
                    Triple("preview_iftar", if (isArabic) "💥 مدفع الإفطار" else "💥 Iftar Cannon", AlertScreenType.ATHAN),
                    Triple("preview_iqama", if (isArabic) "📢 الإقامة" else "📢 Iqama", AlertScreenType.IQAMA),
                    Triple("preview_qiyam", if (isArabic) "🌙 القيام" else "🌙 Qiyam", AlertScreenType.QIYAM_ALARM)
                )
                previewTargets.forEach { (tag, label, _) ->
                    Surface(
                        onClick = {
                            when (tag) {
                                "preview_approaching" -> {
                                    val testSound = settings.selectedPrePrayerSound.takeIf { it != SoundType.MUTE }
                                        ?: settings.fajrSettings.selectedReminderSound.takeIf { it != SoundType.MUTE }
                                        ?: SoundType.ALERT_VOICE_RABBANA_AQIM
                                    com.example.service.PrayerNotificationHelper.showApproachingPrayerNotification(
                                        context = context,
                                        prayerType = PrayerType.FAJR,
                                        remainingMinutes = settings.prePrayerReminderMinutes,
                                        isTestPreview = true,
                                        resolvedSoundId = testSound.id
                                    )
                                    AudioSynthService.playSoundWithContext(context, testSound, settings.notificationVolume)
                                    AudioSynthService.emitPrayerAlertEvent(
                                        prayerType = PrayerType.FAJR,
                                        alertScreenType = AlertScreenType.APPROACHING_PRAYER,
                                        timestamp = System.currentTimeMillis(),
                                        resolvedSound = testSound
                                    )
                                }
                                "preview_adhan" -> {
                                    onTestAzanOverlay()
                                }
                                "preview_iftar" -> {
                                    AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                        context = context,
                                        firstSound = SoundType.IFTAR_CANNON,
                                        followUpSound = SoundType.ATHAN_EGYPT,
                                        volume = settings.azanVolume,
                                        customTitle = "💥 مدفع الإفطار وأذان المغرب • الشيخ محمد رفعت"
                                    )
                                    AudioSynthService.emitPrayerAlertEvent(
                                        prayerType = PrayerType.MAGHRIB,
                                        alertScreenType = AlertScreenType.ATHAN,
                                        timestamp = System.currentTimeMillis(),
                                        resolvedSound = SoundType.IFTAR_CANNON
                                    )
                                }
                                "preview_iqama" -> {
                                    val iqamaSound = settings.dhuhrSettings.selectedIqamaSound.takeIf { it != SoundType.MUTE }
                                        ?: SoundType.IQAMA_FULL
                                    AudioSynthService.playSoundWithContext(context, iqamaSound, settings.azanVolume)
                                    AudioSynthService.emitPrayerAlertEvent(
                                        prayerType = PrayerType.DHUHR,
                                        alertScreenType = AlertScreenType.IQAMA,
                                        timestamp = System.currentTimeMillis(),
                                        resolvedSound = iqamaSound
                                    )
                                }
                                else -> {
                                    val qiyamSound = settings.qiyamAlarmSound.takeIf { it != SoundType.MUTE }
                                        ?: SoundType.TAWASHIH_NAQSHBANDI
                                    AudioSynthService.playSoundWithContext(context, qiyamSound, settings.notificationVolume)
                                    AudioSynthService.emitPrayerAlertEvent(
                                        prayerType = PrayerType.FAJR,
                                        alertScreenType = AlertScreenType.QIYAM_ALARM,
                                        timestamp = System.currentTimeMillis(),
                                        resolvedSound = qiyamSound
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    // 3. إعدادات الصوت الذي قبل الأذان مباشرة (هنا فقط بدون تكرار!)
    if (showCategory(
            SettingsCategory.PRAYER_AZAN,
            arrayOf("قبل الأذان", "قبل الاذان", "قبيل الأذان", "الصلاة يا مسلمين", "إلا صلاتي", "الا صلاتي", "نداء", "مباشر", "أقم صلاتك", "immediate", "pre-adhan", "direct")
        )
    ) {
        ImmediatePreAdhanSettingsCard(
            settings = settings,
            isArabic = isArabic,
            isDark = isDark,
            accentColor = accentColor,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            forceExpand = isSearching,
            onUpdateSettings = onUpdateSettings
        )
    }

    // 4. تنبيه الاقتراب والتواشيح قبل الصلاة (منقول هنا ليكون مع إعدادات الصلاة والأذان)
    if (showCategory(
            SettingsCategory.PRAYER_AZAN,
            arrayOf("اقتراب", "قبل الصلاة", "تواشيح", "ابتهالات", "النقشبندي", "طوبار", "تكرار", "approaching", "pre-prayer", "tawashih", "chants")
        )
    ) {
        val statusText = when {
            settings.isPrePrayerEnabled && settings.isTawashihEnabled ->
                if (isArabic) "اقتراب -${settings.prePrayerReminderMinutes}د + تواشيح" else "Alert -${settings.prePrayerReminderMinutes}m + Tawashih"
            settings.isPrePrayerEnabled ->
                if (isArabic) "اقتراب -${settings.prePrayerReminderMinutes}د" else "Alert -${settings.prePrayerReminderMinutes}m"
            settings.isTawashihEnabled ->
                if (isArabic) "تواشيح -${settings.tawashihMinutesBeforeFajr}د" else "Tawashih -${settings.tawashihMinutesBeforeFajr}m"
            else -> if (isArabic) "متوقف" else "Off"
        }

        SettingsSectionCard(
            badgeIcon = Icons.Default.GraphicEq,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "تنبيه الاقتراب والتواشيح قبل الصلاة" else "Pre-Prayer Alert & Tawashih",
            subtitle = if (isArabic) "آيات قرآنية للتنبيه بالوضوء والاستعداد + ابتهالات الفجر والمغرب"
            else "Approaching Adhan reminders & pre-Fajr/Maghrib chants",
            statusBadge = statusText,
            statusBadgeActive = settings.isPrePrayerEnabled || settings.isTawashihEnabled
        ) {
            SettingsToggleRow(
                icon = Icons.Default.Alarm,
                title = if (isArabic) "التنبيه باقتراب موعد الصلاة" else "Pre-Prayer Approaching Alert",
                subtitle = if (isArabic) "تنبيه قبل الأذان بـ ${settings.prePrayerReminderMinutes} دقيقة للاستعداد والوضوء"
                else "Notify ${settings.prePrayerReminderMinutes}m before Adhan",
                checked = settings.isPrePrayerEnabled,
                onCheckedChange = { isEnabled ->
                    onUpdateSettings(settings.copy(isPrePrayerEnabled = isEnabled))
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                }
            )

            AnimatedVisibility(visible = settings.isPrePrayerEnabled) {
                val allPrePrayerSounds = remember {
                    (SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                        SoundType.getByCategory(SoundCategory.TAWASHIH) +
                        listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinuteDurationControl(
                        title = if (isArabic) "وقت التنبيه قبل الأذان:" else "Minutes before Adhan:",
                        minutes = settings.prePrayerReminderMinutes,
                        minMinutes = 1,
                        maxMinutes = 45,
                        isArabic = isArabic,
                        accentColor = accentColor,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        quickPresets = listOf(3, 5, 10, 15, 20, 30),
                        onMinutesChange = { mins ->
                            onUpdateSettings(
                                settings.copy(
                                    prePrayerReminderMinutes = mins,
                                    fajrSettings = settings.fajrSettings.copy(reminderMinutesBefore = mins),
                                    dhuhrSettings = settings.dhuhrSettings.copy(reminderMinutesBefore = mins),
                                    asrSettings = settings.asrSettings.copy(reminderMinutesBefore = mins),
                                    maghribSettings = settings.maghribSettings.copy(reminderMinutesBefore = mins),
                                    ishaSettings = settings.ishaSettings.copy(reminderMinutesBefore = mins)
                                )
                            )
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                        }
                    )

                    Text(
                        text = if (isArabic) "الصوت الافتراضي لتنبيه الاقتراب:" else "Default Approaching Alert Voice:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, color = accentColor)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allPrePrayerSounds.forEach { soundOption ->
                            val isSelected = settings.selectedPrePrayerSound == soundOption
                            Surface(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            selectedPrePrayerSound = soundOption,
                                            fajrSettings = settings.fajrSettings.copy(selectedReminderSound = soundOption),
                                            dhuhrSettings = settings.dhuhrSettings.copy(selectedReminderSound = soundOption),
                                            asrSettings = settings.asrSettings.copy(selectedReminderSound = soundOption),
                                            maghribSettings = settings.maghribSettings.copy(selectedReminderSound = soundOption),
                                            ishaSettings = settings.ishaSettings.copy(selectedReminderSound = soundOption)
                                        )
                                    )
                                    if (soundOption != SoundType.MUTE) onPlaySoundPreview(soundOption)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentColor else Color.Transparent,
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (isArabic) soundOption.titleAr else soundOption.titleEn,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val testSound = settings.selectedPrePrayerSound.takeIf { it != SoundType.MUTE }
                                ?: settings.fajrSettings.selectedReminderSound.takeIf { it != SoundType.MUTE }
                                ?: SoundType.ALERT_VOICE_RABBANA_AQIM
                            com.example.service.PrayerNotificationHelper.showApproachingPrayerNotification(
                                context = context,
                                prayerType = PrayerType.FAJR,
                                remainingMinutes = settings.prePrayerReminderMinutes,
                                isTestPreview = true,
                                resolvedSoundId = testSound.id
                            )
                            AudioSynthService.playSoundWithContext(context, testSound, settings.notificationVolume)
                            AudioSynthService.emitPrayerAlertEvent(
                                prayerType = PrayerType.FAJR,
                                alertScreenType = AlertScreenType.APPROACHING_PRAYER,
                                timestamp = System.currentTimeMillis(),
                                resolvedSound = testSound
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accentColor),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (isArabic) "معاينة شاشة الاقتراب من الصلاة الآن" else "Preview Approaching Alert Screen",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = accentColor
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 2. Tawashih & Chants
            SettingsToggleRow(
                icon = Icons.Default.RecordVoiceOver,
                title = if (isArabic) "التواشيح والابتهالات قبل الصلاة" else "Pre-Prayer Tawashih & Chants",
                subtitle = if (isArabic) "قبل الفجر بـ ${settings.tawashihMinutesBeforeFajr} د • ${settings.tawashihRepeatMode.titleAr}"
                else "${settings.tawashihMinutesBeforeFajr}m before Fajr • ${settings.tawashihRepeatMode.titleEn}",
                checked = settings.isTawashihEnabled,
                onCheckedChange = { isEnabled ->
                    onUpdateSettings(settings.copy(isTawashihEnabled = isEnabled))
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                }
            )

            AnimatedVisibility(visible = settings.isTawashihEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tawashihPoolCount = settings.getTawashihPool().size
                    val tawashihSubtitle = if (tawashihPoolCount > 1) {
                        if (isArabic) "تحديد متعدد • يتنوع بين $tawashihPoolCount ابتهالات" else "Rotating $tawashihPoolCount chants"
                    } else {
                        if (isArabic) settings.selectedTawashihSound.titleAr else settings.selectedTawashihSound.titleEn
                    }
                    SettingsItemRow(
                        icon = Icons.Default.RecordVoiceOver,
                        title = if (isArabic) "اختيار المبتهل والتواشيح (فردي أو متعدد)" else "Select Tawashih Voice (Single / Multi)",
                        subtitle = tawashihSubtitle,
                        onClick = onOpenTawashihDialog
                    )

                    MinuteDurationControl(
                        title = if (isArabic) "موعد التواشيح قبل الفجر:" else "Start before Fajr:",
                        minutes = settings.tawashihMinutesBeforeFajr,
                        minMinutes = 1,
                        maxMinutes = 60,
                        isArabic = isArabic,
                        accentColor = accentColor,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        quickPresets = listOf(5, 10, 15, 20, 30, 45),
                        onMinutesChange = { mins ->
                            onUpdateSettings(settings.copy(tawashihMinutesBeforeFajr = mins))
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                        }
                    )

                    Text(
                        text = if (isArabic) "مدة تكرار التواشيح:" else "Repeat Duration:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TawashihRepeatMode.entries.forEach { repeatMode ->
                            val isSelected = settings.tawashihRepeatMode == repeatMode
                            Surface(
                                onClick = { onUpdateSettings(settings.copy(tawashihRepeatMode = repeatMode)) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentColor else Color.Transparent,
                                border = BorderStroke(1.dp, if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = if (isArabic) repeatMode.titleAr else repeatMode.titleEn,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    SettingsToggleRow(
                        icon = Icons.Default.NightsStay,
                        title = if (isArabic) "تشغيل التواشيح قبل المغرب أيضاً" else "Also Play Before Maghrib",
                        subtitle = if (settings.isMaghribTawashihEnabled) {
                            if (isArabic) "قبل المغرب بـ ${settings.tawashihMinutesBeforeMaghrib} دقيقة" else "${settings.tawashihMinutesBeforeMaghrib}m before Maghrib"
                        } else {
                            if (isArabic) "متوقف (الفجر فقط)" else "Fajr only"
                        },
                        checked = settings.isMaghribTawashihEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings(settings.copy(isMaghribTawashihEnabled = enabled))
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                        }
                    )

                    AnimatedVisibility(visible = settings.isMaghribTawashihEnabled) {
                        MinuteDurationControl(
                            title = if (isArabic) "موعد التواشيح قبل المغرب:" else "Start before Maghrib:",
                            minutes = settings.tawashihMinutesBeforeMaghrib,
                            minMinutes = 1,
                            maxMinutes = 45,
                            isArabic = isArabic,
                            accentColor = accentColor,
                            textColor = MaterialTheme.colorScheme.onSurface,
                            quickPresets = listOf(5, 10, 15, 20, 30),
                            onMinutesChange = { mins ->
                                onUpdateSettings(settings.copy(tawashihMinutesBeforeMaghrib = mins))
                                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                            }
                        )
                    }

                    Button(
                        onClick = { onPlaySoundPreview(settings.selectedTawashihSound) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentlyPlayingSound == settings.selectedTawashihSound) Color(0xFFDC2626) else accentColor,
                            contentColor = if (currentlyPlayingSound == settings.selectedTawashihSound) Color.White else (if (isDark) Color(0xFF061529) else Color.White)
                        ),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (currentlyPlayingSound == settings.selectedTawashihSound) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (currentlyPlayingSound == settings.selectedTawashihSound) {
                                if (isArabic) "إيقاف تجربة التواشيح" else "Stop Preview"
                            } else {
                                if (isArabic) "سماع التواشيح المختارة" else "Preview Tawashih"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
