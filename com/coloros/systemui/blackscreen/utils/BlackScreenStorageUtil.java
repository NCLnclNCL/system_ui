package com.coloros.systemui.blackscreen.utils;

import android.content.Context;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenStorageUtil {
    private static final String KEY_GUIDE_SHOWN = "guide_shown";
    private static final String SP_NAME = "sp_black_screen";
    private static final String TAG = "BlackScreenStorageUtil";

    public static boolean hasGuideShownRecord(Context context) {
        boolean z = context.getSharedPreferences(SP_NAME, 0).getBoolean(KEY_GUIDE_SHOWN, false);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "hasGuideShownRecord() result = " + z);
        return z;
    }

    public static void saveGuideShownRecord(Context context) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "saveGuideShownRecord()");
        context.getSharedPreferences(SP_NAME, 0).edit().putBoolean(KEY_GUIDE_SHOWN, true).apply();
    }
}
