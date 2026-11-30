package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.example.data.AiGeneratedGraphData
import com.example.data.AiGraphGenerator
import com.example.data.AiGraphRequest
import com.example.data.AppDatabase
import com.example.data.CreatorProfileEntity
import com.example.data.ReelInsightEntity
import com.example.data.ReelMetricsRepository
import com.example.data.SampleDataFactory
import com.example.util.Formatters
import com.example.util.MediaHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab {
  HOME,
  SEARCH,
  REELS,
  PROFILE,
}

sealed class OverlayScreen {
  data object ProfessionalDashboard : OverlayScreen()

  data class ProfilePosts(val initialIndex: Int) : OverlayScreen()

  data class ReelInsights(val reelId: Long) : OverlayScreen()
}

enum class ReelEditorTab {
  AI,
  METRICS,
  GRAPHS,
  AUDIENCE,
  MEDIA,
}

sealed interface AiGraphUiState {
  data object Idle : AiGraphUiState

  data object Loading : AiGraphUiState

  data class Success(val data: AiGeneratedGraphData) : AiGraphUiState

  data class Error(val message: String) : AiGraphUiState
}

sealed class EditorSheetState {
  data object AccountSwitcher : EditorSheetState()

  data object AddProfile : EditorSheetState()

  data object EditProfile : EditorSheetState()

  data class EditReel(val reelId: Long, val initialTab: ReelEditorTab = ReelEditorTab.METRICS) :
    EditorSheetState()

  data object EditDashboard : EditorSheetState()

  data object AddReel : EditorSheetState()

  data object MenuSheet : EditorSheetState()
}

enum class DashboardTimeframe(val label: String, val multiplier: Float) {
  DAYS_7("Last 7 days", 0.32f),
  DAYS_14("Last 14 days", 0.58f),
  DAYS_30("Last 30 days", 1.0f),
  DAYS_90("Last 90 days", 2.45f),
}

enum class CurvePreset(val label: String, val points: List<Float>) {
  VIRAL_SPIKE("Viral Spike", listOf(0.08f, 0.14f, 0.32f, 0.68f, 0.89f, 0.95f, 0.98f, 1.0f, 1.0f, 1.0f)),
  STEADY_CLIMB("Steady Climb", listOf(0.12f, 0.22f, 0.33f, 0.44f, 0.55f, 0.65f, 0.76f, 0.86f, 0.94f, 1.0f)),
  EARLY_PEAK("Early Peak", listOf(0.28f, 0.58f, 0.78f, 0.86f, 0.90f, 0.93f, 0.95f, 0.97f, 0.99f, 1.0f)),
  ALGORITHM_WAVE("Wave Surge", listOf(0.10f, 0.26f, 0.30f, 0.48f, 0.52f, 0.76f, 0.80f, 0.92f, 0.95f, 1.0f)),
  SLOW_BURN("Slow Burn", listOf(0.05f, 0.08f, 0.12f, 0.17f, 0.24f, 0.35f, 0.52f, 0.72f, 0.89f, 1.0f)),
}

enum class RetentionPreset(val label: String, val points: List<Float>) {
  HIGH_HOOK("Strong Hook", listOf(1.0f, 0.91f, 0.84f, 0.79f, 0.75f, 0.71f, 0.68f, 0.65f, 0.61f, 0.56f)),
  STEADY_HOLD("Steady Hold", listOf(1.0f, 0.86f, 0.76f, 0.68f, 0.62f, 0.57f, 0.52f, 0.48f, 0.44f, 0.39f)),
  SHARP_DROP("Early Drop", listOf(1.0f, 0.72f, 0.54f, 0.43f, 0.36f, 0.31f, 0.27f, 0.24f, 0.21f, 0.18f)),
  REWATCH_LOOP("Loop Boost", listOf(1.0f, 0.90f, 0.83f, 0.78f, 0.75f, 0.73f, 0.72f, 0.74f, 0.76f, 0.79f)),
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReelMetricsViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: ReelMetricsRepository

