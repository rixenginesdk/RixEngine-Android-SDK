package com.alxad.sdk.demo.topon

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
import com.secmtp.sdk.core.api.ATAdInfo
import com.secmtp.sdk.core.api.AdError
import com.secmtp.sdk.interstitial.api.ATInterstitial
import com.secmtp.sdk.interstitial.api.ATInterstitialListener


class TopOnInterstitialActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "TopOnInterstitialActivity"

    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAD: ATInterstitial? = null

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

        mAD = ATInterstitial(this, AdConfig.TOPON_INTERSTITIAL_ID)
        mAD?.setAdListener(object : ATInterstitialListener {
            override fun onInterstitialAdLoaded() {
                Log.i(TAG, "onInterstitialAdLoaded:"+ getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onInterstitialAdLoaded")
                UIMessageAppend(mTvShowLog,
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - startTime) / 1000
                    )
                )
                mTvShow?.setEnabled(true)
            }

            override fun onInterstitialAdLoadFail(adError: AdError) {
                val msg = "errorCode=" + adError.getCode() + ";errorMsg=" + adError.getDesc()
                Log.d(TAG, "onInterstitialAdLoadFail:" + msg)
                UIMessageAppend(mTvShowLog,"onInterstitialAdLoadFail")
                UIMessageAppend(mTvShowLog,getString(R.string.format_load_failed, msg))

                mTvShow?.setEnabled(false)
            }

            override fun onInterstitialAdClicked(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onInterstitialAdClicked:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onInterstitialAdClicked")
            }

            override fun onInterstitialAdShow(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onInterstitialAdShow:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onInterstitialAdShow")
            }

            override fun onInterstitialAdClose(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onInterstitialAdClose:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onInterstitialAdClose")

                mTvShow?.setEnabled(false)
            }

            override fun onInterstitialAdVideoStart(atAdInfo: ATAdInfo?) {
                Log.i(
                    TAG,
                    "onInterstitialAdVideoStart:" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog, "onInterstitialAdVideoStart")
            }

            override fun onInterstitialAdVideoEnd(atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onInterstitialAdVideoEnd:" + getCurrentThreadName())
                UIMessageAppend(mTvShowLog, "onInterstitialAdVideoEnd")
            }

            override fun onInterstitialAdVideoError(adError: AdError) {
                val msg = "errorCode=" + adError.getCode() + ";errorMsg=" + adError.getDesc()
                Log.i(
                    TAG,
                    "onInterstitialAdVideoError:" + msg + ";" + getCurrentThreadName()
                )
                UIMessageAppend(mTvShowLog,"onInterstitialAdVideoError:" + msg)
            }
        })
        mAD?.load()
    }

    private fun showAd() {
        if (mAD == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        if (mAD?.isAdReady == true) {
            mAD?.show(this)
        } else {
            Toast.makeText(this, "isAdReady()==false", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

}