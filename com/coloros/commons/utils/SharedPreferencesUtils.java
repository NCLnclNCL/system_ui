package com.coloros.commons.utils;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes2.dex */
public class SharedPreferencesUtils {
    public static String getString(Context context, String str, String str2) {
        return getString(context, str, str2, null);
    }

    public static String getString(Context context, String str, String str2, String str3) {
        ParamCheckUtils.checkNotNull(context);
        ParamCheckUtils.checkNotNull(str);
        ParamCheckUtils.checkNotNull(str2);
        return context.getSharedPreferences(str, 0).getString(str2, str3);
    }

    public static void putString(Context context, String str, String str2, String str3) {
        ParamCheckUtils.checkNotNull(context);
        ParamCheckUtils.checkNotNull(str);
        ParamCheckUtils.checkNotNull(str2);
        ParamCheckUtils.checkNotNull(str3);
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(str, 0).edit();
        editorEdit.putString(str2, str3);
        editorEdit.apply();
    }
}
