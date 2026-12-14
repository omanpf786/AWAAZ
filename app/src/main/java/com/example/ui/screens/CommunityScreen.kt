package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AwaazPostEntity
import com.example.data.FeatureType
import com.example.ui.AwaazUiState
import com.example.ui.PollUiModel
import com.example.ui.PostReaction
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.components.FundraisingAidShowcaseBanner
import com.example.ui.components.NotesExchangeShowcaseBanner
import com.example.ui.components.StudentCommunityShowcaseBanner
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu
import java.util.Locale

@Composable
fun CommunityScreen(
  state: AwaazUiState,
  onSelectFeature: (FeatureType?) -> Unit,
  showPollsOnly: Boolean = false,
  onTogglePollsOnly: (Boolean) -> Unit = {},
  onTogglePrivateOnly: (Boolean) -> Unit,
  onCreatePostClick: () -> Unit,
  onCreatePollClick: () -> Unit = {},
  onVotePoll: (pollId: Long, optionIndex: Int) -> Unit = { _, _ -> },
  onDeletePoll: (pollId: Long) -> Unit = {},
  postReactions: Map<Long, PostReaction> = emptyMap(),
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit = { _, _ -> },
  onToggleBookmark: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onOpenPostSettings: (AwaazPostEntity) -> Unit,
  onAuthorClick: (authorName: String, avatarKey: String) -> Unit = { _, _ -> },
  onOpenModerationQueue: () -> Unit = {},
  onContributeFundraiser: (Long, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  var searchQuery by remember { mutableStateOf("") }

  val communityFeatureScope = remember {
    setOf(
      FeatureType.COMMUNITY,
      FeatureType.FUNDRAISING,
      FeatureType.NOTES,
      FeatureType.STORY,
    )
  }

  val filteredPosts = remember(
    state.posts,
    state.selectedFeatureFilter,
    state.showPrivateOnly,
    searchQuery,
    state.userProfile.userId,
    state.userProfile.displayName,
  ) {
    val q = searchQuery.trim()
    state.posts.filter { post ->
      val belongsToCommunity = post.featureEnum in communityFeatureScope
      val matchesFeature = if (state.selectedFeatureFilter == null) {
        belongsToCommunity
      } else {
        post.featureEnum == state.selectedFeatureFilter
      }
      val matchesPrivacyAndApproval = if (state.showPrivateOnly) {
        post.isPrivate && state.isOwnedByCurrentUser(post)
      } else {
        state.isPublicApproved(post)
      }
      val matchesQuery = q.isEmpty() ||
        post.title.contains(q, ignoreCase = true) ||
        post.body.contains(q, ignoreCase = true) ||
        post.authorName.contains(q, ignoreCase = true) ||
        post.topicTag.contains(q, ignoreCase = true) ||
        post.locationLabel.contains(q, ignoreCase = true) ||
        post.contactOrCommissionInfo.contains(q, ignoreCase = true) ||
        post.featureEnum.label.contains(q, ignoreCase = true)
      belongsToCommunity && matchesFeature && matchesPrivacyAndApproval && matchesQuery
    }
  }
  val pendingModerationCount = remember(state.posts) {
    state.posts.count { !it.isPrivate && it.moderationStatus == "PENDING" }
  }

  val filteredPolls = remember(state.polls, searchQuery) {
    val q = searchQuery.trim()
    if (q.isEmpty()) state.polls
    else state.polls.filter { model ->
      model.poll.question.contains(q, ignoreCase = true) ||
        model.poll.topicTag.contains(q, ignoreCase = true) ||
        model.options.any { it.optionText.contains(q, ignoreCase = true) }
    }
  }

  val featureTabs = listOf(
    Triple(null, "All Campus", if (isUrdu) "تمام کیمپس" else "All Campus"),
    Triple(FeatureType.COMMUNITY, "Discussions", if (isUrdu) "گفتگو" else "Discussions"),
    Triple(FeatureType.FUNDRAISING, "Fundraising", if (isUrdu) "امداد / فنڈز" else "Fundraising"),
    Triple(FeatureType.NOTES, "Study Hub", if (isUrdu) "اسٹڈی ہب" else "Study Hub"),
  )

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          val selectedTitle = when {
            showPollsOnly -> if (isUrdu) "کیمپس پولز" else "Campus Polls"
            state.selectedFeatureFilter == FeatureType.COMMUNITY -> if (isUrdu) "گفتگو" else "Discussions"
            state.selectedFeatureFilter == FeatureType.FUNDRAISING -> if (isUrdu) "امداد و فنڈ ریزنگ" else "Fundraising"
            state.selectedFeatureFilter == FeatureType.NOTES -> if (isUrdu) "اسٹڈی ہب" else "Study Hub"
            else -> if (isUrdu) "آواز کمیونٹی" else "Awaaz Community"
          }
          BrandHeavyText(
            text = selectedTitle,
            color = palette.textPrimary,
            fontSize = 23.sp,
            letterSpacing = (-0.4).sp,
          )
          Text(
            text = if (isUrdu) {
              "گفتگو، تصاویر، مختصر ویڈیوز، پولز، اسٹڈی ہب اور تصدیق شدہ مدد"
            } else {
              "Discussions, photos, short videos, polls, study hub & verified aid"
            },
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Button(
          onClick = if (showPollsOnly) onCreatePollClick else onCreatePostClick,
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("community_new_post_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = when {
              showPollsOnly && isUrdu -> "نیا پول"
              showPollsOnly -> "New Poll"
              isUrdu -> "پوسٹ"
              else -> "Post"
            },
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    if (pendingModerationCount > 0) {
      item {
        Surface(
          onClick = onOpenModerationQueue,
          shape = RoundedCornerShape(14.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("community_moderation_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (isUrdu) {
                "$pendingModerationCount پوسٹ(س) قانونی جانچ کے منتظر ہیں"
              } else {
                "$pendingModerationCount post(s) waiting Legal vs Illegal check"
              },
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = if (isUrdu) "دیکھیں" else "Review",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.primary,
            )
          }
        }
      }
    }

    // Search + Public/My Private Toggle Bar
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = {
            Text(
              if (isUrdu) "گفتگو، ویڈیوز، پولز، اسٹڈی نوٹس تلاش کریں..." else "Search discussions, videos, polls, study notes..."
            )
          },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { searchQuery = "" },
                modifier = Modifier.testTag("community_search_clear"),
              ) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.textSecondary)
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("community_search_input"),
        )
        if (!showPollsOnly) {
          Surface(
            onClick = { onTogglePrivateOnly(!state.showPrivateOnly) },
            shape = RoundedCornerShape(16.dp),
            color = if (state.showPrivateOnly) palette.primary else palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .height(54.dp)
              .testTag("community_private_filter_toggle"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (state.showPrivateOnly) Icons.Rounded.Lock else Icons.Rounded.Public,
                contentDescription = "Toggle public or private posts",
                tint = if (state.showPrivateOnly) palette.onPrimary else palette.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = when {
                  state.showPrivateOnly && isUrdu -> "نجی"
                  state.showPrivateOnly -> "Private"
                  isUrdu -> "عوامی"
                  else -> "Public"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (state.showPrivateOnly) palette.onPrimary else palette.textPrimary,
              )
            }
          }
        }
      }
    }

    // Category Tabs (All Campus, Discussions, Polls, Fundraising, Notes, Food & Map)
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        featureTabs.forEachIndexed { idx, (feature, tagKey, label) ->
          val selected = !showPollsOnly && state.selectedFeatureFilter == feature
          Surface(
            onClick = {
              onTogglePollsOnly(false)
              onSelectFeature(feature)
            },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) palette.primary else palette.card,
            border = if (selected) null else BorderStroke(1.dp, palette.border),
            modifier = Modifier.testTag("community_tab_${tagKey.lowercase().replace(" ", "_")}"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (selected) palette.onPrimary else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
          }

          if (idx == 1) {
            // Dedicated Campus Polls Tab right after Discussions
            Surface(
              onClick = { onTogglePollsOnly(true) },
              shape = RoundedCornerShape(14.dp),
              color = if (showPollsOnly) palette.primary else palette.card,
              border = if (showPollsOnly) null else BorderStroke(1.dp, palette.border),
              modifier = Modifier.testTag("community_tab_polls"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.HowToVote,
                  contentDescription = null,
                  tint = if (showPollsOnly) palette.onPrimary else palette.primary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = if (isUrdu) "پولز (${state.polls.size})" else "Polls (${state.polls.size})",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (showPollsOnly) FontWeight.Bold else FontWeight.SemiBold,
                  ),
                  color = if (showPollsOnly) palette.onPrimary else palette.textPrimary,
                )
              }
            }
          }
        }
      }
    }

    if (searchQuery.isNotBlank()) {
      item {
        val count = if (showPollsOnly) filteredPolls.size else filteredPosts.size
        Text(
          text = "Showing $count matching ${if (showPollsOnly) "polls" else "posts"} for \"${searchQuery.trim()}\"",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.primary,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (showPollsOnly) {
      item {
        Surface(
          onClick = onCreatePollClick,
          shape = RoundedCornerShape(18.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("community_create_poll_banner"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Start a Campus Poll",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
              )
              Text(
                text = "Ask students about study hours, events, or campus decisions",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = palette.primary,
            ) {
              Text(
                text = "+ Create",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.onPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
          }
        }
      }

      if (filteredPolls.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("No campus polls match your search", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
              Spacer(modifier = Modifier.height(6.dp))
              Text("Tap + New Poll to ask the community a question.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }
      } else {
        items(filteredPolls, key = { "poll_${it.poll.id}" }) { pollModel ->
          val canDelete = pollModel.poll.authorId == state.userProfile.userId ||
            pollModel.poll.authorName.equals(state.userProfile.displayName, ignoreCase = true)
          CampusPollCard(
            model = pollModel,
            canDelete = canDelete,
            onVote = { optionIndex -> onVotePoll(pollModel.poll.id, optionIndex) },
            onDelete = { onDeletePoll(pollModel.poll.id) },
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }
      }
    } else {
      // Visual Showcase Banners (unique to Community tab)
      if (state.selectedFeatureFilter == FeatureType.COMMUNITY) {
        item {
          StudentCommunityShowcaseBanner(modifier = Modifier.padding(horizontal = 20.dp))
        }
      }
      if (state.selectedFeatureFilter == FeatureType.FUNDRAISING) {
        item {
          FundraisingAidShowcaseBanner(modifier = Modifier.padding(horizontal = 20.dp))
        }
      }
      if (state.selectedFeatureFilter == FeatureType.NOTES) {
        item {
          NotesExchangeShowcaseBanner(modifier = Modifier.padding(horizontal = 20.dp))
        }
      }

      if (filteredPosts.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = if (state.showPrivateOnly) "No private posts in your vault yet" else "No posts match this filter yet",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (state.showPrivateOnly) {
                  "Only your own private posts appear here."
                } else {
                  "Tap + Post to share a discussion, short video, or study note."
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }
        }
      } else {
        items(filteredPosts, key = { it.id }) { post ->
          val commentsCount = state.commentsByPostId[post.id]?.size ?: 0
          val isOwner = state.isOwnedByCurrentUser(post)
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
            onAuthorClick = { onAuthorClick(post.authorName, post.authorAvatarKey) },
            onContributeFundraiser = { amt -> onContributeFundraiser(post.id, amt) },
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun CampusPollCard(
  model: PollUiModel,
  canDelete: Boolean,
  onVote: (optionIndex: Int) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val hasVoted = model.userSelectedOptionIndex != null

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("poll_card_${model.poll.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(10.dp), color = palette.softTint) {
            Text(
              text = model.poll.topicTag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Text(
            text = "by ${model.poll.authorName}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
          )
        }
        if (canDelete) {
          IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete poll", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
          }
        }
      }

      Text(
        text = model.poll.question,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )

      model.options.forEach { option ->
        val isSelected = model.userSelectedOptionIndex == option.optionIndex
        val percent = if (model.totalVotes > 0) {
          ((option.votesCount.toFloat() / model.totalVotes.toFloat()) * 100f).toInt()
        } else 0

        Surface(
          onClick = { onVote(option.optionIndex) },
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) palette.softTint else palette.pill,
          border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) palette.primary else palette.border,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("poll_${model.poll.id}_option_${option.optionIndex}"),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            if (hasVoted && model.totalVotes > 0) {
              Box(
                modifier = Modifier
                  .matchParentSize()
                  .fillMaxWidth(fraction = (option.votesCount.toFloat() / model.totalVotes.toFloat()).coerceIn(0f, 1f))
                  .background(palette.primary.copy(alpha = if (isSelected) 0.18f else 0.08f))
              )
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Your vote",
                    tint = palette.primary,
                    modifier = Modifier.size(17.dp),
                  )
                }
                Text(
                  text = option.optionText,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = palette.textPrimary,
                )
              }
              if (hasVoted) {
                Text(
                  text = "$percent% (${option.votesCount})",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (isSelected) palette.primary else palette.textSecondary,
                )
              }
            }
          }
        }
      }

      Text(
        text = if (hasVoted) "${model.totalVotes} votes • Tap another option to switch vote" else "${model.totalVotes} votes • Tap an option to vote",
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
      )
    }
  }
}

@Composable
private fun CampusDiscoveryMapCard(
  posts: List<AwaazPostEntity>,
  onPinClick: (AwaazPostEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 2.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
          Text("Campus Live Map & Food Commission Spots", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        }
        Text("${posts.size} pins", style = MaterialTheme.typography.labelSmall, color = palette.onlineGreen)
      }
      Spacer(modifier = Modifier.height(10.dp))

      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(158.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(palette.mapCanvas),
      ) {
        val width = maxWidth
        val height = maxHeight
        Canvas(modifier = Modifier.fillMaxSize()) {
          val roadColor = palette.mapRoad
          val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
          drawLine(roadColor, Offset(0f, size.height * 0.45f), Offset(size.width, size.height * 0.45f), strokeWidth = 14f)
          drawLine(roadColor, Offset(size.width * 0.48f, 0f), Offset(size.width * 0.48f, size.height), strokeWidth = 14f)
          drawLine(palette.border, Offset(0f, size.height * 0.45f), Offset(size.width, size.height * 0.45f), strokeWidth = 2f, pathEffect = pathEffect)
          drawCircle(palette.onlineGreen.copy(alpha = 0.16f), radius = 44f, center = Offset(size.width * 0.25f, size.height * 0.7f))
          drawCircle(palette.onlineGreen.copy(alpha = 0.16f), radius = 38f, center = Offset(size.width * 0.78f, size.height * 0.28f))
        }

        posts.take(5).forEach { post ->
          val xOffset = (width - 110.dp) * post.mapX.coerceIn(0.05f, 0.9f)
          val yOffset = (height - 40.dp) * post.mapY.coerceIn(0.08f, 0.85f)
          val isFood = post.featureEnum == FeatureType.FOOD_SHOP
          Surface(
            onClick = { onPinClick(post) },
            shape = RoundedCornerShape(12.dp),
            color = if (isFood) palette.primary else palette.liveRed,
            shadowElevation = 4.dp,
            modifier = Modifier.offset(x = xOffset, y = yOffset),
          ) {
            val contentTint = if (isFood) palette.onPrimary else Color.White
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (isFood) Icons.Rounded.Restaurant else Icons.Rounded.LocationOn,
                contentDescription = post.title,
                tint = contentTint,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = post.locationLabel.substringBefore("•").trim(),
                style = MaterialTheme.typography.labelSmall,
                color = contentTint,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AwaazFeedPostCard(
  post: AwaazPostEntity,
  commentsCount: Int,
  isOwnedByCurrentUser: Boolean,
  selectedReaction: PostReaction? = null,
  onToggleLike: () -> Unit,
  onSelectReaction: (PostReaction) -> Unit = { _ -> onToggleLike() },
  onToggleBookmark: () -> Unit,
  onOpenDetail: () -> Unit,
  onOpenSettings: () -> Unit,
  onAuthorClick: () -> Unit = {},
  onContributeFundraiser: (Int) -> Unit,
  onToggleResolved: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  var showReactionTray by remember { mutableStateOf(false) }

  Surface(
    onClick = onOpenDetail,
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("post_card_${post.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Author & Meta Header (tap author to view their Public Profile)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onAuthorClick)
            .padding(vertical = 2.dp)
            .testTag("post_author_${post.id}"),
        ) {
          AvatarImage(
            avatarKey = post.authorAvatarKey,
            contentDescription = post.authorName,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .border(1.dp, palette.border, CircleShape),
          )
          Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = post.authorName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              if (post.isVerified) {
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = "Verified",
                  tint = palette.verifiedBlue,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
            val categoryLabel = if (post.issueCategory.isNotBlank()) post.issueCategory else post.topicTag
            Text(
              text = "${post.featureEnum.badge} • $categoryLabel",
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (post.isResolved) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = palette.onlineGreen.copy(alpha = 0.15f),
            ) {
              Text(
                text = if (post.featureEnum == FeatureType.LOST_FOUND) "Returned" else "Resolved",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.onlineGreen,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
          if (post.isPrivate) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = palette.softTint,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Private", tint = palette.primary, modifier = Modifier.size(12.dp))
                Text("Private", style = MaterialTheme.typography.labelSmall, color = palette.primary)
              }
            }
          }
          if (isOwnedByCurrentUser) {
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier
                .size(36.dp)
                .testTag("post_settings_${post.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Manage your post settings",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Text(
        text = post.title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      Text(
        text = post.body,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textPrimary.copy(alpha = 0.88f),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )

      if (post.imageUri != null) {
        AvatarImage(
          avatarKey = post.authorAvatarKey,
          imageUri = post.imageUri,
          contentDescription = post.title,
          modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(16.dp)),
        )
      }

      if (!post.videoUri.isNullOrBlank()) {
        Surface(
          onClick = onOpenDetail,
          shape = RoundedCornerShape(14.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = palette.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Short Video Clip Attached • Tap to Watch",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
          }
        }
      }

      if (post.locationLabel.isNotBlank() || post.contactOrCommissionInfo.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = palette.pill,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (post.locationLabel.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                Text(post.locationLabel, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
            if (post.contactOrCommissionInfo.isNotBlank()) {
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = post.contactOrCommissionInfo,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.onlineGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (onToggleResolved != null && (post.featureEnum == FeatureType.LOST_FOUND || post.featureEnum == FeatureType.HELP)) {
        Surface(
          onClick = onToggleResolved,
          shape = RoundedCornerShape(12.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.border),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(15.dp))
            Text(
              text = if (post.isResolved) "Reopen Case" else if (post.featureEnum == FeatureType.LOST_FOUND) "Mark as Returned" else "Mark Resolved",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
          }
        }
      }

      if (post.featureEnum == FeatureType.FUNDRAISING && post.targetAmount > 0) {
        val ratio = (post.raisedAmount.toFloat() / post.targetAmount.toFloat()).coerceIn(0f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LinearProgressIndicator(
            progress = { ratio },
            color = palette.primary,
            trackColor = palette.border,
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "PKR ${post.raisedAmount} / ${post.targetAmount}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
            Surface(
              onClick = { onContributeFundraiser(500) },
              shape = RoundedCornerShape(16.dp),
              color = palette.primary,
            ) {
              Text(
                text = "Support +PKR 500",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.onPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // Multi-Reaction Tray
      AnimatedVisibility(
        visible = showReactionTray,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = palette.pill,
          border = BorderStroke(1.dp, palette.border),
          shadowElevation = 4.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PostReaction.entries.forEach { reaction ->
              val isPicked = selectedReaction == reaction
              Surface(
                onClick = {
                  onSelectReaction(reaction)
                  showReactionTray = false
                },
                shape = RoundedCornerShape(16.dp),
                color = if (isPicked) Color(reaction.tintHex).copy(alpha = 0.16f) else Color.Transparent,
                modifier = Modifier.testTag("reaction_${reaction.name.lowercase()}_${post.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(text = reaction.emoji, fontSize = 21.sp)
                  Text(
                    text = reaction.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 10.sp,
                      fontWeight = if (isPicked) FontWeight.ExtraBold else FontWeight.Medium,
                    ),
                    color = if (isPicked) Color(reaction.tintHex) else palette.textSecondary,
                  )
                }
              }
            }
          }
        }
      }

      // Like, Multi-React, Comment, Review & Bookmark Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val activeColor = selectedReaction?.let { Color(it.tintHex) } ?: palette.textSecondary
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (selectedReaction != null) activeColor.copy(alpha = 0.12f) else Color.Transparent
              )
              .combinedClickable(
                onClick = {
                  showReactionTray = false
                  onToggleLike()
                },
                onLongClick = { showReactionTray = !showReactionTray },
              )
              .padding(horizontal = 8.dp, vertical = 5.dp)
              .testTag("like_button_${post.id}"),
          ) {
            when (selectedReaction) {
              null -> Icon(
                imageVector = Icons.Outlined.ThumbUp,
                contentDescription = "Like post",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
              )
              PostReaction.LIKE -> Icon(
                imageVector = Icons.Rounded.ThumbUp,
                contentDescription = "Liked",
                tint = activeColor,
                modifier = Modifier.size(18.dp),
              )
              else -> Text(
                text = selectedReaction.emoji,
                fontSize = 16.sp,
              )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "${post.likesCount}",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selectedReaction != null) FontWeight.ExtraBold else FontWeight.SemiBold,
              ),
              color = if (selectedReaction != null) activeColor else palette.textPrimary,
            )
            if (selectedReaction != null) {
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = selectedReaction.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = activeColor,
              )
            }
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(30.dp)
              .clip(CircleShape)
              .clickable { showReactionTray = !showReactionTray }
              .testTag("react_picker_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddReaction,
              contentDescription = "Choose reaction",
              tint = if (showReactionTray) palette.primary else palette.textSecondary,
              modifier = Modifier.size(17.dp),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenDetail)
              .padding(horizontal = 6.dp, vertical = 5.dp)
              .testTag("comment_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ChatBubbleOutline,
              contentDescription = "Comments and reviews",
              tint = palette.textSecondary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("$commentsCount", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
          }

          if (post.allowReviews) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenDetail)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Review rating",
                tint = palette.gold,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = if (post.ratingCount > 0) String.format(Locale.US, "%.1f", post.averageRating) else "Review",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
              )
            }
          }
        }

        IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Bookmark post",
            tint = if (post.isBookmarked) palette.primary else palette.textSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
