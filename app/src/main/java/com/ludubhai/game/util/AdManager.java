package com.ludubhai.game.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class AdManager {
    private static final String TAG = "AdManager";
    private static final String SAMPLE_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111";
    private static final String SAMPLE_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917";

    public static void initialize(Context context) {
        try {
            MobileAds.initialize(context, initializationStatus -> {
                Log.d(TAG, "Google Mobile Ads SDK initialized successfully");
            });
        } catch (Exception e) {
            Log.e(TAG, "Error initializing MobileAds SDK", e);
        }
    }

    public static void loadBannerAd(Context context, ViewGroup container) {
        if (container == null) return;
        try {
            AdView adView = new AdView(context);
            adView.setAdUnitId(SAMPLE_BANNER_AD_UNIT_ID);
            adView.setAdSize(AdSize.BANNER);

            container.removeAllViews();
            container.addView(adView);

            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
        } catch (Exception e) {
            Log.e(TAG, "Error loading banner ad placeholder", e);
            container.setVisibility(View.GONE);
        }
    }

    public static void showUndoRewardedAd(Activity activity, Runnable onAdCompleted) {
        if (activity == null) return;

        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(activity, SAMPLE_REWARDED_AD_UNIT_ID, adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                rewardedAd.show(activity, rewardItem -> {
                    Log.d(TAG, "User earned reward for Undo!");
                    if (onAdCompleted != null) {
                        activity.runOnUiThread(onAdCompleted);
                    }
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                Log.e(TAG, "Failed to load Rewarded Ad: " + loadAdError.getMessage());
                // Fallback: grant undo even if test ad server fails
                if (onAdCompleted != null) {
                    activity.runOnUiThread(onAdCompleted);
                }
            }
        });
    }
}
