package com.example.data

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.widget.OmarWidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TasbihRepository {

    private const val PREFS_NAME = "omar_tasbih_prefs"
    private const val KEY_COUNT = "tasbih_count"
    private const val KEY_TARGET = "tasbih_target"
    private const val KEY_PHRASE_INDEX = "tasbih_phrase_index"

    val PHRASES_AR = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "اللَّهُ أَكْبَرُ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ"
    )

    val PHRASES_EN = listOf(
        "SubhanAllah",
        "Alhamdulillah",
        "Allahu Akbar",
        "La ilaha illallah",
        "Astaghfirullah wa Atubu Ilayh",
        "Allahumma Salli Ala Muhammad"
    )

    private val _countFlow = MutableStateFlow(0)
    val countFlow: StateFlow<Int> = _countFlow.asStateFlow()

    private val _targetFlow = MutableStateFlow(33)
    val targetFlow: StateFlow<Int> = _targetFlow.asStateFlow()

    private val _phraseIndexFlow = MutableStateFlow(0)
    val phraseIndexFlow: StateFlow<Int> = _phraseIndexFlow.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_COUNT, 0)
        val target = prefs.getInt(KEY_TARGET, 33)
        val index = prefs.getInt(KEY_PHRASE_INDEX, 0)

        _countFlow.value = count
        _targetFlow.value = if (target > 0) target else 33
        _phraseIndexFlow.value = if (index in PHRASES_AR.indices) index else 0
        isInitialized = true
    }

    fun getCount(context: Context): Int {
        init(context)
        return _countFlow.value
    }

    fun getTarget(context: Context): Int {
        init(context)
        return _targetFlow.value
    }

    fun getPhraseIndex(context: Context): Int {
        init(context)
        return _phraseIndexFlow.value
    }

    fun getCurrentPhraseAr(context: Context): String {
        val idx = getPhraseIndex(context)
        return PHRASES_AR.getOrElse(idx) { PHRASES_AR[0] }
    }

    fun getCurrentPhraseEn(context: Context): String {
        val idx = getPhraseIndex(context)
        return PHRASES_EN.getOrElse(idx) { PHRASES_EN[0] }
    }

    fun increment(context: Context, vibrate: Boolean = true): Int {
        init(context)
        val currentCount = _countFlow.value
        val target = _targetFlow.value
        val newCount = currentCount + 1

        if (newCount >= target) {
            _countFlow.value = 0
            val nextIndex = (_phraseIndexFlow.value + 1) % PHRASES_AR.size
            _phraseIndexFlow.value = nextIndex
            saveToPrefs(context, 0, target, nextIndex)
            triggerVibration(context, isComplete = true)
        } else {
            _countFlow.value = newCount
            saveToPrefs(context, newCount, target, _phraseIndexFlow.value)
            if (vibrate) {
                triggerVibration(context, isComplete = false)
            }
        }

        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return _countFlow.value
    }

    fun reset(context: Context): Int {
        init(context)
        _countFlow.value = 0
        saveToPrefs(context, 0, _targetFlow.value, _phraseIndexFlow.value)
        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0
    }

    fun cyclePhrase(context: Context): Int {
        init(context)
        _countFlow.value = 0
        val nextIndex = (_phraseIndexFlow.value + 1) % PHRASES_AR.size
        _phraseIndexFlow.value = nextIndex
        saveToPrefs(context, 0, _targetFlow.value, nextIndex)
        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return nextIndex
    }

    fun setCount(context: Context, count: Int) {
        init(context)
        _countFlow.value = count
        saveToPrefs(context, count, _targetFlow.value, _phraseIndexFlow.value)
        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setTarget(context: Context, target: Int) {
        init(context)
        val validTarget = if (target > 0) target else 33
        _targetFlow.value = validTarget
        saveToPrefs(context, _countFlow.value, validTarget, _phraseIndexFlow.value)
        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setPhraseIndex(context: Context, index: Int) {
        init(context)
        val validIndex = if (index in PHRASES_AR.indices) index else 0
        _phraseIndexFlow.value = validIndex
        saveToPrefs(context, _countFlow.value, _targetFlow.value, validIndex)
        try {
            OmarWidgetUpdater.updateTasbihWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveToPrefs(context: Context, count: Int, target: Int, index: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_COUNT, count)
            .putInt(KEY_TARGET, target)
            .putInt(KEY_PHRASE_INDEX, index)
            .apply()
    }

    private fun triggerVibration(context: Context, isComplete: Boolean) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (isComplete) {
                    val pattern = longArrayOf(0, 70, 70, 120)
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    vibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            } else {
                @Suppress("DEPRECATION")
                if (isComplete) {
                    vibrator.vibrate(longArrayOf(0, 70, 70, 120), -1)
                } else {
                    vibrator.vibrate(30)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
