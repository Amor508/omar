package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast

enum class AppShareType {
    COMPREHENSIVE,
    QUICK_STATUS,
    IMAGE_CARD,
    ENGLISH
}

object AppShareHelper {

    const val DEFAULT_DOWNLOAD_URL = "https://apkpure.com/omar-%D8%B9%D9%85%D8%B1/com.aistudio.omar.prayerapp"

    fun buildCardShareCaption(
        mainText: String,
        source: String = "",
        isArabic: Boolean = true,
        downloadUrl: String = DEFAULT_DOWNLOAD_URL
    ): String {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        val cleanMain = mainText.trim()
        val cleanSource = source.trim()
        return buildString {
            if (cleanMain.isNotEmpty()) append(cleanMain)
            if (cleanSource.isNotEmpty()) {
                if (isNotEmpty()) append("\n")
                append(cleanSource)
            }
            if (isArabic) {
                append("\n\n🕌 صُمّمت عبر تطبيق «مؤذن عمر» — صدقة جارية بدون إعلانات")
                append("\n📲 حمّل التطبيق الآن:\n$cleanUrl")
            } else {
                append("\n\n🕌 Created with Muezzin Omar — 100% Ad-Free Islamic Companion")
                append("\n📲 Download the app:\n$cleanUrl")
            }
        }
    }

    fun appendDownloadLinkToCaption(
        caption: String,
        isArabic: Boolean = true,
        downloadUrl: String = DEFAULT_DOWNLOAD_URL
    ): String {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        if (caption.contains(cleanUrl)) return caption
        return if (isArabic) {
            "$caption\n\n📲 حمّل تطبيق «مؤذن عمر» مجاناً وبدون إعلانات:\n$cleanUrl"
        } else {
            "$caption\n\n📲 Download Muezzin Omar (Ad-Free):\n$cleanUrl"
        }
    }

    fun getComprehensiveMessage(downloadUrl: String = DEFAULT_DOWNLOAD_URL): String {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        return """
بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ 🌿

قال رسول الله ﷺ:
«مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ» [صحيح مسلم] 🌟

🕌 أُهدي إليك تطبيق «مؤذن عمر» — رفيقك الإيماني اليومي المتكامل:
✨ تطبيق صدقة جارية خالصة لوجه الله الكريم، خالٍ تماماً وبشكل دائم من أي إعلانات!

💎 أبرز ما يقدمه التطبيق لك:
• 📖 المصحف الشريف كاملاً بالرسم العثماني مع التفسير الميسر والتلاوات الصوتية العذبة.
• 🕋 مواقيت الصلاة الفائقة الدقة مع أذان المسجد الأقصى والمسجد النبوي ومصر وتواشيح الفجر.
• 🔔 تنبيهات ثلث الليل الأخير، الاستغفار بالأسحار، والإقامة التلقائية.
• 📿 حصن المسلم كاملاً، أذكار الصباح والمساء التلقائية، وعداد المسبحة الذكية.
• 🧭 بوصلة القبلة التفاعلية الدقيقة ومحدد المساجد القريبة.
• 🎨 استوديو بطاقات القرآن والسنة المصورة (أكثر من 220 بطاقة دعوية للمشاركة).

📲 حمل التطبيق الآن وشارك الأجر مع أهلك وأحبابك:
🔗 رابط التحميل المباشر:
$cleanUrl

🤲 نسأل الله أن يتقبله صدقة جارية وأن يجعله في ميزان حسناتنا وحسناتكم ووالدينا جميعاً.
""".trimIndent()
    }

    fun getQuickStatusMessage(downloadUrl: String = DEFAULT_DOWNLOAD_URL): String {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        return """
🕌 أنصحك بتحميل تطبيق «مؤذن عمر» رفيقك الإيماني اليومي 🌿
✨ صدقة جارية مجانية 100% وخالية تماماً وبشكل دائم من الإعلانات!
📖 مصحف كامل بالرسم العثماني • 🕋 مواقيت وأذان الحرمين • 📿 أذكار ومسبحة • 🧭 قبلة دقيقة.

قال ﷺ: «الدال على الخير كفاعله» 🌟
📲 رابط التحميل المباشر:
$cleanUrl
""".trimIndent()
    }

    fun getEnglishMessage(downloadUrl: String = DEFAULT_DOWNLOAD_URL): String {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        return """
In the Name of Allah, the Most Gracious, the Most Merciful 🌿

The Messenger of Allah (ﷺ) said:
"Whoever guides someone to goodness will have a reward like one who did it." [Sahih Muslim] 🌟

🕌 Introducing 'Muezzin Omar' (مؤذن عمر) — Your Complete Daily Islamic Companion:
✨ 100% Free Sadaqah Jariyah • Completely Ad-Free Forever!

💎 Highlights:
• 📖 Full Holy Quran with Uthmani script, Tafseer & audio recitations.
• 🕋 Highly accurate prayer times with Al-Aqsa & Madinah Adhan & Fajr Tawashih.
• 🔔 Last third of the night reminders, Tahajjud & automated Iqama alerts.
• 📿 Fortress of the Muslim (Hisn Al-Muslim), Morning/Evening Athkar & Digital Tasbih.
• 🧭 Accurate Qibla compass & nearby mosque finder.
• 🎨 Over 220+ beautifully designed Quranic & Hadith visual share cards.

📲 Download & share the blessings with family and friends:
🔗 Direct Link:
$cleanUrl
""".trimIndent()
    }

    fun shareText(context: Context, text: String, chooserTitle: String = "مشاركة تطبيق مؤذن عمر 📲") {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitle)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "تعذر فتح نافذة المشاركة", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, text: String, toastMessage: String = "تم نسخ رسالة المشاركة بنجاح 📋") {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("Muezzin Omar Share", text)
            clipboard?.setPrimaryClip(clip)
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "تعذر النسخ إلى الحافظة", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareAsImageCard(context: Context, downloadUrl: String = DEFAULT_DOWNLOAD_URL) {
        val cleanUrl = downloadUrl.ifBlank { DEFAULT_DOWNLOAD_URL }
        val title = "تطبيق مؤذن عمر للمواقيت والقرآن 🕌"
        val arabicText = "قال رسول الله ﷺ:\n«مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ» [صحيح مسلم]\n\nرفيقك الإيماني اليومي المتكامل: مصحف كامل برسم عثماني • مواقيت وأذان الحرمين • أذكار ومسبحة • قبلة دقيقة • صدقة جارية خالية تماماً من الإعلانات."
        val source = "حمل التطبيق الآن: $cleanUrl"
        DuaImageShareHelper.shareDuaAsImage(
            context = context,
            title = title,
            arabicText = arabicText,
            sourceOrVirtue = source,
            theme = CardTheme.EMERALD_ROYAL,
            font = CardFont.AMIRI_QURAN,
            showBismillah = true,
            showFrame = true
        )
    }
}
