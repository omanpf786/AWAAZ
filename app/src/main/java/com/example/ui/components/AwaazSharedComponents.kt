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
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu
import kotlinx.coroutines.delay
import java.util.Calendar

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
    imageUri == "drawable:img_hero_purple_1797259621931" -> R.drawable.img_hero_purple_1797259621931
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
    imageUri == "drawable:img_shop_samosa_platter_1797259622126" -> R.drawable.img_shop_samosa_platter_1797259622126
    imageUri == "drawable:img_shop_stationery_1797259624942" -> R.drawable.img_shop_stationery_1797259624942
    imageUri == "drawable:img_blood_donation_1797259621677" -> R.drawable.img_blood_donation_1797259621677
    imageUri == "drawable:img_help_story_fee_1797259625723" -> R.drawable.img_help_story_fee_1797259625723
    imageUri.isNullOrBlank() -> when (avatarKey) {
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
  userPhotoUri: String? = null,
  unreadNotifications: Int = 0,
  onSosClick: () -> Unit = {},
  onNotificationsClick: () -> Unit = {},
  onAvatarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val greeting = remember(isUrdu) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    if (isUrdu) {
      when {
        hour < 12 -> "صبح بخیر"
        hour < 17 -> "سہ پہر بخیر"
        else -> "شام بخیر"
      }
    } else {
      when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 18.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(palette.primary, palette.primarySoft),
              )
            )
            .border(
              width = 1.dp,
              color = Color.White.copy(alpha = 0.24f),
              shape = RoundedCornerShape(13.dp),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Awaaz Brand Logo",
            tint = palette.onPrimary,
            modifier = Modifier.size(21.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          BrandHeavyText(
            text = "AWAAZ",
            color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
            fontSize = 26.sp,
            letterSpacing = 0.8.sp,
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

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          onClick = onSosClick,
          shape = RoundedCornerShape(50),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
          modifier = Modifier
            .height(38.dp)
            .testTag("header_sos_helpline_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.HeadsetMic,
              contentDescription = "Customer Helpline & SOS",
              tint = palette.primary,
              modifier = Modifier.size(17.dp),
            )
            Text(
              text = "SOS",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.primary,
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
          imageUri = userPhotoUri,
          contentDescription = "$userName profile portrait",
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(
              width = 2.dp,
              brush = Brush.linearGradient(listOf(palette.primary, palette.primarySoft)),
              shape = CircleShape,
            )
            .clickable(onClick = onAvatarClick)
            .testTag("header_profile_button"),
        )
      }
    }

    Text(
      text = buildAnnotatedString {
        withStyle(
          SpanStyle(
            color = palette.textSecondary,
            fontWeight = FontWeight.Medium,
          )
        ) {
          append("$greeting, ")
        }
        withStyle(
          SpanStyle(
            color = palette.textPrimary,
            fontWeight = FontWeight.Bold,
          )
        ) {
          append(userName)
        }
      },
      style = MaterialTheme.typography.titleSmall.copy(
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

enum class AwaazTab(val route: String, val label: String) {
  HOME("home", "Home"),
  COMMUNITY("community", "Community"),
  HELP("help", "Help"),
  SHOP("shop", "Shop"),
  PROFILE("profile", "Profile"),
}

@Composable
fun AwaazBottomNavBar(
  currentTab: AwaazTab,
  onSelectTab: (AwaazTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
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
      shadowElevation = if (palette.isDark) 10.dp else 5.dp,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier
        .fillMaxWidth()
        .height(70.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NavTabItem(
          label = if (isUrdu) "ہوم" else AwaazTab.HOME.label,
          selected = currentTab == AwaazTab.HOME,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Outlined.Home,
          testTag = "nav_home",
          onClick = { onSelectTab(AwaazTab.HOME) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = if (isUrdu) "کمیونٹی" else AwaazTab.COMMUNITY.label,
          selected = currentTab == AwaazTab.COMMUNITY,
          selectedIcon = Icons.Rounded.Groups,
          unselectedIcon = Icons.Outlined.PeopleOutline,
          testTag = "nav_community",
          onClick = { onSelectTab(AwaazTab.COMMUNITY) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = if (isUrdu) "مدد" else AwaazTab.HELP.label,
          selected = currentTab == AwaazTab.HELP,
          selectedIcon = Icons.Rounded.SupportAgent,
          unselectedIcon = Icons.Outlined.SupportAgent,
          testTag = "nav_help",
          onClick = { onSelectTab(AwaazTab.HELP) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = if (isUrdu) "شاپ" else AwaazTab.SHOP.label,
          selected = currentTab == AwaazTab.SHOP,
          selectedIcon = Icons.Rounded.Storefront,
          unselectedIcon = Icons.Outlined.Storefront,
          testTag = "nav_shop",
          onClick = { onSelectTab(AwaazTab.SHOP) },
          modifier = Modifier.weight(1f),
        )
        NavTabItem(
          label = if (isUrdu) "پروفائل" else AwaazTab.PROFILE.label,
          selected = currentTab == AwaazTab.PROFILE,
          selectedIcon = Icons.Rounded.Person,
          unselectedIcon = Icons.Outlined.PersonOutline,
          testTag = "nav_profile",
          onClick = { onSelectTab(AwaazTab.PROFILE) },
          modifier = Modifier.weight(1f),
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
      .padding(vertical = 4.dp)
      .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(14.dp))
        .background(if (selected) palette.softTint else Color.Transparent)
        .padding(horizontal = 12.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = label,
        tint = if (selected) palette.primary else palette.textSecondary,
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
        fontSize = 10.5.sp,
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
      delay(950L)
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
            color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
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
          text = if (LocalIsUrdu.current) "محفوظ طلبہ کمیونٹی" else "Safe Student Community",
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
          ),
          color = palette.textSecondary,
        )
      }
    }
  }
}
