package com.alxad.sdk.demo.tradplus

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
import com.tradplus.ads.base.bean.TPAdError
import com.tradplus.ads.base.bean.TPAdInfo
import com.tradplus.ads.open.banner.BannerAdListener
import com.tradplus.ads.open.banner.TPBanner

class TradPlusBannerActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "TradPlusBannerActivity"

    private var mAdContainerView: FrameLayout? = null
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var bannerView: TPBanner? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_ads)
        setActionBar()
        initView()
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

    @SuppressLint("NonConstantResourceId")
    override fun onClick(v: View) {
        when (v.id) {
            R.id.bn_load -> loadAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun loadAd() {
        showLogMessage(getString(R.string.loading))
        mBnLoad?.setEnabled(false)

        bannerView = TPBanner(this)
        bannerView?.setAdListener(object : BannerAdListener() {
            override fun onAdLoaded(tpAdInfo: TPAdInfo) {
                Log.d(TAG, "onAdLoaded:${getCurrentThreadName()}")
                mBnLoad?.isEnabled = true
                showLogMessage("onAdLoaded")
                showLogMessage(getString(R.string.load_success))
                showAd()
            }

            override fun onAdLoadFailed(tpAdError: TPAdError) {
                val msg = tpAdError.errorCode.toString() + ":" + tpAdError.errorMsg
                Log.d(TAG, "onAdLoadFailed:" + msg)
                mBnLoad?.setEnabled(true)
                showLogMessage("onAdLoadFailed")
                showLogMessage(getString(R.string.format_load_failed, msg))
            }

            override fun onAdClicked(tpAdInfo: TPAdInfo) {
                Log.d(TAG, "onAdClicked:${getCurrentThreadName()}")
                showLogMessage("onAdClicked")
            }

            override fun onAdImpression(tpAdInfo: TPAdInfo) {
                Log.d(TAG, "onAdImpression:${getCurrentThreadName()}")
                showLogMessage("onAdImpression")
            }

            override fun onAdShowFailed(tpAdError: TPAdError, tpAdInfo: TPAdInfo) {
                val msg =
                    "errorCode=" + tpAdError.errorCode + ";errorMsg=" + tpAdError.errorMsg
                Log.d(TAG, "onAdShowFailed:" + msg + getCurrentThreadName())
                showLogMessage("onAdShowFailed:$msg")
            }

            override fun onAdClosed(tpAdInfo: TPAdInfo) {
                Log.d(TAG, "onAdClosed:${getCurrentThreadName()}")
            }

            override fun onBannerRefreshed() {
                Log.d(TAG, "onBannerRefreshed:${getCurrentThreadName()}")
            }
        })
        bannerView?.loadAd(AdConfig.TRAD_PLUS_BANNER_AD)
    }

    private fun showAd() {
        mAdContainerView?.removeAllViews()
        if (bannerView != null) {
            mAdContainerView?.addView(
                bannerView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bannerView?.onDestroy()
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

    private fun showLogMessage(msg: String?) {
        msg?.also {
            mTvShowLog?.append(msg)
            mTvShowLog?.append("\r\n")
        }
    }
}