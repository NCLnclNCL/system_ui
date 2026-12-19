package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class PanelBar extends FrameLayout {
    public static final boolean DEBUG = false;
    private static final String PANEL_BAR_SUPER_PARCELABLE = "panel_bar_super_parcelable";
    private static final boolean SPEW = false;
    private static final String STATE = "state";
    public static final int STATE_CLOSED = 0;
    public static final int STATE_OPEN = 2;
    public static final int STATE_OPENING = 1;
    public static final String TAG = "PanelBar";
    private boolean mBouncerShowing;
    private boolean mExpanded;
    PanelView mPanel;
    protected float mPanelFraction;
    private int mState;
    private final SysuiStatusBarStateController mStateController;
    private boolean mTracking;

    public static final void LOG(String str, Object... objArr) {
    }

    public void onClosingFinished() {
    }

    public void onExpandingFinished() {
    }

    public void onPanelCollapsed() {
    }

    public void onPanelFullyOpened() {
    }

    public void onPanelPeeked() {
    }

    public boolean panelEnabled() {
        return true;
    }

    public abstract void panelScrimMinFractionChanged(float f);

    public void go(int i) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "go state:" + this.mState + "->" + i);
        this.mState = i;
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(PANEL_BAR_SUPER_PARCELABLE, super.onSaveInstanceState());
        bundle.putInt(STATE, this.mState);
        return bundle;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        if (parcelable == null || !(parcelable instanceof Bundle)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        Bundle bundle = (Bundle) parcelable;
        super.onRestoreInstanceState(bundle.getParcelable(PANEL_BAR_SUPER_PARCELABLE));
        if (bundle.containsKey(STATE)) {
            go(bundle.getInt(STATE, 0));
        }
    }

    public PanelBar(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mState = 0;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    public void setPanel(PanelView panelView) {
        this.mPanel = panelView;
        panelView.setBar(this);
    }

    public void setBouncerShowing(boolean z) {
        this.mBouncerShowing = z;
        int i = z ? 4 : 0;
        setImportantForAccessibility(i);
        updateVisibility();
        PanelView panelView = this.mPanel;
        if (panelView != null) {
            panelView.setImportantForAccessibility(i);
        }
    }

    public float getExpansionFraction() {
        return this.mPanelFraction;
    }

    public boolean isExpanded() {
        return this.mExpanded;
    }

    private void updateVisibility() {
        this.mPanel.setVisibility((this.mExpanded || this.mBouncerShowing) ? 0 : 4);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--panelEnabled(): " + panelEnabled() + "--mPanel: " + this.mPanel + "--event: " + motionEvent);
        }
        if (!panelEnabled()) {
            if (this.mPanel != null && ((this.mTracking || this.mState == 1) && motionEvent.getAction() != 0)) {
                boolean zOnTouchEvent = this.mPanel.onTouchEvent(motionEvent);
                if (motionEvent.getAction() == 1 || motionEvent.getAction() == 3) {
                    collapsePanel(true, false, 1.0f);
                }
                return zOnTouchEvent;
            }
            if (motionEvent.getAction() == 0) {
                Log.v(TAG, String.format("onTouch: all panels disabled, ignoring touch at (%d,%d)", Integer.valueOf((int) motionEvent.getX()), Integer.valueOf((int) motionEvent.getY())));
            }
            return false;
        }
        if (motionEvent.getAction() == 0) {
            PanelView panelView = this.mPanel;
            if (panelView == null) {
                Log.v(TAG, String.format("onTouch: no panel for touch at (%d,%d)", Integer.valueOf((int) motionEvent.getX()), Integer.valueOf((int) motionEvent.getY())));
                return true;
            }
            if (!panelView.isEnabled()) {
                Log.v(TAG, String.format("onTouch: panel (%s) is disabled, ignoring touch at (%d,%d)", panelView, Integer.valueOf((int) motionEvent.getX()), Integer.valueOf((int) motionEvent.getY())));
                return true;
            }
        }
        PanelView panelView2 = this.mPanel;
        return panelView2 == null || panelView2.onTouchEvent(motionEvent);
    }

    public void panelExpansionChanged(float f, boolean z) {
        boolean z2;
        boolean z3;
        PanelView panelView = this.mPanel;
        if (LogUtil.sNormal && this.mExpanded != z) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "panelExpansionChanged,mExpanded:" + this.mExpanded + ",expanded:" + z + ",mTracking:" + this.mTracking + ",mState:" + this.mState + ",thisFrac:" + panelView.getExpandedFraction());
        }
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        if (this.mExpanded != z && aonHelper != null && aonHelper.isAonEnable() && this.mStateController.getState() == 0 && !SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
            if (z && !panelView.hasPinnedHeadsUp()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "panelExpansionChanged: prepare open camera");
                aonHelper.openCameraFilter();
            } else if (!z) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "panelExpansionChanged: prepare close camera");
                aonHelper.closeCamera();
            }
        }
        this.mExpanded = z;
        this.mPanelFraction = f;
        updateVisibility();
        if (z) {
            if (this.mState == 0) {
                go(1);
                onPanelPeeked();
            }
            z3 = panelView.getExpandedFraction() >= 1.0f;
            z2 = false;
        } else {
            z2 = true;
            z3 = false;
        }
        if (z3 && !this.mTracking) {
            go(2);
            onPanelFullyOpened();
        } else {
            if (!z2 || this.mTracking || this.mState == 0) {
                return;
            }
            go(0);
            onPanelCollapsed();
        }
    }

    public void collapsePanel(boolean z, boolean z2, float f) {
        boolean z3;
        PanelView panelView = this.mPanel;
        if (z && !panelView.isFullyCollapsed()) {
            panelView.collapse(z2, f);
            z3 = true;
        } else {
            panelView.resetViews(false);
            panelView.setExpandedFraction(0.0f);
            panelView.cancelPeek();
            z3 = false;
        }
        if (z3 || this.mState == 0) {
            return;
        }
        go(0);
        onPanelCollapsed();
    }

    public boolean isClosed() {
        return this.mState == 0;
    }

    public void onTrackingStarted() {
        this.mTracking = true;
    }

    public void onTrackingStopped(boolean z) {
        this.mTracking = false;
    }
}
