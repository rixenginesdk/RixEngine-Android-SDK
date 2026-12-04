package com.alxad.sdk.demo.topon

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.secmtp.sdk.core.api.ATAdInfo
import com.secmtp.sdk.core.api.ATNetworkConfirmInfo
import com.secmtp.sdk.core.api.AdError
import com.secmtp.sdk.rewardvideo.api.ATRewardVideoAd
import com.secmtp.sdk.rewardvideo.api.ATRewardVideoExListener

class TopOnRewardVideoActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "TopOnRewardVideoActivity"
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAd: ATRewardVideoAd? = null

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

    /**
     * 加载广告
     */
    fun loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        startTime = System.currentTimeMillis()
        mTvShow?.isEnabled = false

        mAd = ATRewardVideoAd(this, AdConfig.TOPON_VIDEO_AD_ID)
        mAd?.setAdListener(object : ATRewardVideoExListener {
            override fun onRewardFailed(atAdInfo: ATAdInfo?) {
                Log.d(TAG, "onRewardFailed:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardFailed")
            }

            override fun onDeeplinkCallback(adInfo: ATAdInfo, isSuccess: Boolean) {
                Log.i(
                    TAG,
                    "onDeeplinkCallback:" + adInfo.toString() + "--status:" + isSuccess + ";" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog, "onDeeplinkCallback")
            }

            override fun onDownloadConfirm(
                context: Context?,
                ATAdInfo: ATAdInfo?,
                ATNetworkConfirmInfo: ATNetworkConfirmInfo?) {
                Log.i(TAG,"onDownloadConfirm")
                UIMessageAppend(mTvShowLog, "onDownloadConfirm")
            }

            override fun onRewardedVideoAdAgainPlayStart(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdAgainPlayStart:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdAgainPlayStart")
            }

            override fun onRewardedVideoAdAgainPlayEnd(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdAgainPlayEnd:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdAgainPlayEnd")
            }

            override fun onRewardedVideoAdAgainPlayFailed(adError: AdError?, atAdInfo: ATAdInfo?) {
                val msg = "errorCode=" + adError!!.getCode() + ";errorMsg=" + adError.getDesc()
                Log.d(TAG, "onRewardedVideoAdAgainPlayFailed:" + msg)
                UIMessageAppend(mTvShowLog,"onRewardedVideoAdAgainPlayFailed:" + msg)
            }

            override fun onRewardedVideoAdAgainPlayClicked(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdAgainPlayClicked:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdAgainPlayClicked")
            }

            override fun onAgainReward(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onAgainReward:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onAgainReward")
            }

            override fun onAgainRewardFailed(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onAgainRewardFailed:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onAgainRewardFailed")
            }

            override fun onRewardedVideoAdLoaded() {
                Log.i(TAG, "onRewardedVideoAdLoaded:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdLoaded")
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_success, (System.currentTimeMillis() - startTime) / 1000))

                mTvShow?.setEnabled(true)
            }

            override fun onRewardedVideoAdFailed(error: AdError) {
                val msg = "errorCode=" + error.getCode() + ";errorMsg=" + error.getDesc()
                Log.d(TAG, "onRewardedVideoAdFailed:" + msg)
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdFailed")
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))

                mTvShow?.setEnabled(false)
            }

            override fun onRewardedVideoAdPlayStart(entity: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdPlayStart:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdPlayStart")
            }

            override fun onRewardedVideoAdPlayEnd(entity: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdPlayEnd:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdPlayEnd")
            }

            override fun onRewardedVideoAdPlayFailed(error: AdError?, entity: ATAdInfo?) {
                val msg = "errorCode=" + error?.getCode() + ";errorMsg=" + error?.getDesc()
                Log.d(TAG, "onRewardedVideoAdPlayFailed:" + msg)
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdPlayFailed")
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))
            }

            override fun onRewardedVideoAdClosed(entity: ATAdInfo?) {
                Log.i(TAG, "onRewardedVideoAdClosed:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdClosed")

                mTvShow?.setEnabled(false)
            }

            override fun onRewardedVideoAdPlayClicked(entity: ATAdInfo?) {
                Log.i(
                    TAG,
                    "onRewardedVideoAdPlayClicked:" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog, "onRewardedVideoAdPlayClicked")
            }

            override fun onReward(entity: ATAdInfo?) {
                Log.i(TAG, "onReward: " + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onReward")
            }
        })
        mAd?.load()
    }

    private fun showAd() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        if (mAd?.isAdReady == true) {
            mAd?.show(this)
        } else {
            Toast.makeText(this, "isAdReady()==false", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

}