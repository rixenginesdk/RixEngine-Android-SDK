package com.alxad.sdk.demo.alx

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.bumptech.glide.Glide
import com.rixengine.api.AlxAdConstant
import com.rixengine.api.AlxAdParam
import com.rixengine.api.nativead.AlxMediaContent.VideoLifecycleListener
import com.rixengine.api.nativead.AlxMediaView
import com.rixengine.api.nativead.AlxNativeAd
import com.rixengine.api.nativead.AlxNativeAdCreativeType
import com.rixengine.api.nativead.AlxNativeAdLoadedListener
import com.rixengine.api.nativead.AlxNativeAdLoader
import com.rixengine.api.nativead.AlxNativeAdView
import com.rixengine.api.nativead.AlxNativeEventListener

class NativeActivity : BaseActivity(), View.OnClickListener {

    override val TAG = "AlxNativeActivity"


    private var mAdInfo: TextView? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mTvShow: TextView? = null
    private var mAdContainerView: FrameLayout? = null
    private var mNativeAd: AlxNativeAd? = null
    private var startTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_native)
        setActionBar()
        initView()
    }

    private fun initView() {
        val tv_load = findViewById<TextView?>(R.id.tv_load)
        mTvShow = findViewById<TextView?>(R.id.tv_show)
        mAdInfo = findViewById<View?>(R.id.ad_info) as TextView
        mTvClearLog = findViewById<View?>(R.id.tv_clear_log) as TextView
        mTvShowLog = findViewById<View?>(R.id.tv_show_log) as TextView
        mAdContainerView = findViewById<View?>(R.id.ad_container) as FrameLayout
        mTvShow!!.setEnabled(false)

        mTvShowLog!!.setMovementMethod(ScrollingMovementMethod.getInstance())
        mTvClearLog!!.setOnClickListener(this)
        tv_load.setOnClickListener(this)
        mTvShow!!.setOnClickListener(this)

        setAdInfo(AdConfig.ALX_NATIVE_AD_ID)
    }

    @SuppressLint("NonConstantResourceId")
    override fun onClick(v: View) {
        when (v.id) {
            R.id.tv_load -> loadAd()
            R.id.tv_show -> showAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun loadAd() {
        showLogMessage(getString(R.string.loading))
        startTime = System.currentTimeMillis()

        val userExtras: MutableMap<String, String> = HashMap()
        userExtras[AlxAdConstant.KEY.BIDDING_FLOOR] = "1.5"
        val builder = AlxAdParam.Builder().setUserExtras(userExtras)
        val loader = AlxNativeAdLoader.Builder(this, AdConfig.ALX_NATIVE_AD_ID).build()
        loader.loadAd(builder.build(), object : AlxNativeAdLoadedListener {
            override fun onAdFailed(errorCode: Int, errorMsg: String) {
                Log.i(TAG, "onAdFailed:$errorCode;$errorMsg")
                mTvShow!!.setEnabled(false)
                val msg = "errorCode=$errorCode;errorMsg=$errorMsg"
                showLogMessage("onAdFailed")
                showLogMessage(getString(R.string.format_load_failed, msg))
            }

            override fun onAdLoaded(ads: List<AlxNativeAd>) {
                Log.i(TAG, "onAdLoaded")
                if (ads == null || ads.isEmpty()) {
                    return
                }
                mNativeAd?.destroy()
                mNativeAd = ads[0]
                Log.i(TAG, "price=" + mNativeAd?.price)
                showLogMessage("onAdLoaded");
                showLogMessage(getString(R.string.format_load_success, (System.currentTimeMillis() - startTime) / 1000) + "｜ ecpm:" + mNativeAd?.price)

                biddingWin(mNativeAd)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        mNativeAd?.destroy()
    }

    private fun showNativeAd() {
        if (mNativeAd == null) {
            return
        }
        val nativeView = createNativeView(mNativeAd!!)
        if (nativeView != null) {
            mNativeAd?.setNativeEventListener(object : AlxNativeEventListener() {
                override fun onAdClicked() {
                    Log.i(TAG, "onAdClicked")
                    showLogMessage("onAdClicked")
                }

                override fun onAdImpression() {
                    Log.i(TAG, "onAdImpression")
                    showLogMessage("onAdImpression")

                    biddingImpression(mNativeAd)
                }

                override fun onAdClosed() {
                    Log.i(TAG, "onAdClosed")
                    showLogMessage("onAdClosed")
                    mNativeAd?.destroy()
                    mAdContainerView?.removeAllViews()
                }
            })
            mAdContainerView?.removeAllViews()
            mAdContainerView?.addView(nativeView)
        }
    }

    private fun createNativeView(nativeAd: AlxNativeAd): View? {
        val createType = nativeAd.creativeType
        return if (createType == AlxNativeAdCreativeType.VIDEO || createType == AlxNativeAdCreativeType.LARGE_IMAGE) { //也可以不共用一个模版
            createVideoTemplateView(nativeAd)
        } else null
    }

    //视频模版View
    private fun createVideoTemplateView(nativeAd: AlxNativeAd): View? {
        val convertView: View =
            LayoutInflater.from(this).inflate(R.layout.native_video_template, null)
        val nativeView = convertView.findViewById<View>(R.id.native_ad_view) as AlxNativeAdView
        val logo = convertView.findViewById<View>(R.id.ad_logo) as ImageView
        val icon = convertView.findViewById<View>(R.id.ad_icon) as ImageView
        val title = convertView.findViewById<View>(R.id.ad_title) as TextView
        val description = convertView.findViewById<View>(R.id.ad_desc) as TextView
        val source = convertView.findViewById<View>(R.id.ad_source) as TextView
        val callToAction = convertView.findViewById<View>(R.id.ad_call_to_action) as Button
        val close = convertView.findViewById<View>(R.id.ad_close) as ImageView
        val mediaView = convertView.findViewById<View>(R.id.ad_media) as AlxMediaView

        nativeView.titleView = title
        nativeView.descriptionView = description
        nativeView.iconView = icon
        nativeView.callToActionView = callToAction
        nativeView.closeView = close
        nativeView.mediaView = mediaView
        nativeView.adSourceView = source

        title.text = nativeAd.title
        description.text = nativeAd.description
        logo.setImageBitmap(nativeAd.adLogo)
        mediaView.setMediaContent(nativeAd.mediaContent)

        if (TextUtils.isEmpty(nativeAd.adSource)) {
            source.visibility = View.GONE
        } else {
            source.visibility = View.VISIBLE
            source.text = nativeAd.adSource
        }

        var iconUrl: String? = null
        if (nativeAd.icon != null) {
            iconUrl = nativeAd.icon.imageUrl
        }
        if (TextUtils.isEmpty(iconUrl)) {
            icon.visibility = View.GONE
        } else {
            icon.visibility = View.VISIBLE
            Glide.with(this).load(iconUrl).into(icon)
        }

        if (TextUtils.isEmpty(nativeAd.callToAction)) {
            callToAction.visibility = View.GONE
        } else {
            callToAction.visibility = View.VISIBLE
            callToAction.text = nativeAd.callToAction
        }

        if (nativeAd.mediaContent != null && nativeAd.mediaContent.hasVideo()) {
            nativeAd.mediaContent.videoLifecycleListener = object : VideoLifecycleListener() {
                override fun onVideoStart() {
                    Log.i(TAG, "onVideoStart")
                    showLogMessage("onVideoStart")
                }

                override fun onVideoEnd() {
                    Log.i(TAG, "onVideoEnd")
                    showLogMessage("onVideoEnd")
                }

                override fun onVideoPlay() {
                    Log.i(TAG, "onVideoPlay")
                    showLogMessage("onVideoPlay")
                }

                override fun onVideoPause() {
                    Log.i(TAG, "onVideoPause")
                    showLogMessage("onVideoPause")
                }

                override fun onVideoPlayError(code: Int, error: String) {
                    Log.i(TAG, "onVideoPlayError:$code;$error")
                    showLogMessage("onVideoPlayError:$code;$error")
                }

                override fun onVideoMute(isMute: Boolean) {
                    Log.i(TAG, "onVideoMute:$isMute")
                    showLogMessage("onVideoMute:$isMute")
                }
            }
        }

        // Register a native ad object.
        nativeView.setNativeAd(nativeAd)
        return nativeView
    }

    private fun showAd() {
        if (mNativeAd == null) {
            Toast.makeText(this, getString(R.string.show_ad_no_load), Toast.LENGTH_SHORT).show()
            return
        }
        showNativeAd()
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