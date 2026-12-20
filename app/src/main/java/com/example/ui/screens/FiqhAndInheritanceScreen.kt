package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.DeceasedGender
import com.example.calculator.InheritanceCalculatorEngine
import com.example.calculator.InheritanceInput
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.text.NumberFormat
import java.util.Locale

private data class PracticalFiqhTopic(
    val id: String,
    val categoryId: String,
    val categoryLabelAr: String,
    val titleAr: String,
    val summaryAr: String,
    val goldenRuleAr: String,
    val stepsAr: List<String>,
    val duaOrEvidenceAr: String
)

private val PRACTICAL_FIQH_TOPICS = listOf(
    PracticalFiqhTopic(
        id = "sujood_sahw",
        categoryId = "prayer",
        categoryLabelAr = "الصلاة",
        titleAr = "أحكام سجود السهو (القاعدة المختصرة)",
        summaryAr = "متى تسجد قبل السلام ومتى بعد السلام عند الزيادة أو النقص أو الشك.",
        goldenRuleAr = "القاعدة الذهبية: النقص والشك المبني على اليقين ← سجدتان قبل السلام؛ والزيادة المحضة والشك مع الترجيح ← سجدتان بعد السلام.",
        stepsAr = listOf(
            "١. ترك واجب (مثل التشهد الأول أو تسبيح الركوع): إذا قمت للركعة الثالثة واستتممت قائماً فلا ترجع، وأكمل صلاتك ثم اسجد سجدتين قبل السلام.",
            "٢. الزيادة (مثل زيادة ركعة أو سجدة سهواً): إذا تذكرت أثناء الزيادة فاجلس فوراً، وإذا لم تذكر إلا بعد الفراغ فاسجد سجدتين بعد السلام ثم سلّم.",
            "٣. الشك في عدد الركعات (هل صليت ٣ أم ٤؟): إن ترجّح عندك أحد الاحتمالين فاعمل به واسجد بعد السلام؛ وإن لم يترجّح شيء فابنِ على الأقل (٣) وأتمّ صلاتك واسجد قبل السلام.",
            "٤. ترك ركن (مثل الفاتحة أو الركوع أو سجدة): لا يُجبر بسجود السهو وحده، بل يجب الإتيان بالركن (أو بركعة كاملة إن دخلت في الركعة التالية) ثم تسجد للسهو."
        ),
        duaOrEvidenceAr = "يُقال في سجدتي السهو مثل سجود الصلاة تماماً: «سبحان ربي الأعلى» ويدعو بينهما: «رب اغفر لي»."
    ),
    PracticalFiqhTopic(
        id = "wudu_tayammum",
        categoryId = "purification",
        categoryLabelAr = "الطهارة",
        titleAr = "الوضوء والتيمم والمسح على الخفين",
        summaryAr = "فرائض الوضوء ونواقضه، شروط المسح على الجوربين، وصفة التيمم عند العذر.",
        goldenRuleAr = "فرائض الوضوء ٦: غسل الوجه (مع المضمضة والاستنشاق)، غسل اليدين إلى المرفقين، مسح الرأس والأذنين، غسل الرجلين إلى الكعبين، الترتيب، والموالاة.",
        stepsAr = listOf(
            "١. نواقض الوضوء: الخارج من السبيلين، النوم المستغرق، زوال العقل، مسّ الفرج باليد مباشرة بلا حائل، وأكل لحم الإبل.",
            "٢. المسح على الخفين/الجوربين: يُشترط لبسهما على طهارة كاملة، ومدته يوم وليلة (٢٤ ساعة) للمقيم، وثلاثة أيام بلياليها (٧٢ ساعة) للمسافر، وتبدأ المدة من أول مسح بعد الحدث.",
            "٣. صفة التيمم عند فقد الماء أو الضرر من استعماله: النية + التسمية، ثم ضربة واحدة بكفيك على صعيد طاهر (تراب أو رمل أو حجر)، ثم تمسح بهما وجهك ثم ظاهر كفيك."
        ),
        duaOrEvidenceAr = "دعاء بعد الوضوء: «أشهد أن لا إله إلا الله وحده لا شريك له وأشهد أن محمداً عبده ورسوله، اللهم اجعلني من التوابين واجعلني من المتطهرين»."
    ),
    PracticalFiqhTopic(
        id = "janazah",
        categoryId = "special_prayers",
        categoryLabelAr = "صلوات خاصة",
        titleAr = "صفة صلاة الجنازة خطوة بخطوة",
        summaryAr = "أربع تكبيرات وأنت قائم بلا ركوع ولا سجود، وما يُقرأ بعد كل تكبيرة.",
        goldenRuleAr = "صلاة الجنازة فرض كفاية، وتُؤدّى بأربع تكبيرات قياماً فقط دون ركوع أو سجود.",
        stepsAr = listOf(
            "١. التكبيرة الأولى: تقرأ سورة الفاتحة سراً.",
            "٢. التكبيرة الثانية: تصلّي على النبي ﷺ بالصلاة الإبراهيمية (كما في التشهد الأخير).",
            "٣. التكبيرة الثالثة: تدعو للميت بإخلاص، وأجمع الأدعية المأثورة: «اللهم اغفر له وارحمه وعافه واعفُ عنه وأكرم نزله ووسّع مدخله واغسله بالماء والثلج والبرد ونقّه من الخطايا كما ينقّى الثوب الأبيض من الدنس».",
            "٤. التكبيرة الرابعة: تدعو لنفسك وللمسلمين وتقف قليلاً ثم تُسلّم تسليمة واحدة عن اليمين (أو تسليمتين)."
        ),
        duaOrEvidenceAr = "ملاحظة: يقف الإمام عند رأس الرجل، وعند وسط المرأة."
    ),
    PracticalFiqhTopic(
        id = "istikhara",
        categoryId = "special_prayers",
        categoryLabelAr = "صلوات خاصة",
        titleAr = "صلاة الاستخارة ودعاؤها النبوي كاملاً",
        summaryAr = "ركعتان من غير الفريضة في أي وقت غير أوقات النهي ثم الدعاء المأثور.",
        goldenRuleAr = "تُصلّي ركعتين وتُسلّم، ثم ترفع يديك وتقرأ دعاء الاستخارة وتسمّي حاجتك وتتوكل على الله وتمضي فيما تيسّر.",
        stepsAr = listOf(
            "١. توضأ وصلِّ ركعتين نافلة بنية الاستخارة (يُستحب قراءة الكافرون في الأولى والإخلاص في الثانية، أو ما تيسر من القرآن).",
            "٢. بعد السلام تحمد الله وتصلي على النبي ﷺ ثم تقرأ دعاء الاستخارة المأثور وتذكر حاجتك عند موضعها.",
            "٣. لا يُشترط رؤية منام بعد الاستخارة؛ بل علامتها تيسير الأمر وانشراح الصدر أو صرفه عنك."
        ),
        duaOrEvidenceAr = "«اللهم إني أستخيرك بعلمك، وأستقدرك بقدرتك، وأسألك من فضلك العظيم، فإنك تقدر ولا أقدر، وتعلم ولا أعلم، وأنت علّام الغيوب. اللهم إن كنت تعلم أن هذا الأمر (ويسمّي حاجته) خيرٌ لي في ديني ومعاشي وعاقبة أمري فاقدره لي ويسّره لي ثم بارك لي فيه، وإن كنت تعلم أن هذا الأمر شرٌ لي في ديني ومعاشي وعاقبة أمري فاصرفه عني واصرفني عنه واقدر لي الخير حيث كان ثم رضّني به»."
    ),
    PracticalFiqhTopic(
        id = "eid_eclipse",
        categoryId = "special_prayers",
        titleAr = "صلاة العيدين وصلاة الكسوف والخسوف",
        categoryLabelAr = "صلوات خاصة",
        summaryAr = "عدد التكبيرات الزوائد في العيدين، والكيفية النبوية الدقيقة لصلاة الكسوف.",
        goldenRuleAr = "العيد ركعتان بلا أذان ولا إقامة؛ والكسوف ركعتان في كل ركعة قيامان وركوعان وسجودان.",
        stepsAr = listOf(
            "١. صلاة العيد: ركعتان؛ في الأولى ٧ تكبيرات بعد تكبيرة الإحرام قبل القراءة، وفي الثانية ٥ تكبيرات بعد تكبيرة القيام، والخطبة تكون بعد الصلاة.",
            "٢. صلاة الكسوف والخسوف: تكبّر وتقرأ الفاتحة وسورة طويلة ثم تركع طويلاً، ثم ترفع وتقول «سمع الله لمن حمده» ولا تسجد، بل تقرأ الفاتحة وسورة أقصر ثم تركع ركوعاً ثانياً، ثم ترفع وتسجد سجدتين طويلتين، ثم تفعل في الركعة الثانية مثل الأولى تماماً."
        ),
        duaOrEvidenceAr = "يُستحب أثناء الكسوف والخسوف الإكثار من الدعاء والتكبير والاستغفار والصدقة حتى ينجلي."
    ),
    PracticalFiqhTopic(
        id = "forbidden_times",
        categoryId = "prayer",
        categoryLabelAr = "الصلاة",
        titleAr = "أوقات النهي عن النافلة والجمع للمطر والمرض",
        summaryAr = "الأوقات التي يُنهى فيها عن التطوع المطلق، ومتى تجوز صلاة ذوات الأسباب.",
        goldenRuleAr = "أوقات النهي ٥ (تُختصر في ٣ أوقات رئيسية): بعد الفجر حتى ارتفاع الشمس قيد رمح (≈ ١٥ دقيقة بعد الشروق)، عند استواء الشمس قبل الظهر بـ ١٠ دقائق، وبعد العصر حتى الغروب.",
        stepsAr = listOf(
            "١. يُستثنى من النهي: قضاء الفوائت، تحية المسجد، ركعتا الطواف، وصلاة الجنازة عند جمهور من أهل العلم.",
            "٢. الجمع للمطر الشديد أو المرض الشاق: يجوز الجمع بين الظهر والعصر، وبين المغرب والعشاء تقديماً أو تأخيراً عند المشقة الحقيقية بلا قصر للمقيم."
        ),
        duaOrEvidenceAr = "صلاة الضحى تبدأ بعد الشروق بـ ١٥ دقيقة تقريباً وتنتهي قبل الظهر بـ ١٠ دقائق."
    )
)

