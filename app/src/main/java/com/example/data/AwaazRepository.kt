package com.example.data

import kotlinx.coroutines.flow.Flow

class AwaazRepository(private val dao: AwaazDao) {
  val allPosts: Flow<List<AwaazPostEntity>> = dao.observeAllPosts()
  val allComments: Flow<List<PostCommentEntity>> = dao.observeAllComments()
  val moodCheckIns: Flow<List<MoodCheckInEntity>> = dao.observeMoodCheckIns()
  val voiceMessages: Flow<List<VoiceRoomMessageEntity>> = dao.observeVoiceMessages()
  val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()

  suspend fun ensureSeeded() {
    if (dao.getUserProfileOnce() == null) {
      dao.upsertUserProfile(UserProfileEntity())
    }
    if (dao.getPostCount() > 0) {
      syncRealisticMediaAndFoodMenu()
      return
    }

    val now = System.currentTimeMillis()
    val seedPosts = listOf(
      AwaazPostEntity(
        featureType = FeatureType.STORY.name,
        topicTag = "Anxiety",
        moodTag = "Calm",
        authorName = "Maya",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "How I managed anxiety today",
        body = "Morning exams felt overwhelming until I tried the 1-minute guided breathing circle and spoke in the Peer Support voice room. Writing down three small wins helped me stay grounded all afternoon.",
        imageUri = "drawable:img_avatar_ayesha",
        likesCount = 342,
        ratingSum = 19.5f,
        ratingCount = 4,
        readTimeLabel = "4 min read • by Maya • 2.1k views",
        createdAtMillis = now - 60_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Studies",
        moodTag = "Motivated",
        authorName = "Zara",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Late-night study circle at Central Library",
        body = "Anyone preparing for Algorithms & Data Structures midterms? Four of us are sitting near the quiet courtyard tables with flashcards and warm chai. Drop by or share your toughest topic!",
        imageUri = "drawable:img_student_community",
        likesCount = 128,
        ratingSum = 14.5f,
        ratingCount = 3,
        locationLabel = "Central Library Courtyard",
        mapX = 0.34f,
        mapY = 0.32f,
        readTimeLabel = "2 min read • 14 replies",
        createdAtMillis = now - 180_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Family",
        moodTag = "Grateful",
        authorName = "Ayesha",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Balancing hostel life & family expectations",
        body = "First semester away from home can feel lonely at sunset. Calling home for 10 minutes without checking emails helped me feel connected again.",
        imageUri = "drawable:img_avatar_maya",
        isPrivate = true,
        likesCount = 1,
        readTimeLabel = "Private Reflection",
        createdAtMillis = now - 240_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.LOST_FOUND.name,
        topicTag = "Lost",
        moodTag = "Need Support",
        authorName = "Hira",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Found: Beige Tote Bag with Calculus Notebook",
        body = "Found near Science Block Room 204 after the 11 AM lecture. Inside is a Spiral Calculus notebook, earbuds case, and keys. Kept safely at the Student Help Desk.",
        imageUri = "drawable:img_lost_found",
        likesCount = 46,
        locationLabel = "Science Block • Room 204",
        mapX = 0.68f,
        mapY = 0.28f,
        contactOrCommissionInfo = "Verify with Student ID at Help Desk",
        readTimeLabel = "Found 35 mins ago",
        createdAtMillis = now - 300_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.LOST_FOUND.name,
        topicTag = "Lost",
        moodTag = "Stressed",
        authorName = "Sana",
        authorAvatarKey = "zara",
        isVerified = false,
        title = "Lost: Wireless Earbuds Case (Cream White)",
        body = "Dropped somewhere between the Girls Common Room and CS Cafe around 9:15 AM. Has a tiny brown knit charm attached.",
        likesCount = 29,
        locationLabel = "CS Cafe Walkway",
        mapX = 0.52f,
        mapY = 0.58f,
        contactOrCommissionInfo = "Message via Awaaz Community",
        readTimeLabel = "Lost 2 hrs ago",
        createdAtMillis = now - 420_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.HELP.name,
        topicTag = "Stress",
        moodTag = "Anxious",
        authorName = "Maya",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Need peer guidance on Scholarship Essay Review",
        body = "Application deadline is Friday and I'm nervous about my personal statement structure. Would love 15 minutes of feedback from a senior student!",
        imageUri = "drawable:img_help_assistance",
        likesCount = 64,
        locationLabel = "Online Voice Room / Campus",
        mapX = 0.22f,
        mapY = 0.64f,
        contactOrCommissionInfo = "Peer Mentor Match Active",
        readTimeLabel = "Urgent • Today",
        createdAtMillis = now - 540_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FUNDRAISING.name,
        topicTag = "Studies",
        moodTag = "Grateful",
        authorName = "Zara",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Semester Lab & Exam Fee Support for Verified Student",
        body = "Verified by Student Welfare Council. Helping a final-year Biochemistry student cover spring lab materials and semester examination fees before registration closes.",
        imageUri = "drawable:img_fundraising_aid",
        likesCount = 215,
        targetAmount = 50000,
        raisedAmount = 36500,
        ratingSum = 24.5f,
        ratingCount = 5,
        locationLabel = "Verified • Welfare Cell",
        contactOrCommissionInfo = "100% Direct Campus Disbursement",
        readTimeLabel = "73% funded • 142 donors",
        createdAtMillis = now - 660_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FUNDRAISING.name,
        topicTag = "Family",
        moodTag = "Grateful",
        authorName = "Awaaz Welfare Society",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Thalassemia Patient Care & Blood Support Drive",
        body = "Verified campus medical aid initiative supporting young Thalassemia patients with monthly blood screening, iron-chelation medicines, and family care packs. Every contribution counts.",
        imageUri = "drawable:img_fundraising_aid",
        likesCount = 334,
        targetAmount = 80000,
        raisedAmount = 58000,
        ratingSum = 25.0f,
        ratingCount = 5,
        locationLabel = "Student Welfare Center • Gate 2",
        contactOrCommissionInfo = "100% Direct Hospital & Patient Aid",
        readTimeLabel = "73% funded • 218 donors",
        createdAtMillis = now - 690_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FUNDRAISING.name,
        topicTag = "Family",
        moodTag = "Need Support",
        authorName = "Ayesha",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Campus Book Bank & Winter Coat Drive",
        body = "Collecting funds to buy 40 engineering & medical reference textbooks for incoming scholarship students from rural areas.",
        likesCount = 178,
        targetAmount = 30000,
        raisedAmount = 22000,
        ratingSum = 19.0f,
        ratingCount = 4,
        locationLabel = "Awaaz Book Bank",
        contactOrCommissionInfo = "Verified Student Initiative",
        readTimeLabel = "73% funded • 89 donors",
        createdAtMillis = now - 720_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.NOTES.name,
        topicTag = "Studies",
        moodTag = "Motivated",
        authorName = "Maya",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Operating Systems Complete Midterm Notes + Solved Past Papers",
        body = "Clean handwritten & diagrammed notes plus Advanced Calculus & Computer Science books ready to exchange with fellow students at the library!",
        imageUri = "drawable:img_notes_exchange",
        likesCount = 289,
        ratingSum = 24.0f,
        ratingCount = 5,
        locationLabel = "CS Dept • Semester 5",
        contactOrCommissionInfo = "Free Exchange • PDF & Physical",
        readTimeLabel = "24 pages • 4.8★",
        createdAtMillis = now - 840_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Calm",
        authorName = "Chai & Samosa Corner",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Crispy Golden Samosas & Masala Chai",
        body = "Fresh flaky potato samosas served hot with green mint chutney, tamarind sauce, and steaming cardamom chai right next to the Library Annex.",
        imageUri = "drawable:img_food_samosa",
        likesCount = 268,
        ratingSum = 24.5f,
        ratingCount = 5,
        locationLabel = "Library Annex • 120m away",
        mapX = 0.76f,
        mapY = 0.62f,
        contactOrCommissionInfo = "PKR 120/plate • 5% Aid Commission",
        readTimeLabel = "Open till 10 PM • 4.9★",
        createdAtMillis = now - 960_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Motivated",
        authorName = "Saffron Biryani House",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Special Chicken Dum Biryani & Cool Raita",
        body = "Fragrant saffron basmati rice layered with tender spiced chicken, crispy fried onions, fresh mint, and homemade cucumber raita.",
        imageUri = "drawable:img_food_biryani",
        likesCount = 312,
        ratingSum = 24.0f,
        ratingCount = 5,
        locationLabel = "Main Quad • Gate 1",
        mapX = 0.25f,
        mapY = 0.24f,
        contactOrCommissionInfo = "PKR 320/bowl • 5% Aid Commission",
        readTimeLabel = "Open till 9:30 PM • 4.8★",
        createdAtMillis = now - 980_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Grateful",
        authorName = "Campus Crust Pizzeria",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Artisan Wood-Fired Cheese & Fajita Pizza",
        body = "Hot stone-baked pizza with melted mozzarella, grilled chicken toppings, and fresh basil. Student group combo deals available!",
        imageUri = "drawable:img_food_pizza",
        likesCount = 245,
        ratingSum = 23.5f,
        ratingCount = 5,
        locationLabel = "Student Center • Floor 1",
        mapX = 0.45f,
        mapY = 0.35f,
        contactOrCommissionInfo = "PKR 650/med • 5% Aid Commission",
        readTimeLabel = "Open till 11 PM • 4.7★",
        createdAtMillis = now - 1_000_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Calm",
        authorName = "Levant Wrap Express",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Grilled Chicken Shawarma & Garlic Fries",
        body = "Warm toasted flatbread packed with juicy spiced chicken, creamy garlic sauce, crisp veggies, and a side of seasoned fries.",
        imageUri = "drawable:img_food_shawarma",
        likesCount = 198,
        ratingSum = 19.2f,
        ratingCount = 4,
        locationLabel = "CS Block Courtyard",
        mapX = 0.62f,
        mapY = 0.48f,
        contactOrCommissionInfo = "PKR 260/wrap • 5% Aid Commission",
        readTimeLabel = "Open till 10 PM • 4.8★",
        createdAtMillis = now - 1_040_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Motivated",
        authorName = "Crunch Lab Burgers",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Crispy Zinger Cheese Burger & Fries",
        body = "Golden crunchy chicken fillet with melted cheddar, fresh lettuce, tomatoes, and signature sauce in a toasted brioche bun.",
        imageUri = "drawable:img_food_burger",
        likesCount = 229,
        ratingSum = 23.8f,
        ratingCount = 5,
        locationLabel = "Hostel Road • Cafe Row",
        mapX = 0.32f,
        mapY = 0.68f,
        contactOrCommissionInfo = "PKR 380/meal • 5% Aid Commission",
        readTimeLabel = "Open till 11 PM • 4.8★",
        createdAtMillis = now - 1_080_000L,
      ),
    )
    dao.insertPosts(seedPosts)

    dao.insertComments(
      listOf(
        PostCommentEntity(
          postId = 1,
          authorName = "Ayesha",
          authorAvatarKey = "ayesha",
          text = "Thank you Maya, the 1-minute breathing timer actually helped before my quiz!",
          rating = 5,
          isReview = true,
        ),
        PostCommentEntity(
          postId = 9,
          authorName = "Zara",
          authorAvatarKey = "zara",
          text = "Best semaphore diagrams on campus. Saved my midterm prep!",
          rating = 5,
          isReview = true,
        ),
        PostCommentEntity(
          postId = 10,
          authorName = "Maya",
          authorAvatarKey = "maya",
          text = "Love the quiet corners and the 5% commission going to student aid!",
          rating = 5,
          isReview = true,
        ),
      )
    )

    dao.insertMoodCheckIn(
      MoodCheckInEntity(
        mood = "Calm",
        questionPrompt = "How is your heart feeling today?",
        note = "Feeling steady after morning chai and talking to Maya.",
        isPrivate = true,
      )
    )

    dao.insertVoiceMessages(
      listOf(
        VoiceRoomMessageEntity(
          roomTitle = "Peer Support",
          senderName = "Maya (Host)",
          senderAvatarKey = "maya",
          message = "Welcome everyone! You're safe here. Feel free to listen quietly or share what's on your mind.",
        ),
        VoiceRoomMessageEntity(
          roomTitle = "Peer Support",
          senderName = "Zara",
          senderAvatarKey = "zara",
          message = "Midterm pressure was high this morning, but taking a deep breath together helps so much.",
        ),
      )
    )
  }

