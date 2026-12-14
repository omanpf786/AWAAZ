package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.ui.AwaazUiState
import com.example.ui.PostReaction
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.screens.AwaazFeedPostCard
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun MyProfilePostsDialog(
  state: AwaazUiState,
  postReactions: Map<Long, PostReaction>,
  onDismiss: () -> Unit,
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit,
  onToggleBookmark: (Long) -> Unit,
  onToggleResolved: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onOpenPostSettings: (AwaazPostEntity) -> Unit,
  onContributeFundraiser: (Long, Int) -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val palette = LocalAwaazPalette.current
  var selectedSubTab by remember { mutableIntStateOf(0) }

  val myPosts = remember(state.posts, state.userProfile.userId, state.userProfile.displayName) {
    state.posts.filter { state.isOwnedByCurrentUser(it) }
  }
  val privatePosts = remember(myPosts) {
    myPosts.filter { it.isPrivate }
  }
  val savedPosts = remember(state.posts, state.userProfile.userId, state.userProfile.displayName) {
    state.posts.filter { it.isBookmarked && state.canViewPost(it) }
  }

  val displayedPosts = when (selectedSubTab) {
    1 -> privatePosts
    2 -> savedPosts
    else -> myPosts
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = palette.background,
      modifier = Modifier.fillMaxSize(),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("my_profile_posts_back"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Profile",
                tint = palette.textPrimary,
              )
            }
            BrandHeavyText(
              text = "${state.userProfile.displayName}'s Profile",
              color = palette.textPrimary,
              fontSize = 20.sp,
            )
          }
        }

        // Facebook / Instagram style Cover + Avatar Header
        item {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp),
          ) {
            Column {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(118.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_student_community),
                  contentDescription = "Profile Cover",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.6f),
                      )
                    )
                )
              }

              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .padding(bottom = 16.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp),
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  AvatarImage(
                    avatarKey = "ayesha",
                    imageUri = state.userProfile.photoUri,
                    contentDescription = state.userProfile.displayName,
                    modifier = Modifier
                      .size(76.dp)
                      .clip(CircleShape)
                      .border(3.dp, palette.gold, CircleShape),
                  )
                  Column(modifier = Modifier.padding(top = 28.dp)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text = state.userProfile.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                      )
                      Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified",
                        tint = palette.verifiedBlue,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                    Text(
                      text = state.userProfile.campusDepartment,
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                  ProfileCountPill(count = "${myPosts.size}", label = "All Posts")
                  ProfileCountPill(count = "${myPosts.count { state.isPublicApproved(it) }}", label = "Public")
                  ProfileCountPill(count = "${privatePosts.size}", label = "Private")
                  ProfileCountPill(count = "${savedPosts.size}", label = "Saved")
                }
              }
            }
          }
        }

        // Sub-Tabs: My Posts / Private / Saved
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp),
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
                color = if (active) palette.primary else palette.card,
                border = if (active) null else BorderStroke(1.dp, palette.border),
                modifier = Modifier
                  .weight(1f)
                  .testTag("profile_tab_$idx"),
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
                    color = if (active) palette.onPrimary else palette.textPrimary,
                    maxLines = 1,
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
              color = palette.card,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            ) {
              Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = if (selectedSubTab == 1) Icons.Rounded.Lock else Icons.Rounded.Bookmark,
                  contentDescription = null,
                  tint = palette.textSecondary,
                )
                Text(
                  text = "No posts here yet. Your public, private, and saved posts appear here.",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
          }
        } else {
          items(displayedPosts, key = { it.id }) { post ->
            val commentsCount = state.commentsByPostId[post.id]?.size ?: 0
            val isOwner = state.isOwnedByCurrentUser(post)
            Column(
              modifier = Modifier.padding(horizontal = 18.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (isOwner) {
                ModerationStatusStrip(post = post)
              }
              AwaazFeedPostCard(
                post = post,
                commentsCount = commentsCount,
                isOwnedByCurrentUser = isOwner,
                selectedReaction = if (post.isLiked) (postReactions[post.id] ?: PostReaction.LIKE) else null,
                onToggleLike = { onToggleLike(post.id) },
                onSelectReaction = { reaction -> onReactToPost(post.id, reaction) },
                onToggleBookmark = { onToggleBookmark(post.id) },
                onOpenDetail = { onOpenPostDetail(post) },
                onOpenSettings = { onOpenPostSettings(post) },
                onContributeFundraiser = { amt -> onContributeFundraiser(post.id, amt) },
                onToggleResolved = { onToggleResolved(post.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ModerationStatusStrip(post: AwaazPostEntity) {
  val palette = LocalAwaazPalette.current
  val (label, tint, icon) = when {
    post.isPrivate -> Triple("Private Only (Visible to You)", palette.primary, Icons.Rounded.Lock)
    post.moderationStatus == "PENDING" -> Triple("Under Legal Review Before Public", Color(0xFFD98A00), Icons.Rounded.HourglassTop)
    post.moderationStatus == "REJECTED" -> Triple("Rejected (Illegal / Hidden)", palette.liveRed, Icons.Rounded.Block)
    else -> Triple("Legal • Publicly Visible", palette.onlineGreen, Icons.Rounded.Public)
  }
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = tint.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = tint,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPublicProfileSheet(
  authorName: String,
  authorAvatarKey: String,
  posts: List<AwaazPostEntity>,
  commentsByPostId: Map<Long, List<com.example.data.PostCommentEntity>>,
  postReactions: Map<Long, PostReaction>,
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit,
  onToggleBookmark: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onContributeFundraiser: (Long, Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val publicPosts = remember(posts, authorName) {
    posts.filter {
      !it.isPrivate &&
        it.moderationStatus == "APPROVED" &&
        it.authorName.equals(authorName, ignoreCase = true)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AvatarImage(
              avatarKey = authorAvatarKey,
              contentDescription = authorName,
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(2.dp, palette.gold, CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                  text = authorName,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.textPrimary,
                )
                Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = palette.verifiedBlue, modifier = Modifier.size(18.dp))
              }
              Text(
                text = "${publicPosts.size} Public Verified Posts • Private posts stay hidden",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }
        }
      }

      if (publicPosts.isEmpty()) {
        item {
          Text(
            text = "No public approved posts from $authorName yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(vertical = 20.dp),
          )
        }
      } else {
        items(publicPosts, key = { it.id }) { post ->
          AwaazFeedPostCard(
            post = post,
            commentsCount = commentsByPostId[post.id]?.size ?: 0,
            isOwnedByCurrentUser = false,
            selectedReaction = if (post.isLiked) (postReactions[post.id] ?: PostReaction.LIKE) else null,
            onToggleLike = { onToggleLike(post.id) },
            onSelectReaction = { reaction -> onReactToPost(post.id, reaction) },
            onToggleBookmark = { onToggleBookmark(post.id) },
            onOpenDetail = { onOpenPostDetail(post) },
            onOpenSettings = {},
            onContributeFundraiser = { amt -> onContributeFundraiser(post.id, amt) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalModerationQueueSheet(
  posts: List<AwaazPostEntity>,
  requireLegalCheck: Boolean,
  onToggleRequireLegalCheck: (Boolean) -> Unit,
  onApproveLegal: (Long) -> Unit,
  onRejectIllegal: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val pendingPosts = remember(posts) {
    posts.filter { !it.isPrivate && it.moderationStatus == "PENDING" }
  }
  val reviewedPosts = remember(posts) {
    posts.filter { !it.isPrivate && it.moderationStatus != "PENDING" }.take(6)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(palette.softTint),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = palette.primary, modifier = Modifier.size(22.dp))
          }
          Column {
            BrandHeavyText(
              text = "Legal Post Check",
              color = palette.textPrimary,
              fontSize = 20.sp,
            )
            Text(
              text = "Review posts & pictures before publishing to Community",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Require Legal Check Before Public",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Text(
                text = "New public posts wait here for Legal vs Illegal review.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            Switch(
              checked = requireLegalCheck,
              onCheckedChange = onToggleRequireLegalCheck,
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
              modifier = Modifier.testTag("legal_moderation_toggle"),
            )
          }
        }
      }

      item {
        Text(
          text = "Pending Review (${pendingPosts.size})",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = palette.primary,
        )
      }

      if (pendingPosts.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.softTint,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.onlineGreen)
              Text(
                text = "All submitted public posts have been checked.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
              )
            }
          }
        }
      } else {
        items(pendingPosts, key = { "pending_${it.id}" }) { post ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("moderation_card_${post.id}"),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "${post.authorName} • ${post.featureEnum.badge}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
              )
              Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
              if (post.imageUri != null) {
                AvatarImage(
                  avatarKey = post.authorAvatarKey,
                  imageUri = post.imageUri,
                  contentDescription = post.title,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(14.dp)),
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                  onClick = { onRejectIllegal(post.id) },
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, palette.liveRed),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("reject_illegal_${post.id}"),
                ) {
                  Icon(Icons.Rounded.Block, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Illegal • Reject", color = palette.liveRed, fontWeight = FontWeight.Bold)
                }
                Button(
                  onClick = { onApproveLegal(post.id) },
                  shape = RoundedCornerShape(14.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = palette.onlineGreen,
                    contentColor = Color.White,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("approve_legal_${post.id}"),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Legal • Public", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      if (reviewedPosts.isNotEmpty()) {
        item {
          Text(
            text = "Recent Decisions",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textSecondary,
          )
        }
        items(reviewedPosts, key = { "reviewed_${it.id}" }) { post ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.pill,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(post.title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, maxLines = 1)
                Text("by ${post.authorName}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
              }
              val isRejected = post.moderationStatus == "REJECTED"
              Text(
                text = if (isRejected) "Illegal" else "Legal Public",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isRejected) palette.liveRed else palette.onlineGreen,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@Composable
private fun ProfileCountPill(count: String, label: String) {
  val palette = LocalAwaazPalette.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(count, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.primary)
    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
  }
}
