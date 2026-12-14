package com.example.data

import com.example.auth.PasswordHasher
import kotlinx.coroutines.flow.Flow

enum class AuthFieldTarget {
  GENERAL,
  NAME,
  EMAIL_OR_USERNAME,
  PASSWORD,
  CONFIRM_PASSWORD,
  AGE,
}

sealed interface AuthActionResult {
  data class Success(val profile: UserProfileEntity) : AuthActionResult
  data class Error(
    val message: String,
    val field: AuthFieldTarget = AuthFieldTarget.GENERAL,
  ) : AuthActionResult
}

class AwaazRepository(private val dao: AwaazDao) {
  val allPosts: Flow<List<AwaazPostEntity>> = dao.observeAllPosts()
  val allComments: Flow<List<PostCommentEntity>> = dao.observeAllComments()
  val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()
  val allPolls: Flow<List<CampusPollEntity>> = dao.observePolls()
  val allPollOptions: Flow<List<PollOptionEntity>> = dao.observePollOptions()
  val allPollVotes: Flow<List<PollVoteEntity>> = dao.observePollVotes()
  val allChallenges: Flow<List<StudentChallengeEntity>> = dao.observeChallenges()
  val allHelpTickets: Flow<List<HelpTicketEntity>> = dao.observeHelpTickets()
  val allHelpStories: Flow<List<HelpStoryEntity>> = dao.observeHelpStories()
  val allBloodDonors: Flow<List<BloodDonorEntity>> = dao.observeBloodDonors()
  val allShopProfiles: Flow<List<ShopProfileEntity>> = dao.observeShopProfiles()
  val allShopProducts: Flow<List<ShopProductEntity>> = dao.observeShopProducts()
  val allShopContactRequests: Flow<List<ShopContactRequestEntity>> = dao.observeShopContactRequests()

  suspend fun ensureSeeded() {
    if (dao.getUserProfileOnce() == null) {
      dao.upsertUserProfile(UserProfileEntity())
    }
    if (dao.getPostCount() == 0) {
      seedInitialPosts()
    } else {
      syncRealisticMediaAndCleanLegacyCopy()
    }
    if (dao.getPollCount() == 0) {
      seedInitialPolls()
    }
    if (dao.getChallengeCount() == 0) {
      seedInitialChallenges()
    }
    if (dao.getHelpStoryCount() == 0) {
      seedInitialHelpStories()
    }
    if (dao.getBloodDonorCount() == 0) {
      seedInitialBloodDonors()
    }
    if (dao.getShopProfileCount() == 0) {
      seedInitialShops()
    }
  }

