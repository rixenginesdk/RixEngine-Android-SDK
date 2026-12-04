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
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback

class AdmobRewardVideoActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "AdmobRewardVideoActivity"

    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var startTime: Long = 0
    private var mAd: RewardedAd? = null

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

    private fun bnShow() {
        if (mAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }

        mAd?.adEventCallback = mAdEventCallback

        mAd?.show(this, object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(rewardItem: RewardItem) {
                val msg =
                    "onUserEarnedReward:  amount=" + rewardItem.amount + "; type=" + rewardItem.type
                Log.d(TAG, msg)
                UIMessageAppend(mTvShowLog, msg)
            }
        })
    }

    fun bnLoad() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        startTime = System.currentTimeMillis()

        val adId = getAdId()
        val adRequest = AdRequest.Builder(adId).build()
        RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
            override fun onAdLoaded(ad: RewardedAd) {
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

    private val mAdEventCallback: RewardedAdEventCallback = object : RewardedAdEventCallback {
        override fun onAdImpression() {
            Log.d(
                TAG,
                "onAdImpression: current thread = " + Thread.currentThread().getName()
            )
            UIMessageAppend(mTvShowLog, "onAdImpression")
        }

        override fun onAdClicked() {
            Log.d(
                TAG,
                "onAdClicked: current thread =" + Thread.currentThread().getName()
            )
            UIMessageAppend(mTvShowLog, "onAdClicked")
        }

        override fun onAdShowedFullScreenContent() {
            Log.d(
                TAG,
                "onAdShowedFullScreenContent: current thread =" + Thread.currentThread().getName()
            )
            UIMessageAppend(mTvShowLog, "onAdShowedFullScreenContent")
        }

        override fun onAdDismissedFullScreenContent() {
            Log.d(
                TAG,
                "onAdDismissedFullScreenContent: current thread =" + Thread.currentThread()
                    .getName()
            )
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
        return AdConfig.ADMOB_REWARD_ID
    }

}