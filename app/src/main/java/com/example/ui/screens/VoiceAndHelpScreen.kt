package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AwaazUiState
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.AwaazBorderWarm
import com.example.ui.theme.AwaazCardBg
import com.example.ui.theme.AwaazCardElevated
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazEspressoDark
import com.example.ui.theme.AwaazLiveRed
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazSoftRose
import com.example.ui.theme.AwaazTextPrimary
import com.example.ui.theme.AwaazTextSecondary

@Composable
fun VoiceAndHelpScreen(
  state: AwaazUiState,
  onSelectRoom: (String) -> Unit,
  onSendMessage: (roomTitle: String, message: String) -> Unit,
  onToggleBreathing: (Boolean, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isMicOn by remember { mutableStateOf(false) }
  var messageDraft by remember { mutableStateOf("") }

  val rooms = listOf(
    "Peer Support" to "87 talking • Calm Safe Space",
    "Exam Calm Circle" to "42 talking • Finals Prep",
    "Late Night Study Talk" to "29 talking • Motivation",
  )

  val activeMessages = remember(state.voiceMessages, state.activeVoiceRoom) {
    state.voiceMessages.filter { it.roomTitle == state.activeVoiceRoom }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "breathing_pulse")
  val breathScale by infiniteTransition.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.12f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "breath_circle_scale",
  )

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(AwaazCreamBg),
    contentPadding = PaddingValues(top = 14.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BrandHeavyText(
            text = "Voice Rooms & Calm",
            color = AwaazTextPrimary,
            fontSize = 23.sp,
            letterSpacing = (-0.4).sp,
            strokeWidth = 0.6.dp,
          )
          Surface(shape = RoundedCornerShape(10.dp), color = AwaazLiveRed.copy(alpha = 0.12f)) {
            Text(
              text = "• LIVE",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = AwaazLiveRed,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Text(
          text = "Talk safely with peers or unwind with guided breathing",
          style = MaterialTheme.typography.bodySmall,
          color = AwaazTextSecondary,
        )
      }
    }

    // Room Selector Pills
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rooms.forEach { (title, _) ->
          val selected = state.activeVoiceRoom == title
          Surface(
            onClick = { onSelectRoom(title) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) AwaazEspresso else AwaazCardElevated,
            border = if (selected) null else BorderStroke(1.dp, AwaazBorderWarm),
          ) {
            Text(
              text = title,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (selected) Color.White else AwaazTextPrimary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
          }
        }
      }
    }

    // Live Voice Stage Card
    item {
      val roomSubtitle = rooms.firstOrNull { it.first == state.activeVoiceRoom }?.second ?: "Peer Support Circle"
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = AwaazEspressoDark,
        shadowElevation = 5.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(state.activeVoiceRoom, style = MaterialTheme.typography.titleLarge, color = Color.White)
              Text(roomSubtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
            }
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            listOf(
              Triple("Maya", "maya", "Host • Speaking"),
              Triple("Zara", "zara", "Listener"),
              Triple(state.userProfile.displayName, "ayesha", if (isMicOn) "Mic On" else "Listening"),
            ).forEach { (name, key, role) ->
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AvatarImage(
                  avatarKey = key,
                  contentDescription = name,
                  modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .border(
                      width = 2.5.dp,
                      color = if (role.contains("Speaking") || role == "Mic On") AwaazOnlineGreen else Color.White.copy(alpha = 0.45f),
                      shape = CircleShape,
                    ),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                Text(role, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
              }
            }
          }

          Button(
            onClick = { isMicOn = !isMicOn },
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isMicOn) AwaazOnlineGreen else AwaazCardElevated,
              contentColor = if (isMicOn) Color.White else AwaazEspressoDark,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("voice_mic_toggle"),
          ) {
            Icon(
              imageVector = if (isMicOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isMicOn) "Mic Active — Tap to Mute" else "Raise Hand / Unmute Mic",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }

    // 1-Minute Guided Breathing Studio
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = AwaazCardElevated,
        border = BorderStroke(1.dp, AwaazBorderWarm),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .scale(if (state.isBreathingActive) breathScale else 1f)
              .clip(CircleShape)
              .background(AwaazSoftRose),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Air, contentDescription = null, tint = AwaazEspresso, modifier = Modifier.size(28.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("1-min Guided Breathing", style = MaterialTheme.typography.titleMedium)
            Text(
              text = if (state.isBreathingActive) "${state.breathingSecondsLeft}s left • Slow inhale & exhale"
              else "${state.userProfile.breathingSessionsDone} calm sessions completed",
              style = MaterialTheme.typography.bodySmall,
              color = AwaazTextSecondary,
            )
          }
          Button(
            onClick = {
              if (state.isBreathingActive) onToggleBreathing(false, 60)
              else onToggleBreathing(true, 60)
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
          ) {
            Icon(
              imageVector = if (state.isBreathingActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (state.isBreathingActive) "Stop" else "Start")
          }
        }
      }
    }

    // Live Room Chat Stream
    item {
      Text(
        text = "Room Support Messages",
        style = MaterialTheme.typography.titleMedium,
        color = AwaazTextPrimary,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
    }

    items(activeMessages, key = { it.id }) { msg ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = AwaazCardBg,
        border = BorderStroke(1.dp, AwaazBorderWarm),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          AvatarImage(
            avatarKey = msg.senderAvatarKey,
            contentDescription = msg.senderName,
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape),
          )
          Column {
            Text(msg.senderName, style = MaterialTheme.typography.titleSmall, color = AwaazEspresso)
            Spacer(modifier = Modifier.height(2.dp))
            Text(msg.message, style = MaterialTheme.typography.bodyMedium, color = AwaazTextPrimary)
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = messageDraft,
          onValueChange = { messageDraft = it },
          placeholder = { Text("Share a supportive note in ${state.activeVoiceRoom}...") },
          singleLine = true,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("voice_message_input"),
        )
        IconButton(
          onClick = {
            onSendMessage(state.activeVoiceRoom, messageDraft)
            messageDraft = ""
          },
          modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(AwaazEspresso)
            .testTag("voice_send_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send voice room message", tint = Color.White)
        }
      }
    }
  }
}