  private suspend fun syncRealisticMediaAndFoodMenu() {
    dao.updateImageByTitle("Late-night study circle at Central Library", "drawable:img_student_community")
    dao.updateImageByTitle("Need peer guidance on Scholarship Essay Review", "drawable:img_help_assistance")
    dao.updateImageByTitle("Semester Lab & Exam Fee Support for Verified Student", "drawable:img_fundraising_aid")
    dao.updateImageByTitle("Found: Beige Tote Bag with Calculus Notebook", "drawable:img_lost_found")
    dao.updateImageByTitle("Operating Systems Complete Midterm Notes + Solved Past Papers", "drawable:img_notes_exchange")
    dao.updateImageByTitle("Chai & Chapter — Student Study Cafe", "drawable:img_food_samosa")
    dao.updateImageByTitle("Saffron Bowl — Healthy Campus Meals", "drawable:img_food_biryani")

    val now = System.currentTimeMillis()
    val extras = listOf(
      AwaazPostEntity(
        featureType = FeatureType.FUNDRAISING.name,
        topicTag = "Family",
        moodTag = "Grateful",
        authorName = "Awaaz Welfare Society",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Thalassemia Patient Care & Blood Support Drive",
        body = "Verified campus medical aid initiative supporting young Thalassemia patients with monthly blood screening, iron-chelation medicines, and family care packs. Every contribution counts.",
        imageUri = "drawable:img_fundraising_aid",
        likesCount = 334,
        targetAmount = 80000,
        raisedAmount = 58000,
        ratingSum = 25.0f,
        ratingCount = 5,
        locationLabel = "Student Welfare Center • Gate 2",
        contactOrCommissionInfo = "100% Direct Hospital & Patient Aid",
        readTimeLabel = "73% funded • 218 donors",
        createdAtMillis = now - 690_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Calm",
        authorName = "Chai & Samosa Corner",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Crispy Golden Samosas & Masala Chai",
        body = "Fresh flaky potato samosas served hot with green mint chutney, tamarind sauce, and steaming cardamom chai right next to the Library Annex.",
        imageUri = "drawable:img_food_samosa",
        likesCount = 268,
        ratingSum = 24.5f,
        ratingCount = 5,
        locationLabel = "Library Annex • 120m away",
        mapX = 0.76f,
        mapY = 0.62f,
        contactOrCommissionInfo = "PKR 120/plate • 5% Aid Commission",
        readTimeLabel = "Open till 10 PM • 4.9★",
        createdAtMillis = now - 950_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Motivated",
        authorName = "Saffron Biryani House",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Special Chicken Dum Biryani & Cool Raita",
        body = "Fragrant saffron basmati rice layered with tender spiced chicken, crispy fried onions, fresh mint, and homemade cucumber raita.",
        imageUri = "drawable:img_food_biryani",
        likesCount = 312,
        ratingSum = 24.0f,
        ratingCount = 5,
        locationLabel = "Main Quad • Gate 1",
        mapX = 0.25f,
        mapY = 0.24f,
        contactOrCommissionInfo = "PKR 320/bowl • 5% Aid Commission",
        readTimeLabel = "Open till 9:30 PM • 4.8★",
        createdAtMillis = now - 970_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Grateful",
        authorName = "Campus Crust Pizzeria",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Artisan Wood-Fired Cheese & Fajita Pizza",
        body = "Hot stone-baked pizza with melted mozzarella, grilled chicken toppings, and fresh basil. Student group combo deals available!",
        imageUri = "drawable:img_food_pizza",
        likesCount = 245,
        ratingSum = 23.5f,
        ratingCount = 5,
        locationLabel = "Student Center • Floor 1",
        mapX = 0.45f,
        mapY = 0.35f,
        contactOrCommissionInfo = "PKR 650/med • 5% Aid Commission",
        readTimeLabel = "Open till 11 PM • 4.7★",
        createdAtMillis = now - 990_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Calm",
        authorName = "Levant Wrap Express",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Grilled Chicken Shawarma & Garlic Fries",
        body = "Warm toasted flatbread packed with juicy spiced chicken, creamy garlic sauce, crisp veggies, and a side of seasoned fries.",
        imageUri = "drawable:img_food_shawarma",
        likesCount = 198,
        ratingSum = 19.2f,
        ratingCount = 4,
        locationLabel = "CS Block Courtyard",
        mapX = 0.62f,
        mapY = 0.48f,
        contactOrCommissionInfo = "PKR 260/wrap • 5% Aid Commission",
        readTimeLabel = "Open till 10 PM • 4.8★",
        createdAtMillis = now - 1_010_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FOOD_SHOP.name,
        topicTag = "Campus Life",
        moodTag = "Motivated",
        authorName = "Crunch Lab Burgers",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Crispy Zinger Cheese Burger & Fries",
        body = "Golden crunchy chicken fillet with melted cheddar, fresh lettuce, tomatoes, and signature sauce in a toasted brioche bun.",
        imageUri = "drawable:img_food_burger",
        likesCount = 229,
        ratingSum = 23.8f,
        ratingCount = 5,
        locationLabel = "Hostel Road • Cafe Row",
        mapX = 0.32f,
        mapY = 0.68f,
        contactOrCommissionInfo = "PKR 380/meal • 5% Aid Commission",
        readTimeLabel = "Open till 11 PM • 4.8★",
        createdAtMillis = now - 1_030_000L,
      ),
    )
    extras.forEach { post ->
      if (dao.getPostCountByTitle(post.title) == 0) {
        dao.insertPost(post)
      }
    }
  }

