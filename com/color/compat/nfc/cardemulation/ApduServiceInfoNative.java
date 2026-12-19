package com.color.compat.nfc.cardemulation;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.nfc.cardemulation.ApduServiceInfoWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class ApduServiceInfoNative {
    private static final String TAG = "ApduServiceInfoNative";

    private ApduServiceInfoNative() {
    }

    @RequiresApi(api = 29)
    public static boolean isServiceEnabled(Object obj, String str) {
        try {
            return ApduServiceInfoWrapper.isServiceEnabled(obj, str);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }
}
