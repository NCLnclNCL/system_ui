package com.coloros.systemui.navbar;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Size;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.OppoBezierInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.util.StatusBarIconTintUtil;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureKeysModeObserver;

/* JADX INFO: loaded from: classes2.dex */
public class GestureUpGuideBarView extends LinearLayout {
    private static final int ALPHA_OPAQUE = 256;
    private static final int ALPHA_SHIFT_NUMBER = 24;
    private static final float BACK_HOME_BACK_LANDSCAPE = 0.257f;
    private static final float BACK_HOME_BACK_PORTRAIT = 0.224f;
    private static final int COLOR_BLACK = 6710886;
    private static final int COLOR_WHITE = 16777215;
    private static final long DURATION_AUTO_SHALLOW = 2000;
    private static final float ONLY_HOME_LANDSCAPE = 0.257f;
    private static final float ONLY_HOME_PORTRAIT = 0.335f;
    private static final String TAG = "HoverNavigationBarView";
    private Runnable mAutoShallowRunnable;
    private int mBarHeight;
    private Context mContext;
    private int mEdge;
    private boolean mFollowScreenRotation;
    private int mGapEdge;
    private IObserverListener mGestureFollowScreenListener;
    private IObserverListener mGestureKeysModeListener;
    private boolean mHighLight;
    private boolean mIconDark;
    private int mIconHeight;
    private boolean mIsLayoutRtl;
    private Drawable mLeftDrawable;
    private int mMiddleButtonHeight;
    private float mMiddleButtonWidth;
    private Drawable mMiddleDrawable;
    private boolean mOnlyHomeBar;
    private int mOrientation;
    private float mRelativeAlpha;
    private Drawable mRightDrawable;
    private int mRotation;
    private float mScreenHeight;
    private float mScreenWidth;
    private int mSideButtonHeight;
    private float mSideButtonWidth;
    private Runnable mUpdateRunnable;

    public /* synthetic */ void lambda$new$0$GestureUpGuideBarView(boolean z) {
        setGestureKeysMode();
    }

    public /* synthetic */ void lambda$new$1$GestureUpGuideBarView(boolean z) {
        setScreenFollowRotationMode();
    }

