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

    @Query("SELECT * FROM arena_mode_configs")
    fun observeModeConfigs(): Flow<List<ArenaModeConfigEntity>>

    @Query("SELECT * FROM arena_mode_configs WHERE modeId = :modeId")
    suspend fun getModeConfig(modeId: String): ArenaModeConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModeConfigs(configs: List<ArenaModeConfigEntity>)

    @Update
    suspend fun updateModeConfig(config: ArenaModeConfigEntity)

    @Query("SELECT * FROM esport_matches ORDER BY createdAt DESC")
    fun observeEsportMatches(): Flow<List<EsportMatchEntity>>

    @Query("SELECT * FROM esport_matches WHERE id = :id")
    suspend fun getEsportMatch(id: Long): EsportMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEsportMatches(matches: List<EsportMatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEsportMatch(match: EsportMatchEntity)

    @Query("DELETE FROM esport_matches WHERE id = :id")
    suspend fun deleteEsportMatch(id: Long)

    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert
    suspend fun insertNotifications(items: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: BattleMissionEntity)

    @Update
    suspend fun updateMission(mission: BattleMissionEntity)

    @Query("DELETE FROM battle_missions WHERE id = :id")
    suspend fun deleteMissionById(id: String)

    @Query("SELECT * FROM match_records ORDER BY timestamp DESC LIMIT 30")
    fun observeMatchRecords(): Flow<List<MatchRecordEntity>>

    @Insert
    suspend fun insertMatchRecord(record: MatchRecordEntity)

    @Query("DELETE FROM coin_transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM match_records")
    suspend fun clearMatchRecords()

    @Query("DELETE FROM battle_missions")
    suspend fun clearMissions()

    @Query("DELETE FROM armory_items")
    suspend fun clearArmory()

    @Query("DELETE FROM esport_matches")
    suspend fun clearEsportMatches()

    @Query("DELETE FROM app_notifications")
    suspend fun clearNotifications()

    @Transaction
    suspend fun seedInitialData(
        profile: PlayerProfile,
        modeConfigs: List<ArenaModeConfigEntity>,
        matches: List<EsportMatchEntity>,
        notifications: List<AppNotificationEntity>,
        skins: List<ArmoryItemEntity>,
        missions: List<BattleMissionEntity>,
        welcomeTx: CoinTransactionEntity?
    ) {
        if (getProfileOnce() == null) {
            upsertProfile(profile)
            if (modeConfigs.isNotEmpty()) upsertModeConfigs(modeConfigs)
            if (matches.isNotEmpty()) insertEsportMatches(matches)
            if (notifications.isNotEmpty()) insertNotifications(notifications)
            if (skins.isNotEmpty()) insertArmoryItems(skins)
            if (missions.isNotEmpty()) insertMissions(missions)
            if (welcomeTx != null) insertTransaction(welcomeTx)
        }
    }
}