@Composable
fun FiqhAndInheritanceScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val accentColor = if (isDark) GoldAccent else EmeraldPrimary
    val subtleBg = if (isDark) Color(0xFF10241E) else Color(0xFFF3F8F6)
    val borderColor = if (isDark) GoldAccent.copy(alpha = 0.28f) else Color(0xFFD2E2DC)

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Practical Fiqh, 1: Inheritance Calculator
    var selectedCategory by remember { mutableStateOf("all") }
    var expandedTopicId by remember { mutableStateOf<String?>("sujood_sahw") }

    // Inheritance Calculator State
    var estateText by remember { mutableStateOf("100000") }
    var deceasedGender by remember { mutableStateOf(DeceasedGender.MALE) }
    var hasSpouse by remember { mutableStateOf(true) }
    var wivesCount by remember { mutableIntStateOf(1) }
    var hasFather by remember { mutableStateOf(false) }
    var hasMother by remember { mutableStateOf(true) }
    var sonsCount by remember { mutableIntStateOf(1) }
    var daughtersCount by remember { mutableIntStateOf(1) }
    var fullBrothersCount by remember { mutableIntStateOf(0) }
    var fullSistersCount by remember { mutableIntStateOf(0) }

    val parsedEstate = estateText.replace(",", "").trim().toDoubleOrNull() ?: 0.0
    val inheritanceResult = remember(
        parsedEstate, deceasedGender, hasSpouse, wivesCount,
        hasFather, hasMother, sonsCount, daughtersCount, fullBrothersCount, fullSistersCount
    ) {
        InheritanceCalculatorEngine.calculate(
            InheritanceInput(
                estateAmount = parsedEstate,
                deceasedGender = deceasedGender,
                hasSpouse = hasSpouse,
                wivesCount = wivesCount,
                hasFather = hasFather,
                hasMother = hasMother,
                sonsCount = sonsCount,
                daughtersCount = daughtersCount,
                fullBrothersCount = fullBrothersCount,
                fullSistersCount = fullSistersCount
            )
        )
    }

    val numberFmt = remember {
        NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
    }

    val filteredTopics = remember(selectedCategory) {
        if (selectedCategory == "all") PRACTICAL_FIQH_TOPICS
        else PRACTICAL_FIQH_TOPICS.filter { it.categoryId == selectedCategory }
    }

    Scaffold(
        topBar = {
            UnifiedScreenHeader(
                title = if (isArabic) "فقه العبادات وحاسبة المواريث" else "Practical Fiqh & Inheritance",
                subtitle = if (isArabic) "مرجع عملي يومي • تقسيم التركة الشرعي" else "Daily Worship Fiqh & Fara'id Calculator",
                isArabic = isArabic,
                isDark = isDark,
                leadingIcon = if (selectedTab == 0) Icons.Default.MenuBook else Icons.Default.Balance,
                onBack = onBack,
                backTestTag = "fiqh_inheritance_back_btn"
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Segmented Switcher: Practical Fiqh | Inheritance Calculator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(subtleBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FiqhTabButton(
                    title = if (isArabic) "دليل فقه العبادات" else "Worship Fiqh",
                    icon = Icons.Default.MenuBook,
                    selected = selectedTab == 0,
                    accentColor = accentColor,
                    isDark = isDark,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fiqh_tab_guide")
                )
                FiqhTabButton(
                    title = if (isArabic) "حاسبة المواريث" else "Inheritance",
                    icon = Icons.Default.Balance,
                    selected = selectedTab == 1,
                    accentColor = accentColor,
                    isDark = isDark,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fiqh_tab_inheritance")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "fiqh_category_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "all" to "الكل",
                                "prayer" to "أحكام الصلاة",
                                "purification" to "الطهارة والوضوء",
                                "special_prayers" to "الجنازة والاستخارة والعيد"
                            ).forEach { (catId, label) ->
                                val isSel = selectedCategory == catId
                                Surface(
                                    onClick = { selectedCategory = catId },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) accentColor else subtleBg,
                                    border = BorderStroke(1.dp, if (isSel) accentColor else borderColor),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) {
                                                    if (isDark) Color(0xFF0A1914) else Color.White
                                                } else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(filteredTopics, key = { it.id }) { topic ->
                        val expanded = expandedTopicId == topic.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fiqh_topic_${topic.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                width = if (expanded) 1.2.dp else 0.8.dp,
                                color = if (expanded) accentColor else borderColor
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedTopicId = if (expanded) null else topic.id
                                        }
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accentColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = topic.categoryLabelAr,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = accentColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = topic.titleAr,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 15.sp
                                            )
                                        )
                                        Text(
                                            text = topic.summaryAr,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = accentColor
                                    )
                                }

                                AnimatedVisibility(visible = expanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HorizontalDivider(color = borderColor.copy(alpha = 0.7f))

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = accentColor.copy(alpha = if (isDark) 0.16f else 0.09f),
                                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = topic.goldenRuleAr,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    lineHeight = 20.sp
                                                ),
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }

                                        topic.stepsAr.forEach { step ->
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 13.5.sp,
                                                    lineHeight = 22.sp
                                                )
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = subtleBg,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = topic.duaOrEvidenceAr,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = AmiriFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                                        fontSize = 15.sp,
                                                        lineHeight = 24.sp
                                                    )
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    val fullShare = "${topic.titleAr}\n\n${topic.goldenRuleAr}\n\n${topic.stepsAr.joinToString("\n")}\n\n${topic.duaOrEvidenceAr}\n\n• تطبيق مؤذن عمر"
                                                    IconButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(fullShare))
                                                            Toast.makeText(context, "تم نسخ الفائدة الفقهية", Toast.LENGTH_SHORT).show()
                                                        },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = accentColor, modifier = Modifier.size(18.dp))
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, fullShare)
                                                            }
                                                            context.startActivity(Intent.createChooser(shareIntent, "مشاركة الفائدة الفقهية"))
                                                        },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = accentColor, modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else {
                // TAB 2: ISLAMIC INHERITANCE CALCULATOR (حاسبة المواريث الشرعية)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "inheritance_inputs") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.9.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = estateText,
                                    onValueChange = { raw ->
                                        estateText = raw.filter { it.isDigit() || it == '.' }.take(14)
                                    },
                                    label = { Text(if (isArabic) "صافي قيمة التركة (بعد سداد الديون والوصية)" else "Net Estate Value") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentColor,
                                        focusedLabelColor = accentColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("inheritance_estate_input")
                                )

                                // Deceased gender
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DeceasedGender.entries.forEach { g ->
                                        val isSel = deceasedGender == g
                                        Surface(
                                            onClick = { deceasedGender = g },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSel) accentColor else subtleBg,
                                            border = BorderStroke(1.dp, if (isSel) accentColor else borderColor),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = if (isArabic) g.labelAr else g.labelEn,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSel) {
                                                            if (isDark) Color(0xFF0A1914) else Color.White
                                                        } else MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                // Spouse, Father, Mother toggles
                                HeirToggleRow(
                                    label = if (deceasedGender == DeceasedGender.MALE) "وجود زوجة" else "وجود زوج",
                                    checked = hasSpouse,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    onCheckedChange = { hasSpouse = it }
                                )
                                if (deceasedGender == DeceasedGender.MALE && hasSpouse) {
                                    HeirCounterRow(
                                        label = "عدد الزوجات (١ - ٤)",
                                        count = wivesCount,
                                        min = 1,
                                        max = 4,
                                        accentColor = accentColor,
                                        bgColor = subtleBg,
                                        onCountChange = { wivesCount = it }
                                    )
                                }
                                HeirToggleRow(
                                    label = "وجود الأب على قيد الحياة",
                                    checked = hasFather,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    onCheckedChange = { hasFather = it }
                                )
                                HeirToggleRow(
                                    label = "وجود الأم على قيد الحياة",
                                    checked = hasMother,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    onCheckedChange = { hasMother = it }
                                )

                                HorizontalDivider(color = borderColor.copy(alpha = 0.6f))

                                HeirCounterRow("عدد الأبناء الذكور", sonsCount, 0, 20, accentColor, subtleBg) { sonsCount = it }
                                HeirCounterRow("عدد البنات", daughtersCount, 0, 20, accentColor, subtleBg) { daughtersCount = it }
                                HeirCounterRow("عدد الإخوة الأشقاء", fullBrothersCount, 0, 20, accentColor, subtleBg) { fullBrothersCount = it }
                                HeirCounterRow("عدد الأخوات الشقيقات", fullSistersCount, 0, 20, accentColor, subtleBg) { fullSistersCount = it }
                            }
                        }
                    }

                    // Results Card
                    item(key = "inheritance_results") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inheritance_results_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) "توزيع الأنصبة الشرعية" else "Sharia Estate Distribution",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentColor
                                        )
                                    )
                                    IconButton(
                                        onClick = {
                                            val lines = buildString {
                                                appendLine("توزيع التركة الشرعي (إجمالي: ${numberFmt.format(inheritanceResult.estateAmount)})")
                                                inheritanceResult.shares.forEach { s ->
                                                    val pct = String.format(Locale.US, "%.2f%%", s.shareFraction * 100.0)
                                                    appendLine("• ${s.heirTitleAr}: ${numberFmt.format(s.totalAmount)} ($pct) — ${s.shareRuleAr}")
                                                }
                                                append("• حاسبة المواريث — تطبيق مؤذن عمر")
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, lines)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "مشاركة حساب المواريث"))
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "مشاركة النتيجة", tint = accentColor)
                                    }
                                }

                                if (inheritanceResult.isAwlApplied || inheritanceResult.isRaddApplied || inheritanceResult.isUmariyyatayn) {
                                    val badgeText = buildString {
                                        if (inheritanceResult.isUmariyyatayn) append("• المسألة العُمرية (الأم تأخذ ثلث الباقي بعد أحد الزوجين) ")
                                        if (inheritanceResult.isAwlApplied) append("• تم تطبيق قاعدة العَول لتجاوز الفروض أصل المسألة ")
                                        if (inheritanceResult.isRaddApplied) append("• تم تطبيق قاعدة الرّد على أصحاب الفروض من غير الزوجين")
                                    }.trim()
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = accentColor.copy(alpha = 0.14f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = accentColor
                                            ),
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }

                                if (inheritanceResult.shares.isEmpty()) {
                                    Text(
                                        text = "أضف واحداً أو أكثر من الورثة بالأعلى لعرض الأنصبة الشرعية فوراً.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                    )
                                } else {
                                    inheritanceResult.shares.forEach { share ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = subtleBg,
                                            border = BorderStroke(0.7.dp, borderColor),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = share.heirTitleAr,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    )
                                                    Text(
                                                        text = share.shareRuleAr,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontSize = 11.sp
                                                        )
                                                    )
                                                    if (share.count > 1) {
                                                        Text(
                                                            text = "نصيب الفرد الواحد: ${numberFmt.format(share.perPersonAmount)}",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = accentColor,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp
                                                            )
                                                        )
                                                    }
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = numberFmt.format(share.totalAmount),
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontWeight = FontWeight.Black,
                                                            color = accentColor,
                                                            fontSize = 15.sp
                                                        )
                                                    )
                                                    Text(
                                                        text = String.format(Locale.US, "%.2f%%", share.shareFraction * 100.0),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                inheritanceResult.blockedNotesAr.forEach { note ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEF3C7).copy(alpha = if (isDark) 0.14f else 0.85f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "الحجب: $note",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isDark) GoldAccentLight else Color(0xFF92400E),
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }

                                if (inheritanceResult.remainingToTreasury > 0.01) {
                                    Text(
                                        text = "الباقي لعدم وجود عصبة أو أصحاب فروض غير الزوجين: ${numberFmt.format(inheritanceResult.remainingToTreasury)} (يُراجع فيه أهل العلم/بيت المال).",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "تنبيه شرعي: هذه الحاسبة استرشادية لأشهر حالات الورثة (الزوجان، الأبوان، الأبناء، الإخوة الأشقاء) وفق مذهب الجمهور، ويُستحب مراجعة عالم متخصص أو المحكمة الشرعية عند وجود أجداد أو إخوة لأم أو وصية.",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.5.sp,
                                            lineHeight = 16.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FiqhTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) accentColor else Color.Transparent,
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    if (isDark) Color(0xFF0A1914) else Color.White
                } else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) {
                        if (isDark) Color(0xFF0A1914) else Color.White
                    } else MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeirToggleRow(
    label: String,
    checked: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.5.sp
            )
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                checkedTrackColor = accentColor
            )
        )
    }
}

@Composable
private fun HeirCounterRow(
    label: String,
    count: Int,
    min: Int,
    max: Int,
    accentColor: Color,
    bgColor: Color,
    onCountChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.5.sp
            ),
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable(enabled = count > min) { onCountChange((count - 1).coerceAtLeast(min)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .clickable(enabled = count < max) { onCountChange((count + 1).coerceAtMost(max)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
        }
    }
}
