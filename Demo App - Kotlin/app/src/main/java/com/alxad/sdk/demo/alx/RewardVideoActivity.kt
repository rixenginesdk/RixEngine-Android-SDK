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
import com.rixengine.api.AlxRewardVideoAD
import com.rixengine.api.AlxRewardVideoADListener

class RewardVideoActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "AlxRewardVideoActivity"

    private var mAdInfo: TextView? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var mVideoAD: AlxRewardVideoAD? = null
    private var startTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_and_show)
        setActionBar()
        initView()
    }

    private fun initView() {
        val tv_video_load = findViewById<TextView?>(R.id.tv_load)
        mTvShow = findViewById<TextView?>(R.id.tv_show)
        mAdInfo = findViewById<View?>(R.id.ad_info) as TextView
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mTvShow!!.setEnabled(false)

        mTvShowLog!!.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog!!.setOnClickListener(this)
        tv_video_load.setOnClickListener(this)
        mTvShow!!.setOnClickListener(this)

        mAdInfo!!.setVisibility(View.VISIBLE)
        setAdInfo(AdConfig.ALX_REWARD_VIDEO_AD_ID)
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

        val userExtras: MutableMap<String, String> = HashMap()
        userExtras[AlxAdConstant.KEY.BIDDING_FLOOR] = "1.5"
        val builder = AlxAdParam.Builder().setUserExtras(userExtras)
        mVideoAD = AlxRewardVideoAD()
        mVideoAD?.load(
            this,
            AdConfig.ALX_REWARD_VIDEO_AD_ID,
            builder.build(),
            object : AlxRewardVideoADListener() {
                override fun onRewardedVideoAdLoaded(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onRewardedVideoAdLoaded")
                    mTvShow?.isEnabled = true
                    showLogMessage("onRewardedVideoAdLoaded");
                    showLogMessage(getString(R.string.format_load_success, (System.currentTimeMillis() - startTime) / 1000) + "｜ ecpm:" + mVideoAD?.price)

                    biddingWin(mVideoAD)
                }

                override fun onRewardedVideoAdFailed(
                    var1: AlxRewardVideoAD,
                    errCode: Int,
                    errMsg: String
                ) {
                    Log.i(TAG, "onRewardedVideoAdFailed：$errCode; $errMsg")
                    mTvShow?.isEnabled = false
                    val msg = "errorCode=$errCode;errorMsg=$errMsg"
                    showLogMessage("onRewardedVideoAdFailed")
                    showLogMessage(getString(R.string.format_load_failed, msg))
                }

                override fun onRewardedVideoAdPlayStart(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onRewardedVideoAdPlayStart")
                    showLogMessage("onRewardedVideoAdPlayStart")

                    biddingImpression(mVideoAD)
                }

                override fun onRewardedVideoAdPlayEnd(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onRewardedVideoAdPlayEnd")
                    showLogMessage("onRewardedVideoAdPlayEnd")
                }

                override fun onRewardedVideoAdPlayFailed(
                    var2: AlxRewardVideoAD,
                    errCode: Int,
                    errMsg: String
                ) {
                    Log.i(TAG, "onRewardedVideoAdPlayFailed:$errCode;$errMsg")
                    showLogMessage("onRewardedVideoAdPlayFailed:$errCode;$errMsg")
                }

                override fun onRewardedVideoAdClosed(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onRewardedVideoAdClosed")
                    showLogMessage("onRewardedVideoAdClosed")
                }

                override fun onRewardedVideoAdPlayClicked(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onRewardedVideoAdPlayClicked")
                    showLogMessage("onRewardedVideoAdPlayClicked")
                }

                override fun onReward(var1: AlxRewardVideoAD) {
                    Log.i(TAG, "onReward")
                    showLogMessage("onReward")
                }

                override fun onRewardVideoCache(isSuccess: Boolean) {
                    Log.i(
                        TAG,
                        "onRewardVideoCache:" + isSuccess + ";" + Thread.currentThread().name
                    )
                    showLogMessage("onRewardVideoCache:$isSuccess")
                }
            })
    }

    private fun showAd(){
        if (mVideoAD == null || mVideoAD?.isReady == false) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        mVideoAD?.showVideo(this)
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