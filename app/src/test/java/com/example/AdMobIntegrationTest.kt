package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.core.ads.AdMobInterstitialManager
import com.example.core.ads.AdMobManager
import com.example.ui.components.AdMobBannerBar
import com.example.ui.components.AdMobConfig
import com.example.ui.theme.IslamicChallengeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdMobIntegrationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `AdMobManager resolves test unit IDs in debug and production unit IDs in release`() {
    assertEquals(AdMobManager.TEST_BANNER_AD_UNIT_ID, AdMobManager.resolveBannerAdUnitId(isDebug = true))
    assertEquals(AdMobManager.PROD_BANNER_AD_UNIT_ID, AdMobManager.resolveBannerAdUnitId(isDebug = false))

    assertEquals(AdMobManager.TEST_INTERSTITIAL_AD_UNIT_ID, AdMobManager.resolveInterstitialAdUnitId(isDebug = true))
    assertEquals(AdMobManager.PROD_INTERSTITIAL_AD_UNIT_ID, AdMobManager.resolveInterstitialAdUnitId(isDebug = false))

    assertEquals("ca-app-pub-5106987776038143~9402104617", AdMobConfig.APP_ID)
    assertEquals("ca-app-pub-5106987776038143/1391154977", AdMobConfig.BANNER_AD_UNIT_ID)
    assertEquals("ca-app-pub-5106987776038143/1803650344", AdMobInterstitialManager.AD_UNIT_ID)
  }

  @Test
  fun `AdMobBannerBar renders cleanly with adaptive container and testTag`() {
    composeTestRule.setContent {
      IslamicChallengeTheme {
        AdMobBannerBar(includeNavigationBarsPadding = false)
      }
    }

    composeTestRule.onNodeWithTag("admob_banner_bar").assertIsDisplayed()
  }
}