  val allProfiles: StateFlow<List<CreatorProfileEntity>>
  val profile: StateFlow<CreatorProfileEntity?>
  val reels: StateFlow<List<ReelInsightEntity>>

  private val _activeTab = MutableStateFlow(MainTab.PROFILE)
  val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

  private val _overlayStack = MutableStateFlow<List<OverlayScreen>>(emptyList())
  val overlayStack: StateFlow<List<OverlayScreen>> = _overlayStack.asStateFlow()

  private val _editorSheet = MutableStateFlow<EditorSheetState?>(null)
  val editorSheet: StateFlow<EditorSheetState?> = _editorSheet.asStateFlow()

  private val _timeframe = MutableStateFlow(DashboardTimeframe.DAYS_30)
  val timeframe: StateFlow<DashboardTimeframe> = _timeframe.asStateFlow()

  private val _selectedReelIndex = MutableStateFlow(0)
  val selectedReelIndex: StateFlow<Int> = _selectedReelIndex.asStateFlow()

  private val _seedFallbackActive = MutableStateFlow(false)

  private val aiGraphGenerator = AiGraphGenerator()
  private val _aiGraphState = MutableStateFlow<AiGraphUiState>(AiGraphUiState.Idle)
  val aiGraphState: StateFlow<AiGraphUiState> = _aiGraphState.asStateFlow()

