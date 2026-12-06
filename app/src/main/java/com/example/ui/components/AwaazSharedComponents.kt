package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AddModerator
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Razor-sharp, completely clean bold text (no blurry stroke outline or muddy glow).
 * Uses the active theme typography font family with true native ExtraBold / Black weight.
 */
@Composable
fun BrandHeavyText(
  text: String,
  color: Color,
  fontSize: TextUnit,
  modifier: Modifier = Modifier,
  letterSpacing: TextUnit = (-0.4).sp,
  lineHeight: TextUnit = TextUnit.Unspecified,
  @Suppress("UNUSED_PARAMETER") strokeWidth: Dp = 0.dp,
  fontWeight: FontWeight = FontWeight.ExtraBold,
  maxLines: Int = 1,
  softWrap: Boolean = maxLines > 1,
) {
  Text(
    text = text,
    style = MaterialTheme.typography.headlineMedium.copy(
      fontWeight = fontWeight,
      fontSynthesis = FontSynthesis.All,
      fontSize = fontSize,
      lineHeight = if (lineHeight == TextUnit.Unspecified) fontSize * 1.18f else lineHeight,
      letterSpacing = letterSpacing,
    ),
    color = color,
    maxLines = maxLines,
    softWrap = softWrap,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@Composable
fun AvatarImage(
  avatarKey: String,
  imageUri: String? = null,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val drawableId = when {
    imageUri == "drawable:img_hero_student" -> R.drawable.img_hero_student
    imageUri == "drawable:img_avatar_ayesha" -> R.drawable.img_avatar_ayesha
    imageUri == "drawable:img_avatar_maya" -> R.drawable.img_avatar_maya
    imageUri == "drawable:img_avatar_zara" -> R.drawable.img_avatar_zara
    imageUri == "drawable:img_lost_found" -> R.drawable.img_lost_found
    imageUri == "drawable:img_notes_exchange" -> R.drawable.img_notes_exchange
    imageUri == "drawable:img_student_community" -> R.drawable.img_student_community
    imageUri == "drawable:img_help_assistance" -> R.drawable.img_help_assistance
    imageUri == "drawable:img_fundraising_aid" -> R.drawable.img_fundraising_aid
    imageUri == "drawable:img_food_samosa" -> R.drawable.img_food_samosa
    imageUri == "drawable:img_food_biryani" -> R.drawable.img_food_biryani
    imageUri == "drawable:img_food_pizza" -> R.drawable.img_food_pizza
    imageUri == "drawable:img_food_shawarma" -> R.drawable.img_food_shawarma
    imageUri == "drawable:img_food_burger" -> R.drawable.img_food_burger
    imageUri == null -> when (avatarKey) {
      "maya" -> R.drawable.img_avatar_maya
      "zara" -> R.drawable.img_avatar_zara
      else -> R.drawable.img_avatar_ayesha
    }
    else -> null
  }

  if (drawableId != null) {
    Image(
      painter = painterResource(id = drawableId),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    AsyncImage(
      model = imageUri,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  }
}

@Composable
fun AwaazBrandHeader(
  userName: String,
  unreadNotifications: Int = 0,
  onThemeClick: () -> Unit = {},
  onNotificationsClick: () -> Unit = {},
  onAvatarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val greeting = remember {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    when {
      hour < 12 -> "Good morning"
      hour < 17 -> "Good afternoon"
      else -> "Good evening"
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 18.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Crisp Official AWAAZ Brand Wordmark (clean, zero glow, ultra-sharp bold)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.primary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Awaaz Brand Logo",
            tint = Color.White,
            modifier = Modifier.size(23.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          BrandHeavyText(
            text = "AWAAZ",
            color = palette.primaryDark,
            fontSize = 27.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Black,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "Official Verified Platform",
            tint = palette.verifiedBlue,
            modifier = Modifier
              .size(18.dp)
              .offset(y = (-4).dp),
          )
        }
      }

      // Clean right utility cluster: Theme Picker + Notifications + Profile Avatar
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          onClick = onThemeClick,
          shape = CircleShape,
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .size(38.dp)
            .testTag("header_theme_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Palette,
              contentDescription = "Change theme and font",
              tint = palette.primary,
              modifier = Modifier.size(19.dp),
            )
          }
        }

        Box {
          Surface(
            onClick = onNotificationsClick,
            shape = CircleShape,
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .size(38.dp)
              .testTag("header_notifications_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Campus notifications",
                tint = palette.primary,
                modifier = Modifier.size(19.dp),
              )
            }
          }
          if (unreadNotifications > 0) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 1.dp, y = (-1).dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(palette.liveRed)
                .border(1.5.dp, palette.background, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "$unreadNotifications",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
              )
            }
          }
        }

        AvatarImage(
          avatarKey = "ayesha",
          contentDescription = "$userName profile portrait",
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(1.5.dp, palette.border, CircleShape)
            .clickable(onClick = onAvatarClick)
            .testTag("header_profile_button"),
        )
      }
    }

    // Subtle crisp greeting line right below the brand bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$greeting, $userName",
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 14.5.sp,
        ),
        color = palette.textPrimary,
      )
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.softTint,
      ) {
        Text(
          text = "v1.0 BETA",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
          ),
          color = palette.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}

