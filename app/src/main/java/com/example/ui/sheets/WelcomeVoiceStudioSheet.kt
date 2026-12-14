package com.example.ui.sheets

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.AwaazVoiceGreeter
import com.example.ui.VoiceTonePreset
import com.example.ui.WelcomeVoiceLang
import com.example.ui.currentTimeGreetingEnglish
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeVoiceStudioSheet(
  userName: String,
  voiceGreeter: AwaazVoiceGreeter,
  selectedLang: WelcomeVoiceLang,
  selectedTone: VoiceTonePreset,
  onSelectLang: (WelcomeVoiceLang) -> Unit,
  onSelectTone: (VoiceTonePreset) -> Unit,
  onCustomVoiceChanged: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var hasCustomVoice by remember { mutableStateOf(voiceGreeter.hasCustomVoiceRecording()) }
  var isRecording by remember { mutableStateOf(false) }
  var recordSeconds by remember { mutableIntStateOf(0) }
  var statusMessage by remember { mutableStateOf<String?>(null) }

  val cleanName = userName.trim().ifEmpty { "Ayesha" }

  LaunchedEffect(isRecording) {
    if (isRecording) {
      recordSeconds = 0
      while (isRecording && recordSeconds < 15) {
        delay(1000L)
        recordSeconds += 1
      }
      if (isRecording && recordSeconds >= 15) {
        val saved = voiceGreeter.stopRecording()
        isRecording = false
        hasCustomVoice = saved
        onCustomVoiceChanged(saved)
        statusMessage = if (saved) "Your voice is saved! Tap Play to listen." else "Could not save recording."
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      if (isRecording) {
        val saved = voiceGreeter.stopRecording()
        onCustomVoiceChanged(saved)
      }
    }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      val started = voiceGreeter.startRecording()
      isRecording = started
      statusMessage = if (started) "Listening... speak clearly now." else "Microphone is unavailable right now."
    } else {
      statusMessage = "Microphone permission is needed to record your real voice."
    }
  }

  val audioPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent(),
  ) { uri ->
    if (uri != null) {
      val imported = voiceGreeter.importAudioFromUri(uri)
      hasCustomVoice = imported
      onCustomVoiceChanged(imported)
      statusMessage = if (imported) {
        "Audio imported! AWAAZ will now play your real voice."
      } else {
        "Could not read that audio file. Try an MP3 or M4A recording."
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = palette.softTint,
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Mic, contentDescription = null, tint = palette.primary)
          }
        }
        Column {
          Text(
            text = "Welcome Voice Studio",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
          )
          Text(
            text = "Record your own real voice or adjust the default tone.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
      }

      // Section 1: Record or Import Your Own Real Voice
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.softTint,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "My Real Voice (Active when saved)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
            )
            if (hasCustomVoice) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.onlineGreen,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = "Saved",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                  )
                }
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.card,
            modifier = Modifier.fillMaxWidth(),
          ) {
            val timeGreeting = remember { currentTimeGreetingEnglish() }
            Text(
              text = "Read aloud: \"$timeGreeting $cleanName. You are not alone.\"",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                if (isRecording) {
                  val saved = voiceGreeter.stopRecording()
                  isRecording = false
                  hasCustomVoice = saved
                  onCustomVoiceChanged(saved)
                  statusMessage = if (saved) {
                    "Your real voice is saved and set as the welcome greeting!"
                  } else {
                    "Recording was too short. Try again."
                  }
                } else {
                  val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO,
                  ) == PackageManager.PERMISSION_GRANTED
                  if (hasPerm) {
                    val started = voiceGreeter.startRecording()
                    isRecording = started
                    statusMessage = if (started) "Recording... tap Stop when done." else "Could not open microphone."
                  } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                  }
                }
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) Color(0xFFB71C1C) else palette.primary,
                contentColor = if (isRecording) Color.White else palette.onPrimary,
              ),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("voice_studio_record_button"),
            ) {
              Icon(
                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = if (isRecording) "Stop recording" else "Record my voice",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isRecording) "Stop (${recordSeconds}s)" else "Record Voice",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
              )
            }

            OutlinedButton(
              onClick = { audioPickerLauncher.launch("audio/*") },
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, palette.primary),
              contentPadding = PaddingValues(horizontal = 12.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("voice_studio_import_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AudioFile,
                contentDescription = "Import audio recording",
                tint = palette.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Import",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
              )
            }
          }

          if (hasCustomVoice) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { voiceGreeter.playCustomRecording() },
                shape = RoundedCornerShape(12.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                  .weight(1f)
                  .height(44.dp)
                  .testTag("voice_studio_play_custom_button"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.primary)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Play My Recording",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                }
              }
              IconButton(
                onClick = {
                  voiceGreeter.deleteCustomRecording()
                  hasCustomVoice = false
                  onCustomVoiceChanged(false)
                  statusMessage = "Custom recording removed. Using natural system voice."
                },
                modifier = Modifier
                  .size(44.dp)
                  .background(palette.card, RoundedCornerShape(12.dp))
                  .testTag("voice_studio_delete_custom_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete custom voice recording",
                  tint = palette.textSecondary,
                )
              }
            }
          }

          if (statusMessage != null) {
            Text(
              text = statusMessage.orEmpty(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (palette.isDark) palette.primary else palette.primaryDark,
            )
          }
        }
      }

      // Section 2: Default Natural Voice Tone & Language (fallback when no recording is saved)
      Text(
        text = "Default Voice Style & Language",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = palette.textPrimary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        WelcomeVoiceLang.entries.forEach { lang ->
          val isSelected = selectedLang == lang
          Surface(
            onClick = { onSelectLang(lang) },
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) palette.primary else palette.pill,
            border = if (isSelected) null else BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .weight(1f)
              .height(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = lang.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) palette.onPrimary else palette.textPrimary,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        VoiceTonePreset.entries.forEach { preset ->
          val isSelected = selectedTone == preset
          Surface(
            onClick = {
              onSelectTone(preset)
              voiceGreeter.speakWelcome(cleanName, selectedLang, preset, forceSystemVoice = true)
            },
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) palette.primary else palette.card,
            border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.border),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = preset.label,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 11.sp,
                ),
                color = if (isSelected) palette.onPrimary else palette.textPrimary,
                maxLines = 1,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (isSelected) palette.onPrimary.copy(alpha = 0.85f) else palette.textSecondary,
                maxLines = 1,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            voiceGreeter.speakWelcome(cleanName, selectedLang, selectedTone, forceSystemVoice = true)
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .weight(1f)
            .height(48.dp),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Test Style", color = palette.primary, fontWeight = FontWeight.Bold)
        }
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          modifier = Modifier
            .weight(1f)
            .height(48.dp),
        ) {
          Text("Done", fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}
