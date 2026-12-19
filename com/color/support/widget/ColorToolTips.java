package com.color.support.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorDarkModeUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorToolTips extends PopupWindow {
    private static final int DISMISS_BACKGROUND_ALPHA_NORMAL = 255;
    private static final int DISMISS_BACKGROUND_ALPHA_PRESSED = 51;
    public static final int MODE_INFO = 1;
    public static final int MODE_TOOLTIPS = 0;
    private int mAlphaAnimationDuration;
    private Interpolator mAlphaAnimationInterpolator;
    private View mAnchor;
    private Animation.AnimationListener mAnimationListener;
    private Drawable mArrowDownDrawable;
    private int mArrowOverflow;
    private Drawable mArrowUpDrawable;
    private ViewGroup mContentContainer;
    private Rect mContentRectOnScreen;
    private TextView mContentTv;
    private final Context mContext;
    private final Point mCoordsOnWindow;
    private Drawable mDismissBackground;
    private Drawable mDismissSrc;
    private boolean mIsDismissing;
    private ViewGroup mMainPanel;
    private View.OnLayoutChangeListener mOnLayoutChangeListener;
    private PopupWindow.OnDismissListener mOnPopupWindowDismissListener;
    private View mParent;
    private Rect mParentRectOnScreen;
    private float mPivotX;
    private float mPivotY;
    private int mScaleAnimationDuration;
    private Interpolator mScaleAnimationInterpolator;
    private ScrollView mScrollView;
    private final int[] mTmpCoords;
    private Rect mViewPortOnScreen;
    private Rect mViewportOffset;
    private int[] mWindowLocationOnScreen;

    @Deprecated
    public ColorToolTips(Window window) {
        this(window, 0);
    }

    @Deprecated
    public ColorToolTips(Window window, int i) {
        this.mViewPortOnScreen = new Rect();
        this.mTmpCoords = new int[2];
        this.mWindowLocationOnScreen = new int[2];
        this.mCoordsOnWindow = new Point();
        this.mAnimationListener = new Animation.AnimationListener() { // from class: com.color.support.widget.ColorToolTips.1
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                ColorToolTips.this.mIsDismissing = true;
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                ColorToolTips.this.dismissPopupWindow();
                ColorToolTips.this.mIsDismissing = false;
            }
        };
        this.mOnLayoutChangeListener = new View.OnLayoutChangeListener() { // from class: com.color.support.widget.ColorToolTips.2
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
                Rect rect = new Rect(i2, i3, i4, i5);
                Rect rect2 = new Rect(i6, i7, i8, i9);
                if (!ColorToolTips.this.isShowing() || rect.equals(rect2) || ColorToolTips.this.mAnchor == null) {
                    return;
                }
                ColorToolTips.this.dismissPopupWindow();
            }
        };
        this.mOnPopupWindowDismissListener = new PopupWindow.OnDismissListener() { // from class: com.color.support.widget.ColorToolTips.3
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                ColorToolTips.this.mContentContainer.removeAllViews();
            }
        };
        this.mContext = window.getContext();
        init(i);
    }

    public ColorToolTips(Context context) {
        this(context, 0);
    }

    public ColorToolTips(Context context, int i) {
        this.mViewPortOnScreen = new Rect();
        this.mTmpCoords = new int[2];
        this.mWindowLocationOnScreen = new int[2];
        this.mCoordsOnWindow = new Point();
        this.mAnimationListener = new Animation.AnimationListener() { // from class: com.color.support.widget.ColorToolTips.1
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                ColorToolTips.this.mIsDismissing = true;
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                ColorToolTips.this.dismissPopupWindow();
                ColorToolTips.this.mIsDismissing = false;
            }
        };
        this.mOnLayoutChangeListener = new View.OnLayoutChangeListener() { // from class: com.color.support.widget.ColorToolTips.2
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
                Rect rect = new Rect(i2, i3, i4, i5);
                Rect rect2 = new Rect(i6, i7, i8, i9);
                if (!ColorToolTips.this.isShowing() || rect.equals(rect2) || ColorToolTips.this.mAnchor == null) {
                    return;
                }
                ColorToolTips.this.dismissPopupWindow();
            }
        };
        this.mOnPopupWindowDismissListener = new PopupWindow.OnDismissListener() { // from class: com.color.support.widget.ColorToolTips.3
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                ColorToolTips.this.mContentContainer.removeAllViews();
            }
        };
        this.mContext = context;
        init(i);
    }

    public void init(int i) {
        int i2;
        int i3;
        if (i == 0) {
            i2 = R.attr.colorToolTipsStyle;
            i3 = R.style.ColorToolTips;
        } else {
            i2 = R.attr.colorToolTipsDetailFloatingStyle;
            i3 = R.style.ColorToolTips_DetailFloating;
        }
        TypedArray typedArrayObtainStyledAttributes = this.mContext.obtainStyledAttributes(null, R.styleable.ColorToolTips, i2, i3);
        Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorToolTips_colorToolTipsBackground);
        this.mArrowUpDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorToolTips_colorToolTipsArrowUpDrawable);
        this.mArrowDownDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorToolTips_colorToolTipsArrowDownDrawable);
        this.mArrowOverflow = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsArrowOverflowOffset, 0);
        int dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsMinWidth, 0);
        int i4 = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorToolTips_colorToolTipsContainerLayoutGravity, 0);
        int dimensionPixelSize2 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsContainerLayoutMarginStart, 0);
        int dimensionPixelSize3 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsContainerLayoutMarginTop, 0);
        int dimensionPixelSize4 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsContainerLayoutMarginEnd, 0);
        int dimensionPixelSize5 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsContainerLayoutMarginBottom, 0);
        ColorStateList colorStateList = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorToolTips_colorToolTipsContentTextColor);
        boolean z = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorToolTips_colorToolTipsHasDismissButton, true);
        if (z) {
            this.mDismissBackground = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorToolTips_colorToolTipsDismissBackground);
            this.mDismissSrc = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorToolTips_colorToolTipsDismissSrc);
        }
        int dimensionPixelSize6 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsViewportOffsetStart, 0);
        int dimensionPixelSize7 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsViewportOffsetTop, 0);
        int dimensionPixelSize8 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsViewportOffsetEnd, 0);
        int dimensionPixelSize9 = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorToolTips_colorToolTipsViewportOffsetBottom, 0);
        typedArrayObtainStyledAttributes.recycle();
        this.mScaleAnimationDuration = this.mContext.getResources().getInteger(R.integer.oppo_animation_time_move_veryfast);
        this.mAlphaAnimationDuration = this.mContext.getResources().getInteger(R.integer.oppo_animation_time_move_veryfast);
        Interpolator interpolatorLoadInterpolator = AnimationUtils.loadInterpolator(this.mContext, R.interpolator.oppo_curve_opacity_inout);
        this.mAlphaAnimationInterpolator = interpolatorLoadInterpolator;
        this.mScaleAnimationInterpolator = interpolatorLoadInterpolator;
        this.mMainPanel = (ViewGroup) LayoutInflater.from(this.mContext).inflate(R.layout.color_tool_tips_layout, (ViewGroup) null);
        this.mMainPanel.setBackground(drawable);
        this.mMainPanel.setMinimumWidth(dimensionPixelSize);
        this.mContentContainer = createContentContainer(this.mContext);
        ColorDarkModeUtil.setForceDarkAllow(this.mContentContainer, false);
        this.mContentTv = (TextView) this.mMainPanel.findViewById(R.id.contentTv);
        this.mScrollView = (ScrollView) this.mMainPanel.findViewById(R.id.scrollView);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mScrollView.getLayoutParams();
        layoutParams.gravity = i4;
        layoutParams.setMargins(dimensionPixelSize2, dimensionPixelSize3, dimensionPixelSize4, dimensionPixelSize5);
        layoutParams.setMarginStart(dimensionPixelSize2);
        layoutParams.setMarginEnd(dimensionPixelSize4);
        this.mScrollView.setLayoutParams(layoutParams);
        this.mContentTv.setTextSize(0, (int) ColorChangeTextUtil.getSuitableFontSize(this.mContext.getResources().getDimensionPixelSize(R.dimen.tool_tips_content_text_size), this.mContext.getResources().getConfiguration().fontScale, 5));
        this.mContentTv.setTextColor(colorStateList);
        ImageView imageView = (ImageView) this.mMainPanel.findViewById(R.id.dismissIv);
        imageView.setVisibility(z ? 0 : 8);
        if (z) {
            imageView.setBackground(this.mDismissBackground);
            imageView.setImageDrawable(this.mDismissSrc);
            imageView.setImageAlpha(255);
            imageView.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.widget.ColorToolTips.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ColorToolTips.this.dismiss();
                }
            });
            imageView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.widget.ColorToolTips.5
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        if (!(view instanceof ImageView)) {
                            return false;
                        }
                        ((ImageView) view).setImageAlpha(51);
                        return false;
                    }
                    if ((action != 1 && action != 3) || !(view instanceof ImageView)) {
                        return false;
                    }
                    ((ImageView) view).setImageAlpha(255);
                    return false;
                }
            });
        }
        if (!isLayoutRtl(this.mMainPanel)) {
            this.mViewportOffset = new Rect(dimensionPixelSize6, dimensionPixelSize7, dimensionPixelSize8, dimensionPixelSize9);
        } else {
            this.mViewportOffset = new Rect(dimensionPixelSize8, dimensionPixelSize7, dimensionPixelSize6, dimensionPixelSize9);
        }
        setClippingEnabled(false);
        setAnimationStyle(0);
        setBackgroundDrawable(new ColorDrawable(0));
        setOnDismissListener(this.mOnPopupWindowDismissListener);
    }

    private static ViewGroup createContentContainer(Context context) {
        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
        return frameLayout;
    }

    public void show(View view) {
        if (isShowing()) {
            return;
        }
        this.mParent = view.getRootView();
        this.mAnchor = view;
        this.mParent.getWindowVisibleDisplayFrame(this.mViewPortOnScreen);
        registerOrientationHandler();
        this.mContentRectOnScreen = new Rect();
        view.getGlobalVisibleRect(this.mContentRectOnScreen);
        this.mParentRectOnScreen = new Rect();
        this.mParent.getGlobalVisibleRect(this.mParentRectOnScreen);
        int[] iArr = new int[2];
        this.mParent.getLocationOnScreen(iArr);
        this.mContentRectOnScreen.offset(iArr[0], iArr[1]);
        this.mParentRectOnScreen.offset(iArr[0], iArr[1]);
        Rect rect = this.mViewPortOnScreen;
        rect.left = Math.max(rect.left, this.mParentRectOnScreen.left);
        Rect rect2 = this.mViewPortOnScreen;
        rect2.top = Math.max(rect2.top, this.mParentRectOnScreen.top);
        Rect rect3 = this.mViewPortOnScreen;
        rect3.right = Math.min(rect3.right, this.mParentRectOnScreen.right);
        Rect rect4 = this.mViewPortOnScreen;
        rect4.bottom = Math.min(rect4.bottom, this.mParentRectOnScreen.bottom);
        sizePopupWindow();
        refreshCoordinated(this.mContentRectOnScreen);
        prepareContent(this.mContentRectOnScreen);
        setContentView(this.mContentContainer);
        calculatePivot();
        animateEnter();
        showAtLocation(this.mParent, 0, this.mCoordsOnWindow.x, this.mCoordsOnWindow.y);
    }

    private void prepareContent(Rect rect) {
        this.mContentContainer.removeAllViews();
        this.mContentContainer.addView(this.mMainPanel);
        addIndicator(rect);
    }

    private void sizePopupWindow() {
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.tool_tips_max_width) + this.mMainPanel.getPaddingLeft() + this.mMainPanel.getPaddingRight();
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mScrollView.getLayoutParams();
        this.mContentTv.setMaxWidth((((dimensionPixelSize - this.mMainPanel.getPaddingLeft()) - this.mMainPanel.getPaddingRight()) - layoutParams.leftMargin) - layoutParams.rightMargin);
        this.mMainPanel.measure(0, 0);
        setWidth(Math.min(this.mMainPanel.getMeasuredWidth(), dimensionPixelSize));
        setHeight(this.mMainPanel.getMeasuredHeight());
    }

    private void addIndicator(Rect rect) {
        ImageView imageView = new ImageView(this.mContext);
        this.mParent.getRootView().getLocationOnScreen(this.mTmpCoords);
        int i = this.mTmpCoords[0];
        this.mParent.getRootView().getLocationInWindow(this.mTmpCoords);
        int i2 = i - this.mTmpCoords[0];
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = ((rect.centerX() - this.mCoordsOnWindow.x) - i2) - (this.mArrowUpDrawable.getIntrinsicWidth() / 2);
        layoutParams.rightMargin = (getWidth() - layoutParams.leftMargin) - this.mArrowUpDrawable.getIntrinsicWidth();
        if (this.mCoordsOnWindow.y >= rect.top - this.mWindowLocationOnScreen[1]) {
            imageView.setBackground(this.mArrowUpDrawable);
            layoutParams.topMargin = (this.mMainPanel.getPaddingTop() - this.mArrowUpDrawable.getIntrinsicHeight()) + this.mArrowOverflow;
        } else {
            imageView.setBackground(this.mArrowDownDrawable);
            layoutParams.gravity = 80;
            layoutParams.bottomMargin = (this.mMainPanel.getPaddingBottom() - this.mArrowDownDrawable.getIntrinsicHeight()) + this.mArrowOverflow;
        }
        this.mContentContainer.addView(imageView, layoutParams);
    }

    private void refreshCoordinated(Rect rect) {
        int i;
        int iMin = Math.min(rect.centerX() - (getViewportWidth() / 2), this.mViewPortOnScreen.right - getViewportWidth());
        int i2 = rect.top - this.mViewPortOnScreen.top;
        int i3 = this.mViewPortOnScreen.bottom - rect.bottom;
        int viewportHeight = getViewportHeight();
        if (i2 >= viewportHeight) {
            i = rect.top - viewportHeight;
        } else if (i3 >= viewportHeight) {
            i = rect.bottom;
        } else if (i2 > i3) {
            i = this.mViewPortOnScreen.top;
            setHeight(i2);
        } else {
            i = rect.bottom;
            setHeight(i3);
        }
        this.mParent.getRootView().getLocationOnScreen(this.mTmpCoords);
        int[] iArr = this.mTmpCoords;
        int i4 = iArr[0];
        int i5 = iArr[1];
        this.mParent.getRootView().getLocationInWindow(this.mTmpCoords);
        int[] iArr2 = this.mTmpCoords;
        int i6 = iArr2[0];
        int i7 = iArr2[1];
        int[] iArr3 = this.mWindowLocationOnScreen;
        iArr3[0] = i4 - i6;
        iArr3[1] = i5 - i7;
        this.mCoordsOnWindow.set(Math.max(0, (iMin - iArr3[0]) - this.mViewportOffset.left), Math.max(0, (i - this.mWindowLocationOnScreen[1]) - this.mViewportOffset.top));
    }

    private int getViewportWidth() {
        return (getWidth() - this.mViewportOffset.left) + this.mViewportOffset.right;
    }

    private int getViewportHeight() {
        return (getHeight() - this.mViewportOffset.top) + this.mViewportOffset.bottom;
    }

    public void setContent(CharSequence charSequence) {
        this.mContentTv.setText(charSequence);
    }

    public void setContent(View view) {
        this.mScrollView.removeAllViews();
        this.mScrollView.addView(view);
    }

    private void calculatePivot() {
        if ((this.mContentRectOnScreen.centerX() - this.mWindowLocationOnScreen[0]) - this.mCoordsOnWindow.x >= getViewportWidth()) {
            this.mPivotX = 1.0f;
        } else if (getViewportWidth() != 0) {
            this.mPivotX = ((this.mContentRectOnScreen.centerX() - this.mWindowLocationOnScreen[0]) - this.mCoordsOnWindow.x) / getViewportWidth();
        } else {
            this.mPivotX = 0.5f;
        }
        if (this.mCoordsOnWindow.y >= this.mContentRectOnScreen.top - this.mWindowLocationOnScreen[1]) {
            this.mPivotY = 0.0f;
        } else {
            this.mPivotY = 1.0f;
        }
    }

    private void animateEnter() {
        ScaleAnimation scaleAnimation = new ScaleAnimation(0.5f, 1.0f, 0.5f, 1.0f, 1, this.mPivotX, 1, this.mPivotY);
        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
        scaleAnimation.setDuration(this.mScaleAnimationDuration);
        scaleAnimation.setInterpolator(this.mScaleAnimationInterpolator);
        alphaAnimation.setDuration(this.mAlphaAnimationDuration);
        alphaAnimation.setInterpolator(this.mAlphaAnimationInterpolator);
        AnimationSet animationSet = new AnimationSet(false);
        animationSet.addAnimation(scaleAnimation);
        animationSet.addAnimation(alphaAnimation);
        this.mContentContainer.startAnimation(animationSet);
    }

    private void animateExit() {
        ScaleAnimation scaleAnimation = new ScaleAnimation(1.0f, 0.5f, 1.0f, 0.5f, 1, this.mPivotX, 1, this.mPivotY);
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
        scaleAnimation.setDuration(this.mScaleAnimationDuration);
        scaleAnimation.setInterpolator(this.mScaleAnimationInterpolator);
        alphaAnimation.setDuration(this.mAlphaAnimationDuration);
        alphaAnimation.setInterpolator(this.mAlphaAnimationInterpolator);
        AnimationSet animationSet = new AnimationSet(false);
        animationSet.addAnimation(scaleAnimation);
        animationSet.addAnimation(alphaAnimation);
        animationSet.setAnimationListener(this.mAnimationListener);
        this.mContentContainer.startAnimation(animationSet);
    }

    @Override // android.widget.PopupWindow
    public void dismiss() {
        if (this.mIsDismissing) {
            return;
        }
        animateExit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissPopupWindow() {
        super.dismiss();
        unregisterOrientationHandler();
        this.mContentContainer.removeAllViews();
    }

    public void setDismissOnTouchOutside(boolean z) {
        if (z) {
            setTouchable(true);
            setFocusable(true);
            setOutsideTouchable(true);
        } else {
            setFocusable(false);
            setOutsideTouchable(false);
        }
        update();
    }

    private void registerOrientationHandler() {
        unregisterOrientationHandler();
        this.mParent.addOnLayoutChangeListener(this.mOnLayoutChangeListener);
    }

    private void unregisterOrientationHandler() {
        this.mParent.removeOnLayoutChangeListener(this.mOnLayoutChangeListener);
    }

    public boolean isLayoutRtl(View view) {
        return view.getLayoutDirection() == 1;
    }

    private void offsetRect(@NonNull Rect rect, @Nullable Rect rect2) {
        if (rect2 == null) {
            return;
        }
        rect.left += rect2.left;
        rect.top += rect2.top;
        rect.right += rect2.right;
        rect.bottom += rect2.bottom;
    }
}
