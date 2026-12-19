package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.INetworkStatsServiceWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class INetworkStatsServiceNative {
    private static final String TAG = "INetworkStatsServiceNative";

    @RequiresApi(api = 29)
    public INetworkStatsServiceNative() {
    }

    @RequiresApi(api = 29)
    public static INetworkStatsSessionNative openSession() {
        try {
            if (VersionUtils.isQ()) {
                return new INetworkStatsSessionNative(INetworkStatsServiceWrapper.openSession());
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
