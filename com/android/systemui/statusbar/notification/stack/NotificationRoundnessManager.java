package com.android.systemui.statusbar.notification.stack;

import com.android.systemui.Dependency;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.policy.OnHeadsUpChangedListener;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import java.util.HashSet;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
class NotificationRoundnessManager implements OnHeadsUpChangedListener, AmbientPulseManager.OnAmbientChangedListener {
    private HashSet<ExpandableView> mAnimatedChildren;
    private float mAppearFraction;
    private boolean mExpanded;
    private Runnable mRoundingChangedCallback;
    private ActivatableNotificationView mTrackedAmbient;
    private ExpandableNotificationRow mTrackedHeadsUp;
    protected final SysuiStatusBarStateController mStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
    private final ActivatableNotificationView[] mFirstInSectionViews = new ActivatableNotificationView[2];
    private final ActivatableNotificationView[] mLastInSectionViews = new ActivatableNotificationView[2];
    private final ActivatableNotificationView[] mTmpFirstInSectionViews = new ActivatableNotificationView[2];
    private final ActivatableNotificationView[] mTmpLastInSectionViews = new ActivatableNotificationView[2];

    @Inject
    NotificationRoundnessManager(AmbientPulseManager ambientPulseManager) {
        ambientPulseManager.addListener(this);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinned(NotificationEntry notificationEntry) {
        updateView(notificationEntry.getRow(), false);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpUnPinned(NotificationEntry notificationEntry) {
        updateView(notificationEntry.getRow(), true);
    }

    public void onHeadsupAnimatingAwayChanged(ExpandableNotificationRow expandableNotificationRow, boolean z) {
        updateView(expandableNotificationRow, false);
    }

    @Override // com.android.systemui.statusbar.AmbientPulseManager.OnAmbientChangedListener
    public void onAmbientStateChanged(NotificationEntry notificationEntry, boolean z) {
        ExpandableNotificationRow row = notificationEntry.getRow();
        if (z) {
            this.mTrackedAmbient = row;
        } else if (this.mTrackedAmbient == row) {
            this.mTrackedAmbient = null;
        }
        updateView(row, false);
    }

    private void updateView(ActivatableNotificationView activatableNotificationView, boolean z) {
        if (updateViewWithoutCallback(activatableNotificationView, z)) {
            this.mRoundingChangedCallback.run();
        }
    }

    private boolean updateViewWithoutCallback(ActivatableNotificationView activatableNotificationView, boolean z) {
        float roundness = getRoundness(activatableNotificationView, true);
        float roundness2 = getRoundness(activatableNotificationView, false);
        boolean topRoundness = activatableNotificationView.setTopRoundness(roundness, z);
        boolean bottomRoundness = activatableNotificationView.setBottomRoundness(roundness2, z);
        boolean zIsFirstInSection = isFirstInSection(activatableNotificationView, false);
        boolean zIsLastInSection = isLastInSection(activatableNotificationView, false);
        activatableNotificationView.setFirstInSection(zIsFirstInSection);
        activatableNotificationView.setLastInSection(zIsLastInSection);
        return (zIsFirstInSection || zIsLastInSection) && (topRoundness || bottomRoundness);
    }

    private boolean isFirstInSection(ActivatableNotificationView activatableNotificationView, boolean z) {
        int i = 0;
        int i2 = 0;
        while (true) {
            ActivatableNotificationView[] activatableNotificationViewArr = this.mFirstInSectionViews;
            if (i >= activatableNotificationViewArr.length) {
                return false;
            }
            if (activatableNotificationView == activatableNotificationViewArr[i]) {
                return z || i2 > 0;
            }
            if (activatableNotificationViewArr[i] != null) {
                i2++;
            }
            i++;
        }
    }

    private boolean isLastInSection(ActivatableNotificationView activatableNotificationView, boolean z) {
        int i = 0;
        for (int length = this.mLastInSectionViews.length - 1; length >= 0; length--) {
            ActivatableNotificationView[] activatableNotificationViewArr = this.mLastInSectionViews;
            if (activatableNotificationView == activatableNotificationViewArr[length]) {
                return z || i > 0;
            }
            if (activatableNotificationViewArr[length] != null) {
                i++;
            }
        }
        return false;
    }

    private float getRoundness(ActivatableNotificationView activatableNotificationView, boolean z) {
        NotificationEntry entry;
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, LogUtil.TAG_NOTIFICATION, "getRoundness--key:" + ((!(activatableNotificationView instanceof ExpandableNotificationRow) || (entry = ((ExpandableNotificationRow) activatableNotificationView).getEntry()) == null) ? null : entry.key) + ",isPinned:" + activatableNotificationView.isPinned() + ",isHeadsUpAnimatingAway:" + activatableNotificationView.isHeadsUpAnimatingAway() + ",mExpanded:" + this.mExpanded);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return getRoundnessCustom(activatableNotificationView, z);
        }
        if ((activatableNotificationView.isPinned() || activatableNotificationView.isHeadsUpAnimatingAway()) && !this.mExpanded) {
            return 1.0f;
        }
        if (isFirstInSection(activatableNotificationView, true) && z) {
            return 1.0f;
        }
        if (!isLastInSection(activatableNotificationView, true) || z) {
            return ((activatableNotificationView != this.mTrackedHeadsUp || this.mAppearFraction > 0.0f) && activatableNotificationView != this.mTrackedAmbient) ? 0.0f : 1.0f;
        }
        return 1.0f;
    }

