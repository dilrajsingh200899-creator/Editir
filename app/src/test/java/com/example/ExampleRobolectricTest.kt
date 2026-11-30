package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.SampleDataFactory
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `app name matches ReelMetrics`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ReelMetrics", appName)
  }

  @Test
  fun `formatters output authentic instagram counts`() {
    assertEquals("1.4M", Formatters.formatCompact(1_428_390))
    assertEquals("128K", Formatters.formatCompact(128_400))
    assertEquals("18.4K", Formatters.formatCompact(18_420))
    assertEquals("8,420", Formatters.formatCompact(8_420))
    assertEquals("0:24", Formatters.formatDuration(24))
  }

  @Test
  fun `sample data has valid curves and non-empty reels`() {
    val reels = SampleDataFactory.defaultReels()
    assertTrue(reels.size >= 3)
    reels.forEach { reel ->
      assertTrue(Formatters.parseFloatList(reel.viewsTrendCsv).size >= 4)
      assertTrue(Formatters.parseFloatList(reel.retentionCurveCsv).size >= 4)
    }
  }

  @Test
  fun `main activity launches and navigates across profile, home, reels, and dashboard`() {
    composeTestRule.waitUntil(timeoutMillis = 10_000L) {
      composeTestRule.onAllNodesWithText("podvaultshow").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("podvaultshow").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_home").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_reels").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("professional_dashboard_card").performClick()
    composeTestRule.waitForIdle()
  }
}
