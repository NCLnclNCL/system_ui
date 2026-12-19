package com.coloros.systemui.stackdivider.observer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import com.coloros.systemui.stackdivider.SplitToggleHelper;

/* JADX INFO: loaded from: classes2.dex */
public class EnterpriseSplitScreenObserver extends BroadcastReceiver {
    private final String DISABLE_SPLITSCREEN_ACTION = "enterprise.intent.action.DISABLE_SPLITSCREEN";
    private Context mContext;

    public EnterpriseSplitScreenObserver(Context context) {
        this.mContext = context;
        if (this.mContext != null) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("enterprise.intent.action.DISABLE_SPLITSCREEN");
            this.mContext.registerReceiver(this, intentFilter);
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        boolean booleanExtra = intent.getBooleanExtra("disableStatus", false);
        SplitToggleHelper splitToggleHelper = SplitToggleHelper.getInstance();
        if (booleanExtra && splitToggleHelper != null && splitToggleHelper.isSplittingScreen()) {
            splitToggleHelper.exitSplitScreenMode(100);
        }
    }
}
