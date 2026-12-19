package com.coloros.customize.systemui.statusbar.policy;

import android.content.Context;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarViewControllerEx {
    public static final int FLAG_START_SHOW = 16;
    private static final String START_MAIN_NAME = "com.celltick.lockscreen.LockerActivity";
    private static final String TAG = "NavigationBarViewControllerEx";
    private static NavigationBarViewControllerEx sInstance;

    public NavigationBarViewControllerEx(Context context) {
    }

    public static NavigationBarViewControllerEx getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new NavigationBarViewControllerEx(context);
        }
        return sInstance;
    }

    public boolean isShowStart() {
        String operator = StatusBarUtils.getOperator();
        String regionMark = StatusBarUtils.getRegionMark();
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "operator:" + operator + "  region:" + regionMark);
        return operator.equalsIgnoreCase("TELCEL") && regionMark.equalsIgnoreCase("MX") && AppInfoUtil.getTopActivityComponentName().equals(START_MAIN_NAME);
    }
}
