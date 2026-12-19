package com.color.support.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.CompoundButton;
import android.widget.Switch;
import androidx.core.view.animation.PathInterpolatorCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHapticFeedbackConstants;
import com.color.support.util.ColorSoundLoadUtil;
import com.oppo.util.ColorOSHapticFeedbackUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSwitch extends CompoundButton {
    private int mBarCheckedColor;
    private int mBarCheckedDisabledColor;
    private int mBarColor;
    private int mBarHeight;
    private Paint mBarPaint;
    private int mBarUnCheckedColor;
    private int mBarUncheckedDisabledColor;
    private int mBarWidth;
    private Drawable mCheckedDrawable;
    private int mCirclePadding;
    private float mCircleScale;
    private float mCircleScaleX;
    private int mCircleTranslation;
    private int mDefaultTranslation;
    private boolean mEnableHapticFeedback;
    private float mInnerCircleAlpha;
    private int mInnerCircleCheckedDisabledColor;
    private int mInnerCircleColor;
    private Paint mInnerCirclePaint;
    private RectF mInnerCircleRectF;
    private int mInnerCircleUncheckedDisbaledColor;
    private int mInnerCircleWidth;
    private boolean mIsAttachedToWindow;
    private boolean mIsLaidOut;
    private boolean mIsLoading;
    private boolean mIsLoadingStyle;
    private boolean mIsMeasured;
    private boolean mIsThemedEnabled;
    private float mLoadingAlpha;
    private Drawable mLoadingDrawable;
    private float mLoadingRotation;
    private float mLoadingScale;
    private AccessibilityManager mManager;
    private OnLoadingStateChangedListener mOnLoadingStateChangedListener;
    private int mOuterCircleCheckedDisabledColor;
    private int mOuterCircleColor;
    private Paint mOuterCirclePaint;
    private RectF mOuterCircleRectF;
    private int mOuterCircleStrokeWidth;
    private int mOuterCircleUncheckedDisabledColor;
    private int mOuterCircleWidth;
    private int mPadding;
    private boolean mShouldPlaySound;
    private int mSoundIdOff;
    private int mSoundIdOn;
    private ColorSoundLoadUtil mSoundUtil;
    private AnimatorSet mStartLoadingAnimator;
    private AnimatorSet mStopLoadingAnimator;
    private String mSwitchLoadingStr;
    private String mSwitchOffStr;
    private String mSwitchOnStr;
    private AnimatorSet mThemedLoadingAnimator;
    private Drawable mThemedLoadingCheckedBackground;
    private Drawable mThemedLoadingDrawable;
    private Drawable mThemedLoadingUncheckedBackground;
    private AnimatorSet mToggleAnimator;
    private Drawable mUncheckedDrawable;

    public interface OnLoadingStateChangedListener {
        void onStartLoading();

        void onStopLoading();
    }

    public ColorSwitch(Context context) {
        this(context, null);
    }

    public ColorSwitch(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorSwitch(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mOuterCircleRectF = new RectF();
        this.mInnerCircleRectF = new RectF();
        this.mCircleScaleX = 1.0f;
        this.mCircleScale = 1.0f;
        this.mIsLoading = false;
        this.mIsLoadingStyle = false;
        this.mToggleAnimator = new AnimatorSet();
        this.mIsMeasured = false;
        setSoundEffectsEnabled(false);
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mManager = (AccessibilityManager) getContext().getSystemService("accessibility");
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorSwitch, i, R.style.ColorSwitchStyle);
        this.mBarWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSwitch_barWidth, 0);
        this.mBarHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSwitch_barHeight, 0);
        this.mOuterCircleStrokeWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSwitch_outerCircleStrokeWidth, 0);
        this.mBarUnCheckedColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_barUncheckedColor, 0);
        this.mBarCheckedColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_barCheckedColor, 0);
        this.mOuterCircleWidth = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorSwitch_outerCircleWidth, 0);
        this.mOuterCircleColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_outerCircleColor, 0);
        this.mInnerCircleWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSwitch_innerCircleWidth, 0);
        this.mInnerCircleColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_innerCircleColor, 0);
        this.mCirclePadding = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSwitch_circlePadding, 0);
        this.mLoadingDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_loadingDrawable);
        this.mBarUncheckedDisabledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_barUncheckedDisabledColor, 0);
        this.mBarCheckedDisabledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_barCheckedDisabledColor, 0);
        this.mInnerCircleUncheckedDisbaledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_innerCircleUncheckedDisabledColor, 0);
        this.mInnerCircleCheckedDisabledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_innerCircleCheckedDisabledColor, 0);
        this.mOuterCircleUncheckedDisabledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_outerCircleUncheckedDisabledColor, 0);
        this.mOuterCircleCheckedDisabledColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorSwitch_outerCircleCheckedDisabledColor, 0);
        this.mCheckedDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_themedCheckedDrawable);
        this.mUncheckedDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_themedUncheckedDrawable);
        this.mThemedLoadingCheckedBackground = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_themedLoadingCheckedBackground);
        this.mThemedLoadingUncheckedBackground = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_themedLoadingUncheckedBackground);
        this.mThemedLoadingDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSwitch_themedLoadingDrawable);
        this.mDefaultTranslation = (this.mBarWidth - (this.mCirclePadding * 2)) - this.mOuterCircleWidth;
        typedArrayObtainStyledAttributes.recycle();
        this.mPadding = getContext().getResources().getDimensionPixelSize(R.dimen.color_switch_padding);
        this.mIsThemedEnabled = getContext().getResources().getBoolean(R.bool.color_switch_theme_enable);
        initPaint();
        initAnimator();
        this.mSoundUtil = ColorSoundLoadUtil.getInstance();
        this.mSoundIdOn = this.mSoundUtil.loadSoundFile(context, R.raw.color_switch_sound_on);
        this.mSoundIdOff = this.mSoundUtil.loadSoundFile(context, R.raw.color_switch_sound_off);
        this.mSwitchOnStr = getResources().getString(R.string.switch_on);
        this.mSwitchOffStr = getResources().getString(R.string.switch_off);
        this.mSwitchLoadingStr = getResources().getString(R.string.switch_loading);
    }

    private void initPaint() {
        this.mBarPaint = new Paint(1);
        this.mOuterCirclePaint = new Paint(1);
        this.mInnerCirclePaint = new Paint(1);
    }

    private void initAnimator() {
        initStartLoadingAnimator();
        initStopLoadingAnimator();
        initThemedLoadingAnimator();
    }

    private void initStartLoadingAnimator() {
        Interpolator interpolatorCreate = PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f);
        this.mStartLoadingAnimator = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "circleScale", 1.0f, 0.0f);
        objectAnimatorOfFloat.setInterpolator(interpolatorCreate);
        objectAnimatorOfFloat.setDuration(433L);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this, "loadingScale", 0.5f, 1.0f);
        objectAnimatorOfFloat2.setInterpolator(interpolatorCreate);
        objectAnimatorOfFloat2.setDuration(550L);
        ObjectAnimator objectAnimatorOfFloat3 = ObjectAnimator.ofFloat(this, "loadingAlpha", 0.0f, 1.0f);
        objectAnimatorOfFloat3.setInterpolator(interpolatorCreate);
        objectAnimatorOfFloat3.setDuration(550L);
        ObjectAnimator objectAnimatorOfFloat4 = ObjectAnimator.ofFloat(this, "loadingRotation", 0.0f, 360.0f);
        objectAnimatorOfFloat4.setRepeatCount(-1);
        objectAnimatorOfFloat4.setDuration(800L);
        objectAnimatorOfFloat4.setInterpolator(new LinearInterpolator());
        this.mStartLoadingAnimator.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat3).with(objectAnimatorOfFloat2).with(objectAnimatorOfFloat4);
    }

    private void initStopLoadingAnimator() {
        Interpolator interpolatorCreate = PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f);
        this.mStopLoadingAnimator = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "loadingAlpha", 1.0f, 0.0f);
        objectAnimatorOfFloat.setInterpolator(interpolatorCreate);
        objectAnimatorOfFloat.setDuration(100L);
        this.mStopLoadingAnimator.play(objectAnimatorOfFloat);
    }

    private void initThemedLoadingAnimator() {
        this.mThemedLoadingAnimator = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "loadingRotation", 0.0f, 360.0f);
        objectAnimatorOfFloat.setRepeatCount(-1);
        objectAnimatorOfFloat.setDuration(800L);
        objectAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        this.mThemedLoadingAnimator.play(objectAnimatorOfFloat);
    }

    public void setOnLoadingStateChangedListener(OnLoadingStateChangedListener onLoadingStateChangedListener) {
        this.mOnLoadingStateChangedListener = onLoadingStateChangedListener;
    }

    @Override // android.widget.CompoundButton, android.widget.Checkable
    public void toggle() {
        setChecked(!isChecked());
    }

    private void playSoundEffect(boolean z) {
        this.mSoundUtil.play(getContext(), z ? this.mSoundIdOn : this.mSoundIdOff, 1.0f, 1.0f, 0, 0, 1.0f);
    }

    private void performFeedBack() {
        if (isTactileFeedbackEnabled()) {
            ColorOSHapticFeedbackUtils.performHapticFeedback(this, ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE, 0);
            setTactileFeedbackEnabled(false);
        }
    }

    public void setTactileFeedbackEnabled(boolean z) {
        this.mEnableHapticFeedback = z;
    }

    public boolean isTactileFeedbackEnabled() {
        return this.mEnableHapticFeedback;
    }

    @Override // android.widget.CompoundButton, android.widget.Checkable
    public void setChecked(boolean z) {
        if (z == isChecked()) {
            return;
        }
        super.setChecked(z);
        if (!this.mIsThemedEnabled) {
            z = isChecked();
            AnimatorSet animatorSet = this.mToggleAnimator;
            if (animatorSet != null) {
                animatorSet.cancel();
                this.mToggleAnimator.end();
            }
            if (this.mIsLaidOut && this.mIsAttachedToWindow) {
                animateWhenStateChanged(z);
            } else {
                if (isRtlMode()) {
                    setCircleTranslation(z ? 0 : this.mDefaultTranslation);
                } else {
                    setCircleTranslation(z ? this.mDefaultTranslation : 0);
                }
                setInnerCircleAlpha(z ? 0.0f : 1.0f);
                setBarColor(z ? this.mBarCheckedColor : this.mBarUnCheckedColor);
            }
        }
        if (this.mShouldPlaySound) {
            playSoundEffect(z);
            this.mShouldPlaySound = false;
        }
        performFeedBack();
        invalidate();
    }

    /* JADX WARN: Code duplicated, block: B:5:0x0041  */
    private void animateWhenStateChanged(boolean z) {
        int i;
        this.mToggleAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "circleScaleX", 1.0f, 1.3f);
        objectAnimatorOfFloat.setDuration(133L);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this, "circleScaleX", 1.3f, 1.0f);
        objectAnimatorOfFloat2.setStartDelay(133L);
        objectAnimatorOfFloat2.setDuration(250L);
        int circleTranslation = getCircleTranslation();
        if (isRtlMode()) {
            if (z) {
                i = 0;
            } else {
                i = this.mDefaultTranslation;
            }
        } else if (z) {
            i = this.mDefaultTranslation;
        } else {
            i = 0;
        }
        ObjectAnimator objectAnimatorOfInt = ObjectAnimator.ofInt(this, "circleTranslation", circleTranslation, i);
        objectAnimatorOfInt.setDuration(383L);
        ObjectAnimator objectAnimatorOfFloat3 = ObjectAnimator.ofFloat(this, "innerCircleAlpha", getInnerCircleAlpha(), z ? 0.0f : 1.0f);
        objectAnimatorOfFloat3.setDuration(100L);
        ObjectAnimator objectAnimatorOfArgb = ObjectAnimator.ofArgb(this, "barColor", getBarColor(), z ? this.mBarCheckedColor : this.mBarUnCheckedColor);
        objectAnimatorOfArgb.setDuration(450L);
        this.mToggleAnimator.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat2).with(objectAnimatorOfInt).with(objectAnimatorOfFloat3).with(objectAnimatorOfArgb);
        this.mToggleAnimator.start();
    }

    @Override // android.widget.CompoundButton, android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mIsThemedEnabled) {
            drawThemedBackground(canvas);
            drawThemedLoading(canvas);
            return;
        }
        setOuterCircleRectF();
        setInnerCircleRectF();
        drawBar(canvas);
        drawLoading(canvas);
        drawOuterCircle(canvas);
        drawInnerCircle(canvas);
    }

    private void drawThemedBackground(Canvas canvas) {
        canvas.save();
        Drawable drawableBackgroundDrawable = backgroundDrawable();
        drawableBackgroundDrawable.setAlpha(drawableAlpha());
        int i = this.mPadding;
        drawableBackgroundDrawable.setBounds(i, i, this.mBarWidth + i, this.mBarHeight + i);
        backgroundDrawable().draw(canvas);
        canvas.restore();
    }

    private int drawableAlpha() {
        return (int) ((isEnabled() ? 1.0f : 0.5f) * 255.0f);
    }

    private Drawable backgroundDrawable() {
        if (isLoading()) {
            return isChecked() ? this.mThemedLoadingCheckedBackground : this.mThemedLoadingUncheckedBackground;
        }
        return isChecked() ? this.mCheckedDrawable : this.mUncheckedDrawable;
    }

    private void drawBar(Canvas canvas) {
        canvas.save();
        this.mBarPaint.setColor(this.mBarColor);
        if (!isEnabled()) {
            this.mBarPaint.setColor(isChecked() ? this.mBarCheckedDisabledColor : this.mBarUncheckedDisabledColor);
        }
        int i = this.mBarHeight;
        float f = i / 2.0f;
        int i2 = this.mPadding;
        canvas.drawRoundRect(i2, i2, this.mBarWidth + i2, i + i2, f, f, this.mBarPaint);
        canvas.restore();
    }

    private void drawOuterCircle(Canvas canvas) {
        canvas.save();
        float f = this.mCircleScale;
        canvas.scale(f, f, this.mOuterCircleRectF.centerX(), this.mOuterCircleRectF.centerY());
        this.mOuterCirclePaint.setColor(this.mOuterCircleColor);
        if (!isEnabled()) {
            this.mOuterCirclePaint.setColor(isChecked() ? this.mOuterCircleCheckedDisabledColor : this.mOuterCircleUncheckedDisabledColor);
        }
        float f2 = this.mOuterCircleWidth / 2.0f;
        canvas.drawRoundRect(this.mOuterCircleRectF, f2, f2, this.mOuterCirclePaint);
        canvas.restore();
    }

    private void setOuterCircleRectF() {
        float f;
        float f2;
        float f3;
        float f4;
        if (isChecked()) {
            if (isRtlMode()) {
                f = this.mCirclePadding + this.mCircleTranslation + this.mPadding;
                f2 = this.mOuterCircleWidth;
                f3 = this.mCircleScaleX;
                f4 = (f2 * f3) + f;
            } else {
                f4 = ((this.mBarWidth - this.mCirclePadding) - (this.mDefaultTranslation - this.mCircleTranslation)) + this.mPadding;
                f = f4 - (this.mOuterCircleWidth * this.mCircleScaleX);
            }
        } else if (isRtlMode()) {
            int i = (this.mBarWidth - this.mCirclePadding) - (this.mDefaultTranslation - this.mCircleTranslation);
            int i2 = this.mPadding;
            float f5 = i + i2;
            float f6 = i2 + (f5 - (this.mOuterCircleWidth * this.mCircleScaleX));
            f4 = f5;
            f = f6;
        } else {
            f = this.mCirclePadding + this.mCircleTranslation + this.mPadding;
            f2 = this.mOuterCircleWidth;
            f3 = this.mCircleScaleX;
            f4 = (f2 * f3) + f;
        }
        int i3 = this.mBarHeight;
        int i4 = this.mOuterCircleWidth;
        float f7 = ((i3 - i4) / 2.0f) + this.mPadding;
        this.mOuterCircleRectF.set(f, f7, f4, i4 + f7);
    }

    private void drawInnerCircle(Canvas canvas) {
        canvas.save();
        float f = this.mCircleScale;
        canvas.scale(f, f, this.mOuterCircleRectF.centerX(), this.mOuterCircleRectF.centerY());
        float f2 = this.mInnerCircleWidth / 2.0f;
        this.mInnerCirclePaint.setColor(this.mInnerCircleColor);
        if (!isEnabled()) {
            this.mInnerCirclePaint.setColor(isChecked() ? this.mInnerCircleCheckedDisabledColor : this.mInnerCircleUncheckedDisbaledColor);
        }
        this.mInnerCirclePaint.setAlpha((int) (this.mInnerCircleAlpha * 255.0f));
        canvas.drawRoundRect(this.mInnerCircleRectF, f2, f2, this.mInnerCirclePaint);
        canvas.restore();
    }

    private void setInnerCircleRectF() {
        this.mInnerCircleRectF.set(this.mOuterCircleRectF.left + this.mOuterCircleStrokeWidth, this.mOuterCircleRectF.top + this.mOuterCircleStrokeWidth, this.mOuterCircleRectF.right - this.mOuterCircleStrokeWidth, this.mOuterCircleRectF.bottom - this.mOuterCircleStrokeWidth);
    }

    private void drawLoading(Canvas canvas) {
        canvas.save();
        float f = this.mLoadingScale;
        canvas.scale(f, f, this.mOuterCircleRectF.centerX(), this.mOuterCircleRectF.centerY());
        canvas.rotate(this.mLoadingRotation, this.mOuterCircleRectF.centerX(), this.mOuterCircleRectF.centerY());
        Drawable drawable = this.mLoadingDrawable;
        if (drawable != null) {
            drawable.setBounds((int) this.mOuterCircleRectF.left, (int) this.mOuterCircleRectF.top, (int) this.mOuterCircleRectF.right, (int) this.mOuterCircleRectF.bottom);
            this.mLoadingDrawable.setAlpha((int) (this.mLoadingAlpha * 255.0f));
            this.mLoadingDrawable.draw(canvas);
        }
        canvas.restore();
    }

    private void drawThemedLoading(Canvas canvas) {
        if (this.mIsLoading) {
            int width = (getWidth() - this.mOuterCircleWidth) / 2;
            int width2 = (getWidth() + this.mOuterCircleWidth) / 2;
            int height = (getHeight() - this.mOuterCircleWidth) / 2;
            int height2 = (getHeight() + this.mOuterCircleWidth) / 2;
            int width3 = getWidth() / 2;
            int height3 = getHeight() / 2;
            canvas.save();
            canvas.rotate(this.mLoadingRotation, width3, height3);
            this.mThemedLoadingDrawable.setBounds(width, height, width2, height2);
            this.mThemedLoadingDrawable.draw(canvas);
            canvas.restore();
        }
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 1) {
            this.mShouldPlaySound = true;
            this.mEnableHapticFeedback = true;
        }
        if (this.mIsLoadingStyle && motionEvent.getAction() == 1 && isEnabled()) {
            startLoading();
            return false;
        }
        if (this.mIsLoading) {
            return false;
        }
        return super.onTouchEvent(motionEvent);
    }

    public void startLoading() {
        if (this.mIsLoading) {
            return;
        }
        AccessibilityManager accessibilityManager = this.mManager;
        if (accessibilityManager != null && accessibilityManager.isEnabled()) {
            announceForAccessibility(this.mSwitchLoadingStr);
        }
        this.mIsLoading = true;
        if (this.mIsThemedEnabled) {
            this.mThemedLoadingAnimator.start();
        } else {
            this.mStartLoadingAnimator.start();
        }
        OnLoadingStateChangedListener onLoadingStateChangedListener = this.mOnLoadingStateChangedListener;
        if (onLoadingStateChangedListener != null) {
            onLoadingStateChangedListener.onStartLoading();
        }
        invalidate();
    }

    public void stopLoading() {
        AccessibilityManager accessibilityManager;
        if (this.mIsLoadingStyle && (accessibilityManager = this.mManager) != null && accessibilityManager.isEnabled()) {
            announceForAccessibility(isChecked() ? this.mSwitchOffStr : this.mSwitchOnStr);
        }
        AnimatorSet animatorSet = this.mStartLoadingAnimator;
        if (animatorSet != null && animatorSet.isRunning()) {
            this.mStartLoadingAnimator.cancel();
        }
        AnimatorSet animatorSet2 = this.mThemedLoadingAnimator;
        if (animatorSet2 != null && animatorSet2.isRunning()) {
            this.mThemedLoadingAnimator.cancel();
        }
        if (this.mIsLoading) {
            if (!this.mIsThemedEnabled) {
                this.mStopLoadingAnimator.start();
            }
            setCircleScale(1.0f);
            this.mIsLoading = false;
            toggle();
            OnLoadingStateChangedListener onLoadingStateChangedListener = this.mOnLoadingStateChangedListener;
            if (onLoadingStateChangedListener != null) {
                onLoadingStateChangedListener.onStopLoading();
            }
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mIsAttachedToWindow = true;
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int i3 = this.mBarWidth;
        int i4 = this.mPadding;
        setMeasuredDimension(i3 + (i4 * 2), this.mBarHeight + (i4 * 2));
        if (this.mIsMeasured) {
            return;
        }
        this.mIsMeasured = true;
        if (isRtlMode()) {
            this.mCircleTranslation = isChecked() ? 0 : this.mDefaultTranslation;
        } else {
            this.mCircleTranslation = isChecked() ? this.mDefaultTranslation : 0;
        }
        this.mInnerCircleAlpha = isChecked() ? 0.0f : 1.0f;
        this.mBarColor = isChecked() ? this.mBarCheckedColor : this.mBarUnCheckedColor;
    }

    @Override // android.widget.TextView, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mIsLaidOut = true;
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mIsAttachedToWindow = false;
        this.mIsLaidOut = false;
    }

    @Override // android.widget.CompoundButton, android.widget.TextView, android.view.View
    public void jumpDrawablesToCurrentState() {
        super.jumpDrawablesToCurrentState();
        AnimatorSet animatorSet = this.mToggleAnimator;
        if (animatorSet == null || !animatorSet.isStarted()) {
            return;
        }
        this.mToggleAnimator.end();
    }

    public void setShouldPlaySound(boolean z) {
        this.mShouldPlaySound = z;
    }

    public void disableThemed() {
        this.mIsThemedEnabled = false;
    }

    public void enableThemed() {
        this.mIsThemedEnabled = true;
    }

    public boolean isLoading() {
        return this.mIsLoading;
    }

    public void setLaidOut() {
        this.mIsLaidOut = true;
    }

    public void setLoadingStyle(boolean z) {
        this.mIsLoadingStyle = z;
    }

    public void setCircleTranslation(int i) {
        this.mCircleTranslation = i;
        invalidate();
    }

    public int getCircleTranslation() {
        return this.mCircleTranslation;
    }

    public void setCircleScaleX(float f) {
        this.mCircleScaleX = f;
        invalidate();
    }

    public float getCircleScaleX() {
        return this.mCircleScaleX;
    }

    public void setInnerCircleAlpha(float f) {
        this.mInnerCircleAlpha = f;
        invalidate();
    }

    public float getInnerCircleAlpha() {
        return this.mInnerCircleAlpha;
    }

    public void setBarColor(int i) {
        this.mBarColor = i;
        invalidate();
    }

    public int getBarColor() {
        return this.mBarColor;
    }

    public void setCircleScale(float f) {
        this.mCircleScale = f;
        invalidate();
    }

    @Override // android.widget.TextView, android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
    }

    public float getCircleScale() {
        return this.mCircleScale;
    }

    public void setLoadingScale(float f) {
        this.mLoadingScale = f;
        invalidate();
    }

    public float getLoadingScale() {
        return this.mLoadingScale;
    }

    public void setLoadingAlpha(float f) {
        this.mLoadingAlpha = f;
        invalidate();
    }

    public float getLoadingAlpha() {
        return this.mLoadingAlpha;
    }

    public void setLoadingRotation(float f) {
        this.mLoadingRotation = f;
        invalidate();
    }

    public float getLoadingRotation() {
        return this.mLoadingRotation;
    }

    @Override // android.widget.CompoundButton, android.widget.Button, android.widget.TextView, android.view.View
    public CharSequence getAccessibilityClassName() {
        return Switch.class.getName();
    }

    private boolean isRtlMode() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        if (this.mIsLoadingStyle) {
            accessibilityNodeInfo.setCheckable(false);
            accessibilityNodeInfo.setText(isChecked() ? this.mSwitchOnStr : this.mSwitchOffStr);
        } else {
            accessibilityNodeInfo.setText(isChecked() ? this.mSwitchOnStr : this.mSwitchOffStr);
        }
    }
}
