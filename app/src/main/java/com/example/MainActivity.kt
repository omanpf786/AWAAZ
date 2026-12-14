package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AwaazPostEntity
import com.example.data.FeatureType
import com.example.ui.AwaazViewModel
import com.example.ui.AwaazVoiceGreeter
import com.example.ui.WelcomeVoiceLang
import com.example.ui.components.AwaazBottomNavBar
import com.example.ui.components.AwaazSplashOverlay
import com.example.ui.components.AwaazTab
import com.example.ui.screens.AuthAndOnboardingScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SupportAndLostScreen
import com.example.ui.screens.WelcomeVoiceBanner
import com.example.ui.sheets.AiHelplineSheet
import com.example.ui.sheets.CreatePollSheet
import com.example.ui.sheets.CreatePostSheet
import com.example.ui.sheets.HelpStoriesSheet
import com.example.ui.sheets.LegalModerationQueueSheet
import com.example.ui.sheets.MyProfilePostsDialog
import com.example.ui.sheets.NotificationsSheet
import com.example.ui.sheets.PostDetailAndReviewSheet
import com.example.ui.sheets.PostSettingsSheet
import com.example.ui.sheets.SosSupportSheet
import com.example.ui.sheets.ThemeAndFontSheet
import com.example.ui.sheets.UserPublicProfileSheet
import com.example.ui.sheets.WelcomeVoiceStudioSheet
import com.example.ui.theme.AwaazTheme
import com.example.ui.theme.AwaazThemeMode
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AwaazViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val voiceLang by viewModel.voiceLangState.collectAsStateWithLifecycle()
      val isDark = state.themeMode != AwaazThemeMode.LIGHT

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle = if (isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
          },
          navigationBarStyle = if (isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
          },
        )
      }

      AwaazTheme(
        themeMode = state.themeMode,
        fontPreset = state.fontPreset,
        isUrdu = voiceLang == WelcomeVoiceLang.URDU,
      ) {
        AwaazApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun AwaazApp(viewModel: AwaazViewModel = viewModel()) {
  val context = LocalContext.current
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isAuthBusy by viewModel.isAuthBusyState.collectAsStateWithLifecycle()
  val authError by viewModel.authErrorState.collectAsStateWithLifecycle()
  val voiceLang by viewModel.voiceLangState.collectAsStateWithLifecycle()
  val voiceTone by viewModel.voiceToneState.collectAsStateWithLifecycle()
  val postReactions by viewModel.postReactionsState.collectAsStateWithLifecycle()
  val isAiHelpBusy by viewModel.isAiHelpBusyState.collectAsStateWithLifecycle()
  val palette = LocalAwaazPalette.current

  val voiceGreeter = remember { AwaazVoiceGreeter(context) }
  var hasCustomVoice by remember { mutableStateOf(voiceGreeter.hasCustomVoiceRecording()) }
  DisposableEffect(voiceGreeter) {
    onDispose { voiceGreeter.release() }
  }

  var currentTab by remember { mutableStateOf(AwaazTab.HOME) }
  var helpInitialSegment by remember { mutableIntStateOf(0) }
  var communityPollsOnly by remember { mutableStateOf(false) }

  var showCreateSheet by remember { mutableStateOf(false) }
  var createInitialFeature by remember { mutableStateOf(FeatureType.COMMUNITY) }
  var createInitialIssueCategory by remember { mutableStateOf("") }
  var showCreatePollSheet by remember { mutableStateOf(false) }

  var showSosSheet by remember { mutableStateOf(false) }
  var showThemeSheet by remember { mutableStateOf(false) }
  var showVoiceStudioSheet by remember { mutableStateOf(false) }
  var showNotificationsSheet by remember { mutableStateOf(false) }
  var showMyProfilePostsDialog by remember { mutableStateOf(false) }
  var viewingAuthorProfile by remember { mutableStateOf<Pair<String, String>?>(null) }
  var showModerationQueueSheet by remember { mutableStateOf(false) }
  var showAiHelplineSheet by remember { mutableStateOf(false) }
  var aiHelplineInitialTab by remember { mutableIntStateOf(0) }
  var showHelpStoriesSheet by remember { mutableStateOf(false) }
  var showWelcomeBanner by remember { mutableStateOf(false) }
  var welcomedName by remember { mutableStateOf("") }
  var detailPostId by remember { mutableStateOf<Long?>(null) }
  var settingsPostId by remember { mutableStateOf<Long?>(null) }

  LaunchedEffect(showWelcomeBanner, welcomedName) {
    if (showWelcomeBanner) {
      delay(5500L)
      showWelcomeBanner = false
    }
  }

  if (currentTab != AwaazTab.HOME) {
    BackHandler {
      currentTab = AwaazTab.HOME
    }
  }

  val activeDetailPost: AwaazPostEntity? = remember(
    state.posts,
    detailPostId,
    state.userProfile.userId,
    state.userProfile.displayName,
  ) {
    detailPostId?.let { id ->
      state.posts.firstOrNull { it.id == id && state.canViewPost(it) }
    }
  }
  val activeSettingsPost: AwaazPostEntity? = remember(
    state.posts,
    settingsPostId,
    state.userProfile.userId,
    state.userProfile.displayName,
  ) {
    settingsPostId?.let { id ->
      state.posts.firstOrNull { it.id == id && state.isOwnedByCurrentUser(it) }
    }
  }

  val onAuthWelcome: (String) -> Unit = { chosenName ->
    currentTab = AwaazTab.HOME
    welcomedName = chosenName
    showWelcomeBanner = true
    voiceGreeter.speakWelcome(chosenName, voiceLang, voiceTone)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      containerColor = palette.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .windowInsetsPadding(WindowInsets.statusBars),
      ) {
        when (currentTab) {
          AwaazTab.HOME -> HomeScreen(
            state = state,
            onGetHelpClick = {
              helpInitialSegment = 0
              currentTab = AwaazTab.HELP
            },
            onGiveHelpClick = {
              helpInitialSegment = 1
              currentTab = AwaazTab.HELP
            },
            onOpenBloodDonation = {
              helpInitialSegment = 2
              currentTab = AwaazTab.HELP
            },
            onOpenShop = {
              currentTab = AwaazTab.SHOP
            },
            onOpenHelpStories = {
              showHelpStoriesSheet = true
            },
            onOpenLostAndFound = {
              helpInitialSegment = 3
              currentTab = AwaazTab.HELP
            },
            onOpenStudyHub = {
              communityPollsOnly = false
              viewModel.selectFeatureFilter(FeatureType.NOTES)
              currentTab = AwaazTab.COMMUNITY
            },
            onOpenSosHelpline = { showSosSheet = true },
            onToggleBreathing = viewModel::toggleBreathingSession,
            onUpdateReminder = viewModel::updateReminderSettings,
            onSendTestReminder = viewModel::sendTestReminderNow,
            onOpenNotifications = { showNotificationsSheet = true },
            onProfileClick = { currentTab = AwaazTab.PROFILE },
          )

          AwaazTab.HELP -> SupportAndLostScreen(
            state = state,
            postReactions = postReactions,
            initialSegment = helpInitialSegment,
            onReportLostOrFound = { isFound ->
              createInitialFeature = FeatureType.LOST_FOUND
              createInitialIssueCategory = if (isFound) "Found" else "Lost"
              showCreateSheet = true
            },
            onReportHelpOrIssue = { category ->
              createInitialFeature = FeatureType.HELP
              createInitialIssueCategory = category
              showCreateSheet = true
            },
            onOpenAiHelpline = { tab ->
              aiHelplineInitialTab = tab
              showAiHelplineSheet = true
            },
            onOpenHelpStories = { showHelpStoriesSheet = true },
            onRegisterBloodDonor = viewModel::registerBloodDonor,
            onToggleBloodAvailability = viewModel::toggleBloodDonorAvailability,
            onContributeFundraiser = viewModel::contributeToFundraiser,
            onToggleLike = viewModel::toggleLike,
            onReactToPost = viewModel::reactToPost,
            onToggleBookmark = viewModel::toggleBookmark,
            onToggleResolved = viewModel::togglePostResolved,
            onOpenPostDetail = { post -> detailPostId = post.id },
            onOpenPostSettings = { post ->
              if (state.isOwnedByCurrentUser(post)) {
                settingsPostId = post.id
              }
            },
            onAuthorClick = { authorName, avatarKey ->
              viewingAuthorProfile = authorName to avatarKey
            },
          )

          AwaazTab.SHOP -> ShopScreen(
            state = state,
            onCreateShop = { shopName, keeperName, cat, desc, loc, phone, isPriv, photoUri, prodName, prodPrice ->
              viewModel.createShop(
                context = context,
                shopName = shopName,
                shopkeeperName = keeperName,
                category = cat,
                description = desc,
                locationLabel = loc,
                contactPhone = phone,
                isPhonePrivate = isPriv,
                photoUri = photoUri,
                firstProductName = prodName,
                firstProductPricePkr = prodPrice,
              )
            },
            onAddProduct = { shopId, name, pricePkr, photoUri, badge ->
              viewModel.addShopProduct(
                context = context,
                shopId = shopId,
                name = name,
                pricePkr = pricePkr,
                photoUri = photoUri,
                badge = badge,
              )
            },
            onTogglePhonePrivacy = viewModel::toggleShopPhonePrivacy,
            onSendContactRequest = viewModel::sendShopContactRequest,
            onRespondContactRequest = viewModel::respondToShopContactRequest,
          )

          AwaazTab.COMMUNITY -> CommunityScreen(
            state = state,
            onSelectFeature = { feature ->
              communityPollsOnly = false
              viewModel.selectFeatureFilter(feature)
            },
            showPollsOnly = communityPollsOnly,
            onTogglePollsOnly = { pollsOnly -> communityPollsOnly = pollsOnly },
            onTogglePrivateOnly = viewModel::toggleShowPrivateOnly,
            onCreatePostClick = {
              val currentFeature = state.selectedFeatureFilter
              createInitialFeature = if (
                currentFeature != null &&
                currentFeature != FeatureType.LOST_FOUND &&
                currentFeature != FeatureType.HELP
              ) {
                currentFeature
              } else {
                FeatureType.COMMUNITY
              }
              createInitialIssueCategory = ""
              showCreateSheet = true
            },
            onCreatePollClick = { showCreatePollSheet = true },
            onVotePoll = viewModel::voteOnPoll,
            onDeletePoll = viewModel::deletePoll,
            postReactions = postReactions,
            onToggleLike = viewModel::toggleLike,
            onReactToPost = viewModel::reactToPost,
            onToggleBookmark = viewModel::toggleBookmark,
            onOpenPostDetail = { post -> detailPostId = post.id },
            onOpenPostSettings = { post ->
              if (state.isOwnedByCurrentUser(post)) {
                settingsPostId = post.id
              }
            },
            onAuthorClick = { authorName, avatarKey ->
              viewingAuthorProfile = authorName to avatarKey
            },
            onOpenModerationQueue = { showModerationQueueSheet = true },
            onContributeFundraiser = viewModel::contributeToFundraiser,
          )

          AwaazTab.PROFILE -> ProfileScreen(
            state = state,
            onSaveProfile = viewModel::updateProfile,
            onUpdateProfilePhoto = { uri -> viewModel.updateProfilePhoto(context, uri) },
            onSelectThemeMode = viewModel::setThemeMode,
            onOpenThemePicker = { showThemeSheet = true },
            selectedVoiceLang = voiceLang,
            hasCustomVoice = hasCustomVoice,
            onToggleVoiceLang = {
              val next = if (voiceLang == WelcomeVoiceLang.URDU) {
                WelcomeVoiceLang.ENGLISH
              } else {
                WelcomeVoiceLang.URDU
              }
              viewModel.setVoiceLang(next)
            },
            onOpenVoiceStudio = { showVoiceStudioSheet = true },
            onReplayWelcomeVoice = {
              val name = state.userProfile.displayName
              welcomedName = name
              showWelcomeBanner = true
              voiceGreeter.speakWelcome(name, voiceLang, voiceTone)
            },
            onOpenMyProfilePosts = { showMyProfilePostsDialog = true },
            onOpenModerationQueue = { showModerationQueueSheet = true },
            onToggleLegalModeration = viewModel::setRequireLegalModeration,
            onSignOut = {
              viewModel.signOut(context)
              currentTab = AwaazTab.HOME
            },
          )
        }

        AwaazBottomNavBar(
          currentTab = currentTab,
          onSelectTab = { nextTab ->
            if (nextTab == AwaazTab.HELP) {
              helpInitialSegment = 0
            }
            currentTab = nextTab
          },
          modifier = Modifier.align(Alignment.BottomCenter),
        )

        WelcomeVoiceBanner(
          visible = showWelcomeBanner && state.isAuthenticated,
          userName = welcomedName.ifBlank { state.userProfile.displayName },
          voiceLang = voiceLang,
          onReplayVoice = {
            voiceGreeter.speakWelcome(
              welcomedName.ifBlank { state.userProfile.displayName },
              voiceLang,
              voiceTone,
            )
          },
          onDismiss = { showWelcomeBanner = false },
          modifier = Modifier.align(Alignment.TopCenter),
        )
      }
    }

    if (showThemeSheet) {
      ThemeAndFontSheet(
        selectedMode = state.themeMode,
        selectedFont = state.fontPreset,
        onSelectMode = viewModel::setThemeMode,
        onSelectFont = viewModel::setFontPreset,
        onDismiss = { showThemeSheet = false },
      )
    }

    if (showNotificationsSheet) {
      NotificationsSheet(
        onMarkAllRead = viewModel::markNotificationsRead,
        onOpenLostAndFound = {
          showNotificationsSheet = false
          helpInitialSegment = 3
          currentTab = AwaazTab.HELP
        },
        onOpenFundraising = {
          showNotificationsSheet = false
          communityPollsOnly = false
          viewModel.selectFeatureFilter(FeatureType.FUNDRAISING)
          currentTab = AwaazTab.COMMUNITY
        },
        onOpenNotes = {
          showNotificationsSheet = false
          communityPollsOnly = false
          viewModel.selectFeatureFilter(FeatureType.NOTES)
          currentTab = AwaazTab.COMMUNITY
        },
        onDismiss = { showNotificationsSheet = false },
      )
    }

    if (showHelpStoriesSheet) {
      HelpStoriesSheet(
        stories = state.helpStories,
        onToggleLike = viewModel::toggleHelpStoryLike,
        onShareStory = viewModel::incrementHelpStoryShares,
        onUploadStory = { title, caption, category, videoUri, thumbUri ->
          viewModel.createHelpStory(
            context = context,
            title = title,
            caption = caption,
            category = category,
            videoUri = videoUri,
            thumbnailUri = thumbUri,
          )
        },
        onDismiss = { showHelpStoriesSheet = false },
      )
    }

    if (showCreateSheet) {
      CreatePostSheet(
        defaultPrivate = state.userProfile.defaultPrivatePosts,
        defaultAllowReviews = state.userProfile.defaultAllowReviews,
        initialFeature = createInitialFeature,
        initialIssueCategory = createInitialIssueCategory,
        onDismiss = { showCreateSheet = false },
        onPublish = { feature, topic, issueCategory, title, body, imgUri, vidUri, isPriv, allowComm, allowRev, loc, contact, target ->
          viewModel.createPost(
            context = context,
            featureType = feature,
            topicTag = topic,
            issueCategory = issueCategory,
            title = title,
            body = body,
            imageUri = imgUri,
            videoUri = vidUri,
            isPrivate = isPriv,
            allowComments = allowComm,
            allowReviews = allowRev,
            locationLabel = loc,
            contactOrCommissionInfo = contact,
            targetAmount = target,
          )
          showCreateSheet = false
          if (feature == FeatureType.LOST_FOUND || feature == FeatureType.HELP) {
            helpInitialSegment = if (feature == FeatureType.LOST_FOUND) 3 else 0
            currentTab = AwaazTab.HELP
          } else {
            communityPollsOnly = false
            viewModel.selectFeatureFilter(feature)
            currentTab = AwaazTab.COMMUNITY
          }
        },
      )
    }

    if (showCreatePollSheet) {
      CreatePollSheet(
        onDismiss = { showCreatePollSheet = false },
        onPublishPoll = { question, topic, options ->
          viewModel.createPoll(question = question, topicTag = topic, options = options)
          showCreatePollSheet = false
          communityPollsOnly = true
          viewModel.selectFeatureFilter(null)
          currentTab = AwaazTab.COMMUNITY
        },
      )
    }

    if (showMyProfilePostsDialog) {
      MyProfilePostsDialog(
        state = state,
        postReactions = postReactions,
        onDismiss = { showMyProfilePostsDialog = false },
        onToggleLike = viewModel::toggleLike,
        onReactToPost = viewModel::reactToPost,
        onToggleBookmark = viewModel::toggleBookmark,
        onToggleResolved = viewModel::togglePostResolved,
        onOpenPostDetail = { post ->
          showMyProfilePostsDialog = false
          detailPostId = post.id
        },
        onOpenPostSettings = { post ->
          if (state.isOwnedByCurrentUser(post)) {
            showMyProfilePostsDialog = false
            settingsPostId = post.id
          }
        },
        onContributeFundraiser = viewModel::contributeToFundraiser,
      )
    }

    val authorTarget = viewingAuthorProfile
    if (authorTarget != null) {
      UserPublicProfileSheet(
        authorName = authorTarget.first,
        authorAvatarKey = authorTarget.second,
        posts = state.posts,
        commentsByPostId = state.commentsByPostId,
        postReactions = postReactions,
        onToggleLike = viewModel::toggleLike,
        onReactToPost = viewModel::reactToPost,
        onToggleBookmark = viewModel::toggleBookmark,
        onOpenPostDetail = { post ->
          viewingAuthorProfile = null
          detailPostId = post.id
        },
        onContributeFundraiser = viewModel::contributeToFundraiser,
        onDismiss = { viewingAuthorProfile = null },
      )
    }

    if (showModerationQueueSheet) {
      LegalModerationQueueSheet(
        posts = state.posts,
        requireLegalCheck = state.requireLegalModeration,
        onToggleRequireLegalCheck = viewModel::setRequireLegalModeration,
        onApproveLegal = viewModel::approvePostLegal,
        onRejectIllegal = viewModel::rejectPostIllegal,
        onDismiss = { showModerationQueueSheet = false },
      )
    }

    if (showAiHelplineSheet) {
      AiHelplineSheet(
        userName = state.userProfile.displayName,
        tickets = state.helpTickets,
        isBusy = isAiHelpBusy,
        initialTab = aiHelplineInitialTab,
        onAskAiHelp = viewModel::askAiHelpDesk,
        onEscalateSpecialIssue = viewModel::escalateSpecialTicket,
        onAssistantReply = viewModel::sendAssistantReply,
        onDismiss = { showAiHelplineSheet = false },
      )
    }

    if (activeDetailPost != null) {
      PostDetailAndReviewSheet(
        post = activeDetailPost,
        comments = state.commentsByPostId[activeDetailPost.id].orEmpty(),
        onDismiss = { detailPostId = null },
        onAuthorClick = {
          val author = activeDetailPost.authorName to activeDetailPost.authorAvatarKey
          detailPostId = null
          viewingAuthorProfile = author
        },
        onToggleLike = { viewModel.toggleLike(activeDetailPost.id) },
        onAddCommentOrReview = { text, rating, isReview ->
          viewModel.addCommentOrReview(activeDetailPost.id, text, rating, isReview)
        },
        onContributeFundraiser = { amount ->
          viewModel.contributeToFundraiser(activeDetailPost.id, amount)
        },
      )
    }

    if (activeSettingsPost != null) {
      PostSettingsSheet(
        post = activeSettingsPost,
        onDismiss = { settingsPostId = null },
        onSaveSettings = { isPrivate, allowComments, allowReviews ->
          viewModel.updatePostSettings(
            postId = activeSettingsPost.id,
            isPrivate = isPrivate,
            allowComments = allowComments,
            allowReviews = allowReviews,
          )
          settingsPostId = null
        },
        onDeletePost = {
          viewModel.deletePost(activeSettingsPost.id)
          settingsPostId = null
        },
      )
    }

    if (showSosSheet) {
      SosSupportSheet(
        onDismiss = { showSosSheet = false },
        onStartBreathing = {
          showSosSheet = false
          viewModel.startBreathingSession()
          currentTab = AwaazTab.HOME
        },
        onReportConfidentialIssue = {
          showSosSheet = false
          createInitialFeature = FeatureType.HELP
          createInitialIssueCategory = "Confidential Report"
          showCreateSheet = true
        },
        onOpenCustomerHelpline = {
          showSosSheet = false
          aiHelplineInitialTab = 0
          showAiHelplineSheet = true
        },
        onOpenHelpDesk = {
          showSosSheet = false
          helpInitialSegment = 0
          currentTab = AwaazTab.HELP
        },
      )
    }

    if (!state.isSplashVisible && !state.isAuthenticated) {
      AuthAndOnboardingScreen(
        initialDepartment = state.userProfile.campusDepartment,
        selectedVoiceLang = voiceLang,
        hasCustomVoice = hasCustomVoice,
        isAuthBusy = isAuthBusy,
        authError = authError,
        onClearError = viewModel::clearAuthError,
        onSelectVoiceLang = viewModel::setVoiceLang,
        onOpenVoiceStudio = { showVoiceStudioSheet = true },
        onContinueWithGoogle = {
          viewModel.signInWithGoogle(context, onSuccess = onAuthWelcome)
        },
        onLogin = { email, password ->
          viewModel.loginLocalAccount(email, password, onSuccess = onAuthWelcome)
        },
        onRegister = { name, email, password, confirmPassword, department, gender, ageText ->
          viewModel.registerLocalAccount(
            name = name,
            email = email,
            password = password,
            confirmPassword = confirmPassword,
            department = department,
            gender = gender,
            ageText = ageText,
            onSuccess = onAuthWelcome,
          )
        },
      )
    }

    if (showVoiceStudioSheet) {
      WelcomeVoiceStudioSheet(
        userName = state.userProfile.displayName,
        voiceGreeter = voiceGreeter,
        selectedLang = voiceLang,
        selectedTone = voiceTone,
        onSelectLang = viewModel::setVoiceLang,
        onSelectTone = viewModel::setVoiceTone,
        onCustomVoiceChanged = { saved -> hasCustomVoice = saved },
        onDismiss = { showVoiceStudioSheet = false },
      )
    }

    AwaazSplashOverlay(
      visible = state.isSplashVisible,
      onFinished = viewModel::dismissSplash,
    )
  }
}
