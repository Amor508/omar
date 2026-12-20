package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.AppThemeColor
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SplashVisualColors(
    val bgTop: Color,
    val bgUpperMid: Color,
    val bgLowerMid: Color,
    val bgBottom: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val violetHorizon: Color
)

private fun resolveSplashColors(themeColor: AppThemeColor): SplashVisualColors = when (themeColor) {
    AppThemeColor.CELESTIAL_TEAL -> SplashVisualColors(
        bgTop = Color(0xFF040D1B),
        bgUpperMid = Color(0xFF0B203B),
        bgLowerMid = Color(0xFF13465B),
        bgBottom = Color(0xFF061326),
        primaryGlow = Color(0xFF33B2C4),
        secondaryGlow = Color(0xFF1D7888),
        violetHorizon = Color(0xFF3F3268)
    )
    AppThemeColor.EMERALD -> SplashVisualColors(
        bgTop = Color(0xFF030F0B),
        bgUpperMid = Color(0xFF08261D),
        bgLowerMid = Color(0xFF0F4A39),
        bgBottom = Color(0xFF04140F),
        primaryGlow = Color(0xFF2DD4BF),
        secondaryGlow = Color(0xFF0F766E),
        violetHorizon = Color(0xFF134E4A)
    )
    AppThemeColor.ROYAL_GOLD -> SplashVisualColors(
        bgTop = Color(0xFF0E0B05),
        bgUpperMid = Color(0xFF221A0B),
        bgLowerMid = Color(0xFF3A2B12),
        bgBottom = Color(0xFF110D06),
        primaryGlow = Color(0xFFF6D365),
        secondaryGlow = Color(0xFFD4A238),
        violetHorizon = Color(0xFF4A3516)
    )
    AppThemeColor.DEEP_BLUE -> SplashVisualColors(
        bgTop = Color(0xFF050717),
        bgUpperMid = Color(0xFF10153B),
        bgLowerMid = Color(0xFF232259),
        bgBottom = Color(0xFF070A1F),
        primaryGlow = Color(0xFF7DD3FC),
        secondaryGlow = Color(0xFF6366F1),
        violetHorizon = Color(0xFF4338CA)
    )
}