    public boolean isFirstInFirstContainChildSection(ActivatableNotificationView activatableNotificationView) {
        ActivatableNotificationView activatableNotificationView2;
        int i = 0;
        while (true) {
            ActivatableNotificationView[] activatableNotificationViewArr = this.mFirstInSectionViews;
            if (i >= activatableNotificationViewArr.length) {
                activatableNotificationView2 = null;
                break;
            }
            if (activatableNotificationViewArr[i] != null) {
                activatableNotificationView2 = activatableNotificationViewArr[i];
                break;
            }
            i++;
        }
        return activatableNotificationView != null && activatableNotificationView == activatableNotificationView2;
    }

    public boolean isLastInLastContainChildSection(ActivatableNotificationView activatableNotificationView) {
        ActivatableNotificationView activatableNotificationView2;
        int length = this.mLastInSectionViews.length - 1;
        while (true) {
            if (length < 0) {
                activatableNotificationView2 = null;
                break;
            }
            ActivatableNotificationView[] activatableNotificationViewArr = this.mLastInSectionViews;
            if (activatableNotificationViewArr[length] != null) {
                activatableNotificationView2 = activatableNotificationViewArr[length];
                break;
            }
            length--;
        }
        return activatableNotificationView != null && activatableNotificationView == activatableNotificationView2;
    }

    private float getRoundnessCustom(ActivatableNotificationView activatableNotificationView, boolean z) {
        if ((activatableNotificationView.isPinned() || activatableNotificationView.isHeadsUpAnimatingAway()) && !this.mExpanded) {
            return 3.333f;
        }
        if (this.mStatusBarStateController.getState() == 1 && ((isFirstInFirstContainChildSection(activatableNotificationView) && z) || (isLastInLastContainChildSection(activatableNotificationView) && !z))) {
            return 3.333f;
        }
        if ((activatableNotificationView != this.mTrackedHeadsUp || this.mAppearFraction > 0.0f) && activatableNotificationView == this.mTrackedAmbient) {
        }
        return 0.0f;
    }

    public void setExpanded(float f, float f2) {
        this.mExpanded = f != 0.0f;
        this.mAppearFraction = f2;
        ExpandableNotificationRow expandableNotificationRow = this.mTrackedHeadsUp;
        if (expandableNotificationRow != null) {
            updateView(expandableNotificationRow, true);
        }
    }

