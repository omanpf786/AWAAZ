package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FeatureType(val label: String, val badge: String) {
  COMMUNITY("Student Community", "Community"),
  LOST_FOUND("Lost & Found", "Lost & Found"),
  HELP("Help & Issue Desk", "Help Desk"),
  FUNDRAISING("Fundraising & Support", "Verified Aid"),
  NOTES("Study Hub & Notes", "Study Notes"),
  FOOD_SHOP("Campus Shops", "Shop"),
  STORY("Help Story", "Story"),
}

@Entity(tableName = "awaaz_posts")
data class AwaazPostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val featureType: String,
  val topicTag: String,
  val moodTag: String = "General",
  val authorName: String,
  val authorAvatarKey: String,
  val isVerified: Boolean = true,
  val title: String,
  val body: String,
  val imageUri: String? = null,
  val videoUri: String? = null,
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
  val authorId: String = "",
  val isResolved: Boolean = false,
  val issueCategory: String = "",
  val moderationStatus: String = "APPROVED",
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

// Retained in schema solely for lossless v1 -> v2 migration
@Entity(tableName = "mood_checkins")
data class MoodCheckInEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val mood: String,
  val questionPrompt: String,
  val note: String,
  val isPrivate: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

// Retained in schema solely for lossless v1 -> v2 migration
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
  val breathingSessionsDone: Int = 0,
  val currentMood: String = "Steady",
  val userId: String = "local_ayesha",
  val email: String = "",
  val gender: String = "Female",
  val age: Int = 20,
  val authProvider: String = "local",
  val photoUri: String? = null,
)

@Entity(tableName = "local_accounts")
data class LocalAccountEntity(
  @PrimaryKey val email: String,
  val userId: String,
  val displayName: String,
  val passwordHash: String,
  val salt: String,
  val department: String,
  val gender: String,
  val age: Int,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "campus_polls")
data class CampusPollEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val question: String,
  val topicTag: String,
  val authorId: String,
  val authorName: String,
  val isClosed: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "poll_options")
data class PollOptionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val pollId: Long,
  val optionIndex: Int,
  val optionText: String,
  val votesCount: Int = 0,
)

@Entity(
  tableName = "poll_votes",
  primaryKeys = ["pollId", "voterId"],
)
data class PollVoteEntity(
  val pollId: Long,
  val voterId: String,
  val selectedOptionIndex: Int,
)

@Entity(tableName = "student_challenges")
data class StudentChallengeEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val description: String,
  val benefitLabel: String,
  val isCompleted: Boolean = false,
  val streakCount: Int = 0,
)

@Entity(tableName = "help_tickets")
data class HelpTicketEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val userId: String,
  val userName: String,
  val issueType: String,
  val subject: String,
  val userMessage: String,
  val aiReply: String,
  val humanAssistantReply: String = "",
  val status: String = "AUTO_RESOLVED",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "help_stories")
data class HelpStoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val authorId: String,
  val authorName: String,
  val authorAvatarKey: String,
  val title: String,
  val storyCaption: String,
  val category: String,
  val videoUri: String? = null,
  val thumbnailUri: String? = null,
  val durationLabel: String = "0:28",
  val likesCount: Int = 0,
  val isLiked: Boolean = false,
  val sharesCount: Int = 0,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "blood_donors")
data class BloodDonorEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val userId: String,
  val donorName: String,
  val bloodGroup: String,
  val department: String,
  val campusZone: String,
  val contactPhone: String,
  val isAvailable: Boolean = true,
  val lastDonationLabel: String = "Eligible Now",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "shop_profiles")
data class ShopProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val ownerId: String,
  val shopName: String,
  val shopkeeperName: String,
  val category: String,
  val description: String,
  val locationLabel: String,
  val photoUri: String? = null,
  val contactPhone: String,
  val isPhonePrivate: Boolean = true,
  val rating: Float = 4.8f,
  val isOpen: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "shop_products")
data class ShopProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val shopId: Long,
  val name: String,
  val pricePkr: Int,
  val photoUri: String? = null,
  val badge: String = "Fresh",
  val isAvailable: Boolean = true,
)

@Entity(tableName = "shop_contact_requests")
data class ShopContactRequestEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val shopId: Long,
  val requesterId: String,
  val requesterName: String,
  val message: String,
  val status: String = "PENDING", // PENDING, APPROVED, DECLINED
  val createdAtMillis: Long = System.currentTimeMillis(),
)
