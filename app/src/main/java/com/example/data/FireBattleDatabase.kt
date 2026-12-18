package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfile::class,
        ArmoryItemEntity::class,
        CoinTransactionEntity::class,
        BattleMissionEntity::class,
        MatchRecordEntity::class
    ],
    version = 1,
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
                ).build().also { INSTANCE = it }
            }
        }
    }
}
