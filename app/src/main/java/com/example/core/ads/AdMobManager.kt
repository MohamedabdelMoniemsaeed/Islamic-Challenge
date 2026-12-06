package com.example.core.ads

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object AdMobManager {

  private const val TAG = "AdMobManager"

  const val APP_ID = "ca-app-pub-5106987776038143~9402104617"
  const val PROD_BANNER_AD_UNIT_ID = "ca-app-pub-5106987776038143/1391154977"
  const val PROD_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-5106987776038143/1803650344"

  // Official Google Mobile Ads Test Ad Unit IDs (safe for debug/emulator previews)
  const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
  const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

  fun resolveBannerAdUnitId(isDebug: Boolean = BuildConfig.DEBUG): String {
    return if (isDebug) TEST_BANNER_AD_UNIT_ID else PROD_BANNER_AD_UNIT_ID
  }

  fun resolveInterstitialAdUnitId(isDebug: Boolean = BuildConfig.DEBUG): String {
    return if (isDebug) TEST_INTERSTITIAL_AD_UNIT_ID else PROD_INTERSTITIAL_AD_UNIT_ID
  }

  private val initStarted = AtomicBoolean(false)
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _isInitialized = MutableStateFlow(false)
  val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

  fun initialize(context: Context) {
    if (_isInitialized.value) return
    if (!initStarted.compareAndSet(false, true)) return

    val appContext = context.applicationContext
    scope.launch {
      try {
        val requestConfig = RequestConfiguration.Builder()
          .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
          .build()
        MobileAds.setRequestConfiguration(requestConfig)
        MobileAds.initialize(appContext) {
          _isInitialized.value = true
          Log.d(TAG, "Google Mobile Ads SDK initialized (debug=${BuildConfig.DEBUG})")
        }
      } catch (t: Throwable) {
        initStarted.set(false)
        Log.w(TAG, "MobileAds initialization deferred/failed: ${t.message}")
      }
    }
  }

  fun buildAdRequest(): AdRequest {
    return AdRequest.Builder().build()
  }
}
