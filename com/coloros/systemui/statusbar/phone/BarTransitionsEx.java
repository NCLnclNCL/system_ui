package com.coloros.systemui.statusbar.phone;

import com.android.systemui.statusbar.phone.BarTransitions;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class BarTransitionsEx {
    private static final String TAG = "BarTransitionsEx";
    private static final BarTransitionsEx sBarTransitionsEx = new BarTransitionsEx();
    private BarTransitions.BarBackgroundDrawable mBarBackground;
    private boolean mForceTransParent = false;

    public static BarTransitionsEx getInstance() {
        return sBarTransitionsEx;
    }

    private BarTransitionsEx() {
    }

    public boolean getForceTransParent(BarTransitions.BarBackgroundDrawable barBackgroundDrawable) {
        if ((barBackgroundDrawable instanceof ColorBarBackgroundDrawable) && ((ColorBarBackgroundDrawable) barBackgroundDrawable).isNavBarDrawable()) {
            return this.mForceTransParent;
        }
        return false;
    }

    public void setForceTransparentBackground(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setForceTransparentBackground mForceTransParent:" + this.mForceTransParent);
        if (this.mForceTransParent != z) {
            this.mForceTransParent = z;
            BarTransitions.BarBackgroundDrawable barBackgroundDrawable = this.mBarBackground;
            if (barBackgroundDrawable != null) {
                barBackgroundDrawable.invalidateSelf();
            }
        }
    }

    public void setBarBackgroundDrawable(BarTransitions.BarBackgroundDrawable barBackgroundDrawable) {
        this.mBarBackground = barBackgroundDrawable;
    }
}
