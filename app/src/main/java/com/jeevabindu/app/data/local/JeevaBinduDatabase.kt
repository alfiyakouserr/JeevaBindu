package com.jeevabindu.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jeevabindu.app.model.ChatMessage

@Database(
    entities = [
        UserEntity::class,
        EmergencyRequestEntity::class,
        EligibilityHistoryEntity::class,
        DonationHistoryEntity::class,
        ChatMessage::class
    ],
    version = 3,
    exportSchema = false
)
abstract class JeevaBinduDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun emergencyRequestDao(): EmergencyRequestDao
    abstract fun eligibilityHistoryDao(): EligibilityHistoryDao
    abstract fun donationHistoryDao(): DonationHistoryDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile private var INSTANCE: JeevaBinduDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `chat_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `text` TEXT NOT NULL, `isUser` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL)")
            }
        }

        fun getInstance(context: Context): JeevaBinduDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JeevaBinduDatabase::class.java,
                    "jeevabindu.db"
                )
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
    }
}
