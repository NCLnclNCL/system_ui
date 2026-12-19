package com.color.support.widget;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.Layout;
import android.text.TextWatcher;
import android.text.method.TransformationMethod;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.CollectionUtil;
import com.color.support.util.ColorChangeTextUtil;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class ErrorEditTextHelper {
    private static final float SELECTION_MASK_ALPHA_MAX = 0.3f;
    private static final Rect tmpRect = new Rect();
    private boolean mAnimating;
    private ColorCutoutDrawable mBoxBackground;
    private ColorStateList mCollapsedTextColor;
    private final ColorCutoutDrawable.ColorCollapseTextHelper mColorCollapseTextHelper;
    private final EditText mEditText;
    private int mErrorColor;
    private Paint mErrorPaint;
    private boolean mErrorState;
    private AnimatorSet mErrorTrueAnimatorSet;
    private ColorStateList mExpandedTextColor;
    private float mHintColorChangeProgress;
    private boolean mIsFocusedAtAnimateBeginning;
    private ArrayList<ColorEditText.OnErrorStateChangedListener> mOnErrorStateChangedListeners;
    private int mOriginalHighlightColor;
    private ColorStateList mOriginalTextColors;
    private float mSelectionMaskAlpha;
    private Paint mSelectionMaskPaint;
    private float mSingleColorEditTextHeight;
    private int mStrokeWidth;
    private float mTextShakeOffset;
    private float mTextWidth;

    ErrorEditTextHelper(@NonNull EditText editText) {
        this.mEditText = editText;
        this.mColorCollapseTextHelper = new ColorCutoutDrawable.ColorCollapseTextHelper(this.mEditText);
        this.mColorCollapseTextHelper.setTextSizeInterpolator(new LinearInterpolator());
        this.mColorCollapseTextHelper.setPositionInterpolator(new LinearInterpolator());
        this.mColorCollapseTextHelper.setCollapsedTextGravity(8388659);
    }

    void init(int i, int i2, int i3, float[] fArr, ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper) {
        this.mOriginalTextColors = this.mEditText.getTextColors();
        this.mOriginalHighlightColor = this.mEditText.getHighlightColor();
        this.mErrorColor = i;
        this.mStrokeWidth = i2;
        if (i3 == 2) {
            this.mColorCollapseTextHelper.setTypefaces(Typeface.create(ColorChangeTextUtil.MEDIUM_FONT, 0));
        }
        this.mColorCollapseTextHelper.setExpandedTextSize(colorCollapseTextHelper.getExpandedTextSize());
        this.mColorCollapseTextHelper.setCollapsedTextGravity(colorCollapseTextHelper.getCollapsedTextGravity());
        this.mColorCollapseTextHelper.setExpandedTextGravity(colorCollapseTextHelper.getExpandedTextGravity());
        this.mBoxBackground = new ColorCutoutDrawable();
        this.mBoxBackground.setCornerRadii(fArr);
        this.mErrorPaint = new Paint();
        this.mErrorPaint.setStrokeWidth(this.mStrokeWidth);
        this.mSelectionMaskPaint = new Paint();
        initAnimator();
        this.mEditText.addTextChangedListener(new TextWatcher() { // from class: com.color.support.widget.ErrorEditTextHelper.1
            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
                if (ErrorEditTextHelper.this.mSingleColorEditTextHeight <= 0.0f) {
                    ErrorEditTextHelper errorEditTextHelper = ErrorEditTextHelper.this;
                    errorEditTextHelper.mSingleColorEditTextHeight = errorEditTextHelper.mEditText.getHeight();
                }
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                ErrorEditTextHelper.this.setErrorState(false, false, false);
                Editable text = ErrorEditTextHelper.this.mEditText.getText();
                int length = text.length();
                ErrorEditTextHelper errorEditTextHelper = ErrorEditTextHelper.this;
                errorEditTextHelper.mTextWidth = errorEditTextHelper.mEditText.getPaint().measureText(text, 0, length);
            }
        });
        setHintInternal(colorCollapseTextHelper);
        updateLabelState(colorCollapseTextHelper);
    }

    void drawCollapseText(Canvas canvas, ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper) {
        this.mColorCollapseTextHelper.setCollapsedTextColor(ColorStateList.valueOf(getGradientColor(this.mCollapsedTextColor.getDefaultColor(), this.mErrorColor, this.mHintColorChangeProgress)));
        this.mColorCollapseTextHelper.setExpandedTextColor(ColorStateList.valueOf(getGradientColor(this.mExpandedTextColor.getDefaultColor(), this.mErrorColor, this.mHintColorChangeProgress)));
        this.mColorCollapseTextHelper.setExpansionFraction(colorCollapseTextHelper.getExpandedFraction());
        this.mColorCollapseTextHelper.draw(canvas);
    }

    void drawModeBackgroundRect(Canvas canvas, GradientDrawable gradientDrawable, int i) {
        this.mBoxBackground.setBounds(gradientDrawable.getBounds());
        if (gradientDrawable instanceof ColorCutoutDrawable) {
            this.mBoxBackground.setCutout(((ColorCutoutDrawable) gradientDrawable).getCutout());
        }
        this.mBoxBackground.setStroke(this.mStrokeWidth, getGradientColor(i, this.mErrorColor, this.mHintColorChangeProgress));
        this.mBoxBackground.draw(canvas);
    }

    void drawModeBackgroundLine(Canvas canvas, int i, int i2, int i3, Paint paint, Paint paint2) {
        this.mErrorPaint.setColor(getGradientColor(paint.getColor(), this.mErrorColor, this.mHintColorChangeProgress));
        float f = i;
        canvas.drawLine(0.0f, f, i2, f, this.mErrorPaint);
        this.mErrorPaint.setColor(getGradientColor(paint2.getColor(), this.mErrorColor, this.mHintColorChangeProgress));
        canvas.drawLine(0.0f, f, i3, f, this.mErrorPaint);
    }

    void onDraw(Canvas canvas) {
        float f;
        float f2;
        if (this.mAnimating && this.mErrorState) {
            int iSave = canvas.save();
            if (!isRtlMode()) {
                canvas.translate(this.mTextShakeOffset, 0.0f);
            } else {
                canvas.translate(-this.mTextShakeOffset, 0.0f);
            }
            int compoundPaddingStart = this.mEditText.getCompoundPaddingStart();
            int compoundPaddingEnd = this.mEditText.getCompoundPaddingEnd();
            int width = this.mEditText.getWidth();
            int i = width - compoundPaddingEnd;
            int i2 = i - compoundPaddingStart;
            float x = i + this.mEditText.getX() + this.mEditText.getScrollX();
            float f3 = i2;
            float scrollX = (this.mTextWidth - this.mEditText.getScrollX()) - f3;
            this.mEditText.getLineBounds(0, tmpRect);
            int iSave2 = canvas.save();
            if (!isRtlMode()) {
                canvas.translate(compoundPaddingStart, tmpRect.top);
            } else {
                canvas.translate(compoundPaddingEnd, tmpRect.top);
            }
            int iSave3 = canvas.save();
            if (this.mEditText.getBottom() == this.mSingleColorEditTextHeight && this.mTextWidth > f3) {
                if (!isRtlMode()) {
                    canvas.translate(-scrollX, 0.0f);
                    canvas.clipRect(this.mEditText.getScrollX(), 0.0f, x, this.mSingleColorEditTextHeight);
                } else {
                    canvas.clipRect(this.mEditText.getScrollX() + i2, 0.0f, this.mEditText.getScrollX(), this.mSingleColorEditTextHeight);
                }
            }
            Layout layout = this.mEditText.getLayout();
            layout.getPaint().setColor(this.mOriginalTextColors.getDefaultColor());
            layout.draw(canvas);
            canvas.restoreToCount(iSave3);
            canvas.restoreToCount(iSave2);
            Layout.Alignment alignment = getAlignment();
            this.mSelectionMaskPaint.setColor(getSelectionMaskColor(this.mSelectionMaskAlpha));
            if ((alignment != Layout.Alignment.ALIGN_NORMAL || isRtlMode()) && (!(alignment == Layout.Alignment.ALIGN_OPPOSITE && isRtlMode()) && (!(alignment == Layout.Alignment.ALIGN_NORMAL && isRtlMode()) && (alignment != Layout.Alignment.ALIGN_OPPOSITE || isRtlMode())))) {
                float f4 = ((compoundPaddingStart + width) - compoundPaddingEnd) / 2.0f;
                float f5 = this.mTextWidth;
                float f6 = f4 - (f5 / 2.0f);
                f = f6;
                f2 = f6 + f5;
            } else {
                f = compoundPaddingStart;
                f2 = f;
            }
            canvas.drawRect(f, tmpRect.top, f2, tmpRect.bottom, this.mSelectionMaskPaint);
            canvas.restoreToCount(iSave);
        }
    }

    private Layout.Alignment getAlignment() {
        switch (this.mEditText.getTextAlignment()) {
            case 1:
                int gravity = this.mEditText.getGravity() & GravityCompat.RELATIVE_HORIZONTAL_GRAVITY_MASK;
                if (gravity == 1) {
                    return Layout.Alignment.ALIGN_CENTER;
                }
                if (gravity == 3) {
                    return isRtlMode() ? Layout.Alignment.ALIGN_OPPOSITE : Layout.Alignment.ALIGN_NORMAL;
                }
                if (gravity == 5) {
                    return isRtlMode() ? Layout.Alignment.ALIGN_NORMAL : Layout.Alignment.ALIGN_OPPOSITE;
                }
                if (gravity == 8388611) {
                    return Layout.Alignment.ALIGN_NORMAL;
                }
                if (gravity == 8388613) {
                    return Layout.Alignment.ALIGN_OPPOSITE;
                }
                return Layout.Alignment.ALIGN_NORMAL;
            case 2:
                return Layout.Alignment.ALIGN_NORMAL;
            case 3:
                return Layout.Alignment.ALIGN_OPPOSITE;
            case 4:
                return Layout.Alignment.ALIGN_CENTER;
            case 5:
                return Layout.Alignment.ALIGN_NORMAL;
            case 6:
                return Layout.Alignment.ALIGN_OPPOSITE;
            default:
                return Layout.Alignment.ALIGN_NORMAL;
        }
    }

    private CharSequence getFullText() {
        if (!isPassword()) {
            return this.mEditText.getText();
        }
        return getMaskChars();
    }

    private boolean isPassword() {
        return (this.mEditText.getInputType() & 128) == 128 || (this.mEditText.getInputType() & 16) == 16;
    }

    private CharSequence getMaskChars() {
        TransformationMethod transformationMethod = this.mEditText.getTransformationMethod();
        if (transformationMethod != null) {
            return transformationMethod.getTransformation(this.mEditText.getText(), this.mEditText);
        }
        return this.mEditText.getText();
    }

    private void initAnimator() {
        float dimension = this.mEditText.getResources().getDimension(R.dimen.color_edit_text_shake_amplitude);
        PathInterpolator pathInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setInterpolator(pathInterpolator);
        valueAnimatorOfFloat.setDuration(217L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ErrorEditTextHelper.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ErrorEditTextHelper.this.mHintColorChangeProgress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            }
        });
        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(0.0f, dimension);
        valueAnimatorOfFloat2.setInterpolator(new ShakeInterpolator());
        valueAnimatorOfFloat2.setDuration(ShakeInterpolator.total);
        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ErrorEditTextHelper.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                if (ErrorEditTextHelper.this.mIsFocusedAtAnimateBeginning) {
                    ErrorEditTextHelper.this.mTextShakeOffset = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                }
                ErrorEditTextHelper.this.mEditText.invalidate();
            }
        });
        ValueAnimator valueAnimatorOfFloat3 = ValueAnimator.ofFloat(0.0f, 0.3f);
        valueAnimatorOfFloat3.setInterpolator(pathInterpolator);
        valueAnimatorOfFloat3.setDuration(133L);
        valueAnimatorOfFloat3.setStartDelay(80L);
        valueAnimatorOfFloat3.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ErrorEditTextHelper.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                if (ErrorEditTextHelper.this.mIsFocusedAtAnimateBeginning) {
                    ErrorEditTextHelper.this.mSelectionMaskAlpha = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                }
            }
        });
        this.mErrorTrueAnimatorSet = new AnimatorSet();
        this.mErrorTrueAnimatorSet.playTogether(valueAnimatorOfFloat, valueAnimatorOfFloat2, valueAnimatorOfFloat3);
        this.mErrorTrueAnimatorSet.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.ErrorEditTextHelper.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ErrorEditTextHelper.this.mEditText.setSelection(ErrorEditTextHelper.this.mEditText.length());
                if (ErrorEditTextHelper.this.mSingleColorEditTextHeight <= 0.0f) {
                    ErrorEditTextHelper errorEditTextHelper = ErrorEditTextHelper.this;
                    errorEditTextHelper.mSingleColorEditTextHeight = errorEditTextHelper.mEditText.getHeight();
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ErrorEditTextHelper.this.setErrorStateEnd(true, true, true);
                ErrorEditTextHelper.this.performOnErrorStateChangeAnimationEnd(true);
            }
        });
    }

    private int getSelectionMaskColor(float f) {
        return Color.argb((int) (f * 255.0f), Color.red(this.mErrorColor), Color.green(this.mErrorColor), Color.blue(this.mErrorColor));
    }

    private int getGradientColor(int i, int i2, float f) {
        if (f <= 0.0f) {
            return i;
        }
        if (f >= 1.0f) {
            return i2;
        }
        float f2 = 1.0f - f;
        int iAlpha = (int) ((Color.alpha(i) * f2) + (Color.alpha(i2) * f));
        int iRed = (int) ((Color.red(i) * f2) + (Color.red(i2) * f));
        int iGreen = (int) ((Color.green(i) * f2) + (Color.green(i2) * f));
        int iBlue = (int) ((Color.blue(i) * f2) + (Color.blue(i2) * f));
        if (iAlpha > 255) {
            iAlpha = 255;
        }
        if (iRed > 255) {
            iRed = 255;
        }
        if (iGreen > 255) {
            iGreen = 255;
        }
        if (iBlue > 255) {
            iBlue = 255;
        }
        return Color.argb(iAlpha, iRed, iGreen, iBlue);
    }

    boolean isErrorState() {
        return this.mErrorState;
    }

    void setErrorState(boolean z) {
        setErrorState(z, true);
    }

    private void setErrorState(boolean z, boolean z2) {
        setErrorState(z, z2, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorState(boolean z, boolean z2, boolean z3) {
        if (this.mErrorState == z) {
            return;
        }
        this.mErrorState = z;
        performOnErrorStateChanged(z);
        if (z2) {
            setErrorStateWithAnimation(z, z3);
        } else {
            setErrorStateWithoutAnimation(z, z3);
        }
    }

    private void setErrorStateWithAnimation(boolean z, boolean z2) {
        if (z) {
            cancelAnimation();
            this.mEditText.setTextColor(0);
            this.mEditText.setHighlightColor(0);
            this.mHintColorChangeProgress = 0.0f;
            this.mTextShakeOffset = 0.0f;
            this.mSelectionMaskAlpha = 0.0f;
            this.mAnimating = true;
            this.mIsFocusedAtAnimateBeginning = this.mEditText.isFocused();
            this.mErrorTrueAnimatorSet.start();
            return;
        }
        cancelAnimation();
        setErrorStateEnd(false, false, z2);
    }

    private void setErrorStateWithoutAnimation(boolean z, boolean z2) {
        if (z) {
            this.mHintColorChangeProgress = 1.0f;
            this.mTextShakeOffset = 0.0f;
            this.mSelectionMaskAlpha = 0.0f;
            setErrorStateEnd(true, false, z2);
            return;
        }
        setErrorStateEnd(false, false, z2);
    }

    private void cancelAnimation() {
        if (this.mErrorTrueAnimatorSet.isStarted()) {
            this.mErrorTrueAnimatorSet.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorStateEnd(boolean z, boolean z2, boolean z3) {
        this.mAnimating = false;
        if (z) {
            if (z2) {
                this.mEditText.setTextColor(this.mOriginalTextColors);
            }
            this.mEditText.setHighlightColor(getSelectionMaskColor(0.3f));
            if (z3) {
                EditText editText = this.mEditText;
                editText.setSelection(0, editText.getText().length());
                return;
            }
            return;
        }
        this.mEditText.setTextColor(this.mOriginalTextColors);
        this.mEditText.setHighlightColor(this.mOriginalHighlightColor);
    }

    private void performOnErrorStateChanged(boolean z) {
        if (this.mOnErrorStateChangedListeners != null) {
            for (int i = 0; i < this.mOnErrorStateChangedListeners.size(); i++) {
                this.mOnErrorStateChangedListeners.get(i).onErrorStateChanged(z);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performOnErrorStateChangeAnimationEnd(boolean z) {
        if (this.mOnErrorStateChangedListeners != null) {
            for (int i = 0; i < this.mOnErrorStateChangedListeners.size(); i++) {
                this.mOnErrorStateChangedListeners.get(i).onErrorStateChangeAnimationEnd(z);
            }
        }
    }

    private boolean isRtlMode() {
        return this.mEditText.getLayoutDirection() == 1;
    }

    void addOnErrorStateChangedListener(ColorEditText.OnErrorStateChangedListener onErrorStateChangedListener) {
        if (this.mOnErrorStateChangedListeners == null) {
            this.mOnErrorStateChangedListeners = new ArrayList<>();
        }
        if (this.mOnErrorStateChangedListeners.contains(onErrorStateChangedListener)) {
            return;
        }
        this.mOnErrorStateChangedListeners.add(onErrorStateChangedListener);
    }

    void removeOnErrorStateChangedListener(@Nullable ColorEditText.OnErrorStateChangedListener onErrorStateChangedListener) {
        ArrayList<ColorEditText.OnErrorStateChangedListener> arrayList = this.mOnErrorStateChangedListeners;
        if (arrayList == null) {
            return;
        }
        arrayList.remove(onErrorStateChangedListener);
    }

    void updateLabelState(ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper) {
        this.mCollapsedTextColor = colorCollapseTextHelper.getCollapsedTextColor();
        this.mExpandedTextColor = colorCollapseTextHelper.getExpandedTextColor();
        this.mColorCollapseTextHelper.setCollapsedTextColor(this.mCollapsedTextColor);
        this.mColorCollapseTextHelper.setExpandedTextColor(this.mExpandedTextColor);
    }

    void setHintInternal(ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper) {
        this.mColorCollapseTextHelper.setText(colorCollapseTextHelper.getText());
    }

    void onLayout(ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper) {
        Rect expandedBounds = colorCollapseTextHelper.getExpandedBounds();
        Rect collapsedBounds = colorCollapseTextHelper.getCollapsedBounds();
        this.mColorCollapseTextHelper.setExpandedBounds(expandedBounds.left, expandedBounds.top, expandedBounds.right, expandedBounds.bottom);
        this.mColorCollapseTextHelper.setCollapsedBounds(collapsedBounds.left, collapsedBounds.top, collapsedBounds.right, collapsedBounds.bottom);
        this.mColorCollapseTextHelper.recalculate();
    }

    void drawableStateChanged(int[] iArr) {
        this.mColorCollapseTextHelper.setState(iArr);
    }

    void setCollapsedTextAppearance(int i, ColorStateList colorStateList) {
        this.mColorCollapseTextHelper.setCollapsedTextAppearance(i, colorStateList);
    }

    private static class ShakeInterpolator implements Interpolator {
        private final Interpolator mBetweenInterpolator;
        private static final float[] offsets = {0.0f, -1.0f, 0.5f, -0.5f, 0.0f};
        private static final int[] durations = {83, 133, 117, 117};
        static final int total = CollectionUtil.sum(durations);
        private static final float[] progresses = new float[durations.length + 1];

        static {
            int i = 0;
            int i2 = 0;
            while (true) {
                int[] iArr = durations;
                if (i >= iArr.length) {
                    return;
                }
                i2 += iArr[i];
                i++;
                progresses[i] = i2 / total;
            }
        }

        private ShakeInterpolator() {
            this.mBetweenInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float f) {
            int i = 1;
            while (true) {
                float[] fArr = progresses;
                if (i >= fArr.length) {
                    return 0.0f;
                }
                if (f <= fArr[i]) {
                    int i2 = i - 1;
                    float interpolation = this.mBetweenInterpolator.getInterpolation((f - fArr[i2]) / (fArr[i] - fArr[i2]));
                    float[] fArr2 = offsets;
                    return (fArr2[i2] * (1.0f - interpolation)) + (fArr2[i] * interpolation);
                }
                i++;
            }
        }
    }
}
