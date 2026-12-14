package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.ui.AwaazUiState
import com.example.ui.PostReaction
import com.example.ui.WelcomeVoiceLang
import com.example.ui.components.AvatarImage
import com.example.ui.theme.AwaazThemeMode
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu

@Composable
fun ProfileScreen(
  state: AwaazUiState,
  onSaveProfile: (
    name: String,
    department: String,
    gender: String,
    age: Int,
    defaultPrivate: Boolean,
    defaultAllowReviews: Boolean,
  ) -> Unit,
  onUpdateProfilePhoto: (Uri?) -> Unit = {},
  onSelectThemeMode: (AwaazThemeMode) -> Unit,
  onOpenThemePicker: () -> Unit = {},
  selectedVoiceLang: WelcomeVoiceLang = WelcomeVoiceLang.ENGLISH,
  hasCustomVoice: Boolean = false,
  onToggleVoiceLang: () -> Unit = {},
  onOpenVoiceStudio: () -> Unit = {},
  onReplayWelcomeVoice: () -> Unit = {},
  onOpenMyProfilePosts: () -> Unit = {},
  onOpenModerationQueue: () -> Unit = {},
  onToggleLegalModeration: (Boolean) -> Unit = {},
  onSignOut: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onUpdateProfilePhoto(uri)
    }
  }
  var isEditing by remember { mutableStateOf(false) }
  var editName by remember(state.userProfile.displayName) { mutableStateOf(state.userProfile.displayName) }
  var editDept by remember(state.userProfile.campusDepartment) { mutableStateOf(state.userProfile.campusDepartment) }
  var editGender by remember(state.userProfile.gender) { mutableStateOf(state.userProfile.gender) }
  var editAgeText by remember(state.userProfile.age) {
    mutableStateOf((state.userProfile.age.takeIf { it in 15..80 } ?: 20).toString())
  }
  var profileError by remember { mutableStateOf<String?>(null) }

  val myPosts = remember(state.posts, state.userProfile.userId, state.userProfile.displayName) {
    state.posts.filter { state.isOwnedByCurrentUser(it) }
  }
  val privatePosts = remember(state.posts, state.userProfile.userId, state.userProfile.displayName) {
    state.posts.filter { it.isPrivate && state.isOwnedByCurrentUser(it) }
  }
  val savedPosts = remember(state.posts, state.userProfile.userId, state.userProfile.displayName) {
    state.posts.filter { it.isBookmarked && state.canViewPost(it) }
  }
  val pendingModerationCount = remember(state.posts) {
    state.posts.count { !it.isPrivate && it.moderationStatus == "PENDING" }
  }

  val displayAge = state.userProfile.age.takeIf { it in 15..80 } ?: 20

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(top = 16.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Profile Header Card with Cover Photo & Live Photo Picker
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Cover Backdrop + Clean Overlapping Portrait
          Box(modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(118.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_student_community),
                contentDescription = "Campus profile cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      0.0f to Color.Black.copy(alpha = 0.22f),
                      1.0f to Color.Black.copy(alpha = 0.65f),
                    )
                  )
              )
              Surface(
                onClick = {
                  isEditing = !isEditing
                  profileError = null
                },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(12.dp)
                  .size(38.dp)
                  .testTag("profile_edit_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit Profile",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            Box(
              modifier = Modifier
                .padding(start = 18.dp, top = 74.dp)
                .size(86.dp),
            ) {
              AvatarImage(
                avatarKey = "ayesha",
                imageUri = state.userProfile.photoUri,
                contentDescription = state.userProfile.displayName,
                modifier = Modifier
                  .fillMaxSize()
                  .clip(CircleShape)
                  .border(
                    width = 3.dp,
                    color = palette.card,
                    shape = CircleShape,
                  )
                  .clickable {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
              )
              Surface(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = CircleShape,
                color = palette.primary,
                border = BorderStroke(2.dp, palette.card),
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .size(28.dp)
                  .testTag("profile_photo_picker_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Change profile photo",
                    tint = palette.onPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                }
              }
            }
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp)
              .padding(top = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = state.userProfile.displayName,
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.textPrimary,
                )
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = "Verified Student",
                  tint = palette.verifiedBlue,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = state.userProfile.campusDepartment,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
              if (state.userProfile.email.isNotBlank()) {
                Text(
                  text = state.userProfile.email,
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.textSecondary,
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              val cleanGender = if (state.userProfile.gender.equals("Male", ignoreCase = true)) "Male" else "Female"
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.softTint,
                border = BorderStroke(1.dp, palette.border),
              ) {
                Text(
                  text = "$cleanGender • Age $displayAge",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.border),
              ) {
                Text(
                  text = if (state.userProfile.authProvider == "google") "Google Verified" else "Student ID",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = palette.textSecondary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }

            if (isEditing) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, palette.primary),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Change Photo", color = palette.primary, style = MaterialTheme.typography.labelLarge)
                }
                if (!state.userProfile.photoUri.isNullOrBlank()) {
                  OutlinedButton(
                    onClick = { onUpdateProfilePhoto(null) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                  ) {
                    Text("Reset", color = palette.textSecondary, style = MaterialTheme.typography.labelLarge)
                  }
                }
              }

              OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              )

              VipGenderSelector(
                selectedGender = if (editGender.equals("Male", ignoreCase = true)) "Male" else "Female",
                onSelectGender = { editGender = it },
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = editDept,
                  onValueChange = { editDept = it },
                  label = { Text("Campus Department") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1.8f),
                )
                OutlinedTextField(
                  value = editAgeText,
                  onValueChange = { editAgeText = it.filter(Char::isDigit).take(2); profileError = null },
                  label = { Text("Age") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1f),
                )
              }

              if (profileError != null) {
                Text(profileError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.liveRed)
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    isEditing = false
                    profileError = null
                  },
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, palette.border),
                  modifier = Modifier.weight(1f).height(46.dp),
                ) {
                  Text("Cancel", color = palette.textSecondary)
                }
                Button(
                  onClick = {
                    val validAge = editAgeText.toIntOrNull()
                    if (validAge == null || validAge !in 15..80) {
                      profileError = "Age must be between 15 and 80."
                    } else {
                      onSaveProfile(
                        editName,
                        editDept,
                        if (editGender.equals("Male", ignoreCase = true)) "Male" else "Female",
                        validAge,
                        state.userProfile.defaultPrivatePosts,
                        state.userProfile.defaultAllowReviews,
                      )
                      isEditing = false
                    }
                  },
                  shape = RoundedCornerShape(16.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                  ),
                  modifier = Modifier.weight(1.4f).height(46.dp),
                ) {
                  Text("Save Changes", fontWeight = FontWeight.ExtraBold)
                }
              }
            }

            Surface(
              onClick = onOpenMyProfilePosts,
              shape = RoundedCornerShape(16.dp),
              color = palette.pill,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_open_my_posts_stats"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ProfileStatItem(value = "${myPosts.size}", label = if (isUrdu) "پوسٹس" else "Posts")
                Box(modifier = Modifier.width(1.dp).height(26.dp).background(palette.border))
                ProfileStatItem(value = "${privatePosts.size}", label = if (isUrdu) "نجی" else "Private")
                Box(modifier = Modifier.width(1.dp).height(26.dp).background(palette.border))
                ProfileStatItem(value = "${savedPosts.size}", label = if (isUrdu) "محفوظ" else "Saved")
                Box(modifier = Modifier.width(1.dp).height(26.dp).background(palette.border))
                ProfileStatItem(value = "${state.userProfile.breathingSessionsDone}", label = if (isUrdu) "پرسکون منٹ" else "Calm Mins")
              }
            }

            Button(
              onClick = onOpenMyProfilePosts,
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_view_my_posts_button"),
            ) {
              Icon(Icons.Rounded.DynamicFeed, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isUrdu) "میری پوسٹس اور پروفائل دیکھیں (${myPosts.size})" else "View My Profile & Posts (${myPosts.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              )
            }
          }
        }
      }
    }

    // Light & Dark Theme Settings Card (WhatsApp-style)
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(palette.softTint),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
              }
              Column {
                Text(
                  text = if (isUrdu) "ایپ تھیم اور فونٹ" else "App Theme",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.textPrimary,
                )
                Text(
                  text = "${state.themeMode.title} Mode • ${state.themeMode.subtitle}",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            Surface(
              onClick = onOpenThemePicker,
              shape = RoundedCornerShape(12.dp),
              color = palette.pill,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier.testTag("profile_theme_picker_card"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (isUrdu) "فونٹس" else "Fonts",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                )
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AwaazThemeMode.entries.forEach { mode ->
              val active = state.themeMode == mode
              val icon = when (mode) {
                AwaazThemeMode.LIGHT -> Icons.Rounded.LightMode
                AwaazThemeMode.DARK -> Icons.Rounded.DarkMode
              }
              Surface(
                onClick = { onSelectThemeMode(mode) },
                shape = RoundedCornerShape(14.dp),
                color = if (active) palette.primary else palette.pill,
                border = BorderStroke(1.dp, if (active) palette.primary else palette.border),
                modifier = Modifier
                  .weight(1f)
                  .testTag("profile_theme_mode_${mode.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = mode.title,
                    tint = if (active) palette.onPrimary else palette.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (isUrdu) {
                      if (mode == AwaazThemeMode.LIGHT) "لائٹ" else "ڈارک"
                    } else {
                      mode.title
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    color = if (active) palette.onPrimary else palette.textPrimary,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Welcome Voice & Language Card (English on Left, Urdu on Right)
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(palette.pill, RoundedCornerShape(14.dp))
              .padding(4.dp)
              .testTag("profile_toggle_voice_lang_button"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            WelcomeVoiceLang.entries.forEach { lang ->
              val active = selectedVoiceLang == lang
              Surface(
                onClick = {
                  if (!active) onToggleVoiceLang()
                },
                shape = RoundedCornerShape(11.dp),
                color = if (active) palette.primary else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .height(38.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = lang.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    color = if (active) palette.onPrimary else palette.textPrimary,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          Button(
            onClick = onReplayWelcomeVoice,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.primary,
              contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("profile_replay_voice_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = when {
                hasCustomVoice && isUrdu -> "میری آواز چلائیں"
                hasCustomVoice -> "Play My Voice"
                isUrdu -> "خوش آمدید آواز سنیں"
                else -> "Replay Welcome"
              },
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
            )
          }

          Surface(
            onClick = onOpenVoiceStudio,
            shape = RoundedCornerShape(14.dp),
            color = palette.softTint,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_open_voice_studio_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = when {
                  hasCustomVoice && isUrdu -> "آپ کی اپنی آواز فعال ہے • دوبارہ ریکارڈ کرنے کے لیے ٹیپ کریں"
                  hasCustomVoice -> "Custom Real Voice Active • Tap to Re-record or Import"
                  isUrdu -> "اپنی اصل آواز ریکارڈ یا امپورٹ کریں"
                  else -> "Record or Import Your Own Real Voice"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
              )
            }
          }
        }
      }
    }

    // Legal Post Check & Moderation Queue Card
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(palette.softTint),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
              }
              Column {
                Text(
                  text = if (isUrdu) "قانونی پوسٹ چیک" else "Legal Post Check",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.textPrimary,
                )
                Text(
                  text = if (isUrdu) "$pendingModerationCount پوسٹس جائزے کی منتظر" else "$pendingModerationCount awaiting Legal vs Illegal review",
                  style = MaterialTheme.typography.bodySmall,
                  color = if (pendingModerationCount > 0) palette.liveRed else palette.textSecondary,
                )
              }
            }
            Switch(
              checked = state.requireLegalModeration,
              onCheckedChange = onToggleLegalModeration,
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }

          OutlinedButton(
            onClick = onOpenModerationQueue,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("profile_open_moderation_queue"),
          ) {
            Text(
              text = if (isUrdu) "پوسٹ ریویو قطار کھولیں ($pendingModerationCount)" else "Open Post Review Queue ($pendingModerationCount)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
          }
        }
      }
    }

    // Default Post Settings + Sign Out
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = if (isUrdu) "پوسٹ اور پرائیویسی ترتیبات" else "Post & Privacy Defaults",
            style = MaterialTheme.typography.titleMedium,
            color = palette.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Text(
                text = if (isUrdu) "نئی پوسٹس کو بطور ڈیفالٹ نجی رکھیں" else "Default New Posts to Private",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
              )
            }
            Switch(
              checked = state.userProfile.defaultPrivatePosts,
              onCheckedChange = { checked ->
                onSaveProfile(
                  state.userProfile.displayName,
                  state.userProfile.campusDepartment,
                  state.userProfile.gender,
                  displayAge,
                  checked,
                  state.userProfile.defaultAllowReviews,
                )
              },
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (isUrdu) "میری پوسٹس پر اسٹار ریویو کی اجازت دیں" else "Allow Star Reviews on My Posts",
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textPrimary,
            )
            Switch(
              checked = state.userProfile.defaultAllowReviews,
              onCheckedChange = { checked ->
                onSaveProfile(
                  state.userProfile.displayName,
                  state.userProfile.campusDepartment,
                  state.userProfile.gender,
                  displayAge,
                  state.userProfile.defaultPrivatePosts,
                  checked,
                )
              },
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }

          Spacer(modifier = Modifier.height(4.dp))
          OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.55f)),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("profile_sign_out_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isUrdu) "لاگ آؤٹ / اکاؤنٹ تبدیل کریں" else "Sign Out / Switch Account",
              color = palette.liveRed,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
  val palette = LocalAwaazPalette.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.titleLarge, color = palette.primary)
    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
  }
}
