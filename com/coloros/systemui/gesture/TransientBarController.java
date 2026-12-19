package com.coloros.systemui.gesture;

import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;

/* JADX INFO: loaded from: classes2.dex */
public class TransientBarController {
    private static final String TAG = "TransientBarController";

    public boolean isTransient() {
        boolean zIsNavBarWindowVisible = ColorOSNavigationBarManager.getInstance().getNavigationBarFragment().isNavBarWindowVisible();
        if (zIsNavBarWindowVisible) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "isTransient window visible:" + zIsNavBarWindowVisible);
        return true;
    }
}
