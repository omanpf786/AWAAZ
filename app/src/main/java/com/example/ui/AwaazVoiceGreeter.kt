package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.io.File
import java.util.Calendar
import java.util.Locale

fun currentTimeGreetingEnglish(): String {
  val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
  return when {
    hour in 5..11 -> "Good morning"
    hour in 12..16 -> "Good afternoon"
    else -> "Good evening"
  }
}

fun currentTimeGreetingUrdu(): String {
  val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
  return when {
    hour in 5..11 -> "صبح بخیر"
    hour in 12..16 -> "سہ پہر بخیر"
    else -> "شام بخیر"
  }
}

enum class WelcomeVoiceLang(val label: String) {
  URDU("اردو • Urdu"),
  ENGLISH("English"),
}

enum class VoiceTonePreset(
  val label: String,
  val subtitle: String,
  val pitch: Float,
  val rate: Float,
  val preferMale: Boolean = false,
) {
  NATURAL_WARM("Warm Female", "Sweet natural host", 1.04f, 0.86f, preferMale = false),
  SOFT_CALM("Soft Calm", "Gentle care tone", 1.09f, 0.82f, preferMale = false),
  DEEP_FRIENDLY("Friendly Calm", "Lower relaxed voice", 0.90f, 0.89f, preferMale = true),
}

/**
 * Handles AWAAZ welcome audio:
 * 1) Plays the user's own real recorded or imported audio clip if saved (no synthetic AI voice).
 * 2) Otherwise speaks "Good morning <name>. You are not alone." using the selected natural
 *    device TextToSpeech voice tone preset and language (Urdu with clean fallback).
 */
class AwaazVoiceGreeter(context: Context) {
  private val appContext = context.applicationContext
  private val customVoiceFile = File(appContext.filesDir, "awaaz_custom_welcome_voice.m4a")
  private var tts: TextToSpeech? = null
  private var mediaPlayer: MediaPlayer? = null
  private var mediaRecorder: MediaRecorder? = null
  private var isReady = false
  private var pendingRequest: Triple<String, WelcomeVoiceLang, VoiceTonePreset>? = null

