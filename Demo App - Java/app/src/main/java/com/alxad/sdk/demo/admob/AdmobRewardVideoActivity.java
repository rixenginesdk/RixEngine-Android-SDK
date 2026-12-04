package com.alxad.sdk.demo.admob;

import android.annotation.SuppressLint;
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
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback;

public class AdmobRewardVideoActivity extends BaseActivity implements View.OnClickListener {
    private static final String TAG = "AdmobRewardVideoActivity";
    private TextView mTvClearLog;
    private TextView mTvShowLog;
    private TextView mTvShow;
    private long startTime;
    private RewardedAd mAd;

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

    @SuppressLint("NonConstantResourceId")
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

    private void bnShow() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show();
            return;
        }

        mAd.setAdEventCallback(mAdEventCallback);

        mAd.show(this, new OnUserEarnedRewardListener() {

            @Override
            public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                String msg = "onUserEarnedReward:  amount=" + rewardItem.getAmount() + "; type=" + rewardItem.getType();
                Log.d(TAG, msg);
                UIMessageAppend(mTvShowLog, msg);
            }

        });
    }

    public void bnLoad() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading));
        startTime = System.currentTimeMillis();

        String adId = getAdId();
        AdRequest adRequest = new AdRequest.Builder(adId).build();
        RewardedAd.load(adRequest, new AdLoadCallback<RewardedAd>() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd ad) {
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

    private final RewardedAdEventCallback mAdEventCallback = new RewardedAdEventCallback() {

        @Override
        public void onAdImpression() {
            Log.d(TAG, "onAdImpression: current thread = " + Thread.currentThread().getName());
            UIMessageAppend(mTvShowLog, "onAdImpression");
        }

        @Override
        public void onAdClicked() {
            Log.d(TAG, "onAdClicked: current thread =" + Thread.currentThread().getName());
            UIMessageAppend(mTvShowLog, "onAdClicked");
        }

        @Override
        public void onAdShowedFullScreenContent() {
            Log.d(TAG, "onAdShowedFullScreenContent: current thread =" + Thread.currentThread().getName());
            UIMessageAppend(mTvShowLog, "onAdShowedFullScreenContent");
        }

        @Override
        public void onAdDismissedFullScreenContent() {
            Log.d(TAG, "onAdDismissedFullScreenContent: current thread =" + Thread.currentThread().getName());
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
        return AdConfig.ADMOB_REWARD_ID;
    }

}