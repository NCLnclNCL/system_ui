package com.color.support.widget.seekbar;

import android.animation.AnimatorSet;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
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
import android.view.VelocityTracker;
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
import com.color.support.util.ColorStateListUtil;
import com.facebook.rebound.BaseSpringSystem;
import com.facebook.rebound.Spring;
import com.facebook.rebound.SpringConfig;
import com.facebook.rebound.SpringListener;
import com.facebook.rebound.SpringSystem;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAbsorbSeekBar extends View {
    private static final float DEFAULT_ABSORB_RATIO = 0.009f;
    private final String TAG;
    private float mAbsorbRatio;
    private float[] mAbsorbValues;
    private AccessibilityEventSender mAccessibilityEventSender;
    private ValueAnimator mAnimator;
    private ColorStateList mBackgroundColor;
    private int mBackgroundHighlightColor;
    private float mBackgroundRadius;
    private RectF mBackgroundRect;
    private int mCurBackgroundColor;
    private float mCurBackgroundRadius;
    private float mCurThumbInRadius;
    private float mCurThumbOutRadius;
    private int mCurThumbShadowRadius;
    private PatternExploreByTouchHelper mExploreByTouchHelper;
    private float mFastMoveScaleOffsetX;
    private final Spring mFastMoveSpring;
    private SpringConfig mFastMoveSpringConfig;
    private boolean mIsAbsorb;
    private boolean mIsDragging;
    private float mLastX;
    private int mMax;
    private OnSeekBarChangeListener mOnSeekBarChangeListener;
    private Paint mPaint;
    private int mProgress;
    private ColorStateList mProgressColor;
    private boolean mShouldCalculateThumbX;
    private final BaseSpringSystem mSpringSystem;
    private ColorStateList mThumbColor;
    private int mThumbInRadius;
    private float mThumbOffsetX;
    private float mThumbOutRadius;
    private float mThumbScaleInRadius;
    private float mThumbScaleOutRadius;
    private int mThumbShadowColor;
    private int mThumbShadowRadius;
    private AnimatorSet mTouchAnimator;
    private float mTouchDownX;
    private int mTouchSlop;
    private VelocityTracker mVelocityTracker;

    public interface OnSeekBarChangeListener {
        void onProgressChanged(ColorAbsorbSeekBar colorAbsorbSeekBar, int i, boolean z);

        void onStartTrackingTouch(ColorAbsorbSeekBar colorAbsorbSeekBar);

        void onStopTrackingTouch(ColorAbsorbSeekBar colorAbsorbSeekBar);
    }

    public ColorAbsorbSeekBar(Context context) {
        this(context, null);
    }

    public ColorAbsorbSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorAbsorbSeekBarStyle);
    }

    public ColorAbsorbSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.TAG = getClass().getSimpleName();
        this.mTouchSlop = 0;
        this.mProgress = 0;
        this.mMax = 100;
        this.mIsDragging = false;
        this.mBackgroundRect = new RectF();
        this.mAbsorbRatio = DEFAULT_ABSORB_RATIO;
        this.mSpringSystem = SpringSystem.create();
        this.mFastMoveSpring = this.mSpringSystem.createSpring();
        this.mFastMoveSpringConfig = SpringConfig.fromOrigamiTensionAndFriction(500.0d, 30.0d);
        this.mTouchAnimator = new AnimatorSet();
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorAbsorbSeekBar, i, 0);
        this.mThumbColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarThumbColor);
        this.mThumbInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarThumbRadius, (int) dpToPx(4.0f));
        this.mThumbScaleInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarThumbScaleRadius, (int) dpToPx(3.67f));
        this.mThumbOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarProgressRadius, (int) dpToPx(6.0f));
        this.mThumbScaleOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarProgressScaleRadius, (int) dpToPx(7.0f));
        if (Build.VERSION.SDK_INT >= 23) {
            this.mProgressColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarProgressColor);
        } else {
            this.mProgressColor = ColorStateListUtil.createColorStateList(ColorContextUtil.getAttrColor(context, R.attr.colorTintControlNormal, 0), getResources().getColor(R.color.color_seekbar_progress_color_disabled));
        }
        this.mBackgroundColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarBackgroundColor);
        this.mBackgroundRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarBackgroundRadius, (int) dpToPx(1.0f));
        this.mBackgroundHighlightColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarBackgroundHighlightColor, getResources().getColor(R.color.color_seekbar_background_highlight_color));
        this.mThumbShadowRadius = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarThumbShadowRadius, (int) dpToPx(14.0f));
        this.mThumbShadowColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorAbsorbSeekBar_colorAbsorbSeekBarThumbShadowColor, getResources().getColor(R.color.color_seekbar_thumb_shadow_color));
        typedArrayObtainStyledAttributes.recycle();
        initView();
        ensureThumb();
        initAnimator();
    }

    private void initAnimator() {
        this.mFastMoveSpring.setSpringConfig(this.mFastMoveSpringConfig);
        this.mFastMoveSpring.addListener(new SpringListener() { // from class: com.color.support.widget.seekbar.ColorAbsorbSeekBar.1
            @Override // com.facebook.rebound.SpringListener
            public void onSpringActivate(Spring spring) {
            }

            @Override // com.facebook.rebound.SpringListener
            public void onSpringAtRest(Spring spring) {
            }

            @Override // com.facebook.rebound.SpringListener
            public void onSpringEndStateChange(Spring spring) {
            }

            @Override // com.facebook.rebound.SpringListener
            public void onSpringUpdate(Spring spring) {
                if (ColorAbsorbSeekBar.this.mFastMoveScaleOffsetX != spring.getEndValue()) {
                    if (!ColorAbsorbSeekBar.this.isEnabled()) {
                        ColorAbsorbSeekBar.this.mFastMoveScaleOffsetX = 0.0f;
                        ColorAbsorbSeekBar.this.invalidate();
                    } else {
                        ColorAbsorbSeekBar.this.mFastMoveScaleOffsetX = (float) spring.getCurrentValue();
                        ColorAbsorbSeekBar.this.invalidate();
                    }
                }
            }
        });
        this.mTouchAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        float f = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(f, f * 2.0f);
        valueAnimatorOfFloat.setDuration(115L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorAbsorbSeekBar.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorAbsorbSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorAbsorbSeekBar colorAbsorbSeekBar = ColorAbsorbSeekBar.this;
                colorAbsorbSeekBar.mCurThumbInRadius = colorAbsorbSeekBar.mThumbInRadius + (((ColorAbsorbSeekBar.this.mThumbInRadius * 1.417f) - ColorAbsorbSeekBar.this.mThumbInRadius) * animatedFraction);
                ColorAbsorbSeekBar colorAbsorbSeekBar2 = ColorAbsorbSeekBar.this;
                colorAbsorbSeekBar2.mCurThumbOutRadius = colorAbsorbSeekBar2.mThumbOutRadius + (animatedFraction * ((ColorAbsorbSeekBar.this.mThumbOutRadius * 1.722f) - ColorAbsorbSeekBar.this.mThumbOutRadius));
                ColorAbsorbSeekBar.this.invalidate();
            }
        });
        float f2 = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(2.0f * f2, f2);
        valueAnimatorOfFloat2.setStartDelay(115L);
        valueAnimatorOfFloat2.setDuration(87L);
        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorAbsorbSeekBar.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorAbsorbSeekBar colorAbsorbSeekBar = ColorAbsorbSeekBar.this;
                float f3 = 1.0f - animatedFraction;
                colorAbsorbSeekBar.mCurThumbInRadius = colorAbsorbSeekBar.mThumbScaleInRadius + (((ColorAbsorbSeekBar.this.mThumbInRadius * 1.417f) - ColorAbsorbSeekBar.this.mThumbScaleInRadius) * f3);
                ColorAbsorbSeekBar colorAbsorbSeekBar2 = ColorAbsorbSeekBar.this;
                colorAbsorbSeekBar2.mCurThumbOutRadius = colorAbsorbSeekBar2.mThumbScaleOutRadius + (f3 * ((ColorAbsorbSeekBar.this.mThumbOutRadius * 1.722f) - ColorAbsorbSeekBar.this.mThumbScaleOutRadius));
                ColorAbsorbSeekBar.this.invalidate();
            }
        });
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.mThumbShadowRadius);
        valueAnimatorOfInt.setDuration(202L);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorAbsorbSeekBar.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorAbsorbSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue()).intValue();
            }
        });
        this.mTouchAnimator.play(valueAnimatorOfFloat).with(valueAnimatorOfFloat2).with(valueAnimatorOfInt);
    }

    private void ensureThumb() {
        this.mCurThumbOutRadius = this.mThumbOutRadius;
        this.mCurThumbInRadius = this.mThumbInRadius;
        this.mCurBackgroundRadius = this.mBackgroundRadius;
        this.mCurThumbShadowRadius = 0;
    }

    private void initView() {
        this.mTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        this.mExploreByTouchHelper = new PatternExploreByTouchHelper(this);
        ViewCompat.setAccessibilityDelegate(this, this.mExploreByTouchHelper);
        if (Build.VERSION.SDK_INT >= 16) {
            ViewCompat.setImportantForAccessibility(this, 1);
        }
        this.mExploreByTouchHelper.invalidateRoot();
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        int size2 = View.MeasureSpec.getSize(i);
        int iRound = Math.round(this.mThumbShadowRadius * 2);
        if (mode != 1073741824) {
            size = iRound;
        }
        setMeasuredDimension(size2, size);
    }

    private int getStart() {
        return getPaddingLeft();
    }

    private int getEnd() {
        return getPaddingRight();
    }

    private int getColor(ColorStateList colorStateList, int i) {
        return colorStateList == null ? i : colorStateList.getColorForState(getDrawableState(), i);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float start;
        boolean zIsLayoutRtl = isLayoutRtl();
        this.mPaint.setColor(SeekBarHelper.getDefaultColor(this, this.mBackgroundColor));
        float start2 = (getStart() + this.mThumbShadowRadius) - this.mBackgroundRadius;
        float width = ((getWidth() - getEnd()) - this.mThumbShadowRadius) + this.mBackgroundRadius;
        float width2 = ((getWidth() - getEnd()) - (this.mThumbShadowRadius * 2)) - getStart();
        this.mBackgroundRect.set(start2, (getHeight() >> 1) - this.mCurBackgroundRadius, width, (getHeight() >> 1) + this.mCurBackgroundRadius);
        RectF rectF = this.mBackgroundRect;
        float f = this.mCurBackgroundRadius;
        canvas.drawRoundRect(rectF, f, f, this.mPaint);
        if (this.mShouldCalculateThumbX) {
            this.mThumbOffsetX = (this.mProgress / this.mMax) * width2;
            this.mShouldCalculateThumbX = false;
        }
        if (zIsLayoutRtl) {
            start = ((getStart() + this.mThumbShadowRadius) + width2) - ((this.mProgress * width2) / this.mMax);
        } else {
            start = getStart() + this.mThumbShadowRadius + ((this.mProgress * width2) / this.mMax);
        }
        float fMax = Math.max(getStart() + this.mThumbShadowRadius, Math.min(getStart() + this.mThumbShadowRadius + width2, start));
        this.mPaint.setColor(getColor(this.mProgressColor, SeekBarHelper.DEFAULT_PROGRESS_COLOR));
        int i = this.mCurThumbShadowRadius;
        float f2 = fMax - i;
        float f3 = i + fMax;
        float f4 = this.mCurThumbInRadius;
        float f5 = fMax - f4;
        float f6 = f4 + fMax;
        float f7 = this.mCurThumbOutRadius;
        float f8 = fMax - f7;
        float f9 = fMax + f7;
        float f10 = this.mFastMoveScaleOffsetX;
        float f11 = this.mThumbScaleInRadius * 2.0f * 2.0f * f10;
        if (f10 > 0.0f) {
            f2 -= f11;
            f5 -= f11;
            f8 -= f11;
        } else {
            f3 -= f11;
            f6 -= f11;
            f9 -= f11;
        }
        float f12 = f3;
        float f13 = f9;
        float f14 = f8;
        float f15 = f2;
        this.mPaint.setColor(this.mThumbShadowColor);
        float height = (getHeight() >> 1) - this.mCurThumbShadowRadius;
        int height2 = getHeight() >> 1;
        int i2 = this.mCurThumbShadowRadius;
        canvas.drawRoundRect(f15, height, f12, height2 + i2, i2, i2, this.mPaint);
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mProgressColor, SeekBarHelper.DEFAULT_PROGRESS_COLOR));
        float height3 = (getHeight() >> 1) - this.mCurThumbOutRadius;
        float height4 = getHeight() >> 1;
        float f16 = this.mCurThumbOutRadius;
        canvas.drawRoundRect(f14, height3, f13, height4 + f16, f16, f16, this.mPaint);
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mThumbColor, -1));
        float height5 = (getHeight() >> 1) - this.mCurThumbInRadius;
        float height6 = getHeight() >> 1;
        float f17 = this.mCurThumbInRadius;
        canvas.drawRoundRect(f5, height5, f6, height6 + f17, f17, f17, this.mPaint);
    }

    public float getThumbCenter() {
        float start;
        float width = ((getWidth() - getEnd()) - (this.mThumbShadowRadius * 2)) - getStart();
        if (isLayoutRtl()) {
            start = ((getStart() + this.mThumbShadowRadius) + width) - this.mThumbOffsetX;
        } else {
            start = getStart() + this.mThumbShadowRadius + this.mThumbOffsetX;
        }
        return Math.max(getStart() + this.mThumbShadowRadius, Math.min(getStart() + this.mThumbShadowRadius + width, start));
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0072  */
    /* JADX WARN: Code duplicated, block: B:29:0x007d  */
    /* JADX WARN: Code duplicated, block: B:30:0x0084  */
    /* JADX WARN: Code duplicated, block: B:32:0x008a  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled()) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mIsDragging = false;
            this.mTouchDownX = motionEvent.getX();
            this.mLastX = motionEvent.getX();
            this.mVelocityTracker = VelocityTracker.obtain();
            this.mVelocityTracker.addMovement(motionEvent);
        } else if (action == 1) {
            this.mFastMoveSpring.setEndValue(0.0d);
            if (this.mIsDragging) {
                onStopTrackingTouch();
                setPressed(false);
            } else if (SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                onStartTrackingTouch();
                invalidateProgress(motionEvent);
                onStopTrackingTouch();
            }
            releaseAnim();
        } else if (action == 2) {
            this.mVelocityTracker.addMovement(motionEvent);
            if (this.mIsDragging) {
                if (!this.mIsAbsorb) {
                    trackTouchEvent(motionEvent);
                    this.mLastX = motionEvent.getX();
                } else {
                    float x = motionEvent.getX();
                    if (Math.abs(x - this.mLastX) > this.mTouchSlop) {
                        this.mIsAbsorb = false;
                        this.mLastX = x;
                        trackTouchEvent(motionEvent);
                    }
                }
            } else {
                if (!SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                    return false;
                }
                float x2 = motionEvent.getX();
                if (Math.abs(x2 - this.mTouchDownX) > this.mTouchSlop) {
                    startDrag(motionEvent);
                    invalidateProgress(motionEvent);
                    touchAnim();
                    this.mLastX = x2;
                }
            }
        } else if (action == 3) {
            this.mFastMoveSpring.setEndValue(0.0d);
            if (this.mIsDragging) {
                onStopTrackingTouch();
                setPressed(false);
            } else if (SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                onStartTrackingTouch();
                invalidateProgress(motionEvent);
                onStopTrackingTouch();
            }
            releaseAnim();
        }
        return true;
    }

    private void invalidateProgress(MotionEvent motionEvent) {
        OnSeekBarChangeListener onSeekBarChangeListener;
        float x = motionEvent.getX();
        float start = getStart() + this.mThumbShadowRadius;
        float width = (getWidth() - getEnd()) - this.mThumbShadowRadius;
        float f = width - start;
        if (isLayoutRtl()) {
            if (this.mThumbOffsetX > width) {
                this.mThumbOffsetX = 0.0f;
            } else if (x < start) {
                this.mThumbOffsetX = f;
            } else {
                this.mThumbOffsetX = (f - x) + start;
            }
        } else if (x < start) {
            this.mThumbOffsetX = 0.0f;
        } else if (x > width) {
            this.mThumbOffsetX = f;
        } else {
            this.mThumbOffsetX = x - start;
        }
        int i = this.mProgress;
        this.mProgress = Math.round((this.mThumbOffsetX * this.mMax) / f);
        invalidate();
        int i2 = this.mProgress;
        if (i == i2 || (onSeekBarChangeListener = this.mOnSeekBarChangeListener) == null) {
            return;
        }
        onSeekBarChangeListener.onProgressChanged(this, i2, true);
    }

    private void startDrag(MotionEvent motionEvent) {
        setPressed(true);
        onStartTrackingTouch();
        attemptClaimDrag();
    }

    private void trackTouchEvent(MotionEvent motionEvent) {
        OnSeekBarChangeListener onSeekBarChangeListener;
        float x = motionEvent.getX();
        float f = x - this.mLastX;
        if (isLayoutRtl()) {
            f = -f;
        }
        float width = ((getWidth() - getEnd()) - this.mThumbShadowRadius) - (getStart() + this.mThumbShadowRadius);
        this.mThumbOffsetX += f;
        this.mThumbOffsetX = Math.max(0.0f, Math.min(width, this.mThumbOffsetX));
        if (this.mAbsorbValues != null) {
            float f2 = this.mAbsorbRatio * width;
            boolean zIsLayoutRtl = isLayoutRtl();
            boolean z = x - this.mLastX > 0.0f;
            boolean z2 = x - this.mLastX < 0.0f;
            for (float f3 : this.mAbsorbValues) {
                float f4 = f3 * width;
                if (zIsLayoutRtl) {
                    f4 = width - f4;
                }
                float f5 = this.mThumbOffsetX;
                if (f5 >= f4 - f2 && f5 <= f4 + f2) {
                    if (!zIsLayoutRtl) {
                        if (!z || f5 >= f4) {
                            if (z2 && this.mThumbOffsetX > f4) {
                                this.mThumbOffsetX = f4;
                                this.mIsAbsorb = true;
                                break;
                            } else {
                                break;
                                break;
                            }
                        }
                        this.mThumbOffsetX = f4;
                        this.mIsAbsorb = true;
                        break;
                    }
                    if (!z || f5 <= f4) {
                        if (z2 && this.mThumbOffsetX < f4) {
                            this.mThumbOffsetX = f4;
                            this.mIsAbsorb = true;
                            break;
                        } else {
                            break;
                            break;
                        }
                    }
                    this.mThumbOffsetX = f4;
                    this.mIsAbsorb = true;
                    break;
                }
            }
        }
        int i = this.mProgress;
        this.mProgress = Math.round((this.mThumbOffsetX * this.mMax) / width);
        invalidate();
        int i2 = this.mProgress;
        if (i != i2 && (onSeekBarChangeListener = this.mOnSeekBarChangeListener) != null) {
            onSeekBarChangeListener.onProgressChanged(this, i2, true);
        }
        this.mVelocityTracker.computeCurrentVelocity(100);
        startFastMoveAnimation(this.mVelocityTracker.getXVelocity());
    }

    private void startFastMoveAnimation(float f) {
        if (f >= 95.0f) {
            this.mFastMoveSpring.setEndValue(1.0d);
        } else if (f <= -95.0f) {
            this.mFastMoveSpring.setEndValue(-1.0d);
        } else {
            this.mFastMoveSpring.setEndValue(0.0d);
        }
    }

    private void attemptClaimDrag() {
        if (getParent() instanceof ViewGroup) {
            ((ViewGroup) getParent()).requestDisallowInterceptTouchEvent(true);
        }
    }

    private float dpToPx(float f) {
        return TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    private int getProgressLimit(int i) {
        return Math.max(0, Math.min(i, this.mMax));
    }

    void onStartTrackingTouch() {
        this.mIsDragging = true;
        OnSeekBarChangeListener onSeekBarChangeListener = this.mOnSeekBarChangeListener;
        if (onSeekBarChangeListener != null) {
            onSeekBarChangeListener.onStartTrackingTouch(this);
        }
    }

    private void touchAnim() {
        if (this.mTouchAnimator.isRunning()) {
            this.mTouchAnimator.cancel();
        }
        this.mTouchAnimator.start();
    }

    private void releaseAnim() {
        if (this.mAnimator == null) {
            this.mAnimator = new ValueAnimator();
        }
        this.mTouchAnimator.cancel();
        this.mAnimator.cancel();
        this.mAnimator.setValues(PropertyValuesHolder.ofFloat("radiusIn", this.mCurThumbInRadius, this.mThumbInRadius), PropertyValuesHolder.ofFloat("radiusOut", this.mCurThumbOutRadius, this.mThumbOutRadius), PropertyValuesHolder.ofInt("thumbShadowRadius", this.mCurThumbShadowRadius, 0), PropertyValuesHolder.ofFloat("backgroundRadius", this.mCurBackgroundRadius, this.mBackgroundRadius));
        this.mAnimator.setDuration(120L);
        if (Build.VERSION.SDK_INT > 21) {
            this.mAnimator.setInterpolator(PathInterpolatorCompat.create(0.0f, 0.0f, 0.2f, 1.0f));
        }
        this.mAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorAbsorbSeekBar.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorAbsorbSeekBar.this.mCurThumbInRadius = ((Float) valueAnimator.getAnimatedValue("radiusIn")).floatValue();
                ColorAbsorbSeekBar.this.mCurThumbOutRadius = ((Float) valueAnimator.getAnimatedValue("radiusOut")).floatValue();
                ColorAbsorbSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue("thumbShadowRadius")).intValue();
                ColorAbsorbSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue("backgroundRadius")).floatValue();
                ColorAbsorbSeekBar.this.invalidate();
            }
        });
        this.mAnimator.start();
    }

    void onStopTrackingTouch() {
        this.mIsDragging = false;
        OnSeekBarChangeListener onSeekBarChangeListener = this.mOnSeekBarChangeListener;
        if (onSeekBarChangeListener != null) {
            onSeekBarChangeListener.onStopTrackingTouch(this);
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        AccessibilityEventSender accessibilityEventSender = this.mAccessibilityEventSender;
        if (accessibilityEventSender != null) {
            removeCallbacks(accessibilityEventSender);
        }
        super.onDetachedFromWindow();
    }

    private void scheduleAccessibilityEventSender() {
        AccessibilityEventSender accessibilityEventSender = this.mAccessibilityEventSender;
        if (accessibilityEventSender == null) {
            this.mAccessibilityEventSender = new AccessibilityEventSender();
        } else {
            removeCallbacks(accessibilityEventSender);
        }
        postDelayed(this.mAccessibilityEventSender, 100L);
    }

    private class AccessibilityEventSender implements Runnable {
        private AccessibilityEventSender() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (Build.VERSION.SDK_INT >= 16) {
                ColorAbsorbSeekBar.this.announceForAccessibility(ColorAbsorbSeekBar.this.mProgress + "");
            }
        }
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
            if (ColorAbsorbSeekBar.this.isEnabled()) {
                int progress = ColorAbsorbSeekBar.this.getProgress();
                if (progress > 0) {
                    accessibilityNodeInfoCompat.addAction(8192);
                }
                if (progress < ColorAbsorbSeekBar.this.getMax()) {
                    accessibilityNodeInfoCompat.addAction(4096);
                }
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected int getVirtualViewAt(float f, float f2) {
            return (f < 0.0f || f > ((float) ColorAbsorbSeekBar.this.getWidth()) || f2 < 0.0f || f2 > ((float) ColorAbsorbSeekBar.this.getHeight())) ? -1 : 0;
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
            accessibilityEvent.setItemCount(ColorAbsorbSeekBar.this.mMax);
            accessibilityEvent.setCurrentItemIndex(ColorAbsorbSeekBar.this.mProgress);
        }

        @Override // androidx.core.view.AccessibilityDelegateCompat
        public void onPopulateAccessibilityEvent(View view, AccessibilityEvent accessibilityEvent) {
            super.onPopulateAccessibilityEvent(view, accessibilityEvent);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateNodeForVirtualView(int i, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            accessibilityNodeInfoCompat.setContentDescription(ColorAbsorbSeekBar.this.mProgress + "");
            accessibilityNodeInfoCompat.setClassName(ColorAbsorbSeekBar.class.getName());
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
            rect.right = ColorAbsorbSeekBar.this.getWidth();
            rect.bottom = ColorAbsorbSeekBar.this.getHeight();
            return rect;
        }
    }

    public void setProgress(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("progress must be greater than zero");
        }
        this.mProgress = i;
        this.mShouldCalculateThumbX = true;
        invalidate();
    }

    public int getProgress() {
        return this.mProgress;
    }

    public int getMax() {
        return this.mMax;
    }

    public void setMax(int i) {
        if (i <= 0) {
            throw new IllegalArgumentException("max cannot be greater than max");
        }
        if (this.mProgress > i) {
            throw new IllegalArgumentException("progress cannot be greater than max");
        }
        this.mMax = i;
    }

    public void setOnSeekBarChangeListener(OnSeekBarChangeListener onSeekBarChangeListener) {
        this.mOnSeekBarChangeListener = onSeekBarChangeListener;
    }

    public void setAbsorbRatio(float f) {
        this.mAbsorbRatio = f;
    }

    public void setAbsorbValues(float... fArr) {
        if (fArr == null) {
            return;
        }
        this.mAbsorbValues = Arrays.copyOf(fArr, fArr.length);
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    public void setBackgroundRadius(float f) {
        this.mBackgroundRadius = f;
        initAnimator();
        invalidate();
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        releaseAnim();
        super.setEnabled(z);
    }
}
