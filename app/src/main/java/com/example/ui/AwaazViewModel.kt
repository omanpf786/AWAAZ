package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiHelpRepository
import com.example.ai.HelpRoutingType
import com.example.ai.SampleAiHelpRepository
import com.example.auth.GoogleSignInHelper
import com.example.auth.GoogleSignInOutcome
import com.example.data.AuthActionResult
import com.example.data.AuthFieldTarget
import com.example.data.AwaazDatabase
import com.example.data.AwaazPostEntity
import com.example.data.AwaazRepository
import com.example.data.BloodDonorEntity
import com.example.data.CampusPollEntity
import com.example.data.FeatureType
import com.example.data.HelpStoryEntity
import com.example.data.HelpTicketEntity
import com.example.data.PollOptionEntity
import com.example.data.PostCommentEntity
import com.example.data.ShopContactRequestEntity
import com.example.data.ShopProductEntity
import com.example.data.ShopProfileEntity
import com.example.data.StudentChallengeEntity
import com.example.data.UserProfileEntity
import com.example.notifications.DailyReminderScheduler
import com.example.ui.theme.AwaazFontPreset
import com.example.ui.theme.AwaazThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class PostReaction(
  val emoji: String,
  val label: String,
  val tintHex: Long,
) {
  LIKE("👍", "Like", 0xFF1E6CE1),
  LOVE("❤️", "Love", 0xFFE02F45),
  HAHA("😂", "Haha", 0xFFD98A00),
  SAD("😢", "Sad", 0xFF5B6D92),
  CARE("🫂", "Awaaz", 0xFF6B213A),
}

data class AuthUiError(
  val message: String,
  val field: AuthFieldTarget = AuthFieldTarget.GENERAL,
)

data class PollUiModel(
  val poll: CampusPollEntity,
  val options: List<PollOptionEntity>,
  val totalVotes: Int,
  val userSelectedOptionIndex: Int?,
)

data class ReminderSettings(
  val enabled: Boolean = false,
  val hour: Int = 9,
  val minute: Int = 0,
  val message: String = "Take one calm breath today — you are not alone on AWAAZ.",
)

data class AwaazUiState(
  val posts: List<AwaazPostEntity> = emptyList(),
  val commentsByPostId: Map<Long, List<PostCommentEntity>> = emptyMap(),
  val polls: List<PollUiModel> = emptyList(),
  val challenges: List<StudentChallengeEntity> = emptyList(),
  val helpTickets: List<HelpTicketEntity> = emptyList(),
  val helpStories: List<HelpStoryEntity> = emptyList(),
  val bloodDonors: List<BloodDonorEntity> = emptyList(),
  val shopProfiles: List<ShopProfileEntity> = emptyList(),
  val shopProducts: List<ShopProductEntity> = emptyList(),
  val shopContactRequests: List<ShopContactRequestEntity> = emptyList(),
  val userProfile: UserProfileEntity = UserProfileEntity(),
  val selectedTopic: String = "All",
  val selectedFeatureFilter: FeatureType? = null,
  val showPrivateOnly: Boolean = false,
  val requireLegalModeration: Boolean = true,
  val isBreathingActive: Boolean = false,
  val breathingSecondsLeft: Int = 60,
  val isSplashVisible: Boolean = true,
  val themeMode: AwaazThemeMode = AwaazThemeMode.LIGHT,
  val fontPreset: AwaazFontPreset = AwaazFontPreset.MODERN_BOLD,
  val unreadNotifications: Int = 0,
  val isAuthenticated: Boolean = false,
  val reminder: ReminderSettings = ReminderSettings(),
) {
  fun isOwnedByCurrentUser(post: AwaazPostEntity): Boolean =
    AwaazRepository.isOwnedBy(post, userProfile.userId, userProfile.displayName)

  fun isPublicApproved(post: AwaazPostEntity): Boolean =
    !post.isPrivate && post.moderationStatus == "APPROVED"

  fun canViewPost(post: AwaazPostEntity): Boolean =
    isPublicApproved(post) || isOwnedByCurrentUser(post)
}

class AwaazViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences("awaaz_style_prefs", Context.MODE_PRIVATE)
  private val repository = AwaazRepository(
    AwaazDatabase.getInstance(application).awaazDao()
  )
  private val aiHelpRepository: AiHelpRepository = SampleAiHelpRepository()

  private val selectedTopic = MutableStateFlow("All")
  private val selectedFeatureFilter = MutableStateFlow<FeatureType?>(null)
  private val showPrivateOnly = MutableStateFlow(false)
  private val requireLegalModeration = MutableStateFlow(
    prefs.getBoolean("require_legal_moderation", true)
  )
  private val isBreathingActive = MutableStateFlow(false)
  private val breathingSecondsLeft = MutableStateFlow(60)
  private val isSplashVisible = MutableStateFlow(true)
  private var breathingJob: Job? = null

  private val isAuthenticated = MutableStateFlow(prefs.getBoolean("has_created_id", false))
  val isAuthenticatedState: StateFlow<Boolean> = isAuthenticated

  private val authError = MutableStateFlow<AuthUiError?>(null)
  val authErrorState: StateFlow<AuthUiError?> = authError

  private val isAuthBusy = MutableStateFlow(false)
  val isAuthBusyState: StateFlow<Boolean> = isAuthBusy

  private val isAiHelpBusy = MutableStateFlow(false)
  val isAiHelpBusyState: StateFlow<Boolean> = isAiHelpBusy

  private val notificationsCleared = MutableStateFlow(prefs.getBoolean("notifications_cleared", false))

  private val voiceLang = MutableStateFlow(
    runCatching {
      WelcomeVoiceLang.valueOf(
        prefs.getString("app_lang_v2", WelcomeVoiceLang.ENGLISH.name) ?: WelcomeVoiceLang.ENGLISH.name
      )
    }.getOrDefault(WelcomeVoiceLang.ENGLISH)
  )
  val voiceLangState: StateFlow<WelcomeVoiceLang> = voiceLang

  private val voiceTone = MutableStateFlow(
    runCatching {
      VoiceTonePreset.valueOf(
        prefs.getString("voice_tone", VoiceTonePreset.NATURAL_WARM.name)
          ?: VoiceTonePreset.NATURAL_WARM.name
      )
    }.getOrDefault(VoiceTonePreset.NATURAL_WARM)
  )
  val voiceToneState: StateFlow<VoiceTonePreset> = voiceTone

  private val postReactions = MutableStateFlow(loadSavedReactions())
  val postReactionsState: StateFlow<Map<Long, PostReaction>> = postReactions

  private val reminderSettings = MutableStateFlow(
    ReminderSettings(
      enabled = prefs.getBoolean("reminder_enabled", false),
      hour = prefs.getInt("reminder_hour", 9),
      minute = prefs.getInt("reminder_minute", 0),
      message = prefs.getString(
        "reminder_message",
        "Take one calm breath today — you are not alone on AWAAZ."
      ) ?: "Take one calm breath today — you are not alone on AWAAZ.",
    )
  )

  private val themeMode = MutableStateFlow(
    when (prefs.getString("theme_mode", AwaazThemeMode.LIGHT.name)) {
      "DARK", "BLACK" -> AwaazThemeMode.DARK
      else -> AwaazThemeMode.LIGHT
    }
  )

  private val fontPreset = MutableStateFlow(
    runCatching {
      AwaazFontPreset.valueOf(
        prefs.getString("font_preset", AwaazFontPreset.MODERN_BOLD.name)
          ?: AwaazFontPreset.MODERN_BOLD.name
      )
    }.getOrDefault(AwaazFontPreset.MODERN_BOLD)
  )

  private val pollsFlow = combine(
    repository.allPolls,
    repository.allPollOptions,
    repository.allPollVotes,
    repository.userProfile,
  ) { polls, options, votes, profile ->
    val currentUserId = profile?.userId ?: "local_ayesha"
    val optionsByPoll = options.groupBy { it.pollId }
    val votesByPoll = votes.filter { it.voterId == currentUserId }.associateBy { it.pollId }
    polls.map { poll ->
      val opts = optionsByPoll[poll.id].orEmpty()
      PollUiModel(
        poll = poll,
        options = opts,
        totalVotes = opts.sumOf { it.votesCount },
        userSelectedOptionIndex = votesByPoll[poll.id]?.selectedOptionIndex,
      )
    }
  }

  private val appearanceFlow = combine(
    themeMode,
    fontPreset,
  ) { mode, font ->
    mode to font
  }

  private val sessionFlow = combine(
    isBreathingActive,
    breathingSecondsLeft,
    isSplashVisible,
    isAuthenticated,
    reminderSettings,
  ) { breathing, secLeft, splash, authed, reminder ->
    SessionSlice(breathing, secLeft, splash, authed, reminder)
  }

  private val filterFlow = combine(
    selectedTopic,
    selectedFeatureFilter,
    showPrivateOnly,
    notificationsCleared,
    requireLegalModeration,
  ) { topic, feature, priv, cleared, legalCheck ->
    FilterSlice(topic, feature, priv, cleared, legalCheck)
  }

  private val campusExtrasFlow = combine(
    repository.allHelpStories,
    repository.allBloodDonors,
    repository.allShopProfiles,
    repository.allShopProducts,
    repository.allShopContactRequests,
  ) { stories, donors, shops, products, requests ->
    CampusExtrasSlice(stories, donors, shops, products, requests)
  }

  val uiState: StateFlow<AwaazUiState> = combine(
    repository.allPosts,
    repository.allComments,
    pollsFlow,
    repository.allChallenges,
    repository.allHelpTickets,
    repository.userProfile,
    appearanceFlow,
    sessionFlow,
    filterFlow,
    campusExtrasFlow,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val allPosts = values[0] as List<AwaazPostEntity>
    @Suppress("UNCHECKED_CAST")
    val comments = values[1] as List<PostCommentEntity>
    @Suppress("UNCHECKED_CAST")
    val polls = values[2] as List<PollUiModel>
    @Suppress("UNCHECKED_CAST")
    val challenges = values[3] as List<StudentChallengeEntity>
    @Suppress("UNCHECKED_CAST")
    val helpTickets = values[4] as List<HelpTicketEntity>
    val profile = (values[5] as UserProfileEntity?) ?: UserProfileEntity()
    @Suppress("UNCHECKED_CAST")
    val appearance = values[6] as Pair<AwaazThemeMode, AwaazFontPreset>
    val session = values[7] as SessionSlice
    val filters = values[8] as FilterSlice
    val extras = values[9] as CampusExtrasSlice

    val activeAlertsCount = if (filters.notificationsCleared) {
      0
    } else {
      allPosts.count {
        !it.isPrivate && it.moderationStatus == "APPROVED" &&
          (it.featureEnum == FeatureType.FUNDRAISING || it.featureEnum == FeatureType.LOST_FOUND || it.featureEnum == FeatureType.NOTES) &&
          !it.isResolved
      }.coerceAtMost(9)
    }

    AwaazUiState(
      posts = allPosts,
      commentsByPostId = comments.groupBy { it.postId },
      polls = polls,
      challenges = challenges,
      helpTickets = helpTickets,
      helpStories = extras.stories,
      bloodDonors = extras.donors,
      shopProfiles = extras.shops,
      shopProducts = extras.products,
      shopContactRequests = extras.requests,
      userProfile = profile,
      selectedTopic = filters.topic,
      selectedFeatureFilter = filters.feature,
      showPrivateOnly = filters.privateOnly,
      requireLegalModeration = filters.requireLegalModeration,
      isBreathingActive = session.breathing,
      breathingSecondsLeft = session.secondsLeft,
      isSplashVisible = session.splashVisible,
      themeMode = appearance.first,
      fontPreset = appearance.second,
      unreadNotifications = activeAlertsCount,
      isAuthenticated = session.authenticated,
      reminder = session.reminder,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = AwaazUiState(
      themeMode = themeMode.value,
      fontPreset = fontPreset.value,
      isAuthenticated = isAuthenticated.value,
      reminder = reminderSettings.value,
      requireLegalModeration = requireLegalModeration.value,
    ),
  )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
    DailyReminderScheduler.ensureChannel(application)
  }

  private fun loadSavedReactions(): Map<Long, PostReaction> {
    val raw = prefs.getString("post_reactions_map", "") ?: return emptyMap()
    if (raw.isBlank()) return emptyMap()
    val map = mutableMapOf<Long, PostReaction>()
    raw.split(";").forEach { entry ->
      val parts = entry.split("=")
      if (parts.size == 2) {
        val id = parts[0].toLongOrNull()
        val reaction = runCatching { PostReaction.valueOf(parts[1]) }.getOrNull()
        if (id != null && reaction != null) map[id] = reaction
      }
    }
    return map
  }

  private fun persistReactions(map: Map<Long, PostReaction>) {
    val serialized = map.entries.joinToString(";") { "${it.key}=${it.value.name}" }
    prefs.edit().putString("post_reactions_map", serialized).apply()
  }

  fun dismissSplash() {
    isSplashVisible.value = false
  }

  fun clearAuthError() {
    authError.value = null
  }

  fun setThemeMode(mode: AwaazThemeMode) {
    themeMode.value = mode
    prefs.edit().putString("theme_mode", mode.name).apply()
  }

  fun setFontPreset(preset: AwaazFontPreset) {
    fontPreset.value = preset
    prefs.edit().putString("font_preset", preset.name).apply()
  }

  fun setRequireLegalModeration(enabled: Boolean) {
    requireLegalModeration.value = enabled
    prefs.edit().putBoolean("require_legal_moderation", enabled).apply()
  }

  fun markNotificationsRead() {
    notificationsCleared.value = true
    prefs.edit().putBoolean("notifications_cleared", true).apply()
  }

  fun setVoiceLang(lang: WelcomeVoiceLang) {
    voiceLang.value = lang
    prefs.edit().putString("app_lang_v2", lang.name).apply()
  }

  fun setVoiceTone(tone: VoiceTonePreset) {
    voiceTone.value = tone
    prefs.edit().putString("voice_tone", tone.name).apply()
  }

  // --- Auth Flows ---
  fun registerLocalAccount(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    department: String,
    gender: String,
    ageText: String,
    onSuccess: (displayName: String) -> Unit,
  ) {
    if (password != confirmPassword) {
      authError.value = AuthUiError(
        message = "Your wrong password",
        field = AuthFieldTarget.CONFIRM_PASSWORD,
      )
      return
    }
    val parsedAge = ageText.trim().toIntOrNull()
    if (parsedAge == null || parsedAge !in 15..80) {
      authError.value = AuthUiError(
        message = "Please enter a valid age between 15 and 80.",
        field = AuthFieldTarget.AGE,
      )
      return
    }
    authError.value = null
    isAuthBusy.value = true
    viewModelScope.launch {
      when (
        val res = repository.registerLocalAccount(
          name = name,
          email = email,
          password = password,
          department = department,
          gender = gender,
          age = parsedAge,
        )
      ) {
        is AuthActionResult.Success -> {
          prefs.edit().putBoolean("has_created_id", true).apply()
          isAuthenticated.value = true
          isAuthBusy.value = false
          onSuccess(res.profile.displayName)
        }
        is AuthActionResult.Error -> {
          authError.value = AuthUiError(res.message, res.field)
          isAuthBusy.value = false
        }
      }
    }
  }

  fun loginLocalAccount(
    identifier: String,
    password: String,
    onSuccess: (displayName: String) -> Unit,
  ) {
    authError.value = null
    isAuthBusy.value = true
    viewModelScope.launch {
      when (val res = repository.loginLocalAccount(identifier, password)) {
        is AuthActionResult.Success -> {
          prefs.edit().putBoolean("has_created_id", true).apply()
          isAuthenticated.value = true
          isAuthBusy.value = false
          onSuccess(res.profile.displayName)
        }
        is AuthActionResult.Error -> {
          authError.value = AuthUiError(res.message, res.field)
          isAuthBusy.value = false
        }
      }
    }
  }

  fun signInWithGoogle(
    context: Context,
    onSuccess: (displayName: String) -> Unit,
  ) {
    authError.value = null
    isAuthBusy.value = true
    viewModelScope.launch {
      when (val outcome = GoogleSignInHelper.signInWithGoogle(context)) {
        is GoogleSignInOutcome.Success -> {
          val profile = repository.signInWithGoogleProfile(
            userId = outcome.userId,
            email = outcome.email,
            displayName = outcome.displayName,
            photoUrl = outcome.photoUrl,
          )
          prefs.edit().putBoolean("has_created_id", true).apply()
          isAuthenticated.value = true
          isAuthBusy.value = false
          onSuccess(profile.displayName)
        }
        is GoogleSignInOutcome.Cancelled -> {
          isAuthBusy.value = false
        }
        is GoogleSignInOutcome.NotConfigured -> {
          authError.value = AuthUiError(outcome.message, AuthFieldTarget.GENERAL)
          isAuthBusy.value = false
        }
        is GoogleSignInOutcome.Error -> {
          authError.value = AuthUiError(outcome.message, AuthFieldTarget.GENERAL)
          isAuthBusy.value = false
        }
      }
    }
  }

  fun signOut(context: Context) {
    viewModelScope.launch {
      GoogleSignInHelper.clearGoogleSession(context)
      prefs.edit().putBoolean("has_created_id", false).apply()
      isAuthenticated.value = false
      authError.value = null
    }
  }

  // --- Single-Session Guided Breathing ---
  fun startBreathingSession() {
    if (isBreathingActive.value) return
    breathingJob?.cancel()
    isBreathingActive.value = true
    breathingSecondsLeft.value = 60
    breathingJob = viewModelScope.launch {
      var remaining = 60
      while (remaining > 0 && isBreathingActive.value) {
        delay(1000L)
        remaining -= 1
        breathingSecondsLeft.value = remaining
      }
      if (remaining == 0 && isBreathingActive.value) {
        isBreathingActive.value = false
        breathingSecondsLeft.value = 60
        repository.incrementBreathingCount()
      }
    }
  }

  fun stopBreathingSession() {
    breathingJob?.cancel()
    breathingJob = null
    isBreathingActive.value = false
    breathingSecondsLeft.value = 60
  }

  fun toggleBreathingSession() {
    if (isBreathingActive.value) stopBreathingSession() else startBreathingSession()
  }

  // --- Daily Reminder Notifications ---
  fun updateReminderSettings(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    message: String,
  ) {
    val cleanMsg = message.trim().ifBlank {
      "Take one calm breath today — you are not alone on AWAAZ."
    }
    val next = ReminderSettings(
      enabled = enabled,
      hour = hour.coerceIn(0, 23),
      minute = minute.coerceIn(0, 59),
      message = cleanMsg,
    )
    reminderSettings.value = next
    prefs.edit()
      .putBoolean("reminder_enabled", next.enabled)
      .putInt("reminder_hour", next.hour)
      .putInt("reminder_minute", next.minute)
      .putString("reminder_message", next.message)
      .apply()

    val app = getApplication<Application>()
    val userName = uiState.value.userProfile.displayName
    if (next.enabled) {
      DailyReminderScheduler.scheduleDailyReminder(
        context = app,
        hour = next.hour,
        minute = next.minute,
        userName = userName,
        message = next.message,
      )
    } else {
      DailyReminderScheduler.cancelDailyReminder(app)
    }
  }

  fun sendTestReminderNow(): Boolean {
    val app = getApplication<Application>()
    val current = reminderSettings.value
    val userName = uiState.value.userProfile.displayName
    return DailyReminderScheduler.showReminderNotification(
      context = app,
      userName = userName,
      message = current.message,
    )
  }

  // --- Filters ---
  fun selectTopic(topic: String) {
    selectedTopic.value = topic
  }

  fun selectFeatureFilter(feature: FeatureType?) {
    selectedFeatureFilter.value = feature
  }

  fun toggleShowPrivateOnly(onlyPrivate: Boolean) {
    showPrivateOnly.value = onlyPrivate
  }

  // --- Likes & Multi-Reactions (atomic) ---
  fun toggleLike(postId: Long) {
    viewModelScope.launch {
      val nowLiked = repository.toggleLikeAtomic(postId)
      val updated = postReactions.value.toMutableMap()
      if (nowLiked) {
        updated[postId] = updated[postId] ?: PostReaction.LIKE
      } else {
        updated.remove(postId)
      }
      postReactions.value = updated
      persistReactions(updated)
    }
  }

  fun reactToPost(postId: Long, reaction: PostReaction) {
    viewModelScope.launch {
      val currentReaction = postReactions.value[postId]
      val post = uiState.value.posts.firstOrNull { it.id == postId }
      val wasLiked = post?.isLiked == true
      val updated = postReactions.value.toMutableMap()

      if (currentReaction == reaction && wasLiked) {
        repository.setPostLiked(postId, targetLiked = false)
        updated.remove(postId)
      } else {
        repository.setPostLiked(postId, targetLiked = true)
        updated[postId] = reaction
      }
      postReactions.value = updated
      persistReactions(updated)
    }
  }

  fun toggleBookmark(postId: Long) {
    viewModelScope.launch {
      repository.toggleBookmark(postId)
    }
  }

  fun createPost(
    context: Context,
    featureType: FeatureType,
    topicTag: String,
    issueCategory: String,
    title: String,
    body: String,
    imageUri: String?,
    videoUri: String? = null,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    locationLabel: String,
    contactOrCommissionInfo: String,
    targetAmount: Int,
  ) {
    val profile = uiState.value.userProfile
    val needsLegalReview = !isPrivate && requireLegalModeration.value
    viewModelScope.launch {
      val persistedImageUri = copyPickedMediaIfContentUri(context, imageUri, "awaaz_post", ".jpg")
      val persistedVideoUri = copyPickedMediaIfContentUri(context, videoUri, "awaaz_post_vid", ".mp4")
      repository.createPost(
        AwaazPostEntity(
          featureType = featureType.name,
          topicTag = topicTag,
          moodTag = "General",
          authorName = profile.displayName,
          authorId = profile.userId,
          authorAvatarKey = "ayesha",
          isVerified = true,
          title = title.trim(),
          body = body.trim(),
          imageUri = persistedImageUri,
          videoUri = persistedVideoUri,
          isPrivate = isPrivate,
          allowComments = allowComments,
          allowReviews = allowReviews,
          locationLabel = locationLabel.trim(),
          mapX = (0.2f + (System.currentTimeMillis() % 60) / 100f),
          mapY = (0.25f + (System.currentTimeMillis() % 50) / 100f),
          contactOrCommissionInfo = contactOrCommissionInfo.trim(),
          targetAmount = targetAmount,
          raisedAmount = 0,
          readTimeLabel = when {
            isPrivate -> "Private Post"
            needsLegalReview -> "Pending Legal Check"
            else -> "Just now"
          },
          issueCategory = issueCategory.trim(),
          moderationStatus = if (needsLegalReview) "PENDING" else "APPROVED",
        )
      )
    }
  }

  fun approvePostLegal(postId: Long) {
    viewModelScope.launch {
      repository.updatePostModerationStatus(postId, "APPROVED")
    }
  }

  fun rejectPostIllegal(postId: Long) {
    viewModelScope.launch {
      repository.updatePostModerationStatus(postId, "REJECTED")
    }
  }

  fun deletePost(postId: Long) {
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.deletePost(postId, profile.userId, profile.displayName)
    }
  }

  fun updatePostSettings(
    postId: Long,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
  ) {
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.updatePostSettings(
        postId = postId,
        currentUserId = profile.userId,
        currentUserName = profile.displayName,
        isPrivate = isPrivate,
        allowComments = allowComments,
        allowReviews = allowReviews,
      )
    }
  }

  fun togglePostResolved(postId: Long) {
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.togglePostResolved(postId, profile.userId, profile.displayName)
    }
  }

  fun addCommentOrReview(postId: Long, text: String, rating: Int, isReview: Boolean) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    val author = uiState.value.userProfile.displayName
    viewModelScope.launch {
      repository.addCommentOrReview(
        postId = postId,
        authorName = author,
        authorAvatarKey = "ayesha",
        text = clean,
        rating = rating,
        isReview = isReview,
      )
    }
  }

  fun contributeToFundraiser(postId: Long, amount: Int) {
    if (amount <= 0) return
    viewModelScope.launch {
      repository.contributeToFundraiser(postId, amount)
    }
  }

  // --- Polls ---
  fun createPoll(question: String, topicTag: String, options: List<String>) {
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.createPoll(
        question = question,
        topicTag = topicTag,
        options = options,
        authorId = profile.userId,
        authorName = profile.displayName,
      )
    }
  }

  fun voteOnPoll(pollId: Long, optionIndex: Int) {
    val voterId = uiState.value.userProfile.userId
    viewModelScope.launch {
      repository.voteOnPoll(pollId, voterId, optionIndex)
    }
  }

  fun deletePoll(pollId: Long) {
    val profile = uiState.value.userProfile
    val poll = uiState.value.polls.firstOrNull { it.poll.id == pollId }?.poll ?: return
    if (poll.authorId != profile.userId && !poll.authorName.equals(profile.displayName, ignoreCase = true)) return
    viewModelScope.launch {
      repository.deletePoll(pollId, profile.userId)
    }
  }

  // --- Challenges ---
  fun toggleChallengeCompleted(challengeId: Long) {
    viewModelScope.launch {
      repository.toggleChallengeCompleted(challengeId)
    }
  }

  // --- AI Help Desk & SOS Helpline ---
  fun askAiHelpDesk(query: String) {
    val clean = query.trim()
    if (clean.isEmpty() || isAiHelpBusy.value) return
    val profile = uiState.value.userProfile
    isAiHelpBusy.value = true
    viewModelScope.launch {
      val response = aiHelpRepository.generateHelpReply(profile.displayName, clean)
      val status = when (response.routingType) {
        HelpRoutingType.APP_ISSUE_AUTO_RESOLVED -> "AUTO_RESOLVED"
        HelpRoutingType.SPECIAL_ISSUE_ESCALATED -> "ESCALATED_TO_ASSISTANT"
      }
      repository.createHelpTicket(
        HelpTicketEntity(
          userId = profile.userId,
          userName = profile.displayName,
          issueType = response.suggestedCategory,
          subject = clean.take(48),
          userMessage = clean,
          aiReply = response.reply,
          status = status,
        )
      )
      isAiHelpBusy.value = false
    }
  }

  fun escalateSpecialTicket(subject: String, details: String) {
    val cleanSubject = subject.trim().ifBlank { "Special Student Support Request" }
    val cleanDetails = details.trim()
    if (cleanDetails.isEmpty()) return
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.createHelpTicket(
        HelpTicketEntity(
          userId = profile.userId,
          userName = profile.displayName,
          issueType = "Special Issue",
          subject = cleanSubject,
          userMessage = cleanDetails,
          aiReply = "[Sample AI Helper] Escalated directly to a Human Support Assistant for personalized care.",
          status = "ESCALATED_TO_ASSISTANT",
        )
      )
    }
  }

  fun sendAssistantReply(ticketId: Long, reply: String) {
    viewModelScope.launch {
      repository.replyToHelpTicket(ticketId, reply)
    }
  }

  // --- Help Stories (Short Videos) ---
  fun createHelpStory(
    context: Context,
    title: String,
    caption: String,
    category: String,
    videoUri: String?,
    thumbnailUri: String?,
  ) {
    val cleanTitle = title.trim()
    val cleanCaption = caption.trim()
    if (cleanTitle.isEmpty() || cleanCaption.isEmpty()) return
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      val savedVideo = copyPickedMediaIfContentUri(context, videoUri, "awaaz_story_vid", ".mp4")
      val savedThumb = copyPickedMediaIfContentUri(context, thumbnailUri, "awaaz_story_thumb", ".jpg")
        ?: "drawable:img_help_story_fee_1797259625723"
      repository.createHelpStory(
        HelpStoryEntity(
          authorId = profile.userId,
          authorName = profile.displayName,
          authorAvatarKey = "ayesha",
          title = cleanTitle,
          storyCaption = cleanCaption,
          category = category.ifBlank { "Student Help" },
          videoUri = savedVideo,
          thumbnailUri = savedThumb,
          durationLabel = if (savedVideo != null) "Video Clip" else "0:25",
        )
      )
    }
  }

  fun toggleHelpStoryLike(storyId: Long) {
    viewModelScope.launch {
      repository.toggleHelpStoryLike(storyId)
    }
  }

  fun incrementHelpStoryShares(storyId: Long) {
    viewModelScope.launch {
      repository.incrementHelpStoryShares(storyId)
    }
  }

  // --- Blood Donation ---
  fun registerBloodDonor(
    donorName: String,
    bloodGroup: String,
    department: String,
    campusZone: String,
    contactPhone: String,
  ) {
    val cleanName = donorName.trim().ifBlank { uiState.value.userProfile.displayName }
    val cleanPhone = contactPhone.trim()
    if (cleanPhone.isEmpty()) return
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.registerBloodDonor(
        BloodDonorEntity(
          userId = profile.userId,
          donorName = cleanName,
          bloodGroup = bloodGroup.ifBlank { "O+" },
          department = department.trim().ifBlank { profile.campusDepartment },
          campusZone = campusZone.trim().ifBlank { "Campus Help Desk" },
          contactPhone = cleanPhone,
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
        )
      )
    }
  }

  fun toggleBloodDonorAvailability(donorId: Long, isAvailable: Boolean) {
    viewModelScope.launch {
      repository.toggleBloodDonorAvailability(donorId, isAvailable)
    }
  }

  // --- Shop Profiles, Products & Contact Requests ---
  fun createShop(
    context: Context,
    shopName: String,
    shopkeeperName: String,
    category: String,
    description: String,
    locationLabel: String,
    contactPhone: String,
    isPhonePrivate: Boolean,
    photoUri: String?,
    firstProductName: String,
    firstProductPricePkr: Int,
  ) {
    val cleanShopName = shopName.trim()
    val cleanPhone = contactPhone.trim()
    if (cleanShopName.isEmpty() || cleanPhone.isEmpty()) return
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      val savedPhoto = copyPickedMediaIfContentUri(context, photoUri, "awaaz_shop_photo", ".jpg")
        ?: when (category) {
          "Books & Stationery" -> "drawable:img_shop_stationery_1797259624942"
          else -> "drawable:img_shop_samosa_platter_1797259622126"
        }
      repository.createShopWithProduct(
        shop = ShopProfileEntity(
          ownerId = profile.userId,
          shopName = cleanShopName,
          shopkeeperName = shopkeeperName.trim().ifBlank { profile.displayName },
          category = category.ifBlank { "Food & Snacks" },
          description = description.trim().ifBlank { "Student-friendly campus shop." },
          locationLabel = locationLabel.trim().ifBlank { "Main Campus Courtyard" },
          photoUri = savedPhoto,
          contactPhone = cleanPhone,
          isPhonePrivate = isPhonePrivate,
        ),
        firstProductName = firstProductName,
        firstProductPricePkr = firstProductPricePkr,
      )
    }
  }

  fun addShopProduct(
    context: Context,
    shopId: Long,
    name: String,
    pricePkr: Int,
    photoUri: String?,
    badge: String,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || pricePkr <= 0) return
    viewModelScope.launch {
      val savedPhoto = copyPickedMediaIfContentUri(context, photoUri, "awaaz_product_photo", ".jpg")
      repository.addShopProduct(
        ShopProductEntity(
          shopId = shopId,
          name = cleanName,
          pricePkr = pricePkr,
          photoUri = savedPhoto,
          badge = badge.trim().ifBlank { "Fresh" },
        )
      )
    }
  }

  fun toggleShopPhonePrivacy(shopId: Long, isPhonePrivate: Boolean) {
    viewModelScope.launch {
      repository.updateShopPhonePrivacy(shopId, isPhonePrivate)
    }
  }

  fun sendShopContactRequest(shopId: Long, message: String) {
    val profile = uiState.value.userProfile
    val cleanMsg = message.trim().ifBlank { "Hi, I would like to ask about your shop products." }
    viewModelScope.launch {
      repository.sendShopContactRequest(
        ShopContactRequestEntity(
          shopId = shopId,
          requesterId = profile.userId,
          requesterName = profile.displayName,
          message = cleanMsg,
          status = "PENDING",
        )
      )
    }
  }

  fun respondToShopContactRequest(requestId: Long, approve: Boolean) {
    viewModelScope.launch {
      repository.updateShopContactRequestStatus(
        requestId = requestId,
        status = if (approve) "APPROVED" else "DECLINED",
      )
    }
  }

  // --- Profile ---
  fun updateProfilePhoto(context: Context, uri: Uri?) {
    viewModelScope.launch {
      if (uri == null) {
        repository.updateProfilePhoto(null)
        return@launch
      }
      val savedUri = copyPickedMediaIfContentUri(context, uri.toString(), "awaaz_profile_photo", ".jpg", cleanupOld = true)
      if (savedUri != null) {
        repository.updateProfilePhoto(savedUri)
      }
    }
  }

  fun updateProfile(
    name: String,
    department: String,
    gender: String,
    age: Int,
    defaultPrivate: Boolean,
    defaultAllowReviews: Boolean,
  ) {
    viewModelScope.launch {
      repository.updateProfile(
        displayName = name,
        department = department,
        gender = gender,
        age = age,
        defaultPrivate = defaultPrivate,
        defaultAllowReviews = defaultAllowReviews,
      )
    }
  }

  private suspend fun copyPickedMediaIfContentUri(
    context: Context,
    rawUri: String?,
    prefix: String,
    ext: String,
    cleanupOld: Boolean = false,
  ): String? {
    if (rawUri.isNullOrBlank()) return null
    if (!rawUri.startsWith("content://")) return rawUri
    return withContext(Dispatchers.IO) {
      runCatching {
        val parsed = Uri.parse(rawUri)
        val outFile = File(context.applicationContext.filesDir, "${prefix}_${System.currentTimeMillis()}$ext")
        if (cleanupOld) {
          context.applicationContext.filesDir.listFiles()
            ?.filter { it.name.startsWith("${prefix}_") }
            ?.forEach { it.delete() }
        }
        context.applicationContext.contentResolver.openInputStream(parsed)?.use { input ->
          outFile.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        Uri.fromFile(outFile).toString()
      }.getOrNull()
    }
  }

  private data class SessionSlice(
    val breathing: Boolean,
    val secondsLeft: Int,
    val splashVisible: Boolean,
    val authenticated: Boolean,
    val reminder: ReminderSettings,
  )

  private data class FilterSlice(
    val topic: String,
    val feature: FeatureType?,
    val privateOnly: Boolean,
    val notificationsCleared: Boolean,
    val requireLegalModeration: Boolean,
  )

  private data class CampusExtrasSlice(
    val stories: List<HelpStoryEntity>,
    val donors: List<BloodDonorEntity>,
    val shops: List<ShopProfileEntity>,
    val products: List<ShopProductEntity>,
    val requests: List<ShopContactRequestEntity>,
  )
}
