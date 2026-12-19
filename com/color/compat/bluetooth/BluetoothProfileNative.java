package com.color.compat.bluetooth;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothProfileNative {

    @RequiresApi(api = 21)
    public static int PAN = 0;
    private static final String TAG = "BluetoothProfileNative";

    private BluetoothProfileNative() {
    }

    static {
        try {
            if (VersionUtils.isQ()) {
                PAN = 5;
            } else {
                if (VersionUtils.isL()) {
                    PAN = 5;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
