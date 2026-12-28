package com.alxad.sdk.demo.alx

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.rixengine.api.AlxAdConstant
import com.rixengine.api.AlxAdParam
import com.rixengine.api.AlxBannerView
import com.rixengine.api.AlxBannerViewAdListener

class BannerActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "AlxBannerActivity"

    private var mBnLoad: TextView? = null
    private var mBnShow: TextView? = null
    private var mAdInfo: TextView? = null

    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mBnLoadAndShow: TextView? = null

    private var mAdContainer: FrameLayout? = null
    private var mAlxBannerView: AlxBannerView? = null
    private var mAlxBannerView2: AlxBannerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_banner)
        setActionBar()

        mAdInfo = findViewById<View?>(R.id.ad_info) as TextView
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mBnLoad = findViewById<View?>(R.id.bn_load) as TextView
        mBnShow = findViewById<View?>(R.id.bn_show) as TextView
        mBnLoadAndShow = findViewById<View?>(R.id.bn_load_show) as TextView
        mAdContainer = findViewById<View?>(R.id.ad_container) as FrameLayout
        mAlxBannerView = findViewById<View?>(R.id.do_ad_banner) as AlxBannerView?

        mTvShowLog!!.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog!!.setOnClickListener(this)
        mBnLoad!!.setOnClickListener(this)
        mBnShow!!.setOnClickListener(this)
        mBnLoadAndShow!!.setOnClickListener(this)
        mBnShow!!.setEnabled(false)

        setAdInfo(AdConfig.ALX_BANNER_AD_ID)
    }

    override fun onDestroy() {
        mAlxBannerView2?.destroy()
        mAlxBannerView?.destroy()
        super.onDestroy()
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.bn_load -> bnPreLoad()
            R.id.bn_show -> bnShow()
            R.id.bn_load_show -> bnLoadAndShow()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun bnPreLoad() {
        mBnLoad?.isEnabled = false
        val startTime = System.currentTimeMillis()

        mAlxBannerView2 = AlxBannerView(this)
        mAlxBannerView2?.setBannerCanClose(false)
        mAlxBannerView2?.setBannerRefresh(0) //[ZH]不自动刷新  |  [EN]No automatic refresh
        mAlxBannerView2?.visibility = View.VISIBLE
        val userExtras: MutableMap<String, String> = HashMap()
        userExtras[AlxAdConstant.KEY.BIDDING_FLOOR] = "1.5"
        val builder = AlxAdParam.Builder().setUserExtras(userExtras)
        mAlxBannerView2?.loadAd(AdConfig.ALX_BANNER_AD_ID, builder.build(),object : AlxBannerViewAdListener() {
            override fun onAdLoaded() {
                Log.d(TAG, "onAdLoaded")
                mBnShow?.isEnabled = true
                mBnLoad?.isEnabled = true
                showLogMessage("onAdLoaded")
                showLogMessage(
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - startTime) / 1000
                    ) + "｜ ecpm:" + mAlxBannerView2?.price
                )

                biddingWin(mAlxBannerView2)
            }

            override fun onAdError(errorCode: Int, errorMsg: String) {
                Log.d(TAG, "onAdError: errorMsg=$errorMsg  errorCode=$errorCode")
                mBnShow?.isEnabled = false
                mBnLoad?.isEnabled = true
                val msg = "errorCode=$errorCode;errorMsg=$errorMsg"
                showLogMessage("onAdError")
                showLogMessage(getString(R.string.format_load_failed, msg))
            }

            override fun onAdClicked() {
                Log.d(TAG, "onAdClicked")
                showLogMessage("onAdClicked")
            }

            override fun onAdShow() {
                Log.d(TAG, "onAdShow")
                showLogMessage("onAdShow")

                biddingImpression(mAlxBannerView2)
            }

            override fun onAdClose() {
                Log.d(TAG, "onAdClose")
                showLogMessage("onAdClose")
            }
        })
    }

    private fun bnShow() {
        if (mAlxBannerView2?.isReady == true) {
            mAdContainer?.removeAllViews()
            mAdContainer?.addView(mAlxBannerView2)
        }
    }

    private fun bnLoadAndShow() {
        val startTime = System.currentTimeMillis()
        mAlxBannerView?.setBannerCanClose(true)
        mAlxBannerView?.loadAd(AdConfig.ALX_BANNER_AD_ID, object : AlxBannerViewAdListener() {
            override fun onAdLoaded() {
                Log.d(TAG, "onAdLoaded:  | ecpm：" + mAlxBannerView?.price)
                showLogMessage("onAdLoaded")
                showLogMessage(
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - startTime) / 1000
                    ) + "｜ ecpm:" + mAlxBannerView?.price
                )

                biddingWin(mAlxBannerView)
            }

            override fun onAdError(errorCode: Int, errorMsg: String) {
                Log.d(TAG, "onAdError: errorMsg=$errorMsg  errorCode=$errorCode")
                val msg = "errorCode=$errorCode;errorMsg=$errorMsg"
                showLogMessage("onAdError");
                showLogMessage(getString(R.string.format_load_failed, msg));
            }

            override fun onAdClicked() {
                Log.d(TAG, "onAdClicked")
                showLogMessage("onAdClicked")
            }

            override fun onAdShow() {
                Log.d(TAG, "onAdShow")
                showLogMessage("onAdShow")

                biddingImpression(mAlxBannerView)
            }

            override fun onAdClose() {
                Log.d(TAG, "onAdClose")
                showLogMessage("onAdClose")
            }
        })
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