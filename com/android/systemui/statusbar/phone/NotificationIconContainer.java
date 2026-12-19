package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.util.AttributeSet;
import android.view.View;
import androidx.collection.ArrayMap;
import androidx.core.internal.view.SupportMenu;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.statusbar.StatusBarIconView;
import com.android.systemui.statusbar.notification.stack.AnimationFilter;
import com.android.systemui.statusbar.notification.stack.AnimationProperties;
import com.android.systemui.statusbar.notification.stack.ViewState;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.phone.base.NotificationIconContainerBase;
import java.util.ArrayList;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationIconContainer extends NotificationIconContainerBase {
    private static final int CANNED_ANIMATION_DURATION = 100;
    private static final boolean DEBUG = false;
    private static final boolean DEBUG_OVERFLOW = false;
    private static final int MAX_DOTS = 1;
    public static final int MAX_STATIC_ICONS = 4;
    private static final int MAX_VISIBLE_ICONS_WHEN_DARK = 5;
    private static final int NO_VALUE = Integer.MIN_VALUE;
    public static final float OVERFLOW_EARLY_AMOUNT = 0.2f;
    private static final String TAG = "NotificationIconContainer";
    private int[] mAbsolutePosition;
    private int mActualLayoutWidth;
    private float mActualPaddingEnd;
    private float mActualPaddingStart;
    private int mAddAnimationStartIndex;
    private boolean mAnimationsEnabled;
    private int mCannedAnimationStartIndex;
    private boolean mChangingViewPositions;
    private boolean mDark;
    private boolean mDisallowNextAnimation;
    private int mDotPadding;
    private IconState mFirstVisibleIconState;
    private int mIconSize;
    private final HashMap<View, IconState> mIconStates;
    private boolean mIsStaticLayout;
    private StatusBarIconView mIsolatedIcon;
    private View mIsolatedIconForAnimation;
    private Rect mIsolatedIconLocation;
    private IconState mLastVisibleIconState;
    private int mNumDots;
    private float mOpenedAmount;
    private int mOverflowWidth;
    private ArrayMap<String, ArrayList<StatusBarIcon>> mReplacingIcons;
    private int mSpeedBumpIndex;
    private int mStaticDotDiameter;
    private int mStaticDotRadius;
    private float mVisualOverflowStart;
    private static final AnimationProperties DOT_ANIMATION_PROPERTIES = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.1
        private AnimationFilter mAnimationFilter = new AnimationFilter().animateX();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    }.setDuration(200);
    private static final AnimationProperties ICON_ANIMATION_PROPERTIES = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.2
        private AnimationFilter mAnimationFilter = new AnimationFilter().animateY().animateAlpha().animateScale();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    }.setDuration(100).setCustomInterpolator(View.TRANSLATION_Y, Interpolators.ICON_OVERSHOT);
    private static final AnimationProperties sTempProperties = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.3
        private AnimationFilter mAnimationFilter = new AnimationFilter();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    };
    private static final AnimationProperties ADD_ICON_PROPERTIES = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.4
        private AnimationFilter mAnimationFilter = new AnimationFilter().animateAlpha();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    }.setDuration(200).setDelay(50);
    private static final AnimationProperties UNISOLATION_PROPERTY_OTHERS = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.5
        private AnimationFilter mAnimationFilter = new AnimationFilter().animateAlpha();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    }.setDuration(110);
    private static final AnimationProperties UNISOLATION_PROPERTY = new AnimationProperties() { // from class: com.android.systemui.statusbar.phone.NotificationIconContainer.6
        private AnimationFilter mAnimationFilter = new AnimationFilter().animateX();

        @Override // com.android.systemui.statusbar.notification.stack.AnimationProperties
        public AnimationFilter getAnimationFilter() {
            return this.mAnimationFilter;
        }
    }.setDuration(110);

    public NotificationIconContainer(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsStaticLayout = true;
        this.mIconStates = new HashMap<>();
        this.mActualLayoutWidth = Integer.MIN_VALUE;
        this.mActualPaddingEnd = -2.1474836E9f;
        this.mActualPaddingStart = -2.1474836E9f;
        this.mAddAnimationStartIndex = -1;
        this.mCannedAnimationStartIndex = -1;
        this.mSpeedBumpIndex = -1;
        this.mOpenedAmount = 0.0f;
        this.mAnimationsEnabled = true;
        this.mAbsolutePosition = new int[2];
        initDimens();
        setWillNotDraw(true);
    }

    private void initDimens() {
        this.mDotPadding = getResources().getDimensionPixelSize(R.dimen.overflow_icon_dot_padding);
        this.mStaticDotRadius = getResources().getDimensionPixelSize(R.dimen.overflow_dot_radius);
        this.mStaticDotDiameter = this.mStaticDotRadius * 2;
        this.mStowLayoutPadding = getResources().getDimensionPixelSize(R.dimen.status_bar_padding_start);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Paint paint = new Paint();
        paint.setColor(SupportMenu.CATEGORY_MASK);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawRect(getActualPaddingStart(), 0.0f, getLayoutEnd(), getHeight(), paint);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        initDimens();
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        float height = getHeight() / 2.0f;
        this.mIconSize = 0;
        for (int i5 = 0; i5 < getChildCount(); i5++) {
            View childAt = getChildAt(i5);
            int measuredWidth = childAt.getMeasuredWidth();
            int measuredHeight = childAt.getMeasuredHeight();
            int i6 = (int) (height - (measuredHeight / 2.0f));
            childAt.layout(0, i6, measuredWidth, measuredHeight + i6);
            if (i5 == 0) {
                setIconSize(childAt.getWidth());
            }
        }
        getLocationOnScreen(this.mAbsolutePosition);
        if (this.mIsStaticLayout) {
            updateState();
        }
    }

    private void setIconSize(int i) {
        this.mIconSize = i;
        this.mOverflowWidth = this.mIconSize + ((this.mStaticDotDiameter + this.mDotPadding) * 0);
    }

    private void updateState() {
        resetViewStates();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            calculateIconTranslations(this.mStowLayout, 0.0f);
        } else {
            calculateIconTranslations();
        }
        applyIconStates();
    }

    public void applyIconStates() {
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            IconState iconState = this.mIconStates.get(childAt);
            if (iconState != null) {
                iconState.applyToView(childAt);
            }
        }
        this.mAddAnimationStartIndex = -1;
        this.mCannedAnimationStartIndex = -1;
        this.mDisallowNextAnimation = false;
        this.mIsolatedIconForAnimation = null;
    }

    @Override // android.view.ViewGroup
    public void onViewAdded(View view) {
        super.onViewAdded(view);
        boolean zIsReplacingIcon = isReplacingIcon(view);
        if (!this.mChangingViewPositions) {
            IconState iconState = new IconState();
            if (zIsReplacingIcon) {
                iconState.justAdded = false;
                iconState.justReplaced = true;
            }
            this.mIconStates.put(view, iconState);
        }
        int iIndexOfChild = indexOfChild(view);
        if (iIndexOfChild < getChildCount() - 1 && !zIsReplacingIcon && this.mIconStates.get(getChildAt(iIndexOfChild + 1)).iconAppearAmount > 0.0f) {
            int i = this.mAddAnimationStartIndex;
            if (i < 0) {
                this.mAddAnimationStartIndex = iIndexOfChild;
            } else {
                this.mAddAnimationStartIndex = Math.min(i, iIndexOfChild);
            }
        }
        if (view instanceof StatusBarIconView) {
            ((StatusBarIconView) view).setDark(this.mDark, false, 0L);
        }
    }

    private boolean isReplacingIcon(View view) {
        if (this.mReplacingIcons == null || !(view instanceof StatusBarIconView)) {
            return false;
        }
        StatusBarIconView statusBarIconView = (StatusBarIconView) view;
        Icon sourceIcon = statusBarIconView.getSourceIcon();
        ArrayList<StatusBarIcon> arrayList = this.mReplacingIcons.get(statusBarIconView.getNotification().getGroupKey());
        return arrayList != null && sourceIcon.sameAs(arrayList.get(0).icon);
    }

    @Override // android.view.ViewGroup
    public void onViewRemoved(View view) {
        super.onViewRemoved(view);
        if (view instanceof StatusBarIconView) {
            boolean zIsReplacingIcon = isReplacingIcon(view);
            final StatusBarIconView statusBarIconView = (StatusBarIconView) view;
            if (this.mAnimationsEnabled && statusBarIconView.getVisibleState() != 2 && view.getVisibility() == 0 && zIsReplacingIcon) {
                int iFindFirstViewIndexAfter = findFirstViewIndexAfter(statusBarIconView.getTranslationX());
                int i = this.mAddAnimationStartIndex;
                if (i < 0) {
                    this.mAddAnimationStartIndex = iFindFirstViewIndexAfter;
                } else {
                    this.mAddAnimationStartIndex = Math.min(i, iFindFirstViewIndexAfter);
                }
            }
            if (this.mChangingViewPositions) {
                return;
            }
            this.mIconStates.remove(view);
            if (!this.mAnimationsEnabled || zIsReplacingIcon) {
                return;
            }
            addTransientView(statusBarIconView, 0);
            statusBarIconView.setVisibleState(2, true, new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconContainer$sYOppFQ4vSNRi0SYdFbv716CxNY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onViewRemoved$0$NotificationIconContainer(statusBarIconView);
                }
            }, view == this.mIsolatedIcon ? 110L : 0L);
        }
    }

    public /* synthetic */ void lambda$onViewRemoved$0$NotificationIconContainer(StatusBarIconView statusBarIconView) {
        removeTransientView(statusBarIconView);
    }

    private int findFirstViewIndexAfter(float f) {
        for (int i = 0; i < getChildCount(); i++) {
            if (getChildAt(i).getTranslationX() > f) {
                return i;
            }
        }
        return getChildCount();
    }

    public void resetViewStates() {
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            IconState iconState = this.mIconStates.get(childAt);
            iconState.initFrom(childAt);
            StatusBarIconView statusBarIconView = this.mIsolatedIcon;
            iconState.alpha = (statusBarIconView == null || childAt == statusBarIconView) ? 1.0f : 0.0f;
            iconState.hidden = false;
        }
    }

    public void calculateIconTranslations() {
        IconState iconState;
        boolean z;
        int i;
        float actualPaddingStart = getActualPaddingStart();
        int childCount = getChildCount();
        int i2 = this.mDark ? 5 : this.mIsStaticLayout ? 4 : childCount;
        float layoutEnd = getLayoutEnd();
        float maxOverflowStart = getMaxOverflowStart();
        float f = 0.0f;
        this.mVisualOverflowStart = 0.0f;
        this.mFirstVisibleIconState = null;
        int i3 = this.mSpeedBumpIndex;
        int i4 = -1;
        boolean z2 = i3 != -1 && i3 < getChildCount();
        float width = actualPaddingStart;
        int i5 = -1;
        int i6 = 0;
        while (i6 < childCount) {
            View childAt = getChildAt(i6);
            IconState iconState2 = this.mIconStates.get(childAt);
            iconState2.xTranslation = width;
            if (this.mFirstVisibleIconState == null) {
                this.mFirstVisibleIconState = iconState2;
            }
            int i7 = this.mSpeedBumpIndex;
            boolean z3 = (i7 != i4 && i6 >= i7 && iconState2.iconAppearAmount > f) || i6 >= i2;
            boolean z4 = i6 == childCount + (-1);
            float iconScaleFullyDark = (this.mDark && (childAt instanceof StatusBarIconView)) ? ((StatusBarIconView) childAt).getIconScaleFullyDark() : 1.0f;
            if (this.mOpenedAmount != f) {
                z4 = (!z4 || z2 || z3) ? false : true;
            }
            iconState2.visibleState = 0;
            if (width > (z4 ? layoutEnd - this.mIconSize : maxOverflowStart - this.mIconSize)) {
                i = -1;
                z = true;
            } else {
                z = false;
                i = -1;
            }
            if (i5 == i && (z3 || z)) {
                int i8 = (!z4 || z3) ? i6 : i6 - 1;
                if (ColorOSFeatureOption.isColorOSStyle() && i8 < 0) {
                    i8 = 0;
                }
                this.mVisualOverflowStart = layoutEnd - this.mOverflowWidth;
                if (z3 || this.mIsStaticLayout) {
                    this.mVisualOverflowStart = Math.min(width, this.mVisualOverflowStart);
                }
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    this.mVisualOverflowStart = Math.max(this.mVisualOverflowStart, getActualPaddingStart());
                }
                i5 = i8;
            }
            width += iconState2.iconAppearAmount * childAt.getWidth() * iconScaleFullyDark;
            i6++;
            f = 0.0f;
            i4 = -1;
        }
        this.mNumDots = 0;
        if (i5 != -1) {
            width = this.mVisualOverflowStart;
            for (int i9 = i5; i9 < childCount; i9++) {
                IconState iconState3 = this.mIconStates.get(getChildAt(i9));
                int i10 = this.mStaticDotDiameter + this.mDotPadding;
                iconState3.xTranslation = width;
                int i11 = this.mNumDots;
                if (i11 < 1) {
                    if (i11 == 0 && iconState3.iconAppearAmount < 0.8f) {
                        iconState3.visibleState = 0;
                    } else {
                        iconState3.visibleState = 1;
                        this.mNumDots++;
                    }
                    if (this.mNumDots == 1) {
                        i10 *= 1;
                    }
                    width += i10 * iconState3.iconAppearAmount;
                    this.mLastVisibleIconState = iconState3;
                } else {
                    iconState3.visibleState = 2;
                }
            }
        } else if (childCount > 0) {
            this.mLastVisibleIconState = this.mIconStates.get(getChildAt(childCount - 1));
            this.mFirstVisibleIconState = this.mIconStates.get(getChildAt(0));
        }
        if (this.mDark && width < getLayoutEnd()) {
            IconState iconState4 = this.mFirstVisibleIconState;
            float f2 = iconState4 == null ? 0.0f : iconState4.xTranslation;
            IconState iconState5 = this.mLastVisibleIconState;
            float layoutEnd2 = ((getLayoutEnd() - getActualPaddingStart()) - (iconState5 != null ? Math.min(getWidth(), iconState5.xTranslation + this.mIconSize) - f2 : 0.0f)) / 2.0f;
            if (i5 != -1) {
                layoutEnd2 = (((getLayoutEnd() - this.mVisualOverflowStart) / 2.0f) + layoutEnd2) / 2.0f;
            }
            for (int i12 = 0; i12 < childCount; i12++) {
                this.mIconStates.get(getChildAt(i12)).xTranslation += layoutEnd2;
            }
        }
        if (isLayoutRtl()) {
            for (int i13 = 0; i13 < childCount; i13++) {
                View childAt2 = getChildAt(i13);
                IconState iconState6 = this.mIconStates.get(childAt2);
                iconState6.xTranslation = (getWidth() - iconState6.xTranslation) - childAt2.getWidth();
            }
        }
        StatusBarIconView statusBarIconView = this.mIsolatedIcon;
        if (statusBarIconView == null || (iconState = this.mIconStates.get(statusBarIconView)) == null) {
            return;
        }
        iconState.xTranslation = (this.mIsolatedIconLocation.left - this.mAbsolutePosition[0]) - (((1.0f - this.mIsolatedIcon.getIconScale()) * this.mIsolatedIcon.getWidth()) / 2.0f);
        iconState.visibleState = 0;
    }

    public void calculateIconTranslations(View view, float f) {
        float f2;
        IconState iconState;
        int i;
        boolean z;
        float actualPaddingStart = getActualPaddingStart();
        int childCount = getChildCount();
        int i2 = this.mDark ? 5 : this.mIsStaticLayout ? 4 : childCount;
        float layoutEnd = getLayoutEnd();
        float maxOverflowStart = getMaxOverflowStart();
        float f3 = 0.0f;
        this.mVisualOverflowStart = 0.0f;
        this.mFirstVisibleIconState = null;
        int i3 = this.mSpeedBumpIndex;
        int i4 = -1;
        boolean z2 = i3 != -1 && i3 < getChildCount();
        float actualPaddingStart2 = actualPaddingStart;
        int i5 = -1;
        int i6 = 0;
        while (i6 < childCount) {
            View childAt = getChildAt(i6);
            IconState iconState2 = this.mIconStates.get(childAt);
            iconState2.xTranslation = actualPaddingStart2;
            if (this.mFirstVisibleIconState == null) {
                this.mFirstVisibleIconState = iconState2;
            }
            int i7 = this.mSpeedBumpIndex;
            boolean z3 = (i7 != i4 && i6 >= i7 && iconState2.iconAppearAmount > f3) || i6 >= i2;
            boolean z4 = i6 == childCount + (-1);
            float iconScaleFullyDark = (this.mDark && (childAt instanceof StatusBarIconView)) ? ((StatusBarIconView) childAt).getIconScaleFullyDark() : 1.0f;
            if (this.mOpenedAmount != f3) {
                z4 = (!z4 || z2 || z3) ? false : true;
            }
            iconState2.visibleState = 0;
            if (actualPaddingStart2 > (z4 ? layoutEnd - this.mIconSize : maxOverflowStart - this.mIconSize)) {
                i = -1;
                z = true;
            } else {
                i = -1;
                z = false;
            }
            if (i5 == i && (z3 || z)) {
                int i8 = (!z4 || z3) ? i6 : i6 - 1;
                if (ColorOSFeatureOption.isColorOSStyle() && i8 < 0) {
                    i8 = 0;
                }
                this.mVisualOverflowStart = layoutEnd - this.mOverflowWidth;
                if (z3 || this.mIsStaticLayout) {
                    this.mVisualOverflowStart = Math.min(actualPaddingStart2, this.mVisualOverflowStart);
                }
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    this.mVisualOverflowStart = Math.max(this.mVisualOverflowStart, getActualPaddingStart());
                }
                i5 = i8;
            }
            actualPaddingStart2 += iconState2.iconAppearAmount * childAt.getWidth() * iconScaleFullyDark;
            i6++;
            f3 = 0.0f;
            i4 = -1;
        }
        this.mNumDots = 0;
        if (i5 != -1) {
            actualPaddingStart2 = this.mVisualOverflowStart;
            for (int i9 = i5; i9 < childCount; i9++) {
                IconState iconState3 = this.mIconStates.get(getChildAt(i9));
                int i10 = this.mStaticDotDiameter + this.mDotPadding;
                iconState3.xTranslation = actualPaddingStart2;
                int i11 = this.mNumDots;
                if (i11 < 1) {
                    if (i11 == 0 && iconState3.iconAppearAmount < 0.8f) {
                        iconState3.visibleState = 0;
                    } else {
                        iconState3.visibleState = 1;
                        this.mNumDots++;
                    }
                    if (this.mNumDots == 1) {
                        i10 *= 1;
                    }
                    actualPaddingStart2 += i10 * iconState3.iconAppearAmount;
                    this.mLastVisibleIconState = iconState3;
                } else {
                    iconState3.visibleState = 2;
                }
            }
        } else if (childCount > 0) {
            this.mLastVisibleIconState = this.mIconStates.get(getChildAt(childCount - 1));
            this.mFirstVisibleIconState = this.mIconStates.get(getChildAt(0));
        }
        if (this.mDark && actualPaddingStart2 < getLayoutEnd()) {
            IconState iconState4 = this.mFirstVisibleIconState;
            float f4 = iconState4 == null ? 0.0f : iconState4.xTranslation;
            IconState iconState5 = this.mLastVisibleIconState;
            float layoutEnd2 = ((getLayoutEnd() - getActualPaddingStart()) - (iconState5 != null ? Math.min(getWidth(), iconState5.xTranslation + this.mIconSize) - f4 : 0.0f)) / 2.0f;
            if (i5 != -1) {
                layoutEnd2 = (((getLayoutEnd() - this.mVisualOverflowStart) / 2.0f) + layoutEnd2) / 2.0f;
            }
            for (int i12 = 0; i12 < childCount; i12++) {
                this.mIconStates.get(getChildAt(i12)).xTranslation += layoutEnd2;
            }
        }
        if (isLayoutRtl()) {
            for (int i13 = 0; i13 < childCount; i13++) {
                View childAt2 = getChildAt(i13);
                IconState iconState6 = this.mIconStates.get(childAt2);
                iconState6.xTranslation = (getWidth() - iconState6.xTranslation) - childAt2.getWidth();
            }
        }
        StatusBarIconView statusBarIconView = this.mIsolatedIcon;
        if (statusBarIconView != null && (iconState = this.mIconStates.get(statusBarIconView)) != null) {
            iconState.xTranslation = (this.mIsolatedIconLocation.left - this.mAbsolutePosition[0]) - (((1.0f - this.mIsolatedIcon.getIconScale()) * this.mIsolatedIcon.getWidth()) / 2.0f);
            iconState.visibleState = 0;
        }
        if (view != null) {
            IconState iconState7 = this.mLastVisibleIconState;
            if (iconState7 == null || iconState7.visibleState != 1) {
                float f5 = f > 1.0f ? 1.0f : f;
                if (childCount > 0) {
                    View childAt3 = getChildAt(0);
                    if (actualPaddingStart2 >= getActualPaddingStart() && f5 > 0.0f && f5 < 1.0f && i5 != -1) {
                        actualPaddingStart2 = getActualPaddingStart() + (childAt3.getWidth() * this.mFirstVisibleIconState.scaleX);
                    }
                }
                f2 = actualPaddingStart2 + (f5 * 12.0f);
            } else {
                f2 = actualPaddingStart2 + this.mStaticDotDiameter + this.mDotPadding + 12.0f;
            }
            if (f2 < this.mStowLayoutPadding) {
                f2 = this.mStowLayoutPadding;
            }
            if (isLayoutRtl()) {
                f2 = -f2;
            }
            view.setTranslationX(f2);
        }
    }

    private float getLayoutEnd() {
        return getActualWidth() - getActualPaddingEnd();
    }

    private float getActualPaddingEnd() {
        float f = this.mActualPaddingEnd;
        return f == -2.1474836E9f ? getPaddingEnd() : f;
    }

    private float getActualPaddingStart() {
        float f = this.mActualPaddingStart;
        return f == -2.1474836E9f ? getPaddingStart() : f;
    }

    public void setIsStaticLayout(boolean z) {
        this.mIsStaticLayout = z;
    }

    public void setActualLayoutWidth(int i) {
        this.mActualLayoutWidth = i;
    }

    public void setActualPaddingEnd(float f) {
        this.mActualPaddingEnd = f;
    }

    public void setActualPaddingStart(float f) {
        this.mActualPaddingStart = f;
    }

    public int getActualWidth() {
        int i = this.mActualLayoutWidth;
        return i == Integer.MIN_VALUE ? getWidth() : i;
    }

    public int getFinalTranslationX() {
        if (this.mLastVisibleIconState == null) {
            return 0;
        }
        return Math.min(getWidth(), (int) (isLayoutRtl() ? getWidth() - this.mLastVisibleIconState.xTranslation : this.mLastVisibleIconState.xTranslation + this.mIconSize));
    }

    private float getMaxOverflowStart() {
        return getLayoutEnd() - this.mOverflowWidth;
    }

    public void setChangingViewPositions(boolean z) {
        this.mChangingViewPositions = z;
    }

    public void setDark(boolean z, boolean z2, long j) {
        this.mDark = z;
        this.mDisallowNextAnimation |= !z2;
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt instanceof StatusBarIconView) {
                ((StatusBarIconView) childAt).setDark(z, z2, j);
            }
        }
    }

    public IconState getIconState(StatusBarIconView statusBarIconView) {
        return this.mIconStates.get(statusBarIconView);
    }

    public void setSpeedBumpIndex(int i) {
        this.mSpeedBumpIndex = i;
    }

    public void setOpenedAmount(float f) {
        this.mOpenedAmount = f;
    }

    public boolean hasOverflow() {
        return this.mNumDots > 0;
    }

    public boolean hasPartialOverflow() {
        int i = this.mNumDots;
        return i > 0 && i < 1;
    }

    public int getPartialOverflowExtraPadding() {
        if (!hasPartialOverflow()) {
            return 0;
        }
        int i = (1 - this.mNumDots) * (this.mStaticDotDiameter + this.mDotPadding);
        return getFinalTranslationX() + i > getWidth() ? getWidth() - getFinalTranslationX() : i;
    }

    public int getNoOverflowExtraPadding() {
        if (this.mNumDots != 0) {
            return 0;
        }
        int i = this.mOverflowWidth;
        return getFinalTranslationX() + i > getWidth() ? getWidth() - getFinalTranslationX() : i;
    }

    public int getIconSize() {
        return this.mIconSize;
    }

    public void setAnimationsEnabled(boolean z) {
        if (!z && this.mAnimationsEnabled) {
            for (int i = 0; i < getChildCount(); i++) {
                View childAt = getChildAt(i);
                IconState iconState = this.mIconStates.get(childAt);
                if (iconState != null) {
                    iconState.cancelAnimations(childAt);
                    iconState.applyToView(childAt);
                }
            }
        }
        this.mAnimationsEnabled = z;
    }

    public void setReplacingIcons(ArrayMap<String, ArrayList<StatusBarIcon>> arrayMap) {
        this.mReplacingIcons = arrayMap;
    }

    public void showIconIsolated(StatusBarIconView statusBarIconView, boolean z) {
        if (z) {
            this.mIsolatedIconForAnimation = statusBarIconView != null ? statusBarIconView : this.mIsolatedIcon;
        }
        this.mIsolatedIcon = statusBarIconView;
        updateState();
    }

    public void setIsolatedIconLocation(Rect rect, boolean z) {
        this.mIsolatedIconLocation = rect;
        if (z) {
            updateState();
        }
    }

    public void setStowLayout(View view) {
        this.mStowLayout = view;
    }

    public class IconState extends ViewState {
        public static final int NO_VALUE = Integer.MIN_VALUE;
        public boolean isLastExpandIcon;
        private boolean justReplaced;
        public boolean needsCannedAnimation;
        public boolean noAnimations;
        public boolean translateContent;
        public boolean useFullTransitionAmount;
        public boolean useLinearTransitionAmount;
        public int visibleState;
        public float iconAppearAmount = 1.0f;
        public float clampedAppearAmount = 1.0f;
        public boolean justAdded = true;
        public int iconColor = 0;
        public int customTransformHeight = Integer.MIN_VALUE;

        public IconState() {
        }

        /* JADX WARN: Code duplicated, block: B:27:0x0055  */
        @Override // com.android.systemui.statusbar.notification.stack.ViewState
        public void applyToView(View view) {
            boolean z;
            AnimationProperties animationProperties;
            AnimationProperties animationProperties2;
            boolean z2;
            if (view instanceof StatusBarIconView) {
                StatusBarIconView statusBarIconView = (StatusBarIconView) view;
                AnimationProperties animationProperties3 = null;
                boolean z3 = (!NotificationIconContainer.this.mAnimationsEnabled || NotificationIconContainer.this.mDisallowNextAnimation || this.noAnimations) ? false : true;
                if (z3) {
                    if (this.justAdded || this.justReplaced) {
                        super.applyToView(statusBarIconView);
                        if (!this.justAdded || this.iconAppearAmount == 0.0f) {
                            animationProperties2 = null;
                            z2 = false;
                        } else {
                            statusBarIconView.setAlpha(0.0f);
                            statusBarIconView.setVisibleState(2, false);
                            animationProperties = NotificationIconContainer.ADD_ICON_PROPERTIES;
                            animationProperties2 = animationProperties;
                            z2 = true;
                        }
                    } else if (this.visibleState != statusBarIconView.getVisibleState()) {
                        animationProperties = NotificationIconContainer.DOT_ANIMATION_PROPERTIES;
                        animationProperties2 = animationProperties;
                        z2 = true;
                    } else {
                        animationProperties2 = null;
                        z2 = false;
                    }
                    if (!z2 && NotificationIconContainer.this.mAddAnimationStartIndex >= 0 && NotificationIconContainer.this.indexOfChild(view) >= NotificationIconContainer.this.mAddAnimationStartIndex && (statusBarIconView.getVisibleState() != 2 || this.visibleState != 2)) {
                        animationProperties2 = NotificationIconContainer.DOT_ANIMATION_PROPERTIES;
                        z2 = true;
                    }
                    if (this.needsCannedAnimation) {
                        AnimationFilter animationFilter = NotificationIconContainer.sTempProperties.getAnimationFilter();
                        animationFilter.reset();
                        animationFilter.combineFilter(NotificationIconContainer.ICON_ANIMATION_PROPERTIES.getAnimationFilter());
                        NotificationIconContainer.sTempProperties.resetCustomInterpolators();
                        NotificationIconContainer.sTempProperties.combineCustomInterpolators(NotificationIconContainer.ICON_ANIMATION_PROPERTIES);
                        if (animationProperties2 != null) {
                            animationFilter.combineFilter(animationProperties2.getAnimationFilter());
                            NotificationIconContainer.sTempProperties.combineCustomInterpolators(animationProperties2);
                        }
                        animationProperties2 = NotificationIconContainer.sTempProperties;
                        animationProperties2.setDuration(100L);
                        NotificationIconContainer notificationIconContainer = NotificationIconContainer.this;
                        notificationIconContainer.mCannedAnimationStartIndex = notificationIconContainer.indexOfChild(view);
                        z2 = true;
                    }
                    if (z2 || NotificationIconContainer.this.mCannedAnimationStartIndex < 0 || NotificationIconContainer.this.indexOfChild(view) <= NotificationIconContainer.this.mCannedAnimationStartIndex || (statusBarIconView.getVisibleState() == 2 && this.visibleState == 2)) {
                        AnimationProperties animationProperties4 = animationProperties2;
                        z = z2;
                        animationProperties3 = animationProperties4;
                    } else {
                        AnimationFilter animationFilter2 = NotificationIconContainer.sTempProperties.getAnimationFilter();
                        animationFilter2.reset();
                        animationFilter2.animateX();
                        NotificationIconContainer.sTempProperties.resetCustomInterpolators();
                        animationProperties3 = NotificationIconContainer.sTempProperties;
                        animationProperties3.setDuration(100L);
                        z = true;
                    }
                    if (NotificationIconContainer.this.mIsolatedIconForAnimation != null) {
                        if (view == NotificationIconContainer.this.mIsolatedIconForAnimation) {
                            animationProperties3 = NotificationIconContainer.UNISOLATION_PROPERTY;
                            animationProperties3.setDelay(NotificationIconContainer.this.mIsolatedIcon != null ? 100L : 0L);
                        } else {
                            animationProperties3 = NotificationIconContainer.UNISOLATION_PROPERTY_OTHERS;
                            animationProperties3.setDelay(NotificationIconContainer.this.mIsolatedIcon == null ? 100L : 0L);
                        }
                        z = true;
                    }
                } else {
                    z = false;
                }
                statusBarIconView.setVisibleState(this.visibleState, z3);
                statusBarIconView.setIconColor(this.iconColor, this.needsCannedAnimation && z3);
                if (z) {
                    animateTo(statusBarIconView, animationProperties3);
                } else {
                    super.applyToView(view);
                }
                statusBarIconView.setIsInShelf(this.iconAppearAmount == 1.0f);
            }
            this.justAdded = false;
            this.justReplaced = false;
            this.needsCannedAnimation = false;
        }

        public boolean hasCustomTransformHeight() {
            return this.isLastExpandIcon && this.customTransformHeight != Integer.MIN_VALUE;
        }

        @Override // com.android.systemui.statusbar.notification.stack.ViewState
        public void initFrom(View view) {
            super.initFrom(view);
            if (view instanceof StatusBarIconView) {
                this.iconColor = ((StatusBarIconView) view).getStaticDrawableColor();
            }
        }
    }
}
