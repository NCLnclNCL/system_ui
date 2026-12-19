package com.coloros.common.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class PackageDataClearedReceiver extends BroadcastReceiver {
    private static final String TAG = "PackageDataClearedReceiver";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Uri data;
        String action = intent.getAction();
        Log.i(TAG, "receive action: " + action);
        if (!"android.intent.action.PACKAGE_DATA_CLEARED".equals(action) || (data = intent.getData()) == null) {
            return;
        }
        String schemeSpecificPart = data.getSchemeSpecificPart();
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "ACTION_PACKAGE_DATA_CLEARED packageName:" + schemeSpecificPart);
        if (schemeSpecificPart.equals("com.coloros.alarmclock")) {
            Intent intent2 = new Intent("android.intent.action.ALARM_CHANGED");
            intent2.putExtra("alarmSet", false);
            context.sendStickyBroadcast(intent2);
        }
    }
}
