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
import android.view.accessibility.AccessibilityManager;
import androidx.core.app.NotificationCompat;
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
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSeekBar extends View {
    private static final int DIRECTION_180 = 180;
    private static final int DIRECTION_90 = 90;
    public static final int MOVE_BY_DEFAULT = 0;
    public static final int MOVE_BY_FINGER = 1;
    private static final int TOUCH_ANIM_DURATION = 150;
    private final String TAG;
    private AccessibilityEventSender mAccessibilityEventSender;
    private ValueAnimator mAnimator;
    private ColorStateList mBackgroundColor;
    private int mBackgroundHighlightColor;
    private float mBackgroundRadius;
    private RectF mBackgroundRect;
    private int mCurBackgroundColor;
    private float mCurBackgroundRadius;
    private float mCurProgressRadius;
    private float mCurThumbInRadius;
    private float mCurThumbOutRadius;
    private int mCurThumbShadowRadius;
    private PatternExploreByTouchHelper mExploreByTouchHelper;
    private float mFastMoveScaleOffsetX;
    private final Spring mFastMoveSpring;
    private SpringConfig mFastMoveSpringConfig;
    private boolean mIsDragging;
    private float mLastX;
    private AccessibilityManager mManager;
    private int mMax;
    private int mMoveType;
    private OnSeekBarChangeListener mOnSeekBarChangeListener;
    private Paint mPaint;
    private int mProgress;
    private ColorStateList mProgressColor;
    private float mProgressRadius;
    private RectF mProgressRect;
    private float mProgressScaleRadius;
    private int mSecondaryProgress;
    private ColorStateList mSecondaryProgressColor;
    private RectF mSecondaryProgressRect;
    private final BaseSpringSystem mSpringSystem;
    private boolean mStartDragging;
    private RectF mTempRect;
    private ColorStateList mThumbColor;
    private float mThumbInRadius;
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
        void onProgressChanged(ColorSeekBar colorSeekBar, int i, boolean z);

        void onStartTrackingTouch(ColorSeekBar colorSeekBar);

        void onStopTrackingTouch(ColorSeekBar colorSeekBar);
    }

    public ColorSeekBar(Context context) {
        this(context, null);
    }

    public ColorSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorSeekBarStyle);
    }

    public ColorSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.TAG = getClass().getSimpleName();
        this.mTouchSlop = 0;
        this.mProgress = 0;
        this.mSecondaryProgress = 0;
        this.mMax = 100;
        this.mIsDragging = false;
        this.mStartDragging = false;
        this.mBackgroundRect = new RectF();
        this.mProgressRect = new RectF();
        this.mSecondaryProgressRect = new RectF();
        this.mTempRect = new RectF();
        this.mTouchAnimator = new AnimatorSet();
        this.mSpringSystem = SpringSystem.create();
        this.mFastMoveSpring = this.mSpringSystem.createSpring();
        this.mFastMoveSpringConfig = SpringConfig.fromOrigamiTensionAndFriction(500.0d, 30.0d);
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorSeekBar, i, 0);
        this.mThumbColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSeekBar_colorSeekBarThumbColor);
        this.mThumbInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarThumbInRadius, (int) dpToPx(4.0f));
        this.mThumbScaleInRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarThumbInScaleRadius, (int) dpToPx(3.67f));
        this.mThumbOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarThumbOutRadius, (int) dpToPx(6.0f));
        this.mThumbScaleOutRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarThumbOutScaleRadius, (int) dpToPx(7.0f));
        this.mProgressScaleRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarProgressScaleRadius, (int) dpToPx(2.0f));
        if (Build.VERSION.SDK_INT >= 23) {
            this.mProgressColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSeekBar_colorSeekBarProgressColor);
        } else {
            this.mProgressColor = ColorStateListUtil.createColorStateList(ColorContextUtil.getAttrColor(context, R.attr.colorTintControlNormal, 0), getResources().getColor(R.color.color_seekbar_progress_color_disabled));
        }
        this.mProgressRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarProgressRadius, (int) dpToPx(1.0f));
        this.mBackgroundColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSeekBar_colorSeekBarBackgroundColor);
        this.mBackgroundRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSeekBar_colorSeekBarBackgroundRadius, (int) dpToPx(1.0f));
        this.mSecondaryProgressColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorSeekBar_colorSeekBarSecondaryProgressColor);
        this.mBackgroundHighlightColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSeekBar_colorSeekBarBackgroundHighlightColor, getResources().getColor(R.color.color_seekbar_background_highlight_color));
        this.mThumbShadowColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSeekBar_colorSeekBarThumbShadowColor, getResources().getColor(R.color.color_seekbar_thumb_shadow_color));
        this.mThumbShadowRadius = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorSeekBar_colorSeekBarThumbShadowRadius, (int) dpToPx(14.0f));
        typedArrayObtainStyledAttributes.recycle();
        initView();
        ensureThumb();
        initAnimation();
    }

    private void ensureThumb() {
        this.mCurProgressRadius = this.mProgressRadius;
        this.mCurThumbInRadius = this.mThumbInRadius;
        this.mCurThumbOutRadius = this.mThumbOutRadius;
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
        this.mManager = (AccessibilityManager) getContext().getSystemService("accessibility");
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
    }

    private void initAnimation() {
        this.mFastMoveSpring.setSpringConfig(this.mFastMoveSpringConfig);
        this.mFastMoveSpring.addListener(new SpringListener() { // from class: com.color.support.widget.seekbar.ColorSeekBar.1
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
                if (ColorSeekBar.this.mFastMoveScaleOffsetX != spring.getEndValue()) {
                    ColorSeekBar.this.mFastMoveScaleOffsetX = (float) spring.getCurrentValue();
                    ColorSeekBar.this.invalidate();
                }
            }
        });
        this.mTouchAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        float f = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(f, f * 2.0f);
        valueAnimatorOfFloat.setDuration(115L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSeekBar.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorSeekBar colorSeekBar = ColorSeekBar.this;
                colorSeekBar.mCurProgressRadius = colorSeekBar.mProgressRadius + (((ColorSeekBar.this.mProgressRadius * 2.667f) - ColorSeekBar.this.mProgressRadius) * animatedFraction);
                ColorSeekBar colorSeekBar2 = ColorSeekBar.this;
                colorSeekBar2.mCurThumbInRadius = colorSeekBar2.mThumbInRadius + (((ColorSeekBar.this.mThumbInRadius * 1.417f) - ColorSeekBar.this.mThumbInRadius) * animatedFraction);
                ColorSeekBar colorSeekBar3 = ColorSeekBar.this;
                colorSeekBar3.mCurThumbOutRadius = colorSeekBar3.mThumbOutRadius + (animatedFraction * ((ColorSeekBar.this.mThumbOutRadius * 1.722f) - ColorSeekBar.this.mThumbOutRadius));
                ColorSeekBar.this.invalidate();
            }
        });
        float f2 = this.mBackgroundRadius;
        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(2.0f * f2, f2);
        valueAnimatorOfFloat2.setStartDelay(115L);
        valueAnimatorOfFloat2.setDuration(87L);
        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSeekBar.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float animatedFraction = valueAnimator.getAnimatedFraction();
                ColorSeekBar colorSeekBar = ColorSeekBar.this;
                float f3 = 1.0f - animatedFraction;
                colorSeekBar.mCurThumbInRadius = colorSeekBar.mThumbScaleInRadius + (((ColorSeekBar.this.mThumbInRadius * 1.417f) - ColorSeekBar.this.mThumbScaleInRadius) * f3);
                ColorSeekBar colorSeekBar2 = ColorSeekBar.this;
                colorSeekBar2.mCurThumbOutRadius = colorSeekBar2.mThumbScaleOutRadius + (f3 * ((ColorSeekBar.this.mThumbOutRadius * 1.722f) - ColorSeekBar.this.mThumbScaleOutRadius));
                ColorSeekBar.this.invalidate();
            }
        });
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.mThumbShadowRadius);
        valueAnimatorOfInt.setDuration(202L);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSeekBar.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue()).intValue();
            }
        });
        this.mTouchAnimator.play(valueAnimatorOfFloat).with(valueAnimatorOfFloat2).with(valueAnimatorOfInt);
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        initAnimation();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        int size2 = View.MeasureSpec.getSize(i);
        int iRound = Math.round(this.mThumbShadowRadius * 2) + getPaddingTop() + getPaddingBottom();
        if (1073741824 != mode || size < iRound) {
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

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f;
        float f2;
        float f3;
        float start;
        float f4;
        this.mPaint.setColor(SeekBarHelper.getDefaultColor(this, this.mBackgroundColor));
        float start2 = (getStart() + this.mThumbShadowRadius) - this.mBackgroundRadius;
        float width = ((getWidth() - getEnd()) - this.mThumbShadowRadius) + this.mBackgroundRadius;
        float width2 = ((getWidth() - getEnd()) - (this.mThumbShadowRadius * 2)) - getStart();
        this.mBackgroundRect.set(start2, (getHeight() >> 1) - this.mCurBackgroundRadius, width, (getHeight() >> 1) + this.mCurBackgroundRadius);
        RectF rectF = this.mBackgroundRect;
        float f5 = this.mCurBackgroundRadius;
        canvas.drawRoundRect(rectF, f5, f5, this.mPaint);
        if (isLayoutRtl()) {
            start = getStart() + this.mThumbShadowRadius + width2;
            float f6 = this.mProgress * width2;
            int i = this.mMax;
            f4 = start - ((this.mSecondaryProgress * width2) / i);
            f = start;
            f3 = start - (f6 / i);
            f2 = f3;
        } else {
            float start3 = getStart() + this.mThumbShadowRadius;
            float f7 = this.mProgress * width2;
            int i2 = this.mMax;
            f = (f7 / i2) + start3;
            f2 = f;
            f3 = start3;
            start = start3 + ((this.mSecondaryProgress * width2) / i2);
            f4 = f3;
        }
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mSecondaryProgressColor, SeekBarHelper.DEFAULT_SECONDARYPROGRESS_COLOR));
        this.mSecondaryProgressRect.set(f4, this.mBackgroundRect.top, start, this.mBackgroundRect.bottom);
        canvas.drawRect(this.mSecondaryProgressRect, this.mPaint);
        if (isLayoutRtl()) {
            this.mTempRect.set(width - (this.mBackgroundRadius * 2.0f), this.mBackgroundRect.top, width, this.mBackgroundRect.bottom);
            canvas.drawArc(this.mTempRect, -90.0f, 180.0f, true, this.mPaint);
            if (this.mSecondaryProgress == this.mMax) {
                this.mTempRect.set(start2, this.mBackgroundRect.top, (this.mBackgroundRadius * 2.0f) + start2, this.mBackgroundRect.bottom);
                canvas.drawArc(this.mTempRect, 90.0f, 180.0f, true, this.mPaint);
            }
        } else {
            this.mTempRect.set(start2, this.mBackgroundRect.top, (this.mBackgroundRadius * 2.0f) + start2, this.mBackgroundRect.bottom);
            canvas.drawArc(this.mTempRect, 90.0f, 180.0f, true, this.mPaint);
            if (this.mSecondaryProgress == this.mMax) {
                this.mTempRect.set(width - (this.mBackgroundRadius * 2.0f), this.mBackgroundRect.top, width, this.mBackgroundRect.bottom);
                canvas.drawArc(this.mTempRect, -90.0f, 180.0f, true, this.mPaint);
            }
        }
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mProgressColor, SeekBarHelper.DEFAULT_PROGRESS_COLOR));
        this.mProgressRect.set(f3, (getHeight() >> 1) - this.mCurProgressRadius, f, (getHeight() >> 1) + this.mCurProgressRadius);
        canvas.drawRect(this.mProgressRect, this.mPaint);
        if (isLayoutRtl()) {
            this.mTempRect.set((width - this.mBackgroundRadius) - this.mCurProgressRadius, this.mProgressRect.top, (width - this.mBackgroundRadius) + this.mCurProgressRadius, this.mProgressRect.bottom);
            canvas.drawArc(this.mTempRect, -90.0f, 180.0f, true, this.mPaint);
        } else {
            this.mTempRect.set(f3 - this.mCurProgressRadius, this.mProgressRect.top, f3 + this.mCurProgressRadius, this.mProgressRect.bottom);
            canvas.drawArc(this.mTempRect, 90.0f, 180.0f, true, this.mPaint);
        }
        int i3 = this.mCurThumbShadowRadius;
        float f8 = f2 - i3;
        float f9 = i3 + f2;
        float f10 = this.mCurThumbInRadius;
        float f11 = f2 - f10;
        float f12 = f10 + f2;
        float f13 = this.mCurThumbOutRadius;
        float f14 = f2 - f13;
        float f15 = f2 + f13;
        float f16 = this.mFastMoveScaleOffsetX;
        float f17 = this.mThumbScaleInRadius * 2.0f * 2.0f * f16;
        if (f16 > 0.0f) {
            f8 -= f17;
            f11 -= f17;
            f14 -= f17;
        } else {
            f9 -= f17;
            f12 -= f17;
            f15 -= f17;
        }
        float f18 = f12;
        float f19 = f11;
        float f20 = f9;
        this.mPaint.setColor(this.mThumbShadowColor);
        float height = (getHeight() >> 1) - this.mCurThumbShadowRadius;
        int height2 = getHeight() >> 1;
        int i4 = this.mCurThumbShadowRadius;
        canvas.drawRoundRect(f8, height, f20, height2 + i4, i4, i4, this.mPaint);
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mProgressColor, SeekBarHelper.DEFAULT_PROGRESS_COLOR));
        float height3 = (getHeight() >> 1) - this.mCurThumbOutRadius;
        float height4 = getHeight() >> 1;
        float f21 = this.mCurThumbOutRadius;
        canvas.drawRoundRect(f14, height3, f15, height4 + f21, f21, f21, this.mPaint);
        this.mPaint.setColor(SeekBarHelper.getColor(this, this.mThumbColor, -1));
        float height5 = (getHeight() >> 1) - this.mCurThumbInRadius;
        float height6 = getHeight() >> 1;
        float f22 = this.mCurThumbInRadius;
        canvas.drawRoundRect(f19, height5, f18, height6 + f22, f22, f22, this.mPaint);
    }

    /* JADX WARN: Code duplicated, block: B:29:0x005b  */
    /* JADX WARN: Code duplicated, block: B:31:0x0066  */
    /* JADX WARN: Code duplicated, block: B:32:0x006d  */
    /* JADX WARN: Code duplicated, block: B:34:0x0073  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled()) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mIsDragging = false;
            this.mStartDragging = false;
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
            if (this.mIsDragging && this.mStartDragging) {
                int i = this.mMoveType;
                if (i == 0) {
                    trackTouchEvent(motionEvent);
                } else if (i == 1) {
                    trackTouchEventByFinger(motionEvent);
                }
            } else {
                if (!SeekBarHelper.touchInSeekBar(motionEvent, this)) {
                    return false;
                }
                float x = motionEvent.getX();
                if (Math.abs(x - this.mTouchDownX) > this.mTouchSlop) {
                    startDrag(motionEvent);
                    invalidateProgress(motionEvent);
                    touchAnim();
                    this.mLastX = x;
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
        int i = this.mProgress;
        float width = ((getWidth() - getEnd()) - (this.mThumbShadowRadius * 2)) - getStart();
        if (isLayoutRtl()) {
            int i2 = this.mMax;
            this.mProgress = i2 - Math.round((i2 * ((motionEvent.getX() - getStart()) - this.mProgressScaleRadius)) / width);
        } else {
            this.mProgress = Math.round((this.mMax * ((motionEvent.getX() - getStart()) - this.mProgressScaleRadius)) / width);
        }
        this.mProgress = getProgressLimit(this.mProgress);
        int i3 = this.mProgress;
        if (i != i3 && (onSeekBarChangeListener = this.mOnSeekBarChangeListener) != null) {
            onSeekBarChangeListener.onProgressChanged(this, i3, true);
        }
        invalidate();
    }

    private void startDrag(MotionEvent motionEvent) {
        setPressed(true);
        onStartTrackingTouch();
        attemptClaimDrag();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.mStartDragging = false;
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0050  */
    private void trackTouchEventByFinger(MotionEvent motionEvent) {
        int paddingLeft;
        int iRound = Math.round(motionEvent.getX());
        Math.round(motionEvent.getY());
        int width = getWidth();
        int iRound2 = Math.round(((width - getEnd()) - (this.mProgressScaleRadius * 2.0f)) - getStart());
        float f = 1.0f;
        if (isLayoutRtl()) {
            if (iRound > width - getPaddingRight()) {
                f = 0.0f;
            } else if (iRound >= getPaddingLeft()) {
                paddingLeft = (iRound2 - iRound) + getPaddingLeft();
                f = paddingLeft / iRound2;
            }
        } else if (iRound < getPaddingLeft()) {
            f = 0.0f;
        } else if (iRound <= width - getPaddingRight()) {
            paddingLeft = iRound - getPaddingLeft();
            f = paddingLeft / iRound2;
        }
        float max = 0.0f + (f * getMax());
        int i = this.mProgress;
        this.mProgress = getProgressLimit(Math.round(max));
        invalidate();
        int i2 = this.mProgress;
        if (i != i2) {
            this.mLastX = iRound;
            OnSeekBarChangeListener onSeekBarChangeListener = this.mOnSeekBarChangeListener;
            if (onSeekBarChangeListener != null) {
                onSeekBarChangeListener.onProgressChanged(this, i2, true);
            }
        }
    }

    private void trackTouchEvent(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float f = x - this.mLastX;
        if (isLayoutRtl()) {
            f = -f;
        }
        int progressLimit = getProgressLimit(this.mProgress + Math.round((f / (((getWidth() - getEnd()) - (this.mThumbShadowRadius * 2)) - getStart())) * this.mMax));
        int i = this.mProgress;
        this.mProgress = progressLimit;
        invalidate();
        int i2 = this.mProgress;
        if (i != i2) {
            this.mLastX = x;
            OnSeekBarChangeListener onSeekBarChangeListener = this.mOnSeekBarChangeListener;
            if (onSeekBarChangeListener != null) {
                onSeekBarChangeListener.onProgressChanged(this, i2, true);
            }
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
        this.mStartDragging = true;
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
        this.mAnimator.setValues(PropertyValuesHolder.ofFloat("radiusIn", this.mCurThumbInRadius, this.mThumbInRadius), PropertyValuesHolder.ofFloat("radiusOut", this.mCurThumbOutRadius, this.mThumbOutRadius), PropertyValuesHolder.ofFloat(NotificationCompat.CATEGORY_PROGRESS, this.mCurProgressRadius, this.mProgressRadius), PropertyValuesHolder.ofInt("thumbShadowRadius", this.mCurThumbShadowRadius, 0), PropertyValuesHolder.ofFloat("backgroundRadius", this.mCurBackgroundRadius, this.mBackgroundRadius));
        this.mAnimator.setDuration(120L);
        if (Build.VERSION.SDK_INT > 21) {
            this.mAnimator.setInterpolator(PathInterpolatorCompat.create(0.0f, 0.0f, 0.2f, 1.0f));
        }
        this.mAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.seekbar.ColorSeekBar.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSeekBar.this.mCurProgressRadius = ((Float) valueAnimator.getAnimatedValue(NotificationCompat.CATEGORY_PROGRESS)).floatValue();
                ColorSeekBar.this.mCurThumbInRadius = ((Float) valueAnimator.getAnimatedValue("radiusIn")).floatValue();
                ColorSeekBar.this.mCurThumbOutRadius = ((Float) valueAnimator.getAnimatedValue("radiusOut")).floatValue();
                ColorSeekBar.this.mCurThumbShadowRadius = ((Integer) valueAnimator.getAnimatedValue("thumbShadowRadius")).intValue();
                ColorSeekBar.this.mCurBackgroundRadius = ((Float) valueAnimator.getAnimatedValue("backgroundRadius")).floatValue();
                ColorSeekBar.this.invalidate();
            }
        });
        this.mAnimator.start();
    }

    void onStopTrackingTouch() {
        this.mIsDragging = false;
        this.mStartDragging = false;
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

    private class AccessibilityEventSender implements Runnable {
        private AccessibilityEventSender() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (Build.VERSION.SDK_INT >= 16) {
                ColorSeekBar.this.announceForAccessibility(ColorSeekBar.this.mProgress + "");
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
            if (ColorSeekBar.this.isEnabled()) {
                int progress = ColorSeekBar.this.getProgress();
                if (progress > 0) {
                    accessibilityNodeInfoCompat.addAction(8192);
                }
                if (progress < ColorSeekBar.this.getMax()) {
                    accessibilityNodeInfoCompat.addAction(4096);
                }
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected int getVirtualViewAt(float f, float f2) {
            return (f < 0.0f || f > ((float) ColorSeekBar.this.getWidth()) || f2 < 0.0f || f2 > ((float) ColorSeekBar.this.getHeight())) ? -1 : 0;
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
            accessibilityEvent.setItemCount(ColorSeekBar.this.mMax);
            accessibilityEvent.setCurrentItemIndex(ColorSeekBar.this.mProgress);
        }

        @Override // androidx.core.view.AccessibilityDelegateCompat
        public void onPopulateAccessibilityEvent(View view, AccessibilityEvent accessibilityEvent) {
            super.onPopulateAccessibilityEvent(view, accessibilityEvent);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateNodeForVirtualView(int i, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            accessibilityNodeInfoCompat.setContentDescription(ColorSeekBar.this.mProgress + "");
            accessibilityNodeInfoCompat.setClassName(ColorSeekBar.class.getName());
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
            rect.right = ColorSeekBar.this.getWidth();
            rect.bottom = ColorSeekBar.this.getHeight();
            return rect;
        }
    }

    public void setProgress(int i) {
        OnSeekBarChangeListener onSeekBarChangeListener;
        if (i >= 0) {
            int i2 = this.mProgress;
            this.mProgress = Math.max(0, Math.min(i, this.mMax));
            int i3 = this.mProgress;
            if (i2 != i3 && (onSeekBarChangeListener = this.mOnSeekBarChangeListener) != null) {
                onSeekBarChangeListener.onProgressChanged(this, i3, false);
            }
            invalidate();
        }
    }

    public int getProgress() {
        return this.mProgress;
    }

    public int getMax() {
        return this.mMax;
    }

    public void setMax(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i != this.mMax) {
            this.mMax = i;
            if (this.mProgress > i) {
                this.mProgress = i;
            }
        }
        invalidate();
    }

    public void setOnSeekBarChangeListener(OnSeekBarChangeListener onSeekBarChangeListener) {
        this.mOnSeekBarChangeListener = onSeekBarChangeListener;
    }

    public void setSecondaryProgress(int i) {
        if (i >= 0) {
            this.mSecondaryProgress = Math.max(0, Math.min(i, this.mMax));
            invalidate();
        }
    }

    public int getSecondaryProgress() {
        return this.mSecondaryProgress;
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    public void setMoveType(int i) {
        this.mMoveType = i;
    }
}
