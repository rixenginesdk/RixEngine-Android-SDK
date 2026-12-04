package com.alxad.sdk.demo.max

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.applovin.mediation.MaxAd
import com.applovin.mediation.MaxError
import com.applovin.mediation.MaxReward
import com.applovin.mediation.MaxRewardedAdListener
import com.applovin.mediation.ads.MaxRewardedAd

class MaxRewardVideoActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "MaxRewardVideoActivity"
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAdObject: MaxRewardedAd? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_and_show)
        setActionBar()
        initView()
    }

    private fun initView() {
        val tv_load = findViewById<TextView?>(R.id.tv_load)
        mTvShow = findViewById<TextView?>(R.id.tv_show)
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mTvShow?.setEnabled(false)

        mTvShowLog?.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog?.setOnClickListener(this)
        tv_load?.setOnClickListener(this)
        mTvShow?.setOnClickListener(this)
    }

    @SuppressLint("NonConstantResourceId")
    override fun onClick(v: View) {
        when (v.id) {
            R.id.tv_load -> loadAd()
            R.id.tv_show -> showAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        startTime = System.currentTimeMillis()
        mTvShow?.setEnabled(false)

        mAdObject = MaxRewardedAd.getInstance(AdConfig.MAX_REWARD_VIDEO_AD, this)
        mAdObject?.setListener(mMaxRewardedAdListener)
        mAdObject?.loadAd()
    }

    private fun showAd() {
        if (mAdObject == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        if (mAdObject?.isReady == true) {
            mAdObject?.showAd(this)
        } else {
            Toast.makeText(this, "isReady()==false", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mAdObject?.destroy()
    }

    private val mMaxRewardedAdListener: MaxRewardedAdListener = object : MaxRewardedAdListener {
        override fun onAdLoaded(ad: MaxAd) {
            val revenue = ad.revenue * 1000
            val message = " NetworkName:" + ad.networkName + "; ecpm:" + revenue
            Log.d(TAG, "onAdLoaded | $message")
            UIMessageAppend(mTvShowLog, "onAdLoaded")
            UIMessageAppend(mTvShowLog, getString(R.string.load_success) + message)
            mTvShow?.setEnabled(true)
        }

        override fun onAdLoadFailed(adUnitId: String, error: MaxError) {
            val msg = "errorCode=" + error.getCode() + ";errorMsg=" + error.getMessage()
            Log.d(TAG, "onAdLoadFailed:" + msg)
            UIMessageAppend(mTvShowLog, "onAdLoadFailed")
            UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))

            mTvShow?.setEnabled(false)
        }

        override fun onAdDisplayed(ad: MaxAd) {
            Log.d(TAG, "onAdDisplayed")
            UIMessageAppend(mTvShowLog, "onAdDisplayed")
        }

        override fun onAdHidden(ad: MaxAd) {
            Log.d(TAG, "onAdHidden")
            UIMessageAppend(mTvShowLog, "onAdHidden")
        }

        override fun onAdClicked(ad: MaxAd) {
            Log.d(TAG, "onAdClicked")
            UIMessageAppend(mTvShowLog, "onAdClicked")
        }

        override fun onAdDisplayFailed(ad: MaxAd, error: MaxError) {
            val msg = "errorCode=" + error.code + ";errorMsg=" + error.message
            Log.d(TAG, "onAdDisplayFailed:$msg")
            UIMessageAppend(mTvShowLog, "onAdDisplayFailed:$msg")
        }

        override fun onUserRewarded(ad: MaxAd, reward: MaxReward) {
            Log.d(TAG, "onUserRewarded:" + reward.label)
            UIMessageAppend(mTvShowLog, "onUserRewarded")
        }
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }
}