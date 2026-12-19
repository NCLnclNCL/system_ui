package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenStateReceiver extends AbstractReceiver {
    private static volatile ScreenStateReceiver sInstance;

    private ScreenStateReceiver() {
    }

    public static ScreenStateReceiver getInstance() {
        if (sInstance == null) {
            synchronized (ScreenStateReceiver.class) {
                if (sInstance == null) {
                    sInstance = new ScreenStateReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.SCREEN_OFF", "android.intent.action.SCREEN_ON"};
    }
}
