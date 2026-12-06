package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.core.learning.LearningTopic
import com.example.core.learning.WuduPrayerRepository
import com.example.core.localization.AppLanguage
import com.example.ui.screens.WuduPrayerLearnScreen
import com.example.ui.theme.IslamicChallengeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WuduPrayerLearnTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Application

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("wudu_prayer_learning_prefs", Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()
  }

  @Test
  fun `curriculum contains complete Wudu steps Prayer steps and Rakaa guide`() {
    assertEquals(11, WuduPrayerRepository.WUDU_STEPS.size)
    assertEquals(10, WuduPrayerRepository.PRAYER_STEPS.size)
    assertEquals(5, WuduPrayerRepository.PRAYER_RAKAA_TABLE.size)
    assertTrue(WuduPrayerRepository.getVideoLessons(LearningTopic.WUDU).isNotEmpty())
    assertTrue(WuduPrayerRepository.getVideoLessons(LearningTopic.PRAYER).isNotEmpty())

    WuduPrayerRepository.WUDU_STEPS.forEachIndexed { index, step ->
      assertEquals(index + 1, step.stepNumber)
      assertTrue(step.titleAr.isNotBlank())
      assertTrue(step.instructionAr.isNotBlank())
      assertTrue(step.dhikrAr.isNotBlank())
    }
    WuduPrayerRepository.PRAYER_STEPS.forEachIndexed { index, step ->
      assertEquals(index + 1, step.stepNumber)
      assertTrue(step.titleAr.isNotBlank())
      assertTrue(step.instructionAr.isNotBlank())
      assertTrue(step.dhikrAr.isNotBlank())
    }
  }

  @Test
  fun `step completion persists cleanly in SharedPreferences`() {
    assertTrue(WuduPrayerRepository.getLearnedStepIds(context).isEmpty())

    val afterToggle = WuduPrayerRepository.toggleStepLearned(context, "wudu_1")
    assertTrue("wudu_1" in afterToggle)
    assertEquals(1, WuduPrayerRepository.getTopicCompletionCount(afterToggle, LearningTopic.WUDU))
    assertEquals(0, WuduPrayerRepository.getTopicCompletionCount(afterToggle, LearningTopic.PRAYER))

    val afterMark = WuduPrayerRepository.markStepLearned(context, "prayer_1")
    assertTrue("prayer_1" in afterMark)
    assertEquals(1, WuduPrayerRepository.getTopicCompletionCount(afterMark, LearningTopic.PRAYER))

    val afterUntoggle = WuduPrayerRepository.toggleStepLearned(context, "wudu_1")
    assertTrue("wudu_1" !in afterUntoggle)
  }

  @Test
  fun `WuduPrayerLearnScreen renders video player switches tabs and marks steps`() {
    composeTestRule.setContent {
      IslamicChallengeTheme {
        WuduPrayerLearnScreen(
          language = AppLanguage.ARABIC,
          initialTopic = LearningTopic.WUDU,
          onBack = {}
        )
      }
    }

    composeTestRule.onNodeWithTag("wudu_prayer_video_player").assertIsDisplayed()
    composeTestRule.onNodeWithTag("video_player_play_pause_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_tab_prayer").performClick()
    composeTestRule.onNodeWithTag("video_player_next_btn").performClick()
    composeTestRule.onNodeWithTag("wudu_prayer_learn_content")
      .performScrollToNode(hasTestTag("learn_mark_step_btn"))
    composeTestRule.onNodeWithTag("learn_mark_step_btn").performClick()

    val saved = WuduPrayerRepository.getLearnedStepIds(context)
    assertTrue("prayer_2" in saved)
  }
}
