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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LightMode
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
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ui.theme.AwaazThemeMode
import com.example.ui.theme.LocalAwaazPalette

data class CampusMoment(
  val id: Int,
  val name: String,
  val avatarKey: String,
  val timeAgo: String,
  val topic: String,
  val caption: String,
  val location: String,
)

val defaultCampusMoments = listOf(
  CampusMoment(
    id = 0,
    name = "Maya",
    avatarKey = "maya",
    timeAgo = "12m ago",
    topic = "Exam Calm",
    caption = "Finished my Calculus review without panicking! Take 3 deep breaths if you're studying right now — you've got this.",
    location = "Central Library",
  ),
  CampusMoment(
    id = 1,
    name = "Ayesha",
    avatarKey = "ayesha",
    timeAgo = "28m ago",
    topic = "Campus Aid",
    caption = "Warm cardamom chai at Chai & Samosa Corner with friends. 5% of every order goes straight to student fee aid!",
    location = "Library Annex",
  ),
  CampusMoment(
    id = 2,
    name = "Zara",
    avatarKey = "zara",
    timeAgo = "1h ago",
    topic = "Study Circle",
    caption = "Sharing Algorithms & Data Structures flashcards at Central Library Courtyard — vote in today's Campus Poll!",
    location = "Library Courtyard",
  ),
  CampusMoment(
    id = 3,
    name = "Hira",
    avatarKey = "ayesha",
    timeAgo = "2h ago",
    topic = "Lost & Found",
    caption = "Found a beige tote bag in Science Block Room 204 — safely logged in the Help & Lost Desk!",
    location = "Science Block",
  ),
  CampusMoment(
    id = 4,
    name = "Sana",
    avatarKey = "maya",
    timeAgo = "3h ago",
    topic = "Notes Swap",
    caption = "Just uploaded clean Operating Systems midterm notes & past paper diagrams in Notes Exchange.",
    location = "CS Department",
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeAndFontSheet(
  selectedMode: AwaazThemeMode,
  selectedFont: AwaazFontPreset,
  onSelectMode: (AwaazThemeMode) -> Unit,
  onSelectFont: (AwaazFontPreset) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 30.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column {
        BrandHeavyText(
          text = "Theme & Font Style",
          color = palette.textPrimary,
          fontSize = 21.sp,
        )
        Text(
          text = "Choose between Light or Dark mode and typography",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }

      Text(
        text = "App Theme",
        style = MaterialTheme.typography.titleSmall,
        color = palette.textPrimary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AwaazThemeMode.entries.forEach { mode ->
          val active = mode == selectedMode
          val modeIcon = when (mode) {
            AwaazThemeMode.LIGHT -> Icons.Rounded.LightMode
            AwaazThemeMode.DARK -> Icons.Rounded.DarkMode
          }
          Surface(
            onClick = { onSelectMode(mode) },
            shape = RoundedCornerShape(18.dp),
            color = if (active) palette.softTint else palette.card,
            border = BorderStroke(
              width = if (active) 2.dp else 1.dp,
              color = if (active) palette.primary else palette.border,
            ),
            shadowElevation = if (active) 2.dp else 0.dp,
            modifier = Modifier
              .weight(1f)
              .testTag("theme_mode_${mode.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              // Dual-tone VIP preview swatch
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(mode.previewBg)
                  .border(1.5.dp, mode.previewAccent, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = modeIcon,
                  contentDescription = mode.title,
                  tint = mode.previewAccent,
                  modifier = Modifier.size(19.dp),
                )
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = mode.title,
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                  ),
                  color = palette.textPrimary,
                  maxLines = 1,
                )
                Text(
                  text = mode.subtitle,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                  color = palette.textSecondary,
                  maxLines = 1,
                )
              }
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
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.primary,
          contentColor = palette.onPrimary,
        ),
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
  onOpenLostAndFound: () -> Unit,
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
        icon = Icons.Rounded.Backpack,
        iconTint = palette.liveRed,
        title = "Lost & Found Desk Updated",
        subtitle = "Found Beige Tote Bag near Science Block Room 204",
        time = "35m ago",
        onClick = {
          onMarkAllRead()
          onOpenLostAndFound()
        },
      )
      NotificationRowCard(
        icon = Icons.Rounded.VolunteerActivism,
        iconTint = palette.onlineGreen,
        title = "Semester Fee & Thalassemia Aid Active",
        subtitle = "Verified campus welfare drives open for student support",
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
        subtitle = "24 pages with solved diagrams • Study Notes Exchange",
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
          .background(iconTint.copy(alpha = 0.14f)),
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
            text = current.topic,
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
