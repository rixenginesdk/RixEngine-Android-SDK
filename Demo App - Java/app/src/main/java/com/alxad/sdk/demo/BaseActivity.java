package com.alxad.sdk.demo;

import android.os.Bundle;
import android.os.Looper;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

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

}
