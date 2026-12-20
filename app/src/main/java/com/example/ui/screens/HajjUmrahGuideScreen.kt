package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper

data class RitualStepItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val duaAr: String,
    val sunnahTipsAr: String
)

private val lapSupplicationsAr = listOf(
    "«سُبْحَانَ اللهِ وَالْحَمْدُ للهِ وَلَا إِلَهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ الْعَلِيِّ الْعَظِيمِ» • اللهم إيماناً بك وتصديقاً بكتابك ووفاءً بعهدك واتباعاً لسنة نبيك محمد ﷺ.",
    "«اللَّهُمَّ إِنَّ هَذَا الْبَيْتَ بَيْتُكَ، وَالْحَرَمَ حَرَمُكَ، وَالأَمْنَ أَمْنُكَ، وَالْعَبْدَ عَبْدُكَ، وَهَذَا مَقَامُ الْعَائِذِ بِكَ مِنَ النَّارِ» • اللهم ارحمني واغفر لي وتقبل مني.",
    "«اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الشَّكِّ وَالشِّرْكِ وَالشِّقَاقِ وَالنِّفَاقِ وَسُوءِ الأَخْلَاقِ وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالأَهْلِ وَالْوَلَدِ».",
    "«اللَّهُمَّ اجْعَلْهُ حَجّاً مَبْرُوراً، وَسَعْياً مَشْكُوراً، وَذَنْباً مَغْفُوراً، وَعَمَلاً صَالِحاً مَقْبُولاً، وَتِجَارَةً لَنْ تَبُورَ».",
    "«اللَّهُمَّ أَظِلَّنِي تَحْتَ ظِلِّ عَرْشِكَ يَوْمَ لَا ظِلَّ إِلَّا ظِلُّكَ، وَاسْقِنِي بِكَأْسِ نَبِيِّكَ محمد ﷺ شَرْبَةً هَنِيئَةً لَا أَظْمَأُ بَعْدَهَا أَبَداً».",
    "«اللَّهُمَّ إِنَّ لَكَ عَلَيَّ حُقُوقاً كَثِيرَةً فِيمَا بَيْنِي وَبَيْنَكَ، وَحُقُوقاً كَثِيرَةً فِيمَا بَيْنِي وَبَيْنَ خَلْقِكَ، اللَّهُمَّ مَا كَانَ لَكَ مِنْهَا فَاغْفِرْهُ لِي، وَمَا كَانَ لِخَلْقِكَ فَتَحَمَّلْهُ عَنِّي».",
    "«اللَّهُمَّ إِنِّي أَسْأَلُكَ إِيمَاناً كَامِلاً، وَيَقِيناً صَادِقاً، وَرِزْقاً وَاسِعاً، وَقَلْباً خَاشِعاً، وَلِسَاناً ذَاكِراً، وَتَوْبَةً نَصُوحاً قَبْلَ الْمَوْتِ»."
)

