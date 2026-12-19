package com.color.compat.telecom;

import android.telecom.PhoneAccountHandle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telecom.PhoneAccountHandleWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneAccountHandleNative {
    private static final String TAG = "PhoneAccountHandleNative";

    private PhoneAccountHandleNative() {
    }

    @RequiresApi(api = 29)
    public static int getSubId(PhoneAccountHandle phoneAccountHandle) {
        try {
            return PhoneAccountHandleWrapper.getSubId(phoneAccountHandle);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static int getSlotId(PhoneAccountHandle phoneAccountHandle) {
        try {
            return PhoneAccountHandleWrapper.getSlotId(phoneAccountHandle);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
