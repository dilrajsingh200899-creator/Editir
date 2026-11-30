package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EditorSheetState
import com.example.ui.MainTab
import com.example.ui.OverlayScreen
import com.example.ui.ReelEditorTab
import com.example.ui.ReelMetricsViewModel
import com.example.ui.components.InstagramBottomBar
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.ProfessionalDashboardScreen
import com.example.ui.screens.ProfilePostsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelInsightsScreen
import com.example.ui.screens.ReelsPlayerScreen
import com.example.ui.screens.SearchExploreScreen
import com.example.ui.sheets.AccountSwitcherSheet
import com.example.ui.sheets.AddProfileSheet
import com.example.ui.sheets.AddReelSheet
import com.example.ui.sheets.EditDashboardSheet
import com.example.ui.sheets.EditProfileSheet
import com.example.ui.sheets.EditReelInsightsSheet
import com.example.ui.sheets.MenuAndAppearanceSheet
import com.example.ui.theme.LocalIgColors
import com.example.ui.theme.ReelMetricsTheme
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent { ReelMetricsApp() }
  }
}

@Composable
fun ReelMetricsApp(viewModel: ReelMetricsViewModel = viewModel()) {
  val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
  val profile by viewModel.profile.collectAsStateWithLifecycle()
  val reels by viewModel.reels.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val overlayStack by viewModel.overlayStack.collectAsStateWithLifecycle()
  val editorSheet by viewModel.editorSheet.collectAsStateWithLifecycle()
  val timeframe by viewModel.timeframe.collectAsStateWithLifecycle()
  val selectedReelIndex by viewModel.selectedReelIndex.collectAsStateWithLifecycle()
  val aiGraphState by viewModel.aiGraphState.collectAsStateWithLifecycle()

  val isDarkMode = profile?.isDarkMode ?: false

  ReelMetricsTheme(darkTheme = isDarkMode) {
    val igColors = LocalIgColors.current
    val view = LocalView.current
    val forceDarkStatusBar = isDarkMode || (activeTab == MainTab.REELS && overlayStack.isEmpty())

    if (!view.isInEditMode) {
      SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !forceDarkStatusBar
        controller.isAppearanceLightNavigationBars = !forceDarkStatusBar
      }
    }

    val currentProfile = profile
    if (currentProfile == null) {
      Box(
        modifier = Modifier.fillMaxSize().background(igColors.background),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = igColors.blue)
      }
      return@ReelMetricsTheme
    }

    // Back from non-Profile main tabs returns to Profile tab
    if (overlayStack.isEmpty() && activeTab != MainTab.PROFILE) {
      BackHandler { viewModel.selectTab(MainTab.PROFILE) }
    }

    Box(modifier = Modifier.fillMaxSize().background(igColors.background)) {
      Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          when (activeTab) {
            MainTab.HOME ->
              HomeFeedScreen(
                profile = currentProfile,
                reels = reels,
                onOpenInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                onEditReel = { id -> viewModel.openEditor(EditorSheetState.EditReel(id)) },
                onOpenDashboard = { viewModel.pushOverlay(OverlayScreen.ProfessionalDashboard) },
                onAddReel = { viewModel.openEditor(EditorSheetState.AddReel) },
                onOpenReelPlayer = { idx -> viewModel.openReelsAtIndex(idx) },
              )
            MainTab.SEARCH ->
              SearchExploreScreen(
                reels = reels,
                onOpenInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                onEditReel = { id -> viewModel.openEditor(EditorSheetState.EditReel(id)) },
              )
            MainTab.REELS ->
              ReelsPlayerScreen(
                profile = currentProfile,
                reels = reels,
                initialIndex = selectedReelIndex,
                onOpenInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                onEditReel = { id -> viewModel.openEditor(EditorSheetState.EditReel(id)) },
              )
            MainTab.PROFILE ->
              ProfileScreen(
                profile = currentProfile,
                reels = reels,
                onOpenDashboard = { viewModel.pushOverlay(OverlayScreen.ProfessionalDashboard) },
                onEditProfile = { viewModel.openEditor(EditorSheetState.EditProfile) },
                onOpenAccountSwitcher = { viewModel.openEditor(EditorSheetState.AccountSwitcher) },
                onOpenMenu = { viewModel.openEditor(EditorSheetState.MenuSheet) },
                onAddReel = { viewModel.openEditor(EditorSheetState.AddReel) },
                onOpenProfilePosts = { idx -> viewModel.pushOverlay(OverlayScreen.ProfilePosts(idx)) },
                onOpenReelPlayer = { idx -> viewModel.openReelsAtIndex(idx) },
                onOpenReelInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                onQuickEditReel = { id -> viewModel.openEditor(EditorSheetState.EditReel(id)) },
              )
          }
        }

        InstagramBottomBar(
          activeTab = activeTab,
          avatarPath = currentProfile.avatarPath,
          forceDark = activeTab == MainTab.REELS,
          onSelectTab = { tab -> viewModel.selectTab(tab) },
          onMessagesOrInsightsClick = { viewModel.pushOverlay(OverlayScreen.ProfessionalDashboard) },
        )
      }

      // Overlay Detail Screens (Professional Dashboard & Reel Insights)
      val topOverlay = overlayStack.lastOrNull()
      AnimatedVisibility(
        visible = topOverlay != null,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
      ) {
        if (topOverlay != null) {
          AnimatedContent(
            targetState = topOverlay,
            transitionSpec = {
              (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                (slideOutHorizontally { -it / 3 } + fadeOut())
            },
            label = "overlay_content",
          ) { screen ->
            when (screen) {
              is OverlayScreen.ProfessionalDashboard ->
                ProfessionalDashboardScreen(
                  profile = currentProfile,
                  reels = reels,
                  timeframe = timeframe,
                  onSelectTimeframe = viewModel::selectTimeframe,
                  onOpenReelInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                  onEditDashboard = { viewModel.openEditor(EditorSheetState.EditDashboard) },
                  onBack = viewModel::popOverlay,
                )
              is OverlayScreen.ProfilePosts ->
                ProfilePostsScreen(
                  profile = currentProfile,
                  reels = reels,
                  initialIndex = screen.initialIndex,
                  onOpenReelPlayer = { idx -> viewModel.openReelsAtIndex(idx) },
                  onOpenInsights = { id -> viewModel.pushOverlay(OverlayScreen.ReelInsights(id)) },
                  onEditReel = { id -> viewModel.openEditor(EditorSheetState.EditReel(id)) },
                  onBack = viewModel::popOverlay,
                )
              is OverlayScreen.ReelInsights -> {
                val targetReel = reels.firstOrNull { it.id == screen.reelId }
                if (targetReel != null) {
                  ReelInsightsScreen(
                    reel = targetReel,
                    onEditReel = { initialTab ->
                      viewModel.openEditor(EditorSheetState.EditReel(targetReel.id, initialTab))
                    },
                    onBack = viewModel::popOverlay,
                  )
                }
              }
            }
          }
        }
      }

      // Editor & Settings Bottom Sheets
      when (val sheet = editorSheet) {
        is EditorSheetState.AccountSwitcher ->
          AccountSwitcherSheet(
            profiles = allProfiles,
            onSwitchProfile = viewModel::switchProfile,
            onDeleteProfile = viewModel::deleteProfile,
            onAddAccount = { viewModel.openEditor(EditorSheetState.AddProfile) },
            onEditActiveProfile = { viewModel.openEditor(EditorSheetState.EditProfile) },
            onDismiss = viewModel::closeEditor,
          )
        is EditorSheetState.AddProfile ->
          AddProfileSheet(
            onPickAvatar = viewModel::importMediaForProfile,
            onCreateProfile = viewModel::addProfile,
            onDismiss = viewModel::closeEditor,
          )
        is EditorSheetState.EditProfile ->
          EditProfileSheet(
            profile = currentProfile,
            onPickAvatar = viewModel::importMediaForProfile,
            onSave = viewModel::saveProfile,
            onDismiss = viewModel::closeEditor,
          )
        is EditorSheetState.EditDashboard ->
          EditDashboardSheet(
            profile = currentProfile,
            onSave = viewModel::saveProfile,
            onDismiss = viewModel::closeEditor,
          )
        is EditorSheetState.EditReel -> {
          val reel = reels.firstOrNull { it.id == sheet.reelId }
          if (reel != null) {
            EditReelInsightsSheet(
              reel = reel,
              initialTab = sheet.initialTab,
              aiGraphState = aiGraphState,
              onGenerateAiGraphs = viewModel::generateAiGraphs,
              onResetAiGraphState = viewModel::resetAiGraphState,
              onAutoBalance = viewModel::autoBalanceReelFromViews,
              onPickMedia = viewModel::importMediaForReel,
              onSave = viewModel::updateReel,
              onDelete = viewModel::deleteReel,
              onDismiss = viewModel::closeEditor,
            )
          } else {
            LaunchedEffect(sheet) { viewModel.closeEditor() }
          }
        }
        is EditorSheetState.AddReel ->
          AddReelSheet(
            onPickMedia = viewModel::importMediaForReel,
            onCreateReel = { title, thumb, videoPath, dur, views, preset ->
              val created = viewModel.createNewReelTemplate(title, thumb, videoPath, dur, views, preset)
              viewModel.addReel(created, openInsightsImmediately = true)
            },
            onDismiss = viewModel::closeEditor,
          )
        is EditorSheetState.MenuSheet ->
          MenuAndAppearanceSheet(
            isDarkMode = currentProfile.isDarkMode,
            onToggleTheme = viewModel::toggleDarkMode,
            onOpenDashboard = { viewModel.pushOverlay(OverlayScreen.ProfessionalDashboard) },
            onOpenAccountSwitcher = { viewModel.openEditor(EditorSheetState.AccountSwitcher) },
            onEditProfile = { viewModel.openEditor(EditorSheetState.EditProfile) },
            onAddReel = { viewModel.openEditor(EditorSheetState.AddReel) },
            onResetDefaults = viewModel::resetSampleData,
            onDismiss = viewModel::closeEditor,
          )
        null -> Unit
      }
    }
  }
}
