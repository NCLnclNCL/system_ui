package com.color.compat.content;

import android.content.Intent;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.IntentWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class IntentNative {

    @RequiresApi(api = 24)
    public static String ACTION_CALL_PRIVILEGED = null;

    @RequiresApi(api = 21)
    public static int FLAG_RECEIVER_INCLUDE_BACKGROUND = 0;

    @RequiresApi(api = 29)
    public static int OPPO_FLAG_MUTIL_APP = 1024;

    @RequiresApi(api = 29)
    public static int OPPO_FLAG_MUTIL_CHOOSER = 512;
    private static final String TAG = "IntentNative";

    static {
        try {
            if (VersionUtils.isQ()) {
                FLAG_RECEIVER_INCLUDE_BACKGROUND = 16777216;
                ACTION_CALL_PRIVILEGED = "android.intent.action.CALL_PRIVILEGED";
            } else if (VersionUtils.isN()) {
                ACTION_CALL_PRIVILEGED = "android.intent.action.CALL_PRIVILEGED";
                FLAG_RECEIVER_INCLUDE_BACKGROUND = 16777216;
            } else {
                if (VersionUtils.isL()) {
                    FLAG_RECEIVER_INCLUDE_BACKGROUND = 16777216;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private IntentNative() {
    }

    @RequiresApi(api = 29)
    public static int getColorUserId(Intent intent) {
        if (intent == null) {
            return -1;
        }
        try {
            return IntentWrapper.getColorUserId(intent);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static void setColorUserId(Intent intent, int i) {
        if (intent != null) {
            try {
                IntentWrapper.setColorUserId(intent, i);
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static int getIsFromGameSpace(Intent intent) {
        if (intent == null) {
            return -1;
        }
        try {
            return IntentWrapper.getIsFromGameSpace(intent);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static void setIsFromGameSpace(Intent intent, int i) {
        if (intent != null) {
            try {
                IntentWrapper.setIsFromGameSpace(intent, i);
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static void setOppoFlags(Intent intent, int i) {
        if (intent != null) {
            try {
                IntentWrapper.setOppoFlags(intent, i);
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static int getOppoFlags(Intent intent) {
        if (intent == null) {
            return -1;
        }
        try {
            return IntentWrapper.getOppoFlags(intent);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static int getCallingUid(Intent intent) {
        try {
            if (!VersionUtils.isQ()) {
                throw new UnSupportedApiVersionException();
            }
            if (intent != null) {
                return IntentWrapper.getCallingUid(intent);
            }
            return -1;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
