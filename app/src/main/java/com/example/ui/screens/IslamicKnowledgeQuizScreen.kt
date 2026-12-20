package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

private data class IslamicQuizQuestion(
    val id: Int,
    val categoryAr: String,
    val questionAr: String,
    val optionsAr: List<String>,
    val correctIndex: Int,
    val explanationAr: String
)

private data class FiqhGuideChapter(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val pointsAr: List<String>,
    val evidenceAr: String
)

private data class SeerahMilestone(
    val yearLabelAr: String,
    val titleAr: String,
    val summaryAr: String,
    val lessonAr: String
)

private val QUIZ_BANK = listOf(
    IslamicQuizQuestion(
        1, "القرآن الكريم",
        "ما هي السورة التي تعدل ثلث القرآن الكريم في الأجر؟",
        listOf("سورة الفاتحة", "سورة الإخلاص", "سورة يس", "سورة الملك"),
        1,
        "قال النبي ﷺ في سورة الإخلاص: «أيعجز أحدكم أن يقرأ في ليلة ثلث القرآن؟... قل هو الله أحد تعدل ثلث القرآن» (رواه مسلم)."
    ),
    IslamicQuizQuestion(
        2, "القرآن الكريم",
        "ما هي أعظم آية في كتاب الله تعالى؟",
        listOf("آية الدَّين", "آية الكرسي", "آخر آيتين من البقرة", "آية النور"),
        1,
        "سأل النبي ﷺ أُبيّ بن كعب عن أعظم آية في كتاب الله فقال: الله لا إله إلا هو الحي القيوم، فضرب في صدره وقال: «ليهنك العلم أبا المنذر»."
    ),
    IslamicQuizQuestion(
        3, "القرآن الكريم",
        "كم عدد السور المبدوءة بالبسملة بدون «بسم الله الرحمن الرحيم» في أولها؟",
        listOf("سورة واحدة (التوبة)", "سورتان (التوبة والنمل)", "ثلاث سور", "لا توجد سورة"),
        0,
        "سورة التوبة هي السورة الوحيدة التي لا تبدأ بالبسملة، بينما وردت البسملة مرتين في سورة النمل."
    ),
    IslamicQuizQuestion(
        4, "السيرة النبوية",
        "في أي غار كان النبي ﷺ يتعبّد قبل نزول الوحي؟",
        listOf("غار ثور", "غار حراء", "غار أحد", "غار بدر"),
        1,
        "كان النبي ﷺ يتحنّث في غار حراء بجبل النور بمكة، وفيه نزل جبريل عليه السلام بأول آيات سورة العلق."
    ),
    IslamicQuizQuestion(
        5, "السيرة النبوية",
        "من هو الصحابي الذي رافق النبي ﷺ في الهجرة إلى المدينة؟",
        listOf("عمر بن الخطاب رضي الله عنه", "أبو بكر الصديق رضي الله عنه", "علي بن أبي طالب رضي الله عنه", "عثمان بن عفان رضي الله عنه"),
        1,
        "أبو بكر الصديق رضي الله عنه، وهو المذكور في قوله تعالى: ﴿إِذْ يَقُولُ لِصَاحِبِهِ لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا﴾."
    ),
    IslamicQuizQuestion(
        6, "السيرة النبوية",
        "في أي سنة هجرية وقعت غزوة بدر الكبرى؟",
        listOf("السنة الأولى للهجرة", "السنة الثانية للهجرة", "السنة الثالثة للهجرة", "السنة الخامسة للهجرة"),
        1,
        "وقعت غزوة بدر الكبرى يوم 17 رمضان في السنة الثانية للهجرة، وسماها القرآن «يوم الفرقان»."
    ),
    IslamicQuizQuestion(
        7, "فقه العبادات",
        "كم عدد فروض الوضوء المذكورة في آية المائدة؟",
        listOf("أربعة فروض", "خمسة فروض", "ستة فروض (مع الترتيب والموالاة)", "ثلاثة فروض"),
        0,
        "المذكورة نصاً في الآية أربعة: غسل الوجه، وغسل اليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين (ويضاف الترتيب والموالاة عند الجمهور)."
    ),
    IslamicQuizQuestion(
        8, "فقه العبادات",
        "ما حكم سجود السهو لمن نسي التشهد الأول وقام للركعة الثالثة واستتمّ قائماً؟",
        listOf("يعيد الصلاة كاملة", "لا يرجع ويسجد للسهو قبل السلام", "يرجع جالساً مهما حصل", "لا شيء عليه"),
        1,
        "إذا استتمّ قائماً فلا يرجع للتشهد الأول؛ لأن القيام ركن والتشهد الأول واجب، ويجبره بسجدتي السهو قبل السلام."
    ),
    IslamicQuizQuestion(
        9, "فقه العبادات",
        "ما هو مقدار زكاة المال النقدي والذهب إذا بلغ النصاب وحال عليه الحول؟",
        listOf("5% (نصف العشر)", "2.5% (ربع العشر)", "10% (العشر)", "1%"),
        1,
        "مقدار زكاة النقود والذهب والفضة وعروض التجارة هو ربع العشر (2.5%) أي قسمة المبلغ على 40."
    ),
    IslamicQuizQuestion(
        10, "فقه العبادات",
        "ما حكم من أكل أو شرب ناسياً وهو صائم في رمضان؟",
        listOf("يفسد صومه ويقضيه", "يُتمّ صومه وصيامه صحيح", "عليه كفارة إطعام", "يكمل اليوم ويقضيه احتياطاً"),
        1,
        "قال النبي ﷺ: «من نسي وهو صائم فأكل أو شرب فليتمّ صومه، فإنما أطعمه الله وسقاه» (متفق عليه)."
    ),
    IslamicQuizQuestion(
        11, "الصحابة والأنبياء",
        "من هو الصحابي الملقّب بـ «ترجمان القرآن»؟",
        listOf("عبد الله بن مسعود", "عبد الله بن عباس", "زيد بن ثابت", "أبيّ بن كعب"),
        1,
        "عبد الله بن عباس رضي الله عنهما، وقد دعا له النبي ﷺ قائلاً: «اللهم فقّهه في الدين وعلّمه التأويل»."
    ),
    IslamicQuizQuestion(
        12, "الصحابة والأنبياء",
        "ما هي السورة التي تُنجي قارئها من عذاب القبر؟",
        listOf("سورة الواقعة", "سورة الملك", "سورة السجدة", "سورة الكهف"),
        1,
        "قال النبي ﷺ: «إن سورة من القرآن ثلاثون آية شفعت لرجل حتى غُفر له، وهي سورة تبارك الذي بيده الملك»."
    )
)

