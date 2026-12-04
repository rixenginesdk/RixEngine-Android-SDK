package com.admob.custom.adapter;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.mediation.MediationAdLoadCallback;
import com.google.android.gms.ads.mediation.MediationAppOpenAd;
import com.google.android.gms.ads.mediation.MediationAppOpenAdCallback;
import com.google.android.gms.ads.mediation.MediationAppOpenAdConfiguration;
import com.rixengine.api.AlxAdSDK;
import com.rixengine.api.AlxSplashAd;
import com.rixengine.api.AlxSplashAdListener;

/**
 * Google Mobile ads RixEngine Splash Adapter
 */
public class AlxSplashAdapter extends AlxBaseAdapter implements MediationAppOpenAd {

    private static final String TAG = "AlxSplashAdapter";

    private MediationAdLoadCallback<MediationAppOpenAd, MediationAppOpenAdCallback> mMediationLoadCallback;
    private MediationAppOpenAdCallback mMediationEventCallback;

    AlxSplashAd mSplashAd;

    @Override
    public void loadAppOpenAd(@NonNull MediationAppOpenAdConfiguration configuration, @NonNull MediationAdLoadCallback<MediationAppOpenAd, MediationAppOpenAdCallback> callback) {
        Log.d(TAG, "alx-admob-adapter-version:" + AlxMetaInf.ADAPTER_VERSION);
        Log.d(TAG, "admob-sdk-version:" + MobileAds.getVersion().toString());
        Log.d(TAG, "alx-admob-adapter: loadAppOpenAd");
        mMediationLoadCallback = callback;
        parseLoadAd(configuration);
    }

    public void parseSuccess(Context context) {
        startLoadAd(context);
    }

    @Override
    public void parseFail(int errorCode, String errorMsg) {
        loadError(errorCode,errorMsg);
    }

    @Override
    public void showAd(@NonNull Context context) {
        Log.i(TAG, "alx showAd");
        if (mSplashAd != null) {
            if (!mSplashAd.isReady()) {
                if (mMediationEventCallback != null) {
                    mMediationEventCallback.onAdFailedToShow(new AdError(1, "isReady: Ad not loaded or Ad load failed"
                            , AlxAdSDK.getNetWorkName()));
                }
                return;
            }
            if (context instanceof Activity) {
                mSplashAd.show((Activity) context);
            } else {
                Log.i(TAG, "context is not an Activity");
                mSplashAd.show(null);
            }
        }
    }

    private void loadError(int code, String message) {
        if (mMediationLoadCallback != null) {
            mMediationLoadCallback.onFailure(new AdError(code, message, AlxAdSDK.getNetWorkName()));
        }
    }

    private void startLoadAd(final Context context) {
        mSplashAd = new AlxSplashAd();
        mSplashAd.load(context, unitid, null, new AlxSplashAdListener() {

            @Override
            public void onAdLoaded() {
                if (mMediationLoadCallback != null) {
                    mMediationEventCallback = mMediationLoadCallback.onSuccess(AlxSplashAdapter.this);
                }
            }

            @Override
            public void onAdLoadFail(int errorCode, String errorMsg) {
                loadError(errorCode, errorMsg);
            }

            @Override
            public void onAdClicked() {
                if (mMediationEventCallback != null) {
                    mMediationEventCallback.reportAdClicked();
                }
            }

            @Override
            public void onAdShow() {
                if (mMediationEventCallback != null) {
                    mMediationEventCallback.reportAdImpression();
                    mMediationEventCallback.onAdOpened();
                }
            }

            @Override
            public void onAdClose() {
                if (mMediationEventCallback != null) {
                    mMediationEventCallback.onAdClosed();
                }
            }
        }, 5 * 1000);
    }

}