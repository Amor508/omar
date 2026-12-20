package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LocalAppBrandPalette
import com.example.util.HapticHelper

private data class PersistentNavItem(
    val tab: NavTab,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector,
    val testTag: String
)

private fun getPersistentNavItems(): List<PersistentNavItem> = listOf(
    PersistentNavItem(
        tab = NavTab.PRAYERS,
        labelAr = "المواقيت",
        labelEn = "Prayers",
        icon = Icons.Default.AccessTimeFilled,
        testTag = "nav_tab_prayers"
    ),
    PersistentNavItem(
        tab = NavTab.AUDIO,
        labelAr = "القرآن",
        labelEn = "Quran",
        icon = Icons.Outlined.AutoStories,
        testTag = "nav_tab_quran"
    ),
    PersistentNavItem(
        tab = NavTab.AZKAR,
        labelAr = "الأذكار",
        labelEn = "Azkar",
        icon = Icons.Default.MenuBook,
        testTag = "nav_tab_azkar"
    ),
    PersistentNavItem(
        tab = NavTab.MORE,
        labelAr = "المزيد",
        labelEn = "More",
        icon = Icons.Default.GridView,
        testTag = "nav_tab_more"
    )
)

/**
 * Persistent 4-Tab Floating Bottom Navigation Bar:
 * المواقيت | القرآن | الأذكار | المزيد
 */
@Composable
fun UnifiedBottomNavBar(
    isArabic: Boolean,
    currentTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val items = getPersistentNavItems()
    val brand = LocalAppBrandPalette.current

    Card(
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp,
            pressedElevation = 5.dp
        ),
        border = BorderStroke(1.3.dp, brand.accentGold.copy(alpha = 0.80f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(min = 310.dp, max = 460.dp)
            .height(64.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = brand.navCenter.copy(alpha = 0.45f),
                spotColor = brand.primaryGlow.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(30.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            brand.navEdge,
                            brand.navCenter,
                            brand.navEdge
                        )
                    )
                )
                .padding(horizontal = 6.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentTab == item.tab
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) brand.accentGold else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tabBg_${item.tab.name}"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) brand.navSelectedContent else Color.White.copy(alpha = 0.90f),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tabContent_${item.tab.name}"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "tabScale_${item.tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(24.dp))
                            .background(bgColor)
                            .testTag(item.testTag)
                            .clickable {
                                HapticHelper.vibrateTick(context)
                                onSelectTab(item.tab)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = if (isArabic) item.labelAr else item.labelEn,
                                tint = if (isSelected) contentColor else GoldAccentLight.copy(alpha = 0.90f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isArabic) item.labelAr else item.labelEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    color = contentColor
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adaptive Vertical Navigation Rail for Expanded/Tablet screens (>= 840.dp)
 */
@Composable
fun UnifiedNavigationRail(
    isArabic: Boolean,
    currentTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val items = getPersistentNavItems()
    val brand = LocalAppBrandPalette.current

    Row(
        modifier = modifier
            .fillMaxHeight()
            .width(88.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        brand.navEdge,
                        brand.navCenter,
                        brand.navEdge
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            items.forEach { item ->
                val isSelected = currentTab == item.tab
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) brand.accentGold else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "railBg_${item.tab.name}"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) brand.navSelectedContent else Color.White.copy(alpha = 0.90f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "railContent_${item.tab.name}"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .testTag(item.testTag)
                        .clickable {
                            HapticHelper.vibrateTick(context)
                            onSelectTab(item.tab)
                        }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = if (isArabic) item.labelAr else item.labelEn,
                            tint = if (isSelected) contentColor else GoldAccentLight.copy(alpha = 0.90f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isArabic) item.labelAr else item.labelEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = contentColor
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(GoldAccent.copy(alpha = 0.25f))
        )
    }
}

