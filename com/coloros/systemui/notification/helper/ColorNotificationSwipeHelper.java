package com.coloros.systemui.notification.helper;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin;
import com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNotificationSwipeHelper extends NotificationSwipeHelper {
    public static final String SLIDE_DELETE_NOTIFICATION_SWITCH_STATE = "default_slide_notification";
    private static final long SWIPE_MENU_TIMING = 200;
    private static final String TAG = "ColorNotificationSwipeHelper";
    Context mContext;

    public ColorNotificationSwipeHelper(int i, NotificationSwipeHelper.NotificationCallback notificationCallback, Context context, NotificationMenuRowPlugin.OnMenuEventListener onMenuEventListener) {
        super(i, notificationCallback, context, onMenuEventListener);
        this.mContext = context;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper, com.android.systemui.SwipeHelper
    public boolean handleUpEvent(MotionEvent motionEvent, View view, float f, float f2) {
        if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle() && !RealmeFeatureOption.isRealme()) {
            if (Settings.Secure.getIntForUser(this.mContext.getContentResolver(), SLIDE_DELETE_NOTIFICATION_SWITCH_STATE, 1, ActivityManager.getCurrentUser()) == 1) {
                int layoutDirection = view.getLayoutDirection();
                if ((layoutDirection == 0 && f2 < 0.0f) || (layoutDirection == 1 && f2 < 0.0f)) {
                    return false;
                }
            } else {
                int layoutDirection2 = view.getLayoutDirection();
                if ((layoutDirection2 == 0 && f2 > 0.0f) || (layoutDirection2 == 1 && f2 > 0.0f)) {
                    return false;
                }
            }
        }
        NotificationMenuRowPlugin currentMenuRow = getCurrentMenuRow();
        if (currentMenuRow == null || f2 == 0.0f) {
            return false;
        }
        currentMenuRow.onTouchEnd();
        handleMenuRowSwipe(motionEvent, view, f, currentMenuRow);
        return true;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper
    public void handleSwipeFromClosedState(MotionEvent motionEvent, View view, float f, NotificationMenuRowPlugin notificationMenuRowPlugin) {
        boolean zIsDismissGesture = isDismissGesture(motionEvent);
        boolean zIsTowardsMenu = notificationMenuRowPlugin.isTowardsMenu(f);
        boolean z = getEscapeVelocity() <= Math.abs(f);
        boolean z2 = !notificationMenuRowPlugin.canBeDismissed() && ((double) (motionEvent.getEventTime() - motionEvent.getDownTime())) >= 200.0d;
        boolean z3 = zIsTowardsMenu && !zIsDismissGesture;
        boolean z4 = (swipedEnoughToShowMenu(notificationMenuRowPlugin) && (!z || z2)) || ((z && !zIsTowardsMenu && !zIsDismissGesture) && (notificationMenuRowPlugin.shouldShowGutsOnSnapOpen() || (this.mIsExpanded && !this.mPulsing)));
        int menuSnapTarget = notificationMenuRowPlugin.getMenuSnapTarget();
        boolean z5 = !isFalseGesture(motionEvent) && z4;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--handleSwipeFromClosedState--isNonDismissGestureTowardsMenu: " + z3 + "--isNonFalseMenuRevealingGesture: " + z5 + "--menuSnapTarget: " + menuSnapTarget + "--isDismissGesture(ev)" + isDismissGesture(motionEvent) + "--gestureTowardsMenu" + zIsTowardsMenu);
        }
        if ((z3 || z5) && menuSnapTarget != 0 && !this.mIsQsExpanded) {
            snapOpen(view, menuSnapTarget, f);
            notificationMenuRowPlugin.onSnapOpen();
            return;
        }
        if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle() && !RealmeFeatureOption.isRealme()) {
            snapClosed(view, f);
            notificationMenuRowPlugin.onSnapClosed();
        } else if (isDismissGesture(motionEvent) && !zIsTowardsMenu) {
            dismiss(view, f);
            notificationMenuRowPlugin.onDismiss();
        } else {
            snapClosed(view, f);
            notificationMenuRowPlugin.onSnapClosed();
        }
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper
    public void handleSwipeFromOpenState(MotionEvent motionEvent, View view, float f, NotificationMenuRowPlugin notificationMenuRowPlugin) {
        boolean zIsDismissGesture = isDismissGesture(motionEvent);
        if (notificationMenuRowPlugin.isWithinSnapMenuThreshold() && !zIsDismissGesture) {
            notificationMenuRowPlugin.onSnapOpen();
            snapOpen(view, notificationMenuRowPlugin.getMenuSnapTarget(), f);
            return;
        }
        if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle()) {
            snapClosed(view, f);
            notificationMenuRowPlugin.onSnapClosed();
        } else if (zIsDismissGesture && !notificationMenuRowPlugin.shouldSnapBack()) {
            dismiss(view, f);
            notificationMenuRowPlugin.onDismiss();
        } else {
            snapClosed(view, f);
            notificationMenuRowPlugin.onSnapClosed();
        }
    }
}
