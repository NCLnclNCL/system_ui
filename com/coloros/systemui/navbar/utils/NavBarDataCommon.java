package com.coloros.systemui.navbar.utils;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarDataCommon {
    private static final String PREFERENCE_BACKUP = "preference_backup";

    public static void setInt(Context context, String str, int i) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(PREFERENCE_BACKUP, 0).edit();
        editorEdit.putInt(str, i);
        editorEdit.apply();
    }

    public static int getInt(Context context, String str, int i) {
        return context.getSharedPreferences(PREFERENCE_BACKUP, 0).getInt(str, i);
    }
}
