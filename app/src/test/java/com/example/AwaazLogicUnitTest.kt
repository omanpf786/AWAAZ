package com.example

import com.example.ai.HelpRoutingType
import com.example.ai.SampleAiHelpRepository
import com.example.data.AuthActionResult
import com.example.data.AuthFieldTarget
import com.example.data.AwaazDao
import com.example.data.AwaazPostEntity
import com.example.data.AwaazRepository
import com.example.data.BloodDonorEntity
import com.example.data.CampusPollEntity
import com.example.data.FeatureType
import com.example.data.HelpStoryEntity
import com.example.data.HelpTicketEntity
import com.example.data.LocalAccountEntity
import com.example.data.PollOptionEntity
import com.example.data.PollVoteEntity
import com.example.data.PostCommentEntity
import com.example.data.ShopContactRequestEntity
import com.example.data.ShopProductEntity
import com.example.data.ShopProfileEntity
import com.example.data.StudentChallengeEntity
import com.example.data.UserProfileEntity
import com.example.ui.AwaazUiState
import com.example.ui.theme.AwaazThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AwaazLogicUnitTest {

  @Test
  fun `only Light and Dark theme modes exist`() {
    assertEquals(listOf(AwaazThemeMode.LIGHT, AwaazThemeMode.DARK), AwaazThemeMode.entries)
  }

  @Test
  fun `auth enforces one account per device and exact field error messages`() = runBlocking {
    val dao = InMemoryAwaazDao()
    val repository = AwaazRepository(dao)

    // Reject disposable fake email
    val fakeEmail = repository.registerLocalAccount(
      name = "Ayesha Khan",
      email = "ayesha@mailinator.com",
      password = "password123",
      department = "BS CS",
      gender = "Female",
      age = 20,
    ) as AuthActionResult.Error
    assertEquals("Your wrong email", fakeEmail.message)
    assertEquals(AuthFieldTarget.EMAIL_OR_USERNAME, fakeEmail.field)

    // Register valid real account
    val ok = repository.registerLocalAccount(
      name = "Ayesha Khan",
      email = "ayesha.khan@university.edu",
      password = "password123",
      department = "BS CS",
      gender = "Female",
      age = 20,
    )
    assertTrue(ok is AuthActionResult.Success)

    // Reject second account on same device (1 user = 1 account)
    val secondAccount = repository.registerLocalAccount(
      name = "Other User",
      email = "other@university.edu",
      password = "password123",
      department = "BS CS",
      gender = "Male",
      age = 21,
    ) as AuthActionResult.Error
    assertEquals(AuthFieldTarget.GENERAL, secondAccount.field)

    // Wrong password error
    val wrongPwd = repository.loginLocalAccount("ayesha.khan@university.edu", "badpass") as AuthActionResult.Error
    assertEquals("Your wrong password", wrongPwd.message)
    assertEquals(AuthFieldTarget.PASSWORD, wrongPwd.field)

    // Wrong email error
    val wrongEmail = repository.loginLocalAccount("unknown@university.edu", "password123") as AuthActionResult.Error
    assertEquals("Your wrong email", wrongEmail.message)
    assertEquals(AuthFieldTarget.EMAIL_OR_USERNAME, wrongEmail.field)

    // Wrong username error
    val wrongUser = repository.loginLocalAccount("UnknownStudent", "password123") as AuthActionResult.Error
    assertEquals("Your wrong username", wrongUser.message)
    assertEquals(AuthFieldTarget.EMAIL_OR_USERNAME, wrongUser.field)

    // Valid login by username
    val validByUsername = repository.loginLocalAccount("Ayesha Khan", "password123")
    assertTrue(validByUsername is AuthActionResult.Success)
  }

  @Test
  fun `legal moderation gates public posts and hides rejected or private posts`() = runBlocking {
    val dao = InMemoryAwaazDao()
    val repository = AwaazRepository(dao)

    val pendingId = repository.createPost(
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Studies",
        authorName = "Ayesha",
        authorId = "local_ayesha",
        authorAvatarKey = "ayesha",
        title = "Shared Midterm Guide",
        body = "Helpful study plan for students.",
        isPrivate = false,
        moderationStatus = "PENDING",
      )
    )
    val privateId = repository.createPost(
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Family",
        authorName = "Ayesha",
        authorId = "local_ayesha",
        authorAvatarKey = "ayesha",
        title = "Private Journal",
        body = "Personal diary entry.",
        isPrivate = true,
        moderationStatus = "APPROVED",
      )
    )

    val uiState = AwaazUiState()
    val postsBefore = repository.allPosts.first()
    assertFalse(uiState.isPublicApproved(postsBefore.first { it.id == pendingId }))
    assertFalse(uiState.isPublicApproved(postsBefore.first { it.id == privateId }))

    repository.updatePostModerationStatus(pendingId, "APPROVED")
    val postsApproved = repository.allPosts.first()
    assertTrue(uiState.isPublicApproved(postsApproved.first { it.id == pendingId }))

    repository.updatePostModerationStatus(pendingId, "REJECTED")
    val postsRejected = repository.allPosts.first()
    assertFalse(uiState.isPublicApproved(postsRejected.first { it.id == pendingId }))
  }

  @Test
  fun `ai help auto resolves app issues and escalates special issues with assistant reply`() = runBlocking {
    val dao = InMemoryAwaazDao()
    val repository = AwaazRepository(dao)
    val ai = SampleAiHelpRepository()

    val appHelp = ai.generateHelpReply("Ayesha", "How do I change dark theme?")
    assertEquals(HelpRoutingType.APP_ISSUE_AUTO_RESOLVED, appHelp.routingType)
    assertTrue(appHelp.isPlaceholderFallback)

    val specialHelp = ai.generateHelpReply("Ayesha", "Urgent hostel harassment report")
    assertEquals(HelpRoutingType.SPECIAL_ISSUE_ESCALATED, specialHelp.routingType)

    val ticketId = repository.createHelpTicket(
      HelpTicketEntity(
        userId = "local_ayesha",
        userName = "Ayesha",
        issueType = "Special Issue",
        subject = "Urgent hostel issue",
        userMessage = "Need warden coordinator help",
        aiReply = specialHelp.reply,
        status = "ESCALATED_TO_ASSISTANT",
      )
    )
    repository.replyToHelpTicket(ticketId, "Warden team contacted. Visit Room 102.")
    val tickets = repository.allHelpTickets.first()
    assertEquals(1, tickets.size)
    assertEquals("ASSISTANT_REPLIED", tickets.first().status)
    assertEquals("Warden team contacted. Visit Room 102.", tickets.first().humanAssistantReply)
  }

  @Test
  fun `help stories, blood donors, and shop contact privacy requests work end to end`() = runBlocking {
    val dao = InMemoryAwaazDao()
    val repository = AwaazRepository(dao)

    val storyId = repository.createHelpStory(
      HelpStoryEntity(
        authorId = "local_ayesha",
        authorName = "Ayesha",
        authorAvatarKey = "ayesha",
        title = "Paid Exam Fee",
        storyCaption = "Supported a senior classmate before deadline.",
        category = "Paid Student Fee",
        likesCount = 10,
        sharesCount = 2,
      )
    )
    assertTrue(repository.toggleHelpStoryLike(storyId))
    repository.incrementHelpStoryShares(storyId)
    val stories = repository.allHelpStories.first()
    assertEquals(11, stories.first().likesCount)
    assertEquals(3, stories.first().sharesCount)

    val donorId = repository.registerBloodDonor(
      BloodDonorEntity(
        userId = "local_ayesha",
        donorName = "Ayesha",
        bloodGroup = "O+",
        department = "BS CS",
        campusZone = "Library",
        contactPhone = "+92 300 1234567",
      )
    )
    repository.toggleBloodDonorAvailability(donorId, false)
    assertFalse(repository.allBloodDonors.first().first().isAvailable)

    val shopId = repository.createShopWithProduct(
      shop = ShopProfileEntity(
        ownerId = "shop_owner_1",
        shopName = "Chai & Samosa Chaat Corner",
        shopkeeperName = "Tariq",
        category = "Food & Snacks",
        description = "Crispy samosas",
        locationLabel = "Library Annex",
        contactPhone = "+92 300 4412290",
        isPhonePrivate = true,
      ),
      firstProductName = "Samosa Chaat",
      firstProductPricePkr = 160,
    )
    val reqId = repository.sendShopContactRequest(
      ShopContactRequestEntity(
        shopId = shopId,
        requesterId = "local_ayesha",
        requesterName = "Ayesha",
        message = "Need 2 platters",
      )
    )
    assertEquals("PENDING", repository.allShopContactRequests.first().first().status)
    repository.updateShopContactRequestStatus(reqId, "APPROVED")
    assertEquals("APPROVED", repository.allShopContactRequests.first().first().status)
    assertEquals(1, repository.allShopProducts.first().size)
  }
}

