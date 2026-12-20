package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

/**
 * Small Circular Floating Menu Button (دائرة صغيرة متجنبة أنيقة)
 */
@Composable
fun FloatingIslamicHubButton(
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp,
            pressedElevation = 3.dp
        ),
        border = BorderStroke(2.dp, GoldAccent),
        modifier = modifier
            .size(54.dp)
            .clip(CircleShape)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF165C75),
                            Color(0xFF0B223C)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mosque,
                contentDescription = if (isArabic) "القائمة" else "Menu",
                tint = GoldAccentLight,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Docked Home Floating Button (زر العودة للرئيسية العائم المدمج بجانب الشاشة)
 */
@Composable
fun DockedHomeFloatingButton(
    isDockStart: Boolean,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonShape = if (isDockStart) {
        RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp, topStart = 0.dp, bottomStart = 0.dp)
    } else {
        RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 0.dp, bottomEnd = 0.dp)
    }

    Card(
        shape = buttonShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp, pressedElevation = 3.dp),
        border = BorderStroke(1.5.dp, GoldAccent),
        modifier = modifier
            .size(width = 52.dp, height = 54.dp)
            .clip(buttonShape)
            .clickable { onHomeClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF18657D),
                            Color(0xFF0B223C)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = GoldAccentLight,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Docked Hub Menu Floating Button (زر القائمة الإسلامية العائم المدمج بجانب الشاشة)
 */
@Composable
fun DockedHubMenuFloatingButton(
    isDockStart: Boolean,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuDockStart = !isDockStart
    val buttonShape = if (menuDockStart) {
        RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp, topStart = 0.dp, bottomStart = 0.dp)
    } else {
        RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 0.dp, bottomEnd = 0.dp)
    }

    Card(
        shape = buttonShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp, pressedElevation = 3.dp),
        border = BorderStroke(1.5.dp, GoldAccent),
        modifier = modifier
            .size(width = 52.dp, height = 54.dp)
            .clip(buttonShape)
            .clickable { onMenuClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF18657D),
                            Color(0xFF0B223C)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mosque,
                contentDescription = "Menu",
                tint = GoldAccentLight,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class IslamicHubDestination(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val badgeAr: String,
    val badgeEn: String,
    val emoji: String,
    val color: Color,
    val category: String = "all",
    val gradientColors: List<Color> = listOf(Color(0xFF0D2B47), Color(0xFF07182B))
)

