package com.alxad.sdk.demo.gam;

import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.alxad.sdk.demo.AdConfig;
import com.alxad.sdk.demo.BaseActivity;
import com.alxad.sdk.demo.R;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest;
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView;

import java.util.ArrayList;


public class GamNativeActivity extends BaseActivity implements View.OnClickListener {
    private final String TAG = "GamNativeActivity";

    private FrameLayout mAdContainerView;
    private View mBnLoad;
    private TextView mTvClearLog;
    private TextView mTvShowLog;
    private long mStartTime;

    private com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd mNativeAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_load_ads);
        setActionBar();
        initView();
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

    private void loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading));
        mBnLoad.setEnabled(false);
        mStartTime = System.currentTimeMillis();

        String adId = getAdId();
        ArrayList<NativeAd.NativeAdType> nativeAdTypes = new ArrayList<>();
        nativeAdTypes.add(NativeAd.NativeAdType.NATIVE);
        NativeAdRequest adRequest = new NativeAdRequest.Builder(adId, nativeAdTypes).build();
        NativeAdLoader.load(adRequest, new NativeAdLoaderCallback() {
            @Override
            public void onNativeAdLoaded(@NonNull NativeAd nativeAd) {
                Log.d(TAG, "onNativeAdLoaded：current thread:" + getCurrentThreadName());
                runOnUiThread(() -> {
                    mBnLoad.setEnabled(true);
                    if (isDestroyed()) {
                        nativeAd.destroy();
                        return;
                    }
                    mNativeAd = nativeAd;
                    UIMessageAppend(mTvShowLog, "onNativeAdLoaded");

                    mNativeAd.setAdEventCallback(mAdEventCallback);

                    NativeAdView adView = renderNativeAdView(nativeAd);
                    mAdContainerView.removeAllViews();
                    mAdContainerView.addView(adView);
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                String msg = "errorCode=" + error.getCode() + ";errorMsg=" + error.getMessage();
                Log.d(TAG, "onAdFailedToLoad:" + msg);
                runOnUiThread(() -> {
                    mBnLoad.setEnabled(true);
                    UIMessageAppend(mTvShowLog, "onAdFailedToLoad");
                    UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg));
                });
            }
        });
    }

    private final NativeAdEventCallback mAdEventCallback = new NativeAdEventCallback() {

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

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.bn_load) {
            loadAd();
        } else if (v.getId() == R.id.tv_clear_log) {
            clearLog();
        }
    }

    private void doCloseAd() {
        mAdContainerView.removeAllViews();
        if (mNativeAd != null) {
            mNativeAd.destroy();
        }
    }

    /**
     * Self-rendering AD
     *
     * @return
     */
    private NativeAdView renderNativeAdView(NativeAd bean) {
        NativeAdView adView = (NativeAdView) getLayoutInflater().inflate(R.layout.admob_native_custom_ad_view, null);
        TextView tvAdvertiser = (TextView) adView.findViewById(R.id.ad_advertiser);
        ImageView ivIcon = (ImageView) adView.findViewById(R.id.iv_ad_icon);
        TextView tvTitle = (TextView) adView.findViewById(R.id.tv_ad_title);
        TextView tvDescription = (TextView) adView.findViewById(R.id.tv_ad_desc);
        Button bnCallToAction = (Button) adView.findViewById(R.id.ad_call_to_action);
        ImageView ivClose = (ImageView) adView.findViewById(R.id.ad_close);
        com.google.android.libraries.ads.mobile.sdk.nativead.MediaView mediaView = (MediaView) adView.findViewById(R.id.iv_image);

        adView.setHeadlineView(tvTitle);
        adView.setBodyView(tvDescription);
        adView.setIconView(ivIcon);
//        adView.setImageView(ivMainImg);
        adView.setCallToActionView(bnCallToAction);
        adView.setAdvertiserView(tvAdvertiser);
//        adView.setMediaView(mediaView);

        tvTitle.setText(bean.getHeadline());
        tvDescription.setText(bean.getBody());
        bnCallToAction.setText(bean.getCallToAction());
        tvAdvertiser.setText(bean.getAdvertiser());
        mediaView.setMediaContent(bean.getMediaContent());

//        List<NativeAd.Image> imageList = bean.getImages();
//        if (imageList != null && imageList.size() > 0) {
//            NativeAd.Image image = imageList.get(0);
//            if (image != null && image.getUri() != null) {
//                Glide.with(this).load(image.getUri()).into(ivMainImg);
//            }
//        }

        if (bean.getIcon() != null && bean.getIcon().getUri() != null) {
            Glide.with(this).load(bean.getIcon().getUri()).into(ivIcon);
        }

        adView.registerNativeAd(bean, mediaView); //这句很重要。如果去掉了，点击就没有反应

        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doCloseAd();
            }
        });
        return adView;
    }

    private void clearLog() {
        mTvShowLog.setText("");
    }

    private String getAdId() {
        return AdConfig.GAM_NATIVE_ID;
    }

}