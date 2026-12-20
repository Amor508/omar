package com.example.data

import android.content.Context
import com.example.model.SoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class CustomAdhanTrack(
    val id: String,
    val soundType: SoundType,
    val muezzinNameAr: String,
    val muezzinNameEn: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val audioUrl: String
)

object CustomAdhanAudioRepository {

    val TRACKS = listOf(
        CustomAdhanTrack(
            id = "athan_bokhari",
            soundType = SoundType.ATHAN_BOKHARI,
            muezzinNameAr = "الشيخ عصام بخاري (فجر)",
            muezzinNameEn = "Sheikh Essam Bokhari (Fajr)",
            titleAr = "أذان الفجر - الشيخ عصام بخاري (الصلاة خير من النوم) 🕌",
            titleEn = "Fajr Azan - Sheikh Essam Bokhari",
            descriptionAr = "أذان الفجر الخاشع بالتثويب (الصلاة خير من النوم) بصوت المؤذن الشيخ عصام بخاري",
            descriptionEn = "Fajr dawn Azan with As-Salatu Khayrun Minan-Nawm by Sheikh Essam Bokhari",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/7487fa449eeb.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_dosari",
            soundType = SoundType.ATHAN_DOSARI,
            muezzinNameAr = "الشيخ د. ياسر الدوسري",
            muezzinNameEn = "Sheikh Yasser Al-Dosari",
            titleAr = "أذان الشيخ د. ياسر الدوسري 🕌",
            titleEn = "Sheikh Yasser Al-Dosari Azan",
            descriptionAr = "أذان شجي ندي بصوت إمام المسجد الحرام الشيخ د. ياسر الدوسري",
            descriptionEn = "Soulful Azan by Sheikh Yasser Al-Dosari (Grand Mosque Imam)",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/f5370aa1a7e2.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_qatami",
            soundType = SoundType.ATHAN_QATAMI,
            muezzinNameAr = "الشيخ ناصر القطامي",
            muezzinNameEn = "Sheikh Nasser Al-Qatami",
            titleAr = "أذان الشيخ ناصر القطامي 🕌",
            titleEn = "Sheikh Nasser Al-Qatami Azan",
            descriptionAr = "أذان خاشع عذب بصوت القارئ الشيخ ناصر القطامي",
            descriptionEn = "Beautiful melodious Azan by Sheikh Nasser Al-Qatami",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/d3aa494b7320.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_turki",
            soundType = SoundType.ATHAN_TURKI,
            muezzinNameAr = "الشيخ بدر التركي والحرم المكي",
            muezzinNameEn = "Sheikh Badr Al-Turki & Makkah Haram",
            titleAr = "أذان الشيخ بدر التركي والحرم المكي 🕌",
            titleEn = "Sheikh Badr Al-Turki & Makkah Haram Azan",
            descriptionAr = "أذان خاشع شجي من رحاب المسجد الحرام بمكة المكرمة",
            descriptionEn = "Reverent soulful Azan from Masjid Al-Haram",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/1aadb2df7d5c.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_makkah_fajr",
            soundType = SoundType.ATHAN_MAKKAH_FAJR,
            muezzinNameAr = "الشيخ علي أحمد ملا (فجر الحرم)",
            muezzinNameEn = "Sheikh Ali Mullah (Makkah Fajr)",
            titleAr = "أذان الفجر من المسجد الحرام (الصلاة خير من النوم) 🕌",
            titleEn = "Makkah Grand Mosque Fajr Azan",
            descriptionAr = "أذان الفجر الخاشع بالتثويب من رحاب الكعبة المشرفة",
            descriptionEn = "Makkah Haram dawn Adhan with As-Salatu Khayrun Minan-Nawm",
            audioUrl = "https://archive.org/download/iqamah_athan/athan_fajr.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_naif_saleh",
            soundType = SoundType.ATHAN_NAIF_SALEH,
            muezzinNameAr = "الشيخ نايف صالح فيده",
            muezzinNameEn = "Sheikh Naif Saleh",
            titleAr = "أذان الحرم المكي (الشيخ نايف صالح فيده) 🕌",
            titleEn = "Makkah Haram Azan (Sheikh Naif Saleh)",
            descriptionAr = "الأذان الحجازي الأصيل من مآذن المسجد الحرام بمكة المكرمة",
            descriptionEn = "Authentic Hijazi Makkah Grand Mosque Adhan by Sheikh Naif Saleh",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/7f701468a8dc.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_hussary",
            soundType = SoundType.ATHAN_HUSSARY,
            muezzinNameAr = "الشيخ محمود خليل الحصري",
            muezzinNameEn = "Sheikh Mahmoud Khalil Al-Hussary",
            titleAr = "أذان الشيخ محمود خليل الحصري 🕌",
            titleEn = "Sheikh Mahmoud Khalil Al-Hussary Azan",
            descriptionAr = "أذان خاشع متقن المخارج بصوت شيخ المقارئ المصرية",
            descriptionEn = "Masterful reverent Adhan by Sheikh Mahmoud Khalil Al-Hussary",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/cdb24a4bd658.mp3"
        ),
        CustomAdhanTrack(
            id = "athan_zahrani",
            soundType = SoundType.ATHAN_ZAHRANI,
            muezzinNameAr = "الشيخ منصور الزهراني",
            muezzinNameEn = "Sheikh Mansour Al-Zahrani",
            titleAr = "أذان الشيخ منصور الزهراني الندي 🕌",
            titleEn = "Sheikh Mansour Al-Zahrani Azan",
            descriptionAr = "أذان شجي عذب يلامس القلوب بصوت الشيخ منصور الزهراني",
            descriptionEn = "Melodious heart-touching Adhan by Sheikh Mansour Al-Zahrani",
            audioUrl = "https://media.assabile.com/assabile/adhan_3435370/cb51ad2c0c7e.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_naqshbandi",
            soundType = SoundType.TAWASHIH_NAQSHBANDI,
            muezzinNameAr = "الشيخ سيد النقشبندي",
            muezzinNameEn = "Sheikh Sayed Al-Naqshbandi",
            titleAr = "ابتهال: مولاي إني ببابك (الشيخ سيد النقشبندي) ✨",
            titleEn = "Ibtihal: Mawlay Inni Bi-Babika",
            descriptionAr = "مولاي إني ببابك قد بسطت يدي - أسطورة الابتهالات المصرية الخالدة",
            descriptionEn = "Iconic spiritual pre-prayer chant by Sheikh Sayed Al-Naqshbandi",
            audioUrl = "https://archive.org/download/54696850/%D9%85%D9%88%D9%84%D8%A7%D9%8a%20%D8%A5%D9%86%D9%91%D9%8a%20%D8%A8%D8%A8%D8%A7%D8%A8%D9%83%20%D9%84%D9%84%D8%B4%D9%8a%D8%AE%20%D8%B3%D9%8a%D8%AF%20%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%8a-26867259.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_tobar",
            soundType = SoundType.TAWASHIH_TOBAR,
            muezzinNameAr = "الشيخ نصر الدين طوبار",
            muezzinNameEn = "Sheikh Nasr El Din Tobar",
            titleAr = "ابتهال: يا بارئ الكون (الشيخ نصر الدين طوبار) ✨",
            titleEn = "Ibtihal: Ya Bari' Al-Kawn",
            descriptionAr = "يا بارئ الكون وحامي الحمى - نفحات الفجر والأسحار الخاشعة",
            descriptionEn = "Pre-dawn spiritual invocation by Sheikh Nasr El-Din Tobar",
            audioUrl = "https://archive.org/download/54696850/%D9%8a%D8%A7%20%D8%A8%D8%A7%D8%B1%D8%A6%20%D8%A7%D9%84%D9%83%D9%88%D9%86%20-%20%D9%86%D8%B5%D8%B1%20%D8%A7%D9%84%D8%AF%D9%8a%D9%86%20%D8%B7%D9%88%D8%A8%D8%A7%D8%B1-211391101.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_fashni",
            soundType = SoundType.TAWASHIH_FASHNI,
            muezzinNameAr = "الشيخ طه الفشني",
            muezzinNameEn = "Sheikh Taha Al-Fashni",
            titleAr = "ابتهال: الصلاة والسلام عليك (الشيخ طه الفشني) ✨",
            titleEn = "Ibtihal: As-Salatu Was-Salamu Alayk",
            descriptionAr = "الصلاة والسلام عليك يا ختام الرسل - من روائع عميد فن الإنشاد المصري",
            descriptionEn = "Classic Egyptian spiritual Tawashih by Sheikh Taha Al-Fashni",
            audioUrl = "https://archive.org/download/moharram1965_gmail_20171011/%D8%A7%D8%A8%D8%AA%D9%87%D8%A7%D9%84%20%D8%A7%D9%84%D8%B5%D9%84%D8%A7%D8%A9%20%D9%88%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%B9%D9%84%D9%8a%D9%83%20%D9%84%D9%84%D8%B4%D9%8a%D8%AE%20%D8%B7%D9%87%20%D8%A7%D9%84%D9%81%D8%B4%D9%86%D9%89.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_imran",
            soundType = SoundType.TAWASHIH_IMRAN,
            muezzinNameAr = "الشيخ محمد عمران",
            muezzinNameEn = "Sheikh Mohamed Imran",
            titleAr = "ابتهال: مناجاة الأسحار (الشيخ محمد عمران) ✨",
            titleEn = "Ibtihal: Pre-Dawn Munajat",
            descriptionAr = "مناجاة خاشعة شجية بديعة المقامات في هدوء الليل وسكون الأسحار",
            descriptionEn = "Deeply moving spiritual Ibtihal by Sheikh Mohamed Imran",
            audioUrl = "https://archive.org/download/moharram1965_gmail_20171011/%D8%A7%D8%A8%D8%AA%D9%87%D8%A7%D9%84%20-%20%D8%A7%D9%84%D8%B4%D9%8a%D8%AE%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B9%D9%85%D8%B1%D8%A7%D9%86.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_naqshbandi_aghibu",
            soundType = SoundType.TAWASHIH_NAQSHBANDI_AGHIBU,
            muezzinNameAr = "الشيخ سيد النقشبندي",
            muezzinNameEn = "Sheikh Sayed Al-Naqshbandi",
            titleAr = "ابتهال: يا رب إن عظمت ذنوبي (الشيخ سيد النقشبندي) ✨",
            titleEn = "Ibtihal: Ya Rabb In Azumat Dhunubi",
            descriptionAr = "يا رب إن عظمت ذنوبي كثرة فلقد علمت بأن عفوك أعظم - مناجاة روحانية",
            descriptionEn = "Spiritual supplication by Sheikh Sayed Al-Naqshbandi",
            audioUrl = "https://archive.org/download/54696850/%D9%8a%D8%A7%D8%B1%D8%A8%20%D8%A7%D9%86%20%D8%B9%D8%B8%D9%85%D8%AA%20%D8%B0%D9%86%D9%88%D8%A8%D9%8a%20%D9%84%D9%84%D8%B4%D9%8a%D8%AE%20%D8%B3%D9%8a%D8%AF%20%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%8a-92053638.mp3"
        ),
        CustomAdhanTrack(
            id = "tawashih_tobar_jalla",
            soundType = SoundType.TAWASHIH_TOBAR_JALLA,
            muezzinNameAr = "الشيخ نصر الدين طوبار",
            muezzinNameEn = "Sheikh Nasr El Din Tobar",
            titleAr = "ابتهال: جل المنادي ينادي (الشيخ نصر الدين طوبار) ✨",
            titleEn = "Ibtihal: Jalla Al-Munadi",
            descriptionAr = "جل المنادي ينادي يا عبادي - نداء خاشع يوقظ الأفئدة قبل الأذان",
            descriptionEn = "Reverent spiritual invocation by Sheikh Nasr El-Din Tobar",
            audioUrl = "https://archive.org/download/54696850/%D9%86%D9%91%D8%B5%D9%91%D8%B1%D9%91%20%D8%A7%D9%91%D9%84%D9%91%D8%AF%D9%91%D9%8a%D9%91%D9%86%D9%91%20%D8%B7%D9%91%D9%88%D9%91%D8%A8%D9%91%D8%A7%D9%91%D8%B1%D9%91_%D8%AC%D9%91%D9%84%D9%91%20%D8%A7%D9%91%D9%84%D9%91%D9%85%D9%91%D9%86%D9%91%D8%A7%D9%91%D8%AF%D9%91%D9%89%D9%91%20%D9%83%D9%91%D8%A7%D9%91%D9%85%D9%91%D9%84%D9%91%D8%A9%D9%91-200287637.mp3"
        )
    )

