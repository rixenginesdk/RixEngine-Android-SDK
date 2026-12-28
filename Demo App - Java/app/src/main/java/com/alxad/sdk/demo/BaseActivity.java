package com.alxad.sdk.demo;

import android.os.Bundle;
import android.os.Looper;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.rixengine.api.AlxAdConstant;
import com.rixengine.api.AlxAdInterface;

import java.util.HashMap;
import java.util.Map;

public class BaseActivity extends AppCompatActivity {

    public final String TAG = BaseActivity.class.getSimpleName();

    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    private void initBackView() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    protected void setActionBar() {
        setSupportActionBar(findViewById(R.id.toolBar));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return super.onSupportNavigateUp();
    }

    public String getCurrentThreadName() {
        return Thread.currentThread().getName();
    }

    public void UIMessageAppend(TextView textView, String msg) {
        if (Looper.getMainLooper() == Looper.myLooper()) {
            textView.append(msg);
            textView.append("\r\n");
        } else {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (textView != null) {
                    textView.append(msg);
                    textView.append("\r\n");
                }
            });
        }
    }

    public void UIMessageUpdate(TextView textView, String msg) {
        if (Looper.getMainLooper() == Looper.myLooper()) {
            textView.append(msg);
        } else {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (textView != null) {
                    textView.setText(msg);
                }
            });
        }
    }

    /**
     * bidding win
     * @param adObj ad object
     */
    protected void biddingWin(AlxAdInterface adObj) {
        if (adObj == null) {
            return;
        }
        Map<String, Object> map = new HashMap<>();
        map.put(AlxAdConstant.KEY.BIDDING_WIN_PRICE, adObj.getPrice());
        adObj.reportBiddingWin(map);
    }


    /**
     * bidding impression
     * @param adObj ad object
     */
    protected void biddingImpression(AlxAdInterface adObj) {
        if (adObj == null) {
            return;
        }
        Map<String, Object> map = new HashMap<>();
        map.put(AlxAdConstant.KEY.BIDDING_WIN_PRICE, adObj.getPrice());
        adObj.reportBiddingImpression(map);
    }

}
