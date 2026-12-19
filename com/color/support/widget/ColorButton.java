package com.color.support.widget;

import android.R;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.util.AttributeSet;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import androidx.appcompat.widget.AppCompatButton;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorRoundRectUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorButton extends AppCompatButton {
    private static final float DEFAULT_RADIUS = 7.0f;
    private static final String HOLDER_BRIGHTNESS = "brightnessHolder";
    private static final String HOLDER_EXPAND = "expandHolder";
    private static final int NORMAL_ANIMATOR_DURATION = 300;
    private static final int PRESS_ANIMATOR_DURATION = 66;
    private static String TAG = "ColorButton";
    private static final float TARGET_BRIGHTNESS = 0.9f;
    private static final int TARGET_EXPAND_OFFSET = 8;
    private boolean mAnimColorEnable;
    private float mCurrentBrightness;
    private int mDisabledColor;
    private int mDrawableColor;
    private int mExpandOffset;
    private final Paint mFillPaint;
    private boolean mHasBrightness;
    private float mMaxBrightness;
    private int mMaxExpandOffset;
    private ValueAnimator mNormalAnimator;
    private int mOffset;
    private Interpolator mPathInterpolator1;
    private Interpolator mPathInterpolator2;
    private ValueAnimator mPressedAnimator;
    private float mRadius;
    private Rect mTmpRect;

    public ColorButton(Context context) {
        this(context, null);
    }

    public ColorButton(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.buttonStyle);
    }

    public ColorButton(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mFillPaint = new Paint(1);
        this.mRadius = 21.0f;
        this.mCurrentBrightness = 1.0f;
        this.mExpandOffset = 0;
        this.mTmpRect = new Rect();
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorButton, i, 0);
        this.mAnimColorEnable = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorButton_animColorEnable, false);
        if (this.mAnimColorEnable) {
            this.mMaxExpandOffset = (int) (((double) (typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.ColorButton_expandOffset, 8) / 2.0f)) + 0.5d);
            this.mMaxBrightness = typedArrayObtainStyledAttributes.getFloat(color.support.v7.appcompat.R.styleable.ColorButton_brightness, 0.9f);
            this.mRadius = typedArrayObtainStyledAttributes.getDimension(color.support.v7.appcompat.R.styleable.ColorButton_drawableRadius, DEFAULT_RADIUS);
            this.mDisabledColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorButton_disabledColor, context.getResources().getColor(color.support.v7.appcompat.R.color.color_btn_drawable_color_disabled));
            this.mDrawableColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorButton_drawableColor, ColorContextUtil.getAttrColor(context, color.support.v7.appcompat.R.attr.colorTintControlNormal, 0));
            startAnimColorMode();
        }
        typedArrayObtainStyledAttributes.recycle();
    }

    private void startAnimColorMode() {
        setBackgroundDrawable(null);
        if (Build.VERSION.SDK_INT >= 21) {
            this.mPathInterpolator1 = new PathInterpolator(0.25f, 0.1f, 0.1f, 1.0f);
            this.mPathInterpolator2 = new PathInterpolator(0.35f, 0.62f, 0.2f, 1.0f);
            this.mOffset = 0;
        } else {
            this.mPathInterpolator1 = new LinearInterpolator();
            this.mPathInterpolator2 = new LinearInterpolator();
            this.mOffset = this.mMaxExpandOffset;
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mAnimColorEnable) {
            int iSave = canvas.save();
            canvas.translate(getScrollX(), getScrollY());
            this.mFillPaint.setColor(getAnimatorColor(this.mDrawableColor));
            Rect rect = this.mTmpRect;
            int i = this.mExpandOffset;
            int i2 = this.mOffset;
            rect.left = (0 - i) + i2;
            rect.top = (0 - i) + i2;
            rect.right = (getWidth() - this.mOffset) + this.mExpandOffset;
            this.mTmpRect.bottom = (getHeight() - this.mOffset) + this.mExpandOffset;
            canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mTmpRect, this.mRadius), this.mFillPaint);
            canvas.restoreToCount(iSave);
        }
        super.onDraw(canvas);
    }

    @Override // androidx.appcompat.widget.AppCompatButton, android.widget.TextView, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (this.mAnimColorEnable) {
            if (isFocused() || isSelected() || isPressed()) {
                animateToPressed();
            } else if (isEnabled()) {
                animateToNormal();
            }
        }
    }

    private void animateToPressed() {
        if (this.mHasBrightness) {
            return;
        }
        cancelAnimator();
        if (this.mPressedAnimator == null) {
            this.mPressedAnimator = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofFloat(HOLDER_BRIGHTNESS, 1.0f, this.mMaxBrightness), PropertyValuesHolder.ofFloat(HOLDER_EXPAND, 0.0f, this.mMaxExpandOffset));
            this.mPressedAnimator.setInterpolator(this.mPathInterpolator1);
            this.mPressedAnimator.setDuration(66L);
            this.mPressedAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorButton.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorButton.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue(ColorButton.HOLDER_BRIGHTNESS)).floatValue();
                    ColorButton.this.mExpandOffset = (int) (((double) ((Float) valueAnimator.getAnimatedValue(ColorButton.HOLDER_EXPAND)).floatValue()) + 0.5d);
                    ColorButton.this.invalidate();
                }
            });
        }
        this.mPressedAnimator.start();
        this.mHasBrightness = true;
    }

    private void animateToNormal() {
        if (this.mHasBrightness) {
            cancelAnimator();
            if (this.mNormalAnimator == null) {
                this.mNormalAnimator = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofFloat(HOLDER_BRIGHTNESS, this.mMaxBrightness, 1.0f), PropertyValuesHolder.ofFloat(HOLDER_EXPAND, this.mMaxExpandOffset, 0.0f));
                this.mNormalAnimator.setInterpolator(this.mPathInterpolator2);
                this.mNormalAnimator.setDuration(300L);
                this.mNormalAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorButton.2
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        ColorButton.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue(ColorButton.HOLDER_BRIGHTNESS)).floatValue();
                        ColorButton.this.mExpandOffset = (int) (((double) ((Float) valueAnimator.getAnimatedValue(ColorButton.HOLDER_EXPAND)).floatValue()) + 0.5d);
                        ColorButton.this.invalidate();
                    }
                });
            }
            this.mNormalAnimator.start();
            this.mHasBrightness = false;
        }
    }

    private void cancelAnimator() {
        ValueAnimator valueAnimator = this.mPressedAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mPressedAnimator.cancel();
        }
        ValueAnimator valueAnimator2 = this.mNormalAnimator;
        if (valueAnimator2 == null || !valueAnimator2.isRunning()) {
            return;
        }
        this.mNormalAnimator.cancel();
    }

    private int getAnimatorColor(int i) {
        if (!isEnabled()) {
            return this.mDisabledColor;
        }
        int iRed = Color.red(i);
        int iGreen = Color.green(i);
        int iBlue = Color.blue(i);
        int iAlpha = Color.alpha(i);
        float f = this.mCurrentBrightness;
        int i2 = (int) (iRed * f);
        int i3 = (int) (iGreen * f);
        int i4 = (int) (iBlue * f);
        if (i2 > 255) {
            i2 = 255;
        }
        if (i3 > 255) {
            i3 = 255;
        }
        if (i4 > 255) {
            i4 = 255;
        }
        return Color.argb(iAlpha, i2, i3, i4);
    }

    public void setAnimColorEnable(boolean z) {
        this.mAnimColorEnable = z;
    }
}
