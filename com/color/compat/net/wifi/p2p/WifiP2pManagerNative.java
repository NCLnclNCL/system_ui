package com.color.compat.net.wifi.p2p;

import android.net.wifi.p2p.WifiP2pManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.wifi.p2p.WifiP2pGroupListWrapper;
import com.color.inner.net.wifi.p2p.WifiP2pManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class WifiP2pManagerNative {
    private static final String TAG = "WifiP2pManagerNative";

    public interface ActionListenerNative {
        @RequiresApi(api = 29)
        void onFailure(int i);

        @RequiresApi(api = 29)
        void onSuccess();
    }

    public interface PersistentGroupInfoListenerNative {
        @RequiresApi(api = 29)
        void onPersistentGroupInfoAvailable(WifiP2pGroupListNative wifiP2pGroupListNative);
    }

    private WifiP2pManagerNative() {
    }

    @RequiresApi(api = 29)
    public static void requestPersistentGroupInfo(WifiP2pManager wifiP2pManager, WifiP2pManager.Channel channel, final PersistentGroupInfoListenerNative persistentGroupInfoListenerNative) {
        try {
            if (VersionUtils.isQ()) {
                WifiP2pManagerWrapper.requestPersistentGroupInfo(wifiP2pManager, channel, persistentGroupInfoListenerNative != null ? new WifiP2pManagerWrapper.PersistentGroupInfoListenerWrapper() { // from class: com.color.compat.net.wifi.p2p.WifiP2pManagerNative.1
                    public void onPersistentGroupInfoAvailable(WifiP2pGroupListWrapper wifiP2pGroupListWrapper) {
                        persistentGroupInfoListenerNative.onPersistentGroupInfoAvailable(new WifiP2pGroupListNative(wifiP2pGroupListWrapper));
                    }
                } : null);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void deletePersistentGroup(WifiP2pManager wifiP2pManager, WifiP2pManager.Channel channel, int i, final ActionListenerNative actionListenerNative) {
        try {
            if (VersionUtils.isQ()) {
                WifiP2pManagerWrapper.deletePersistentGroup(wifiP2pManager, channel, i, actionListenerNative != null ? new WifiP2pManagerWrapper.ActionListenerWrapper() { // from class: com.color.compat.net.wifi.p2p.WifiP2pManagerNative.2
                    public void onSuccess() {
                        actionListenerNative.onSuccess();
                    }

                    public void onFailure(int i2) {
                        actionListenerNative.onFailure(i2);
                    }
                } : null);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
