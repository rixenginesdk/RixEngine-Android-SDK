package com.alxad.sdk.demo

import android.os.Bundle
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.rixengine.api.AlxAdConstant
import com.rixengine.api.AlxAdInterface

open class BaseActivity : AppCompatActivity() {

    open val TAG: String = BaseActivity::class.java.getSimpleName()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    private fun initBackView() {
        val actionBar = getSupportActionBar()
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
        }
    }

    protected fun setActionBar() {
        setSupportActionBar(findViewById<Toolbar?>(R.id.toolBar))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return super.onSupportNavigateUp()
    }

    fun getCurrentThreadName():String{
        return Thread.currentThread().name
    }

    fun UIMessageAppend(textView: TextView?, msg: String?) {
        if (Looper.getMainLooper() == Looper.myLooper()) {
            textView?.append(msg)
            textView?.append("\r\n")
        } else {
            runOnUiThread(Runnable runOnUiThread@{
                if (isFinishing || isDestroyed) {
                    return@runOnUiThread
                }
                textView?.append(msg)
                textView?.append("\r\n")
            })
        }
    }

    fun UIMessageUpdate(textView: TextView?, msg: String?) {
        if (Looper.getMainLooper() == Looper.myLooper()) {
            textView?.append(msg)
        } else {
            runOnUiThread(Runnable runOnUiThread@{
                if (isFinishing || isDestroyed) {
                    return@runOnUiThread
                }
                textView?.text = msg
            })
        }
    }

    /**
     * bidding win
     * @param adObj ad object
     */
    protected fun biddingWin(adObj: AlxAdInterface?) {
        adObj?.let {
            val map: MutableMap<String?, Any?> = HashMap<String?, Any?>()
            map[AlxAdConstant.KEY.BIDDING_WIN_PRICE] = it.price
            it.reportBiddingWin(map)
        }
    }


    /**
     * bidding impression
     * @param adObj ad object
     */
    protected fun biddingImpression(adObj: AlxAdInterface?) {
        adObj?.let {
            val map: MutableMap<String?, Any?> = HashMap<String?, Any?>()
            map[AlxAdConstant.KEY.BIDDING_WIN_PRICE] = it.price
            it.reportBiddingImpression(map)
        }
    }

}