enum class AwaazTab(val route: String, val label: String) {
  HOME("home", "Home"),
  VOICE("voice", "Voice"),
  COMMUNITY("community", "Community"),
  PROFILE("profile", "Profile"),
}

@Composable
fun AwaazBottomNavBar(
  currentTab: AwaazTab,
  onSelectTab: (AwaazTab) -> Unit,
  onSosClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 12.dp, vertical = 6.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = palette.card,
      shadowElevation = 4.dp,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier
        .fillMaxWidth()
        .height(68.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NavTabItem(
          label = AwaazTab.HOME.label,
          selected = currentTab == AwaazTab.HOME,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Outlined.Home,
          testTag = "nav_home",
          onClick = { onSelectTab(AwaazTab.HOME) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = AwaazTab.VOICE.label,
          selected = currentTab == AwaazTab.VOICE,
          selectedIcon = Icons.Rounded.Mic,
          unselectedIcon = Icons.Outlined.Mic,
          testTag = "nav_voice",
          onClick = { onSelectTab(AwaazTab.VOICE) },
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(74.dp))
        NavTabItem(
          label = AwaazTab.COMMUNITY.label,
          selected = currentTab == AwaazTab.COMMUNITY,
          selectedIcon = Icons.Rounded.Groups,
          unselectedIcon = Icons.Outlined.PeopleOutline,
          testTag = "nav_community",
          onClick = { onSelectTab(AwaazTab.COMMUNITY) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = AwaazTab.PROFILE.label,
          selected = currentTab == AwaazTab.PROFILE,
          selectedIcon = Icons.Rounded.Person,
          unselectedIcon = Icons.Outlined.PersonOutline,
          testTag = "nav_profile",
          onClick = { onSelectTab(AwaazTab.PROFILE) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Crisp elevated SOS button (clean border, zero heavy glow)
    Surface(
      onClick = onSosClick,
      shape = CircleShape,
      color = palette.primary,
      shadowElevation = 5.dp,
      border = BorderStroke(3.dp, palette.background),
      modifier = Modifier
        .offset(y = (-22).dp)
        .size(68.dp)
        .testTag("nav_sos_button"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AddModerator,
          contentDescription = "Emergency SOS and Peer Help",
          tint = Color.White,
          modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
          text = "SOS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            letterSpacing = 0.7.sp,
          ),
          color = Color.White,
        )
      }
    }
  }
}

@Composable
private fun NavTabItem(
  label: String,
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Column(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp)
      .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = if (selected) selectedIcon else unselectedIcon,
      contentDescription = label,
      tint = if (selected) palette.primary else palette.textSecondary,
      modifier = Modifier.size(23.dp),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        fontSize = 11.sp,
      ),
      color = if (selected) palette.primary else palette.textSecondary,
      maxLines = 1,
    )
  }
}

@Composable
fun AwaazSplashOverlay(
  visible: Boolean,
  onFinished: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var startAnim by remember { mutableStateOf(false) }
  val logoScale by animateFloatAsState(
    targetValue = if (startAnim) 1f else 0.78f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "splash_logo_scale",
  )

  LaunchedEffect(visible) {
    if (visible) {
      startAnim = true
      delay(1100L)
      onFinished()
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(palette.background),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.scale(logoScale),
      ) {
        Surface(
          shape = RoundedCornerShape(28.dp),
          shadowElevation = 6.dp,
          modifier = Modifier.size(104.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_awaaz_icon),
            contentDescription = "AWAAZ Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          BrandHeavyText(
            text = "AWAAZ",
            color = palette.primaryDark,
            fontSize = 40.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Black,
          )
          Spacer(modifier = Modifier.width(5.dp))
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "Official Verified Brand",
            tint = palette.verifiedBlue,
            modifier = Modifier
              .size(22.dp)
              .offset(y = (-6).dp),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Safe Student Community",
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
          ),
          color = palette.textSecondary,
        )
      }
    }
  }
}
