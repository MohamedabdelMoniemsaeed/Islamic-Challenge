package com.example.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.ads.AdMobManager
import com.example.core.permissions.DeviceAccessManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.delay

object AdMobConfig {
  const val APP_ID = AdMobManager.APP_ID
  const val BANNER_AD_UNIT_ID = AdMobManager.PROD_BANNER_AD_UNIT_ID
  const val INTERSTITIAL_AD_UNIT_ID = AdMobManager.PROD_INTERSTITIAL_AD_UNIT_ID
}

@Composable
fun AdMobBannerBar(
  modifier: Modifier = Modifier,
  adUnitId: String = AdMobManager.resolveBannerAdUnitId(),
  includeNavigationBarsPadding: Boolean = true
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val isSdkInitialized by AdMobManager.isInitialized.collectAsState()

  LaunchedEffect(Unit) {
    AdMobManager.initialize(context)
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .then(if (includeNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
      .testTag("admob_banner_bar")
  ) {
    val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
    val adaptiveSize = remember(context, adWidthDp) {
      try {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
      } catch (_: Throwable) {
        AdSize.BANNER
      }
    }
    val minBannerHeightDp = remember(adaptiveSize) {
      adaptiveSize.height.takeIf { it > 0 }?.dp ?: 50.dp
    }

    var currentAdView by remember(adUnitId, adWidthDp) { mutableStateOf<AdView?>(null) }
    var hasRequestedInitialLoad by remember(adUnitId, adWidthDp) { mutableStateOf(false) }
    var isAdLoaded by remember(adUnitId, adWidthDp) { mutableStateOf(false) }
    var hasLoadFailed by remember(adUnitId, adWidthDp) { mutableStateOf(false) }
    var retryCount by remember(adUnitId, adWidthDp) { mutableIntStateOf(0) }

    // Trigger initial load once MobileAds finishes initialization
    LaunchedEffect(isSdkInitialized, currentAdView) {
      val adView = currentAdView
      if (isSdkInitialized && adView != null && !hasRequestedInitialLoad) {
        hasRequestedInitialLoad = true
        try {
          adView.loadAd(AdMobManager.buildAdRequest())
        } catch (_: Throwable) {}
      }
    }

    // Automatic retry with bounded backoff when ad fails to fill while online
    LaunchedEffect(hasLoadFailed, retryCount, isSdkInitialized, currentAdView) {
      if (hasLoadFailed && !isAdLoaded && isSdkInitialized && retryCount < 3) {
        val delayMs = (retryCount + 1) * 12_000L
        delay(delayMs)
        val isOnline = try {
          DeviceAccessManager.getStatus(context).isInternetConnected
        } catch (_: Throwable) {
          true
        }
        if (isOnline) {
          currentAdView?.let { adView ->
            hasLoadFailed = false
            try {
              adView.loadAd(AdMobManager.buildAdRequest())
            } catch (_: Throwable) {}
          }
        }
      }
    }

    DisposableEffect(lifecycleOwner, currentAdView) {
      val ad = currentAdView
      if (ad == null) {
        onDispose {}
      } else {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_PAUSE -> ad.pause()
            Lifecycle.Event.ON_RESUME -> {
              ad.resume()
              if (!isAdLoaded && isSdkInitialized) {
                hasLoadFailed = false
                try {
                  ad.loadAd(AdMobManager.buildAdRequest())
                } catch (_: Throwable) {}
              }
            }
            Lifecycle.Event.ON_DESTROY -> ad.destroy()
            else -> Unit
          }
        }
        val lifecycle = lifecycleOwner.lifecycle
        lifecycle.addObserver(observer)
        onDispose {
          lifecycle.removeObserver(observer)
          ad.destroy()
        }
      }
    }

    val isOfflineAndFailed = hasLoadFailed && !isAdLoaded && try {
      !DeviceAccessManager.getStatus(context).isInternetConnected
    } catch (_: Throwable) {
      false
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = if (isAdLoaded) 2.dp else 0.dp
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (isAdLoaded || !isOfflineAndFailed) {
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
          )
        }
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (isOfflineAndFailed) 0.dp else minBannerHeightDp),
          contentAlignment = Alignment.Center
        ) {
          androidx.compose.runtime.key(adUnitId, adWidthDp) {
            AndroidView(
              factory = { ctx ->
                AdView(ctx).apply {
                  layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                  )
                  setAdSize(adaptiveSize)
                  this.adUnitId = adUnitId
                  adListener = object : AdListener() {
                    override fun onAdLoaded() {
                      super.onAdLoaded()
                      isAdLoaded = true
                      hasLoadFailed = false
                      retryCount = 0
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                      super.onAdFailedToLoad(error)
                      isAdLoaded = false
                      hasLoadFailed = true
                      retryCount += 1
                    }
                  }
                  if (isSdkInitialized) {
                    hasRequestedInitialLoad = true
                    try {
                      loadAd(AdMobManager.buildAdRequest())
                    } catch (_: Throwable) {}
                  }
                  currentAdView = this
                }
              },
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }
    }
  }
}
