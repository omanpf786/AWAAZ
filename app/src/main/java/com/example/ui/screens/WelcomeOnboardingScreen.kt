package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.WelcomeVoiceLang
import com.example.ui.components.BrandHeavyText
import com.example.ui.currentTimeGreetingEnglish
import com.example.ui.currentTimeGreetingUrdu
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun CreateStudentIdScreen(
  initialName: String = "",
  initialDepartment: String = "BS Computer Science • Semester 5",
  selectedVoiceLang: WelcomeVoiceLang = WelcomeVoiceLang.URDU,
  hasCustomVoice: Boolean = false,
  onSelectVoiceLang: (WelcomeVoiceLang) -> Unit = {},
  onOpenVoiceStudio: () -> Unit = {},
  canDismiss: Boolean = false,
  onDismiss: () -> Unit = {},
  onComplete: (name: String, department: String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var name by remember { mutableStateOf(initialName) }
  var department by remember { mutableStateOf(initialDepartment) }
  val suggestedNames = listOf("Oman", "Ahad", "Ayesha", "Maya", "Zara", "Hira")
  val engGreeting = remember { currentTimeGreetingEnglish() }
  val urduGreeting = remember { currentTimeGreetingUrdu() }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background)
      .statusBarsPadding()
      .imePadding(),
  ) {
    if (canDismiss) {
      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(12.dp),
      ) {
        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textPrimary)
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.size(88.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_awaaz_icon),
          contentDescription = "AWAAZ Logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        BrandHeavyText(
          text = "AWAAZ",
          color = palette.primaryDark,
          fontSize = 34.sp,
          letterSpacing = 1.2.sp,
          fontWeight = FontWeight.Black,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = "Verified",
          tint = palette.verifiedBlue,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Create your Student ID to join a safe, supportive campus community.",
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(24.dp))

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Badge, contentDescription = null, tint = palette.primary)
            Text(
              text = "Your Awaaz ID",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
          }

          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Full / First Name") },
            placeholder = { Text("e.g., Ayesha") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.primary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("onboarding_name_input"),
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            suggestedNames.forEach { sample ->
              val selected = name.equals(sample, ignoreCase = true)
              Surface(
                onClick = { name = sample },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) palette.primary else palette.pill,
                border = if (selected) null else BorderStroke(1.dp, palette.border),
                modifier = Modifier.testTag("onboarding_chip_${sample.lowercase()}"),
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = sample,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) Color.White else palette.textPrimary,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          OutlinedTextField(
            value = department,
            onValueChange = { department = it },
            label = { Text("Department / Semester") },
            leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null, tint = palette.primary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("onboarding_dept_input"),
          )

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WelcomeVoiceLang.entries.forEach { lang ->
                val isSelected = selectedVoiceLang == lang
                Surface(
                  onClick = { onSelectVoiceLang(lang) },
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) palette.primary else palette.pill,
                  border = if (isSelected) null else BorderStroke(1.dp, palette.border),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_voice_lang_${lang.name.lowercase()}"),
                ) {
                  Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = lang.label,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = if (isSelected) Color.White else palette.textPrimary,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            Surface(
              onClick = onOpenVoiceStudio,
              shape = RoundedCornerShape(14.dp),
              color = palette.softTint,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_voice_studio_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = null,
                  tint = palette.primary,
                  modifier = Modifier.size(18.dp),
                )
                val previewName = name.trim().ifEmpty { "Oman" }
                val previewText = when {
                  hasCustomVoice -> "Using your recorded real voice • Tap to change"
                  selectedVoiceLang == WelcomeVoiceLang.URDU ->
                    "\"$urduGreeting $previewName۔ آپ اکیلے نہیں ہیں۔\" • Tap to record voice"
                  else ->
                    "\"$engGreeting $previewName. You are not alone.\" • Tap to record voice"
                }
                Text(
                  text = previewText,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = palette.primaryDark,
                )
              }
            }
          }

          Button(
            onClick = {
              val finalName = name.trim().ifEmpty { "Ayesha" }
              val finalDept = department.trim().ifEmpty { "BS Computer Science • Semester 5" }
              onComplete(finalName, finalDept)
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("onboarding_continue_button"),
          ) {
            Text(
              text = "Create ID & Enter Awaaz",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
              ),
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
fun WelcomeVoiceBanner(
  visible: Boolean,
  userName: String,
  voiceLang: WelcomeVoiceLang = WelcomeVoiceLang.URDU,
  onReplayVoice: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  AnimatedVisibility(
    visible = visible,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = palette.primaryDark,
      shadowElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          onClick = onReplayVoice,
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "Replay welcome voice",
              tint = Color.White,
              modifier = Modifier.size(21.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          val liveGreeting = remember { currentTimeGreetingEnglish() }
          Text(
            text = "$liveGreeting $userName. You are not alone.",
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 14.sp,
            ),
            color = Color.White,
          )
          Text(
            text = if (voiceLang == WelcomeVoiceLang.URDU) {
              "آواز میں خوش آمدید • Tap speaker to replay"
            } else {
              "Welcome to AWAAZ • Tap speaker to replay"
            },
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Dismiss welcome banner",
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
