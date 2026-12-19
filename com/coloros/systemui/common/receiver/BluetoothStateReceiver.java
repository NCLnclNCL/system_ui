package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothStateReceiver extends AbstractReceiver {
    private static volatile BluetoothStateReceiver sInstance;

    private BluetoothStateReceiver() {
    }

    public static BluetoothStateReceiver getInstance() {
        if (sInstance == null) {
            synchronized (BluetoothStateReceiver.class) {
                if (sInstance == null) {
                    sInstance = new BluetoothStateReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.bluetooth.adapter.action.STATE_CHANGED"};
    }
}
