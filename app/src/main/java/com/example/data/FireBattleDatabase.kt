package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfile::class,
        ArenaModeConfigEntity::class,
        EsportMatchEntity::class,
        AppNotificationEntity::class,
        ArmoryItemEntity::class,
        CoinTransactionEntity::class,
        BattleMissionEntity::class,
        MatchRecordEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class FireBattleDatabase : RoomDatabase() {
    abstract fun fireBattleDao(): FireBattleDao

    companion object {
        @Volatile
        private var INSTANCE: FireBattleDatabase? = null

        fun getInstance(context: Context): FireBattleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FireBattleDatabase::class.java,
                    "firebattle_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
