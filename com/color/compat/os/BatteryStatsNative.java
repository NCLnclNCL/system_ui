package com.color.compat.os;

import androidx.annotation.RequiresApi;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryStatsNative {

    @RequiresApi(api = 26)
    public static int STATS_SINCE_CHARGED = 0;
    private static final String TAG = "BatteryStatsNative";

    static {
        if (VersionUtils.isO()) {
            STATS_SINCE_CHARGED = 0;
        }
    }

    private BatteryStatsNative() {
    }
}
