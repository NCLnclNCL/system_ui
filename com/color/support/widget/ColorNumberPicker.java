package com.color.support.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.Scroller;
import androidx.annotation.ColorInt;
import androidx.annotation.FloatRange;
import androidx.annotation.NonNull;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHapticFeedbackConstants;
import com.color.support.util.ColorSoundLoadUtil;
import com.color.support.util.MathUtils;
import com.coloros.systemui.common.CommonConst;
import com.oppo.util.ColorOSHapticFeedbackUtils;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNumberPicker extends LinearLayout {
    public static final int ALIGN_LEFT = 1;
    public static final int ALIGN_MIDDLE = 0;
    public static final int ALIGN_RIGHT = 2;
    private static final long DEFAULT_LONG_PRESS_UPDATE_INTERVAL = 300;
    private static final int MSG_PLAY_EFFECT = 0;
    private static final int MSG_TALKBACK_VALUE_CHANGE = 1;
    private static final int SELECTOR_ADJUSTMENT_DURATION_MILLIS = 800;
    public static final int SELECTOR_INDEX_IGNORE = Integer.MIN_VALUE;
    private static final int SELECTOR_MAX_FLING_VELOCITY_ADJUSTMENT = 8;
    private static final int SELECTOR_WHEEL_ITEM_COUNT_DEFAULT = 5;
    private static final int SIZE_UNSPECIFIED = -1;
    private static final int SNAP_SCROLL_DURATION = 300;
    private static final String TAG = "ColorNumberPicker";
    private static final float TOP_AND_BOTTOM_FADING_EDGE_STRENGTH = 0.9f;
    private static final int VELOCITY_SPEED_UP_RATIO = 2;
    private AccessibilityManager mAccessibilityManager;
    private AccessibilityNodeProviderImpl mAccessibilityNodeProvider;
    private final Scroller mAdjustScroller;
    private int mAlignPosition;
    private int mAlphaEnd;
    private int mAlphaStart;
    private int mBlueEnd;
    private int mBlueStart;
    private int mBottomSelectionDividerBottom;
    private ChangeCurrentByOneFromLongPressCommand mChangeCurrentByOneFromLongPressCommand;
    private int mClickSoundId;
    private int mCurrentScrollOffset;
    private boolean mDecrementVirtualButtonPressed;
    private String[] mDisplayedValues;
    private final Scroller mFlingScroller;
    private int mFocusTextSize;
    private Formatter mFormatter;
    private int mGradientPositionBottom;
    private int mGradientPositionTop;
    private int mGreenEnd;
    private int mGreenStart;
    private Handler mHandler;
    private boolean mIgnorable;
    private float mIgnoreBarHeight;
    private float mIgnoreBarSpacing;
    private float mIgnoreBarWidth;
    private boolean mIncrementVirtualButtonPressed;
    private int mInitialScrollOffset;
    private long mLastDownEventTime;
    private float mLastDownEventY;
    private float mLastDownOrMoveEventY;
    private int mLastHandledDownDpadKeyCode;
    private int mLastHoveredChildVirtualViewId;
    private long mLongPressUpdateInterval;
    private final int mMaxHeight;
    private int mMaxValue;
    private int mMaxWidth;
    private int mMaximumFlingVelocity;
    private final int mMinHeight;
    private int mMinValue;
    private final int mMinWidth;
    private int mMinimumFlingVelocity;
    private float mNormalTextBottom;
    private final int mNormalTextSize;
    private float mNormalTextTop;
    private int mNumberPickerPaddingLeft;
    private int mNumberPickerPaddingRight;
    private OnScrollListener mOnScrollListener;
    private OnValueChangeListener mOnValueChangeListener;
    private boolean mPerformClickOnTap;
    private final PressedStateHelper mPressedStateHelper;
    private int mPreviousScrollerY;
    private int mRedEnd;
    private int mRedStart;
    private int mScrollState;
    private int mSelectorElementHeight;
    private final SparseArray<String> mSelectorIndexToStringCache;
    private int[] mSelectorIndices;
    private int mSelectorItemCount;
    private int mSelectorMiddleItemIndex;
    private int mSelectorTextGapHeight;
    private final Paint mSelectorWheelPaint;
    private ColorSoundLoadUtil mSoundUtil;
    private String mTalkbackSuffix;
    private int mTopSelectionDividerTop;
    private HandlerThread mTouchEffectThread;
    private int mTouchSlop;
    private TwoDigitFormatter mTwoDigitFormatter;
    private int mValue;
    private VelocityTracker mVelocityTracker;
    private int mVisualWidth;
    private boolean mWrapSelectorWheel;
    private boolean mWrapSelectorWheelPreferred;

    public interface Formatter {
        String format(int i);
    }

    public interface OnScrollListener {
        public static final int SCROLL_STATE_FLING = 2;
        public static final int SCROLL_STATE_IDLE = 0;
        public static final int SCROLL_STATE_TOUCH_SCROLL = 1;

        void onScrollStateChange(ColorNumberPicker colorNumberPicker, int i);
    }

    public interface OnValueChangeListener {
        void onValueChange(ColorNumberPicker colorNumberPicker, int i, int i2);
    }

    private int gradualChange(int i, int i2, float f) {
        return i2 - ((int) (((i2 - i) * 2) * f));
    }

    @Override // android.view.View
    protected float getBottomFadingEdgeStrength() {
        return 0.9f;
    }

    @Override // android.view.View
    protected float getTopFadingEdgeStrength() {
        return 0.9f;
    }

    public ColorNumberPicker(Context context) {
        this(context, null);
    }

    public ColorNumberPicker(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorNumberPickerStyle);
    }

    public ColorNumberPicker(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorNumberPicker(Context context, AttributeSet attributeSet, int i, int i2) {
        int i3;
        int i4;
        super(context, attributeSet, i, i2);
        this.mSelectorIndexToStringCache = new SparseArray<>();
        this.mWrapSelectorWheelPreferred = true;
        this.mLongPressUpdateInterval = 300L;
        this.mInitialScrollOffset = Integer.MIN_VALUE;
        this.mScrollState = 0;
        this.mLastHandledDownDpadKeyCode = -1;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        context.setTheme(R.style.ColorNumberPicker);
        this.mAccessibilityManager = (AccessibilityManager) getContext().getSystemService("accessibility");
        this.mSoundUtil = ColorSoundLoadUtil.getInstance();
        this.mClickSoundId = this.mSoundUtil.loadSoundFile(context, R.raw.color_numberpicker_click);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorNumberPicker, i, 0);
        this.mSelectorItemCount = typedArrayObtainStyledAttributes.getInteger(R.styleable.ColorNumberPicker_colorPickerRowNumber, 5);
        int i5 = this.mSelectorItemCount;
        this.mSelectorMiddleItemIndex = i5 / 2;
        this.mSelectorIndices = new int[i5];
        this.mMinHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_internalMinHeight, -1);
        this.mMaxHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_internalMaxHeight, -1);
        int i6 = this.mMinHeight;
        if (i6 != -1 && (i4 = this.mMaxHeight) != -1 && i6 > i4) {
            throw new IllegalArgumentException("minHeight > maxHeight");
        }
        this.mMinWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_internalMinWidth, -1);
        this.mMaxWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_internalMaxWidth, -1);
        int i7 = this.mMinWidth;
        if (i7 != -1 && (i3 = this.mMaxWidth) != -1 && i7 > i3) {
            throw new IllegalArgumentException("minWidth > maxWidth");
        }
        this.mAlignPosition = typedArrayObtainStyledAttributes.getInteger(R.styleable.ColorNumberPicker_colorPickerAlignPosition, -1);
        this.mFocusTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_focusTextSize, -1);
        this.mNormalTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_startTextSize, -1);
        this.mVisualWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_colorPickerVisualWidth, -1);
        this.mNumberPickerPaddingLeft = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_colorNOPickerPaddingLeft, 0);
        this.mNumberPickerPaddingRight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorNumberPicker_colorNOPickerPaddingRight, 0);
        setGradientColor(typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumberPicker_colorNormalTextColor, -1), typedArrayObtainStyledAttributes.getColor(R.styleable.ColorNumberPicker_colorFocusTextColor, -1));
        typedArrayObtainStyledAttributes.recycle();
        this.mIgnoreBarWidth = getResources().getDimension(R.dimen.color_numberpicker_ignore_bar_width);
        this.mIgnoreBarHeight = getResources().getDimension(R.dimen.color_numberpicker_ignore_bar_height);
        this.mIgnoreBarSpacing = getResources().getDimension(R.dimen.color_numberpicker_ignore_bar_spacing);
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        this.mTouchSlop = viewConfiguration.getScaledTouchSlop();
        this.mMinimumFlingVelocity = viewConfiguration.getScaledMinimumFlingVelocity();
        this.mMaximumFlingVelocity = viewConfiguration.getScaledMaximumFlingVelocity() / 8;
        Paint paint = new Paint();
        paint.setTextSize(this.mNormalTextSize);
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fontMetrics = paint.getFontMetrics();
        paint.setTypeface(Typeface.create("sys-sans-en", 0));
        this.mNormalTextTop = fontMetrics.top;
        this.mNormalTextBottom = fontMetrics.bottom;
        this.mSelectorWheelPaint = paint;
        this.mFlingScroller = new Scroller(getContext(), null, true);
        this.mAdjustScroller = new Scroller(getContext(), new DecelerateInterpolator(2.5f));
        if (getImportantForAccessibility() == 0) {
            setImportantForAccessibility(1);
        }
        this.mPressedStateHelper = new PressedStateHelper();
        setWillNotDraw(false);
        setVerticalScrollBarEnabled(false);
    }

    private static String formatNumberWithLocale(int i) {
        return String.format(Locale.getDefault(), "%d", Integer.valueOf(i));
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        if (z) {
            initializeSelectorWheel();
            initializeFadingEdges();
        }
        initColorGradientRes();
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(makeMeasureSpec(i, this.mMaxWidth), makeMeasureSpec(i2, this.mMaxHeight));
        setMeasuredDimension(resolveSizeAndStateRespectingMinSize(this.mMinWidth, getMeasuredWidth(), i) + ((this.mNumberPickerPaddingRight + this.mNumberPickerPaddingLeft) * 2), resolveSizeAndStateRespectingMinSize(this.mMinHeight, getMeasuredHeight(), i2));
    }

    private boolean moveToFinalScrollerPosition(Scroller scroller) {
        scroller.forceFinished(true);
        int finalY = scroller.getFinalY() - scroller.getCurrY();
        int i = this.mInitialScrollOffset - ((this.mCurrentScrollOffset + finalY) % this.mSelectorElementHeight);
        if (i == 0) {
            return false;
        }
        int iAbs = Math.abs(i);
        int i2 = this.mSelectorElementHeight;
        if (iAbs > i2 / 2) {
            i = i > 0 ? i - i2 : i + i2;
        }
        scrollBy(0, finalY + i);
        return true;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled() || motionEvent.getActionMasked() != 0) {
            return false;
        }
        removeAllCallbacks();
        float y = motionEvent.getY();
        this.mLastDownEventY = y;
        this.mLastDownOrMoveEventY = y;
        this.mLastDownEventTime = motionEvent.getEventTime();
        this.mPerformClickOnTap = false;
        float f = this.mLastDownEventY;
        if (f < this.mTopSelectionDividerTop) {
            if (this.mScrollState == 0) {
                this.mPressedStateHelper.buttonPressDelayed(2);
            }
        } else if (f > this.mBottomSelectionDividerBottom && this.mScrollState == 0) {
            this.mPressedStateHelper.buttonPressDelayed(1);
        }
        getParent().requestDisallowInterceptTouchEvent(true);
        if (!this.mFlingScroller.isFinished()) {
            this.mFlingScroller.forceFinished(true);
            this.mAdjustScroller.forceFinished(true);
            onScrollStateChange(0);
        } else if (!this.mAdjustScroller.isFinished()) {
            this.mFlingScroller.forceFinished(true);
            this.mAdjustScroller.forceFinished(true);
        } else {
            float f2 = this.mLastDownEventY;
            if (f2 < this.mTopSelectionDividerTop) {
                postChangeCurrentByOneFromLongPress(false, ViewConfiguration.getLongPressTimeout());
            } else if (f2 > this.mBottomSelectionDividerBottom) {
                postChangeCurrentByOneFromLongPress(true, ViewConfiguration.getLongPressTimeout());
            } else {
                this.mPerformClickOnTap = true;
            }
        }
        return true;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled()) {
            return false;
        }
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        this.mVelocityTracker.addMovement(motionEvent);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1) {
            removeChangeCurrentByOneFromLongPress();
            this.mPressedStateHelper.cancel();
            VelocityTracker velocityTracker = this.mVelocityTracker;
            velocityTracker.computeCurrentVelocity(1000, this.mMaximumFlingVelocity);
            int yVelocity = (int) velocityTracker.getYVelocity();
            if (Math.abs(yVelocity) > this.mMinimumFlingVelocity) {
                fling(yVelocity * 2);
                onScrollStateChange(2);
            } else {
                int y = (int) motionEvent.getY();
                int iAbs = (int) Math.abs(y - this.mLastDownEventY);
                long eventTime = motionEvent.getEventTime() - this.mLastDownEventTime;
                if (iAbs <= this.mTouchSlop && eventTime < ViewConfiguration.getTapTimeout()) {
                    if (this.mPerformClickOnTap) {
                        this.mPerformClickOnTap = false;
                        performClick();
                    } else {
                        int i = (y / this.mSelectorElementHeight) - this.mSelectorMiddleItemIndex;
                        if (i > 0) {
                            changeValueByOne(true);
                            this.mPressedStateHelper.buttonTapped(1);
                        } else if (i < 0) {
                            changeValueByOne(false);
                            this.mPressedStateHelper.buttonTapped(2);
                        }
                        ensureScrollWheelAdjusted();
                    }
                } else {
                    ensureScrollWheelAdjusted();
                }
                onScrollStateChange(0);
            }
            this.mVelocityTracker.recycle();
            this.mVelocityTracker = null;
        } else if (actionMasked == 2) {
            float y2 = motionEvent.getY();
            if (this.mScrollState != 1) {
                if (((int) Math.abs(y2 - this.mLastDownEventY)) > this.mTouchSlop) {
                    removeAllCallbacks();
                    onScrollStateChange(1);
                }
            } else {
                scrollBy(0, (int) (y2 - this.mLastDownOrMoveEventY));
                invalidate();
            }
            this.mLastDownOrMoveEventY = y2;
        } else if (actionMasked == 3) {
            ensureScrollWheelAdjusted();
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1 || actionMasked == 3) {
            removeAllCallbacks();
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        int keyCode = keyEvent.getKeyCode();
        if (keyCode == 19 || keyCode == 20) {
            int action = keyEvent.getAction();
            if (action == 0) {
                if (!this.mWrapSelectorWheel) {
                    if (keyCode == 20) {
                    }
                }
                requestFocus();
                this.mLastHandledDownDpadKeyCode = keyCode;
                removeAllCallbacks();
                if (this.mFlingScroller.isFinished()) {
                    changeValueByOne(keyCode == 20);
                }
                return true;
            }
            if (action == 1 && this.mLastHandledDownDpadKeyCode == keyCode) {
                this.mLastHandledDownDpadKeyCode = -1;
                return true;
            }
        } else if (keyCode == 23 || keyCode == 66) {
            removeAllCallbacks();
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTrackballEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1 || actionMasked == 3) {
            removeAllCallbacks();
        }
        return super.dispatchTrackballEvent(motionEvent);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected boolean dispatchHoverEvent(MotionEvent motionEvent) {
        if (this.mAccessibilityManager.isEnabled()) {
            int actionMasked = motionEvent.getActionMasked();
            AccessibilityNodeProviderImpl accessibilityNodeProviderImpl = (AccessibilityNodeProviderImpl) getAccessibilityNodeProvider();
            if (actionMasked == 7) {
                int i = this.mLastHoveredChildVirtualViewId;
                if (i != 0 && i != -1) {
                    accessibilityNodeProviderImpl.sendAccessibilityEventForVirtualView(i, 256);
                    accessibilityNodeProviderImpl.sendAccessibilityEventForVirtualView(0, 128);
                    this.mLastHoveredChildVirtualViewId = 0;
                    accessibilityNodeProviderImpl.performAction(0, 64, null);
                }
            } else if (actionMasked == 9) {
                accessibilityNodeProviderImpl.sendAccessibilityEventForVirtualView(0, 128);
                this.mLastHoveredChildVirtualViewId = 0;
                accessibilityNodeProviderImpl.performAction(0, 64, null);
            } else if (actionMasked == 10) {
                accessibilityNodeProviderImpl.sendAccessibilityEventForVirtualView(0, 256);
                this.mLastHoveredChildVirtualViewId = -1;
            }
        }
        return false;
    }

    @Override // android.view.View
    public void computeScroll() {
        Scroller scroller = this.mFlingScroller;
        if (scroller.isFinished()) {
            scroller = this.mAdjustScroller;
            if (scroller.isFinished()) {
                return;
            }
        }
        scroller.computeScrollOffset();
        int currY = scroller.getCurrY();
        if (this.mPreviousScrollerY == 0) {
            this.mPreviousScrollerY = scroller.getStartY();
        }
        scrollBy(0, currY - this.mPreviousScrollerY);
        this.mPreviousScrollerY = currY;
        if (scroller.isFinished()) {
            onScrollerFinished(scroller);
        } else {
            invalidate();
        }
    }

    @Override // android.view.View
    public void scrollBy(int i, int i2) {
        int i3;
        int[] iArr = this.mSelectorIndices;
        int i4 = this.mCurrentScrollOffset;
        if (!this.mWrapSelectorWheel && i2 > 0 && iArr[this.mSelectorMiddleItemIndex] <= this.mMinValue) {
            this.mCurrentScrollOffset = this.mInitialScrollOffset;
            return;
        }
        if (!this.mWrapSelectorWheel && i2 < 0 && iArr[this.mSelectorMiddleItemIndex] >= this.mMaxValue) {
            this.mCurrentScrollOffset = this.mInitialScrollOffset;
            return;
        }
        this.mCurrentScrollOffset += i2;
        while (true) {
            int i5 = this.mCurrentScrollOffset;
            if (i5 - this.mInitialScrollOffset <= this.mSelectorTextGapHeight) {
                break;
            }
            this.mCurrentScrollOffset = i5 - this.mSelectorElementHeight;
            decrementSelectorIndices(iArr);
            setValueInternal(iArr[this.mSelectorMiddleItemIndex], true);
            if (!this.mWrapSelectorWheel && iArr[this.mSelectorMiddleItemIndex] <= this.mMinValue) {
                this.mCurrentScrollOffset = this.mInitialScrollOffset;
            }
        }
        while (true) {
            i3 = this.mCurrentScrollOffset;
            if (i3 - this.mInitialScrollOffset >= (-this.mSelectorTextGapHeight)) {
                break;
            }
            this.mCurrentScrollOffset = i3 + this.mSelectorElementHeight;
            incrementSelectorIndices(iArr);
            setValueInternal(iArr[this.mSelectorMiddleItemIndex], true);
            if (!this.mWrapSelectorWheel && iArr[this.mSelectorMiddleItemIndex] >= this.mMaxValue) {
                this.mCurrentScrollOffset = this.mInitialScrollOffset;
            }
        }
        if (i4 != i3) {
            onScrollChanged(0, i3, 0, i4);
        }
    }

    @Override // android.view.View
    protected int computeVerticalScrollOffset() {
        return this.mCurrentScrollOffset;
    }

    @Override // android.view.View
    protected int computeVerticalScrollRange() {
        return ((this.mMaxValue - this.mMinValue) + 1) * this.mSelectorElementHeight;
    }

    @Override // android.view.View
    protected int computeVerticalScrollExtent() {
        return getHeight();
    }

    public void setOnValueChangedListener(OnValueChangeListener onValueChangeListener) {
        this.mOnValueChangeListener = onValueChangeListener;
    }

    public void setOnScrollListener(OnScrollListener onScrollListener) {
        this.mOnScrollListener = onScrollListener;
    }

    public void setFormatter(Formatter formatter) {
        if (formatter == this.mFormatter) {
            return;
        }
        this.mFormatter = formatter;
        initializeSelectorWheelIndices();
    }

    public void setTwoDigitFormatter() {
        if (this.mTwoDigitFormatter == null) {
            this.mTwoDigitFormatter = new TwoDigitFormatter();
        }
        this.mFormatter = this.mTwoDigitFormatter;
    }

    public void setOnLongPressUpdateInterval(long j) {
        this.mLongPressUpdateInterval = j;
    }

    public int getValue() {
        return this.mValue;
    }

    public void setValue(int i) {
        setValueInternal(i, false);
    }

    public int getMinValue() {
        return this.mMinValue;
    }

    public void setMinValue(int i) {
        if (this.mMinValue == i) {
            return;
        }
        if (i < 0) {
            throw new IllegalArgumentException("minValue must be >= 0");
        }
        this.mMinValue = i;
        int i2 = this.mMinValue;
        if (i2 > this.mValue) {
            this.mValue = i2;
        }
        initializeSelectorWheelIndices();
        invalidate();
    }

    public void setSelectorTextColor(@ColorInt int i, @ColorInt int i2) {
        setGradientColor(i, i2);
        invalidate();
    }

    private void updateWrapSelectorWheel() {
        this.mWrapSelectorWheel = (this.mMaxValue - this.mMinValue >= this.mSelectorIndices.length) && this.mWrapSelectorWheelPreferred;
    }

    public boolean getWrapSelectorWheel() {
        return this.mWrapSelectorWheel;
    }

    public void setWrapSelectorWheel(boolean z) {
        this.mWrapSelectorWheelPreferred = z;
        updateWrapSelectorWheel();
    }

    public int getMaxValue() {
        return this.mMaxValue;
    }

    public void setMaxValue(int i) {
        if (this.mMaxValue == i) {
            return;
        }
        if (i < 0) {
            throw new IllegalArgumentException("maxValue must be >= 0");
        }
        this.mMaxValue = i;
        int i2 = this.mMaxValue;
        if (i2 < this.mValue) {
            this.mValue = i2;
        }
        initializeSelectorWheelIndices();
        invalidate();
    }

    public String[] getDisplayedValues() {
        return this.mDisplayedValues;
    }

    public void setDisplayedValues(String[] strArr) {
        if (this.mDisplayedValues == strArr) {
            return;
        }
        this.mDisplayedValues = strArr;
        initializeSelectorWheelIndices();
    }

    public void setPickerRowNumber(int i) {
        this.mSelectorItemCount = i;
        this.mSelectorMiddleItemIndex = i / 2;
        this.mSelectorIndices = new int[this.mSelectorItemCount];
    }

    public void setAlignPosition(int i) {
        this.mAlignPosition = i;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mTouchEffectThread = new HandlerThread("touchEffect", -16);
        this.mTouchEffectThread.start();
        this.mHandler = new TouchEffectHandler(this.mTouchEffectThread.getLooper());
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeAllCallbacks();
        HandlerThread handlerThread = this.mTouchEffectThread;
        if (handlerThread != null) {
            handlerThread.quit();
            this.mTouchEffectThread = null;
        }
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onDraw(Canvas canvas) {
        int iGradualChange;
        int iGradualChange2;
        int iGradualChange3;
        int iGradualChange4;
        int i;
        int i2;
        int i3;
        int i4 = 2;
        float right = (getRight() - getLeft()) / 2;
        int i5 = this.mCurrentScrollOffset;
        int i6 = this.mVisualWidth;
        if (i6 != -1 && i6 < getRight() - getLeft() && (i2 = this.mAlignPosition) != 0) {
            if (i2 == 1) {
                i3 = this.mVisualWidth / 2;
            } else if (i2 == 2) {
                int right2 = getRight() - getLeft();
                int i7 = this.mVisualWidth;
                i3 = (right2 - i7) + (i7 / 2);
            }
            right = i3;
        }
        int i8 = this.mNumberPickerPaddingLeft;
        if (i8 != 0) {
            right += i8;
        }
        int i9 = this.mNumberPickerPaddingRight;
        if (i9 != 0) {
            right -= i9;
        }
        float f = right;
        int[] iArr = this.mSelectorIndices;
        int i10 = 0;
        int i11 = i5;
        while (i10 < iArr.length) {
            int i12 = iArr[i10];
            if (i11 > this.mGradientPositionTop && i11 < this.mGradientPositionBottom) {
                float gradientCoeff = getGradientCoeff(i11);
                iGradualChange = gradualChange(this.mAlphaStart, this.mAlphaEnd, gradientCoeff);
                iGradualChange2 = gradualChange(this.mRedStart, this.mRedEnd, gradientCoeff);
                iGradualChange3 = gradualChange(this.mGreenStart, this.mGreenEnd, gradientCoeff);
                iGradualChange4 = gradualChange(this.mBlueStart, this.mBlueEnd, gradientCoeff);
            } else {
                iGradualChange = this.mAlphaStart;
                iGradualChange2 = this.mRedStart;
                iGradualChange3 = this.mGreenStart;
                iGradualChange4 = this.mBlueStart;
            }
            int iArgb = Color.argb(iGradualChange, iGradualChange2, iGradualChange3, iGradualChange4);
            int i13 = this.mNormalTextSize;
            float fGradualChangeTextSize = gradualChangeTextSize(i13, this.mFocusTextSize, i13, i13, i11);
            this.mSelectorWheelPaint.setColor(iArgb);
            this.mSelectorWheelPaint.setTextSize(fGradualChangeTextSize);
            if (i12 != Integer.MIN_VALUE) {
                if (i10 == this.mSelectorMiddleItemIndex) {
                    Paint.FontMetrics fontMetrics = this.mSelectorWheelPaint.getFontMetrics();
                    i = ((int) ((((i11 + i11) + this.mSelectorElementHeight) - fontMetrics.top) - fontMetrics.bottom)) / i4;
                } else {
                    i = ((int) ((((i11 + i11) + this.mSelectorElementHeight) - this.mNormalTextTop) - this.mNormalTextBottom)) / i4;
                }
                canvas.drawText(this.mSelectorIndexToStringCache.get(i12), f, i, this.mSelectorWheelPaint);
            } else {
                float f2 = fGradualChangeTextSize / this.mFocusTextSize;
                for (float f3 = -0.5f; f3 < 1.0f; f3 += 1.0f) {
                    float f4 = this.mIgnoreBarWidth;
                    float f5 = (this.mIgnoreBarSpacing + f4) * f3 * f2;
                    float f6 = this.mIgnoreBarHeight * f2;
                    float f7 = f5 + f;
                    float f8 = (f4 * f2) / 2.0f;
                    float f9 = i11;
                    int i14 = this.mSelectorElementHeight;
                    float f10 = f6 / 2.0f;
                    canvas.drawRect(f7 - f8, ((i14 / 2.0f) + f9) - f10, f8 + f7, f9 + (i14 / 2.0f) + f10, this.mSelectorWheelPaint);
                }
            }
            i11 += this.mSelectorElementHeight;
            i10++;
            i4 = 2;
        }
    }

    private int getGradientCoeff(int i) {
        return Math.abs((i - this.mInitialScrollOffset) - (this.mSelectorMiddleItemIndex * this.mSelectorElementHeight)) / this.mSelectorElementHeight;
    }

    private float gradualChangeTextSize(int i, int i2, int i3, int i4, int i5) {
        float f;
        float f2;
        float f3;
        int i6 = this.mInitialScrollOffset;
        int i7 = this.mSelectorMiddleItemIndex;
        int i8 = this.mSelectorElementHeight;
        int i9 = (i7 * i8) + i6;
        int length = ((this.mSelectorIndices.length - 1) * i8) + i6;
        double d = i5;
        double d2 = i9;
        if (d > d2 - (((double) i8) * 0.5d) && d < d2 + (((double) i8) * 0.5d)) {
            return i2 - ((((i2 - i) * 2.0f) * Math.abs(i5 - i9)) / this.mSelectorElementHeight);
        }
        int i10 = this.mSelectorElementHeight;
        if (i5 <= i9 - i10) {
            f = i3;
            f2 = (i4 - i3) * 1.0f;
            f3 = i5 - i6;
        } else {
            if (i5 < i9 + i10) {
                return i4;
            }
            f = i3;
            f2 = (i4 - i3) * 1.0f;
            f3 = length - i5;
        }
        return f + (((f2 * f3) / i10) / 2.0f);
    }

    @Override // android.view.View
    public AccessibilityNodeProvider getAccessibilityNodeProvider() {
        if (this.mAccessibilityNodeProvider == null) {
            this.mAccessibilityNodeProvider = new AccessibilityNodeProviderImpl();
        }
        return this.mAccessibilityNodeProvider;
    }

    @FloatRange(from = 0.0d, fromInclusive = false)
    public float getTextSize() {
        return this.mSelectorWheelPaint.getTextSize();
    }

    private int makeMeasureSpec(int i, int i2) {
        if (i2 == -1) {
            return i;
        }
        int size = View.MeasureSpec.getSize(i);
        int mode = View.MeasureSpec.getMode(i);
        if (mode == Integer.MIN_VALUE) {
            return View.MeasureSpec.makeMeasureSpec(Math.min(size, i2), CommonConst.MATCH_OPPO_FREEZE_APP);
        }
        if (mode == 0) {
            return View.MeasureSpec.makeMeasureSpec(i2, CommonConst.MATCH_OPPO_FREEZE_APP);
        }
        if (mode == 1073741824) {
            return i;
        }
        throw new IllegalArgumentException("Unknown measure mode: " + mode);
    }

    private int resolveSizeAndStateRespectingMinSize(int i, int i2, int i3) {
        return i != -1 ? resolveSizeAndState(Math.max(i, i2), i3, 0) : i2;
    }

    private void initializeSelectorWheelIndices() {
        this.mSelectorIndexToStringCache.clear();
        int[] iArr = this.mSelectorIndices;
        int value = getValue();
        for (int i = 0; i < this.mSelectorIndices.length; i++) {
            int i2 = i - this.mSelectorMiddleItemIndex;
            int wrappedSelectorIndex = this.mIgnorable ? getWrappedSelectorIndex(value, i2) : i2 + value;
            if (this.mWrapSelectorWheel) {
                wrappedSelectorIndex = getWrappedSelectorIndex(wrappedSelectorIndex);
            }
            iArr[i] = wrappedSelectorIndex;
            ensureCachedScrollSelectorValue(iArr[i]);
        }
    }

    private void setValueInternal(int i, boolean z) {
        int iMin;
        if (this.mValue == i) {
            initializeSelectorWheelIndices();
            return;
        }
        if (this.mWrapSelectorWheel) {
            iMin = getWrappedSelectorIndex(i);
        } else {
            iMin = Math.min(Math.max(i, this.mMinValue), this.mMaxValue);
        }
        int i2 = this.mValue;
        this.mValue = iMin;
        if (z) {
            notifyChange(i2, iMin);
            this.mHandler.removeMessages(0);
            this.mHandler.sendEmptyMessage(0);
            AccessibilityManager accessibilityManager = this.mAccessibilityManager;
            if (accessibilityManager != null && accessibilityManager.isEnabled()) {
                Message message = new Message();
                message.what = 1;
                message.obj = Integer.valueOf(iMin);
                this.mHandler.sendMessage(message);
            }
        }
        initializeSelectorWheelIndices();
        invalidate();
    }

    public void addTalkbackSuffix(String str) {
        this.mTalkbackSuffix = str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playSoundEffect() {
        this.mSoundUtil.play(getContext(), this.mClickSoundId, 1.0f, 1.0f, 0, 0, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performFeedback() {
        ColorOSHapticFeedbackUtils.performHapticFeedback(this, ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeValueByOne(boolean z) {
        if (!moveToFinalScrollerPosition(this.mFlingScroller)) {
            moveToFinalScrollerPosition(this.mAdjustScroller);
        }
        this.mPreviousScrollerY = 0;
        if (z) {
            this.mFlingScroller.startScroll(0, 0, 0, -this.mSelectorElementHeight, 300);
        } else {
            this.mFlingScroller.startScroll(0, 0, 0, this.mSelectorElementHeight, 300);
        }
        invalidate();
    }

    private void initializeSelectorWheel() {
        initializeSelectorWheelIndices();
        int[] iArr = this.mSelectorIndices;
        this.mSelectorTextGapHeight = (int) ((((getBottom() - getTop()) - (iArr.length * this.mNormalTextSize)) / iArr.length) + 0.5f);
        this.mSelectorElementHeight = this.mNormalTextSize + this.mSelectorTextGapHeight;
        this.mInitialScrollOffset = 0;
        this.mCurrentScrollOffset = 0;
        this.mTopSelectionDividerTop = (getHeight() / 2) - (this.mSelectorElementHeight / 2);
        this.mBottomSelectionDividerBottom = (getHeight() / 2) + (this.mSelectorElementHeight / 2);
    }

    private void initializeFadingEdges() {
        setVerticalFadingEdgeEnabled(true);
        setFadingEdgeLength(((getBottom() - getTop()) - this.mNormalTextSize) / 2);
    }

    private void onScrollerFinished(Scroller scroller) {
        if (scroller == this.mFlingScroller) {
            ensureScrollWheelAdjusted();
            onScrollStateChange(0);
        } else {
            int i = this.mScrollState;
        }
    }

    private void onScrollStateChange(int i) {
        if (this.mScrollState == i) {
            return;
        }
        this.mScrollState = i;
        OnScrollListener onScrollListener = this.mOnScrollListener;
        if (onScrollListener != null) {
            onScrollListener.onScrollStateChange(this, i);
        }
    }

    private void fling(int i) {
        this.mPreviousScrollerY = 0;
        if (i > 0) {
            this.mFlingScroller.fling(0, 0, 0, i, 0, 0, 0, Integer.MAX_VALUE);
        } else {
            this.mFlingScroller.fling(0, Integer.MAX_VALUE, 0, i, 0, 0, 0, Integer.MAX_VALUE);
        }
        invalidate();
    }

    private int getWrappedSelectorIndex(int i) {
        return getWrappedSelectorIndex(i, 0);
    }

    private int getWrappedSelectorIndex(int i, int i2) {
        int i3 = this.mMaxValue;
        int i4 = this.mMinValue;
        if (i3 - i4 <= 0) {
            return -1;
        }
        if (i == Integer.MIN_VALUE) {
            i = i4 - 1;
        }
        int i5 = this.mMaxValue;
        int i6 = this.mMinValue;
        int iFloorMod = MathUtils.floorMod((i - i6) + i2, (i5 - i6) + 1 + (this.mIgnorable ? 1 : 0));
        int i7 = this.mMaxValue;
        int i8 = this.mMinValue;
        if (iFloorMod < (i7 - i8) + 1) {
            return i8 + iFloorMod;
        }
        return Integer.MIN_VALUE;
    }

    private void incrementSelectorIndices(int[] iArr) {
        for (int i = 0; i < iArr.length; i++) {
            iArr[i] = getWrappedSelectorIndex(iArr[i], 1);
        }
        ensureCachedScrollSelectorValue(iArr[iArr.length - 1]);
    }

    private void decrementSelectorIndices(int[] iArr) {
        for (int i = 0; i < iArr.length; i++) {
            iArr[i] = getWrappedSelectorIndex(iArr[i], -1);
        }
        ensureCachedScrollSelectorValue(iArr[0]);
    }

    private void ensureCachedScrollSelectorValue(int i) {
        String number;
        SparseArray<String> sparseArray = this.mSelectorIndexToStringCache;
        if (sparseArray.get(i) != null) {
            return;
        }
        int i2 = this.mMinValue;
        if (i < i2 || i > this.mMaxValue) {
            number = "";
        } else {
            String[] strArr = this.mDisplayedValues;
            if (strArr != null) {
                number = strArr[i - i2];
            } else {
                number = formatNumber(i);
            }
        }
        sparseArray.put(i, number);
    }

    private String formatNumber(int i) {
        Formatter formatter = this.mFormatter;
        return formatter != null ? formatter.format(i) : formatNumberWithLocale(i);
    }

    private void notifyChange(int i, int i2) {
        OnValueChangeListener onValueChangeListener = this.mOnValueChangeListener;
        if (onValueChangeListener != null) {
            onValueChangeListener.onValueChange(this, i, this.mValue);
        }
    }

    private void postChangeCurrentByOneFromLongPress(boolean z, long j) {
        ChangeCurrentByOneFromLongPressCommand changeCurrentByOneFromLongPressCommand = this.mChangeCurrentByOneFromLongPressCommand;
        if (changeCurrentByOneFromLongPressCommand == null) {
            this.mChangeCurrentByOneFromLongPressCommand = new ChangeCurrentByOneFromLongPressCommand();
        } else {
            removeCallbacks(changeCurrentByOneFromLongPressCommand);
        }
        this.mChangeCurrentByOneFromLongPressCommand.setStep(z);
        postDelayed(this.mChangeCurrentByOneFromLongPressCommand, j);
    }

    private void removeChangeCurrentByOneFromLongPress() {
        ChangeCurrentByOneFromLongPressCommand changeCurrentByOneFromLongPressCommand = this.mChangeCurrentByOneFromLongPressCommand;
        if (changeCurrentByOneFromLongPressCommand != null) {
            removeCallbacks(changeCurrentByOneFromLongPressCommand);
        }
    }

    private void removeAllCallbacks() {
        ChangeCurrentByOneFromLongPressCommand changeCurrentByOneFromLongPressCommand = this.mChangeCurrentByOneFromLongPressCommand;
        if (changeCurrentByOneFromLongPressCommand != null) {
            removeCallbacks(changeCurrentByOneFromLongPressCommand);
        }
        this.mPressedStateHelper.cancel();
    }

    private boolean ensureScrollWheelAdjusted() {
        int i = this.mInitialScrollOffset - this.mCurrentScrollOffset;
        if (i == 0) {
            return false;
        }
        this.mPreviousScrollerY = 0;
        int iAbs = Math.abs(i);
        int i2 = this.mSelectorElementHeight;
        if (iAbs > i2 / 2) {
            if (i > 0) {
                i2 = -i2;
            }
            i += i2;
        }
        this.mAdjustScroller.startScroll(0, 0, 0, i, 800);
        invalidate();
        return true;
    }

    public void setGradientColor(@ColorInt int i, @ColorInt int i2) {
        this.mAlphaStart = Color.alpha(i);
        this.mAlphaEnd = Color.alpha(i2);
        this.mRedStart = Color.red(i);
        this.mRedEnd = Color.red(i2);
        this.mGreenStart = Color.green(i);
        this.mGreenEnd = Color.green(i2);
        this.mBlueStart = Color.blue(i);
        this.mBlueEnd = Color.blue(i2);
    }

    public void setPickerNormalColor(int i) {
        this.mAlphaStart = Color.alpha(i);
        this.mRedStart = Color.red(i);
        this.mGreenStart = Color.green(i);
        this.mBlueStart = Color.green(i);
    }

    public void setPickerFocusColor(int i) {
        this.mAlphaEnd = Color.alpha(i);
        this.mRedEnd = Color.red(i);
        this.mGreenEnd = Color.green(i);
        this.mBlueEnd = Color.green(i);
    }

    public boolean isAccessibilityEnable() {
        AccessibilityManager accessibilityManager = this.mAccessibilityManager;
        return accessibilityManager != null && accessibilityManager.isEnabled();
    }

    private void initColorGradientRes() {
        int i = this.mInitialScrollOffset;
        int i2 = this.mSelectorElementHeight;
        int i3 = this.mSelectorMiddleItemIndex;
        this.mGradientPositionTop = (int) (((double) i) + (((double) i2) * (((double) i3) - 0.5d)));
        this.mGradientPositionBottom = (int) (((double) i) + (((double) i2) * (((double) i3) + 0.5d)));
    }

    public boolean isIgnorable() {
        return this.mIgnorable;
    }

    public void setIgnorable(boolean z) {
        if (this.mIgnorable == z) {
            return;
        }
        this.mIgnorable = z;
        initializeSelectorWheelIndices();
        invalidate();
    }

    class PressedStateHelper implements Runnable {
        public static final int BUTTON_DECREMENT = 2;
        public static final int BUTTON_INCREMENT = 1;
        private final int MODE_PRESS = 1;
        private final int MODE_TAPPED = 2;
        private int mManagedButton;
        private int mMode;

        PressedStateHelper() {
        }

        public void cancel() {
            this.mMode = 0;
            this.mManagedButton = 0;
            ColorNumberPicker.this.removeCallbacks(this);
            if (ColorNumberPicker.this.mIncrementVirtualButtonPressed) {
                ColorNumberPicker.this.mIncrementVirtualButtonPressed = false;
                ColorNumberPicker colorNumberPicker = ColorNumberPicker.this;
                colorNumberPicker.invalidate(0, colorNumberPicker.mBottomSelectionDividerBottom, ColorNumberPicker.this.getRight(), ColorNumberPicker.this.getBottom());
            }
            ColorNumberPicker.this.mDecrementVirtualButtonPressed = false;
            if (ColorNumberPicker.this.mDecrementVirtualButtonPressed) {
                ColorNumberPicker colorNumberPicker2 = ColorNumberPicker.this;
                colorNumberPicker2.invalidate(0, 0, colorNumberPicker2.getRight(), ColorNumberPicker.this.mTopSelectionDividerTop);
            }
        }

        public void buttonPressDelayed(int i) {
            cancel();
            this.mMode = 1;
            this.mManagedButton = i;
            ColorNumberPicker.this.postDelayed(this, ViewConfiguration.getTapTimeout());
        }

        public void buttonTapped(int i) {
            cancel();
            this.mMode = 2;
            this.mManagedButton = i;
            ColorNumberPicker.this.post(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            int i = this.mMode;
            if (i == 1) {
                int i2 = this.mManagedButton;
                if (i2 == 1) {
                    ColorNumberPicker.this.mIncrementVirtualButtonPressed = true;
                    ColorNumberPicker colorNumberPicker = ColorNumberPicker.this;
                    colorNumberPicker.invalidate(0, colorNumberPicker.mBottomSelectionDividerBottom, ColorNumberPicker.this.getRight(), ColorNumberPicker.this.getBottom());
                    return;
                } else {
                    if (i2 != 2) {
                        return;
                    }
                    ColorNumberPicker.this.mDecrementVirtualButtonPressed = true;
                    ColorNumberPicker colorNumberPicker2 = ColorNumberPicker.this;
                    colorNumberPicker2.invalidate(0, 0, colorNumberPicker2.getRight(), ColorNumberPicker.this.mTopSelectionDividerTop);
                    return;
                }
            }
            if (i != 2) {
                return;
            }
            int i3 = this.mManagedButton;
            if (i3 == 1) {
                if (!ColorNumberPicker.this.mIncrementVirtualButtonPressed) {
                    ColorNumberPicker.this.postDelayed(this, ViewConfiguration.getPressedStateDuration());
                }
                ColorNumberPicker colorNumberPicker3 = ColorNumberPicker.this;
                colorNumberPicker3.mIncrementVirtualButtonPressed = !colorNumberPicker3.mIncrementVirtualButtonPressed;
                ColorNumberPicker colorNumberPicker4 = ColorNumberPicker.this;
                colorNumberPicker4.invalidate(0, colorNumberPicker4.mBottomSelectionDividerBottom, ColorNumberPicker.this.getRight(), ColorNumberPicker.this.getBottom());
                return;
            }
            if (i3 != 2) {
                return;
            }
            if (!ColorNumberPicker.this.mDecrementVirtualButtonPressed) {
                ColorNumberPicker.this.postDelayed(this, ViewConfiguration.getPressedStateDuration());
            }
            ColorNumberPicker colorNumberPicker5 = ColorNumberPicker.this;
            colorNumberPicker5.mDecrementVirtualButtonPressed = !colorNumberPicker5.mDecrementVirtualButtonPressed;
            ColorNumberPicker colorNumberPicker6 = ColorNumberPicker.this;
            colorNumberPicker6.invalidate(0, 0, colorNumberPicker6.getRight(), ColorNumberPicker.this.mTopSelectionDividerTop);
        }
    }

    class ChangeCurrentByOneFromLongPressCommand implements Runnable {
        private boolean mIncrement;

        ChangeCurrentByOneFromLongPressCommand() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStep(boolean z) {
            this.mIncrement = z;
        }

        @Override // java.lang.Runnable
        public void run() {
            ColorNumberPicker.this.changeValueByOne(this.mIncrement);
            ColorNumberPicker colorNumberPicker = ColorNumberPicker.this;
            colorNumberPicker.postDelayed(this, colorNumberPicker.mLongPressUpdateInterval);
        }
    }

    class AccessibilityNodeProviderImpl extends AccessibilityNodeProvider {
        private static final int UNDEFINED = Integer.MIN_VALUE;
        private static final int VIRTUAL_VIEW_ID = 0;
        private final Rect mTempRect = new Rect();
        private final int[] mTempArray = new int[2];
        private int mAccessibilityFocusedView = Integer.MIN_VALUE;

        AccessibilityNodeProviderImpl() {
        }

        @Override // android.view.accessibility.AccessibilityNodeProvider
        public AccessibilityNodeInfo createAccessibilityNodeInfo(int i) {
            return createAccessibilityNodeInfoForVirtualButton(0, (String) ColorNumberPicker.this.mSelectorIndexToStringCache.get(ColorNumberPicker.this.mValue), ColorNumberPicker.this.getScrollX(), ColorNumberPicker.this.getScrollY(), ColorNumberPicker.this.getScrollX() + (ColorNumberPicker.this.getRight() - ColorNumberPicker.this.getLeft()), ColorNumberPicker.this.getScrollY() + (ColorNumberPicker.this.getBottom() - ColorNumberPicker.this.getTop()));
        }

        @Override // android.view.accessibility.AccessibilityNodeProvider
        public List<AccessibilityNodeInfo> findAccessibilityNodeInfosByText(String str, int i) {
            if (TextUtils.isEmpty(str)) {
                return Collections.emptyList();
            }
            return super.findAccessibilityNodeInfosByText(str, i);
        }

        @Override // android.view.accessibility.AccessibilityNodeProvider
        public boolean performAction(int i, int i2, Bundle bundle) {
            if (i != -1) {
                if (i == 0) {
                    if (i2 == 16) {
                        return ColorNumberPicker.this.isEnabled();
                    }
                    if (i2 == 64) {
                        if (this.mAccessibilityFocusedView == i) {
                            return false;
                        }
                        this.mAccessibilityFocusedView = i;
                        sendAccessibilityEventForVirtualView(i, 32768);
                        ColorNumberPicker colorNumberPicker = ColorNumberPicker.this;
                        colorNumberPicker.invalidate(0, 0, colorNumberPicker.getRight(), ColorNumberPicker.this.mTopSelectionDividerTop);
                        return true;
                    }
                    if (i2 != 128 || this.mAccessibilityFocusedView != i) {
                        return false;
                    }
                    this.mAccessibilityFocusedView = Integer.MIN_VALUE;
                    sendAccessibilityEventForVirtualView(i, 65536);
                    ColorNumberPicker colorNumberPicker2 = ColorNumberPicker.this;
                    colorNumberPicker2.invalidate(0, 0, colorNumberPicker2.getRight(), ColorNumberPicker.this.mTopSelectionDividerTop);
                    return true;
                }
            } else {
                if (i2 == 64) {
                    if (this.mAccessibilityFocusedView == i) {
                        return false;
                    }
                    this.mAccessibilityFocusedView = i;
                    return true;
                }
                if (i2 == 128) {
                    if (this.mAccessibilityFocusedView != i) {
                        return false;
                    }
                    this.mAccessibilityFocusedView = Integer.MIN_VALUE;
                    return true;
                }
                if (i2 == 4096) {
                    if (!ColorNumberPicker.this.isEnabled()) {
                        return false;
                    }
                    ColorNumberPicker.this.changeValueByOne(true);
                    return true;
                }
                if (i2 == 8192) {
                    if (!ColorNumberPicker.this.isEnabled()) {
                        return false;
                    }
                    ColorNumberPicker.this.changeValueByOne(false);
                    return true;
                }
            }
            return super.performAction(i, i2, bundle);
        }

        void sendAccessibilityEventForVirtualView(int i, int i2) {
            sendAccessibilityEventForVirtualButton(i, i2, null);
        }

        /* JADX WARN: Type inference fix 'apply assigned field type' failed
        java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
        	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
        	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
        	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
         */
        private void sendAccessibilityEventForVirtualButton(int i, int i2, String str) {
            if (ColorNumberPicker.this.mAccessibilityManager.isEnabled()) {
                AccessibilityEvent accessibilityEventObtain = AccessibilityEvent.obtain(i2);
                accessibilityEventObtain.setPackageName(ColorNumberPicker.this.getContext().getPackageName());
                accessibilityEventObtain.getText().add(str);
                accessibilityEventObtain.setEnabled(ColorNumberPicker.this.isEnabled());
                accessibilityEventObtain.setSource(ColorNumberPicker.this, i);
                ColorNumberPicker colorNumberPicker = ColorNumberPicker.this;
                colorNumberPicker.requestSendAccessibilityEvent(colorNumberPicker, accessibilityEventObtain);
            }
        }

        private AccessibilityNodeInfo createAccessibilityNodeInfoForVirtualButton(int i, String str, int i2, int i3, int i4, int i5) {
            AccessibilityNodeInfo accessibilityNodeInfoObtain = AccessibilityNodeInfo.obtain();
            accessibilityNodeInfoObtain.setPackageName(ColorNumberPicker.this.getContext().getPackageName());
            accessibilityNodeInfoObtain.setSource(ColorNumberPicker.this, i);
            accessibilityNodeInfoObtain.setParent(ColorNumberPicker.this);
            if (!TextUtils.isEmpty(ColorNumberPicker.this.mTalkbackSuffix)) {
                str = str + ColorNumberPicker.this.mTalkbackSuffix;
            }
            accessibilityNodeInfoObtain.setText(str);
            accessibilityNodeInfoObtain.setClickable(true);
            accessibilityNodeInfoObtain.setLongClickable(true);
            accessibilityNodeInfoObtain.setEnabled(ColorNumberPicker.this.isEnabled());
            Rect rect = this.mTempRect;
            rect.set(i2, i3, i4, i5);
            accessibilityNodeInfoObtain.setBoundsInParent(rect);
            int[] iArr = this.mTempArray;
            ColorNumberPicker.this.getLocationOnScreen(iArr);
            rect.offset(iArr[0], iArr[1]);
            accessibilityNodeInfoObtain.setBoundsInScreen(rect);
            if (this.mAccessibilityFocusedView != i) {
                accessibilityNodeInfoObtain.addAction(64);
            }
            if (this.mAccessibilityFocusedView == i) {
                accessibilityNodeInfoObtain.addAction(128);
            }
            if (ColorNumberPicker.this.isEnabled()) {
                accessibilityNodeInfoObtain.addAction(16);
            }
            return accessibilityNodeInfoObtain;
        }
    }

    private class TwoDigitFormatter implements Formatter {
        java.util.Formatter mFmt;
        final StringBuilder mBuilder = new StringBuilder();
        final Object[] mArgs = new Object[1];

        TwoDigitFormatter() {
            init(Locale.getDefault());
        }

        private void init(Locale locale) {
            this.mFmt = createFormatter(locale);
        }

        @Override // com.color.support.widget.ColorNumberPicker.Formatter
        public String format(int i) {
            this.mArgs[0] = Integer.valueOf(i);
            StringBuilder sb = this.mBuilder;
            sb.delete(0, sb.length());
            this.mFmt.format("%02d", this.mArgs);
            return this.mFmt.toString();
        }

        private java.util.Formatter createFormatter(Locale locale) {
            return new java.util.Formatter(this.mBuilder, locale);
        }
    }

    private class TouchEffectHandler extends Handler {
        TouchEffectHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(@NonNull Message message) {
            int i = message.what;
            if (i == 0) {
                ColorNumberPicker.this.playSoundEffect();
                ColorNumberPicker.this.performFeedback();
            } else if (i == 1) {
                String str = (String) ColorNumberPicker.this.mSelectorIndexToStringCache.get(((Integer) message.obj).intValue());
                if (TextUtils.isEmpty(str)) {
                    return;
                }
                if (!TextUtils.isEmpty(ColorNumberPicker.this.mTalkbackSuffix)) {
                    str = str + ColorNumberPicker.this.mTalkbackSuffix;
                }
                ColorNumberPicker.this.announceForAccessibility(str);
            }
            super.handleMessage(message);
        }
    }

    public void scrollForceFinished() {
        if (!this.mFlingScroller.isFinished()) {
            moveToFinalScrollerPosition(this.mFlingScroller);
        }
        if (this.mAdjustScroller.isFinished()) {
            return;
        }
        moveToFinalScrollerPosition(this.mAdjustScroller);
    }
}
