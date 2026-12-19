package com.coloros.systemui.blackscreen.utils;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.oppo.statistics.NearMeStatistics;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenStatisticUtil {
    private static final String KEY_DURATION = "duration";
    private static final String KEY_TOP_PKG = "top_pkg";
    private static final String LOG_TAG = "20082004";
    private static final String TAG = "BlackScreenStatisticUtil";

    @Retention(RetentionPolicy.SOURCE)
    @interface EventId {
        public static final String ENABLE = "black_screen_enable";
    }

    public static void onEnable(Context context, String str, long j) {
        HashMap map = new HashMap();
        map.put(KEY_TOP_PKG, str);
        map.put("duration", String.valueOf(j));
        NearMeStatistics.onCommon(context, "20082004", EventId.ENABLE, (Map<String, String>) map, false);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onEnable() topPkg = " + str + ", duration = " + j);
    }
}
