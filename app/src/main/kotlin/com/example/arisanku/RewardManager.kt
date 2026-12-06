package com.example.arisanku

import android.app.Activity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object RewardManager {
    private const val ID = "ca-app-pub-7323040896053175/6009115273"
    private var ad: RewardedAd? = null
    private var onReward: (() -> Unit)? = null
    private var onDismiss: (() -> Unit)? = null

    fun load(activity: Activity) {
        RewardedAd.load(activity, ID, com.google.android.gms.ads.AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(a: RewardedAd) { ad = a }
                override fun onAdFailedToLoad(e: LoadAdError) { ad = null }
            })
    }

    fun show(activity: Activity, reward: () -> Unit, dismiss: () -> Unit = {}) {
        onReward = reward; onDismiss = dismiss
        if (ad == null) { load(activity); dismiss(); return }
        ad?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() { ad = null }
            override fun onAdDismissedFullScreenContent() { dismiss(); load(activity) }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { dismiss(); load(activity) }
        }
        ad?.show(activity) { onReward?.invoke() }
    }
}