/**
 * Modern Celestial Opening Splash Screen for "مُؤَذِّنُ عُمَرْ" (Muezzin Omar).
 * Features a smooth one-shot spring icon entrance, atmospheric Mihrab horizon aura,
 * Adhan soundwave accents, and a sleek progress bar without heavy infinite loops.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OmarSplashScreen(
    isArabic: Boolean,
    themeColor: AppThemeColor = AppThemeColor.CELESTIAL_TEAL,
    onFinish: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.86f) }
    val contentAlpha = remember { Animatable(0f) }
    var isCompleted by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!isCompleted) {
            isCompleted = true
            onFinish()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1350, easing = LinearEasing)
        )
        finishOnce()
    }

    val palette = remember(themeColor) { resolveSplashColors(themeColor) }
    val goldBright = Color(0xFFF9E29C)
    val goldRich = Color(0xFFE9C46A)
    val goldDeep = Color(0xFFA97E24)
    val mistCyan = Color(0xFFE3F5FA)
    val percentInt = (progress.value * 100).toInt().coerceIn(0, 100)

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.bgTop,
                            palette.bgUpperMid,
                            palette.bgLowerMid,
                            palette.bgBottom
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h * 0.35f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.primaryGlow.copy(alpha = 0.28f),
                            palette.violetHorizon.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = w * 0.72f
                    ),
                    center = center,
                    radius = w * 0.72f
                )

                drawModernSplashArch(
                    width = w,
                    height = h,
                    goldColor = goldRich.copy(alpha = 0.34f),
                    accentColor = palette.primaryGlow.copy(alpha = 0.20f)
                )

                // Subtle acoustic Adhan wave bars flanking the central horizon
                drawAdhanSoundwaveFlanks(
                    centerY = h * 0.35f,
                    width = w,
                    goldColor = goldRich.copy(alpha = 0.28f),
                    progress = contentAlpha.value
                )
            }

            // Top Chrome Bar (Edition Badge + Accessible Skip Pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, goldRich.copy(alpha = 0.38f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = goldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "الإصدار الحديث ${BuildConfig.VERSION_NAME}" else "Modern Edition v${BuildConfig.VERSION_NAME}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = goldBright
                        )
                    }
                }

                Surface(
                    onClick = { finishOnce() },
                    shape = RoundedCornerShape(50),
                    color = palette.primaryGlow.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, goldRich.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "تخطي" else "Skip",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = goldBright
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = if (isArabic) "تخطي" else "Skip",
                            tint = goldBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Main Central Brand Hero
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .alpha(contentAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 21.sp,
                    color = goldBright,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(1.dp)
                            .background(goldRich.copy(alpha = 0.55f))
                    )
                    Text(text = "  ✦  ", fontSize = 10.sp, color = palette.primaryGlow)
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(1.dp)
                            .background(goldRich.copy(alpha = 0.55f))
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Squircle Framed Brand Icon with Dual Celestial Glow
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(176.dp)
                        .scale(emblemScale.value)
                ) {
                    Box(
                        modifier = Modifier
                            .size(172.dp)
                            .clip(RoundedCornerShape(42.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        palette.primaryGlow.copy(alpha = 0.30f),
                                        goldRich.copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .size(148.dp)
                            .shadow(
                                elevation = 22.dp,
                                shape = RoundedCornerShape(34.dp),
                                ambientColor = palette.primaryGlow,
                                spotColor = goldRich
                            )
                            .clip(RoundedCornerShape(34.dp))
                            .background(palette.bgTop)
                            .border(
                                BorderStroke(
                                    2.5.dp,
                                    Brush.sweepGradient(
                                        listOf(goldBright, goldDeep, palette.primaryGlow, goldRich, goldBright)
                                    )
                                ),
                                shape = RoundedCornerShape(34.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.muezzin_omar_icon),
                            contentDescription = if (isArabic) "أيقونة مؤذن عمر" else "Muezzin Omar Icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(34.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isArabic) "مُؤَذِّنُ عُمَرْ" else "MUEZZIN OMAR",
                    fontFamily = CairoFontFamily,
                    fontSize = 33.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isArabic) 0.5.sp else 2.5.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        brush = Brush.horizontalGradient(
                            colors = listOf(goldBright, Color.White, goldRich, goldBright)
                        )
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isArabic) {
                        "نداء الحق • مواقيت الصلاة بدقة والقرآن الكريم والأذكار"
                    } else {
                        "Sacred Call to Prayer • Precision Times, Quran & Adhkar"
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = mistCyan.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                val pillars = if (isArabic) {
                    listOf(
                        "🕌" to "أذان ومواقيت",
                        "📖" to "مصحف المدينة",
                        "📿" to "حصن المسلم",
                        "🧭" to "القبلة الدقيقة"
                    )
                } else {
                    listOf(
                        "🕌" to "Prayer & Adhan",
                        "📖" to "Medina Mushaf",
                        "📿" to "Hisn Al-Muslim",
                        "🧭" to "Qibla Compass"
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pillars.forEach { (emoji, label) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(0.9.dp, palette.primaryGlow.copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = emoji, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = mistCyan
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.1.dp, goldRich.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(0.95f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) {
                                "﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ﴾"
                            } else {
                                "“Indeed, prayer has been decreed upon the believers at specified times.”"
                            },
                            fontFamily = if (isArabic) AmiriQuranFontFamily else CairoFontFamily,
                            fontSize = if (isArabic) 18.sp else 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isArabic) "سورة النساء • آية ١٠٣" else "Surah An-Nisa • Ayah 103",
                            fontFamily = CairoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = goldRich,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(52.dp))
            }

            // Bottom Progress Capsule
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 22.dp, start = 32.dp, end = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(0.84f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "جاري فتح مؤذن عمر..." else "Opening Muezzin Omar...",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = mistCyan.copy(alpha = 0.90f)
                    )
                    Text(
                        text = "$percentInt%",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldBright
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.02f, 1f))
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        palette.secondaryGlow,
                                        palette.primaryGlow,
                                        goldRich,
                                        goldBright
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

/**
 * First-Install & App-Update Preparation Screen for "مؤذن عمر".
 */
