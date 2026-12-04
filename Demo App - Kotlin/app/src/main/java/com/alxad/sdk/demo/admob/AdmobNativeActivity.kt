package com.alxad.sdk.demo.admob

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.bumptech.glide.Glide
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd.NativeAdType
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView


class AdmobNativeActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "AdmobNativeActivity"
    private var mAdContainerView: FrameLayout? = null
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null
    private var mStartTime: Long = 0

    private var mNativeAd: NativeAd? = null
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

    private fun loadAd() {
        UIMessageAppend(mTvShowLog, getString(R.string.loading))
        mBnLoad!!.setEnabled(false)
        mStartTime = System.currentTimeMillis()

        val adId = getAdId()
        val nativeAdTypes = ArrayList<NativeAdType>()
        nativeAdTypes.add(NativeAdType.NATIVE)
        val adRequest = NativeAdRequest.Builder(adId, nativeAdTypes).build()
        NativeAdLoader.load(adRequest, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                Log.d(TAG, "onNativeAdLoaded：current thread:" + getCurrentThreadName())
                runOnUiThread(Runnable runOnUiThread@{
                    mBnLoad?.setEnabled(true)
                    if (isDestroyed) {
                        nativeAd.destroy()
                        return@runOnUiThread
                    }
                    mNativeAd = nativeAd
                    UIMessageAppend(mTvShowLog, "onNativeAdLoaded")

                    mNativeAd?.adEventCallback = mAdEventCallback

                    val adView = renderNativeAdView(nativeAd)
                    mAdContainerView?.removeAllViews()
                    mAdContainerView?.addView(adView)
                })
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                val msg = "errorCode=" + error.code + ";errorMsg=" + error.message
                Log.d(TAG, "onAdFailedToLoad:" + msg)
                runOnUiThread(Runnable {
                    mBnLoad?.setEnabled(true)
                    UIMessageAppend(mTvShowLog, "onAdFailedToLoad")
                    UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, msg))
                })
            }
        })
    }

    private val mAdEventCallback: NativeAdEventCallback = object : NativeAdEventCallback {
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


    override fun onClick(v: View) {
        when (v.id) {
            R.id.tv_load -> loadAd()
            R.id.tv_clear_log -> clearLog()
        }
    }

    private fun doCloseAd() {
        mAdContainerView?.removeAllViews()
        mNativeAd?.destroy()
    }

    /**
     * 自渲染广告
     *
     * @return
     */
    private fun renderNativeAdView(bean: NativeAd): NativeAdView {
        val adView =
            layoutInflater.inflate(R.layout.admob_native_custom_ad_view, null) as NativeAdView
        val tvAdvertiser = adView.findViewById<View>(R.id.ad_advertiser) as TextView
        val ivIcon = adView.findViewById<View>(R.id.iv_ad_icon) as ImageView
        val tvTitle = adView.findViewById<View>(R.id.tv_ad_title) as TextView
        val tvDescription = adView.findViewById<View>(R.id.tv_ad_desc) as TextView
        val bnCallToAction = adView.findViewById<View>(R.id.ad_call_to_action) as Button
        val ivClose = adView.findViewById<View>(R.id.ad_close) as ImageView
        val mediaView = adView.findViewById<View>(R.id.iv_image) as MediaView
        adView.headlineView = tvTitle
        adView.bodyView = tvDescription
        adView.iconView = ivIcon
//        adView.setImageView(ivMainImg);
        adView.callToActionView = bnCallToAction
        adView.advertiserView = tvAdvertiser
//        adView.mediaView = ivMainImg

        tvTitle.text = bean.headline
        tvDescription.text = bean.body
        bnCallToAction.text = bean.callToAction
        tvAdvertiser.text = bean.advertiser
        mediaView.mediaContent = bean.mediaContent

//        List<NativeAd.Image> imageList = bean.getImages();
//        if (imageList != null && imageList.size() > 0) {
//            NativeAd.Image image = imageList.get(0);
//            if (image != null && image.getUri() != null) {
//                Glide.with(this).load(image.getUri()).into(ivMainImg);
//            }
//        }
        if (bean.icon != null && bean.icon?.uri != null) {
            Glide.with(this).load(bean.icon?.uri).into(ivIcon)
        }
        adView.registerNativeAd(bean, mediaView) //这句很重要。如果去掉了，点击就没有反应
        ivClose.setOnClickListener { doCloseAd() }
        return adView
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }

    private fun getAdId(): String {
        return AdConfig.ADMOB_NATIVE_ID
    }

}