    public GestureUpGuideBarView(@NonNull Context context) {
        super(context);
        this.mSideButtonHeight = 0;
        this.mSideButtonWidth = 0.0f;
        this.mMiddleButtonHeight = 0;
        this.mMiddleButtonWidth = 0.0f;
        this.mScreenWidth = 0.0f;
        this.mScreenHeight = 0.0f;
        this.mRotation = 0;
        this.mIconDark = true;
        this.mHighLight = false;
        this.mOnlyHomeBar = false;
        this.mAutoShallowRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$j4m50IKjhjZOGeg3f9dWEU6BhZE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.hideHighLightAnimation();
            }
        };
        this.mUpdateRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$SjhV1-EyujzsjzmukPqFZISRCwA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateButtonViews();
            }
        };
        this.mGestureKeysModeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$wgnxoQ7C8hbmqMvBQHSELHcKmVI
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$GestureUpGuideBarView(z);
            }
        };
        this.mGestureFollowScreenListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$Jx3Bt6WFPnPiXFZGKK2r4KwzMrc
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$1$GestureUpGuideBarView(z);
            }
        };
        this.mFollowScreenRotation = SwipeUpGestureFollowRotationObserver.getInstance().getSwipeUpGestureFollowRotationType() == 1;
        init(context);
    }

    public GestureUpGuideBarView(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSideButtonHeight = 0;
        this.mSideButtonWidth = 0.0f;
        this.mMiddleButtonHeight = 0;
        this.mMiddleButtonWidth = 0.0f;
        this.mScreenWidth = 0.0f;
        this.mScreenHeight = 0.0f;
        this.mRotation = 0;
        this.mIconDark = true;
        this.mHighLight = false;
        this.mOnlyHomeBar = false;
        this.mAutoShallowRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$j4m50IKjhjZOGeg3f9dWEU6BhZE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.hideHighLightAnimation();
            }
        };
        this.mUpdateRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$SjhV1-EyujzsjzmukPqFZISRCwA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateButtonViews();
            }
        };
        this.mGestureKeysModeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$wgnxoQ7C8hbmqMvBQHSELHcKmVI
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$GestureUpGuideBarView(z);
            }
        };
        this.mGestureFollowScreenListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$Jx3Bt6WFPnPiXFZGKK2r4KwzMrc
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$1$GestureUpGuideBarView(z);
            }
        };
        this.mFollowScreenRotation = SwipeUpGestureFollowRotationObserver.getInstance().getSwipeUpGestureFollowRotationType() == 1;
        init(context);
    }

    public GestureUpGuideBarView(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mSideButtonHeight = 0;
        this.mSideButtonWidth = 0.0f;
        this.mMiddleButtonHeight = 0;
        this.mMiddleButtonWidth = 0.0f;
        this.mScreenWidth = 0.0f;
        this.mScreenHeight = 0.0f;
        this.mRotation = 0;
        this.mIconDark = true;
        this.mHighLight = false;
        this.mOnlyHomeBar = false;
        this.mAutoShallowRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$j4m50IKjhjZOGeg3f9dWEU6BhZE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.hideHighLightAnimation();
            }
        };
        this.mUpdateRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$SjhV1-EyujzsjzmukPqFZISRCwA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateButtonViews();
            }
        };
        this.mGestureKeysModeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$wgnxoQ7C8hbmqMvBQHSELHcKmVI
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$GestureUpGuideBarView(z);
            }
        };
        this.mGestureFollowScreenListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$Jx3Bt6WFPnPiXFZGKK2r4KwzMrc
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$1$GestureUpGuideBarView(z);
            }
        };
        this.mFollowScreenRotation = SwipeUpGestureFollowRotationObserver.getInstance().getSwipeUpGestureFollowRotationType() == 1;
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        this.mGapEdge = this.mContext.getResources().getDimensionPixelOffset(R.dimen.oppo_gesture_guide_bar_gap);
        this.mEdge = this.mContext.getResources().getDimensionPixelOffset(R.dimen.oppo_gesture_guide_bar_edge);
        this.mBarHeight = this.mContext.getResources().getDimensionPixelOffset(R.dimen.oppo_gesture_guide_bar_height);
        this.mIconHeight = this.mContext.getResources().getDimensionPixelOffset(R.dimen.oppo_gesture_guide_bar_icon_height);
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        this.mScreenWidth = displayMetrics.widthPixels;
        this.mScreenHeight = displayMetrics.heightPixels;
        float f = this.mScreenWidth;
        float f2 = this.mScreenHeight;
        if (f > f2) {
            this.mScreenWidth = f2;
            this.mScreenHeight = f;
        }
        if (this.mOnlyHomeBar) {
            this.mMiddleDrawable = this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_middle);
            this.mMiddleButtonHeight = this.mMiddleDrawable.getIntrinsicHeight();
            if (this.mRotation == 0) {
                this.mMiddleButtonWidth = this.mScreenWidth * ONLY_HOME_PORTRAIT;
            } else {
                this.mMiddleButtonWidth = this.mScreenHeight * 0.257f;
            }
        } else {
            this.mLeftDrawable = this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_left);
            this.mMiddleDrawable = this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_middle);
            this.mRightDrawable = this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_right);
            this.mMiddleButtonHeight = this.mMiddleDrawable.getIntrinsicHeight();
            this.mMiddleButtonWidth = this.mContext.getResources().getDimensionPixelOffset(R.dimen.oppo_gesture_up_guide_bar_icon_width);
        }
        this.mSideButtonHeight = this.mLeftDrawable.getIntrinsicHeight();
        this.mSideButtonWidth = this.mScreenWidth * BACK_HOME_BACK_PORTRAIT;
        this.mIsLayoutRtl = getLayoutDirection() == 1;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        SwipeUpGestureKeysModeObserver.getInstance().addListener(this.mGestureKeysModeListener);
        SwipeUpGestureFollowRotationObserver.getInstance().addListener(this.mGestureFollowScreenListener);
        setGestureKeysMode();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        SwipeUpGestureKeysModeObserver.getInstance().removeListener(this.mGestureKeysModeListener);
        SwipeUpGestureFollowRotationObserver.getInstance().removeListener(this.mGestureFollowScreenListener);
    }

    public void onRotationChanged(int i, boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onRotationChanged rotation:" + i + " oldRotation:" + this.mRotation + " forceUpdate:" + z);
        if (this.mRotation != i || z) {
            this.mRotation = i;
            post(this.mUpdateRunnable);
        }
    }

    public void setScreenFollowRotationMode() {
        this.mFollowScreenRotation = SwipeUpGestureFollowRotationObserver.getInstance().getSwipeUpGestureFollowRotationType() == 1;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "mFollowScreenRotation : " + this.mFollowScreenRotation);
        updateButtonViews();
    }

    public void setGestureKeysMode() {
        boolean z = SwipeUpGestureKeysModeObserver.getInstance().getSwipeUpGestureKeysMode() == 1;
        if (this.mOnlyHomeBar != z) {
            this.mOnlyHomeBar = z;
            init(this.mContext);
            updateButtonViews();
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        updateButtonViews();
    }

    private void updateViewLayoutParams(int i, int i2, int i3) {
        View viewFindViewById = findViewById(i);
        if (viewFindViewById != null) {
            ViewGroup.LayoutParams layoutParams = viewFindViewById.getLayoutParams();
            layoutParams.height = i2;
            layoutParams.width = i3;
            viewFindViewById.setLayoutParams(layoutParams);
        }
    }

    private Drawable getMiddleDrawable(int i) {
        if (isSideNavBar()) {
            return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_land_middle);
        }
        if (this.mIconDark) {
            return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_middle);
        }
        return this.mMiddleDrawable;
    }

    private Drawable getLeftDrawable(int i) {
        return getEdgeDrawable(i, true);
    }

    private Drawable getRightDrawable(int i) {
        return getEdgeDrawable(i, false);
    }

    private Drawable getEdgeDrawable(int i, boolean z) {
        if (this.mOnlyHomeBar) {
            return null;
        }
        if (z) {
            if (this.mIsLayoutRtl) {
                if (isSideNavBar()) {
                    return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_land_right);
                }
                if (this.mIconDark) {
                    return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_right);
                }
                return this.mRightDrawable;
            }
            if (isSideNavBar()) {
                return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_land_left);
            }
            if (this.mIconDark) {
                return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_left);
            }
            return this.mLeftDrawable;
        }
        if (this.mIsLayoutRtl) {
            if (isSideNavBar()) {
                return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_land_left);
            }
            if (this.mIconDark) {
                return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_left);
            }
            return this.mLeftDrawable;
        }
        if (isSideNavBar()) {
            return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_land_right);
        }
        if (this.mIconDark) {
            return this.mContext.getDrawable(R.drawable.navbar_gesture_up_guide_right);
        }
        return this.mRightDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Drawable getDrawableByViewId(int i, int i2) {
        if (i == R.id.oppo_navigation_bar_recent) {
            return getLeftDrawable(i2);
        }
        if (i == R.id.oppo_navigation_bar_back) {
            return getRightDrawable(i2);
        }
        if (i == R.id.oppo_navigation_bar_home) {
            return getMiddleDrawable(i2);
        }
        return null;
    }

    public void onTouchDown() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onTouchDown mIconDark:" + this.mIconDark);
        showHighLightAnimation();
    }

    public void onTouchUpOrCancel() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onTouchDown mIconDark:" + this.mIconDark);
        removeCallbacks(this.mAutoShallowRunnable);
        postDelayed(this.mAutoShallowRunnable, DURATION_AUTO_SHALLOW);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateButtonViews() {
        if (isSideNavBar()) {
            this.mSideButtonHeight = this.mLeftDrawable.getIntrinsicHeight();
            this.mSideButtonWidth = this.mScreenWidth * BACK_HOME_BACK_PORTRAIT;
            this.mMiddleButtonHeight = this.mMiddleDrawable.getIntrinsicHeight();
            if (this.mOnlyHomeBar) {
                this.mMiddleButtonWidth = this.mScreenWidth * ONLY_HOME_PORTRAIT;
            } else {
                this.mMiddleButtonWidth = this.mScreenWidth * BACK_HOME_BACK_PORTRAIT;
            }
        } else {
            int i = this.mRotation;
            if (i == 1 || i == 3) {
                this.mSideButtonHeight = this.mLeftDrawable.getIntrinsicHeight();
                this.mSideButtonWidth = this.mScreenHeight * 0.257f;
                this.mMiddleButtonHeight = this.mMiddleDrawable.getIntrinsicHeight();
                this.mMiddleButtonWidth = this.mScreenHeight * 0.257f;
            } else {
                this.mSideButtonHeight = this.mLeftDrawable.getIntrinsicHeight();
                this.mSideButtonWidth = this.mScreenWidth * BACK_HOME_BACK_PORTRAIT;
                this.mMiddleButtonHeight = this.mMiddleDrawable.getIntrinsicHeight();
                if (this.mOnlyHomeBar) {
                    this.mMiddleButtonWidth = this.mScreenWidth * ONLY_HOME_PORTRAIT;
                } else {
                    this.mMiddleButtonWidth = this.mScreenWidth * BACK_HOME_BACK_PORTRAIT;
                }
            }
        }
        if (isSideNavBar()) {
            setOrientation(1);
            this.mOrientation = 2;
            if (this.mRotation == 1) {
                if (this.mIsLayoutRtl) {
                    setGravity(8388627);
                } else {
                    setGravity(8388629);
                }
            } else if (this.mIsLayoutRtl) {
                setGravity(8388629);
            } else {
                setGravity(8388627);
            }
        } else {
            setOrientation(0);
            setGravity(81);
            this.mOrientation = 1;
        }
        if (this.mOrientation == 1) {
            updateViewLayoutParams(R.id.oppo_navigation_bar_edge1, -1, this.mEdge);
            updateViewLayoutParams(R.id.oppo_navigation_bar_edge2, -1, this.mEdge);
            updateViewLayoutParams(R.id.oppo_navigation_bar_gap1, -1, this.mGapEdge);
            updateViewLayoutParams(R.id.oppo_navigation_bar_gap2, -1, this.mGapEdge);
            updateViewLayoutParams(R.id.oppo_navigation_bar_recent, this.mSideButtonHeight, (int) this.mSideButtonWidth);
            updateViewLayoutParams(R.id.oppo_navigation_bar_home, this.mMiddleButtonHeight, (int) this.mMiddleButtonWidth);
            updateViewLayoutParams(R.id.oppo_navigation_bar_back, this.mSideButtonHeight, (int) this.mSideButtonWidth);
        } else {
            updateViewLayoutParams(R.id.oppo_navigation_bar_edge1, this.mEdge, -1);
            updateViewLayoutParams(R.id.oppo_navigation_bar_edge2, this.mEdge, -1);
            updateViewLayoutParams(R.id.oppo_navigation_bar_gap1, this.mGapEdge, -1);
            updateViewLayoutParams(R.id.oppo_navigation_bar_gap2, this.mGapEdge, -1);
            updateViewLayoutParams(R.id.oppo_navigation_bar_recent, (int) this.mSideButtonWidth, this.mSideButtonHeight);
            updateViewLayoutParams(R.id.oppo_navigation_bar_home, (int) this.mMiddleButtonWidth, this.mMiddleButtonHeight);
            updateViewLayoutParams(R.id.oppo_navigation_bar_back, (int) this.mSideButtonWidth, this.mSideButtonHeight);
        }
        updateDrawables();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDrawables() {
        ImageView imageView = (ImageView) findViewById(R.id.oppo_navigation_bar_recent);
        ImageView imageView2 = (ImageView) findViewById(R.id.oppo_navigation_bar_home);
        ImageView imageView3 = (ImageView) findViewById(R.id.oppo_navigation_bar_back);
        this.mIsLayoutRtl = getLayoutDirection() == 1;
        if (imageView != null && imageView2 != null && imageView3 != null) {
            imageView.setBackground(getLeftDrawable(this.mRotation));
            imageView3.setBackground(getRightDrawable(this.mRotation));
            imageView2.setBackground(getMiddleDrawable(this.mRotation));
            if (this.mOnlyHomeBar) {
                imageView.setVisibility(8);
                imageView3.setVisibility(8);
            } else {
                imageView.setVisibility(0);
                imageView3.setVisibility(0);
            }
        }
        setIconsDark(this.mIconDark);
    }

    public void setIconsDark(boolean z) {
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_recent), this.mIconDark);
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_home), this.mIconDark);
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_back), this.mIconDark);
    }

    private void setIconDark(ImageView imageView, boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setIconDark dark:" + z + ", mRelativeAlpha:" + this.mRelativeAlpha + ", icon:" + imageView);
        if (imageView != null) {
            imageView.setBackground(getDrawableByViewId(imageView.getId(), this.mRotation));
        }
    }

    private void showHighLightAnimation() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "showHighLightAnimation() mHighLight:" + this.mHighLight);
        if (this.mHighLight) {
            return;
        }
        removeCallbacks(this.mAutoShallowRunnable);
        this.mHighLight = true;
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(360L);
        valueAnimatorOfFloat.setInterpolator(new OppoBezierInterpolator(0.42d, 0.0d, 0.75d, 1.0d, true));
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$xQ02algwrr8IsPsM0D0nQy3w-WI
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$showHighLightAnimation$2$GestureUpGuideBarView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.navbar.GestureUpGuideBarView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                GestureUpGuideBarView.this.updateIconsTintColor(0.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                GestureUpGuideBarView.this.updateIconsTintColor(1.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                GestureUpGuideBarView.this.updateIconsTintColor(1.0f);
            }
        });
        valueAnimatorOfFloat.start();
    }

    public /* synthetic */ void lambda$showHighLightAnimation$2$GestureUpGuideBarView(ValueAnimator valueAnimator) {
        updateIconsTintColor(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideHighLightAnimation() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "hideHighLightAnimation() mHighLight:" + this.mHighLight);
        if (this.mHighLight) {
            this.mHighLight = false;
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
            valueAnimatorOfFloat.setDuration(720L);
            valueAnimatorOfFloat.setInterpolator(new OppoBezierInterpolator(0.42d, 0.0d, 0.58d, 1.0d, true));
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$3_IItrMzvmOceG9B4v6NieYZuxg
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$hideHighLightAnimation$3$GestureUpGuideBarView(valueAnimator);
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.navbar.GestureUpGuideBarView.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    GestureUpGuideBarView.this.updateIconsTintColor(1.0f);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    GestureUpGuideBarView.this.updateIconsTintColor(0.0f);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    GestureUpGuideBarView.this.updateIconsTintColor(0.0f);
                }
            });
            valueAnimatorOfFloat.start();
        }
    }

    public /* synthetic */ void lambda$hideHighLightAnimation$3$GestureUpGuideBarView(ValueAnimator valueAnimator) {
        updateIconsTintColor(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    public void updateIconsTintColor(float f) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateIconsTintColor alpha:" + f + ", mRelativeAlpha:" + this.mRelativeAlpha);
        this.mRelativeAlpha = f;
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_recent), this.mIconDark);
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_home), this.mIconDark);
        setIconDark((ImageView) findViewById(R.id.oppo_navigation_bar_back), this.mIconDark);
    }

    private void updateAlpha(ImageView imageView, boolean z, float f) {
        int i = ((int) (256.0f * f)) << 24;
        int i2 = 16777215 + i;
        if (z) {
            i2 = i + COLOR_BLACK;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateAlpha() alpha:" + f + " tintColor:" + Integer.toHexString(i2));
        StatusBarIconTintUtil.applyTintImageView(this.mContext, imageView, i2);
    }

    private ImageView getAnimationView(boolean z, int i, int i2) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "startAnimation, isBack:" + z + ", rotation:" + i2 + ", gestureDirection:" + i + ", mIsLayoutRtl:" + this.mIsLayoutRtl);
        if (!(z && i == 0) && (z || i == 0)) {
            if (i2 == 1) {
                return (ImageView) findViewById(R.id.oppo_navigation_bar_back);
            }
            if (i2 == 3) {
                return (ImageView) findViewById(R.id.oppo_navigation_bar_recent);
            }
            if (this.mIsLayoutRtl) {
                return (ImageView) findViewById(R.id.oppo_navigation_bar_back);
            }
            return (ImageView) findViewById(R.id.oppo_navigation_bar_recent);
        }
        if (i2 == 1) {
            return (ImageView) findViewById(R.id.oppo_navigation_bar_recent);
        }
        if (i2 == 3) {
            return (ImageView) findViewById(R.id.oppo_navigation_bar_back);
        }
        if (this.mIsLayoutRtl) {
            return (ImageView) findViewById(R.id.oppo_navigation_bar_recent);
        }
        return (ImageView) findViewById(R.id.oppo_navigation_bar_back);
    }

    public void startAnimation(int i, int i2, int i3) {
        final ImageView animationView;
        final int i4 = this.mRotation;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "startAnimation, keyEvent:" + i + ", rotation:" + i4 + ", direction:" + i2 + ", gestureDirection:" + i3 + ", mIsLayoutRtl:" + this.mIsLayoutRtl);
        onTouchDown();
        if (this.mOnlyHomeBar || i == 4002) {
            animationView = (ImageView) findViewById(R.id.oppo_navigation_bar_home);
        } else if (i == 4003) {
            animationView = getAnimationView(true, i3, i4);
        } else {
            animationView = i == 4001 ? getAnimationView(false, i3, i4) : null;
        }
        if (animationView != null) {
            final ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setDuration(120L);
            valueAnimatorOfFloat.setInterpolator(new OppoBezierInterpolator(0.42d, 0.0d, 0.58d, 1.0d, true));
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$5KOLBKTf0CPLUV_uybmdinA45D0
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$startAnimation$4$GestureUpGuideBarView(animationView, i4, valueAnimator);
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.navbar.GestureUpGuideBarView.3
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    ImageView imageView = animationView;
                    imageView.setBackground(GestureUpGuideBarView.this.getDrawableByViewId(imageView.getId(), i4));
                    animationView.setAlpha(1.0f);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    animationView.setTranslationX(0.0f);
                    animationView.setTranslationY(0.0f);
                    animationView.clearAnimation();
                    GestureUpGuideBarView.this.onTouchUpOrCancel();
                    GestureUpGuideBarView.this.updateDrawables();
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    animationView.setTranslationX(0.0f);
                    animationView.setTranslationY(0.0f);
                    animationView.clearAnimation();
                    GestureUpGuideBarView.this.onTouchUpOrCancel();
                    GestureUpGuideBarView.this.updateDrawables();
                }
            });
            ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat2.setDuration(150L);
            valueAnimatorOfFloat2.setInterpolator(new OppoBezierInterpolator(0.25d, 0.1d, 0.25d, 1.0d, true));
            valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpGuideBarView$T-mncYEMMnyMBiRLGEThwvhcCr8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$startAnimation$5$GestureUpGuideBarView(animationView, i4, valueAnimator);
                }
            });
            valueAnimatorOfFloat2.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.navbar.GestureUpGuideBarView.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    animationView.setVisibility(0);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    animationView.setTranslationX(0.0f);
                    animationView.setTranslationY(0.0f);
                    valueAnimatorOfFloat.start();
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    animationView.setTranslationX(0.0f);
                    animationView.setTranslationY(0.0f);
                    valueAnimatorOfFloat.start();
                }
            });
            valueAnimatorOfFloat2.start();
        }
    }

    public /* synthetic */ void lambda$startAnimation$4$GestureUpGuideBarView(ImageView imageView, int i, ValueAnimator valueAnimator) {
        Float f = (Float) valueAnimator.getAnimatedValue();
        imageView.setAlpha(f.floatValue());
        if (this.mFollowScreenRotation) {
            imageView.setTranslationY((this.mBarHeight - this.mIconHeight) * (-1.0f) * f.floatValue());
            return;
        }
        if (i == 1) {
            imageView.setTranslationX((this.mBarHeight - this.mIconHeight) * (-1.0f) * f.floatValue());
        } else if (i == 3) {
            imageView.setTranslationX((this.mBarHeight - this.mIconHeight) * f.floatValue());
        } else {
            imageView.setTranslationY((this.mBarHeight - this.mIconHeight) * (-1.0f) * f.floatValue());
        }
    }

    public /* synthetic */ void lambda$startAnimation$5$GestureUpGuideBarView(ImageView imageView, int i, ValueAnimator valueAnimator) {
        Float f = (Float) valueAnimator.getAnimatedValue();
        imageView.setAlpha(1.0f - f.floatValue());
        if (i == 1) {
            imageView.setTranslationX((this.mBarHeight - this.mIconHeight) * (-1.0f) * f.floatValue());
        } else if (i == 3) {
            imageView.setTranslationX((this.mBarHeight - this.mIconHeight) * f.floatValue());
        } else {
            imageView.setTranslationY((this.mBarHeight - this.mIconHeight) * (-1.0f) * f.floatValue());
        }
    }

    public void updateScreenSize(Size size) {
        this.mScreenWidth = size.getWidth();
        this.mScreenHeight = size.getHeight();
    }

    private boolean isSideNavBar() {
        if (this.mFollowScreenRotation) {
            return false;
        }
        int i = this.mRotation;
        return i == 1 || i == 3;
    }
}
