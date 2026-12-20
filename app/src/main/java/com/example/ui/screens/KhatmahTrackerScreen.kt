package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@Composable
fun KhatmahTrackerScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenMushafAtPage: (Int) -> Unit
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val primaryHeadingColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    val context = LocalContext.current
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs") }
    val mushafPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "mushaf_prefs") }
    val quranPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_prefs") }
    val worshipPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
    val zoneId = remember(settings.customTimeZoneId) {
        com.example.service.NotificationOrchestrator.resolveZoneId(settings)
    }
    val todayDateKey = remember(zoneId) {
        java.time.LocalDate.now(zoneId).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
    }

    var currentPage by remember { mutableIntStateOf(prefs.getInt("current_page", 1)) }
    var targetDays by remember { mutableIntStateOf(prefs.getInt("target_days", 30)) }
    var streakDays by remember { mutableIntStateOf(prefs.getInt("streak_days", 1)) }
    var autoSyncEnabled by remember { mutableStateOf(prefs.getBoolean("auto_sync_mushaf", true)) }
    var pagesReadToday by remember(todayDateKey) {
        val syncDate = prefs.getString("daily_sync_date", "")
        mutableIntStateOf(if (syncDate == todayDateKey) prefs.getInt("pages_read_today", 0) else 0)
    }
    var showDuaKhatm by remember { mutableStateOf(false) }
    var isTodayWirdLoggedInArena by remember(todayDateKey) {
        mutableStateOf(worshipPrefs.getBoolean("${todayDateKey}_quran", false))
    }

    val totalPages = 604
    val pagesPerDay = (totalPages / targetDays.coerceAtLeast(1)).coerceAtLeast(1)
    val currentJuz = remember(currentPage) { ((currentPage - 1) / 20) + 1 }
    val progressPercent = ((currentPage.toFloat() / totalPages) * 100).coerceIn(0f, 100f)

    // Calculate today's target range
    val todayStartPage = currentPage
    val todayEndPage = (todayStartPage + pagesPerDay - 1).coerceAtMost(totalPages)

    var savedMushafBookmark by remember {
        val fromMushaf = mushafPrefs.getInt("saved_mushaf_page", 0)
        val fromQuran = quranPrefs.getInt("saved_mushaf_page", 1)
        mutableIntStateOf(if (fromMushaf > 0) fromMushaf else fromQuran)
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                currentPage = prefs.getInt("current_page", currentPage)
                streakDays = prefs.getInt("streak_days", streakDays)
                val syncDate = prefs.getString("daily_sync_date", "")
                pagesReadToday = if (syncDate == todayDateKey) prefs.getInt("pages_read_today", 0) else 0
                isTodayWirdLoggedInArena = worshipPrefs.getBoolean("${todayDateKey}_quran", false)
                val fromMushaf = mushafPrefs.getInt("saved_mushaf_page", 0)
                if (fromMushaf in 1..604) savedMushafBookmark = fromMushaf
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun saveProgress(page: Int, days: Int, streak: Int, markTodayArenaDone: Boolean = false) {
        currentPage = page
        targetDays = days
        streakDays = streak
        val editor = prefs.edit()
            .putInt("current_page", page)
            .putInt("target_days", days)
            .putInt("streak_days", streak)
        if (markTodayArenaDone) {
            val resolvedPerDay = (totalPages / days.coerceAtLeast(1)).coerceAtLeast(1)
            val updatedRead = maxOf(pagesReadToday, resolvedPerDay)
            pagesReadToday = updatedRead
            editor
                .putString("daily_sync_date", todayDateKey)
                .putInt("pages_read_today", updatedRead)
                .putString("last_streak_date", todayDateKey)
        }
        editor.apply()
        com.example.data.BookmarkRepository.getInstance(context)
            .saveMushafPagePosition(page, syncKhatmah = false)
        savedMushafBookmark = page
        if (markTodayArenaDone) {
            worshipPrefs.edit()
                .putBoolean("${todayDateKey}_quran", true)
                .apply()
            isTodayWirdLoggedInArena = true
        }
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_khatmah").edit()
                .putInt("current_page", page)
                .apply()
            com.example.widget.OmarWidgetUpdater.updateQuranKhatmahWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "مخطط ومتابع الختمة القرآنية" else "Quran Khatmah Tracker",
            subtitle = if (isArabic) "مزامنة تلقائية مع صفحات مصحف المدينة" else "Auto-synced with Madinah Mushaf reading",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.MenuBook,
            onBack = onBack,
            backTestTag = "khatmah_back_button"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Auto-Sync Status & Today's Live Reading Pill
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF102A20) else Color(0xFFECFDF5),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "المزامنة التلقائية مع المصحف" else "Auto-Sync with Mushaf",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = primaryHeadingColor
                            )
                            Text(
                                text = if (isArabic) {
                                    "قرأت اليوم $pagesReadToday من $pagesPerDay صفحة • يُسجل وردك تلقائياً عند القراءة"
                                } else {
                                    "Read $pagesReadToday / $pagesPerDay pages today • Updates automatically"
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.material3.Switch(
                            checked = autoSyncEnabled,
                            onCheckedChange = { enabled ->
                                autoSyncEnabled = enabled
                                prefs.edit().putBoolean("auto_sync_mushaf", enabled).apply()
                            },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }
                }
            }

            // Main Khatmah Progress Royal Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "تقدم الختمة الحالية" else "Current Khatmah Progress",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = primaryHeadingColor
                                    )
                                )
                                Text(
                                    text = if (isArabic) "الجزء $currentJuz • الصفحة $currentPage من $totalPages" else "Juz $currentJuz • Page $currentPage of $totalPages",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldPrimary.copy(alpha = if (isDark) 0.24f else 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = String.format("%.1f%%", progressPercent),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                                    )
                                )
                            }
                        }

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = if (isDark) GoldAccent else EmeraldPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        // 3 Stats Boxes (Remaining, Target, Streak)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Target days
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF1F1D14) else Color(0xFFFAF6E8)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$targetDays",
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) GoldAccentLight else Color(0xFF8C6D15),
                                        fontSize = 17.sp
                                    )
                                    Text(
                                        text = if (isArabic) "مدة الختمة (يوم)" else "Goal (Days)",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Pages remaining
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF11261E) else Color(0xFFF1F8F5)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${totalPages - currentPage}",
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) Color(0xFF34D399) else EmeraldPrimary,
                                        fontSize = 17.sp
                                    )
                                    Text(
                                        text = if (isArabic) "صفحة متبقية" else "Pages left",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Daily Streak
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF281C12) else Color(0xFFFFF4EC)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "🔥 $streakDays",
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                        fontSize = 17.sp
                                    )
                                    Text(
                                        text = if (isArabic) "أيام متتالية" else "Day streak",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sync with Mushaf Bookmark Banner
            if (savedMushafBookmark != currentPage && savedMushafBookmark > 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF2B2210) else Color(0xFFFEF3C7)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "علامة القراءة في المصحف 🔖" else "Mushaf Bookmark 🔖",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isDark) GoldAccentLight else Color(0xFF92400E)
                                )
                                Text(
                                    text = if (isArabic) "توقفت عند صفحة $savedMushafBookmark في المصحف" else "You stopped at page $savedMushafBookmark in Mushaf",
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309)
                                )
                            }
                            Button(
                                onClick = {
                                    saveProgress(savedMushafBookmark, targetDays, streakDays)
                                    android.widget.Toast.makeText(context, if (isArabic) "تمت مزامنة تقدم الختمة مع علامة المصحف 🌟" else "Khatmah synced with Mushaf 🌟", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "مزامنة الختمة" else "Sync",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Today's Wird Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2945)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "ورد اليوم المطلوب قراءته:" else "Today's Target Wird:",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = if (isArabic) "من صفحة $todayStartPage إلى صفحة $todayEndPage ($pagesPerDay صفحة)" else "From page $todayStartPage to $todayEndPage ($pagesPerDay pages)",
                                    style = MaterialTheme.typography.bodySmall.copy(color = GoldAccent)
                                )
                            }

                            IconButton(
                                onClick = { onOpenMushafAtPage(todayStartPage) },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent)
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = "Read", tint = Color(0xFF0F2634))
                            }
                        }

                        Text(
                            text = if (isArabic) "💡 نصيحة نبوية: قراءة 4 صفحات بعد كل صلاة مكتوبة تُكمل لك 20 صفحة (جزءاً كاملاً) يومياً بكل يسر وسهولة." else "💡 Tip: Reading 4 pages after each of the 5 prayers completes 20 pages (1 Juz) easily every day.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        )

                        if (isTodayWirdLoggedInArena) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399))
                            ) {
                                Text(
                                    text = if (isArabic) "🏆 تم احتساب ورد اليوم في ميدان التحدي الإيماني (+20 ⭐)" else "🏆 Logged in Faith Challenge Arena (+20 ⭐)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA7F3D0),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val newPage = (currentPage + pagesPerDay).coerceAtMost(totalPages)
                                    saveProgress(newPage, targetDays, streakDays + 1, markTodayArenaDone = true)
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "ما شاء الله! تقبل الله وردك وأضاف +20 ⭐ في ميدان التحدي الإيماني 🏆" else "May Allah accept! +20 ⭐ added to Faith Challenge Arena 🏆",
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF0F2634), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "أنجزت ورد اليوم ✅ (+20⭐)" else "Completed Today ✅ (+20⭐)",
                                    color = Color(0xFF0F2634),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { onOpenMushafAtPage(currentPage) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                            ) {
                                Text(text = if (isArabic) "فتح المصحف 📖" else "Open Mushaf 📖", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Quick Page Adjuster
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "تعديل الصفحة الحالية يدوياً:" else "Manual Page Adjust:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { if (currentPage > 1) saveProgress(currentPage - 1, targetDays, streakDays) },
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-1", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            }

                            Text(
                                text = "$currentPage",
                                fontWeight = FontWeight.Black,
                                color = EmeraldPrimary,
                                fontSize = 16.sp
                            )

                            IconButton(
                                onClick = { if (currentPage < totalPages) saveProgress(currentPage + 1, targetDays, streakDays) },
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+1", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Khatmah Duration Selector
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "تحديد مدة الختمة المستهدفة:" else "Choose Target Duration:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(15, "15 يوماً", "جزءان يومياً"),
                                Triple(30, "30 يوماً", "جزء يومياً"),
                                Triple(60, "60 يوماً", "نصف جزء")
                            ).forEach { (days, label, subtitle) ->
                                val isSelected = targetDays == days
                                Card(
                                    onClick = { saveProgress(currentPage, days, streakDays) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = subtitle,
                                            fontSize = 9.sp,
                                            color = if (isSelected) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dua Khatm Al-Quran Banner & Collapsible Card
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "دعاء ختم القرآن الكريم 🤲" else "Dua Khatm Al-Quran 🤲",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = primaryHeadingColor
                                    )
                                )
                            }

                            Button(
                                onClick = { showDuaKhatm = !showDuaKhatm },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Text(
                                    text = if (showDuaKhatm) (if (isArabic) "إخفاء" else "Hide") else (if (isArabic) "قراءة الدعاء" else "Read Dua"),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        AnimatedVisibility(visible = showDuaKhatm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val duaText = "اللَّهُمَّ ارْحَمْنِي بِالقُرْآنِ وَاجْعَلْهُ لِي إِمَاماً وَنُوراً وَهُدًى وَرَحْمَةً.\n\n" +
                                        "اللَّهُمَّ ذَكِّرْنِي مِنْهُ مَا نَسِيتُ وَعَلِّمْنِي مِنْهُ مَا جَهِلْتُ، وَارْزُقْنِي تِلاَوَتَهُ آنَاءَ اللَّيْلِ وَأَطْرَافَ النَّهَارِ، وَاجْعَلْهُ لِي حُجَّةً يَا رَبَّ العَالَمِينَ.\n\n" +
                                        "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ المَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ.\n\n" +
                                        "اللَّهُمَّ اجْعَلْ خَيْرَ عُمْرِي آخِرَهُ وَخَيْرَ عَمَلِي خَوَاتِمَهُ وَخَيْرَ أَيَّامِي يَوْمَ أَلْقَاكَ فِيهِ."

                                Text(
                                    text = duaText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("dua", duaText))
                                        Toast.makeText(context, if (isArabic) "تم نسخ دعاء ختم القرآن" else "Copied", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = if (isArabic) "نسخ نص الدعاء" else "Copy Dua Text", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