@Composable
fun AppInitializationScreen(
    isArabic: Boolean,
    isUpdate: Boolean,
    previousVersionName: String,
    currentVersionName: String,
    themeColor: AppThemeColor = AppThemeColor.CELESTIAL_TEAL,
    onRunInitialization: suspend (onProgress: (Float, Int) -> Unit) -> Unit,
    onFinish: () -> Unit
) {
    var progressValue by remember { mutableFloatStateOf(0.04f) }
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var isDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onRunInitialization { fraction, stepIdx ->
            progressValue = fraction.coerceIn(0.04f, 1f)
            currentStepIndex = stepIdx.coerceIn(0, 3)
        }
        progressValue = 1f
        currentStepIndex = 4
        delay(50)
        if (!isDone) {
            isDone = true
            onFinish()
        }
    }

    val palette = remember(themeColor) { resolveSplashColors(themeColor) }
    val goldBright = Color(0xFFF9E29C)
    val goldRich = Color(0xFFE9C46A)
    val mistCyan = Color(0xFFE3F5FA)

    val steps = if (isArabic) {
        listOf(
            "تهيئة قاعدة بيانات القرآن الكريم وحصن المسلم",
            "ضبط محرك مواقيت الصلاة والتقويم الهجري",
            "جدولة منبهات الأذان والتواشيح والأذكار الذكية",
            "تحسين الذاكرة والأداء لمنع ثقل أو إغلاق التطبيق"
        )
    } else {
        listOf(
            "Preparing Holy Quran & Hisn Al-Muslim databases",
            "Configuring Prayer Times & Hijri calendar engine",
            "Scheduling Adhan, Tawashih & Smart Athkar alarms",
            "Optimizing device memory & startup performance"
        )
    }

    val percentInt = (progressValue * 100).toInt().coerceIn(0, 100)

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.bgTop, palette.bgLowerMid, palette.bgBottom)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .border(2.dp, goldRich, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.muezzin_omar_icon),
                        contentDescription = if (isArabic) "مؤذن عمر" else "Muezzin Omar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(26.dp))
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.primaryGlow.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, goldRich.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = goldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUpdate) {
                                if (isArabic) "تحديث وتهيئة مؤذن عمر v$currentVersionName (من v$previousVersionName)"
                                else "Updating Muezzin Omar to v$currentVersionName"
                            } else {
                                if (isArabic) "التهيئة الأولية لمؤذن عمر • v$currentVersionName"
                                else "First-Time Setup • Muezzin Omar v$currentVersionName"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = goldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isUpdate) {
                        if (isArabic) "جاري تهيئة الهوية والتحديث الجديد"
                        else "Preparing New Identity & Update"
                    } else {
                        if (isArabic) "جاري تهيئة مؤذن عمر على جهازك لأول مرة"
                        else "Initializing Muezzin Omar on Your Device"
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isArabic) {
                        "تتم هذه الخطوة مرة واحدة فقط لتجهيز قواعد البيانات والمنبهات بسلاسة تامة ودون أي إغلاق مفاجئ."
                    } else {
                        "This step runs once to pre-configure databases and prayer alarms smoothly without lag."
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 12.5.sp,
                    color = mistCyan.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.30f),
                    border = BorderStroke(1.dp, goldRich.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        steps.forEachIndexed { index, stepTitle ->
                            val isStepCompleted = currentStepIndex > index
                            val isStepActive = currentStepIndex == index

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isStepCompleted) {
                                        Icons.Default.CheckCircle
                                    } else {
                                        Icons.Default.RadioButtonUnchecked
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isStepCompleted -> palette.primaryGlow
                                        isStepActive -> goldBright
                                        else -> Color.White.copy(alpha = 0.35f)
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stepTitle,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = if (isStepActive || isStepCompleted) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isStepCompleted -> mistCyan
                                        isStepActive -> goldBright
                                        else -> Color.White.copy(alpha = 0.55f)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp, start = 28.dp, end = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "جاري تهيئة ملفات النظام..." else "Initializing system resources...",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = goldBright
                    )
                    Text(
                        text = "$percentInt%",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = goldBright
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressValue.coerceIn(0.03f, 1f))
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        palette.secondaryGlow,
                                        palette.primaryGlow,
                                        goldRich,
                                        goldBright
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawModernSplashArch(
    width: Float,
    height: Float,
    goldColor: Color,
    accentColor: Color
) {
    val margin = 16.dp.toPx()
    val archTopY = height * 0.068f
    val archShoulderY = height * 0.22f
    val bottomY = height - margin

    val path = Path().apply {
        moveTo(margin, bottomY)
        lineTo(margin, archShoulderY)
        cubicTo(
            margin, archTopY + (archShoulderY - archTopY) * 0.35f,
            width * 0.32f, archTopY + (archShoulderY - archTopY) * 0.12f,
            width / 2f, archTopY
        )
        cubicTo(
            width * 0.68f, archTopY + (archShoulderY - archTopY) * 0.12f,
            width - margin, archTopY + (archShoulderY - archTopY) * 0.35f,
            width - margin, archShoulderY
        )
        lineTo(width - margin, bottomY)
    }

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(goldColor, accentColor, goldColor.copy(alpha = 0.08f))
        ),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawAdhanSoundwaveFlanks(
    centerY: Float,
    width: Float,
    goldColor: Color,
    progress: Float
) {
    val barHeights = listOf(10f, 18f, 30f, 44f, 24f, 14f)
    val barWidth = 3.dp.toPx()
    val spacing = 7.dp.toPx()
    val leftBaseX = width * 0.14f
    val rightBaseX = width * 0.86f

    barHeights.forEachIndexed { idx, hDp ->
        val hPx = hDp.dp.toPx() * progress.coerceIn(0.2f, 1f)
        val alphaFactor = 1f - idx * 0.1f
        val barColor = goldColor.copy(alpha = (goldColor.alpha * alphaFactor).coerceIn(0.05f, 0.5f))

        drawRoundRect(
            color = barColor,
            topLeft = Offset(leftBaseX + idx * spacing, centerY - hPx / 2f),
            size = Size(barWidth, hPx),
            cornerRadius = CornerRadius(barWidth, barWidth)
        )
        drawRoundRect(
            color = barColor,
            topLeft = Offset(rightBaseX - idx * spacing - barWidth, centerY - hPx / 2f),
            size = Size(barWidth, hPx),
            cornerRadius = CornerRadius(barWidth, barWidth)
        )
    }
}
