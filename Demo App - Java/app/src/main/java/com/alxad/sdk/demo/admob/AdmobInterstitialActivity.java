package com.alxad.sdk.demo.admob;

import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.alxad.sdk.demo.AdConfig;
import com.alxad.sdk.demo.BaseActivity;
import com.alxad.sdk.demo.R;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd;
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback;

public class AdmobInterstitialActivity extends BaseActivity implements View.OnClickListener {
    private final String TAG = "AdmobInterstitialActivity";
    private TextView mTvClearLog;
    private TextView mTvShowLog;
    private TextView mTvShow;
    private long startTime;
    private InterstitialAd mAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_load_and_show);
        setActionBar();
        initView();
    }

    private void initView() {
        TextView tv_load = findViewById(R.id.tv_load);
        mTvShow = findViewById(R.id.tv_show);
        mTvClearLog = (TextView) findViewById(R.id.tv_clear_log);
        mTvShowLog = (TextView) findViewById(R.id.tv_show_log);
        mTvShow.setEnabled(false);

        mTvShowLog.setMovementMethod(ScrollingMovementMethod.getInstance());
        mTvClearLog.setOnClickListener(this);
        tv_load.setOnClickListener(this);
        mTvShow.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_load) {
            bnLoad();
        } else if (id == R.id.tv_show) {
            bnShow();
        } else if (v.getId() == R.id.tv_clear_log) {
            clearLog();
        }
    }

    private void bnLoad() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading));
        startTime = System.currentTimeMillis();
        mTvShow.setEnabled(false);

        String adId = getAdId();
        AdRequest adRequest = new AdRequest.Builder(adId)
                .build();
        InterstitialAd.load(adRequest, new AdLoadCallback<InterstitialAd>() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd ad) {
                String msg = "onAdLoaded";
                Log.d(TAG, msg);
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    UIMessageAppend(mTvShowLog, msg);
                    UIMessageAppend(mTvShowLog, getString(R.string.format_load_success, (System.currentTimeMillis() - startTime) / 1000));
                    mTvShow.setEnabled(true);

                    mAd = ad;
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                String msg = "errorCode=" + error.getCode() + ";errorMsg=" + error.getMessage();
                Log.d(TAG, "onAdFailedToLoad:" + msg);
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    UIMessageAppend(mTvShowLog, "onAdFailedToLoad");
                    UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg));

                    mTvShow.setEnabled(false);

                    mAd = null;
                });
            }
        });
    }

    private void bnShow() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show();
            return;
        }

        mAd.setAdEventCallback(mAdEventCallback);

        mAd.show(this);
    }

    private final InterstitialAdEventCallback mAdEventCallback = new InterstitialAdEventCallback() {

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

    private void clearLog() {
        mTvShowLog.setText("");
    }

    private String getAdId() {
        return AdConfig.ADMOB_INTERSTITIAL_ID;
    }

}