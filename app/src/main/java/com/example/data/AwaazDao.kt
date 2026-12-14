package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AwaazDao {
  @Query("SELECT * FROM awaaz_posts ORDER BY createdAtMillis DESC")
  fun observeAllPosts(): Flow<List<AwaazPostEntity>>

  @Query("SELECT * FROM awaaz_posts WHERE id = :postId LIMIT 1")
  suspend fun getPostByIdOnce(postId: Long): AwaazPostEntity?

  @Query("SELECT COUNT(*) FROM awaaz_posts")
  suspend fun getPostCount(): Int

  @Query("SELECT COUNT(*) FROM awaaz_posts WHERE title = :title")
  suspend fun getPostCountByTitle(title: String): Int

  @Query("UPDATE awaaz_posts SET imageUri = :imageUri WHERE title = :title")
  suspend fun updateImageByTitle(title: String, imageUri: String)

  @Query("UPDATE awaaz_posts SET authorId = :authorId WHERE authorName = :authorName AND authorId = ''")
  suspend fun backfillAuthorId(authorName: String, authorId: String)

  @Query("UPDATE awaaz_posts SET body = :body WHERE title = :title")
  suspend fun updateBodyByTitle(title: String, body: String)

  @Query("UPDATE awaaz_posts SET locationLabel = :locationLabel WHERE title = :title")
  suspend fun updateLocationByTitle(title: String, locationLabel: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: AwaazPostEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPosts(posts: List<AwaazPostEntity>)

  @Update
  suspend fun updatePost(post: AwaazPostEntity)

  @Query("DELETE FROM awaaz_posts WHERE id = :postId")
  suspend fun deletePost(postId: Long)

  @Query("UPDATE awaaz_posts SET isLiked = :isLiked, likesCount = :likesCount WHERE id = :postId")
  suspend fun updateLikeState(postId: Long, isLiked: Boolean, likesCount: Int)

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

  @Query("UPDATE awaaz_posts SET isResolved = :isResolved WHERE id = :postId")
  suspend fun updatePostResolved(postId: Long, isResolved: Boolean)

  @Query("UPDATE awaaz_posts SET moderationStatus = :moderationStatus WHERE id = :postId")
  suspend fun updatePostModerationStatus(postId: Long, moderationStatus: String)

  @Query(
    """
    UPDATE awaaz_posts 
    SET isPrivate = :isPrivate,
        allowComments = :allowComments,
        allowReviews = :allowReviews
    WHERE id = :postId
    """
  )
  suspend fun updatePostSettings(
    postId: Long,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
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

  @Query("SELECT * FROM user_profile WHERE id = 1")
  fun observeUserProfile(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1")
  suspend fun getUserProfileOnce(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserProfile(profile: UserProfileEntity)

  @Query("UPDATE user_profile SET photoUri = :photoUri WHERE id = 1")
  suspend fun updateUserPhotoUri(photoUri: String?)

  // Local authentication accounts
  @Query("SELECT COUNT(*) FROM local_accounts")
  suspend fun getAccountCount(): Int

  @Query("SELECT * FROM local_accounts WHERE lower(email) = lower(:email) LIMIT 1")
  suspend fun getAccountByEmail(email: String): LocalAccountEntity?

  @Query("SELECT * FROM local_accounts WHERE lower(displayName) = lower(:displayName) LIMIT 1")
  suspend fun getAccountByDisplayName(displayName: String): LocalAccountEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertLocalAccount(account: LocalAccountEntity)

  @Query("UPDATE local_accounts SET displayName = :displayName, department = :department, gender = :gender, age = :age WHERE userId = :userId")
  suspend fun updateAccountProfile(userId: String, displayName: String, department: String, gender: String, age: Int)

  // Polls
  @Query("SELECT COUNT(*) FROM campus_polls")
  suspend fun getPollCount(): Int

  @Query("SELECT * FROM campus_polls ORDER BY createdAtMillis DESC")
  fun observePolls(): Flow<List<CampusPollEntity>>

  @Query("SELECT * FROM poll_options ORDER BY pollId ASC, optionIndex ASC")
  fun observePollOptions(): Flow<List<PollOptionEntity>>

  @Query("SELECT * FROM poll_votes")
  fun observePollVotes(): Flow<List<PollVoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPoll(poll: CampusPollEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPollOptions(options: List<PollOptionEntity>)

  @Query("SELECT * FROM poll_votes WHERE pollId = :pollId AND voterId = :voterId LIMIT 1")
  suspend fun getVoteForPoll(pollId: Long, voterId: String): PollVoteEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPollVote(vote: PollVoteEntity)

  @Query("UPDATE poll_options SET votesCount = votesCount + 1 WHERE pollId = :pollId AND optionIndex = :optionIndex")
  suspend fun incrementOptionVotes(pollId: Long, optionIndex: Int)

  @Query("UPDATE poll_options SET votesCount = MAX(0, votesCount - 1) WHERE pollId = :pollId AND optionIndex = :optionIndex")
  suspend fun decrementOptionVotes(pollId: Long, optionIndex: Int)

  @Query("DELETE FROM campus_polls WHERE id = :pollId")
  suspend fun deletePoll(pollId: Long)

  @Query("DELETE FROM poll_options WHERE pollId = :pollId")
  suspend fun deletePollOptions(pollId: Long)

  @Query("DELETE FROM poll_votes WHERE pollId = :pollId")
  suspend fun deletePollVotes(pollId: Long)

  @Transaction
  suspend fun castPollVote(pollId: Long, voterId: String, optionIndex: Int) {
    val existing = getVoteForPoll(pollId, voterId)
    if (existing != null) {
      if (existing.selectedOptionIndex == optionIndex) return
      decrementOptionVotes(pollId, existing.selectedOptionIndex)
    }
    incrementOptionVotes(pollId, optionIndex)
    upsertPollVote(PollVoteEntity(pollId = pollId, voterId = voterId, selectedOptionIndex = optionIndex))
  }

  @Transaction
  suspend fun createPollWithOptions(poll: CampusPollEntity, optionTexts: List<String>): Long {
    val pollId = insertPoll(poll)
    val optionEntities = optionTexts.mapIndexed { index, text ->
      PollOptionEntity(
        pollId = pollId,
        optionIndex = index,
        optionText = text.trim(),
        votesCount = 0,
      )
    }
    insertPollOptions(optionEntities)
    return pollId
  }

  @Transaction
  suspend fun deletePollCompletely(pollId: Long) {
    deletePollVotes(pollId)
    deletePollOptions(pollId)
    deletePoll(pollId)
  }

  // Student Challenges
  @Query("SELECT COUNT(*) FROM student_challenges")
  suspend fun getChallengeCount(): Int

  @Query("SELECT * FROM student_challenges ORDER BY id ASC")
  fun observeChallenges(): Flow<List<StudentChallengeEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChallenges(challenges: List<StudentChallengeEntity>)

  @Query("UPDATE student_challenges SET isCompleted = :isCompleted, streakCount = :streakCount WHERE id = :challengeId")
  suspend fun updateChallengeState(challengeId: Long, isCompleted: Boolean, streakCount: Int)

  @Query("SELECT * FROM student_challenges WHERE id = :challengeId LIMIT 1")
  suspend fun getChallengeByIdOnce(challengeId: Long): StudentChallengeEntity?

  // Help Desk & Escalated Special Issues
  @Query("SELECT * FROM help_tickets ORDER BY createdAtMillis DESC")
  fun observeHelpTickets(): Flow<List<HelpTicketEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHelpTicket(ticket: HelpTicketEntity): Long

  @Query("UPDATE help_tickets SET humanAssistantReply = :reply, status = :status WHERE id = :ticketId")
  suspend fun updateTicketAssistantReply(ticketId: Long, reply: String, status: String)

  // Help Stories (short videos of helping others)
  @Query("SELECT * FROM help_stories ORDER BY createdAtMillis DESC")
  fun observeHelpStories(): Flow<List<HelpStoryEntity>>

  @Query("SELECT COUNT(*) FROM help_stories")
  suspend fun getHelpStoryCount(): Int

  @Query("SELECT * FROM help_stories WHERE id = :storyId LIMIT 1")
  suspend fun getHelpStoryOnce(storyId: Long): HelpStoryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHelpStory(story: HelpStoryEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHelpStories(stories: List<HelpStoryEntity>)

  @Query("UPDATE help_stories SET isLiked = :isLiked, likesCount = :likesCount WHERE id = :storyId")
  suspend fun updateHelpStoryLike(storyId: Long, isLiked: Boolean, likesCount: Int)

  @Query("UPDATE help_stories SET sharesCount = sharesCount + 1 WHERE id = :storyId")
  suspend fun incrementHelpStoryShares(storyId: Long)

  // Blood Donors
  @Query("SELECT * FROM blood_donors ORDER BY createdAtMillis DESC")
  fun observeBloodDonors(): Flow<List<BloodDonorEntity>>

  @Query("SELECT COUNT(*) FROM blood_donors")
  suspend fun getBloodDonorCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBloodDonor(donor: BloodDonorEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBloodDonors(donors: List<BloodDonorEntity>)

  @Query("UPDATE blood_donors SET isAvailable = :isAvailable WHERE id = :donorId")
  suspend fun updateBloodDonorAvailability(donorId: Long, isAvailable: Boolean)

  // Shop Profiles, Products, and Contact Requests
  @Query("SELECT * FROM shop_profiles ORDER BY createdAtMillis DESC")
  fun observeShopProfiles(): Flow<List<ShopProfileEntity>>

  @Query("SELECT COUNT(*) FROM shop_profiles")
  suspend fun getShopProfileCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShopProfile(shop: ShopProfileEntity): Long

  @Query("UPDATE shop_profiles SET isPhonePrivate = :isPhonePrivate WHERE id = :shopId")
  suspend fun updateShopPhonePrivacy(shopId: Long, isPhonePrivate: Boolean)

  @Query("SELECT * FROM shop_products ORDER BY id ASC")
  fun observeShopProducts(): Flow<List<ShopProductEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShopProduct(product: ShopProductEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShopProducts(products: List<ShopProductEntity>)

  @Query("SELECT * FROM shop_contact_requests ORDER BY createdAtMillis DESC")
  fun observeShopContactRequests(): Flow<List<ShopContactRequestEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShopContactRequest(request: ShopContactRequestEntity): Long

  @Query("UPDATE shop_contact_requests SET status = :status WHERE id = :requestId")
  suspend fun updateShopContactRequestStatus(requestId: Long, status: String)
}
