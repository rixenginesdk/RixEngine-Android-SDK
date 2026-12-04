package com.alxad.sdk.demo.topon

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.alxad.sdk.demo.AdConfig
import com.alxad.sdk.demo.BaseActivity
import com.alxad.sdk.demo.R
import com.bumptech.glide.Glide
import com.secmtp.sdk.core.api.ATAdInfo
import com.secmtp.sdk.core.api.AdError
import com.secmtp.sdk.nativead.api.ATNative
import com.secmtp.sdk.nativead.api.ATNativeAdView
import com.secmtp.sdk.nativead.api.ATNativeDislikeListener
import com.secmtp.sdk.nativead.api.ATNativeEventExListener
import com.secmtp.sdk.nativead.api.ATNativeImageView
import com.secmtp.sdk.nativead.api.ATNativeNetworkListener
import com.secmtp.sdk.nativead.api.ATNativePrepareExInfo
import com.secmtp.sdk.nativead.api.ATNativePrepareInfo
import com.secmtp.sdk.nativead.api.NativeAd


class TopOnNativeActivity : BaseActivity(), View.OnClickListener {
    override val TAG = "TopOnNativeActivity"
    private var mBnLoad: View? = null
    private var mTvClearLog: TextView? = null
    private var mTvShowLog: TextView? = null

