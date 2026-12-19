package com.color.compat.net.wifi.p2p;

import android.net.wifi.p2p.WifiP2pGroup;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.wifi.p2p.WifiP2pGroupListWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.Collection;

/* JADX INFO: loaded from: classes2.dex */
public class WifiP2pGroupListNative {
    private static final String TAG = "WifiP2pGroupListNative";
    private WifiP2pGroupListWrapper mWifiP2pGroupListWrapper;

    @RequiresApi(api = 29)
    public WifiP2pGroupListNative(WifiP2pGroupListWrapper wifiP2pGroupListWrapper) {
        this.mWifiP2pGroupListWrapper = wifiP2pGroupListWrapper;
    }

    @RequiresApi(api = 29)
    public Collection<WifiP2pGroup> getGroupList() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mWifiP2pGroupListWrapper == null) {
                    return null;
                }
                return this.mWifiP2pGroupListWrapper.getGroupList();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
