package com.android.systemui.statusbar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.SystemProperties;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.util.ContrastColorUtil;
import com.android.systemui.Dependency;
import com.android.systemui.FontSizeUtils;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.notification.NotificationUtils;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.notification.row.FooterViewButton;
import com.android.systemui.statusbar.notification.stack.AmbientState;
import com.android.systemui.statusbar.notification.stack.AnimationProperties;
import com.android.systemui.statusbar.notification.stack.ExpandableViewState;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.notification.stack.ViewState;
import com.android.systemui.statusbar.phone.NotificationIconContainer;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.NotificationShelfBase;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.notification.usb.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationShelf extends NotificationShelfBase implements View.OnLayoutChangeListener, StatusBarStateController.StateListener {
    private static final long SHELF_IN_TRANSLATION_DURATION = 200;
    private static final String TAG = "NotificationShelf";
    private static final int TAG_CONTINUOUS_CLIPPING = 2131362252;
    private AmbientState mAmbientState;
    private boolean mAnimationsEnabled;
    private Rect mClipRect;
    private NotificationIconContainer mCollapsedIcons;
    private int mCutoutHeight;
    private float mDarkShelfIconSize;
    private float mDarkShelfPadding;
    private float mFirstElementRoundness;
    private int mGapHeight;
    private boolean mHasItemsInStableShelf;
    private boolean mHideBackground;
    private NotificationStackScrollLayout mHostLayout;
    private int mIconAppearTopPadding;
    private int mIconSize;
    private boolean mInteractive;
    private int mMaxLayoutHeight;
    private float mMaxShelfEnd;
    private boolean mNoAnimationsInThisFrame;
    private int mNotGoneIndex;
    private float mOpenedAmount;
    private int mPaddingBetweenElements;
    private int mRelativeOffset;
    private int mScrollFastThreshold;
    private int mShelfAppearTranslation;
    private NotificationIconContainer mShelfIcons;
    private boolean mShowNotificationShelf;
    private int mStatusBarHeight;
    private int mStatusBarPaddingStart;
    private int mStatusBarState;
    private int[] mTmp;
    private static final boolean USE_ANIMATIONS_WHEN_OPENING = SystemProperties.getBoolean("debug.icon_opening_animations", true);
    private static final boolean ICON_ANMATIONS_WHILE_SCROLLING = SystemProperties.getBoolean("debug.icon_scroll_animations", true);

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public boolean hasNoContentHeight() {
        return true;
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView, android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public NotificationShelf(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTmp = new int[2];
        this.mAnimationsEnabled = true;
        this.mClipRect = new Rect();
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, android.view.View
    @VisibleForTesting
    public void onFinishInflate() {
        super.onFinishInflate();
        this.mShelfIcons = (NotificationIconContainer) findViewById(R.id.content);
        this.mShelfIcons.setClipChildren(false);
        this.mShelfIcons.setClipToPadding(false);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mShelfIcons.setStowLayout(this.mStowLayout);
            this.mCleanAllBtn = (FooterViewButton) findViewById(R.id.shelf_dismiss_text);
            this.mStowLayout = (RelativeLayout) findViewById(R.id.rl_shelf_stow_content);
            this.mStowIcon = (ImageView) findViewById(R.id.iv_more_icon);
            this.mIbStowIcon = (ImageView) findViewById(R.id.ib_show_stow);
            setStowContentVisible(false);
            this.mCleanAllBtn.setTextSize(0, getContext().getResources().getDimensionPixelSize(R.dimen.notification_footer_dismiss_text_size));
            this.mCleanAllBtn.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.NotificationShelf.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    NotificationShelf.this.mHostLayout.clearNotifications(0, true);
                }
            });
        }
        setClipToActualHeight(false);
        setClipChildren(false);
        setClipToPadding(false);
        this.mShelfIcons.setIsStaticLayout(false);
        setBottomRoundness(1.0f, false);
        initDimens();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this, 3);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this);
    }

    public void bind(AmbientState ambientState, NotificationStackScrollLayout notificationStackScrollLayout) {
        final NotificationStackScrollLayout notificationStackScrollLayout2;
        this.mAmbientState = ambientState;
        this.mHostLayout = notificationStackScrollLayout;
        if (!ColorOSFeatureOption.isColorOSStyle() || (notificationStackScrollLayout2 = this.mHostLayout) == null) {
            return;
        }
        notificationStackScrollLayout2.getClass();
        setStowButtonClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.-$$Lambda$8YfEjjqRPrEPxgR0N5xXN2MOhDk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                notificationStackScrollLayout2.showStowedNotification(view);
            }
        });
    }

    private void initDimens() {
        Resources resources = getResources();
        this.mIconAppearTopPadding = resources.getDimensionPixelSize(R.dimen.notification_icon_appear_padding);
        this.mStatusBarHeight = resources.getDimensionPixelOffset(R.dimen.status_bar_height);
        this.mStatusBarPaddingStart = resources.getDimensionPixelOffset(R.dimen.status_bar_padding_start);
        this.mPaddingBetweenElements = resources.getDimensionPixelSize(R.dimen.notification_divider_height);
        this.mShelfAppearTranslation = resources.getDimensionPixelSize(R.dimen.shelf_appear_translation);
        this.mDarkShelfPadding = resources.getDimensionPixelSize(R.dimen.widget_bottom_separator_padding);
        this.mDarkTopPadding = (int) TypedValue.applyDimension(0, 1.0f, resources.getDisplayMetrics());
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        layoutParams.height = resources.getDimensionPixelOffset(R.dimen.notification_shelf_height);
        setLayoutParams(layoutParams);
        int dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.shelf_icon_container_padding);
        this.mShelfIcons.setPadding(dimensionPixelOffset, 0, dimensionPixelOffset, 0);
        this.mScrollFastThreshold = resources.getDimensionPixelOffset(R.dimen.scroll_fast_threshold);
        this.mShowNotificationShelf = resources.getBoolean(R.bool.config_showNotificationShelf);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mIconSize = resources.getDimensionPixelSize(R.dimen.status_bar_notification_icon_size);
        } else {
            this.mIconSize = resources.getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_icon_size);
        }
        this.mDarkShelfIconSize = resources.getDimensionPixelOffset(R.dimen.dark_shelf_icon_size);
        this.mGapHeight = resources.getDimensionPixelSize(R.dimen.qs_notification_padding);
        if (this.mShowNotificationShelf) {
            return;
        }
        setVisibility(8);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        initDimens();
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mCleanAllBtn == null || this.mStowIcon == null || this.mIbStowIcon == null) {
            return;
        }
        this.mCleanAllBtn.setTextSize(0, getContext().getResources().getDimensionPixelSize(R.dimen.notification_footer_dismiss_text_size));
        this.mStowIcon.setImageDrawable(getResources().getDrawable(R.drawable.ic_notification_more));
        this.mIbStowIcon.setImageDrawable(getResources().getDrawable(R.drawable.ic_notification_show_stow));
        try {
            ColorStateList colorStateList = getResources().getColorStateList(R.color.notification_action_button_text_color_selector, getContext().getTheme());
            if (colorStateList == null || this.mCleanAllBtn == null) {
                return;
            }
            this.mCleanAllBtn.setTextColor(colorStateList);
            this.mCleanAllBtn.setText(R.string.clear_all_notifications_text);
            this.mCleanAllBtn.setContentDescription(this.mContext.getString(R.string.accessibility_clear_all));
        } catch (Exception unused) {
            int color2 = getResources().getColor(R.color.quick_settings_normal_text_color, getContext().getTheme());
            if (this.mCleanAllBtn != null) {
                this.mCleanAllBtn.setTextColor(color2);
                this.mCleanAllBtn.setText(R.string.clear_all_notifications_text);
                this.mCleanAllBtn.setContentDescription(this.mContext.getString(R.string.accessibility_clear_all));
            }
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    public void onDensityOrFontScaleChanged() {
        super.onDensityOrFontScaleChanged();
        FontSizeUtils.updateFontSize(this.mCleanAllBtn, R.dimen.notification_footer_dismiss_text_size);
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setDark(boolean z, boolean z2, long j) {
        if (this.mDark == z) {
            return;
        }
        super.setDark(z, z2, j);
        this.mShelfIcons.setDark(z, z2, j);
        updateInteractiveness();
        updateOutline();
    }

    public void fadeInTranslating() {
        this.mShelfIcons.setTranslationY(-this.mShelfAppearTranslation);
        this.mShelfIcons.setAlpha(0.0f);
        this.mShelfIcons.animate().setInterpolator(Interpolators.DECELERATE_QUINT).translationY(0.0f).setDuration(200L).start();
        this.mShelfIcons.animate().alpha(1.0f).setInterpolator(Interpolators.LINEAR).setDuration(200L).start();
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    protected View getContentView() {
        return this.mShelfIcons;
    }

    public NotificationIconContainer getShelfIcons() {
        return this.mShelfIcons;
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public ExpandableViewState createExpandableViewState() {
        return new ShelfState();
    }

    public void updateState(AmbientState ambientState) {
        ExpandableViewState expandableViewState;
        ActivatableNotificationView lastVisibleBackgroundChild = ambientState.getLastVisibleBackgroundChild();
        ShelfState shelfState = (ShelfState) getViewState();
        boolean z = true;
        boolean zShouldShowingStowIcon = lastVisibleBackgroundChild == null ? ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldShowingStowIcon(this.mHostLayout.getEntryManager().getNotificationData().getNotificationsForCurrentUser()) : true;
        if (this.mShowNotificationShelf && zShouldShowingStowIcon) {
            float innerHeight = ambientState.getInnerHeight() + ambientState.getTopPadding() + ambientState.getStackTranslation();
            if (lastVisibleBackgroundChild != null) {
                expandableViewState = lastVisibleBackgroundChild.getViewState();
            } else {
                expandableViewState = new ExpandableViewState();
                expandableViewState.yTranslation = innerHeight;
                expandableViewState.height = getIntrinsicHeight();
            }
            float intrinsicHeight = expandableViewState.yTranslation + expandableViewState.height;
            if (ColorOSFeatureOption.isColorOSStyle() && !this.mHostLayout.isHeadsUpAnimatingAway() && !this.mHostLayout.isHeadsUpTransition() && !this.mHostLayout.onKeyguard()) {
                if (!this.mHostLayout.isInHeadsUpPinnedMode()) {
                    intrinsicHeight = expandableViewState.yTranslation + expandableViewState.height + getIntrinsicHeight() + this.mPaddingBetweenElements;
                    if (this.mDark) {
                        intrinsicHeight = expandableViewState.yTranslation + expandableViewState.height + getIntrinsicHeight() + this.mDarkTopPadding;
                    }
                } else if (this.mHostLayout.isInHeadsUpPinnedMode() && this.mHostLayout.getHeadsUpAppearanceController().getExpandFraction() == 1.0f) {
                    LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Bug-Trace: 2869059-- fixed pinned status");
                    this.mHostLayout.getHeadsUpManager().unpinAll(true);
                }
            }
            shelfState.copyFrom(expandableViewState);
            shelfState.height = getIntrinsicHeight();
            shelfState.yTranslation = Math.max(Math.min(intrinsicHeight, innerHeight) - shelfState.height, getFullyClosedTranslation()) + (this.mDarkShelfPadding * (this.mAmbientState.hasPulsingNotifications() ? 0.0f : this.mAmbientState.getDarkAmount()));
            shelfState.zTranslation = ambientState.getBaseZHeight();
            shelfState.openedAmount = Math.min(1.0f, (shelfState.yTranslation - getFullyClosedTranslation()) / ((getIntrinsicHeight() * 2) + this.mCutoutHeight));
            shelfState.clipTopAmount = 0;
            shelfState.alpha = 1.0f;
            shelfState.belowSpeedBump = this.mAmbientState.getSpeedBumpIndex() == 0;
            shelfState.hideSensitive = false;
            shelfState.xTranslation = getTranslationX();
            if (this.mNotGoneIndex != -1) {
                shelfState.notGoneIndex = Math.min(shelfState.notGoneIndex, this.mNotGoneIndex);
            }
            shelfState.hasItemsInStableShelf = expandableViewState.inShelf;
            if (this.mAmbientState.isShadeExpanded() && !this.mAmbientState.isQsCustomizerShowing()) {
                z = false;
            }
            shelfState.hidden = z;
            shelfState.maxShelfEnd = innerHeight;
            if (ColorOSFeatureOption.isColorOSStyle()) {
                if (this.mHostLayout.isInHeadsUpPinnedMode() || this.mHostLayout.isHeadsUpAnimatingAway() || this.mHostLayout.isHeadsUpTransition() || this.mHostLayout.onKeyguard()) {
                    shelfState.maxShelfEnd = innerHeight;
                } else {
                    shelfState.maxShelfEnd = intrinsicHeight;
                    shelfState.hidden = false;
                }
                if (lastVisibleBackgroundChild == null || !(lastVisibleBackgroundChild instanceof ExpandableNotificationRow) || !lastVisibleBackgroundChild.isAboveShelf() || getTranslationY() == shelfState.yTranslation) {
                    return;
                }
                setTranslationY(shelfState.yTranslation);
                return;
            }
            return;
        }
        shelfState.hidden = true;
        shelfState.location = 64;
        shelfState.hasItemsInStableShelf = false;
    }

    public void updateShelfStow(boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle() && !FeatureOption.isOppoVersionExp() && !z) {
            setStowContentVisible(((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldShowingStowIcon(this.mHostLayout.getEntryManager().getNotificationData().getNotificationsForCurrentUser()));
        } else {
            setStowContentVisible(false);
        }
    }

    /* JADX WARN: Code duplicated, block: B:104:0x01c2 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:105:0x01c4  */
    /* JADX WARN: Code duplicated, block: B:106:0x01c6  */
    /* JADX WARN: Code duplicated, block: B:108:0x01ce  */
    /* JADX WARN: Code duplicated, block: B:113:0x01dc  */
    /* JADX WARN: Code duplicated, block: B:120:0x0209  */
    /* JADX WARN: Code duplicated, block: B:132:0x025f  */
    public void updateAppearance() {
        boolean z;
        float f;
        float fMin;
        float currentTopRoundness;
        int i;
        float f2;
        int backgroundColorWithoutTint;
        float fMin2;
        ActivatableNotificationView activatableNotificationView;
        int i2;
        float f3;
        ExpandableNotificationRow expandableNotificationRow;
        int i3;
        NotificationIconContainer.IconState iconState;
        int i4;
        if (this.mShowNotificationShelf) {
            this.mShelfIcons.resetViewStates();
            float translationY = getTranslationY();
            ActivatableNotificationView lastVisibleBackgroundChild = this.mAmbientState.getLastVisibleBackgroundChild();
            this.mNotGoneIndex = -1;
            float intrinsicHeight = this.mMaxLayoutHeight - (getIntrinsicHeight() * 2);
            float fMin3 = translationY >= intrinsicHeight ? Math.min(1.0f, (translationY - intrinsicHeight) / getIntrinsicHeight()) : 0.0f;
            boolean z2 = !ColorOSFeatureOption.isColorOSStyle() ? !this.mHideBackground || ((ShelfState) getViewState()).hasItemsInStableShelf : (!this.mHideBackground || ((ShelfState) getViewState()).hasItemsInStableShelf || this.mIsStowContentVisible) && !(getScreenState() == 0 && this.mLastViewScreenState == 4);
            float currentScrollVelocity = this.mAmbientState.getCurrentScrollVelocity();
            boolean z3 = currentScrollVelocity > ((float) this.mScrollFastThreshold) || (this.mAmbientState.isExpansionChanging() && Math.abs(this.mAmbientState.getExpandingVelocity()) > ((float) this.mScrollFastThreshold));
            boolean z4 = currentScrollVelocity > 0.0f;
            boolean z5 = this.mAmbientState.isExpansionChanging() && !this.mAmbientState.isPanelTracking();
            int baseZHeight = this.mAmbientState.getBaseZHeight();
            ActivatableNotificationView activatableNotificationView2 = null;
            float f4 = 0.0f;
            float f5 = 0.0f;
            float f6 = 0.0f;
            int i5 = 0;
            int i6 = 0;
            int i7 = 0;
            int i8 = 0;
            int i9 = 0;
            int i10 = 0;
            int i11 = 0;
            while (i7 < this.mHostLayout.getChildCount()) {
                ExpandableView expandableView = (ExpandableView) this.mHostLayout.getChildAt(i7);
                if (!(expandableView instanceof ActivatableNotificationView) || expandableView.getVisibility() == 8 || expandableView == this) {
                    i7 = i7;
                    baseZHeight = baseZHeight;
                    lastVisibleBackgroundChild = lastVisibleBackgroundChild;
                    fMin3 = fMin3;
                    activatableNotificationView2 = activatableNotificationView2;
                    f4 = f4;
                    f = f6;
                    i6 = i6;
                } else {
                    ActivatableNotificationView activatableNotificationView3 = (ActivatableNotificationView) expandableView;
                    float f7 = f4;
                    boolean z6 = ViewState.getFinalTranslationZ(activatableNotificationView3) > ((float) baseZHeight) || activatableNotificationView3.isPinned();
                    boolean z7 = expandableView == lastVisibleBackgroundChild;
                    float translationY2 = activatableNotificationView3.getTranslationY();
                    if ((z7 && !expandableView.isInShelf()) || z6 || z2) {
                        if (!ColorOSFeatureOption.isColorOSStyle() || z6 || z2 || !this.mFooterShowDismiss) {
                            int intrinsicHeight2 = getIntrinsicHeight();
                            fMin = intrinsicHeight2 + translationY;
                        } else {
                            fMin = translationY - this.mPaddingBetweenElements;
                        }
                    } else {
                        fMin = translationY - this.mPaddingBetweenElements;
                        float f8 = fMin - translationY2;
                        if (!activatableNotificationView3.isBelowSpeedBump() && f8 <= getNotificationMergeSize()) {
                            fMin = Math.min(translationY, translationY2 + getNotificationMergeSize());
                        }
                    }
                    int iMax = Math.max(updateNotificationClipHeight(activatableNotificationView3, fMin, i8), i5);
                    if (activatableNotificationView3 instanceof ExpandableNotificationRow) {
                        ExpandableNotificationRow expandableNotificationRow2 = (ExpandableNotificationRow) activatableNotificationView3;
                        int i12 = i6;
                        currentTopRoundness = f7;
                        float fUpdateIconAppearance = updateIconAppearance(expandableNotificationRow2, fMin3, z4, z3, z5, z7);
                        f5 += fUpdateIconAppearance;
                        backgroundColorWithoutTint = activatableNotificationView3.getBackgroundColorWithoutTint();
                        if (translationY2 >= translationY) {
                            i2 = -1;
                            if (this.mNotGoneIndex == -1) {
                                this.mNotGoneIndex = i8;
                                setTintColor(i9);
                                f6 = f6;
                                setOverrideTintColor(i10, f6);
                            }
                            f3 = f6;
                            if (z7) {
                                if (i11 == 0) {
                                    i4 = backgroundColorWithoutTint;
                                } else {
                                    i4 = i11;
                                }
                                activatableNotificationView3.setOverrideTintColor(i4, fUpdateIconAppearance);
                                i11 = i4;
                            } else {
                                activatableNotificationView3.setOverrideTintColor(0, 0.0f);
                                i11 = backgroundColorWithoutTint;
                            }
                            if (i8 == 0 || !z6) {
                                expandableNotificationRow = expandableNotificationRow2;
                                expandableNotificationRow.setAboveShelf(false);
                            } else {
                                expandableNotificationRow = expandableNotificationRow2;
                            }
                            if (i8 == 0 || (iconState = getIconState(expandableNotificationRow.getEntry().expandedIcon)) == null || iconState.clampedAppearAmount != 1.0f) {
                                i3 = i12;
                            } else {
                                int translationY3 = (int) (activatableNotificationView3.getTranslationY() - getTranslationY());
                                currentTopRoundness = activatableNotificationView3.getCurrentTopRoundness();
                                i3 = translationY3;
                            }
                            i8++;
                            i = i3;
                            f2 = f3;
                        } else {
                            i2 = -1;
                        }
                        if (this.mNotGoneIndex == i2) {
                            f3 = fUpdateIconAppearance;
                            i10 = i9;
                        } else {
                            f3 = f6;
                        }
                        if (z7) {
                            if (i11 == 0) {
                                i4 = backgroundColorWithoutTint;
                            } else {
                                i4 = i11;
                            }
                            activatableNotificationView3.setOverrideTintColor(i4, fUpdateIconAppearance);
                            i11 = i4;
                        } else {
                            activatableNotificationView3.setOverrideTintColor(0, 0.0f);
                            i11 = backgroundColorWithoutTint;
                        }
                        if (i8 == 0) {
                            expandableNotificationRow = expandableNotificationRow2;
                            expandableNotificationRow.setAboveShelf(false);
                        } else {
                            expandableNotificationRow = expandableNotificationRow2;
                            expandableNotificationRow.setAboveShelf(false);
                        }
                        if (i8 == 0) {
                            i3 = i12;
                        } else {
                            i3 = i12;
                        }
                        i8++;
                        i = i3;
                        f2 = f3;
                    } else {
                        currentTopRoundness = f7;
                        i = i6;
                        f2 = f6;
                        backgroundColorWithoutTint = i9;
                    }
                    if (activatableNotificationView3.isFirstInSection() && (activatableNotificationView = activatableNotificationView2) != null && activatableNotificationView.isLastInSection()) {
                        float translationY4 = activatableNotificationView3.getTranslationY() - getTranslationY();
                        float translationY5 = getTranslationY() - (activatableNotificationView.getTranslationY() + activatableNotificationView.getActualHeight());
                        if (translationY5 > 0.0f) {
                            fMin2 = (float) Math.min(1.0d, translationY5 / this.mGapHeight);
                            activatableNotificationView.setBottomRoundness(fMin2, false);
                            i = (int) translationY4;
                        } else {
                            fMin2 = currentTopRoundness;
                        }
                    } else {
                        fMin2 = currentTopRoundness;
                    }
                    f = f2;
                    i6 = i;
                    activatableNotificationView2 = activatableNotificationView3;
                    f5 = f5;
                    i5 = iMax;
                    i9 = backgroundColorWithoutTint;
                    f4 = fMin2;
                }
                f6 = f;
                i7++;
                lastVisibleBackgroundChild = lastVisibleBackgroundChild;
                baseZHeight = baseZHeight;
                fMin3 = fMin3;
            }
            clipTransientViews();
            setClipTopAmount(i5);
            setBackgroundTop(i6);
            setFirstElementRoundness(f4);
            this.mShelfIcons.setSpeedBumpIndex(this.mAmbientState.getSpeedBumpIndex());
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mShelfIcons.calculateIconTranslations(this.mStowLayout, f5);
            } else {
                this.mShelfIcons.calculateIconTranslations();
            }
            this.mShelfIcons.applyIconStates();
            for (int i13 = 0; i13 < this.mHostLayout.getChildCount(); i13++) {
                View childAt = this.mHostLayout.getChildAt(i13);
                if ((childAt instanceof ExpandableNotificationRow) && childAt.getVisibility() != 8) {
                    ExpandableNotificationRow expandableNotificationRow3 = (ExpandableNotificationRow) childAt;
                    updateIconClipAmount(expandableNotificationRow3);
                    updateContinuousClipping(expandableNotificationRow3);
                }
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                boolean z8 = f5 < 1.0f;
                float intrinsicHeight3 = ((ShelfState) getViewState()).yTranslation + getIntrinsicHeight();
                boolean zIsFooterShowDismiss = this.mHostLayout.isFooterShowDismiss();
                int screenState = getScreenState();
                if (screenState != this.mLastViewScreenState) {
                    this.mLastViewScreenState = screenState;
                }
                if (screenState != 0) {
                    z = true;
                    if (screenState != 1) {
                        if (screenState == 2) {
                            if (zIsFooterShowDismiss || this.mIsStowContentVisible) {
                                setHideBackground(false);
                            } else {
                                if (!z8 && !z2) {
                                    z = false;
                                }
                                setHideBackground(z);
                            }
                            setCleanAllBtnVisible(8);
                        } else if (screenState == 3 || screenState == 4) {
                            if (((ShelfState) getViewState()).hasItemsInStableShelf) {
                                setHideBackground(false);
                                setCleanAllBtnVisible(zIsFooterShowDismiss);
                            } else if (intrinsicHeight3 >= this.mMaxLayoutHeight) {
                                if (zIsFooterShowDismiss || this.mIsStowContentVisible) {
                                    setHideBackground(false);
                                    setCleanAllBtnVisible(zIsFooterShowDismiss);
                                } else {
                                    setCleanAllBtnVisible(8);
                                    setHideBackground(true);
                                }
                            } else if (this.mIsStowContentVisible || zIsFooterShowDismiss) {
                                setHideBackground(false);
                                setCleanAllBtnVisible(zIsFooterShowDismiss);
                            } else {
                                if (!z8 && !z2) {
                                    z = false;
                                }
                                setHideBackground(z);
                                setCleanAllBtnVisible(8);
                            }
                        }
                    }
                } else {
                    z = true;
                }
                if (!z8 && !z2) {
                    z = false;
                }
                setHideBackground(z);
                setCleanAllBtnVisible(8);
                setStowContentVisible(false);
            } else {
                boolean z9 = true;
                if (!(f5 < 1.0f) && !z2) {
                    z9 = false;
                }
                setHideBackground(z9);
            }
            if (this.mNotGoneIndex == -1) {
                this.mNotGoneIndex = i8;
            }
        }
    }

    private int getScreenState() {
        if (this.mHostLayout.isQsExpanded() && this.mStatusBarState == 1) {
            return 1;
        }
        if (this.mHostLayout.isQsExpanded()) {
            return 2;
        }
        int i = this.mStatusBarState;
        if (i == 2) {
            return 3;
        }
        return i == 1 ? 0 : 4;
    }

    private void clipTransientViews() {
        for (int i = 0; i < this.mHostLayout.getTransientViewCount(); i++) {
            View transientView = this.mHostLayout.getTransientView(i);
            if (transientView instanceof ExpandableNotificationRow) {
                updateNotificationClipHeight((ExpandableNotificationRow) transientView, getTranslationY(), -1);
            } else {
                Log.e(TAG, "NotificationShelf.clipTransientViews(): Trying to clip non-row transient view");
            }
        }
    }

    private void setFirstElementRoundness(float f) {
        if (this.mFirstElementRoundness != f) {
            this.mFirstElementRoundness = f;
            setTopRoundness(f, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateIconClipAmount(ExpandableNotificationRow expandableNotificationRow) {
        float translationY = expandableNotificationRow.getTranslationY();
        if (getClipTopAmount() != 0) {
            translationY = Math.max(translationY, getTranslationY() + getClipTopAmount());
        }
        StatusBarIconView statusBarIconView = expandableNotificationRow.getEntry().expandedIcon;
        float translationY2 = getTranslationY() + statusBarIconView.getTop() + statusBarIconView.getTranslationY();
        if (translationY2 < translationY && !this.mAmbientState.isFullyDark()) {
            int i = (int) (translationY - translationY2);
            statusBarIconView.setClipBounds(new Rect(0, i, statusBarIconView.getWidth(), Math.max(i, statusBarIconView.getHeight())));
        } else {
            statusBarIconView.setClipBounds(null);
        }
    }

    private void updateContinuousClipping(final ExpandableNotificationRow expandableNotificationRow) {
        final StatusBarIconView statusBarIconView = expandableNotificationRow.getEntry().expandedIcon;
        boolean z = ViewState.isAnimatingY(statusBarIconView) && !this.mAmbientState.isDark();
        boolean z2 = statusBarIconView.getTag(R.id.continuous_clipping_tag) != null;
        if (!z || z2) {
            return;
        }
        final ViewTreeObserver viewTreeObserver = statusBarIconView.getViewTreeObserver();
        final ViewTreeObserver.OnPreDrawListener onPreDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.NotificationShelf.2
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                if (ViewState.isAnimatingY(statusBarIconView)) {
                    NotificationShelf.this.updateIconClipAmount(expandableNotificationRow);
                    return true;
                }
                if (viewTreeObserver.isAlive()) {
                    viewTreeObserver.removeOnPreDrawListener(this);
                }
                statusBarIconView.setTag(R.id.continuous_clipping_tag, null);
                return true;
            }
        };
        viewTreeObserver.addOnPreDrawListener(onPreDrawListener);
        statusBarIconView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.android.systemui.statusbar.NotificationShelf.3
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                if (view == statusBarIconView) {
                    if (viewTreeObserver.isAlive()) {
                        viewTreeObserver.removeOnPreDrawListener(onPreDrawListener);
                    }
                    statusBarIconView.setTag(R.id.continuous_clipping_tag, null);
                }
            }
        });
        statusBarIconView.setTag(R.id.continuous_clipping_tag, onPreDrawListener);
    }

    private int updateNotificationClipHeight(ActivatableNotificationView activatableNotificationView, float f, int i) {
        float translationY = activatableNotificationView.getTranslationY() + activatableNotificationView.getActualHeight();
        boolean z = true;
        boolean z2 = (activatableNotificationView.isPinned() || activatableNotificationView.isHeadsUpAnimatingAway()) && !this.mAmbientState.isDozingAndNotPulsing(activatableNotificationView);
        if ((!activatableNotificationView.showingAmbientPulsing() || this.mAmbientState.isFullyDark()) && (!this.mAmbientState.isPulseExpanding() || i != 0)) {
            z = false;
        }
        if (translationY > f && !z && (this.mAmbientState.isShadeExpanded() || !z2)) {
            int iMin = (int) (translationY - f);
            if (z2) {
                iMin = Math.min(activatableNotificationView.getIntrinsicHeight() - activatableNotificationView.getCollapsedHeight(), iMin);
            }
            activatableNotificationView.setClipBottomAmount(iMin);
        } else {
            activatableNotificationView.setClipBottomAmount(0);
        }
        if (z) {
            return (int) (translationY - getTranslationY());
        }
        return 0;
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setFakeShadowIntensity(float f, float f2, int i, int i2) {
        NotificationStackScrollLayout notificationStackScrollLayout;
        if (!this.mHasItemsInStableShelf || ((notificationStackScrollLayout = this.mHostLayout) != null && notificationStackScrollLayout.onKeyguard())) {
            f = 0.0f;
        }
        super.setFakeShadowIntensity(f, f2, i, i2);
    }

    private float updateIconAppearance(ExpandableNotificationRow expandableNotificationRow, float f, boolean z, boolean z2, boolean z3, boolean z4) {
        float f2;
        NotificationIconContainer.IconState iconState = getIconState(expandableNotificationRow.getEntry().expandedIcon);
        if (iconState == null) {
            return 0.0f;
        }
        float translationY = expandableNotificationRow.getTranslationY();
        int actualHeight = expandableNotificationRow.getActualHeight() + this.mPaddingBetweenElements;
        float fMin = 1.0f;
        float fMin2 = Math.min(getIntrinsicHeight() * 1.5f * NotificationUtils.interpolate(1.0f, 1.5f, f), actualHeight);
        if (z4) {
            actualHeight = Math.min(actualHeight, expandableNotificationRow.getMinHeight() - getIntrinsicHeight());
            fMin2 = Math.min(fMin2, expandableNotificationRow.getMinHeight() - getIntrinsicHeight());
        }
        float f3 = actualHeight + translationY;
        boolean z5 = true;
        if (z3 && this.mAmbientState.getScrollY() == 0 && !this.mAmbientState.isOnKeyguard() && !iconState.isLastExpandIcon) {
            float intrinsicPadding = this.mAmbientState.getIntrinsicPadding() + this.mHostLayout.getPositionInLinearLayout(expandableNotificationRow);
            float intrinsicHeight = this.mMaxLayoutHeight - getIntrinsicHeight();
            if (intrinsicPadding < intrinsicHeight && expandableNotificationRow.getIntrinsicHeight() + intrinsicPadding >= intrinsicHeight && expandableNotificationRow.getTranslationY() < intrinsicPadding) {
                iconState.isLastExpandIcon = true;
                iconState.customTransformHeight = Integer.MIN_VALUE;
                if (!(((float) (this.mMaxLayoutHeight - getIntrinsicHeight())) - intrinsicPadding < ((float) getIntrinsicHeight()))) {
                    iconState.customTransformHeight = (int) ((this.mMaxLayoutHeight - getIntrinsicHeight()) - intrinsicPadding);
                }
            }
        }
        float translationY2 = getTranslationY();
        if (iconState.hasCustomTransformHeight()) {
            actualHeight = iconState.customTransformHeight;
            fMin2 = iconState.customTransformHeight;
        }
        if (f3 >= translationY2 && ((!this.mAmbientState.isUnlockHintRunning() || expandableNotificationRow.isInShelf()) && (this.mAmbientState.isShadeExpanded() || (!expandableNotificationRow.isPinned() && !expandableNotificationRow.isHeadsUpAnimatingAway())))) {
            if (translationY < translationY2) {
                float f4 = translationY2 - translationY;
                float fMin3 = Math.min(1.0f, f4 / actualHeight);
                float fInterpolate = 1.0f - NotificationUtils.interpolate(Interpolators.ACCELERATE_DECELERATE.getInterpolation(fMin3), fMin3, f);
                fMin = 1.0f - Math.min(1.0f, f4 / fMin2);
                f2 = fInterpolate;
                z5 = false;
            }
            if (z5 && !z3 && iconState.isLastExpandIcon) {
                iconState.isLastExpandIcon = false;
                iconState.customTransformHeight = Integer.MIN_VALUE;
            }
            updateIconPositioning(expandableNotificationRow, fMin, f2, fMin2, z, z2, z3, z4);
            return f2;
        }
        fMin = 0.0f;
        f2 = fMin;
        if (z5) {
            iconState.isLastExpandIcon = false;
            iconState.customTransformHeight = Integer.MIN_VALUE;
        }
        updateIconPositioning(expandableNotificationRow, fMin, f2, fMin2, z, z2, z3, z4);
        return f2;
    }

    private void updateIconPositioning(ExpandableNotificationRow expandableNotificationRow, float f, float f2, float f3, boolean z, boolean z2, boolean z3, boolean z4) {
        StatusBarIconView statusBarIconView = expandableNotificationRow.getEntry().expandedIcon;
        NotificationIconContainer.IconState iconState = getIconState(statusBarIconView);
        if (iconState == null) {
            return;
        }
        boolean z5 = iconState.isLastExpandIcon && !iconState.hasCustomTransformHeight();
        float f4 = 1.0f;
        float f5 = 0.0f;
        float f6 = f > 0.5f ? 1.0f : 0.0f;
        if (f6 == f2) {
            iconState.noAnimations = (z2 || z3) && !z5;
            iconState.useFullTransitionAmount = iconState.noAnimations || (!ICON_ANMATIONS_WHILE_SCROLLING && f2 == 0.0f && z);
            iconState.useLinearTransitionAmount = (ICON_ANMATIONS_WHILE_SCROLLING || f2 != 0.0f || this.mAmbientState.isExpansionChanging()) ? false : true;
            iconState.translateContent = (((float) this.mMaxLayoutHeight) - getTranslationY()) - ((float) getIntrinsicHeight()) > 0.0f;
        }
        if (!z5 && (z2 || (z3 && iconState.useFullTransitionAmount && !ViewState.isAnimatingY(statusBarIconView)))) {
            iconState.cancelAnimations(statusBarIconView);
            iconState.useFullTransitionAmount = true;
            iconState.noAnimations = true;
        }
        if (iconState.hasCustomTransformHeight()) {
            iconState.useFullTransitionAmount = true;
        }
        if (iconState.isLastExpandIcon) {
            iconState.translateContent = false;
        }
        if (this.mAmbientState.isDarkAtAll() && !expandableNotificationRow.isInShelf()) {
            if (!this.mAmbientState.isFullyDark()) {
                f4 = 0.0f;
            }
        } else if (z4 || !USE_ANIMATIONS_WHEN_OPENING || iconState.useFullTransitionAmount || iconState.useLinearTransitionAmount) {
            f4 = f;
        } else {
            iconState.needsCannedAnimation = (iconState.clampedAppearAmount == f6 || this.mNoAnimationsInThisFrame) ? false : true;
            f4 = f6;
        }
        iconState.iconAppearAmount = (!USE_ANIMATIONS_WHEN_OPENING || iconState.useFullTransitionAmount) ? f2 : f4;
        iconState.clampedAppearAmount = f6;
        if (!expandableNotificationRow.isAboveShelf() && (z4 || iconState.translateContent)) {
            f5 = f;
        }
        expandableNotificationRow.setContentTransformationAmount(f5, z4);
        setIconTransformationAmount(expandableNotificationRow, f4, f3, f6 != f4, z4);
    }

    private void setIconTransformationAmount(ExpandableNotificationRow expandableNotificationRow, float f, float f2, boolean z, boolean z2) {
        int relativeTopPadding;
        float height;
        float f3;
        int iInterpolateColors;
        StatusBarIconView statusBarIconView = expandableNotificationRow.getEntry().expandedIcon;
        NotificationIconContainer.IconState iconState = getIconState(statusBarIconView);
        View notificationIcon = expandableNotificationRow.getNotificationIcon();
        float translationY = expandableNotificationRow.getTranslationY() + expandableNotificationRow.getContentTranslation();
        boolean z3 = expandableNotificationRow.isInShelf() && !expandableNotificationRow.isTransformingIntoShelf();
        if (z && !z3) {
            translationY = getTranslationY() - f2;
        }
        if (notificationIcon != null) {
            relativeTopPadding = expandableNotificationRow.getRelativeTopPadding(notificationIcon);
            height = notificationIcon.getHeight();
        } else {
            relativeTopPadding = this.mIconAppearTopPadding;
            height = 0.0f;
        }
        float f4 = translationY + relativeTopPadding;
        float translationY2 = getTranslationY() + statusBarIconView.getTop();
        float f5 = this.mDark ? this.mDarkShelfIconSize : this.mIconSize;
        float height2 = translationY2 + ((statusBarIconView.getHeight() - (statusBarIconView.getIconScale() * f5)) / 2.0f);
        float fInterpolate = NotificationUtils.interpolate(f4 - height2, 0.0f, f);
        int notGoneChildCount = this.mHostLayout.getNotGoneChildCount();
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "setIconTransformationAmount--iconYTranslation: " + fInterpolate + "--mHostLayout.getTopPadding(): " + this.mHostLayout.getTopPadding() + "--notGoneChildCount: " + notGoneChildCount + "--transitionAmount: " + f + "--notificationIconPosition: " + f4 + "--shelfIconPosition: " + height2);
        }
        if (f4 < this.mHostLayout.getTopPadding() && notGoneChildCount > 1) {
            fInterpolate = 0.0f;
        }
        float iconScale = f5 * statusBarIconView.getIconScale();
        boolean z4 = !expandableNotificationRow.isShowingIcon();
        if (z4) {
            height = iconScale / 2.0f;
            f3 = f;
        } else {
            f3 = 1.0f;
        }
        float fInterpolate2 = NotificationUtils.interpolate(height, iconScale, f);
        if (iconState != null) {
            iconState.scaleX = fInterpolate2 / iconScale;
            iconState.scaleY = iconState.scaleX;
            iconState.hidden = f == 0.0f && !iconState.isAnimating(statusBarIconView);
            if (expandableNotificationRow.isDrawingAppearAnimation() && !expandableNotificationRow.isInShelf()) {
                iconState.hidden = true;
                iconState.iconAppearAmount = 0.0f;
            }
            iconState.alpha = f3;
            iconState.yTranslation = fInterpolate;
            if (z3) {
                iconState.iconAppearAmount = 1.0f;
                iconState.alpha = 1.0f;
                iconState.scaleX = 1.0f;
                iconState.scaleY = 1.0f;
                iInterpolateColors = 0;
                iconState.hidden = false;
            } else {
                iInterpolateColors = 0;
            }
            if ((expandableNotificationRow.isAboveShelf() || (!expandableNotificationRow.isInShelf() && ((z2 && expandableNotificationRow.areGutsExposed()) || expandableNotificationRow.getTranslationZ() > this.mAmbientState.getBaseZHeight()))) && !this.mAmbientState.isFullyDark()) {
                iconState.hidden = true;
            }
            int contrastedStaticDrawableColor = statusBarIconView.getContrastedStaticDrawableColor(getBackgroundColorWithoutTint());
            if (!ColorOSFeatureOption.isColorOSStyle() || Utils.isCTSVersion() || NotificationUtils.isGrayscale(statusBarIconView, ContrastColorUtil.getInstance(this.mContext))) {
                iInterpolateColors = contrastedStaticDrawableColor;
            }
            if (!z4 && iInterpolateColors != 0) {
                iInterpolateColors = NotificationUtils.interpolateColors(expandableNotificationRow.getVisibleNotificationHeader().getOriginalIconColor(), iInterpolateColors, iconState.iconAppearAmount);
            }
            iconState.iconColor = iInterpolateColors;
        }
    }

    private NotificationIconContainer.IconState getIconState(StatusBarIconView statusBarIconView) {
        return this.mShelfIcons.getIconState(statusBarIconView);
    }

    private float getFullyClosedTranslation() {
        return (-(getIntrinsicHeight() - this.mStatusBarHeight)) / 2;
    }

    public int getNotificationMergeSize() {
        return getIntrinsicHeight();
    }

    private void setHideBackground(boolean z) {
        if (this.mHideBackground != z) {
            this.mHideBackground = z;
            updateBackground();
            updateOutline();
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    protected boolean needsOutline() {
        return (this.mHideBackground || this.mDark || !super.needsOutline()) ? false : true;
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    public boolean shouldHideBackground() {
        return super.shouldHideBackground() || this.mHideBackground || this.mDark;
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, com.android.systemui.statusbar.notification.row.ExpandableView, android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        updateRelativeOffset();
        int i5 = getResources().getDisplayMetrics().heightPixels;
        this.mClipRect.set(0, -i5, getWidth(), i5);
        this.mShelfIcons.setClipBounds(this.mClipRect);
    }

    private void updateRelativeOffset() {
        this.mCollapsedIcons.getLocationOnScreen(this.mTmp);
        int[] iArr = this.mTmp;
        this.mRelativeOffset = iArr[0];
        getLocationOnScreen(iArr);
        this.mRelativeOffset -= this.mTmp[0];
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        WindowInsets windowInsetsOnApplyWindowInsets = super.onApplyWindowInsets(windowInsets);
        DisplayCutout displayCutout = windowInsets.getDisplayCutout();
        this.mCutoutHeight = (displayCutout == null || displayCutout.getSafeInsetTop() < 0) ? 0 : displayCutout.getSafeInsetTop();
        return windowInsetsOnApplyWindowInsets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setOpenedAmount(float f) {
        int iInterpolate;
        int partialOverflowExtraPadding;
        this.mNoAnimationsInThisFrame = f == 1.0f && this.mOpenedAmount == 0.0f;
        this.mOpenedAmount = f;
        if (!this.mAmbientState.isPanelFullWidth() || this.mAmbientState.isDark()) {
            f = 1.0f;
        }
        int width = this.mRelativeOffset;
        if (isLayoutRtl()) {
            width = (getWidth() - width) - this.mCollapsedIcons.getWidth();
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            iInterpolate = this.mShelfIcons.getWidth();
            if (this.mCleanAllBtn != null && this.mCleanAllBtn.getVisibility() == 0) {
                iInterpolate -= this.mCleanAllBtn.getWidth();
            }
        } else {
            iInterpolate = (int) NotificationUtils.interpolate(this.mCollapsedIcons.getFinalTranslationX() + width, this.mShelfIcons.getWidth(), Interpolators.FAST_OUT_SLOW_IN_REVERSE.getInterpolation(f));
        }
        this.mShelfIcons.setActualLayoutWidth(iInterpolate);
        boolean zHasOverflow = this.mCollapsedIcons.hasOverflow();
        int paddingEnd = this.mCollapsedIcons.getPaddingEnd();
        if (!zHasOverflow) {
            partialOverflowExtraPadding = this.mCollapsedIcons.getNoOverflowExtraPadding();
        } else {
            partialOverflowExtraPadding = this.mCollapsedIcons.getPartialOverflowExtraPadding();
        }
        this.mShelfIcons.setActualPaddingEnd(NotificationUtils.interpolate(paddingEnd - partialOverflowExtraPadding, this.mShelfIcons.getPaddingEnd(), f));
        this.mShelfIcons.setActualPaddingStart(NotificationUtils.interpolate(width, this.mShelfIcons.getPaddingStart(), f));
        this.mShelfIcons.setOpenedAmount(f);
    }

    public void setMaxLayoutHeight(int i) {
        this.mMaxLayoutHeight = i;
    }

    public int getNotGoneIndex() {
        return this.mNotGoneIndex;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHasItemsInStableShelf(boolean z) {
        if (this.mHasItemsInStableShelf != z) {
            this.mHasItemsInStableShelf = z;
            updateInteractiveness();
        }
    }

    public boolean hasItemsInStableShelf() {
        return this.mHasItemsInStableShelf;
    }

    public void setCollapsedIcons(NotificationIconContainer notificationIconContainer) {
        this.mCollapsedIcons = notificationIconContainer;
        this.mCollapsedIcons.addOnLayoutChangeListener(this);
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
        this.mStatusBarState = i;
        updateInteractiveness();
    }

    private void updateInteractiveness() {
        this.mInteractive = this.mStatusBarState == 1 && this.mHasItemsInStableShelf && !this.mDark;
        setClickable(this.mInteractive);
        setFocusable(this.mInteractive);
        setImportantForAccessibility(this.mInteractive ? 1 : 4);
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    protected boolean isInteractive() {
        return this.mInteractive;
    }

    public void setMaxShelfEnd(float f) {
        this.mMaxShelfEnd = f;
    }

    public void setAnimationsEnabled(boolean z) {
        this.mAnimationsEnabled = z;
        if (z) {
            return;
        }
        this.mShelfIcons.setAnimationsEnabled(false);
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        if (this.mInteractive) {
            accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND);
            accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(16, getContext().getString(R.string.accessibility_overflow_action)));
        }
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        updateRelativeOffset();
    }

    public void onUiModeChanged() {
        initDimens();
        updateBackgroundColors();
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mCleanAllBtn == null || this.mStowIcon == null || this.mIbStowIcon == null) {
            return;
        }
        this.mCleanAllBtn.setTextSize(0, getContext().getResources().getDimensionPixelSize(R.dimen.notification_footer_dismiss_text_size));
        this.mStowIcon.setImageDrawable(getResources().getDrawable(R.drawable.ic_notification_more));
        this.mIbStowIcon.setImageDrawable(getResources().getDrawable(R.drawable.ic_notification_show_stow));
        try {
            ColorStateList colorStateList = getResources().getColorStateList(R.color.notification_action_button_text_color_selector, getContext().getTheme());
            if (colorStateList == null || this.mCleanAllBtn == null) {
                return;
            }
            this.mCleanAllBtn.setTextColor(colorStateList);
            this.mCleanAllBtn.setText(R.string.clear_all_notifications_text);
            this.mCleanAllBtn.setContentDescription(this.mContext.getString(R.string.accessibility_clear_all));
        } catch (Exception unused) {
            this.mCleanAllBtn.setTextColor(getResources().getColor(R.color.quick_settings_normal_text_color, getContext().getTheme()));
            this.mCleanAllBtn.setText(R.string.clear_all_notifications_text);
            this.mCleanAllBtn.setContentDescription(this.mContext.getString(R.string.accessibility_clear_all));
        }
    }

    private class ShelfState extends ExpandableViewState {
        private boolean hasItemsInStableShelf;
        private float maxShelfEnd;
        private float openedAmount;

        private ShelfState() {
        }

        @Override // com.android.systemui.statusbar.notification.stack.ExpandableViewState, com.android.systemui.statusbar.notification.stack.ViewState
        public void applyToView(View view) {
            if (NotificationShelf.this.mShowNotificationShelf) {
                super.applyToView(view);
                NotificationShelf.this.setMaxShelfEnd(this.maxShelfEnd);
                NotificationShelf.this.setOpenedAmount(this.openedAmount);
                NotificationShelf.this.updateAppearance();
                if (NotificationShelf.this.mLastViewScreenState == 0 && SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
                    if (LogUtil.sInternal) {
                        LogUtil.internal(LogUtil.TAG_NOTIFICATION, NotificationShelf.TAG, "BugTrace-12013-is KeyGuard & super power save, then reset Appearance");
                    }
                    NotificationShelf.this.updateAppearance();
                }
                NotificationShelf.this.setHasItemsInStableShelf(this.hasItemsInStableShelf);
                NotificationShelf.this.mShelfIcons.setAnimationsEnabled(NotificationShelf.this.mAnimationsEnabled);
            }
        }

        @Override // com.android.systemui.statusbar.notification.stack.ExpandableViewState, com.android.systemui.statusbar.notification.stack.ViewState
        public void animateTo(View view, AnimationProperties animationProperties) {
            if (NotificationShelf.this.mShowNotificationShelf) {
                super.animateTo(view, animationProperties);
                NotificationShelf.this.setMaxShelfEnd(this.maxShelfEnd);
                NotificationShelf.this.setOpenedAmount(this.openedAmount);
                NotificationShelf.this.updateAppearance();
                NotificationShelf.this.setHasItemsInStableShelf(this.hasItemsInStableShelf);
                NotificationShelf.this.mShelfIcons.setAnimationsEnabled(NotificationShelf.this.mAnimationsEnabled);
            }
        }
    }
}
