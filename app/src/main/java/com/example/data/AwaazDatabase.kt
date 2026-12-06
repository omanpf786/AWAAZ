package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    AwaazPostEntity::class,
    PostCommentEntity::class,
    MoodCheckInEntity::class,
    VoiceRoomMessageEntity::class,
    UserProfileEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AwaazDatabase : RoomDatabase() {
  abstract fun awaazDao(): AwaazDao

  companion object {
    @Volatile
    private var INSTANCE: AwaazDatabase? = null

    fun getInstance(context: Context): AwaazDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AwaazDatabase::class.java,
          "awaaz_database.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
