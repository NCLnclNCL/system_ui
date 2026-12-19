package com.color.support.widget;

import android.R;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Selection;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorDarkModeUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorEditText extends AppCompatEditText {
    private static final int ALPHA_VALUE = 255;
    private static final int BACKGROUND_ANIMATION_DURATION = 250;
    private static final int LABEL_SCALE_ANIMATION_DURATION = 200;
    private static final boolean LOG_DBG = false;
    public static final int MODE_BACKGROUND_LINE = 1;
    public static final int MODE_BACKGROUND_NONE = 0;
    public static final int MODE_BACKGROUND_RECT = 2;
    private static final String TAG = "ColorEditText";
    private ValueAnimator mAnimator;
    private ValueAnimator mAnimator1;
    private ValueAnimator mAnimator2;
    private GradientDrawable mBoxBackground;
    private int mBoxBackgroundMode;
    private float mBoxCornerRadiusBottomEnd;
    private float mBoxCornerRadiusBottomStart;
    private float mBoxCornerRadiusTopEnd;
    private float mBoxCornerRadiusTopStart;
    private int mBoxStrokeColor;
    private final ColorCutoutDrawable.ColorCollapseTextHelper mColorCollapseTextHelper;
    private Context mContext;
    private ColorStateList mDefaultHintTextColor;
    private int mDefaultStrokeColor;
    private boolean mDeletable;
    private String mDeleteButton;
    private int mDeleteIconWidth;
    private Drawable mDeleteNormal;
    private Drawable mDeletePressed;
    private int mDisabledColor;
    private Paint mDisabledPaint;
    private float mDrawXProgress;
    private int mDrawablePadding;
    private int mDrawableSizeRight;
    private ErrorEditTextHelper mErrorStateHelper;
    private int mFocusedAlpha;
    private Paint mFocusedPaint;
    private int mFocusedStrokeColor;
    private ColorStateList mFocusedTextColor;
    private boolean mForceFinishDetach;
    private CharSequence mHint;
    private boolean mHintAnimationEnabled;
    private boolean mHintEnabled;
    private boolean mHintExpanded;
    private boolean mInDrawableStateChanged;
    private boolean mIsProvidingHint;
    private int mLabelCutoutPadding;
    private boolean mLineExpanded;
    private int mLineModePaddingMiddle;
    private int mLineModePaddingTop;
    private Paint mNormalPaint;
    private OppoTextWatcher mOppoTextWatcher;
    private CharSequence mOriginalHint;
    private OnPasswordDeletedListener mPasswordDeleteListener;
    private Interpolator mPathInterpolator1;
    private Interpolator mPathInterpolator2;
    private boolean mQuickDelete;
    private int mRectModePaddingTop;
    private boolean mShouldHandleDelete;
    private int mStrokeWidth;
    private int mStrokeWidthFocused;
    private OnTextDeletedListener mTextDeleteListener;
    private RectF mTmpRectF;
    private AccessibilityTouchHelper mTouchHelper;

    public interface OnErrorStateChangedListener {
        void onErrorStateChangeAnimationEnd(boolean z);

        void onErrorStateChanged(boolean z);
    }

    public interface OnPasswordDeletedListener {
        boolean onPasswordDeleted();
    }

    public interface OnTextDeletedListener {
        boolean onTextDeleted();
    }

    public ColorEditText(Context context) {
        this(context, null);
    }

    public ColorEditText(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.editTextStyle);
    }

    @SuppressLint({"WrongConstant"})
    public ColorEditText(Context context, AttributeSet attributeSet, int i) {
        int intrinsicHeight;
        super(context, attributeSet, i);
        this.mColorCollapseTextHelper = new ColorCutoutDrawable.ColorCollapseTextHelper(this);
        this.mShouldHandleDelete = false;
        this.mQuickDelete = false;
        this.mDeletable = false;
        this.mTextDeleteListener = null;
        this.mPasswordDeleteListener = null;
        this.mForceFinishDetach = false;
        this.mDeleteButton = null;
        this.mOppoTextWatcher = null;
        this.mStrokeWidth = 3;
        this.mTmpRectF = new RectF();
        this.mContext = context;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorEditText, 0, 0);
        boolean z = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorEditText_quickDelete, false);
        int color2 = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorEditText_colorEditTextErrorColor, getResources().getColor(color.support.v7.appcompat.R.color.color_error_color_default));
        typedArrayObtainStyledAttributes.recycle();
        setFastDeletable(z);
        this.mDeleteNormal = getResources().getDrawable(color.support.v7.appcompat.R.drawable.color_edit_text_delete_icon_normal);
        this.mDeletePressed = getResources().getDrawable(color.support.v7.appcompat.R.drawable.color_edit_text_delete_icon_pressed);
        Drawable drawable = this.mDeleteNormal;
        if (drawable != null) {
            this.mDeleteIconWidth = drawable.getIntrinsicWidth();
            intrinsicHeight = this.mDeleteNormal.getIntrinsicHeight();
            this.mDeleteNormal.setBounds(0, 0, this.mDeleteIconWidth, intrinsicHeight);
        } else {
            intrinsicHeight = 0;
        }
        Drawable drawable2 = this.mDeletePressed;
        if (drawable2 != null) {
            drawable2.setBounds(0, 0, this.mDeleteIconWidth, intrinsicHeight);
        }
        this.mTouchHelper = new AccessibilityTouchHelper(this);
        ViewCompat.setAccessibilityDelegate(this, this.mTouchHelper);
        ViewCompat.setImportantForAccessibility(this, 1);
        this.mDeleteButton = this.mContext.getString(color.support.v7.appcompat.R.string.color_slide_delete);
        this.mTouchHelper.invalidateRoot();
        this.mErrorStateHelper = new ErrorEditTextHelper(this);
        initHintMode(context, attributeSet, i);
        this.mErrorStateHelper.init(color2, this.mStrokeWidth, this.mBoxBackgroundMode, getCornerRadiiAsArray(), this.mColorCollapseTextHelper);
    }

    private void initHintMode(Context context, AttributeSet attributeSet, int i) {
        this.mColorCollapseTextHelper.setTextSizeInterpolator(new LinearInterpolator());
        this.mColorCollapseTextHelper.setPositionInterpolator(new LinearInterpolator());
        this.mColorCollapseTextHelper.setCollapsedTextGravity(8388659);
        if (Build.VERSION.SDK_INT >= 21) {
            this.mPathInterpolator1 = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
            this.mPathInterpolator2 = new PathInterpolator(0.0f, 0.0f, 0.1f, 1.0f);
        } else {
            this.mPathInterpolator1 = new LinearInterpolator();
            this.mPathInterpolator2 = new LinearInterpolator();
        }
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorEditText, i, color.support.v7.appcompat.R.style.Widget_ColorSupport_EditText_HintAnim_Line);
        this.mHintEnabled = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorEditText_colorHintEnabled, false);
        if (Build.VERSION.SDK_INT < 23) {
            this.mHintEnabled = false;
            setPadding(0, 0, 0, 0);
            return;
        }
        setTopHint(typedArrayObtainStyledAttributes.getText(color.support.v7.appcompat.R.styleable.ColorEditText_android_hint));
        if (this.mHintEnabled) {
            this.mHintAnimationEnabled = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorEditText_colorHintAnimationEnabled, true);
        }
        this.mRectModePaddingTop = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.ColorEditText_rectModePaddingTop, 0);
        float dimension = typedArrayObtainStyledAttributes.getDimension(color.support.v7.appcompat.R.styleable.ColorEditText_cornerRadius, 0.0f);
        this.mBoxCornerRadiusTopStart = dimension;
        this.mBoxCornerRadiusTopEnd = dimension;
        this.mBoxCornerRadiusBottomEnd = dimension;
        this.mBoxCornerRadiusBottomStart = dimension;
        this.mFocusedStrokeColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorEditText_colorStrokeColor, ColorContextUtil.getAttrColor(context, color.support.v7.appcompat.R.attr.colorPrimaryColor, 0));
        this.mStrokeWidth = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.ColorEditText_colorStrokeWidth, 0);
        this.mStrokeWidthFocused = this.mStrokeWidth;
        if (this.mHintEnabled) {
            this.mLabelCutoutPadding = context.getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_textinput_label_cutout_padding);
            this.mLineModePaddingTop = context.getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_textinput_line_padding_top);
            this.mLineModePaddingMiddle = context.getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_textinput_line_padding_middle);
        }
        int i2 = typedArrayObtainStyledAttributes.getInt(color.support.v7.appcompat.R.styleable.ColorEditText_colorBackgroundMode, 0);
        setBoxBackgroundMode(i2);
        if (this.mBoxBackgroundMode != 0) {
            setBackgroundDrawable(null);
        }
        if (typedArrayObtainStyledAttributes.hasValue(color.support.v7.appcompat.R.styleable.ColorEditText_android_textColorHint)) {
            ColorStateList colorStateList = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.ColorEditText_android_textColorHint);
            this.mFocusedTextColor = colorStateList;
            this.mDefaultHintTextColor = colorStateList;
        }
        this.mDefaultStrokeColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorEditText_colorDefaultStrokeColor, getResources().getColor(color.support.v7.appcompat.R.color.color_textinput_stroke_color_default));
        this.mDisabledColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorEditText_colorDisabledStrokeColor, getResources().getColor(color.support.v7.appcompat.R.color.color_textinput_stroke_color_disabled));
        setCollapsedTextAppearance(typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorEditText_collapsedTextSize, 0), typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.ColorEditText_colorStrokeColor));
        if (i2 == 2) {
            this.mColorCollapseTextHelper.setTypefaces(Typeface.create(ColorChangeTextUtil.MEDIUM_FONT, 0));
        }
        typedArrayObtainStyledAttributes.recycle();
        this.mNormalPaint = new Paint();
        this.mNormalPaint.setColor(this.mDefaultStrokeColor);
        this.mNormalPaint.setStrokeWidth(this.mStrokeWidth);
        this.mDisabledPaint = new Paint();
        this.mDisabledPaint.setColor(this.mDisabledColor);
        this.mDisabledPaint.setStrokeWidth(this.mStrokeWidth);
        this.mFocusedPaint = new Paint();
        this.mFocusedPaint.setColor(this.mFocusedStrokeColor);
        this.mFocusedPaint.setStrokeWidth(this.mStrokeWidth);
        setEditText();
    }

    public boolean isFastDeletable() {
        return this.mQuickDelete;
    }

    public void setFastDeletable(boolean z) {
        if (this.mQuickDelete != z) {
            this.mQuickDelete = z;
            if (this.mQuickDelete) {
                if (this.mOppoTextWatcher == null) {
                    this.mOppoTextWatcher = new OppoTextWatcher();
                    addTextChangedListener(this.mOppoTextWatcher);
                }
                this.mDrawablePadding = this.mContext.getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_edit_text_drawable_padding);
                setCompoundDrawablePadding(this.mDrawablePadding);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeletableStatus(boolean z) {
        if (TextUtils.isEmpty(getText().toString())) {
            if (isGravityCenterHorizontal()) {
                setPaddingRelative(0, getPaddingTop(), getPaddingEnd(), getPaddingBottom());
            }
            setCompoundDrawables(null, null, null, null);
            this.mDeletable = false;
            return;
        }
        if (z) {
            if (this.mDeleteNormal == null || this.mDeletable) {
                return;
            }
            if (isGravityCenterHorizontal()) {
                setPaddingRelative(this.mDeleteIconWidth + this.mDrawablePadding, getPaddingTop(), getPaddingEnd(), getPaddingBottom());
            }
            setCompoundDrawables(null, null, this.mDeleteNormal, null);
            this.mDeletable = true;
            return;
        }
        if (this.mDeletable) {
            if (isGravityCenterHorizontal()) {
                setPaddingRelative(0, getPaddingTop(), getPaddingEnd(), getPaddingBottom());
            }
            setCompoundDrawables(null, null, null, null);
            this.mDeletable = false;
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onFocusChanged(boolean z, int i, Rect rect) {
        super.onFocusChanged(z, i, rect);
        if (this.mQuickDelete) {
            updateDeletableStatus(z);
        }
    }

    public void setOnTextDeletedListener(OnTextDeletedListener onTextDeletedListener) {
        this.mTextDeleteListener = onTextDeletedListener;
    }

    public void setTextDeletedListener(OnPasswordDeletedListener onPasswordDeletedListener) {
        this.mPasswordDeleteListener = onPasswordDeletedListener;
    }

    /* JADX WARN: Code duplicated, block: B:18:0x006b  */
    /* JADX WARN: Code duplicated, block: B:19:0x006d  */
    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        boolean z;
        Drawable drawable;
        Drawable drawable2;
        int compoundPaddingLeft;
        if (this.mQuickDelete && !TextUtils.isEmpty(getText()) && hasFocus()) {
            int right = ((getRight() - getLeft()) - getPaddingRight()) - this.mDrawableSizeRight;
            if (getWidth() < this.mDrawableSizeRight + getPaddingRight() + getPaddingLeft()) {
                return false;
            }
            int x = (int) motionEvent.getX();
            int y = (int) motionEvent.getY();
            if (isRtlMode()) {
                if (isGravityCenterHorizontal()) {
                    compoundPaddingLeft = (getCompoundPaddingLeft() - getPaddingRight()) + this.mDeleteIconWidth + this.mDrawablePadding;
                } else {
                    compoundPaddingLeft = getCompoundPaddingLeft() - getPaddingRight();
                }
                if (x < compoundPaddingLeft) {
                    z = true;
                } else {
                    z = false;
                }
            } else if (x > right) {
                z = true;
            } else {
                z = false;
            }
            int action = motionEvent.getAction();
            if (action != 0) {
                if (action != 1) {
                    if (action != 2) {
                        if ((action == 3 || action == 4) && (drawable2 = this.mDeleteNormal) != null) {
                            setCompoundDrawables(null, null, drawable2, null);
                        }
                    } else if ((!z || y < 0 || y > getHeight()) && (drawable = this.mDeleteNormal) != null) {
                        setCompoundDrawables(null, null, drawable, null);
                    }
                } else if (z && this.mDeletable && this.mShouldHandleDelete) {
                    Drawable drawable3 = this.mDeleteNormal;
                    if (drawable3 != null) {
                        setCompoundDrawables(null, null, drawable3, null);
                    }
                    OnTextDeletedListener onTextDeletedListener = this.mTextDeleteListener;
                    if (onTextDeletedListener == null || !onTextDeletedListener.onTextDeleted()) {
                        onFastDelete();
                        this.mShouldHandleDelete = false;
                        return true;
                    }
                }
            } else if (z && this.mDeletable) {
                this.mShouldHandleDelete = true;
                Drawable drawable4 = this.mDeletePressed;
                if (drawable4 != null) {
                    setCompoundDrawables(null, null, drawable4, null);
                }
                return true;
            }
        }
        return super.onTouchEvent(motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFastDelete() {
        Editable text = getText();
        text.delete(0, text.length());
        setText("");
    }

    private boolean isEmpty(String str) {
        if (str == null) {
            return false;
        }
        return TextUtils.isEmpty(str);
    }

    @Override // android.widget.TextView
    public void setCompoundDrawables(Drawable drawable, Drawable drawable2, Drawable drawable3, Drawable drawable4) {
        setCompoundDrawablesRelative(drawable, drawable2, drawable3, drawable4);
        if (drawable3 != null) {
            this.mDrawableSizeRight = drawable3.getBounds().width();
        } else {
            this.mDrawableSizeRight = 0;
        }
    }

    @Override // android.widget.TextView, android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (this.mQuickDelete && i == 67) {
            super.onKeyDown(i, keyEvent);
            OnPasswordDeletedListener onPasswordDeletedListener = this.mPasswordDeleteListener;
            if (onPasswordDeletedListener == null) {
                return true;
            }
            onPasswordDeletedListener.onPasswordDeleted();
            return true;
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // android.widget.EditText, android.widget.TextView
    public void setText(CharSequence charSequence, TextView.BufferType bufferType) {
        super.setText(charSequence, bufferType);
        Selection.setSelection(getText(), length());
    }

    public void forceFinishDetach() {
        this.mForceFinishDetach = true;
    }

    @Override // android.view.View
    public void dispatchStartTemporaryDetach() {
        super.dispatchStartTemporaryDetach();
        if (this.mForceFinishDetach) {
            onStartTemporaryDetach();
        }
    }

    public boolean isDeleteButtonExist() {
        return this.mQuickDelete && !isEmpty(getText().toString()) && hasFocus();
    }

    @Override // android.view.View
    public boolean dispatchHoverEvent(MotionEvent motionEvent) {
        AccessibilityTouchHelper accessibilityTouchHelper;
        if (isDeleteButtonExist() && (accessibilityTouchHelper = this.mTouchHelper) != null && accessibilityTouchHelper.dispatchHoverEvent(motionEvent)) {
            return true;
        }
        return super.dispatchHoverEvent(motionEvent);
    }

    public int getDeleteButtonLeft() {
        Drawable drawable = this.mDeleteNormal;
        return ((getRight() - getLeft()) - getPaddingRight()) - (drawable != null ? drawable.getIntrinsicWidth() : 0);
    }

    private Drawable getBoxBackground() {
        int i = this.mBoxBackgroundMode;
        if (i == 1 || i == 2) {
            return this.mBoxBackground;
        }
        return null;
    }

    public void setBoxBackgroundMode(int i) {
        if (i == this.mBoxBackgroundMode) {
            return;
        }
        this.mBoxBackgroundMode = i;
        onApplyBoxBackgroundMode();
    }

    private void onApplyBoxBackgroundMode() {
        assignBoxBackgroundByMode();
        updateTextInputBoxBounds();
    }

    private void updateModePadding() {
        ViewCompat.setPaddingRelative(this, isRtlMode() ? getPaddingRight() : getPaddingLeft(), getModePaddingTop(), isRtlMode() ? getPaddingLeft() : getPaddingRight(), getPaddingBottom());
    }

    private int getModePaddingTop() {
        int hintHeight;
        int collapsedTextHeight;
        int i = this.mBoxBackgroundMode;
        if (i == 1) {
            hintHeight = this.mLineModePaddingTop + ((int) this.mColorCollapseTextHelper.getHintHeight());
            collapsedTextHeight = this.mLineModePaddingMiddle;
        } else {
            if (i != 2) {
                return 0;
            }
            hintHeight = this.mRectModePaddingTop;
            collapsedTextHeight = (int) (this.mColorCollapseTextHelper.getCollapsedTextHeight() / 2.0f);
        }
        return hintHeight + collapsedTextHeight;
    }

    private void assignBoxBackgroundByMode() {
        int i = this.mBoxBackgroundMode;
        if (i == 0) {
            this.mBoxBackground = null;
            return;
        }
        if (i == 2 && this.mHintEnabled && !(this.mBoxBackground instanceof ColorCutoutDrawable)) {
            this.mBoxBackground = new ColorCutoutDrawable();
        } else if (this.mBoxBackground == null) {
            this.mBoxBackground = new GradientDrawable();
        }
    }

    public int getBoxStrokeColor() {
        return this.mFocusedStrokeColor;
    }

    public void setBoxStrokeColor(int i) {
        if (this.mFocusedStrokeColor != i) {
            this.mFocusedStrokeColor = i;
            updateTextInputBoxState();
        }
    }

    private float[] getCornerRadiiAsArray() {
        float f = this.mBoxCornerRadiusTopEnd;
        float f2 = this.mBoxCornerRadiusTopStart;
        float f3 = this.mBoxCornerRadiusBottomStart;
        float f4 = this.mBoxCornerRadiusBottomEnd;
        return new float[]{f, f, f2, f2, f3, f3, f4, f4};
    }

    private void setEditText() {
        onApplyBoxBackgroundMode();
        this.mColorCollapseTextHelper.setExpandedTextSize(getTextSize());
        int gravity = getGravity();
        this.mColorCollapseTextHelper.setCollapsedTextGravity((gravity & (-113)) | 48);
        this.mColorCollapseTextHelper.setExpandedTextGravity(gravity);
        if (this.mDefaultHintTextColor == null) {
            this.mDefaultHintTextColor = getHintTextColors();
        }
        setHint((CharSequence) null);
        if (TextUtils.isEmpty(this.mHint)) {
            this.mOriginalHint = getHint();
            setTopHint(this.mOriginalHint);
            setHint((CharSequence) null);
        }
        this.mIsProvidingHint = true;
        updateLabelState(false, true);
        if (this.mHintEnabled) {
            updateModePadding();
        }
    }

    public void updateLabelState(boolean z) {
        updateLabelState(z, false);
    }

    private void updateLabelState(boolean z, boolean z2) {
        ColorStateList colorStateList;
        boolean zIsEnabled = isEnabled();
        boolean z3 = !TextUtils.isEmpty(getText());
        ColorStateList colorStateList2 = this.mDefaultHintTextColor;
        if (colorStateList2 != null) {
            this.mColorCollapseTextHelper.setCollapsedTextColor(colorStateList2);
            this.mColorCollapseTextHelper.setExpandedTextColor(this.mDefaultHintTextColor);
        }
        if (!zIsEnabled) {
            this.mColorCollapseTextHelper.setCollapsedTextColor(ColorStateList.valueOf(this.mDisabledColor));
            this.mColorCollapseTextHelper.setExpandedTextColor(ColorStateList.valueOf(this.mDisabledColor));
        } else if (hasFocus() && (colorStateList = this.mFocusedTextColor) != null) {
            this.mColorCollapseTextHelper.setCollapsedTextColor(colorStateList);
        }
        if (z3 || (isEnabled() && hasFocus())) {
            if (z2 || this.mHintExpanded) {
                collapseHint(z);
            }
        } else if (z2 || !this.mHintExpanded) {
            expandHint(z);
        }
        ErrorEditTextHelper errorEditTextHelper = this.mErrorStateHelper;
        if (errorEditTextHelper != null) {
            errorEditTextHelper.updateLabelState(this.mColorCollapseTextHelper);
        }
    }

    public void setTopHint(CharSequence charSequence) {
        if (Build.VERSION.SDK_INT >= 23) {
            setHintInternal(charSequence);
        }
    }

    private void setHintInternal(CharSequence charSequence) {
        if (TextUtils.equals(charSequence, this.mHint)) {
            return;
        }
        this.mHint = charSequence;
        this.mColorCollapseTextHelper.setText(charSequence);
        if (!this.mHintExpanded) {
            openCutout();
        }
        ErrorEditTextHelper errorEditTextHelper = this.mErrorStateHelper;
        if (errorEditTextHelper != null) {
            errorEditTextHelper.setHintInternal(this.mColorCollapseTextHelper);
        }
    }

    @Override // android.widget.TextView
    public CharSequence getHint() {
        if (this.mHintEnabled) {
            return this.mHint;
        }
        return null;
    }

    public boolean isHintEnabled() {
        return this.mHintEnabled;
    }

    public void setHintEnabled(boolean z) {
        if (z != this.mHintEnabled) {
            this.mHintEnabled = z;
            if (!this.mHintEnabled) {
                this.mIsProvidingHint = false;
                if (!TextUtils.isEmpty(this.mHint) && TextUtils.isEmpty(getHint())) {
                    setHint(this.mHint);
                }
                setHintInternal(null);
                return;
            }
            CharSequence hint = getHint();
            if (!TextUtils.isEmpty(hint)) {
                if (TextUtils.isEmpty(this.mHint)) {
                    setTopHint(hint);
                }
                setHint((CharSequence) null);
            }
            this.mIsProvidingHint = true;
        }
    }

    public boolean isProvidingHint() {
        return this.mIsProvidingHint;
    }

    public void setCollapsedTextAppearance(int i, ColorStateList colorStateList) {
        this.mColorCollapseTextHelper.setCollapsedTextAppearance(i, colorStateList);
        this.mFocusedTextColor = this.mColorCollapseTextHelper.getCollapsedTextColor();
        updateLabelState(false);
        this.mErrorStateHelper.setCollapsedTextAppearance(i, colorStateList);
    }

    private void updateTextInputBoxBounds() {
        if (this.mBoxBackgroundMode == 0 || this.mBoxBackground == null || getRight() == 0) {
            return;
        }
        this.mBoxBackground.setBounds(0, getBoundsTop(), getWidth(), getHeight());
        applyBoxAttributes();
    }

    private int getBoundsTop() {
        int i = this.mBoxBackgroundMode;
        if (i == 1) {
            return this.mLineModePaddingTop;
        }
        if (i != 2) {
            return 0;
        }
        return (int) (this.mColorCollapseTextHelper.getCollapsedTextHeight() / 2.0f);
    }

    public int getLabelMarginTop() {
        if (this.mHintEnabled) {
            return (int) (this.mColorCollapseTextHelper.getCollapsedTextHeight() / 2.0f);
        }
        return 0;
    }

    public Rect getBackgroundRect() {
        int i = this.mBoxBackgroundMode;
        if (i == 1 || i == 2) {
            return getBoxBackground().getBounds();
        }
        return null;
    }

    private int calculateCollapsedTextTopBounds() {
        int i = this.mBoxBackgroundMode;
        if (i == 1) {
            return getBoxBackground().getBounds().top;
        }
        if (i == 2) {
            return getBoxBackground().getBounds().top - getLabelMarginTop();
        }
        return getPaddingTop();
    }

    private void setBoxAttributes() {
        int i = this.mBoxBackgroundMode;
        if (i == 1) {
            this.mStrokeWidth = 0;
        } else if (i == 2 && this.mFocusedStrokeColor == 0) {
            this.mFocusedStrokeColor = this.mFocusedTextColor.getColorForState(getDrawableState(), this.mFocusedTextColor.getDefaultColor());
        }
    }

    private void applyBoxAttributes() {
        int i;
        if (this.mBoxBackground == null) {
            return;
        }
        setBoxAttributes();
        int i2 = this.mStrokeWidth;
        if (i2 > -1 && (i = this.mBoxStrokeColor) != 0) {
            this.mBoxBackground.setStroke(i2, i);
        }
        this.mBoxBackground.setCornerRadii(getCornerRadiiAsArray());
        invalidate();
    }

    public boolean ismHintAnimationEnabled() {
        return this.mHintAnimationEnabled;
    }

    public void setmHintAnimationEnabled(boolean z) {
        this.mHintAnimationEnabled = z;
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= 23) {
            int iSave = canvas.save();
            canvas.translate(getScrollX(), getScrollY());
            if (this.mHintEnabled || getText().length() == 0) {
                if (!this.mErrorStateHelper.isErrorState()) {
                    this.mColorCollapseTextHelper.draw(canvas);
                } else {
                    this.mErrorStateHelper.drawCollapseText(canvas, this.mColorCollapseTextHelper);
                }
            }
            if (this.mBoxBackground != null && this.mBoxBackgroundMode == 2) {
                if (getScrollX() != 0) {
                    updateTextInputBoxBounds();
                }
                if (!this.mErrorStateHelper.isErrorState()) {
                    this.mBoxBackground.draw(canvas);
                } else {
                    this.mErrorStateHelper.drawModeBackgroundRect(canvas, this.mBoxBackground, this.mBoxStrokeColor);
                }
            }
            if (this.mBoxBackgroundMode == 1) {
                int height = getHeight() - ((int) ((((double) this.mStrokeWidthFocused) / 2.0d) + 0.5d));
                this.mFocusedPaint.setAlpha(this.mFocusedAlpha);
                if (!isEnabled()) {
                    float f = height;
                    canvas.drawLine(0.0f, f, getWidth(), f, this.mDisabledPaint);
                } else if (!this.mErrorStateHelper.isErrorState()) {
                    float f2 = height;
                    canvas.drawLine(0.0f, f2, getWidth(), f2, this.mNormalPaint);
                    canvas.drawLine(0.0f, f2, this.mDrawXProgress * getWidth(), f2, this.mFocusedPaint);
                } else {
                    this.mErrorStateHelper.drawModeBackgroundLine(canvas, height, getWidth(), (int) (this.mDrawXProgress * getWidth()), this.mNormalPaint, this.mFocusedPaint);
                }
            }
            canvas.restoreToCount(iSave);
        }
        super.draw(canvas);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        this.mErrorStateHelper.onDraw(canvas);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (Build.VERSION.SDK_INT >= 23) {
            if (this.mBoxBackground != null) {
                updateTextInputBoxBounds();
            }
            if (this.mHintEnabled) {
                updateModePadding();
            }
            int compoundPaddingLeft = getCompoundPaddingLeft();
            int width = getWidth() - getCompoundPaddingRight();
            int iCalculateCollapsedTextTopBounds = calculateCollapsedTextTopBounds();
            this.mColorCollapseTextHelper.setExpandedBounds(compoundPaddingLeft, getCompoundPaddingTop(), width, getHeight() - getCompoundPaddingBottom());
            this.mColorCollapseTextHelper.setCollapsedBounds(compoundPaddingLeft, iCalculateCollapsedTextTopBounds, width, getHeight() - getCompoundPaddingBottom());
            this.mColorCollapseTextHelper.recalculate();
            if (cutoutEnabled() && !this.mHintExpanded) {
                openCutout();
            }
            this.mErrorStateHelper.onLayout(this.mColorCollapseTextHelper);
        }
    }

    private void collapseHint(boolean z) {
        ValueAnimator valueAnimator = this.mAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mAnimator.cancel();
        }
        if (z && this.mHintAnimationEnabled) {
            animateToExpansionFraction(1.0f);
        } else {
            this.mColorCollapseTextHelper.setExpansionFraction(1.0f);
        }
        this.mHintExpanded = false;
        if (cutoutEnabled()) {
            openCutout();
        }
    }

    private boolean cutoutEnabled() {
        return Build.VERSION.SDK_INT >= 23 && this.mHintEnabled && !TextUtils.isEmpty(this.mHint) && (this.mBoxBackground instanceof ColorCutoutDrawable);
    }

    private void openCutout() {
        if (cutoutEnabled()) {
            RectF rectF = this.mTmpRectF;
            this.mColorCollapseTextHelper.getCollapsedTextActualBounds(rectF);
            applyCutoutPadding(rectF);
            ((ColorCutoutDrawable) this.mBoxBackground).setCutout(rectF);
        }
    }

    private void closeCutout() {
        if (cutoutEnabled()) {
            ((ColorCutoutDrawable) this.mBoxBackground).removeCutout();
        }
    }

    private void applyCutoutPadding(RectF rectF) {
        rectF.left -= this.mLabelCutoutPadding;
        rectF.top -= this.mLabelCutoutPadding;
        rectF.right += this.mLabelCutoutPadding;
        rectF.bottom += this.mLabelCutoutPadding;
    }

    public boolean cutoutIsOpen() {
        return cutoutEnabled() && ((ColorCutoutDrawable) this.mBoxBackground).hasCutout();
    }

    /* JADX WARN: Code duplicated, block: B:23:0x004b  */
    @Override // androidx.appcompat.widget.AppCompatEditText, android.widget.TextView, android.view.View
    protected void drawableStateChanged() {
        boolean state;
        if (Build.VERSION.SDK_INT < 23) {
            super.drawableStateChanged();
            return;
        }
        if (this.mInDrawableStateChanged) {
            return;
        }
        this.mInDrawableStateChanged = true;
        super.drawableStateChanged();
        int[] drawableState = getDrawableState();
        if (this.mHintEnabled) {
            updateLabelState(ViewCompat.isLaidOut(this) && isEnabled());
        }
        updateLineModeBackground();
        if (this.mHintEnabled) {
            updateTextInputBoxBounds();
            updateTextInputBoxState();
            ColorCutoutDrawable.ColorCollapseTextHelper colorCollapseTextHelper = this.mColorCollapseTextHelper;
            if (colorCollapseTextHelper != null) {
                state = colorCollapseTextHelper.setState(drawableState) | false;
                this.mErrorStateHelper.drawableStateChanged(drawableState);
            } else {
                state = false;
            }
        } else {
            state = false;
        }
        if (state) {
            invalidate();
        }
        this.mInDrawableStateChanged = false;
    }

    private void updateLineModeBackground() {
        if (this.mBoxBackgroundMode != 1) {
            return;
        }
        if (isEnabled()) {
            if (hasFocus()) {
                if (this.mLineExpanded) {
                    return;
                }
                animateToShowBackground();
                return;
            } else {
                if (this.mLineExpanded) {
                    animateToHideBackground();
                    return;
                }
                return;
            }
        }
        this.mDrawXProgress = 0.0f;
    }

    private void updateTextInputBoxState() {
        int i;
        if (this.mBoxBackground == null || (i = this.mBoxBackgroundMode) == 0 || i != 2) {
            return;
        }
        if (!isEnabled()) {
            this.mBoxStrokeColor = this.mDisabledColor;
        } else if (hasFocus()) {
            this.mBoxStrokeColor = this.mFocusedStrokeColor;
        } else {
            this.mBoxStrokeColor = this.mDefaultStrokeColor;
        }
        applyBoxAttributes();
    }

    private void expandHint(boolean z) {
        if (this.mBoxBackground != null) {
            Log.d(TAG, "mBoxBackground: " + this.mBoxBackground.getBounds());
        }
        ValueAnimator valueAnimator = this.mAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mAnimator.cancel();
        }
        if (z && this.mHintAnimationEnabled) {
            animateToExpansionFraction(0.0f);
        } else {
            this.mColorCollapseTextHelper.setExpansionFraction(0.0f);
        }
        if (cutoutEnabled() && ((ColorCutoutDrawable) this.mBoxBackground).hasCutout()) {
            closeCutout();
        }
        this.mHintExpanded = true;
    }

    private void animateToShowBackground() {
        if (this.mAnimator1 == null) {
            this.mAnimator1 = new ValueAnimator();
            this.mAnimator1.setInterpolator(this.mPathInterpolator2);
            this.mAnimator1.setDuration(250L);
            this.mAnimator1.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorEditText.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorEditText.this.mDrawXProgress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    ColorEditText.this.invalidate();
                }
            });
        }
        this.mFocusedAlpha = 255;
        this.mAnimator1.setFloatValues(0.0f, 1.0f);
        this.mAnimator1.start();
        this.mLineExpanded = true;
    }

    private void animateToHideBackground() {
        if (this.mAnimator2 == null) {
            this.mAnimator2 = new ValueAnimator();
            this.mAnimator2.setInterpolator(this.mPathInterpolator2);
            this.mAnimator2.setDuration(250L);
            this.mAnimator2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorEditText.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorEditText.this.mFocusedAlpha = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                    ColorEditText.this.invalidate();
                }
            });
        }
        this.mAnimator2.setIntValues(255, 0);
        this.mAnimator2.start();
        this.mLineExpanded = false;
    }

    private void animateToExpansionFraction(float f) {
        if (this.mColorCollapseTextHelper.getExpansionFraction() == f) {
            return;
        }
        if (this.mAnimator == null) {
            this.mAnimator = new ValueAnimator();
            this.mAnimator.setInterpolator(this.mPathInterpolator1);
            this.mAnimator.setDuration(200L);
            this.mAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorEditText.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorEditText.this.mColorCollapseTextHelper.setExpansionFraction(((Float) valueAnimator.getAnimatedValue()).floatValue());
                }
            });
        }
        this.mAnimator.setFloatValues(this.mColorCollapseTextHelper.getExpansionFraction(), f);
        this.mAnimator.start();
    }

    private boolean isRtlMode() {
        return getLayoutDirection() == 1;
    }

    public boolean isErrorState() {
        return this.mErrorStateHelper.isErrorState();
    }

    public void setErrorState(boolean z) {
        this.mErrorStateHelper.setErrorState(z);
    }

    public void addOnErrorStateChangedListener(OnErrorStateChangedListener onErrorStateChangedListener) {
        this.mErrorStateHelper.addOnErrorStateChangedListener(onErrorStateChangedListener);
    }

    public void removeOnErrorStateChangedListener(OnErrorStateChangedListener onErrorStateChangedListener) {
        this.mErrorStateHelper.removeOnErrorStateChangedListener(onErrorStateChangedListener);
    }

    private class OppoTextWatcher implements TextWatcher {
        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        private OppoTextWatcher() {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            ColorEditText colorEditText = ColorEditText.this;
            colorEditText.updateDeletableStatus(colorEditText.hasFocus());
        }
    }

    private boolean isGravityCenterHorizontal() {
        return (getGravity() & 7) == 1;
    }

    public class AccessibilityTouchHelper extends ExploreByTouchHelper implements View.OnClickListener {
        private Context mContext;
        private View mHostView;
        private Rect mUninstallRect;
        private Rect mViewRect;

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
        }

        public AccessibilityTouchHelper(View view) {
            super(view);
            this.mHostView = null;
            this.mContext = null;
            this.mUninstallRect = null;
            this.mViewRect = null;
            this.mHostView = view;
            this.mContext = this.mHostView.getContext();
        }

        private void initUninstallRect() {
            this.mUninstallRect = new Rect();
            this.mUninstallRect.left = ColorEditText.this.getDeleteButtonLeft();
            this.mUninstallRect.right = ColorEditText.this.getWidth();
            Rect rect = this.mUninstallRect;
            rect.top = 0;
            rect.bottom = ColorEditText.this.getHeight();
        }

        private void initViewRect() {
            this.mViewRect = new Rect();
            Rect rect = this.mViewRect;
            rect.left = 0;
            rect.right = ColorEditText.this.getWidth();
            Rect rect2 = this.mViewRect;
            rect2.top = 0;
            rect2.bottom = ColorEditText.this.getHeight();
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected int getVirtualViewAt(float f, float f2) {
            if (this.mUninstallRect == null) {
                initUninstallRect();
            }
            return (f < ((float) this.mUninstallRect.left) || f > ((float) this.mUninstallRect.right) || f2 < ((float) this.mUninstallRect.top) || f2 > ((float) this.mUninstallRect.bottom) || !ColorEditText.this.isDeleteButtonExist()) ? Integer.MIN_VALUE : 0;
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateEventForVirtualView(int i, AccessibilityEvent accessibilityEvent) {
            accessibilityEvent.setContentDescription(ColorEditText.this.mDeleteButton);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateNodeForVirtualView(int i, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            if (i == 0) {
                accessibilityNodeInfoCompat.setContentDescription(ColorEditText.this.mDeleteButton);
                accessibilityNodeInfoCompat.setClassName(Button.class.getName());
                accessibilityNodeInfoCompat.addAction(16);
            }
            accessibilityNodeInfoCompat.setBoundsInParent(getItemBounds(i));
        }

        private Rect getItemBounds(int i) {
            if (i == 0) {
                if (this.mUninstallRect == null) {
                    initUninstallRect();
                }
                return this.mUninstallRect;
            }
            return new Rect();
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void getVisibleVirtualViews(List<Integer> list) {
            if (ColorEditText.this.isDeleteButtonExist()) {
                list.add(0);
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected boolean onPerformActionForVirtualView(int i, int i2, Bundle bundle) {
            if (i2 != 16) {
                return false;
            }
            if (i != 0 || !ColorEditText.this.isDeleteButtonExist()) {
                return true;
            }
            ColorEditText.this.onFastDelete();
            return true;
        }
    }
}
