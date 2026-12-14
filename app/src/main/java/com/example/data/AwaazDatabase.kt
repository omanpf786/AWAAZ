package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    AwaazPostEntity::class,
    PostCommentEntity::class,
    MoodCheckInEntity::class,
    VoiceRoomMessageEntity::class,
    UserProfileEntity::class,
    LocalAccountEntity::class,
    CampusPollEntity::class,
    PollOptionEntity::class,
    PollVoteEntity::class,
    StudentChallengeEntity::class,
    HelpTicketEntity::class,
    HelpStoryEntity::class,
    BloodDonorEntity::class,
    ShopProfileEntity::class,
    ShopProductEntity::class,
    ShopContactRequestEntity::class,
  ],
  version = 4,
  exportSchema = false,
)
abstract class AwaazDatabase : RoomDatabase() {
  abstract fun awaazDao(): AwaazDao

  companion object {
    @Volatile
    private var INSTANCE: AwaazDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE awaaz_posts ADD COLUMN authorId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE awaaz_posts ADD COLUMN isResolved INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE awaaz_posts ADD COLUMN issueCategory TEXT NOT NULL DEFAULT ''")

        db.execSQL("ALTER TABLE user_profile ADD COLUMN userId TEXT NOT NULL DEFAULT 'local_ayesha'")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN email TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN gender TEXT NOT NULL DEFAULT 'Female'")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN age INTEGER NOT NULL DEFAULT 20")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN authProvider TEXT NOT NULL DEFAULT 'local'")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN photoUri TEXT")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS local_accounts (
            email TEXT NOT NULL PRIMARY KEY,
            userId TEXT NOT NULL,
            displayName TEXT NOT NULL,
            passwordHash TEXT NOT NULL,
            salt TEXT NOT NULL,
            department TEXT NOT NULL,
            gender TEXT NOT NULL,
            age INTEGER NOT NULL,
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS campus_polls (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            question TEXT NOT NULL,
            topicTag TEXT NOT NULL,
            authorId TEXT NOT NULL,
            authorName TEXT NOT NULL,
            isClosed INTEGER NOT NULL DEFAULT 0,
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS poll_options (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            pollId INTEGER NOT NULL,
            optionIndex INTEGER NOT NULL,
            optionText TEXT NOT NULL,
            votesCount INTEGER NOT NULL DEFAULT 0
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS poll_votes (
            pollId INTEGER NOT NULL,
            voterId TEXT NOT NULL,
            selectedOptionIndex INTEGER NOT NULL,
            PRIMARY KEY(pollId, voterId)
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS student_challenges (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            title TEXT NOT NULL,
            description TEXT NOT NULL,
            benefitLabel TEXT NOT NULL,
            isCompleted INTEGER NOT NULL DEFAULT 0,
            streakCount INTEGER NOT NULL DEFAULT 0
          )
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE awaaz_posts ADD COLUMN moderationStatus TEXT NOT NULL DEFAULT 'APPROVED'")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS help_tickets (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            userId TEXT NOT NULL,
            userName TEXT NOT NULL,
            issueType TEXT NOT NULL,
            subject TEXT NOT NULL,
            userMessage TEXT NOT NULL,
            aiReply TEXT NOT NULL,
            humanAssistantReply TEXT NOT NULL DEFAULT '',
            status TEXT NOT NULL DEFAULT 'AUTO_RESOLVED',
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE awaaz_posts ADD COLUMN videoUri TEXT")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS help_stories (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            authorId TEXT NOT NULL,
            authorName TEXT NOT NULL,
            authorAvatarKey TEXT NOT NULL,
            title TEXT NOT NULL,
            storyCaption TEXT NOT NULL,
            category TEXT NOT NULL,
            videoUri TEXT,
            thumbnailUri TEXT,
            durationLabel TEXT NOT NULL DEFAULT '0:28',
            likesCount INTEGER NOT NULL DEFAULT 0,
            isLiked INTEGER NOT NULL DEFAULT 0,
            sharesCount INTEGER NOT NULL DEFAULT 0,
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS blood_donors (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            userId TEXT NOT NULL,
            donorName TEXT NOT NULL,
            bloodGroup TEXT NOT NULL,
            department TEXT NOT NULL,
            campusZone TEXT NOT NULL,
            contactPhone TEXT NOT NULL,
            isAvailable INTEGER NOT NULL DEFAULT 1,
            lastDonationLabel TEXT NOT NULL DEFAULT 'Eligible Now',
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS shop_profiles (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            ownerId TEXT NOT NULL,
            shopName TEXT NOT NULL,
            shopkeeperName TEXT NOT NULL,
            category TEXT NOT NULL,
            description TEXT NOT NULL,
            locationLabel TEXT NOT NULL,
            photoUri TEXT,
            contactPhone TEXT NOT NULL,
            isPhonePrivate INTEGER NOT NULL DEFAULT 1,
            rating REAL NOT NULL DEFAULT 4.8,
            isOpen INTEGER NOT NULL DEFAULT 1,
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS shop_products (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            shopId INTEGER NOT NULL,
            name TEXT NOT NULL,
            pricePkr INTEGER NOT NULL,
            photoUri TEXT,
            badge TEXT NOT NULL DEFAULT 'Fresh',
            isAvailable INTEGER NOT NULL DEFAULT 1
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS shop_contact_requests (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            shopId INTEGER NOT NULL,
            requesterId TEXT NOT NULL,
            requesterName TEXT NOT NULL,
            message TEXT NOT NULL,
            status TEXT NOT NULL DEFAULT 'PENDING',
            createdAtMillis INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    fun getInstance(context: Context): AwaazDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AwaazDatabase::class.java,
          "awaaz_database.db",
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
