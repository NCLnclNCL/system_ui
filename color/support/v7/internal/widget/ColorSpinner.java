package color.support.v7.internal.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RotateDrawable;
import android.os.Build;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.IntProperty;
import android.util.Property;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.Interpolator;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.appcompat.widget.ViewUtils;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.animation.PathInterpolatorCompat;
import color.support.v4.view.ColorViewCompat;
import color.support.v4.view.ColorViewTreeObserverCompat;
import color.support.v7.appcompat.R;
import color.support.v7.widget.ColorBaseListPopupWindow;
import color.support.v7.widget.ColorBasePopupWindow;
import color.support.v7.widget.ColorPopupWindow;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorContextUtil;
import com.color.support.widget.ColorSpinnerCallback;

/* JADX INFO: loaded from: classes.dex */
public class ColorSpinner extends ColorBaseSpinner implements ColorSpinnerCallback {
    private static final long ANIM_DURATION = 300;
    private static final Interpolator ANIM_INTERPOLATOR_ONE;
    private static final Interpolator ANIM_INTERPOLATOR_PATH = PathInterpolatorCompat.create(0.133f, 0.0f, 0.3f, 1.0f);
    private static final Interpolator ANIM_INTERPOLATOR_POPUP;
    private static final Interpolator ANIM_INTERPOLATOR_ROTATE;
    private static final Interpolator ANIM_INTERPOLATOR_TWO;
    private static final int COLOR_DEFAULT = -16777216;
    private static final boolean DBG = true;
    private static final int MAX_ALPHA = 255;
    private static final float MAX_LEVEL = 10000.0f;
    private static final int MODE_THEME = -1;
    private static final String TAG = "ColorSpinner";
    private AnimatorSet mAnimatorSet;
    private boolean mDismissByDetachWindow;
    private int mDropDownHeight;
    private ColorSpinnerCallback.DropdownDismissCallback mDropdownDismissCallback;
    private RotateDrawable mExpandIcon;
    private int mExpandIconMargin;
    private int mIconDefaultColor;
    private int mIconDisableColor;
    private boolean mIsContentMeasured;
    private boolean mNeedFireOnSelected;
    private OnPopupWindowActionListener mOnPopupWindowActionListener;
    private boolean mShowByRestoreState;
    private ColorStateList mSpinnerColor;
    private final Rect mTempRect;
    private int mTextMinWidth;
    private float mTextSize;
    private TextView mTextView;
    private boolean mUpdateSelectionAfterAnim;

    public interface OnPopupWindowActionListener {
        void onDismiss(ColorSpinner colorSpinner, boolean z);

