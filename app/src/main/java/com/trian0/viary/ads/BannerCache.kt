package com.trian0.viary.ads

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.trian0.viary.BuildConfig

class BannerCache {

    class Banner(context: Context) {
        var loaded by mutableStateOf(false)
            private set

        val view = AdView(context).apply {
            adUnitId = BuildConfig.BANNER_AD_UNIT_ID
            setAdSize(AdSize.BANNER)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    loaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loaded = false
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    private val banners = mutableMapOf<String, Banner>()

    fun banner(context: Context, placement: String) = banners.getOrPut(placement) { Banner(context) }

    fun destroy() {
        banners.values.forEach { it.view.destroy() }
        banners.clear()
    }
}

val LocalBannerCache = staticCompositionLocalOf<BannerCache?> { null }

@Composable
fun ProvideBannerCache(content: @Composable () -> Unit) {
    val cache = remember { BannerCache() }
    DisposableEffect(cache) { onDispose { cache.destroy() } }
    CompositionLocalProvider(LocalBannerCache provides cache, content = content)
}
