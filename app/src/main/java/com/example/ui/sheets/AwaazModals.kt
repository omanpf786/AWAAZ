package com.example.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import com.example.data.FeatureType
import com.example.data.PostCommentEntity
import com.example.ui.components.AvatarImage
import com.example.ui.theme.AwaazBorderWarm
import com.example.ui.theme.AwaazCardBg
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazLiveRed
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazPillSurface
import com.example.ui.theme.AwaazSoftRose
import com.example.ui.theme.AwaazTextPrimary
import com.example.ui.theme.AwaazTextSecondary
import com.example.ui.theme.AwaazWarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
  defaultPrivate: Boolean,
  defaultAllowReviews: Boolean,
  initialFeature: FeatureType = FeatureType.COMMUNITY,
  onDismiss: () -> Unit,
  onPublish: (
    featureType: FeatureType,
    topicTag: String,
    moodTag: String,
    title: String,
    body: String,
    imageUri: String?,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    locationLabel: String,
    contactInfo: String,
    targetAmount: Int,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedFeature by remember { mutableStateOf(initialFeature) }
  var selectedTopic by remember { mutableStateOf("Anxiety") }
  var selectedMood by remember { mutableStateOf("Calm") }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var locationLabel by remember { mutableStateOf("") }
  var contactInfo by remember { mutableStateOf("") }
  var targetAmountText by remember { mutableStateOf("25000") }
  var selectedImageUri by remember { mutableStateOf<String?>(null) }
  var isPrivate by remember { mutableStateOf(defaultPrivate) }
  var allowComments by remember { mutableStateOf(true) }
  var allowReviews by remember { mutableStateOf(defaultAllowReviews) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      selectedImageUri = uri.toString()
    }
  }

  val features = listOf(
    FeatureType.COMMUNITY,
    FeatureType.LOST_FOUND,
    FeatureType.HELP,
    FeatureType.FUNDRAISING,
    FeatureType.NOTES,
    FeatureType.FOOD_SHOP,
  )
  val topics = listOf("Anxiety", "Stress", "Studies", "Family", "Lost", "Campus Life")
  val moods = listOf("Calm", "Anxious", "Stressed", "Motivated", "Grateful", "Need Support")

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = AwaazCreamBg,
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
        text = "Create Awaaz Post",
        style = MaterialTheme.typography.headlineSmall,
        color = AwaazTextPrimary,
      )

      Text(
        text = "1. Choose Category",
        style = MaterialTheme.typography.labelLarge,
        color = AwaazEspresso,
      )
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        features.forEach { feature ->
          FilterChip(
            selected = selectedFeature == feature,
            onClick = { selectedFeature = feature },
            label = { Text(feature.badge) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = AwaazEspresso,
              selectedLabelColor = Color.White,
            ),
          )
        }
      }

      Text(
        text = "2. Mood Question: How are you feeling right now?",
        style = MaterialTheme.typography.labelLarge,
        color = AwaazEspresso,
      )
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        moods.forEach { mood ->
          FilterChip(
            selected = selectedMood == mood,
            onClick = { selectedMood = mood },
            label = { Text(mood) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = AwaazEspresso,
              selectedLabelColor = Color.White,
            ),
          )
        }
      }

      Text(
        text = "3. Topic Tag",
        style = MaterialTheme.typography.labelLarge,
        color = AwaazEspresso,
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
              selectedContainerColor = AwaazEspresso,
              selectedLabelColor = Color.White,
            ),
          )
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
        label = { Text("Details & Story") },
        placeholder = { Text("Write your experience, notes info, or lost item details...") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_post_body"),
      )

      if (selectedFeature == FeatureType.LOST_FOUND || selectedFeature == FeatureType.FOOD_SHOP || selectedFeature == FeatureType.NOTES) {
        OutlinedTextField(
          value = locationLabel,
          onValueChange = { locationLabel = it },
          label = { Text("Campus Location / Dept") },
          placeholder = { Text("e.g., Central Library Gate 2 or CS Block") },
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

      // Picture Attachment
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
          border = BorderStroke(1.dp, AwaazBorderWarm),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Pick Photo")
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (selectedImageUri == null) "Add Photo" else "Change Photo")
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

      // Post Settings Panel (Private, Comments, Reviews)
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = AwaazCardBg,
        border = BorderStroke(1.dp, AwaazBorderWarm),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Post Privacy & Review Settings",
            style = MaterialTheme.typography.titleSmall,
            color = AwaazEspresso,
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
                tint = AwaazEspresso,
                modifier = Modifier.size(18.dp),
              )
              Column {
                Text("Private Post (Only Me)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                Text("Saved in your Private Vault", style = MaterialTheme.typography.bodySmall, color = AwaazTextSecondary)
              }
            }
            Switch(
              checked = isPrivate,
              onCheckedChange = { isPrivate = it },
              colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Allow Comments", style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = allowComments,
              onCheckedChange = { allowComments = it },
              colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Allow Star Reviews", style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = allowReviews,
              onCheckedChange = { allowReviews = it },
              colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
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
              selectedMood,
              title,
              body,
              selectedImageUri,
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
        colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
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
fun PostDetailAndReviewSheet(
  post: AwaazPostEntity,
  comments: List<PostCommentEntity>,
  onDismiss: () -> Unit,
  onToggleLike: () -> Unit,
  onAddCommentOrReview: (text: String, rating: Int, isReview: Boolean) -> Unit,
  onContributeFundraiser: (Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var commentText by remember { mutableStateOf("") }
  var isReviewMode by remember { mutableStateOf(post.allowReviews) }
  var starRating by remember { mutableIntStateOf(5) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = AwaazCreamBg,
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
        AvatarImage(
          avatarKey = post.authorAvatarKey,
          contentDescription = post.authorName,
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(post.authorName, style = MaterialTheme.typography.titleMedium)
          Text(
            text = "${post.featureEnum.badge} • Mood: ${post.moodTag}",
            style = MaterialTheme.typography.bodySmall,
            color = AwaazTextSecondary,
          )
        }
        if (post.ratingCount > 0) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AwaazSoftRose,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Star, contentDescription = null, tint = AwaazWarmGold, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = String.format("%.1f (%d)", post.averageRating, post.ratingCount),
                style = MaterialTheme.typography.labelMedium,
                color = AwaazEspresso,
              )
            }
          }
        }
      }

      Text(post.title, style = MaterialTheme.typography.headlineSmall, color = AwaazTextPrimary)
      Text(post.body, style = MaterialTheme.typography.bodyLarge, color = AwaazTextPrimary)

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

      if (post.featureEnum == FeatureType.FUNDRAISING && post.targetAmount > 0) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = AwaazCardBg,
          border = BorderStroke(1.dp, AwaazBorderWarm),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "PKR ${post.raisedAmount} raised of PKR ${post.targetAmount}",
              style = MaterialTheme.typography.titleSmall,
              color = AwaazEspresso,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(500, 1000, 2500).forEach { amt ->
                Button(
                  onClick = { onContributeFundraiser(amt) },
                  shape = RoundedCornerShape(20.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
                  modifier = Modifier.weight(1f),
                ) {
                  Text("+PKR $amt", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      HorizontalDivider(color = AwaazBorderWarm)

      if (post.allowComments || post.allowReviews) {
        Text(
          text = "Comments & Reviews (${comments.size})",
          style = MaterialTheme.typography.titleMedium,
          color = AwaazTextPrimary,
        )

        if (post.allowReviews && post.allowComments) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !isReviewMode,
              onClick = { isReviewMode = false },
              label = { Text("Comment") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = AwaazEspresso,
                selectedLabelColor = Color.White,
              ),
            )
            FilterChip(
              selected = isReviewMode,
              onClick = { isReviewMode = true },
              label = { Text("Leave Star Review") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = AwaazEspresso,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }

        if (isReviewMode && post.allowReviews) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Rating:", style = MaterialTheme.typography.labelLarge, color = AwaazTextSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            (1..5).forEach { star ->
              IconButton(onClick = { starRating = star }, modifier = Modifier.size(36.dp)) {
                Icon(
                  imageVector = if (star <= starRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                  contentDescription = "$star stars",
                  tint = AwaazWarmGold,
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
            colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
            modifier = Modifier.height(52.dp).testTag("submit_comment_button"),
          ) {
            Text("Post")
          }
        }
      } else {
        Text(
          text = "Comments and reviews are disabled in this post's settings.",
          style = MaterialTheme.typography.bodySmall,
          color = AwaazTextSecondary,
        )
      }

      comments.forEach { comment ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AwaazCardBg,
          border = BorderStroke(1.dp, AwaazBorderWarm),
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
                Text(comment.authorName, style = MaterialTheme.typography.titleSmall)
                if (comment.isReview && comment.rating > 0) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = AwaazWarmGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("${comment.rating}.0 Review", style = MaterialTheme.typography.labelSmall, color = AwaazEspresso)
                  }
                }
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = AwaazTextPrimary)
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
  onSaveSettings: (isPrivate: Boolean, allowComments: Boolean, allowReviews: Boolean, moodTag: String) -> Unit,
  onDeletePost: () -> Unit,
) {
  var isPrivate by remember { mutableStateOf(post.isPrivate) }
  var allowComments by remember { mutableStateOf(post.allowComments) }
  var allowReviews by remember { mutableStateOf(post.allowReviews) }
  var moodTag by remember { mutableStateOf(post.moodTag) }
  val moods = listOf("Calm", "Anxious", "Stressed", "Motivated", "Grateful", "Need Support")

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AwaazCreamBg,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("Post Settings", style = MaterialTheme.typography.headlineSmall, color = AwaazTextPrimary)
      Text("Customize visibility, mood tag, and feedback controls.", style = MaterialTheme.typography.bodyMedium, color = AwaazTextSecondary)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Private Post (Visible only to you)", style = MaterialTheme.typography.titleSmall)
        Switch(
          checked = isPrivate,
          onCheckedChange = { isPrivate = it },
          colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Allow Comments", style = MaterialTheme.typography.titleSmall)
        Switch(
          checked = allowComments,
          onCheckedChange = { allowComments = it },
          colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Allow Star Reviews", style = MaterialTheme.typography.titleSmall)
        Switch(
          checked = allowReviews,
          onCheckedChange = { allowReviews = it },
          colors = SwitchDefaults.colors(checkedTrackColor = AwaazEspresso),
        )
      }

      Text("Mood Tag", style = MaterialTheme.typography.labelLarge, color = AwaazEspresso)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        moods.forEach { mood ->
          FilterChip(
            selected = moodTag == mood,
            onClick = { moodTag = mood },
            label = { Text(mood) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = AwaazEspresso,
              selectedLabelColor = Color.White,
            ),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onDeletePost,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, AwaazLiveRed),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AwaazLiveRed)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Delete", color = AwaazLiveRed)
        }
        Button(
          onClick = { onSaveSettings(isPrivate, allowComments, allowReviews, moodTag) },
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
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
  onJoinVoiceRoom: () -> Unit,
  onStartBreathing: () -> Unit,
  onPostHelpRequest: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AwaazCreamBg,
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
        color = AwaazEspresso,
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
            text = "Immediate peer support, calm breathing, and campus safety resources are ready 24/7.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      }

      SosActionCard(
        icon = Icons.Rounded.Mic,
        title = "Talk Now — Live Peer Support Room",
        subtitle = "87 students listening & supporting right now",
        accentColor = AwaazLiveRed,
        onClick = onJoinVoiceRoom,
      )
      SosActionCard(
        icon = Icons.Rounded.Air,
        title = "1-Minute Guided Breathing",
        subtitle = "Slow inhale & exhale exercise to calm panic or stress",
        accentColor = AwaazOnlineGreen,
        onClick = onStartBreathing,
      )
      SosActionCard(
        icon = Icons.Rounded.Call,
        title = "Request Help & Campus Safety Desk",
        subtitle = "Post an urgent help card or reach campus welfare desk",
        accentColor = AwaazEspresso,
        onClick = onPostHelpRequest,
      )
    }
  }
}

@Composable
private fun SosActionCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = AwaazCardBg,
    border = BorderStroke(1.dp, AwaazBorderWarm),
    modifier = Modifier.fillMaxWidth(),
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
          .background(accentColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentColor)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = AwaazTextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AwaazTextSecondary)
      }
    }
  }
}