private val FIQH_CHAPTERS = listOf(
    FiqhGuideChapter(
        id = "wudu",
        titleAr = "أحكام الطهارة والوضوء",
        subtitleAr = "فروض الوضوء • سننه • نواقضه • المسح على الخفين",
        pointsAr = listOf(
            "فروض الوضوء: النية (محلها القلب)، غسل الوجه مع المضمضة والاستنشاق، غسل اليدين إلى المرفقين، مسح الرأس مع الأذنين، غسل الرجلين إلى الكعبين، والترتيب والموالاة.",
            "نواقض الوضوء: الخارج من السبيلين، النوم المستغرق الثقيل، زوال العقل، وأكل لحم الإبل.",
            "المسح على الجوربين/الخفين: يُشترط لبسهما على طهارة كاملة؛ للمقيم يوم وليلة (24 ساعة) وللمسافر ثلاثة أيام بلياليها، وتبدأ المدة من أول مسحة بعد الحدث."
        ),
        evidenceAr = "قال تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ﴾ [المائدة: 6]."
    ),
    FiqhGuideChapter(
        id = "salah",
        titleAr = "فقه الصلاة وسجود السهو",
        subtitleAr = "الأركان • الواجبات • متى يسجد للسهو قبل أو بعد السلام",
        pointsAr = listOf(
            "الأركان لا تسقط سهواً: تكبيرة الإحرام، القيام مع القدرة، قراءة الفاتحة، الركوع، الرفع منه، السجود، الجلسة بين السجدتين، الطمأنينة، التشهد الأخير، والتسليم.",
            "الواجبات تُجبر بسجود السهو: التكبيرات الانتقالية، تسبيح الركوع والسجود، قول سمع الله لمن حمده، والتشهد الأول.",
            "قاعدة سجود السهو المختصرة: النقص والشك المبني على اليقين يُسجد له قبل السلام؛ والزيادة المحضة يُسجد لها بعد السلام."
        ),
        evidenceAr = "قال النبي ﷺ: «صلّوا كما رأيتموني أُصلّي» (رواه البخاري)."
    ),
    FiqhGuideChapter(
        id = "fasting",
        titleAr = "أحكام الصيام الميسّرة",
        subtitleAr = "النية • المفطرات • ما لا يفسد الصيام",
        pointsAr = listOf(
            "تبييت النية من الليل شرط في صيام الفريضة (رمضان والقضاء)، أما صيام التطوع فتصح نيته من النهار ما لم يأكل أو يشرب منذ الفجر.",
            "لا يُفسد الصيام: الأكل والشرب ناسياً، السواك ومعجون الأسنان دون بلعه، قطرة العين والأذن، الحقن غير المغذية، وتحليل الدم.",
            "يُستحب تعجيل الفطر وتأخير السحور والإكثار من الدعاء عند الإفطار."
        ),
        evidenceAr = "قال النبي ﷺ: «تسحّروا فإن في السحور بركة» (متفق عليه)."
    ),
    FiqhGuideChapter(
        id = "zakat",
        titleAr = "أحكام الزكاة والصدقة",
        subtitleAr = "النصاب • الحول • مصارف الزكاة الثمانية",
        pointsAr = listOf(
            "نصاب المال النقدي يعادل قيمة 85 جراماً من الذهب الخالص (عيار 24)، وتجب فيه 2.5% إذا مرّ عليه عام هجري كامل.",
            "تُخصم الديون الحالّة قبل احتساب الزكاة، ولا زكاة في المسكن والسيارة الشخصية وأدوات العمل.",
            "زكاة الفطر واجبة على كل مسلم صغيراً وكبيراً قبل صلاة العيد، ومقدارها صاع من غالب قوت البلد."
        ),
        evidenceAr = "قال تعالى: ﴿إِنَّمَا الصَّدَقَاتُ لِلْفُقَرَاءِ وَالْمَسَاكِينِ...﴾ [التوبة: 60]."
    )
)