    fun getAllCustomAdhanTracks(): List<CustomAdhanTrack> = TRACKS

    fun getTrackById(id: String?): CustomAdhanTrack? {
        if (id.isNullOrBlank()) return null
        return TRACKS.find { it.id.equals(id, ignoreCase = true) || it.soundType.name.equals(id, ignoreCase = true) }
    }

    fun getTrackBySoundType(soundType: SoundType): CustomAdhanTrack? {
        return TRACKS.find { it.soundType == soundType }
    }

    fun getLocalOfflineFile(context: Context, track: CustomAdhanTrack): File {
        val dir = File(context.filesDir, "custom_adhan").apply { mkdirs() }
        return File(dir, "${track.id}.mp3")
    }

    fun isTrackDownloaded(context: Context, track: CustomAdhanTrack): Boolean {
        val file = getLocalOfflineFile(context, track)
        return file.exists() && file.length() > 20480L
    }

    fun preloadAllCustomTracks(context: Context) {
        // Tracks are downloaded on-demand when selected or played to avoid heavy network/disk I/O on startup
    }

    fun getAudioDataSourcePath(context: Context, soundType: SoundType): String {
        val track = getTrackBySoundType(soundType) ?: return ""
        val offlineFile = getLocalOfflineFile(context, track)
        return if (offlineFile.exists() && offlineFile.length() > 20480L) {
            offlineFile.absolutePath
        } else {
            // Trigger background pre-caching automatically
            CoroutineScope(Dispatchers.IO).launch {
                downloadTrackForOffline(context, track)
            }
            track.audioUrl
        }
    }

