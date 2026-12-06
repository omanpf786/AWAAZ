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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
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
import com.example.ui.PostReaction
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.components.CampusFoodMenuCarousel
import com.example.ui.components.FundraisingAidShowcaseBanner
import com.example.ui.components.HelpAssistanceShowcaseBanner
import com.example.ui.components.LostAndFoundGuideBanner
import com.example.ui.components.NotesExchangeShowcaseBanner
import com.example.ui.components.StudentCommunityShowcaseBanner
import com.example.ui.theme.AwaazBorderWarm
import com.example.ui.theme.AwaazCardBg
import com.example.ui.theme.AwaazCardElevated
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazLiveRed
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazPillSurface
import com.example.ui.theme.AwaazSoftRose
import com.example.ui.theme.AwaazTextPrimary
import com.example.ui.theme.AwaazTextSecondary
import com.example.ui.theme.AwaazVerifiedBlue
import com.example.ui.theme.AwaazWarmGold

@Composable
fun CommunityScreen(
  state: AwaazUiState,
  onSelectFeature: (FeatureType?) -> Unit,
  onTogglePrivateOnly: (Boolean) -> Unit,
  onCreatePostClick: () -> Unit,
  postReactions: Map<Long, PostReaction> = emptyMap(),
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit = { _, _ -> },
  onToggleBookmark: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onOpenPostSettings: (AwaazPostEntity) -> Unit,
  onContributeFundraiser: (Long, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }

  val filteredPosts = remember(
    state.posts,
    state.selectedFeatureFilter,
    state.showPrivateOnly,
    searchQuery,
  ) {
    state.posts.filter { post ->
      val matchesFeature = state.selectedFeatureFilter == null || post.featureEnum == state.selectedFeatureFilter
      val matchesPrivacy = if (state.showPrivateOnly) post.isPrivate else true
      val matchesQuery = searchQuery.isBlank() ||
        post.title.contains(searchQuery, ignoreCase = true) ||
        post.body.contains(searchQuery, ignoreCase = true) ||
        post.authorName.contains(searchQuery, ignoreCase = true) ||
        post.locationLabel.contains(searchQuery, ignoreCase = true)
      matchesFeature && matchesPrivacy && matchesQuery
    }
  }

  val featureTabs = listOf<Pair<FeatureType?, String>>(
    null to "All Feed",
    FeatureType.COMMUNITY to "Community",
    FeatureType.LOST_FOUND to "Lost & Found",
    FeatureType.HELP to "Help",
    FeatureType.FUNDRAISING to "Fundraising",
    FeatureType.NOTES to "Notes",
    FeatureType.FOOD_SHOP to "Food & Map",
  )

  val showCampusMap = state.selectedFeatureFilter == FeatureType.FOOD_SHOP ||
    state.selectedFeatureFilter == FeatureType.LOST_FOUND

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(AwaazCreamBg),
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
        Column {
          BrandHeavyText(
            text = state.selectedFeatureFilter?.label ?: "Awaaz Community",
            color = AwaazTextPrimary,
            fontSize = 23.sp,
            letterSpacing = (-0.4).sp,
            strokeWidth = 0.6.dp,
          )
          Text(
            text = "Connect, exchange notes, support & explore",
            style = MaterialTheme.typography.bodySmall,
            color = AwaazTextSecondary,
          )
        }
        Button(
          onClick = onCreatePostClick,
          shape = RoundedCornerShape(20.dp),
          colors = ButtonDefaults.buttonColors(containerColor = AwaazEspresso),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("community_new_post_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Post", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Search + Private Toggle Bar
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
          placeholder = { Text("Search posts, notes, cafes, lost items...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AwaazTextSecondary) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("community_search_input"),
        )
        Surface(
          onClick = { onTogglePrivateOnly(!state.showPrivateOnly) },
          shape = RoundedCornerShape(16.dp),
          color = if (state.showPrivateOnly) AwaazEspresso else AwaazCardElevated,
          border = BorderStroke(1.dp, AwaazBorderWarm),
          modifier = Modifier.height(54.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (state.showPrivateOnly) Icons.Rounded.Lock else Icons.Rounded.Public,
              contentDescription = "Filter private posts",
              tint = if (state.showPrivateOnly) Color.White else AwaazEspresso,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = if (state.showPrivateOnly) "Private" else "All",
              style = MaterialTheme.typography.labelMedium,
              color = if (state.showPrivateOnly) Color.White else AwaazTextPrimary,
            )
          }
        }
      }
    }

    // Feature Category Tabs
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        featureTabs.forEach { (feature, label) ->
          val selected = state.selectedFeatureFilter == feature
          Surface(
            onClick = { onSelectFeature(feature) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) AwaazEspresso else AwaazCardElevated,
            border = if (selected) null else BorderStroke(1.dp, AwaazBorderWarm),
            modifier = Modifier.testTag("community_tab_${label.lowercase().replace(" ", "_")}"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (selected) Color.White else AwaazTextPrimary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
          }
        }
      }
    }

    // Realistic Visual Guides & Popular Food Menu Gallery
    if (state.selectedFeatureFilter == FeatureType.COMMUNITY) {
      item {
        StudentCommunityShowcaseBanner(
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (state.selectedFeatureFilter == FeatureType.HELP) {
      item {
        HelpAssistanceShowcaseBanner(
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (state.selectedFeatureFilter == FeatureType.FUNDRAISING) {
      item {
        FundraisingAidShowcaseBanner(
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (state.selectedFeatureFilter == FeatureType.LOST_FOUND) {
      item {
        LostAndFoundGuideBanner(
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (state.selectedFeatureFilter == FeatureType.NOTES) {
      item {
        NotesExchangeShowcaseBanner(
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (state.selectedFeatureFilter == FeatureType.FOOD_SHOP) {
      item {
        CampusFoodMenuCarousel(
          onSelectDish = { keyword ->
            searchQuery = if (searchQuery.equals(keyword, ignoreCase = true)) "" else keyword
          },
        )
      }
    }

    // Interactive Campus Map when Food & Map or Lost & Found is active
    if (showCampusMap) {
      item {
        CampusDiscoveryMapCard(
          posts = filteredPosts.filter { it.locationLabel.isNotBlank() },
          onPinClick = onOpenPostDetail,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    if (filteredPosts.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = AwaazCardBg,
          border = BorderStroke(1.dp, AwaazBorderWarm),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("No posts match this filter yet", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Tap + Post to share an experience, study note, lost item, or campus cafe review.",
              style = MaterialTheme.typography.bodySmall,
              color = AwaazTextSecondary,
            )
          }
        }
      }
    } else {
      items(filteredPosts, key = { it.id }) { post ->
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
private fun CampusDiscoveryMapCard(
  posts: List<AwaazPostEntity>,
  onPinClick: (AwaazPostEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = AwaazCardElevated,
    border = BorderStroke(1.dp, AwaazBorderWarm),
    shadowElevation = 3.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AwaazLiveRed, modifier = Modifier.size(18.dp))
          Text("Campus Live Map & Food Commission Spots", style = MaterialTheme.typography.titleSmall)
        }
        Text("${posts.size} pins", style = MaterialTheme.typography.labelSmall, color = AwaazOnlineGreen)
      }
      Spacer(modifier = Modifier.height(10.dp))

      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(158.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFFEFE5D6)),
      ) {
        val width = maxWidth
        val height = maxHeight
        Canvas(modifier = Modifier.fillMaxSize()) {
          val roadColor = Color(0xFFE0D1BE)
          val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
          drawLine(roadColor, Offset(0f, size.height * 0.45f), Offset(size.width, size.height * 0.45f), strokeWidth = 14f)
          drawLine(roadColor, Offset(size.width * 0.48f, 0f), Offset(size.width * 0.48f, size.height), strokeWidth = 14f)
          drawLine(Color(0xFFCBB8A2), Offset(0f, size.height * 0.45f), Offset(size.width, size.height * 0.45f), strokeWidth = 2f, pathEffect = pathEffect)
          drawCircle(Color(0xFFD8E4D1), radius = 44f, center = Offset(size.width * 0.25f, size.height * 0.7f))
          drawCircle(Color(0xFFD8E4D1), radius = 38f, center = Offset(size.width * 0.78f, size.height * 0.28f))
        }

        posts.take(5).forEach { post ->
          val xOffset = (width - 110.dp) * post.mapX.coerceIn(0.05f, 0.9f)
          val yOffset = (height - 40.dp) * post.mapY.coerceIn(0.08f, 0.85f)
          Surface(
            onClick = { onPinClick(post) },
            shape = RoundedCornerShape(12.dp),
            color = if (post.featureEnum == FeatureType.FOOD_SHOP) AwaazEspresso else AwaazLiveRed,
            shadowElevation = 4.dp,
            modifier = Modifier.offset(x = xOffset, y = yOffset),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (post.featureEnum == FeatureType.FOOD_SHOP) Icons.Rounded.Restaurant else Icons.Rounded.LocationOn,
                contentDescription = post.title,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = post.locationLabel.substringBefore("•").trim(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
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
  selectedReaction: PostReaction? = null,
  onToggleLike: () -> Unit,
  onSelectReaction: (PostReaction) -> Unit = { _ -> onToggleLike() },
  onToggleBookmark: () -> Unit,
  onOpenDetail: () -> Unit,
  onOpenSettings: () -> Unit,
  onContributeFundraiser: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showReactionTray by remember { mutableStateOf(false) }
  Surface(
    onClick = onOpenDetail,
    shape = RoundedCornerShape(22.dp),
    color = AwaazCardElevated,
    border = BorderStroke(1.dp, AwaazBorderWarm),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("post_card_${post.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Author & Meta Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          AvatarImage(
            avatarKey = post.authorAvatarKey,
            contentDescription = post.authorName,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .border(1.dp, AwaazBorderWarm, CircleShape),
          )
          Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = post.authorName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = AwaazTextPrimary,
              )
              if (post.isVerified) {
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = "Verified",
                  tint = AwaazVerifiedBlue,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
            Text(
              text = "${post.featureEnum.badge} • Mood: ${post.moodTag}",
              style = MaterialTheme.typography.labelSmall,
              color = AwaazTextSecondary,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (post.isPrivate) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = AwaazSoftRose,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Private", tint = AwaazEspresso, modifier = Modifier.size(12.dp))
                Text("Private", style = MaterialTheme.typography.labelSmall, color = AwaazEspresso)
              }
            }
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
              .size(36.dp)
              .testTag("post_settings_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = "Post settings",
              tint = AwaazTextSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Title & Body
      Text(
        text = post.title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = AwaazTextPrimary,
      )
      Text(
        text = post.body,
        style = MaterialTheme.typography.bodyMedium,
        color = AwaazTextPrimary.copy(alpha = 0.88f),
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

      if (post.locationLabel.isNotBlank() || post.contactOrCommissionInfo.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = AwaazPillSurface,
          border = BorderStroke(1.dp, AwaazBorderWarm),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (post.locationLabel.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AwaazEspresso, modifier = Modifier.size(14.dp))
                Text(post.locationLabel, style = MaterialTheme.typography.labelSmall, color = AwaazTextPrimary)
              }
            }
            if (post.contactOrCommissionInfo.isNotBlank()) {
              Text(
                text = post.contactOrCommissionInfo,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = AwaazOnlineGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Fundraising Progress Bar
      if (post.featureEnum == FeatureType.FUNDRAISING && post.targetAmount > 0) {
        val ratio = (post.raisedAmount.toFloat() / post.targetAmount.toFloat()).coerceIn(0f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LinearProgressIndicator(
            progress = { ratio },
            color = AwaazEspresso,
            trackColor = AwaazBorderWarm,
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
              color = AwaazEspresso,
            )
            Surface(
              onClick = { onContributeFundraiser(500) },
              shape = RoundedCornerShape(16.dp),
              color = AwaazEspresso,
            ) {
              Text(
                text = "Support +PKR 500",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // Facebook-style floating multi-reaction picker tray (Like, Love, Haha, Sad, Awaaz Care)
      AnimatedVisibility(
        visible = showReactionTray,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = Color.White,
          border = BorderStroke(1.dp, AwaazBorderWarm),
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
                color = if (isPicked) Color(reaction.tintHex).copy(alpha = 0.14f) else Color.Transparent,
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
                    color = if (isPicked) Color(reaction.tintHex) else AwaazTextSecondary,
                  )
                }
              }
            }
          }
        }
      }

      // Like (Thumb + Multi-React), Comment, Review & Bookmark Bar with real Room counts
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val activeColor = selectedReaction?.let { Color(it.tintHex) } ?: AwaazTextSecondary
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (selectedReaction != null) activeColor.copy(alpha = 0.10f) else Color.Transparent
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
                tint = AwaazTextSecondary,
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
              color = if (selectedReaction != null) activeColor else AwaazTextPrimary,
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

          // Quick single-tap button to pop open the 5-reaction tray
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
              tint = if (showReactionTray) AwaazEspresso else AwaazTextSecondary,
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
              tint = AwaazTextSecondary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("$commentsCount", style = MaterialTheme.typography.labelMedium, color = AwaazTextPrimary)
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
                tint = AwaazWarmGold,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = if (post.ratingCount > 0) String.format("%.1f", post.averageRating) else "Review",
                style = MaterialTheme.typography.labelMedium,
                color = AwaazTextPrimary,
              )
            }
          }
        }

        IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Bookmark post",
            tint = if (post.isBookmarked) AwaazEspresso else AwaazTextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
