package com.alxad.sdk.demo.admob;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;

import com.alxad.sdk.demo.AdConfig;
import com.google.android.libraries.ads.mobile.sdk.MobileAds;
import com.google.android.libraries.ads.mobile.sdk.initialization.AdapterStatus;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationStatus;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig;
import com.google.android.libraries.ads.mobile.sdk.initialization.OnAdapterInitializationCompleteListener;
import com.alxad.sdk.demo.BaseListViewActivity;
import com.alxad.sdk.demo.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class AdmobDemoListActivity extends BaseListViewActivity {

    private static final String TAG = "AdmobDemoListActivity";
    private static final AtomicBoolean isAdSDKInit = new AtomicBoolean(false);

    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        initAdSDK();
    }

    @Override
    public List<AdapterData> initAdapterData() {
        List<AdapterData> list = new ArrayList<>();

        AdapterData bannerItem = new AdapterData(getString(R.string.banner_ad), AdmobBannerActivity.class);
        AdapterData rewardItem = new AdapterData(getString(R.string.reward_ad), AdmobRewardVideoActivity.class);
        AdapterData interstitialItem = new AdapterData(getString(R.string.interstitial_ad), AdmobInterstitialActivity.class);
        AdapterData nativeItem = new AdapterData(getString(R.string.native_ad), AdmobNativeActivity.class);
        AdapterData splashItem = new AdapterData(getString(R.string.splash_ad), AdmobSplashActivity.class);
        list.add(bannerItem);
        list.add(rewardItem);
        list.add(interstitialItem);
        list.add(nativeItem);
        list.add(splashItem);
        return list;
    }

    public void initAdSDK() {
        if (isAdSDKInit.getAndSet(true)) {
            Log.d(TAG, "Admob SDK has been initialized");
            return;
        }
        Log.d(TAG, "Admob SDK start initialize");

        new Thread(new Runnable() {
            @Override
            public void run() {
                MobileAds.initialize(getApplicationContext(),
                        new InitializationConfig.Builder(AdConfig.ADMOB_APP_ID).build(),
                        new OnAdapterInitializationCompleteListener() {
                    @Override
                    public void onAdapterInitializationComplete(@NonNull InitializationStatus status) {
                        Map<String, AdapterStatus> map = status.getAdapterStatusMap();
                        for (Map.Entry<String, AdapterStatus> entry : map.entrySet()) {
                            AdapterStatus adapterStatus = entry.getValue();
                            String desc = adapterStatus != null ? adapterStatus.getDescription() : "";
                            Log.d(TAG, entry.getKey() + "=" + desc);
                        }
                    }
                });
            }
        }).start();

    }

}