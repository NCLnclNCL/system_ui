package com.color.compat.net.wifi;

import android.net.wifi.WifiEnterpriseConfig;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.wifi.WifiEnterpriseConfigWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class WifiEnterpriseConfigNative {
    private static final String TAG = "WifiEnterpriseConfigNative";

    private WifiEnterpriseConfigNative() {
    }

    @RequiresApi(api = 29)
    public static void setSimNum(WifiEnterpriseConfig wifiEnterpriseConfig, int i) {
        try {
            if (VersionUtils.isQ()) {
                WifiEnterpriseConfigWrapper.setSimNum(wifiEnterpriseConfig, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static String getSimNum(WifiEnterpriseConfig wifiEnterpriseConfig) {
        try {
            if (VersionUtils.isQ()) {
                return WifiEnterpriseConfigWrapper.getSimNum(wifiEnterpriseConfig);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }
}
