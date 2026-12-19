package com.color.compat.preference;

import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.preference.PreferenceWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PreferenceNative {
    private static final String TAG = "PreferenceNative";

    private PreferenceNative() {
    }

    @RequiresApi(api = 26)
    public static void performClick(Preference preference, PreferenceScreen preferenceScreen) {
        try {
            if (VersionUtils.isQ()) {
                PreferenceWrapper.performClick(preference, preferenceScreen);
            } else {
                if (VersionUtils.isO()) {
                    preference.getClass().getMethod("performClick", PreferenceScreen.class).invoke(preference, preferenceScreen);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