private val SEERAH_TIMELINE = listOf(
    SeerahMilestone(
        "عام الفيل (571 م)",
        "المولد الشريف والنشأة المباركة",
        "وُلد النبي محمد ﷺ في مكة يتيماً في بني هاشم، ونشأ صادقاً أميناً عفيفاً لم يسجد لصنم قط، ولُقّب بين قومه بالصادق الأمين.",
        "الدرس المستفاد: حسن الخلق والأمانة هما الأساس الأعظم لبناء الثقة والدعوة إلى الله."
    ),
    SeerahMilestone(
        "السنة 1 للبعثة (610 م)",
        "نزول الوحي في غار حراء",
        "نزل جبريل عليه السلام بقوله تعالى: ﴿اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ﴾، فكانت خديجة رضي الله عنها أول من آمن وواساه وثبّت فؤاده.",
        "الدرس المستفاد: قيمة العلم والقراءة، وأهمية الدعم الأسري الصالح في أوقات الشدة."
    ),
    SeerahMilestone(
        "السنة 1 للهجرة (622 م)",
        "الهجرة إلى المدينة وبناء المجتمع",
        "هاجر النبي ﷺ مع أبي بكر الصديق، وكان أول عمل له في المدينة بناء المسجد النبوي، ثم المؤاخاة بين المهاجرين والأنصار، وكتابة وثيقة المدينة.",
        "الدرس المستفاد: التخطيط المحكم مع التوكل على الله، وتوحيد الصف على المحبة والإخاء."
    ),
    SeerahMilestone(
        "2 هـ — 5 هـ",
        "بدر وأحد والخندق (سنوات الثبات)",
        "انتصر المسلمون في بدر رغم قلة العدد، وتعلّموا في أحد خطورة مخالفة الأمر، وأبدعوا في الخندق بمشورة سلمان الفارسي.",
        "الدرس المستفاد: النصر من عند الله بالثبات والشورى والطاعة والعمل بالأسباب."
    ),
    SeerahMilestone(
        "8 هـ",
        "فتح مكة الأعظم والعفو النبوي",
        "دخل النبي ﷺ مكة فاتحاً متواضعاً خافضاً رأسه شكراً لله، وقال لأهل مكة: «اذهبوا فأنتم الطلقاء»، فدخل الناس في دين الله أفواجاً.",
        "الدرس المستفاد: العفو عند المقدرة يفتح القلوب قبل البلاد."
    ),
    SeerahMilestone(
        "10 هـ — 11 هـ",
        "حجة الوداع وخطبة الوداع الخالدة",
        "أرسى النبي ﷺ في عرفة ميثاق حقوق الإنسان والمساواة والوصية بالنساء والتمسك بالقرآن والسنة: «اليوم أكملت لكم دينكم».",
        "الدرس المستفاد: كمال شريعة الإسلام وصلاحيتها لكل زمان ومكان."
    )
)

