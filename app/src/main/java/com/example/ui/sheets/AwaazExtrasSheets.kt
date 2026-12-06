package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.AwaazFontPreset
import com.example.ui.theme.AwaazThemePreset
import com.example.ui.theme.LocalAwaazPalette

data class CampusMoment(
  val id: Int,
  val name: String,
  val avatarKey: String,
  val timeAgo: String,
  val mood: String,
  val caption: String,
  val location: String,
)

val defaultCampusMoments = listOf(
  CampusMoment(
    id = 0,
    name = "Maya",
    avatarKey = "maya",
    timeAgo = "12m ago",
    mood = "Calm",
    caption = "Finished my Calculus review without panicking! Take 3 deep breaths if you're studying right now — you've got this.",
    location = "Central Library",
  ),
  CampusMoment(
    id = 1,
    name = "Ayesha",
    avatarKey = "ayesha",
    timeAgo = "28m ago",
    mood = "Grateful",
    caption = "Warm cardamom chai at Chai & Chapter with friends. 5% of every order goes straight to student fee aid!",
    location = "Library Annex",
  ),
  CampusMoment(
    id = 2,
    name = "Zara",
    avatarKey = "zara",
    timeAgo = "1h ago",
    mood = "Motivated",
    caption = "Hosting the Peer Support Voice Room right now. Drop in quietly even if you just want company while working.",
    location = "Peer Support Room",
  ),
  CampusMoment(
    id = 3,
    name = "Hira",
    avatarKey = "ayesha",
    timeAgo = "2h ago",
    mood = "Helpful",
    caption = "Found a beige tote bag in Science Block Room 204 — safely dropped off at the Student Help Desk!",
    location = "Science Block",
  ),
  CampusMoment(
    id = 4,
    name = "Sana",
    avatarKey = "maya",
    timeAgo = "3h ago",
    mood = "Focused",
    caption = "Just uploaded clean Operating Systems midterm notes & past paper diagrams in the Notes Exchange tab.",
    location = "CS Department",
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeAndFontSheet(
  selectedTheme: AwaazThemePreset,
  selectedFont: AwaazFontPreset,
  onSelectTheme: (AwaazThemePreset) -> Unit,
  onSelectFont: (AwaazFontPreset) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column {
        BrandHeavyText(
          text = "Customize Theme & Font",
          color = palette.textPrimary,
          fontSize = 21.sp,
        )
        Text(
          text = "Pick your favorite clean brand style",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }

      Text(
        text = "Color Theme",
        style = MaterialTheme.typography.titleSmall,
        color = palette.textPrimary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AwaazThemePreset.entries.forEach { preset ->
          val active = preset == selectedTheme
          Surface(
            onClick = { onSelectTheme(preset) },
            shape = RoundedCornerShape(16.dp),
            color = palette.card,
            border = BorderStroke(
              width = if (active) 2.dp else 1.dp,
              color = if (active) preset.swatchPrimary else palette.border,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("theme_option_${preset.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(preset.swatchPrimary),
                contentAlignment = Alignment.Center,
              ) {
                if (active) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
              Text(
                text = preset.title,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                ),
                color = palette.textPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }

      Text(
        text = "Text Font Style",
        style = MaterialTheme.typography.titleSmall,
        color = palette.textPrimary,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AwaazFontPreset.entries.forEach { font ->
          val active = font == selectedFont
          Surface(
            onClick = { onSelectFont(font) },
            shape = RoundedCornerShape(14.dp),
            color = if (active) palette.softTint else palette.card,
            border = BorderStroke(
              width = if (active) 1.5.dp else 1.dp,
              color = if (active) palette.primary else palette.border,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("font_option_${font.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = font.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = palette.textPrimary,
                )
                Text(
                  text = font.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
              if (active) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = "Selected font",
                  tint = palette.primary,
                )
              }
            }
          }
        }
      }

      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        Text("Done", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
  onMarkAllRead: () -> Unit,
  onOpenVoiceRoom: () -> Unit,
  onOpenFundraising: () -> Unit,
  onOpenNotes: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BrandHeavyText(
          text = "Campus Activity",
          color = palette.textPrimary,
          fontSize = 21.sp,
        )
        TextButton(onClick = onMarkAllRead) {
          Text("Mark all read", color = palette.primary, fontWeight = FontWeight.Bold)
        }
      }

      NotificationRowCard(
        icon = Icons.Rounded.GraphicEq,
        iconTint = palette.liveRed,
        title = "Peer Support Voice Room is LIVE",
        subtitle = "87 students are talking right now • Hosted by Maya",
        time = "Now",
        onClick = {
          onMarkAllRead()
          onOpenVoiceRoom()
        },
      )
      NotificationRowCard(
        icon = Icons.Rounded.VolunteerActivism,
        iconTint = palette.onlineGreen,
        title = "Semester Fee Aid reached 73%",
        subtitle = "142 verified students contributed PKR 36,500",
        time = "18m ago",
        onClick = {
          onMarkAllRead()
          onOpenFundraising()
        },
      )
      NotificationRowCard(
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        iconTint = palette.primary,
        title = "New OS Midterm Notes Uploaded",
        subtitle = "24 pages with solved diagrams • Rated 4.8★",
        time = "1h ago",
        onClick = {
          onMarkAllRead()
          onOpenNotes()
        },
      )
    }
  }
}

@Composable
private fun NotificationRowCard(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  time: String,
  onClick: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(iconTint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
          Text(time, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
      }
    }
  }
}

@Composable
fun StoryMomentViewerDialog(
  initialIndex: Int,
  moments: List<CampusMoment> = defaultCampusMoments,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, moments.lastIndex)) }
  var likedIds by remember { mutableStateOf(setOf<Int>()) }
  val current = moments[currentIndex]
  val isLiked = likedIds.contains(current.id)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp)
        .clip(RoundedCornerShape(28.dp))
        .background(palette.primaryDark),
    ) {
      AvatarImage(
        avatarKey = current.avatarKey,
        contentDescription = current.name,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.Black.copy(alpha = 0.55f),
              0.35f to Color.Transparent,
              0.62f to Color.Black.copy(alpha = 0.25f),
              1.0f to Color.Black.copy(alpha = 0.85f),
            )
          )
      )

      // Tap zones for previous / next story
      Row(modifier = Modifier.fillMaxSize()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable {
              if (currentIndex > 0) currentIndex -= 1 else onDismiss()
            }
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable {
              if (currentIndex < moments.lastIndex) currentIndex += 1 else onDismiss()
            }
        )
      }

      // Top Progress Bars + User Info
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          moments.forEachIndexed { idx, _ ->
            Box(
              modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                  if (idx <= currentIndex) Color.White else Color.White.copy(alpha = 0.35f)
                )
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AvatarImage(
              avatarKey = current.avatarKey,
              contentDescription = current.name,
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color.White, CircleShape),
            )
            Column {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = current.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = Color.White,
                )
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = null,
                  tint = palette.verifiedBlue,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "• ${current.timeAgo}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.78f),
                )
              }
              Text(
                text = current.location,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
              )
            }
          }

          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
          }
        }
      }

      // Bottom Caption + Mood + Like Reaction
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White.copy(alpha = 0.2f),
        ) {
          Text(
            text = "Mood: ${current.mood}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = current.caption,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
            lineHeight = 23.sp,
          ),
          color = Color.White,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Tap right for next • ${currentIndex + 1}/${moments.size}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.75f),
          )
          Surface(
            onClick = {
              likedIds = if (isLiked) likedIds - current.id else likedIds + current.id
            },
            shape = CircleShape,
            color = if (isLiked) palette.liveRed else Color.White.copy(alpha = 0.22f),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Like moment",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }
  }
}
