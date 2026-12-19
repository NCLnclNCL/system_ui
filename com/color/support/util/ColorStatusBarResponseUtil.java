package com.color.support.util;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

/* JADX INFO: loaded from: classes2.dex */
public class ColorStatusBarResponseUtil {
    private final String TAG = "ColorStatusBarResponseUtil";
    private Activity mActivity;
    private boolean mIsRegistered;
    private StatusBarClickListener mStatusBarClickListener;
    private BroadcastReceiver myReceiver;

    public interface StatusBarClickListener {
        void onStatusBarClicked();
    }

    public ColorStatusBarResponseUtil(Activity activity) {
        this.mActivity = activity;
    }

    public void onResume() {
        initReceiver();
    }

    private void initReceiver() {
        if (this.mIsRegistered) {
            return;
        }
        this.myReceiver = new BroadcastReceiver() { // from class: com.color.support.util.ColorStatusBarResponseUtil.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                ColorLog.i("ColorStatusBarResponseUtil", "The broadcast receiever was registered successfully and receives the broadcast");
                if (ColorStatusBarResponseUtil.this.mStatusBarClickListener != null) {
                    ColorStatusBarResponseUtil.this.mStatusBarClickListener.onStatusBarClicked();
                    ColorLog.i("ColorStatusBarResponseUtil", "onStatusBarClicked is called at time :" + System.currentTimeMillis());
                }
            }
        };
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.color.clicktop");
        this.mIsRegistered = true;
        this.mActivity.registerReceiver(this.myReceiver, intentFilter);
    }

    public void onPause() {
        if (this.mIsRegistered) {
            this.mIsRegistered = false;
            this.mActivity.unregisterReceiver(this.myReceiver);
        }
    }

    public void setStatusBarClickListener(StatusBarClickListener statusBarClickListener) {
        this.mStatusBarClickListener = statusBarClickListener;
    }
}
