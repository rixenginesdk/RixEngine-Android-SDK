package com.alxad.sdk.demo.admob;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alxad.sdk.demo.AdConfig;
import com.alxad.sdk.demo.BaseActivity;
import com.alxad.sdk.demo.R;
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize;
import com.google.android.libraries.ads.mobile.sdk.banner.AdView;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;

public class AdmobBannerActivity extends BaseActivity implements View.OnClickListener {
    private final String TAG = "AdmobBannerActivity";

    private FrameLayout mAdContainerView;
    private View mBnLoad;
    private TextView mTvClearLog;
    private TextView mTvShowLog;

    private AdView mAdView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_load_ads);
        setActionBar();
        initView();
        createAdView();
    }

    private void initView() {
        mAdContainerView = (FrameLayout) findViewById(R.id.ad_container);
        mTvClearLog = (TextView) findViewById(R.id.tv_clear_log);
        mTvShowLog = (TextView) findViewById(R.id.tv_show_log);
        mBnLoad = findViewById(R.id.bn_load);

        mTvShowLog.setMovementMethod(ScrollingMovementMethod.getInstance());
        mTvClearLog.setOnClickListener(this);
        mBnLoad.setOnClickListener(this);
    }

    private void createAdView() {
        mAdView = new AdView(this);
        mAdContainerView.addView(mAdView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.bn_load) {
            loadAd();
        } else if (v.getId() == R.id.tv_clear_log) {
            clearLog();
        }
    }

    private void loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading));
        // Create an ad request.
        String adId = getAdId();
        AdSize adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(this, 320);
        BannerAdRequest adRequest = new BannerAdRequest.Builder(adId, adSize).build();
        // Start loading the ad in the background.
        mAdView.loadAd(adRequest, new AdLoadCallback<BannerAd>() {
            @Override
            public void onAdLoaded(@NonNull BannerAd bannerAd) {
                Log.d(TAG, "onAdLoaded：current thread:" + getCurrentThreadName());
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    UIMessageAppend(mTvShowLog, "onAdLoaded");
                    UIMessageAppend(mTvShowLog, getString(R.string.load_success));

                    bannerAd.setAdEventCallback(mAdEventCallback);
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                String msg = "errorCode=" + adError.getCode() + ";errorMsg=" + adError.getMessage();
                Log.d(TAG, "onAdFailedToLoad:" + msg);
                UIMessageAppend(mTvShowLog, "onAdFailedToLoad");
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg));
            }
        });
    }

    private final BannerAdEventCallback mAdEventCallback = new BannerAdEventCallback() {

        @Override
        public void onAdImpression() {
            Log.d(TAG, "onAdImpression");
            UIMessageAppend(mTvShowLog, "onAdImpression");
        }

        @Override
        public void onAdClicked() {
            Log.d(TAG, "onAdClicked");
            UIMessageAppend(mTvShowLog, "onAdClicked");
        }

        @Override
        public void onAdShowedFullScreenContent() {
            Log.d(TAG, "onAdShowedFullScreenContent");
            UIMessageAppend(mTvShowLog, "onAdShowedFullScreenContent");
        }

        @Override
        public void onAdDismissedFullScreenContent() {
            Log.d(TAG, "onAdDismissedFullScreenContent");
            UIMessageAppend(mTvShowLog, "onAdDismissedFullScreenContent");
        }

        @Override
        public void onAdFailedToShowFullScreenContent(@NonNull FullScreenContentError error) {
            String msg = "onAdFailedToShowFullScreenContent: errorCode=" + error.getCode() + ";errorMsg=" + error.getMessage();
            Log.d(TAG, msg);
            UIMessageAppend(mTvShowLog, msg);
        }
    };

    /**
     * Called before the activity is destroyed
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mAdView != null) {
            if (mAdView.getParent() instanceof ViewGroup) {
                ((ViewGroup) mAdView.getParent()).removeView(mAdView);
            }
            // Destroy the banner ad resources.
            mAdView.destroy();
        }
        // Drop reference to the banner ad.
        mAdView = null;
    }

    private void clearLog() {
        mTvShowLog.setText("");
    }

    private String getAdId() {
        return AdConfig.ADMOB_BANNER_ID;
    }

}