    suspend fun downloadTrackForOffline(
        context: Context,
        track: CustomAdhanTrack,
        onComplete: (Boolean) -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        try {
            val destFile = getLocalOfflineFile(context, track)
            if (destFile.exists() && destFile.length() > 20480L) {
                withContext(Dispatchers.Main) { onComplete(true) }
                return@withContext
            }

            val tempFile = File(destFile.parentFile, "temp_${destFile.name}")
            var currentUrl = track.audioUrl
            var conn: HttpURLConnection? = null
            var redirectCount = 0
            var downloaded = false

            while (redirectCount < 6) {
                val url = URL(currentUrl)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile)")
                }
                conn.connect()

                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == 307 || code == 308) {
                    val location = conn.getHeaderField("Location")
                    if (!location.isNullOrBlank()) {
                        currentUrl = if (location.startsWith("http")) location else URL(url, location).toString()
                        redirectCount++
                        conn.disconnect()
                        continue
                    }
                }

                if (code in 200..299) {
                    conn.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tempFile.length() > 20480L) {
                        tempFile.renameTo(destFile)
                        downloaded = true
                    }
                }
                break
            }
            conn?.disconnect()

            val success = downloaded && destFile.exists() && destFile.length() > 20480L
            withContext(Dispatchers.Main) { onComplete(success) }

        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) { onComplete(false) }
        }
    }
}
