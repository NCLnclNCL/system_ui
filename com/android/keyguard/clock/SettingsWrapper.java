package com.android.keyguard.clock;

import android.content.ContentResolver;
import android.provider.Settings;

/* JADX INFO: loaded from: classes.dex */
public class SettingsWrapper {
    private static final String CUSTOM_CLOCK_FACE = "lock_screen_custom_clock_face";
    private static final String DOCKED_CLOCK_FACE = "docked_clock_face";
    private ContentResolver mContentResolver;

    public SettingsWrapper(ContentResolver contentResolver) {
        this.mContentResolver = contentResolver;
    }

    public String getLockScreenCustomClockFace(int i) {
        return Settings.Secure.getStringForUser(this.mContentResolver, CUSTOM_CLOCK_FACE, i);
    }

    public String getDockedClockFace(int i) {
        return Settings.Secure.getStringForUser(this.mContentResolver, DOCKED_CLOCK_FACE, i);
    }
}
