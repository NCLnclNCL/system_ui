package com.coloros.systemui.notification.envelope.proxy;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int ENVELOPE_ASSISTANT_DISABLE = 0;
    public static final int ENVELOPE_ASSISTANT_ENABLE = 1;
    public static final int ENVELOPE_AUTO_OPEN_DISABLE = 0;
    public static final int ENVELOPE_AUTO_OPEN_ENABLE = 1;
    private static final int ENVELOPE_COUNT_CHANGED_NEW = 1;
    private static final int ENVELOPE_COUNT_CHANGED_OLD = 0;
    public static final int ENVELOPE_COUNT_DEFAULT = 0;
    public static final int ENVELOPE_NOTICE_SOUND_DISABLE = 0;
    public static final int ENVELOPE_NOTICE_SOUND_ENABLE = 1;
    public static final String KEY_ENVELOPE_ASSISTANT_ENABLE = "envelope_assistant_enable";
    public static final String KEY_ENVELOPE_AUTO_OPEN_ENABLE = "envelope_auto_open";
    public static final String KEY_ENVELOPE_COUNT = "key_envelope_count";
    public static final String KEY_ENVELOPE_COUNT_CHANGED = "envelope_count_changed";
    public static final String KEY_ENVELOPE_NOTICE_SOUND_ENABLE = "envelope_notice_sound_enable";

    public static int getEnvelopeCount(Context context) {
        return getSecureIntValue(context, KEY_ENVELOPE_COUNT, 0);
    }

    public static void setEnvelopeCount(Context context, int i) {
        setSecureIntValue(context, KEY_ENVELOPE_COUNT, i);
    }

    public static int getEnvelopeAssistantEnable(Context context) {
        return getSecureIntValue(context, KEY_ENVELOPE_ASSISTANT_ENABLE, 1);
    }

    public static void setEnvelopeAssistantEnable(Context context, int i) {
        setSecureIntValue(context, KEY_ENVELOPE_ASSISTANT_ENABLE, i);
    }

    public static int getEnvelopeNoticeSoundEnable(Context context) {
        return getSecureIntValue(context, KEY_ENVELOPE_NOTICE_SOUND_ENABLE, 1);
    }

    public static void setEnvelopeNoticeSoundEnable(Context context, int i) {
        setSecureIntValue(context, KEY_ENVELOPE_NOTICE_SOUND_ENABLE, i);
    }

    public static int getEnvelopeAutoOpenEnable(Context context) {
        return getSecureIntValue(context, KEY_ENVELOPE_AUTO_OPEN_ENABLE, 0);
    }

    public static void setEnvelopeAutoOpenEnable(Context context, int i) {
        setSecureIntValue(context, KEY_ENVELOPE_AUTO_OPEN_ENABLE, i);
    }

    public static void notifyEnvelopeCountChanged(Context context) {
        setSecureIntValue(context, KEY_ENVELOPE_COUNT_CHANGED, getSecureIntValue(context, KEY_ENVELOPE_COUNT_CHANGED, 0) == 0 ? 1 : 0);
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getEnvelopeAssistantEnable(context) == -1) {
            setEnvelopeAssistantEnable(context, 1);
        }
    }
}
