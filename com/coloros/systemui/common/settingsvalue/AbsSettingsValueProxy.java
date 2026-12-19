package com.coloros.systemui.common.settingsvalue;

import android.content.Context;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbsSettingsValueProxy {
    public static final int INVALID_SETTINGS_VALUE = -1;
    protected final String TAG = getClass().getSimpleName();

    protected abstract void checkValidity(Context context);

    protected static int getSecureIntValue(Context context, String str, int i) {
        return MultiUserContentHelper.getSecureIntValue(context, str, i, -2);
    }

    protected static int getSecureIntValue(Context context, String str, int i, int i2) {
        return MultiUserContentHelper.getSecureIntValue(context, str, i, i2);
    }

    protected static void setSecureIntValue(Context context, String str, int i) {
        MultiUserContentHelper.setSecureIntValue(context, str, i, -2);
    }

    protected static void setSecureIntValue(Context context, String str, int i, int i2) {
        MultiUserContentHelper.setSecureIntValue(context, str, i, i2);
    }

    protected static String getSecureStringValue(Context context, String str) {
        return MultiUserContentHelper.getSecureStringValue(context, str, -2);
    }

    protected static String getSecureStringValue(Context context, String str, int i) {
        return MultiUserContentHelper.getSecureStringValue(context, str, i);
    }

    protected static void setSecureStringValue(Context context, String str, String str2) {
        MultiUserContentHelper.setSecureStringValue(context, str, str2, -2);
    }

    protected static void setSecureStringValue(Context context, String str, String str2, int i) {
        MultiUserContentHelper.setSecureStringValue(context, str, str2, i);
    }

    protected static int getSystemIntValue(Context context, String str, int i) {
        return MultiUserContentHelper.getSystemIntValue(context, str, i, -2);
    }

    protected static int getSystemIntValue(Context context, String str, int i, int i2) {
        return MultiUserContentHelper.getSystemIntValue(context, str, i, i2);
    }

    protected static void setSystemIntValue(Context context, String str, int i) {
        MultiUserContentHelper.setSystemIntValue(context, str, i, -2);
    }

    protected static void setSystemIntValue(Context context, String str, int i, int i2) {
        MultiUserContentHelper.setSystemIntValue(context, str, i, i2);
    }

    protected static String getSystemStringValue(Context context, String str) {
        return MultiUserContentHelper.getSystemStringValue(context, str, -2);
    }

    protected static String getSystemStringValue(Context context, String str, int i) {
        return MultiUserContentHelper.getSystemStringValue(context, str, i);
    }

    protected static void setSystemStringValue(Context context, String str, String str2) {
        MultiUserContentHelper.setSystemStringValue(context, str, str2);
    }

    protected static void setSystemStringValue(Context context, String str, String str2, int i) {
        MultiUserContentHelper.setSystemStringValue(context, str, str2, i);
    }

    protected static int getGlobalIntValue(Context context, String str, int i) {
        return MultiUserContentHelper.getGlobalIntValue(context, str, i);
    }

    protected static void setGlobalIntValue(Context context, String str, int i) {
        MultiUserContentHelper.setGlobalIntValue(context, str, i);
    }
}
