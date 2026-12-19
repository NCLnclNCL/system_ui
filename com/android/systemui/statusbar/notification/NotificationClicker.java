package com.android.systemui.statusbar.notification;

import android.app.Notification;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import android.view.View;
import com.android.systemui.DejankUtils;
import com.android.systemui.bubbles.BubbleController;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.phone.ShadeController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationClickDispatcher;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.notification.helper.PrivacyHelper;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationClicker implements View.OnClickListener {
    private static final String TAG = "NotificationClicker";
    private final BubbleController mBubbleController;
    private final NotificationActivityStarter mNotificationActivityStarter;
    private final ShadeController mShadeController;

    public NotificationClicker(ShadeController shadeController, BubbleController bubbleController, NotificationActivityStarter notificationActivityStarter) {
        this.mShadeController = shadeController;
        this.mBubbleController = bubbleController;
        this.mNotificationActivityStarter = notificationActivityStarter;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (!(view instanceof ExpandableNotificationRow)) {
            Log.e(TAG, "NotificationClicker called on a view that is not a notification row.");
            return;
        }
        this.mShadeController.wakeUpIfDozing(SystemClock.uptimeMillis(), view, "NOTIFICATION_CLICK");
        final ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
        StatusBarNotification statusBarNotification = expandableNotificationRow.getStatusBarNotification();
        if (statusBarNotification == null) {
            Log.e(TAG, "NotificationClicker called on an unclickable notification,");
            return;
        }
        if (isMenuVisible(expandableNotificationRow)) {
            expandableNotificationRow.animateTranslateNotification(0.0f);
            return;
        }
        if (expandableNotificationRow.isChildInGroup() && isMenuVisible(expandableNotificationRow.getNotificationParent())) {
            expandableNotificationRow.getNotificationParent().animateTranslateNotification(0.0f);
            return;
        }
        if (expandableNotificationRow.isSummaryWithChildren() && expandableNotificationRow.areChildrenExpanded()) {
            return;
        }
        expandableNotificationRow.setJustClicked(true);
        DejankUtils.postAfterTraversal(new Runnable() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationClicker$nu7GkRUU5fnNpaTPmGoBAs8FJoU
            @Override // java.lang.Runnable
            public final void run() {
                expandableNotificationRow.setJustClicked(false);
            }
        });
        if (!expandableNotificationRow.getEntry().isBubble()) {
            this.mBubbleController.collapseStack();
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            boolean zNeedEncrypted = ((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).needEncrypted(expandableNotificationRow.getStatusBarNotification().getPackageName(), expandableNotificationRow.getStatusBarNotification().getUserId());
            if (expandableNotificationRow.isSummaryWithChildren() && expandableNotificationRow.isExpandable() && !((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBar() && !zNeedEncrypted) {
                expandableNotificationRow.performAccessibilityActionInternal(262144, null);
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--NotificationClicker performExpandClick");
                return;
            }
        }
        NotificationStatisticUtil.collectHandleNotificationEvent(NotificationCenterManager.getInstance().getContext(), expandableNotificationRow.getStatusBarNotification(), NotificationStatisticUtil.NOTIFICATION_CLICK, NotificationCenterManager.getInstance().getStatusBar().getBarState());
        this.mNotificationActivityStarter.onNotificationClicked(statusBarNotification, expandableNotificationRow);
        NotificationClickDispatcher.getInstance().dispatchOnClick(false);
    }

    private boolean isMenuVisible(ExpandableNotificationRow expandableNotificationRow) {
        return expandableNotificationRow.getProvider() != null && expandableNotificationRow.getProvider().isMenuVisible();
    }

    public void register(ExpandableNotificationRow expandableNotificationRow, StatusBarNotification statusBarNotification) {
        Notification notification = statusBarNotification.getNotification();
        if (notification.contentIntent != null || notification.fullScreenIntent != null || expandableNotificationRow.getEntry().isBubble()) {
            expandableNotificationRow.setOnClickListener(this);
        } else {
            expandableNotificationRow.setOnClickListener(null);
        }
    }
}