    public void updateRoundedChildren(NotificationSection[] notificationSectionArr) {
        for (int i = 0; i < 2; i++) {
            ActivatableNotificationView[] activatableNotificationViewArr = this.mTmpFirstInSectionViews;
            ActivatableNotificationView[] activatableNotificationViewArr2 = this.mFirstInSectionViews;
            activatableNotificationViewArr[i] = activatableNotificationViewArr2[i];
            this.mTmpLastInSectionViews[i] = this.mLastInSectionViews[i];
            activatableNotificationViewArr2[i] = notificationSectionArr[i].getFirstVisibleChild();
            this.mLastInSectionViews[i] = notificationSectionArr[i].getLastVisibleChild();
        }
        if (handleAddedNewViews(notificationSectionArr, this.mTmpLastInSectionViews, false) || (((handleRemovedOldViews(notificationSectionArr, this.mTmpFirstInSectionViews, true) | false) | handleRemovedOldViews(notificationSectionArr, this.mTmpLastInSectionViews, false)) | handleAddedNewViews(notificationSectionArr, this.mTmpFirstInSectionViews, true))) {
            this.mRoundingChangedCallback.run();
        }
    }

    private boolean handleRemovedOldViews(NotificationSection[] notificationSectionArr, ActivatableNotificationView[] activatableNotificationViewArr, boolean z) {
        boolean z2;
        boolean z3;
        ActivatableNotificationView lastVisibleChild;
        boolean z4 = false;
        for (ActivatableNotificationView activatableNotificationView : activatableNotificationViewArr) {
            if (activatableNotificationView != null) {
                int length = notificationSectionArr.length;
                int i = 0;
                while (true) {
                    if (i < length) {
                        NotificationSection notificationSection = notificationSectionArr[i];
                        if (z) {
                            lastVisibleChild = notificationSection.getFirstVisibleChild();
                        } else {
                            lastVisibleChild = notificationSection.getLastVisibleChild();
                        }
                        if (lastVisibleChild != activatableNotificationView) {
                            i++;
                        } else {
                            if (activatableNotificationView.isFirstInSection() == isFirstInSection(activatableNotificationView, false) && activatableNotificationView.isLastInSection() == isLastInSection(activatableNotificationView, false)) {
                                z3 = false;
                                z2 = true;
                                break;
                            }
                            z2 = true;
                        }
                    } else {
                        z2 = false;
                    }
                    z3 = z2;
                    break;
                }
                if (!z2 || z3) {
                    if (!activatableNotificationView.isRemoved()) {
                        updateViewWithoutCallback(activatableNotificationView, activatableNotificationView.isShown());
                    }
                    z4 = true;
                }
            }
        }
        return z4;
    }

    private boolean handleAddedNewViews(NotificationSection[] notificationSectionArr, ActivatableNotificationView[] activatableNotificationViewArr, boolean z) {
        boolean z2;
        boolean z3 = false;
        for (NotificationSection notificationSection : notificationSectionArr) {
            ActivatableNotificationView firstVisibleChild = z ? notificationSection.getFirstVisibleChild() : notificationSection.getLastVisibleChild();
            if (firstVisibleChild != null) {
                int length = activatableNotificationViewArr.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        z2 = false;
                        break;
                    }
                    if (activatableNotificationViewArr[i] == firstVisibleChild) {
                        z2 = true;
                        break;
                    }
                    i++;
                }
                if (!z2) {
                    updateViewWithoutCallback(firstVisibleChild, firstVisibleChild.isShown() && !this.mAnimatedChildren.contains(firstVisibleChild));
                    z3 = true;
                }
            }
        }
        return z3;
    }

    public void setAnimatedChildren(HashSet<ExpandableView> hashSet) {
        this.mAnimatedChildren = hashSet;
    }

    public void setOnRoundingChangedCallback(Runnable runnable) {
        this.mRoundingChangedCallback = runnable;
    }

    public void setTrackingHeadsUp(ExpandableNotificationRow expandableNotificationRow) {
        this.mTrackedHeadsUp = expandableNotificationRow;
    }
}
