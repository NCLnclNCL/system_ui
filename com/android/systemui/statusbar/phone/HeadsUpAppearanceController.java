package com.android.systemui.statusbar.phone;

import android.graphics.Point;
import android.graphics.Rect;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.widget.ViewClippingUtil;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.CrossFadeHelper;
import com.android.systemui.statusbar.HeadsUpStatusBarView;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.policy.OnHeadsUpChangedListener;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class HeadsUpAppearanceController implements OnHeadsUpChangedListener, DarkIconDispatcher.DarkReceiver {
    public static final int CONTENT_FADE_DELAY = 100;
    public static final int CONTENT_FADE_DURATION = 110;
    private boolean mAnimationsEnabled;
    private final View mCenteredIconView;
    private final View mClockView;
    private final DarkIconDispatcher mDarkIconDispatcher;

    @VisibleForTesting
    float mExpandFraction;

    @VisibleForTesting
    float mExpandedHeight;
    private final HeadsUpManagerPhone mHeadsUpManager;
    private final HeadsUpStatusBarView mHeadsUpStatusBarView;

    @VisibleForTesting
    boolean mIsExpanded;
    private final NotificationIconAreaController mNotificationIconAreaController;
    private final View mOperatorNameView;
    private final NotificationPanelView mPanelView;
    private final ViewClippingUtil.ClippingParameters mParentClippingParams;
    Point mPoint;
    private final BiConsumer<Float, Float> mSetExpandedHeight;
    private final Consumer<ExpandableNotificationRow> mSetTrackingHeadsUp;
    private boolean mShown;
    private final View.OnLayoutChangeListener mStackScrollLayoutChangeListener;
    private final NotificationStackScrollLayout mStackScroller;
    private ExpandableNotificationRow mTrackedChild;
    private final Runnable mUpdatePanelTranslation;

    public /* synthetic */ void lambda$new$0$HeadsUpAppearanceController(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        updatePanelTranslation();
    }

    public HeadsUpAppearanceController(NotificationIconAreaController notificationIconAreaController, HeadsUpManagerPhone headsUpManagerPhone, View view) {
        this(notificationIconAreaController, headsUpManagerPhone, (HeadsUpStatusBarView) view.findViewById(R.id.heads_up_status_bar_view), (NotificationStackScrollLayout) view.findViewById(R.id.notification_stack_scroller), (NotificationPanelView) view.findViewById(R.id.notification_panel), view.findViewById(R.id.clock), view.findViewById(R.id.operator_name_frame), view.findViewById(R.id.centered_icon_area));
    }

    @VisibleForTesting
    public HeadsUpAppearanceController(NotificationIconAreaController notificationIconAreaController, HeadsUpManagerPhone headsUpManagerPhone, HeadsUpStatusBarView headsUpStatusBarView, NotificationStackScrollLayout notificationStackScrollLayout, NotificationPanelView notificationPanelView, View view, View view2, View view3) {
        this.mSetTrackingHeadsUp = new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$u27UVgFXO2Fq-gY8QI0m_qAQyl8
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.setTrackingHeadsUp((ExpandableNotificationRow) obj);
            }
        };
        this.mUpdatePanelTranslation = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$22QZFjoGlQJQoKOrFe-bHbZltB4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updatePanelTranslation();
            }
        };
        this.mSetExpandedHeight = new BiConsumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$DialNTWPBOn27MISeLu6p9klZxI
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                this.f$0.setExpandedHeight(((Float) obj).floatValue(), ((Float) obj2).floatValue());
            }
        };
        this.mStackScrollLayoutChangeListener = new View.OnLayoutChangeListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$hwNOwOgXItDjQM7QwL00pigpnrk
            @Override // android.view.View.OnLayoutChangeListener
            public final void onLayoutChange(View view4, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                this.f$0.lambda$new$0$HeadsUpAppearanceController(view4, i, i2, i3, i4, i5, i6, i7, i8);
            }
        };
        this.mParentClippingParams = new ViewClippingUtil.ClippingParameters() { // from class: com.android.systemui.statusbar.phone.HeadsUpAppearanceController.1
            public boolean shouldFinish(View view4) {
                return view4.getId() == R.id.status_bar;
            }
        };
        this.mAnimationsEnabled = true;
        this.mNotificationIconAreaController = notificationIconAreaController;
        this.mHeadsUpManager = headsUpManagerPhone;
        this.mHeadsUpManager.addListener(this);
        this.mHeadsUpStatusBarView = headsUpStatusBarView;
        this.mCenteredIconView = view3;
        headsUpStatusBarView.setOnDrawingRectChangedListener(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$1d3l5klDiH8maZOdHwrJBKgigPE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$1$HeadsUpAppearanceController();
            }
        });
        this.mStackScroller = notificationStackScrollLayout;
        this.mPanelView = notificationPanelView;
        notificationPanelView.addTrackingHeadsUpListener(this.mSetTrackingHeadsUp);
        notificationPanelView.addVerticalTranslationListener(this.mUpdatePanelTranslation);
        notificationPanelView.setHeadsUpAppearanceController(this);
        this.mStackScroller.addOnExpandedHeightListener(this.mSetExpandedHeight);
        this.mStackScroller.addOnLayoutChangeListener(this.mStackScrollLayoutChangeListener);
        this.mStackScroller.setHeadsUpAppearanceController(this);
        this.mClockView = view;
        this.mOperatorNameView = view2;
        this.mDarkIconDispatcher = (DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class);
        this.mDarkIconDispatcher.addDarkReceiver(this);
        this.mHeadsUpStatusBarView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.systemui.statusbar.phone.HeadsUpAppearanceController.2
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view4, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                if (HeadsUpAppearanceController.this.shouldBeVisible()) {
                    HeadsUpAppearanceController.this.updateTopEntry();
                    HeadsUpAppearanceController.this.mStackScroller.requestLayout();
                }
                HeadsUpAppearanceController.this.mHeadsUpStatusBarView.removeOnLayoutChangeListener(this);
            }
        });
    }

    public /* synthetic */ void lambda$new$1$HeadsUpAppearanceController() {
        updateIsolatedIconLocation(true);
    }

    public void destroy() {
        this.mHeadsUpManager.removeListener(this);
        this.mHeadsUpStatusBarView.setOnDrawingRectChangedListener(null);
        this.mPanelView.removeTrackingHeadsUpListener(this.mSetTrackingHeadsUp);
        this.mPanelView.removeVerticalTranslationListener(this.mUpdatePanelTranslation);
        this.mPanelView.setHeadsUpAppearanceController(null);
        this.mStackScroller.removeOnExpandedHeightListener(this.mSetExpandedHeight);
        this.mStackScroller.removeOnLayoutChangeListener(this.mStackScrollLayoutChangeListener);
        this.mDarkIconDispatcher.removeDarkReceiver(this);
    }

    private void updateIsolatedIconLocation(boolean z) {
        this.mNotificationIconAreaController.setIsolatedIconLocation(this.mHeadsUpStatusBarView.getIconDrawingRect(), z);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinned(NotificationEntry notificationEntry) {
        updateTopEntry();
        lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController(notificationEntry);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController(notificationEntry);
        }
    }

    private void updateHeadsUpBackground() {
        this.mHeadsUpManager.getAllEntries().forEach(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$hT_w3ukCyh6y9jXSgXiSRlD2loE
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController((NotificationEntry) obj);
            }
        });
    }

    /* JADX INFO: renamed from: updateHeadsUpBackground, reason: merged with bridge method [inline-methods] */
    public void lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController(NotificationEntry notificationEntry) {
        float f;
        ExpandableNotificationRow row = notificationEntry.getRow();
        if (row.isPinned() || row.isHeadsUpAnimatingAway() || row == this.mTrackedChild) {
            f = this.mExpandFraction;
            if (f <= 0.0f) {
                f = 0.0f;
            }
        } else {
            f = 1.0f;
        }
        if (row.getPrivateLayout() != null) {
            row.getPrivateLayout().updateBackground(f);
        }
        if (row.getPublicLayout() != null) {
            row.getPublicLayout().updateBackground(f);
        }
    }

    private int getRtlTranslation() {
        int i;
        if (this.mPoint == null) {
            this.mPoint = new Point();
        }
        if (this.mStackScroller.getDisplay() != null) {
            this.mStackScroller.getDisplay().getRealSize(this.mPoint);
            i = this.mPoint.x;
        } else {
            i = 0;
        }
        WindowInsets rootWindowInsets = this.mStackScroller.getRootWindowInsets();
        DisplayCutout displayCutout = rootWindowInsets != null ? rootWindowInsets.getDisplayCutout() : null;
        int stableInsetLeft = rootWindowInsets != null ? rootWindowInsets.getStableInsetLeft() : 0;
        int stableInsetRight = rootWindowInsets != null ? rootWindowInsets.getStableInsetRight() : 0;
        return ((Math.max(stableInsetLeft, displayCutout != null ? displayCutout.getSafeInsetLeft() : 0) + this.mStackScroller.getRight()) + Math.max(stableInsetRight, displayCutout != null ? displayCutout.getSafeInsetRight() : 0)) - i;
    }

    public void updatePanelTranslation() {
        int left;
        if (this.mStackScroller.isLayoutRtl()) {
            left = getRtlTranslation();
        } else {
            left = this.mStackScroller.getLeft();
        }
        this.mHeadsUpStatusBarView.setPanelTranslation(left + this.mStackScroller.getTranslationX());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:26:0x0068  */
    public void updateTopEntry() {
        boolean z;
        boolean z2;
        NotificationEntry topEntry = (this.mIsExpanded || !this.mHeadsUpManager.hasPinnedHeadsUp()) ? null : this.mHeadsUpManager.getTopEntry();
        NotificationEntry showingEntry = this.mHeadsUpStatusBarView.getShowingEntry();
        this.mHeadsUpStatusBarView.setEntry(topEntry);
        if (topEntry != showingEntry) {
            if (topEntry == null) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).setViewVisibleByHeadsUp(true);
                }
                setShown(false);
                z2 = this.mIsExpanded;
            } else {
                if (showingEntry == null) {
                    if (ColorOSFeatureOption.isColorOSStyle()) {
                        ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).setViewVisibleByHeadsUp(false);
                    }
                    setShown(true);
                    z2 = this.mIsExpanded;
                } else {
                    z = false;
                }
                updateIsolatedIconLocation(false);
                this.mNotificationIconAreaController.showIconIsolated(topEntry != null ? topEntry.icon : null, z);
            }
            z = !z2;
            updateIsolatedIconLocation(false);
            this.mNotificationIconAreaController.showIconIsolated(topEntry != null ? topEntry.icon : null, z);
        }
    }

    private void setShown(boolean z) {
        if (this.mShown != z) {
            this.mShown = z;
            if (z) {
                updateParentClipping(false);
                this.mHeadsUpStatusBarView.setVisibility(0);
                show(this.mHeadsUpStatusBarView);
                if (!StatusBarFeatureOption.isCircleBatteryView() || !((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setCircleBatteryVisibleByHeadsUp(false)) {
                    hide(this.mClockView, 4);
                }
                if (this.mCenteredIconView.getVisibility() != 8) {
                    hide(this.mCenteredIconView, 4);
                }
                View view = this.mOperatorNameView;
                if (view != null) {
                    hide(view, 4);
                    return;
                }
                return;
            }
            if (!StatusBarFeatureOption.isCircleBatteryView() || !((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setCircleBatteryVisibleByHeadsUp(true)) {
                show(this.mClockView);
            }
            if (this.mCenteredIconView.getVisibility() != 8) {
                show(this.mCenteredIconView);
            }
            View view2 = this.mOperatorNameView;
            if (view2 != null) {
                show(view2);
            }
            hide(this.mHeadsUpStatusBarView, 8, new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$5yJ6zXPrjSk_KB2fbcTxEu2j2TI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setShown$3$HeadsUpAppearanceController();
                }
            });
        }
    }

    public /* synthetic */ void lambda$setShown$3$HeadsUpAppearanceController() {
        updateParentClipping(true);
    }

    private void updateParentClipping(boolean z) {
        ViewClippingUtil.setClippingDeactivated(this.mHeadsUpStatusBarView, !z, this.mParentClippingParams);
    }

    private void hide(View view, int i) {
        hide(view, i, null);
    }

    private void hide(final View view, final int i, final Runnable runnable) {
        if (this.mAnimationsEnabled) {
            CrossFadeHelper.fadeOut(view, 110L, 0, new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$0bcvEqUzxr8DAGZB7IQ47gZ8Z9k
                @Override // java.lang.Runnable
                public final void run() {
                    HeadsUpAppearanceController.lambda$hide$4(view, i, runnable);
                }
            });
            return;
        }
        view.setVisibility(i);
        if (runnable != null) {
            runnable.run();
        }
    }

    static /* synthetic */ void lambda$hide$4(View view, int i, Runnable runnable) {
        view.setVisibility(i);
        if (runnable != null) {
            runnable.run();
        }
    }

    private void show(View view) {
        if (this.mAnimationsEnabled) {
            CrossFadeHelper.fadeIn(view, 110L, 100);
        } else {
            view.setVisibility(0);
        }
    }

    @VisibleForTesting
    void setAnimationsEnabled(boolean z) {
        this.mAnimationsEnabled = z;
    }

    @VisibleForTesting
    public boolean isShown() {
        return this.mShown;
    }

    public boolean shouldBeVisible() {
        return !this.mIsExpanded && this.mHeadsUpManager.hasPinnedHeadsUp();
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpUnPinned(NotificationEntry notificationEntry) {
        updateTopEntry();
        lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController(notificationEntry);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController(notificationEntry);
        }
    }

    public void setExpandedHeight(float f, float f2) {
        boolean z = f != this.mExpandedHeight;
        this.mExpandedHeight = f;
        this.mExpandFraction = f2;
        boolean z2 = f > 0.0f;
        if (z) {
            updateHeadsUpHeaders();
            if (ColorOSFeatureOption.isColorOSStyle()) {
                updateHeadsUpBackground();
            }
        }
        if (z2 != this.mIsExpanded) {
            this.mIsExpanded = z2;
            updateTopEntry();
        }
    }

    public void setTrackingHeadsUp(ExpandableNotificationRow expandableNotificationRow) {
        ExpandableNotificationRow expandableNotificationRow2 = this.mTrackedChild;
        this.mTrackedChild = expandableNotificationRow;
        if (expandableNotificationRow2 != null) {
            lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController(expandableNotificationRow2.getEntry());
            if (ColorOSFeatureOption.isColorOSStyle()) {
                lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController(expandableNotificationRow2.getEntry());
            }
        }
    }

    private void updateHeadsUpHeaders() {
        this.mHeadsUpManager.getAllEntries().forEach(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HeadsUpAppearanceController$6gdN5vZzycQ9pGJbSu0YlEBwzK4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController((NotificationEntry) obj);
            }
        });
    }

    /* JADX INFO: renamed from: updateHeader, reason: merged with bridge method [inline-methods] */
    public void lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController(NotificationEntry notificationEntry) {
        ExpandableNotificationRow row = notificationEntry.getRow();
        row.setHeaderVisibleAmount((row.isPinned() || row.isHeadsUpAnimatingAway() || row == this.mTrackedChild) ? this.mExpandFraction : 1.0f);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mHeadsUpStatusBarView.onDarkChanged(rect, f, i);
    }

    public void setPublicMode(boolean z) {
        this.mHeadsUpStatusBarView.setPublicMode(z);
        updateTopEntry();
    }

    void readFrom(HeadsUpAppearanceController headsUpAppearanceController) {
        if (headsUpAppearanceController != null) {
            this.mTrackedChild = headsUpAppearanceController.mTrackedChild;
            this.mExpandedHeight = headsUpAppearanceController.mExpandedHeight;
            this.mIsExpanded = headsUpAppearanceController.mIsExpanded;
            this.mExpandFraction = headsUpAppearanceController.mExpandFraction;
        }
    }

    public float getExpandFraction() {
        return this.mExpandFraction;
    }
}
