package com.alxad.sdk.demo.tradplus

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
import com.tradplus.ads.base.bean.TPAdError
import com.tradplus.ads.base.bean.TPAdInfo
import com.tradplus.ads.open.reward.RewardAdListener
import com.tradplus.ads.open.reward.TPReward

class TradPlusRewardVideoActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "TradPlusRewardVideoActivity"
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAd: TPReward? = null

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

    private fun showAd() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        if (mAd?.isReady == true) {
            mAd?.showAd(this,null)
        } else {
            Toast.makeText(this, "isReady()==false", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 加载广告
     */
    fun loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        startTime = System.currentTimeMillis()
        mTvShow?.setEnabled(false)

        mAd = TPReward(this, AdConfig.TRAD_PLUS_REWARD_AD)
        mAd?.setAdListener(object : RewardAdListener {
            override fun onAdLoaded(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdLoaded:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog,"onAdLoaded")
                UIMessageAppend(mTvShowLog,
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - startTime) / 1000
                    )
                )
                mTvShow?.setEnabled(true)
            }

            override fun onAdFailed(error: TPAdError) {
                val msg ="errorCode=" + error.errorCode + ";errorMsg=" + error.errorMsg
                Log.i(
                    TAG,
                    "onAdFailed：" + msg + ";" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog,"onAdFailed")
                UIMessageAppend(mTvShowLog,getString(R.string.format_load_failed, msg))
                mTvShow!!.setEnabled(false)
            }

            override fun onAdClicked(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdClicked: ${getCurrentThreadName()}")
                UIMessageAppend(mTvShowLog,"onAdClicked")
            }

            override fun onAdImpression(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdImpression:${getCurrentThreadName()}")
                UIMessageAppend(mTvShowLog,"onAdImpression")
            }

            override fun onAdClosed(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdClosed:${getCurrentThreadName()}")
                UIMessageAppend(mTvShowLog,"onAdClosed")
            }

            override fun onAdReward(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdReward:${getCurrentThreadName()}")
                UIMessageAppend(mTvShowLog,"onAdReward")
            }

            override fun onAdVideoStart(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdVideoStart")
                UIMessageAppend(mTvShowLog,"onAdVideoStart")
            }

            override fun onAdVideoEnd(tpAdInfo: TPAdInfo) {
                Log.i(TAG, "onAdVideoEnd")
                UIMessageAppend(mTvShowLog,"onAdVideoEnd")
            }

            override fun onAdVideoError(tpAdInfo: TPAdInfo, error: TPAdError) {
                val msg ="errorCode=" + error.errorCode + ";errorMsg=" + error.errorMsg
                Log.i(TAG,
                    "onAdVideoError：" + msg + ";" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog,"onAdVideoError：" + msg)
            }
        })
        mAd?.loadAd()
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

}