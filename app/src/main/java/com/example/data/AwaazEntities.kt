package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FeatureType(val label: String, val badge: String) {
  COMMUNITY("Student Community", "Community"),
  LOST_FOUND("Lost & Found", "Lost & Found"),
  HELP("Help & Assistance", "Peer Help"),
  FUNDRAISING("Fundraising & Support", "Verified Aid"),
  NOTES("Notes & Study Exchange", "Study Notes"),
  FOOD_SHOP("Campus Food & Map", "Food Spot"),
  STORY("Daily Story", "Daily Story"),
}

@Entity(tableName = "awaaz_posts")
data class AwaazPostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val featureType: String,
  val topicTag: String,
  val moodTag: String,
  val authorName: String,
  val authorAvatarKey: String,
  val isVerified: Boolean = true,
  val title: String,
  val body: String,
  val imageUri: String? = null,
  val isPrivate: Boolean = false,
  val allowComments: Boolean = true,
  val allowReviews: Boolean = true,
  val likesCount: Int = 0,
  val isLiked: Boolean = false,
  val isBookmarked: Boolean = false,
  val locationLabel: String = "",
  val mapX: Float = 0.5f,
  val mapY: Float = 0.5f,
  val contactOrCommissionInfo: String = "",
  val targetAmount: Int = 0,
  val raisedAmount: Int = 0,
  val ratingSum: Float = 0f,
  val ratingCount: Int = 0,
  val readTimeLabel: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  val featureEnum: FeatureType
    get() = runCatching { FeatureType.valueOf(featureType) }.getOrDefault(FeatureType.COMMUNITY)

  val averageRating: Float
    get() = if (ratingCount > 0) ratingSum / ratingCount else 0f
}

@Entity(tableName = "post_comments")
data class PostCommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val postId: Long,
  val authorName: String,
  val authorAvatarKey: String,
  val text: String,
  val rating: Int = 0,
  val isReview: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mood_checkins")
data class MoodCheckInEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val mood: String,
  val questionPrompt: String,
  val note: String,
  val isPrivate: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "voice_messages")
data class VoiceRoomMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val roomTitle: String,
  val senderName: String,
  val senderAvatarKey: String,
  val message: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val displayName: String = "Ayesha",
  val campusDepartment: String = "BS Computer Science • Semester 5",
  val defaultPrivatePosts: Boolean = false,
  val defaultAllowReviews: Boolean = true,
  val breathingSessionsDone: Int = 3,
  val currentMood: String = "Calm",
)
