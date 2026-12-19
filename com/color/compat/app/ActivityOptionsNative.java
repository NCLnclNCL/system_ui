package com.color.compat.app;

import android.app.ActivityOptions;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.ActivityOptionsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ActivityOptionsNative {
    private static final String TAG = "ActivityOptionsNative";

    private ActivityOptionsNative() {
    }

    @RequiresApi(api = 29)
    public static void setLaunchWindowingMode(ActivityOptions activityOptions, int i) {
        try {
            if (VersionUtils.isQ()) {
                ActivityOptionsWrapper.setLaunchWindowingMode(activityOptions, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
