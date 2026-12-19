package com.color.support.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.Keyframe;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.PathInterpolator;
import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHapticFeedbackConstants;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNumericKeyboard extends View {
    public static final int CELL_COLUMN_COUNT = 3;
    public static final int CELL_ROW_COUNT = 4;
    private static final int ELEVEN = 11;

    @Deprecated
    public static final int EMPTY_NINE_AND_ELEVEN = 1;
    private static final int NINE = 9;

    @Deprecated
    public static final int RETAIN_ELEVEN = 3;

    @Deprecated
    public static final int RETAIN_NINE = 2;
    private static final String TAG = "ColorNumericKeyboard";
    private static final int TEN = 10;

    @Deprecated
    public int NUMERIC;

    @Deprecated
    public int WORD;
    private final AccessibilityManager mAccessibilityManagerService;
    private int mBgHeight;
    private float mBlurAlpha;
    private Drawable mBlurCircle;
    private float mBlurScale;
    private int mCircleDiameter;
    private final float mCircleMaxAlpha;
    private int mCircleRadius;
    private Context mContext;
    public final SideStyle mDeleteStyle;
    private boolean mDownState;
    private boolean mEnableHapticFeedback;
    private PatternExploreByTouchHelper mExploreByTouchHelper;
    private AnimatorSet mFadeAnimator;
    public final SideStyle mFinishStyle;
    private int mIndex;
    private boolean mIsLinearMotorVersion;
    private Drawable mKeyboardDelete;
    private int mKeyboardLineColor;
    private int mKeyboardNumberTextColor;
    private float mKeyboardNumberTextSize;
    private int[] mKeyboardNumbers;
    private SideStyle mLeftStyle;
    private int mLevelSpace;
    private float mLineHeight;
    private Paint mLinePaint;
    private float mLineWidth;
    private float mNormalAlpha;
    private Drawable mNormalCircle;
    private float mNormalScale;
    private Paint.FontMetricsInt mNumberTextFontMetrics;
    private TextPaint mNumberTextPaint;
    private OnClickItemListener mOnClickItemListener;
    private Paint mPaint;
    private int mPressedColor;
    private SideStyle mRightStyle;
    private AnimatorSet mShowAnimator;
    private Animator.AnimatorListener mShowAnimatorListener;
    private Cell mTouchCell;
    private int mVerticalSpace;
    private Paint.FontMetricsInt mWordTextFontMetrics;
    private TextPaint mWordTextPaint;
    private Cell[][] sCells;

    public interface OnClickItemListener {
        void onClickLeft();

        void onClickNumber(int i);

        void onClickRight();
    }

    @Deprecated
    public interface OnItemTouchListener {
        void OnItemTouch();
    }

    @Deprecated
    public interface OnTouchTextListener {
        void onTouchText(int i);
    }

    @Deprecated
    public interface OnTouchUpListener {
        void OnTouchUp();
    }

    @Deprecated
    public int getTouchIndex() {
        return 0;
    }

    @Deprecated
    public void setHasFinishButton(boolean z) {
    }

    @Deprecated
    public void setItemTouchListener(OnItemTouchListener onItemTouchListener) {
    }

    @Deprecated
    public void setTouchTextListener(OnTouchTextListener onTouchTextListener) {
    }

    @Deprecated
    public void setTouchUpListener(OnTouchUpListener onTouchUpListener) {
    }

    @Deprecated
    public void setType(int i) {
    }

    public synchronized Cell of(int i, int i2) {
        checkRange(i, i2);
        return this.sCells[i][i2];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkRange(int i, int i2) {
        if (i < 0 || i > 3) {
            throw new IllegalArgumentException("row must be in range 0-3");
        }
        if (i2 < 0 || i2 > 2) {
            throw new IllegalArgumentException("column must be in range 0-2");
        }
    }

    public class Cell {
        String cellLettersStr;
        String cellNumberStr;
        int column;
        int row;

        private Cell(int i, int i2) {
            this.cellNumberStr = "";
            this.cellLettersStr = "";
            ColorNumericKeyboard.this.checkRange(i, i2);
            this.row = i;
            this.column = i2;
        }

        public int getRow() {
            return this.row;
        }

        public int getColumn() {
            return this.column;
        }

        public String toString() {
            return "row " + this.row + "column " + this.column;
        }
    }

    public ColorNumericKeyboard(Context context) {
        this(context, null);
    }

    public ColorNumericKeyboard(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorNumericKeyboardStyle);
    }

    public ColorNumericKeyboard(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.NUMERIC = 1;
        this.WORD = 2;
        AnonymousClass1 anonymousClass1 = null;
        this.mPaint = null;
        this.mTouchCell = null;
        this.mIndex = -1;
        this.mEnableHapticFeedback = true;
        this.mDownState = false;
        this.sCells = (Cell[][]) Array.newInstance((Class<?>) Cell.class, 4, 3);
        this.mKeyboardDelete = null;
        this.mKeyboardNumbers = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, -1, 0, -1};
        this.mNumberTextPaint = new TextPaint();
        this.mNumberTextFontMetrics = null;
        this.mWordTextFontMetrics = null;
        this.mLinePaint = new Paint();
        this.mLineWidth = -1.0f;
        this.mLineHeight = -1.0f;
        this.mKeyboardNumberTextSize = -1.0f;
        this.mKeyboardNumberTextColor = -1;
        this.mKeyboardLineColor = -1;
        this.mWordTextPaint = new TextPaint();
        this.mNormalAlpha = 0.12f;
        this.mShowAnimatorListener = new AnimatorListenerAdapter() { // from class: com.color.support.widget.ColorNumericKeyboard.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorNumericKeyboard.this.mFadeAnimator.start();
            }
        };
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mContext = context;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorNumericKeyboard, i, 0);
        this.mPressedColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumericKeyboard_colorNumPressColor, 0);
        Resources resources = createDefaultDensityContext(context).getResources();
        this.mCircleDiameter = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_circle_diametor);
        this.mLevelSpace = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_level_space);
        this.mVerticalSpace = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_vertical_space);
        this.mLineHeight = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_line_height);
        this.mLineWidth = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_line_width);
        this.mKeyboardNumberTextSize = resources.getDimensionPixelSize(R.dimen.number_keyboard_number_size);
        this.mBgHeight = resources.getDimensionPixelSize(R.dimen.color_numeric_keyboard_height);
        this.mKeyboardNumberTextColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumericKeyboard_colorNumberColor, 0);
        this.mKeyboardLineColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumericKeyboard_colorLineColor, 0);
        int color2 = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumericKeyboard_colorWordTextNormalColor, 0);
        this.mCircleMaxAlpha = typedArrayObtainStyledAttributes.getFloat(R.styleable.ColorNumericKeyboard_colorCircleMaxAlpha, 0.0f);
        typedArrayObtainStyledAttributes.recycle();
        this.mExploreByTouchHelper = new PatternExploreByTouchHelper(this);
        ViewCompat.setAccessibilityDelegate(this, this.mExploreByTouchHelper);
        setImportantForAccessibility(1);
        this.mExploreByTouchHelper.invalidateRoot();
        String[] stringArray = context.getResources().getStringArray(R.array.color_number_keyboard_letters);
        this.mKeyboardDelete = context.getResources().getDrawable(R.drawable.color_number_keyboard_delete);
        this.mNormalCircle = getResources().getDrawable(R.drawable.color_number_keyboard_normal_circle);
        this.mBlurCircle = getResources().getDrawable(R.drawable.color_number_keyboard_blur_circle);
        this.mNormalCircle.setTint(this.mPressedColor);
        this.mBlurCircle.setTint(this.mPressedColor);
        this.mIsLinearMotorVersion = context.getPackageManager().hasSystemFeature("oppo.feature.vibrator.waveform.support");
        int i2 = 0;
        while (i2 < 4) {
            int i3 = 0;
            while (i3 < 3) {
                this.sCells[i2][i3] = new Cell(i2, i3);
                Cell[][] cellArr = this.sCells;
                int i4 = (i2 * 3) + i3;
                cellArr[i2][i3].cellLettersStr = stringArray[i4];
                int i5 = this.mKeyboardNumbers[i4];
                if (i5 > -1) {
                    cellArr[i2][i3].cellNumberStr = String.format(Locale.getDefault(), "%d", Integer.valueOf(i5));
                }
                i3++;
                anonymousClass1 = null;
            }
            i2++;
            anonymousClass1 = null;
        }
        String string = getResources().getString(R.string.color_numeric_keyboard_sure);
        this.mFinishStyle = new SideStyle.Builder().text(string).textColor(color2).textSize(resources.getDimensionPixelSize(R.dimen.color_number_keyboard_finish_text_size)).description(string).build();
        this.mKeyboardDelete = context.getResources().getDrawable(R.drawable.color_number_keyboard_delete);
        this.mKeyboardDelete.setTint(this.mKeyboardNumberTextColor);
        this.mDeleteStyle = new SideStyle.Builder().drawable(this.mKeyboardDelete).description(getResources().getString(R.string.color_number_keyboard_delete)).build();
        this.mAccessibilityManagerService = (AccessibilityManager) context.getSystemService("accessibility");
        initPaint();
        initAnimator();
    }

    private Context createDefaultDensityContext(Context context) {
        int defaultDisplayDensity = getDefaultDisplayDensity(0);
        if (defaultDisplayDensity == -1) {
            return context;
        }
        Configuration configuration = context.getResources().getConfiguration();
        configuration.densityDpi = defaultDisplayDensity;
        return context.createConfigurationContext(configuration);
    }

    private int getDefaultDisplayDensity(int i) {
        try {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            ((DisplayManager) this.mContext.getSystemService("display")).getDisplay(i).getMetrics(displayMetrics);
            return displayMetrics.densityDpi;
        } catch (Exception unused) {
            return -1;
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int i3 = this.mCircleDiameter;
        int i4 = (this.mVerticalSpace + i3) * 3;
        int i5 = this.mCircleRadius;
        setMeasuredDimension(i4 + i5, ((int) ((i3 * 4) + (this.mLineHeight * 5.0f))) + i5);
    }

    private void initPaint() {
        Typeface typefaceCreateFromFile;
        this.mCircleRadius = this.mCircleDiameter / 2;
        this.mPaint = new Paint(5);
        this.mPaint.setColor(this.mPressedColor);
        this.mPaint.setMaskFilter(new BlurMaskFilter(20.0f, BlurMaskFilter.Blur.NORMAL));
        this.mPaint.setAlpha(0);
        this.mNumberTextPaint.setTextSize(this.mKeyboardNumberTextSize);
        this.mNumberTextPaint.setColor(this.mKeyboardNumberTextColor);
        this.mNumberTextPaint.setAntiAlias(true);
        try {
            typefaceCreateFromFile = Typeface.createFromFile("/system/fonts/SysSans-En-Regular.otf");
        } catch (Exception unused) {
            typefaceCreateFromFile = Typeface.DEFAULT;
        }
        this.mNumberTextPaint.setTypeface(typefaceCreateFromFile);
        this.mNumberTextFontMetrics = this.mNumberTextPaint.getFontMetricsInt();
        this.mLinePaint.setColor(this.mKeyboardLineColor);
        this.mLinePaint.setAntiAlias(true);
        this.mLinePaint.setStyle(Paint.Style.STROKE);
        this.mLinePaint.setStrokeWidth(this.mLineHeight);
        this.mWordTextPaint.setFakeBoldText(true);
        this.mWordTextPaint.setAntiAlias(true);
    }

    private void initAnimator() {
        initShowAnimator();
        initFadeAnimator();
    }

    private void initShowAnimator() {
        this.mShowAnimator = new AnimatorSet();
        this.mShowAnimator.setDuration(100L);
        this.mShowAnimator.setInterpolator(new PathInterpolator(0.3f, 0.0f, 1.0f, 1.0f));
        this.mShowAnimator.play(ObjectAnimator.ofFloat(this, "normalScale", 1.0f, 2.0f)).with(ObjectAnimator.ofFloat(this, "normalAlpha", 0.0f, this.mCircleMaxAlpha));
    }

    private void initFadeAnimator() {
        PathInterpolator pathInterpolator = new PathInterpolator(0.0f, 0.0f, 0.6f, 1.0f);
        this.mFadeAnimator = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "normalScale", 2.0f, 2.5f);
        objectAnimatorOfFloat.setDuration(160L);
        objectAnimatorOfFloat.setInterpolator(pathInterpolator);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this, "normalAlpha", this.mCircleMaxAlpha, 0.0f);
        objectAnimatorOfFloat2.setDuration(160L);
        objectAnimatorOfFloat2.setInterpolator(pathInterpolator);
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(this, PropertyValuesHolder.ofKeyframe("blurAlpha", Keyframe.ofFloat(0.0f, 0.0f), Keyframe.ofFloat(0.5f, this.mCircleMaxAlpha), Keyframe.ofFloat(1.0f, 0.0f)));
        objectAnimatorOfPropertyValuesHolder.setDuration(400L);
        objectAnimatorOfPropertyValuesHolder.setInterpolator(pathInterpolator);
        ObjectAnimator objectAnimatorOfFloat3 = ObjectAnimator.ofFloat(this, "blurScale", 1.0f, 2.0f);
        objectAnimatorOfPropertyValuesHolder.setDuration(400L);
        objectAnimatorOfPropertyValuesHolder.setInterpolator(pathInterpolator);
        this.mFadeAnimator.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat2).with(objectAnimatorOfFloat3).with(objectAnimatorOfPropertyValuesHolder);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (isMultiPointerEvent(motionEvent)) {
            return true;
        }
        int action = motionEvent.getAction();
        if (!isEnabled()) {
            if (needFadeWhenDisabled(action)) {
                fade();
            }
            return false;
        }
        if (action == 0) {
            this.mDownState = true;
            handleActionDown(motionEvent);
        } else if (action == 1) {
            this.mDownState = false;
            handleActionUp(motionEvent);
        } else if (action != 2 && (action == 3 || action == 6)) {
            this.mDownState = false;
            handleActionUp(motionEvent);
        }
        return true;
    }

    private boolean needFadeWhenDisabled(int i) {
        return this.mNormalAlpha > 0.0f && (1 == i || 3 == i || i == 0);
    }

    private boolean isMultiPointerEvent(MotionEvent motionEvent) {
        return motionEvent.getPointerId(motionEvent.getActionIndex()) > 0;
    }

    private void setTouchFeedback() {
        if (this.mIsLinearMotorVersion) {
            performHapticFeedback(ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE);
        } else {
            performHapticFeedback(ColorHapticFeedbackConstants.KEYBOARD_TOUCH_FEEDBACK);
        }
    }

    private void setTouchSoundFeedBack() {
        playSoundEffect(0);
    }

    private void handleActionUp(MotionEvent motionEvent) {
        if (this.mAccessibilityManagerService.isTouchExplorationEnabled()) {
            this.mTouchCell = checkForNewHit(motionEvent.getX(), motionEvent.getY());
            Cell cell = this.mTouchCell;
            if (cell != null) {
                int touchIndex = getTouchIndex(cell);
                this.mExploreByTouchHelper.invalidateRoot();
                if (this.mEnableHapticFeedback && touchIndex != -1) {
                    setTouchFeedback();
                }
            } else {
                this.mIndex = -1;
            }
        }
        fade();
        if (getRowHit(motionEvent.getY()) != -1 && getColumnHit(motionEvent.getX()) != -1) {
            callback(this.mIndex);
        }
        if (this.mIndex != -1 && isEnabled() && !hasOnClickListeners()) {
            setTouchSoundFeedBack();
        }
        invalidate();
    }

    private void fade() {
        if (this.mShowAnimator.isRunning()) {
            this.mShowAnimator.addListener(this.mShowAnimatorListener);
        } else {
            this.mFadeAnimator.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void callback(int i) {
        OnClickItemListener onClickItemListener = this.mOnClickItemListener;
        if (onClickItemListener != null) {
            if (i >= 0 && i <= 8) {
                onClickItemListener.onClickNumber(i + 1);
            }
            if (i == 10) {
                this.mOnClickItemListener.onClickNumber(0);
            }
            if (i == 9) {
                this.mOnClickItemListener.onClickLeft();
            }
            if (i == 11) {
                this.mOnClickItemListener.onClickRight();
            }
        }
    }

    private void handleActionDown(MotionEvent motionEvent) {
        if (!this.mAccessibilityManagerService.isTouchExplorationEnabled()) {
            this.mTouchCell = checkForNewHit(motionEvent.getX(), motionEvent.getY());
            Cell cell = this.mTouchCell;
            if (cell != null) {
                int touchIndex = getTouchIndex(cell);
                this.mExploreByTouchHelper.invalidateRoot();
                if (this.mEnableHapticFeedback && touchIndex != -1) {
                    setTouchFeedback();
                }
            } else {
                this.mIndex = -1;
            }
        }
        this.mShowAnimator.removeListener(this.mShowAnimatorListener);
        if (this.mFadeAnimator.isRunning()) {
            this.mFadeAnimator.end();
        }
        if (this.mShowAnimator.isRunning()) {
            this.mShowAnimator.end();
        }
        this.mShowAnimator.start();
        invalidate();
    }

    private int getTouchIndex(Cell cell) {
        this.mIndex = (cell.getRow() * 3) + cell.getColumn();
        if (this.mIndex == 9 && isEmptyStyle(this.mLeftStyle)) {
            this.mIndex = -1;
        }
        if (this.mIndex == 11 && isEmptyStyle(this.mRightStyle)) {
            this.mIndex = -1;
        }
        return this.mIndex;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getCenterXForColumn(int i) {
        float f = this.mCircleDiameter + this.mVerticalSpace;
        return getPaddingLeft() + (f / 2.0f) + (f * i) + (this.mCircleRadius / 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getCenterYForRow(int i) {
        float f = this.mCircleDiameter;
        return getPaddingTop() + (f / 2.0f) + (this.mCircleRadius / 2) + (f * i) + (this.mLineHeight * (i + 1));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Cell checkForNewHit(float f, float f2) {
        int columnHit;
        int rowHit = getRowHit(f2);
        if (rowHit >= 0 && (columnHit = getColumnHit(f)) >= 0) {
            return of(rowHit, columnHit);
        }
        return null;
    }

    private int getRowHit(float f) {
        for (int i = 0; i < 4; i++) {
            int centerYForRow = (int) getCenterYForRow(i);
            int i2 = this.mCircleDiameter;
            float f2 = this.mLineHeight;
            int i3 = (int) ((centerYForRow - (i2 / 2)) - (f2 / 2.0f));
            int i4 = (int) (centerYForRow + (i2 / 2) + (f2 / 2.0f));
            if (i3 <= f && f <= i4) {
                return i;
            }
        }
        return -1;
    }

    private int getColumnHit(float f) {
        for (int i = 0; i < 3; i++) {
            int centerXForColumn = (int) getCenterXForColumn(i);
            int i2 = this.mCircleDiameter;
            int i3 = this.mVerticalSpace;
            int i4 = (centerXForColumn - (i2 / 2)) - (i3 / 2);
            int i5 = centerXForColumn + (i2 / 2) + (i3 / 2);
            if (i4 <= f && f <= i5) {
                return i;
            }
        }
        return -1;
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mPaint != null) {
            this.mPaint = null;
        }
        if (this.mTouchCell != null) {
            this.mTouchCell = null;
        }
        this.mDownState = false;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawPressCircle(canvas);
        for (int i = -1; i < 4; i++) {
            drawLine(canvas, i);
        }
        for (int i2 = 0; i2 < 4; i2++) {
            for (int i3 = 0; i3 < 3; i3++) {
                drawCell(canvas, i3, i2);
            }
        }
    }

    private void drawPressCircle(Canvas canvas) {
        Cell cell = this.mTouchCell;
        if (cell != null) {
            float centerXForColumn = getCenterXForColumn(cell.column);
            float centerYForRow = getCenterYForRow(this.mTouchCell.row);
            if (getTouchIndex(this.mTouchCell) != -1) {
                int i = this.mCircleRadius;
                int i2 = (int) (centerXForColumn - i);
                int i3 = (int) (centerYForRow - i);
                int i4 = (int) (i + centerXForColumn);
                int i5 = (int) (i + centerYForRow);
                canvas.save();
                float f = this.mNormalScale;
                canvas.scale(f, f, centerXForColumn, centerYForRow);
                this.mNormalCircle.setAlpha((int) (this.mNormalAlpha * 255.0f));
                this.mNormalCircle.setBounds(i2, i3, i4, i5);
                this.mNormalCircle.draw(canvas);
                canvas.restore();
                canvas.save();
                float f2 = this.mBlurScale;
                canvas.scale(f2, f2, centerXForColumn, centerYForRow);
                this.mBlurCircle.setBounds(i2, i3, i4, i5);
                this.mBlurCircle.setAlpha((int) (this.mBlurAlpha * 255.0f));
                this.mBlurCircle.draw(canvas);
                canvas.restore();
            }
        }
    }

    private void drawLine(Canvas canvas, int i) {
        float measuredWidth = getMeasuredWidth();
        float f = this.mLineWidth;
        float f2 = (measuredWidth - f) / 2.0f;
        float f3 = (this.mCircleDiameter + this.mVerticalSpace) * (i + 1);
        canvas.drawLine(f2, f3, f2 + f, f3, this.mLinePaint);
    }

    private void drawCell(Canvas canvas, int i, int i2) {
        Cell cell = this.sCells[i2][i];
        float centerXForColumn = getCenterXForColumn(i);
        float centerYForRow = getCenterYForRow(i2);
        int i3 = (i2 * 3) + i;
        if (i3 == 9) {
            drawSide(this.mLeftStyle, canvas, centerXForColumn, centerYForRow);
            return;
        }
        if (i3 == 11) {
            drawSide(this.mRightStyle, canvas, centerXForColumn, centerYForRow);
        } else if (i3 != -1) {
            canvas.drawText(cell.cellNumberStr, centerXForColumn - (this.mNumberTextPaint.measureText(cell.cellNumberStr) / 2.0f), centerYForRow - ((this.mNumberTextFontMetrics.descent + this.mNumberTextFontMetrics.ascent) / 2), this.mNumberTextPaint);
        }
    }

    private void drawSide(SideStyle sideStyle, Canvas canvas, float f, float f2) {
        if (isEmptyStyle(sideStyle)) {
            return;
        }
        if (sideStyle.mDrawable != null) {
            int intrinsicWidth = (int) (f - (sideStyle.mDrawable.getIntrinsicWidth() / 2));
            int intrinsicWidth2 = sideStyle.mDrawable.getIntrinsicWidth() + intrinsicWidth;
            int intrinsicHeight = (int) (f2 - (sideStyle.mDrawable.getIntrinsicHeight() / 2));
            sideStyle.mDrawable.setBounds(intrinsicWidth, intrinsicHeight, intrinsicWidth2, sideStyle.mDrawable.getIntrinsicHeight() + intrinsicHeight);
            sideStyle.mDrawable.draw(canvas);
            return;
        }
        if (TextUtils.isEmpty(sideStyle.mText)) {
            return;
        }
        this.mWordTextPaint.setTextSize(sideStyle.mTextSize);
        this.mWordTextPaint.setColor(sideStyle.mTextColor);
        float fMeasureText = this.mWordTextPaint.measureText(sideStyle.mText);
        this.mWordTextFontMetrics = this.mWordTextPaint.getFontMetricsInt();
        canvas.drawText(sideStyle.mText, f - (fMeasureText / 2.0f), f2 - ((this.mWordTextFontMetrics.descent + this.mWordTextFontMetrics.ascent) / 2), this.mWordTextPaint);
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        Paint paint;
        if (!z && this.mDownState && (paint = this.mPaint) != null) {
            paint.setAlpha(0);
            this.mDownState = false;
            invalidate();
        }
        super.setEnabled(z);
    }

    private void setBlurScale(float f) {
        this.mBlurScale = f;
        invalidate();
    }

    private void setNormalScale(float f) {
        this.mNormalScale = f;
        invalidate();
    }

    private void setBlurAlpha(float f) {
        this.mBlurAlpha = f;
        invalidate();
    }

    private void setNormalAlpha(float f) {
        this.mNormalAlpha = f;
        invalidate();
    }

    public void setOnClickItemListener(OnClickItemListener onClickItemListener) {
        this.mOnClickItemListener = onClickItemListener;
    }

    public void setLeftStyle(SideStyle sideStyle) {
        this.mLeftStyle = sideStyle;
        this.mExploreByTouchHelper.invalidateVirtualView(9);
        invalidate();
    }

    public void setRightStyle(SideStyle sideStyle) {
        this.mRightStyle = sideStyle;
        this.mExploreByTouchHelper.invalidateVirtualView(11);
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEmptyStyle(SideStyle sideStyle) {
        return sideStyle == null || (sideStyle.mDrawable == null && TextUtils.isEmpty(sideStyle.mText));
    }

    public boolean isTactileFeedbackEnabled() {
        return this.mEnableHapticFeedback;
    }

    public void setTactileFeedbackEnabled(boolean z) {
        this.mEnableHapticFeedback = z;
    }

    @Override // android.view.View
    public boolean onHoverEvent(MotionEvent motionEvent) {
        if (this.mAccessibilityManagerService.isTouchExplorationEnabled()) {
            int action = motionEvent.getAction();
            if (action == 7) {
                motionEvent.setAction(2);
            } else if (action == 9) {
                motionEvent.setAction(0);
            } else if (action == 10) {
                motionEvent.setAction(1);
            }
            onTouchEvent(motionEvent);
            motionEvent.setAction(action);
        }
        return super.onHoverEvent(motionEvent);
    }

    @Override // android.view.View
    protected boolean dispatchHoverEvent(MotionEvent motionEvent) {
        return this.mExploreByTouchHelper.dispatchHoverEvent(motionEvent) | super.dispatchHoverEvent(motionEvent);
    }

    private final class PatternExploreByTouchHelper extends ExploreByTouchHelper {
        private Rect mTempRect;

        public PatternExploreByTouchHelper(View view) {
            super(view);
            this.mTempRect = new Rect();
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected int getVirtualViewAt(float f, float f2) {
            return getVirtualViewIdForHit(f, f2);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void getVisibleVirtualViews(List<Integer> list) {
            for (int i = 0; i < getItemCounts(); i++) {
                list.add(Integer.valueOf(i));
            }
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateEventForVirtualView(int i, AccessibilityEvent accessibilityEvent) {
            accessibilityEvent.getText().add(getItemDescription(i));
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected void onPopulateNodeForVirtualView(int i, @NonNull AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
            accessibilityNodeInfoCompat.setContentDescription(getItemDescription(i));
            accessibilityNodeInfoCompat.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK);
            accessibilityNodeInfoCompat.setClickable(true);
            accessibilityNodeInfoCompat.setBoundsInParent(getBoundsForVirtualView(i));
        }

        @Override // androidx.core.view.AccessibilityDelegateCompat
        public void onPopulateAccessibilityEvent(View view, AccessibilityEvent accessibilityEvent) {
            super.onPopulateAccessibilityEvent(view, accessibilityEvent);
        }

        @Override // androidx.customview.widget.ExploreByTouchHelper
        protected boolean onPerformActionForVirtualView(int i, int i2, Bundle bundle) {
            if (i2 != 16) {
                return false;
            }
            return onItemClicked(i);
        }

        boolean onItemClicked(int i) {
            invalidateVirtualView(i);
            if (ColorNumericKeyboard.this.isEnabled()) {
                ColorNumericKeyboard.this.callback(i);
                ColorNumericKeyboard.this.announceForAccessibility(getItemDescription(i));
            }
            sendEventForVirtualView(i, 1);
            return true;
        }

        private Rect getBoundsForVirtualView(int i) {
            int centerYForRow;
            Rect rect = this.mTempRect;
            int centerXForColumn = 0;
            if (i != -1) {
                Cell cellOf = ColorNumericKeyboard.this.of(i / 3, i % 3);
                centerXForColumn = (int) ColorNumericKeyboard.this.getCenterXForColumn(cellOf.column);
                centerYForRow = (int) ColorNumericKeyboard.this.getCenterYForRow(cellOf.row);
            } else {
                centerYForRow = 0;
            }
            rect.left = centerXForColumn - ColorNumericKeyboard.this.mCircleRadius;
            rect.right = centerXForColumn + ColorNumericKeyboard.this.mCircleRadius;
            rect.top = centerYForRow - ColorNumericKeyboard.this.mCircleRadius;
            rect.bottom = centerYForRow + ColorNumericKeyboard.this.mCircleRadius;
            return rect;
        }

        private int getVirtualViewIdForHit(float f, float f2) {
            Cell cellCheckForNewHit = ColorNumericKeyboard.this.checkForNewHit(f, f2);
            if (cellCheckForNewHit == null) {
                return -1;
            }
            int column = cellCheckForNewHit.getColumn() + (cellCheckForNewHit.getRow() * 3);
            if (column == 9) {
                ColorNumericKeyboard colorNumericKeyboard = ColorNumericKeyboard.this;
                if (colorNumericKeyboard.isEmptyStyle(colorNumericKeyboard.mLeftStyle)) {
                    column = -1;
                }
            }
            if (column != 11) {
                return column;
            }
            ColorNumericKeyboard colorNumericKeyboard2 = ColorNumericKeyboard.this;
            if (colorNumericKeyboard2.isEmptyStyle(colorNumericKeyboard2.mRightStyle)) {
                return -1;
            }
            return column;
        }

        public int getItemCounts() {
            ColorNumericKeyboard colorNumericKeyboard = ColorNumericKeyboard.this;
            int i = colorNumericKeyboard.isEmptyStyle(colorNumericKeyboard.mLeftStyle) ? 10 : 11;
            ColorNumericKeyboard colorNumericKeyboard2 = ColorNumericKeyboard.this;
            return colorNumericKeyboard2.isEmptyStyle(colorNumericKeyboard2.mRightStyle) ? i - 1 : i;
        }

        public CharSequence getItemDescription(int i) {
            if (i == 9) {
                ColorNumericKeyboard colorNumericKeyboard = ColorNumericKeyboard.this;
                if (!colorNumericKeyboard.isEmptyStyle(colorNumericKeyboard.mLeftStyle)) {
                    return ColorNumericKeyboard.this.mLeftStyle.mDescription;
                }
            }
            if (i == 11) {
                ColorNumericKeyboard colorNumericKeyboard2 = ColorNumericKeyboard.this;
                if (!colorNumericKeyboard2.isEmptyStyle(colorNumericKeyboard2.mRightStyle)) {
                    return ColorNumericKeyboard.this.mRightStyle.mDescription;
                }
            }
            if (i == -1) {
                return getClass().getSimpleName();
            }
            return ColorNumericKeyboard.this.mKeyboardNumbers[i] + "";
        }
    }

    public static class SideStyle {
        private String mDescription;
        private Drawable mDrawable;
        private String mText;
        private int mTextColor;
        private float mTextSize;

        private SideStyle(Builder builder) {
            this.mDrawable = builder.mDrawable;
            this.mText = builder.mText;
            this.mTextColor = builder.mTextColor;
            this.mTextSize = builder.mTextSize;
            this.mDescription = builder.mDescription;
        }

        public static class Builder {
            private String mDescription;
            private Drawable mDrawable;
            private String mText;
            private int mTextColor;
            private float mTextSize;

            public Builder drawable(Drawable drawable) {
                this.mDrawable = drawable;
                return this;
            }

            public Builder text(String str) {
                this.mText = str;
                return this;
            }

            public Builder textColor(int i) {
                this.mTextColor = i;
                return this;
            }

            public Builder textSize(float f) {
                this.mTextSize = f;
                return this;
            }

            public Builder description(String str) {
                this.mDescription = str;
                return this;
            }

            public SideStyle build() {
                return new SideStyle(this);
            }
        }
    }
}
