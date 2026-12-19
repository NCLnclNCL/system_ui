package com.coloros.systemui.stackdivider.util;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes2.dex */
public class StackDividerSharedPreferenceHelper {
    private static final String COLOR_PREFERENCE = "com.coloros.systemui.stackdivider";
    private static StackDividerSharedPreferenceHelper sINSTANCE;
    private Context mContex;
    private SharedPreferences mSharedPreference;

    private StackDividerSharedPreferenceHelper(Context context) {
        this.mContex = context.getApplicationContext();
        this.mSharedPreference = context.getSharedPreferences(COLOR_PREFERENCE, 0);
    }

    public static StackDividerSharedPreferenceHelper getInstance(Context context) {
        if (sINSTANCE == null) {
            sINSTANCE = new StackDividerSharedPreferenceHelper(context);
        }
        return sINSTANCE;
    }

    public long getLongPref(String str, long j) {
        return this.mSharedPreference.getLong(str, j);
    }

    public void putLongPref(String str, long j) {
        this.mSharedPreference.edit().putLong(str, j).apply();
    }

    public boolean getBooleanPref(String str, boolean z) {
        return this.mSharedPreference.getBoolean(str, z);
    }

    public void putBooleanPref(String str, boolean z) {
        this.mSharedPreference.edit().putBoolean(str, z).apply();
    }

    public void putIntPref(String str, int i) {
        this.mSharedPreference.edit().putInt(str, i).apply();
    }

    public int getIntPref(String str, int i) {
        return this.mSharedPreference.getInt(str, i);
    }
}
