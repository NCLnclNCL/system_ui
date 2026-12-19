package com.coloros.systemui.statusbar.receiver;

import com.coloros.systemui.common.receiver.AbstractReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class SystemPromptReceiver extends AbstractReceiver {
    public static final String ACTION_AUDIO_RECORD_START = "android.media.ACTION_AUDIO_RECORD_START";
    public static final String ACTION_AUDIO_RECORD_STOP = "android.media.ACTION_AUDIO_RECORD_STOP";
    public static final String ACTION_ERROR_CODE = "android.intent.action.ACTION_ERR_CODE";
    public static final String ACTION_HAVE_ERR_CODE = "android.intent.action.ACTION_HAVE_ERR_CODE";
    public static final String ACTION_INCALLSCREEN_STATE_CHANGED = "com.oppo.incallscreen.state";
    public static final String ACTION_STATUS_BAR_RECORDER = "com.oppo.recorder";
    public static final String ACTION_TEST = "oppo.intent.action.HIGHLIGHT_TEST";

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.PHONE_STATE", "android.intent.action.BOOT_COMPLETED", "android.intent.action.USER_SWITCHED", ACTION_INCALLSCREEN_STATE_CHANGED, ACTION_STATUS_BAR_RECORDER, ACTION_AUDIO_RECORD_START, ACTION_AUDIO_RECORD_STOP, ACTION_HAVE_ERR_CODE, ACTION_ERROR_CODE, ACTION_TEST};
    }
}