  init {
    val dao = AppDatabase.getInstance(application).reelMetricsDao()
    repository = ReelMetricsRepository(dao)

    allProfiles =
      repository.allProfiles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

    profile =
      combine(repository.activeProfile, _seedFallbackActive) { dbProfile, fallback ->
          dbProfile ?: if (fallback) SampleDataFactory.defaultProfile(isActive = true).copy(id = 1L) else null
        }
        .stateIn(
          scope = viewModelScope,
          started = SharingStarted.WhileSubscribed(5000),
          initialValue = null,
        )

    reels =
      combine(profile, _seedFallbackActive) { active, fallback -> active to fallback }
        .flatMapLatest { (active, fallback) ->
          when {
            active == null -> flowOf(emptyList())
            fallback -> flowOf(SampleDataFactory.defaultReels(profileId = active.id, username = active.username))
            else -> repository.observeReelsForProfile(active.id)
          }
        }
        .stateIn(
          scope = viewModelScope,
          started = SharingStarted.WhileSubscribed(5000),
          initialValue = emptyList(),
        )

    viewModelScope.launch {
      try {
        withContext(Dispatchers.IO) { repository.ensureSeeded() }
      } catch (_: Throwable) {
        _seedFallbackActive.value = true
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _activeTab.value = tab
    _overlayStack.value = emptyList()
  }

  fun openReelsAtIndex(index: Int) {
    _selectedReelIndex.value = index.coerceAtLeast(0)
    _activeTab.value = MainTab.REELS
    _overlayStack.value = emptyList()
  }

  fun pushOverlay(screen: OverlayScreen) {
    _overlayStack.value = _overlayStack.value + screen
  }

  fun popOverlay() {
    val current = _overlayStack.value
    if (current.isNotEmpty()) {
      _overlayStack.value = current.dropLast(1)
    }
  }

  fun openEditor(sheet: EditorSheetState) {
    _aiGraphState.value = AiGraphUiState.Idle
    _editorSheet.value = sheet
  }

  fun closeEditor() {
    _aiGraphState.value = AiGraphUiState.Idle
    _editorSheet.value = null
  }

  fun resetAiGraphState() {
    _aiGraphState.value = AiGraphUiState.Idle
  }

  fun generateAiGraphs(request: AiGraphRequest) {
    viewModelScope.launch {
      _aiGraphState.value = AiGraphUiState.Loading
      try {
        val result = aiGraphGenerator.generateGraphs(request)
        _aiGraphState.value = AiGraphUiState.Success(result)
      } catch (e: TimeoutCancellationException) {
        Log.e("AiGraphVM", "AI graph generation timed out", e)
        _aiGraphState.value =
          AiGraphUiState.Error("AI graph generation timed out after 60s. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("AiGraphVM", "AI graph generation failed", e)
        _aiGraphState.value =
          AiGraphUiState.Error(e.localizedMessage ?: "Failed to generate AI graphs.")
      }
    }
  }

  fun selectTimeframe(timeframe: DashboardTimeframe) {
    _timeframe.value = timeframe
  }

  fun toggleDarkMode() {
    val current = profile.value ?: return
    viewModelScope.launch { repository.saveProfile(current.copy(isDarkMode = !current.isDarkMode)) }
  }

  fun saveProfile(updated: CreatorProfileEntity) {
    viewModelScope.launch { repository.saveProfile(updated) }
  }

  fun addProfile(
    username: String,
    fullName: String,
    category: String,
    bio: String,
    websiteLink: String,
    avatarPath: String,
    postsCount: Long,
    followersCount: Long,
    followingCount: Long,
    isVerified: Boolean,
    includeStarterReels: Boolean,
  ) {
    viewModelScope.launch {
      val template = SampleDataFactory.defaultProfile(isActive = true)
      val reachEstimate = (followersCount * 3.4).toLong().coerceAtLeast(12_500L)
      val newEntity =
        template.copy(
          id = 0,
          isActive = true,
          username = username.trim().removePrefix("@").ifBlank { "my.creator" },
          fullName = fullName.trim().ifBlank { "Creator" },
          categoryLabel = category.trim(),
          bio = bio.trim(),
          websiteLink = websiteLink.trim(),
          avatarPath = avatarPath,
          isVerified = isVerified,
          postsCount = postsCount,
          followersCount = followersCount,
          followingCount = followingCount,
          isDarkMode = profile.value?.isDarkMode ?: true,
          reach30d = reachEstimate,
          engaged30d = (reachEstimate * 0.14).toLong(),
          profileVisits30d = (reachEstimate * 0.035).toLong(),
          externalLinkTaps30d = (reachEstimate * 0.005).toLong(),
        )
      repository.addAndActivateProfile(newEntity, includeStarterReels)
      _overlayStack.value = emptyList()
      _activeTab.value = MainTab.PROFILE
    }
  }

  fun switchProfile(profileId: Long) {
    viewModelScope.launch {
      repository.switchProfile(profileId)
      _overlayStack.value = emptyList()
    }
  }

  fun deleteProfile(profileId: Long) {
    viewModelScope.launch {
      repository.deleteProfile(profileId)
      _overlayStack.value = emptyList()
    }
  }

  fun updateReel(updated: ReelInsightEntity) {
    viewModelScope.launch { repository.updateReel(updated) }
  }

  fun addReel(newReel: ReelInsightEntity, openInsightsImmediately: Boolean = false) {
    viewModelScope.launch {
      val id = repository.addReel(newReel)
      val currentProfile = profile.value
      if (currentProfile != null) {
        repository.saveProfile(currentProfile.copy(postsCount = currentProfile.postsCount + 1))
      }
      if (openInsightsImmediately) {
        _overlayStack.value = _overlayStack.value + OverlayScreen.ReelInsights(id)
      }
    }
  }

  fun deleteReel(id: Long) {
    viewModelScope.launch {
      repository.deleteReel(id)
      val current = _overlayStack.value
      if (current.lastOrNull() is OverlayScreen.ReelInsights) {
        _overlayStack.value = current.dropLast(1)
      }
    }
  }

  fun resetSampleData() {
    viewModelScope.launch { repository.resetToDefaults() }
  }

  fun importMediaForProfile(uri: Uri, onResult: (String) -> Unit) {
    viewModelScope.launch {
      val imported = MediaHelper.importPickedMedia(getApplication(), uri)
      if (imported != null) {
        onResult(imported.thumbnailPath)
      }
    }
  }

  fun importMediaForReel(uri: Uri, onResult: (String, String, Int?) -> Unit) {
    viewModelScope.launch {
      val imported = MediaHelper.importPickedMedia(getApplication(), uri)
      if (imported != null) {
        onResult(imported.thumbnailPath, imported.videoPath, imported.durationSeconds)
      }
    }
  }

  fun autoBalanceReelFromViews(reel: ReelInsightEntity, targetViews: Long): ReelInsightEntity {
    val views = targetViews.coerceAtLeast(100L)
    val initial = (views * 0.76).toLong()
    val replays = (views - initial).coerceAtLeast(0L)
    val reached = (views * 0.71).toLong()
    val likes = (views * 0.088).toLong()
    val comments = (views * 0.0014).toLong().coerceAtLeast(4L)
    val shares = (views * 0.012).toLong().coerceAtLeast(2L)
    val saves = (views * 0.018).toLong().coerceAtLeast(3L)
    val engaged = likes + comments + shares + saves
    val avgWatch = (reel.durationSeconds * 0.72f).coerceIn(4f, reel.durationSeconds * 1.15f)
    val totalWatchSec = (views * avgWatch * 0.65f).toLong()
    val visits = (views * 0.014).toLong().coerceAtLeast(5L)
    val follows = (views * 0.0032).toLong().coerceAtLeast(1L)

    return reel.copy(
      viewsCount = views,
      initialPlaysCount = initial,
      replaysCount = replays,
      accountsReached = reached,
      accountsEngaged = engaged,
      likesCount = likes,
      commentsCount = comments,
      sharesCount = shares,
      savesCount = saves,
      profileVisits = visits,
      followsFromReel = follows,
      avgWatchTimeSeconds = avgWatch,
      watchTimeSeconds = totalWatchSec,
    )
  }

  fun createNewReelTemplate(
    title: String,
    thumbnailPath: String,
    videoPath: String,
    durationSeconds: Int,
    targetViews: Long,
    curvePreset: CurvePreset,
  ): ReelInsightEntity {
    val activeProfile = profile.value
    val base =
      ReelInsightEntity(
        profileId = activeProfile?.id ?: 1L,
        title = title.ifBlank { "New creator reel ✨" },
        audioLabel = "Original audio • ${activeProfile?.username ?: "creator"}",
        durationSeconds = durationSeconds.coerceIn(5, 180),
        postedDateLabel = "Today",
        thumbnailPath = thumbnailPath,
        videoPath = videoPath,
        isPinned = false,
        viewsCount = targetViews,
        initialPlaysCount = 0,
        replaysCount = 0,
        accountsReached = 0,
        accountsEngaged = 0,
        likesCount = 0,
        commentsCount = 0,
        sharesCount = 0,
        savesCount = 0,
        profileVisits = 0,
        followsFromReel = 0,
        watchTimeSeconds = 0,
        avgWatchTimeSeconds = durationSeconds * 0.72f,
        nonFollowersPct = 79.5f,
        viewsTrendCsv = Formatters.encodeFloatList(curvePreset.points),
        typicalTrendCsv = "0.10,0.16,0.22,0.27,0.31,0.34,0.36,0.38,0.39,0.40",
        retentionCurveCsv = Formatters.encodeFloatList(RetentionPreset.STEADY_HOLD.points),
        trafficSourcesCsv = "Reels tab:61,Explore:19,Profile:9,Feed:7,Stories:4",
        topCountriesCsv = "India:56,United States:17,United Kingdom:10,UAE:9,Canada:8",
        genderMalePct = 54.0f,
        ageGroupsCsv = "13-17:7.3,18-24:25.7,25-34:49.7,35-44:10.0,45-54:5.1,55-64:1.9,65+:0.4",
        sortOrder = -1,
      )
    return autoBalanceReelFromViews(base, targetViews)
  }
}