  suspend fun createPost(post: AwaazPostEntity): Long = dao.insertPost(post)

  suspend fun deletePost(postId: Long) = dao.deletePost(postId)

  suspend fun toggleLike(postId: Long) = dao.toggleLike(postId)

  suspend fun toggleBookmark(postId: Long) = dao.toggleBookmark(postId)

  suspend fun contributeToFundraiser(postId: Long, amount: Int) =
    dao.contributeToFundraiser(postId, amount)

  suspend fun updatePostSettings(
    postId: Long,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
    moodTag: String,
  ) = dao.updatePostSettings(postId, isPrivate, allowComments, allowReviews, moodTag)

  suspend fun addCommentOrReview(
    postId: Long,
    authorName: String,
    authorAvatarKey: String,
    text: String,
    rating: Int,
    isReview: Boolean,
  ) {
    dao.insertComment(
      PostCommentEntity(
        postId = postId,
        authorName = authorName,
        authorAvatarKey = authorAvatarKey,
        text = text,
        rating = rating,
        isReview = isReview,
      )
    )
    if (isReview && rating in 1..5) {
      dao.addRatingToPost(postId, rating.toFloat())
    }
  }

  suspend fun addMoodCheckIn(mood: String, questionPrompt: String, note: String, isPrivate: Boolean) {
    dao.insertMoodCheckIn(
      MoodCheckInEntity(
        mood = mood,
        questionPrompt = questionPrompt,
        note = note,
        isPrivate = isPrivate,
      )
    )
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(current.copy(currentMood = mood))
  }

  suspend fun sendVoiceMessage(roomTitle: String, senderName: String, senderAvatarKey: String, message: String) {
    dao.insertVoiceMessage(
      VoiceRoomMessageEntity(
        roomTitle = roomTitle,
        senderName = senderName,
        senderAvatarKey = senderAvatarKey,
        message = message,
      )
    )
  }

  suspend fun incrementBreathingCount() {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(current.copy(breathingSessionsDone = current.breathingSessionsDone + 1))
  }

  suspend fun updateProfile(displayName: String, department: String, defaultPrivate: Boolean, defaultAllowReviews: Boolean) {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(
      current.copy(
        displayName = displayName.ifBlank { "Ayesha" },
        campusDepartment = department.ifBlank { "BS Computer Science" },
        defaultPrivatePosts = defaultPrivate,
        defaultAllowReviews = defaultAllowReviews,
      )
    )
  }
}
