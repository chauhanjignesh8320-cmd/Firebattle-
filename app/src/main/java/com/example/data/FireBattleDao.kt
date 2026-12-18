package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FireBattleDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfile?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfile)

    @Update
    suspend fun updateProfile(profile: PlayerProfile)

    @Query("SELECT * FROM armory_items ORDER BY sortOrder ASC")
    fun observeArmoryItems(): Flow<List<ArmoryItemEntity>>

    @Query("SELECT * FROM armory_items WHERE id = :id")
    suspend fun getArmoryItem(id: String): ArmoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArmoryItems(items: List<ArmoryItemEntity>)

    @Update
    suspend fun updateArmoryItem(item: ArmoryItemEntity)

    @Query("SELECT * FROM coin_transactions ORDER BY timestamp DESC LIMIT 50")
    fun observeTransactions(): Flow<List<CoinTransactionEntity>>

    @Insert
    suspend fun insertTransaction(tx: CoinTransactionEntity)

    @Query("SELECT * FROM battle_missions")
    fun observeMissions(): Flow<List<BattleMissionEntity>>

    @Query("SELECT * FROM battle_missions")
    suspend fun getMissionsOnce(): List<BattleMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<BattleMissionEntity>)

    @Update
    suspend fun updateMission(mission: BattleMissionEntity)

    @Query("SELECT * FROM match_records ORDER BY timestamp DESC LIMIT 30")
    fun observeMatchRecords(): Flow<List<MatchRecordEntity>>

    @Insert
    suspend fun insertMatchRecord(record: MatchRecordEntity)

    @Transaction
    suspend fun seedInitialData(
        profile: PlayerProfile,
        skins: List<ArmoryItemEntity>,
        missions: List<BattleMissionEntity>,
        welcomeTx: CoinTransactionEntity
    ) {
        if (getProfileOnce() == null) {
            upsertProfile(profile)
            insertArmoryItems(skins)
            insertMissions(missions)
            insertTransaction(welcomeTx)
        }
    }
}
