package com.example.ui.widgets
import com.example.R
import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.PrayerType
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class PrayerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = SettingsDataStore(context).loadSettings()
        val zoneId = try {
            ZoneId.of(settings.customTimeZoneId)
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }

        val today = LocalDate.now(zoneId)
        val now = LocalTime.now(zoneId)

        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = today,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings
        )

        // Find next prayer today, or if all done, Fajr tomorrow
        var nextPrayer = schedule.prayers.find { it.isNext }
        var isTomorrow = false

        if (nextPrayer == null || !nextPrayer.time.isAfter(now)) {
            val tomorrow = today.plusDays(1)
            val tomorrowSchedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = tomorrow,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
            nextPrayer = tomorrowSchedule.prayers.firstOrNull { it.type == PrayerType.FAJR }
                ?: tomorrowSchedule.prayers.firstOrNull()
            isTomorrow = true
        }

        val validNextPrayer = nextPrayer ?: schedule.prayers.firstOrNull() ?: com.example.model.PrayerTime(PrayerType.FAJR, LocalTime.of(5, 0))
        val lastPrayer = schedule.prayers.findLast { !it.time.isAfter(now) }
        val isPostPrayer = lastPrayer != null && Duration.between(lastPrayer.time, now).toMinutes() in 0..15

        val targetDateTime = if (isTomorrow) {
            LocalDateTime.of(today.plusDays(1), validNextPrayer.time)
        } else {
            LocalDateTime.of(today, validNextPrayer.time)
        }
        val currentDateTime = LocalDateTime.of(today, now)
        val duration = Duration.between(currentDateTime, targetDateTime)
        val totalSecs = if (duration.isNegative) 0L else duration.seconds
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60

        val isArabic = settings.language == AppLanguage.ARABIC
        val targetDateForNext = if (isTomorrow) today.plusDays(1) else today
        val isTodayFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY
        val prayerName = validNextPrayer.type.getDisplayName(isArabic, targetDateForNext.dayOfWeek == java.time.DayOfWeek.FRIDAY)
        val prayerTimeStr = validNextPrayer.getFormattedTime(false, isArabic)
        val countdownStr = if (isArabic) "متبقي ${hours}س ${mins}د" else "In ${hours}h ${mins}m"
        val cityName = if (isArabic) settings.customCityNameAr else settings.customCityNameEn

        val goldColor = R.color.gold_color
        val emeraldBg = R.color.emerald_bg
        val cardBg = R.color.card_bg
        val textMuted = R.color.text_muted

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(emeraldBg))
                    .padding(10.dp)
                    .clickable(onClick = androidx.glance.action.actionStartActivity<com.example.MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(cardBg))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Header: Omar App Branding & City
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "🕌 مؤذن عمر" else "🕌 Muezzin Omar",
                            style = TextStyle(
                                color = ColorProvider(goldColor),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = "📍 $cityName",
                            style = TextStyle(
                                color = ColorProvider(textMuted),
                                fontSize = 11.sp
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    if (isPostPrayer && lastPrayer != null) {
                        val lastPrayerName = lastPrayer.type.getDisplayName(isArabic, isTodayFriday)
                        Text(
                            text = if (isArabic) "أذكار بعد صلاة $lastPrayerName" else "Post-$lastPrayerName Adhkar",
                            style = TextStyle(
                                color = ColorProvider(goldColor),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = if (isArabic) "سُبْحَانَ اللَّهِ • الْحَمْدُ لِلَّهِ • اللَّهُ أَكْبَرُ" else "SubhanAllah • Alhamdulillah • AllahuAkbar",
                            style = TextStyle(
                                color = ColorProvider(R.color.white),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    } else {
                        // Next Prayer Name & Time
                        Text(
                            text = if (isArabic) "الصلاة القادمة: $prayerName ($prayerTimeStr)" else "Next: $prayerName ($prayerTimeStr)",
                            style = TextStyle(
                                color = ColorProvider(R.color.white),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = GlanceModifier.height(4.dp))

                        // Countdown
                        Text(
                            text = "⏳ $countdownStr",
                            style = TextStyle(
                                color = ColorProvider(goldColor),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // Action Buttons Row
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "🔇 صامت" else "🔇 Mute",
                            modifier = GlanceModifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .clickable(
                                    onClick = androidx.glance.appwidget.action.actionRunCallback<com.example.service.PrayerForegroundService.MuteActionCallback>()
                                ),
                            style = TextStyle(
                                color = ColorProvider(goldColor),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Spacer(modifier = GlanceModifier.width(16.dp))

                        Text(
                            text = if (isArabic) "⚙️ الإعدادات" else "⚙️ Settings",
                            modifier = GlanceModifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .clickable(
                                    onClick = androidx.glance.action.actionStartActivity<com.example.MainActivity>()
                                ),
                            style = TextStyle(
                                color = ColorProvider(R.color.white),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}
