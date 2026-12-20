package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class NavTab(val titleAr: String, val titleEn: String, val icon: ImageVector) {
    PRAYERS("المواقيت", "Prayers", Icons.Default.AccessTime),
    AZKAR("الأذكار", "Azkar", Icons.Default.MenuBook),
    TASBIH("السبحة", "Tasbih", Icons.Default.AutoAwesome),
    AUDIO("القرآن", "Quran", Icons.Default.GraphicEq),
    MORE("المزيد", "More", Icons.Default.GridView),
    SETTINGS("الإعدادات", "Settings", Icons.Default.Settings)
}
