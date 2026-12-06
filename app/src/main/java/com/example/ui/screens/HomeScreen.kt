package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolunteerActivism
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.data.FeatureType
import com.example.ui.AwaazUiState
import com.example.ui.components.AvatarImage
import com.example.ui.components.AwaazBrandHeader
import com.example.ui.components.BrandHeavyText
import com.example.ui.sheets.defaultCampusMoments
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  state: AwaazUiState,
  onSelectTopic: (String) -> Unit,
  onTalkNowClick: () -> Unit,
  onJoinVoiceRoomClick: () -> Unit,
  onOpenCommunityFeature: (FeatureType?) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onToggleBreathing: (Boolean, Int) -> Unit,
  onBreathingCompleted: () -> Unit,
  onSubmitMoodCheckIn: (mood: String, prompt: String, note: String, isPrivate: Boolean) -> Unit,
  onOpenThemePicker: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenStoryMoment: (Int) -> Unit,
  onQuickCreatePost: () -> Unit,
  onProfileClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current

  // Live 1-min breathing countdown timer
  LaunchedEffect(state.isBreathingActive) {
    if (state.isBreathingActive) {
      var remaining = state.breathingSecondsLeft
      while (remaining > 0 && state.isBreathingActive) {
        delay(1000L)
        remaining -= 1
        onToggleBreathing(true, remaining)
      }
      if (remaining == 0) {
        onToggleBreathing(false, 60)
        onBreathingCompleted()
      }
    }
  }

  val topicStories = remember(state.posts, state.selectedTopic) {
    val stories = state.posts.filter { !it.isPrivate }
    stories.filter { it.topicTag.equals(state.selectedTopic, ignoreCase = true) }
      .ifEmpty { stories }
  }
  val featuredStory = topicStories.firstOrNull { it.featureEnum == FeatureType.STORY }
    ?: topicStories.firstOrNull()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(bottom = 110.dp),
  ) {
    // 1. Clean Official AWAAZ Brand Header + Theme & Notification icons
    item {
      AwaazBrandHeader(
        userName = state.userProfile.displayName,
        unreadNotifications = state.unreadNotifications,
        onThemeClick = onOpenThemePicker,
        onNotificationsClick = onOpenNotifications,
        onAvatarClick = onProfileClick,
      )
    }

    // 2. Crisp Hero Banner ("You are not alone") — zero muddy glow
    item {
      HeroSafeSpaceCard(
        onTalkNowClick = onTalkNowClick,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))
    }

    // 2b. Real-world Live Campus Pulse Strip (live Room DB totals + today's date)
    item {
      val todayLabel = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
      }
      val publicPostsCount = remember(state.posts) { state.posts.count { !it.isPrivate } }
      val totalReactions = remember(state.posts) { state.posts.sumOf { it.likesCount } }
      val totalAidK = remember(state.posts) { state.posts.sumOf { it.raisedAmount } / 1000 }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(palette.onlineGreen),
            )
            Text(
              text = todayLabel,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.textPrimary,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "$publicPostsCount posts",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.textSecondary,
            )
            Text(
              text = "$totalReactions reacts",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
            Text(
              text = "PKR ${totalAidK}k aid",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.onlineGreen,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }

    // 3. Topic Filter Pills Row (Anxiety, Stress, Studies, Family)
    item {
      TopicFilterPillsRow(
        selectedTopic = state.selectedTopic,
        onSelectTopic = onSelectTopic,
      )
      Spacer(modifier = Modifier.height(20.dp))
    }

    // 4. Interactive Live Community Moments Strip (tap any avatar to open story!)
    item {
      LiveCommunityStrip(
        onMomentClick = onOpenStoryMoment,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
      Spacer(modifier = Modifier.height(18.dp))
    }

    // 5. Two Clean Side-by-Side Cards: Voice Room + 1-min Breathing
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Max)
          .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        VoiceRoomHomeCard(
          onJoinClick = onJoinVoiceRoomClick,
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        )
        BreathingHomeCard(
          isActive = state.isBreathingActive,
          secondsLeft = state.breathingSecondsLeft,
          onToggle = {
            if (state.isBreathingActive) {
              onToggleBreathing(false, 60)
            } else {
              onToggleBreathing(true, 60)
            }
          },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        )
      }
      Spacer(modifier = Modifier.height(22.dp))
    }

    // 6. Stories Section
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BrandHeavyText(
          text = "Stories",
          color = palette.textPrimary,
          fontSize = 19.5.sp,
          fontWeight = FontWeight.ExtraBold,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenCommunityFeature(null) }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
          Text(
            text = "See all",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.primary,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))

      if (featuredStory != null) {
        DailyStoryCard(
          post = featuredStory,
          onClick = { onOpenPostDetail(featuredStory) },
          modifier = Modifier.padding(horizontal = 18.dp),
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
    }

    // 7. Daily Positive Reminder / Quote Card
    item {
      DailyQuoteCard(
        modifier = Modifier.padding(horizontal = 18.dp),
      )
      Spacer(modifier = Modifier.height(22.dp))
    }

    // 8. AWAAZ 5 Launch Features + Campus Food & Map Hub
    item {
      Column(modifier = Modifier.padding(horizontal = 18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            BrandHeavyText(
              text = "Explore Awaaz Campus",
              color = palette.textPrimary,
              fontSize = 19.sp,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = "Five launch pillars & campus food spots",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
          Surface(
            onClick = onQuickCreatePost,
            shape = RoundedCornerShape(16.dp),
            color = palette.primary,
            modifier = Modifier.testTag("home_quick_post_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
              Text(
                text = "Share",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))

        val featureTiles = listOf(
          FeatureTileData(
            feature = FeatureType.COMMUNITY,
            title = "Student Community",
            subtitle = "Connect & discuss",
            icon = Icons.Rounded.Groups,
            previewDrawableRes = R.drawable.img_student_community,
          ),
          FeatureTileData(
            feature = FeatureType.LOST_FOUND,
            title = "Lost & Found",
            subtitle = "Report & find items",
            icon = Icons.Rounded.Backpack,
            previewDrawableRes = R.drawable.img_lost_found,
          ),
          FeatureTileData(
            feature = FeatureType.HELP,
            title = "Help & Assistance",
            subtitle = "Request or offer help",
            icon = Icons.Rounded.SupportAgent,
            previewDrawableRes = R.drawable.img_help_assistance,
          ),
          FeatureTileData(
            feature = FeatureType.FUNDRAISING,
            title = "Fundraising & Aid",
            subtitle = "Fees & Thalassemia care",
            icon = Icons.Rounded.VolunteerActivism,
            previewDrawableRes = R.drawable.img_fundraising_aid,
          ),
          FeatureTileData(
            feature = FeatureType.NOTES,
            title = "Notes Exchange",
            subtitle = "Books & study material",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            previewDrawableRes = R.drawable.img_notes_exchange,
          ),
          FeatureTileData(
            feature = FeatureType.FOOD_SHOP,
            title = "Food Shops & Map",
            subtitle = "Samosa, pizza & more",
            icon = Icons.Rounded.Restaurant,
            previewDrawableRes = R.drawable.img_food_samosa,
          ),
        )

        featureTiles.chunked(2).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowItems.forEach { tile ->
              FeatureQuickTile(
                data = tile,
                count = state.posts.count { it.featureEnum == tile.feature },
                onClick = { onOpenCommunityFeature(tile.feature) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }

    // 9. Daily Mood Question Card (Private / Public Check-In)
    item {
      MoodQuestionHomeCard(
        currentMood = state.userProfile.currentMood,
        onSubmit = onSubmitMoodCheckIn,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
    }
  }
}

@Composable
private fun HeroSafeSpaceCard(
  onTalkNowClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = palette.primaryDark,
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .height(204.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_student),
        contentDescription = "Friendly student peer support",
        contentScale = ContentScale.Crop,
        alignment = Alignment.CenterEnd,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              0.0f to palette.primaryDark,
              0.44f to palette.primary.copy(alpha = 0.94f),
              0.66f to palette.primary.copy(alpha = 0.42f),
              0.88f to Color.Transparent,
              1.0f to Color.Transparent,
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          BrandHeavyText(
            text = "You are not alone",
            color = Color.White,
            fontSize = 26.sp,
            lineHeight = 31.sp,
            letterSpacing = (-0.5).sp,
            fontWeight = FontWeight.Black,
          )
          Spacer(modifier = Modifier.height(7.dp))
          Text(
            text = "You're safe here.\nTalk to someone now.",
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.Medium,
              fontSize = 14.5.sp,
              lineHeight = 21.sp,
            ),
            color = Color.White.copy(alpha = 0.9f),
          )
        }

        Surface(
          onClick = onTalkNowClick,
          shape = RoundedCornerShape(50),
          color = Color.White,
          shadowElevation = 1.dp,
          modifier = Modifier
            .height(42.dp)
            .testTag("hero_talk_now_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Headphones,
              contentDescription = null,
              tint = palette.primaryDark,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Talk Now",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp,
              ),
              color = palette.primaryDark,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TopicFilterPillsRow(
  selectedTopic: String,
  onSelectTopic: (String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val topics = listOf(
    "Anxiety" to Icons.Rounded.Eco,
    "Stress" to Icons.Outlined.Thunderstorm,
    "Studies" to Icons.Outlined.MenuBook,
    "Family" to Icons.Outlined.Home,
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState())
      .padding(horizontal = 18.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    topics.forEach { (label, icon) ->
      val selected = selectedTopic.equals(label, ignoreCase = true)
      Surface(
        onClick = { onSelectTopic(label) },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.primary else palette.card,
        border = if (selected) null else BorderStroke(1.dp, palette.chipOutline),
        modifier = Modifier
          .height(40.dp)
          .testTag("topic_pill_${label.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else palette.primaryDark,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
              fontSize = 13.5.sp,
            ),
            color = if (selected) Color.White else palette.primaryDark,
          )
        }
      }
    }
  }
}

@Composable
private fun LiveCommunityStrip(
  onMomentClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BrandHeavyText(
        text = "Live Community",
        color = palette.textPrimary,
        fontSize = 19.5.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(palette.onlineGreen)
        )
        Text(
          text = "12k+ online",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
          ),
          color = palette.onlineGreen,
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Clean Instagram-style tap-to-view student moment circles
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("live_community_avatars"),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      defaultCampusMoments.forEachIndexed { index, moment ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onMomentClick(index) }
            .padding(vertical = 2.dp),
        ) {
          Box(contentAlignment = Alignment.BottomEnd) {
            Box(
              modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .border(2.dp, palette.primary, CircleShape)
                .padding(3.dp),
            ) {
              AvatarImage(
                avatarKey = moment.avatarKey,
                contentDescription = "${moment.name} campus moment",
                modifier = Modifier
                  .fillMaxSize()
                  .clip(CircleShape),
              )
            }
            if (index == defaultCampusMoments.lastIndex) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.primary,
                modifier = Modifier.offset(x = 2.dp, y = 1.dp),
              ) {
                Text(
                  text = "+1.2k",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                  ),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                )
              }
            } else {
              Box(
                modifier = Modifier
                  .offset(x = (-2).dp, y = (-2).dp)
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(palette.onlineGreen)
                  .border(2.dp, palette.background, CircleShape)
              )
            }
          }
          Spacer(modifier = Modifier.height(5.dp))
          Text(
            text = moment.name,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.5.sp,
            ),
            color = palette.textPrimary,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun VoiceRoomHomeCard(
  onJoinClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(15.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(
            modifier = Modifier
              .size(7.dp)
              .clip(CircleShape)
              .background(palette.liveRed)
          )
          Text(
            text = "LIVE",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.7.sp,
              fontSize = 11.5.sp,
            ),
            color = palette.liveRed,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        BrandHeavyText(
          text = "Voice Room",
          color = palette.textPrimary,
          fontSize = 18.sp,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Peer Support • 87 talking",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
          ),
          color = palette.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = onJoinClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(40.dp)
          .testTag("home_join_voice_button"),
      ) {
        Text(
          text = "Join Now",
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
          ),
          color = Color.White,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(17.dp),
        )
      }
    }
  }
}

@Composable
private fun BreathingHomeCard(
  isActive: Boolean,
  secondsLeft: Int,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val progress = if (isActive) (60 - secondsLeft) / 60f else 0.60f
  val animatedProgress by animateFloatAsState(targetValue = progress, label = "breathing_progress")

  Surface(
    onClick = onToggle,
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.testTag("home_breathing_card"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(15.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Icon(
          imageVector = Icons.Rounded.Air,
          contentDescription = null,
          tint = palette.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        BrandHeavyText(
          text = "1-min Breathing",
          color = palette.textPrimary,
          fontSize = 17.sp,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = if (isActive) "Inhale • Exhale slowly" else "Guided calm exercise",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
          ),
          color = palette.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .size(70.dp)
          .align(Alignment.CenterHorizontally),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stroke = 6.dp.toPx()
          val diameter = size.minDimension - stroke
          val topLeft = Offset(stroke / 2f, stroke / 2f)
          drawArc(
            color = palette.border,
            startAngle = 140f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
          )
          drawArc(
            color = palette.primary,
            startAngle = 140f,
            sweepAngle = 260f * animatedProgress.coerceIn(0.05f, 1f),
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = if (isActive) "${secondsLeft}s" else "60%",
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 14.5.sp,
            ),
            color = palette.textPrimary,
          )
          Text(
            text = if (isActive) "Stop" else "Start",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = palette.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun DailyStoryCard(
  post: AwaazPostEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("featured_story_card"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AvatarImage(
        avatarKey = post.authorAvatarKey,
        imageUri = post.imageUri,
        contentDescription = post.title,
        modifier = Modifier
          .width(92.dp)
          .height(76.dp)
          .clip(RoundedCornerShape(14.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = post.featureEnum.badge,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
          ),
          color = palette.primary,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = post.title,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 21.sp,
          ),
          color = palette.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = post.readTimeLabel.ifBlank { "by ${post.authorName}" },
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
          color = palette.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun DailyQuoteCard(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  val quotes = remember {
    listOf(
      "Small progress every day still moves you forward. Be proud of showing up." to "Daily Reminder",
      "Asking for help is a sign of strength, never weakness." to "Peer Support",
      "Pause, unclench your shoulders, and take one slow breath." to "Calm Moment",
      "Your voice matters here — someone on campus feels just like you today." to "Awaaz Community",
    )
  }
  var index by remember { mutableIntStateOf(0) }
  val (quoteText, tag) = quotes[index]

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = palette.softTint,
    border = BorderStroke(1.dp, palette.border),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.FormatQuote,
        contentDescription = null,
        tint = palette.primary,
        modifier = Modifier.size(26.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = tag.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
          ),
          color = palette.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = quoteText,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
            lineHeight = 19.sp,
          ),
          color = palette.textPrimary,
        )
      }
      IconButton(
        onClick = { index = (index + 1) % quotes.size },
        modifier = Modifier.size(34.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = "Next quote",
          tint = palette.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

private data class FeatureTileData(
  val feature: FeatureType,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val previewDrawableRes: Int? = null,
)

@Composable
private fun FeatureQuickTile(
  data: FeatureTileData,
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 0.5.dp,
    modifier = modifier.testTag("feature_tile_${data.feature.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.padding(11.dp)) {
      if (data.previewDrawableRes != null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(RoundedCornerShape(12.dp)),
        ) {
          Image(
            painter = painterResource(id = data.previewDrawableRes),
            contentDescription = data.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = palette.primary.copy(alpha = 0.9f),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(6.dp),
          ) {
            Text(
              text = "$count",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(palette.softTint),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = data.icon,
              contentDescription = data.title,
              tint = palette.primary,
              modifier = Modifier.size(18.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = palette.pill,
          ) {
            Text(
              text = "$count",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
      }
      Text(
        text = data.title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = data.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MoodQuestionHomeCard(
  currentMood: String,
  onSubmit: (mood: String, prompt: String, note: String, isPrivate: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val moods = listOf("Calm", "Anxious", "Stressed", "Motivated", "Grateful")
  var selectedMood by remember(currentMood) { mutableStateOf(currentMood) }
  var note by remember { mutableStateOf("") }
  var isPrivate by remember { mutableStateOf(true) }
  var savedBanner by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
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
        Column {
          Text(
            text = "Daily Mood Question",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          Text(
            text = "How is your heart feeling today?",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Icon(
          imageVector = Icons.Rounded.Favorite,
          contentDescription = null,
          tint = palette.primary,
          modifier = Modifier.size(20.dp),
        )
      }

      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        moods.forEach { mood ->
          val active = selectedMood == mood
          Surface(
            onClick = {
              selectedMood = mood
              savedBanner = false
            },
            shape = RoundedCornerShape(14.dp),
            color = if (active) palette.primary else palette.pill,
            border = if (active) null else BorderStroke(1.dp, palette.chipOutline),
          ) {
            Text(
              text = mood,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (active) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = note,
        onValueChange = {
          note = it
          savedBanner = false
        },
        placeholder = { Text("Write a short reflection (optional)...") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
          Text("Private", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
          Switch(
            checked = isPrivate,
            onCheckedChange = { isPrivate = it },
            colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
          )
        }

        Button(
          onClick = {
            onSubmit(selectedMood, "How is your heart feeling today?", note, isPrivate)
            note = ""
            savedBanner = true
          },
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        ) {
          if (savedBanner) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Saved")
          } else {
            Text("Check In")
          }
        }
      }
    }
  }
}
