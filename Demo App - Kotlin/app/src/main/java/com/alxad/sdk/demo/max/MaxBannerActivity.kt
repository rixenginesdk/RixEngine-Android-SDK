package com.alxad.sdk.demo.max

import android.annotation.SuppressLint
import android.content.Context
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
import com.applovin.mediation.MaxAd
import com.applovin.mediation.MaxAdViewAdListener
import com.applovin.mediation.MaxError
import com.applovin.mediation.ads.MaxAdView

class MaxBannerActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "MaxBannerActivity"

    private var mAdContainerView: FrameLayout? = null
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mAdView: MaxAdView? = null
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

        mAdView = MaxAdView(AdConfig.MAX_BANNER_AD, this)
        mAdView?.setListener(maxAdViewAdListener)
        mAdView?.stopAutoRefresh()
        mAdView?.loadAd()
    }

    private val maxAdViewAdListener: MaxAdViewAdListener = object : MaxAdViewAdListener {
        override fun onAdLoaded(ad: MaxAd) {
            val revenue = ad.revenue * 1000
            val message = " NetworkName:" + ad.networkName + "; ecpm:" + revenue
            Log.d(TAG, "onAdLoaded |$message")
            showLogMessage("onAdLoaded")
            showLogMessage(getString(R.string.load_success) + message)
            mBnLoad?.setEnabled(true)

            showAd()
        }

        override fun onAdLoadFailed(adUnitId: String, error: MaxError) {
            val msg = "${error.code}: ${error.message}"
            Log.d(TAG, "onAdLoadFailed:${msg}")
            mBnLoad?.setEnabled(true)
            showLogMessage("onAdLoadFailed");
            showLogMessage(getString(R.string.format_load_failed, msg));
        }

        override fun onAdExpanded(ad: MaxAd) {
            Log.d(TAG, "onAdExpanded")
            showLogMessage("onAdExpanded")
        }

        override fun onAdCollapsed(ad: MaxAd) {
            Log.d(TAG, "onAdCollapsed")
            showLogMessage("onAdCollapsed")
        }

        override fun onAdDisplayed(ad: MaxAd) {
            Log.d(TAG, "onAdDisplayed")
            showLogMessage("onAdDisplayed")
        }

        override fun onAdHidden(ad: MaxAd) {
            Log.d(TAG, "onAdHidden")
            showLogMessage("onAdHidden")
        }

        override fun onAdClicked(ad: MaxAd) {
            Log.d(TAG, "onAdClicked")
            showLogMessage("onAdClicked")
        }

        override fun onAdDisplayFailed(ad: MaxAd, error: MaxError) {
            val msg = "errorCode=" + error.code + ";errorMsg=" + error.message
            Log.d(TAG, "onAdDisplayFailed:$msg")
            showLogMessage("onAdDisplayFailed:$msg")
        }
    }

    private fun showAd() {
        mAdContainerView?.removeAllViews()
        mAdView?.let {
            it.setLayoutParams(
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dip2px(this, 50f)
                )
            )
            mAdContainerView?.addView(it)
        }
    }

    companion object {
        /**
         * 将dip或dp值转换为px值，保证尺寸大小不变
         *
         * @param dipValue
         * @return
         */
        fun dip2px(context: Context?, dipValue: Float): Int {
            if (context == null) {
                return 0
            }
            val metrics = context.resources.displayMetrics
            val scale = metrics.density
            return (dipValue * scale + 0.5f).toInt()
        }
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