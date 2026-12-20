package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.audio.AzkarReciter
import com.example.audio.RealAzkarAudioManager
import com.example.util.CardFont
import com.example.util.CardTheme
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AzkarDatabase
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AzkarCategory
import com.example.model.AzkarItem
import com.example.ui.components.DuaCardShareDialog
import com.example.ui.components.IslamicHubDestination
import com.example.ui.components.LuxuryHubCard
import com.example.ui.components.SmartAthkarSettingsDialog
import com.example.ui.components.SpiritualQuotesBanner
import com.example.ui.components.SpiritualQuotesGalleryDialog
import com.example.ui.components.SpiritualQuoteFullCard
import com.example.data.SpiritualQuoteCard
import com.example.data.SpiritualQuotesDatabase
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DuaImageShareHelper
import com.example.util.HapticHelper

enum class AzkarGroupFilter(val titleAr: String, val titleEn: String) {
    ALL("جميع الأبواب", "All"),
    DAILY_WIRD("الأوراد اليومية", "Daily Wird"),
    QUOTES_CARDS("عبارات بالصورة", "Quotes & Cards"),
    SALAF_AND_JAWAMI("درر السلف وجوامع الدعاء", "Salaf & Jawami'"),
    NEEDS_AND_RUQYAH("الفرج والرزق والرقية", "Relief & Healing"),
    HADITHS("الأحاديث النبوية", "Hadiths"),
    FAVORITES("المفضلة", "Favorites")
}

private fun categoryMatchesGroup(cat: AzkarCategory, group: AzkarGroupFilter): Boolean {
    return when (group) {
        AzkarGroupFilter.ALL -> true
        AzkarGroupFilter.DAILY_WIRD -> cat in listOf(
            AzkarCategory.MORNING,
            AzkarCategory.EVENING,
            AzkarCategory.POST_PRAYER,
            AzkarCategory.SLEEP,
            AzkarCategory.HOME_MOSQUE
        )
        AzkarGroupFilter.QUOTES_CARDS -> false
        AzkarGroupFilter.SALAF_AND_JAWAMI -> cat in listOf(
            AzkarCategory.SALAF_ATHKAR,
            AzkarCategory.JAWAMI_DUA,
            AzkarCategory.ISTIGHFAR_TAWBAH,
            AzkarCategory.QURANIC_DUA
        )
        AzkarGroupFilter.NEEDS_AND_RUQYAH -> cat in listOf(
            AzkarCategory.RELIEF_ANXIETY,
            AzkarCategory.PROVISION_BLESSING,
            AzkarCategory.HEALING_HEALTH,
            AzkarCategory.ISTIKHARA_NEEDS,
            AzkarCategory.TRAVEL
        )
        AzkarGroupFilter.HADITHS -> cat in listOf(
            AzkarCategory.PROPHETIC_HADITHS,
            AzkarCategory.FORTY_NAWAWI
        )
        AzkarGroupFilter.FAVORITES -> false
    }
}

fun resolveAzkarCategory(name: String?): AzkarCategory? {
    if (name.isNullOrBlank()) return null
    val clean = name.trim()
    if (clean.equals("POST_PRAYER", ignoreCase = true) ||
        clean.contains("صلاة") ||
        clean.contains("الصلاة") ||
        clean.contains("post", ignoreCase = true)
    ) {
        return AzkarCategory.POST_PRAYER
    }
    if (clean.equals("MORNING", ignoreCase = true) || clean.contains("صباح") || clean.contains("morning", ignoreCase = true)) {
        return AzkarCategory.MORNING
    }
    if (clean.equals("EVENING", ignoreCase = true) || clean.contains("مساء") || clean.contains("evening", ignoreCase = true)) {
        return AzkarCategory.EVENING
    }
    if (clean.equals("SALAF_ATHKAR", ignoreCase = true) || clean.contains("سلف") || clean.contains("salaf", ignoreCase = true)) {
        return AzkarCategory.SALAF_ATHKAR
    }
    return try {
        AzkarCategory.valueOf(clean)
    } catch (e: Exception) {
        AzkarCategory.entries.firstOrNull {
            it.name.equals(clean, ignoreCase = true) ||
                it.titleAr == clean ||
                clean.contains(it.titleAr) ||
                it.titleAr.contains(clean)
        }
    }
}

private val ARABIC_DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
private val NON_LETTER_DIGIT_REGEX = Regex("[^\\p{L}\\p{N}\\s]")
private val MULTI_SPACE_REGEX = Regex("\\s+")

