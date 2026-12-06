package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CreateStudentIdScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VoiceAndHelpScreen
import com.example.ui.screens.WelcomeVoiceBanner
import com.example.ui.sheets.CreatePostSheet
import com.example.ui.sheets.NotificationsSheet
import com.example.ui.sheets.PostDetailAndReviewSheet
import com.example.ui.sheets.PostSettingsSheet
import com.example.ui.sheets.SosSupportSheet
import com.example.ui.sheets.StoryMomentViewerDialog
import com.example.ui.sheets.ThemeAndFontSheet
import com.example.ui.sheets.WelcomeVoiceStudioSheet
import com.example.ui.theme.AwaazTheme
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AwaazViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      AwaazTheme(
        themePreset = state.themePreset,
        fontPreset = state.fontPreset,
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
  val hasCreatedId by viewModel.hasCreatedIdState.collectAsStateWithLifecycle()
  val voiceLang by viewModel.voiceLangState.collectAsStateWithLifecycle()
  val voiceTone by viewModel.voiceToneState.collectAsStateWithLifecycle()
  val postReactions by viewModel.postReactionsState.collectAsStateWithLifecycle()
  val palette = LocalAwaazPalette.current

  val voiceGreeter = remember { AwaazVoiceGreeter(context) }
  var hasCustomVoice by remember { mutableStateOf(voiceGreeter.hasCustomVoiceRecording()) }
  DisposableEffect(voiceGreeter) {
    onDispose { voiceGreeter.release() }
  }

  var currentTab by remember { mutableStateOf(AwaazTab.HOME) }
  var showCreateSheet by remember { mutableStateOf(false) }
  var createInitialFeature by remember { mutableStateOf(FeatureType.COMMUNITY) }
  var showSosSheet by remember { mutableStateOf(false) }
  var showThemeSheet by remember { mutableStateOf(false) }
  var showVoiceStudioSheet by remember { mutableStateOf(false) }
  var showNotificationsSheet by remember { mutableStateOf(false) }
  var showManualNewIdScreen by remember { mutableStateOf(false) }
  var showWelcomeBanner by remember { mutableStateOf(false) }
  var welcomedName by remember { mutableStateOf("") }
  var activeStoryMomentIndex by remember { mutableStateOf<Int?>(null) }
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

  val activeDetailPost: AwaazPostEntity? = remember(state.posts, detailPostId) {
    detailPostId?.let { id -> state.posts.firstOrNull { it.id == id } }
  }
  val activeSettingsPost: AwaazPostEntity? = remember(state.posts, settingsPostId) {
    settingsPostId?.let { id -> state.posts.firstOrNull { it.id == id } }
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
            onSelectTopic = viewModel::selectTopic,
            onTalkNowClick = { showSosSheet = true },
            onJoinVoiceRoomClick = { currentTab = AwaazTab.VOICE },
            onOpenCommunityFeature = { feature ->
              viewModel.selectFeatureFilter(feature)
              currentTab = AwaazTab.COMMUNITY
            },
            onOpenPostDetail = { post -> detailPostId = post.id },
            onToggleBreathing = viewModel::updateBreathingTimer,
            onBreathingCompleted = viewModel::recordCompletedBreathingSession,
            onSubmitMoodCheckIn = viewModel::submitMoodCheckIn,
            onOpenThemePicker = { showThemeSheet = true },
            onOpenNotifications = { showNotificationsSheet = true },
            onOpenStoryMoment = { index -> activeStoryMomentIndex = index },
            onQuickCreatePost = {
              createInitialFeature = FeatureType.COMMUNITY
              showCreateSheet = true
            },
            onProfileClick = { currentTab = AwaazTab.PROFILE },
          )

          AwaazTab.VOICE -> VoiceAndHelpScreen(
            state = state,
            onSelectRoom = viewModel::selectVoiceRoom,
            onSendMessage = viewModel::sendVoiceMessage,
            onToggleBreathing = viewModel::updateBreathingTimer,
          )

          AwaazTab.COMMUNITY -> CommunityScreen(
            state = state,
            onSelectFeature = viewModel::selectFeatureFilter,
            onTogglePrivateOnly = viewModel::toggleShowPrivateOnly,
            onCreatePostClick = {
              createInitialFeature = state.selectedFeatureFilter ?: FeatureType.COMMUNITY
              showCreateSheet = true
            },
            postReactions = postReactions,
            onToggleLike = viewModel::toggleLike,
            onReactToPost = viewModel::reactToPost,
            onToggleBookmark = viewModel::toggleBookmark,
            onOpenPostDetail = { post -> detailPostId = post.id },
            onOpenPostSettings = { post -> settingsPostId = post.id },
            onContributeFundraiser = viewModel::contributeToFundraiser,
          )

          AwaazTab.PROFILE -> ProfileScreen(
            state = state,
            onSaveProfile = viewModel::updateProfile,
            onOpenThemePicker = { showThemeSheet = true },
            selectedVoiceLang = voiceLang,
            hasCustomVoice = hasCustomVoice,
            onToggleVoiceLang = {
              val next = if (voiceLang == WelcomeVoiceLang.URDU) WelcomeVoiceLang.ENGLISH else WelcomeVoiceLang.URDU
              viewModel.setVoiceLang(next)
            },
            onOpenVoiceStudio = { showVoiceStudioSheet = true },
            onReplayWelcomeVoice = {
              val name = state.userProfile.displayName
              welcomedName = name
              showWelcomeBanner = true
              voiceGreeter.speakWelcome(name, voiceLang, voiceTone)
            },
            onCreateNewId = { showManualNewIdScreen = true },
            postReactions = postReactions,
            onToggleLike = viewModel::toggleLike,
            onReactToPost = viewModel::reactToPost,
            onToggleBookmark = viewModel::toggleBookmark,
            onOpenPostDetail = { post -> detailPostId = post.id },
            onOpenPostSettings = { post -> settingsPostId = post.id },
            onContributeFundraiser = viewModel::contributeToFundraiser,
          )
        }

        AwaazBottomNavBar(
          currentTab = currentTab,
          onSelectTab = { currentTab = it },
          onSosClick = { showSosSheet = true },
          modifier = Modifier.align(Alignment.BottomCenter),
        )

        WelcomeVoiceBanner(
          visible = showWelcomeBanner && hasCreatedId && !showManualNewIdScreen,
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
        selectedTheme = state.themePreset,
        selectedFont = state.fontPreset,
        onSelectTheme = viewModel::setThemePreset,
        onSelectFont = viewModel::setFontPreset,
        onDismiss = { showThemeSheet = false },
      )
    }

    if (showNotificationsSheet) {
      NotificationsSheet(
        onMarkAllRead = viewModel::markNotificationsRead,
        onOpenVoiceRoom = {
          showNotificationsSheet = false
          currentTab = AwaazTab.VOICE
        },
        onOpenFundraising = {
          showNotificationsSheet = false
          viewModel.selectFeatureFilter(FeatureType.FUNDRAISING)
          currentTab = AwaazTab.COMMUNITY
        },
        onOpenNotes = {
          showNotificationsSheet = false
          viewModel.selectFeatureFilter(FeatureType.NOTES)
          currentTab = AwaazTab.COMMUNITY
        },
        onDismiss = { showNotificationsSheet = false },
      )
    }

    if (activeStoryMomentIndex != null) {
      StoryMomentViewerDialog(
        initialIndex = activeStoryMomentIndex ?: 0,
        onDismiss = { activeStoryMomentIndex = null },
      )
    }

    if (showCreateSheet) {
      CreatePostSheet(
        defaultPrivate = state.userProfile.defaultPrivatePosts,
        defaultAllowReviews = state.userProfile.defaultAllowReviews,
        initialFeature = createInitialFeature,
        onDismiss = { showCreateSheet = false },
        onPublish = { feature, topic, mood, title, body, imgUri, isPriv, allowComm, allowRev, loc, contact, target ->
          viewModel.createPost(
            featureType = feature,
            topicTag = topic,
            moodTag = mood,
            title = title,
            body = body,
            imageUri = imgUri,
            isPrivate = isPriv,
            allowComments = allowComm,
            allowReviews = allowRev,
            locationLabel = loc,
            contactOrCommissionInfo = contact,
            targetAmount = target,
          )
          showCreateSheet = false
          viewModel.selectFeatureFilter(feature)
          currentTab = AwaazTab.COMMUNITY
        },
      )
    }

    if (activeDetailPost != null) {
      PostDetailAndReviewSheet(
        post = activeDetailPost,
        comments = state.commentsByPostId[activeDetailPost.id].orEmpty(),
        onDismiss = { detailPostId = null },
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
        onSaveSettings = { isPrivate, allowComments, allowReviews, moodTag ->
          viewModel.updatePostSettings(
            postId = activeSettingsPost.id,
            isPrivate = isPrivate,
            allowComments = allowComments,
            allowReviews = allowReviews,
            moodTag = moodTag,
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
        onJoinVoiceRoom = {
          showSosSheet = false
          currentTab = AwaazTab.VOICE
        },
        onStartBreathing = {
          showSosSheet = false
          viewModel.updateBreathingTimer(true, 60)
          currentTab = AwaazTab.VOICE
        },
        onPostHelpRequest = {
          showSosSheet = false
          createInitialFeature = FeatureType.HELP
          showCreateSheet = true
        },
      )
    }

    // New user Student ID creation screen with female voice welcome on completion
    if (!state.isSplashVisible && (!hasCreatedId || showManualNewIdScreen)) {
      CreateStudentIdScreen(
        initialName = if (showManualNewIdScreen) "" else "",
        initialDepartment = state.userProfile.campusDepartment,
        selectedVoiceLang = voiceLang,
        hasCustomVoice = hasCustomVoice,
        onSelectVoiceLang = viewModel::setVoiceLang,
        onOpenVoiceStudio = { showVoiceStudioSheet = true },
        canDismiss = showManualNewIdScreen,
        onDismiss = { showManualNewIdScreen = false },
        onComplete = { chosenName, chosenDept ->
          viewModel.completeStudentIdSetup(chosenName, chosenDept)
          showManualNewIdScreen = false
          currentTab = AwaazTab.HOME
          welcomedName = chosenName
          showWelcomeBanner = true
          voiceGreeter.speakWelcome(chosenName, voiceLang, voiceTone)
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
