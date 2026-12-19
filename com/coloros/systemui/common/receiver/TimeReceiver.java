package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class TimeReceiver extends AbstractReceiver {
    private static volatile TimeReceiver sInstance;

    private TimeReceiver() {
    }

    public static TimeReceiver getInstance() {
        if (sInstance == null) {
            synchronized (TimeReceiver.class) {
                if (sInstance == null) {
                    sInstance = new TimeReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.TIME_TICK", "android.intent.action.TIME_SET", "android.intent.action.TIMEZONE_CHANGED"};
    }
}