private val umrahSteps = listOf(
    RitualStepItem(
        id = "umrah_1",
        titleAr = "1. الإحرام من الميقات والتلبية",
        subtitleAr = "الاغتسال، التطيب في البدن، لبس إزار ورداء أبيضين للرجل، وعقد نية العمرة",
        duaAr = "«لَبَّيْكَ اللَّهُمَّ عُمْرَةً» ثم التلبية: «لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ»",
        sunnahTipsAr = "يُسن الإكثار من التلبية ورفع الصوت بها للرجال حتى رؤية الكعبة المشرفة والبدء بالطواف."
    ),
    RitualStepItem(
        id = "umrah_2",
        titleAr = "2. دخول المسجد الحرام ورؤية الكعبة",
        subtitleAr = "التقدم بالرجل اليمنى بخشوع وتعظيم لبيت الله الحرام",
        duaAr = "«بِسْمِ اللهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ، أَعُوذُ بِاللهِ الْعَظِيمِ وَبِوَجْهِهِ الْكَرِيمِ وَسُلْطَانِهِ الْقَدِيمِ مِنَ الشَّيْطَانِ الرَّجِيمِ»",
        sunnahTipsAr = "قطع التلبية عند الشروع في الطواف، والتوجه إلى الحجر الأسود لاستلامه أو الإشارة إليه."
    ),
    RitualStepItem(
        id = "umrah_3",
        titleAr = "3. طواف العمرة (7 أشواط حول الكعبة)",
        subtitleAr = "يبدأ كل شوط من الحجر الأسود وينتهي إليه، وتكون الكعبة عن يسارك",
        duaAr = "عند الحجر الأسود: «بِسْمِ اللهِ وَاللهُ أَكْبَرُ» • وبين الركن اليماني والحجر الأسود: «رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ»",
        sunnahTipsAr = "يُسن للرجل في طواف القدوم/العمرة: الاضطباع (كشف الكتف الأيمن) في جميع الأشواط، والرَمَل (الإسراع مع مقاربة الخطى) في الأشواط الثلاثة الأولى فقط."
    ),
    RitualStepItem(
        id = "umrah_4",
        titleAr = "4. صلاة ركعتين خلف مقام إبراهيم وماء زمزم",
        subtitleAr = "تغطية الكتفين بعد الطواف وصلاة ركعتين والشرب من ماء زمزم",
        duaAr = "تلو قوله تعالى: ﴿وَاتَّخِذُوا مِنْ مَقَامِ إِبْرَاهِيمَ مُصَلًّى﴾ • ويقرأ في الأولى بعد الفاتحة ﴿قُلْ يَا أَيُّهَا الْكَافِرُونَ﴾ وفي الثانية ﴿قُلْ هُوَ اللَّهُ أَحَدٌ﴾",
        sunnahTipsAr = "الشرب من ماء زمزم والتضلع منه والدعاء بحاجات الدنيا والآخرة فماء زمزم لما شُرب له."
    ),
    RitualStepItem(
        id = "umrah_5",
        titleAr = "5. السعي بين الصفا والمروة (7 أشواط)",
        subtitleAr = "يبدأ من الصفا وينتهي بالمروة (الذهاب شوط والعودة شوط)",
        duaAr = "عند صعود الصفا: ﴿إِنَّ الصَّفَا وَالْمَرْوَةَ مِنْ شَعَائِرِ اللَّهِ﴾ «أَبْدَأُ بِمَا بَدَأَ اللَّهُ بِهِ» ثم يستقبل القبلة ويكبر ثلاثاً ويقول: «لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ، أَنْجَزَ وَعْدَهُ، وَنَصَرَ عَبْدَهُ، وَهَزَمَ الأَحْزَابَ وَحْدَهُ»",
        sunnahTipsAr = "يُسن للرجال الإسراع (الهرولة) بين العلمين الأخضرين فقط، ولا يُشترط للسعي الطهارة وإن كان الأفضل أن يكون على وضوء."
    ),
    RitualStepItem(
        id = "umrah_6",
        titleAr = "6. الحلق أو التقصير والتحلل من الإحرام",
        subtitleAr = "حلق شعر الرأس بالكامل أو تقصيره من جميع جوانبه للرجل، وقص قدر أنملة للمرأة",
        duaAr = "«اللَّهُمَّ اغْفِرْ لِلْمُحَلِّقِينَ» قالوا: والمقصرين يا رسول الله؟ قال: «اللَّهُمَّ اغْفِرْ لِلْمُحَلِّقِينَ» ثلاثاً ثم قال في الرابعة: «وَالْمُقَصِّرِينَ»",
        sunnahTipsAr = "بهذا تتم العمرة بحمد الله ويحل للمعتمر كل شيء حُرّم عليه بالإحرام."
    )
)

