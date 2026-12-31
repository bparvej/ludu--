package com.ludubhai.game.ads;

import android.app.Activity;
import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class AdManager {
    private static final String TAG = "AdManager";

    // Centralized Ad Unit Configuration (Active: Production Ad Unit IDs)
    @SuppressWarnings("unused")
    public static final String ADMOB_APP_ID = "ca-app-pub-3748900654716015~3885810930";
    public static final String BANNER_AD_UNIT_ID = "ca-app-pub-3748900654716015/9225767528";
    public static final String INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3748900654716015/2228105173";
    public static final String REWARDED_AD_UNIT_ID = "ca-app-pub-3748900654716015/7222420713";

    public enum AdEvent {
        AD_LOADED,
        AD_FAILED_TO_LOAD,
        AD_DISPLAYED,
        REWARD_EARNED,
        AD_DISMISSED,
        AD_FAILED_TO_SHOW
    }

    public interface AdListener {
        void onAdEvent(AdEvent event, String message);
    }

    private static AdManager instance;
    private RewardedAd mRewardedAd;
    private InterstitialAd mInterstitialAd;

    private boolean isLoadingRewardedAd = false;
    private boolean isLoadingInterstitialAd = false;

    private AdManager() {}

    public static synchronized AdManager getInstance() {
        if (instance == null) {
            instance = new AdManager();
        }
        return instance;
    }

    public void initialize(Context context) {
        try {
            MobileAds.initialize(context, initializationStatus -> {
                Log.d(TAG, "Google Mobile Ads SDK Initialized successfully.");
            });
            preloadRewardedAd(context, null);
            preloadInterstitialAd(context, null);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing MobileAds SDK", e);
        }
    }

    private AdSize getAdSize(Context context, ViewGroup container) {
        try {
            int padding = 0;
            if (container != null) {
                padding = container.getPaddingLeft() + container.getPaddingRight();
            }
            DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
            int widthPixels = (container != null && container.getWidth() > 0) ? container.getWidth() : displayMetrics.widthPixels;
            int adWidth = (int) ((widthPixels - padding) / displayMetrics.density);
            return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, Math.max(320, adWidth));
        } catch (Exception e) {
            return AdSize.BANNER;
        }
    }

    public void loadBannerAd(Context context, ViewGroup container) {
        if (container == null) return;
        try {
            AdView adView = new AdView(context);
            adView.setAdUnitId(BANNER_AD_UNIT_ID);
            adView.setAdSize(getAdSize(context, container));

            container.removeAllViews();
            container.addView(adView);

            adView.setAdListener(new com.google.android.gms.ads.AdListener() {
                @Override
                public void onAdLoaded() {
                    Log.d(TAG, "Banner Ad loaded successfully.");
                    container.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    Log.e(TAG, "Banner Ad failed to load. Code: " + loadAdError.getCode() + " - " + loadAdError.getMessage());
                }
            });

            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
        } catch (Exception e) {
            Log.e(TAG, "Error loading banner ad", e);
            container.setVisibility(View.GONE);
        }
    }

    // --- REWARDED ADS ---
    public void preloadRewardedAd(Context context, AdListener listener) {
        if (mRewardedAd != null || isLoadingRewardedAd) return;

        isLoadingRewardedAd = true;
        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(context, REWARDED_AD_UNIT_ID, adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                mRewardedAd = rewardedAd;
                isLoadingRewardedAd = false;
                Log.d(TAG, "Rewarded Ad loaded successfully.");
                if (listener != null) {
                    listener.onAdEvent(AdEvent.AD_LOADED, "Rewarded ad loaded.");
                }
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mRewardedAd = null;
                isLoadingRewardedAd = false;
                Log.e(TAG, "Rewarded Ad failed to load: " + loadAdError.getMessage());
                if (listener != null) {
                    listener.onAdEvent(AdEvent.AD_FAILED_TO_LOAD, loadAdError.getMessage());
                }
            }
        });
    }

    public void showRewardedAd(Activity activity, AdListener listener) {
        if (activity == null) {
            if (listener != null) listener.onAdEvent(AdEvent.AD_FAILED_TO_SHOW, "Activity is null");
            return;
        }

        if (mRewardedAd == null) {
            Log.d(TAG, "Rewarded ad not loaded yet. Preloading...");
            if (listener != null) listener.onAdEvent(AdEvent.AD_FAILED_TO_SHOW, "Ad not ready");
            preloadRewardedAd(activity.getApplicationContext(), null);
            return;
        }

        final boolean[] rewardEarned = {false};

        mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded Ad showed full screen content.");
                if (listener != null) listener.onAdEvent(AdEvent.AD_DISPLAYED, "Ad displayed");
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                Log.e(TAG, "Rewarded Ad failed to show: " + adError.getMessage());
                mRewardedAd = null;
                if (listener != null) listener.onAdEvent(AdEvent.AD_FAILED_TO_SHOW, adError.getMessage());
                preloadRewardedAd(activity.getApplicationContext(), null);
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded Ad dismissed.");
                mRewardedAd = null;
                if (listener != null) {
                    if (rewardEarned[0]) {
                        listener.onAdEvent(AdEvent.REWARD_EARNED, "Reward earned");
                    }
                    listener.onAdEvent(AdEvent.AD_DISMISSED, "Ad dismissed");
                }
                preloadRewardedAd(activity.getApplicationContext(), null);
            }
        });

        mRewardedAd.show(activity, rewardItem -> {
            Log.d(TAG, "Official SDK reward callback received!");
            rewardEarned[0] = true;
        });
    }

    // --- INTERSTITIAL ADS (On Quit Match / Game Over) ---
    public void preloadInterstitialAd(Context context, AdListener listener) {
        if (mInterstitialAd != null || isLoadingInterstitialAd) return;

        isLoadingInterstitialAd = true;
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(context, INTERSTITIAL_AD_UNIT_ID, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;
                isLoadingInterstitialAd = false;
                Log.d(TAG, "Interstitial Ad loaded successfully.");
                if (listener != null) listener.onAdEvent(AdEvent.AD_LOADED, "Interstitial loaded");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitialAd = null;
                isLoadingInterstitialAd = false;
                Log.e(TAG, "Interstitial Ad failed to load: " + loadAdError.getMessage());
                if (listener != null) listener.onAdEvent(AdEvent.AD_FAILED_TO_LOAD, loadAdError.getMessage());
            }
        });
    }

    public void showInterstitialAd(Activity activity, Runnable onAdClosed) {
        if (activity == null) {
            if (onAdClosed != null) onAdClosed.run();
            return;
        }

        if (mInterstitialAd == null) {
            Log.d(TAG, "Interstitial ad not ready. Preloading and running callback directly.");
            preloadInterstitialAd(activity.getApplicationContext(), null);
            if (onAdClosed != null) onAdClosed.run();
            return;
        }

        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                mInterstitialAd = null;
                preloadInterstitialAd(activity.getApplicationContext(), null);
                if (onAdClosed != null) activity.runOnUiThread(onAdClosed);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                mInterstitialAd = null;
                preloadInterstitialAd(activity.getApplicationContext(), null);
                if (onAdClosed != null) activity.runOnUiThread(onAdClosed);
            }
        });

        mInterstitialAd.show(activity);
    }

    public boolean isRewardedAdLoaded() {
        return mRewardedAd != null;
    }

    public boolean isInterstitialAdLoaded() {
        return mInterstitialAd != null;
    }
}
