package com.color.compat.app.usage;

import android.app.usage.UsageStats;
import androidx.annotation.RequiresApi;
import com.color.inner.app.usage.UsageStatsWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class UsageStatsNative {
    private UsageStatsNative() {
    }

    @RequiresApi(api = 29)
    public static int getAppLaunchCount(UsageStats usageStats) {
        return UsageStatsWrapper.getAppLaunchCount(usageStats);
    }
}
