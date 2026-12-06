package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AwaazDatabase
import com.example.data.AwaazPostEntity
import com.example.data.AwaazRepository
import com.example.data.FeatureType
import com.example.data.MoodCheckInEntity
import com.example.data.PostCommentEntity
import com.example.data.UserProfileEntity
import com.example.data.VoiceRoomMessageEntity
import com.example.ui.theme.AwaazFontPreset
import com.example.ui.theme.AwaazThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

data class AwaazUiState(
  val posts: List<AwaazPostEntity> = emptyList(),
  val commentsByPostId: Map<Long, List<PostCommentEntity>> = emptyMap(),
  val moodCheckIns: List<MoodCheckInEntity> = emptyList(),
  val voiceMessages: List<VoiceRoomMessageEntity> = emptyList(),
  val userProfile: UserProfileEntity = UserProfileEntity(),
  val selectedTopic: String = "Anxiety",
  val selectedFeatureFilter: FeatureType? = null,
  val showPrivateOnly: Boolean = false,
  val activeVoiceRoom: String = "Peer Support",
  val isBreathingActive: Boolean = false,
  val breathingSecondsLeft: Int = 60,
  val isSplashVisible: Boolean = true,
  val themePreset: AwaazThemePreset = AwaazThemePreset.ESPRESSO_CREAM,
  val fontPreset: AwaazFontPreset = AwaazFontPreset.MODERN_BOLD,
  val unreadNotifications: Int = 3,
  val hasCreatedId: Boolean = false,
)

class AwaazViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences("awaaz_style_prefs", Context.MODE_PRIVATE)
  private val repository = AwaazRepository(
    AwaazDatabase.getInstance(application).awaazDao()
  )

  private val selectedTopic = MutableStateFlow("Anxiety")
  private val selectedFeatureFilter = MutableStateFlow<FeatureType?>(null)
  private val showPrivateOnly = MutableStateFlow(false)
  private val activeVoiceRoom = MutableStateFlow("Peer Support")
  private val isBreathingActive = MutableStateFlow(false)
  private val breathingSecondsLeft = MutableStateFlow(60)
  private val isSplashVisible = MutableStateFlow(true)
  private val unreadNotifications = MutableStateFlow(3)
  private val hasCreatedId = MutableStateFlow(prefs.getBoolean("has_created_id", false))
  val hasCreatedIdState: StateFlow<Boolean> = hasCreatedId

  private val voiceLang = MutableStateFlow(
    runCatching {
      WelcomeVoiceLang.valueOf(
        prefs.getString("voice_lang", WelcomeVoiceLang.URDU.name) ?: WelcomeVoiceLang.URDU.name
      )
    }.getOrDefault(WelcomeVoiceLang.URDU)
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

  private val themePreset = MutableStateFlow(
    runCatching {
      AwaazThemePreset.valueOf(
        prefs.getString("theme_preset", AwaazThemePreset.ESPRESSO_CREAM.name)
          ?: AwaazThemePreset.ESPRESSO_CREAM.name
      )
    }.getOrDefault(AwaazThemePreset.ESPRESSO_CREAM)
  )

  private val fontPreset = MutableStateFlow(
    runCatching {
      AwaazFontPreset.valueOf(
        prefs.getString("font_preset", AwaazFontPreset.MODERN_BOLD.name)
          ?: AwaazFontPreset.MODERN_BOLD.name
      )
    }.getOrDefault(AwaazFontPreset.MODERN_BOLD)
  )

  private val filterState = combine(
    selectedTopic,
    selectedFeatureFilter,
    showPrivateOnly,
    activeVoiceRoom,
  ) { topic, feature, priv, room ->
    FilterSnapshot(topic, feature, priv, room)
  }

  private val breathingAndSplash = combine(
    isBreathingActive,
    breathingSecondsLeft,
    isSplashVisible,
  ) { isBreathing, secondsLeft, splashVisible ->
    Triple(isBreathing, secondsLeft, splashVisible)
  }

  private val appearanceAndAlerts = combine(
    themePreset,
    fontPreset,
    unreadNotifications,
  ) { theme, font, unreadCount ->
    Triple(theme, font, unreadCount)
  }

  private val sessionState = combine(
    breathingAndSplash,
    appearanceAndAlerts,
  ) { session, appearance ->
    SessionSnapshot(
      isBreathing = session.first,
      secondsLeft = session.second,
      splashVisible = session.third,
      theme = appearance.first,
      font = appearance.second,
      unreadCount = appearance.third,
    )
  }

  val uiState: StateFlow<AwaazUiState> = combine(
    repository.allPosts,
    repository.allComments,
    repository.moodCheckIns,
    repository.voiceMessages,
    repository.userProfile,
    filterState,
    sessionState,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val posts = values[0] as List<AwaazPostEntity>
    @Suppress("UNCHECKED_CAST")
    val comments = values[1] as List<PostCommentEntity>
    @Suppress("UNCHECKED_CAST")
    val moods = values[2] as List<MoodCheckInEntity>
    @Suppress("UNCHECKED_CAST")
    val voiceMsgs = values[3] as List<VoiceRoomMessageEntity>
    val profile = (values[4] as UserProfileEntity?) ?: UserProfileEntity()
    val filters = values[5] as FilterSnapshot
    val session = values[6] as SessionSnapshot

    AwaazUiState(
      posts = posts,
      commentsByPostId = comments.groupBy { it.postId },
      moodCheckIns = moods,
      voiceMessages = voiceMsgs,
      userProfile = profile,
      selectedTopic = filters.topic,
      selectedFeatureFilter = filters.feature,
      showPrivateOnly = filters.privateOnly,
      activeVoiceRoom = filters.room,
      isBreathingActive = session.isBreathing,
      breathingSecondsLeft = session.secondsLeft,
      isSplashVisible = session.splashVisible,
      themePreset = session.theme,
      fontPreset = session.font,
      unreadNotifications = session.unreadCount,
      hasCreatedId = hasCreatedId.value,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = AwaazUiState(
      themePreset = themePreset.value,
      fontPreset = fontPreset.value,
      hasCreatedId = hasCreatedId.value,
    ),
  )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  fun dismissSplash() {
    isSplashVisible.value = false
  }

  fun setThemePreset(preset: AwaazThemePreset) {
    themePreset.value = preset
    prefs.edit().putString("theme_preset", preset.name).apply()
  }

  fun setFontPreset(preset: AwaazFontPreset) {
    fontPreset.value = preset
    prefs.edit().putString("font_preset", preset.name).apply()
  }

  fun markNotificationsRead() {
    unreadNotifications.value = 0
  }

  fun setVoiceLang(lang: WelcomeVoiceLang) {
    voiceLang.value = lang
    prefs.edit().putString("voice_lang", lang.name).apply()
  }

  fun setVoiceTone(tone: VoiceTonePreset) {
    voiceTone.value = tone
    prefs.edit().putString("voice_tone", tone.name).apply()
  }

  fun completeStudentIdSetup(name: String, department: String) {
    val cleanName = name.trim().ifEmpty { "Ayesha" }
    val cleanDept = department.trim().ifEmpty { "BS Computer Science • Semester 5" }
    prefs.edit().putBoolean("has_created_id", true).apply()
    hasCreatedId.value = true
    val current = uiState.value.userProfile
    viewModelScope.launch {
      repository.updateProfile(
        displayName = cleanName,
        department = cleanDept,
        defaultPrivate = current.defaultPrivatePosts,
        defaultAllowReviews = current.defaultAllowReviews,
      )
    }
  }

  fun selectTopic(topic: String) {
    selectedTopic.value = topic
  }

  fun selectFeatureFilter(feature: FeatureType?) {
    selectedFeatureFilter.value = feature
  }

  fun toggleShowPrivateOnly(onlyPrivate: Boolean) {
    showPrivateOnly.value = onlyPrivate
  }

  fun selectVoiceRoom(roomTitle: String) {
    activeVoiceRoom.value = roomTitle
  }

  fun updateBreathingTimer(active: Boolean, secondsLeft: Int) {
    isBreathingActive.value = active
    breathingSecondsLeft.value = secondsLeft
  }

  fun recordCompletedBreathingSession() {
    viewModelScope.launch {
      repository.incrementBreathingCount()
    }
  }

  fun toggleLike(postId: Long) {
    val post = uiState.value.posts.firstOrNull { it.id == postId }
    val wasLiked = post?.isLiked == true
    val updated = postReactions.value.toMutableMap()
    if (wasLiked) {
      updated.remove(postId)
    } else {
      updated[postId] = PostReaction.LIKE
    }
    postReactions.value = updated
    persistReactions(updated)
    viewModelScope.launch {
      repository.toggleLike(postId)
    }
  }

  fun reactToPost(postId: Long, reaction: PostReaction) {
    val post = uiState.value.posts.firstOrNull { it.id == postId }
    val wasLiked = post?.isLiked == true
    val current = postReactions.value[postId]
    val updated = postReactions.value.toMutableMap()
    if (current == reaction && wasLiked) {
      // Tapping active reaction again removes it & decrements count
      updated.remove(postId)
      postReactions.value = updated
      persistReactions(updated)
      viewModelScope.launch { repository.toggleLike(postId) }
    } else {
      updated[postId] = reaction
      postReactions.value = updated
      persistReactions(updated)
      if (!wasLiked) {
        // Increment Room count only when going from un-reacted -> reacted
        viewModelScope.launch { repository.toggleLike(postId) }
      }
    }
  }

  fun toggleBookmark(postId: Long) {
    viewModelScope.launch {
      repository.toggleBookmark(postId)
    }
  }

  fun createPost(
    featureType: FeatureType,
    topicTag: String,
    moodTag: String,
    title: String,
    body: String,
    imageUri: String?,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    locationLabel: String,
    contactOrCommissionInfo: String,
    targetAmount: Int,
  ) {
    val profile = uiState.value.userProfile
    viewModelScope.launch {
      repository.createPost(
        AwaazPostEntity(
          featureType = featureType.name,
          topicTag = topicTag,
          moodTag = moodTag,
          authorName = profile.displayName,
          authorAvatarKey = "ayesha",
          isVerified = true,
          title = title.trim(),
          body = body.trim(),
          imageUri = imageUri,
          isPrivate = isPrivate,
          allowComments = allowComments,
          allowReviews = allowReviews,
          locationLabel = locationLabel.trim(),
          mapX = (0.2f + (System.currentTimeMillis() % 60) / 100f),
          mapY = (0.25f + (System.currentTimeMillis() % 50) / 100f),
          contactOrCommissionInfo = contactOrCommissionInfo.trim(),
          targetAmount = targetAmount,
          raisedAmount = 0,
          readTimeLabel = if (isPrivate) "Private Post" else "Just now",
        )
      )
    }
  }

  fun deletePost(postId: Long) {
    viewModelScope.launch {
      repository.deletePost(postId)
    }
  }

  fun updatePostSettings(
    postId: Long,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    moodTag: String,
  ) {
    viewModelScope.launch {
      repository.updatePostSettings(postId, isPrivate, allowComments, allowReviews, moodTag)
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

  fun submitMoodCheckIn(mood: String, questionPrompt: String, note: String, isPrivate: Boolean) {
    viewModelScope.launch {
      repository.addMoodCheckIn(
        mood = mood,
        questionPrompt = questionPrompt,
        note = note.trim(),
        isPrivate = isPrivate,
      )
    }
  }

  fun sendVoiceMessage(roomTitle: String, message: String) {
    val clean = message.trim()
    if (clean.isEmpty()) return
    val author = uiState.value.userProfile.displayName
    viewModelScope.launch {
      repository.sendVoiceMessage(
        roomTitle = roomTitle,
        senderName = author,
        senderAvatarKey = "ayesha",
        message = clean,
      )
    }
  }

  fun updateProfile(name: String, department: String, defaultPrivate: Boolean, defaultAllowReviews: Boolean) {
    viewModelScope.launch {
      repository.updateProfile(name, department, defaultPrivate, defaultAllowReviews)
    }
  }

  private data class FilterSnapshot(
    val topic: String,
    val feature: FeatureType?,
    val privateOnly: Boolean,
    val room: String,
  )

  private data class SessionSnapshot(
    val isBreathing: Boolean,
    val secondsLeft: Int,
    val splashVisible: Boolean,
    val theme: AwaazThemePreset,
    val font: AwaazFontPreset,
    val unreadCount: Int,
  )
}
