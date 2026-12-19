package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class UserNotifier {
    public static final String PREFERENCE_ONSCREEN_FINGERPRINT = "prefs_onscreen_fingerprint";
    private static final String TAG = "UserNotifier";
    private static UserNotifier sInstance;

    public static UserNotifier getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new UserNotifier(context);
        }
        return sInstance;
    }

    public UserNotifier(Context context) {
        context.getSharedPreferences(PREFERENCE_ONSCREEN_FINGERPRINT, 0);
    }
}
