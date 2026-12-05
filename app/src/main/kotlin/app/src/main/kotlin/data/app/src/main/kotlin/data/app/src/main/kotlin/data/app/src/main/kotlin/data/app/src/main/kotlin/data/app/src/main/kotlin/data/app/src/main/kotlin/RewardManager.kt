package com.example.arisanku

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardItem

object RewardManager {
    private const val AD_UNIT_ID = "ca-app-pub-7323040896053175/6009115273"
    private var rewardedAd: RewardedAd? = null
    private var onRewardEarned: (() -> Unit)? = null
    private var onAdDismissed: (() -> Unit)? = null

    fun loadAd(activity: Activity) {
        RewardedAd.load(
            activity,
            AD_UNIT_ID,
            com.google.android.gms.ads.AdRequest.Builder().build()
        ) { ad, loadError ->
            if (loadError != null) {
                Log.e("RewardManager", "Ad failed to load: $loadError")
                return@load
            }
            rewardedAd = ad
            Log.d("RewardManager", "Ad loaded successfully")
        }
    }

    fun show(activity: Activity, onReward: () -> Unit, onDismiss: () -> Unit = {}) {
        onRewardEarned = onReward
        onAdDismissed = onDismissed

        if (rewarded
            
