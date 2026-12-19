package com.oppo.support.widget;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.widget.ViewUtils;
import androidx.core.view.MotionEventCompat;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHapticFeedbackConstants;
import com.facebook.rebound.BaseSpringSystem;
import com.facebook.rebound.SimpleSpringListener;
import com.facebook.rebound.Spring;
import com.facebook.rebound.SpringListener;
import com.facebook.rebound.SpringSystem;
import com.oppo.util.ColorOSHapticFeedbackUtils;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class OppoTouchSearchView extends View implements View.OnClickListener {
    private static final int BG_ALIGN_MIDDLE = 0;
    private static final int BG_ALIGN_RIGHT = 2;
    private static final boolean DEBUG = false;
    private static final int ENABLED = 0;
    private static final int ENABLED_MASK = 32;
    private static final int INVALID_POINTER = -1;
    public static final int KEY_PADDING_X = 27;
    private static final int MAX_NAME_NUM = 7;
    public static final int MAX_SECTIONS_NUM = 30;
    public static final int MAX_SECTIONS_NUM_WITH_DOT = 23;
    public static final int MIN_SECTIONS_NUM = 5;
    private static final int PFLAG_DRAWABLE_STATE_DIRTY = 1024;
    private static final int PFLAG_PRESSED = 16384;
    private static final int SEARCH_OFFSET = 1;
    private static final String TAG = "OppoTouchSearchView";
    private static final int VIEW_STATE_ACCELERATED = 64;
    private static final int VIEW_STATE_ACTIVATED = 32;
    private static final int VIEW_STATE_DRAG_CAN_ACCEPT = 256;
    private static final int VIEW_STATE_DRAG_HOVERED = 512;
    private static final int VIEW_STATE_ENABLED = 8;
    private static final int VIEW_STATE_FOCUSED = 4;
    private static final int VIEW_STATE_HOVERED = 128;
    private static final int VIEW_STATE_PRESSED = 16;
    private static final int VIEW_STATE_SELECTED = 2;
    private static final int VIEW_STATE_WINDOW_FOCUSED = 1;
    private static final int WELL_DRAWABLE_POSITION = 0;
    private static int[][] sVIEWSETS;
    private static int[][][] sVIEWSTATESETS;
    private int mActivePointerId;
    private int mBackgroundAlignMode;
    private int mBackgroundLeftMargin;
    private int mBackgroundRightMargin;
    private int mBackgroundWidth;
    private int mCellHeight;
    private int mCellWidth;
    private boolean mCollectHighLight;
    private Context mContext;
    private ColorStateList mDefaultTextColor;
    private int mDefaultTextSize;
    private Runnable mDismissTask;
    private CharSequence mDisplayKey;
    private CharSequence mDot;
    private Drawable mDotDrawable;
    private int mDotDrawableHeight;
    private int mDotDrawableWidth;
    private Drawable[] mDotDrawables;
    private final SpringListener mFirstAlphaListener;
    private boolean mFirstIsCharacter;
    private PopupWindow mFirstKeyPopupWindow;
    private boolean mFirstLayout;
    private final Spring mFirstSpring;
    private Typeface mFontFace;
    private boolean mFrameChanged;
    private Handler mHandler;
    private List<int[]> mIconState;
    private boolean mInnerClosing;
    private String[] mKEYS;
    private ArrayList<Key> mKey;
    private Drawable mKeyCollectDrawable;
    private int mKeyDrawableHeight;
    private String[] mKeyDrawableNames;
    private int mKeyDrawableOffset;
    private int mKeyDrawableWidth;
    private Drawable[] mKeyDrawables;
    private int mKeyIndices;
    private int mKeyPaddingX;
    private int mKeyPaddingY;
    private Drawable[] mKeyPressedDrawables;
    private ArrayList<Key> mKeyText;
    private Key[] mKeys;
    private int mLastKeyIndices;
    private LayoutInflater mLayoutInflater;
    private int[] mLocationInScreen;
    private Drawable mOppoTouchFirstPopTopBg;
    private int mPopupFirstTextHeight;
    private TextView mPopupFirstTextView;
    private int mPopupFirstTextWidth;
    private int mPopupSecondTextHeight;
    private int mPopupSecondTextViewSize;
    private int mPopupSecondTextWidth;
    private int mPopupWinSecondNameMaxHeight;
    private int mPopupWindowEndMargin;
    private int mPopupWindowFirstKeyTextSize;
    private int mPopupWindowFirstLocalx;
    private int mPopupWindowFirstLocaly;
    private int mPopupWindowFirstTextColor;
    private int mPopupWindowMinTop;
    private int mPopupWindowSecondLocalx;
    private int mPopupWindowSecondLocaly;
    private Rect mPositionRect;
    private int mPreviousIndex;
    protected List<Integer> mPrivateFlags;
    private int mScrollViewHeight;
    private ViewGroup mSecondKeyContainer;
    private PopupWindow mSecondKeyPopupWindow;
    private ScrollView mSecondKeyScrollView;
    private int mSecondPopupMargin;
    private int mSecondPopupOffset;
    private String[] mSections;
    private final BaseSpringSystem mSpringSystem;
    private ColorStateList mTextColor;
    private boolean mTouchFlag;
    private TouchSearchActionListener mTouchSearchActionListener;
    private String[] mUNIONKEYS;
    private boolean mUnionEnable;
    private ColorStateList mUserTextColor;
    private int mUserTextSize;
    private boolean mWhetherDrawDot;
    private boolean mWhetherUnion;
    public static final Comparator<CharSequence> CHAR_COMPARATOR = new Comparator<CharSequence>() { // from class: com.oppo.support.widget.OppoTouchSearchView.1
        @Override // java.util.Comparator
        public final int compare(CharSequence charSequence, CharSequence charSequence2) {
            return OppoTouchSearchView.COLLATOR_INSTANCE.compare(charSequence, charSequence2);
        }
    };
    private static final Collator COLLATOR_INSTANCE = Collator.getInstance();
    private static final int[] VIEW_STATE_IDS = {R.attr.state_window_focused, 1, R.attr.state_selected, 2, R.attr.state_focused, 4, R.attr.state_enabled, 8, R.attr.state_pressed, 16, R.attr.state_activated, 32, R.attr.state_accelerated, 64, R.attr.state_hovered, 128, R.attr.state_drag_can_accept, 256, R.attr.state_drag_hovered, 512};
    private static int sSTYLEABLELENGTH = color.support.v7.appcompat.R.styleable.ViewDrawableStates.length;

    public interface TouchSearchActionListener {
        void onKey(CharSequence charSequence);

        void onLongKey(CharSequence charSequence);

        void onNameClick(CharSequence charSequence);
    }

    public void startPostDelayed() {
    }

    static {
        int[] iArr = VIEW_STATE_IDS;
        int length = iArr.length / 2;
        if (length != sSTYLEABLELENGTH) {
            throw new IllegalStateException("VIEW_STATE_IDS array length does not match ViewDrawableStates style array");
        }
        int[] iArr2 = new int[iArr.length];
        for (int i = 0; i < sSTYLEABLELENGTH; i++) {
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
        sVIEWSTATESETS = new int[i5][][];
        sVIEWSETS = new int[i5][];
        for (int i6 = 0; i6 < sVIEWSETS.length; i6++) {
            sVIEWSETS[i6] = new int[Integer.bitCount(i6)];
            int i7 = 0;
            for (int i8 = 0; i8 < iArr2.length; i8 += 2) {
                if ((iArr2[i8 + 1] & i6) != 0) {
                    sVIEWSETS[i6][i7] = iArr2[i8];
                    i7++;
                }
            }
        }
    }

    public OppoTouchSearchView(Context context) {
        this(context, null);
    }

    public OppoTouchSearchView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, color.support.v7.appcompat.R.attr.oppoTouchSearchViewStyle);
    }

    public OppoTouchSearchView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPrivateFlags = new ArrayList();
        this.mIconState = new ArrayList();
        this.mKeyDrawableOffset = 0;
        this.mWhetherDrawDot = false;
        this.mFirstLayout = true;
        this.mTouchFlag = false;
        this.mFrameChanged = false;
        this.mWhetherUnion = false;
        this.mUnionEnable = false;
        this.mDisplayKey = "";
        this.mActivePointerId = -1;
        this.mBackgroundWidth = -1;
        this.mKeyIndices = -1;
        this.mLastKeyIndices = -1;
        this.mKeyCollectDrawable = null;
        this.mKey = new ArrayList<>();
        this.mKeyText = new ArrayList<>();
        this.mPreviousIndex = -1;
        this.mFirstIsCharacter = false;
        this.mCollectHighLight = false;
        this.mInnerClosing = false;
        this.mDefaultTextColor = null;
        this.mUserTextColor = null;
        this.mTextColor = null;
        this.mDefaultTextSize = 0;
        this.mUserTextSize = 0;
        this.mFontFace = null;
        this.mSpringSystem = SpringSystem.create();
        this.mFirstSpring = this.mSpringSystem.createSpring();
        this.mFirstAlphaListener = new SimpleSpringListener() { // from class: com.oppo.support.widget.OppoTouchSearchView.2
            @Override // com.facebook.rebound.SimpleSpringListener, com.facebook.rebound.SpringListener
            public void onSpringUpdate(Spring spring) {
                double currentValue = spring.getCurrentValue();
                if (OppoTouchSearchView.this.mFirstKeyPopupWindow == null || OppoTouchSearchView.this.mFirstKeyPopupWindow.getContentView() == null) {
                    return;
                }
                OppoTouchSearchView.this.mFirstKeyPopupWindow.getContentView().setAlpha((float) currentValue);
            }
        };
        this.mDismissTask = new Runnable() { // from class: com.oppo.support.widget.OppoTouchSearchView.3
            @Override // java.lang.Runnable
            public void run() {
                if (OppoTouchSearchView.this.mFirstSpring.getEndValue() == 0.0d) {
                    OppoTouchSearchView.this.mFirstKeyPopupWindow.dismiss();
                }
            }
        };
        this.mHandler = new Handler();
        this.mLocationInScreen = new int[2];
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mContext = context;
        Resources resources = getResources();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.OppoTouchSearchView, i, 0);
        this.mUnionEnable = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoUnionEnable, true);
        this.mBackgroundAlignMode = typedArrayObtainStyledAttributes.getInt(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoBackgroundAlignMode, 0);
        this.mBackgroundLeftMargin = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoMarginLeft, 0);
        this.mBackgroundRightMargin = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoMarginRigh, 0);
        this.mPopupFirstTextHeight = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinFirstHeight, -1);
        if (-1 == this.mPopupFirstTextHeight) {
            this.mPopupFirstTextHeight = resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popup_first_default_height);
        }
        this.mPopupFirstTextWidth = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinFirstWidth, -1);
        if (-1 == this.mPopupFirstTextWidth) {
            this.mPopupFirstTextWidth = resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popup_first_default_width);
        }
        this.mPopupSecondTextHeight = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinSecondHeight, -1);
        if (-1 == this.mPopupSecondTextHeight) {
            this.mPopupSecondTextHeight = this.mPopupFirstTextHeight;
        }
        this.mPopupSecondTextWidth = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinSecondWidth, -1);
        if (-1 == this.mPopupSecondTextWidth) {
            this.mPopupSecondTextWidth = this.mPopupFirstTextWidth;
        }
        this.mSecondPopupOffset = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinSecondOffset, -1);
        if (-1 == this.mSecondPopupOffset) {
            this.mSecondPopupOffset = resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupwin_default_offset);
        }
        this.mSecondPopupMargin = typedArrayObtainStyledAttributes.getDimensionPixelOffset(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinSecondMargin, -1);
        if (-1 == this.mSecondPopupMargin) {
            this.mSecondPopupMargin = resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupwin_second_marginEnd);
        }
        this.mPopupWindowMinTop = typedArrayObtainStyledAttributes.getInteger(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinMinTop, -1);
        if (-1 == this.mPopupWindowMinTop) {
            this.mPopupWindowMinTop = resources.getInteger(color.support.v7.appcompat.R.integer.oppo_touchsearch_popupwin_default_top_mincoordinate);
        }
        this.mPopupSecondTextViewSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinSecondTextSize, -1);
        if (-1 == this.mPopupSecondTextViewSize) {
            this.mPopupSecondTextViewSize = context.getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupwin_second_textsize);
        }
        this.mPopupWinSecondNameMaxHeight = resources.getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupname_max_height);
        this.mPopupWindowFirstKeyTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinFirstTextSize, -1);
        if (-1 == this.mPopupWindowFirstKeyTextSize) {
            this.mPopupWindowFirstKeyTextSize = resources.getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupwin_first_textsize);
        }
        this.mPopupWindowFirstTextColor = resources.getColor(color.support.v7.appcompat.R.color.color_touchsearch_popup_text_color);
        this.mPopupWindowFirstTextColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoPopupWinFirstTextColor, this.mPopupWindowFirstTextColor);
        this.mBackgroundRightMargin += resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_right_margin);
        this.mPopupWindowEndMargin = resources.getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_popupwin_right_margin);
        this.mKeyDrawableOffset = resources.getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_char_offset);
        this.mDot = resources.getString(color.support.v7.appcompat.R.string.oppo_touchsearch_dot);
        this.mDotDrawable = resources.getDrawable(color.support.v7.appcompat.R.drawable.oppo_touchsearch_point);
        this.mKeyCollectDrawable = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoKeyCollect);
        this.mDefaultTextColor = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoKeyTextColor);
        this.mFirstIsCharacter = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoFirstIsCharacter, false);
        this.mOppoTouchFirstPopTopBg = resources.getDrawable(color.support.v7.appcompat.R.drawable.color_touchsearch_first_popup_bg, this.mContext.getTheme());
        Drawable drawable = this.mKeyCollectDrawable;
        if (drawable != null) {
            this.mKeyDrawableWidth = drawable.getIntrinsicWidth();
            this.mKeyDrawableHeight = this.mKeyCollectDrawable.getIntrinsicHeight();
        }
        this.mDefaultTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.OppoTouchSearchView_oppoKeyTextSize, -1);
        if (-1 == this.mDefaultTextSize) {
            this.mDefaultTextSize = resources.getDimensionPixelSize(color.support.v7.appcompat.R.dimen.oppo_touchsearch_key_textsize);
        }
        if (-1 == this.mBackgroundWidth) {
            this.mBackgroundWidth = resources.getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_touchsearch_background_width);
        }
        if (!this.mFirstIsCharacter) {
            this.mKEYS = resources.getStringArray(color.support.v7.appcompat.R.array.normal_touchsearch_keys);
        } else {
            this.mKEYS = resources.getStringArray(color.support.v7.appcompat.R.array.special_touchsearch_keys);
        }
        this.mUNIONKEYS = resources.getStringArray(color.support.v7.appcompat.R.array.union_touchsearch_keys);
        initPopupWindow(context);
        typedArrayObtainStyledAttributes.recycle();
        if (!this.mWhetherUnion) {
            initIconState();
        } else {
            initUnionState();
        }
    }

    private void initPopupWindow(Context context) {
        this.mLayoutInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        View viewInflate = this.mLayoutInflater.inflate(color.support.v7.appcompat.R.layout.oppo_touchsearch_poppup_firstkey, (ViewGroup) null);
        this.mPopupFirstTextView = (TextView) viewInflate.findViewById(color.support.v7.appcompat.R.id.touchsearch_popup_content_textview);
        this.mPopupWindowFirstKeyTextSize = (int) ColorChangeTextUtil.getSuitableFontSize(this.mPopupWindowFirstKeyTextSize, context.getResources().getConfiguration().fontScale, 4);
        this.mPopupFirstTextView.setTextSize(0, this.mPopupWindowFirstKeyTextSize);
        ViewGroup.LayoutParams layoutParams = this.mPopupFirstTextView.getLayoutParams();
        layoutParams.height = this.mPopupFirstTextHeight;
        layoutParams.width = this.mPopupFirstTextWidth;
        this.mPopupFirstTextView.setLayoutParams(layoutParams);
        this.mPopupFirstTextView.setBackground(this.mOppoTouchFirstPopTopBg);
        this.mFirstKeyPopupWindow = new PopupWindow(context);
        ColorDarkModeUtil.setForceDarkAllow(this.mPopupFirstTextView, false);
        this.mFirstKeyPopupWindow.setWidth(this.mPopupFirstTextWidth);
        this.mFirstKeyPopupWindow.setHeight(this.mPopupFirstTextHeight);
        this.mFirstKeyPopupWindow.setBackgroundDrawable(null);
        this.mFirstKeyPopupWindow.setContentView(viewInflate);
        this.mFirstKeyPopupWindow.setAnimationStyle(0);
        this.mFirstKeyPopupWindow.setFocusable(false);
        this.mFirstKeyPopupWindow.setOutsideTouchable(false);
        this.mFirstKeyPopupWindow.setTouchable(false);
        View viewInflate2 = this.mLayoutInflater.inflate(color.support.v7.appcompat.R.layout.oppo_touchsearch_second_name, (ViewGroup) null);
        this.mSecondKeyScrollView = (ScrollView) viewInflate2.findViewById(color.support.v7.appcompat.R.id.touchsearch_popup_content_scrollview);
        this.mSecondKeyContainer = (ViewGroup) viewInflate2.findViewById(color.support.v7.appcompat.R.id.touchsearch_popup_content_name);
        this.mSecondKeyPopupWindow = new PopupWindow(context);
        this.mSecondKeyPopupWindow.setWidth(this.mPopupFirstTextWidth);
        this.mSecondKeyPopupWindow.setContentView(viewInflate2);
        this.mSecondKeyPopupWindow.setAnimationStyle(0);
        this.mSecondKeyPopupWindow.setBackgroundDrawable(null);
        this.mSecondKeyPopupWindow.setFocusable(false);
        this.mSecondKeyPopupWindow.setOutsideTouchable(false);
        if (Build.VERSION.SDK_INT > 23) {
            this.mFirstKeyPopupWindow.setEnterTransition(null);
            this.mFirstKeyPopupWindow.setExitTransition(null);
            this.mSecondKeyPopupWindow.setEnterTransition(null);
            this.mSecondKeyPopupWindow.setExitTransition(null);
        }
    }

    private void initUnionState() {
        Drawable drawable;
        int length = this.mUNIONKEYS.length;
        if (length < 1) {
            return;
        }
        if (!this.mFirstIsCharacter && (drawable = this.mKeyCollectDrawable) != null) {
            this.mKeyText.add(new Key(drawable, null));
        }
        for (int characterStartIndex = getCharacterStartIndex(); characterStartIndex < length - 1; characterStartIndex += 2) {
            this.mKeyText.add(new Key(null, this.mUNIONKEYS[characterStartIndex]));
        }
        if (this.mDotDrawable != null) {
            for (int characterStartIndex2 = getCharacterStartIndex() + 1; characterStartIndex2 < length - 2; characterStartIndex2 += 2) {
                this.mKeyText.add(new Key(this.mDotDrawable, null));
                Key key = new Key();
                if (characterStartIndex2 == 2) {
                    key.mKeyOne = "B";
                    key.mKeyTwo = "C";
                } else if (characterStartIndex2 == 4) {
                    key.mKeyOne = "E";
                    key.mKeyTwo = "F";
                } else if (characterStartIndex2 == 6) {
                    key.mKeyOne = "H";
                } else if (characterStartIndex2 == 8) {
                    key.mKeyOne = "J";
                    key.mKeyTwo = "K";
                } else if (characterStartIndex2 == 10) {
                    key.mKeyOne = "M";
                    key.mKeyTwo = "N";
                } else if (characterStartIndex2 == 12) {
                    key.mKeyOne = "P";
                    key.mKeyTwo = "Q";
                } else if (characterStartIndex2 == 14) {
                    key.mKeyOne = "S";
                } else if (characterStartIndex2 == 16) {
                    key.mKeyOne = "U";
                    key.mKeyTwo = "V";
                } else if (characterStartIndex2 == 18) {
                    key.mKeyOne = "X";
                    key.mKeyTwo = "Y";
                }
            }
        }
        this.mKeyText.add(new Key(null, "#"));
    }

    private void initIconState() {
        Drawable drawable;
        int length = this.mKEYS.length;
        if (length < 1) {
            return;
        }
        this.mKey.clear();
        for (int i = 0; i < length; i++) {
            this.mKey.add(new Key());
        }
        this.mFontFace = Typeface.DEFAULT;
        this.mKeyText.clear();
        if (!this.mFirstIsCharacter && (drawable = this.mKeyCollectDrawable) != null) {
            this.mKeyText.add(new Key(drawable, null));
        }
        for (int characterStartIndex = getCharacterStartIndex(); characterStartIndex < length; characterStartIndex++) {
            this.mKeyText.add(new Key(null, this.mKEYS[characterStartIndex]));
        }
        this.mKeyText.add(new Key(null, "#"));
        for (int i2 = 0; i2 < length; i2++) {
            int[][][] iArr = sVIEWSTATESETS;
            int[][] iArr2 = sVIEWSETS;
            iArr[i2] = new int[iArr2.length][];
            System.arraycopy(iArr2, 0, iArr[i2], 0, iArr2.length);
        }
        this.mIconState.clear();
        this.mPrivateFlags.clear();
        for (int i3 = 0; i3 < length; i3++) {
            this.mIconState.add(new int[sSTYLEABLELENGTH]);
            this.mPrivateFlags.add(new Integer(0));
            refreshIconState(i3, this.mKeyText.get(i3).getIcon());
            ColorStateList colorStateList = this.mTextColor;
            if (colorStateList != null) {
                this.mKeyText.get(i3).mTextPaint.setColor(colorStateList.getColorForState(getIconState(i3), this.mTextColor.getDefaultColor()));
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
        int[] iArr = sVIEWSTATESETS[i][i3];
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

    private void setItemRestore(int i) {
        setIconPressed(i, false);
        refreshIconState(i, this.mKeyText.get(i).getIcon());
        update();
        if (this.mTextColor != null) {
            int[] iconState = getIconState(i);
            ColorStateList colorStateList = this.mTextColor;
            this.mKeyText.get(i).mTextPaint.setColor(colorStateList.getColorForState(iconState, colorStateList.getDefaultColor()));
            update();
        }
        invalidate();
    }

    private int getCharacterStartIndex() {
        return !this.mFirstIsCharacter ? 1 : 0;
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        this.mFrameChanged = true;
        super.onSizeChanged(i, i2, i3, i4);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mFirstSpring.addListener(this.mFirstAlphaListener);
        this.mFirstSpring.setCurrentValue(1.0d);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mFirstSpring.removeAllListeners();
        closing();
    }

    static int getCharPositionInArray(String[] strArr, String str) {
        if (str != null && !"".equals(str) && strArr != null) {
            int length = strArr.length;
            for (int i = 0; i < length; i++) {
                if (str.toUpperCase(Locale.ENGLISH).equals(strArr[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    static int getCharPositionInArray(String[] strArr, int i, int i2, String str) {
        if (strArr == null || i < 0 || i2 < 0 || str == null || "".equals(str)) {
            Log.w(TAG, "getCharPositionInArray --- error,  return -1");
            return -1;
        }
        if (str.equals("#")) {
            return 0;
        }
        if (i > i2) {
            Log.w(TAG, "getCharPositionInArray --- not find , return -1");
            return -1;
        }
        int i3 = (i + i2) / 2;
        if (i3 > i2 || strArr.length == i3) {
            return -1;
        }
        String upperCase = str.toUpperCase(Locale.ENGLISH);
        if (COLLATOR_INSTANCE.compare((Object) upperCase, (Object) strArr[i3]) == 0) {
            return i3;
        }
        if (COLLATOR_INSTANCE.compare((Object) upperCase, (Object) strArr[i3]) > 0) {
            return getCharPositionInArray(strArr, i3 + 1, i2, str);
        }
        return getCharPositionInArray(strArr, i, i3 - 1, str);
    }

    private void whetherUnion() {
        if (!this.mUnionEnable) {
            this.mWhetherUnion = false;
            return;
        }
        int height = (getHeight() - getPaddingTop()) - getPaddingBottom();
        this.mCellWidth = getWidth();
        this.mCellHeight = height / this.mKEYS.length;
        int i = this.mCellHeight;
        if (i < this.mKeyDrawableHeight && i < 0) {
            this.mKeyDrawableHeight = i;
            this.mKeyDrawableWidth = i;
            this.mWhetherUnion = false;
            return;
        }
        this.mWhetherUnion = false;
    }

    private void update() {
        whetherUnion();
        if (isSectionsValidate()) {
            int length = this.mKEYS.length;
            int paddingTop = getPaddingTop();
            int height = (getHeight() - getPaddingTop()) - getPaddingBottom();
            this.mCellWidth = getWidth();
            this.mCellHeight = height / length;
            int i = paddingTop + ((height % length) >> 1);
            this.mKeyPaddingY = (this.mCellHeight - this.mKeyDrawableHeight) / 2;
            Rect rect = this.mPositionRect;
            if (rect != null) {
                this.mKeyPaddingX = rect.left + (((this.mPositionRect.right - this.mPositionRect.left) - this.mKeyDrawableWidth) / 2);
            }
            int i2 = i;
            for (int i3 = 0; i3 < length; i3++) {
                this.mKey.get(i3).setLeft(this.mKeyPaddingX + 0);
                this.mKey.get(i3).setTop(this.mKeyPaddingY + i2);
                i2 += this.mCellHeight;
            }
        }
    }

    public void setPopupTextView(String str) {
        startFirstAnimationToShow();
        setTouchBarSelectedText(str);
    }

    public void setTouchBarSelectedText(String str) {
        this.mPopupFirstTextView.setText(str);
        this.mPreviousIndex = this.mKeyIndices;
        this.mKeyIndices = (str.charAt(0) - 'A') + 1;
        this.mDisplayKey = str;
        if (str.equals("#")) {
            this.mKeyIndices = 1;
        }
        int length = this.mKEYS.length;
        int i = this.mKeyIndices;
        if (i < 0 || i > length - 1) {
            return;
        }
        invalidateTouchBarText(str);
    }

    public void setPopText(String str, String str2) {
        startFirstAnimationToShow();
        this.mPopupFirstTextView.setText(str2);
        this.mKeyIndices = (str.charAt(0) - 'A') + 2;
        if (str.equals("#")) {
            this.mKeyIndices = 1;
        }
        int length = this.mKEYS.length;
        int i = this.mKeyIndices;
        if (i < 0 || i > length - 1) {
            return;
        }
        if (this.mLastKeyIndices != i && !this.mWhetherUnion) {
            update();
        }
        this.mLastKeyIndices = this.mKeyIndices;
    }

    public PopupWindow getPopupWindow() {
        return this.mFirstKeyPopupWindow;
    }

    public void setTouchSearchActionListener(TouchSearchActionListener touchSearchActionListener) {
        this.mTouchSearchActionListener = touchSearchActionListener;
    }

    public TouchSearchActionListener getTouchSearchActionListener() {
        return this.mTouchSearchActionListener;
    }

    @Override // android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mFirstLayout || this.mFrameChanged) {
            updateBackGroundBound();
            update();
            if (this.mFirstLayout) {
                this.mFirstLayout = false;
            }
            if (this.mFrameChanged) {
                this.mFrameChanged = false;
            }
        }
    }

    private void updatePopupWindow() {
        if (this.mKey.size() < 1) {
            return;
        }
        if (ViewUtils.isLayoutRtl(this)) {
            this.mPopupWindowFirstLocalx = this.mLocationInScreen[0] + getMeasuredWidth() + this.mPopupWindowEndMargin;
            this.mPopupWindowSecondLocalx = this.mPopupWindowFirstLocalx + this.mPopupFirstTextWidth + this.mSecondPopupMargin;
        } else {
            this.mPopupWindowFirstLocalx = (this.mLocationInScreen[0] - this.mPopupWindowEndMargin) - this.mPopupFirstTextWidth;
            this.mPopupWindowSecondLocalx = (this.mPopupWindowFirstLocalx - this.mSecondPopupMargin) - this.mPopupSecondTextWidth;
        }
        int height = (this.mPopupFirstTextHeight * 2) + getHeight();
        this.mPopupWindowFirstLocaly = this.mLocationInScreen[1] - ((height - getHeight()) / 2);
        if (this.mFirstKeyPopupWindow.isShowing() && this.mFirstKeyPopupWindow.getHeight() != height) {
            this.mFirstKeyPopupWindow.update(this.mPopupWindowFirstLocalx, this.mPopupWindowFirstLocaly, this.mPopupFirstTextWidth, height);
        } else if (!this.mFirstKeyPopupWindow.isShowing()) {
            this.mFirstKeyPopupWindow.setWidth(this.mPopupFirstTextWidth);
            this.mFirstKeyPopupWindow.setHeight(height);
        }
        if (this.mSecondKeyPopupWindow.isShowing()) {
            updateSecondPopup();
        }
    }

    private void updateBackGroundBound() {
        int i;
        int width;
        int i2 = this.mBackgroundAlignMode;
        if (i2 == 0) {
            int width2 = getWidth();
            int i3 = this.mBackgroundWidth;
            i = (width2 - i3) / 2;
            width = i3 + i;
        } else if (i2 == 2) {
            width = getWidth() - this.mBackgroundRightMargin;
            i = width - this.mBackgroundWidth;
        } else {
            i = this.mBackgroundLeftMargin;
            width = i + this.mBackgroundWidth;
        }
        this.mPositionRect = new Rect(i, 0, width, getBottom() - getTop());
    }

    private int findCell(int i, int i2, int i3, int i4, ArrayList<Key> arrayList) {
        if (i3 > i4) {
            return -1;
        }
        int i5 = (i3 + i4) / 2;
        int top = arrayList.get(i5).getTop() - this.mKeyPaddingY;
        int i6 = this.mCellHeight + top;
        if (i2 >= top && i2 < i6) {
            return i5;
        }
        if (i2 < top) {
            return findCell(i, i2, i3, i5 - 1, arrayList);
        }
        return findCell(i, i2, i5 + 1, i4, arrayList);
    }

    private int getKeyIndices(int i, int i2, ArrayList<Key> arrayList) {
        int length = this.mKEYS.length;
        int i3 = length - 1;
        int iFindCell = findCell(i, i2, 0, i3, arrayList);
        if (-1 == iFindCell) {
            if (i2 < arrayList.get(0).getTop() - this.mKeyPaddingY) {
                return 0;
            }
            if (i2 > arrayList.get(i3).getTop() - this.mKeyPaddingY) {
                return i3;
            }
            if (i2 > arrayList.get(0).getTop() - this.mKeyPaddingY && i2 < arrayList.get(i3).getTop() - this.mKeyPaddingY) {
                return length / 2;
            }
        }
        return iFindCell;
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0025  */
    /* JADX WARN: Code duplicated, block: B:18:0x0036  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getPointerId(motionEvent.getActionIndex()) > 0) {
            return false;
        }
        int action = motionEvent.getAction() & 255;
        if (action != 0) {
            if (action == 1) {
                this.mActivePointerId = -1;
                this.mTouchFlag = false;
                this.mDisplayKey = "";
                if (!this.mSecondKeyPopupWindow.isShowing()) {
                    startFirstAnimationToDismiss();
                }
            } else if (action != 2) {
                if (action == 3) {
                    this.mActivePointerId = -1;
                    this.mTouchFlag = false;
                    this.mDisplayKey = "";
                    if (!this.mSecondKeyPopupWindow.isShowing()) {
                        startFirstAnimationToDismiss();
                    }
                } else if (action == 6) {
                    onSecondaryPointerUp(motionEvent);
                }
            }
            return true;
        }
        this.mTouchFlag = true;
        this.mActivePointerId = motionEvent.getPointerId(0);
        getLocationOnScreen(this.mLocationInScreen);
        updatePopupWindow();
        int iFindPointerIndex = motionEvent.findPointerIndex(this.mActivePointerId);
        invalidateKey((int) motionEvent.getX(iFindPointerIndex), (int) motionEvent.getY(iFindPointerIndex));
        return true;
    }

    private void invalidateKey(int i, int i2) {
        CharSequence textToDisplay;
        if (isSectionsValidate()) {
            int keyIndices = getKeyIndices(i, i2, this.mKey);
            if (!this.mWhetherUnion) {
                this.mKeyIndices = keyIndices;
                textToDisplay = this.mKEYS[this.mKeyIndices];
            } else {
                Key key = new Key();
                this.mKeyIndices = keyIndices;
                key.mKeyLabel = this.mUNIONKEYS[this.mKeyIndices];
                textToDisplay = key.getTextToDisplay(i, i2, this.mCellHeight, this.mDot);
            }
            if (displayChange(textToDisplay)) {
                onKeyChanged(textToDisplay.toString(), this.mKey.get(this.mKeyIndices).getLeft() - this.mKeyPaddingX, this.mKey.get(this.mKeyIndices).getTop());
                this.mDisplayKey = textToDisplay.toString();
                TouchSearchActionListener touchSearchActionListener = this.mTouchSearchActionListener;
                if (touchSearchActionListener != null) {
                    touchSearchActionListener.onKey(this.mDisplayKey);
                }
                invalidateTouchBarText(textToDisplay);
            }
        }
    }

    private void invalidateTouchBarText(CharSequence charSequence) {
        int i = this.mKeyIndices;
        if (i != this.mPreviousIndex && -1 != i) {
            performFeedback();
        }
        if (this.mWhetherUnion) {
            return;
        }
        int i2 = this.mKeyIndices;
        if (i2 != this.mPreviousIndex && -1 != i2) {
            this.mCollectHighLight = true;
            setIconPressed(i2, true);
            Drawable icon = this.mKeyText.get(this.mKeyIndices).getIcon();
            this.mKeyText.get(this.mKeyIndices).getText();
            refreshIconState(this.mKeyIndices, icon);
            if (this.mTextColor != null) {
                int[] iconState = getIconState(this.mKeyIndices);
                ColorStateList colorStateList = this.mTextColor;
                this.mKeyText.get(this.mKeyIndices).mTextPaint.setColor(colorStateList.getColorForState(iconState, colorStateList.getDefaultColor()));
                invalidate();
            }
            update();
        }
        int i3 = this.mPreviousIndex;
        if (-1 != i3 && this.mKeyIndices != i3 && i3 < this.mKEYS.length) {
            setItemRestore(i3);
        }
        this.mPreviousIndex = this.mKeyIndices;
    }

    private boolean displayChange(CharSequence charSequence) {
        return (charSequence == null || charSequence.toString().equals(this.mDisplayKey.toString()) || charSequence.equals(this.mDot)) ? false : true;
    }

    private void onSecondaryPointerUp(MotionEvent motionEvent) {
        int action = (motionEvent.getAction() & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8;
        if (motionEvent.getPointerId(action) == this.mActivePointerId) {
            this.mActivePointerId = motionEvent.getPointerId(action == 0 ? 1 : 0);
        }
    }

    private void onKeyChanged(CharSequence charSequence, int i, int i2) {
        if (this.mFirstKeyPopupWindow == null) {
            return;
        }
        this.mPopupFirstTextView.setText(charSequence);
        int i3 = ((this.mLocationInScreen[1] + i2) - this.mPopupWindowFirstLocaly) - ((this.mPopupFirstTextHeight - this.mKeyDrawableHeight) / 2);
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mPopupFirstTextView.getLayoutParams();
        marginLayoutParams.topMargin = i3;
        this.mPopupFirstTextView.setLayoutParams(marginLayoutParams);
        startFirstAnimationToShow();
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!this.mWhetherUnion) {
            drawKeys(canvas);
        } else {
            drawUnionKeys(canvas);
        }
    }

    private void performFeedback() {
        ColorOSHapticFeedbackUtils.performHapticFeedback(this, ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE, 0);
    }

    private void drawUnionKeys(Canvas canvas) {
        int i;
        if (!this.mFirstIsCharacter && this.mKeyText.get(0).getIcon() != null) {
            int left = this.mKey.get(0).getLeft();
            int top = this.mKey.get(0).getTop();
            this.mKeyCollectDrawable.setBounds(left, top, this.mKeyDrawableWidth + left, this.mKeyDrawableHeight + top);
            this.mKeyCollectDrawable.draw(canvas);
        }
        int length = this.mUNIONKEYS.length;
        int characterStartIndex = getCharacterStartIndex();
        while (true) {
            i = length - 1;
            if (characterStartIndex >= i) {
                break;
            }
            Paint.FontMetricsInt fontMetricsInt = this.mKeyText.get(characterStartIndex).mTextPaint.getFontMetricsInt();
            TextPaint textPaint = this.mKeyText.get(characterStartIndex).mTextPaint;
            String str = this.mKEYS[characterStartIndex];
            if (str != null) {
                canvas.drawText(str, this.mKey.get(characterStartIndex).getLeft() + ((this.mKeyDrawableWidth - ((int) textPaint.measureText(str))) / 2), this.mKey.get(characterStartIndex).getTop() + (((this.mKeyDrawableHeight - (fontMetricsInt.bottom - fontMetricsInt.top)) / 2) - fontMetricsInt.top), textPaint);
            }
            characterStartIndex += 2;
        }
        for (int characterStartIndex2 = getCharacterStartIndex() + 1; characterStartIndex2 < length - 2; characterStartIndex2 += 2) {
            if (this.mKeyText.get(characterStartIndex2).getIcon() != null) {
                int left2 = this.mKey.get(characterStartIndex2).getLeft();
                int top2 = this.mKey.get(characterStartIndex2).getTop();
                this.mDotDrawable.setBounds(left2, top2, this.mKeyDrawableWidth + left2, this.mKeyDrawableHeight + top2);
                this.mDotDrawable.draw(canvas);
            }
        }
        if (this.mKeyText.get(i).getIcon() != null) {
            Paint.FontMetricsInt fontMetricsInt2 = this.mKeyText.get(i).mTextPaint.getFontMetricsInt();
            TextPaint textPaint2 = this.mKeyText.get(i).mTextPaint;
            canvas.drawText("#", this.mKey.get(i).getLeft() + ((this.mKeyDrawableWidth - ((int) textPaint2.measureText("#"))) / 2), this.mKey.get(i).getTop() + (((this.mKeyDrawableHeight - (fontMetricsInt2.bottom - fontMetricsInt2.top)) / 2) - fontMetricsInt2.top), textPaint2);
        }
    }

    private void drawKeys(Canvas canvas) {
        if (isSectionsValidate()) {
            if (!this.mFirstIsCharacter && this.mKey.size() > 0 && this.mKeyText.get(0).getIcon() != null) {
                int left = this.mKey.get(0).getLeft();
                int top = this.mKey.get(0).getTop();
                this.mKeyCollectDrawable.setBounds(left, top, this.mKeyDrawableWidth + left, this.mKeyDrawableHeight + top);
                this.mKeyCollectDrawable.draw(canvas);
            }
            int length = this.mKEYS.length;
            for (int characterStartIndex = getCharacterStartIndex(); characterStartIndex < length; characterStartIndex++) {
                Paint.FontMetricsInt fontMetricsInt = this.mKeyText.get(characterStartIndex).mTextPaint.getFontMetricsInt();
                TextPaint textPaint = this.mKeyText.get(characterStartIndex).mTextPaint;
                String str = this.mKEYS[characterStartIndex];
                if (str != null && this.mKey.size() > 0) {
                    canvas.drawText(str, this.mKey.get(characterStartIndex).getLeft() + ((this.mKeyDrawableWidth - ((int) textPaint.measureText(str))) / 2), this.mKey.get(characterStartIndex).getTop() + (((this.mKeyDrawableHeight - (fontMetricsInt.bottom - fontMetricsInt.top)) / 2) - fontMetricsInt.top), textPaint);
                }
            }
            int i = length - 1;
            if (this.mKey.size() <= 0 || this.mKeyText.get(i).getIcon() == null) {
                return;
            }
            Paint.FontMetricsInt fontMetricsInt2 = this.mKeyText.get(i).mTextPaint.getFontMetricsInt();
            TextPaint textPaint2 = this.mKeyText.get(i).mTextPaint;
            canvas.drawText("#", this.mKey.get(i).getLeft() + ((this.mKeyDrawableWidth - ((int) textPaint2.measureText("#"))) / 2), this.mKey.get(i).getTop() + (((this.mKeyDrawableHeight - (fontMetricsInt2.bottom - fontMetricsInt2.top)) / 2) - fontMetricsInt2.top), textPaint2);
        }
    }

    public void closing() {
        int i = this.mPreviousIndex;
        if (-1 != i && this.mKeyIndices != i && i < this.mKEYS.length) {
            setItemRestore(i);
        }
        if (!this.mWhetherUnion) {
            int length = this.mKEYS.length;
            int i2 = this.mKeyIndices;
            if (i2 > -1 && i2 < length) {
                setItemRestore(i2);
                update();
            }
            this.mPreviousIndex = -1;
        }
        if (this.mFirstKeyPopupWindow.isShowing()) {
            startFirstAnimationToDismiss();
        }
        if (this.mSecondKeyPopupWindow.isShowing()) {
            this.mSecondKeyPopupWindow.dismiss();
        }
    }

    public void setUnionEnable(boolean z) {
        if (this.mUnionEnable != z) {
            this.mUnionEnable = z;
            update();
            invalidate();
        }
    }

    public void setFirstKeyPopupWindowSize(int i, int i2) {
        if (this.mPopupFirstTextWidth == i && this.mPopupFirstTextHeight == i2) {
            return;
        }
        this.mPopupFirstTextWidth = i;
        this.mPopupFirstTextHeight = i2;
        ViewGroup.LayoutParams layoutParams = this.mPopupFirstTextView.getLayoutParams();
        layoutParams.height = i2;
        layoutParams.width = i;
        this.mPopupFirstTextView.setLayoutParams(layoutParams);
        updatePopupWindow();
    }

    public void setFirstKeyPopupDrawable(Drawable drawable) {
        if (drawable != null) {
            this.mPopupFirstTextView.setText((CharSequence) null);
            this.mPopupFirstTextView.setBackground(drawable);
        } else {
            this.mPopupFirstTextView.setText(this.mKeyText.get(this.mKeyIndices).mText);
            this.mPopupFirstTextView.setBackground(this.mOppoTouchFirstPopTopBg);
        }
    }

    public void setPopupWindowTopMinCoordinate(int i) {
        if (this.mPopupWindowMinTop != i) {
            this.mPopupWindowMinTop = i;
        }
    }

    public void setPopupWindowFirstTextSize(int i) {
        if (this.mPopupWindowFirstKeyTextSize != i) {
            this.mPopupWindowFirstKeyTextSize = i;
            this.mPopupFirstTextView.setTextSize(0, this.mPopupWindowFirstKeyTextSize);
        }
    }

    public void setPopupWindowTextColor(int i) {
        if (this.mPopupWindowFirstTextColor != i) {
            this.mPopupWindowFirstTextColor = i;
            this.mPopupFirstTextView.setTextColor(this.mPopupWindowFirstTextColor);
            invalidate();
        }
    }

    private class Key {
        public Drawable mIcon;
        CharSequence mKeyLabel;
        CharSequence mKeyOne;
        CharSequence mKeyTwo;
        int mLeft;
        String mText;
        private TextPaint mTextPaint;
        int mTop;

        Key() {
            this.mKeyOne = null;
            this.mKeyTwo = null;
            this.mIcon = null;
            this.mText = null;
            this.mTextPaint = null;
        }

        Key(Drawable drawable, String str) {
            this.mKeyOne = null;
            this.mKeyTwo = null;
            this.mIcon = null;
            this.mText = null;
            this.mTextPaint = null;
            this.mIcon = drawable;
            this.mText = str;
            this.mTextPaint = new TextPaint(1);
            int i = OppoTouchSearchView.this.mUserTextSize;
            this.mTextPaint.setTextSize(i == 0 ? OppoTouchSearchView.this.mDefaultTextSize : i);
            OppoTouchSearchView.this.mTextColor = OppoTouchSearchView.this.mUserTextColor;
            if (OppoTouchSearchView.this.mTextColor == null) {
                OppoTouchSearchView.this.mTextColor = OppoTouchSearchView.this.mDefaultTextColor;
            }
            if (OppoTouchSearchView.this.mFontFace != null) {
                this.mTextPaint.setTypeface(OppoTouchSearchView.this.mFontFace);
            }
        }

        public Drawable getIcon() {
            Drawable drawable = this.mIcon;
            if (drawable != null) {
                return drawable;
            }
            return null;
        }

        public String getText() {
            String str = this.mText;
            if (str != null) {
                return str;
            }
            return null;
        }

        public void setLeft(int i) {
            this.mLeft = i;
        }

        public int getLeft() {
            return this.mLeft;
        }

        public void setTop(int i) {
            this.mTop = i;
        }

        public int getTop() {
            return this.mTop;
        }

        CharSequence getTextToDisplay(int i, int i2, int i3, CharSequence charSequence) {
            if (!this.mKeyLabel.equals(charSequence)) {
                return this.mKeyLabel;
            }
            if (this.mKeyTwo == null) {
                return this.mKeyOne;
            }
            int i4 = this.mTop;
            if (i2 >= i4 && i2 <= i4 + (i3 >> 1)) {
                return this.mKeyOne;
            }
            if (i2 > this.mTop + (i3 >> 1)) {
                return this.mKeyTwo;
            }
            return this.mKeyOne;
        }
    }

    public void setCharTextColor(ColorStateList colorStateList) {
        if (colorStateList != null) {
            this.mUserTextColor = colorStateList;
        }
    }

    public void setCharTextSize(int i) {
        if (i != 0) {
            this.mUserTextSize = i;
        }
    }

    private boolean isSectionsValidate() {
        String[] strArr = this.mSections;
        if (strArr == null) {
            return true;
        }
        return !strArr[0].equals(" ") && this.mSections.length >= 5;
    }

    public void setSmartShowMode(Object[] objArr, int[] iArr) {
        if (objArr != null && iArr != null) {
            if (!objArr[0].equals(" ")) {
                int length = objArr.length;
                int length2 = iArr.length;
                if (length > 30) {
                    this.mWhetherDrawDot = true;
                    this.mSections = new String[45];
                    String[] strArr = this.mSections;
                    strArr[0] = (String) objArr[0];
                    strArr[1] = this.mDot.toString();
                    this.mSections[44] = (String) objArr[length - 1];
                    int i = length2 - 1;
                    int[] iArr2 = (int[]) iArr.clone();
                    for (int i2 = 21; i2 > 0; i2--) {
                        int i3 = 0;
                        int i4 = 0;
                        for (int i5 = 1; i5 < i; i5++) {
                            if (iArr2[i5] > i4) {
                                i4 = iArr2[i5];
                                i3 = i5;
                            }
                        }
                        iArr2[i3] = 0;
                    }
                    int i6 = 2;
                    for (int i7 = 1; i7 < i; i7++) {
                        if (iArr2[i7] == 0) {
                            String[] strArr2 = this.mSections;
                            strArr2[i6] = (String) objArr[i7];
                            strArr2[i6 + 1] = this.mDot.toString();
                            i6 += 2;
                        }
                    }
                } else {
                    this.mWhetherDrawDot = false;
                    this.mSections = new String[length + 0];
                    int i8 = 0;
                    for (Object obj : objArr) {
                        this.mSections[i8] = (String) obj;
                        i8++;
                    }
                }
                this.mKEYS = this.mSections;
                initIconState();
                update();
                invalidate();
                return;
            }
        }
        this.mSections = new String[]{" "};
        invalidate();
    }

    private void startFirstAnimationToDismiss() {
        this.mFirstSpring.setEndValue(0.0d);
        this.mHandler.postDelayed(this.mDismissTask, 1000L);
    }

    private void startFirstAnimationToShow() {
        if (!this.mFirstKeyPopupWindow.isShowing()) {
            this.mFirstKeyPopupWindow.showAtLocation(this, 0, this.mPopupWindowFirstLocalx, this.mPopupWindowFirstLocaly);
        }
        this.mFirstSpring.setCurrentValue(1.0d);
        this.mFirstSpring.setEndValue(1.0d);
        this.mHandler.removeCallbacks(this.mDismissTask);
    }

    public void setName(String[] strArr) {
        int length = strArr == null ? 0 : strArr.length;
        if (length == 0) {
            return;
        }
        int childCount = this.mSecondKeyContainer.getChildCount();
        if (length > childCount) {
            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(this.mPopupFirstTextWidth, this.mPopupFirstTextHeight);
            for (int i = 0; i < length - childCount; i++) {
                TextView textView = (TextView) this.mLayoutInflater.inflate(color.support.v7.appcompat.R.layout.oppo_touchsearch_popup_content_item, (ViewGroup) null);
                textView.setTextSize(0, (int) ColorChangeTextUtil.getSuitableFontSize(this.mPopupSecondTextViewSize, this.mContext.getResources().getConfiguration().fontScale, 4));
                this.mSecondKeyContainer.addView(textView, layoutParams);
                textView.setOnClickListener(this);
            }
        } else {
            for (int i2 = 0; i2 < childCount - length; i2++) {
                this.mSecondKeyContainer.removeViewAt((childCount - i2) - 1);
            }
        }
        for (int i3 = 0; i3 < length; i3++) {
            ((TextView) this.mSecondKeyContainer.getChildAt(i3)).setText(strArr[i3]);
        }
        int i4 = ((ViewGroup.MarginLayoutParams) this.mPopupFirstTextView.getLayoutParams()).topMargin;
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mSecondKeyScrollView.getLayoutParams();
        this.mScrollViewHeight = length * this.mPopupSecondTextHeight;
        this.mScrollViewHeight = Math.min(this.mScrollViewHeight, this.mPopupWinSecondNameMaxHeight);
        marginLayoutParams.height = this.mScrollViewHeight;
        this.mSecondKeyScrollView.setLayoutParams(marginLayoutParams);
        this.mPopupWindowSecondLocaly = (this.mPopupWindowFirstLocaly + i4) - ((this.mScrollViewHeight - this.mPopupFirstTextHeight) / 2);
        int height = this.mLocationInScreen[1] + getHeight();
        int i5 = this.mSecondPopupOffset;
        int i6 = (height + i5) - this.mScrollViewHeight;
        int i7 = this.mLocationInScreen[1] - i5;
        int i8 = this.mPopupWindowSecondLocaly;
        if (i8 < i7) {
            this.mPopupWindowSecondLocaly = i7;
        } else if (i8 > i6) {
            this.mPopupWindowSecondLocaly = i6;
        }
        updateSecondPopup();
    }

    private void updateSecondPopup() {
        if (this.mSecondKeyPopupWindow.isShowing()) {
            this.mSecondKeyPopupWindow.update(this.mPopupWindowSecondLocalx, this.mPopupWindowSecondLocaly, this.mPopupSecondTextWidth, this.mScrollViewHeight);
            return;
        }
        this.mSecondKeyPopupWindow.setWidth(this.mPopupSecondTextWidth);
        this.mSecondKeyPopupWindow.setHeight(this.mScrollViewHeight);
        this.mSecondKeyPopupWindow.showAtLocation(this, 0, this.mPopupWindowSecondLocalx, this.mPopupWindowSecondLocaly);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.mTouchSearchActionListener.onNameClick(((TextView) view).getText());
    }

    public void setFirstKeyIsCharacter(boolean z) {
        this.mFirstIsCharacter = z;
    }
}