  private suspend fun seedInitialPosts() {
    val now = System.currentTimeMillis()
    val seedPosts = listOf(
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Anxiety",
        authorName = "Maya",
        authorId = "seed_maya",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "How I stayed calm before morning exams",
        body = "Morning exams felt overwhelming until I tried the 1-minute guided breathing circle on Home and reviewed flashcards with two classmates. Writing down three small wins helped me stay grounded all afternoon.",
        imageUri = "drawable:img_avatar_ayesha",
        likesCount = 142,
        ratingSum = 19.5f,
        ratingCount = 4,
        readTimeLabel = "3 min read",
        createdAtMillis = now - 60_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.COMMUNITY.name,
        topicTag = "Studies",
        authorName = "Zara",
        authorId = "seed_zara",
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
        authorName = "Ayesha",
        authorId = "local_ayesha",
        authorAvatarKey = "ayesha",
        isVerified = true,
        title = "Balancing hostel life & family expectations",
        body = "First semester away from home can feel lonely at sunset. Setting aside 10 quiet minutes to call family without checking emails helped me feel connected again.",
        imageUri = "drawable:img_avatar_maya",
        isPrivate = true,
        likesCount = 1,
        readTimeLabel = "Private Reflection",
        createdAtMillis = now - 240_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.LOST_FOUND.name,
        topicTag = "Lost & Found",
        issueCategory = "Found",
        authorName = "Hira",
        authorId = "seed_hira",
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
        topicTag = "Lost & Found",
        issueCategory = "Lost",
        authorName = "Sana",
        authorId = "seed_sana",
        authorAvatarKey = "zara",
        isVerified = false,
        title = "Lost: Wireless Earbuds Case (Cream White)",
        body = "Dropped somewhere between the Girls Common Room and CS Cafe around 9:15 AM. Has a tiny brown knit charm attached.",
        likesCount = 29,
        locationLabel = "CS Cafe Walkway",
        mapX = 0.52f,
        mapY = 0.58f,
        contactOrCommissionInfo = "Reply in Help & Lost Desk",
        readTimeLabel = "Lost 2 hrs ago",
        createdAtMillis = now - 420_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.HELP.name,
        topicTag = "Academic",
        issueCategory = "Academic Help",
        authorName = "Maya",
        authorId = "seed_maya",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Need peer guidance on Scholarship Essay Review",
        body = "Application deadline is Friday and I'm unsure about my personal statement structure. Would love 15 minutes of written feedback from a senior student!",
        imageUri = "drawable:img_help_assistance",
        likesCount = 64,
        locationLabel = "Student Help Desk • Academic Wing",
        mapX = 0.22f,
        mapY = 0.64f,
        contactOrCommissionInfo = "Peer Mentor Match Active",
        readTimeLabel = "Priority • Today",
        createdAtMillis = now - 540_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.HELP.name,
        topicTag = "Campus Safety",
        issueCategory = "Hostel & Facility",
        authorName = "Hira",
        authorId = "seed_hira",
        authorAvatarKey = "zara",
        isVerified = true,
        title = "Streetlight dimmed near Hostel Gate 3 walkway",
        body = "Reported to Campus Facilities & Welfare Desk so evening students walking back from the library have bright lighting along the north gate path.",
        likesCount = 52,
        locationLabel = "Hostel Gate 3 • North Path",
        mapX = 0.30f,
        mapY = 0.72f,
        contactOrCommissionInfo = "Facilities Ticket Logged",
        readTimeLabel = "Issue Report • Active",
        createdAtMillis = now - 590_000L,
      ),
      AwaazPostEntity(
        featureType = FeatureType.FUNDRAISING.name,
        topicTag = "Studies",
        authorName = "Zara",
        authorId = "seed_zara",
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
        authorName = "Awaaz Welfare Society",
        authorId = "seed_welfare",
        authorAvatarKey = "maya",
        isVerified = true,
        title = "Thalassemia Patient Care & Blood Support Drive",
        body = "Verified campus medical aid initiative supporting young Thalassemia patients with monthly blood screening, iron-chelation medicines, and family care packs.",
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
        topicTag = "Studies",
        authorName = "Ayesha",
        authorId = "local_ayesha",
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
        authorName = "Maya",
        authorId = "seed_maya",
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
        authorName = "Chai & Samosa Corner",
        authorId = "seed_food_1",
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
        authorName = "Saffron Biryani House",
        authorId = "seed_food_2",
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
        authorName = "Campus Crust Pizzeria",
        authorId = "seed_food_3",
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
        authorName = "Levant Wrap Express",
        authorId = "seed_food_4",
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
        authorName = "Crunch Lab Burgers",
        authorId = "seed_food_5",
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
          postId = 11,
          authorName = "Zara",
          authorAvatarKey = "zara",
          text = "Best semaphore diagrams on campus. Saved my midterm prep!",
          rating = 5,
          isReview = true,
        ),
        PostCommentEntity(
          postId = 12,
          authorName = "Maya",
          authorAvatarKey = "maya",
          text = "Love the quiet corners and the 5% commission going to student aid!",
          rating = 5,
          isReview = true,
        ),
      )
    )
  }

  private suspend fun syncRealisticMediaAndCleanLegacyCopy() {
    dao.updateImageByTitle("Late-night study circle at Central Library", "drawable:img_student_community")
    dao.updateImageByTitle("Need peer guidance on Scholarship Essay Review", "drawable:img_help_assistance")
    dao.updateImageByTitle("Semester Lab & Exam Fee Support for Verified Student", "drawable:img_fundraising_aid")
    dao.updateImageByTitle("Found: Beige Tote Bag with Calculus Notebook", "drawable:img_lost_found")
    dao.updateImageByTitle("Operating Systems Complete Midterm Notes + Solved Past Papers", "drawable:img_notes_exchange")
    dao.updateImageByTitle("Chai & Chapter — Student Study Cafe", "drawable:img_food_samosa")
    dao.updateImageByTitle("Saffron Bowl — Healthy Campus Meals", "drawable:img_food_biryani")

    // Remove legacy Voice Room wording in seeded posts for upgraded installations
    dao.updateBodyByTitle(
      "How I managed anxiety today",
      "Morning exams felt overwhelming until I tried the 1-minute guided breathing circle on Home and reviewed flashcards with two classmates. Writing down three small wins helped me stay grounded all afternoon."
    )
    dao.updateLocationByTitle(
      "Need peer guidance on Scholarship Essay Review",
      "Student Help Desk • Academic Wing"
    )
    dao.backfillAuthorId("Ayesha", "local_ayesha")
    dao.backfillAuthorId("Maya", "seed_maya")
    dao.backfillAuthorId("Zara", "seed_zara")
    dao.backfillAuthorId("Hira", "seed_hira")
    dao.backfillAuthorId("Sana", "seed_sana")
  }

  private suspend fun seedInitialPolls() {
    val now = System.currentTimeMillis()
    dao.createPollWithOptions(
      poll = CampusPollEntity(
        question = "Which quiet study spot works best for you during exams?",
        topicTag = "Campus Life",
        authorId = "seed_maya",
        authorName = "Maya",
        createdAtMillis = now - 3_600_000L,
      ),
      optionTexts = listOf(
        "Central Library Floor 2",
        "CS Courtyard Quiet Tables",
        "Girls Common Room Study Corner",
        "Hostel Reading Lounge",
      ),
    )
    dao.createPollWithOptions(
      poll = CampusPollEntity(
        question = "Which student benefit should AWAAZ expand first this semester?",
        topicTag = "Benefits",
        authorId = "seed_welfare",
        authorName = "Awaaz Welfare Society",
        createdAtMillis = now - 7_200_000L,
      ),
      optionTexts = listOf(
        "Free Midterm Past Paper Bank",
        "Emergency Exam Fee Micro-Grants",
        "Extended Night Library Shuttle",
        "More 5% Aid Canteen Partners",
      ),
    )
  }

  private suspend fun seedInitialChallenges() {
    dao.insertChallenges(
      listOf(
        StudentChallengeEntity(
          title = "1-Minute Calm Reset",
          description = "Complete one 60-second breathing exercise before class or study.",
          benefitLabel = "+1 Calm Streak",
          isCompleted = false,
          streakCount = 1,
        ),
        StudentChallengeEntity(
          title = "Peer Notes & Study Swap",
          description = "Share or bookmark helpful class notes or review a study resource.",
          benefitLabel = "Library Priority Badge",
          isCompleted = false,
          streakCount = 0,
        ),
        StudentChallengeEntity(
          title = "Campus Kindness Check-In",
          description = "Vote in a Campus Poll or support a verified student post today.",
          benefitLabel = "Community Helper",
          isCompleted = false,
          streakCount = 0,
        ),
        StudentChallengeEntity(
          title = "Screen Break & Hydration",
          description = "Step away from screens for 5 minutes and drink a full glass of water.",
          benefitLabel = "Focus Boost",
          isCompleted = false,
          streakCount = 0,
        ),
      )
    )
  }

  private suspend fun seedInitialHelpStories() {
    val now = System.currentTimeMillis()
    dao.insertHelpStories(
      listOf(
        HelpStoryEntity(
          authorId = "seed_maya",
          authorName = "Maya",
          authorAvatarKey = "maya",
          title = "Paid Final-Year Exam Fee for Classmate",
          storyCaption = "Three friends pooled PKR 15,000 together so a brilliant lab partner could sit for semester finals without delay.",
          category = "Paid Student Fee",
          thumbnailUri = "drawable:img_fundraising_aid",
          durationLabel = "0:32",
          likesCount = 184,
          sharesCount = 29,
          createdAtMillis = now - 300_000L,
        ),
        HelpStoryEntity(
          authorId = "seed_zara",
          authorName = "Zara",
          authorAvatarKey = "zara",
          title = "Gifted Complete Semester Books & Notes",
          storyCaption = "Handed over all 6 Engineering & Economics textbooks plus highlighted past papers to incoming scholarship freshmen.",
          category = "Books Gifted",
          thumbnailUri = "drawable:img_help_story_fee_1797259625723",
          durationLabel = "0:24",
          likesCount = 149,
          sharesCount = 22,
          createdAtMillis = now - 700_000L,
        ),
        HelpStoryEntity(
          authorId = "seed_hira",
          authorName = "Hira",
          authorAvatarKey = "ayesha",
          title = "Urgent O+ Blood Donation Drive at Campus Gate",
          storyCaption = "Verified student volunteers responded within 25 minutes for a Thalassemia care patient at the city hospital.",
          category = "Blood & Medical",
          thumbnailUri = "drawable:img_blood_donation_1797259621677",
          durationLabel = "0:41",
          likesCount = 263,
          sharesCount = 54,
          createdAtMillis = now - 1_200_000L,
        ),
        HelpStoryEntity(
          authorId = "seed_sana",
          authorName = "Sana",
          authorAvatarKey = "maya",
          title = "Evening Samosa & Chai Sharing for Hostel Freshers",
          storyCaption = "Surprising late-night library exam study groups with warm masala chai and crispy samosas from Chai & Chaat.",
          category = "Meal & Care Aid",
          thumbnailUri = "drawable:img_shop_samosa_platter_1797259622126",
          durationLabel = "0:19",
          likesCount = 118,
          sharesCount = 16,
          createdAtMillis = now - 1_800_000L,
        ),
      )
    )
  }

  private suspend fun seedInitialBloodDonors() {
    val now = System.currentTimeMillis()
    dao.insertBloodDonors(
      listOf(
        BloodDonorEntity(
          userId = "seed_donor_1",
          donorName = "Umair Ahmed",
          bloodGroup = "O+",
          department = "BS Software Engineering • Sem 6",
          campusZone = "CS Block Courtyard",
          contactPhone = "+92 301 5551024",
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
          createdAtMillis = now - 100_000L,
        ),
        BloodDonorEntity(
          userId = "seed_donor_2",
          donorName = "Ahad Tariq",
          bloodGroup = "A+",
          department = "BS Biotechnology • Sem 4",
          campusZone = "Science Wing Gate 2",
          contactPhone = "+92 321 5553482",
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
          createdAtMillis = now - 200_000L,
        ),
        BloodDonorEntity(
          userId = "seed_donor_3",
          donorName = "Maya Khalid",
          bloodGroup = "B+",
          department = "BBA Honors • Sem 5",
          campusZone = "Central Library Desk",
          contactPhone = "+92 333 5557891",
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
          createdAtMillis = now - 300_000L,
        ),
        BloodDonorEntity(
          userId = "seed_donor_4",
          donorName = "Hamza Siddiqui",
          bloodGroup = "O-",
          department = "BS Electrical Engg • Sem 7",
          campusZone = "Hostel Block B",
          contactPhone = "+92 345 5559920",
          isAvailable = true,
          lastDonationLabel = "Universal Donor • Ready",
          createdAtMillis = now - 400_000L,
        ),
        BloodDonorEntity(
          userId = "seed_donor_5",
          donorName = "Zara Noor",
          bloodGroup = "AB+",
          department = "BS Psychology • Sem 3",
          campusZone = "Student Center Room 102",
          contactPhone = "+92 312 5554418",
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
          createdAtMillis = now - 500_000L,
        ),
        BloodDonorEntity(
          userId = "seed_donor_6",
          donorName = "Bilal Raza",
          bloodGroup = "B-",
          department = "BS Mathematics • Sem 8",
          campusZone = "Sports Complex Lawn",
          contactPhone = "+92 300 5556632",
          isAvailable = true,
          lastDonationLabel = "Eligible Now",
          createdAtMillis = now - 600_000L,
        ),
      )
    )
  }

  private suspend fun seedInitialShops() {
    val now = System.currentTimeMillis()
    val samosaShopId = dao.insertShopProfile(
      ShopProfileEntity(
        ownerId = "shop_owner_1",
        shopName = "Chai & Samosa Chaat Corner",
        shopkeeperName = "Tariq Mehmood",
        category = "Food & Snacks",
        description = "Crispy street-style Pakistani potato samosas, colorful samosa chaat with mint & tamarind chutneys, and hot cardamom chai.",
        locationLabel = "Library Annex • Stall 01",
        photoUri = "drawable:img_shop_samosa_platter_1797259622126",
        contactPhone = "+92 300 4412290",
        isPhonePrivate = true,
        rating = 4.9f,
        isOpen = true,
        createdAtMillis = now - 100_000L,
      )
    )
    dao.insertShopProducts(
      listOf(
        ShopProductEntity(shopId = samosaShopId, name = "Special Samosa Chaat Platter", pricePkr = 160, photoUri = "drawable:img_shop_samosa_platter_1797259622126", badge = "Colorful Best"),
        ShopProductEntity(shopId = samosaShopId, name = "Crispy Aloo Samosa + Chutney", pricePkr = 90, photoUri = "drawable:img_food_samosa", badge = "Hot & Fresh"),
        ShopProductEntity(shopId = samosaShopId, name = "Cardamom Masala Chai", pricePkr = 80, photoUri = "drawable:img_food_samosa", badge = "5% Aid"),
      )
    )

    val shawarmaShopId = dao.insertShopProfile(
      ShopProfileEntity(
        ownerId = "shop_owner_2",
        shopName = "Shawarma & Fresh Juice Point",
        shopkeeperName = "Usman Ali",
        category = "Food & Snacks",
        description = "Char-grilled chicken shawarma wraps with garlic mayo, pickles, and fresh seasonal fruit juices made right on campus.",
        locationLabel = "CS Block Courtyard • Stall 04",
        photoUri = "drawable:img_food_shawarma",
        contactPhone = "+92 321 7748812",
        isPhonePrivate = true,
        rating = 4.8f,
        isOpen = true,
        createdAtMillis = now - 200_000L,
      )
    )
    dao.insertShopProducts(
      listOf(
        ShopProductEntity(shopId = shawarmaShopId, name = "Spicy Chicken Shawarma Wrap", pricePkr = 260, photoUri = "drawable:img_food_shawarma", badge = "Student Pick"),
        ShopProductEntity(shopId = shawarmaShopId, name = "Cheese Zinger Wrap + Fries", pricePkr = 350, photoUri = "drawable:img_food_shawarma", badge = "Combo"),
      )
    )

    val biryaniShopId = dao.insertShopProfile(
      ShopProfileEntity(
        ownerId = "shop_owner_3",
        shopName = "Saffron Biryani & Burger Hub",
        shopkeeperName = "Salman Qureshi",
        category = "Food & Snacks",
        description = "Aromatic chicken dum biryani with fresh raita, stone-baked cheese pizza slices, and crispy zinger burgers.",
        locationLabel = "Main Quad • Gate 1 Cafe Row",
        photoUri = "drawable:img_food_biryani",
        contactPhone = "+92 333 9012233",
        isPhonePrivate = false,
        rating = 4.8f,
        isOpen = true,
        createdAtMillis = now - 300_000L,
      )
    )
    dao.insertShopProducts(
      listOf(
        ShopProductEntity(shopId = biryaniShopId, name = "Chicken Dum Biryani & Raita", pricePkr = 320, photoUri = "drawable:img_food_biryani", badge = "Popular"),
        ShopProductEntity(shopId = biryaniShopId, name = "Crispy Zinger Burger Meal", pricePkr = 380, photoUri = "drawable:img_food_burger", badge = "Meal Deal"),
        ShopProductEntity(shopId = biryaniShopId, name = "Fajita Cheese Pizza", pricePkr = 650, photoUri = "drawable:img_food_pizza", badge = "Share Box"),
      )
    )

    val stationeryShopId = dao.insertShopProfile(
      ShopProfileEntity(
        ownerId = "shop_owner_4",
        shopName = "Awaaz Books & Stationery Mart",
        shopkeeperName = "Ahad & Sana",
        category = "Books & Stationery",
        description = "Colorful spiral notebooks, pastel highlighters, scientific calculators, past papers, and low-cost student textbook bundles.",
        locationLabel = "Student Center • Ground Floor",
        photoUri = "drawable:img_shop_stationery_1797259624942",
        contactPhone = "+92 315 8834410",
        isPhonePrivate = false,
        rating = 4.9f,
        isOpen = true,
        createdAtMillis = now - 400_000L,
      )
    )
    dao.insertShopProducts(
      listOf(
        ShopProductEntity(shopId = stationeryShopId, name = "Pastel Spiral Notebook Pack (3)", pricePkr = 450, photoUri = "drawable:img_shop_stationery_1797259624942", badge = "Student Price"),
        ShopProductEntity(shopId = stationeryShopId, name = "Mildliner Highlighter Set", pricePkr = 520, photoUri = "drawable:img_shop_stationery_1797259624942", badge = "Colorful"),
        ShopProductEntity(shopId = stationeryShopId, name = "Midterm Past Paper Booklet", pricePkr = 180, photoUri = "drawable:img_notes_exchange", badge = "Exam Prep"),
      )
    )
  }

  // --- Auth & Profile ---
  suspend fun registerLocalAccount(
    name: String,
    email: String,
    password: String,
    department: String,
    gender: String,
    age: Int,
  ): AuthActionResult {
    // Enforce one verified account per user/device to prevent fake/duplicate accounts
    if (dao.getAccountCount() >= 1) {
      return AuthActionResult.Error(
        message = "One account per user is allowed on this device. Please sign in to your existing account.",
        field = AuthFieldTarget.GENERAL,
      )
    }

    val cleanEmail = email.trim().lowercase()
    val cleanName = name.trim()
    if (cleanName.length < 2 || cleanName.all { it.isDigit() }) {
      return AuthActionResult.Error("Please enter your real full name.", AuthFieldTarget.NAME)
    }
    if (!isRealEmailAddress(cleanEmail)) {
      return AuthActionResult.Error("Your wrong email", AuthFieldTarget.EMAIL_OR_USERNAME)
    }
    if (password.length < 6) {
      return AuthActionResult.Error("Password must be at least 6 characters.", AuthFieldTarget.PASSWORD)
    }
    if (age !in 15..80) {
      return AuthActionResult.Error("Please enter a valid age between 15 and 80.", AuthFieldTarget.AGE)
    }
    if (dao.getAccountByEmail(cleanEmail) != null) {
      return AuthActionResult.Error(
        message = "This email already has an account. Please sign in instead.",
        field = AuthFieldTarget.EMAIL_OR_USERNAME,
      )
    }
    if (dao.getAccountByDisplayName(cleanName) != null) {
      return AuthActionResult.Error(
        message = "This username is already registered. Please sign in instead.",
        field = AuthFieldTarget.NAME,
      )
    }

    val salt = PasswordHasher.generateSaltBase64()
    val hash = PasswordHasher.hashPassword(password, salt)
    val userId = "local_${cleanEmail}"
    val cleanDept = department.trim().ifEmpty { "BS Computer Science • Semester 5" }
    val account = LocalAccountEntity(
      email = cleanEmail,
      userId = userId,
      displayName = cleanName,
      passwordHash = hash,
      salt = salt,
      department = cleanDept,
      gender = gender,
      age = age,
    )
    dao.insertLocalAccount(account)

    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    val updatedProfile = current.copy(
      id = 1,
      displayName = cleanName,
      campusDepartment = cleanDept,
      userId = userId,
      email = cleanEmail,
      gender = gender,
      age = age,
      authProvider = "local",
      photoUri = null,
    )
    dao.upsertUserProfile(updatedProfile)
    return AuthActionResult.Success(updatedProfile)
  }

  suspend fun loginLocalAccount(identifier: String, password: String): AuthActionResult {
    val cleanInput = identifier.trim()
    if (cleanInput.isBlank()) {
      return AuthActionResult.Error("Your wrong username", AuthFieldTarget.EMAIL_OR_USERNAME)
    }

    val account = if (cleanInput.contains("@")) {
      val cleanEmail = cleanInput.lowercase()
      if (!isRealEmailAddress(cleanEmail)) {
        return AuthActionResult.Error("Your wrong email", AuthFieldTarget.EMAIL_OR_USERNAME)
      }
      dao.getAccountByEmail(cleanEmail)
        ?: return AuthActionResult.Error("Your wrong email", AuthFieldTarget.EMAIL_OR_USERNAME)
    } else {
      dao.getAccountByDisplayName(cleanInput)
        ?: return AuthActionResult.Error("Your wrong username", AuthFieldTarget.EMAIL_OR_USERNAME)
    }

    if (password.isBlank() || !PasswordHasher.verifyPassword(password, account.salt, account.passwordHash)) {
      return AuthActionResult.Error("Your wrong password", AuthFieldTarget.PASSWORD)
    }

    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    val preservedPhoto = if (current.userId == account.userId) current.photoUri else null
    val safeGender = if (account.gender == "Male" || account.gender == "Female") account.gender else "Female"
    val updatedProfile = current.copy(
      id = 1,
      displayName = account.displayName,
      campusDepartment = account.department,
      userId = account.userId,
      email = account.email,
      gender = safeGender,
      age = account.age.coerceIn(15, 80),
      authProvider = "local",
      photoUri = preservedPhoto,
    )
    dao.upsertUserProfile(updatedProfile)
    return AuthActionResult.Success(updatedProfile)
  }

  suspend fun signInWithGoogleProfile(
    userId: String,
    email: String,
    displayName: String,
    photoUrl: String?,
  ): UserProfileEntity {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    val safeAge = current.age.takeIf { it in 15..80 } ?: 20
    val safeGender = if (current.gender == "Male" || current.gender == "Female") current.gender else "Female"
    val updated = current.copy(
      id = 1,
      userId = userId,
      email = email,
      displayName = displayName.trim().ifBlank { current.displayName },
      gender = safeGender,
      authProvider = "google",
      photoUri = photoUrl ?: current.photoUri,
      age = safeAge,
    )
    dao.upsertUserProfile(updated)
    return updated
  }

  suspend fun updateProfilePhoto(photoUri: String?) {
    dao.updateUserPhotoUri(photoUri)
  }

  suspend fun updateProfile(
    displayName: String,
    department: String,
    gender: String,
    age: Int,
    defaultPrivate: Boolean,
    defaultAllowReviews: Boolean,
  ) {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    val safeName = displayName.trim().ifBlank { current.displayName.ifBlank { "Student" } }
    val safeDept = department.trim().ifBlank { current.campusDepartment }
    val safeAge = age.coerceIn(15, 80)
    val safeGender = if (gender == "Male" || gender == "Female") gender else "Female"
    dao.upsertUserProfile(
      current.copy(
        displayName = safeName,
        campusDepartment = safeDept,
        gender = safeGender,
        age = safeAge,
        defaultPrivatePosts = defaultPrivate,
        defaultAllowReviews = defaultAllowReviews,
      )
    )
    if (current.authProvider == "local" && current.userId.isNotBlank()) {
      dao.updateAccountProfile(current.userId, safeName, safeDept, safeGender, safeAge)
    }
  }

  // --- Posts & Atomic Likes / Visibility ---
  suspend fun createPost(post: AwaazPostEntity): Long = dao.insertPost(post)

  suspend fun deletePost(postId: Long, currentUserId: String, currentUserName: String): Boolean {
    val post = dao.getPostByIdOnce(postId) ?: return false
    if (!isOwnedBy(post, currentUserId, currentUserName)) return false
    dao.deletePost(postId)
    return true
  }

  suspend fun setPostLiked(postId: Long, targetLiked: Boolean): Boolean {
    val post = dao.getPostByIdOnce(postId) ?: return false
    if (post.isLiked == targetLiked) return targetLiked
    val nextCount = if (targetLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
    dao.updateLikeState(postId, targetLiked, nextCount)
    return targetLiked
  }

  suspend fun toggleLikeAtomic(postId: Long): Boolean {
    val post = dao.getPostByIdOnce(postId) ?: return false
    val targetLiked = !post.isLiked
    val nextCount = if (targetLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
    dao.updateLikeState(postId, targetLiked, nextCount)
    return targetLiked
  }

  suspend fun toggleBookmark(postId: Long) = dao.toggleBookmark(postId)

  suspend fun contributeToFundraiser(postId: Long, amount: Int) =
    dao.contributeToFundraiser(postId, amount)

  suspend fun updatePostSettings(
    postId: Long,
    currentUserId: String,
    currentUserName: String,
    isPrivate: Boolean,
    allowComments: Boolean,
    allowReviews: Boolean,
  ): Boolean {
    val post = dao.getPostByIdOnce(postId) ?: return false
    if (!isOwnedBy(post, currentUserId, currentUserName)) return false
    dao.updatePostSettings(postId, isPrivate, allowComments, allowReviews)
    return true
  }

  suspend fun togglePostResolved(
    postId: Long,
    currentUserId: String,
    currentUserName: String,
  ): Boolean {
    val post = dao.getPostByIdOnce(postId) ?: return false
    if (!isOwnedBy(post, currentUserId, currentUserName)) return false
    dao.updatePostResolved(postId, !post.isResolved)
    return true
  }

  suspend fun updatePostModerationStatus(postId: Long, status: String) {
    dao.updatePostModerationStatus(postId, status)
  }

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

  // --- Polls ---
  suspend fun createPoll(
    question: String,
    topicTag: String,
    options: List<String>,
    authorId: String,
    authorName: String,
  ): Long? {
    val cleanQ = question.trim()
    val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    if (cleanQ.isBlank() || cleanOptions.size < 2) return null
    return dao.createPollWithOptions(
      poll = CampusPollEntity(
        question = cleanQ,
        topicTag = topicTag.ifBlank { "Campus" },
        authorId = authorId,
        authorName = authorName,
      ),
      optionTexts = cleanOptions,
    )
  }

  suspend fun voteOnPoll(pollId: Long, voterId: String, optionIndex: Int) {
    dao.castPollVote(pollId, voterId, optionIndex)
  }

  suspend fun deletePoll(pollId: Long, authorId: String) {
    dao.deletePollCompletely(pollId)
  }

  // --- Challenges & Breathing ---
  suspend fun toggleChallengeCompleted(challengeId: Long) {
    val existing = dao.getChallengeByIdOnce(challengeId) ?: return
    val nextCompleted = !existing.isCompleted
    val nextStreak = if (nextCompleted) existing.streakCount + 1 else (existing.streakCount - 1).coerceAtLeast(0)
    dao.updateChallengeState(challengeId, nextCompleted, nextStreak)
  }

  suspend fun incrementBreathingCount() {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(current.copy(breathingSessionsDone = current.breathingSessionsDone + 1))
  }

  // --- Help Desk Tickets ---
  suspend fun createHelpTicket(ticket: HelpTicketEntity): Long = dao.insertHelpTicket(ticket)

  suspend fun replyToHelpTicket(ticketId: Long, reply: String) {
    val clean = reply.trim()
    if (clean.isEmpty()) return
    dao.updateTicketAssistantReply(ticketId, clean, "ASSISTANT_REPLIED")
  }

  // --- Help Stories ---
  suspend fun createHelpStory(story: HelpStoryEntity): Long = dao.insertHelpStory(story)

  suspend fun toggleHelpStoryLike(storyId: Long): Boolean {
    val existing = dao.getHelpStoryOnce(storyId) ?: return false
    val nextLiked = !existing.isLiked
    val nextLikes = if (nextLiked) existing.likesCount + 1 else (existing.likesCount - 1).coerceAtLeast(0)
    dao.updateHelpStoryLike(storyId, nextLiked, nextLikes)
    return nextLiked
  }

  suspend fun incrementHelpStoryShares(storyId: Long) {
    dao.incrementHelpStoryShares(storyId)
  }

  // --- Blood Donors ---
  suspend fun registerBloodDonor(donor: BloodDonorEntity): Long = dao.insertBloodDonor(donor)

  suspend fun toggleBloodDonorAvailability(donorId: Long, isAvailable: Boolean) {
    dao.updateBloodDonorAvailability(donorId, isAvailable)
  }

  // --- Shop Profiles, Products & Contact Requests ---
  suspend fun createShopWithProduct(
    shop: ShopProfileEntity,
    firstProductName: String,
    firstProductPricePkr: Int,
  ): Long {
    val shopId = dao.insertShopProfile(shop)
    if (firstProductName.isNotBlank() && firstProductPricePkr > 0) {
      dao.insertShopProduct(
        ShopProductEntity(
          shopId = shopId,
          name = firstProductName.trim(),
          pricePkr = firstProductPricePkr,
          photoUri = shop.photoUri,
          badge = "New",
        )
      )
    }
    return shopId
  }

  suspend fun addShopProduct(product: ShopProductEntity): Long = dao.insertShopProduct(product)

  suspend fun updateShopPhonePrivacy(shopId: Long, isPhonePrivate: Boolean) {
    dao.updateShopPhonePrivacy(shopId, isPhonePrivate)
  }

  suspend fun sendShopContactRequest(request: ShopContactRequestEntity): Long =
    dao.insertShopContactRequest(request)

  suspend fun updateShopContactRequestStatus(requestId: Long, status: String) {
    dao.updateShopContactRequestStatus(requestId, status)
  }

  companion object {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val DISPOSABLE_DOMAINS = setOf(
      "test.com",
      "fake.com",
      "example.com",
      "mailinator.com",
      "tempmail.com",
      "yopmail.com",
      "guerrillamail.com",
      "10minutemail.com",
      "trashmail.com",
      "dispostable.com",
    )

    fun isRealEmailAddress(email: String): Boolean {
      if (!EMAIL_REGEX.matches(email)) return false
      val domain = email.substringAfter('@').lowercase()
      return domain !in DISPOSABLE_DOMAINS
    }

    fun isOwnedBy(post: AwaazPostEntity, currentUserId: String, currentUserName: String): Boolean {
      if (post.authorId.isNotBlank() && currentUserId.isNotBlank()) {
        return post.authorId == currentUserId
      }
      return post.authorName.equals(currentUserName, ignoreCase = true)
    }
  }
}