  init {
    tts = TextToSpeech(appContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        isReady = true
        pendingRequest?.let { (name, lang, tone) ->
          pendingRequest = null
          speakWelcome(name, lang, tone, forceSystemVoice = false)
        }
      }
    }
  }

  fun hasCustomVoiceRecording(): Boolean =
    customVoiceFile.exists() && customVoiceFile.length() > 512L

  fun startRecording(): Boolean {
    stopPlayback()
    stopRecordingInternal(deleteOnError = true)
    return runCatching {
      val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(appContext)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }
      recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
      recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
      recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
      recorder.setAudioEncodingBitRate(128_000)
      recorder.setAudioSamplingRate(44_100)
      recorder.setOutputFile(customVoiceFile.absolutePath)
      recorder.prepare()
      recorder.start()
      mediaRecorder = recorder
      true
    }.getOrElse {
      stopRecordingInternal(deleteOnError = true)
      false
    }
  }

  fun stopRecording(): Boolean {
    return stopRecordingInternal(deleteOnError = false) && hasCustomVoiceRecording()
  }

  private fun stopRecordingInternal(deleteOnError: Boolean): Boolean {
    val recorder = mediaRecorder ?: return false
    mediaRecorder = null
    return runCatching {
      recorder.stop()
      recorder.release()
      true
    }.getOrElse {
      runCatching { recorder.release() }
      if (deleteOnError && customVoiceFile.exists()) {
        customVoiceFile.delete()
      }
      false
    }
  }

  fun importAudioFromUri(uri: Uri): Boolean {
    stopPlayback()
    return runCatching {
      appContext.contentResolver.openInputStream(uri)?.use { input ->
        customVoiceFile.outputStream().use { output ->
          input.copyTo(output)
        }
      } ?: return false
      hasCustomVoiceRecording()
    }.getOrDefault(false)
  }

  fun deleteCustomRecording() {
    stopPlayback()
    if (customVoiceFile.exists()) {
      customVoiceFile.delete()
    }
  }

  fun playCustomRecording(): Boolean {
    if (!hasCustomVoiceRecording()) return false
    stopPlayback()
    return runCatching {
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
        setDataSource(customVoiceFile.absolutePath)
        setOnCompletionListener { mp ->
          runCatching { mp.release() }
          if (mediaPlayer === mp) mediaPlayer = null
        }
        prepare()
        start()
      }
      mediaPlayer = player
      true
    }.getOrElse {
      stopPlayback()
      false
    }
  }

  fun stopPlayback() {
    runCatching { tts?.stop() }
    val player = mediaPlayer
    mediaPlayer = null
    if (player != null) {
      runCatching {
        if (player.isPlaying) player.stop()
        player.release()
      }
    }
  }

  private fun configureVoiceFor(lang: WelcomeVoiceLang, tone: VoiceTonePreset): Boolean {
    val engine = tts ?: return false
    val allVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptyList())

    val femaleTokens = listOf(
      "ur-pk-x-urm", "ur-pk-x-cfn", "ur-in", "hi-in-x-hia", "hi-in-x-hic", "hi-in-x-hid",
      "sfg", "tpf", "iob", "rjs", "gba", "gbc", "fis", "sfs", "iol",
      "female", "woman", "samantha", "karen", "serena", "aria", "jenny", "uzma", "swara",
    )
    val maleTokens = listOf(
      "ur-pk-x-cfk", "hi-in-x-hie", "hi-in-x-hid", "iom", "rjm", "gbd", "sfb", "tpd",
      "male", "man", "daniel", "arthur", "aaron", "asad", "madhur",
    )

    if (lang == WelcomeVoiceLang.URDU) {
      val urduLocale = Locale("ur", "PK")
      val urduVoices = allVoices.filter { v ->
        v.locale.language.equals("ur", ignoreCase = true)
      }
      val bestUrdu = urduVoices.maxByOrNull { scoreVoice(it, femaleTokens, maleTokens, tone.preferMale) }
      if (bestUrdu != null) {
        engine.voice = bestUrdu
        engine.setPitch(tone.pitch)
        engine.setSpeechRate(tone.rate)
        return true
      }

      val avail = engine.isLanguageAvailable(urduLocale)
      if (avail == TextToSpeech.LANG_AVAILABLE ||
        avail == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
        avail == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
      ) {
        engine.language = urduLocale
        engine.setPitch(tone.pitch)
        engine.setSpeechRate(tone.rate)
        return true
      }

      val hindiVoices = allVoices.filter { v ->
        v.locale.language.equals("hi", ignoreCase = true) && !v.isNetworkConnectionRequired
      }
      val bestHindi = hindiVoices.maxByOrNull { scoreVoice(it, femaleTokens, maleTokens, tone.preferMale) }
      if (bestHindi != null) {
        engine.voice = bestHindi
        engine.setPitch(tone.pitch)
        engine.setSpeechRate(tone.rate)
        return true
      }
    }

    engine.language = Locale.US
    val englishVoices = allVoices.filter { v ->
      v.locale.language.equals("en", ignoreCase = true) && !v.isNetworkConnectionRequired
    }
    val bestEnglish = englishVoices.maxByOrNull { scoreVoice(it, femaleTokens, maleTokens, tone.preferMale) }
    if (bestEnglish != null) {
      engine.voice = bestEnglish
    }
    engine.setPitch(tone.pitch)
    engine.setSpeechRate(tone.rate)
    return false
  }

  private fun scoreVoice(
    voice: Voice,
    femaleTokens: List<String>,
    maleTokens: List<String>,
    preferMale: Boolean,
  ): Int {
    val name = voice.name.lowercase(Locale.US)
    var score = 0
    if (preferMale) {
      if (maleTokens.any { name.contains(it) }) score += 60
      if (name.contains("female")) score -= 60
    } else {
      if (femaleTokens.any { name.contains(it) }) score += 60
      if (name.contains("male") && !name.contains("female")) score -= 70
    }
    if (!voice.isNetworkConnectionRequired) score += 25
    if (voice.locale.country.equals("PK", ignoreCase = true)) score += 25
    if (voice.locale == Locale.US || voice.locale == Locale.UK) score += 15
    if (voice.quality >= Voice.QUALITY_VERY_HIGH) score += 45
    else if (voice.quality >= Voice.QUALITY_HIGH) score += 25
    return score
  }

  fun speakWelcome(
    userName: String,
    preferredLang: WelcomeVoiceLang = WelcomeVoiceLang.URDU,
    tone: VoiceTonePreset = VoiceTonePreset.NATURAL_WARM,
    forceSystemVoice: Boolean = false,
  ) {
    if (!forceSystemVoice && hasCustomVoiceRecording()) {
      if (playCustomRecording()) return
    }
    val cleanName = userName.trim().ifEmpty { "Ayesha" }
    if (!isReady) {
      pendingRequest = Triple(cleanName, preferredLang, tone)
      return
    }
    stopPlayback()
    val speakingUrdu = configureVoiceFor(preferredLang, tone)
    val engGreeting = currentTimeGreetingEnglish()
    val urduGreeting = currentTimeGreetingUrdu()
    val message = if (preferredLang == WelcomeVoiceLang.URDU && speakingUrdu) {
      "$urduGreeting $cleanName۔ آواز میں آپ کا دل سے خوش آمدید۔ آپ اکیلے نہیں ہیں۔"
    } else {
      "$engGreeting $cleanName. Welcome to Awaaz. You are not alone."
    }
    tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "awaaz_welcome_${System.currentTimeMillis()}")
  }

  fun release() {
    stopRecordingInternal(deleteOnError = false)
    stopPlayback()
    tts?.shutdown()
    tts = null
    isReady = false
    pendingRequest = null
  }
}
