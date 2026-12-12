package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserProfileEntity::class,
        TournamentEntity::class,
        ParticipantEntity::class,
        PvpChallengeEntity::class,
        ClanEntity::class,
        ClanMemberEntity::class,
        ClanMessageEntity::class,
        SquadEntity::class,
        TransactionEntity::class,
        DepositRequestEntity::class,
        WithdrawalRequestEntity::class,
        FfIdListingEntity::class,
        FfIdOrderEntity::class,
        NotificationEntity::class,
        KycSubmissionEntity::class,
        PromoCodeEntity::class,
        PromoRedemptionEntity::class,
        SupportMessageEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FireEdgeXDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fireedgex_arena.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
