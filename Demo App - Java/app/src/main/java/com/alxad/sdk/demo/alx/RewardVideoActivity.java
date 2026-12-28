package com.alxad.sdk.demo.alx;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.alxad.sdk.demo.AdConfig;
import com.alxad.sdk.demo.BaseActivity;
import com.alxad.sdk.demo.R;
import com.rixengine.api.AlxAdConstant;
import com.rixengine.api.AlxAdParam;
import com.rixengine.api.AlxRewardVideoAD;
import com.rixengine.api.AlxRewardVideoADListener;

import java.util.HashMap;
import java.util.Map;

public class RewardVideoActivity extends BaseActivity implements View.OnClickListener {
    private static final String TAG = "AlxRewardVideoActivity";

    private TextView mAdInfo;
    private TextView mTvClearLog;
    private TextView mTvShowLog;
    private TextView mTvShow;
    private AlxRewardVideoAD mVideoAD;
    private long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_load_and_show);
        setActionBar();
        initView();
    }

    private void initView() {
        TextView tv_video_load = findViewById(R.id.tv_load);
        mTvShow = findViewById(R.id.tv_show);
        mAdInfo = (TextView) findViewById(R.id.ad_info);
        mTvClearLog = (TextView) findViewById(R.id.tv_clear_log);
        mTvShowLog = (TextView) findViewById(R.id.tv_show_log);
        mTvShow.setEnabled(false);

        mTvShowLog.setMovementMethod(ScrollingMovementMethod.getInstance());
        mTvClearLog.setOnClickListener(this);
        tv_video_load.setOnClickListener(this);
        mTvShow.setOnClickListener(this);

        mAdInfo.setVisibility(View.VISIBLE);
        setAdInfo(AdConfig.ALX_REWARD_VIDEO_AD_ID);
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.tv_load) {
            loadAd();
        } else if (v.getId() == R.id.tv_show) {
            showAd();
        } else if (v.getId() == R.id.tv_clear_log) {
            clearLog();
        }
    }

    /**
     * load Ad
     */
    public void loadAd() {
        showLogMessage(getString(R.string.loading));
        startTime = System.currentTimeMillis();

        Map<String, String> userExtras = new HashMap<>();
        userExtras.put(AlxAdConstant.KEY.BIDDING_FLOOR, "1.5");
        AlxAdParam.Builder builder = new AlxAdParam.Builder().setUserExtras(userExtras);
        mVideoAD = new AlxRewardVideoAD();
        mVideoAD.load(this, AdConfig.ALX_REWARD_VIDEO_AD_ID, builder.build(), new AlxRewardVideoADListener() {

            @Override
            public void onRewardedVideoAdLoaded(AlxRewardVideoAD var1) {
                Log.i(TAG, "onRewardedVideoAdLoaded");
                mTvShow.setEnabled(true);
                showLogMessage("onRewardedVideoAdLoaded");
                showLogMessage(getString(R.string.format_load_success, (System.currentTimeMillis() - startTime) / 1000) + "｜ ecpm:" + mVideoAD.getPrice());

                biddingWin(mVideoAD);
            }

            @Override
            public void onRewardedVideoAdFailed(AlxRewardVideoAD var1, int errCode, String errMsg) {
                Log.i(TAG, "onRewardedVideoAdFailed：" + errCode + "; " + errMsg);
                mTvShow.setEnabled(false);
                String msg = "errorCode=" + errCode + ";errorMsg=" + errMsg;
                showLogMessage("onRewardedVideoAdFailed");
                showLogMessage(getString(R.string.format_load_failed, msg));
            }

            @Override
            public void onRewardedVideoAdPlayStart(AlxRewardVideoAD var1) {
                Log.i(TAG, "onRewardedVideoAdPlayStart");
                showLogMessage("onRewardedVideoAdPlayStart");

                biddingImpression(mVideoAD);
            }

            @Override
            public void onRewardedVideoAdPlayEnd(AlxRewardVideoAD var1) {
                Log.i(TAG, "onRewardedVideoAdPlayEnd");
                showLogMessage("onRewardedVideoAdPlayEnd");
            }

            @Override
            public void onRewardedVideoAdPlayFailed(AlxRewardVideoAD var2, int errCode, String errMsg) {
                Log.i(TAG, "onRewardedVideoAdPlayFailed:" + errCode + ";" + errMsg);
                showLogMessage("onRewardedVideoAdPlayFailed:" + errCode + ";" + errMsg);
            }

            @Override
            public void onRewardedVideoAdClosed(AlxRewardVideoAD var1) {
                Log.i(TAG, "onRewardedVideoAdClosed");
                showLogMessage("onRewardedVideoAdClosed");
            }

            @Override
            public void onRewardedVideoAdPlayClicked(AlxRewardVideoAD var1) {
                Log.i(TAG, "onRewardedVideoAdPlayClicked");
                showLogMessage("onRewardedVideoAdPlayClicked");
            }

            @Override
            public void onReward(AlxRewardVideoAD var1) {
                Log.i(TAG, "onReward");
                showLogMessage("onReward");
            }

            @Override
            public void onRewardVideoCache(boolean isSuccess) {
                Log.i(TAG, "onRewardVideoCache:" + isSuccess + ";" + Thread.currentThread().getName());
                showLogMessage("onRewardVideoCache:" + isSuccess);
            }
        });

    }

    private void showAd() {
        if (mVideoAD == null || !mVideoAD.isReady()) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show();
            return;
        }
        mVideoAD.showVideo(this);
    }

    private void clearLog() {
        mTvShowLog.setText("");
    }

    private void showLogMessage(String msg) {
        mTvShowLog.append(msg);
        mTvShowLog.append("\r\n");
    }

    private void setAdInfo(String unitId){
        mAdInfo.setText(getString(R.string.format_ad_unitid, getString(R.string.reward_ad), unitId));
    }

}