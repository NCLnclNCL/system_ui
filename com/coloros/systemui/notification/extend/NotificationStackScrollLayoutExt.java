package com.coloros.systemui.notification.extend;

import android.content.Context;
import android.view.View;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.notification.stack.ExpandableViewState;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.ShadeController;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.PanelPullHelper;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationStackScrollLayoutExt {
    private Context mContext;
    private NotificationStackScrollLayout mNotificationStackScrollLayout;

    public NotificationStackScrollLayoutExt(Context context) {
        this.mContext = context;
    }

    public boolean hasKeyguardNotification(NotificationStackScrollLayout notificationStackScrollLayout) {
        this.mNotificationStackScrollLayout = notificationStackScrollLayout;
        NotificationStackScrollLayout notificationStackScrollLayout2 = this.mNotificationStackScrollLayout;
        if (notificationStackScrollLayout2 == null) {
            return false;
        }
        int childCount = notificationStackScrollLayout2.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) this.mNotificationStackScrollLayout.getChildAt(i);
            ExpandableViewState viewState = expandableView.getViewState();
            if (expandableView instanceof ExpandableNotificationRow) {
                if (expandableView.getVisibility() == 0 && !expandableView.willBeGone()) {
                    return true;
                }
                if (!viewState.hidden && !viewState.gone) {
                    return true;
                }
            }
        }
        return false;
    }

    public void disableDragOnKeyGuard(View view, ShadeController shadeController, boolean z, NotificationStackScrollLayout notificationStackScrollLayout) {
        boolean disablePullStatusBar = ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBar();
        if ((!z || view != null) && !disablePullStatusBar && hasKeyguardNotification(notificationStackScrollLayout)) {
            shadeController.goToLockedShade(view);
        }
        if (!(disablePullStatusBar && z) && (view instanceof ExpandableNotificationRow)) {
            ((ExpandableNotificationRow) view).onExpandedByGesture(true);
        }
    }
}
