package com.example

import com.example.data.SampleDataFactory
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun formattersOutputAuthenticInstagramCounts() {
    assertEquals("1.4M", Formatters.formatCompact(1_428_390))
    assertEquals("128K", Formatters.formatCompact(128_400))
    assertEquals("18.4K", Formatters.formatCompact(18_420))
    assertEquals("8,420", Formatters.formatCompact(8_420))
    assertEquals("0:24", Formatters.formatDuration(24))
  }

  @Test
  fun sampleDataHasValidCurvesAndReels() {
    val profile = SampleDataFactory.defaultProfile()
    assertTrue(profile.username.isNotBlank())
    val reels = SampleDataFactory.defaultReels()
    assertTrue(reels.size >= 3)
    reels.forEach { reel ->
      assertTrue(Formatters.parseFloatList(reel.viewsTrendCsv).size >= 4)
      assertTrue(Formatters.parseFloatList(reel.retentionCurveCsv).size >= 4)
      assertTrue(Formatters.parseLabelValues(reel.trafficSourcesCsv).isNotEmpty())
    }
  }
}