fun normalizeArabicForAzkarSearch(input: String): String {
    if (input.isBlank()) return ""
    return input
        .replace(ARABIC_DIACRITICS_REGEX, "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ؤ', 'و')
        .replace('ئ', 'ي')
        .replace("ﷺ", "صلي الله عليه وسلم")
        .replace(NON_LETTER_DIGIT_REGEX, " ")
        .replace(MULTI_SPACE_REGEX, " ")
        .trim()
        .lowercase()
}

private val SMART_SEARCH_SYNONYMS: List<Pair<List<String>, List<String>>> = listOf(
    listOf("صلاه علي النبي", "صل علي النبي", "الصلاه علي النبي", "اللهم صل", "صلي الله عليه", "شفاعه", "الابراهيميه") to
        listOf("صل علي محمد", "صلي الله عليه", "صلوات", "الصلاه علي النبي", "الجمعه"),
    listOf("جمعه", "الجمعه", "يوم الجمعه", "ساعه الاجابه", "الكهف", "سنن الجمعه") to
        listOf("جمعه", "الجمعه", "الكهف", "ساعه الاجابه", "صل علي محمد", "الاغتسال", "التبكير"),
    listOf("كرب", "هم", "حزن", "ضيق", "فرج", "قلق", "خوف", "غم") to
        listOf("كرب", "هم", "حزن", "فرج", "ضيق", "لا اله الا انت سبحانك", "حسبي الله"),
    listOf("رزق", "دين", "ديون", "فقر", "بركه", "مال", "غني", "تيسير") to
        listOf("رزق", "دين", "اكفني بحلالك", "اغنني بفضلك", "مالك الملك", "بركه"),
    listOf("شفاء", "مرض", "مريض", "رقيه", "الم", "وجع", "عافيه", "حسد", "عين") to
        listOf("شفاء", "اشف", "مرض", "باس", "عافني", "اعوذ بكلمات الله"),
    listOf("سفر", "ركوب", "وداع", "رجوع", "مسافر") to
        listOf("سفر", "سخر لنا", "اييبون", "الصاحب في السفر"),
    listOf("نوم", "ارق", "احلام", "فزع", "استيقاظ") to
        listOf("نوم", "مضجع", "باسمك اللهم اموت", "رد علي روحي", "تعار من الليل"),
    listOf("استغفار", "توبه", "ذنب", "مغفره", "سيد الاستغفار") to
        listOf("استغفر", "توب", "ذنب", "اغفر", "انت ربي لا اله الا انت")
)

fun matchesSmartAzkarSearch(rawQuery: String, vararg fields: String): Boolean {
    val normQuery = normalizeArabicForAzkarSearch(rawQuery)
    if (normQuery.isEmpty()) return true

    val combinedNorm = normalizeArabicForAzkarSearch(fields.joinToString(" "))
    if (combinedNorm.contains(normQuery)) return true

    val queryTokens = normQuery.split(" ").filter { it.length >= 2 }
    if (queryTokens.isNotEmpty() && queryTokens.all { token ->
            val tokenWithoutAl = if (token.startsWith("ال") && token.length > 3) token.substring(2) else token
            combinedNorm.contains(token) || combinedNorm.contains(tokenWithoutAl)
        }
    ) {
        return true
    }

    for ((triggers, expansions) in SMART_SEARCH_SYNONYMS) {
        if (triggers.any { normQuery.contains(it) || it.contains(normQuery) }) {
            if (expansions.any { combinedNorm.contains(it) }) {
                return true
            }
        }
    }
    return false
}

@Composable
fun AzkarScreen(
    settings: AppSettings,
    initialCategoryName: String? = null,
    targetDhikrId: Int? = null,
    initialSubView: String? = null,
    navTrigger: Int = 0,
    onUpdateSettings: (AppSettings) -> Unit = {},
    onSubViewChanged: (String) -> Unit = {},
    onBack: () -> Unit = {},
    categoriesListState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    hadithListState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    initialGroupFilter: AzkarGroupFilter = AzkarGroupFilter.ALL,
    onGroupFilterChange: (AzkarGroupFilter) -> Unit = {},
    tasbihCount: Int = 0,
    tasbihTarget: Int = 33,
    tasbihPhraseIndex: Int = 0,
    tasbihPhrasesAr: List<String> = emptyList(),
    tasbihPhrasesEn: List<String> = emptyList(),
    onIncrementTasbih: () -> Unit = {},
    onResetTasbih: () -> Unit = {}
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme

    val openedDirectlyToSubView = remember(initialCategoryName, targetDhikrId, initialSubView, navTrigger) {
        !initialCategoryName.isNullOrBlank() ||
            (targetDhikrId != null && targetDhikrId > 0) ||
            (initialSubView != null && initialSubView != "hub")
    }

    var activeSubView by remember(initialCategoryName, targetDhikrId, initialSubView, navTrigger) {
        mutableStateOf(
            when {
                !initialCategoryName.isNullOrBlank() || (targetDhikrId != null && targetDhikrId > 0) -> "hisn_muslim"
                initialSubView != null -> initialSubView
                else -> "hub"
            }
        )
    }

    var selectedCategory by remember(initialCategoryName, navTrigger) {
        mutableStateOf<AzkarCategory?>(resolveAzkarCategory(initialCategoryName))
    }
    var activeTargetDhikrId by remember(targetDhikrId, navTrigger) {
        mutableStateOf<Int?>(targetDhikrId)
    }

    // Hoisted state so returning from any category preserves exact scroll position, filter, and search query
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember(initialGroupFilter) { mutableStateOf(initialGroupFilter) }

    var showSmartSettingsDialog by remember { mutableStateOf(false) }
    var showSpiritualQuotesGallery by remember { mutableStateOf(false) }
    var shareQuoteAsImageCard by remember { mutableStateOf<SpiritualQuoteCard?>(null) }
    var shareCardItem by remember { mutableStateOf<AzkarItem?>(null) }

    // Persistent Favorites & Session Counts
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "hisn_muslim_prefs") }
    val favoriteIds = remember {
        val saved = prefs.getStringSet("favorite_dhikr_ids", emptySet()) ?: emptySet()
        mutableStateListOf<Int>().apply {
            addAll(saved.mapNotNull { it.toIntOrNull() })
        }
    }
    fun toggleFavorite(id: Int) {
        if (favoriteIds.contains(id)) {
            favoriteIds.remove(id)
        } else {
            favoriteIds.add(id)
        }
        prefs.edit().putStringSet("favorite_dhikr_ids", favoriteIds.map { it.toString() }.toSet()).apply()
    }

    val itemCounts = remember { mutableStateMapOf<Int, Int>() }

    LaunchedEffect(activeSubView) {
        onSubViewChanged(activeSubView)
    }

    LaunchedEffect(initialCategoryName, targetDhikrId, initialSubView, navTrigger) {
        val cat = resolveAzkarCategory(initialCategoryName) ?: if (targetDhikrId != null && targetDhikrId > 0) {
            AzkarDatabase.ITEMS_BY_ID[targetDhikrId]?.category
        } else null
        selectedCategory = cat
        activeTargetDhikrId = targetDhikrId
        activeSubView = when {
            cat != null -> "hisn_muslim"
            initialSubView != null -> initialSubView
            else -> "hub"
        }
    }

    val handleBackStep: () -> Unit = {
        when {
            activeSubView == "hub" -> onBack()
            activeSubView == "post_prayer" -> {
                selectedCategory = null
                activeTargetDhikrId = null
                if (openedDirectlyToSubView) onBack() else activeSubView = "hub"
            }
            activeSubView == "quotes_cards" || activeSubView == "favorites" -> {
                if (searchQuery.isNotBlank()) {
                    searchQuery = ""
                } else {
                    selectedCategory = null
                    selectedGroup = AzkarGroupFilter.ALL
                    onGroupFilterChange(AzkarGroupFilter.ALL)
                    if (openedDirectlyToSubView) onBack() else activeSubView = "hub"
                }
            }
            selectedCategory != null -> {
                if (!initialCategoryName.isNullOrBlank() || (targetDhikrId != null && targetDhikrId > 0)) {
                    onBack()
                } else {
                    selectedCategory = null
                    activeTargetDhikrId = null
                }
            }
            searchQuery.isNotBlank() -> {
                searchQuery = ""
            }
            selectedGroup != AzkarGroupFilter.ALL -> {
                selectedGroup = AzkarGroupFilter.ALL
                onGroupFilterChange(AzkarGroupFilter.ALL)
            }
            else -> {
                if (openedDirectlyToSubView) onBack() else activeSubView = "hub"
            }
        }
    }

    BackHandler(enabled = activeSubView != "tasbih" && activeSubView != "hadith_library") {
        handleBackStep()
    }

    if (showSmartSettingsDialog) {
        SmartAthkarSettingsDialog(
            initialSettings = settings.smartAthkarSettings,
            isArabic = isArabic,
            onSaveSettings = { updatedSmart ->
                onUpdateSettings(settings.copy(smartAthkarSettings = updatedSmart))
            },
            onDismiss = { showSmartSettingsDialog = false }
        )
    }

    shareCardItem?.let { item ->
        val attributionText = if (item.attributionAr.isNotEmpty()) {
            "${item.attributionAr} • ${item.virtueAr}"
        } else {
            item.virtueAr
        }
        DuaCardShareDialog(
            title = if (isArabic) item.category.titleAr else item.category.titleEn,
            arabicText = item.arabicText,
            sourceOrVirtue = attributionText,
            translation = item.translationEn,
            isArabic = isArabic,
            onDismiss = { shareCardItem = null }
        )
    }

    shareQuoteAsImageCard?.let { quote ->
        val cardTitle = if (quote.isAyah) {
            "آية قرآنية كريمة • ${quote.titleAr}"
        } else {
            "حديث نبوي شريف • ${quote.titleAr}"
        }
        val formattedText = if (quote.isAyah) {
            "قال الله تعالى:\n\n${quote.holyTextAr}\n\n« ${quote.quoteAr} »"
        } else {
            "قال رسول الله ﷺ:\n\n${quote.holyTextAr}\n\n« ${quote.quoteAr} »"
        }
        val attributionText = "${quote.referenceAr} • مؤذن عمر"
        val initialTheme = CardTheme.MIDNIGHT_BLUE
        val initialFont = if (quote.isAyah) CardFont.AMIRI_QURAN else CardFont.AMIRI

        DuaCardShareDialog(
            title = cardTitle,
            arabicText = formattedText,
            sourceOrVirtue = attributionText,
            translation = quote.quoteEn,
            isArabic = isArabic,
            initialTheme = initialTheme,
            initialFont = initialFont,
            onDismiss = { shareQuoteAsImageCard = null }
        )
    }

    if (showSpiritualQuotesGallery) {
        SpiritualQuotesGalleryDialog(
            isArabic = isArabic,
            isDark = isDark,
            onDismiss = { showSpiritualQuotesGallery = false },
            onShareAsImage = { quote ->
                showSpiritualQuotesGallery = false
                shareQuoteAsImageCard = quote
            }
        )
    }

    when (activeSubView) {
        "tasbih" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    TasbihScreen(
                        tasbihCount = tasbihCount,
                        tasbihTarget = tasbihTarget,
                        phraseIndex = tasbihPhraseIndex,
                        phrasesAr = tasbihPhrasesAr,
                        phrasesEn = tasbihPhrasesEn,
                        settings = settings,
                        onIncrement = onIncrementTasbih,
                        onReset = onResetTasbih,
                        onBack = {
                            if (openedDirectlyToSubView) onBack() else activeSubView = "hub"
                        }
                    )
                }
            }
        }
        "hadith_library" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    HadithLibraryScreen(
                        settings = settings,
                        onBack = {
                            if (openedDirectlyToSubView) onBack() else activeSubView = "hub"
                        },
                        listState = hadithListState
                    )
                }
            }
        }
        "hub" -> {
            val hubFeatures = remember(favoriteIds.size) {
                listOf(
                    IslamicHubDestination(
                        id = "hisn_muslim",
                        titleAr = "حصن المسلم\n(جامع الأذكار والأدعية)",
                        titleEn = "Hisn Al-Muslim\n(Daily Adhkar)",
                        badgeAr = "الصباح والمساء • ${AzkarCategory.entries.size} باباً",
                        badgeEn = "Morning & Evening • ${AzkarCategory.entries.size} Books",
                        emoji = "🤲",
                        color = Color(0xFF0E3A5C),
                        gradientColors = listOf(Color(0xFF081C32), Color(0xFF104F6E))
                    ),
                    IslamicHubDestination(
                        id = "post_prayer",
                        titleAr = "أذكار ما بعد\nالصلاة المفروضة",
                        titleEn = "Post-Prayer\nSupplications",
                        badgeAr = "عقب كل صلاة 🕌",
                        badgeEn = "After Fard Prayer",
                        emoji = "🕌",
                        color = Color(0xFF8C6D15),
                        gradientColors = listOf(Color(0xFF2B210B), Color(0xFF473612))
                    ),
                    IslamicHubDestination(
                        id = "tasbih",
                        titleAr = "السبحة الإلكترونية\nوالذكر المخصص",
                        titleEn = "Electronic Tasbih\n& Custom Dhikr",
                        badgeAr = "عداد تفاعلي ذكي",
                        badgeEn = "Smart Counter",
                        emoji = "📿",
                        color = Color(0xFF1E3A4E),
                        gradientColors = listOf(Color(0xFF132A3A), Color(0xFF214861))
                    ),
                    IslamicHubDestination(
                        id = "hadith_library",
                        titleAr = "الأربعون النووية\nورياض الصالحين",
                        titleEn = "40 Nawawi &\nRiyadh Salihin",
                        badgeAr = "أحاديث صحيحة وشرح",
                        badgeEn = "Hadiths & Sharh",
                        emoji = "📚",
                        color = Color(0xFF352059),
                        gradientColors = listOf(Color(0xFF24163D), Color(0xFF42286D))
                    ),
                    IslamicHubDestination(
                        id = "quotes_cards",
                        titleAr = "بطاقات العبارات\nوالآيات المصورة",
                        titleEn = "Spiritual Quotes\n& Verse Cards",
                        badgeAr = "بطاقات جاهزة للمشاركة",
                        badgeEn = "Shareable Cards",
                        emoji = "🖼️",
                        color = Color(0xFF7F4F24),
                        gradientColors = listOf(Color(0xFF432818), Color(0xFF7F4F24))
                    ),
                    IslamicHubDestination(
                        id = "favorites",
                        titleAr = "الأذكار والأدعية\nالمفضلة",
                        titleEn = "Favorite Adhkar\n& Supplications",
                        badgeAr = if (favoriteIds.isNotEmpty()) "${favoriteIds.size} ذكر محفوظ ❤️" else "المفضلة السريعة ❤️",
                        badgeEn = if (favoriteIds.isNotEmpty()) "${favoriteIds.size} Saved ❤️" else "Quick Favorites ❤️",
                        emoji = "❤️",
                        color = Color(0xFF5D2339),
                        gradientColors = listOf(Color(0xFF341522), Color(0xFF5D2339))
                    ),
                    IslamicHubDestination(
                        id = "smart_reminders",
                        titleAr = "التذكير الذكي\nبالأذكار اليومية",
                        titleEn = "Smart Adhkar\nReminders",
                        badgeAr = "تنبيهات تلقائية 🔔",
                        badgeEn = "Auto Alerts 🔔",
                        emoji = "🔔",
                        color = Color(0xFF104F6E),
                        gradientColors = listOf(Color(0xFF0B354D), Color(0xFF155E75))
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Sleek Midnight Sapphire Header (matching UnifiedScreenHeader)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF051324), Color(0xFF0B223C))
                                } else {
                                    listOf(Color(0xFF07172A), Color(0xFF103F5B))
                                }
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.2f))
                                    .border(1.dp, GoldAccent.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = if (isArabic) "الأذكار والأدعية" else "Azkar & Duas",
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = if (isArabic) "الأذكار والأدعية والحديث" else "Azkar, Duas & Hadith",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 17.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) "اختر القسم المناسب للأذكار أو السبحة أو الأحاديث" else "Browse Hisn Al-Muslim, Tasbih, Hadith & Quotes",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = GoldAccentLight,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldAccent.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                HapticHelper.vibrateTick(context)
                                showSmartSettingsDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = if (isArabic) "التذكير الذكي" else "Reminders",
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "التذكير" else "Alerts",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Luxury Grid matching "More" menu card styling and palette
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val gridColumns = if (maxWidth < 520.dp) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 165.dp)
                    val onOpenFeature: (String) -> Unit = { featureId ->
                        HapticHelper.vibrateTick(context)
                        when (featureId) {
                            "hisn_muslim" -> {
                                selectedCategory = null
                                activeTargetDhikrId = null
                                selectedGroup = AzkarGroupFilter.ALL
                                onGroupFilterChange(AzkarGroupFilter.ALL)
                                activeSubView = "hisn_muslim"
                            }
                            "post_prayer" -> {
                                selectedCategory = AzkarCategory.POST_PRAYER
                                activeTargetDhikrId = null
                                activeSubView = "post_prayer"
                            }
                            "tasbih" -> {
                                activeSubView = "tasbih"
                            }
                            "hadith_library" -> {
                                activeSubView = "hadith_library"
                            }
                            "quotes_cards" -> {
                                selectedCategory = null
                                activeTargetDhikrId = null
                                selectedGroup = AzkarGroupFilter.QUOTES_CARDS
                                onGroupFilterChange(AzkarGroupFilter.QUOTES_CARDS)
                                activeSubView = "quotes_cards"
                            }
                            "favorites" -> {
                                selectedCategory = null
                                activeTargetDhikrId = null
                                selectedGroup = AzkarGroupFilter.FAVORITES
                                onGroupFilterChange(AzkarGroupFilter.FAVORITES)
                                activeSubView = "favorites"
                            }
                            "smart_reminders" -> {
                                showSmartSettingsDialog = true
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = gridColumns,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp)
                    ) {
                        // Calm 1-Tap Daily Azkar Quick Access Strip (Morning / Evening / Sleep)
                        item(span = { GridItemSpan(maxLineSpan) }, key = "daily_azkar_quick_strip") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val quickTargets = listOf(
                                    Triple(AzkarCategory.MORNING, if (isArabic) "أذكار الصباح" else "Morning", Icons.Default.WbSunny),
                                    Triple(AzkarCategory.EVENING, if (isArabic) "أذكار المساء" else "Evening", Icons.Default.NightsStay),
                                    Triple(AzkarCategory.SLEEP, if (isArabic) "أذكار النوم" else "Sleep", Icons.Default.SelfImprovement)
                                )
                                quickTargets.forEach { (cat, label, iconVec) ->
                                    Surface(
                                        onClick = {
                                            HapticHelper.vibrateTick(context)
                                            selectedCategory = cat
                                            activeTargetDhikrId = null
                                            activeSubView = "hisn_muslim"
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isDark) Color(0xFF0B223C) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDark) GoldAccent.copy(alpha = 0.28f) else EmeraldPrimary.copy(alpha = 0.20f)
                                        ),
                                        shadowElevation = if (isDark) 0.dp else 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("azkar_quick_${cat.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = iconVec,
                                                contentDescription = null,
                                                tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(
                            items = hubFeatures,
                            key = { it.id },
                            span = { item ->
                                if (item.id == "hisn_muslim") GridItemSpan(maxLineSpan) else GridItemSpan(1)
                            }
                        ) { item ->
                            val isFeatured = item.id == "hisn_muslim"
                            LuxuryHubCard(
                                item = item,
                                isArabic = isArabic,
                                isFeaturedHighlight = isFeatured,
                                height = if (isFeatured) 136.dp else 142.dp,
                                modifier = Modifier.testTag("azkar_hub_card_${item.id}"),
                                onClick = { onOpenFeature(item.id) }
                            )
                        }
                    }
                }
            }
        }
        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Refined Top Header Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF081C32), Color(0xFF103F5B))
                                } else {
                                    listOf(EmeraldPrimary, Color(0xFF104F6E))
                                }
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = handleBackStep,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))

                            val currentCat = selectedCategory
                            Column {
                                Text(
                                    text = when {
                                        currentCat != null -> if (isArabic) currentCat.titleAr else currentCat.titleEn
                                        activeSubView == "quotes_cards" -> if (isArabic) "بطاقات العبارات والآيات المصورة" else "Spiritual Quotes & Cards"
                                        activeSubView == "favorites" -> if (isArabic) "الأذكار والأدعية المفضلة" else "Favorite Adhkar"
                                        else -> if (isArabic) "حصن المسلم ومأثورات السلف" else "Hisn Al-Muslim & Salaf Duas"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 17.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentCat != null) {
                                        if (isArabic) currentCat.subtitleAr else currentCat.subtitleEn
                                    } else {
                                        val totalItems = AzkarDatabase.AZKAR_ITEMS.size
                                        val totalCategories = AzkarCategory.entries.size
                                        if (isArabic) "$totalCategories باباً • $totalItems ذكراً ودعاءً مأثوراً"
                                        else "$totalCategories Categories • $totalItems Authentic Adhkar"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccentLight,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Header Right Actions
                        if (selectedCategory != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Font Size Decrease
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clickable {
                                            val newSize = (settings.azkarFontSize - 2f).coerceAtLeast(16f)
                                            onUpdateSettings(settings.copy(azkarFontSize = newSize))
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text("A-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                // Font Size Increase
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clickable {
                                            val newSize = (settings.azkarFontSize + 2f).coerceAtMost(32f)
                                            onUpdateSettings(settings.copy(azkarFontSize = newSize))
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text("A+", color = GoldAccentLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.clickable { showSmartSettingsDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "Smart Reminders",
                                        tint = GoldAccentLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "التذكير الذكي" else "Reminders",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val isExpandedScreen = maxWidth >= 840.dp
                    if (isExpandedScreen && activeSubView == "hisn_muslim") {
                        val activeDetailCategory = selectedCategory ?: AzkarCategory.MORNING
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(0.43f)
                                    .fillMaxHeight()
                            ) {
                                AzkarCategoriesOverview(
                                    listState = categoriesListState,
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { searchQuery = it },
                                    selectedGroup = selectedGroup,
                                    onSelectGroup = {
                                        selectedGroup = it
                                        onGroupFilterChange(it)
                                    },
                                    isArabic = isArabic,
                                    isDark = isDark,
                                    azkarFontSize = settings.azkarFontSize,
                                    itemCounts = itemCounts,
                                    favoriteIds = favoriteIds,
                                    onToggleFavorite = ::toggleFavorite,
                                    onSelectCategory = { cat ->
                                        activeTargetDhikrId = null
                                        selectedCategory = cat
                                    },
                                    onSelectCategoryAndDhikr = { cat, dhikrId ->
                                        activeTargetDhikrId = dhikrId
                                        selectedCategory = cat
                                    },
                                    onShareCard = { shareCardItem = it },
                                    onOpenSpiritualQuotes = { showSpiritualQuotesGallery = true },
                                    onShareQuoteAsImage = { shareQuoteAsImageCard = it }
                                )
                            }

                            VerticalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(0.57f)
                                    .fillMaxHeight()
                            ) {
                                AzkarCategoryDetailView(
                                    category = activeDetailCategory,
                                    targetDhikrId = activeTargetDhikrId,
                                    isArabic = isArabic,
                                    isDark = isDark,
                                    azkarFontSize = settings.azkarFontSize,
                                    itemCounts = itemCounts,
                                    favoriteIds = favoriteIds,
                                    onToggleFavorite = ::toggleFavorite,
                                    onBackToCategories = {
                                        selectedCategory = null
                                        activeTargetDhikrId = null
                                    },
                                    onShareCard = { shareCardItem = it }
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 680.dp)
                            ) {
                                val currentCategory = selectedCategory
                                if (currentCategory == null) {
                                    AzkarCategoriesOverview(
                                        listState = categoriesListState,
                                        searchQuery = searchQuery,
                                        onSearchQueryChange = { searchQuery = it },
                                        selectedGroup = selectedGroup,
                                        onSelectGroup = {
                                            selectedGroup = it
                                            onGroupFilterChange(it)
                                        },
                                        isArabic = isArabic,
                                        isDark = isDark,
                                        azkarFontSize = settings.azkarFontSize,
                                        itemCounts = itemCounts,
                                        favoriteIds = favoriteIds,
                                        onToggleFavorite = ::toggleFavorite,
                                        onSelectCategory = { cat ->
                                            activeTargetDhikrId = null
                                            selectedCategory = cat
                                        },
                                        onSelectCategoryAndDhikr = { cat, dhikrId ->
                                            activeTargetDhikrId = dhikrId
                                            selectedCategory = cat
                                        },
                                        onShareCard = { shareCardItem = it },
                                        onOpenSpiritualQuotes = { showSpiritualQuotesGallery = true },
                                        onShareQuoteAsImage = { shareQuoteAsImageCard = it },
                                        isDedicatedCollectionView = (activeSubView == "quotes_cards" || activeSubView == "favorites")
                                    )
                                } else {
                                    AzkarCategoryDetailView(
                                        category = currentCategory,
                                        targetDhikrId = activeTargetDhikrId,
                                        isArabic = isArabic,
                                        isDark = isDark,
                                        azkarFontSize = settings.azkarFontSize,
                                        itemCounts = itemCounts,
                                        favoriteIds = favoriteIds,
                                        onToggleFavorite = ::toggleFavorite,
                                        onBackToCategories = handleBackStep,
                                        onShareCard = { shareCardItem = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AzkarCategoriesOverview(
    listState: androidx.compose.foundation.lazy.LazyListState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedGroup: AzkarGroupFilter,
    onSelectGroup: (AzkarGroupFilter) -> Unit,
    isArabic: Boolean,
    isDark: Boolean,
    azkarFontSize: Float,
    itemCounts: MutableMap<Int, Int>,
    favoriteIds: List<Int>,
    onToggleFavorite: (Int) -> Unit,
    onSelectCategory: (AzkarCategory) -> Unit,
    onSelectCategoryAndDhikr: (AzkarCategory, Int) -> Unit,
    onShareCard: (AzkarItem) -> Unit,
    onOpenSpiritualQuotes: () -> Unit,
    onShareQuoteAsImage: (SpiritualQuoteCard) -> Unit,
    isDedicatedCollectionView: Boolean = false
) {
    val context = LocalContext.current

    val allItems = AzkarDatabase.AZKAR_ITEMS
    val completedDhikrCount = itemCounts.entries.count { (id, count) ->
        val item = AzkarDatabase.ITEMS_BY_ID[id]
        item != null && count >= item.targetCount
    }
    val totalTasbeehatSession = itemCounts.values.sum()

    val trimmedQuery = searchQuery.trim()
    val matchingCategories = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else AzkarCategory.entries.filter {
            matchesSmartAzkarSearch(trimmedQuery, it.titleAr, it.titleEn, it.subtitleAr, it.subtitleEn)
        }
    }
    val matchingItems = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else allItems.filter {
            matchesSmartAzkarSearch(
                trimmedQuery,
                it.arabicText,
                it.virtueAr,
                it.virtueEn,
                it.attributionAr,
                it.attributionEn,
                it.translationEn,
                it.category.titleAr,
                it.category.titleEn
            )
        }
    }
    val matchingQuotes = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else SpiritualQuotesDatabase.QUOTE_CARDS.filter {
            matchesSmartAzkarSearch(
                trimmedQuery,
                it.titleAr,
                it.titleEn,
                it.quoteAr,
                it.quoteEn,
                it.holyTextAr,
                it.referenceAr,
                it.categoryAr
            )
        }.take(25)
    }

    val quickSearchSuggestions = remember(isArabic) {
        if (isArabic) {
            listOf(
                "الصلاة على النبي",
                "يوم الجمعة",
                "تفريج الكرب",
                "الرزق والدين",
                "سيد الاستغفار",
                "آية الكرسي",
                "الشفاء والرقية",
                "الصباح والمساء"
            )
        } else {
            listOf("Salawat", "Friday", "Distress", "Provision", "Istighfar", "Healing", "Morning")
        }
    }

    val overviewPlayingItemId by RealAzkarAudioManager.playingItemId.collectAsState()
    val overviewIsPlaying by RealAzkarAudioManager.isPlaying.collectAsState()
    val overviewIsBuffering by RealAzkarAudioManager.isBuffering.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // FIXED SEARCH BAR OUTSIDE LAZYCOLUMN so typing the first character NEVER loses focus or hides the keyboard!
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = if (isArabic) "ابحث بدون همزات أو تشكيل (مثل: الصلاة على النبي، الجمعة، الكرب، الرزق)..."
                    else "Smart search across Adhkar, Hadiths, Verses & Quotes...",
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = GoldAccent)
            },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                    com.example.ui.components.ArabicVoiceSearchMicButton(
                        isArabic = isArabic,
                        promptAr = "انطق الذكر أو الموضوع (مثل: أذكار الصباح، الكرب، الرزق، السفر)...",
                        promptEn = "Speak Dhikr or topic...",
                        testTag = "azkar_voice_search_mic_btn",
                        onResult = { spoken -> onSearchQueryChange(spoken) }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldAccent,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Quick Search Suggestion Chips (visible when typing or for 1-tap topic search)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(quickSearchSuggestions) { suggestion ->
                val isSelected = normalizeArabicForAzkarSearch(searchQuery) == normalizeArabicForAzkarSearch(suggestion)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.clickable {
                        if (isSelected) onSearchQueryChange("") else onSearchQueryChange(suggestion)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Search,
                            contentDescription = null,
                            tint = if (isSelected) Color(0xFF051324) else GoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = suggestion,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF051324) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
        ) {
            if (searchQuery.isBlank() && !isDedicatedCollectionView) {
                // 1. Pinned 4-Shortcut Quick Access & Daily Progress Card
                item(key = "daily_summary_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            0.8.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "الوصول السريع للأذكار" else "Quick Access",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                        fontSize = 14.sp
                                    )
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isDark) Color(0xFF0E243D) else Color(0xFFEAF3FA),
                                    border = BorderStroke(
                                        0.8.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isArabic) "$completedDhikrCount مكتمل • $totalTasbeehatSession تسبيحة"
                                            else "$completedDhikrCount Done • $totalTasbeehatSession Counts",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else EmeraldPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Pinned 4 Quick-Launch Shortcuts (الصباح، المساء، بعد الصلاة، النوم)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickCategoryShortcut(
                                    title = if (isArabic) "الصباح" else "Morning",
                                    icon = Icons.Default.WbSunny,
                                    accentColor = Color(0xFFF59E0B),
                                    isDark = isDark,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectCategory(AzkarCategory.MORNING) }
                                )
                                QuickCategoryShortcut(
                                    title = if (isArabic) "المساء" else "Evening",
                                    icon = Icons.Default.NightsStay,
                                    accentColor = Color(0xFF60A5FA),
                                    isDark = isDark,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectCategory(AzkarCategory.EVENING) }
                                )
                                QuickCategoryShortcut(
                                    title = if (isArabic) "بعد الصلاة" else "Prayer",
                                    icon = Icons.Default.Mosque,
                                    accentColor = Color(0xFF10B981),
                                    isDark = isDark,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectCategory(AzkarCategory.POST_PRAYER) }
                                )
                                QuickCategoryShortcut(
                                    title = if (isArabic) "النوم" else "Sleep",
                                    icon = Icons.Default.NightsStay,
                                    accentColor = Color(0xFF818CF8),
                                    isDark = isDark,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectCategory(AzkarCategory.SLEEP) }
                                )
                            }
                        }
                    }
                }

                // 1b. Featured Spiritual Quotes & Cards for Image Sharing
                if (selectedGroup != AzkarGroupFilter.QUOTES_CARDS) {
                    item(key = "spiritual_quotes_banner") {
                        SpiritualQuotesBanner(
                            isArabic = isArabic,
                            isDark = isDark,
                            onOpenGallery = onOpenSpiritualQuotes,
                            onShareAsImage = onShareQuoteAsImage
                        )
                    }
                }

                // 3. Group Filter Chips
                item(key = "group_filter_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(AzkarGroupFilter.entries) { group ->
                            val isSelected = selectedGroup == group
                            val label = if (group == AzkarGroupFilter.FAVORITES) {
                                if (isArabic) "المفضلة (${favoriteIds.size})" else "Favorites (${favoriteIds.size})"
                            } else {
                                if (isArabic) group.titleAr else group.titleEn
                            }

                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectGroup(group) },
                                leadingIcon = when (group) {
                                    AzkarGroupFilter.QUOTES_CARDS -> {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    AzkarGroupFilter.FAVORITES -> {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    else -> null
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDark) GoldAccent else EmeraldPrimary,
                                    selectedLabelColor = if (isDark) Color(0xFF051324) else Color.White,
                                    selectedLeadingIconColor = if (isDark) Color(0xFF051324) else Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 4. Content: Comprehensive Smart Search Results OR Favorites OR Filtered Categories
            if (searchQuery.isNotBlank()) {

                if (matchingCategories.isNotEmpty()) {
                    item(key = "header_matching_cats") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "أبواب مطابقة للبحث (${matchingCategories.size}):" else "Matching Categories (${matchingCategories.size}):",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary
                                )
                            )
                        }
                    }
                    items(matchingCategories, key = { "cat_${it.name}" }) { cat ->
                        CategoryRowCard(
                            category = cat,
                            isArabic = isArabic,
                            isDark = isDark,
                            itemCounts = itemCounts,
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }

                if (matchingItems.isNotEmpty()) {
                    item(key = "header_matching_items") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "الأذكار والأدعية والأحاديث المطابقة (${matchingItems.size}):" else "Matching Supplications (${matchingItems.size}):",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary
                                )
                            )
                        }
                    }

                    itemsIndexed(matchingItems, key = { _, item -> "search_${item.id}" }) { idx, item ->
                        val currentCount = itemCounts[item.id] ?: 0
                        val isDone = currentCount >= item.targetCount
                        AzkarCardItem(
                            item = item,
                            indexNumber = idx + 1,
                            currentCount = currentCount,
                            isDone = isDone,
                            isFavorite = favoriteIds.contains(item.id),
                            isArabic = isArabic,
                            isDark = isDark,
                            azkarFontSize = azkarFontSize,
                            showCategoryBadge = true,
                            isSpeaking = overviewPlayingItemId == item.id && overviewIsPlaying,
                            isBuffering = overviewPlayingItemId == item.id && overviewIsBuffering,
                            onToggleSpeak = {
                                if (overviewPlayingItemId == item.id && (overviewIsPlaying || overviewIsBuffering)) {
                                    RealAzkarAudioManager.stop(context)
                                } else {
                                    RealAzkarAudioManager.playItem(context, item, matchingItems, autoAdvance = false)
                                }
                            },
                            onOpenCategory = { onSelectCategoryAndDhikr(item.category, item.id) },
                            onIncrement = {
                                if (currentCount < item.targetCount) {
                                    itemCounts[item.id] = currentCount + 1
                                }
                            },
                            onReset = { itemCounts[item.id] = 0 },
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onShareCard = onShareCard
                        )
                    }
                }

                if (matchingQuotes.isNotEmpty()) {
                    item(key = "header_matching_quotes") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "الآيات والعبارات والأحاديث المصورة المطابقة (${matchingQuotes.size}):" else "Matching Verses, Hadiths & Quote Cards (${matchingQuotes.size}):",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary
                                )
                            )
                        }
                    }

                    items(matchingQuotes, key = { "search_quote_${it.id}" }) { card ->
                        SpiritualQuoteFullCard(
                            card = card,
                            isArabic = isArabic,
                            isDark = isDark,
                            onShareAsImage = { onShareQuoteAsImage(card) },
                            onCopyText = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val fullText = """
                                ${card.iconEmoji} ${card.titleAr}
                                «${card.quoteAr}»
                                
                                ${card.holyTextAr}
                                
                                📌 ${card.referenceAr}
                                🌐 ${card.quoteEn}
                                """.trimIndent()
                                clipboard.setPrimaryClip(ClipData.newPlainText(card.titleAr, fullText))
                                Toast.makeText(context, if (isArabic) "تم نسخ النص مع الترجمة بنجاح" else "Copied", Toast.LENGTH_SHORT).show()
                            },
                            onShareText = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    val fullText = """
                                    ${card.iconEmoji} ${card.titleAr}
                                    «${card.quoteAr}»
                                    
                                    ${card.holyTextAr}
                                    
                                    📌 ${card.referenceAr}
                                    
                                    — مؤذن عمر • صدقة جارية لوجه الله تعالى
                                    """.trimIndent()
                                    putExtra(Intent.EXTRA_TEXT, fullText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, if (isArabic) "مشاركة عبر" else "Share via"))
                            }
                        )
                    }
                }

                if (matchingCategories.isEmpty() && matchingItems.isEmpty() && matchingQuotes.isEmpty()) {
                    item(key = "empty_search_state") {
                        EmptyStateCard(
                            message = if (isArabic) "لم يتم العثور على نتيجة مطابقة لـ «$searchQuery»\nجرّب الكتابة بكلمات أبسط مثل: الصلاة على النبي، الجمعة، الفرج، الرزق، الشفاء، الاستغفار."
                            else "No matches found for \"$searchQuery\"",
                            isDark = isDark
                        )
                    }
                }
            } else if (selectedGroup == AzkarGroupFilter.FAVORITES) {
                val favItems = allItems.filter { favoriteIds.contains(it.id) }
                if (favItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = if (isArabic)
                                "لم تقم بإضافة أذكار إلى المفضلة بعد\nاضغط على علامة القلب بجانب أي ذكر أو دعاء لحفظه هنا للوصول السريع."
                            else
                                "No favorite Adhkar saved yet\nTap the heart icon on any Dhikr card to bookmark it here.",
                            isDark = isDark
                        )
                    }
                } else {
                    itemsIndexed(favItems, key = { _, item -> "fav_${item.id}" }) { idx, item ->
                        val currentCount = itemCounts[item.id] ?: 0
                        val isDone = currentCount >= item.targetCount
                        AzkarCardItem(
                            item = item,
                            indexNumber = idx + 1,
                            currentCount = currentCount,
                            isDone = isDone,
                            isFavorite = true,
                            isArabic = isArabic,
                            isDark = isDark,
                            azkarFontSize = azkarFontSize,
                            showCategoryBadge = true,
                            isSpeaking = overviewPlayingItemId == item.id && overviewIsPlaying,
                            isBuffering = overviewPlayingItemId == item.id && overviewIsBuffering,
                            onToggleSpeak = {
                                if (overviewPlayingItemId == item.id && (overviewIsPlaying || overviewIsBuffering)) {
                                    RealAzkarAudioManager.stop(context)
                                } else {
                                    RealAzkarAudioManager.playItem(context, item, favItems, autoAdvance = false)
                                }
                            },
                            onOpenCategory = { onSelectCategoryAndDhikr(item.category, item.id) },
                            onIncrement = {
                                if (currentCount < item.targetCount) {
                                    itemCounts[item.id] = currentCount + 1
                                }
                            },
                            onReset = { itemCounts[item.id] = 0 },
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onShareCard = onShareCard
                        )
                    }
                }
            } else if (selectedGroup == AzkarGroupFilter.QUOTES_CARDS) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xFF0E243D) else Color(0xFFE8F4FA),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "عبارات إيمانية قصيرة مع آية أو حديث جاهزة للمشاركة الفورية كصورة"
                                else "Short spiritual quotes with Ayah or Hadith ready for image sharing",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }
                }
                items(SpiritualQuotesDatabase.QUOTE_CARDS, key = { "quote_${it.id}" }) { card ->
                    SpiritualQuoteFullCard(
                        card = card,
                        isArabic = isArabic,
                        isDark = isDark,
                        onShareAsImage = { onShareQuoteAsImage(card) },
                        onCopyText = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = """
                            ${card.iconEmoji} ${card.titleAr}
                            «${card.quoteAr}»
                            
                            ${card.holyTextAr}
                            
                            📌 ${card.referenceAr}
                            
                            — مؤذن عمر • صدقة جارية لوجه الله تعالى (بدون إعلانات)
                            📲 ${com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL}
                            """.trimIndent()
                            clipboard.setPrimaryClip(ClipData.newPlainText(card.titleAr, fullText))
                            Toast.makeText(context, if (isArabic) "تم نسخ العبارة والآية بنجاح" else "Text copied", Toast.LENGTH_SHORT).show()
                        },
                        onShareText = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                val fullText = """
                                ${card.iconEmoji} ${card.titleAr}
                                «${card.quoteAr}»
                                
                                ${card.holyTextAr}
                                
                                📌 ${card.referenceAr}
                                
                                — مؤذن عمر • صدقة جارية لوجه الله تعالى (بدون إعلانات)
                                📲 ${com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL}
                                """.trimIndent()
                                putExtra(Intent.EXTRA_TEXT, fullText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, if (isArabic) "مشاركة عبر" else "Share via"))
                        }
                    )
                }
            } else {
                val filteredCategories = AzkarCategory.entries.filter {
                    categoryMatchesGroup(it, selectedGroup)
                }
                items(filteredCategories, key = { it.name }) { cat ->
                    CategoryRowCard(
                        category = cat,
                        isArabic = isArabic,
                        isDark = isDark,
                        itemCounts = itemCounts,
                        onClick = { onSelectCategory(cat) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCategoryShortcut(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF0B1F36) else Color.White,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryRowCard(
    category: AzkarCategory,
    isArabic: Boolean,
    isDark: Boolean,
    itemCounts: Map<Int, Int>,
    onClick: () -> Unit
) {
    val catItems = remember(category) { AzkarDatabase.getItemsByCategory(category) }
    val totalCount = catItems.size
    val doneCount = catItems.count { (itemCounts[it.id] ?: 0) >= it.targetCount }
    val cardBg = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(0.8.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val accent = getCategoryAccentColor(category, isDark)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.15f))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(category),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) category.titleAr else category.titleEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (category == AzkarCategory.SALAF_ATHKAR) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = GoldAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (isArabic) "درر السلف" else "Salaf Gems",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GoldAccentLight else Color(0xFF92600A),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (isArabic) category.subtitleAr else category.subtitleEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right Badge: Count & Progress
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (doneCount == totalCount && totalCount > 0)
                            Color(0xFF10B981).copy(alpha = 0.18f)
                        else
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (doneCount > 0) "$doneCount / $totalCount" else if (isArabic) "$totalCount ذكر" else "$totalCount items",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (doneCount == totalCount && totalCount > 0)
                                Color(0xFF10B981)
                            else if (isDark)
                                GoldAccentLight
                            else
                                EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (doneCount > 0 && totalCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { doneCount.toFloat() / totalCount.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF10B981),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}
