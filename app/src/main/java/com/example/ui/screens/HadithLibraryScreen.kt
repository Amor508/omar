package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.DuaCardShareDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

data class HadithEncyclopediaItem(
    val id: Int,
    val category: String, // "nawawi", "riyadh", "akhlaq"
    val titleAr: String,
    val narratorAr: String,
    val matnAr: String,
    val sourceAr: String,
    val explanationAr: String,
    val benefitsAr: List<String>
)

private val hadithLibraryItems = listOf(
    HadithEncyclopediaItem(
        id = 1,
        category = "nawawi",
        titleAr = "الحديث الأول: الأعمال بالنيات",
        narratorAr = "عن أمير المؤمنين أبي حفص عمر بن الخطاب رضي الله عنه",
        matnAr = "سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوِ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ».",
        sourceAr = "متفق عليه (رواه البخاري ومسلم)",
        explanationAr = "هذا الحديث أصل عظيم من أصول الإسلام ومدار قبول الأعمال؛ إذ يبيّن أن صلاح العمل وفساده وقبوله ومضاعفة أجره يدور مع نية القلب وإخلاصه لله تعالى.",
        benefitsAr = listOf(
            "اشتراط الإخلاص لله تعالى في جميع العبادات والطاعات.",
            "العادات المباحة (كالنوم والأكل والعمل) تنقلب إلى عبادات يؤجر عليها المسلم بالنية الصالحة.",
            "خطورة الرياء وإرادة الدنيا بعمل الآخرة."
        )
    ),
    HadithEncyclopediaItem(
        id = 2,
        category = "nawawi",
        titleAr = "الحديث الثاني: مراتب الدين (الإسلام والإيمان والإحسان)",
        narratorAr = "عن عمر بن الخطاب رضي الله عنه",
        matnAr = "قَالَ فِي حَدِيثِ جِبْرِيلَ عَلَيْهِ السَّلَامُ: «الإِسْلامُ أَنْ تَشْهَدَ أَنْ لا إِلَهَ إِلا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَتُقِيمَ الصَّلاةَ، وَتُؤْتِيَ الزَّكَاةَ، وَتَصُومَ رَمَضَانَ، وَتَحُجَّ الْبَيْتَ إِنِ اسْتَطَعْتَ إِلَيْهِ سَبِيلاً... وَالإِيمَانُ أَنْ تُؤْمِنَ بِاللَّهِ وَمَلائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ وَالْيَوْمِ الآخِرِ وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ... وَالإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ».",
        sourceAr = "رواه مسلم",
        explanationAr = "سمّاه العلماء (أمّ السنة) لاشتماله على أركان الإسلام الظاهرة، وأركان الإيمان الباطنة، ومرتبة الإحسان ومراقبة الله عز وجل في السر والعلن.",
        benefitsAr = listOf(
            "الدين ثلاث مراتب متكاملة: الإسلام، ثم الإيمان، وأعلاها الإحسان.",
            "مراقبة الله تعالى واستشعار اطلاعه يورث الخشوع وترك المعاصي.",
            "العلم بوقت قيام الساعة مما استأثر الله بعلمه."
        )
    ),
    HadithEncyclopediaItem(
        id = 3,
        category = "nawawi",
        titleAr = "الحديث الثالث: حفظ الله للعبد والتوكل عليه",
        narratorAr = "عن عبد الله بن عباس رضي الله عنهما",
        matnAr = "قَالَ: كُنْتُ خَلْفَ رَسُولِ اللَّهِ ﷺ يَوْمًا فَقَالَ: «يَا غُلَامُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ، وَاعْلَمْ أَنَّ الأُمَّةَ لَوِ اجْتَمَعَتْ عَلَى أَنْ يَنْفَعُوكَ بِشَيْءٍ لَمْ يَنْفَعُوكَ إِلَّا بِشَيْءٍ قَدْ كَتَبَهُ اللَّهُ لَكَ، وَلَوِ اجْتَمَعُوا عَلَى أَنْ يَضُرُّوكَ بِشَيْءٍ لَمْ يَضُرُّوكَ إِلَّا بِشَيْءٍ قَدْ كَتَبَهُ اللَّهُ عَلَيْكَ، رُفِعَتِ الأَقْلَامُ وَجَفَّتِ الصُّحُفُ».",
        sourceAr = "رواه الترمذي وقال: حديث حسن صحيح",
        explanationAr = "وصية نبوية عظيمة تزرع في قلب المؤمن اليقين التام بالله، والاعتماد عليه وحده، وحفظ أوامره واجتناب نواهيه ليكون الله حافظاً له في دينه ودنياه.",
        benefitsAr = listOf(
            "من حفظ حدود الله وأوامره حفظه الله في نفسه وأهله وخاتمته.",
            "تعلّق القلب بالله وحده في الدعاء والاستعانة يورث العزة والطمأنينة.",
            "الرضا بقضاء الله وقدره يزيل القلق والخوف من الخلق."
        )
    ),
    HadithEncyclopediaItem(
        id = 4,
        category = "nawawi",
        titleAr = "الحديث الرابع: من حسن إسلام المرء والمحبة لأخيه",
        narratorAr = "عن أبي هريرة وأنس بن مالك رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «مِنْ حُسْنِ إِسْلامِ الْمَرْءِ تَرْكُهُ مَا لا يَعْنِيهِ» • وَقَالَ ﷺ: «لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ».",
        sourceAr = "رواه البخاري ومسلم والترمذي",
        explanationAr = "يجمع هذان الحديثان أدب النفس بحفظ اللسان والوقت عما لا فائدة فيه، وأدب القلب بسلامة الصدر ومحبة الخير لجميع المسلمين.",
        benefitsAr = listOf(
            "حفظ الوقت واللسان عن الفضول والجدال العقيم عنوان كمال الإيمان.",
            "تطهير القلب من الحسد والغل تجاه إخوانك المسلمين."
        )
    ),
    HadithEncyclopediaItem(
        id = 5,
        category = "nawawi",
        titleAr = "الحديث الخامس: اتق الله حيثما كنت",
        narratorAr = "عن أبي ذر وأبي عبد الرحمن معاذ بن جبل رضي الله عنهما",
        matnAr = "عَنْ رَسُولِ اللَّهِ ﷺ قَالَ: «اتَّقِ اللَّهِ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ».",
        sourceAr = "رواه الترمذي وقال: حديث حسن صحيح",
        explanationAr = "جمع النبي ﷺ في هذا الحديث حقوق الله وحقوق العباد: فتقوى الله في الخلوة والجلوة، والمبادرة بالتوبة والأعمال الصالحة عقب كل تقصير، ومعاملة الخلق بأحسن الأخلاق.",
        benefitsAr = listOf(
            "التقوى في الخلوة هي المحك الحقيقي لصدق الإيمان.",
            "الحسنات يذهبن السيئات؛ فكلما أذنبت فبادر بوضوء أو ركعتين أو صدقة أو استغفار.",
            "حسن الخلق أثقل شيء في ميزان المؤمن يوم القيامة."
        )
    ),
    HadithEncyclopediaItem(
        id = 6,
        category = "riyadh",
        titleAr = "حديث: أحب الأعمال إلى الله وأحب الكلام إليه",
        narratorAr = "عن عائشة وسمرة بن جندب رضي الله عنهم",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ» • وَقَالَ ﷺ: «أَحَبُّ الْكَلَامِ إِلَى اللَّهِ أَرْبَعٌ: سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "يرشدنا النبي ﷺ إلى منهج المداومة والاستمرار على الطاعة ولو كانت يسيرة، كورد يومي ثابت من القرآن والذكر وركعات الضحى والوتر.",
        benefitsAr = listOf(
            "قليل دائم خير من كثير منقطع.",
            "الباقيات الصالحات غراس الجنة ومكفرات الذنوب."
        )
    ),
    HadithEncyclopediaItem(
        id = 7,
        category = "riyadh",
        titleAr = "حديث قدسي: تقرب العبد إلى الله بالفرائض والنوافل",
        narratorAr = "عن أبي هريرة رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «إِنَّ اللَّهَ قَالَ: مَنْ عَادَى لِي وَلِيًّا فَقَدْ آذَنْتُهُ بِالْحَرْبِ، وَمَا تَقَرَّبَ إِلَيَّ عَبْدِي بِشَيْءٍ أَحَبَّ إِلَيَّ مِمَّا افْتَرَضْتُ عَلَيْهِ، وَمَا يَزَالُ عَبْدِي يَتَقَرَّبُ إِلَيَّ بِالنَّوَافِلِ حَتَّى أُحِبَّهُ، فَإِذَا أَحْبَبْتُهُ كُنْتُ سَمْعَهُ الَّذِي يَسْمَعُ بِهِ، وَبَصَرَهُ الَّذِي يُبْصِرُ بِهِ، وَيَدَهُ الَّتِي يَبْطِشُ بِهَا، وَرِجْلَهُ الَّتِي يَمْشِي بِهَا، وَإِنْ سَأَلَنِي لَأُعْطِيَنَّهُ، وَلَئِنِ اسْتَعَاذَنِي لَأُعِيذَنَّهُ».",
        sourceAr = "رواه البخاري",
        explanationAr = "أعظم طريق لنيل محبة الله وولايته هو أداء الفرائض في أوقاتها أولاً، ثم الاستكثار من النوافل (السنن الرواتب، قيام الليل، صيام التطوع، والذكر) حتى يصير العبد مسدداً ومجاب الدعاء.",
        benefitsAr = listOf(
            "الفرائض هي رأس المال، والنوافل هي الربح والدرجات العلى.",
            "من نال محبة الله حفظه الله في جوارحه وأجاب دعاءه وأعاذه مما يخاف."
        )
    ),
    HadithEncyclopediaItem(
        id = 8,
        category = "riyadh",
        titleAr = "حديث: فضل قراءة القرآن وتدارسه",
        narratorAr = "عن أبي أمامة الباهلي وأبي هريرة رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ» • وَقَالَ ﷺ: «وَمَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ، إِلَّا نَزَلَتْ عَلَيْهِمِ السَّكِينَةُ، وَغَشِيَتْهُمُ الرَّحْمَةُ، وَحَفَّتْهُمُ الْمَلَائِكَةُ، وَذَكَرَهُمُ اللَّهُ فِيمَنْ عِنْدَهُ».",
        sourceAr = "رواه مسلم",
        explanationAr = "أصحاب القرآن الذين يلازمون تلاوته والعمل به هم أهل الله وخاصته، وتتنزل عليهم السكينة والرحمة كلما أقبلوا على كتاب ربهم.",
        benefitsAr = listOf(
            "القرآن شفيع مشفّع لصاحبه يوم القيامة.",
            "أعظم أسباب طمأنينة القلب وانشراح الصدر ملازمة الورد القرآني."
        )
    ),
    HadithEncyclopediaItem(
        id = 9,
        category = "akhlaq",
        titleAr = "حديث: الكلمة الطيبة والصدقة وتفريج الكرب",
        narratorAr = "عن أبي هريرة وعدي بن حاتم رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ، وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالآخِرَةِ، وَمَنْ سَتَرَ مُسْلِمًا سَتَرَهُ اللَّهُ فِي الدُّنْيَا وَالآخِرَةِ، وَاللَّهُ فِي عَوْنِ الْعَبْدِ مَا كَانَ الْعَبْدُ فِي عَوْنِ أَخِيهِ».",
        sourceAr = "رواه مسلم",
        explanationAr = "الجزاء من جنس العمل؛ فبقدر سعيك في قضاء حوائج الناس وتيسير أمورهم وستر عيوبهم، يتولى الله عونك وتيسير أمرك وسترك في الدنيا والآخرة.",
        benefitsAr = listOf(
            "أحب الناس إلى الله أنفعهم للناس.",
            "الستر على المسلمين وجبر خواطرهم سبب لستر الله ومعونته."
        )
    ),
    HadithEncyclopediaItem(
        id = 10,
        category = "akhlaq",
        titleAr = "حديث: الرفق والحلم وكظم الغيظ",
        narratorAr = "عن عائشة وأبي هريرة رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «إِنَّ الرِّفْقَ لَا يَكُونُ فِي شَيْءٍ إِلَّا زَانَهُ، وَلَا يُنْزَعُ مِنْ شَيْءٍ إِلَّا شَانَهُ» • وَقَالَ ﷺ: «لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "الرفق واللين في القول والعمل يفتح القلوب المغلقة ويبارك الله لصاحبه ما لا يعطي على العنف، والقوة الحقيقية هي ضبط النفس عند الغضب.",
        benefitsAr = listOf(
            "التحلي بالرفق مع الأهل والأبناء والناس جميعاً.",
            "الاستعاذة بالله من الشيطان والسكوت أو الوضوء عند الغضب."
        )
    ),
    HadithEncyclopediaItem(
        id = 11,
        category = "nawawi",
        titleAr = "حديث: الطهور شطر الإيمان وفضل الأذكار",
        narratorAr = "عن أبي مالك الأشعري رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلآنِ - أَوْ تَمْلأُ - مَا بَيْنَ السَّمَاوَاتِ وَالأَرْضِ، وَالصَّلاةُ نُورٌ، وَالصَّدَقَةُ بُرْهَانٌ، وَالصَّبْرُ ضِيَاءٌ، وَالْقُرْآنُ حُجَّةٌ لَكَ أَوْ عَلَيْكَ، كُلُّ النَّاسِ يَغْدُو فَبَائِعٌ نَفْسَهُ فَمُعْتِقُهَا أَوْ مُوبِقُهَا».",
        sourceAr = "رواه مسلم",
        explanationAr = "حديث جامع لأصول الطهارة الحسية والمعنوية، وثواب التسبيح والتحميد، وأن الصلاة تنير بصيرة المؤمن في دنياه وقبره ويوم القيامة.",
        benefitsAr = listOf(
            "عظم فضل الوضوء والتطهر وإسباغه على المكاره.",
            "ثقل ذكر الله وحمده في ميزان الحسنات يوم القيامة.",
            "الصلاة نور في القلب والوجه وبرهان على صدق الإيمان."
        )
    ),
    HadithEncyclopediaItem(
        id = 12,
        category = "nawawi",
        titleAr = "حديث: الحلال بيّن والحرام بيّن وصلاح القلب",
        narratorAr = "عن النعمان بن بشير رضي الله عنهما",
        matnAr = "سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّ الْحَلالَ بَيِّنٌ وَإِنَّ الْحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا أُمُورٌ مُشْتَبِهَاتٌ لا يَعْلَمُهُنَّ كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ اسْتَبْرَأَ لِدِينِهِ وَعِرْضِهِ، وَمَنْ وَقَعَ فِي الشُّبُهَاتِ وَقَعَ فِي الْحَرَامِ... أَلا وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ، أَلا وَهِيَ الْقَلْبُ».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "أصل في الورع واجتناب الشبهات لحماية الدين، وبيان أن صلاح أعمال العبد الظاهرة مرتهن بسلامة قلبه وإخلاصه وخشيته لله.",
        benefitsAr = listOf(
            "ترك المشتبهات صيانة للدين والعرض وورع مستحب.",
            "الاهتمام بإصلاح القلب بمحبة الله والذكر وترك الرياء والحسد.",
            "الابتعاد عن مواطن الريب والشبهات."
        )
    ),
    HadithEncyclopediaItem(
        id = 13,
        category = "nawawi",
        titleAr = "حديث: دع ما يريبك إلى ما لا يريبك",
        narratorAr = "عن أبي محمد الحسن بن علي بن أبي طالب رضي الله عنهما",
        matnAr = "حَفِظْتُ مِنْ رَسُولِ اللَّهِ ﷺ: «دَعْ مَا يَرِيبُكَ إِلَى مَا لا يَرِيبُكَ، فَإِنَّ الصِّدْقَ طُمَأْنِينَةٌ، وَإِنَّ الْكَذِبَ رِيبَةٌ».",
        sourceAr = "رواه الترمذي والنسائي وقال الترمذي: حديث حسن صحيح",
        explanationAr = "قاعدة شرعية ونفسية جليلة في بناء راحة الضمير؛ فما حاك في الصدر وترددت فيه النفس فاتركه إلى ما تطمئن إليه وتستريح له.",
        benefitsAr = listOf(
            "الخروج من الشك إلى اليقين في المعاملات والعبادات.",
            "الصدق يورث طمأنينة النفس وراحة البال.",
            "نقاء القلب بالبعد عن كل ما يثير القلق والشبهة."
        )
    ),
    HadithEncyclopediaItem(
        id = 14,
        category = "akhlaq",
        titleAr = "حديث: النهي عن الغضب والوصية الجامعة",
        narratorAr = "عن أبي هريرة رضي الله عنه",
        matnAr = "أَنَّ رَجُلاً قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي، قَالَ: «لا تَغْضَبْ»، فَرَدَّدَ مِرَاراً، قَالَ: «لا تَغْضَبْ».",
        sourceAr = "رواه البخاري",
        explanationAr = "تكرار النبي ﷺ لهذه الوصية يدل على أن الغضب جماع الشر ومفتاح كل قطيعة وندم، وضبط النفس والتحلي بالحلم هو قمة الشجاعة.",
        benefitsAr = listOf(
            "اجتناب أسباب الغضب والحرص على كتمانه والهدوء.",
            "التعوذ بالله من الشيطان الرجيم والوضوء أو تغيير الهيئة عند الغضب.",
            "حفظ العلاقات الأسرية والاجتماعية بالصبر وسعة الصدر."
        )
    ),
    HadithEncyclopediaItem(
        id = 15,
        category = "akhlaq",
        titleAr = "حديث: تعريف المسلم والمؤمن وحفظ اللسان",
        narratorAr = "عن عبد الله بن عمرو بن العاص رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ، وَالْمُهَاجِرُ مَنْ هَجَرَ مَا نَهَى اللَّهُ عَنْهُ».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "الإسلام الحقيقي ينعكس في سلامة الناس من أذاك قولاً وفعلاً، والهجرة المستمرة هي هجرة الذنوب والمعاصي والإقبال على طاعة الله.",
        benefitsAr = listOf(
            "كف الأذى عن الناس بالغيبة والنميمة والسب والتعدي.",
            "أعظم الهجرة هي هجر المعاصي والشهوات المحرمة.",
            "المسلم مصدر أمان وسلام لكل من حوله."
        )
    ),
    HadithEncyclopediaItem(
        id = 16,
        category = "riyadh",
        titleAr = "حديث: فضل طلب العلم والمشي إلى المساجد",
        narratorAr = "عن أبي هريرة رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ، وَمَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ، إِلَّا نَزَلَتْ عَلَيْهِمُ السَّكِينَةُ، وَغَشِيَتْهُمُ الرَّحْمَةُ، وَحَفَّتْهُمُ الْمَلَائِكَةُ، وَذَكَرَهُمُ اللَّهُ فِيمَنْ عِنْدَهُ».",
        sourceAr = "رواه مسلم",
        explanationAr = "بشارة عظيمة لطلاب العلم الشرعي وحلقات القرآن؛ تحفهم ملائكة الرحمن وتتنزل عليهم السكينة ويذكرهم رب العزة في الملأ الأعلى.",
        benefitsAr = listOf(
            "العلم الشرعي النافع أيسر وأقصر الطرق الموصلة إلى رضوان الله والجنة.",
            "فضل مجالس الذكر وتلاوة القرآن وتدارسه في بيوت الله.",
            "نزول السكينة وطمأنينة القلب بحضور مجالس العلم."
        )
    ),
    HadithEncyclopediaItem(
        id = 17,
        category = "akhlaq",
        titleAr = "حديث: مثل المؤمنين في تراحمهم كالجسد الواحد",
        narratorAr = "عن النعمان بن بشير رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَثَلُ الْمُؤْمِنِينَ فِي تَوَادِّهِمْ، وَتَرَاحُمِهِمْ، وَتَعَاطُفِهِمْ مَثَلُ الْجَسَدِ إِذَا اشْتَكَى مِنْهُ عُضْوٌ تَدَاعَى لَهُ سَائِرُ الْجَسَدِ بِالسَّهَرِ وَالْحُمَّى».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "تشبيه نبوي بديع لترابط أمة الإسلام ووحدتها، بحيث يشعر المسلم بآلام إخوانه ويسارع لمعاونتهم ونصرتهم كأن الألم في بدنه هو.",
        benefitsAr = listOf(
            "تعزيز روح الأخوة الإسلامية والتعاون على البر والتقوى.",
            "الشعور بآلام المستضعفين والمحتاجين ومواساتهم بالدعاء والصدقة.",
            "البعد عن الأنانية والفرقة والعصبية."
        )
    ),
    HadithEncyclopediaItem(
        id = 18,
        category = "riyadh",
        titleAr = "حديث: كلمتان خفيفتان على اللسان حبيبتان إلى الرحمن",
        narratorAr = "عن أبي هريرة رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ».",
        sourceAr = "متفق عليه (خاتمة صحيح البخاري)",
        explanationAr = "ختم به الإمام البخاري صحيحه؛ ذكر يسير يجمع بين التنزيه والحمد وعظمة الخالق، ينال به العبد محبة الرحمن وثقل الميزان يوم القيامة.",
        benefitsAr = listOf(
            "عمارة الأوقات والأنفاس بهذا الذكر الحبيب إلى الرحمن.",
            "سعة فضل الله ورحمته بجعل الأجر العظيم على العمل اليسير.",
            "الحرص على مداومة التسبيح في كل حال."
        )
    ),
    HadithEncyclopediaItem(
        id = 19,
        category = "riyadh",
        titleAr = "حديث: أثر طيب المطعم والحلال في إجابة الدعاء",
        narratorAr = "عن أبي هريرة رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «أَيُّهَا النَّاسُ إِنَّ اللَّهَ طَيِّبٌ لَا يَقْبَلُ إِلَّا طَيِّبًا... ثُمَّ ذَكَرَ الرَّجُلَ يُطِيلُ السَّفَرَ أَشْعَثَ أَغْبَرَ، يَمُدُّ يَدَيْهِ إِلَى السَّمَاءِ: يَا رَبِّ، يَا رَبِّ، وَمَطْعَمُهُ حَرَامٌ، وَمَشْرَبُهُ حَرَامٌ، وَمَلْبَسُهُ حَرَامٌ، وَغُذِيَ بِالْحَرَامِ، فَأَنَّى يُسْتَجَابُ لِذَلِكَ؟».",
        sourceAr = "رواه مسلم",
        explanationAr = "التأكيد الحاسم على أكل الحلال واجتناب المكاسب المحرمة والشبهات؛ فإن المال الحرام يحجب الدعاء ويمنع بركة الطاعات.",
        benefitsAr = listOf(
            "أكل الحلال شرط أساسي لقبول العمل واستجابة الدعاء.",
            "رفع اليدين والسفر والتذلل من أسباب الإجابة لكن الحرام يبطلها.",
            "تحري الحلال في الوظيفة والتجارة وسائر المكاسب."
        )
    ),
    HadithEncyclopediaItem(
        id = 20,
        category = "riyadh",
        titleAr = "حديث: الدال على الخير كفاعله",
        narratorAr = "عن أبي مسعود عقبة بن عمرو الأنصاري رضي الله عنه",
        matnAr = "جَاءَ رَجُلٌ إِلَى النَّبِيِّ ﷺ فَقَالَ: إِنِّي أُبْدِعَ بِي فَاحْمِلْنِي، فَقَالَ: «مَا عِنْدِي»، فَقَالَ رَجُلٌ: يَا رَسُولَ اللَّهِ أَنَا أَدُلُّهُ عَلَى مَنْ يَحْمِلُهُ، فَقَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ».",
        sourceAr = "رواه مسلم",
        explanationAr = "تشجيع عظيم على نشر الخير والدعوة إلى الله وإعانة المحتاجين؛ فكل من سن سنة حسنة أو دل مسلماً على طاعة كتب له مثل أجرها دون أن ينقص من أجورهم شيء.",
        benefitsAr = listOf(
            "مضاعفة الحسنات بمجرد النصح والتوجيه ونشر العلم والقرآن.",
            "المساهمة في نشر التطبيقات النافعة والدروس والمقاطع الخيرة.",
            "فتح أبواب الخير للناس وإرشادهم."
        )
    ),
    HadithEncyclopediaItem(
        id = 21,
        category = "akhlaq",
        titleAr = "حديث: صلة الرحم وبركة الرزق والعمر",
        narratorAr = "عن أنس بن مالك رضي الله عنه",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ، وَيُنْسَأَ لَهُ فِي أَثَرِهِ، فَلْيَصِلْ رَحِمَهُ».",
        sourceAr = "متفق عليه (البخاري ومسلم)",
        explanationAr = "صلة الأرحام والإحسان إلى القرابة سبب مباشر لسعة الأرزاق الحلال، والبركة في العمر وصحة البدن، والذكر الطيب بعد الممات.",
        benefitsAr = listOf(
            "صلة الأرحام ولو بالسلام والاتصال وتفقد الأحوال.",
            "البركة العاجلة في الرزق والعافية وصلاح الذرية.",
            "التحذير الشديد من قطيعة الرحم."
        )
    ),
    HadithEncyclopediaItem(
        id = 22,
        category = "akhlaq",
        titleAr = "حديث: وجوه الصدقة وصنائع المعروف والتبسم",
        narratorAr = "عن أبي ذر وجابر رضي الله عنهما",
        matnAr = "قَالَ رَسُولُ اللَّهِ ﷺ: «تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ، وَأَمْرُكَ بِالْمَعْرُوفِ وَنَهْيُكَ عَنِ الْمُنْكَرِ صَدَقَةٌ، وَإِرْشَادُكَ الرَّجُلَ فِي أَرْضِ الضَّلَالِ لَكَ صَدَقَةٌ، وَإِمَاطَتُكَ الْحَجَرَ وَالشَّوْكَةَ وَالْعَظْمَ عَنِ الطَّرِيقِ لَكَ صَدَقَةٌ».",
        sourceAr = "رواه الترمذي وقال: حديث حسن غريب",
        explanationAr = "بيان رحابة مفهوم الصدقة في الإسلام؛ فليست مقتصرة على المال، بل كل معروف تقدمه بكلمة طيبة أو ابتسامة صادقة أو عون لمحتاج فهو صدقة مقبولة.",
        benefitsAr = listOf(
            "الابتسامة وبشاشة الوجه مفتاح قلوب الخلق وصدقة ميسورة.",
            "إماطة الأذى عن الطرق والأماكن العامة من شعب الإيمان.",
            "إرشاد التائه ومساعدة العاجز عبادة عظيمة."
        )
    )
)