@Composable
fun IslamicKnowledgeQuizScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "islamic_quiz_prefs") }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Quiz, 1 = Fiqh, 2 = Seerah
    var totalPoints by remember { mutableIntStateOf(prefs.getInt("total_points", 0)) }
    var currentIndex by remember { mutableIntStateOf(prefs.getInt("last_question_idx", 0) % QUIZ_BANK.size) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var sessionScore by remember { mutableIntStateOf(0) }
    var expandedFiqhId by remember { mutableStateOf<String?>(FIQH_CHAPTERS.first().id) }

    val rankLabel = when {
        totalPoints >= 300 -> "🏆 عالم جليل"
        totalPoints >= 150 -> "🌟 حافظ متقن"
        totalPoints >= 60 -> "📘 طالب علم مجتهد"
        else -> "🌱 بداية طريق العلم"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "المسابقة الإيمانية والفقه والسيرة" else "Islamic Quiz, Fiqh & Seerah",
            subtitle = "$rankLabel • $totalPoints نقطة",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.EmojiEvents,
            onBack = onBack,
            backTestTag = "islamic_quiz_back_button"
        )

        // 3-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Triple(0, "المسابقة", Icons.Default.Quiz),
                Triple(1, "الفقه الميسّر", Icons.Default.AutoStories),
                Triple(2, "السيرة النبوية", Icons.Default.HistoryEdu)
            )
            tabs.forEach { (idx, label, icon) ->
                val active = selectedTab == idx
                Surface(
                    onClick = { selectedTab = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (active) GoldAccent else Color.Transparent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("knowledge_tab_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (active) GoldAccentLight else GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                val question = QUIZ_BANK[currentIndex % QUIZ_BANK.size]
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(EmeraldPrimaryDark, EmeraldPrimary)))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "السؤال ${(currentIndex % QUIZ_BANK.size) + 1} من ${QUIZ_BANK.size}",
                                            color = GoldAccentLight,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = question.categoryAr,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "⭐ $totalPoints نقطة",
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = question.questionAr,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 26.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                question.optionsAr.forEachIndexed { optIdx, optionText ->
                                    val isAnswered = selectedOption != null
                                    val isChosen = selectedOption == optIdx
                                    val isCorrect = optIdx == question.correctIndex

                                    val bgColor = when {
                                        !isAnswered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        isCorrect -> Color(0xFF10B981).copy(alpha = 0.22f)
                                        isChosen && !isCorrect -> Color(0xFFEF4444).copy(alpha = 0.22f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    }
                                    val borderCol = when {
                                        !isAnswered -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        isCorrect -> Color(0xFF10B981)
                                        isChosen && !isCorrect -> Color(0xFFEF4444)
                                        else -> Color.Transparent
                                    }

                                    Surface(
                                        onClick = {
                                            if (selectedOption == null) {
                                                selectedOption = optIdx
                                                if (optIdx == question.correctIndex) {
                                                    totalPoints += 15
                                                    sessionScore++
                                                    prefs.edit().putInt("total_points", totalPoints).apply()
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgColor,
                                        border = BorderStroke(1.2.dp, borderCol),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                            .testTag("quiz_option_$optIdx")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = optionText,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isAnswered && isCorrect) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = selectedOption != null) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isDark) Color(0xFF112820) else Color(0xFFECFDF5),
                                            border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "💡 الفائدة العلمية:\n${question.explanationAr}",
                                                fontSize = 12.5.sp,
                                                lineHeight = 20.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                val next = (currentIndex + 1) % QUIZ_BANK.size
                                                currentIndex = next
                                                selectedOption = null
                                                prefs.edit().putInt("last_question_idx", next).apply()
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("quiz_next_question_btn")
                                        ) {
                                            Text(
                                                text = "السؤال التالي ←",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(FIQH_CHAPTERS, key = { it.id }) { chapter ->
                        val expanded = expandedFiqhId == chapter.id
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                if (expanded) 1.2.dp else 0.8.dp,
                                if (expanded) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedFiqhId = if (expanded) null else chapter.id }
                        ) {
                            Column(modifier = Modifier.padding(15.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = chapter.titleAr,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = if (isDark) GoldAccentLight else EmeraldPrimary
                                        )
                                        Text(
                                            text = chapter.subtitleAr,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = GoldAccent
                                    )
                                }

                                AnimatedVisibility(visible = expanded) {
                                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        chapter.pointsAr.forEach { point ->
                                            Text(
                                                text = "• $point",
                                                fontSize = 13.sp,
                                                lineHeight = 21.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = GoldAccent.copy(alpha = 0.12f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "📖 ${chapter.evidenceAr}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDark) GoldAccentLight else EmeraldPrimaryDark,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SEERAH_TIMELINE) { milestone ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(15.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = milestone.yearLabelAr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = milestone.titleAr,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = milestone.summaryAr,
                                    fontSize = 13.sp,
                                    lineHeight = 21.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "✨ ${milestone.lessonAr}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GoldAccentLight else EmeraldPrimaryDark,
                                        modifier = Modifier.padding(10.dp)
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
