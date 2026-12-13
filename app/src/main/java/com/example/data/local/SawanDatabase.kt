package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        ReleaseEntity::class,
        TrackEntity::class,
        EarningRecordEntity::class,
        PaymentTransactionEntity::class,
        GeoStatEntity::class,
        NotificationEntity::class,
        SupportTicketEntity::class,
        SocialConnectionEntity::class,
        AchievementEntity::class,
        PayoutSettingsEntity::class,
        PlatformConfigEntity::class,
        AnnouncementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SawanDatabase : RoomDatabase() {
    abstract fun sawanDao(): SawanDao

    companion object {
        @Volatile
        private var INSTANCE: SawanDatabase? = null

        fun getInstance(context: Context): SawanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SawanDatabase::class.java,
                    "sawan_music_distribution.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
