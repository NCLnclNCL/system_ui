package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.NetworkStatsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkStatsNative {
    private static final String TAG = "NetworkStatsNative";
    private NetworkStatsWrapper mNetworkStatsWrapper;

    NetworkStatsNative(NetworkStatsWrapper networkStatsWrapper) {
        this.mNetworkStatsWrapper = networkStatsWrapper;
    }

    @RequiresApi(api = 29)
    public long getTotalBytes() {
        try {
            if (VersionUtils.isQ()) {
                return this.mNetworkStatsWrapper.getTotalBytes();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0L;
        }
    }

    @RequiresApi(api = 29)
    public int size() {
        try {
            if (VersionUtils.isQ()) {
                return this.mNetworkStatsWrapper.size();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 29)
    public EntryNative getValues(int i, EntryNative entryNative) {
        try {
            if (VersionUtils.isQ()) {
                return new EntryNative(this.mNetworkStatsWrapper.getValues(i, entryNative == null ? null : entryNative.mEntryWrapper));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    public static class EntryNative {
        private static final String TAG_Entry = "EntryNative";
        private NetworkStatsWrapper.EntryWrapper mEntryWrapper;

        private EntryNative(NetworkStatsWrapper.EntryWrapper entryWrapper) {
            this.mEntryWrapper = entryWrapper;
        }

        @RequiresApi(api = 29)
        public long getRxBytes() {
            try {
                if (VersionUtils.isQ()) {
                    return this.mEntryWrapper.getRxBytes();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(TAG_Entry, th.toString());
                return 0L;
            }
        }

        @RequiresApi(api = 29)
        public long getTxBytes() {
            try {
                if (VersionUtils.isQ()) {
                    return this.mEntryWrapper.getTxBytes();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(TAG_Entry, th.toString());
                return 0L;
            }
        }
    }
}
