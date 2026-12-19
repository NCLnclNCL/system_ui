package com.color.compat.telecom;

import android.telecom.Call;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telecom.CallWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class CallNative {
    private static final String TAG = "CallNative";

    private CallNative() {
    }

    @RequiresApi(api = 29)
    public static String internalGetCallId(Call call) {
        try {
            return CallWrapper.internalGetCallId(call);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
