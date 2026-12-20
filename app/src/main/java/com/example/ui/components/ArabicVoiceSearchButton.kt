package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.util.HapticHelper

@Composable
fun ArabicVoiceSearchMicButton(
    isArabic: Boolean,
    promptAr: String = "انطق اسم السورة أو الآية أو الذكر...",
    promptEn: String = "Speak Surah, verse, or Dhikr...",
    testTag: String = "arabic_voice_search_mic_btn",
    onResult: (String) -> Unit
) {
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                onResult(spoken)
            }
        }
    }

    IconButton(
        onClick = {
            HapticHelper.vibrateTick(context)
            try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isArabic) "ar-SA" else "en-US")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-SA")
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        if (isArabic) promptAr else promptEn
                    )
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                speechLauncher.launch(intent)
            } catch (_: Throwable) {
                Toast.makeText(
                    context,
                    if (isArabic) "البحث الصوتي غير متاح على هذا الجهاز" else "Voice recognition not available on this device",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(EmeraldPrimary.copy(alpha = 0.14f))
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = if (isArabic) "بحث صوتي بالعربية" else "Arabic Voice Search",
            tint = GoldAccent,
            modifier = Modifier.size(18.dp)
        )
    }
}
