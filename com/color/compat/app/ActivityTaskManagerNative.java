package com.color.compat.app;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.ActivityTaskManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ActivityTaskManagerNative {
    private static final String TAG = "ActivityTaskManagerNative";

    private ActivityTaskManagerNative() {
    }

    public static class StackInfoNative {

        @RequiresApi(api = 29)
        public String[] taskNames;

        @RequiresApi(api = 29)
        public int[] taskUserIds;

        @RequiresApi(api = 29)
        public int userId;

        private StackInfoNative(ActivityTaskManagerWrapper.StackInfoWrapper stackInfoWrapper) {
            try {
                if (VersionUtils.isQ()) {
                    this.taskNames = stackInfoWrapper.taskNames;
                    this.userId = stackInfoWrapper.userId;
                    this.taskUserIds = stackInfoWrapper.taskUserIds;
                    return;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(ActivityTaskManagerNative.TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static StackInfoNative getStackInfo(int i, int i2) {
        try {
            return new StackInfoNative(ActivityTaskManagerWrapper.getStackInfo(i, i2));
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
