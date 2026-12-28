package com.alxad.sdk.demo.alx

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
import com.rixengine.api.AlxAdConstant
import com.rixengine.api.AlxAdParam
import com.rixengine.api.AlxInterstitialAD
import com.rixengine.api.AlxInterstitialADListener

class InterstitialBannerActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "AlxInterstitialBannerActivity"

    private var mAdInfo: TextView? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var mInterstitialAD: AlxInterstitialAD? = null
    private var startTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_and_show)
        setActionBar()
        initView()
    }

    private fun initView() {
        val tv_load = findViewById<TextView?>(R.id.tv_load)
        mTvShow = findViewById<TextView?>(R.id.tv_show)
        mAdInfo = findViewById<View?>(R.id.ad_info) as TextView
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mTvShow?.setEnabled(false)

        mTvShowLog?.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog?.setOnClickListener(this)
        tv_load?.setOnClickListener(this)
        mTvShow?.setOnClickListener(this)

        mAdInfo?.setVisibility(View.VISIBLE)
        setAdInfo(AdConfig.ALX_INTERSTITIAL_BANNER_AD_ID)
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
     * load Ad
     */
    fun loadAd() {
        showLogMessage(getString(R.string.loading))
        startTime = System.currentTimeMillis()

        mInterstitialAD = AlxInterstitialAD()
        val userExtras: MutableMap<String, String> = HashMap()
        userExtras[AlxAdConstant.KEY.BIDDING_FLOOR] = "1.5"
        val builder = AlxAdParam.Builder().setUserExtras(userExtras)
        mInterstitialAD?.load(
            this,
            AdConfig.ALX_INTERSTITIAL_BANNER_AD_ID,
            builder.build(),
            object : AlxInterstitialADListener() {
                override fun onInterstitialAdLoaded() {
                    Log.i(TAG, "onInterstitialAdLoaded")
                    mTvShow?.isEnabled = true
                    showLogMessage("onInterstitialAdLoaded")
                    showLogMessage(
                        getString(
                            R.string.format_load_success,
                            (System.currentTimeMillis() - startTime) / 1000
                        ) + "｜ ecpm:" + mInterstitialAD?.price
                    )

                    biddingWin(mInterstitialAD)
                }

                override fun onInterstitialAdLoadFail(errorCode: Int, errorMsg: String) {
                    Log.i(TAG, "onInterstitialAdLoadFail:  $errorCode $errorMsg")
                    mTvShow?.isEnabled = false
                    val msg = "errorCode=$errorCode;errorMsg=$errorMsg"
                    showLogMessage("onInterstitialAdLoadFail")
                    showLogMessage(getString(R.string.format_load_failed, msg))
                }

                override fun onInterstitialAdClicked() {
                    Log.i(TAG, "onInterstitialAdClicked")
                    showLogMessage("onInterstitialAdClicked")
                }

                override fun onInterstitialAdShow() {
                    Log.i(TAG, "onInterstitialAdShow")
                    showLogMessage("onInterstitialAdShow")

                    biddingImpression(mInterstitialAD)
                }

                override fun onInterstitialAdClose() {
                    Log.i(TAG, "onInterstitialAdClose")
                    showLogMessage("onInterstitialAdClose")
                }

                override fun onInterstitialAdVideoStart() {
                    Log.i(TAG, "onInterstitialAdVideoStart")
                    showLogMessage("onInterstitialAdVideoStart")
                }

                override fun onInterstitialAdVideoEnd() {
                    Log.i(TAG, "onInterstitialAdVideoEnd: ")
                    showLogMessage("onInterstitialAdVideoEnd")
                }

                override fun onInterstitialAdVideoError(errorCode: Int, errorMsg: String) {
                    val msg = "onInterstitialAdVideoError:  $errorCode,$errorMsg"
                    Log.i(TAG, msg)
                    showLogMessage(msg)
                }
            })
    }

    private fun showAd() {
        if (mInterstitialAD == null || mInterstitialAD?.isReady == false) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        mInterstitialAD?.show(this)
    }

    private fun clearLog() {
        mTvShowLog?.setText("")
    }

    private fun showLogMessage(msg: String?) {
        msg?.also {
            mTvShowLog?.append(msg)
            mTvShowLog?.append("\r\n")
        }
    }

    private fun setAdInfo(unitId: String?) {
        unitId?.also {
            mAdInfo?.setText(
                getString(
                    R.string.format_ad_unitid,
                    getString(R.string.banner_ad),
                    unitId
                )
            )
        }
    }
}