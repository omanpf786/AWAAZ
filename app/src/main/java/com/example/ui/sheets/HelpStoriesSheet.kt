package com.example.ui.sheets

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.HelpStoryEntity
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.LocalAwaazPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpStoriesSheet(
  stories: List<HelpStoryEntity>,
  onToggleLike: (Long) -> Unit,
  onShareStory: (Long) -> Unit,
  onUploadStory: (
    title: String,
    caption: String,
    category: String,
    videoUri: String?,
    thumbnailUri: String?,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedCategory by remember { mutableStateOf("All") }
  var playingStoryId by remember { mutableStateOf<Long?>(null) }
  var showUploadDialog by remember { mutableStateOf(false) }

  val categories = listOf(
    "All",
    "Paid Student Fee",
    "Books Gifted",
    "Meal & Care Aid",
    "Blood & Medical",
  )

  val visibleStories = remember(stories, selectedCategory) {
    if (selectedCategory == "All") stories
    else stories.filter { it.category.equals(selectedCategory, ignoreCase = true) }
  }

  val activeStory = remember(stories, playingStoryId) {
    playingStoryId?.let { id -> stories.firstOrNull { it.id == id } }
  }

  val shareStoryIntent: (HelpStoryEntity) -> Unit = { story ->
    onShareStory(story.id)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "AWAAZ Help Story: ${story.title}")
      putExtra(
        Intent.EXTRA_TEXT,
        "${story.title}\n\n${story.storyCaption}\n\nShared from AWAAZ Safe Student Community",
      )
    }
    runCatching {
      context.startActivity(Intent.createChooser(shareIntent, "Share Help Story"))
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          BrandHeavyText(
            text = "Help Stories",
            color = palette.textPrimary,
            fontSize = 22.sp,
          )
          Text(
            text = "Short kindness clips of students helping students",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Button(
          onClick = { showUploadDialog = true },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.testTag("help_stories_upload_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Share Video", style = MaterialTheme.typography.labelLarge)
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        categories.forEach { cat ->
          val active = selectedCategory == cat
          Surface(
            onClick = { selectedCategory = cat },
            shape = RoundedCornerShape(14.dp),
            color = if (active) palette.primary else palette.card,
            border = if (active) null else BorderStroke(1.dp, palette.border),
          ) {
            Text(
              text = cat,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (active) palette.onPrimary else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .height(500.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (visibleStories.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = palette.card,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(34.dp))
                Text("No help stories in this category yet", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text("Tap Share Video above to inspire classmates.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              }
            }
          }
        } else {
          items(visibleStories, key = { it.id }) { story ->
            HelpStoryCard(
              story = story,
              onWatch = { playingStoryId = story.id },
              onToggleLike = { onToggleLike(story.id) },
              onShare = { shareStoryIntent(story) },
            )
          }
        }
      }
    }
  }

  if (activeStory != null) {
    HelpStoryPlayerDialog(
      story = activeStory,
      onToggleLike = { onToggleLike(activeStory.id) },
      onShare = { shareStoryIntent(activeStory) },
      onDismiss = { playingStoryId = null },
    )
  }

  if (showUploadDialog) {
    UploadHelpStoryDialog(
      onDismiss = { showUploadDialog = false },
      onUpload = { title, caption, category, videoUri, thumbUri ->
        onUploadStory(title, caption, category, videoUri, thumbUri)
        showUploadDialog = false
      },
    )
  }
}

@Composable
private fun HelpStoryCard(
  story: HelpStoryEntity,
  onWatch: () -> Unit,
  onToggleLike: () -> Unit,
  onShare: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onWatch,
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 2.dp,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("help_story_card_${story.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(190.dp),
      ) {
        AvatarImage(
          avatarKey = story.authorAvatarKey,
          imageUri = story.thumbnailUri,
          contentDescription = story.title,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.16f),
                0.5f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.84f),
              )
            )
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = palette.primary,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
        ) {
          Text(
            text = story.category,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.onPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.Black.copy(alpha = 0.65f),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(12.dp),
        ) {
          Text(
            text = story.durationLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        Surface(
          onClick = onWatch,
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.92f),
          shadowElevation = 4.dp,
          modifier = Modifier
            .align(Alignment.Center)
            .size(54.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = "Play help story",
              tint = palette.primaryDark,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = story.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "by ${story.authorName}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f),
          )
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = story.storyCaption,
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textPrimary,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              onClick = onToggleLike,
              shape = RoundedCornerShape(12.dp),
              color = if (story.isLiked) palette.liveRed.copy(alpha = 0.14f) else palette.pill,
              border = BorderStroke(1.dp, if (story.isLiked) palette.liveRed else palette.border),
              modifier = Modifier.testTag("story_like_${story.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = if (story.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                  contentDescription = "Like story",
                  tint = if (story.isLiked) palette.liveRed else palette.textSecondary,
                  modifier = Modifier.size(17.dp),
                )
                Text(
                  text = "${story.likesCount}",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (story.isLiked) palette.liveRed else palette.textPrimary,
                )
              }
            }

            Surface(
              onClick = onShare,
              shape = RoundedCornerShape(12.dp),
              color = palette.pill,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier.testTag("story_share_${story.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Share,
                  contentDescription = "Share story",
                  tint = palette.primary,
                  modifier = Modifier.size(17.dp),
                )
                Text(
                  text = "Share (${story.sharesCount})",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                )
              }
            }
          }

          Surface(
            onClick = onWatch,
            shape = RoundedCornerShape(12.dp),
            color = palette.softTint,
          ) {
            Text(
              text = if (story.videoUri != null) "Play Clip" else "Watch Story",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HelpStoryPlayerDialog(
  story: HelpStoryEntity,
  onToggleLike: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  BackHandler { onDismiss() }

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
      if (!story.videoUri.isNullOrBlank()) {
        AndroidView(
          factory = { ctx ->
            VideoView(ctx).apply {
              val controller = MediaController(ctx)
              controller.setAnchorView(this)
              setMediaController(controller)
              setVideoURI(Uri.parse(story.videoUri))
              setOnPreparedListener { mp ->
                mp.isLooping = true
                start()
              }
            }
          },
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        AvatarImage(
          avatarKey = story.authorAvatarKey,
          imageUri = story.thumbnailUri,
          contentDescription = story.title,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.55f),
                0.45f to Color.Black.copy(alpha = 0.15f),
                1.0f to Color.Black.copy(alpha = 0.9f),
              )
            )
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter)
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AvatarImage(
            avatarKey = story.authorAvatarKey,
            contentDescription = story.authorName,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .border(1.5.dp, Color.White, CircleShape),
          )
          Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(story.authorName, style = MaterialTheme.typography.titleSmall, color = Color.White)
              Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.verifiedBlue, modifier = Modifier.size(14.dp))
            }
            Text(story.category, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
          }
        }

        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close story player", tint = Color.White)
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = story.title,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
          color = Color.White,
        )
        Text(
          text = story.storyCaption,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.9f),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            onClick = onToggleLike,
            shape = RoundedCornerShape(14.dp),
            color = if (story.isLiked) palette.liveRed else Color.White.copy(alpha = 0.2f),
            modifier = Modifier.weight(1f),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 11.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (story.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Like story",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Like (${story.likesCount})", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
          }

          Surface(
            onClick = onShare,
            shape = RoundedCornerShape(14.dp),
            color = palette.primary,
            modifier = Modifier.weight(1f),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 11.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = "Share story",
                tint = palette.onPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Share (${story.sharesCount})", color = palette.onPrimary, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UploadHelpStoryDialog(
  onDismiss: () -> Unit,
  onUpload: (
    title: String,
    caption: String,
    category: String,
    videoUri: String?,
    thumbnailUri: String?,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  BackHandler { onDismiss() }

  var title by remember { mutableStateOf("") }
  var caption by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Paid Student Fee") }
  var videoUri by remember { mutableStateOf<String?>(null) }
  var thumbUri by remember { mutableStateOf<String?>(null) }

  val videoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) videoUri = uri.toString()
  }

  val thumbPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) thumbUri = uri.toString()
  }

  val categories = listOf("Paid Student Fee", "Books Gifted", "Meal & Care Aid", "Blood & Medical")

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.background,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BrandHeavyText(
            text = "Share Help Story",
            color = palette.textPrimary,
            fontSize = 20.sp,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textSecondary)
          }
        }

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Story Title") },
          placeholder = { Text("e.g., Helped classmate with exam fee & books") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = caption,
          onValueChange = { caption = it },
          label = { Text("What happened?") },
          placeholder = { Text("Share how students supported one another...") },
          minLines = 3,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = if (videoUri != null) Icons.Rounded.CheckCircle else Icons.Rounded.VideoLibrary,
              contentDescription = "Pick Video",
              tint = palette.primary,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(if (videoUri != null) "Video Ready" else "Pick Video", color = palette.primary, maxLines = 1)
          }

          OutlinedButton(
            onClick = {
              thumbPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddPhotoAlternate,
              contentDescription = "Pick Cover",
              tint = palette.primary,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(if (thumbUri != null) "Cover Ready" else "Cover Photo", color = palette.primary, maxLines = 1)
          }
        }

        Button(
          onClick = {
            if (title.isNotBlank() && caption.isNotBlank()) {
              onUpload(title, caption, category, videoUri, thumbUri)
            }
          },
          enabled = title.isNotBlank() && caption.isNotBlank(),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("submit_help_story_button"),
        ) {
          Text("Publish Help Story", style = MaterialTheme.typography.titleSmall)
        }
      }
    }
  }
}
