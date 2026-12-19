package com.color.support.widget;

import android.animation.Animator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ProgressBar;
import androidx.appcompat.widget.ViewUtils;
import androidx.core.view.animation.PathInterpolatorCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorRoundRectUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorInstallLoadProgress extends ColorLoadProgress {
    public static final int LOAD_STYLE_BIG_ROUND = 1;
    public static final int LOAD_STYLE_CIRCLE = 2;
    public static final int LOAD_STYLE_DEFAULT = 0;
    private static final int MAX_ALPHA = 100;
    private static final int TOUCH_END_DURATION = 300;
    private static final float TOUCH_MODE_BRIGHTNESS = 0.9f;
    private static final int TOUCH_START_DURATION = 66;
    private final boolean DEBUG;
    private final String TAG;
    private String mApostrophe;
    private Bitmap mCircleLoadBitmap;
    private Paint mCirclePaint;
    private Bitmap mCirclePauseBitmap;
    private Bitmap mCircleReloadBitmap;
    private int mColorTheme;
    private int mColorThemeSecondary;
    private int mColorWhite;
    private float mCurrentBrightness;
    private int mCurrentCircleRadius;
    private int mCurrentHeight;
    private int mCurrentRoundBorderRadius;
    private int mCurrentWidth;
    private int mDefaultCircleRadius;
    private int mDefaultHeight;
    private ColorStateList mDefaultTextColor;
    private int mDefaultTextSize;
    private int mDefaultWidth;
    private Paint.FontMetricsInt mFmi;
    private Drawable mInstallGiftBg;
    private boolean mIsChangeTextColor;
    private int mLoadStyle;
    private Locale mLocale;
    private Paint mRoundRectPaint;
    private Path mRoundRectPath;
    private int mSpace;
    private int mTextColor;
    private int mTextPadding;
    private TextPaint mTextPaint;
    private String mTextView;
    private float mTouchModeBrightness;
    private int mTouchModeCircleRadius;
    private int mTouchModeHeight;
    private int mTouchModeWidth;
    private int mUserTextColor;
    private int mUserTextSize;

    public ColorInstallLoadProgress(Context context) {
        this(context, null);
    }

    public ColorInstallLoadProgress(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorInstallLoadProgressStyle);
    }

    public ColorInstallLoadProgress(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.TAG = "ColorInstallLoadProgress";
        this.DEBUG = true;
        this.mTextPaint = null;
        this.mUserTextSize = 0;
        this.mTextPadding = 0;
        this.mApostrophe = null;
        this.mFmi = null;
        this.mCurrentRoundBorderRadius = 0;
        this.mRoundRectPaint = null;
        this.mSpace = 0;
        this.mIsChangeTextColor = false;
        this.mTouchModeCircleRadius = 0;
        this.mDefaultCircleRadius = 0;
        this.mCurrentCircleRadius = 0;
        this.mCirclePaint = null;
        this.mInstallGiftBg = null;
        this.mLoadStyle = 0;
        this.mCurrentBrightness = 1.0f;
        this.mUserTextColor = -1;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mLocale = Locale.getDefault();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorLoadProgress, i, 0);
        this.mColorTheme = ColorContextUtil.getAttrColor(context, R.attr.colorTintControlNormal, 0);
        this.mColorThemeSecondary = ColorContextUtil.getAttrColor(context, R.attr.colorTintLightNormal, 0);
        this.mColorWhite = getResources().getColor(R.color.color_install_load_progress_text_color_in_progress);
        Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorLoadProgress_colorDefaultDrawable);
        if (drawable != null) {
            setButtonDrawable(drawable);
        }
        setState(typedArrayObtainStyledAttributes.getInteger(R.styleable.ColorLoadProgress_colorState, 0));
        typedArrayObtainStyledAttributes.recycle();
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_textsize);
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(attributeSet, R.styleable.ColorInstallLoadProgress, i, 0);
        setColorLoadStyle(typedArrayObtainStyledAttributes2.getInteger(R.styleable.ColorInstallLoadProgress_colorStyle, 0));
        this.mInstallGiftBg = typedArrayObtainStyledAttributes2.getDrawable(R.styleable.ColorInstallLoadProgress_colorInstallGiftBg);
        this.mTouchModeHeight = typedArrayObtainStyledAttributes2.getDimensionPixelSize(R.styleable.ColorInstallLoadProgress_colorInstallViewHeight, 0);
        this.mTouchModeWidth = typedArrayObtainStyledAttributes2.getDimensionPixelOffset(R.styleable.ColorInstallLoadProgress_colorInstallViewWidth, 0);
        this.mDefaultHeight = getDefaultSize(this.mTouchModeHeight, 1.5f, false);
        this.mDefaultWidth = getDefaultSize(this.mTouchModeWidth, 1.5f, false);
        this.mCurrentWidth = this.mDefaultWidth;
        this.mCurrentHeight = this.mDefaultHeight;
        this.mTouchModeBrightness = typedArrayObtainStyledAttributes.getFloat(R.styleable.ColorInstallLoadProgress_brightness, 0.9f);
        int i2 = this.mLoadStyle;
        if (i2 != 2) {
            if (i2 == 1) {
                this.mCurrentRoundBorderRadius = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_round_border_radius);
            } else {
                this.mCurrentRoundBorderRadius = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_round_border_radius_small);
                if (!isZhLanguage(this.mLocale)) {
                    int dimensionPixelSize2 = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_width_in_foreign_language);
                    this.mTouchModeWidth += dimensionPixelSize2;
                    this.mDefaultWidth += dimensionPixelSize2;
                    this.mCurrentWidth += dimensionPixelSize2;
                }
            }
            this.mDefaultTextColor = typedArrayObtainStyledAttributes2.getColorStateList(R.styleable.ColorInstallLoadProgress_colorInstallDefaultColor);
            this.mTextPadding = typedArrayObtainStyledAttributes2.getDimensionPixelOffset(R.styleable.ColorInstallLoadProgress_colorInstallPadding, 0);
            this.mTextView = typedArrayObtainStyledAttributes2.getString(R.styleable.ColorInstallLoadProgress_colorInstallTextview);
            this.mDefaultTextSize = typedArrayObtainStyledAttributes2.getDimensionPixelSize(R.styleable.ColorInstallLoadProgress_colorInstallTextsize, dimensionPixelSize);
            this.mDefaultTextSize = (int) ColorChangeTextUtil.getSuitableFontSize(this.mDefaultTextSize, getResources().getConfiguration().fontScale, 2);
            if (this.mApostrophe == null) {
                this.mApostrophe = getResources().getString(R.string.color_internet_label_apostrophe);
            }
        } else {
            this.mCurrentRoundBorderRadius = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_circle_round_border_radius);
        }
        typedArrayObtainStyledAttributes2.recycle();
        setTouchListener();
    }

    @Override // com.color.support.widget.ColorLoadProgress, androidx.appcompat.widget.AppCompatButton, android.widget.TextView, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
    }

    public void setTextId(int i) {
        setText(getResources().getString(i));
    }

    public void setText(String str) {
        if (str.equals(this.mTextView)) {
            return;
        }
        this.mTextView = str;
        invalidate();
    }

    public void setTextSize(int i) {
        if (i != 0) {
            this.mUserTextSize = i;
        }
    }

    @Override // android.widget.TextView
    public void setTextColor(int i) {
        if (i != 0) {
            this.mUserTextColor = i;
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(this.mTouchModeWidth, this.mTouchModeHeight);
        init();
    }

    @Override // android.widget.Button, android.widget.TextView, android.view.View
    public CharSequence getAccessibilityClassName() {
        return ProgressBar.class.getName();
    }

    @Override // androidx.appcompat.widget.AppCompatButton, android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        accessibilityEvent.setItemCount(this.mMax);
        accessibilityEvent.setCurrentItemIndex(this.mProgress);
    }

    @Override // androidx.appcompat.widget.AppCompatButton, android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        String str;
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        if ((this.mState == 0 || this.mState == 3 || this.mState == 2) && (str = this.mTextView) != null) {
            accessibilityNodeInfo.setContentDescription(str);
        }
    }

    public void setColorLoadStyle(int i) {
        if (i == 2) {
            this.mLoadStyle = 2;
            this.mCirclePaint = new Paint(1);
            this.mCirclePaint.setAntiAlias(true);
            this.mCircleLoadBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_load);
            this.mCircleReloadBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_reload);
            this.mCirclePauseBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_pause);
            this.mTouchModeCircleRadius = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_default_circle_radius);
            this.mDefaultCircleRadius = getDefaultSize(this.mTouchModeCircleRadius, 1.5f, true);
            this.mCurrentCircleRadius = this.mDefaultCircleRadius;
            return;
        }
        this.mLoadStyle = i;
        this.mRoundRectPaint = new Paint(1);
    }

    @Override // com.color.support.widget.ColorLoadProgress, android.view.View
    protected void onDetachedFromWindow() {
        if (this.mLoadStyle == 2) {
            Bitmap bitmap = this.mCircleLoadBitmap;
            if (bitmap != null && !bitmap.isRecycled()) {
                this.mCircleLoadBitmap.recycle();
            }
            Bitmap bitmap2 = this.mCirclePauseBitmap;
            if (bitmap2 != null && !bitmap2.isRecycled()) {
                this.mCirclePauseBitmap.recycle();
            }
            Bitmap bitmap3 = this.mCircleReloadBitmap;
            if (bitmap3 != null && !bitmap3.isRecycled()) {
                this.mCircleReloadBitmap.recycle();
            }
        }
        super.onDetachedFromWindow();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mLoadStyle == 2) {
            Bitmap bitmap = this.mCircleLoadBitmap;
            if (bitmap == null || bitmap.isRecycled()) {
                this.mCircleLoadBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_load);
            }
            Bitmap bitmap2 = this.mCircleReloadBitmap;
            if (bitmap2 == null || bitmap2.isRecycled()) {
                this.mCircleReloadBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_reload);
            }
            Bitmap bitmap3 = this.mCirclePauseBitmap;
            if (bitmap3 == null || bitmap3.isRecycled()) {
                this.mCirclePauseBitmap = getBitmapFromVectorDrawable(R.drawable.color_install_load_progress_circle_pause);
            }
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        Locale locale = Locale.getDefault();
        if (this.mLoadStyle != 0 || this.mLocale.getLanguage().equalsIgnoreCase(locale.getLanguage())) {
            return;
        }
        this.mLocale = locale;
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.color_install_download_progress_width_in_foreign_language);
        if (!isZhLanguage(this.mLocale)) {
            this.mTouchModeWidth += dimensionPixelSize;
            this.mDefaultWidth += dimensionPixelSize;
            this.mCurrentWidth += dimensionPixelSize;
        } else {
            this.mTouchModeWidth -= dimensionPixelSize;
            this.mDefaultWidth -= dimensionPixelSize;
            this.mCurrentWidth -= dimensionPixelSize;
        }
        invalidate();
    }

    private void init() {
        if (this.mLoadStyle == 2) {
            return;
        }
        this.mTextPaint = new TextPaint(1);
        this.mTextPaint.setAntiAlias(true);
        int i = this.mUserTextSize;
        if (i == 0) {
            i = this.mDefaultTextSize;
        }
        this.mTextColor = this.mUserTextColor;
        if (this.mTextColor == -1) {
            this.mTextColor = this.mDefaultTextColor.getColorForState(getDrawableState(), ColorContextUtil.getAttrColor(getContext(), R.attr.colorDefaultTextColor, 0));
        }
        this.mTextPaint.setTextSize(i);
        ColorChangeTextUtil.adaptBoldAndMediumFont((Paint) this.mTextPaint, true);
        this.mFmi = this.mTextPaint.getFontMetricsInt();
        isChinese(this.mTextView);
        String displayText = getDisplayText(this.mTextView, this.mDefaultWidth - (this.mTextPadding * 2));
        if (displayText.length() <= 0 || displayText.length() >= this.mTextView.length()) {
            return;
        }
        this.mTextView = isEnglish(getDisplayText(displayText, (this.mDefaultWidth - (this.mTextPadding * 2)) - ((int) this.mTextPaint.measureText(this.mApostrophe)))) + this.mApostrophe;
    }

    private String getDisplayText(String str, int i) {
        int iBreakText = this.mTextPaint.breakText(str, true, i, null);
        return (iBreakText == 0 || iBreakText == str.length()) ? str : str.substring(0, iBreakText - 1);
    }

    private String isEnglish(String str) {
        int iLastIndexOf;
        return (isChinese(str) || (iLastIndexOf = str.lastIndexOf(32)) <= 0) ? str : str.substring(0, iLastIndexOf);
    }

    private static boolean isChinese(String str) {
        int i = 0;
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (Character.toString(str.charAt(i2)).matches("^[一-龥]{1}$")) {
                i++;
            }
        }
        return i > 0;
    }

    private void onDrawBg(Canvas canvas, int i, int i2, int i3, int i4, Drawable drawable) {
        drawable.setBounds(i, i2, i3, i4);
        drawable.draw(canvas);
    }

    private void onDrawRoundRect(Canvas canvas, float f, float f2, float f3, float f4, boolean z, float f5, float f6) {
        canvas.translate(f5, f6);
        RectF rectF = new RectF(f, f2, f3, f4);
        this.mRoundRectPaint.setColor(getCurrentColor(this.mColorTheme));
        if (!z) {
            this.mRoundRectPaint.setColor(getCurrentColor(this.mColorThemeSecondary));
        }
        this.mRoundRectPath = ColorRoundRectUtil.getInstance().getPath(rectF, this.mCurrentRoundBorderRadius);
        canvas.drawPath(this.mRoundRectPath, this.mRoundRectPaint);
        canvas.translate(-f5, -f6);
    }

    private void onDrawCircle(Canvas canvas, float f, float f2, boolean z, Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        this.mCirclePaint.setColor(getCurrentColor(this.mColorTheme));
        if (!z) {
            this.mCirclePaint.setColor(getCurrentColor(this.mColorThemeSecondary));
        }
        int i = this.mCurrentCircleRadius;
        this.mRoundRectPath = ColorRoundRectUtil.getInstance().getPath(new RectF(f - i, f2 - i, f + i, f2 + i), this.mCurrentRoundBorderRadius);
        canvas.drawPath(this.mRoundRectPath, this.mCirclePaint);
        canvas.drawBitmap(bitmap, (this.mTouchModeWidth - bitmap.getWidth()) / 2, (this.mTouchModeHeight - bitmap.getHeight()) / 2, (Paint) null);
        canvas.save();
    }

    private int getBlendColor(int i, int i2, int i3) {
        if (i3 < 0) {
            i3 = 0;
        }
        if (i3 > 100) {
            i3 = 100;
        }
        int i4 = 100 - i3;
        return Color.rgb(((Color.red(i) * i4) + (Color.red(i2) * i3)) / 100, ((Color.green(i) * i4) + (Color.green(i2) * i3)) / 100, ((Color.blue(i) * i4) + (Color.blue(i2) * i3)) / 100);
    }

    private void onDrawText(Canvas canvas, float f, float f2, float f3, float f4) {
        String str = this.mTextView;
        if (str != null) {
            float fMeasureText = this.mTextPaint.measureText(str);
            int i = this.mTextPadding;
            float f5 = i + f + (((f2 - fMeasureText) - (i * 2)) / 2.0f);
            float f6 = ((f3 - (this.mFmi.bottom - this.mFmi.top)) / 2.0f) - this.mFmi.top;
            canvas.drawText(this.mTextView, f5, f6, this.mTextPaint);
            if (this.mIsChangeTextColor) {
                this.mTextPaint.setColor(this.mColorWhite);
                canvas.save();
                if (!ViewUtils.isLayoutRtl(this)) {
                    canvas.clipRect(f4, f, this.mSpace, f3);
                } else {
                    canvas.clipRect(f2 - this.mSpace, f, f2, f3);
                }
                canvas.drawText(this.mTextView, f5, f6, this.mTextPaint);
                canvas.restore();
                this.mIsChangeTextColor = false;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:50:0x018a  */
    /* JADX WARN: Code duplicated, block: B:54:? A[RETURN, SYNTHETIC] */
    @Override // com.color.support.widget.ColorLoadProgress, android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        int i;
        float f;
        int i2;
        super.onDraw(canvas);
        int i3 = this.mTouchModeWidth;
        int i4 = this.mCurrentWidth;
        float f2 = (i3 - i4) / 2.0f;
        int i5 = this.mTouchModeHeight;
        int i6 = this.mCurrentHeight;
        float f3 = (i5 - i6) / 2.0f;
        float f4 = i4;
        float f5 = i6;
        if (this.mState == 3) {
            if (this.mLoadStyle == 2) {
                onDrawCircle(canvas, (float) ((((double) this.mTouchModeWidth) * 1.0d) / 2.0d), (float) ((((double) this.mTouchModeHeight) * 1.0d) / 2.0d), true, this.mCircleReloadBitmap);
                return;
            }
            onDrawRoundRect(canvas, 0.0f, 0.0f, f4, f5, true, f2, f3);
            this.mTextPaint.setColor(this.mColorWhite);
            this.mIsChangeTextColor = false;
            onDrawText(canvas, 0.0f, this.mTouchModeWidth, this.mTouchModeHeight, 0.0f);
            return;
        }
        boolean z = true;
        if (this.mState == 0) {
            int i7 = this.mLoadStyle;
            if (i7 == 2) {
                onDrawCircle(canvas, (float) ((((double) this.mTouchModeWidth) * 1.0d) / 2.0d), (float) ((((double) this.mTouchModeHeight) * 1.0d) / 2.0d), false, this.mCircleLoadBitmap);
            } else if (i7 == 1) {
                onDrawRoundRect(canvas, 0.0f, 0.0f, f4, f5, true, f2, f3);
            } else {
                onDrawRoundRect(canvas, 0.0f, 0.0f, f4, f5, false, f2, f3);
            }
            int i8 = this.mLoadStyle;
            if (i8 == z) {
                this.mTextPaint.setColor(this.mColorWhite);
            } else if (i8 == 0) {
                this.mTextPaint.setColor(this.mColorTheme);
            }
        } else {
            z = true;
        }
        if (this.mState != z) {
            i = 2;
            if (this.mState == 2) {
            }
            if (this.mLoadStyle != 2) {
                onDrawText(canvas, 0.0f, this.mTouchModeWidth, this.mTouchModeHeight, 0.0f);
            }
        }
        i = 2;
        if (this.mLoadStyle == i) {
            if (this.mState == z) {
                onDrawCircle(canvas, (float) ((((double) this.mTouchModeWidth) * 1.0d) / 2.0d), (float) ((((double) this.mTouchModeHeight) * 1.0d) / 2.0d), true, this.mCirclePauseBitmap);
            } else if (this.mState == 2) {
                onDrawCircle(canvas, (float) ((((double) this.mTouchModeWidth) * 1.0d) / 2.0d), (float) ((((double) this.mTouchModeHeight) * 1.0d) / 2.0d), true, this.mCircleReloadBitmap);
            }
        } else {
            if (this.mIsUpdateWithAnimation) {
                f = this.mVisualProgress;
                i2 = this.mMax;
            } else {
                f = this.mProgress;
                i2 = this.mMax;
            }
            this.mSpace = (int) ((f / i2) * this.mTouchModeWidth);
            onDrawRoundRect(canvas, 0.0f, 0.0f, f4, f5, false, f2, f3);
            canvas.save();
            if (!ViewUtils.isLayoutRtl(this)) {
                canvas.clipRect(0.0f, 0.0f, this.mSpace, this.mTouchModeHeight);
            } else {
                canvas.translate(f2, 0.0f);
                canvas.clipRect((f4 - this.mSpace) + f2, 0.0f, f4, this.mTouchModeHeight);
                canvas.translate(-f2, 0.0f);
            }
            if (this.mLoadStyle != 2) {
                onDrawRoundRect(canvas, 0.0f, 0.0f, f4, f5, true, f2, f3);
                canvas.restore();
            }
            this.mIsChangeTextColor = z;
            this.mTextPaint.setColor(this.mColorTheme);
        }
        if (this.mLoadStyle != 2) {
            onDrawText(canvas, 0.0f, this.mTouchModeWidth, this.mTouchModeHeight, 0.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performTouchStartAnim() {
        int i = this.mLoadStyle;
        if (i == 0 || i == 1) {
            ValueAnimator valueAnimatorOfPropertyValuesHolder = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofInt("widthHolder", this.mCurrentWidth, this.mTouchModeWidth), PropertyValuesHolder.ofInt("heightHolder", this.mCurrentHeight, this.mTouchModeHeight), PropertyValuesHolder.ofFloat("brightnessHolder", this.mCurrentBrightness, this.mTouchModeBrightness));
            if (Build.VERSION.SDK_INT > 21) {
                valueAnimatorOfPropertyValuesHolder.setInterpolator(PathInterpolatorCompat.create(0.25f, 0.1f, 0.1f, 1.0f));
            }
            valueAnimatorOfPropertyValuesHolder.setDuration(66L);
            valueAnimatorOfPropertyValuesHolder.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorInstallLoadProgress.this.mCurrentWidth = ((Integer) valueAnimator.getAnimatedValue("widthHolder")).intValue();
                    ColorInstallLoadProgress.this.mCurrentHeight = ((Integer) valueAnimator.getAnimatedValue("heightHolder")).intValue();
                    ColorInstallLoadProgress.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue("brightnessHolder")).floatValue();
                    ColorInstallLoadProgress.this.invalidate();
                }
            });
            valueAnimatorOfPropertyValuesHolder.start();
            return;
        }
        if (i != 2) {
            return;
        }
        ValueAnimator valueAnimatorOfPropertyValuesHolder2 = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofInt("circleRadiusHolder", this.mCurrentCircleRadius, this.mTouchModeCircleRadius), PropertyValuesHolder.ofFloat("circleBrightnessHolder", this.mCurrentBrightness, this.mTouchModeBrightness));
        if (Build.VERSION.SDK_INT > 21) {
            valueAnimatorOfPropertyValuesHolder2.setInterpolator(PathInterpolatorCompat.create(0.25f, 0.1f, 0.1f, 1.0f));
        }
        valueAnimatorOfPropertyValuesHolder2.setDuration(66L);
        valueAnimatorOfPropertyValuesHolder2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorInstallLoadProgress.this.mCurrentCircleRadius = ((Integer) valueAnimator.getAnimatedValue("circleRadiusHolder")).intValue();
                ColorInstallLoadProgress.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue("circleBrightnessHolder")).floatValue();
                ColorInstallLoadProgress.this.invalidate();
            }
        });
        valueAnimatorOfPropertyValuesHolder2.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performTouchEndAnim(final boolean z) {
        int i = this.mLoadStyle;
        if (i == 0 || i == 1) {
            ValueAnimator valueAnimatorOfPropertyValuesHolder = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofInt("widthHolder", this.mCurrentWidth, this.mDefaultWidth), PropertyValuesHolder.ofInt("heightHolder", this.mCurrentHeight, this.mDefaultHeight), PropertyValuesHolder.ofFloat("brightnessHolder", this.mCurrentBrightness, 1.0f));
            if (Build.VERSION.SDK_INT > 21) {
                valueAnimatorOfPropertyValuesHolder.setInterpolator(PathInterpolatorCompat.create(0.25f, 0.1f, 0.25f, 1.0f));
            }
            valueAnimatorOfPropertyValuesHolder.setDuration(300L);
            valueAnimatorOfPropertyValuesHolder.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorInstallLoadProgress.this.mCurrentWidth = ((Integer) valueAnimator.getAnimatedValue("widthHolder")).intValue();
                    ColorInstallLoadProgress.this.mCurrentHeight = ((Integer) valueAnimator.getAnimatedValue("heightHolder")).intValue();
                    ColorInstallLoadProgress.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue("brightnessHolder")).floatValue();
                    ColorInstallLoadProgress.this.invalidate();
                }
            });
            valueAnimatorOfPropertyValuesHolder.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.4
                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationRepeat(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (z) {
                        ColorInstallLoadProgress.super.performClick();
                    }
                }
            });
            valueAnimatorOfPropertyValuesHolder.start();
            return;
        }
        if (i != 2) {
            return;
        }
        ValueAnimator valueAnimatorOfPropertyValuesHolder2 = ValueAnimator.ofPropertyValuesHolder(PropertyValuesHolder.ofInt("circleRadiusHolder", this.mCurrentCircleRadius, this.mDefaultCircleRadius), PropertyValuesHolder.ofFloat("circleBrightnessHolder", this.mCurrentBrightness, 1.0f));
        if (Build.VERSION.SDK_INT > 21) {
            valueAnimatorOfPropertyValuesHolder2.setInterpolator(PathInterpolatorCompat.create(0.25f, 0.1f, 0.25f, 1.0f));
        }
        valueAnimatorOfPropertyValuesHolder2.setDuration(300L);
        valueAnimatorOfPropertyValuesHolder2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorInstallLoadProgress.this.mCurrentCircleRadius = ((Integer) valueAnimator.getAnimatedValue("circleRadiusHolder")).intValue();
                ColorInstallLoadProgress.this.mCurrentBrightness = ((Float) valueAnimator.getAnimatedValue("circleBrightnessHolder")).floatValue();
                ColorInstallLoadProgress.this.invalidate();
            }
        });
        valueAnimatorOfPropertyValuesHolder2.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.6
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (z) {
                    ColorInstallLoadProgress.super.performClick();
                }
            }
        });
        valueAnimatorOfPropertyValuesHolder2.start();
    }

    private int dip2px(Context context, float f) {
        return (int) ((f * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    private int getDefaultSize(int i, float f, boolean z) {
        return i - (z ? dip2px(getContext(), f) : dip2px(getContext(), f) * 2);
    }

    private int getCurrentColor(int i) {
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

    private void setTouchListener() {
        setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.widget.ColorInstallLoadProgress.7
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int action = motionEvent.getAction();
                if (action == 0) {
                    ColorInstallLoadProgress.this.performTouchStartAnim();
                } else if (action == 1) {
                    ColorInstallLoadProgress.this.performTouchEndAnim(true);
                } else if (action == 3) {
                    ColorInstallLoadProgress.this.performTouchEndAnim(false);
                }
                return true;
            }
        });
    }

    private Bitmap getBitmapFromVectorDrawable(int i) {
        Drawable drawable = getContext().getDrawable(i);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private boolean isZhLanguage(Locale locale) {
        return "zh".equalsIgnoreCase(locale.getLanguage());
    }
}
