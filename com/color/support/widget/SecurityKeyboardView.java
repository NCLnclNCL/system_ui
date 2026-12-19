package com.color.support.widget;

import android.R;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Message;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import color.support.v7.widget.ColorPopupWindow;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class SecurityKeyboardView extends View implements View.OnClickListener {
    public static final int COMMON_KEY = 0;
    private static final int DEBOUNCE_TIME = 70;
    private static final boolean DEBUG = false;
    private static final int DELAY_AFTER_PREVIEW = 75;
    private static final int DELAY_BEFORE_PREVIEW = 0;
    public static final int DELETE_KEY = 1;
    private static final int ENABLED = 0;
    private static final int ENABLED_MASK = 32;
    private static final int KEYBOARD_STATE_CAPSLOCK = 2;
    private static final int KEYBOARD_STATE_ERROR = -1;
    private static final int KEYBOARD_STATE_NORMAL = 0;
    private static final int KEYBOARD_STATE_SHIFTED = 1;
    private static final int MSG_LONGPRESS = 4;
    private static final int MSG_REMOVE_PREVIEW = 2;
    private static final int MSG_REPEAT = 3;
    private static final int MSG_SHOW_PREVIEW = 1;
    private static final int MULTITAP_INTERVAL = 800;
    private static final int NOT_A_KEY = -1;
    public static final int OK_KEY = 2;
    private static final int PFLAG_DRAWABLE_STATE_DIRTY = 1024;
    private static final int PFLAG_PRESSED = 16384;
    private static final int REPEAT_INTERVAL = 50;
    private static final int REPEAT_START_DELAY = 400;
    public static final int SECURITY_KEYBOARD = 1;
    public static final String TAG = "SecurityKeyboardView";
    public static final int UNLOCK_KEYBOARD = 2;
    private static int[][] VIEW_SETS = null;
    private static final int VIEW_STATE_ACCELERATED = 64;
    private static final int VIEW_STATE_ACTIVATED = 32;
    private static final int VIEW_STATE_DRAG_CAN_ACCEPT = 256;
    private static final int VIEW_STATE_DRAG_HOVERED = 512;
    private static final int VIEW_STATE_ENABLED = 8;
    private static final int VIEW_STATE_FOCUSED = 4;
    private static final int VIEW_STATE_HOVERED = 128;
    private static final int VIEW_STATE_PRESSED = 16;
    private static final int VIEW_STATE_SELECTED = 2;
    private static int[][][] VIEW_STATE_SETS = null;
    private static final int VIEW_STATE_WINDOW_FOCUSED = 1;
    private boolean mAbortKey;
    private AccessibilityManager mAccessibilityManager;
    private AudioManager mAudioManager;
    private float mBackgroundDimAmount;
    private int mBgTopOffset;
    private Bitmap mBuffer;
    private Canvas mCanvas;
    private Rect mClipRegion;
    private Drawable mColorEndKeyBg;
    private ColorStateList mColorGoTextColor;
    private Drawable mColorSpecialKeyBg;
    private ColorStateList mColorTextColor;
    private final int[] mCoordinates;
    private int mCurrentKey;
    private int mCurrentKeyIndex;
    private long mCurrentKeyTime;
    private Rect mDirtyRect;
    private boolean mDisambiguateSwipe;
    private int[] mDistances;
    private int mDownKey;
    private long mDownTime;
    private boolean mDrawPending;
    private int mEndLabelSize;
    private GestureDetector mGestureDetector;
    Handler mHandler;
    private boolean mHeadsetRequiredToHearPasswordsAnnounced;
    private List<int[]> mIconState;
    private boolean mInMultiTap;
    private SecurityKeyboard.Key mInvalidatedKey;
    private boolean mIsDownFlag;
    private boolean mIsEnable;
    private ArrayList<Item> mItem;
    private ArrayList<Drawable> mItemBg;
    private ColorStateList mItemTextColor;
    private Drawable mKeyBackground;
    private int mKeyBoardViewType;
    private int[] mKeyIndices;
    private int mKeyTextColor;
    private int mKeyTextSize;
    private SecurityKeyboard mKeyboard;
    private OnKeyboardActionListener mKeyboardActionListener;
    private boolean mKeyboardChanged;
    private OnKeyboardCharListener mKeyboardCharListener;
    private SecurityKeyboard.Key[] mKeys;
    private int mLabelTextSize;
    private int mLastCodeX;
    private int mLastCodeY;
    private int mLastKey;
    private long mLastKeyTime;
    private long mLastMoveTime;
    private int mLastSentIndex;
    private long mLastTapTime;
    private int mLastX;
    private int mLastY;
    private float mLineWidth;
    private int mLowerLetterSize;
    private SecurityKeyboardView mMiniKeyboard;
    private Map<SecurityKeyboard.Key, View> mMiniKeyboardCache;
    private View mMiniKeyboardContainer;
    private int mMiniKeyboardOffsetX;
    private int mMiniKeyboardOffsetY;
    private boolean mMiniKeyboardOnScreen;
    private int mNumberLetterSize;
    private int mOldPointerCount;
    private float mOldPointerX;
    private float mOldPointerY;
    private Rect mPadding;
    private Paint mPaint;
    private PopupWindow mPopupKeyboard;
    private int mPopupLayout;
    private View mPopupParent;
    private int mPopupPreviewX;
    private int mPopupPreviewY;
    private int mPopupX;
    private int mPopupY;
    private boolean mPossiblePoly;
    private boolean mPreviewCentered;
    private int mPreviewHeight;
    private StringBuilder mPreviewLabel;
    private int mPreviewOffset;
    private ColorPopupWindow mPreviewPopup;
    private TextView mPreviewText;
    private int mPreviewTextSizeLarge;
    private int mPreviewWidth;
    private int mPreviousIndex;
    private int mPreviousKey;
    protected List<Integer> mPrivateFlags;
    private boolean mProximityCorrectOn;
    private int mProximityThreshold;
    private int mRepeatKeyIndex;
    private int mShadowColor;
    private float mShadowRadius;
    private boolean mShowPreview;
    private boolean mShowTouchPoints;
    private int mSkipSymbolsLabelSize;
    private int mSpaceLabelSize;
    private Drawable mSpecialItemBg;
    private int mSpecialItemSize;
    private int mSpecialKeyHeight;
    private int mSpecialKeyWidth;
    private String[] mSpecialSymbols;
    private int mSpecialSymbolsOffset;
    private int mStartX;
    private int mStartY;
    private int mSwipeThreshold;
    private SwipeTracker mSwipeTracker;
    private int mSymbolsLabelSize;
    private int mTapCount;
    private Typeface mTypeface;
    private int mVerticalCorrection;
    private static final int[] KEY_DELETE = {-5};
    private static final int[] LONG_PRESSABLE_STATE_SET = {R.attr.state_long_pressable};
    private static final int LONGPRESS_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private static int MAX_NEARBY_KEYS = 12;
    private static final int[] VIEW_STATE_IDS = {R.attr.state_window_focused, 1, R.attr.state_selected, 2, R.attr.state_focused, 4, R.attr.state_enabled, 8, R.attr.state_pressed, 16, R.attr.state_activated, 32, R.attr.state_accelerated, 64, R.attr.state_hovered, 128, R.attr.state_drag_can_accept, 256, R.attr.state_drag_hovered, 512};
    private static int STYLEABLE_LENGTH = color.support.v7.appcompat.R.styleable.ViewDrawableStates.length;

    public interface OnKeyboardActionListener {
        void onKey(int i, int[] iArr);

        void onPress(int i);

        void onRelease(int i);

        void onText(CharSequence charSequence);

        void swipeDown();

        void swipeLeft();

        void swipeRight();

        void swipeUp();
    }

    public interface OnKeyboardCharListener {
        void onCharacter(String str, int i);
    }

    public void setVerticalCorrection(int i) {
    }

    static {
        int[] iArr = VIEW_STATE_IDS;
        int length = iArr.length / 2;
        if (length != STYLEABLE_LENGTH) {
            throw new IllegalStateException("VIEW_STATE_IDS array length does not match ViewDrawableStates style array");
        }
        int[] iArr2 = new int[iArr.length];
        for (int i = 0; i < STYLEABLE_LENGTH; i++) {
            int i2 = color.support.v7.appcompat.R.styleable.ViewDrawableStates[i];
            int i3 = 0;
            while (true) {
                int[] iArr3 = VIEW_STATE_IDS;
                if (i3 < iArr3.length) {
                    if (iArr3[i3] == i2) {
                        int i4 = i * 2;
                        iArr2[i4] = i2;
                        iArr2[i4 + 1] = iArr3[i3 + 1];
                    }
                    i3 += 2;
                }
            }
        }
        int i5 = 1 << length;
        VIEW_STATE_SETS = new int[i5][][];
        VIEW_SETS = new int[i5][];
        for (int i6 = 0; i6 < VIEW_SETS.length; i6++) {
            VIEW_SETS[i6] = new int[Integer.bitCount(i6)];
            int i7 = 0;
            for (int i8 = 0; i8 < iArr2.length; i8 += 2) {
                if ((iArr2[i8 + 1] & i6) != 0) {
                    VIEW_SETS[i6][i7] = iArr2[i8];
                    i7++;
                }
            }
        }
    }

    public SecurityKeyboardView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public SecurityKeyboardView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, color.support.v7.appcompat.R.style.SecurityKeyboardView);
    }

    public SecurityKeyboardView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mCurrentKeyIndex = -1;
        this.mCoordinates = new int[2];
        this.mPreviewCentered = false;
        this.mShowPreview = true;
        this.mShowTouchPoints = true;
        this.mCurrentKey = -1;
        this.mDownKey = -1;
        this.mKeyIndices = new int[12];
        this.mRepeatKeyIndex = -1;
        this.mClipRegion = new Rect(0, 0, 0, 0);
        this.mSwipeTracker = new SwipeTracker();
        this.mOldPointerCount = 1;
        this.mDistances = new int[MAX_NEARBY_KEYS];
        this.mPreviewLabel = new StringBuilder(1);
        this.mDirtyRect = new Rect();
        this.mPrivateFlags = new ArrayList();
        this.mKeyBoardViewType = 0;
        this.mColorSpecialKeyBg = null;
        this.mColorEndKeyBg = null;
        this.mTypeface = null;
        this.mLowerLetterSize = 0;
        this.mNumberLetterSize = 0;
        this.mSpaceLabelSize = 0;
        this.mEndLabelSize = 0;
        this.mSymbolsLabelSize = 0;
        this.mSkipSymbolsLabelSize = 0;
        this.mIsEnable = true;
        this.mPreviousKey = -1;
        this.mIsDownFlag = false;
        this.mLineWidth = -1.0f;
        this.mSpecialKeyWidth = -1;
        this.mSpecialKeyHeight = -1;
        this.mSpecialSymbols = null;
        this.mSpecialItemSize = -1;
        this.mBgTopOffset = 2;
        this.mPreviousIndex = -1;
        this.mItem = new ArrayList<>();
        this.mItemBg = new ArrayList<>();
        this.mIconState = new ArrayList();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.SecurityKeyboardView, i, color.support.v7.appcompat.R.style.SecurityKeyboardView);
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.mKeyBackground = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyBackground);
        this.mVerticalCorrection = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorVerticalCorrection, 0);
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyPreviewLayout, 0);
        this.mPreviewOffset = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyPreviewOffset, 0);
        this.mPreviewHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyPreviewHeight, 80);
        this.mPreviewWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyPreviewWidth, 80);
        this.mKeyTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyTextSize, 18);
        this.mKeyTextColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyTextColor, ViewCompat.MEASURED_STATE_MASK);
        this.mLabelTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorLabelTextSize, 14);
        this.mPopupLayout = typedArrayObtainStyledAttributes.getResourceId(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorPopupLayout, 0);
        this.mShadowColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorShadowColor, 0);
        this.mShadowRadius = typedArrayObtainStyledAttributes.getFloat(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorShadowRadius, 0.0f);
        this.mKeyBoardViewType = typedArrayObtainStyledAttributes.getInt(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorKeyBoardType, 0);
        this.mColorTextColor = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorTextColor);
        this.mColorGoTextColor = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorGoTextColor);
        this.mColorSpecialKeyBg = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorSpecialKeyBg);
        this.mColorEndKeyBg = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorEndKeyBg);
        this.mItemTextColor = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorItemSymbolsColor);
        this.mSpecialItemBg = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.SecurityKeyboardView_colorSpecialItemBg);
        this.mBackgroundDimAmount = 0.5f;
        this.mPreviewPopup = new ColorPopupWindow(context);
        if (resourceId != 0) {
            this.mPreviewText = (TextView) layoutInflater.inflate(resourceId, (ViewGroup) null);
            this.mPreviewTextSizeLarge = (int) this.mPreviewText.getTextSize();
            this.mPreviewPopup.setContentView(this.mPreviewText);
            this.mPreviewPopup.setBackgroundDrawable(null);
        } else {
            this.mShowPreview = false;
        }
        this.mPreviewPopup.setTouchable(false);
        this.mPreviewPopup.setOnPreInvokePopupListener(new ColorPopupWindow.OnPreInvokePopupListener() { // from class: com.color.support.widget.SecurityKeyboardView.1
            @Override // color.support.v7.widget.ColorPopupWindow.OnPreInvokePopupListener
            public void onPreInvokePopup(WindowManager.LayoutParams layoutParams) {
                layoutParams.flags |= 8192;
                layoutParams.setTitle("ColorSecurityPopupWindow");
            }
        });
        this.mPopupKeyboard = new PopupWindow(context);
        this.mPopupKeyboard.setBackgroundDrawable(null);
        this.mPopupParent = this;
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setTextSize(0);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mPaint.setAlpha(255);
        this.mPadding = new Rect(0, 0, 0, 0);
        this.mMiniKeyboardCache = new HashMap();
        Drawable drawable = this.mKeyBackground;
        if (drawable != null) {
            drawable.getPadding(this.mPadding);
        }
        this.mSwipeThreshold = (int) (getResources().getDisplayMetrics().density * 500.0f);
        this.mDisambiguateSwipe = true;
        this.mAccessibilityManager = (AccessibilityManager) getContext().getSystemService("accessibility");
        this.mAudioManager = (AudioManager) context.getSystemService("audio");
        resetMultiTap();
        setKeyboardType(1);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    @SuppressLint({"HandlerLeak"})
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        initGestureDetector();
        if (this.mHandler == null) {
            this.mHandler = new Handler() { // from class: com.color.support.widget.SecurityKeyboardView.2
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    int i = message.what;
                    if (i == 1) {
                        SecurityKeyboardView.this.showKey(message.arg1);
                        return;
                    }
                    if (i == 2) {
                        Log.d(SecurityKeyboardView.TAG, "handleMessage MSG_REMOVE_PREVIEW");
                        SecurityKeyboardView.this.mPreviewText.setVisibility(4);
                    } else if (i != 3) {
                        if (i != 4) {
                            return;
                        }
                        SecurityKeyboardView.this.openPopupIfRequired((MotionEvent) message.obj);
                    } else if (SecurityKeyboardView.this.repeatKey()) {
                        sendMessageDelayed(Message.obtain(this, 3), 50L);
                    }
                }
            };
        }
    }

    private void initGestureDetector() {
        if (this.mGestureDetector == null) {
            this.mGestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() { // from class: com.color.support.widget.SecurityKeyboardView.3
                @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
                public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
                    if (SecurityKeyboardView.this.mPossiblePoly) {
                        return false;
                    }
                    float fAbs = Math.abs(f);
                    float fAbs2 = Math.abs(f2);
                    float x = motionEvent2.getX() - motionEvent.getX();
                    float y = motionEvent2.getY() - motionEvent.getY();
                    int width = SecurityKeyboardView.this.getWidth() / 2;
                    int height = SecurityKeyboardView.this.getHeight() / 2;
                    SecurityKeyboardView.this.mSwipeTracker.computeCurrentVelocity(1000);
                    float xVelocity = SecurityKeyboardView.this.mSwipeTracker.getXVelocity();
                    float yVelocity = SecurityKeyboardView.this.mSwipeTracker.getYVelocity();
                    boolean z = true;
                    if (f <= SecurityKeyboardView.this.mSwipeThreshold || fAbs2 >= fAbs || x <= width) {
                        if (f >= (-SecurityKeyboardView.this.mSwipeThreshold) || fAbs2 >= fAbs || x >= (-width)) {
                            if (f2 >= (-SecurityKeyboardView.this.mSwipeThreshold) || fAbs >= fAbs2 || y >= (-height)) {
                                if (f2 <= SecurityKeyboardView.this.mSwipeThreshold || fAbs >= fAbs2 / 2.0f || y <= height) {
                                    z = false;
                                } else if (!SecurityKeyboardView.this.mDisambiguateSwipe || yVelocity >= f2 / 4.0f) {
                                    SecurityKeyboardView.this.swipeDown();
                                    return true;
                                }
                            } else if (!SecurityKeyboardView.this.mDisambiguateSwipe || yVelocity <= f2 / 4.0f) {
                                SecurityKeyboardView.this.swipeUp();
                                return true;
                            }
                        } else if (!SecurityKeyboardView.this.mDisambiguateSwipe || xVelocity <= f / 4.0f) {
                            SecurityKeyboardView.this.swipeLeft();
                            return true;
                        }
                    } else if (!SecurityKeyboardView.this.mDisambiguateSwipe || xVelocity >= f / 4.0f) {
                        SecurityKeyboardView.this.swipeRight();
                        return true;
                    }
                    if (z) {
                        SecurityKeyboardView securityKeyboardView = SecurityKeyboardView.this;
                        securityKeyboardView.detectAndSendKey(securityKeyboardView.mDownKey, SecurityKeyboardView.this.mStartX, SecurityKeyboardView.this.mStartY, motionEvent.getEventTime());
                    }
                    return false;
                }
            });
            this.mGestureDetector.setIsLongpressEnabled(false);
        }
    }

    protected OnKeyboardActionListener getOnKeyboardActionListener() {
        return this.mKeyboardActionListener;
    }

    public void setOnKeyboardActionListener(OnKeyboardActionListener onKeyboardActionListener) {
        this.mKeyboardActionListener = onKeyboardActionListener;
    }

    public SecurityKeyboard getKeyboard() {
        return this.mKeyboard;
    }

    public void setKeyboard(SecurityKeyboard securityKeyboard) {
        if (this.mKeyboard != null) {
            showPreview(-1);
        }
        removeMessages();
        this.mKeyboard = securityKeyboard;
        List<SecurityKeyboard.Key> keys = this.mKeyboard.getKeys();
        this.mKeys = (SecurityKeyboard.Key[]) keys.toArray(new SecurityKeyboard.Key[keys.size()]);
        requestLayout();
        this.mKeyboardChanged = true;
        invalidateAllKeys();
        computeProximityThreshold(securityKeyboard);
        this.mMiniKeyboardCache.clear();
        this.mRepeatKeyIndex = -1;
        this.mAbortKey = true;
    }

    public void setNewShifted(int i) {
        SecurityKeyboard securityKeyboard = this.mKeyboard;
        if (securityKeyboard != null) {
            securityKeyboard.setNewShifted(i);
            invalidateAllKeys();
        }
    }

    public int getNewShifted() {
        SecurityKeyboard securityKeyboard = this.mKeyboard;
        if (securityKeyboard != null) {
            return securityKeyboard.getNewShifted();
        }
        return -1;
    }

    public boolean setShifted(boolean z) {
        SecurityKeyboard securityKeyboard = this.mKeyboard;
        if (securityKeyboard == null || !securityKeyboard.setShifted(z)) {
            return false;
        }
        invalidateAllKeys();
        return true;
    }

    public boolean isShifted() {
        SecurityKeyboard securityKeyboard = this.mKeyboard;
        if (securityKeyboard != null) {
            return securityKeyboard.isShifted();
        }
        return false;
    }

    public boolean isPreviewEnabled() {
        return this.mShowPreview;
    }

    public void setPreviewEnabled(boolean z) {
        this.mShowPreview = z;
    }

    public void setPopupParent(View view) {
        this.mPopupParent = view;
    }

    public void setPopupOffset(int i, int i2) {
        this.mMiniKeyboardOffsetX = i;
        this.mMiniKeyboardOffsetY = i2;
        if (this.mPreviewPopup.isShowing()) {
            Log.d(TAG, "PopupView is Showing");
            this.mPreviewPopup.dismiss();
        }
    }

    public boolean isProximityCorrectionEnabled() {
        return this.mProximityCorrectOn;
    }

    public void setProximityCorrectionEnabled(boolean z) {
        this.mProximityCorrectOn = z;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        dismissPopupKeyboard();
    }

    private CharSequence adjustCase(CharSequence charSequence) {
        return (getNewShifted() < 1 || charSequence == null || charSequence.length() >= 3 || !Character.isLowerCase(charSequence.charAt(0))) ? charSequence : charSequence.toString().toUpperCase();
    }

    @Override // android.view.View
    public void onMeasure(int i, int i2) {
        if (this.mKeyboard == null) {
            setMeasuredDimension(getPaddingLeft() + getPaddingRight(), getPaddingTop() + getPaddingBottom());
        } else {
            setMeasuredDimension(View.MeasureSpec.getSize(i), this.mKeyboard.getHeight() + getPaddingTop() + getPaddingBottom());
        }
    }

    private void computeProximityThreshold(SecurityKeyboard securityKeyboard) {
        SecurityKeyboard.Key[] keyArr;
        if (securityKeyboard == null || (keyArr = this.mKeys) == null) {
            return;
        }
        int length = keyArr.length;
        int iMin = 0;
        for (SecurityKeyboard.Key key : keyArr) {
            iMin += Math.min(key.width, key.height) + key.gap;
        }
        if (iMin < 0 || length == 0) {
            return;
        }
        this.mProximityThreshold = (int) ((iMin * 1.4f) / length);
        int i = this.mProximityThreshold;
        this.mProximityThreshold = i * i;
    }

    @Override // android.view.View
    public void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        SecurityKeyboard securityKeyboard = this.mKeyboard;
        this.mBuffer = null;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mDrawPending || this.mBuffer == null || this.mKeyboardChanged) {
            onBufferDraw();
        }
        canvas.drawBitmap(this.mBuffer, 0.0f, 0.0f, (Paint) null);
        if (isSecurityNumericKeyboard()) {
            drawSpecialSymbol(canvas, this.mSpecialSymbolsOffset);
        }
    }

    /* JADX WARN: Code duplicated, block: B:131:0x023e  */
    /* JADX WARN: Code duplicated, block: B:134:0x0249  */
    private void onBufferDraw() {
        int i;
        Drawable drawable;
        int colorForState;
        int i2;
        char c;
        Typeface typeface;
        int i3 = 0;
        if (this.mBuffer == null || this.mKeyboardChanged) {
            Bitmap bitmap = this.mBuffer;
            if (bitmap == null || (this.mKeyboardChanged && (bitmap.getWidth() != getWidth() || this.mBuffer.getHeight() != getHeight()))) {
                this.mBuffer = Bitmap.createBitmap(Math.max(1, getWidth()), Math.max(1, getHeight()), Bitmap.Config.ARGB_8888);
                this.mCanvas = new Canvas(this.mBuffer);
            }
            invalidateAllKeys();
            this.mKeyboardChanged = false;
        }
        if (this.mKeyboard == null) {
            return;
        }
        this.mCanvas.save();
        Canvas canvas = this.mCanvas;
        canvas.clipRect(this.mDirtyRect);
        Paint paint = this.mPaint;
        Drawable drawable2 = this.mKeyBackground;
        Rect rect = this.mClipRegion;
        Rect rect2 = this.mPadding;
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        SecurityKeyboard.Key[] keyArr = this.mKeys;
        SecurityKeyboard.Key key = this.mInvalidatedKey;
        paint.setColor(this.mKeyTextColor);
        boolean z = key != null && canvas.getClipBounds(rect) && (key.x + paddingLeft) - 1 <= rect.left && (key.y + paddingTop) - 1 <= rect.top && ((key.x + key.width) + paddingLeft) + 1 >= rect.right && ((key.y + key.height) + paddingTop) + 1 >= rect.bottom;
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        int length = keyArr.length;
        int i4 = 0;
        while (i4 < length) {
            SecurityKeyboard.Key key2 = keyArr[i4];
            if (!z || key == key2) {
                int[] currentDrawableState = key2.getCurrentDrawableState();
                if (this.mColorSpecialKeyBg != null && (key2.codes[i3] == -1 || key2.codes[i3] == -5 || key2.codes[i3] == 32 || key2.codes[i3] == -2 || key2.codes[i3] == -6 || (isSecurityNumericKeyboard() && (i4 == length - 2 || i4 == length - 6 || i4 == length - 10)))) {
                    drawable = this.mColorSpecialKeyBg;
                    i = 10;
                } else {
                    if (this.mColorEndKeyBg != null) {
                        i = 10;
                        if (key2.codes[i3] == 10) {
                            drawable = this.mColorEndKeyBg;
                        }
                    } else {
                        i = 10;
                    }
                    drawable = this.mKeyBackground;
                }
                if (key2.codes[i3] == i) {
                    colorForState = this.mColorGoTextColor.getColorForState(currentDrawableState, i3);
                } else {
                    colorForState = this.mColorTextColor.getColorForState(currentDrawableState, i3);
                }
                paint.setColor(colorForState);
                if (drawable != null) {
                    drawable.setState(currentDrawableState);
                }
                String string = key2.label == null ? null : adjustCase(key2.label).toString();
                if (drawable != null) {
                    Rect bounds = drawable.getBounds();
                    if (key2.width != bounds.right || key2.height != bounds.bottom) {
                        drawable.setBounds(0, 0, key2.width, key2.height);
                    }
                }
                canvas.translate(key2.x + paddingLeft, key2.y + paddingTop);
                if (drawable != null) {
                    drawable.draw(canvas);
                }
                if (string != null) {
                    if (Character.isLowerCase(string.charAt(0))) {
                        i2 = 32;
                        if (key2.codes[0] != 32) {
                            paint.setTextSize(this.mLowerLetterSize);
                            paint.setFakeBoldText(false);
                        }
                        c = 0;
                        typeface = this.mTypeface;
                        if (typeface != null) {
                            paint.setTypeface(typeface);
                        }
                        if (key2.codes[c] == 10) {
                            paint.setTypeface(this.mTypeface);
                        }
                        Paint.FontMetricsInt fontMetricsInt = paint.getFontMetricsInt();
                        canvas.drawText(string, (((key2.width - rect2.left) - rect2.right) / 2) + rect2.left, (((key2.height - (fontMetricsInt.bottom - fontMetricsInt.top)) / 2) - fontMetricsInt.top) + ((rect2.bottom - rect2.top) / 2), paint);
                    } else {
                        i2 = 32;
                    }
                    if (key2.codes[0] == i2) {
                        paint.setTextSize(this.mSpaceLabelSize);
                        paint.setFakeBoldText(false);
                    } else {
                        if (key2.codes[0] == -2 || key2.codes[0] == 10 || key2.codes[0] == -1 || key2.codes[0] == -6) {
                            c = 0;
                            paint.setTextSize(this.mEndLabelSize);
                            if (key2.codes[0] == 10 || key2.codes[0] == -2 || key2.codes[0] == -6 || key2.codes[0] == -7) {
                                paint.setFakeBoldText(false);
                            } else {
                                paint.setFakeBoldText(false);
                            }
                        } else if (key2.codes[0] == -7) {
                            paint.setTextSize(this.mSkipSymbolsLabelSize);
                            paint.setFakeBoldText(false);
                        } else {
                            paint.setTextSize(this.mNumberLetterSize);
                            if (Character.isDigit(string.charAt(0))) {
                                paint.setFakeBoldText(false);
                            } else if (string.equals("·")) {
                                paint.setTextSize(getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_password_kbd_symbols_center_dot));
                                paint.setFakeBoldText(true);
                                c = 0;
                            } else {
                                paint.setTextSize(this.mSymbolsLabelSize);
                                c = 0;
                                paint.setFakeBoldText(false);
                            }
                        }
                        typeface = this.mTypeface;
                        if (typeface != null) {
                            paint.setTypeface(typeface);
                        }
                        if (key2.codes[c] == 10) {
                            paint.setTypeface(this.mTypeface);
                        }
                        Paint.FontMetricsInt fontMetricsInt2 = paint.getFontMetricsInt();
                        canvas.drawText(string, (((key2.width - rect2.left) - rect2.right) / 2) + rect2.left, (((key2.height - (fontMetricsInt2.bottom - fontMetricsInt2.top)) / 2) - fontMetricsInt2.top) + ((rect2.bottom - rect2.top) / 2), paint);
                    }
                    c = 0;
                    typeface = this.mTypeface;
                    if (typeface != null) {
                        paint.setTypeface(typeface);
                    }
                    if (key2.codes[c] == 10) {
                        paint.setTypeface(this.mTypeface);
                    }
                    Paint.FontMetricsInt fontMetricsInt3 = paint.getFontMetricsInt();
                    canvas.drawText(string, (((key2.width - rect2.left) - rect2.right) / 2) + rect2.left, (((key2.height - (fontMetricsInt3.bottom - fontMetricsInt3.top)) / 2) - fontMetricsInt3.top) + ((rect2.bottom - rect2.top) / 2), paint);
                } else {
                    if (key2.icon != null) {
                        int intrinsicWidth = ((((key2.width - rect2.left) - rect2.right) - key2.icon.getIntrinsicWidth()) / 2) + rect2.left;
                        int intrinsicHeight = ((((key2.height - rect2.top) - rect2.bottom) - key2.icon.getIntrinsicHeight()) / 2) + rect2.top;
                        canvas.translate(intrinsicWidth, intrinsicHeight);
                        key2.icon.setBounds(0, 0, key2.icon.getIntrinsicWidth(), key2.icon.getIntrinsicHeight());
                        key2.icon.draw(canvas);
                        canvas.translate(-intrinsicWidth, -intrinsicHeight);
                    }
                    canvas.translate((-key2.x) - paddingLeft, (-key2.y) - paddingTop);
                }
                canvas.translate((-key2.x) - paddingLeft, (-key2.y) - paddingTop);
            } else {
                z = z;
                rect2 = rect2;
            }
            i4++;
            rect2 = rect2;
            z = z;
            i3 = 0;
        }
        this.mInvalidatedKey = null;
        if (this.mMiniKeyboardOnScreen) {
            paint.setColor(((int) (this.mBackgroundDimAmount * 255.0f)) << 24);
            canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), paint);
        }
        this.mCanvas.restore();
        this.mDrawPending = false;
        this.mDirtyRect.setEmpty();
    }

    /* JADX WARN: Code duplicated, block: B:14:0x003f A[PHI: r6
  0x003f: PHI (r6v9 int) = (r6v3 int), (r6v11 int) binds: [B:13:0x003d, B:10:0x0039] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:17:0x0046  */
    /* JADX WARN: Code duplicated, block: B:19:0x004b  */
    /* JADX WARN: Code duplicated, block: B:22:0x0051  */
    /* JADX WARN: Code duplicated, block: B:25:0x0059  */
    /* JADX WARN: Code duplicated, block: B:29:0x0070 A[LOOP:2: B:28:0x006e->B:29:0x0070, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:30:0x007f A[LOOP:1: B:23:0x0052->B:30:0x007f, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:31:0x0086 A[PHI: r12 r13
  0x0086: PHI (r12v2 int) = (r12v1 int), (r12v5 int) binds: [B:16:0x0044, B:20:0x004e] A[DONT_GENERATE, DONT_INLINE]
  0x0086: PHI (r13v2 int) = (r13v1 int), (r13v5 int) binds: [B:16:0x0044, B:20:0x004e] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:50:0x0088 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:51:0x005d A[SYNTHETIC] */
    private int getKeyIndices(int i, int i2, int[] iArr) {
        int iSquaredDistanceFrom;
        int i3;
        boolean z;
        SecurityKeyboard.Key[] keyArr;
        int length;
        int i4;
        int[] iArr2;
        int i5;
        SecurityKeyboard.Key[] keyArr2 = this.mKeys;
        int i6 = this.mProximityThreshold + 1;
        Arrays.fill(this.mDistances, Integer.MAX_VALUE);
        int[] nearestKeys = this.mKeyboard.getNearestKeys(i, i2);
        int length2 = nearestKeys.length;
        int i7 = i6;
        int i8 = 0;
        int i9 = -1;
        int i10 = -1;
        while (i8 < length2) {
            SecurityKeyboard.Key key = keyArr2[nearestKeys[i8]];
            boolean zIsInside = key.isInside(i, i2);
            if (zIsInside) {
                i9 = nearestKeys[i8];
            }
            if (this.mProximityCorrectOn) {
                iSquaredDistanceFrom = key.squaredDistanceFrom(i, i2);
                if (iSquaredDistanceFrom < this.mProximityThreshold) {
                    i3 = iSquaredDistanceFrom;
                    z = true;
                }
                if (z) {
                    keyArr = keyArr2;
                    break;
                    break;
                }
                length = key.codes.length;
                if (i3 < i7) {
                    i10 = nearestKeys[i8];
                    i7 = i3;
                }
                if (iArr == null) {
                    keyArr = keyArr2;
                } else {
                    i4 = 0;
                    while (true) {
                        iArr2 = this.mDistances;
                        keyArr = keyArr2;
                        if (i4 < iArr2.length) {
                            if (iArr2[i4] > i3) {
                                int i11 = i4 + length;
                                System.arraycopy(iArr2, i4, iArr2, i11, (iArr2.length - i4) - length);
                                System.arraycopy(iArr, i4, iArr, i11, (iArr.length - i4) - length);
                                for (i5 = 0; i5 < length; i5++) {
                                    int i12 = i4 + i5;
                                    iArr[i12] = key.codes[i5];
                                    this.mDistances[i12] = i3;
                                }
                                break;
                            }
                            i4++;
                            keyArr2 = keyArr;
                        }
                    }
                }
                break;
                i8++;
                keyArr2 = keyArr;
                nearestKeys = nearestKeys;
            } else {
                iSquaredDistanceFrom = 0;
            }
            if (zIsInside) {
                i3 = iSquaredDistanceFrom;
                z = true;
            } else {
                i3 = iSquaredDistanceFrom;
                z = false;
            }
            if (z) {
                keyArr = keyArr2;
                break;
                break;
            }
            length = key.codes.length;
            if (i3 < i7) {
                i10 = nearestKeys[i8];
                i7 = i3;
            }
            if (iArr == null) {
                keyArr = keyArr2;
            } else {
                i4 = 0;
                while (true) {
                    iArr2 = this.mDistances;
                    keyArr = keyArr2;
                    if (i4 < iArr2.length) {
                        if (iArr2[i4] > i3) {
                            int i13 = i4 + length;
                            System.arraycopy(iArr2, i4, iArr2, i13, (iArr2.length - i4) - length);
                            System.arraycopy(iArr, i4, iArr, i13, (iArr.length - i4) - length);
                            while (i5 < length) {
                                int i14 = i4 + i5;
                                iArr[i14] = key.codes[i5];
                                this.mDistances[i14] = i3;
                            }
                            break;
                            break;
                        }
                        i4++;
                        keyArr2 = keyArr;
                    }
                }
            }
            break;
            break;
            i8++;
            keyArr2 = keyArr;
            nearestKeys = nearestKeys;
        }
        int i15 = i9 == -1 ? i10 : i9;
        if (!isSecurityNumericKeyboard() || i > this.mSpecialKeyWidth || i2 > (this.mSpecialKeyHeight + this.mVerticalCorrection) - this.mLineWidth) {
            return i15;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void detectAndSendKey(int i, int i2, int i3, long j) {
        if (i != -1) {
            SecurityKeyboard.Key[] keyArr = this.mKeys;
            if (i < keyArr.length) {
                SecurityKeyboard.Key key = keyArr[i];
                if (key.text != null) {
                    this.mKeyboardActionListener.onText(key.text);
                    this.mKeyboardActionListener.onRelease(-1);
                } else {
                    int i4 = key.codes[0];
                    int[] iArr = new int[MAX_NEARBY_KEYS];
                    Arrays.fill(iArr, -1);
                    getKeyIndices(i2, i3, iArr);
                    if (this.mInMultiTap) {
                        if (this.mTapCount != -1) {
                            this.mKeyboardActionListener.onKey(-5, KEY_DELETE);
                            sendCharToTarget(i4, key);
                        } else {
                            this.mTapCount = 0;
                        }
                        i4 = key.codes[this.mTapCount];
                    }
                    sendCharToTarget(i4, key);
                    this.mKeyboardActionListener.onKey(i4, iArr);
                    this.mKeyboardActionListener.onRelease(i4);
                }
                this.mLastSentIndex = i;
                this.mLastTapTime = j;
            }
        }
    }

    private CharSequence getPreviewText(SecurityKeyboard.Key key) {
        if (this.mInMultiTap) {
            this.mPreviewLabel.setLength(0);
            StringBuilder sb = this.mPreviewLabel;
            int[] iArr = key.codes;
            int i = this.mTapCount;
            sb.append((char) iArr[i >= 0 ? i : 0]);
            return adjustCase(this.mPreviewLabel);
        }
        return adjustCase(key.label);
    }

    private void showPreview(int i) {
        int i2 = this.mCurrentKeyIndex;
        ColorPopupWindow colorPopupWindow = this.mPreviewPopup;
        this.mCurrentKeyIndex = i;
        SecurityKeyboard.Key[] keyArr = this.mKeys;
        int i3 = this.mCurrentKeyIndex;
        if (i2 != i3) {
            if (i2 != -1 && keyArr.length > i2) {
                SecurityKeyboard.Key key = keyArr[i2];
                key.onReleased(i3 == -1);
                invalidateKey(i2);
                int i4 = key.codes[0];
                sendAccessibilityEventForUnicodeCharacter(256, i4);
                sendAccessibilityEventForUnicodeCharacter(65536, i4);
            }
            int i5 = this.mCurrentKeyIndex;
            if (i5 != -1 && keyArr.length > i5) {
                SecurityKeyboard.Key key2 = keyArr[i5];
                key2.onPressed();
                invalidateKey(this.mCurrentKeyIndex);
                int i6 = key2.codes[0];
                sendAccessibilityEventForUnicodeCharacter(128, i6, key2);
                sendAccessibilityEventForUnicodeCharacter(32768, i6, key2);
            }
        }
        boolean zIsKeyPreview = isKeyPreview(this.mCurrentKeyIndex);
        if (i2 != this.mCurrentKeyIndex && this.mShowPreview && zIsKeyPreview) {
            this.mHandler.removeMessages(1);
            if (colorPopupWindow.isShowing() && i == -1) {
                Handler handler = this.mHandler;
                handler.sendMessageDelayed(handler.obtainMessage(2), 75L);
            }
            if (i != -1) {
                if (colorPopupWindow.isShowing() && this.mPreviewText.getVisibility() == 0) {
                    showKey(i);
                } else {
                    showKey(i);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showKey(int i) {
        ColorPopupWindow colorPopupWindow = this.mPreviewPopup;
        SecurityKeyboard.Key[] keyArr = this.mKeys;
        if (i < 0 || i >= keyArr.length) {
            return;
        }
        SecurityKeyboard.Key key = keyArr[i];
        if (key.icon != null) {
            this.mPreviewText.setCompoundDrawables(null, null, null, key.iconPreview != null ? key.iconPreview : key.icon);
            this.mPreviewText.setText((CharSequence) null);
        } else {
            this.mPreviewText.setCompoundDrawables(null, null, null, null);
            this.mPreviewText.setText(getPreviewText(key));
            if (key.label.length() > 1 && key.codes.length < 2) {
                this.mPreviewText.setTextSize(0, this.mKeyTextSize);
                this.mPreviewText.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                this.mPreviewText.setTextSize(0, this.mPreviewTextSizeLarge);
                this.mPreviewText.setTypeface(this.mTypeface);
            }
        }
        this.mPreviewText.measure(View.MeasureSpec.makeMeasureSpec(0, 0), View.MeasureSpec.makeMeasureSpec(0, 0));
        int i2 = this.mPreviewWidth;
        int i3 = this.mPreviewHeight;
        ViewGroup.LayoutParams layoutParams = this.mPreviewText.getLayoutParams();
        if (layoutParams != null) {
            layoutParams.width = i2;
            layoutParams.height = i3;
        }
        if (!this.mPreviewCentered) {
            this.mPopupPreviewX = ((key.x + (key.width / 2)) - (this.mPreviewWidth / 2)) + getPaddingLeft();
            this.mPopupPreviewY = (key.y - i3) + this.mPreviewOffset;
        } else {
            this.mPopupPreviewX = 160 - (this.mPreviewText.getMeasuredWidth() / 2);
            this.mPopupPreviewY = -this.mPreviewText.getMeasuredHeight();
        }
        this.mHandler.removeMessages(2);
        getLocationInWindow(this.mCoordinates);
        int[] iArr = this.mCoordinates;
        iArr[0] = iArr[0] + this.mMiniKeyboardOffsetX;
        iArr[1] = iArr[1] + this.mMiniKeyboardOffsetY;
        this.mPreviewText.getBackground().setState(key.popupResId != 0 ? LONG_PRESSABLE_STATE_SET : EMPTY_STATE_SET);
        int i4 = this.mPopupPreviewX;
        int[] iArr2 = this.mCoordinates;
        this.mPopupPreviewX = i4 + iArr2[0];
        this.mPopupPreviewY += iArr2[1];
        getLocationOnScreen(iArr2);
        if (this.mPopupPreviewY + this.mCoordinates[1] < 0) {
            if (key.x + key.width <= getWidth() / 2) {
                this.mPopupPreviewX += (int) (((double) key.width) * 2.5d);
            } else {
                this.mPopupPreviewX -= (int) (((double) key.width) * 2.5d);
            }
            this.mPopupPreviewY += i3;
        }
        if (colorPopupWindow.isShowing()) {
            colorPopupWindow.update(this.mPopupPreviewX, this.mPopupPreviewY, i2, i3);
        } else {
            colorPopupWindow.setWidth(i2);
            colorPopupWindow.setHeight(i3);
            colorPopupWindow.showAtLocation(this.mPopupParent, 0, this.mPopupPreviewX, this.mPopupPreviewY);
        }
        this.mPreviewText.setVisibility(0);
    }

    private void sendAccessibilityEventForUnicodeCharacter(int i, int i2) {
        String string;
        AccessibilityManager accessibilityManager = this.mAccessibilityManager;
        if (accessibilityManager == null || !accessibilityManager.isEnabled()) {
            return;
        }
        AccessibilityEvent accessibilityEventObtain = AccessibilityEvent.obtain(i);
        onInitializeAccessibilityEvent(accessibilityEventObtain);
        if (i2 != 10) {
            switch (i2) {
                case SecurityKeyboard.KEYCODE_ALT /* -6 */:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_alt);
                    break;
                case -5:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_delete);
                    break;
                case -4:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_done);
                    break;
                case -3:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_cancel);
                    break;
                case -2:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_mode_change);
                    break;
                case -1:
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_shift);
                    break;
                default:
                    string = String.valueOf((char) i2);
                    break;
            }
        } else {
            string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_enter);
        }
        accessibilityEventObtain.getText().add(string);
        this.mAccessibilityManager.sendAccessibilityEvent(accessibilityEventObtain);
    }

    public void invalidateAllKeys() {
        this.mDirtyRect.union(0, 0, getWidth(), getHeight());
        this.mDrawPending = true;
        invalidate();
    }

    public void invalidateKey(int i) {
        SecurityKeyboard.Key[] keyArr = this.mKeys;
        if (keyArr != null && i >= 0 && i < keyArr.length) {
            SecurityKeyboard.Key key = keyArr[i];
            this.mInvalidatedKey = key;
            this.mDirtyRect.union(key.x + getPaddingLeft(), key.y + getPaddingTop(), key.x + key.width + getPaddingLeft(), key.y + key.height + getPaddingTop());
            onBufferDraw();
            invalidate(key.x + getPaddingLeft(), key.y + getPaddingTop(), key.x + key.width + getPaddingLeft(), key.y + key.height + getPaddingTop());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean openPopupIfRequired(MotionEvent motionEvent) {
        int i;
        if (this.mPopupLayout != 0 && (i = this.mCurrentKey) >= 0) {
            SecurityKeyboard.Key[] keyArr = this.mKeys;
            if (i < keyArr.length) {
                boolean zOnLongPress = onLongPress(keyArr[i]);
                if (zOnLongPress) {
                    this.mAbortKey = true;
                    showPreview(-1);
                }
                return zOnLongPress;
            }
        }
        return false;
    }

    protected boolean onLongPress(SecurityKeyboard.Key key) {
        SecurityKeyboard securityKeyboard;
        int i = key.popupResId;
        if (i == 0) {
            return false;
        }
        this.mMiniKeyboardContainer = this.mMiniKeyboardCache.get(key);
        View view = this.mMiniKeyboardContainer;
        if (view == null) {
            this.mMiniKeyboardContainer = ((LayoutInflater) getContext().getSystemService("layout_inflater")).inflate(this.mPopupLayout, (ViewGroup) null);
            this.mMiniKeyboard = (SecurityKeyboardView) this.mMiniKeyboardContainer.findViewById(R.id.keyboardView);
            View viewFindViewById = this.mMiniKeyboardContainer.findViewById(R.id.closeButton);
            if (viewFindViewById != null) {
                viewFindViewById.setOnClickListener(this);
            }
            this.mMiniKeyboard.setOnKeyboardActionListener(new OnKeyboardActionListener() { // from class: com.color.support.widget.SecurityKeyboardView.4
                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void swipeDown() {
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void swipeLeft() {
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void swipeRight() {
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void swipeUp() {
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void onKey(int i2, int[] iArr) {
                    SecurityKeyboardView.this.mKeyboardActionListener.onKey(i2, iArr);
                    SecurityKeyboardView.this.dismissPopupKeyboard();
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void onText(CharSequence charSequence) {
                    SecurityKeyboardView.this.mKeyboardActionListener.onText(charSequence);
                    SecurityKeyboardView.this.dismissPopupKeyboard();
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void onPress(int i2) {
                    SecurityKeyboardView.this.mKeyboardActionListener.onPress(i2);
                }

                @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
                public void onRelease(int i2) {
                    SecurityKeyboardView.this.mKeyboardActionListener.onRelease(i2);
                }
            });
            if (key.popupCharacters != null) {
                securityKeyboard = new SecurityKeyboard(getContext(), i, key.popupCharacters, -1, getPaddingRight() + getPaddingLeft());
            } else {
                securityKeyboard = new SecurityKeyboard(getContext(), i);
            }
            this.mMiniKeyboard.setKeyboard(securityKeyboard);
            this.mMiniKeyboard.setPopupParent(this);
            this.mMiniKeyboardContainer.measure(View.MeasureSpec.makeMeasureSpec(getWidth(), Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(getHeight(), Integer.MIN_VALUE));
            this.mMiniKeyboardCache.put(key, this.mMiniKeyboardContainer);
        } else {
            this.mMiniKeyboard = (SecurityKeyboardView) view.findViewById(R.id.keyboardView);
        }
        getLocationInWindow(this.mCoordinates);
        this.mPopupX = key.x + getPaddingLeft();
        this.mPopupY = key.y + getPaddingTop();
        this.mPopupX = (this.mPopupX + key.width) - this.mMiniKeyboardContainer.getMeasuredWidth();
        this.mPopupY -= this.mMiniKeyboardContainer.getMeasuredHeight();
        int paddingRight = this.mPopupX + this.mMiniKeyboardContainer.getPaddingRight() + this.mCoordinates[0];
        int paddingBottom = this.mPopupY + this.mMiniKeyboardContainer.getPaddingBottom() + this.mCoordinates[1];
        this.mMiniKeyboard.setPopupOffset(paddingRight < 0 ? 0 : paddingRight, paddingBottom);
        this.mMiniKeyboard.setNewShifted(getNewShifted());
        this.mPopupKeyboard.setContentView(this.mMiniKeyboardContainer);
        this.mPopupKeyboard.setWidth(this.mMiniKeyboardContainer.getMeasuredWidth());
        this.mPopupKeyboard.setHeight(this.mMiniKeyboardContainer.getMeasuredHeight());
        this.mPopupKeyboard.showAtLocation(this, 0, paddingRight, paddingBottom);
        this.mMiniKeyboardOnScreen = true;
        invalidateAllKeys();
        return true;
    }

    @Override // android.view.View
    public boolean onHoverEvent(MotionEvent motionEvent) {
        AccessibilityManager accessibilityManager = this.mAccessibilityManager;
        if (accessibilityManager != null && accessibilityManager.isTouchExplorationEnabled() && motionEvent.getPointerCount() == 1) {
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
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int pointerCount = motionEvent.getPointerCount();
        int action = motionEvent.getAction();
        long eventTime = motionEvent.getEventTime();
        boolean zOnModifiedTouchEvent = true;
        if (pointerCount != this.mOldPointerCount) {
            if (pointerCount == 1) {
                MotionEvent motionEventObtain = MotionEvent.obtain(eventTime, eventTime, 0, motionEvent.getX(), motionEvent.getY(), motionEvent.getMetaState());
                boolean zOnModifiedTouchEvent2 = onModifiedTouchEvent(motionEventObtain, false);
                motionEventObtain.recycle();
                zOnModifiedTouchEvent = action == 1 ? onModifiedTouchEvent(motionEvent, true) : zOnModifiedTouchEvent2;
            } else {
                MotionEvent motionEventObtain2 = MotionEvent.obtain(eventTime, eventTime, 1, this.mOldPointerX, this.mOldPointerY, motionEvent.getMetaState());
                zOnModifiedTouchEvent = onModifiedTouchEvent(motionEventObtain2, true);
                motionEventObtain2.recycle();
            }
        } else if (pointerCount == 1) {
            zOnModifiedTouchEvent = onModifiedTouchEvent(motionEvent, false);
            this.mOldPointerX = motionEvent.getX();
            this.mOldPointerY = motionEvent.getY();
        }
        this.mOldPointerCount = pointerCount;
        return zOnModifiedTouchEvent;
    }

    /* JADX WARN: Code duplicated, block: B:113:0x0225  */
    /* JADX WARN: Code duplicated, block: B:122:0x025d  */
    /* JADX WARN: Code duplicated, block: B:148:0x02ea  */
    /* JADX WARN: Code duplicated, block: B:150:0x02ef  */
    private boolean onModifiedTouchEvent(MotionEvent motionEvent, boolean z) {
        String text;
        int i;
        int i2;
        int i3;
        int indexIndices;
        OnKeyboardCharListener onKeyboardCharListener;
        boolean z2;
        int i4;
        int indexIndices2;
        int i5;
        int x = ((int) motionEvent.getX()) - getPaddingLeft();
        int y = ((int) motionEvent.getY()) - getPaddingTop();
        int i6 = this.mVerticalCorrection;
        if (y >= (-i6)) {
            y += i6;
        }
        int action = motionEvent.getAction();
        long eventTime = motionEvent.getEventTime();
        int keyIndices = getKeyIndices(x, y, null);
        if (!isKeyboardViewEnabled()) {
            SecurityKeyboard.Key[] keyArr = this.mKeys;
            if (keyIndices != keyArr.length - 1) {
                if (this.mIsDownFlag && (i5 = this.mPreviousKey) != -1 && i5 == keyArr.length - 1) {
                    if (keyArr[i5].pressed) {
                        this.mKeys[this.mPreviousKey].onReleased(this.mCurrentKeyIndex == -1);
                        this.mCurrentKeyIndex = -1;
                        this.mIsDownFlag = false;
                    }
                    invalidateKey(this.mPreviousKey);
                }
                return false;
            }
        }
        this.mPossiblePoly = z;
        if (action == 0) {
            this.mSwipeTracker.clear();
        }
        this.mSwipeTracker.addMovement(motionEvent);
        if (this.mAbortKey && action != 0 && action != 3) {
            return true;
        }
        if (this.mGestureDetector.onTouchEvent(motionEvent)) {
            showPreview(-1);
            this.mHandler.removeMessages(3);
            this.mHandler.removeMessages(4);
            return true;
        }
        if (this.mMiniKeyboardOnScreen && action != 3) {
            return true;
        }
        int x2 = (int) motionEvent.getX();
        int y2 = (int) motionEvent.getY();
        int indexIndices3 = getIndexIndices(x2, y2);
        if (action == 0) {
            this.mAbortKey = false;
            this.mStartX = x;
            this.mStartY = y;
            this.mLastCodeX = x;
            this.mLastCodeY = y;
            this.mLastKeyTime = 0L;
            this.mCurrentKeyTime = 0L;
            this.mLastKey = -1;
            this.mCurrentKey = keyIndices;
            this.mDownKey = keyIndices;
            this.mDownTime = motionEvent.getEventTime();
            this.mLastMoveTime = this.mDownTime;
            checkMultiTap(eventTime, keyIndices);
            if (isSecurityNumericKeyboard() && -1 != indexIndices3 && indexIndices3 < this.mSpecialSymbols.length) {
                this.mKeyboardActionListener.onPress(-1);
            } else {
                this.mKeyboardActionListener.onPress(keyIndices != -1 ? this.mKeys[keyIndices].codes[0] : 0);
            }
            int i7 = this.mCurrentKey;
            if (i7 != -1) {
                this.mPreviousKey = i7;
            }
            if (this.mCurrentKey == this.mKeys.length - 1) {
                this.mIsDownFlag = true;
            }
            int i8 = this.mCurrentKey;
            if (i8 >= 0 && this.mKeys[i8].repeatable) {
                this.mRepeatKeyIndex = this.mCurrentKey;
                this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(3), 400L);
                repeatKey();
                if (this.mAbortKey) {
                    this.mRepeatKeyIndex = -1;
                } else {
                    if (this.mCurrentKey != -1) {
                        this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(4, motionEvent), LONGPRESS_TIMEOUT);
                    }
                    showPreview(keyIndices);
                    if (isSecurityNumericKeyboard()) {
                        this.mPreviousIndex = indexIndices3;
                        sendAccessibilityViewText(indexIndices3);
                        setIconPressed(indexIndices3, true);
                        Drawable itemBg = this.mItem.get(indexIndices3).getItemBg();
                        text = this.mItem.get(indexIndices3).getText();
                        refreshIconState(indexIndices3, itemBg);
                        invalidate();
                        if (text != null) {
                            int[] iconState = getIconState(indexIndices3);
                            ColorStateList colorStateList = this.mItemTextColor;
                            this.mItem.get(indexIndices3).mSpecialTextPaint.setColor(colorStateList.getColorForState(iconState, colorStateList.getDefaultColor()));
                            invalidate();
                        }
                    }
                }
            } else {
                if (this.mCurrentKey != -1) {
                    this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(4, motionEvent), LONGPRESS_TIMEOUT);
                }
                showPreview(keyIndices);
                if (isSecurityNumericKeyboard() && -1 != indexIndices3 && indexIndices3 < this.mSpecialSymbols.length) {
                    this.mPreviousIndex = indexIndices3;
                    sendAccessibilityViewText(indexIndices3);
                    setIconPressed(indexIndices3, true);
                    Drawable itemBg2 = this.mItem.get(indexIndices3).getItemBg();
                    text = this.mItem.get(indexIndices3).getText();
                    refreshIconState(indexIndices3, itemBg2);
                    invalidate();
                    if (text != null && this.mItemTextColor != null) {
                        int[] iconState2 = getIconState(indexIndices3);
                        ColorStateList colorStateList2 = this.mItemTextColor;
                        this.mItem.get(indexIndices3).mSpecialTextPaint.setColor(colorStateList2.getColorForState(iconState2, colorStateList2.getDefaultColor()));
                        invalidate();
                    }
                }
            }
        } else if (action == 1) {
            removeMessages();
            if (keyIndices == this.mCurrentKey) {
                this.mCurrentKeyTime += eventTime - this.mLastMoveTime;
            } else {
                resetMultiTap();
                this.mLastKey = this.mCurrentKey;
                this.mLastKeyTime = (this.mCurrentKeyTime + eventTime) - this.mLastMoveTime;
                this.mCurrentKey = keyIndices;
                this.mCurrentKeyTime = 0L;
            }
            long j = this.mCurrentKeyTime;
            if (j >= this.mLastKeyTime || j >= 70) {
                i = -1;
            } else {
                int i9 = this.mLastKey;
                i = -1;
                if (i9 != -1) {
                    this.mCurrentKey = i9;
                    i2 = this.mLastCodeX;
                    i3 = this.mLastCodeY;
                }
                showPreview(i);
                Arrays.fill(this.mKeyIndices, i);
                if (this.mRepeatKeyIndex == i && !this.mMiniKeyboardOnScreen && !this.mAbortKey) {
                    detectAndSendKey(this.mCurrentKey, i2, i3, eventTime);
                }
                invalidateKey(keyIndices);
                this.mRepeatKeyIndex = -1;
                if (this.mCurrentKey == this.mKeys.length - 1) {
                    this.mIsDownFlag = false;
                }
                if (isSecurityNumericKeyboard() && -1 != (indexIndices = getIndexIndices(x2, y2)) && indexIndices < this.mSpecialSymbols.length) {
                    setItemRestore(indexIndices);
                    this.mKeyboardActionListener.onKey(this.mSpecialSymbols[indexIndices].charAt(0), null);
                    this.mKeyboardActionListener.onRelease(this.mSpecialSymbols[indexIndices].charAt(0));
                    onKeyboardCharListener = this.mKeyboardCharListener;
                    if (onKeyboardCharListener != null) {
                        onKeyboardCharListener.onCharacter(this.mSpecialSymbols[indexIndices], 0);
                    }
                }
                x = i2;
                y = i3;
            }
            i2 = x;
            i3 = y;
            showPreview(i);
            Arrays.fill(this.mKeyIndices, i);
            if (this.mRepeatKeyIndex == i) {
                detectAndSendKey(this.mCurrentKey, i2, i3, eventTime);
            }
            invalidateKey(keyIndices);
            this.mRepeatKeyIndex = -1;
            if (this.mCurrentKey == this.mKeys.length - 1) {
                this.mIsDownFlag = false;
            }
            if (isSecurityNumericKeyboard()) {
                setItemRestore(indexIndices);
                this.mKeyboardActionListener.onKey(this.mSpecialSymbols[indexIndices].charAt(0), null);
                this.mKeyboardActionListener.onRelease(this.mSpecialSymbols[indexIndices].charAt(0));
                onKeyboardCharListener = this.mKeyboardCharListener;
                if (onKeyboardCharListener != null) {
                    onKeyboardCharListener.onCharacter(this.mSpecialSymbols[indexIndices], 0);
                }
            }
            x = i2;
            y = i3;
        } else if (action == 2) {
            if (keyIndices == -1) {
                z2 = false;
            } else {
                int i10 = this.mCurrentKey;
                if (i10 == -1) {
                    this.mCurrentKey = keyIndices;
                    this.mCurrentKeyTime = eventTime - this.mDownTime;
                } else if (keyIndices == i10) {
                    this.mCurrentKeyTime += eventTime - this.mLastMoveTime;
                    z2 = true;
                } else if (this.mRepeatKeyIndex == -1) {
                    resetMultiTap();
                    this.mLastKey = this.mCurrentKey;
                    this.mLastCodeX = this.mLastX;
                    this.mLastCodeY = this.mLastY;
                    this.mLastKeyTime = (this.mCurrentKeyTime + eventTime) - this.mLastMoveTime;
                    this.mCurrentKey = keyIndices;
                    this.mCurrentKeyTime = 0L;
                }
                z2 = false;
            }
            if (z2) {
                i4 = -1;
            } else {
                this.mHandler.removeMessages(4);
                i4 = -1;
                if (keyIndices != -1) {
                    this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(4, motionEvent), LONGPRESS_TIMEOUT);
                }
            }
            int i11 = this.mCurrentKey;
            if (i11 != i4) {
                this.mPreviousKey = i11;
            }
            showPreview(this.mCurrentKey);
            this.mLastMoveTime = eventTime;
            if (isSecurityNumericKeyboard()) {
                if (indexIndices3 != this.mPreviousIndex && i4 != indexIndices3 && indexIndices3 < this.mSpecialSymbols.length) {
                    setIconPressed(indexIndices3, true);
                    Drawable itemBg3 = this.mItem.get(indexIndices3).getItemBg();
                    String text2 = this.mItem.get(indexIndices3).getText();
                    refreshIconState(indexIndices3, itemBg3);
                    invalidate();
                    if (text2 != null && this.mItemTextColor != null) {
                        int[] iconState3 = getIconState(indexIndices3);
                        ColorStateList colorStateList3 = this.mItemTextColor;
                        this.mItem.get(indexIndices3).mSpecialTextPaint.setColor(colorStateList3.getColorForState(iconState3, colorStateList3.getDefaultColor()));
                        invalidate();
                    }
                }
                int i12 = this.mPreviousIndex;
                if (-1 != i12 && indexIndices3 != i12 && i12 < this.mSpecialSymbols.length) {
                    setItemRestore(i12);
                }
                this.mPreviousIndex = indexIndices3;
            }
        } else if (action == 3) {
            removeMessages();
            dismissPopupKeyboard();
            this.mAbortKey = true;
            showPreview(-1);
            invalidateKey(this.mCurrentKey);
            if (isSecurityNumericKeyboard() && -1 != (indexIndices2 = getIndexIndices(x2, y2)) && indexIndices2 < this.mSpecialSymbols.length) {
                setItemRestore(indexIndices2);
            }
        }
        this.mLastX = x;
        this.mLastY = y;
        return true;
    }

    private void sendAccessibilityViewText(int i) {
        String string;
        AccessibilityManager accessibilityManager = this.mAccessibilityManager;
        if (accessibilityManager == null || !accessibilityManager.isEnabled()) {
            return;
        }
        if (i == 0) {
            string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_asterisk);
        } else if (i == 1) {
            string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_minus);
        } else if (i == 2) {
            string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_atsymbol);
        } else {
            string = i != 3 ? null : getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_dollar);
        }
        if (string != null) {
            announceForAccessibility(string);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean repeatKey() {
        SecurityKeyboard.Key key = this.mKeys[this.mRepeatKeyIndex];
        detectAndSendKey(this.mCurrentKey, key.x, key.y, this.mLastTapTime);
        return true;
    }

    protected void swipeRight() {
        this.mKeyboardActionListener.swipeRight();
    }

    protected void swipeLeft() {
        this.mKeyboardActionListener.swipeLeft();
    }

    protected void swipeUp() {
        this.mKeyboardActionListener.swipeUp();
    }

    protected void swipeDown() {
        this.mKeyboardActionListener.swipeDown();
    }

    public void closing() {
        if (this.mPreviewPopup.isShowing()) {
            this.mPreviewPopup.dismiss();
        }
        this.mPreviousKey = -1;
        removeMessages();
        dismissPopupKeyboard();
        this.mBuffer = null;
        this.mCanvas = null;
        this.mMiniKeyboardCache.clear();
    }

    private void removeMessages() {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeMessages(3);
            this.mHandler.removeMessages(4);
            this.mHandler.removeMessages(1);
        }
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        closing();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissPopupKeyboard() {
        if (this.mPopupKeyboard.isShowing()) {
            this.mPopupKeyboard.dismiss();
            this.mMiniKeyboardOnScreen = false;
            invalidateAllKeys();
        }
    }

    public boolean handleBack() {
        if (!this.mPopupKeyboard.isShowing()) {
            return false;
        }
        dismissPopupKeyboard();
        return true;
    }

    private void resetMultiTap() {
        this.mLastSentIndex = -1;
        this.mTapCount = 0;
        this.mLastTapTime = -1L;
        this.mInMultiTap = false;
    }

    private void checkMultiTap(long j, int i) {
        if (i == -1) {
            return;
        }
        SecurityKeyboard.Key key = this.mKeys[i];
        if (key.codes.length <= 1) {
            if (j > this.mLastTapTime + 800 || i != this.mLastSentIndex) {
                resetMultiTap();
                return;
            }
            return;
        }
        this.mInMultiTap = true;
        if (j < this.mLastTapTime + 800 && i == this.mLastSentIndex) {
            this.mTapCount = (this.mTapCount + 1) % key.codes.length;
        } else {
            this.mTapCount = -1;
        }
    }

    private void drawSpecialSymbol(Canvas canvas, int i) {
        float f = this.mSpecialKeyHeight;
        String[] strArr = this.mSpecialSymbols;
        float length = (f - ((strArr.length - 1) * this.mLineWidth)) / strArr.length;
        for (int i2 = 0; i2 < this.mSpecialSymbols.length; i2++) {
            Drawable itemBg = this.mItem.get(i2).getItemBg();
            if (itemBg != null) {
                int paddingLeft = getPaddingLeft() + i;
                int i3 = this.mSpecialKeyWidth + paddingLeft;
                float f2 = i2;
                float f3 = length * f2;
                int paddingTop = (int) (getPaddingTop() + f3 + (this.mLineWidth * f2));
                float paddingTop2 = getPaddingTop() + f3 + (f2 * this.mLineWidth);
                itemBg.setBounds(paddingLeft, paddingTop, i3, (int) (paddingTop + length));
                itemBg.draw(canvas);
                this.mItem.get(i2).setBottom(paddingTop2 + length);
                this.mItem.get(i2).setTop(paddingTop2);
            }
        }
        for (int i4 = 0; i4 < this.mSpecialSymbols.length; i4++) {
            TextPaint textPaint = this.mItem.get(i4).mSpecialTextPaint;
            Paint.FontMetricsInt fontMetricsInt = textPaint.getFontMetricsInt();
            String str = this.mSpecialSymbols[i4];
            if (str != null) {
                canvas.drawText(this.mSpecialSymbols[i4], getPaddingLeft() + ((this.mSpecialKeyWidth - ((int) textPaint.measureText(str))) / 2) + i, (int) (((((getPaddingTop() + this.mBgTopOffset) + (i4 * (this.mLineWidth + length))) + (length / 2.0f)) - ((fontMetricsInt.descent - fontMetricsInt.ascent) / 2)) - fontMetricsInt.ascent), textPaint);
            }
        }
    }

    private void sendCharToTarget(int i, SecurityKeyboard.Key key) {
        OnKeyboardCharListener onKeyboardCharListener = this.mKeyboardCharListener;
        if (onKeyboardCharListener == null || i == -1 || i == -2 || i == -6 || i == -7) {
            return;
        }
        if (i == 10) {
            onKeyboardCharListener.onCharacter("", 2);
            return;
        }
        if (i == 32) {
            onKeyboardCharListener.onCharacter(" ", 0);
            return;
        }
        if (i == -5) {
            onKeyboardCharListener.onCharacter("", 1);
            return;
        }
        String string = key.label == null ? null : adjustCase(key.label).toString();
        if (string != null) {
            this.mKeyboardCharListener.onCharacter(string, 0);
        }
    }

    private void initState() {
        int length = this.mSpecialSymbols.length;
        if (length < 0) {
            return;
        }
        for (int i = 0; i < length; i++) {
            this.mItemBg.add(this.mSpecialItemBg.getConstantState().newDrawable());
            this.mItem.add(new Item(this.mItemBg.get(i), this.mSpecialSymbols[i]));
        }
        for (int i2 = 0; i2 < length; i2++) {
            int[][][] iArr = VIEW_STATE_SETS;
            int[][] iArr2 = VIEW_SETS;
            iArr[i2] = new int[iArr2.length][];
            System.arraycopy(iArr2, 0, iArr[i2], 0, iArr2.length);
        }
        this.mIconState.clear();
        this.mPrivateFlags.clear();
        for (int i3 = 0; i3 < length; i3++) {
            this.mIconState.add(new int[STYLEABLE_LENGTH]);
            this.mPrivateFlags.add(new Integer(0));
            refreshIconState(i3, this.mItem.get(i3).getItemBg());
            ColorStateList colorStateList = this.mItemTextColor;
            if (colorStateList != null) {
                this.mItem.get(i3).mSpecialTextPaint.setColor(colorStateList.getColorForState(getIconState(i3), this.mItemTextColor.getDefaultColor()));
            }
        }
    }

    protected void refreshIconState(int i, Drawable drawable) {
        this.mPrivateFlags.set(i, Integer.valueOf(this.mPrivateFlags.get(i).intValue() | 1024));
        iconStateChanged(i, drawable);
    }

    protected void iconStateChanged(int i, Drawable drawable) {
        int[] iconState = getIconState(i);
        if (drawable == null || !drawable.isStateful()) {
            return;
        }
        drawable.setState(iconState);
    }

    protected int[] getIconState(int i) {
        int iIntValue = this.mPrivateFlags.get(i).intValue();
        if ((iIntValue & 1024) != 0) {
            this.mIconState.set(i, onCreateIconState(i, 0));
            this.mPrivateFlags.set(i, Integer.valueOf(iIntValue & (-1025)));
        }
        return this.mIconState.get(i);
    }

    protected int[] onCreateIconState(int i, int i2) {
        int iIntValue = this.mPrivateFlags.get(i).intValue();
        int i3 = (this.mPrivateFlags.get(i).intValue() & 16384) != 0 ? 16 : 0;
        if ((iIntValue & 32) == 0) {
            i3 |= 8;
        }
        if (hasWindowFocus()) {
            i3 |= 1;
        }
        int[] iArr = VIEW_STATE_SETS[i][i3];
        if (i2 == 0) {
            return iArr;
        }
        if (iArr != null) {
            int[] iArr2 = new int[iArr.length + i2];
            System.arraycopy(iArr, 0, iArr2, 0, iArr.length);
            return iArr2;
        }
        return new int[i2];
    }

    private void setIconPressed(int i, boolean z) {
        int iIntValue = this.mPrivateFlags.get(i).intValue();
        this.mPrivateFlags.set(i, Integer.valueOf(z ? iIntValue | 16384 : iIntValue & (-16385)));
    }

    private int getIndexIndices(int i, int i2) {
        String[] strArr;
        int length;
        if (!isSecurityNumericKeyboard() || (strArr = this.mSpecialSymbols) == null || (length = strArr.length) <= 0) {
            return -1;
        }
        for (int i3 = 0; i3 < length; i3++) {
            if (i >= getPaddingLeft() && i <= this.mSpecialKeyWidth + getPaddingLeft()) {
                float f = i2;
                if (f >= this.mItem.get(i3).getTop() && f <= this.mItem.get(i3).getBottom()) {
                    return i3;
                }
            }
        }
        return -1;
    }

    private void setItemRestore(int i) {
        setIconPressed(i, false);
        Drawable itemBg = this.mItem.get(i).getItemBg();
        String text = this.mItem.get(i).getText();
        refreshIconState(i, itemBg);
        if (text == null || this.mItemTextColor == null) {
            return;
        }
        int[] iconState = getIconState(i);
        ColorStateList colorStateList = this.mItemTextColor;
        this.mItem.get(i).mSpecialTextPaint.setColor(colorStateList.getColorForState(iconState, colorStateList.getDefaultColor()));
        invalidate();
    }

    public boolean isKeyboardViewEnabled() {
        return this.mIsEnable;
    }

    public void setKeyboardViewEnabled(boolean z) {
        this.mIsEnable = z;
    }

    public void setOnKeyboardCharListener(OnKeyboardCharListener onKeyboardCharListener) {
        this.mKeyboardCharListener = onKeyboardCharListener;
    }

    public void setKeyboardType(int i) {
        this.mTypeface = Typeface.DEFAULT;
        this.mLowerLetterSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_keyboard_lower_letter_text_size);
        this.mSpaceLabelSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_keyboard_space_label_text_size);
        this.mNumberLetterSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_keyboard_lower_letter_text_size);
        this.mEndLabelSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_keyboard_end_label_text_size);
        this.mSpecialItemSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_numeric_keyboard_special_text_size);
        this.mSymbolsLabelSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_password_kbd_symbols_special_symbols_textSize);
        this.mSkipSymbolsLabelSize = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_password_kbd_skip_symbols_key_labelSize);
        this.mLineWidth = getResources().getDimension(color.support.v7.appcompat.R.dimen.oppo_password_numeric_keyboard_line_width);
        this.mSpecialSymbols = getResources().getStringArray(color.support.v7.appcompat.R.array.color_security_numeric_keyboard_special_symbol);
        this.mSpecialSymbolsOffset = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.color_security_numeric_keyboard_special_symbol_offset);
        this.mSpecialKeyWidth = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_security_password_numeric_delete_dimen_keyWidth);
        this.mSpecialKeyHeight = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_security_password_numeric_special_height);
        this.mSpecialKeyWidth = (int) (this.mSpecialKeyWidth * SecurityKeyboard.getDensityScale(getContext()));
        this.mSpecialKeyHeight = (int) (this.mSpecialKeyHeight * SecurityKeyboard.getDensityScale(getContext()));
        this.mLineWidth *= SecurityKeyboard.getDensityScale(getContext());
        this.mSpecialSymbolsOffset = (int) (this.mSpecialSymbolsOffset * SecurityKeyboard.getDensityScale(getContext()));
        initState();
    }

    private boolean isUnLockKeyboard() {
        return this.mKeyBoardViewType == 2;
    }

    private boolean isSecurityKeyboard() {
        return this.mKeyBoardViewType == 1;
    }

    public boolean isSecurityNumericKeyboard() {
        return this.mKeyboard.getKeyboardType() == 3;
    }

    private void sendAccessibilityEventForUnicodeCharacter(int i, int i2, SecurityKeyboard.Key key) {
        AccessibilityManager accessibilityManager = this.mAccessibilityManager;
        if (accessibilityManager == null || !accessibilityManager.isEnabled()) {
            return;
        }
        AccessibilityEvent accessibilityEventObtain = AccessibilityEvent.obtain(i);
        onInitializeAccessibilityEvent(accessibilityEventObtain);
        String string = null;
        String string2 = key.label == null ? null : adjustCase(key.label).toString();
        if (i2 != -7) {
            if (i2 != -6) {
                if (i2 == -5) {
                    string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_delete);
                } else if (i2 != -2) {
                    if (i2 != -1) {
                        if (i2 == 10) {
                            string = getContext().getString(color.support.v7.appcompat.R.string.keyboardview_keycode_enter);
                        } else {
                            string = String.valueOf((char) i2);
                        }
                    } else if (getNewShifted() == 2) {
                        string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboard_view_keycode_low_shift);
                    } else if (getNewShifted() == 0) {
                        string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_initialcapitalization);
                    } else if (getNewShifted() == 1) {
                        string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_capslock);
                    }
                } else if (string2 != null && string2.equals("ABC")) {
                    string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_letters);
                } else if (string2 != null && string2.equals("?#+")) {
                    string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_symbol);
                }
            } else if (string2 != null && string2.equals("ABC")) {
                string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_letters);
            } else if (string2 != null && string2.equals("123")) {
                string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_number);
            }
        } else if (string2 != null && string2.equals("?#+")) {
            string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_symbol);
        } else if (string2 != null && string2.equals("$¥€")) {
            string = getContext().getString(color.support.v7.appcompat.R.string.color_keyboardview_keycode_moresymbols);
        }
        if (i2 == -5 || i2 == -2 || i2 == -1 || i2 == 10 || i2 == -6 || i2 == -7) {
            announceForAccessibility(string);
            return;
        }
        if (key.announceText != null) {
            announceForAccessibility(key.announceText.toString());
        } else if (key.label != null) {
            announceForAccessibility(key.label.toString());
        } else {
            accessibilityEventObtain.getText().add(String.valueOf((char) i2));
            this.mAccessibilityManager.sendAccessibilityEvent(accessibilityEventObtain);
        }
    }

    private boolean isKeyPreview(int i) {
        if (this.mHandler == null) {
            Log.d(TAG, "handler is null");
            return false;
        }
        if (i == -1) {
            Log.d(TAG, "handler isn't null and keyIndex is -1");
            Handler handler = this.mHandler;
            handler.sendMessageDelayed(handler.obtainMessage(2), 75L);
            return false;
        }
        int i2 = this.mKeys[i].codes[0];
        if (this.mKeys[i].label != null && i2 != -1 && i2 != -5 && i2 != -2 && i2 != 10 && i2 != 32 && i2 != -6 && i2 != -7) {
            return true;
        }
        Handler handler2 = this.mHandler;
        handler2.sendMessageDelayed(handler2.obtainMessage(2), 75L);
        return false;
    }

    public void clearPressState() {
        removeMessages();
        showPreview(-1);
    }

    private static class SwipeTracker {
        static final int LONGEST_PAST_TIME = 200;
        static final int NUM_PAST = 4;
        final long[] mPastTime;
        final float[] mPastX;
        final float[] mPastY;
        float mXVelocity;
        float mYVelocity;

        private SwipeTracker() {
            this.mPastX = new float[4];
            this.mPastY = new float[4];
            this.mPastTime = new long[4];
        }

        public void clear() {
            this.mPastTime[0] = 0;
        }

        public void addMovement(MotionEvent motionEvent) {
            long eventTime = motionEvent.getEventTime();
            int historySize = motionEvent.getHistorySize();
            for (int i = 0; i < historySize; i++) {
                addPoint(motionEvent.getHistoricalX(i), motionEvent.getHistoricalY(i), motionEvent.getHistoricalEventTime(i));
            }
            addPoint(motionEvent.getX(), motionEvent.getY(), eventTime);
        }

        private void addPoint(float f, float f2, long j) {
            long[] jArr = this.mPastTime;
            int i = -1;
            int i2 = 0;
            while (i2 < 4 && jArr[i2] != 0) {
                if (jArr[i2] < j - 200) {
                    i = i2;
                }
                i2++;
            }
            if (i2 == 4 && i < 0) {
                i = 0;
            }
            if (i == i2) {
                i--;
            }
            float[] fArr = this.mPastX;
            float[] fArr2 = this.mPastY;
            if (i >= 0) {
                int i3 = i + 1;
                int i4 = (4 - i) - 1;
                System.arraycopy(fArr, i3, fArr, 0, i4);
                System.arraycopy(fArr2, i3, fArr2, 0, i4);
                System.arraycopy(jArr, i3, jArr, 0, i4);
                i2 -= i3;
            }
            fArr[i2] = f;
            fArr2[i2] = f2;
            jArr[i2] = j;
            int i5 = i2 + 1;
            if (i5 < 4) {
                jArr[i5] = 0;
            }
        }

        public void computeCurrentVelocity(int i) {
            computeCurrentVelocity(i, Float.MAX_VALUE);
        }

        public void computeCurrentVelocity(int i, float f) {
            float fMin;
            float fMin2;
            float[] fArr = this.mPastX;
            float[] fArr2 = this.mPastY;
            long[] jArr = this.mPastTime;
            int i2 = 0;
            float f2 = fArr[0];
            float f3 = fArr2[0];
            long j = jArr[0];
            while (i2 < 4 && jArr[i2] != 0) {
                i2++;
            }
            int i3 = 1;
            float f4 = 0.0f;
            float f5 = 0.0f;
            while (i3 < i2) {
                int i4 = (int) (jArr[i3] - j);
                if (i4 != 0) {
                    float f6 = i4;
                    float f7 = (fArr[i3] - f2) / f6;
                    float f8 = i;
                    float f9 = f7 * f8;
                    if (f4 != 0.0f) {
                        f9 = (f4 + f9) * 0.5f;
                    }
                    float f10 = ((fArr2[i3] - f3) / f6) * f8;
                    f5 = f5 == 0.0f ? f10 : (f5 + f10) * 0.5f;
                    f4 = f9;
                }
                i3++;
                fArr = fArr;
            }
            if (f4 < 0.0f) {
                fMin = Math.max(f4, -f);
            } else {
                fMin = Math.min(f4, f);
            }
            this.mXVelocity = fMin;
            if (f5 < 0.0f) {
                fMin2 = Math.max(f5, -f);
            } else {
                fMin2 = Math.min(f5, f);
            }
            this.mYVelocity = fMin2;
        }

        public float getXVelocity() {
            return this.mXVelocity;
        }

        public float getYVelocity() {
            return this.mYVelocity;
        }
    }

    private class Item {
        public Drawable itemBg;
        private float mBottom;
        private int mLeft;
        private int mRight;
        private TextPaint mSpecialTextPaint;
        private float mTop;
        public String text;

        public Item() {
            this.text = null;
            this.itemBg = null;
            this.mLeft = 0;
            this.mRight = 0;
            this.mTop = 0.0f;
            this.mBottom = 0.0f;
        }

        public Item(Drawable drawable, String str) {
            this.text = null;
            this.itemBg = null;
            this.mLeft = 0;
            this.mRight = 0;
            this.mTop = 0.0f;
            this.mBottom = 0.0f;
            this.mSpecialTextPaint = new TextPaint(1);
            this.mSpecialTextPaint.setAntiAlias(true);
            this.mSpecialTextPaint.setTextSize(SecurityKeyboardView.this.mSpecialItemSize);
            this.mSpecialTextPaint.setTypeface(SecurityKeyboardView.this.mTypeface);
            this.text = str;
            this.itemBg = drawable;
        }

        public float getTop() {
            return this.mTop;
        }

        public void setTop(float f) {
            this.mTop = f;
        }

        public float getBottom() {
            return this.mBottom;
        }

        public void setBottom(float f) {
            this.mBottom = f;
        }

        public String getText() {
            String str = this.text;
            if (str != null) {
                return str;
            }
            return null;
        }

        public Drawable getItemBg() {
            Drawable drawable = this.itemBg;
            if (drawable != null) {
                return drawable;
            }
            return null;
        }
    }
}
