package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.TrafficStatsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class TrafficStatsNative {
    private static final String TAG = "TrafficStatsNative";

    @RequiresApi(api = 29)
    public TrafficStatsNative() {
    }

    @RequiresApi(api = 29)
    public static Object getStatsService() {
        try {
            if (VersionUtils.isQ()) {
                return TrafficStatsWrapper.getStatsService();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
