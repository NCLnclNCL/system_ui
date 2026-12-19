package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class WifiApStateReceiver extends AbstractReceiver {
    private static volatile WifiApStateReceiver sInstance;

    private WifiApStateReceiver() {
    }

    public static WifiApStateReceiver getInstance() {
        if (sInstance == null) {
            synchronized (WifiApStateReceiver.class) {
                if (sInstance == null) {
                    sInstance = new WifiApStateReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.net.wifi.WIFI_AP_STATE_CHANGED"};
    }
}
