package com.android.systemui.statusbar;

import com.android.systemui.plugins.statusbar.StatusBarStateController;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* JADX INFO: loaded from: classes2.dex */
public interface SysuiStatusBarStateController extends StatusBarStateController {
    public static final int RANK_SHELF = 3;
    public static final int RANK_STACK_SCROLLER = 2;
    public static final int RANK_STATUS_BAR = 0;
    public static final int RANK_STATUS_BAR_WINDOW_CONTROLLER = 1;

    @Retention(RetentionPolicy.SOURCE)
    public @interface SbStateListenerRank {
    }

    @Deprecated
    void addCallback(StatusBarStateController.StateListener stateListener, int i);

    boolean fromShadeLocked();

    float getInterpolatedDozeAmount();

    boolean goingToFullShade();

    boolean isKeyguardRequested();

    boolean leaveOpenOnKeyguardHide();

    void setBouncerShowing(boolean z);

    void setDozeAmount(float f, boolean z);

    boolean setIsDozing(boolean z);

    void setKeyguardRequested(boolean z);

    void setLeaveOpenOnKeyguardHide(boolean z);

    void setQsExpandedStatus(boolean z);

    boolean setState(int i);

    public static class RankedListener {
        final StatusBarStateController.StateListener mListener;
        final int mRank;

        RankedListener(StatusBarStateController.StateListener stateListener, int i) {
            this.mListener = stateListener;
            this.mRank = i;
        }
    }
}
