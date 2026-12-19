package com.color.support.widget.slideselect;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.RelativeLayout;
import android.widget.Space;
import android.widget.TextView;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import color.support.v7.appcompat.R;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSlideSelectView extends RelativeLayout implements onFingerUpListener {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int HIDE_ANIMATION_DURATION = 200;
    private static final long LONG_PRESS_TIME = 500;
    public static final int SHOW_ANIMATION_DURATION = 200;
    private ArrayList dataFromAttributes;
    private int itemHeight;
    private ArrayAdapter<String> mAdapter;
    private boolean mAnimationInProgress;
    private View mBlurView;
    private int mCLickViewHeight;
    private View mClickView;
    private int mClickViewId;
    private Context mContext;
    private long mCurrentClickTime;
    private Handler mHandler;
    private boolean mIsLongClick;
    private int mItemTextSize;
    private ColorSelectListView mListView;
    private boolean mListViewIsShown;
    private LongPressedThread mLongPressedThread;
    private int mOffset;
    private OnSelectChangeListener mOnSelectionChangeListerner;
    private int mPadding;
    private boolean mPickerInitialized;
    private int mSelectedItemIndex;
    private Context mSideViewContext;

    public void setOnSelectionChangeListerner(OnSelectChangeListener onSelectChangeListener) {
        this.mOnSelectionChangeListerner = onSelectChangeListener;
    }

    public ColorSlideSelectView(Context context) {
        this(context, null);
        this.mContext = context;
    }

    public ColorSlideSelectView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
        this.mContext = context;
    }

    public ColorSlideSelectView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mAdapter = null;
        this.dataFromAttributes = null;
        this.mListView = null;
        this.mSelectedItemIndex = 0;
        this.mHandler = new Handler();
        this.mContext = context;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorSlideSelectView);
        int indexCount = typedArrayObtainStyledAttributes.getIndexCount();
        for (int i2 = 0; i2 < indexCount; i2++) {
            int index = typedArrayObtainStyledAttributes.getIndex(i2);
            if (index == R.styleable.ColorSlideSelectView_item_font_size) {
                this.mItemTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(index, 0);
            } else if (index == R.styleable.ColorSlideSelectView_color_slide_selector_data_array) {
                this.dataFromAttributes = new ArrayList(Arrays.asList(getResources().getStringArray(typedArrayObtainStyledAttributes.getResourceId(index, 0))));
            } else if (index == R.styleable.ColorSlideSelectView_color_slide_selector_selected_index) {
                this.mSelectedItemIndex = typedArrayObtainStyledAttributes.getInt(index, 0);
            }
        }
        typedArrayObtainStyledAttributes.recycle();
        init(context);
    }

    public void setColorSlideView(View view) {
        setClickView(view);
    }

    private void init(Context context) {
        this.mSideViewContext = context;
        this.itemHeight = getResources().getDimensionPixelSize(R.dimen.color_slide_selector_item_height);
        this.mCLickViewHeight = getResources().getDimensionPixelSize(R.dimen.color_slide_selector_item_height);
        this.mPadding = getResources().getDimensionPixelSize(R.dimen.color_slide_selector_item_height);
        this.mOffset = getResources().getDimensionPixelSize(R.dimen.color_slide_selector_item_height);
        ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(R.layout.secletor_color_slide_select_list_view, (ViewGroup) this, true);
        this.mListView = (ColorSelectListView) findViewById(R.id.list_view);
        this.mListView.setOnFingerUpListener(this);
        if (this.dataFromAttributes != null) {
            setAdapter(new SlideSelectorAdapter(context, R.layout.list_item, this.dataFromAttributes, Integer.valueOf(this.itemHeight), 16));
        }
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (this.mPickerInitialized) {
            return;
        }
        fillListView();
    }

    public void fillListView() {
        if (this.mAdapter == null) {
            return;
        }
        calculateLocation();
        this.mListView.setAdapter((ListAdapter) this.mAdapter);
        this.mPickerInitialized = true;
    }

    private void calculateLocation() {
        int[] iArr = new int[2];
        int statusBarHeight = getStatusBarHeight();
        int height = getHeight() + statusBarHeight;
        View view = this.mClickView;
        if (view != null) {
            view.getLocationInWindow(iArr);
            this.mCLickViewHeight = this.mClickView.getHeight();
        }
        ArrayAdapter<String> arrayAdapter = this.mAdapter;
        if (arrayAdapter != null && (arrayAdapter instanceof SlideSelectorAdapter)) {
            ((SlideSelectorAdapter) arrayAdapter).setItemHeight(Integer.valueOf(this.itemHeight));
        }
        getLocationInWindow(new int[2]);
        int i = (height / 2) - (this.itemHeight / 2);
        int count = this.mAdapter.getCount();
        int i2 = count / 2;
        int i3 = this.itemHeight;
        int i4 = i2 * i3;
        if (iArr[1] - (this.mCLickViewHeight / 2) > i) {
            int i5 = height - iArr[1];
            if (i5 < i4) {
                fillUpSpace((iArr[1] - i3) - (((count - (i5 / i3)) - 1) * i3));
                return;
            } else {
                fillUpSpace(iArr[1] - (i2 * i3));
                return;
            }
        }
        if ((iArr[1] - i3) - statusBarHeight < i4) {
            fillUpSpace(iArr[1] - (((iArr[1] - i3) / i3) * i3));
        } else {
            fillUpSpace(iArr[1] - (i2 * i3));
        }
    }

    private void fillUpSpace(int i) {
        new Space(this.mSideViewContext).setMinimumHeight(i);
        int i2 = this.mPadding;
        if (i > i2) {
            i -= i2;
        }
        setPadding(0, i + 30, 0, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showListView() {
        calculateLocation();
        if (this.mListViewIsShown) {
            return;
        }
        this.mListView.setEnabled(true);
        this.mListView.setBackgroundDrawable(getResources().getDrawable(R.color.color_slide_selector_color_listview_bg));
        setVisibility(0);
        if (this.mListView.getAdapter() != null) {
            for (int i = 0; i < this.mListView.getAdapter().getCount(); i++) {
                if (i != this.mSelectedItemIndex) {
                    ((TextView) ((FrameLayout) this.mListView.getChildAt(i)).getChildAt(0)).setTextColor(getResources().getColor(R.color.color_select_prefernce_default_tv_color));
                }
            }
            this.mListView.getChildAt(this.mSelectedItemIndex).setBackgroundColor(getResources().getColor(android.R.color.transparent));
            ((TextView) ((FrameLayout) this.mListView.getChildAt(this.mSelectedItemIndex)).getChildAt(0)).setTextColor(getResources().getColor(R.attr.colorPrimaryColor));
            showListViewAnimation();
        }
    }

    public void setSelectIndex(int i) {
        this.mSelectedItemIndex = i;
    }

    int getStatusBarHeight() {
        int identifier = this.mSideViewContext.getResources().getIdentifier("status_bar_height", "dimen", SystemMediaRouteProvider.PACKAGE_NAME);
        if (identifier > 0) {
            return this.mSideViewContext.getResources().getDimensionPixelSize(identifier);
        }
        return 0;
    }

    public void setAdapter(ArrayAdapter arrayAdapter) {
        this.mAdapter = arrayAdapter;
    }

    public void setClickView(View view) {
        this.mClickView = view;
        View view2 = this.mClickView;
        if (view2 == null) {
            return;
        }
        view2.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.widget.slideselect.ColorSlideSelectView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                ColorSlideSelectView.this.mListView.setTriggerSource(1);
                ColorSlideSelectView.this.showListView();
            }
        });
        this.mClickView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.widget.slideselect.ColorSlideSelectView.2
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view3, MotionEvent motionEvent) {
                int action = motionEvent.getAction();
                if (action == 0) {
                    ColorSlideSelectView colorSlideSelectView = ColorSlideSelectView.this;
                    colorSlideSelectView.mLongPressedThread = colorSlideSelectView.new LongPressedThread();
                    ColorSlideSelectView.this.mHandler.postDelayed(ColorSlideSelectView.this.mLongPressedThread, 500L);
                    ColorSlideSelectView.this.mCurrentClickTime = Calendar.getInstance().getTimeInMillis();
                    ColorSlideSelectView.this.mListView.setEnabled(true);
                } else if (action != 1) {
                    if (action == 2 && ColorSlideSelectView.this.mIsLongClick) {
                        if (!ColorSlideSelectView.this.mListViewIsShown) {
                            ColorSlideSelectView.this.mListView.setTriggerSource(0);
                            ColorSlideSelectView.this.mListView.setIsFirstDown(true);
                        }
                        ColorSlideSelectView.this.showListView();
                        ColorSlideSelectView.this.mListViewIsShown = true;
                    }
                } else if (Calendar.getInstance().getTimeInMillis() - ColorSlideSelectView.this.mCurrentClickTime <= 500) {
                    ColorSlideSelectView.this.mHandler.removeCallbacks(ColorSlideSelectView.this.mLongPressedThread);
                    ColorSlideSelectView.this.mListView.setTriggerSource(1);
                    ColorSlideSelectView.this.showListView();
                }
                if (ColorSlideSelectView.this.mListView.getTriggerSource() == 0) {
                    if (!ColorSlideSelectView.this.mListViewIsShown && motionEvent.getAction() == 2) {
                        ColorSlideSelectView.this.mListView.setIsFirstDown(true);
                    }
                    ColorSlideSelectView.this.mListView.onTouchEvent(motionEvent);
                }
                return true;
            }
        });
    }

    @Override // com.color.support.widget.slideselect.onFingerUpListener
    public void onUpEvent(int i) {
        this.mListView.setEnabled(false);
        this.mListViewIsShown = false;
        setVisibility(4);
        try {
            if (this.mClickView != null && i != -10) {
                TextView textView = (TextView) this.mClickView.findViewById(R.id.color_statusText_select);
                if (textView != null) {
                    textView.setText("" + this.mAdapter.getItem(i));
                }
                this.mSelectedItemIndex = i;
                if (this.mOnSelectionChangeListerner != null) {
                    this.mOnSelectionChangeListerner.onSelectChange(i, this.mAdapter.getItem(i));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        hideListViewAnimation();
    }

    public class LongPressedThread implements Runnable {
        public LongPressedThread() {
        }

        @Override // java.lang.Runnable
        public void run() {
            ColorSlideSelectView.this.mIsLongClick = true;
        }
    }

    private void showListViewAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
        alphaAnimation.setDuration(200L);
        alphaAnimation.setInterpolator(new AccelerateInterpolator());
        alphaAnimation.setAnimationListener(new AnimationListenerAdapter() { // from class: com.color.support.widget.slideselect.ColorSlideSelectView.3
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                ColorSlideSelectView.this.mAnimationInProgress = true;
                ColorSlideSelectView.this.mListView.setAnimationInPregress(true);
            }

            @Override // com.color.support.widget.slideselect.AnimationListenerAdapter, android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                ColorSlideSelectView.this.mAnimationInProgress = false;
                ColorSlideSelectView.this.mListView.setAnimationInPregress(false);
            }
        });
        startAnimation(alphaAnimation);
    }

    private void hideListViewAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
        alphaAnimation.setDuration(200L);
        alphaAnimation.setInterpolator(new DecelerateInterpolator());
        alphaAnimation.setAnimationListener(new AnimationListenerAdapter() { // from class: com.color.support.widget.slideselect.ColorSlideSelectView.4
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                ColorSlideSelectView.this.mAnimationInProgress = true;
                ColorSlideSelectView.this.mListView.setAnimationInPregress(true);
            }

            @Override // com.color.support.widget.slideselect.AnimationListenerAdapter, android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                ColorSlideSelectView.this.mAnimationInProgress = false;
                ColorSlideSelectView.this.mListView.setAnimationInPregress(false);
            }
        });
        startAnimation(alphaAnimation);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (isTouchPointInView(this.mListView, (int) motionEvent.getX(), (int) motionEvent.getY())) {
            return super.dispatchTouchEvent(motionEvent);
        }
        if (motionEvent.getAction() == 1) {
            onUpEvent(-10);
        }
        return true;
    }

    private boolean isTouchPointInView(View view, int i, int i2) {
        if (view == null) {
            return false;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int i3 = iArr[0];
        int i4 = iArr[1];
        return i2 >= i4 && i2 <= view.getMeasuredHeight() + i4 && i >= i3 && i <= view.getMeasuredWidth() + i3;
    }

    public void setBlurView(View view) {
        this.mBlurView = view;
    }
}
