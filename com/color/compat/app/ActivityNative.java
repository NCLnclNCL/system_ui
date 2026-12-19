package com.color.compat.app;

import android.app.Activity;
import android.app.ActivityOptions;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.ActivityWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ActivityNative {
    private static final String TAG = "ActivityNative";

    private ActivityNative() {
    }

    @RequiresApi(api = 25)
    public static boolean convertToTranslucent(Activity activity, ActivityOptions activityOptions) {
        try {
            if (VersionUtils.isQ()) {
                return ActivityWrapper.convertToTranslucent(activity, activityOptions);
            }
            if (VersionUtils.isN_MR1()) {
                return activity.convertToTranslucent(null, activityOptions);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 25)
    public static void convertFromTranslucent(Activity activity) {
        try {
            if (VersionUtils.isQ()) {
                ActivityWrapper.convertFromTranslucent(activity);
            } else {
                if (VersionUtils.isN_MR1()) {
                    activity.convertFromTranslucent();
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
