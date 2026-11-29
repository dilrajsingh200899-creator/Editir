package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelMetricsDao {
  @Query("SELECT * FROM creator_profile ORDER BY id ASC")
  fun observeAllProfiles(): Flow<List<CreatorProfileEntity>>

  @Query("SELECT * FROM creator_profile WHERE isActive = 1 LIMIT 1")
  fun observeActiveProfile(): Flow<CreatorProfileEntity?>

  @Query("SELECT * FROM creator_profile WHERE isActive = 1 LIMIT 1")
  suspend fun getActiveProfileOnce(): CreatorProfileEntity?

  @Query("SELECT * FROM creator_profile ORDER BY id ASC LIMIT 1")
  suspend fun getAnyProfileOnce(): CreatorProfileEntity?

  @Query("SELECT COUNT(*) FROM creator_profile")
  suspend fun getProfileCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: CreatorProfileEntity): Long

  @Update
  suspend fun updateProfile(profile: CreatorProfileEntity)

  @Query("UPDATE creator_profile SET isActive = 0")
  suspend fun deactivateAllProfiles()

  @Query("UPDATE creator_profile SET isActive = 1 WHERE id = :profileId")
  suspend fun activateProfileById(profileId: Long)

  @Transaction
  suspend fun switchActiveProfile(profileId: Long) {
    deactivateAllProfiles()
    activateProfileById(profileId)
  }

  @Query("DELETE FROM creator_profile WHERE id = :profileId")
  suspend fun deleteProfileById(profileId: Long)

  @Query("SELECT * FROM reel_insights WHERE profileId = :profileId ORDER BY isPinned DESC, sortOrder ASC, id DESC")
  fun observeReelsForProfile(profileId: Long): Flow<List<ReelInsightEntity>>

  @Query("SELECT COUNT(*) FROM reel_insights")
  suspend fun getReelsCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReel(reel: ReelInsightEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReels(reels: List<ReelInsightEntity>)

  @Update
  suspend fun updateReel(reel: ReelInsightEntity)

  @Query("DELETE FROM reel_insights WHERE id = :id")
  suspend fun deleteReelById(id: Long)

  @Query("DELETE FROM reel_insights WHERE profileId = :profileId")
  suspend fun deleteReelsForProfile(profileId: Long)

  @Query("DELETE FROM reel_insights")
  suspend fun deleteAllReels()

  @Query("DELETE FROM creator_profile")
  suspend fun deleteAllProfiles()
}
