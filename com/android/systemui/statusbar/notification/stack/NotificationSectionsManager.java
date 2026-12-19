package com.android.systemui.statusbar.notification.stack;

import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
class NotificationSectionsManager implements StackScrollAlgorithm.SectionProvider {
    private final ActivityStarter mActivityStarter;
    private final ConfigurationController mConfigurationController;
    private ExpandableNotificationRow mFirstGentleNotif;
    private SectionHeaderView mGentleHeader;
    private View.OnClickListener mOnClearGentleNotifsClickListener;
    private final NotificationStackScrollLayout mParent;
    private final StatusBarStateController mStatusBarStateController;
    private final boolean mUseMultipleSections;
    private boolean mInitialized = false;
    private boolean mGentleHeaderVisible = false;
    private final ConfigurationController.ConfigurationListener mConfigurationListener = new ConfigurationController.ConfigurationListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationSectionsManager.1
        @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
        public void onLocaleListChanged() {
            NotificationSectionsManager.this.mGentleHeader.reinflateContents();
        }

        @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
        public void onConfigChanged(Configuration configuration) {
            NotificationSectionsManager.this.mGentleHeader.refreshContentLabel();
        }
    };

    NotificationSectionsManager(NotificationStackScrollLayout notificationStackScrollLayout, ActivityStarter activityStarter, StatusBarStateController statusBarStateController, ConfigurationController configurationController, boolean z) {
        this.mParent = notificationStackScrollLayout;
        this.mActivityStarter = activityStarter;
        this.mStatusBarStateController = statusBarStateController;
        this.mConfigurationController = configurationController;
        this.mUseMultipleSections = z;
    }

    void initialize(LayoutInflater layoutInflater) {
        if (this.mInitialized) {
            throw new IllegalStateException("NotificationSectionsManager already initialized");
        }
        this.mInitialized = true;
        reinflateViews(layoutInflater);
        this.mConfigurationController.addCallback(this.mConfigurationListener);
    }

    void reinflateViews(LayoutInflater layoutInflater) {
        int iIndexOfChild;
        SectionHeaderView sectionHeaderView = this.mGentleHeader;
        if (sectionHeaderView == null) {
            iIndexOfChild = -1;
        } else {
            if (sectionHeaderView.getTransientContainer() != null) {
                this.mGentleHeader.getTransientContainer().removeView(this.mGentleHeader);
            } else if (this.mGentleHeader.getParent() != null) {
                iIndexOfChild = this.mParent.indexOfChild(this.mGentleHeader);
                this.mParent.removeView(this.mGentleHeader);
            }
            iIndexOfChild = -1;
        }
        this.mGentleHeader = (SectionHeaderView) layoutInflater.inflate(R.layout.status_bar_notification_section_header, (ViewGroup) this.mParent, false);
        this.mGentleHeader.setOnHeaderClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationSectionsManager$Lm4LNd4tUWZPNzSmZnkDovE-xCU
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onGentleHeaderClick(view);
            }
        });
        this.mGentleHeader.setOnClearAllClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationSectionsManager$BXFcLGpgdZnd7PRimoedNDlJa8o
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onClearGentleNotifsClick(view);
            }
        });
        if (iIndexOfChild != -1) {
            this.mParent.addView(this.mGentleHeader, iIndexOfChild);
        }
    }

    void setOnClearGentleNotifsClickListener(View.OnClickListener onClickListener) {
        this.mOnClearGentleNotifsClickListener = onClickListener;
    }

    void onUiModeChanged() {
        this.mGentleHeader.onUiModeChanged();
    }

    @Override // com.android.systemui.statusbar.notification.stack.StackScrollAlgorithm.SectionProvider
    public boolean beginsSection(View view) {
        return view == getFirstLowPriorityChild();
    }

    void updateSectionBoundaries() {
        if (this.mUseMultipleSections) {
            this.mFirstGentleNotif = null;
            int i = -1;
            int childCount = this.mParent.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                View childAt = this.mParent.getChildAt(i2);
                if ((childAt instanceof ExpandableNotificationRow) && childAt.getVisibility() != 8) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                    if (!expandableNotificationRow.getEntry().isTopBucket()) {
                        this.mFirstGentleNotif = expandableNotificationRow;
                        i = i2;
                        break;
                    }
                }
            }
            adjustGentleHeaderVisibilityAndPosition(i);
            this.mGentleHeader.setAreThereDismissableGentleNotifs(this.mParent.hasActiveClearableNotifications(2));
        }
    }

    private void adjustGentleHeaderVisibilityAndPosition(int i) {
        boolean z = (i == -1 || this.mStatusBarStateController.getState() == 1) ? false : true;
        int iIndexOfChild = this.mParent.indexOfChild(this.mGentleHeader);
        if (!z) {
            if (this.mGentleHeaderVisible) {
                this.mGentleHeaderVisible = false;
                this.mParent.removeView(this.mGentleHeader);
                return;
            }
            return;
        }
        if (this.mGentleHeaderVisible) {
            if (iIndexOfChild != i - 1) {
                if (iIndexOfChild < i) {
                    i--;
                }
                this.mParent.changeViewPosition(this.mGentleHeader, i);
                return;
            }
            return;
        }
        this.mGentleHeaderVisible = true;
        if (this.mGentleHeader.getTransientContainer() != null) {
            this.mGentleHeader.getTransientContainer().removeTransientView(this.mGentleHeader);
            this.mGentleHeader.setTransientContainer(null);
        }
        this.mParent.addView(this.mGentleHeader, i);
    }

    boolean updateFirstAndLastViewsInSections(NotificationSection notificationSection, NotificationSection notificationSection2, ActivatableNotificationView activatableNotificationView, ActivatableNotificationView activatableNotificationView2) {
        if (this.mUseMultipleSections) {
            ActivatableNotificationView lastVisibleChild = notificationSection.getLastVisibleChild();
            ActivatableNotificationView firstVisibleChild = notificationSection2.getFirstVisibleChild();
            ActivatableNotificationView lastHighPriorityChild = getLastHighPriorityChild();
            ActivatableNotificationView firstLowPriorityChild = getFirstLowPriorityChild();
            if (lastHighPriorityChild != null && firstLowPriorityChild != null) {
                notificationSection.setFirstVisibleChild(activatableNotificationView);
                notificationSection.setLastVisibleChild(lastHighPriorityChild);
                notificationSection2.setFirstVisibleChild(firstLowPriorityChild);
                notificationSection2.setLastVisibleChild(activatableNotificationView2);
            } else if (lastHighPriorityChild != null) {
                notificationSection.setFirstVisibleChild(activatableNotificationView);
                notificationSection.setLastVisibleChild(activatableNotificationView2);
                notificationSection2.setFirstVisibleChild(null);
                notificationSection2.setLastVisibleChild(null);
            } else {
                notificationSection.setFirstVisibleChild(null);
                notificationSection.setLastVisibleChild(null);
                notificationSection2.setFirstVisibleChild(activatableNotificationView);
                notificationSection2.setLastVisibleChild(activatableNotificationView2);
            }
            return (lastHighPriorityChild == lastVisibleChild && firstLowPriorityChild == firstVisibleChild) ? false : true;
        }
        notificationSection.setFirstVisibleChild(activatableNotificationView);
        notificationSection.setLastVisibleChild(activatableNotificationView2);
        return false;
    }

    @VisibleForTesting
    SectionHeaderView getGentleHeaderView() {
        return this.mGentleHeader;
    }

    private ActivatableNotificationView getFirstLowPriorityChild() {
        if (this.mGentleHeaderVisible) {
            return this.mGentleHeader;
        }
        return this.mFirstGentleNotif;
    }

    private ActivatableNotificationView getLastHighPriorityChild() {
        int childCount = this.mParent.getChildCount();
        ExpandableNotificationRow expandableNotificationRow = null;
        for (int i = 0; i < childCount; i++) {
            View childAt = this.mParent.getChildAt(i);
            if (childAt.getVisibility() != 8 && (childAt instanceof ExpandableNotificationRow)) {
                ExpandableNotificationRow expandableNotificationRow2 = (ExpandableNotificationRow) childAt;
                if (!expandableNotificationRow2.getEntry().isTopBucket()) {
                    break;
                }
                expandableNotificationRow = expandableNotificationRow2;
            }
        }
        return expandableNotificationRow;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGentleHeaderClick(View view) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.LAUNCHER");
            intent.setComponent(new ComponentName("com.coloros.notificationmanager", "com.coloros.notificationmanager.NotificationCenterActivity"));
            this.mActivityStarter.startActivity(intent, true);
            return;
        }
        this.mActivityStarter.startActivity(new Intent("android.settings.NOTIFICATION_SETTINGS"), true, true, 536870912);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClearGentleNotifsClick(View view) {
        View.OnClickListener onClickListener = this.mOnClearGentleNotifsClickListener;
        if (onClickListener != null) {
            onClickListener.onClick(view);
        }
    }
}
