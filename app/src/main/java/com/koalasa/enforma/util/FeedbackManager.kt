package com.koalasa.enforma.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import androidx.core.content.getSystemService
import com.koalasa.enforma.data.SoundProfile
import com.koalasa.enforma.data.SoundStyle
import java.util.Locale

class FeedbackManager(context: Context) {
    private val appContext = context.applicationContext
    private val vibrator: Vibrator? = appContext.getSystemService<Vibrator>()
    private val toneGenerators = mutableMapOf<Int, ToneGenerator>()
    private val handler = Handler(Looper.getMainLooper())
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    private fun volumeFor(profile: SoundProfile): Int = when (profile) {
        SoundProfile.SUAVE -> 40
        SoundProfile.NORMAL -> 70
        SoundProfile.INTENSO -> 100
    }

    private fun toneFor(high: Boolean, style: SoundStyle): Int = when (style) {
        SoundStyle.CLASICO -> if (high) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP
        SoundStyle.NATURAL -> if (high) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK
        SoundStyle.ELECTRONICO -> if (high) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP2
    }

    private fun durationFor(high: Boolean, profile: SoundProfile, style: SoundStyle): Int {
        val base = when (profile) {
            SoundProfile.SUAVE -> if (high) 200 else 110
            SoundProfile.NORMAL -> if (high) 350 else 180
            SoundProfile.INTENSO -> if (high) 500 else 280
        }
        val factor = when (style) {
            SoundStyle.CLASICO -> 1f
            SoundStyle.NATURAL -> 1.2f
            SoundStyle.ELECTRONICO -> 0.65f
        }
        return (base * factor).toInt().coerceAtLeast(70)
    }

    private fun generator(profile: SoundProfile): ToneGenerator {
        val volume = volumeFor(profile)
        return toneGenerators.getOrPut(volume) {
            ToneGenerator(AudioManager.STREAM_NOTIFICATION, volume)
        }
    }

    fun beep(
        high: Boolean = false,
        profile: SoundProfile = SoundProfile.NORMAL,
        style: SoundStyle = SoundStyle.CLASICO,
    ) {
        try {
            generator(profile).startTone(toneFor(high, style), durationFor(high, profile, style))
        } catch (_: Exception) {
        }
    }

    private fun sequence(profile: SoundProfile, tones: List<Pair<Int, Int>>) {
        var delay = 0L
        tones.forEach { (tone, duration) ->
            handler.postDelayed({
                try {
                    generator(profile).startTone(tone, duration)
                } catch (_: Exception) {
                }
            }, delay)
            delay += duration + 70L
        }
    }

    fun success(
        profile: SoundProfile = SoundProfile.NORMAL,
        style: SoundStyle = SoundStyle.CLASICO,
    ) {
        val short = durationFor(false, profile, style)
        val long = durationFor(true, profile, style)
        sequence(
            profile,
            listOf(
                toneFor(false, style) to short,
                toneFor(true, style) to short,
                ToneGenerator.TONE_PROP_ACK to long,
            ),
        )
    }

    fun restChime(
        profile: SoundProfile = SoundProfile.NORMAL,
        style: SoundStyle = SoundStyle.CLASICO,
    ) {
        val duration = durationFor(false, profile, style)
        sequence(
            profile,
            listOf(
                ToneGenerator.TONE_PROP_ACK to duration,
                toneFor(false, style) to duration,
            ),
        )
    }

    fun vibrate(long: Boolean = false, profile: SoundProfile = SoundProfile.NORMAL) {
        val duration = when (profile) {
            SoundProfile.SUAVE -> if (long) 260L else 90L
            SoundProfile.NORMAL -> if (long) 600L else 180L
            SoundProfile.INTENSO -> if (long) 900L else 330L
        }
        val amplitude = when (profile) {
            SoundProfile.SUAVE -> 80
            SoundProfile.NORMAL -> VibrationEffect.DEFAULT_AMPLITUDE
            SoundProfile.INTENSO -> 255
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(duration)
            }
        } catch (_: Exception) {
        }
    }

    fun speak(text: String, profile: SoundProfile = SoundProfile.NORMAL) {
        val params = Bundle().apply {
            putFloat(
                TextToSpeech.Engine.KEY_PARAM_VOLUME,
                when (profile) {
                    SoundProfile.SUAVE -> 0.6f
                    SoundProfile.NORMAL -> 0.9f
                    SoundProfile.INTENSO -> 1f
                },
            )
        }
        try {
            if (textToSpeech == null) {
                textToSpeech = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val result = textToSpeech?.setLanguage(Locale("es", "ES"))
                        ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
                        if (ttsReady) textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "enforma_$text")
                    }
                }
                return
            }
            if (ttsReady) {
                textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "enforma_$text")
            }
        } catch (_: Exception) {
        }
    }

    fun cue(
        text: String,
        sound: Boolean,
        vibration: Boolean,
        voice: Boolean,
        strong: Boolean = false,
        profile: SoundProfile = SoundProfile.NORMAL,
        style: SoundStyle = SoundStyle.CLASICO,
    ) {
        if (sound) beep(strong, profile, style)
        if (vibration) vibrate(strong, profile)
        if (voice) speak(text, profile)
    }

    fun close() {
        handler.removeCallbacksAndMessages(null)
        try {
            toneGenerators.values.forEach { it.release() }
            textToSpeech?.shutdown()
        } catch (_: Exception) {
        }
        toneGenerators.clear()
        textToSpeech = null
        ttsReady = false
    }
}
