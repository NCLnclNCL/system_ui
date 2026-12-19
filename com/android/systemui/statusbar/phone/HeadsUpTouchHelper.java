package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import com.android.systemui.Gefingerpoken;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;

/* JADX INFO: loaded from: classes2.dex */
public class HeadsUpTouchHelper implements Gefingerpoken {
    public static final String TAG = "HeadsUpTouchHelper";
    private Callback mCallback;
    private boolean mCollapseSnoozes;
    private HeadsUpManagerPhone mHeadsUpManager;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private NotificationPanelView mPanel;
    private ExpandableNotificationRow mPickedChild;
    private float mTouchSlop;
    private boolean mTouchingHeadsUpView;
    private boolean mTrackingHeadsUp;
    private int mTrackingPointer;

    public interface Callback {
        ExpandableView getChildAtRawPosition(float f, float f2);

        Context getContext();

        boolean isExpanded();
    }

    public HeadsUpTouchHelper(HeadsUpManagerPhone headsUpManagerPhone, Callback callback, NotificationPanelView notificationPanelView) {
        this.mHeadsUpManager = headsUpManagerPhone;
        this.mCallback = callback;
        this.mPanel = notificationPanelView;
        this.mTouchSlop = ViewConfiguration.get(this.mCallback.getContext()).getScaledTouchSlop();
    }

    public boolean isTrackingHeadsUp() {
        return this.mTrackingHeadsUp;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x00e9  */
    @Override // com.android.systemui.Gefingerpoken
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        ExpandableNotificationRow expandableNotificationRow;
        int pointerId;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mTouchingHeadsUpView: " + this.mTouchingHeadsUpView + "--event: " + motionEvent);
        }
        if (!this.mTouchingHeadsUpView && motionEvent.getActionMasked() != 0) {
            return false;
        }
        int iFindPointerIndex = motionEvent.findPointerIndex(this.mTrackingPointer);
        if (iFindPointerIndex < 0) {
            this.mTrackingPointer = motionEvent.getPointerId(0);
            iFindPointerIndex = 0;
        }
        float x = motionEvent.getX(iFindPointerIndex);
        float y = motionEvent.getY(iFindPointerIndex);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mInitialTouchY = y;
            this.mInitialTouchX = x;
            setTrackingHeadsUp(false);
            ExpandableView childAtRawPosition = this.mCallback.getChildAtRawPosition(x, y);
            this.mTouchingHeadsUpView = false;
            this.mPanel.setmNoticesClick(false);
            if (childAtRawPosition instanceof ExpandableNotificationRow) {
                this.mPickedChild = (ExpandableNotificationRow) childAtRawPosition;
                this.mTouchingHeadsUpView = !this.mCallback.isExpanded() && this.mPickedChild.isHeadsUp() && this.mPickedChild.isPinned();
                this.mPanel.setmNoticesClick(true);
            } else if (childAtRawPosition == null && !this.mCallback.isExpanded()) {
                NotificationEntry topEntry = this.mHeadsUpManager.getTopEntry();
                if (topEntry != null && topEntry.isRowPinned()) {
                    this.mPickedChild = topEntry.getRow();
                    this.mTouchingHeadsUpView = true;
                }
            } else if (childAtRawPosition instanceof NotificationShelf) {
                this.mPanel.setmNoticesClick(true);
            }
        } else if (actionMasked == 1) {
            expandableNotificationRow = this.mPickedChild;
            if (expandableNotificationRow == null && this.mTouchingHeadsUpView && this.mHeadsUpManager.shouldSwallowClick(expandableNotificationRow.getStatusBarNotification().getKey())) {
                endMotion();
                return true;
            }
            endMotion();
        } else if (actionMasked == 2) {
            float f = y - this.mInitialTouchY;
            if (this.mTouchingHeadsUpView && Math.abs(f) > this.mTouchSlop && Math.abs(f) > Math.abs(x - this.mInitialTouchX)) {
                setTrackingHeadsUp(true);
                this.mCollapseSnoozes = f < 0.0f;
                this.mInitialTouchX = x;
                this.mInitialTouchY = y;
                int actualHeight = (int) (this.mPickedChild.getActualHeight() + this.mPickedChild.getTranslationY());
                NotificationPanelView notificationPanelView = this.mPanel;
                float f2 = actualHeight;
                notificationPanelView.setPanelScrimMinFraction(f2 / notificationPanelView.getMaxPanelHeight());
                this.mPanel.startExpandMotion(x, y, true, f2);
                this.mPanel.startExpandingFromPeek();
                this.mHeadsUpManager.unpinAll(true);
                this.mPanel.clearNotificationEffects();
                endMotion();
                return true;
            }
        } else if (actionMasked != 3) {
            if (actionMasked == 6 && this.mTrackingPointer == (pointerId = motionEvent.getPointerId(motionEvent.getActionIndex()))) {
                int i = motionEvent.getPointerId(0) != pointerId ? 0 : 1;
                this.mTrackingPointer = motionEvent.getPointerId(i);
                this.mInitialTouchX = motionEvent.getX(i);
                this.mInitialTouchY = motionEvent.getY(i);
            }
        } else {
            expandableNotificationRow = this.mPickedChild;
            if (expandableNotificationRow == null) {
            }
            endMotion();
        }
        return false;
    }

    private void setTrackingHeadsUp(boolean z) {
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        if (this.mTrackingHeadsUp != z && z && aonHelper != null && aonHelper.isAonEnable() && !SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
            aonHelper.openCameraFilter();
        }
        this.mTrackingHeadsUp = z;
        this.mHeadsUpManager.setTrackingHeadsUp(z);
        this.mPanel.setTrackedHeadsUp(z ? this.mPickedChild : null);
    }

    public void notifyFling(boolean z) {
        if (z && this.mCollapseSnoozes) {
            this.mHeadsUpManager.snooze();
        }
        this.mCollapseSnoozes = false;
    }

    @Override // com.android.systemui.Gefingerpoken
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--mTrackingHeadsUp: " + this.mTrackingHeadsUp + "--event: " + motionEvent);
        }
        if (!this.mTrackingHeadsUp) {
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1 || actionMasked == 3) {
            endMotion();
            setTrackingHeadsUp(false);
        }
        return true;
    }

    private void endMotion() {
        this.mTrackingPointer = -1;
        this.mPickedChild = null;
        this.mTouchingHeadsUpView = false;
    }
}