val destinations = listOf(
    IslamicHubDestination(
        id = "sacred_seasons",
        titleAr = "واحة رمضان والأشهر الحرم",
        titleEn = "Ramadan & Sacred Months",
        badgeAr = "إمساكية • مدفع • زينة",
        badgeEn = "Imsakiya • Cannon • Decor",
        emoji = "🏮",
        color = Color(0xFF8C6D15),
        category = "prayers",
        gradientColors = listOf(Color(0xFF1F1606), Color(0xFF3E2D0C))
    ),

    // Prayer & Qibla Category (4 balanced cards = 2x2)
    IslamicHubDestination(
        id = "qibla",
        titleAr = "اتجاه القبلة\nوالبوصلة",
        titleEn = "Qibla Direction\nCompass",
        badgeAr = "الكعبة المشرفة",
        badgeEn = "Accurate Kaaba",
        emoji = "🧭",
        color = Color(0xFF244A62),
        category = "prayers",
        gradientColors = listOf(Color(0xFF193649), Color(0xFF2B556E))
    ),
    IslamicHubDestination(
        id = "mosques",
        titleAr = "المساجد القريبة\nوالملاحة",
        titleEn = "Nearby Mosques\n& Navigation",
        badgeAr = "الخريطة الحية",
        badgeEn = "Live Map",
        emoji = "📍",
        color = Color(0xFF134E4A),
        category = "prayers",
        gradientColors = listOf(Color(0xFF0F3F3C), Color(0xFF1E5B57))
    ),
    IslamicHubDestination(
        id = "qiyam",
        titleAr = "قيام الليل\nوالسحور",
        titleEn = "Qiyam & Suhoor\nAlarms",
        badgeAr = "منبه الأسحار",
        badgeEn = "Night Alarm",
        emoji = "🌙",
        color = Color(0xFF0B1F2C),
        category = "prayers",
        gradientColors = listOf(Color(0xFF0C1924), Color(0xFF182D3D))
    ),
    IslamicHubDestination(
        id = "traveler_qadaa",
        titleAr = "قضاء الفوائت\nووضع المسافر",
        titleEn = "Qadaa Tracker &\nTraveler Fiqh",
        badgeAr = "الفوائت والقصر",
        badgeEn = "Qadaa & Qasr",
        emoji = "✈️",
        color = Color(0xFF1E3A4E),
        category = "prayers",
        gradientColors = listOf(Color(0xFF132A3A), Color(0xFF214861))
    ),
    IslamicHubDestination(
        id = "fiqh_inheritance",
        titleAr = "فقه العبادات\nوالمواريث",
        titleEn = "Worship Fiqh &\nInheritance",
        badgeAr = "سجود السهو والمواريث",
        badgeEn = "Fiqh & Fara'id",
        emoji = "⚖️",
        color = Color(0xFF1A4B42),
        category = "services",
        gradientColors = listOf(Color(0xFF0E342D), Color(0xFF1E6155))
    ),

    // Worship, Occasions & Tools Category
    IslamicHubDestination(
        id = "salawat",
        titleAr = "الصلاة على النبي ﷺ\nوالأصوات الخمسة",
        titleEn = "Salawat on the Prophet ﷺ\n& Offline Voices",
        badgeAr = "تذكير • ٥ أصوات بدون نت",
        badgeEn = "Reminders • 5 Offline Voices",
        emoji = "📿",
        color = Color(0xFF0E4D45),
        category = "services",
        gradientColors = listOf(Color(0xFF0B3A34), Color(0xFF156157))
    ),
    IslamicHubDestination(
        id = "worship",
        titleAr = "ميدان التحدي\nومحاسبة النفس",
        titleEn = "Faith Challenge\n& Worship Arena",
        badgeAr = "تحدي ٤٠ يوماً",
        badgeEn = "Streaks & Medals",
        emoji = "🏆",
        color = Color(0xFF7F4F24),
        category = "services",
        gradientColors = listOf(Color(0xFF432818), Color(0xFF7F4F24))
    ),
    IslamicHubDestination(
        id = "hajj_umrah",
        titleAr = "دليل الحج\nوالعمرة",
        titleEn = "Hajj & Umrah\n& Tawaf Guide",
        badgeAr = "الطواف والمناسك",
        badgeEn = "7-Lap Tawaf",
        emoji = "🕋",
        color = Color(0xFF0E3454),
        category = "services",
        gradientColors = listOf(Color(0xFF0A2138), Color(0xFF154E6E))
    ),
    IslamicHubDestination(
        id = "asmaa",
        titleAr = "أسماء الله\nالحسنى",
        titleEn = "99 Divine Names\nof Allah",
        badgeAr = "معاني وفضائل",
        badgeEn = "Meanings",
        emoji = "💫",
        color = Color(0xFF8C6D15),
        category = "services",
        gradientColors = listOf(Color(0xFF2B210B), Color(0xFF473612))
    ),
    IslamicHubDestination(
        id = "calendar",
        titleAr = "التقويم الهجري\nوالمناسبات",
        titleEn = "Hijri Calendar\n& Events",
        badgeAr = "الأيام الفضيلة",
        badgeEn = "Fasting Days",
        emoji = "📅",
        color = Color(0xFF134E4A),
        category = "services",
        gradientColors = listOf(Color(0xFF113E3B), Color(0xFF1F5C58))
    ),
    IslamicHubDestination(
        id = "fasting_tracker",
        titleAr = "متتبّع الصيام\nوقضاء رمضان",
        titleEn = "Fasting Tracker\n& Qadaa",
        badgeAr = "الاثنين والبيض والقضاء",
        badgeEn = "Sunnah & Qadaa",
        emoji = "🌙",
        color = Color(0xFF14526E),
        category = "services",
        gradientColors = listOf(Color(0xFF0B2545), Color(0xFF14526E))
    ),
    IslamicHubDestination(
        id = "islamic_quiz",
        titleAr = "المسابقة الإيمانية\nوالفقه والسيرة",
        titleEn = "Islamic Quiz,\nFiqh & Seerah",
        badgeAr = "اختبار وموسوعة مبسطة",
        badgeEn = "Quiz, Fiqh & Seerah",
        emoji = "🎓",
        color = Color(0xFF5C3A21),
        category = "services",
        gradientColors = listOf(Color(0xFF3A2212), Color(0xFF704626))
    ),
    IslamicHubDestination(
        id = "offline_manager",
        titleAr = "مدير التنزيلات\nوالمساحة",
        titleEn = "Offline Manager\n& Storage",
        badgeAr = "تحميل أوفلاين وتنظيف",
        badgeEn = "Offline Packs & Cache",
        emoji = "📥",
        color = Color(0xFF1D3557),
        category = "services",
        gradientColors = listOf(Color(0xFF12233B), Color(0xFF264773))
    ),
    IslamicHubDestination(
        id = "card_studio",
        titleAr = "استوديو البطاقات\nومشاركة الآيات",
        titleEn = "Quote Card\nDesign Studio",
        badgeAr = "تصميم صور وستوري",
        badgeEn = "Square & Story Art",
        emoji = "🎨",
        color = Color(0xFF7A4B14),
        category = "services",
        gradientColors = listOf(Color(0xFF472A0B), Color(0xFF8C5618))
    ),
    IslamicHubDestination(
        id = "settings",
        titleAr = "إعدادات التطبيق",
        titleEn = "App Settings",
        badgeAr = "الأذان والتنبيهات والمظهر",
        badgeEn = "Azan, Alerts & Theme",
        emoji = "⚙️",
        color = Color(0xFF0F2634),
        category = "services",
        gradientColors = listOf(Color(0xFF11222C), Color(0xFF1E3A4B))
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicHubMenuSheet(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSelectDestination: (String) -> Unit,
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(),
    initialCategory: String = "all",
    onCategoryChanged: ((String) -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember(initialCategory) { androidx.compose.runtime.mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredDestinations = remember(selectedCategory, searchQuery) {
        filterHubDestinations(selectedCategory, searchQuery)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
        ) {
            // Ornate Islamic Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF071628),
                                Color(0xFF0E2F4C)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, GoldAccent.copy(alpha = 0.5f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isArabic) "القائمة الإسلامية الشاملة" else "Islamic Comprehensive Menu",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "الصلوات، القبلة، المواسم والخدمات الإسلامية" else "Prayers, Qibla, Seasons & Islamic Utilities",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = GoldAccentLight,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HubSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                isArabic = isArabic,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )

            // Category Filter Strip
            val categories = listOf(
                Triple("all", if (isArabic) "الكل" else "All", null),
                Triple("prayers", if (isArabic) "الصلاة والمواسم" else "Prayers & Seasons", Icons.Default.Mosque),
                Triple("services", if (isArabic) "الخدمات والإعدادات" else "Services & Settings", Icons.Default.Tune)
            )

            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories, key = { it.first }) { (catId, catLabel, catIcon) ->
                    val isSelected = selectedCategory == catId
                    androidx.compose.material3.FilterChip(
                        selected = isSelected,
                        onClick = {
                            com.example.util.HapticHelper.vibrateTick(context)
                            selectedCategory = catId
                            onCategoryChanged?.invoke(catId)
                        },
                        leadingIcon = catIcon?.let { icon ->
                            {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = catLabel,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent,
                            selectedLabelColor = Color(0xFF061628),
                            selectedLeadingIconColor = Color(0xFF061628),
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                            borderWidth = 0.8.dp
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Responsive Hub Grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val gridColumns = if (maxWidth < 520.dp) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 165.dp)
                LazyVerticalGrid(
                    state = gridState,
                    columns = gridColumns,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    if (selectedCategory == "all" && searchQuery.isBlank()) {
                        renderGroupedHubGrid(
                            isArabic = isArabic,
                            onClickItem = { id ->
                                com.example.util.HapticHelper.vibrateTick(context)
                                onSelectDestination(id)
                                onDismiss()
                            }
                        )
                    } else if (filteredDestinations.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyHubSearchNotice(isArabic = isArabic)
                        }
                    } else {
                        items(filteredDestinations, key = { it.id }) { item ->
                            LuxuryHubCard(
                                item = item,
                                isArabic = isArabic,
                                onClick = {
                                    com.example.util.HapticHelper.vibrateTick(context)
                                    onSelectDestination(item.id)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullIslamicHubMenu(
    isArabic: Boolean,
    onNavigate: (String) -> Unit,
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(),
    initialCategory: String = "all",
    onCategoryChanged: ((String) -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }

    val filteredDestinations = remember(searchQuery) {
        filterHubDestinations("all", searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Streamlined Header with Expandable Search Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF071628),
                            Color(0xFF113959)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.18f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "المزيد والخدمات" else "Islamic Services",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 17.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isArabic) "القبلة، المواسم، الأدوات والإعدادات" else "Qibla, Seasons, Tools & Settings",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GoldAccentLight.copy(alpha = 0.9f),
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        com.example.util.HapticHelper.vibrateTick(context)
                        if (isSearchExpanded) {
                            isSearchExpanded = false
                            searchQuery = ""
                        } else {
                            isSearchExpanded = true
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("more_menu_search_toggle")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSearchExpanded) GoldAccent.copy(alpha = 0.25f)
                                else Color.White.copy(alpha = 0.11f)
                            )
                            .border(
                                width = 0.8.dp,
                                color = if (isSearchExpanded) GoldAccent else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (isArabic) "بحث في الخدمات" else "Search services",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isSearchExpanded) {
                HubSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    isArabic = isArabic,
                    darkSurface = true
                )
            }
        }

        // Responsive Organized Grid
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val gridColumns = if (maxWidth < 520.dp) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 165.dp)
            LazyVerticalGrid(
                state = gridState,
                columns = gridColumns,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 960.dp)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp)
            ) {
                if (searchQuery.isBlank()) {
                    renderGroupedHubGrid(
                        isArabic = isArabic,
                        onClickItem = { id ->
                            com.example.util.HapticHelper.vibrateTick(context)
                            onNavigate(id)
                        }
                    )
                } else if (filteredDestinations.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyHubSearchNotice(isArabic = isArabic)
                    }
                } else {
                    items(filteredDestinations, key = { it.id }) { item ->
                        LuxuryHubCard(
                            item = item,
                            isArabic = isArabic,
                            height = 138.dp,
                            onClick = {
                                com.example.util.HapticHelper.vibrateTick(context)
                                onNavigate(item.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun normalizeHubSearch(input: String): String {
    return input
        .lowercase()
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .trim()
}

private fun filterHubDestinations(category: String, query: String): List<IslamicHubDestination> {
    val byCat = if (category == "prayers" || category == "services") {
        destinations.filter { it.category == category }
    } else {
        destinations
    }
    val q = normalizeHubSearch(query)
    if (q.isEmpty()) return byCat
    return byCat.filter { item ->
        normalizeHubSearch(item.titleAr).contains(q) ||
            normalizeHubSearch(item.titleEn).contains(q) ||
            normalizeHubSearch(item.badgeAr).contains(q) ||
            normalizeHubSearch(item.badgeEn).contains(q)
    }
}

private data class HubSectionSpec(
    val categoryKey: String,
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector
)

private fun androidx.compose.foundation.lazy.grid.LazyGridScope.renderGroupedHubGrid(
    isArabic: Boolean,
    onClickItem: (String) -> Unit
) {
    // 1. Featured Full-Width Highlight: Ramadan & Sacred Months
    destinations.find { it.id == "sacred_seasons" }?.let { featured ->
        item(
            key = featured.id,
            span = { GridItemSpan(maxLineSpan) }
        ) {
            LuxuryWideHubCard(
                item = featured,
                isArabic = isArabic,
                isFeaturedHighlight = true,
                onClick = { onClickItem(featured.id) }
            )
        }
    }

    // 2. Balanced 2x2 Sections
    val sections = listOf(
        HubSectionSpec("prayers", "الصلاة والقبلة", "Prayers & Qibla", Icons.Default.Mosque),
        HubSectionSpec("services", "العبادات والمناسبات", "Worship & Calendar", Icons.Default.AutoAwesome)
    )

    sections.forEach { section ->
        val sectionItems = destinations.filter {
            it.category == section.categoryKey && it.id != "sacred_seasons" && it.id != "settings"
        }
        if (sectionItems.isNotEmpty()) {
            item(
                key = "hub_section_${section.categoryKey}",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(GoldAccent)
                    )
                    Icon(
                        imageVector = section.icon,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isArabic) section.titleAr else section.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp
                        )
                    )
                }
            }

            items(sectionItems, key = { it.id }) { item ->
                LuxuryHubCard(
                    item = item,
                    isArabic = isArabic,
                    height = 138.dp,
                    onClick = { onClickItem(item.id) }
                )
            }
        }
    }

    // 3. Full-Width Settings Footer Card
    destinations.find { it.id == "settings" }?.let { settingsItem ->
        item(
            key = settingsItem.id,
            span = { GridItemSpan(maxLineSpan) }
        ) {
            LuxuryWideHubCard(
                item = settingsItem,
                isArabic = isArabic,
                isFeaturedHighlight = false,
                modifier = Modifier.padding(top = 4.dp),
                onClick = { onClickItem(settingsItem.id) }
            )
        }
    }
}

@Composable
private fun HubSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = if (isArabic) "ابحث عن خدمة أو قسم (مثال: القبلة، التفسير، الختمة)..." else "Search services (e.g. Qibla, Tafseer, Khatmah)...",
                fontSize = 12.sp,
                color = if (darkSurface) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = if (isArabic) "بحث" else "Search",
                tint = GoldAccent,
                modifier = Modifier.size(19.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isArabic) "مسح البحث" else "Clear search",
                        tint = if (darkSurface) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (darkSurface) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = if (darkSurface) Color.White.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surface,
            focusedBorderColor = GoldAccent,
            unfocusedBorderColor = GoldAccent.copy(alpha = 0.4f),
            focusedTextColor = if (darkSurface) Color.White else MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = if (darkSurface) Color.White else MaterialTheme.colorScheme.onSurface,
            cursorColor = GoldAccent
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("more_menu_search_input")
    )
}

@Composable
private fun EmptyHubSearchNotice(isArabic: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isArabic) "لا توجد خدمة مطابقة لبحثك" else "No matching service found",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun LuxuryHubCard(
    item: IslamicHubDestination,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 138.dp,
    isFeaturedHighlight: Boolean = false
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .height(height)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isFeaturedHighlight) 1.2.dp else 0.75.dp,
            color = GoldAccent.copy(alpha = if (isFeaturedHighlight) 0.65f else 0.24f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isFeaturedHighlight) 3.dp else 1.5.dp,
            pressedElevation = 1.dp
        ),
        modifier = cardModifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(item.gradientColors))
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Emoji Container with Subtle Golden Ring
                Box(
                    modifier = Modifier
                        .size(if (isFeaturedHighlight) 44.dp else 40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.22f))
                        .border(1.dp, GoldAccent.copy(alpha = if (isFeaturedHighlight) 0.75f else 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.emoji,
                        fontSize = if (isFeaturedHighlight) 22.sp else 20.sp
                    )
                }

                // Title
                Text(
                    text = if (isArabic) item.titleAr else item.titleEn,
                    fontSize = if (isFeaturedHighlight) 14.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    minLines = if (isFeaturedHighlight) 1 else 2,
                    lineHeight = 17.sp,
                    overflow = TextOverflow.Ellipsis
                )

                // Calm Translucent Badge Pill (solid gold reserved for featured highlight)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isFeaturedHighlight) GoldAccent else Color.White.copy(alpha = 0.11f)
                        )
                        .border(
                            width = if (isFeaturedHighlight) 0.dp else 0.6.dp,
                            color = if (isFeaturedHighlight) Color.Transparent else GoldAccent.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isArabic) item.badgeAr else item.badgeEn,
                        fontSize = 10.sp,
                        fontWeight = if (isFeaturedHighlight) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isFeaturedHighlight) Color(0xFF061628) else GoldAccentLight,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LuxuryWideHubCard(
    item: IslamicHubDestination,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFeaturedHighlight: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isFeaturedHighlight) 1.2.dp else 0.8.dp,
            color = GoldAccent.copy(alpha = if (isFeaturedHighlight) 0.65f else 0.30f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isFeaturedHighlight) 4.dp else 2.dp,
            pressedElevation = 1.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(item.gradientColors))
                .padding(horizontal = 14.dp, vertical = if (isFeaturedHighlight) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isFeaturedHighlight) 48.dp else 42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(1.2.dp, GoldAccent.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.emoji,
                    fontSize = if (isFeaturedHighlight) 24.sp else 20.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isArabic) item.titleAr.replace("\n", " ") else item.titleEn.replace("\n", " "),
                    fontSize = if (isFeaturedHighlight) 15.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isFeaturedHighlight) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldAccent)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isArabic) item.badgeAr else item.badgeEn,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF061628),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = if (isArabic) item.badgeAr else item.badgeEn,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoldAccentLight.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = GoldAccentLight,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

