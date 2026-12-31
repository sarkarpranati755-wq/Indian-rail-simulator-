package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.AnnouncementEvent
import com.example.data.AnnouncementLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class AnnouncementEngine(context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var hindiAvailable = false
    private var englishIndiaAvailable = false

    private val _activeAnnouncement = MutableStateFlow<AnnouncementEvent?>(null)
    val activeAnnouncement: StateFlow<AnnouncementEvent?> = _activeAnnouncement.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var currentVolume = 0.95f
    private var muted = false
    private var currentLanguage = AnnouncementLanguage.BILINGUAL

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.let { engine ->
                val enIn = Locale("en", "IN")
                val hiIn = Locale("hi", "IN")
                englishIndiaAvailable = engine.isLanguageAvailable(enIn) >= TextToSpeech.LANG_AVAILABLE
                hindiAvailable = engine.isLanguageAvailable(hiIn) >= TextToSpeech.LANG_AVAILABLE
                engine.setSpeechRate(0.92f)
                engine.setPitch(0.98f)
                engine.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId?.endsWith("_end") == true) {
                            _isSpeaking.value = false
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
            }
        }
    }

    fun updateSettings(language: AnnouncementLanguage, volume: Float, isMuted: Boolean) {
        currentLanguage = language
        currentVolume = volume.coerceIn(0f, 1f)
        muted = isMuted
        if (muted) stopSpeaking()
    }

    fun announce(event: AnnouncementEvent, overrideLanguage: AnnouncementLanguage? = null) {
        _activeAnnouncement.value = event
        if (muted) return

        val lang = overrideLanguage ?: currentLanguage
        scope.launch {
            _isSpeaking.value = true
            playThreeToneChime(currentVolume)
            delay(180)
            speakEvent(event, lang)
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    private fun speakEvent(event: AnnouncementEvent, language: AnnouncementLanguage) {
        val engine = tts
        if (!ttsReady || engine == null) {
            scope.launch {
                delay(2400)
                _isSpeaking.value = false
            }
            return
        }

        val bundle = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, currentVolume)
        }
        runCatching {
            engine.stop()
            val enLocale = if (englishIndiaAvailable) Locale("en", "IN") else Locale.UK
            val hiLocale = if (hindiAvailable) Locale("hi", "IN") else enLocale

            when (language) {
                AnnouncementLanguage.ENGLISH -> {
                    engine.language = enLocale
                    engine.speak(event.englishScript, TextToSpeech.QUEUE_FLUSH, bundle, "pa_${event.id}_end")
                }

                AnnouncementLanguage.HINDI -> {
                    engine.language = hiLocale
                    val text = if (hindiAvailable) event.hindiScript else event.englishScript
                    engine.speak(text, TextToSpeech.QUEUE_FLUSH, bundle, "pa_${event.id}_end")
                }

                AnnouncementLanguage.BILINGUAL -> {
                    if (hindiAvailable) {
                        engine.language = hiLocale
                        engine.speak(event.hindiScript, TextToSpeech.QUEUE_FLUSH, bundle, "pa_${event.id}_hi")
                        engine.playSilentUtterance(280L, TextToSpeech.QUEUE_ADD, "pa_${event.id}_gap")
                        engine.language = enLocale
                        engine.speak(event.englishScript, TextToSpeech.QUEUE_ADD, bundle, "pa_${event.id}_end")
                    } else {
                        engine.language = enLocale
                        engine.speak(event.englishScript, TextToSpeech.QUEUE_FLUSH, bundle, "pa_${event.id}_end")
                    }
                }
            }
        }.onFailure {
            _isSpeaking.value = false
        }
    }

    /**
     * Synthesizes the iconic Indian Railways 3-tone station announcement bell chime:
     * Warm harmonic D5 - F#5 - A5 ascending arpeggio with metallic bell overtones.
     */
    private fun playThreeToneChime(volume: Float) {
        if (volume <= 0.01f) return
        val sampleRate = 22050
        val notes = doubleArrayOf(587.33, 739.99, 880.00) // D5, F#5, A5
        val noteGapSec = 0.24
        val tailSec = 0.90
        val totalSamples = (sampleRate * (noteGapSec * notes.size + tailSec)).toInt()
        val pcm = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            notes.forEachIndexed { idx, freq ->
                val start = idx * noteGapSec
                val localT = t - start
                if (localT >= 0.0) {
                    val attack = if (localT < 0.012) localT / 0.012 else 1.0
                    val decay = exp(-localT * 3.8)
                    val fundamental = sin(2.0 * PI * freq * localT)
                    val overtone2 = 0.34 * sin(2.0 * PI * (freq * 2.0) * localT) * exp(-localT * 6.5)
                    val overtone3 = 0.14 * sin(2.0 * PI * (freq * 3.01) * localT) * exp(-localT * 9.0)
                    sample += attack * decay * (fundamental + overtone2 + overtone3) * 0.42
                }
            }
            val clipped = (sample * volume).coerceIn(-0.98, 0.98)
            pcm[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
        }

        playPcmOneShot(pcm, sampleRate)
    }

    private fun playPcmOneShot(pcm: ShortArray, sampleRate: Int) {
        runCatching {
            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size.toLong() * 1000L) / sampleRate) + 120L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        scope.cancel()
    }
}