    private var mStartTime: Long = 0
    private var mATNative: ATNative? = null
    private var mNativeAd: NativeAd? = null
    private var mATNativeAdView: ATNativeAdView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topon_native)
        setActionBar()
        initView()
    }

    private fun initView() {
        mATNativeAdView = findViewById<View?>(R.id.ad_container) as ATNativeAdView?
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
        UIMessageAppend(mTvShowLog,getString(R.string.loading))
        mBnLoad?.isEnabled = false
        mStartTime = System.currentTimeMillis()

        mATNative = ATNative(this, AdConfig.TOPON_NATIVE_ID, object : ATNativeNetworkListener {
            override fun onNativeAdLoaded() {
                Log.i(TAG, "onNativeAdLoaded：" + getCurrentThreadName())
                mBnLoad!!.setEnabled(true)
                UIMessageAppend(mTvShowLog, "onNativeAdLoaded")
                UIMessageAppend(mTvShowLog,
                    getString(
                        R.string.format_load_success,
                        (System.currentTimeMillis() - mStartTime) / 1000
                    )
                )
                showNativeAd()
            }

            override fun onNativeAdLoadFail(adError: AdError) {
                Log.e(TAG, "onNativeAdLoadFail:" + adError.fullErrorInfo)
                mBnLoad?.setEnabled(true)
                UIMessageAppend(mTvShowLog, "onNativeAdLoadFail")
                UIMessageAppend(mTvShowLog, getString(R.string.format_load_failed, adError.getFullErrorInfo()))
            }
        })

        val mAdViewWidth = getResources().displayMetrics.widthPixels
        val mAdViewHeight = mAdViewWidth * 3 / 4
        val localMap: MutableMap<String?, Any?> = HashMap<String?, Any?>()
        localMap["imageWidth"] = mAdViewWidth
        localMap["imageHeight"] = mAdViewHeight
        localMap["nativeType"] = "0"
        mATNative?.setLocalExtra(localMap)

        //load ad
        mATNative?.makeAdRequest()
    }

    private fun showNativeAd() {
        if (mATNative == null) {
            return
        }
        if(mATNative?.checkAdStatus()?.isReady == false){
            return
        }
        val nativeAd:NativeAd = mATNative?.nativeAd ?: return
        mNativeAd?.destory()

        mNativeAd = nativeAd
        mNativeAd?.setNativeEventListener(object : ATNativeEventExListener {
            override fun onDeeplinkCallback(
                atNativeAdView: ATNativeAdView?,
                atAdInfo: ATAdInfo?,
                b: Boolean
            ) {
                Log.i(TAG, "onDeeplinkCallback")
                UIMessageAppend(mTvShowLog, "onDeeplinkCallback")
            }

            override fun onAdActRewardSuccess(p0: ATAdInfo?) {
                Log.i(TAG, "onAdActRewardSuccess")
                UIMessageAppend(mTvShowLog, "onAdActRewardSuccess")
            }

            override fun onAdActReward(p0: ATAdInfo?, p1: Int) {
                Log.i(TAG, "onAdActReward")
                UIMessageAppend(mTvShowLog, "onAdActReward")
            }

            override fun onAdImpressed(atNativeAdView: ATNativeAdView?, atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onAdImpressed")
                UIMessageAppend(mTvShowLog, "onAdImpressed")
            }

            override fun onAdClicked(atNativeAdView: ATNativeAdView?, atAdInfo: ATAdInfo?) {
                Log.i(TAG, "onAdClicked")
                UIMessageAppend(mTvShowLog, "onAdClicked")
            }

            override fun onAdVideoStart(atNativeAdView: ATNativeAdView?) {
                Log.i(TAG, "onAdVideoStart")
                UIMessageAppend(mTvShowLog, "onAdVideoStart")
            }

            override fun onAdVideoEnd(atNativeAdView: ATNativeAdView?) {
                Log.i(TAG, "onAdVideoEnd")
                UIMessageAppend(mTvShowLog, "onAdVideoEnd")
            }

            override fun onAdVideoProgress(atNativeAdView: ATNativeAdView?, i: Int) {
                Log.i(TAG, "onAdVideoProgress:" + i)
            }
        })

        mNativeAd?.setDislikeCallbackListener(object : ATNativeDislikeListener() {
            override fun onAdCloseButtonClick(view: ATNativeAdView?, entity: ATAdInfo?) {
                Log.i(TAG, "native ad onAdCloseButtonClick")
                UIMessageAppend(mTvShowLog, "onAdCloseButtonClick")
                //在这里开发者可实现广告View的移除操作
                mATNativeAdView?.removeAllViews()
                mNativeAd?.destory()
            }
        })

        mATNativeAdView?.removeAllViews()
        var nativePrepareInfo: ATNativePrepareInfo? = null

        if (mNativeAd?.isNativeExpress != true) {
            Log.d(TAG, "native self render")
            //自渲染 (如果也需要支持自渲染广告可参考自渲染广告集成方式)
            try {
                val view = layoutInflater.inflate(R.layout.topon_native_custom_ad_view, null)
                nativePrepareInfo = renderNativeAdView(mNativeAd!!, view)
                mNativeAd!!.renderAdContainer(mATNativeAdView, view)
            } catch (e: Exception) {
                Log.e(TAG, "error:${e.message}")
            }
        } else {
            Log.d(TAG, "native express")
            //模板渲染 (模版渲染只需要实现这步即可)
            mNativeAd?.renderAdContainer(mATNativeAdView, null)
        }
        mNativeAd?.prepare(mATNativeAdView, nativePrepareInfo)
        
    }

    /**
     * 自渲染广告
     *
     * @return
     */
    @Throws(java.lang.Exception::class)
    private fun renderNativeAdView(bean: NativeAd, view: View): ATNativePrepareInfo {
        if (mATNativeAdView != null) {
            mATNativeAdView?.removeAllViews()
            mATNativeAdView?.addView(view)
        }

        val titleView = view.findViewById<View?>(R.id.native_title) as TextView
        val descView = view.findViewById<View?>(R.id.native_description) as TextView
        val adFromView = view.findViewById<View?>(R.id.native_source) as TextView
        val iconView = view.findViewById<View?>(R.id.native_icon) as ImageView
        //        ImageView imageView = (ImageView) view.findViewById(R.id.native_image);
        val logoView = view.findViewById<View?>(R.id.native_logo) as ImageView
        val callToActionView = view.findViewById<View?>(R.id.ad_call_to_action) as Button
        val closeView = view.findViewById<View?>(R.id.native_close) as ImageView?
        val contentArea = view.findViewById<View?>(R.id.native_media) as FrameLayout

        val nativePrepareInfo = ATNativePrepareInfo()
        val adMaterial = bean.getAdMaterial()

        val clickViewList: MutableList<View?> = ArrayList<View?>() //click views

        // title
        val title = adMaterial.getTitle()
        if (!TextUtils.isEmpty(title)) {
            titleView.setText(title)
            nativePrepareInfo.setTitleView(titleView) //bind title
            clickViewList.add(titleView)
            titleView.setVisibility(View.VISIBLE)
        } else {
            titleView.setVisibility(View.GONE)
        }

        val descriptionText = adMaterial.getDescriptionText()
        if (!TextUtils.isEmpty(descriptionText)) {
            // desc
            descView.setText(descriptionText)
            nativePrepareInfo.setDescView(descView) //bind desc
            clickViewList.add(descView)
            descView.setVisibility(View.VISIBLE)
        } else {
            descView.setVisibility(View.GONE)
        }

        val iconUrl = adMaterial.getIconImageUrl()
        if (!TextUtils.isEmpty(descriptionText)) {
            Glide.with(this).load(iconUrl).into(iconView)
            nativePrepareInfo.setDescView(iconView)
            clickViewList.add(iconView)
            iconView.setVisibility(View.VISIBLE)
        } else {
            iconView.setVisibility(View.GONE)
        }

        val adFrom = adMaterial.getAdFrom()
        // ad from
        if (!TextUtils.isEmpty(adFrom)) {
            adFromView.setText(adFrom)
            adFromView.setVisibility(View.VISIBLE)
        } else {
            adFromView.setVisibility(View.GONE)
        }
        nativePrepareInfo.setAdFromView(adFromView) //bind ad from

        // cta button
        val callToActionText = adMaterial.getCallToActionText()
        if (!TextUtils.isEmpty(callToActionText)) {
            callToActionView.setText(callToActionText)
            nativePrepareInfo.setCtaView(callToActionView) //bind cta button
            clickViewList.add(callToActionView)
            callToActionView.setVisibility(View.VISIBLE)
        } else {
            callToActionView.setVisibility(View.GONE)
        }

        // media view
        val mediaView = adMaterial.getAdMediaView()

        val mainImageParam = RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        contentArea.removeAllViews()

        if (mediaView != null) {
            if (mediaView.getParent() != null) {
                (mediaView.getParent() as ViewGroup).removeView(mediaView)
            }
            //            mainImageParam.gravity = Gravity.CENTER;
            mediaView.setLayoutParams(mainImageParam)
            contentArea.addView(mediaView, mainImageParam)
            clickViewList.add(mediaView)
            contentArea.setVisibility(View.VISIBLE)
        } else if (!TextUtils.isEmpty(adMaterial.getMainImageUrl())) {
            val imageView = ATNativeImageView(this)
            imageView.setImage(adMaterial.getMainImageUrl())
            imageView.setLayoutParams(mainImageParam)
            contentArea.addView(imageView, mainImageParam)

            nativePrepareInfo.setMainImageView(imageView) //bind main image
            clickViewList.add(imageView)
            contentArea.setVisibility(View.VISIBLE)
        } else {
            contentArea.removeAllViews()
            contentArea.setVisibility(View.GONE)
        }

        //Ad Logo
        val adChoiceIconUrl = adMaterial.getAdChoiceIconUrl()
        val adLogoBitmap = adMaterial.getAdLogo()
        if (!TextUtils.isEmpty(adChoiceIconUrl)) {
            Glide.with(this).load(adChoiceIconUrl).into(logoView)
            nativePrepareInfo.setAdLogoView(logoView) //bind ad choice
            logoView.setVisibility(View.VISIBLE)
        } else if (adLogoBitmap != null) {
            logoView.setImageBitmap(adLogoBitmap)
            logoView.setVisibility(View.VISIBLE)
        } else {
            logoView.setImageBitmap(null)
            logoView.setVisibility(View.GONE)
        }

        nativePrepareInfo.setCloseView(closeView)

        nativePrepareInfo.setClickViewList(clickViewList) //bind click view list

        if (nativePrepareInfo is ATNativePrepareExInfo) {
            val creativeClickViewList: MutableList<View?> = ArrayList<View?>() //click views
            creativeClickViewList.add(callToActionView)
            nativePrepareInfo.setCreativeClickViewList(creativeClickViewList) //bind custom view list
        }
        return nativePrepareInfo
    }

    fun dip2px(dipValue: Float): Int {
        val scale = this.resources.displayMetrics.density
        return (dipValue * scale + 0.5f).toInt()
    }

    private fun clearLog() {
        mTvShowLog?.text = ""
    }
}