@Composable
fun HadithLibraryScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "hadith_library_prefs") }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var shareTargetHadith by remember { mutableStateOf<HadithEncyclopediaItem?>(null) }

    androidx.activity.compose.BackHandler(enabled = true) {
        when {
            searchQuery.isNotBlank() -> searchQuery = ""
            selectedCategory != "all" -> selectedCategory = "all"
            else -> onBack()
        }
    }

    val favoriteIds = remember {
        val saved = prefs.getStringSet("fav_hadiths", emptySet()) ?: emptySet()
        mutableStateListOf<Int>().apply { addAll(saved.mapNotNull { it.toIntOrNull() }) }
    }

    fun toggleFavorite(id: Int) {
        if (favoriteIds.contains(id)) {
            favoriteIds.remove(id)
        } else {
            favoriteIds.add(id)
        }
        prefs.edit().putStringSet("fav_hadiths", favoriteIds.map { it.toString() }.toSet()).apply()
    }

    val filteredHadiths = remember(searchQuery, selectedCategory, favoriteIds.size) {
        val q = searchQuery.trim()
        hadithLibraryItems.filter { item ->
            val matchesCat = when (selectedCategory) {
                "all" -> true
                "fav" -> favoriteIds.contains(item.id)
                else -> item.category == selectedCategory
            }
            val matchesSearch = q.isEmpty() ||
                item.titleAr.contains(q) ||
                item.matnAr.contains(q) ||
                item.explanationAr.contains(q) ||
                item.narratorAr.contains(q)
            matchesCat && matchesSearch
        }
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
                            text = if (isArabic) "موسوعة الأربعين النووية ورياض الصالحين 📜" else "40 Nawawi & Riyadh As-Salihin 📜",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = CairoFontFamily
                        )
                        Text(
                            text = if (isArabic) "الأحاديث النبوية الصحيحة مع الشرح الميسر والفوائد" else "Authentic Hadiths with Explanation & Benefits",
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
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث في متن الحديث أو الشرح أو الراوي..." else "Search Hadiths & explanations...",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentLight)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedContainerColor = Color.White.copy(alpha = 0.06f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.06f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val cats = listOf(
                        "all" to "✨ الكل",
                        "nawawi" to "📜 الأربعون النووية",
                        "riyadh" to "🌿 رياض الصالحين",
                        "akhlaq" to "🤝 الآداب والأخلاق",
                        "fav" to "⭐ المفضلة (${favoriteIds.size})"
                    )
                    cats.forEach { (id, label) ->
                        val active = selectedCategory == id
                        Surface(
                            color = if (active) GoldAccent else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { selectedCategory = id }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color(0xFF071F16) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredHadiths, key = { it.id }) { item ->
                var expandedExplanation by remember { mutableStateOf(true) }
                val isFav = favoriteIds.contains(item.id)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Top Row: Title & Favorite
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.titleAr,
                                color = EmeraldPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = { toggleFavorite(item.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) Color(0xFFEF4444) else Color.Gray
                                )
                            }
                        }

                        Text(
                            text = item.narratorAr,
                            color = GoldAccent,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Hadith Text Box
                        Surface(
                            color = Color(0xFF0E2945).copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = item.matnAr,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 19.sp,
                                    lineHeight = 32.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "📚 ${item.sourceAr}",
                                    color = EmeraldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Left,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Expandable Explanation & Benefits Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedExplanation = !expandedExplanation },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💡 الشرح الميسر وفقه الحديث والفوائد المستنبطة",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Icon(
                                imageVector = if (expandedExplanation) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = expandedExplanation) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(
                                    text = item.explanationAr,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.5.sp,
                                    lineHeight = 22.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                item.benefitsAr.forEach { benefit ->
                                    Text(
                                        text = "• $benefit",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        // Action Buttons: Share as Image Card or Copy Text
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { shareTargetHadith = item },
                                border = BorderStroke(1.dp, GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "مشاركة كبطاقة مصورة 🖼️",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val fullCopy = "${item.titleAr}\n${item.narratorAr}:\n${item.matnAr}\n[${item.sourceAr}]\n\nالشرح: ${item.explanationAr}"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hadith", fullCopy))
                                    Toast.makeText(context, "تم نسخ الحديث مع شرحه إلى الحافظة 📋", Toast.LENGTH_SHORT).show()
                                },
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "نسخ مع الشرح 📋",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    shareTargetHadith?.let { hadith ->
        DuaCardShareDialog(
            title = hadith.titleAr,
            arabicText = hadith.matnAr,
            sourceOrVirtue = "${hadith.narratorAr} • ${hadith.sourceAr}",
            isArabic = isArabic,
            onDismiss = { shareTargetHadith = null }
        )
    }
}
