package com.alxad.sdk.demo.admob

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
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback

class AdmobInterstitialActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "AdmobInterstitialActivity"
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAd: InterstitialAd? = null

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
        mTvShow!!.setEnabled(false)

        val adId = getAdId()
        val adRequest = AdRequest.Builder(adId)
            .build()
        InterstitialAd.load(adRequest, object : AdLoadCallback<InterstitialAd> {
            override fun onAdLoaded(ad: InterstitialAd) {
                val msg = "onAdLoaded"
                Log.d(TAG, msg)
                runOnUiThread(Runnable runOnUiThread@{
                    if (isFinishing()) {
                        return@runOnUiThread
                    }
                    UIMessageAppend(mTvShowLog, msg)
                    UIMessageAppend(
                        mTvShowLog,
                        getString(
                            R.string.format_load_success,
                            (System.currentTimeMillis() - startTime) / 1000
                        )
                    )
                    mTvShow!!.setEnabled(true)
                    mAd = ad
                })
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                val msg = "errorCode=" + error.code + ";errorMsg=" + error.message
                Log.d(TAG, "onAdFailedToLoad:" + msg)
                runOnUiThread(Runnable runOnUiThread@{
                    if (isFinishing()) {
                        return@runOnUiThread
                    }
                    UIMessageAppend(mTvShowLog, "onAdFailedToLoad")
                    UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))

                    mTvShow!!.setEnabled(false)
                    mAd = null
                })
            }
        })
    }

    private fun bnShow() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }

        mAd?.adEventCallback = mAdEventCallback

        mAd?.show(this)
    }

    private val mAdEventCallback: InterstitialAdEventCallback =
        object : InterstitialAdEventCallback {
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

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

    private fun getAdId(): String {
        return AdConfig.ADMOB_INTERSTITIAL_ID
    }

}