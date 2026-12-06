package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AwaazPostEntity
import com.example.ui.AwaazUiState
import com.example.ui.PostReaction
import com.example.ui.WelcomeVoiceLang
import com.example.ui.components.AvatarImage
import com.example.ui.theme.AwaazBorderWarm
import com.example.ui.theme.AwaazCardBg
import com.example.ui.theme.AwaazCardElevated
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazSoftRose
import com.example.ui.theme.AwaazTextPrimary
import com.example.ui.theme.AwaazTextSecondary
import com.example.ui.theme.AwaazVerifiedBlue
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun ProfileScreen(
  state: AwaazUiState,
  onSaveProfile: (name: String, department: String, defaultPrivate: Boolean, defaultAllowReviews: Boolean) -> Unit,
  onOpenThemePicker: () -> Unit = {},
  selectedVoiceLang: WelcomeVoiceLang = WelcomeVoiceLang.URDU,
  hasCustomVoice: Boolean = false,
  onToggleVoiceLang: () -> Unit = {},
  onOpenVoiceStudio: () -> Unit = {},
  onReplayWelcomeVoice: () -> Unit = {},
  onCreateNewId: () -> Unit = {},
  postReactions: Map<Long, PostReaction> = emptyMap(),
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit = { _, _ -> },
  onToggleBookmark: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onOpenPostSettings: (AwaazPostEntity) -> Unit,
  onContributeFundraiser: (Long, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  var isEditing by remember { mutableStateOf(false) }
  var editName by remember(state.userProfile.displayName) { mutableStateOf(state.userProfile.displayName) }
  var editDept by remember(state.userProfile.campusDepartment) { mutableStateOf(state.userProfile.campusDepartment) }
  var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = My Posts, 1 = Private Vault, 2 = Saved

  val myPosts = remember(state.posts, state.userProfile.displayName) {
    state.posts.filter { it.authorName.equals(state.userProfile.displayName, ignoreCase = true) }
  }
  val privatePosts = remember(state.posts) { state.posts.filter { it.isPrivate } }
  val savedPosts = remember(state.posts) { state.posts.filter { it.isBookmarked } }

  val displayedPosts = when (selectedSubTab) {
    1 -> privatePosts
    2 -> savedPosts
    else -> myPosts
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(top = 16.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Profile Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AvatarImage(
              avatarKey = "ayesha",
              contentDescription = state.userProfile.displayName,
              modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .border(2.dp, AwaazEspresso, CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(state.userProfile.displayName, style = MaterialTheme.typography.headlineSmall)
                Icon(Icons.Rounded.Verified, contentDescription = "Verified Student", tint = AwaazVerifiedBlue, modifier = Modifier.size(18.dp))
              }
              Text(state.userProfile.campusDepartment, style = MaterialTheme.typography.bodySmall, color = AwaazTextSecondary)
              Spacer(modifier = Modifier.height(4.dp))
              Surface(shape = RoundedCornerShape(10.dp), color = AwaazSoftRose) {
                Text(
                  text = "Mood: ${state.userProfile.currentMood}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = AwaazEspresso,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            IconButton(onClick = { isEditing = !isEditing }) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = AwaazEspresso)
            }
          }

          if (isEditing) {
            OutlinedTextField(
              value = editName,
              onValueChange = { editName = it },
              label = { Text("Display Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = editDept,
              onValueChange = { editDept = it },
              label = { Text("Campus Department") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Button(
              onClick = {
                onSaveProfile(
                  editName,
                  editDept,
                  state.userProfile.defaultPrivatePosts,
                  state.userProfile.defaultAllowReviews,
                )
                isEditing = false
              },
              shape = RoundedCornerShape(18.dp),
              colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Save Profile")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            ProfileStatItem(value = "${myPosts.size}", label = "Posts")
            ProfileStatItem(value = "${privatePosts.size}", label = "Private")
            ProfileStatItem(value = "${state.userProfile.breathingSessionsDone}", label = "Calm Mins")
            ProfileStatItem(value = "${state.moodCheckIns.size}", label = "Mood Logs")
          }
        }
      }
    }

    // Welcome Voice & Switch Student ID Card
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Button(
              onClick = onReplayWelcomeVoice,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier
                .weight(1.1f)
                .height(44.dp)
                .testTag("profile_replay_voice_button"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = if (hasCustomVoice) "My Voice" else "Welcome",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }
            Surface(
              onClick = onToggleVoiceLang,
              shape = RoundedCornerShape(14.dp),
              color = palette.pill,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier
                .height(44.dp)
                .testTag("profile_toggle_voice_lang_button"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (selectedVoiceLang == WelcomeVoiceLang.URDU) "اردو" else "EN",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.primary,
                  maxLines = 1,
                )
              }
            }
            Surface(
              onClick = onCreateNewId,
              shape = RoundedCornerShape(14.dp),
              color = palette.softTint,
              modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("profile_switch_id_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "New ID",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                  maxLines = 1,
                )
              }
            }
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
                text = if (hasCustomVoice) {
                  "Custom Real Voice Active • Tap to Re-record or Import"
                } else {
                  "Record or Import Your Own Real Voice"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.primaryDark,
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

    // Theme & Font Style Picker Card
    item {
      Surface(
        onClick = onOpenThemePicker,
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("profile_theme_picker_card"),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(palette.softTint),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
            }
            Column {
              Text("Theme & Font Style", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
              Text(
                text = "${state.themePreset.title} • ${state.fontPreset.title}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open theme picker",
            tint = palette.textSecondary,
          )
        }
      }
    }

    // Default Post Settings Card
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
          Text("Post & Privacy Defaults", style = MaterialTheme.typography.titleMedium, color = AwaazEspresso)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = AwaazEspresso, modifier = Modifier.size(18.dp))
              Text("Default New Posts to Private", style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
              checked = state.userProfile.defaultPrivatePosts,
              onCheckedChange = { checked ->
                onSaveProfile(
                  state.userProfile.displayName,
                  state.userProfile.campusDepartment,
                  checked,
                  state.userProfile.defaultAllowReviews,
                )
              },
              colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Allow Star Reviews on My Posts", style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = state.userProfile.defaultAllowReviews,
              onCheckedChange = { checked ->
                onSaveProfile(
                  state.userProfile.displayName,
                  state.userProfile.campusDepartment,
                  state.userProfile.defaultPrivatePosts,
                  checked,
                )
              },
              colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
            )
          }
        }
      }
    }

    // Sub-tabs: My Posts / Private Vault / Saved
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          0 to "My Posts (${myPosts.size})",
          1 to "Private (${privatePosts.size})",
          2 to "Saved (${savedPosts.size})",
        ).forEach { (idx, label) ->
          val active = selectedSubTab == idx
          Surface(
            onClick = { selectedSubTab = idx },
            shape = RoundedCornerShape(14.dp),
            color = if (active) AwaazEspresso else AwaazCardElevated,
            border = if (active) null else BorderStroke(1.dp, AwaazBorderWarm),
            modifier = Modifier.weight(1f).testTag("profile_tab_$idx"),
          ) {
            Box(
              modifier = Modifier.padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (active) Color.White else AwaazTextPrimary,
              )
            }
          }
        }
      }
    }

    if (displayedPosts.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = AwaazCardBg,
          border = BorderStroke(1.dp, AwaazBorderWarm),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = if (selectedSubTab == 1) Icons.Rounded.Lock else Icons.Rounded.Bookmark,
              contentDescription = null,
              tint = AwaazTextSecondary,
            )
            Text(
              text = "Nothing here yet. Posts you publish or bookmark will appear right here.",
              style = MaterialTheme.typography.bodySmall,
              color = AwaazTextSecondary,
            )
          }
        }
      }
    } else {
      items(displayedPosts, key = { it.id }) { post ->
        val commentsCount = state.commentsByPostId[post.id]?.size ?: 0
        AwaazFeedPostCard(
          post = post,
          commentsCount = commentsCount,
          selectedReaction = if (post.isLiked) (postReactions[post.id] ?: PostReaction.LIKE) else null,
          onToggleLike = { onToggleLike(post.id) },
          onSelectReaction = { reaction -> onReactToPost(post.id, reaction) },
          onToggleBookmark = { onToggleBookmark(post.id) },
          onOpenDetail = { onOpenPostDetail(post) },
          onOpenSettings = { onOpenPostSettings(post) },
          onContributeFundraiser = { amt -> onContributeFundraiser(post.id, amt) },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }
  }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.titleLarge, color = AwaazEspresso)
    Text(label, style = MaterialTheme.typography.labelSmall, color = AwaazTextSecondary)
  }
}
