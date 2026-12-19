package com.coloros.systemui.notification.usb;

import android.app.OppoActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.provider.Settings;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class Utils {
    private static final String PERSIST_SYS_USB_ONLY_CHARGE_SUPPORT_STRING = "1";
    private static final String TAG = "UsbSelection_Utils";

    public static boolean isDeviceProvisioned(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), "device_provisioned", 0) != 0;
    }

    public static boolean isCTSVersion() {
        return SystemProperties.getBoolean("persist.oppo.ctsversion", false);
    }

    public static String getCurrentTopActivityNameInActivityStack(Context context) {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "RemoteException" + e.getMessage());
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getClassName() : "";
    }

    public static boolean isOptionDisabled(Context context) {
        if (context != null && context.getPackageManager().hasSystemFeature(UsbService.OPPO_BUSINESS_CUSTOM_SUPPORT_STRING)) {
            return "1".equals(SystemProperties.get("persist.sys.usb.only_charge", "0"));
        }
        return false;
    }
}
