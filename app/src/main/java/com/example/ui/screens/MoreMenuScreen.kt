package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.NavTab
import com.example.ui.components.FullIslamicHubMenu

data class MoreUtilityItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val iconEmoji: String,
    val color: Color
)

@Composable
fun MoreMenuScreen(
    settings: AppSettings,
    onNavigateToTab: (NavTab) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenMosques: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenWorshipTracker: () -> Unit,
    onOpenAsmaaAllah: () -> Unit,
    onOpenQiyam: () -> Unit,
    onOpenAudioLibrary: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenPostPrayerAzkar: () -> Unit = {},
    onOpenHisnMuslim: () -> Unit = {},
    onOpenNaturalFontQuran: () -> Unit = {},
    onOpenMushafMedina: () -> Unit = {},
    onOpenQuranAudio: () -> Unit = {},
    onOpenQuranRadio: () -> Unit = {},
    onOpenQuranMemorizer: () -> Unit = {},
    onOpenHadithLibrary: () -> Unit = {},
    onOpenHajjUmrah: () -> Unit = {},
    onOpenTravelerQadaa: () -> Unit = {},
    onOpenSacredSeasons: () -> Unit = {},
    onOpenOfflineManager: () -> Unit = {},
    onOpenFastingTracker: () -> Unit = {},
    onOpenIslamicQuiz: () -> Unit = {},
    onOpenCloudSyncKhatmah: () -> Unit = {},
    onOpenCardStudio: () -> Unit = {},
    onOpenTajweedTeacher: () -> Unit = {},
    onOpenKidsCorner: () -> Unit = {},
    onOpenFiqhInheritance: () -> Unit = {},
    onOpenSalawat: () -> Unit = {},
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(),
    initialCategory: String = "all",
    onCategoryChanged: ((String) -> Unit)? = null
) {
    FullIslamicHubMenu(
        isArabic = settings.language == AppLanguage.ARABIC,
        gridState = gridState,
        initialCategory = initialCategory,
        onCategoryChanged = onCategoryChanged,
        onNavigate = { id ->
            when(id) {
                "sacred_seasons" -> onOpenSacredSeasons()
                "mushaf_medina" -> onOpenMushafMedina()
                "quran_natural_font" -> onOpenNaturalFontQuran()
                "quran_audio" -> onOpenQuranAudio()
                "quran_radio" -> onOpenQuranRadio()
                "quran_memorizer" -> onOpenQuranMemorizer()
                "azkar_post_prayer" -> onOpenPostPrayerAzkar()
                "hisn_muslim" -> onOpenHisnMuslim()
                "hadith_library" -> onOpenHadithLibrary()
                "tasbih_custom" -> onNavigateToTab(NavTab.TASBIH)
                "home_prayers" -> onNavigateToTab(NavTab.PRAYERS)
                "settings" -> onOpenSettings()
                "qibla" -> onOpenQibla()
                "mosques" -> onOpenMosques()
                "zakat" -> onOpenZakat()
                "khatmah" -> onOpenKhatmah()
                "worship" -> onOpenWorshipTracker()
                "asmaa" -> onOpenAsmaaAllah()
                "qiyam" -> onOpenQiyam()
                "calendar" -> onOpenCalendar()
                "hajj_umrah" -> onOpenHajjUmrah()
                "traveler_qadaa" -> onOpenTravelerQadaa()
                "offline_manager" -> onOpenOfflineManager()
                "fasting_tracker" -> onOpenFastingTracker()
                "islamic_quiz" -> onOpenIslamicQuiz()
                "cloud_sync_khatmah" -> onOpenCloudSyncKhatmah()
                "card_studio" -> onOpenCardStudio()
                "tajweed_teacher" -> onOpenTajweedTeacher()
                "kids_corner" -> onOpenKidsCorner()
                "fiqh_inheritance" -> onOpenFiqhInheritance()
                "salawat" -> onOpenSalawat()
                "admin" -> onOpenAdminPanel()
            }
        }
    )
}

