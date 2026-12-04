package com.admob.custom.adapter;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.mediation.MediationAdLoadCallback;
import com.google.android.gms.ads.mediation.MediationRewardedAd;
import com.google.android.gms.ads.mediation.MediationRewardedAdCallback;
import com.google.android.gms.ads.mediation.MediationRewardedAdConfiguration;
import com.rixengine.api.AlxAdSDK;
import com.rixengine.api.AlxRewardVideoAD;
import com.rixengine.api.AlxRewardVideoADListener;

/**
 * Google Mobile ads RixEngine Reward Video Adapter
 */
public class AlxRewardVideoAdapter extends AlxBaseAdapter implements MediationRewardedAd {
    private final String TAG = "AlxRewardVideoAdapter";
    private AlxRewardVideoAD mRewardVideoAD;
    private Context mContext;
    private MediationAdLoadCallback<MediationRewardedAd, MediationRewardedAdCallback> mMediationAdLoadCallBack;
    private MediationRewardedAdCallback mMediationRewardedAdCallback;

    @Override
    public void showAd(Context context) {
        Log.d(TAG, "alx showAd");
        if (!(context instanceof Activity)) {
            Log.e(TAG, "context is not Activity");
            mMediationRewardedAdCallback.onAdFailedToShow(new AdError(1,
                    "An activity context is required to show Sample rewarded ad."
                    , AlxAdSDK.getNetWorkName())
            );
            return;
        }
        mContext = context;
        if (mRewardVideoAD != null) {
            if (!mRewardVideoAD.isReady()) {
                mMediationRewardedAdCallback.onAdFailedToShow(new AdError(1, "No ads to show."
                        , AlxAdSDK.getNetWorkName()));
                return;
            }
            mRewardVideoAD.showVideo((Activity) context);
        } else {
            mMediationRewardedAdCallback.onAdFailedToShow(new AdError(1, "No ads to show."
                    , AlxAdSDK.getNetWorkName()));
        }
    }

    @Override
    public void loadRewardedAd(MediationRewardedAdConfiguration configuration
            , MediationAdLoadCallback<MediationRewardedAd, MediationRewardedAdCallback> mediationAdLoadCallback) {
        Log.d(TAG, "alx-admob-adapter-version:" + AlxMetaInf.ADAPTER_VERSION);
        Log.d(TAG, "admob-sdk-version:" + MobileAds.getVersion().toString());
        Log.d(TAG, "loadRewardedAd");
        mMediationAdLoadCallBack = mediationAdLoadCallback;
        parseLoadAd(configuration);
    }

    @Override
    public void parseSuccess(Context context) {
        startLoadAd(context);
    }

    @Override
    public void parseFail(int errorCode, String errorMsg) {
        loadError(errorCode, errorMsg);
    }

    private void startLoadAd(Context context) {
        mRewardVideoAD = new AlxRewardVideoAD();
        mRewardVideoAD.load(context, unitid, new AlxRewardVideoADListener() {
            @Override
            public void onRewardedVideoAdLoaded(AlxRewardVideoAD var1) {
                Log.d(TAG, "onRewardedVideoAdLoaded");
                if (mMediationAdLoadCallBack != null) {
                    mMediationRewardedAdCallback = (MediationRewardedAdCallback) mMediationAdLoadCallBack
                            .onSuccess(AlxRewardVideoAdapter.this);
                }
            }


            @Override
            public void onRewardedVideoAdFailed(AlxRewardVideoAD var1, int errCode, String errMsg) {
                Log.d(TAG, "onRewardedVideoAdFailed: " + errMsg);
                loadError(errCode, errMsg);
            }

            @Override
            public void onRewardedVideoAdPlayStart(AlxRewardVideoAD var1) {
                if (mMediationRewardedAdCallback != null && mContext instanceof Activity) {
                    ((Activity) mContext).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // runOnUiThread
                            mMediationRewardedAdCallback.reportAdImpression();
                            mMediationRewardedAdCallback.onAdOpened();
                            mMediationRewardedAdCallback.onVideoStart();
                        }
                    });
                }
            }

            @Override
            public void onRewardedVideoAdPlayEnd(AlxRewardVideoAD var1) {
                Log.d(TAG, "onRewardedVideoAdPlayEnd: ");
                if (mMediationRewardedAdCallback != null) {
                    mMediationRewardedAdCallback.onVideoComplete();
                }
            }

            @Override
            public void onRewardedVideoAdPlayFailed(AlxRewardVideoAD var2, int errCode, String errMsg) {
                Log.d(TAG, "onShowFail: " + errMsg);
                if (mMediationRewardedAdCallback != null) {
                    mMediationRewardedAdCallback.onAdFailedToShow(
                            new AdError(errCode, errMsg, AlxAdSDK.getNetWorkName()));
                }
            }

            @Override
            public void onRewardedVideoAdClosed(AlxRewardVideoAD var1) {
                Log.d(TAG, "onRewardedVideoAdClosed: ");
                if (mMediationRewardedAdCallback != null) {
                    mMediationRewardedAdCallback.onAdClosed();
                }
            }

            @Override
            public void onRewardedVideoAdPlayClicked(AlxRewardVideoAD var1) {
                Log.d(TAG, "onRewardedVideoAdPlayClicked: ");
                if (mMediationRewardedAdCallback != null)
                    mMediationRewardedAdCallback.reportAdClicked();
            }

            @Override
            public void onReward(AlxRewardVideoAD var1) {
                Log.d(TAG, "onReward: ");
                if (mMediationRewardedAdCallback != null) {
                    mMediationRewardedAdCallback.onUserEarnedReward();
                }
            }
        });
    }


    private void loadError(int code, String message) {
        if (mMediationAdLoadCallBack != null) {
            mMediationAdLoadCallBack.onFailure(new AdError(code, message, AlxAdSDK.getNetWorkName()));
        }
    }

}
