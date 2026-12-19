package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.INetworkStatsSessionWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class INetworkStatsSessionNative {
    private static final String TAG = "INetworkStatsSessionNative";
    private INetworkStatsSessionWrapper mINetworkStatsSessionWrapper;

    INetworkStatsSessionNative(INetworkStatsSessionWrapper iNetworkStatsSessionWrapper) {
        this.mINetworkStatsSessionWrapper = null;
        this.mINetworkStatsSessionWrapper = iNetworkStatsSessionWrapper;
    }

    @RequiresApi(api = 29)
    public NetworkStatsNative getDeviceSummaryForNetwork(NetworkTemplateNative networkTemplateNative, long j, long j2) {
        try {
            if (VersionUtils.isQ()) {
                return new NetworkStatsNative(this.mINetworkStatsSessionWrapper.getDeviceSummaryForNetwork(networkTemplateNative.mNetworkTemplateWrapper, j, j2));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public NetworkStatsNative getIncrementForNetwork(NetworkTemplateNative networkTemplateNative) {
        try {
            if (VersionUtils.isQ()) {
                return new NetworkStatsNative(this.mINetworkStatsSessionWrapper.getIncrementForNetwork(networkTemplateNative.mNetworkTemplateWrapper));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public void close() {
        try {
            if (VersionUtils.isQ()) {
                this.mINetworkStatsSessionWrapper.close();
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
