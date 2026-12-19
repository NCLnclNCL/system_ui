package com.color.support.widget.seekbar;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.animation.PathInterpolatorCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHapticFeedbackConstants;
import com.color.support.util.ColorStateListUtil;
import com.oppo.util.ColorOSHapticFeedbackUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSectionSeekBar extends View {
    private static final int DEFAULT_BACKGROUND_WIDTH = 252;
    private static final int MOVE_ANIMATING = -1;
    private static final float MOVE_RATIO = 0.8f;
    private final String TAG;
    private int mActionMoveDirection;
    private ColorStateList mBackgroundColor;
    private int mBackgroundHighlightColor;
    private int mBackgroundRadius;
    private RectF mBackgroundRect;
    private int mCurBackgroundColor;
    private float mCurBackgroundRadius;
    private float mCurThumbInRadius;
    private float mCurThumbOutRadius;
    private int mCurThumbShadowRadius;
    private float mCurrentOffset;
    private PatternExploreByTouchHelper mExploreByTouchHelper;
    private boolean mIsDragging;
    private boolean mIsFastMoving;
    private float mLastX;
    private float mMoveAnimationEndThumbX;
    private float mMoveAnimationStartThumbX;
    private float mMoveAnimationValue;
    private ValueAnimator mMoveAnimator;
    private int mNumber;
    private OnSectionSeekBarChangeListener mOnStateChangeListener;
    private boolean mOnStopTrackingMask;
    private float mOverstep;
    private Paint mPaint;
    private ColorStateList mProgressColor;
    private ColorStateList mThumbColor;
    private int mThumbInRadius;
    private int mThumbOutRadius;
    private int mThumbPos;
    private int mThumbScaleInRadius;
    private int mThumbScaleOutRadius;
    private int mThumbShadowColor;
    private int mThumbShadowRadius;
    private float mThumbX;
    private AnimatorSet mTouchAnimator;
    private int mTouchDownPos;
    private float mTouchDownThumbX;
    private float mTouchDownX;
    private ValueAnimator mTouchReleaseAnimator;
    private int mTouchSlop;

    public interface OnSectionSeekBarChangeListener {
        void onPositionChanged(ColorSectionSeekBar colorSectionSeekBar, int i);

        void onStartTrackingTouch(ColorSectionSeekBar colorSectionSeekBar);

        void onStopTrackingTouch(ColorSectionSeekBar colorSectionSeekBar);
    }

    public ColorSectionSeekBar(Context context) {
        this(context, null);
    }

    public ColorSectionSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorSectionSeekBarStyle);
    }

    public ColorSectionSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.TAG = getClass().getSimpleName();
        this.mNumber = 3;
        this.mTouchSlop = 0;
        this.mThumbPos = 0;
        this.mIsDragging = false;
        this.mBackgroundRect = new RectF();
        this.mTouchDownPos = -1;
        this.mTouchDownThumbX = 0.0f;
        this.mThumbX = -1.0f;
        this.mTouchAnimator = new AnimatorSet();
        this.mOnStopTrackingMask = false;
        this.mIsFastMoving = false;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorSectionSeekBar, i, 0);
        this.mThumbColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSectionSeekBar_colorSectionSeekBarThumbColor);
        this.mThumbInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSectionSeekBar_colorSectionSeekBarThumbRadius, (int) dpToPx(4.0f));
        this.mThumbScaleInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSectionSeekBar_colorSectionSeekBarThumbScaleRadius, (int) dpToPx(3.67f));
        this.mThumbScaleOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSectionSeekBar_colorSectionSeekBarProgressScaleRadius, (int) dpToPx(2.0f));
        if (Build.VERSION.SDK_INT >= 23) {
            this.mProgressColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSectionSeekBar_colorSectionSeekBarProgressColor);
        } else {
            this.mProgressColor = ColorStateListUtil.createColorStateList(ColorContextUtil.getAttrColor(context, R.attr.colorTintControlNormal, 0), getResources().getColor(R.color.color_seekbar_progress_color_disabled));
        }
        this.mThumbOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSectionSeekBar_colorSectionSeekBarProgressRadius, (int) dpToPx(1.0f));
        this.mBackgroundColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSectionSeekBar_colorSectionSeekBarBackgroundColor);
        this.mBackgroundRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSectionSeekBar_colorSectionSeekBarBackgroundRadius, (int) dpToPx(1.0f));
        this.mBackgroundHighlightColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSectionSeekBar_colorSectionSeekBarBackgroundHighlightColor, getResources().getColor(R.color.color_seekbar_background_highlight_color));
        this.mThumbShadowRadius = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorSectionSeekBar_colorSectionSeekBarThumbShadowRadius, (int) dpToPx(14.0f));
        this.mThumbShadowColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSectionSeekBar_colorSectionSeekBarThumbShadowColor, getResources().getColor(R.color.color_seekbar_thumb_shadow_color));
        typedArrayObtainStyledAttributes.recycle();
        this.mCurThumbOutRadius = this.mThumbOutRadius;
        this.mCurThumbInRadius = this.mThumbInRadius;
        this.mCurBackgroundRadius = this.mBackgroundRadius;
        this.mCurThumbShadowRadius = 0;
        this.mTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
        this.mExploreByTouchHelper = new PatternExploreByTouchHelper(this);
        ViewCompat.setAccessibilityDelegate(this, this.mExploreByTouchHelper);
        if (Build.VERSION.SDK_INT >= 16) {
            ViewCompat.setImportantForAccessibility(this, 1);
        }
        this.mExploreByTouchHelper.invalidateRoot();
        initAnimator();
    }

    private void initAnimator() {
        this.mTouchAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        int i = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(i, i * 2.0f);
        valueAnimatorOfFloat.setDuration(115L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSectionSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorSectionSeekBar colorSectionSeekBar = ColorSectionSeekBar.this;
                colorSectionSeekBar.mCurThumbInRadius = colorSectionSeekBar.mThumbInRadius + (((ColorSectionSeekBar.this.mThumbInRadius * 1.417f) - ColorSectionSeekBar.this.mThumbInRadius) * animatedFraction);
                ColorSectionSeekBar colorSectionSeekBar2 = ColorSectionSeekBar.this;
                colorSectionSeekBar2.mCurThumbOutRadius = colorSectionSeekBar2.mThumbOutRadius + (animatedFraction * ((ColorSectionSeekBar.this.mThumbOutRadius * 1.722f) - ColorSectionSeekBar.this.mThumbOutRadius));
                ColorSectionSeekBar.this.invalidate();
            }
        });
        int i2 = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(i2 * 2.0f, i2);
        valueAnimatorOfFloat2.setStartDelay(115L);
        valueAnimatorOfFloat2.setDuration(87L);
        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorSectionSeekBar colorSectionSeekBar = ColorSectionSeekBar.this;
                float f = 1.0f - animatedFraction;
                colorSectionSeekBar.mCurThumbInRadius = colorSectionSeekBar.mThumbScaleInRadius + (((ColorSectionSeekBar.this.mThumbInRadius * 1.417f) - ColorSectionSeekBar.this.mThumbScaleInRadius) * f);
                ColorSectionSeekBar colorSectionSeekBar2 = ColorSectionSeekBar.this;
                colorSectionSeekBar2.mCurThumbOutRadius = colorSectionSeekBar2.mThumbScaleOutRadius + (f * ((ColorSectionSeekBar.this.mThumbOutRadius * 1.722f) - ColorSectionSeekBar.this.mThumbScaleOutRadius));
                ColorSectionSeekBar.this.invalidate();
            }
        });
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.mThumbShadowRadius);
        valueAnimatorOfInt.setDuration(202L);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSectionSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue()).intValue();
            }
        });
        this.mTouchAnimator.play(valueAnimatorOfFloat).with(valueAnimatorOfFloat2).with(valueAnimatorOfInt);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getStart() {
        return getPaddingLeft();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getEnd() {
        return getPaddingRight();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i);
        int mode2 = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        if (mode != 1073741824) {
            size = dpToPx(DEFAULT_BACKGROUND_WIDTH);
        }
        if (mode2 != 1073741824) {
            size2 = (this.mThumbShadowRadius << 1) + getPaddingBottom() + getPaddingTop();
        }
        setMeasuredDimension(size, size2);
    }

    private int getColor(ColorStateList colorStateList, int i) {
        return colorStateList == null ? i : colorStateList.getColorForState(getDrawableState(), i);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mThumbX == -1.0f) {
            calculateThumbPositionByIndex();
            this.mOverstep = this.mThumbX;
            this.mMoveAnimationEndThumbX = this.mOverstep;
        }
        int paddingTop = getPaddingTop() + (((getHeight() - getPaddingBottom()) - getPaddingTop()) >> 1);
        int i = this.mThumbShadowRadius - this.mBackgroundRadius;
        int start = getStart() + i;
        int width = (getWidth() - getEnd()) - i;
        float f = paddingTop;
        float f2 = this.mCurBackgroundRadius;
        this.mBackgroundRect.set(start, f - f2, width, f2 + f);
        this.mPaint.setColor(SeekBarHelper.getDefaultColor(this, this.mBackgroundColor));
        RectF rectF = this.mBackgroundRect;
        float f3 = this.mCurBackgroundRadius;
        canvas.drawRoundRect(rectF, f3, f3, this.mPaint);
        int start2 = getStart() + this.mThumbShadowRadius;
        this.mPaint.setColor(this.mThumbShadowColor);
        float f4 = start2;
        canvas.drawCircle(this.mThumbX + f4, f, this.mCurThumbShadowRadius, this.mPaint);
        this.mPaint.setColor(getColor(this.mProgressColor, SeekBarHelper.DEFAULT_PROGRESS_COLOR));
        canvas.drawCircle(this.mThumbX + f4, f, this.mCurThumbOutRadius, this.mPaint);
        this.mPaint.setColor(getColor(this.mThumbColor, -1));
        canvas.drawCircle(f4 + this.mThumbX, f, this.mCurThumbInRadius, this.mPaint);
    }

    /* JADX WARN: Code duplicated, block: B:40:0x00a1  */
    /* JADX WARN: Code duplicated, block: B:42:0x00a5  */
    /* JADX WARN: Code duplicated, block: B:43:0x00b0  */
    /* JADX WARN: Code duplicated, block: B:45:0x00b6  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int i = 0;
        if (!isEnabled()) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            if (this.mOnStopTrackingMask) {
                this.mOnStopTrackingMask = false;
                onStopTrackingTouch();
            }
            this.mTouchDownX = getTouchXOfDrawArea(motionEvent);
        } else if (action == 1) {
            if (this.mIsDragging) {
                invalidateProgress(getTouchXOfDrawArea(motionEvent), true);
                setPressed(false);
            } else if (SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                onStartTrackingTouch();
                this.mIsDragging = false;
                invalidateProgress(getTouchXOfDrawArea(motionEvent), false);
                onStopTrackingTouch();
            }
            releaseAnim();
        } else if (action == 2) {
            float touchXOfDrawArea = getTouchXOfDrawArea(motionEvent);
            if (this.mIsDragging) {
                float f = this.mLastX;
                if (touchXOfDrawArea - f > 0.0f) {
                    i = 1;
                } else if (touchXOfDrawArea - f < 0.0f) {
                    i = -1;
                }
                if (i == (-this.mActionMoveDirection)) {
                    this.mActionMoveDirection = i;
                    int i2 = this.mTouchDownPos;
                    int i3 = this.mThumbPos;
                    if (i2 != i3) {
                        this.mTouchDownPos = i3;
                        this.mTouchDownThumbX = getThumbXByIndex(i3);
                        this.mMoveAnimationValue = 0.0f;
                    }
                    ValueAnimator valueAnimator = this.mMoveAnimator;
                    if (valueAnimator != null) {
                        valueAnimator.cancel();
                    }
                }
                trackTouchEvent(touchXOfDrawArea);
            } else {
                if (!SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                    return false;
                }
                if (Math.abs(touchXOfDrawArea - this.mTouchDownX) > this.mTouchSlop) {
                    startDrag();
                    touchAnim();
                    this.mTouchDownPos = getThumbPosByX(this.mTouchDownX);
                    checkThumbPosChange(this.mTouchDownPos);
                    this.mTouchDownThumbX = getThumbXByIndex(this.mTouchDownPos);
                    this.mMoveAnimationValue = 0.0f;
                    this.mThumbX = this.mTouchDownThumbX;
                    invalidate();
                    trackTouchEvent(touchXOfDrawArea);
                    this.mActionMoveDirection = touchXOfDrawArea - this.mTouchDownX > 0.0f ? 1 : -1;
                }
            }
            this.mLastX = touchXOfDrawArea;
        } else if (action == 3) {
            if (this.mIsDragging) {
                invalidateProgress(getTouchXOfDrawArea(motionEvent), true);
                setPressed(false);
            } else if (SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                onStartTrackingTouch();
                this.mIsDragging = false;
                invalidateProgress(getTouchXOfDrawArea(motionEvent), false);
                onStopTrackingTouch();
            }
            releaseAnim();
        }
        return true;
    }

    private void performFeedback() {
        ColorOSHapticFeedbackUtils.performHapticFeedback(this, ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invalidateProgress(float f, boolean z) {
        float thumbXByIndex = getThumbXByIndex(this.mThumbPos);
        float f2 = f - thumbXByIndex;
        float sectionWidth = getSectionWidth();
        int iRound = this.mIsDragging ? (int) (f2 / sectionWidth) : Math.round(f2 / sectionWidth);
        ValueAnimator valueAnimator = this.mMoveAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mIsFastMoving = true;
        }
        ValueAnimator valueAnimator2 = this.mMoveAnimator;
        if (valueAnimator2 != null && valueAnimator2.isRunning() && this.mMoveAnimationEndThumbX == (iRound * sectionWidth) + thumbXByIndex) {
            return;
        }
        float f3 = iRound * sectionWidth;
        this.mCurrentOffset = f3;
        this.mOverstep = thumbXByIndex;
        this.mMoveAnimationEndThumbX = this.mOverstep;
        float f4 = this.mThumbX - thumbXByIndex;
        this.mOnStopTrackingMask = true;
        startMoveAnimation(thumbXByIndex, f3 + thumbXByIndex, f4, z ? 100 : 0);
    }

    private void startDrag() {
        setPressed(true);
        onStartTrackingTouch();
        attemptClaimDrag();
    }

    private float getTouchXOfDrawArea(MotionEvent motionEvent) {
        return Math.min(Math.max(0.0f, (motionEvent.getX() - getPaddingLeft()) - this.mThumbShadowRadius), getSeekBarWidth());
    }

    private void trackTouchEvent(float f) {
        float f2 = f - this.mTouchDownThumbX;
        float sectionWidth = getSectionWidth();
        int i = (int) (f2 / sectionWidth);
        float f3 = i * sectionWidth;
        if (isLayoutRtl()) {
            i = -i;
        }
        this.mCurrentOffset = f2;
        if (Math.abs((this.mTouchDownPos + i) - this.mThumbPos) > 0) {
            float f4 = this.mTouchDownThumbX;
            startMoveAnimation(f4, f3 + f4, this.mMoveAnimationValue, 100);
        } else {
            this.mThumbX = this.mTouchDownThumbX + f3 + ((this.mCurrentOffset - f3) * 0.19999999f);
            invalidate();
        }
    }

    private void startMoveAnimation(float f, float f2, float f3, int i) {
        ValueAnimator valueAnimator;
        if (this.mThumbX == f2 || ((valueAnimator = this.mMoveAnimator) != null && valueAnimator.isRunning() && this.mMoveAnimationEndThumbX == f2)) {
            if (this.mOnStopTrackingMask) {
                onStopTrackingTouch();
                this.mOnStopTrackingMask = false;
                return;
            }
            return;
        }
        this.mMoveAnimationEndThumbX = f2;
        this.mMoveAnimationStartThumbX = f;
        if (this.mMoveAnimator == null) {
            this.mMoveAnimator = new ValueAnimator();
            if (Build.VERSION.SDK_INT > 21) {
                this.mMoveAnimator.setInterpolator(PathInterpolatorCompat.create(0.0f, 0.0f, 0.25f, 1.0f));
            }
            this.mMoveAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.4
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    ColorSectionSeekBar.this.mMoveAnimationValue = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    ColorSectionSeekBar colorSectionSeekBar = ColorSectionSeekBar.this;
                    colorSectionSeekBar.mThumbX = colorSectionSeekBar.mMoveAnimationStartThumbX + (ColorSectionSeekBar.this.mMoveAnimationValue * 0.8f) + (ColorSectionSeekBar.this.mCurrentOffset * 0.19999999f);
                    ColorSectionSeekBar colorSectionSeekBar2 = ColorSectionSeekBar.this;
                    colorSectionSeekBar2.mOverstep = colorSectionSeekBar2.mThumbX;
                    ColorSectionSeekBar.this.invalidate();
                    int iCeil = ColorSectionSeekBar.this.mThumbPos;
                    boolean z = true;
                    if (ColorSectionSeekBar.this.mMoveAnimationEndThumbX - ColorSectionSeekBar.this.mMoveAnimationStartThumbX > 0.0f) {
                        iCeil = (int) (ColorSectionSeekBar.this.mThumbX / ColorSectionSeekBar.this.getSectionWidth());
                    } else if (ColorSectionSeekBar.this.mMoveAnimationEndThumbX - ColorSectionSeekBar.this.mMoveAnimationStartThumbX < 0.0f) {
                        iCeil = (int) Math.ceil(((int) ColorSectionSeekBar.this.mThumbX) / ColorSectionSeekBar.this.getSectionWidth());
                    } else {
                        z = false;
                    }
                    if (ColorSectionSeekBar.this.isLayoutRtl() && z) {
                        iCeil = ColorSectionSeekBar.this.mNumber - iCeil;
                    }
                    ColorSectionSeekBar.this.checkThumbPosChange(iCeil);
                }
            });
            this.mMoveAnimator.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.5
                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationRepeat(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (ColorSectionSeekBar.this.mOnStopTrackingMask) {
                        ColorSectionSeekBar.this.onStopTrackingTouch();
                        ColorSectionSeekBar.this.mOnStopTrackingMask = false;
                    }
                    if (ColorSectionSeekBar.this.mIsFastMoving) {
                        ColorSectionSeekBar.this.mIsFastMoving = false;
                        ColorSectionSeekBar colorSectionSeekBar = ColorSectionSeekBar.this;
                        colorSectionSeekBar.invalidateProgress(colorSectionSeekBar.mThumbX, true);
                    }
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    if (ColorSectionSeekBar.this.mOnStopTrackingMask) {
                        ColorSectionSeekBar.this.onStopTrackingTouch();
                        ColorSectionSeekBar.this.mOnStopTrackingMask = false;
                    }
                }
            });
        }
        this.mMoveAnimator.cancel();
        this.mMoveAnimator.setDuration(i);
        this.mMoveAnimator.setFloatValues(f3, f2 - f);
        this.mMoveAnimator.start();
    }

    private void attemptClaimDrag() {
        if (getParent() instanceof ViewGroup) {
            ((ViewGroup) getParent()).requestDisallowInterceptTouchEvent(true);
        }
    }

    private int dpToPx(int i) {
        return (int) TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
    }

    private float dpToPx(float f) {
        return TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    private float getLimitThumbX(float f) {
        return Math.max(0.0f, Math.min(f, getSeekBarWidth()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getThumbPosByX(float f) {
        int seekBarWidth = getSeekBarWidth();
        if (isLayoutRtl()) {
            f = seekBarWidth - f;
        }
        return Math.max(0, Math.min(Math.round((f * this.mNumber) / seekBarWidth), this.mNumber));
    }

    private float getThumbXByIndex(int i) {
        int seekBarWidth = getSeekBarWidth();
        float f = (i * seekBarWidth) / this.mNumber;
        float f2 = seekBarWidth;
        float fMax = Math.max(0.0f, Math.min(f, f2));
        return isLayoutRtl() ? f2 - fMax : fMax;
    }

    void onStartTrackingTouch() {
        this.mIsDragging = true;
        OnSectionSeekBarChangeListener onSectionSeekBarChangeListener = this.mOnStateChangeListener;
        if (onSectionSeekBarChangeListener != null) {
            onSectionSeekBarChangeListener.onStartTrackingTouch(this);
        }
    }

    private void touchAnim() {
        if (this.mTouchAnimator.isRunning()) {
            this.mTouchAnimator.cancel();
        }
        this.mTouchAnimator.start();
    }

    private void releaseAnim() {
        this.mTouchAnimator.cancel();
        if (this.mTouchReleaseAnimator == null) {
            this.mTouchReleaseAnimator = new ValueAnimator();
            this.mTouchReleaseAnimator.setDuration(120L);
            if (Build.VERSION.SDK_INT > 21) {
                this.mTouchReleaseAnimator.setInterpolator(PathInterpolatorCompat.create(0.0f, 0.0f, 0.2f, 1.0f));
            }
            this.mTouchReleaseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSectionSeekBar.6
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorSectionSeekBar.this.mCurThumbOutRadius = ((Float) valueAnimator.getAnimatedValue("radiusOut")).floatValue();
                    ColorSectionSeekBar.this.mCurThumbInRadius = ((Float) valueAnimator.getAnimatedValue("radiusIn")).floatValue();
                    ColorSectionSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue("thumbShadowRadius")).intValue();
                    ColorSectionSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue("backgroundRadius")).floatValue();
                    ColorSectionSeekBar.this.invalidate();
                    if (valueAnimator.getAnimatedFraction() == 1.0f) {
                        ColorSectionSeekBar colorSectionSeekBar = ColorSectionSeekBar.this;
                        ColorSectionSeekBar.this.checkThumbPosChange(colorSectionSeekBar.getThumbPosByX(colorSectionSeekBar.mThumbX));
                    }
                }
            });
        }
        this.mTouchReleaseAnimator.setValues(PropertyValuesHolder.ofFloat("radiusIn", this.mCurThumbInRadius, this.mThumbInRadius), PropertyValuesHolder.ofFloat("radiusOut", this.mCurThumbOutRadius, this.mThumbOutRadius), PropertyValuesHolder.ofInt("thumbShadowRadius", this.mCurThumbShadowRadius, 0), PropertyValuesHolder.ofFloat("backgroundRadius", this.mCurBackgroundRadius, this.mBackgroundRadius));
        this.mTouchReleaseAnimator.start();
    }

    private void calculateThumbPositionByIndex() {
        int seekBarWidth = getSeekBarWidth();
        this.mThumbX = (this.mThumbPos * seekBarWidth) / this.mNumber;
        if (isLayoutRtl()) {
            this.mThumbX = seekBarWidth - this.mThumbX;
        }
    }

    void onStopTrackingTouch() {
        this.mIsDragging = false;
        OnSectionSeekBarChangeListener onSectionSeekBarChangeListener = this.mOnStateChangeListener;
        if (onSectionSeekBarChangeListener != null) {
            onSectionSeekBarChangeListener.onStopTrackingTouch(this);
        }
    }

    private int getSeekBarWidth() {
        return ((getWidth() - getStart()) - getEnd()) - (this.mThumbShadowRadius << 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getSectionWidth() {
        return getSeekBarWidth() / this.mNumber;
    }

    public int getThumbIndex() {
        return this.mThumbPos;
    }

    public void setThumbIndex(int i) {
        if (i < 0 || i > this.mNumber) {
            return;
        }
        this.mThumbPos = i;
        if (getWidth() != 0) {
            calculateThumbPositionByIndex();
            this.mOverstep = this.mThumbX;
            this.mMoveAnimationEndThumbX = this.mOverstep;
            invalidate();
        }
    }

    public void setNumber(int i) {
        if (i < 1) {
            i = 1;
        }
        this.mNumber = i;
        int i2 = this.mThumbPos;
        int i3 = this.mNumber;
        if (i2 > i3) {
            checkThumbPosChange(i3);
        }
        if (getWidth() != 0) {
            calculateThumbPositionByIndex();
            invalidate();
        }
    }

    public void setOnSectionSeekBarChangeListener(OnSectionSeekBarChangeListener onSectionSeekBarChangeListener) {
        this.mOnStateChangeListener = onSectionSeekBarChangeListener;
    }

    private final class PatternExploreByTouchHelper extends ExploreByTouchHelper {
        private Rect mTempRect;

        public PatternExploreByTouchHelper(View view) {
            super(view);
            this.mTempRect = new Rect();
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper, androidx.core.view.AccessibilityDelegateCompat
        public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfoCompat);
            if (ColorSectionSeekBar.this.isEnabled()) {
                if (ColorSectionSeekBar.this.mThumbX > (ColorSectionSeekBar.this.getStart() + ColorSectionSeekBar.this.mThumbShadowRadius) - ColorSectionSeekBar.this.mBackgroundRadius) {
                    accessibilityNodeInfoCompat.addAction(8192);
                }
                if (ColorSectionSeekBar.this.mThumbX < (ColorSectionSeekBar.this.getWidth() - ColorSectionSeekBar.this.getEnd()) - (ColorSectionSeekBar.this.mThumbShadowRadius - ColorSectionSeekBar.this.mBackgroundRadius)) {
                    accessibilityNodeInfoCompat.addAction(4096);
                }
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected int getVirtualViewAt(float f, float f2) {
            return (f < 0.0f || f > ((float) ColorSectionSeekBar.this.getWidth()) || f2 < 0.0f || f2 > ((float) ColorSectionSeekBar.this.getHeight())) ? -1 : 0;
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void getVisibleVirtualViews(List<Integer> list) {
            for (int i = 0; i < 1; i++) {
                list.add(Integer.valueOf(i));
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateEventForVirtualView(int i, AccessibilityEvent accessibilityEvent) {
            accessibilityEvent.getText().add(getClass().getSimpleName());
            accessibilityEvent.setItemCount(ColorSectionSeekBar.this.mNumber);
            accessibilityEvent.setCurrentItemIndex(ColorSectionSeekBar.this.mThumbPos);
        }

        @Override // androidx.core.view.AccessibilityDelegateCompat
        public void onPopulateAccessibilityEvent(View view, AccessibilityEvent accessibilityEvent) {
            super.onPopulateAccessibilityEvent(view, accessibilityEvent);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateNodeForVirtualView(int i, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            accessibilityNodeInfoCompat.setContentDescription("" + ColorSectionSeekBar.this.mThumbPos);
            accessibilityNodeInfoCompat.setClassName(ColorSectionSeekBar.class.getName());
            accessibilityNodeInfoCompat.setBoundsInParent(getBoundsForVirtualView(i));
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected boolean onPerformActionForVirtualView(int i, int i2, Bundle bundle) {
            sendEventForVirtualView(i, 4);
            return false;
        }

        private Rect getBoundsForVirtualView(int i) {
            Rect rect = this.mTempRect;
            rect.left = 0;
            rect.top = 0;
            rect.right = ColorSectionSeekBar.this.getWidth();
            rect.bottom = ColorSectionSeekBar.this.getHeight();
            return rect;
        }
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkThumbPosChange(int i) {
        if (this.mThumbPos != i) {
            this.mThumbPos = i;
            OnSectionSeekBarChangeListener onSectionSeekBarChangeListener = this.mOnStateChangeListener;
            if (onSectionSeekBarChangeListener != null) {
                onSectionSeekBarChangeListener.onPositionChanged(this, i);
            }
            performFeedback();
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mThumbX = -1.0f;
    }
}