private val hajjDays = listOf(
    RitualStepItem(
        id = "hajj_1",
        titleAr = "اليوم 8 ذي الحجة • يوم التروية (مِنى)",
        subtitleAr = "الإحرام بالحج والتوجه إلى مشعر منى والمبيت بها",
        duaAr = "«لَبَّيْكَ اللَّهُمَّ حَجّاً» والإكثار من التلبية والذكر وصلاة الظهر والعصر والمغرب والعشاء والفجر في منى قصراً للرباعية بدون جمع.",
        sunnahTipsAr = "المبيت في منى ليلة التاسع سنة مؤكدة اقتداءً بالنبي ﷺ."
    ),
    RitualStepItem(
        id = "hajj_2",
        titleAr = "اليوم 9 ذي الحجة • يوم عرفة (الركن الأعظم)",
        subtitleAr = "التوجه إلى عرفة بعد شروق الشمس والوقوف بها إلى غروب الشمس",
        duaAr = "خير الدعاء دعاء يوم عرفة: «لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ»",
        sunnahTipsAr = "تُصلى الظهر والعصر بمسجد نمرة (أو في المخيم) جمع تقديم وقصراً (ركعتين لكل صلاة) بأذان واحد وإقامتين، والتفرغ التام للدعاء والتضرع حتى الغروب."
    ),
    RitualStepItem(
        id = "hajj_3",
        titleAr = "ليلة 10 ذي الحجة • المبيت في مزدلفة",
        subtitleAr = "الإفاضة من عرفة بعد الغروب بسكينة إلى مزدلفة",
        duaAr = "صلاة المغرب (3 ركعات) والعشاء (ركعتان) جمع تأخير فور الوصول إلى مزدلفة، والمبيت بها إلى الفجر والذكر عند المشعر الحرام.",
        sunnahTipsAr = "يجوز للضعفة والنساء وكبار السن الدفع من مزدلفة بعد منتصف الليل."
    ),
    RitualStepItem(
        id = "hajj_4",
        titleAr = "اليوم 10 ذي الحجة • يوم النحر الأكبر",
        subtitleAr = "أعمال يوم العيد الأربعة: الرمي، النحر، الحلق، وطواف الإفاضة",
        duaAr = "رمي جمرة العقبة الكبرى بـ 7 حصيات متعاقبات يكبر مع كل حصاة: «اللهُ أَكْبَرُ» ويقطع التلبية عند البدء بالرمي.",
        sunnahTipsAr = "ترتيب أعمال يوم النحر الأفضل: (1) رمي جمرة العقبة، (2) نحر الهدي، (3) الحلق أو التقصير، (4) طواف الإفاضة والسعي، ولو قدّم بعضها على بعض فلا حرج."
    ),
    RitualStepItem(
        id = "hajj_5",
        titleAr = "الأيام 11 و 12 و 13 ذي الحجة • أيام التشريق وطواف الوداع",
        subtitleAr = "المبيت بمنى ورمي الجمرات الثلاث (الصغرى، الوسطى، الكبرى) بعد الزوال",
        duaAr = "يرمي كل جمرة بـ 7 حصيات مع التكبير، ويقف للدعاء طويلاً مستقبلاً القبلة بعد الجمرة الصغرى وبعد الوسطى، ولا يقف بعد جمرة العقبة الكبرى.",
        sunnahTipsAr = "يجوز التعجل في اليوم الثاني عشر بشرط الخروج من منى قبل غروب الشمس، ثم يختم الحاج بطواف الوداع قبل مغادرة مكة المكرمة."
    )
)

