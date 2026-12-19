package com.android.systemui.statusbar.phone;

import android.app.Fragment;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewStub;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import androidx.annotation.DimenRes;
import com.android.systemui.R;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import com.coloros.systemui.navbar.observer.NavVirtualKeyStateObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase;
import com.coloros.systemui.notification.extend.NotificationStackScrollLayoutExt;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationsQuickSettingsContainer extends NotificationsQuickSettingsContainerBase {
    private int mBottomPadding;
    private boolean mCustomizerAnimating;
    private boolean mHasViewsAboveShelf;
    private boolean mInflated;
    private View mKeyguardStatusBar;
    private boolean mQsExpanded;
    private FrameLayout mQsFrame;
    private NotificationStackScrollLayout mStackScroller;
    private int mStackScrollerMargin;
    private View mUserSwitcher;

    public NotificationsQuickSettingsContainer(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mQsFrame = (FrameLayout) findViewById(R.id.qs_frame);
        this.mStackScroller = (NotificationStackScrollLayout) findViewById(R.id.notification_stack_scroller);
        this.mStackScrollerMargin = ((FrameLayout.LayoutParams) this.mStackScroller.getLayoutParams()).bottomMargin;
        this.mKeyguardStatusBar = findViewById(R.id.keyguard_header);
        ViewStub viewStub = (ViewStub) findViewById(R.id.keyguard_user_switcher);
        viewStub.setOnInflateListener(this);
        this.mUserSwitcher = viewStub;
        setStackScrollerMarginBottom();
        NavStateObserver.getInstance().addListener(new IObserverListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationsQuickSettingsContainer$5_0IYENEzyt0TGkaS1AeiWDD3F0
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$onFinishInflate$0$NotificationsQuickSettingsContainer(z);
            }
        });
        NavVirtualKeyStateObserver.getInstance().addListener(new IObserverListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationsQuickSettingsContainer$6yDiL6yORhAXhj2LAJU1U6E8DZM
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$onFinishInflate$1$NotificationsQuickSettingsContainer(z);
            }
        });
    }

    public /* synthetic */ void lambda$onFinishInflate$0$NotificationsQuickSettingsContainer(boolean z) {
        setStackScrollerMarginBottom();
    }

    public /* synthetic */ void lambda$onFinishInflate$1$NotificationsQuickSettingsContainer(boolean z) {
        setStackScrollerMarginBottom();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        FragmentHostManager.get(this).addTagListener(QS.TAG, this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        FragmentHostManager.get(this).removeTagListener(QS.TAG, this);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        reloadWidth(this.mQsFrame, R.dimen.qs_panel_width);
        reloadWidth(this.mStackScroller, R.dimen.notification_panel_width);
        setStackScrollerMarginBottom();
    }

    private void reloadWidth(View view, @DimenRes int i) {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) view.getLayoutParams();
        layoutParams.width = getResources().getDimensionPixelSize(i);
        view.setLayoutParams(layoutParams);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        this.mBottomPadding = windowInsets.getStableInsetBottom();
        setPadding(0, 0, 0, this.mBottomPadding);
        return windowInsets;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0033  */
    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View view, long j) {
        boolean z = this.mInflated && this.mUserSwitcher.getVisibility() == 0;
        boolean z2 = this.mKeyguardStatusBar.getVisibility() == 0;
        boolean z3 = this.mHasViewsAboveShelf;
        View view2 = z3 ? this.mStackScroller : this.mQsFrame;
        View view3 = !z3 ? this.mStackScroller : this.mQsFrame;
        if (view == this.mQsFrame) {
            if (z && z2) {
                view3 = this.mUserSwitcher;
            } else if (z2) {
                view3 = this.mKeyguardStatusBar;
            } else if (z) {
                view3 = this.mUserSwitcher;
            }
            return super.drawChild(canvas, view3, j);
        }
        if (view == this.mStackScroller) {
            if (z && z2) {
                view2 = this.mKeyguardStatusBar;
            } else if (z2 || z) {
                view2 = view3;
            }
            return super.drawChild(canvas, view2, j);
        }
        if (view == this.mUserSwitcher) {
            if (!z || !z2) {
                view3 = view2;
            }
            return super.drawChild(canvas, view3, j);
        }
        if (view == this.mKeyguardStatusBar) {
            return super.drawChild(canvas, view2, j);
        }
        return super.drawChild(canvas, view, j);
    }

    @Override // com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase, android.view.ViewStub.OnInflateListener
    public void onInflate(ViewStub viewStub, View view) {
        if (viewStub == this.mUserSwitcher) {
            this.mUserSwitcher = view;
            this.mInflated = true;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase, com.android.systemui.fragments.FragmentHostManager.FragmentListener
    public void onFragmentViewCreated(String str, Fragment fragment) {
        ((QS) fragment).setContainer(this);
    }

    public void setQsExpanded(boolean z) {
        if (this.mQsExpanded != z) {
            this.mQsExpanded = z;
            invalidate();
        }
    }

    public void setCustomizerAnimating(boolean z) {
        if (this.mCustomizerAnimating != z) {
            this.mCustomizerAnimating = z;
            invalidate();
        }
    }

    @Override // com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase
    public void setCustomizerShowing(boolean z) {
        super.setCustomizerShowing(z);
        if (z) {
            setPadding(0, 0, 0, 0);
            setBottomMargin(this.mStackScroller, 0);
        } else {
            setPadding(0, 0, 0, this.mBottomPadding);
            setBottomMargin(this.mStackScroller, this.mStackScrollerMargin);
        }
        this.mStackScroller.setQsCustomizerShowing(z);
    }

    private void setBottomMargin(View view, int i) {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) view.getLayoutParams();
        layoutParams.bottomMargin = i;
        view.setLayoutParams(layoutParams);
    }

    @Override // com.coloros.systemui.notification.base.NotificationsQuickSettingsContainerBase, com.android.systemui.statusbar.notification.AboveShelfObserver.HasViewAboveShelfChangedListener
    public void onHasViewsAboveShelfChanged(boolean z) {
        this.mHasViewsAboveShelf = z;
        invalidate();
    }

    /* JADX WARN: Code duplicated, block: B:46:0x01b2  */
    /* JADX WARN: Code duplicated, block: B:53:0x0234  */
    /* JADX WARN: Instruction removed from duplicated block: B:46:0x01b2, please report this as an issue */
    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        String str;
        float fMin;
        ActivatableNotificationView activatableNotificationView;
        float y;
        int iMin;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationPanelView notificationPanelView = (NotificationPanelView) this.mParent;
            if (!notificationPanelView.isPanelVisibleBecauseOfHeadsUp()) {
                boolean zIsHeadsUpTransition = this.mStackScroller.isHeadsUpTransition();
                float expandedHeight = this.mStackScroller.getExpandedHeight();
                int layoutHeight = this.mStackScroller.getLayoutHeight();
                float stackTranslation = this.mStackScroller.getStackTranslation();
                int topPadding = this.mStackScroller.getTopPadding();
                int notGoneChildCount = this.mStackScroller.getNotGoneChildCount();
                boolean zIsQsExpanded = this.mStackScroller.isQsExpanded();
                int contentHeight = this.mStackScroller.getContentHeight();
                float appearEndPosition = this.mStackScroller.getAppearEndPosition();
                int width = (getWidth() - this.mStackScroller.getWidth()) / 2;
                float translationX = this.mStackScroller.getTranslationX();
                float currentOverScrolledPixels = this.mStackScroller.getCurrentOverScrolledPixels(false);
                float rubberBandFactor = this.mStackScroller.getRubberBandFactor(false);
                boolean zIsCurrentlyAnimating = this.mStackScroller.isCurrentlyAnimating();
                ActivatableNotificationView lastVisibleView = this.mStackScroller.getLastVisibleView();
                boolean z = LogUtil.sInternal;
                String str2 = NotificationsQuickSettingsContainerBase.TAG;
                if (z) {
                    String str3 = "dispatchDraw--headsUpTransition: " + zIsHeadsUpTransition + "--expandedHeight: " + expandedHeight + "--currentStackHeight: " + layoutHeight + "--stackTranslation: " + stackTranslation + "--topPadding: " + topPadding + "--notGoneChildCount: " + notGoneChildCount + "--qsExpanded: " + zIsQsExpanded + "--contentHeight: " + contentHeight + "--appearEndPosition: " + appearEndPosition + "--panelHorizontalPadding: " + width + "--overScrollPixels: " + currentOverScrolledPixels + "--animating: " + zIsCurrentlyAnimating + "--rubberBandFactor: " + rubberBandFactor + "--mStatusBarStateController.getState(): " + this.mStatusBarStateController.getState();
                    str2 = NotificationsQuickSettingsContainerBase.TAG;
                    str = LogUtil.TAG_NOTIFICATION;
                    LogUtil.internal(str, str2, str3);
                } else {
                    str = LogUtil.TAG_NOTIFICATION;
                }
                if (zIsHeadsUpTransition) {
                    fMin = expandedHeight < appearEndPosition ? topPadding + stackTranslation + layoutHeight : Math.max(expandedHeight, topPadding + this.mStackScroller.getPinnedHeadsUpHeight());
                } else if (this.mStatusBarStateController.getState() == 1) {
                    float qsExpansionFraction = notificationPanelView.getQsExpansionFraction();
                    float qsExpansionHeight = notificationPanelView.getQsExpansionHeight();
                    NotificationStackScrollLayoutExt notificationStackScrollLayoutExt = (NotificationStackScrollLayoutExt) NotificationCenterManager.getInstance().getExt(NotificationStackScrollLayoutExt.class);
                    fMin = (qsExpansionFraction <= 0.0f || notificationStackScrollLayoutExt == null || notificationStackScrollLayoutExt.hasKeyguardNotification(this.mStackScroller) || this.mStackScroller.getNotificationShelf().getVisibility() == 0) ? Math.min(expandedHeight, layoutHeight) : qsExpansionHeight;
                } else if (notGoneChildCount == 0) {
                    fMin = topPadding + stackTranslation;
                } else if (zIsQsExpanded) {
                    if (this.mIsCustomizerShowing) {
                        iMin = Math.max(contentHeight, layoutHeight);
                    } else {
                        iMin = Math.min(contentHeight, layoutHeight);
                    }
                    fMin = iMin;
                } else if (zIsCurrentlyAnimating && lastVisibleView != null) {
                    if (lastVisibleView.getY() < topPadding) {
                        activatableNotificationView = lastVisibleView;
                        if (activatableNotificationView instanceof NotificationShelf) {
                            y = topPadding + activatableNotificationView.getActualHeight();
                        }
                        if (LogUtil.sInternal) {
                            LogUtil.internal(str, str2, "dispatchDraw--lastVisibleView.getY(): " + activatableNotificationView.getY() + "---lastVisibleView.getActualHeight(): " + activatableNotificationView.getActualHeight());
                        }
                        fMin = y;
                    } else {
                        activatableNotificationView = lastVisibleView;
                    }
                    y = activatableNotificationView.getY() + activatableNotificationView.getActualHeight();
                    if (LogUtil.sInternal) {
                        LogUtil.internal(str, str2, "dispatchDraw--lastVisibleView.getY(): " + activatableNotificationView.getY() + "---lastVisibleView.getActualHeight(): " + activatableNotificationView.getActualHeight());
                    }
                    fMin = y;
                } else {
                    fMin = Math.min(Math.min(expandedHeight, layoutHeight), contentHeight);
                }
                if (this.mPath == null) {
                    this.mPath = new Path();
                }
                this.mPath.reset();
                this.mPath.addRoundRect(width + translationX, 0.0f, (getWidth() - width) + translationX, fMin - (currentOverScrolledPixels * rubberBandFactor), new float[]{0.0f, 0.0f, 0.0f, 0.0f, this.mCorner, this.mCorner, this.mCorner, this.mCorner}, Path.Direction.CCW);
                canvas.clipPath(this.mPath);
            }
        }
        super.dispatchDraw(canvas);
    }

    private int getBottomMarginSpecial(Configuration configuration) {
        if (configuration == null) {
            configuration = getResources().getConfiguration();
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        this.mContext.getDisplay().getMetrics(displayMetrics);
        if ((NavBarSettingsValueProxy.getNavType(this.mContext) == 0) && configuration.orientation == 1 && displayMetrics.densityDpi == 320) {
            this.mStackScrollerMargin = getResources().getDimensionPixelSize(R.dimen.close_handle_underlap_nav);
        } else {
            this.mStackScrollerMargin = getResources().getDimensionPixelSize(R.dimen.close_handle_underlap);
        }
        return this.mStackScrollerMargin;
    }

    private void setStackScrollerMarginBottom() {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, NotificationsQuickSettingsContainerBase.TAG, "getNavState():" + NavStateObserver.getInstance().getNavState() + " getNavVirtualKeyState:" + NavVirtualKeyStateObserver.getInstance().getNavVirtualKeyState());
        Configuration configuration = getResources().getConfiguration();
        int i = configuration.orientation;
        this.mStackScrollerMargin = getResources().getDimensionPixelSize(R.dimen.close_handle_underlap);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (RealmeFeatureOption.isRealme()) {
                this.mStackScrollerMargin = getBottomMarginSpecial(configuration);
            } else {
                boolean z = NavBarSettingsValueProxy.getNavType(this.mContext) == 0;
                if (this.mContext.getResources().getDisplayMetrics().densityDpi > 660 && z && i == 1) {
                    this.mStackScrollerMargin = getResources().getDimensionPixelSize(R.dimen.close_handle_underlap_ext);
                }
            }
        }
        if (NavStateObserver.getInstance().getNavState() == 1 && NavVirtualKeyStateObserver.getInstance().getNavVirtualKeyState() == 1 && i == 1) {
            int navHeight = getNavHeight();
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, NotificationsQuickSettingsContainerBase.TAG, "setStackScrollerMarginBottom-navHeight=" + navHeight);
            this.mStackScrollerMargin = this.mStackScrollerMargin + navHeight;
        }
        setBottomMargin(this.mStackScroller, this.mStackScrollerMargin);
    }

    private int getNavHeight() {
        return getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height);
    }
}
