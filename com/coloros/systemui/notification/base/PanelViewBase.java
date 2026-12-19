package com.coloros.systemui.notification.base;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.FeatureOption;
import com.coloros.customize.systemui.statusbar.common.observer.StatusBarExpandableObserver;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;

/* JADX INFO: loaded from: classes2.dex */
public class PanelViewBase extends FrameLayout {
    protected float mExpandedHeightTemp;
    private boolean mMotionAbortedInFocusMode;
    protected int mNotificationBottomTouchableArea;
    protected float mTargetHeightForAnim;

    protected boolean isInPanelBottomArea(float f, float f2) {
        return false;
    }

    protected boolean isQsExpanded() {
        return false;
    }

    public PanelViewBase(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mExpandedHeightTemp = 0.0f;
        this.mTargetHeightForAnim = 0.0f;
        this.mMotionAbortedInFocusMode = false;
    }

    public void resetStowedState(StatusBar statusBar) {
        NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
        if (notificationCenterHelper.isShowingStow()) {
            notificationCenterHelper.setShowingStow(false);
            ViewGroup notificationScrollLayout = statusBar.getNotificationScrollLayout();
            if (notificationScrollLayout == null || !(notificationScrollLayout instanceof NotificationStackScrollLayout)) {
                return;
            }
            ((NotificationStackScrollLayout) notificationScrollLayout).hideStowedNotification();
        }
    }

    public boolean isInterceptExpend() {
        return ChildrenModeObserver.getInstance().isChildrenMode() || FeatureOption.isAtoVersion() || StatusBarExpandableObserver.getInstance().isStatusBarExpandDisableMode();
    }

    protected void setMotionAbortedInFocusMode(boolean z) {
        this.mMotionAbortedInFocusMode = z;
    }

    protected boolean getMotionAbortedInFocusMode() {
        return this.mMotionAbortedInFocusMode;
    }
}
