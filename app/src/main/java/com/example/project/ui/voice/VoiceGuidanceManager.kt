package com.example.project.ui.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.project.data.model.BinType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceGuidanceManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en") // "en" or "hi"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.language = Locale.ENGLISH
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
        } else {
            Log.w("VoiceGuidance", "TextToSpeech initialization failed with status: $status")
        }
    }

    fun speakWasteGuidance(itemName: String, binType: BinType, lang: String = _currentLanguage.value) {
        if (!isInitialized) return

        _currentLanguage.value = lang
        val textToSpeak = if (lang == "hi") {
            getHindiGuidance(itemName, binType)
        } else {
            getEnglishGuidance(itemName, binType)
        }

        val targetLocale = if (lang == "hi") Locale.forLanguageTag("hi-IN") else Locale.ENGLISH
        val result = tts?.setLanguage(targetLocale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fallback to English if Hindi voice data is missing on device
            tts?.language = Locale.ENGLISH
        }

        tts?.stop()
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "SortItSpeech_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    private fun getEnglishGuidance(itemName: String, binType: BinType): String {
        return when (binType) {
            BinType.WET_ORGANIC -> "$itemName is wet organic waste. Please dispose of it in the Green compost bin."
            BinType.DRY_RECYCLABLE -> "$itemName is recyclable dry waste. Rinse and place it in the Blue bin."
            BinType.E_WASTE -> "$itemName is electronic waste. Drop it at the campus yellow e-waste kiosk."
            BinType.HAZARDOUS -> "Caution. $itemName is hazardous waste. Please place it safely in the Red hazardous bin."
            BinType.SANITARY -> "$itemName is sanitary waste. Please wrap it securely in paper with a red dot before disposing."
            BinType.NON_RECYCLABLE -> "$itemName is non-recyclable waste. Please dispose of it in the Black landfill bin."
        }
    }

    private fun getHindiGuidance(itemName: String, binType: BinType): String {
        return when (binType) {
            BinType.WET_ORGANIC -> "$itemName गीला जैविक कचरा है। कृपया इसे हरे खाद वाले डब्बे में डालें।"
            BinType.DRY_RECYCLABLE -> "$itemName सूखा रिसाइकिल कचरा है। कृपया इसे नीले डब्बे में डालें।"
            BinType.E_WASTE -> "$itemName ई-कचरा है। कृपया इसे पीले ई-वेस्ट कियोस्क में जमा करें।"
            BinType.HAZARDOUS -> "सावधानी। $itemName खतरनाक कचरा है। कृपया इसे लाल डब्बे में डालें।"
            BinType.SANITARY -> "$itemName सेनेटरी कचरा है। कृपया अखबार में लपेटकर लाल बिंदी लगाकर डब्बे में डालें।"
            BinType.NON_RECYCLABLE -> "$itemName नॉन-रिसाइकिल कचरा है। कृपया इसे काले डब्बे में डालें।"
        }
    }
}
