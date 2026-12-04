package com.alxad.sdk.demo.admob

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError


class AdmobBannerActivity : BaseActivity(),View.OnClickListener {
    override val TAG = "AdmobBannerActivity"

    private var mAdContainerView: FrameLayout? = null
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null

    private var mAdView: AdView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_ads)
        setActionBar()
        initView()
        createAdView()
    }

    private fun initView() {
        mAdContainerView = findViewById<View?>(R.id.ad_container) as FrameLayout
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mBnLoad = findViewById<View?>(R.id.bn_load)

        mTvShowLog?.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog?.setOnClickListener(this)
        mBnLoad?.setOnClickListener(this)
    }

    private fun createAdView() {
        mAdView = AdView(this)
        mAdContainerView!!.addView(
            mAdView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    @SuppressLint("NonConstantResourceId")
    override fun onClick(v: View) {
        when (v.id) {
            R.id.bn_load -> loadAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        // Create an ad request.
        val adId = getAdId()
        val adSize: AdSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(this, 320)
        val adRequest = BannerAdRequest.Builder(adId, adSize).build()
        // Start loading the ad in the background.
        mAdView?.loadAd(adRequest, object : AdLoadCallback<BannerAd> {
            override fun onAdLoaded(bannerAd: BannerAd) {
                Log.d(TAG, "onAdLoaded：current thread:" + getCurrentThreadName())
                runOnUiThread(Runnable runOnUiThread@{
                    if (isFinishing()) {
                        return@runOnUiThread
                    }
                    UIMessageAppend(mTvShowLog, "onAdLoaded")
                    UIMessageAppend(mTvShowLog, getString(R.string.load_success))
                    bannerAd.adEventCallback = mAdEventCallback
                })
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                val msg = "errorCode=" + adError.code + ";errorMsg=" + adError.message
                Log.d(TAG, "onAdFailedToLoad:" + msg)
                UIMessageAppend(mTvShowLog, "onAdFailedToLoad")
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))
            }
        })
    }

    private val mAdEventCallback: BannerAdEventCallback = object : BannerAdEventCallback {
        override fun onAdImpression() {
            Log.d(TAG, "onAdImpression")
            UIMessageAppend(mTvShowLog, "onAdImpression")
        }

        override fun onAdClicked() {
            Log.d(TAG, "onAdClicked")
            UIMessageAppend(mTvShowLog, "onAdClicked")
        }

        override fun onAdShowedFullScreenContent() {
            Log.d(TAG, "onAdShowedFullScreenContent")
            UIMessageAppend(mTvShowLog, "onAdShowedFullScreenContent")
        }

        override fun onAdDismissedFullScreenContent() {
            Log.d(TAG, "onAdDismissedFullScreenContent")
            UIMessageAppend(mTvShowLog, "onAdDismissedFullScreenContent")
        }

        override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
            val msg =
                "onAdFailedToShowFullScreenContent: errorCode=" + error.code + ";errorMsg=" + error.message
            Log.d(TAG, msg)
            UIMessageAppend(mTvShowLog, msg)
        }
    }

    /**
     * Called before the activity is destroyed
     */
    public override fun onDestroy() {
        super.onDestroy()
        if (mAdView != null) {
            if (mAdView?.parent is ViewGroup) {
                (mAdView?.parent as ViewGroup).removeView(mAdView)
            }
            // Destroy the banner ad resources.
            mAdView?.destroy()
        }
        // Drop reference to the banner ad.
        mAdView = null
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

    private fun getAdId(): String {
        return AdConfig.ADMOB_BANNER_ID
    }
}