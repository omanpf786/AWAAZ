package com.example.ui.sheets

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AwaazPostEntity
import com.example.data.FeatureType
import com.example.data.PostCommentEntity
import com.example.ui.components.AvatarImage
import com.example.ui.theme.LocalAwaazPalette
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
  defaultPrivate: Boolean,
  defaultAllowReviews: Boolean,
  initialFeature: FeatureType = FeatureType.COMMUNITY,
  initialIssueCategory: String = "",
  onDismiss: () -> Unit,
  onPublish: (
    featureType: FeatureType,
    topicTag: String,
    issueCategory: String,
    title: String,
    body: String,
    imageUri: String?,
    videoUri: String?,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    locationLabel: String,
    contactInfo: String,
    targetAmount: Int,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedFeature by remember { mutableStateOf(initialFeature) }
  var selectedTopic by remember { mutableStateOf("Campus Life") }
  var issueCategory by remember {
    mutableStateOf(
      initialIssueCategory.ifBlank {
        when (initialFeature) {
          FeatureType.LOST_FOUND -> "Lost"
          FeatureType.HELP -> "Academic Help"
          else -> ""
        }
      }
    )
  }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var locationLabel by remember { mutableStateOf("") }
  var contactInfo by remember { mutableStateOf("") }
  var targetAmountText by remember { mutableStateOf("25000") }
  var selectedImageUri by remember { mutableStateOf<String?>(null) }
  var selectedVideoUri by remember { mutableStateOf<String?>(null) }
  var isPrivate by remember { mutableStateOf(defaultPrivate || initialIssueCategory.contains("Confidential", true)) }
  var allowComments by remember { mutableStateOf(true) }
  var allowReviews by remember { mutableStateOf(defaultAllowReviews) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      selectedImageUri = uri.toString()
    }
  }

  val videoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      selectedVideoUri = uri.toString()
    }
  }

  val features = listOf(
    FeatureType.COMMUNITY,
    FeatureType.LOST_FOUND,
    FeatureType.HELP,
    FeatureType.FUNDRAISING,
    FeatureType.NOTES,
  )
  val topics = listOf("Campus Life", "Studies", "Anxiety", "Stress", "Family", "Safety")
  val lostCategories = listOf("Lost", "Found")
  val helpCategories = listOf("Academic Help", "Campus Safety", "Hostel & Facility", "Confidential Report", "Financial Aid", "Tech Support")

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
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (selectedFeature == FeatureType.HELP) "Report Issue or Ask Help" else "Create Awaaz Post",
        style = MaterialTheme.typography.headlineSmall,
        color = palette.textPrimary,
      )

      Text(
        text = "1. Choose Category",
        style = MaterialTheme.typography.labelLarge,
        color = palette.primary,
      )
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        features.forEach { feature ->
          FilterChip(
            selected = selectedFeature == feature,
            onClick = {
              selectedFeature = feature
              issueCategory = when (feature) {
                FeatureType.LOST_FOUND -> "Lost"
                FeatureType.HELP -> "Academic Help"
                else -> ""
              }
            },
            label = { Text(feature.badge) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = palette.primary,
              selectedLabelColor = palette.onPrimary,
            ),
          )
        }
      }

      if (selectedFeature == FeatureType.LOST_FOUND) {
        Text(
          text = "2. Item Status",
          style = MaterialTheme.typography.labelLarge,
          color = palette.primary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          lostCategories.forEach { cat ->
            FilterChip(
              selected = issueCategory == cat,
              onClick = { issueCategory = cat },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }
      } else if (selectedFeature == FeatureType.HELP) {
        Text(
          text = "2. Issue / Help Type",
          style = MaterialTheme.typography.labelLarge,
          color = palette.primary,
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          helpCategories.forEach { cat ->
            FilterChip(
              selected = issueCategory == cat,
              onClick = {
                issueCategory = cat
                if (cat.contains("Confidential", true)) isPrivate = true
              },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }
      } else {
        Text(
          text = "2. Topic Tag",
          style = MaterialTheme.typography.labelLarge,
          color = palette.primary,
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          topics.forEach { topic ->
            FilterChip(
              selected = selectedTopic == topic,
              onClick = { selectedTopic = topic },
              label = { Text(topic) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Headline / Title") },
        placeholder = { Text("Share clearly so fellow students can help...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_post_title"),
      )

      OutlinedTextField(
        value = body,
        onValueChange = { body = it },
        label = { Text("Details & Description") },
        placeholder = { Text("Write your experience, issue details, notes info, or lost item clues...") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_post_body"),
      )

      if (selectedFeature == FeatureType.LOST_FOUND || selectedFeature == FeatureType.FOOD_SHOP ||
        selectedFeature == FeatureType.NOTES || selectedFeature == FeatureType.HELP
      ) {
        OutlinedTextField(
          value = locationLabel,
          onValueChange = { locationLabel = it },
          label = { Text("Campus Location / Dept") },
          placeholder = { Text("e.g., Central Library Gate 2 or Hostel Block B") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      if (selectedFeature == FeatureType.FUNDRAISING) {
        OutlinedTextField(
          value = targetAmountText,
          onValueChange = { targetAmountText = it.filter(Char::isDigit) },
          label = { Text("Fundraising Goal (PKR)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      if (selectedFeature == FeatureType.FOOD_SHOP) {
        OutlinedTextField(
          value = contactInfo,
          onValueChange = { contactInfo = it },
          label = { Text("Student Discount & Commission Info") },
          placeholder = { Text("e.g., 10% Student Off • 5% Aid Commission") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Pick Photo", tint = palette.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (selectedImageUri == null) "Add Photo" else "Photo Ready", color = palette.primary)
        }
        OutlinedButton(
          onClick = {
            videoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.VideoLibrary, contentDescription = "Pick Video", tint = palette.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (selectedVideoUri == null) "Add Video" else "Video Ready", color = palette.primary)
        }
        if (selectedImageUri != null) {
          AvatarImage(
            avatarKey = "ayesha",
            imageUri = selectedImageUri,
            contentDescription = "Selected Post Photo",
            modifier = Modifier
              .size(46.dp)
              .clip(RoundedCornerShape(10.dp)),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Post Privacy & Review Settings",
            style = MaterialTheme.typography.titleSmall,
            color = palette.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                imageVector = if (isPrivate) Icons.Rounded.Lock else Icons.Rounded.Public,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(18.dp),
              )
              Column {
                Text("Private Post (Only You)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
                Text("Visible only in your Private Vault", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              }
            }
            Switch(
              checked = isPrivate,
              onCheckedChange = { isPrivate = it },
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Allow Comments", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Switch(
              checked = allowComments,
              onCheckedChange = { allowComments = it },
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Allow Star Reviews", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Switch(
              checked = allowReviews,
              onCheckedChange = { allowReviews = it },
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
            )
          }
        }
      }

      Button(
        onClick = {
          if (title.isNotBlank() && body.isNotBlank()) {
            onPublish(
              selectedFeature,
              selectedTopic,
              issueCategory,
              title,
              body,
              selectedImageUri,
              selectedVideoUri,
              isPrivate,
              allowComments,
              allowReviews,
              locationLabel,
              contactInfo,
              targetAmountText.toIntOrNull() ?: 0,
            )
          }
        },
        enabled = title.isNotBlank() && body.isNotBlank(),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.primary,
          contentColor = palette.onPrimary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("publish_post_button"),
      ) {
        Text("Publish to Awaaz", style = MaterialTheme.typography.titleSmall)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePollSheet(
  onDismiss: () -> Unit,
  onPublishPoll: (question: String, topicTag: String, options: List<String>) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var question by remember { mutableStateOf("") }
  var topic by remember { mutableStateOf("Campus Life") }
  val options = remember { mutableStateListOf("", "") }
  val topics = listOf("Campus Life", "Studies", "Benefits", "Events")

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
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("Create Campus Poll", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)

      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        topics.forEach { t ->
          FilterChip(
            selected = topic == t,
            onClick = { topic = t },
            label = { Text(t) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = palette.primary,
              selectedLabelColor = palette.onPrimary,
            ),
          )
        }
      }

      OutlinedTextField(
        value = question,
        onValueChange = { question = it },
        label = { Text("Poll Question") },
        placeholder = { Text("e.g., Best study hour for group revision?") },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_poll_question"),
      )

      options.forEachIndexed { idx, value ->
        OutlinedTextField(
          value = value,
          onValueChange = { options[idx] = it },
          label = { Text("Option ${idx + 1}") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("create_poll_option_$idx"),
        )
      }

      if (options.size < 4) {
        OutlinedButton(
          onClick = { options.add("") },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, palette.border),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Another Option", color = palette.primary)
        }
      }

      val validOptions = options.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
      Button(
        onClick = {
          if (question.isNotBlank() && validOptions.size >= 2) {
            onPublishPoll(question, topic, validOptions)
          }
        },
        enabled = question.isNotBlank() && validOptions.size >= 2,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.primary,
          contentColor = palette.onPrimary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("publish_poll_button"),
      ) {
        Text("Publish Poll", style = MaterialTheme.typography.titleSmall)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailAndReviewSheet(
  post: AwaazPostEntity,
  comments: List<PostCommentEntity>,
  onDismiss: () -> Unit,
  onAuthorClick: () -> Unit = {},
  onToggleLike: () -> Unit,
  onAddCommentOrReview: (text: String, rating: Int, isReview: Boolean) -> Unit,
  onContributeFundraiser: (Int) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var commentText by remember { mutableStateOf("") }
  var isReviewMode by remember { mutableStateOf(post.allowReviews) }
  var starRating by remember { mutableIntStateOf(5) }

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
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onAuthorClick)
            .padding(vertical = 2.dp),
        ) {
          AvatarImage(
            avatarKey = post.authorAvatarKey,
            contentDescription = post.authorName,
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape),
          )
          Column {
            Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(
              text = "${post.featureEnum.badge} • ${post.issueCategory.ifBlank { post.topicTag }}",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
        if (post.ratingCount > 0) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.softTint,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.gold, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = String.format(Locale.US, "%.1f (%d)", post.averageRating, post.ratingCount),
                style = MaterialTheme.typography.labelMedium,
                color = palette.primary,
              )
            }
          }
        }
      }

      Text(post.title, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
      Text(post.body, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)

      if (post.imageUri != null) {
        AvatarImage(
          avatarKey = post.authorAvatarKey,
          imageUri = post.imageUri,
          contentDescription = post.title,
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(18.dp)),
        )
      }

      if (!post.videoUri.isNullOrBlank()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black),
        ) {
          AndroidView(
            factory = { ctx ->
              VideoView(ctx).apply {
                val controller = MediaController(ctx)
                controller.setAnchorView(this)
                setMediaController(controller)
                setVideoURI(Uri.parse(post.videoUri))
                setOnPreparedListener { start() }
              }
            },
            modifier = Modifier.fillMaxWidth().height(220.dp),
          )
        }
      }

      if (post.featureEnum == FeatureType.FUNDRAISING && post.targetAmount > 0) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "PKR ${post.raisedAmount} raised of PKR ${post.targetAmount}",
              style = MaterialTheme.typography.titleSmall,
              color = palette.primary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(500, 1000, 2500).forEach { amt ->
                Button(
                  onClick = { onContributeFundraiser(amt) },
                  shape = RoundedCornerShape(20.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                  ),
                  modifier = Modifier.weight(1f),
                ) {
                  Text("+PKR $amt", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      HorizontalDivider(color = palette.border)

      if (post.allowComments || post.allowReviews) {
        Text(
          text = "Comments & Reviews (${comments.size})",
          style = MaterialTheme.typography.titleMedium,
          color = palette.textPrimary,
        )

        if (post.allowReviews && post.allowComments) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !isReviewMode,
              onClick = { isReviewMode = false },
              label = { Text("Comment") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
            FilterChip(
              selected = isReviewMode,
              onClick = { isReviewMode = true },
              label = { Text("Leave Star Review") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }

        if (isReviewMode && post.allowReviews) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Rating:", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            (1..5).forEach { star ->
              IconButton(onClick = { starRating = star }, modifier = Modifier.size(36.dp)) {
                Icon(
                  imageVector = if (star <= starRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                  contentDescription = "$star stars",
                  tint = palette.gold,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = commentText,
            onValueChange = { commentText = it },
            placeholder = { Text(if (isReviewMode) "Write a helpful review..." else "Write a supportive comment...") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("comment_input"),
          )
          Button(
            onClick = {
              onAddCommentOrReview(commentText, if (isReviewMode) starRating else 0, isReviewMode)
              commentText = ""
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.primary,
              contentColor = palette.onPrimary,
            ),
            modifier = Modifier.height(52.dp).testTag("submit_comment_button"),
          ) {
            Text("Post")
          }
        }
      } else {
        Text(
          text = "Comments and reviews are disabled in this post's settings.",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }

      comments.forEach { comment ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AvatarImage(
              avatarKey = comment.authorAvatarKey,
              contentDescription = comment.authorName,
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(comment.authorName, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                if (comment.isReview && comment.rating > 0) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("${comment.rating}.0 Review", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                  }
                }
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostSettingsSheet(
  post: AwaazPostEntity,
  onDismiss: () -> Unit,
  onSaveSettings: (isPrivate: Boolean, allowComments: Boolean, allowReviews: Boolean) -> Unit,
  onDeletePost: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var isPrivate by remember { mutableStateOf(post.isPrivate) }
  var allowComments by remember { mutableStateOf(post.allowComments) }
  var allowReviews by remember { mutableStateOf(post.allowReviews) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("Post Settings", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
      Text("Manage visibility and feedback permissions for your post.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Private Post (Visible only to you)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Switch(
          checked = isPrivate,
          onCheckedChange = { isPrivate = it },
          colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Allow Comments", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Switch(
          checked = allowComments,
          onCheckedChange = { allowComments = it },
          colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Allow Star Reviews", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Switch(
          checked = allowReviews,
          onCheckedChange = { allowReviews = it },
          colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onDeletePost,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, palette.liveRed),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.liveRed)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Delete", color = palette.liveRed)
        }
        Button(
          onClick = { onSaveSettings(isPrivate, allowComments, allowReviews) },
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Save")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosSupportSheet(
  onDismiss: () -> Unit,
  onStartBreathing: () -> Unit,
  onReportConfidentialIssue: () -> Unit,
  onOpenCustomerHelpline: () -> Unit,
  onOpenHelpDesk: () -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (palette.isDark) palette.pill else palette.primaryDark,
        border = if (palette.isDark) BorderStroke(1.dp, palette.border) else null,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "You are safe here.",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Quick calm breathing, Customer Helpline 🎧, confidential reporting, and campus help desk tools are ready anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      }

      SosActionCard(
        icon = Icons.Rounded.HeadsetMic,
        title = "Customer Helpline & AI Support 🎧",
        subtitle = "Instant app auto-help or escalate special issues to our human assistant",
        accentColor = palette.verifiedBlue,
        testTag = "sos_customer_helpline_button",
        onClick = onOpenCustomerHelpline,
      )
      SosActionCard(
        icon = Icons.Rounded.Air,
        title = "1-Minute Guided Breathing",
        subtitle = "Slow inhale & exhale reset on Home (one session at a time)",
        accentColor = palette.onlineGreen,
        testTag = "sos_breathing_button",
        onClick = onStartBreathing,
      )
      SosActionCard(
        icon = Icons.Rounded.ReportProblem,
        title = "Report Confidential / Urgent Issue",
        subtitle = "Log a private safety, hostel, or academic support request",
        accentColor = palette.liveRed,
        testTag = "sos_confidential_report_button",
        onClick = onReportConfidentialIssue,
      )
      SosActionCard(
        icon = Icons.Rounded.SupportAgent,
        title = "Open Help & Lost Desk",
        subtitle = "Browse Lost & Found items or post a campus help card",
        accentColor = palette.primary,
        testTag = "sos_help_desk_button",
        onClick = onOpenHelpDesk,
      )

      Surface(
        onClick = onOpenCustomerHelpline,
        shape = RoundedCornerShape(16.dp),
        color = palette.softTint,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.primary)
          Text(
            text = "Campus Welfare Helpline: Student Center Room 102 • Tap to chat with support",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun SosActionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color,
  testTag: String = "",
  onClick: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    modifier = Modifier
      .fillMaxWidth()
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentColor)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
      }
    }
  }
}
