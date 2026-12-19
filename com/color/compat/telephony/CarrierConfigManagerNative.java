package com.color.compat.telephony;

import android.os.PersistableBundle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.CarrierConfigManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class CarrierConfigManagerNative {
    private static final String TAG = "CarrierConfigManagerNative";

    private CarrierConfigManagerNative() {
    }

    @RequiresApi(api = 29)
    public static PersistableBundle getDefaultConfig() {
        try {
            if (VersionUtils.isQ()) {
                return CarrierConfigManagerWrapper.getDefaultConfig();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
