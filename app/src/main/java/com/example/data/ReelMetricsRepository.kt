package com.example.data

import kotlinx.coroutines.flow.Flow

class ReelMetricsRepository(private val dao: ReelMetricsDao) {
  val allProfiles: Flow<List<CreatorProfileEntity>> = dao.observeAllProfiles()
  val activeProfile: Flow<CreatorProfileEntity?> = dao.observeActiveProfile()

  fun observeReelsForProfile(profileId: Long): Flow<List<ReelInsightEntity>> =
    dao.observeReelsForProfile(profileId)

  suspend fun ensureSeeded() {
    if (dao.getProfileCount() == 0) {
      val profileId = dao.insertProfile(SampleDataFactory.defaultProfile(isActive = true))
      dao.insertReels(SampleDataFactory.defaultReels(profileId = profileId))
    } else {
      val active = dao.getActiveProfileOnce()
      val resolvedProfile =
        if (active != null) {
          active
        } else {
          val first = dao.getAnyProfileOnce() ?: return
          dao.activateProfileById(first.id)
          first.copy(isActive = true)
        }
      if (dao.getReelsCount() == 0) {
        dao.insertReels(
          SampleDataFactory.defaultReels(
            profileId = resolvedProfile.id,
            username = resolvedProfile.username,
          )
        )
      }
    }
  }

  suspend fun saveProfile(profile: CreatorProfileEntity) {
    dao.updateProfile(profile)
  }

  suspend fun addAndActivateProfile(
    newProfile: CreatorProfileEntity,
    includeStarterReels: Boolean,
  ): Long {
    dao.deactivateAllProfiles()
    val newId = dao.insertProfile(newProfile.copy(id = 0, isActive = true))
    if (includeStarterReels) {
      dao.insertReels(
        SampleDataFactory.defaultReels(profileId = newId, username = newProfile.username)
      )
    }
    return newId
  }

  suspend fun switchProfile(profileId: Long) {
    dao.switchActiveProfile(profileId)
  }

  suspend fun deleteProfile(profileId: Long) {
    val count = dao.getProfileCount()
    if (count <= 1) return
    dao.deleteReelsForProfile(profileId)
    dao.deleteProfileById(profileId)
    val fallback = dao.getAnyProfileOnce()
    if (fallback != null) {
      dao.switchActiveProfile(fallback.id)
    }
  }

  suspend fun addReel(reel: ReelInsightEntity): Long {
    return dao.insertReel(reel)
  }

  suspend fun updateReel(reel: ReelInsightEntity) {
    dao.updateReel(reel)
  }

  suspend fun deleteReel(id: Long) {
    dao.deleteReelById(id)
  }

  suspend fun resetToDefaults() {
    dao.deleteAllReels()
    dao.deleteAllProfiles()
    val id = dao.insertProfile(SampleDataFactory.defaultProfile(isActive = true))
    dao.insertReels(SampleDataFactory.defaultReels(profileId = id))
  }
}
