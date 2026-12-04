package com.alxad.sdk.demo.ironsource

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.unity3d.mediation.LevelPlayAdError
import com.unity3d.mediation.LevelPlayAdInfo
import com.unity3d.mediation.rewarded.LevelPlayReward
import com.unity3d.mediation.rewarded.LevelPlayRewardedAd
import com.unity3d.mediation.rewarded.LevelPlayRewardedAdListener

class IronSourceRewardedVideoActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "IronSourceRewardedVideoActivity"

    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0

    private var mAd: LevelPlayRewardedAd? = null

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
            R.id.tv_load -> bnLoad()
            R.id.tv_show -> bnShow()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun bnLoad() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        startTime = System.currentTimeMillis()
        mTvShow?.isEnabled = false

        mAd = LevelPlayRewardedAd(AdConfig.IRON_SOURCE_REWARD_VIDEO_AD)
        mAd?.setListener(object : LevelPlayRewardedAdListener {
            override fun onAdLoaded(adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdLoaded")
                UIMessageAppend(mTvShowLog, "onAdLoaded")
                UIMessageAppend(mTvShowLog,
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - startTime) / 1000
                    )
                )
                mTvShow?.setEnabled(true)
            }

            override fun onAdLoadFailed(error: LevelPlayAdError) {
                val msg =
                    "errorCode=" + error.errorCode + ":errorMsg=" + error.errorMessage
                Log.d(TAG, "onAdLoadFailed: " + msg)
                UIMessageAppend(mTvShowLog,"onAdLoadFailed")
                UIMessageAppend(mTvShowLog,getString(R.string.format_load_failed, msg))
                mTvShow?.setEnabled(false)
            }

            override fun onAdInfoChanged(adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdInfoChanged")
                UIMessageAppend(mTvShowLog, "onAdInfoChanged")
            }

            override fun onAdDisplayed(adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdDisplayed")
                UIMessageAppend(mTvShowLog, "onAdDisplayed")
            }

            override fun onAdDisplayFailed(error: LevelPlayAdError, adInfo: LevelPlayAdInfo) {
                val msg =
                    "errorCode=" + error.getErrorCode() + ":errorMsg=" + error.getErrorMessage()
                Log.d(TAG, "onAdDisplayFailed:" + msg)
                UIMessageAppend(mTvShowLog,"onAdDisplayFailed:" + msg)
            }

            override fun onAdClicked(adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdClicked")
                UIMessageAppend(mTvShowLog, "onAdClicked")
            }

            override fun onAdClosed(adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdClosed")
                UIMessageAppend(mTvShowLog, "onAdClosed")
            }

            override fun onAdRewarded(reward: LevelPlayReward, adInfo: LevelPlayAdInfo) {
                Log.d(TAG, "onAdRewarded")
                UIMessageAppend(mTvShowLog, "onAdRewarded")
            }

        })
        mAd?.loadAd()
    }

    private fun bnShow() {
        if (mAd?.isAdReady == true) {
            mAd?.showAd(this)
        }
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

}