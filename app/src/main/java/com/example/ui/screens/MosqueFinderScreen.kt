package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.MosqueFetchState
import com.example.data.NearbyMosqueRepository
import com.example.data.NearbyMosqueResult
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.google.android.gms.location.LocationServices
import java.util.Locale

@SuppressLint("MissingPermission")
@Composable
fun MosqueFinderScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var radiusKm by remember { mutableFloatStateOf(5f) }
    var activeLat by remember { mutableDoubleStateOf(settings.customLatitude) }
    var activeLng by remember { mutableDoubleStateOf(settings.customLongitude) }
    var usingLiveGps by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var fetchState by remember { mutableStateOf<MosqueFetchState>(MosqueFetchState.Loading) }

    fun fetchFreshGpsLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) return

        try {
            val fused = LocationServices.getFusedLocationProviderClient(context)
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    activeLat = loc.latitude
                    activeLng = loc.longitude
                    usingLiveGps = true
                    refreshTrigger++
                }
            }
        } catch (_: Exception) {
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchFreshGpsLocation()
        } else {
            Toast.makeText(
                context,
                if (isArabic) "سيتم البحث حول موقع المدينة المحددة" else "Searching around saved city location",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        fetchFreshGpsLocation()
    }

    LaunchedEffect(activeLat, activeLng, radiusKm, refreshTrigger) {
        fetchState = MosqueFetchState.Loading
        fetchState = NearbyMosqueRepository.fetchNearbyMosques(
            latitude = activeLat,
            longitude = activeLng,
            radiusMeters = (radiusKm * 1000).toInt()
        )
    }

    val allMosques: List<NearbyMosqueResult> = when (val s = fetchState) {
        is MosqueFetchState.Success -> s.mosques
        is MosqueFetchState.Error -> s.fallback
        MosqueFetchState.Loading -> emptyList()
    }

    val filteredMosques = remember(allMosques, searchQuery, radiusKm) {
        allMosques.filter { mosque ->
            val matchesRadius = if (mosque.isLiveResult) mosque.distanceKm <= radiusKm + 0.5f else true
            val matchesQuery = if (searchQuery.isBlank()) true else {
                mosque.nameAr.contains(searchQuery, ignoreCase = true) ||
                    mosque.nameEn.contains(searchQuery, ignoreCase = true) ||
                    mosque.addressAr.contains(searchQuery, ignoreCase = true)
            }
            matchesRadius && matchesQuery
        }
    }

    fun openMosqueDirections(mosque: NearbyMosqueResult) {
        try {
            val label = Uri.encode(if (isArabic) mosque.nameAr else mosque.nameEn)
            val geoUri = Uri.parse("geo:${mosque.latitude},${mosque.longitude}?q=${mosque.latitude},${mosque.longitude}($label)")
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${mosque.latitude},${mosque.longitude}")
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        } catch (_: Exception) {
            Toast.makeText(context, if (isArabic) "تعذر فتح الخريطة" else "Unable to open maps", Toast.LENGTH_SHORT).show()
        }
    }

    fun openNearbyMosquesAroundLocation() {
        try {
            val geoUri = if (activeLat != 0.0 && activeLng != 0.0) {
                Uri.parse("geo:$activeLat,$activeLng?q=mosque")
            } else {
                Uri.parse("geo:0,0?q=" + Uri.encode("مساجد قريبة"))
            }
            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
        } catch (_: Exception) {
            val fallbackUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=mosque+near+$activeLat,$activeLng")
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "المساجد القريبة" else "Nearby Mosques",
            subtitle = if (usingLiveGps) {
                if (isArabic) "موقعك المباشر GPS" else "Live GPS Location"
            } else {
                (if (isArabic) settings.customCityNameAr else settings.customCityNameEn).ifBlank { null }
            },
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.Mosque,
            onBack = onBack,
            backTestTag = "mosques_back_button",
            trailingContent = {
                IconButton(
                    onClick = { refreshTrigger++ },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mosques_refresh_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = if (isArabic) "تحديث المساجد" else "Refresh mosques",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HERO CARD: LIVE RADAR + GPS ACTION
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF081D36), Color(0xFF134E6F))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = GoldAccent.copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NearMe,
                                        contentDescription = null,
                                        tint = GoldAccentLight,
                                        modifier = Modifier.padding(9.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "رادار المساجد المباشر حولك" else "Live Nearby Mosques Radar",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp
                                        )
                                    )
                                    val countLabel = when (fetchState) {
                                        is MosqueFetchState.Loading -> if (isArabic) "جارٍ البحث عن المساجد القريبة..." else "Searching nearby mosques..."
                                        is MosqueFetchState.Success -> if (isArabic) "تم العثور على ${filteredMosques.size} مسجد ضمن ${radiusKm.toInt()} كم" else "Found ${filteredMosques.size} mosques within ${radiusKm.toInt()} km"
                                        is MosqueFetchState.Error -> if (isArabic) "وضع عدم الاتصال • يمكنك فتح الخريطة المباشرة" else "Offline fallback • Open live map below"
                                    }
                                    Text(
                                        text = countLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color.White.copy(alpha = 0.84f),
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        locationPermLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = Color(0xFF061529)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("mosques_gps_button")
                                ) {
                                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "تحديث بموقعي" else "Use GPS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { openNearbyMosquesAroundLocation() },
                                    border = BorderStroke(1.dp, GoldAccentLight.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("mosques_open_map_button")
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "عرض بالخريطة" else "Open Map",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SEARCH BAR
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث باسم المسجد أو الشارع..." else "Search mosque or street...",
                            fontSize = 13.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosques_search_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true
                )
            }

            // RADIUS FILTER CHIPS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1f, 3f, 5f, 10f).forEach { dist ->
                        FilterChip(
                            selected = radiusKm == dist,
                            onClick = { radiusKm = dist },
                            label = {
                                Text(
                                    text = if (isArabic) "${dist.toInt()} كم" else "${dist.toInt()} km",
                                    fontSize = 12.5.sp,
                                    fontWeight = if (radiusKm == dist) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // LOADING OR OFFLINE BANNER
            when (val state = fetchState) {
                is MosqueFetchState.Loading -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isArabic) "جارٍ جلب المساجد القريبة من موقعك..." else "Finding nearby mosques around you...",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                is MosqueFetchState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF2B2113) else Color(0xFFFFF8E1),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isArabic) state.messageAr else state.messageEn,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                is MosqueFetchState.Success -> {
                    if (filteredMosques.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = EmeraldPrimary.copy(alpha = 0.6f),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isArabic) "لا توجد نتائج مطابقة ضمن هذا النطاق" else "No matching mosques in this radius",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isArabic) "جرّب توسيع نطاق البحث إلى 10 كم أو البحث عبر الخريطة." else "Try expanding the radius to 10 km or opening Maps.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // MOSQUE RESULT CARDS
            items(filteredMosques, key = { it.id }) { mosque ->
                val distanceFormatted = if (mosque.distanceKm < 1f) {
                    val meters = (mosque.distanceKm * 1000).toInt().coerceAtLeast(10)
                    if (isArabic) "$meters م" else "$meters m"
                } else {
                    val kmText = String.format(Locale.US, "%.1f", mosque.distanceKm)
                    if (isArabic) "$kmText كم" else "$kmText km"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                        modifier = Modifier.padding(9.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isArabic) mosque.nameAr else mosque.nameEn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isArabic) mosque.addressAr else mosque.addressEn,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDark) EmeraldPrimary.copy(alpha = 0.28f) else EmeraldPrimary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = distanceFormatted,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Direction & Walking Estimate Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "اتجاه: ${mosque.directionLabel(true)}" else "Dir: ${mosque.directionLabel(false)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (mosque.distanceKm <= 5f) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "~${mosque.walkingMinutes} دقيقة مشياً" else "~${mosque.walkingMinutes} min walk",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { openMosqueDirections(mosque) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "المسار والاتجاهات" else "Directions",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            if (isArabic)
                                                "موقع المسجد: ${mosque.nameAr}\nhttps://maps.google.com/?q=${mosque.latitude},${mosque.longitude}"
                                            else
                                                "Mosque: ${mosque.nameEn}\nhttps://maps.google.com/?q=${mosque.latitude},${mosque.longitude}"
                                        )
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, if (isArabic) "مشاركة موقع المسجد" else "Share Mosque"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = if (isArabic) "مشاركة" else "Share", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
