package com.coloros.systemui.notification.usb;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemProperties;
import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class UsbstartReceiver extends BroadcastReceiver {
    private static final boolean DBG = SystemProperties.getBoolean("persist.sys.assert.panic", true);
    private static final ComponentName SERVER_COMPONENT = new ComponentName("com.android.systemui", "com.coloros.systemui.notification.usb.UsbService");
    private static final String TAG = "UsbStartReceiver";
    private Context mContext;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        this.mContext = context;
        Intent intent2 = new Intent();
        intent2.setComponent(SERVER_COMPONENT);
        Log.v(TAG, "receive: " + intent);
        NotificationFeatureOption.loadFeatureOption(context);
        String action = intent.getAction();
        if ("android.intent.action.BOOT_COMPLETED".equals(action)) {
            return;
        }
        if ("android.hardware.usb.action.USB_STATE".equals(action)) {
            handleUsbStateChange(context, intent, intent2);
        } else if ("android.intent.action.ACTION_POWER_DISCONNECTED".equals(action)) {
            context.stopService(intent2);
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(UsbService.USB_SELECTION_PREFS, 0).edit();
            editorEdit.putBoolean("hasShow", false);
            editorEdit.apply();
        }
    }

    private void handleUsbStateChange(Context context, Intent intent, Intent intent2) {
        boolean booleanExtra = intent.getBooleanExtra("connected", false);
        boolean booleanExtra2 = intent.getBooleanExtra("configured", false);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "USB_STATE, connected:" + booleanExtra + ", configured:" + booleanExtra2);
        if (booleanExtra2) {
            context.startService(intent2);
        } else {
            if (booleanExtra) {
                return;
            }
            context.stopService(intent2);
        }
    }
}