        void onShow(ColorSpinner colorSpinner, boolean z);
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat, color.support.v7.internal.widget.AdapterViewCompat
    public /* bridge */ /* synthetic */ SpinnerAdapter getAdapter() {
        return super.getAdapter();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, android.view.View
    public /* bridge */ /* synthetic */ int getBaseline() {
        return super.getBaseline();
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat, color.support.v7.internal.widget.AdapterViewCompat
    public /* bridge */ /* synthetic */ int getCount() {
        return super.getCount();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ int getDropDownHorizontalOffset() {
        return super.getDropDownHorizontalOffset();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ int getDropDownVerticalOffset() {
        return super.getDropDownVerticalOffset();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ int getDropDownWidth() {
        return super.getDropDownWidth();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ Drawable getPopupBackground() {
        return super.getPopupBackground();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ CharSequence getPrompt() {
        return super.getPrompt();
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat, color.support.v7.internal.widget.AdapterViewCompat
    public /* bridge */ /* synthetic */ View getSelectedView() {
        return super.getSelectedView();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, android.content.DialogInterface.OnClickListener
    public /* bridge */ /* synthetic */ void onClick(DialogInterface dialogInterface, int i) {
        super.onClick(dialogInterface, i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AbsSpinnerCompat, android.view.View
    public /* bridge */ /* synthetic */ Parcelable onSaveInstanceState() {
        return super.onSaveInstanceState();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, android.view.View
    public /* bridge */ /* synthetic */ boolean onTouchEvent(MotionEvent motionEvent) {
        return super.onTouchEvent(motionEvent);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, android.view.View
    public /* bridge */ /* synthetic */ boolean performClick() {
        return super.performClick();
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat
    public /* bridge */ /* synthetic */ int pointToPosition(int i, int i2) {
        return super.pointToPosition(i, i2);
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat, android.view.View, android.view.ViewParent
    public /* bridge */ /* synthetic */ void requestLayout() {
        super.requestLayout();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AbsSpinnerCompat
    public /* bridge */ /* synthetic */ void setAdapter(SpinnerAdapter spinnerAdapter) {
        super.setAdapter(spinnerAdapter);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setDropDownHorizontalOffset(int i) {
        super.setDropDownHorizontalOffset(i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setDropDownVerticalOffset(int i) {
        super.setDropDownVerticalOffset(i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setDropDownWidth(int i) {
        super.setDropDownWidth(i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setGravity(int i) {
        super.setGravity(i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setPopupBackgroundDrawable(Drawable drawable) {
        super.setPopupBackgroundDrawable(drawable);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setPopupBackgroundResource(int i) {
        super.setPopupBackgroundResource(i);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setPrompt(CharSequence charSequence) {
        super.setPrompt(charSequence);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    public /* bridge */ /* synthetic */ void setPromptId(int i) {
        super.setPromptId(i);
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat
    public /* bridge */ /* synthetic */ void setSelection(int i, boolean z) {
        super.setSelection(i, z);
    }

    static {
        Interpolator interpolator = ANIM_INTERPOLATOR_PATH;
        ANIM_INTERPOLATOR_ROTATE = interpolator;
        ANIM_INTERPOLATOR_POPUP = interpolator;
        ANIM_INTERPOLATOR_ONE = PathInterpolatorCompat.create(0.15f, 0.0f, 0.0f, 1.0f);
        ANIM_INTERPOLATOR_TWO = PathInterpolatorCompat.create(0.33f, 0.0f, 0.66f, 1.0f);
    }

    public ColorSpinner(Context context) {
        this(context, (AttributeSet) null);
    }

    public ColorSpinner(Context context, int i) {
        this(context, null, R.attr.spinnerStyle, i);
    }

    public ColorSpinner(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.spinnerStyle);
    }

    public ColorSpinner(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, -1);
    }

    public ColorSpinner(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mTempRect = new Rect();
        this.mAnimatorSet = null;
        this.mExpandIcon = null;
        this.mDropDownHeight = 0;
        this.mExpandIconMargin = -2;
        this.mIsContentMeasured = false;
        this.mNeedFireOnSelected = true;
        this.mUpdateSelectionAfterAnim = true;
        this.mDismissByDetachWindow = false;
        this.mShowByRestoreState = false;
        this.mDropdownDismissCallback = null;
        this.mTextSize = 0.0f;
        this.mSpinnerColor = ColorStateList.valueOf(-16777216);
        this.mIconDefaultColor = -16777216;
        this.mIconDisableColor = -16777216;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorSpinner, i, 0);
        if ((i2 == -1 ? typedArrayObtainStyledAttributes.getInt(R.styleable.ColorSpinner_supportSpinnerMode, 0) : i2) == 1) {
            this.mDropDownHeight = typedArrayObtainStyledAttributes.getLayoutDimension(R.styleable.ColorSpinner_android_dropDownHeight, -2);
            this.mExpandIcon = (RotateDrawable) typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorSpinner_colorExpandIcon);
            this.mExpandIconMargin = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorSpinner_colorExpandIconMargin, 0);
            typedArrayObtainStyledAttributes.recycle();
            ((SpinnerDropdownPopup) this.mPopup).updateBackground();
        }
        this.mTextSize = getResources().getDimensionPixelSize(R.dimen.TF07);
        int attrColor = ColorContextUtil.getAttrColor(context, R.attr.colorPrimaryColor, 0);
        this.mSpinnerColor = ColorStateList.valueOf(attrColor);
        this.mIconDisableColor = attrColor;
        this.mIconDefaultColor = attrColor;
        this.mForwardingListener = null;
    }

    public OnPopupWindowActionListener getOnPopupWindowActionListener() {
        return this.mOnPopupWindowActionListener;
    }

    public void setOnPopupWindowActionListener(OnPopupWindowActionListener onPopupWindowActionListener) {
        this.mOnPopupWindowActionListener = onPopupWindowActionListener;
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AdapterViewCompat
    public void setOnItemClickListener(AdapterViewCompat.OnItemClickListener onItemClickListener) {
        setOnItemClickListenerInt(onItemClickListener);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AbsSpinnerCompat, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        RotateDrawable rotateDrawable = this.mExpandIcon;
        if (rotateDrawable == null || !this.mIsContentMeasured) {
            return;
        }
        int intrinsicWidth = rotateDrawable.getIntrinsicWidth();
        int intrinsicHeight = this.mExpandIcon.getIntrinsicHeight();
        setMeasuredDimension(this.mTextMinWidth + intrinsicWidth + this.mExpandIconMargin, measureContentHeight(i, i2));
        boolean z = !ViewUtils.isLayoutRtl(this);
        int measuredWidth = z ? (getMeasuredWidth() - intrinsicWidth) - getPaddingRight() : getPaddingLeft();
        int paddingTop = getPaddingTop() + ((((getMeasuredHeight() - intrinsicHeight) - getPaddingTop()) - getPaddingBottom()) / 2);
        if (z) {
            intrinsicWidth += measuredWidth;
        }
        this.mExpandIcon.setBounds(measuredWidth, paddingTop, intrinsicWidth, intrinsicHeight + paddingTop);
        this.mIsContentMeasured = false;
    }

    private int measureContentHeight(int i, int i2) {
        TextView textView;
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        if (mode == 1073741824 || (textView = this.mTextView) == null) {
            return size;
        }
        measureChild(textView, i, i2);
        return Math.max(this.mTextView.getMeasuredHeight(), getMeasuredHeight());
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AdapterViewCompat, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mNeedFireOnSelected = true;
        TextView textView = (TextView) findViewById(android.R.id.text1);
        if (textView != null) {
            textView.setTextColor(this.mSpinnerColor);
            updateExpandIconColor();
            if (textView.getPaint() != null) {
                ColorChangeTextUtil.adaptBoldAndMediumFont(textView, true);
                this.mTextView = textView;
                setTextSize();
            }
        }
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AbsSpinnerCompat
    void layout(int i, boolean z) {
        int minimumWidth;
        RotateDrawable rotateDrawable;
        if (this.mSpinnerPadding == null || (rotateDrawable = this.mExpandIcon) == null) {
            minimumWidth = 0;
        } else {
            minimumWidth = this.mExpandIconMargin + rotateDrawable.getMinimumWidth();
            if (getLayoutDirection() == 1) {
                this.mSpinnerPadding.left += minimumWidth;
            } else {
                this.mSpinnerPadding.right += minimumWidth;
            }
        }
        super.layout(i, z);
        this.mSpinnerPadding.right -= minimumWidth;
    }

    private void setTextSize() {
        TextView textView = this.mTextView;
        if (textView == null) {
            return;
        }
        float textSize = textView.getTextSize();
        this.mTextView.setTextSize(0, (int) this.mTextSize);
        if (Build.VERSION.SDK_INT >= 21 || textSize == this.mTextSize) {
            return;
        }
        post(new Runnable() { // from class: color.support.v7.internal.widget.ColorSpinner.1
            @Override // java.lang.Runnable
            public void run() {
                ColorSpinner.this.requestLayout();
            }
        });
    }

    public void setSpinnerTextSize(float f) {
        this.mTextSize = f;
    }

    public void setSpinnerColorResource(int i) {
        setSpinnerColor(getResources().getColorStateList(i));
    }

    public void setSpinnerColor(int i) {
        setSpinnerColor(ColorStateList.valueOf(i));
    }

    public void setSpinnerColor(ColorStateList colorStateList) {
        if (colorStateList == null) {
            return;
        }
        try {
            this.mSpinnerColor = colorStateList;
            this.mIconDefaultColor = this.mSpinnerColor.getDefaultColor();
            this.mIconDisableColor = this.mSpinnerColor.getColorForState(new int[]{-16842910}, -16777216);
            if (this.mTextView != null) {
                this.mTextView.setTextColor(this.mSpinnerColor);
            }
            if (this.mExpandIcon != null) {
                updateExpandIconColor();
                invalidate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateExpandIconColor() {
        int i;
        if (isEnabled()) {
            i = this.mIconDefaultColor;
        } else {
            i = this.mIconDisableColor;
        }
        this.mExpandIcon.setColorFilter(i, PorterDuff.Mode.SRC_IN);
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        TextView textView = this.mTextView;
        if (textView != null) {
            textView.setEnabled(z);
        }
        if (this.mExpandIcon != null) {
            updateExpandIconColor();
        }
        invalidate();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mDismissByDetachWindow = false;
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AdapterViewCompat, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        this.mDismissByDetachWindow = true;
        AnimatorSet animatorSet = this.mAnimatorSet;
        if (animatorSet != null) {
            animatorSet.end();
        }
        super.onDetachedFromWindow();
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner, color.support.v7.internal.widget.AbsSpinnerCompat, android.view.View
    public void onRestoreInstanceState(Parcelable parcelable) {
        this.mShowByRestoreState = true;
        super.onRestoreInstanceState(parcelable);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        RotateDrawable rotateDrawable = this.mExpandIcon;
        if (rotateDrawable != null) {
            rotateDrawable.draw(canvas);
        }
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    int measureContentWidth(SpinnerAdapter spinnerAdapter, Drawable drawable) {
        this.mIsContentMeasured = true;
        if (spinnerAdapter == null) {
            return 0;
        }
        int selectedItemPosition = getSelectedItemPosition();
        if (selectedItemPosition < 0 || selectedItemPosition >= spinnerAdapter.getCount()) {
            return super.measureContentWidth(spinnerAdapter, drawable);
        }
        int iMakeMeasureContentSpec = makeMeasureContentSpec();
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, 0);
        spinnerAdapter.getItemViewType(selectedItemPosition);
        View view = spinnerAdapter.getView(selectedItemPosition, null, this);
        if (view instanceof TextView) {
            this.mTextView = (TextView) view;
            ColorChangeTextUtil.adaptBoldAndMediumFont(this.mTextView, true);
            setTextSize();
        }
        if (view.getLayoutParams() == null) {
            view.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
        }
        view.measure(iMakeMeasureContentSpec, iMakeMeasureSpec);
        int measuredWidth = view.getMeasuredWidth();
        this.mTextMinWidth = measuredWidth;
        if (drawable == null) {
            return measuredWidth;
        }
        drawable.getPadding(this.mTempRect);
        return measuredWidth + this.mTempRect.left + this.mTempRect.right;
    }

    private int makeMeasureContentSpec() {
        int mode = View.MeasureSpec.getMode(this.mWidthMeasureSpec);
        int size = View.MeasureSpec.getSize(this.mWidthMeasureSpec) - (this.mExpandIcon.getMinimumWidth() + this.mExpandIconMargin);
        if (size > 0) {
            return View.MeasureSpec.makeMeasureSpec(size, mode);
        }
        return this.mWidthMeasureSpec;
    }

    @Override // color.support.v7.internal.widget.ColorBaseSpinner
    ColorBaseSpinner.DropdownPopup createDropdownPopup(Context context, AttributeSet attributeSet, int i, int i2) {
        return new SpinnerDropdownPopup(context, attributeSet, i, i2);
    }

    @Override // color.support.v7.internal.widget.AdapterViewCompat
    void selectionChanged() {
        if (this.mNeedFireOnSelected) {
            super.selectionChanged();
        }
    }

    @Override // color.support.v7.internal.widget.AbsSpinnerCompat, color.support.v7.internal.widget.AdapterViewCompat
    public void setSelection(int i) {
        if (!this.mUpdateSelectionAfterAnim || this.mPopup == null || !this.mPopup.isShowing() || !(this.mPopup instanceof SpinnerDropdownPopup)) {
            super.setSelection(i);
        } else {
            ((SpinnerDropdownPopup) this.mPopup).mItemClickPosition = i;
        }
    }

    @Override // com.color.support.widget.ColorSpinnerCallback
    public void setDropdownDismissCallback(ColorSpinnerCallback.DropdownDismissCallback dropdownDismissCallback) {
        this.mDropdownDismissCallback = dropdownDismissCallback;
    }

    @Override // com.color.support.widget.ColorSpinnerCallback
    public void setDropdownItemClickListener(AdapterViewCompat.OnItemClickListener onItemClickListener) {
        setOnItemClickListener(onItemClickListener);
    }

    @Override // com.color.support.widget.ColorSpinnerCallback
    public void setDropdownUpdateAfterAnim(boolean z) {
        this.mUpdateSelectionAfterAnim = z;
    }

    @Override // com.color.support.widget.ColorSpinnerCallback
    public boolean isDropDownShowing() {
        return this.mPopup.isShowing();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLevel(float f) {
        RotateDrawable rotateDrawable = this.mExpandIcon;
        if (rotateDrawable != null) {
            rotateDrawable.setLevel((int) (f * 10000.0f));
            invalidate();
        }
    }

    private Animator createIconRotateAnimation(float f, final float f2) {
        if (this.mExpandIcon == null) {
            return null;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(f, f2);
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: color.support.v7.internal.widget.ColorSpinner.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorSpinner.this.updateLevel(f2);
            }
        });
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSpinner.this.updateLevel(((Float) valueAnimator.getAnimatedValue()).floatValue());
            }
        });
        valueAnimatorOfFloat.setDuration(300L);
        valueAnimatorOfFloat.setInterpolator(ANIM_INTERPOLATOR_ROTATE);
        return valueAnimatorOfFloat;
    }

    private Animator createIconExpandAnimation() {
        return createIconRotateAnimation(0.0f, 1.0f);
    }

    private Animator createIconCollapseAnimation() {
        return createIconRotateAnimation(1.0f, 0.0f);
    }

    private class SpinnerDropdownPopup extends ColorBaseSpinner.DropdownPopup implements ColorSpinnerCallback.DropdownDismissListener {
        private static final int NO_ANIMATION_STYLE = 0;
        private final int mBackgroundAlpha;
        private final ColorDrawable mBackgroundDrawable;
        private ColorPopupWindow mDismissPopup;
        private final IntProperty<Drawable> mDrawableAlpha;
        private int mItemClickPosition;
        private int mMaxDropdownHeight;
        private boolean mNeedDelayDismiss;
        private final ColorBaseListPopupWindow.PopupTouchInterceptor mPopupTouchInterceptor;

        public SpinnerDropdownPopup(Context context, AttributeSet attributeSet, int i, int i2) {
            super(context, attributeSet, i, i2);
            this.mDrawableAlpha = new IntProperty<Drawable>("alpha") { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.1
                @Override // android.util.IntProperty
                public void setValue(Drawable drawable, int i3) {
                    drawable.setAlpha(i3);
                }

                @Override // android.util.Property
                public Integer get(Drawable drawable) {
                    return Integer.valueOf(DrawableCompat.getAlpha(drawable));
                }
            };
            this.mPopupTouchInterceptor = new SpinnerPopupTouchInterceptor();
            this.mBackgroundDrawable = new ColorDrawable();
            this.mItemClickPosition = -1;
            this.mNeedDelayDismiss = false;
            this.mDismissPopup = null;
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.Window, i, i2);
            this.mBackgroundAlpha = (int) (typedArrayObtainStyledAttributes.getFloat(R.styleable.Window_android_backgroundDimAmount, 0.0f) * 255.0f);
            typedArrayObtainStyledAttributes.recycle();
            setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.2
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView adapterView, View view, int i3, long j) {
                    int selectedItemPosition = ColorSpinner.this.getSelectedItemPosition();
                    SpinnerDropdownPopup.this.mNeedDelayDismiss = selectedItemPosition != i3;
                    if (ColorSpinner.this.mUpdateSelectionAfterAnim) {
                        SpinnerDropdownPopup.this.mItemClickPosition = i3;
                        if (selectedItemPosition != i3) {
                            ColorSpinner.this.setNextSelectedPositionInt(i3);
                            ColorSpinner.this.selectionChanged();
                            ColorSpinner.this.setNextSelectedPositionInt(selectedItemPosition);
                        }
                    } else {
                        ColorSpinner.this.setSelection(i3);
                    }
                    if (ColorSpinner.this.mOnItemClickListener != null) {
                        ColorSpinner.this.performItemClick(view, i3, ColorSpinner.this.mAdapter.getItemId(i3));
                    }
                    SpinnerDropdownPopup.this.dismiss();
                    SpinnerDropdownPopup.this.mNeedDelayDismiss = false;
                }
            });
            this.mMaxDropdownHeight = ColorSpinner.this.getResources().getDimensionPixelSize(R.dimen.color_spinner_popupwindow_max_height);
        }

        @Override // color.support.v7.widget.ColorBaseListPopupWindow
        public void show() {
            super.show();
            updatePopupWindow();
        }

        @Override // color.support.v7.widget.ColorBaseListPopupWindow, color.support.v7.internal.widget.ColorBaseSpinner.SpinnerPopup
        public void dismiss() {
            this.mPopup.dismiss();
        }

        @Override // color.support.v7.internal.widget.ColorBaseSpinner.DropdownPopup, color.support.v7.internal.widget.ColorBaseSpinner.SpinnerPopup
        public void show(int i, int i2) {
            ViewTreeObserver viewTreeObserver;
            boolean zIsShowing = isShowing();
            computeContentWidth();
            setInputMethodMode(2);
            show();
            ListView listView = getListView();
            listView.setDivider(null);
            listView.setChoiceMode(1);
            listView.setTextDirection(i);
            listView.setBackgroundColor(ColorSpinner.this.getResources().getColor(R.color.color_spinner_popupwindow_listview_bg_color));
            setListViewLayoutLimit(listView);
            ColorViewCompat.setTextAlignment(listView, i2);
            setSelection(ColorSpinner.this.getSelectedItemPosition());
            onShow();
            if (zIsShowing || (viewTreeObserver = ColorSpinner.this.getViewTreeObserver()) == null) {
                return;
            }
            final ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.3
                @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                public void onGlobalLayout() {
                    if (!ColorViewCompat.isVisibleToUser(ColorSpinner.this)) {
                        SpinnerDropdownPopup.this.dismiss();
                        return;
                    }
                    SpinnerDropdownPopup.this.computeContentWidth();
                    SpinnerDropdownPopup spinnerDropdownPopup = SpinnerDropdownPopup.this;
                    spinnerDropdownPopup.setListViewLayoutLimit(spinnerDropdownPopup.getListView());
                    SpinnerDropdownPopup.this.show();
                }
            };
            viewTreeObserver.addOnGlobalLayoutListener(onGlobalLayoutListener);
            setOnDismissListener(new ColorBasePopupWindow.OnDismissListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.4
                @Override // color.support.v7.widget.ColorBasePopupWindow.OnDismissListener
                public void onDismiss() {
                    ViewTreeObserver viewTreeObserver2 = ColorSpinner.this.getViewTreeObserver();
                    if (viewTreeObserver2 != null) {
                        ColorViewTreeObserverCompat.removeOnGlobalLayoutListener(viewTreeObserver2, onGlobalLayoutListener);
                    }
                    SpinnerDropdownPopup.super.dismiss();
                }
            });
        }

        @Override // color.support.v7.widget.ColorListPopupWindow, color.support.v7.widget.ColorPopupWindow.OnPreInvokePopupListener
        public void onPreInvokePopup(WindowManager.LayoutParams layoutParams) {
            layoutParams.windowAnimations = 0;
        }

        @Override // color.support.v7.widget.ColorListPopupWindow, color.support.v7.widget.ColorPopupWindow.OnAnimateDismissListener
        public void onAnimateDismissStart(ColorPopupWindow colorPopupWindow) {
            this.mDismissPopup = colorPopupWindow;
            if (ColorSpinner.this.mDropdownDismissCallback != null && this.mNeedDelayDismiss) {
                ColorSpinner.this.mDropdownDismissCallback.setDismissListener(this);
            } else {
                startDropdownDismiss();
            }
        }

        @Override // color.support.v7.widget.ColorListPopupWindow, color.support.v7.widget.ColorPopupWindow.OnAnimateDismissListener
        public void onAnimateDismissEnd(ColorPopupWindow colorPopupWindow) {
            if (!ColorSpinner.this.mUpdateSelectionAfterAnim || this.mItemClickPosition == -1) {
                return;
            }
            ColorSpinner.this.mNeedFireOnSelected = false;
            ColorSpinner.this.setSelection(this.mItemClickPosition);
            this.mItemClickPosition = -1;
        }

        @Override // com.color.support.widget.ColorSpinnerCallback.DropdownDismissListener
        public void startDropdownDismiss() {
            onHide(this.mDismissPopup);
        }

        @Override // color.support.v7.widget.ColorBaseListPopupWindow
        protected int buildDropDown() {
            if (ColorSpinner.this.mDropDownWidth == -1) {
                setWidth(ColorSpinner.this.getContext().getResources().getDisplayMetrics().widthPixels);
            }
            if (ColorSpinner.this.mDropDownHeight == -1) {
                setHeight(this.mPopup.getMaxAvailableHeight(getAnchorView(), getVerticalOffset(), false));
            }
            return super.buildDropDown();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setListViewLayoutLimit(final ListView listView) {
            if (listView == null) {
                return;
            }
            listView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.5
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    listView.getViewTreeObserver().removeOnPreDrawListener(this);
                    if (SpinnerDropdownPopup.this.getViewHeight(listView) <= SpinnerDropdownPopup.this.mMaxDropdownHeight) {
                        return true;
                    }
                    ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
                    layoutParams.height = SpinnerDropdownPopup.this.mMaxDropdownHeight;
                    listView.setLayoutParams(layoutParams);
                    return false;
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getViewWidth(View view) {
            int width = view.getWidth();
            return width == 0 ? view.getMeasuredWidth() : width;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getViewHeight(View view) {
            int height = view.getHeight();
            return height == 0 ? view.getMeasuredHeight() : height;
        }

        private void updatePopupWindow() {
            this.mPopup.setTouchInterceptor(this.mPopupTouchInterceptor);
            this.mPopup.setAnimationStyle(0);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateBackground() {
            this.mBackgroundDrawable.setColor(ColorSpinner.this.getResources().getColor(R.color.color_spiner_background_color));
            this.mBackgroundDrawable.setAlpha(this.mBackgroundAlpha);
            this.mPopup.setBackgroundDrawable(this.mBackgroundDrawable);
        }

        private void updateListView() {
            ListView listView = getListView();
            ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
            if (layoutParams == null) {
                layoutParams = new ViewGroup.LayoutParams(-1, -2);
            } else {
                layoutParams.width = -1;
                layoutParams.height = -2;
            }
            listView.setLayoutParams(layoutParams);
            if (listView.getWidth() == 0 || listView.getHeight() == 0) {
                listView.measure(View.MeasureSpec.makeMeasureSpec(layoutParams.width, 0), View.MeasureSpec.makeMeasureSpec(layoutParams.height, Integer.MIN_VALUE));
            }
        }

        private Animator createBackgroundAnimation(Drawable drawable, int i, int i2) {
            drawable.setAlpha(i);
            ObjectAnimator objectAnimatorOfInt = ObjectAnimator.ofInt(drawable, this.mDrawableAlpha, i2);
            objectAnimatorOfInt.addListener(new AnimBackgroundAlphaListener(drawable, i2));
            objectAnimatorOfInt.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_POPUP);
            objectAnimatorOfInt.setDuration(300L);
            return objectAnimatorOfInt;
        }

        private Animator createBackgroundShowAnimation(Drawable drawable) {
            return createBackgroundAnimation(drawable, 0, DrawableCompat.getAlpha(drawable));
        }

        private Animator createBackgroundHideAnimation(Drawable drawable) {
            return createBackgroundAnimation(drawable, DrawableCompat.getAlpha(drawable), 0);
        }

        private AnimatorSet createShowAnimatorset() {
            final ListView listView = getListView();
            final Drawable background = getBackground();
            AnimatorSet animatorSet = new AnimatorSet();
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_ROTATE);
            valueAnimatorOfFloat.setDuration(300L);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.6
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorSpinner.this.updateLevel(((Float) valueAnimator.getAnimatedValue()).floatValue());
                }
            });
            ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, 102);
            valueAnimatorOfInt.setDuration(350L);
            valueAnimatorOfInt.setStartDelay(150L);
            valueAnimatorOfInt.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_TWO);
            valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.7
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    background.setAlpha(((Integer) valueAnimator.getAnimatedValue()).intValue());
                }
            });
            ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat2.setDuration(350L);
            valueAnimatorOfFloat2.setStartDelay(150L);
            valueAnimatorOfFloat2.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_ONE);
            valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    ListView listView2 = listView;
                    listView2.setTranslationY((-SpinnerDropdownPopup.this.getViewHeight(listView2)) * (1.0f - fFloatValue));
                }
            });
            animatorSet.play(valueAnimatorOfFloat).with(valueAnimatorOfInt).with(valueAnimatorOfFloat2);
            animatorSet.addListener(new Animator.AnimatorListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.9
                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationRepeat(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    ListView listView2 = listView;
                    listView2.setTranslationY(-SpinnerDropdownPopup.this.getViewHeight(listView2));
                    background.setAlpha(0);
                    if (ColorSpinner.this.mOnPopupWindowActionListener != null) {
                        ColorSpinner.this.mOnPopupWindowActionListener.onShow(ColorSpinner.this, true);
                    }
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (ColorSpinner.this.mOnPopupWindowActionListener != null) {
                        ColorSpinner.this.mOnPopupWindowActionListener.onShow(ColorSpinner.this, false);
                    }
                }
            });
            return animatorSet;
        }

        AnimatorSet createHideAnimatorSet() {
            AnimatorSet animatorSet = new AnimatorSet();
            final ListView listView = getListView();
            final Drawable background = getBackground();
            ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(102, 0);
            valueAnimatorOfInt.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_TWO);
            valueAnimatorOfInt.setDuration(300L);
            valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.10
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    background.setAlpha(((Integer) valueAnimator.getAnimatedValue()).intValue());
                }
            });
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_ONE);
            valueAnimatorOfFloat.setDuration(300L);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.11
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    ListView listView2 = listView;
                    listView2.setTranslationY((-SpinnerDropdownPopup.this.getViewHeight(listView2)) * fFloatValue);
                }
            });
            ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(1.0f, 0.0f);
            valueAnimatorOfFloat2.setDuration(300L);
            valueAnimatorOfFloat2.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_ROTATE);
            valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.12
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorSpinner.this.updateLevel(((Float) valueAnimator.getAnimatedValue()).floatValue());
                }
            });
            animatorSet.play(valueAnimatorOfInt).with(valueAnimatorOfFloat).with(valueAnimatorOfFloat2);
            animatorSet.addListener(new AnimatorListenerAdapter() { // from class: color.support.v7.internal.widget.ColorSpinner.SpinnerDropdownPopup.13
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    super.onAnimationEnd(animator);
                    if (ColorSpinner.this.mOnPopupWindowActionListener != null) {
                        ColorSpinner.this.mOnPopupWindowActionListener.onDismiss(ColorSpinner.this, false);
                    }
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    super.onAnimationStart(animator);
                    if (ColorSpinner.this.mOnPopupWindowActionListener != null) {
                        ColorSpinner.this.mOnPopupWindowActionListener.onDismiss(ColorSpinner.this, true);
                    }
                }
            });
            return animatorSet;
        }

        private Animator createListAnimation(ListView listView, float f, float f2) {
            listView.setTranslationY(f);
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(listView, (Property<ListView, Float>) View.TRANSLATION_Y, f2);
            objectAnimatorOfFloat.addListener(new AnimListTranslationYListener(listView));
            objectAnimatorOfFloat.setInterpolator(ColorSpinner.ANIM_INTERPOLATOR_POPUP);
            objectAnimatorOfFloat.setDuration(300L);
            return objectAnimatorOfFloat;
        }

        private Animator createListShowAnimation(ListView listView) {
            return createListAnimation(listView, -getViewHeight(listView), 0.0f);
        }

        private Animator createListHideAnimation(ListView listView) {
            return createListAnimation(listView, 0.0f, -getViewHeight(listView));
        }

        private AnimatorSet playAnimators(Animator... animatorArr) {
            AnimatorSet animatorSet = new AnimatorSet();
            AnimatorSet.Builder builderPlay = null;
            for (Animator animator : animatorArr) {
                if (animator != null) {
                    if (builderPlay == null) {
                        builderPlay = animatorSet.play(animator);
                    } else {
                        builderPlay.with(animator);
                    }
                }
            }
            return animatorSet;
        }

        private void onShow() {
            updatePopupWindow();
            updateBackground();
            updateListView();
            if (ColorSpinner.this.mAnimatorSet != null) {
                ColorSpinner.this.mAnimatorSet.end();
            }
            ColorSpinner.this.mAnimatorSet = createShowAnimatorset();
            ColorSpinner.this.mAnimatorSet.addListener(new AnimSetListener(null));
            ColorSpinner.this.mAnimatorSet.start();
            if (ColorSpinner.this.mShowByRestoreState) {
                ColorSpinner.this.mShowByRestoreState = false;
                ColorSpinner.this.mAnimatorSet.end();
            }
        }

        private void onHide(ColorPopupWindow colorPopupWindow) {
            if (ColorSpinner.this.mAnimatorSet != null) {
                ColorSpinner.this.mAnimatorSet.end();
            }
            ColorSpinner.this.mAnimatorSet = createHideAnimatorSet();
            ColorSpinner.this.mAnimatorSet.addListener(new AnimSetListener(ColorSpinner.this.mDismissByDetachWindow ? null : colorPopupWindow));
            ColorSpinner.this.mAnimatorSet.start();
            if (ColorSpinner.this.mDismissByDetachWindow) {
                ColorSpinner.this.mDismissByDetachWindow = false;
                colorPopupWindow.superDismiss();
                ColorSpinner.this.mAnimatorSet.end();
            }
        }

        private class SpinnerPopupTouchInterceptor extends ColorBaseListPopupWindow.PopupTouchInterceptor {
            private SpinnerPopupTouchInterceptor() {
                super();
            }

            @Override // color.support.v7.widget.ColorBaseListPopupWindow.PopupTouchInterceptor, android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                boolean zOnTouch = super.onTouch(view, motionEvent);
                if (motionEvent.getAction() == 0) {
                    int x = (int) motionEvent.getX();
                    int y = (int) motionEvent.getY();
                    ListView listView = SpinnerDropdownPopup.this.getListView();
                    if (x < 0 || x >= SpinnerDropdownPopup.this.getViewWidth(listView) || y < 0 || y >= SpinnerDropdownPopup.this.getViewHeight(listView)) {
                        SpinnerDropdownPopup.this.dismiss();
                        return true;
                    }
                }
                return zOnTouch;
            }
        }

        private class AnimBackgroundAlphaListener extends AnimatorListenerAdapter {
            private final Drawable mBackground;
            private final int mEndValue;

            public AnimBackgroundAlphaListener(Drawable drawable, int i) {
                this.mBackground = drawable;
                this.mEndValue = i;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                this.mBackground.setAlpha(this.mEndValue);
            }
        }

        private class AnimListTranslationYListener extends AnimatorListenerAdapter {
            private final ListView mListView;

            public AnimListTranslationYListener(ListView listView) {
                this.mListView = listView;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                this.mListView.setTranslationY(0.0f);
            }
        }

        private class AnimSetListener extends AnimatorListenerAdapter {
            private final ColorPopupWindow mPopup;

            public AnimSetListener(ColorPopupWindow colorPopupWindow) {
                this.mPopup = colorPopupWindow;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorSpinner.this.mAnimatorSet = null;
                ColorPopupWindow colorPopupWindow = this.mPopup;
                if (colorPopupWindow != null) {
                    colorPopupWindow.superDismiss();
                }
            }
        }
    }
}
