package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AwaazDao {
  @Query("SELECT * FROM awaaz_posts ORDER BY createdAtMillis DESC")
  fun observeAllPosts(): Flow<List<AwaazPostEntity>>

  @Query("SELECT COUNT(*) FROM awaaz_posts")
  suspend fun getPostCount(): Int

  @Query("SELECT COUNT(*) FROM awaaz_posts WHERE title = :title")
  suspend fun getPostCountByTitle(title: String): Int

  @Query("UPDATE awaaz_posts SET imageUri = :imageUri WHERE title = :title")
  suspend fun updateImageByTitle(title: String, imageUri: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: AwaazPostEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPosts(posts: List<AwaazPostEntity>)

  @Update
  suspend fun updatePost(post: AwaazPostEntity)

  @Query("DELETE FROM awaaz_posts WHERE id = :postId")
  suspend fun deletePost(postId: Long)

  @Query(
    """
    UPDATE awaaz_posts 
    SET isLiked = CASE WHEN isLiked = 1 THEN 0 ELSE 1 END,
        likesCount = CASE WHEN isLiked = 1 THEN MAX(0, likesCount - 1) ELSE likesCount + 1 END
    WHERE id = :postId
    """
  )
  suspend fun toggleLike(postId: Long)

  @Query(
    """
    UPDATE awaaz_posts 
    SET isBookmarked = CASE WHEN isBookmarked = 1 THEN 0 ELSE 1 END
    WHERE id = :postId
    """
  )
  suspend fun toggleBookmark(postId: Long)

  @Query("UPDATE awaaz_posts SET raisedAmount = raisedAmount + :amount WHERE id = :postId")
  suspend fun contributeToFundraiser(postId: Long, amount: Int)

  @Query(
    """
    UPDATE awaaz_posts 
    SET isPrivate = :isPrivate,
        allowComments = :allowComments,
        allowReviews = :allowReviews,
        moodTag = :moodTag
    WHERE id = :postId
    """
  )
  suspend fun updatePostSettings(
    postId: Long,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    moodTag: String,
  )

  @Query("SELECT * FROM post_comments ORDER BY createdAtMillis DESC")
  fun observeAllComments(): Flow<List<PostCommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: PostCommentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComments(comments: List<PostCommentEntity>)

  @Query(
    """
    UPDATE awaaz_posts 
    SET ratingSum = ratingSum + :rating,
        ratingCount = ratingCount + 1
    WHERE id = :postId
    """
  )
  suspend fun addRatingToPost(postId: Long, rating: Float)

  @Query("SELECT * FROM mood_checkins ORDER BY createdAtMillis DESC")
  fun observeMoodCheckIns(): Flow<List<MoodCheckInEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMoodCheckIn(checkIn: MoodCheckInEntity)

  @Query("SELECT * FROM voice_messages ORDER BY createdAtMillis ASC")
  fun observeVoiceMessages(): Flow<List<VoiceRoomMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVoiceMessage(message: VoiceRoomMessageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVoiceMessages(messages: List<VoiceRoomMessageEntity>)

  @Query("SELECT * FROM user_profile WHERE id = 1")
  fun observeUserProfile(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1")
  suspend fun getUserProfileOnce(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserProfile(profile: UserProfileEntity)
}