@Composable
fun HajjUmrahGuideScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "hajj_umrah_prefs") }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Tawaf/Sa'i Counter, 1 = Umrah Guide, 2 = Hajj Guide
    var isTawafMode by remember { mutableStateOf(prefs.getBoolean("is_tawaf_mode", true)) }
    var currentLap by remember { mutableIntStateOf(prefs.getInt("current_lap", 1).coerceIn(1, 7)) }
    var isCompletedAllLaps by remember { mutableStateOf(prefs.getBoolean("completed_all_laps", false)) }

    val completedSteps = remember {
        val saved = prefs.getStringSet("completed_steps", emptySet()) ?: emptySet()
        mutableStateListOf<String>().apply { addAll(saved) }
    }

    fun saveLapState(lap: Int, completed: Boolean, tawaf: Boolean) {
        currentLap = lap
        isCompletedAllLaps = completed
        isTawafMode = tawaf
        prefs.edit()
            .putInt("current_lap", lap)
            .putBoolean("completed_all_laps", completed)
            .putBoolean("is_tawaf_mode", tawaf)
            .apply()
    }

    fun toggleStepCompletion(stepId: String) {
        if (completedSteps.contains(stepId)) {
            completedSteps.remove(stepId)
        } else {
            completedSteps.add(stepId)
        }
        prefs.edit().putStringSet("completed_steps", completedSteps.toSet()).apply()
        HapticHelper.performLightImpact(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = Color(0xFF0A1F38),
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = GoldAccentLight
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabic) "دليل الحج والعمرة وعداد الطواف 🕋" else "Hajj, Umrah & Tawaf Counter 🕋",
                            color = Color.White,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = CairoFontFamily
                        )
                        Text(
                            text = if (isArabic) "عداد الأشواط الذكي • المناسك خطوة بخطوة • الأدعية المأثورة" else "7-Lap Tawaf & Sa'i Counter • Step-by-Step Guide",
                            color = GoldAccentLight.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.18f))
                            .border(1.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🕋", fontSize = 19.sp)
                    }
                }

                // 3-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        0 to (if (isArabic) "🔄 عداد الطواف والسعي" else "🔄 Tawaf/Sa'i"),
                        1 to (if (isArabic) "🕋 مناسك العمرة" else "🕋 Umrah"),
                        2 to (if (isArabic) "⛺ مناسك الحج" else "⛺ Hajj")
                    )
                    tabs.forEach { (idx, title) ->
                        val selected = activeTab == idx
                        Surface(
                            color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = idx }
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color(0xFF071F16) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // TAB 0: SMART TAWAF & SA'I 7-LAP COUNTER
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    // Mode selector: Tawaf vs Sa'i
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { saveLapState(1, false, true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTawafMode) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isTawafMode) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (isTawafMode) GoldAccent else Color.Transparent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🕋 الطواف (7 أشواط)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = { saveLapState(1, false, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isTawafMode) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isTawafMode) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (!isTawafMode) GoldAccent else Color.Transparent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("⛰️ السعي (7 أشواط)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                // Main Circular 7-Lap Counter Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.65f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0B2545), Color(0xFF134B6E))
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isTawafMode) "طواف الكعبة المشرفة (من الحجر الأسود إلى الحجر الأسود)"
                                else "السعي بين الصفا والمروة",
                                color = GoldAccentLight,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Direction or Sunnah badge for the current lap
                            val statusNote = if (isCompletedAllLaps) {
                                "✅ اكتملت الأشواط السبعة بحمد الله! تقبل الله طاعتكم"
                            } else if (isTawafMode) {
                                if (currentLap <= 3) "⚡ سنة للرجال في هذا الشوط ($currentLap): الرَمَل (الإسراع) والاضطباع"
                                else "🚶 المشي بسكينة وخشوع في هذا الشوط ($currentLap من 7)"
                            } else {
                                if (currentLap % 2 == 1) "⬆️ اتجاه الشوط ($currentLap): من جبل الصفا إلى جبل المروة"
                                else "⬇️ اتجاه الشوط ($currentLap): من جبل المروة إلى جبل الصفا"
                            }

                            Surface(
                                color = GoldAccent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = statusNote,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Circular Progress Ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(165.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { if (isCompletedAllLaps) 1f else (currentLap / 7f) },
                                    modifier = Modifier.fillMaxSize(),
                                    color = GoldAccent,
                                    trackColor = Color.White.copy(alpha = 0.12f),
                                    strokeWidth = 12.dp
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isCompletedAllLaps) "7 / 7" else "$currentLap / 7",
                                        color = GoldAccentLight,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (isCompletedAllLaps) "تم الإتمام 🎉" else "الشوط الحالي",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // 7 Lap Pills Indicator
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..7).forEach { lapNum ->
                                    val done = isCompletedAllLaps || lapNum < currentLap
                                    val active = !isCompletedAllLaps && lapNum == currentLap
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    done -> Color(0xFF10B981)
                                                    active -> GoldAccent
                                                    else -> Color.White.copy(alpha = 0.12f)
                                                }
                                            )
                                            .clickable {
                                                saveLapState(lapNum, false, isTawafMode)
                                                HapticHelper.performLightImpact(context)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$lapNum",
                                            color = if (active || done) Color(0xFF071F16) else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Controls: Previous Lap, Next/Complete Lap, Reset
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (isCompletedAllLaps) {
                                            saveLapState(7, false, isTawafMode)
                                        } else if (currentLap > 1) {
                                            saveLapState(currentLap - 1, false, isTawafMode)
                                        }
                                        HapticHelper.performLightImpact(context)
                                    },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White)
                                }

                                Button(
                                    onClick = {
                                        if (!isCompletedAllLaps) {
                                            if (currentLap < 7) {
                                                saveLapState(currentLap + 1, false, isTawafMode)
                                                HapticHelper.performLightImpact(context)
                                            } else {
                                                saveLapState(7, true, isTawafMode)
                                                HapticHelper.performSuccessCelebration(context)
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = Color(0xFF071F16)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isCompletedAllLaps -> "اكتملت الأشواط السبعة ✅"
                                            currentLap < 7 -> "إتمام الشوط $currentLap والانتقال للشوط ${currentLap + 1}"
                                            else -> "إتمام الشوط السابع والأخير 🎉"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        saveLapState(1, false, isTawafMode)
                                        HapticHelper.performLightImpact(context)
                                    },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Supplication Card for Current Lap + Yemeni Corner Dua
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "🤲 دعاء الشوط ($currentLap) المختار والذكر المسنون",
                                color = EmeraldPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lapSupplicationsAr[(currentLap - 1).coerceIn(0, 6)],
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                fontFamily = AmiriFontFamily,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (isTawafMode) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = GoldAccent.copy(alpha = 0.3f)
                                )
                                Text(
                                    text = "✨ الدعاء النبوي الثابت بين الركن اليماني والحجر الأسود:",
                                    color = GoldAccent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AmiriFontFamily,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // TAB 1 (UMRAH) OR TAB 2 (HAJJ) STEP-BY-STEP INTERACTIVE CHECKLIST
            val steps = if (activeTab == 1) umrahSteps else hajjDays
            val completedCount = steps.count { completedSteps.contains(it.id) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2945)),
                        border = BorderStroke(1.dp, GoldAccent)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activeTab == 1) "متابعة خطوات العمرة المباركة" else "متابعة أيام ومناسك الحج",
                                    color = GoldAccentLight,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "$completedCount / ${steps.size} مكتمل",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { completedCount.toFloat() / steps.size.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = GoldAccent,
                                trackColor = Color.White.copy(alpha = 0.2f)
                            )
                        }
                    }
                }

                itemsIndexed(steps, key = { _, s -> s.id }) { _, step ->
                    val isDone = completedSteps.contains(step.id)
                    var expanded by remember { mutableStateOf(true) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) EmeraldPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDone) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { toggleStepCompletion(step.id) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isDone) Color(0xFF10B981) else Color.Gray.copy(alpha = 0.45f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = step.titleAr,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = step.subtitleAr,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(
                                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null
                                    )
                                }
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Surface(
                                        color = Color(0xFF0E2945).copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = step.duaAr,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 17.sp,
                                            lineHeight = 28.sp,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "💡 الفقه والسنن: ${step.sunnahTipsAr}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp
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
