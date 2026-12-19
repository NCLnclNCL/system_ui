package com.color.compat.net.wifi.p2p;

import android.net.wifi.p2p.WifiP2pGroup;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.wifi.p2p.WifiP2pGroupWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class WifiP2pGroupNative {
    private static final String TAG = "WifiP2pGroupNative";

    private WifiP2pGroupNative() {
    }

    @RequiresApi(api = 29)
    public static int getNetworkId(WifiP2pGroup wifiP2pGroup) {
        try {
            if (VersionUtils.isQ()) {
                return WifiP2pGroupWrapper.getNetworkId(wifiP2pGroup);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
