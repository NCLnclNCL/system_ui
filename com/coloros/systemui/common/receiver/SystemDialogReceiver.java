package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class SystemDialogReceiver extends AbstractReceiver {
    public static final String EXTRA_REASON = "reason";
    public static final String REASON_ASSIST = "assist";
    public static final String REASON_CALL = "call";
    public static final String REASON_HOME_KEY = "homekey";
    public static final String REASON_RECENT_APPS = "recentapps";
    public static final String REASON_VOICEINTERACTION = "voiceinteraction";
    private static volatile SystemDialogReceiver sInstance;

    public static SystemDialogReceiver getInstance() {
        if (sInstance == null) {
            synchronized (SystemDialogReceiver.class) {
                if (sInstance == null) {
                    sInstance = new SystemDialogReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.CLOSE_SYSTEM_DIALOGS"};
    }
}
