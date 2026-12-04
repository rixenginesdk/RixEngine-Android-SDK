package com.alxad.sdk.demo.topon

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.secmtp.sdk.banner.api.ATBannerListener
import com.secmtp.sdk.banner.api.ATBannerView
import com.secmtp.sdk.core.api.ATAdInfo
import com.secmtp.sdk.core.api.AdError

class TopOnBannerActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "TopOnBannerActivity"

    private var mAdContainerView: FrameLayout? = null
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var bannerView: ATBannerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_load_ads)
        setActionBar()
        initView()
    }

    private fun initView() {
        mAdContainerView = findViewById<View?>(R.id.ad_container) as FrameLayout
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mBnLoad = findViewById<View?>(R.id.bn_load)

        mTvShowLog?.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog?.setOnClickListener(this)
        mBnLoad?.setOnClickListener(this)
    }

    @SuppressLint("NonConstantResourceId")
    override fun onClick(v: View) {
        when (v.id) {
            R.id.bn_load -> loadAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun loadAd() {
        showLogMessage(getString(R.string.loading))
        mBnLoad?.setEnabled(false)

        if (bannerView != null) {
            bannerView?.destroy()
        }

        bannerView = ATBannerView(this)
        bannerView?.setPlacementId(AdConfig.TOPON_BANNER_AD_ID)
        bannerView?.setBannerAdListener(object : ATBannerListener {
            override fun onBannerLoaded() {
                Log.d(TAG, "onBannerLoaded")
                mBnLoad?.setEnabled(true)
                showLogMessage("onBannerLoaded");
                showLogMessage(getString(R.string.load_success));
                showAd()
            }

            override fun onBannerFailed(adError: AdError) {
                mBnLoad?.setEnabled(true)
                val msg = adError.getCode() + ":" + adError.getDesc()
                Log.d(TAG, "onBannerFailed:" + msg)
                showLogMessage("onBannerFailed")
                showLogMessage(getString(R.string.format_load_failed, msg))
            }

            override fun onBannerClicked(atAdInfo: ATAdInfo?) {
                Log.d(TAG, "onBannerClicked")
                showLogMessage("onBannerClicked")
            }

            override fun onBannerShow(atAdInfo: ATAdInfo?) {
                Log.d(TAG, "onBannerShow")
                showLogMessage("onBannerShow")
            }

            override fun onBannerClose(atAdInfo: ATAdInfo?) {
                Log.d(TAG, "onBannerClose")
                showLogMessage("onBannerClose")
            }

            override fun onBannerAutoRefreshed(atAdInfo: ATAdInfo?) {
                Log.d(TAG, "onBannerAutoRefreshed")
                showLogMessage("onBannerAutoRefreshed")
            }

            override fun onBannerAutoRefreshFail(adError: AdError) {
                val msg = "errorCode=" + adError.getCode() + ";errorMsg=" + adError.getDesc()
                Log.d(TAG, "onBannerAutoRefreshFail:$msg")
                showLogMessage("onBannerAutoRefreshFail:$msg")
            }
        })
        bannerView?.loadAd()
    }

    private fun showAd() {
        mAdContainerView?.removeAllViews()
        if (bannerView != null) {
            mAdContainerView?.addView(
                bannerView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bannerView?.destroy()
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
}