private class InMemoryAwaazDao : AwaazDao {
  private val posts = MutableStateFlow<List<AwaazPostEntity>>(emptyList())
  private val comments = MutableStateFlow<List<PostCommentEntity>>(emptyList())
  private val profile = MutableStateFlow<UserProfileEntity?>(UserProfileEntity())
  private val accounts = mutableListOf<LocalAccountEntity>()
  private val polls = MutableStateFlow<List<CampusPollEntity>>(emptyList())
  private val pollOptions = MutableStateFlow<List<PollOptionEntity>>(emptyList())
  private val pollVotes = MutableStateFlow<List<PollVoteEntity>>(emptyList())
  private val challenges = MutableStateFlow<List<StudentChallengeEntity>>(emptyList())
  private val tickets = MutableStateFlow<List<HelpTicketEntity>>(emptyList())
  private val stories = MutableStateFlow<List<HelpStoryEntity>>(emptyList())
  private val donors = MutableStateFlow<List<BloodDonorEntity>>(emptyList())
  private val shops = MutableStateFlow<List<ShopProfileEntity>>(emptyList())
  private val products = MutableStateFlow<List<ShopProductEntity>>(emptyList())
  private val contactRequests = MutableStateFlow<List<ShopContactRequestEntity>>(emptyList())
  private var nextId = 1L

