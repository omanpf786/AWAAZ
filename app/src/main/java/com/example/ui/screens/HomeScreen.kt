package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeatureType
import com.example.notifications.DailyReminderScheduler
import com.example.ui.AwaazUiState
import com.example.ui.ReminderSettings
import com.example.ui.components.AwaazBrandHeader
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu
import java.util.Locale

private data class HomeQuickSearchMatch(
  val title: String,
  val subtitle: String,
  val badge: String,
  val accent: Color,
  val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
  state: AwaazUiState,
  onGetHelpClick: () -> Unit,
  onGiveHelpClick: () -> Unit,
  onOpenBloodDonation: () -> Unit,
  onOpenShop: () -> Unit,
  onOpenHelpStories: () -> Unit,
  onOpenLostAndFound: () -> Unit,
  onOpenStudyHub: () -> Unit,
  onOpenSosHelpline: () -> Unit,
  onToggleBreathing: () -> Unit,
  onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int, message: String) -> Unit,
  onSendTestReminder: () -> Boolean,
  onOpenNotifications: () -> Unit,
  onProfileClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val context = LocalContext.current
  var searchQuery by remember { mutableStateOf("") }
  var reminderFeedback by remember { mutableStateOf<String?>(null) }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      onUpdateReminder(
        true,
        state.reminder.hour,
        state.reminder.minute,
        state.reminder.message,
      )
      reminderFeedback = "Daily reminder enabled at ${formatReminderTime(state.reminder.hour, state.reminder.minute)}."
    } else {
      reminderFeedback = "Notification permission denied. Enable notifications in Android Settings."
    }
  }

  val openLostCount = remember(state.posts) {
    state.posts.count { state.isPublicApproved(it) && it.featureEnum == FeatureType.LOST_FOUND && !it.isResolved }
  }
  val studyCount = remember(state.posts) {
    state.posts.count { state.isPublicApproved(it) && it.featureEnum == FeatureType.NOTES }
  }
  val donorCount = remember(state.bloodDonors) {
    state.bloodDonors.count { it.isAvailable }
  }

  val searchMatches = remember(searchQuery, state.shopProfiles, state.bloodDonors, state.helpStories, state.posts) {
    val q = searchQuery.trim()
    if (q.isEmpty()) {
      emptyList()
    } else {
      val list = mutableListOf<HomeQuickSearchMatch>()
      val shortcutCatalog = listOf(
        HomeQuickSearchMatch("Get Help", "Ask for academic, hostel, or confidential help", "Help", palette.primary, onGetHelpClick),
        HomeQuickSearchMatch("Give Help", "Support classmates or volunteer in peer aid", "Help", palette.onlineGreen, onGiveHelpClick),
        HomeQuickSearchMatch("Blood Donation", "$donorCount verified campus blood donors ready", "Blood", palette.liveRed, onOpenBloodDonation),
        HomeQuickSearchMatch("Campus Shop", "${state.shopProfiles.size} vibrant food & stationery shops", "Shop", palette.gold, onOpenShop),
        HomeQuickSearchMatch("Help Stories", "${state.helpStories.size} inspiring help video stories", "Stories", palette.accentMagenta, onOpenHelpStories),
        HomeQuickSearchMatch("Lost & Found", "$openLostCount open lost or found campus items", "Lost & Found", palette.accentCyan, onOpenLostAndFound),
        HomeQuickSearchMatch("Study Hub", "$studyCount verified study notes & past papers", "Study", palette.verifiedBlue, onOpenStudyHub),
      )
      list += shortcutCatalog.filter {
        it.title.contains(q, true) || it.subtitle.contains(q, true) || it.badge.contains(q, true)
      }
      state.shopProfiles
        .filter { it.shopName.contains(q, true) || it.category.contains(q, true) || it.description.contains(q, true) }
        .take(3)
        .forEach { shop ->
          list += HomeQuickSearchMatch(shop.shopName, "${shop.category} • ${shop.locationLabel}", "Shop", palette.gold, onOpenShop)
        }
      state.bloodDonors
        .filter { it.bloodGroup.contains(q, true) || it.donorName.contains(q, true) || it.campusZone.contains(q, true) }
        .take(3)
        .forEach { donor ->
          list += HomeQuickSearchMatch("${donor.bloodGroup} • ${donor.donorName}", donor.campusZone, "Blood", palette.liveRed, onOpenBloodDonation)
        }
      state.helpStories
        .filter { it.title.contains(q, true) || it.category.contains(q, true) }
        .take(2)
        .forEach { story ->
          list += HomeQuickSearchMatch(story.title, "${story.category} • by ${story.authorName}", "Story", palette.accentMagenta, onOpenHelpStories)
        }
      list.take(6)
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(bottom = 104.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Clean VIP Header: AWAAZ + SOS/Helpline + Notification + Profile
    item {
      AwaazBrandHeader(
        userName = state.userProfile.displayName,
        userPhotoUri = state.userProfile.photoUri,
        unreadNotifications = state.unreadNotifications,
        onSosClick = onOpenSosHelpline,
        onNotificationsClick = onOpenNotifications,
        onAvatarClick = onProfileClick,
      )
    }

    // 2. Clean Search Bar on Home Page
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = {
            Text(
              text = if (isUrdu) "مدد، بلڈ، شاپس، نوٹس تلاش کریں..." else "Search help, blood, shops, notes...",
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Search AWAAZ",
              tint = palette.primary,
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.textSecondary)
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = palette.card,
            unfocusedContainerColor = palette.card,
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_search_input"),
        )

        if (searchQuery.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              if (searchMatches.isEmpty()) {
                Text(
                  text = "No matching shortcuts, shops, or donors for \"${searchQuery.trim()}\".",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                  modifier = Modifier.padding(6.dp),
                )
              } else {
                searchMatches.forEach { match ->
                  Surface(
                    onClick = {
                      searchQuery = ""
                      match.onClick()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.pill,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = match.title,
                          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                          color = palette.textPrimary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = match.subtitle,
                          style = MaterialTheme.typography.labelSmall,
                          color = palette.textSecondary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = match.accent.copy(alpha = 0.14f),
                      ) {
                        Text(
                          text = match.badge,
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                          color = match.accent,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // 3. VIP Purple Safe-Space Hero Card
    item {
      HeroSafeSpaceCard(
        onGetSupportClick = onGetHelpClick,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
    }

    // 4. Essential Feature Shortcuts (Clean, VIP, Colorful — Zero Community Post Clutter)
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BrandHeavyText(
            text = if (isUrdu) "اہم سروسز" else "Essential Services",
            color = palette.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.softTint,
            border = BorderStroke(1.dp, palette.border),
          ) {
            Text(
              text = if (isUrdu) "7 شارٹ کٹس" else "7 Shortcuts",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HomeShortcutTile(
            icon = Icons.Rounded.SupportAgent,
            title = if (isUrdu) "مدد لیں" else "Get Help",
            subtitle = if (isUrdu) "طلبہ اور فوری معاونت" else "Peer & urgent support",
            accentColor = palette.primary,
            testTag = "home_shortcut_get_help",
            onClick = onGetHelpClick,
            modifier = Modifier.weight(1f),
          )
          HomeShortcutTile(
            icon = Icons.Rounded.VolunteerActivism,
            title = if (isUrdu) "مدد کریں" else "Give Help",
            subtitle = if (isUrdu) "ساتھی طلبہ کی مدد کریں" else "Help fellow students",
            accentColor = palette.onlineGreen,
            testTag = "home_shortcut_give_help",
            onClick = onGiveHelpClick,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HomeShortcutTile(
            icon = Icons.Rounded.Bloodtype,
            title = if (isUrdu) "خون عطیہ" else "Blood Donation",
            subtitle = if (isUrdu) "$donorCount ڈونرز دستیاب" else "$donorCount donors ready",
            accentColor = palette.liveRed,
            testTag = "home_shortcut_blood",
            onClick = onOpenBloodDonation,
            modifier = Modifier.weight(1f),
          )
          HomeShortcutTile(
            icon = Icons.Rounded.Storefront,
            title = if (isUrdu) "شاپ" else "Shop",
            subtitle = if (isUrdu) "${state.shopProfiles.size} اسٹالز موجود" else "${state.shopProfiles.size} vibrant stalls",
            accentColor = palette.gold,
            testTag = "home_shortcut_shop",
            onClick = onOpenShop,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HomeShortcutTile(
            icon = Icons.Rounded.PlayCircle,
            title = if (isUrdu) "ہیلپ اسٹوریز" else "Help Stories",
            subtitle = if (isUrdu) "${state.helpStories.size} متاثرکن ویڈیوز" else "${state.helpStories.size} kindness videos",
            accentColor = palette.accentMagenta,
            testTag = "home_shortcut_help_stories",
            onClick = onOpenHelpStories,
            modifier = Modifier.weight(1f),
          )
          HomeShortcutTile(
            icon = Icons.Rounded.Backpack,
            title = if (isUrdu) "گمشدہ اشیاء" else "Lost & Found",
            subtitle = if (isUrdu) "$openLostCount فعال پوسٹس" else "$openLostCount active items",
            accentColor = palette.accentCyan,
            testTag = "home_shortcut_lost_found",
            onClick = onOpenLostAndFound,
            modifier = Modifier.weight(1f),
          )
        }

        // Full-width Study Hub shortcut
        Surface(
          onClick = onOpenStudyHub,
          shape = RoundedCornerShape(20.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          shadowElevation = 1.dp,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_shortcut_study_hub"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.verifiedBlue.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = "Study Hub",
                tint = palette.verifiedBlue,
                modifier = Modifier.size(23.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isUrdu) "اسٹڈی ہب" else "Study Hub",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
              )
              Text(
                text = if (isUrdu) {
                  "$studyCount تصدیق شدہ کلاس نوٹس، کتابیں اور ماضی کے پرچے"
                } else {
                  "$studyCount verified class notes, books & past papers"
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = palette.primary,
            )
          }
        }
      }
    }

    // 5. Compact 1-Minute Guided Breathing Card
    item {
      BreathingHomeCard(
        isActive = state.isBreathingActive,
        secondsLeft = state.breathingSecondsLeft,
        completedCount = state.userProfile.breathingSessionsDone,
        onToggle = onToggleBreathing,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
    }

    // 6. Clean Daily Positive Reminder Card
    item {
      DailyReminderNotificationCard(
        reminder = state.reminder,
        feedback = reminderFeedback,
        onToggleEnabled = { wantEnable ->
          if (wantEnable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
              !DailyReminderScheduler.hasNotificationPermission(context)
            ) {
              notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onUpdateReminder(
                true,
                state.reminder.hour,
                state.reminder.minute,
                state.reminder.message,
              )
              reminderFeedback = "Daily reminder scheduled for ${formatReminderTime(state.reminder.hour, state.reminder.minute)}."
            }
          } else {
            onUpdateReminder(
              false,
              state.reminder.hour,
              state.reminder.minute,
              state.reminder.message,
            )
            reminderFeedback = "Daily reminder paused."
          }
        },
        onCycleTime = {
          val presets = listOf(8 to 0, 9 to 0, 14 to 0, 20 to 0)
          val currentIdx = presets.indexOfFirst { it.first == state.reminder.hour && it.second == state.reminder.minute }
          val next = presets[(currentIdx + 1) % presets.size]
          onUpdateReminder(state.reminder.enabled, next.first, next.second, state.reminder.message)
          if (state.reminder.enabled) {
            reminderFeedback = "Reminder updated to ${formatReminderTime(next.first, next.second)}."
          }
        },
        onTestNow = {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !DailyReminderScheduler.hasNotificationPermission(context)
          ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          } else {
            val sent = onSendTestReminder()
            reminderFeedback = if (sent) {
              "Reminder notification sent! Check your notification shade."
            } else {
              "Enable notifications in device settings to preview alerts."
            }
          }
        },
        modifier = Modifier.padding(horizontal = 18.dp),
      )
    }
  }
}

@Composable
private fun HeroSafeSpaceCard(
  onGetSupportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val gradientStart = if (palette.isDark) Color(0xFF1A090F) else Color(0xFF310B15)
  val gradientMid = if (palette.isDark) Color(0xFF38121E) else Color(0xFF4F1725)

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = gradientStart,
    border = BorderStroke(
      width = 1.dp,
      color = if (palette.isDark) palette.border else gradientMid.copy(alpha = 0.35f),
    ),
    shadowElevation = 5.dp,
    modifier = modifier
      .fillMaxWidth()
      .height(198.dp),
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
              0.0f to gradientStart,
              0.45f to gradientMid.copy(alpha = 0.94f),
              0.66f to gradientMid.copy(alpha = 0.38f),
              0.86f to Color.Transparent,
              1.0f to Color.Transparent,
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.fillMaxWidth(0.72f)) {
          BrandHeavyText(
            text = if (isUrdu) "آپ اکیلے نہیں ہیں" else "You are not alone",
            color = Color.White,
            fontSize = 20.5.sp,
            lineHeight = 25.sp,
            letterSpacing = (-0.35).sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
          )
          Spacer(modifier = Modifier.height(7.dp))
          Text(
            text = if (isUrdu) {
              "آپ یہاں محفوظ ہیں۔\nمدد حاصل کریں یا کسی مسئلے کی اطلاع دیں۔"
            } else {
              "You're safe here.\nFind help or report an issue."
            },
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.5.sp,
              lineHeight = 19.sp,
            ),
            color = Color.White.copy(alpha = 0.93f),
          )
        }

        Surface(
          onClick = onGetSupportClick,
          shape = RoundedCornerShape(50),
          color = Color.White,
          shadowElevation = 3.dp,
          modifier = Modifier
            .height(40.dp)
            .testTag("hero_find_help_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = Color(0xFF360B15),
              modifier = Modifier.size(17.dp),
            )
            Text(
              text = if (isUrdu) "مدد حاصل کریں" else "Find Help",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
              ),
              color = Color(0xFF360B15),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HomeShortcutTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(accentColor.copy(alpha = if (palette.isDark) 0.18f else 0.11f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accentColor,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          ),
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.5.sp,
            lineHeight = 14.5.sp,
          ),
          color = palette.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun BreathingHomeCard(
  isActive: Boolean,
  secondsLeft: Int,
  completedCount: Int,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val progress = if (isActive) (60 - secondsLeft) / 60f else 0f
  val animatedProgress by animateFloatAsState(targetValue = progress, label = "breathing_progress")

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_breathing_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.size(66.dp),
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
            sweepAngle = 260f * (if (isActive) animatedProgress.coerceIn(0.05f, 1f) else 0.08f),
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
          )
        }
        Icon(
          imageVector = Icons.Rounded.Air,
          contentDescription = null,
          tint = palette.primary,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        BrandHeavyText(
          text = if (isUrdu) "1 منٹ سانس کی مشق" else "1-min Guided Breathing",
          color = palette.textPrimary,
          fontSize = 16.5.sp,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = if (isActive) {
            if (isUrdu) {
              val phase = if ((secondsLeft / 4) % 2 == 0) "گہرا سانس لیں..." else "آہستہ سانس چھوڑیں..."
              "${secondsLeft} سیکنڈ باقی • $phase"
            } else {
              val phase = if ((secondsLeft / 4) % 2 == 0) "Inhale deeply..." else "Exhale slowly..."
              "${secondsLeft}s remaining • $phase"
            }
          } else {
            if (isUrdu) "پرسکون سیشن • $completedCount مکمل" else "Single calm session • $completedCount completed"
          },
          style = MaterialTheme.typography.bodySmall,
          color = if (isActive) palette.primary else palette.textSecondary,
        )
      }

      Button(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isActive) palette.liveRed else palette.primary,
          contentColor = if (isActive) Color.White else palette.onPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        modifier = Modifier.testTag("home_breathing_toggle_button"),
      ) {
        Text(
          text = when {
            isActive && isUrdu -> "روکیں"
            isActive -> "Stop"
            isUrdu -> "شروع کریں"
            else -> "Start"
          },
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun DailyReminderNotificationCard(
  reminder: ReminderSettings,
  feedback: String?,
  onToggleEnabled: (Boolean) -> Unit,
  onCycleTime: () -> Unit,
  onTestNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val quotes = remember(isUrdu) {
    if (isUrdu) {
      listOf(
        "روزانہ کی چھوٹی پیش رفت بھی آپ کو آگے لے جاتی ہے۔ اپنے آپ پر فخر کریں۔",
        "مدد مانگنا طاقت کی علامت ہے، کمزوری کی نہیں۔",
        "رکیں، کندھوں کو ڈھیلا چھوڑیں، اور ایک گہرا سانس لیں۔",
        "یہاں آپ کی آواز اہم ہے — کیمپس میں کوئی آپ کے احساسات کو سمجھتا ہے۔",
      )
    } else {
      listOf(
        "Small progress every day still moves you forward. Be proud of showing up.",
        "Asking for help is a sign of strength, never weakness.",
        "Pause, unclench your shoulders, and take one slow breath.",
        "Your voice matters here — someone on campus understands what you are carrying.",
      )
    }
  }
  var index by remember { mutableIntStateOf(0) }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = palette.softTint,
    border = BorderStroke(1.dp, palette.border),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (reminder.enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = if (isUrdu) "روزانہ مثبت یاددہانی" else "Daily Positive Reminder",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
          )
        }
        Switch(
          checked = reminder.enabled,
          onCheckedChange = onToggleEnabled,
          colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
          modifier = Modifier.testTag("home_daily_reminder_switch"),
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.FormatQuote,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = quotes[index],
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = { index = (index + 1) % quotes.size },
            modifier = Modifier.size(32.dp),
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onCycleTime,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .weight(1f)
            .height(42.dp)
            .testTag("home_reminder_time_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = formatReminderTime(reminder.hour, reminder.minute),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
        }

        Button(
          onClick = onTestNow,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          modifier = Modifier
            .weight(1f)
            .height(42.dp)
            .testTag("home_reminder_test_button"),
        ) {
          Text(
            text = if (isUrdu) "ٹیسٹ الرٹ بھیجیں" else "Send Test Alert",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
      }

      if (feedback != null) {
        Text(
          text = feedback,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.primary,
        )
      }
    }
  }
}

fun formatReminderTime(hour: Int, minute: Int): String {
  val amPm = if (hour < 12) "AM" else "PM"
  val displayHour = when {
    hour == 0 -> 12
    hour > 12 -> hour - 12
    else -> hour
  }
  return String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)
}
