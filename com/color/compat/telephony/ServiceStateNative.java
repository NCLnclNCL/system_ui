package com.color.compat.telephony;

import android.os.Bundle;
import android.telephony.ServiceState;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.ServiceStateWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ServiceStateNative {
    private static final String TAG = "ServiceStateNative";

    private ServiceStateNative() {
    }

    @RequiresApi(api = 29)
    public static ServiceState newFromBundle(Bundle bundle) {
        try {
            if (VersionUtils.isQ()) {
                return ServiceStateWrapper.newFromBundle(bundle);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static int getDataRegState(ServiceState serviceState) {
        try {
            if (VersionUtils.isQ()) {
                return ServiceStateWrapper.getDataRegState(serviceState);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