  override fun observeAllPosts(): Flow<List<AwaazPostEntity>> = posts
  override suspend fun getPostByIdOnce(postId: Long): AwaazPostEntity? = posts.value.firstOrNull { it.id == postId }
  override suspend fun getPostCount(): Int = posts.value.size
  override suspend fun getPostCountByTitle(title: String): Int = posts.value.count { it.title == title }
  override suspend fun updateImageByTitle(title: String, imageUri: String) {
    posts.value = posts.value.map { if (it.title == title) it.copy(imageUri = imageUri) else it }
  }
  override suspend fun backfillAuthorId(authorName: String, authorId: String) {
    posts.value = posts.value.map {
      if (it.authorName == authorName && it.authorId.isEmpty()) it.copy(authorId = authorId) else it
    }
  }
  override suspend fun updateBodyByTitle(title: String, body: String) {
    posts.value = posts.value.map { if (it.title == title) it.copy(body = body) else it }
  }
  override suspend fun updateLocationByTitle(title: String, locationLabel: String) {
    posts.value = posts.value.map { if (it.title == title) it.copy(locationLabel = locationLabel) else it }
  }
  override suspend fun insertPost(post: AwaazPostEntity): Long {
    val id = if (post.id > 0) post.id else nextId++
    posts.value = listOf(post.copy(id = id)) + posts.value.filterNot { it.id == id }
    return id
  }
  override suspend fun insertPosts(posts: List<AwaazPostEntity>) {
    posts.forEach { insertPost(it) }
  }
  override suspend fun updatePost(post: AwaazPostEntity) {
    posts.value = posts.value.map { if (it.id == post.id) post else it }
  }
  override suspend fun deletePost(postId: Long) {
    posts.value = posts.value.filterNot { it.id == postId }
  }
  override suspend fun updateLikeState(postId: Long, isLiked: Boolean, likesCount: Int) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(isLiked = isLiked, likesCount = likesCount) else it }
  }
  override suspend fun toggleBookmark(postId: Long) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(isBookmarked = !it.isBookmarked) else it }
  }
  override suspend fun contributeToFundraiser(postId: Long, amount: Int) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(raisedAmount = it.raisedAmount + amount) else it }
  }
  override suspend fun updatePostResolved(postId: Long, isResolved: Boolean) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(isResolved = isResolved) else it }
  }
  override suspend fun updatePostModerationStatus(postId: Long, moderationStatus: String) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(moderationStatus = moderationStatus) else it }
  }
  override suspend fun updatePostSettings(postId: Long, isPrivate: Boolean, allowComments: Boolean, allowReviews: Boolean) {
    posts.value = posts.value.map {
      if (it.id == postId) it.copy(isPrivate = isPrivate, allowComments = allowComments, allowReviews = allowReviews) else it
    }
  }

  override fun observeAllComments(): Flow<List<PostCommentEntity>> = comments
  override suspend fun insertComment(comment: PostCommentEntity): Long {
    val id = nextId++
    comments.value = listOf(comment.copy(id = id)) + comments.value
    return id
  }
  override suspend fun insertComments(comments: List<PostCommentEntity>) {
    comments.forEach { insertComment(it) }
  }
  override suspend fun addRatingToPost(postId: Long, rating: Float) {
    posts.value = posts.value.map {
      if (it.id == postId) it.copy(ratingSum = it.ratingSum + rating, ratingCount = it.ratingCount + 1) else it
    }
  }

  override fun observeUserProfile(): Flow<UserProfileEntity?> = profile
  override suspend fun getUserProfileOnce(): UserProfileEntity? = profile.value
  override suspend fun upsertUserProfile(profile: UserProfileEntity) {
    this.profile.value = profile
  }
  override suspend fun updateUserPhotoUri(photoUri: String?) {
    profile.value = profile.value?.copy(photoUri = photoUri)
  }

  override suspend fun getAccountCount(): Int = accounts.size
  override suspend fun getAccountByEmail(email: String): LocalAccountEntity? =
    accounts.firstOrNull { it.email.equals(email, ignoreCase = true) }
  override suspend fun getAccountByDisplayName(displayName: String): LocalAccountEntity? =
    accounts.firstOrNull { it.displayName.equals(displayName, ignoreCase = true) }
  override suspend fun insertLocalAccount(account: LocalAccountEntity) {
    accounts.add(account)
  }
  override suspend fun updateAccountProfile(userId: String, displayName: String, department: String, gender: String, age: Int) {
    accounts.replaceAll {
      if (it.userId == userId) it.copy(displayName = displayName, department = department, gender = gender, age = age) else it
    }
  }

  override fun observePolls(): Flow<List<CampusPollEntity>> = polls
  override fun observePollOptions(): Flow<List<PollOptionEntity>> = pollOptions
  override fun observePollVotes(): Flow<List<PollVoteEntity>> = pollVotes
  override suspend fun getPollCount(): Int = polls.value.size
  override suspend fun insertPoll(poll: CampusPollEntity): Long = nextId++.also { id ->
    polls.value = listOf(poll.copy(id = id)) + polls.value
  }
  override suspend fun insertPollOptions(options: List<PollOptionEntity>) {
    pollOptions.value = pollOptions.value + options
  }
  override suspend fun getVoteForPoll(pollId: Long, voterId: String): PollVoteEntity? =
    pollVotes.value.firstOrNull { it.pollId == pollId && it.voterId == voterId }
  override suspend fun upsertPollVote(vote: PollVoteEntity) {
    pollVotes.value = pollVotes.value.filterNot { it.pollId == vote.pollId && it.voterId == vote.voterId } + vote
  }
  override suspend fun incrementOptionVotes(pollId: Long, optionIndex: Int) {}
  override suspend fun decrementOptionVotes(pollId: Long, optionIndex: Int) {}
  override suspend fun deletePoll(pollId: Long) { polls.value = polls.value.filterNot { it.id == pollId } }
  override suspend fun deletePollOptions(pollId: Long) { pollOptions.value = pollOptions.value.filterNot { it.pollId == pollId } }
  override suspend fun deletePollVotes(pollId: Long) { pollVotes.value = pollVotes.value.filterNot { it.pollId == pollId } }

  override suspend fun getChallengeCount(): Int = challenges.value.size
  override fun observeChallenges(): Flow<List<StudentChallengeEntity>> = challenges
  override suspend fun insertChallenges(challenges: List<StudentChallengeEntity>) {
    this.challenges.value = challenges
  }
  override suspend fun updateChallengeState(challengeId: Long, isCompleted: Boolean, streakCount: Int) {}
  override suspend fun getChallengeByIdOnce(challengeId: Long): StudentChallengeEntity? =
    challenges.value.firstOrNull { it.id == challengeId }

  override fun observeHelpTickets(): Flow<List<HelpTicketEntity>> = tickets
  override suspend fun insertHelpTicket(ticket: HelpTicketEntity): Long {
    val id = nextId++
    tickets.value = listOf(ticket.copy(id = id)) + tickets.value
    return id
  }
  override suspend fun updateTicketAssistantReply(ticketId: Long, reply: String, status: String) {
    tickets.value = tickets.value.map {
      if (it.id == ticketId) it.copy(humanAssistantReply = reply, status = status) else it
    }
  }

  override fun observeHelpStories(): Flow<List<HelpStoryEntity>> = stories
  override suspend fun getHelpStoryCount(): Int = stories.value.size
  override suspend fun getHelpStoryOnce(storyId: Long): HelpStoryEntity? =
    stories.value.firstOrNull { it.id == storyId }
  override suspend fun insertHelpStory(story: HelpStoryEntity): Long {
    val id = if (story.id > 0) story.id else nextId++
    stories.value = listOf(story.copy(id = id)) + stories.value.filterNot { it.id == id }
    return id
  }
  override suspend fun insertHelpStories(stories: List<HelpStoryEntity>) {
    stories.forEach { insertHelpStory(it) }
  }
  override suspend fun updateHelpStoryLike(storyId: Long, isLiked: Boolean, likesCount: Int) {
    stories.value = stories.value.map {
      if (it.id == storyId) it.copy(isLiked = isLiked, likesCount = likesCount) else it
    }
  }
  override suspend fun incrementHelpStoryShares(storyId: Long) {
    stories.value = stories.value.map {
      if (it.id == storyId) it.copy(sharesCount = it.sharesCount + 1) else it
    }
  }

  override fun observeBloodDonors(): Flow<List<BloodDonorEntity>> = donors
  override suspend fun getBloodDonorCount(): Int = donors.value.size
  override suspend fun insertBloodDonor(donor: BloodDonorEntity): Long {
    val id = if (donor.id > 0) donor.id else nextId++
    donors.value = listOf(donor.copy(id = id)) + donors.value.filterNot { it.id == id }
    return id
  }
  override suspend fun insertBloodDonors(donors: List<BloodDonorEntity>) {
    donors.forEach { insertBloodDonor(it) }
  }
  override suspend fun updateBloodDonorAvailability(donorId: Long, isAvailable: Boolean) {
    donors.value = donors.value.map {
      if (it.id == donorId) it.copy(isAvailable = isAvailable) else it
    }
  }

  override fun observeShopProfiles(): Flow<List<ShopProfileEntity>> = shops
  override suspend fun getShopProfileCount(): Int = shops.value.size
  override suspend fun insertShopProfile(shop: ShopProfileEntity): Long {
    val id = if (shop.id > 0) shop.id else nextId++
    shops.value = listOf(shop.copy(id = id)) + shops.value.filterNot { it.id == id }
    return id
  }
  override suspend fun updateShopPhonePrivacy(shopId: Long, isPhonePrivate: Boolean) {
    shops.value = shops.value.map {
      if (it.id == shopId) it.copy(isPhonePrivate = isPhonePrivate) else it
    }
  }

  override fun observeShopProducts(): Flow<List<ShopProductEntity>> = products
  override suspend fun insertShopProduct(product: ShopProductEntity): Long {
    val id = if (product.id > 0) product.id else nextId++
    products.value = products.value + product.copy(id = id)
    return id
  }
  override suspend fun insertShopProducts(products: List<ShopProductEntity>) {
    products.forEach { insertShopProduct(it) }
  }

  override fun observeShopContactRequests(): Flow<List<ShopContactRequestEntity>> = contactRequests
  override suspend fun insertShopContactRequest(request: ShopContactRequestEntity): Long {
    val id = if (request.id > 0) request.id else nextId++
    contactRequests.value = listOf(request.copy(id = id)) + contactRequests.value
    return id
  }
  override suspend fun updateShopContactRequestStatus(requestId: Long, status: String) {
    contactRequests.value = contactRequests.value.map {
      if (it.id == requestId) it.copy(status = status) else it
    }
  }
}
