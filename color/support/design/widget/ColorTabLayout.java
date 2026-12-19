package color.support.design.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.database.DataSetObserver;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Layout;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RestrictTo;
import androidx.annotation.StringRes;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.TooltipCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.util.Pools;
import androidx.core.view.PointerIconCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.TextViewCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import color.support.v4.view.ColorFragmentStatePagerAdapter;
import color.support.v7.appcompat.R;
import com.android.systemui.statusbar.notification.stack.StackStateAnimator;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorHintRedDotHelper;
import com.color.support.util.ColorStateListUtil;
import com.coloros.systemui.common.CommonConst;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class ColorTabLayout extends HorizontalScrollView {
    private static final int ANIMATION_DURATION = 300;
    static final int DEFAULT_GAP_TEXT_ICON = 8;
    private static final int DEFAULT_HEIGHT = 48;
    private static final int DEFAULT_HEIGHT_WITH_TEXT_ICON = 72;
    private static final int DEFAULT_MIN_DIVIDER = 16;
    private static final int DEFAULT_MIN_MARGIN = 24;
    public static final int GRAVITY_CENTER = 1;
    public static final int GRAVITY_FILL = 0;
    private static final int INVALID_WIDTH = -1;
    private static final String MEDIUM_FONT = "sans-serif-medium";
    public static final int MODE_FIXED = 1;
    public static final int MODE_SCROLLABLE = 0;
    static final int MOTION_NON_ADJACENT_OFFSET = 24;
    private static final Pools.Pool<Tab> sTabPool = new Pools.SynchronizedPool(16);
    private AdapterChangeListener mAdapterChangeListener;
    private ColorHintRedDotHelper mColorHintRedDotHelper;
    private OnTabSelectedListener mCurrentVpSelectedListener;
    private float mDefaultIndicatoRatio;
    private float mDefaultTabTextSize;
    private int mDotHorizontalOffset;
    private int mIndicatorPadding;
    private int mLongTextViewHeight;
    int mMode;
    private TabLayoutOnPageChangeListener mPageChangeListener;
    private PagerAdapter mPagerAdapter;
    private DataSetObserver mPagerAdapterObserver;
    private RectF mRectF;
    private final int mRequestedTabMaxWidth;
    private final int mRequestedTabMinWidth;
    private int mResizeHeight;
    private ValueAnimator mScrollAnimator;
    private int mSelectedIndicatorColor;
    private OnTabSelectedListener mSelectedListener;
    private final ArrayList<OnTabSelectedListener> mSelectedListeners;
    private Tab mSelectedTab;
    private boolean mSetupViewPagerImplicitly;
    private boolean mTabAlreadyMeasure;
    final int mTabBackgroundResId;
    int mTabGravity;
    private int mTabMinDivider;
    private int mTabMinMargin;
    int mTabPaddingBottom;
    int mTabPaddingEnd;
    int mTabPaddingStart;
    int mTabPaddingTop;
    private final SlidingTabStrip mTabStrip;
    int mTabTextAppearance;
    ColorStateList mTabTextColors;
    private int mTabTextDisabledColor;
    float mTabTextMultiLineSize;
    float mTabTextSize;
    private Typeface mTabTextTypeFace;
    private final Pools.Pool<TabView> mTabViewPool;
    private final ArrayList<Tab> mTabs;
    ViewPager mViewPager;

    @Retention(RetentionPolicy.SOURCE)
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public @interface Mode {
    }

    public interface OnTabSelectedListener {
        void onTabReselected(Tab tab);

        void onTabSelected(Tab tab);

        void onTabUnselected(Tab tab);
    }

    @Retention(RetentionPolicy.SOURCE)
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public @interface TabGravity {
    }

    public void setTabGravity(int i) {
    }

    public ColorTabLayout(Context context) {
        this(context, null);
    }

    public ColorTabLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorTabLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mTabs = new ArrayList<>();
        this.mSelectedListeners = new ArrayList<>();
        this.mTabViewPool = new Pools.SimplePool(12);
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        setHorizontalScrollBarEnabled(false);
        this.mTabStrip = new SlidingTabStrip(context);
        super.addView(this.mTabStrip, 0, new FrameLayout.LayoutParams(-2, -1));
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorTabLayout, i, 0);
        this.mTabStrip.setSelectedIndicatorHeight(typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabIndicatorHeight, 0));
        this.mSelectedIndicatorColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorTabLayout_colorTabIndicatorColor, 0);
        this.mTabStrip.setSelectedIndicatorColor(this.mSelectedIndicatorColor);
        setIndicatorBackgroundHeight(typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabIndicatorBackgroundHeight, 0));
        setIndicatorBackgroundColor(typedArrayObtainStyledAttributes.getColor(R.styleable.ColorTabLayout_colorTabIndicatorBackgroundColor, 0));
        setIndicatorBackgroundPaddingLeft(typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabIndicatorBackgroundPaddingLeft, 0));
        setIndicatorBackgroundPaddingRight(typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabIndicatorBackgroundPaddingRight, 0));
        setIndicatorWidthRatio(typedArrayObtainStyledAttributes.getFloat(R.styleable.ColorTabLayout_colorTabIndicatorWidthRatio, 0.0f));
        this.mResizeHeight = getResources().getDimensionPixelOffset(R.dimen.color_tablayout_default_resize_height);
        this.mLongTextViewHeight = getResources().getDimensionPixelOffset(R.dimen.tablayout_long_text_view_height);
        this.mTabMinDivider = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorTabLayout_colorTabMinDivider, (int) TypedValue.applyDimension(1, 16.0f, getResources().getDisplayMetrics()));
        this.mTabMinMargin = typedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.ColorTabLayout_colorTabMinMargin, (int) TypedValue.applyDimension(1, 24.0f, getResources().getDisplayMetrics()));
        this.mIndicatorPadding = getResources().getDimensionPixelOffset(R.dimen.color_tablayout_indicator_padding);
        int i2 = this.mTabMinMargin;
        ViewCompat.setPaddingRelative(this, i2, 0, i2, 0);
        int dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabPadding, -1);
        this.mTabPaddingBottom = dimensionPixelSize;
        this.mTabPaddingEnd = dimensionPixelSize;
        this.mTabPaddingTop = dimensionPixelSize;
        this.mTabPaddingStart = dimensionPixelSize;
        this.mTabPaddingStart = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabPaddingStart, this.mTabPaddingStart);
        this.mTabPaddingTop = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabPaddingTop, this.mTabPaddingTop);
        this.mTabPaddingEnd = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabPaddingEnd, this.mTabPaddingEnd);
        this.mTabPaddingBottom = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabPaddingBottom, this.mTabPaddingBottom);
        this.mTabPaddingStart = Math.max(0, this.mTabPaddingStart);
        this.mTabPaddingTop = Math.max(0, this.mTabPaddingTop);
        this.mTabPaddingEnd = Math.max(0, this.mTabPaddingEnd);
        this.mTabPaddingBottom = Math.max(0, this.mTabPaddingBottom);
        this.mTabTextAppearance = typedArrayObtainStyledAttributes.getResourceId(R.styleable.ColorTabLayout_colorTabTextAppearance, R.style.TextAppearance_Design_ColorTab);
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(this.mTabTextAppearance, R.styleable.TextAppearance);
        try {
            this.mTabTextSize = typedArrayObtainStyledAttributes2.getDimensionPixelSize(R.styleable.TextAppearance_android_textSize, 0);
            this.mDefaultTabTextSize = this.mTabTextSize;
            this.mTabTextColors = typedArrayObtainStyledAttributes2.getColorStateList(R.styleable.TextAppearance_android_textColor);
            typedArrayObtainStyledAttributes2.recycle();
            if (typedArrayObtainStyledAttributes.hasValue(R.styleable.ColorTabLayout_colorTabTextColor)) {
                if (Build.VERSION.SDK_INT >= 23) {
                    this.mTabTextColors = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorTabLayout_colorTabTextColor);
                } else {
                    this.mTabTextColors = ColorStateListUtil.createColorStateList(getResources().getColor(R.color.color_tab_text_color_normal), ColorContextUtil.getAttrColor(getContext(), R.attr.colorTintControlDisabled, 0), ColorContextUtil.getAttrColor(getContext(), R.attr.colorTintControlNormal, 0), ColorContextUtil.getAttrColor(getContext(), R.attr.colorTintControlNormal, 0));
                }
            }
            this.mTabTextDisabledColor = ColorContextUtil.getAttrColor(getContext(), R.attr.colorTintControlDisabled, 0);
            if (typedArrayObtainStyledAttributes.hasValue(R.styleable.ColorTabLayout_colorTabSelectedTextColor)) {
                this.mTabTextColors = createColorStateList(this.mTabTextColors.getDefaultColor(), this.mTabTextDisabledColor, typedArrayObtainStyledAttributes.getColor(R.styleable.ColorTabLayout_colorTabSelectedTextColor, 0));
            }
            this.mRequestedTabMinWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabMinWidth, -1);
            this.mRequestedTabMaxWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorTabLayout_colorTabMaxWidth, -1);
            this.mTabBackgroundResId = typedArrayObtainStyledAttributes.getResourceId(R.styleable.ColorTabLayout_colorTabBackground, 0);
            this.mMode = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorTabLayout_colorTabMode, 1);
            this.mTabGravity = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorTabLayout_colorTabGravity, 0);
            typedArrayObtainStyledAttributes.recycle();
            this.mTabTextMultiLineSize = getResources().getDimensionPixelSize(R.dimen.tablayout_small_text_size);
            applyModeAndGravity();
            initRedDotResources(context, attributeSet);
        } catch (Throwable th) {
            typedArrayObtainStyledAttributes2.recycle();
            throw th;
        }
    }

    private void initRedDotResources(Context context, AttributeSet attributeSet) {
        this.mColorHintRedDotHelper = new ColorHintRedDotHelper(context, attributeSet, R.styleable.ColorHintRedDot, 0, R.style.Widget_ColorSupport_ColorHintRedDot_Small);
        this.mRectF = new RectF();
        this.mDotHorizontalOffset = context.getResources().getDimensionPixelSize(R.dimen.color_dot_horizontal_offset);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeTabTextFont(TabView tabView, boolean z) {
        if (tabView != null && tabView.mTextView == null) {
        }
    }

    public void setSelectedTabIndicatorColor(@ColorInt int i) {
        this.mTabStrip.setSelectedIndicatorColor(i);
        this.mSelectedIndicatorColor = i;
    }

    public void setSelectedTabIndicatorHeight(int i) {
        this.mTabStrip.setSelectedIndicatorHeight(i);
    }

    public void setScrollPosition(int i, float f, boolean z) {
        setScrollPosition(i, f, z, true);
    }

    void setScrollPosition(int i, float f, boolean z, boolean z2) {
        int iRound = Math.round(i + f);
        if (iRound < 0 || iRound >= this.mTabStrip.getChildCount()) {
            return;
        }
        if (z2) {
            this.mTabStrip.setIndicatorPositionFromTabPosition(i, f);
        } else if (this.mTabStrip.mSelectedPosition != getSelectedTabPosition()) {
            this.mTabStrip.mSelectedPosition = getSelectedTabPosition();
            this.mTabStrip.updateIndicatorPosition();
        }
        ValueAnimator valueAnimator = this.mScrollAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mScrollAnimator.cancel();
        }
        scrollTo(calculateScrollXForTab(i, f), 0);
        if (z) {
            setSelectedTabView(iRound);
        }
    }

    private float getScrollPosition() {
        return this.mTabStrip.getIndicatorPosition();
    }

    public void addTab(@NonNull Tab tab) {
        addTab(tab, this.mTabs.isEmpty());
    }

    public void addTab(@NonNull Tab tab, int i) {
        addTab(tab, i, this.mTabs.isEmpty());
    }

    public void addTab(@NonNull Tab tab, boolean z) {
        addTab(tab, this.mTabs.size(), z);
    }

    public void addTab(@NonNull Tab tab, int i, boolean z) {
        if (tab.mParent != this) {
            throw new IllegalArgumentException("Tab belongs to a different TabLayout.");
        }
        configureTab(tab, i);
        addTabView(tab);
        if (z) {
            tab.select();
        }
    }

    private void addTabFromItemView(@NonNull TabItem tabItem) {
        Tab tabNewTab = newTab();
        if (tabItem.mText != null) {
            tabNewTab.setText(tabItem.mText);
        }
        if (tabItem.mIcon != null) {
            tabNewTab.setIcon(tabItem.mIcon);
        }
        if (tabItem.mCustomLayout != 0) {
            tabNewTab.setCustomView(tabItem.mCustomLayout);
        }
        if (!TextUtils.isEmpty(tabItem.getContentDescription())) {
            tabNewTab.setContentDescription(tabItem.getContentDescription());
        }
        addTab(tabNewTab);
    }

    @Deprecated
    public void setOnTabSelectedListener(@Nullable OnTabSelectedListener onTabSelectedListener) {
        OnTabSelectedListener onTabSelectedListener2 = this.mSelectedListener;
        if (onTabSelectedListener2 != null) {
            removeOnTabSelectedListener(onTabSelectedListener2);
        }
        this.mSelectedListener = onTabSelectedListener;
        if (onTabSelectedListener != null) {
            addOnTabSelectedListener(onTabSelectedListener);
        }
    }

    public void addOnTabSelectedListener(@NonNull OnTabSelectedListener onTabSelectedListener) {
        if (this.mSelectedListeners.contains(onTabSelectedListener)) {
            return;
        }
        this.mSelectedListeners.add(onTabSelectedListener);
    }

    public void removeOnTabSelectedListener(@NonNull OnTabSelectedListener onTabSelectedListener) {
        this.mSelectedListeners.remove(onTabSelectedListener);
    }

    public void clearOnTabSelectedListeners() {
        this.mSelectedListeners.clear();
    }

    @NonNull
    public Tab newTab() {
        Tab tabAcquire = sTabPool.acquire();
        if (tabAcquire == null) {
            tabAcquire = new Tab();
        }
        tabAcquire.mParent = this;
        tabAcquire.mView = createTabView(tabAcquire);
        return tabAcquire;
    }

    public int getTabCount() {
        return this.mTabs.size();
    }

    @Nullable
    public Tab getTabAt(int i) {
        if (i < 0 || i >= getTabCount()) {
            return null;
        }
        return this.mTabs.get(i);
    }

    public int getSelectedTabPosition() {
        Tab tab = this.mSelectedTab;
        if (tab != null) {
            return tab.getPosition();
        }
        return -1;
    }

    public void removeTab(Tab tab) {
        if (tab.mParent != this) {
            throw new IllegalArgumentException("Tab does not belong to this TabLayout.");
        }
        removeTabAt(tab.getPosition());
    }

    public void removeTabAt(int i) {
        Tab tab = this.mSelectedTab;
        int position = tab != null ? tab.getPosition() : 0;
        removeTabViewAt(i);
        Tab tabRemove = this.mTabs.remove(i);
        if (tabRemove != null) {
            tabRemove.reset();
            sTabPool.release(tabRemove);
        }
        int size = this.mTabs.size();
        for (int i2 = i; i2 < size; i2++) {
            this.mTabs.get(i2).setPosition(i2);
        }
        if (position == i) {
            selectTab(this.mTabs.isEmpty() ? null : this.mTabs.get(Math.max(0, i - 1)));
        }
    }

    public void removeAllTabs() {
        for (int childCount = this.mTabStrip.getChildCount() - 1; childCount >= 0; childCount--) {
            removeTabViewAt(childCount);
        }
        Iterator<Tab> it = this.mTabs.iterator();
        while (it.hasNext()) {
            Tab next = it.next();
            it.remove();
            next.reset();
            sTabPool.release(next);
        }
        this.mSelectedTab = null;
        this.mTabStrip.mShouldResizeText = false;
        this.mTabAlreadyMeasure = false;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mTabAlreadyMeasure = false;
    }

    public void setTabMode(int i) {
        if (i != this.mMode) {
            this.mMode = i;
            applyModeAndGravity();
        }
    }

    public int getTabMode() {
        return this.mMode;
    }

    public int getTabGravity() {
        return this.mTabGravity;
    }

    public void setTabTextColors(@Nullable ColorStateList colorStateList) {
        if (this.mTabTextColors != colorStateList) {
            this.mTabTextColors = colorStateList;
            updateAllTabs();
        }
    }

    @Nullable
    public ColorStateList getTabTextColors() {
        return this.mTabTextColors;
    }

    public void setTabTextColors(int i, int i2) {
        setTabTextColors(createColorStateList(i, this.mTabTextDisabledColor, i2));
    }

    public void setupWithViewPager(@Nullable ViewPager viewPager) {
        setupWithViewPager(viewPager, true);
    }

    public void setupWithViewPager(@Nullable ViewPager viewPager, boolean z) {
        setupWithViewPager(viewPager, z, false);
    }

    private void setupWithViewPager(@Nullable ViewPager viewPager, boolean z, boolean z2) {
        ViewPager viewPager2 = this.mViewPager;
        if (viewPager2 != null) {
            TabLayoutOnPageChangeListener tabLayoutOnPageChangeListener = this.mPageChangeListener;
            if (tabLayoutOnPageChangeListener != null) {
                viewPager2.removeOnPageChangeListener(tabLayoutOnPageChangeListener);
            }
            AdapterChangeListener adapterChangeListener = this.mAdapterChangeListener;
            if (adapterChangeListener != null) {
                this.mViewPager.removeOnAdapterChangeListener(adapterChangeListener);
            }
        }
        OnTabSelectedListener onTabSelectedListener = this.mCurrentVpSelectedListener;
        if (onTabSelectedListener != null) {
            removeOnTabSelectedListener(onTabSelectedListener);
            this.mCurrentVpSelectedListener = null;
        }
        if (viewPager != null) {
            this.mViewPager = viewPager;
            if (this.mPageChangeListener == null) {
                this.mPageChangeListener = new TabLayoutOnPageChangeListener(this);
            }
            this.mPageChangeListener.reset();
            viewPager.addOnPageChangeListener(this.mPageChangeListener);
            this.mCurrentVpSelectedListener = new ViewPagerOnTabSelectedListener(viewPager);
            addOnTabSelectedListener(this.mCurrentVpSelectedListener);
            if (viewPager.getAdapter() != null) {
                setPagerAdapter(viewPager.getAdapter(), z);
            }
            if (this.mAdapterChangeListener == null) {
                this.mAdapterChangeListener = new AdapterChangeListener();
            }
            this.mAdapterChangeListener.setAutoRefresh(z);
            viewPager.addOnAdapterChangeListener(this.mAdapterChangeListener);
            setScrollPosition(viewPager.getCurrentItem(), 0.0f, true);
        } else {
            this.mViewPager = null;
            setPagerAdapter(null, false);
        }
        this.mSetupViewPagerImplicitly = z2;
    }

    @Deprecated
    public void setTabsFromPagerAdapter(@Nullable PagerAdapter pagerAdapter) {
        setPagerAdapter(pagerAdapter, false);
    }

    @Override // android.widget.HorizontalScrollView, android.widget.FrameLayout, android.view.ViewGroup
    public boolean shouldDelayChildPressedState() {
        return getTabScrollRange() > 0;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mViewPager == null) {
            ViewParent parent = getParent();
            if (parent instanceof ViewPager) {
                setupWithViewPager((ViewPager) parent, true, true);
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mSetupViewPagerImplicitly) {
            setupWithViewPager(null);
            this.mSetupViewPagerImplicitly = false;
        }
    }

    private int getTabScrollRange() {
        return Math.max(0, ((this.mTabStrip.getWidth() - getWidth()) - getPaddingLeft()) - getPaddingRight());
    }

    void setPagerAdapter(@Nullable PagerAdapter pagerAdapter, boolean z) {
        DataSetObserver dataSetObserver;
        PagerAdapter pagerAdapter2 = this.mPagerAdapter;
        if (pagerAdapter2 != null && (dataSetObserver = this.mPagerAdapterObserver) != null) {
            pagerAdapter2.unregisterDataSetObserver(dataSetObserver);
        }
        this.mPagerAdapter = pagerAdapter;
        if (z && pagerAdapter != null) {
            if (this.mPagerAdapterObserver == null) {
                this.mPagerAdapterObserver = new PagerAdapterObserver();
            }
            pagerAdapter.registerDataSetObserver(this.mPagerAdapterObserver);
        }
        populateFromPagerAdapter();
    }

    void populateFromPagerAdapter() {
        int currentItem;
        removeAllTabs();
        PagerAdapter pagerAdapter = this.mPagerAdapter;
        if (pagerAdapter != null) {
            int count = pagerAdapter.getCount();
            PagerAdapter pagerAdapter2 = this.mPagerAdapter;
            if (pagerAdapter2 instanceof ColorFragmentStatePagerAdapter) {
                ColorFragmentStatePagerAdapter colorFragmentStatePagerAdapter = (ColorFragmentStatePagerAdapter) pagerAdapter2;
                for (int i = 0; i < count; i++) {
                    if (colorFragmentStatePagerAdapter.getPageIcon(i) > 0) {
                        addTab(newTab().setIcon(colorFragmentStatePagerAdapter.getPageIcon(i)), false);
                    } else {
                        addTab(newTab().setText(colorFragmentStatePagerAdapter.getPageTitle(i)), false);
                    }
                }
            } else {
                for (int i2 = 0; i2 < count; i2++) {
                    addTab(newTab().setText(this.mPagerAdapter.getPageTitle(i2)), false);
                }
            }
            ViewPager viewPager = this.mViewPager;
            if (viewPager == null || count <= 0 || (currentItem = viewPager.getCurrentItem()) == getSelectedTabPosition() || currentItem >= getTabCount()) {
                return;
            }
            selectTab(getTabAt(currentItem));
        }
    }

    private void updateAllTabs() {
        int size = this.mTabs.size();
        for (int i = 0; i < size; i++) {
            this.mTabs.get(i).updateView();
        }
    }

    private TabView createTabView(@NonNull Tab tab) {
        Pools.Pool<TabView> pool = this.mTabViewPool;
        TabView tabViewAcquire = pool != null ? pool.acquire() : null;
        if (tabViewAcquire == null) {
            tabViewAcquire = new TabView(getContext());
        }
        tabViewAcquire.setTab(tab);
        tabViewAcquire.setFocusable(true);
        tabViewAcquire.setMinimumWidth(getTabMinWidth());
        return tabViewAcquire;
    }

    private void configureTab(Tab tab, int i) {
        tab.setPosition(i);
        this.mTabs.add(i, tab);
        int size = this.mTabs.size();
        while (true) {
            i++;
            if (i >= size) {
                return;
            } else {
                this.mTabs.get(i).setPosition(i);
            }
        }
    }

    private void addTabView(Tab tab) {
        this.mTabStrip.addView(tab.mView, tab.getPosition(), createLayoutParamsForTabs());
    }

    @Override // android.widget.HorizontalScrollView, android.view.ViewGroup
    public void addView(View view) {
        addViewInternal(view);
    }

    @Override // android.widget.HorizontalScrollView, android.view.ViewGroup
    public void addView(View view, int i) {
        addViewInternal(view);
    }

    @Override // android.widget.HorizontalScrollView, android.view.ViewGroup, android.view.ViewManager
    public void addView(View view, ViewGroup.LayoutParams layoutParams) {
        addViewInternal(view);
    }

    @Override // android.widget.HorizontalScrollView, android.view.ViewGroup
    public void addView(View view, int i, ViewGroup.LayoutParams layoutParams) {
        addViewInternal(view);
    }

    private void addViewInternal(View view) {
        if (view instanceof TabItem) {
            addTabFromItemView((TabItem) view);
            return;
        }
        throw new IllegalArgumentException("Only TabItem instances can be added to TabLayout");
    }

    private LinearLayout.LayoutParams createLayoutParamsForTabs() {
        return new LinearLayout.LayoutParams(-2, -2);
    }

    int dpToPx(int i) {
        return Math.round(getResources().getDisplayMetrics().density * i);
    }

    @Override // android.widget.HorizontalScrollView, android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        int iDpToPx = dpToPx(getDefaultHeight()) + getPaddingTop() + getPaddingBottom();
        int mode = View.MeasureSpec.getMode(i2);
        if (mode == Integer.MIN_VALUE) {
            i2 = View.MeasureSpec.makeMeasureSpec(Math.min(iDpToPx, View.MeasureSpec.getSize(i2)), CommonConst.MATCH_OPPO_FREEZE_APP);
        } else if (mode == 0) {
            i2 = View.MeasureSpec.makeMeasureSpec(iDpToPx, CommonConst.MATCH_OPPO_FREEZE_APP);
        }
        int size = View.MeasureSpec.getSize(i);
        if (View.MeasureSpec.getMode(i) != 1073741824) {
            setMeasuredDimension(0, 0);
            return;
        }
        int i3 = this.mMode;
        if (i3 == 0) {
            getChildAt(0).measure(View.MeasureSpec.makeMeasureSpec(536870911, Integer.MIN_VALUE), i2);
        } else if (i3 == 1) {
            getChildAt(0).measure(View.MeasureSpec.makeMeasureSpec(size, CommonConst.MATCH_OPPO_FREEZE_APP), i2);
        }
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip != null && slidingTabStrip.mShouldResizeText) {
            View childAt = getChildAt(0);
            int size2 = View.MeasureSpec.getSize(i2);
            int i4 = this.mResizeHeight;
            if (size2 > i4) {
                childAt.measure(View.MeasureSpec.makeMeasureSpec(size, CommonConst.MATCH_OPPO_FREEZE_APP), View.MeasureSpec.makeMeasureSpec(i4, CommonConst.MATCH_OPPO_FREEZE_APP));
                size2 = i4;
            }
            setMeasuredDimension(size, size2);
            return;
        }
        setMeasuredDimension(size, getChildAt(0).getMeasuredHeight());
    }

    private void removeTabViewAt(int i) {
        TabView tabView = (TabView) this.mTabStrip.getChildAt(i);
        this.mTabStrip.removeViewAt(i);
        if (tabView != null) {
            tabView.reset();
            this.mTabViewPool.release(tabView);
        }
        requestLayout();
    }

    private void animateToTab(int i) {
        if (i == -1) {
            return;
        }
        if (getWindowToken() == null || !ViewCompat.isLaidOut(this) || this.mTabStrip.childrenNeedLayout()) {
            setScrollPosition(i, 0.0f, true);
            return;
        }
        int scrollX = getScrollX();
        int iCalculateScrollXForTab = calculateScrollXForTab(i, 0.0f);
        if (scrollX != iCalculateScrollXForTab) {
            ensureScrollAnimator();
            this.mScrollAnimator.setIntValues(scrollX, iCalculateScrollXForTab);
            this.mScrollAnimator.start();
        }
        this.mTabStrip.animateIndicatorToPosition(i, 300);
    }

    private void ensureScrollAnimator() {
        if (this.mScrollAnimator == null) {
            this.mScrollAnimator = new ValueAnimator();
            this.mScrollAnimator.setInterpolator(AnimationUtils.FAST_OUT_SLOW_IN_INTERPOLATOR);
            this.mScrollAnimator.setDuration(300L);
            this.mScrollAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.design.widget.ColorTabLayout.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorTabLayout.this.scrollTo(((Integer) valueAnimator.getAnimatedValue()).intValue(), 0);
                }
            });
        }
    }

    void setScrollAnimatorListener(Animator.AnimatorListener animatorListener) {
        ensureScrollAnimator();
        this.mScrollAnimator.addListener(animatorListener);
    }

    private void setSelectedTabView(int i) {
        int childCount = this.mTabStrip.getChildCount();
        if (i < childCount) {
            int i2 = 0;
            while (i2 < childCount) {
                this.mTabStrip.getChildAt(i2).setSelected(i2 == i);
                i2++;
            }
        }
    }

    void selectTab(Tab tab) {
        selectTab(tab, true);
    }

    void selectTab(Tab tab, boolean z) {
        Tab tab2 = this.mSelectedTab;
        if (tab2 == tab) {
            if (tab2 != null) {
                dispatchTabReselected(tab);
                return;
            }
            return;
        }
        int position = tab != null ? tab.getPosition() : -1;
        if (z) {
            if ((tab2 == null || tab2.getPosition() == -1) && position != -1) {
                setScrollPosition(position, 0.0f, true);
            } else {
                animateToTab(position);
            }
            if (position != -1) {
                setSelectedTabView(position);
            }
        }
        if (tab2 != null) {
            dispatchTabUnselected(tab2);
        }
        this.mSelectedTab = tab;
        if (tab != null) {
            dispatchTabSelected(tab);
        }
    }

    private void dispatchTabSelected(@NonNull Tab tab) {
        for (int size = this.mSelectedListeners.size() - 1; size >= 0; size--) {
            this.mSelectedListeners.get(size).onTabSelected(tab);
        }
    }

    private void dispatchTabUnselected(@NonNull Tab tab) {
        for (int size = this.mSelectedListeners.size() - 1; size >= 0; size--) {
            this.mSelectedListeners.get(size).onTabUnselected(tab);
        }
    }

    private void dispatchTabReselected(@NonNull Tab tab) {
        for (int size = this.mSelectedListeners.size() - 1; size >= 0; size--) {
            this.mSelectedListeners.get(size).onTabReselected(tab);
        }
    }

    private int calculateScrollXForTab(int i, float f) {
        int width;
        int width2 = 0;
        if (getWidth() == 0) {
            return 0;
        }
        View childAt = this.mTabStrip.getChildAt(i);
        int i2 = i + 1;
        View childAt2 = i2 < this.mTabStrip.getChildCount() ? this.mTabStrip.getChildAt(i2) : null;
        if (childAt != null) {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) childAt.getLayoutParams();
            width = layoutParams.rightMargin + childAt.getWidth() + layoutParams.leftMargin;
        } else {
            width = 0;
        }
        if (childAt2 != null) {
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) childAt2.getLayoutParams();
            width2 = layoutParams2.rightMargin + childAt2.getWidth() + layoutParams2.leftMargin;
        }
        int width3 = (width / 2) - (getWidth() / 2);
        if (childAt != null) {
            width3 += childAt.getLeft() - ((LinearLayout.LayoutParams) childAt.getLayoutParams()).leftMargin;
        }
        int i3 = (int) ((width + width2) * 0.5f * f);
        return ViewCompat.getLayoutDirection(this) == 0 ? width3 + i3 : width3 - i3;
    }

    private void applyModeAndGravity() {
        this.mTabStrip.mShouldResizeText = false;
        updateTabViews(true);
    }

    void updateTabViews(boolean z) {
        for (int i = 0; i < this.mTabStrip.getChildCount(); i++) {
            View childAt = this.mTabStrip.getChildAt(i);
            childAt.setMinimumWidth(getTabMinWidth());
            ViewCompat.setPaddingRelative(childAt, this.mTabPaddingStart, this.mTabPaddingTop, this.mTabPaddingEnd, this.mTabPaddingBottom);
            if (z) {
                childAt.requestLayout();
            }
        }
    }

    public static final class Tab {
        public static final int INVALID_POSITION = -1;
        private CharSequence mContentDesc;
        private View mCustomView;
        private Drawable mIcon;
        ColorTabLayout mParent;
        private int mPointNumber;
        private Object mTag;
        private CharSequence mText;
        TabView mView;
        private int mPosition = -1;
        private int mPointMode = 0;

        @NonNull
        public Tab setCustomView(@LayoutRes int i) {
            return this;
        }

        @NonNull
        public Tab setCustomView(@Nullable View view) {
            return this;
        }

        Tab() {
        }

        public int getPointMode() {
            return this.mPointMode;
        }

        public Tab setPointMode(int i) {
            if (i != this.mPointMode) {
                this.mPointMode = i;
                this.mParent.mTabStrip.invalidate();
            }
            return this;
        }

        public int getPointNumber() {
            return this.mPointNumber;
        }

        public Tab setPointNumber(int i) {
            if (i != this.mPointNumber) {
                this.mPointNumber = i;
                this.mParent.mTabStrip.invalidate();
            }
            return this;
        }

        @Nullable
        public Object getTag() {
            return this.mTag;
        }

        @NonNull
        public Tab setTag(@Nullable Object obj) {
            this.mTag = obj;
            return this;
        }

        @Nullable
        public View getCustomView() {
            return this.mCustomView;
        }

        @Nullable
        public Drawable getIcon() {
            return this.mIcon;
        }

        public int getPosition() {
            return this.mPosition;
        }

        void setPosition(int i) {
            this.mPosition = i;
        }

        @Nullable
        public CharSequence getText() {
            return this.mText;
        }

        @NonNull
        public Tab setIcon(@Nullable Drawable drawable) {
            this.mIcon = drawable;
            updateView();
            return this;
        }

        @NonNull
        public Tab setIcon(@DrawableRes int i) {
            ColorTabLayout colorTabLayout = this.mParent;
            if (colorTabLayout == null) {
                throw new IllegalArgumentException("Tab not attached to a TabLayout");
            }
            return setIcon(ResourcesCompat.getDrawable(colorTabLayout.getResources(), i, null));
        }

        @NonNull
        public Tab setText(@Nullable CharSequence charSequence) {
            this.mText = charSequence;
            updateView();
            return this;
        }

        @NonNull
        public Tab setText(@StringRes int i) {
            ColorTabLayout colorTabLayout = this.mParent;
            if (colorTabLayout == null) {
                throw new IllegalArgumentException("Tab not attached to a TabLayout");
            }
            return setText(colorTabLayout.getResources().getText(i));
        }

        public void select() {
            ColorTabLayout colorTabLayout = this.mParent;
            if (colorTabLayout == null) {
                throw new IllegalArgumentException("Tab not attached to a TabLayout");
            }
            colorTabLayout.selectTab(this);
        }

        public boolean isSelected() {
            ColorTabLayout colorTabLayout = this.mParent;
            if (colorTabLayout != null) {
                return colorTabLayout.getSelectedTabPosition() == this.mPosition;
            }
            throw new IllegalArgumentException("Tab not attached to a TabLayout");
        }

        @NonNull
        public Tab setContentDescription(@StringRes int i) {
            ColorTabLayout colorTabLayout = this.mParent;
            if (colorTabLayout == null) {
                throw new IllegalArgumentException("Tab not attached to a TabLayout");
            }
            return setContentDescription(colorTabLayout.getResources().getText(i));
        }

        @NonNull
        public Tab setContentDescription(@Nullable CharSequence charSequence) {
            this.mContentDesc = charSequence;
            updateView();
            return this;
        }

        @Nullable
        public CharSequence getContentDescription() {
            return this.mContentDesc;
        }

        void updateView() {
            TabView tabView = this.mView;
            if (tabView != null) {
                tabView.update();
            }
        }

        void reset() {
            this.mParent = null;
            this.mView = null;
            this.mTag = null;
            this.mIcon = null;
            this.mText = null;
            this.mContentDesc = null;
            this.mPosition = -1;
            this.mCustomView = null;
            this.mPointMode = 0;
            this.mPointNumber = 0;
        }
    }

    class TabView extends LinearLayout {
        private ImageView mCustomIconView;
        private TextView mCustomTextView;
        private View mCustomView;
        private int mDefaultMaxLines;
        private ImageView mIconView;
        private Tab mTab;
        private TextView mTextView;

        public TabView(Context context) {
            super(context);
            this.mDefaultMaxLines = 1;
            if (ColorTabLayout.this.mTabBackgroundResId != 0) {
                ViewCompat.setBackground(this, ResourcesCompat.getDrawable(context.getResources(), ColorTabLayout.this.mTabBackgroundResId, null));
            }
            ViewCompat.setPaddingRelative(this, ColorTabLayout.this.mTabPaddingStart, ColorTabLayout.this.mTabPaddingTop, ColorTabLayout.this.mTabPaddingEnd, ColorTabLayout.this.mTabPaddingBottom);
            setGravity(17);
            setOrientation(1);
            setClickable(true);
            ViewCompat.setPointerIcon(this, PointerIconCompat.getSystemIcon(getContext(), 1002));
        }

        @Override // android.view.View
        public boolean performClick() {
            boolean zPerformClick = super.performClick();
            if (this.mTab == null) {
                return zPerformClick;
            }
            if (!zPerformClick) {
                playSoundEffect(0);
            }
            this.mTab.select();
            return true;
        }

        @Override // android.view.View
        public void setSelected(boolean z) {
            boolean z2 = isSelected() != z;
            super.setSelected(z);
            if (z2 && z && Build.VERSION.SDK_INT < 16) {
                sendAccessibilityEvent(4);
            }
            ColorTabLayout.this.changeTabTextFont(this, z);
            TextView textView = this.mTextView;
            if (textView != null) {
                textView.setSelected(z);
            }
            ImageView imageView = this.mIconView;
            if (imageView != null) {
                imageView.setSelected(z);
            }
            View view = this.mCustomView;
            if (view != null) {
                view.setSelected(z);
            }
        }

        @Override // android.view.View
        public void setEnabled(boolean z) {
            super.setEnabled(z);
            TextView textView = this.mTextView;
            if (textView != null) {
                textView.setEnabled(z);
            }
            ImageView imageView = this.mIconView;
            if (imageView != null) {
                imageView.setEnabled(z);
            }
            View view = this.mCustomView;
            if (view != null) {
                view.setEnabled(z);
            }
        }

        @Override // android.view.View
        public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
            super.onInitializeAccessibilityEvent(accessibilityEvent);
            accessibilityEvent.setClassName(ActionBar.Tab.class.getName());
        }

        @Override // android.view.View
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
            super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
            accessibilityNodeInfo.setClassName(ActionBar.Tab.class.getName());
        }

        void setTab(@Nullable Tab tab) {
            if (tab != this.mTab) {
                this.mTab = tab;
                update();
            }
        }

        void reset() {
            setTab(null);
            setSelected(false);
        }

        final void update() {
            Tab tab = this.mTab;
            View customView = tab != null ? tab.getCustomView() : null;
            if (customView != null) {
                ViewParent parent = customView.getParent();
                if (parent != this) {
                    if (parent != null) {
                        ((ViewGroup) parent).removeView(customView);
                    }
                    addView(customView);
                }
                this.mCustomView = customView;
                TextView textView = this.mTextView;
                if (textView != null) {
                    textView.setVisibility(8);
                }
                ImageView imageView = this.mIconView;
                if (imageView != null) {
                    imageView.setVisibility(8);
                    this.mIconView.setImageDrawable(null);
                }
                this.mCustomTextView = (TextView) customView.findViewById(android.R.id.text1);
                TextView textView2 = this.mCustomTextView;
                if (textView2 != null) {
                    this.mDefaultMaxLines = TextViewCompat.getMaxLines(textView2);
                }
                this.mCustomIconView = (ImageView) customView.findViewById(android.R.id.icon);
            } else {
                View view = this.mCustomView;
                if (view != null) {
                    removeView(view);
                    this.mCustomView = null;
                }
                this.mCustomTextView = null;
                this.mCustomIconView = null;
            }
            if (this.mCustomView == null) {
                if (this.mIconView == null) {
                    ImageView imageView2 = (ImageView) LayoutInflater.from(getContext()).inflate(R.layout.design_layout_tab_icon, (ViewGroup) this, false);
                    addView(imageView2, 0);
                    this.mIconView = imageView2;
                }
                if (this.mTextView == null) {
                    TextView textView3 = (TextView) LayoutInflater.from(getContext()).inflate(R.layout.design_layout_tab_text, (ViewGroup) this, false);
                    addView(textView3);
                    this.mTextView = textView3;
                    this.mDefaultMaxLines = TextViewCompat.getMaxLines(this.mTextView);
                    ColorChangeTextUtil.adaptBoldAndMediumFont(textView3, true);
                }
                this.mTextView.setTextSize(0, ColorTabLayout.this.mTabTextSize);
                this.mTextView.setIncludeFontPadding(false);
                if (ColorTabLayout.this.mTabTextColors != null) {
                    this.mTextView.setTextColor(ColorTabLayout.this.mTabTextColors);
                }
                updateTextAndIcon(this.mTextView, this.mIconView);
            } else if (this.mCustomTextView != null || this.mCustomIconView != null) {
                updateTextAndIcon(this.mCustomTextView, this.mCustomIconView);
            }
            setSelected(tab != null && tab.isSelected());
        }

        private void updateTextAndIcon(@Nullable TextView textView, @Nullable ImageView imageView) {
            Tab tab = this.mTab;
            Drawable icon = tab != null ? tab.getIcon() : null;
            Tab tab2 = this.mTab;
            CharSequence text = tab2 != null ? tab2.getText() : null;
            Tab tab3 = this.mTab;
            CharSequence contentDescription = tab3 != null ? tab3.getContentDescription() : null;
            int iDpToPx = 0;
            if (imageView != null) {
                if (icon != null) {
                    imageView.setImageDrawable(icon);
                    imageView.setVisibility(0);
                    setVisibility(0);
                } else {
                    imageView.setVisibility(8);
                    imageView.setImageDrawable(null);
                }
                imageView.setContentDescription(contentDescription);
            }
            boolean z = !TextUtils.isEmpty(text);
            if (textView != null) {
                if (z) {
                    textView.setText(text);
                    textView.setVisibility(0);
                    if (ColorTabLayout.this.mTabAlreadyMeasure && ColorTabLayout.this.mTabStrip != null) {
                        ColorTabLayout.this.mTabAlreadyMeasure = false;
                        ColorTabLayout.this.mTabStrip.requestLayout();
                    }
                    textView.setMaxLines(this.mDefaultMaxLines);
                    setVisibility(0);
                } else {
                    textView.setVisibility(8);
                    textView.setText((CharSequence) null);
                }
                textView.setContentDescription(contentDescription);
            }
            if (imageView != null) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) imageView.getLayoutParams();
                if (z && imageView.getVisibility() == 0) {
                    iDpToPx = ColorTabLayout.this.dpToPx(8);
                }
                if (iDpToPx != marginLayoutParams.bottomMargin) {
                    marginLayoutParams.bottomMargin = iDpToPx;
                    imageView.requestLayout();
                }
            }
            TooltipCompat.setTooltipText(this, z ? null : contentDescription);
        }

        public Tab getTab() {
            return this.mTab;
        }

        private float approximateLineWidth(Layout layout, int i, float f) {
            return layout.getLineWidth(i) * (f / layout.getPaint().getTextSize());
        }
    }

    private class SlidingTabStrip extends LinearLayout {
        private int mIndicatorAnimTime;
        private ValueAnimator mIndicatorAnimator;
        private int mIndicatorBackgroundHeight;
        private int mIndicatorBackgroundPaddingLeft;
        private int mIndicatorBackgroundPaddingRight;
        private final Paint mIndicatorBackgroundPaint;
        private int mIndicatorLeft;
        private int mIndicatorRight;
        private float mIndicatorWidthRatio;
        private int mLayoutDirection;
        private int mSelectedIndicatorHeight;
        private final Paint mSelectedIndicatorPaint;
        int mSelectedPosition;
        float mSelectionOffset;
        private boolean mShouldResizeText;

        SlidingTabStrip(Context context) {
            super(context);
            this.mSelectedPosition = -1;
            this.mLayoutDirection = -1;
            this.mIndicatorLeft = -1;
            this.mIndicatorRight = -1;
            this.mIndicatorAnimTime = -1;
            setWillNotDraw(false);
            this.mSelectedIndicatorPaint = new Paint();
            this.mIndicatorBackgroundPaint = new Paint();
            setGravity(17);
        }

        void setSelectedIndicatorColor(int i) {
            this.mSelectedIndicatorPaint.setColor(i);
            ViewCompat.postInvalidateOnAnimation(ColorTabLayout.this);
        }

        void setSelectedIndicatorHeight(int i) {
            if (this.mSelectedIndicatorHeight != i) {
                this.mSelectedIndicatorHeight = i;
                ViewCompat.postInvalidateOnAnimation(ColorTabLayout.this);
            }
        }

        boolean childrenNeedLayout() {
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                if (getChildAt(i).getWidth() <= 0) {
                    return true;
                }
            }
            return false;
        }

        void setIndicatorPositionFromTabPosition(int i, float f) {
            ValueAnimator valueAnimator = this.mIndicatorAnimator;
            if (valueAnimator != null && valueAnimator.isRunning()) {
                this.mIndicatorAnimator.cancel();
            }
            this.mSelectedPosition = i;
            this.mSelectionOffset = f;
            updateIndicatorPosition();
        }

        float getIndicatorPosition() {
            return this.mSelectedPosition + this.mSelectionOffset;
        }

        @Override // android.widget.LinearLayout, android.view.View
        public void onRtlPropertiesChanged(int i) {
            super.onRtlPropertiesChanged(i);
            if (Build.VERSION.SDK_INT >= 23 || this.mLayoutDirection == i) {
                return;
            }
            requestLayout();
            this.mLayoutDirection = i;
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onMeasure(int i, int i2) {
            int i3;
            int i4;
            int i5;
            int i6;
            if (View.MeasureSpec.getMode(i) == 0) {
                return;
            }
            int size = View.MeasureSpec.getSize(i);
            View.MeasureSpec.getMode(i);
            int childCount = getChildCount();
            if (childCount == 0) {
                super.onMeasure(i, i2);
                return;
            }
            int i7 = 0;
            if (ColorTabLayout.this.mMode == 1) {
                if (ColorTabLayout.this.mTabAlreadyMeasure) {
                    for (int i8 = 0; i8 < childCount; i8++) {
                        TabView tabView = (TabView) getChildAt(i8);
                        if (tabView.mTextView != null) {
                            tabView.mTextView.setTextSize(0, ColorTabLayout.this.mTabTextSize);
                        }
                        measureChildWithMargins(tabView, i, 0, i2, 0);
                    }
                    int measuredWidth = 0;
                    while (i7 < childCount) {
                        View childAt = getChildAt(i7);
                        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) childAt.getLayoutParams();
                        measuredWidth += layoutParams.leftMargin + childAt.getMeasuredWidth() + layoutParams.rightMargin;
                        i7++;
                    }
                    super.onMeasure(View.MeasureSpec.makeMeasureSpec(measuredWidth, CommonConst.MATCH_OPPO_FREEZE_APP), i2);
                    return;
                }
                int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(536870911, Integer.MIN_VALUE);
                this.mShouldResizeText = false;
                this.mIndicatorWidthRatio = ColorTabLayout.this.mDefaultIndicatoRatio;
                int i9 = 0;
                for (int i10 = 0; i10 < childCount; i10++) {
                    TabView tabView2 = (TabView) getChildAt(i10);
                    setMargin(tabView2, 0, 0, -2);
                    if (tabView2.mTextView != null) {
                        tabView2.mTextView.setTextSize(0, ColorTabLayout.this.mDefaultTabTextSize);
                    }
                    tabView2.measure(iMakeMeasureSpec, i2);
                    int measuredWidth2 = tabView2.getMeasuredWidth();
                    if (measuredWidth2 > ColorTabLayout.this.mRequestedTabMaxWidth) {
                        this.mShouldResizeText = true;
                        break;
                    }
                    i9 += measuredWidth2;
                }
                int i11 = childCount - 1;
                int i12 = (size - (ColorTabLayout.this.mTabMinDivider * i11)) - (ColorTabLayout.this.mTabMinMargin * 2);
                if (!this.mShouldResizeText && i9 > i12) {
                    this.mShouldResizeText = true;
                }
                if (this.mShouldResizeText) {
                    ColorTabLayout colorTabLayout = ColorTabLayout.this;
                    colorTabLayout.mTabTextSize = colorTabLayout.mTabTextMultiLineSize;
                    for (int i13 = 0; i13 < childCount; i13++) {
                        TabView tabView3 = (TabView) getChildAt(i13);
                        if (tabView3.mTextView != null) {
                            ((LinearLayout.LayoutParams) tabView3.mTextView.getLayoutParams()).height = ColorTabLayout.this.mLongTextViewHeight;
                            tabView3.mTextView.setTextSize(0, ColorTabLayout.this.mTabTextMultiLineSize);
                            this.mIndicatorWidthRatio = 1.0f;
                        }
                    }
                    int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(ColorTabLayout.this.mRequestedTabMaxWidth, Integer.MIN_VALUE);
                    int measuredWidth3 = 0;
                    for (int i14 = 0; i14 < childCount; i14++) {
                        View childAt2 = getChildAt(i14);
                        childAt2.measure(iMakeMeasureSpec2, i2);
                        measuredWidth3 += childAt2.getMeasuredWidth();
                    }
                    if (measuredWidth3 > i12) {
                        int i15 = ColorTabLayout.this.mTabMinDivider / 2;
                        for (int i16 = 0; i16 < childCount; i16++) {
                            View childAt3 = getChildAt(i16);
                            if (i16 == 0) {
                                i6 = i15;
                                i5 = 0;
                            } else if (i16 == i11) {
                                i5 = i15;
                                i6 = 0;
                            } else {
                                i5 = i15;
                                i6 = i5;
                            }
                            setMargin(childAt3, i5, i6, childAt3.getMeasuredWidth());
                        }
                    } else {
                        measureChildMargin(size, measuredWidth3);
                    }
                } else {
                    measureChildMargin(size, i9);
                }
            } else {
                int iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(ColorTabLayout.this.mRequestedTabMaxWidth, Integer.MIN_VALUE);
                int i17 = ColorTabLayout.this.mTabMinDivider / 2;
                for (int i18 = 0; i18 < childCount; i18++) {
                    View childAt4 = getChildAt(i18);
                    setMargin(childAt4, 0, 0);
                    childAt4.measure(iMakeMeasureSpec3, i2);
                    if (i18 == 0) {
                        i4 = i17;
                        i3 = 0;
                    } else if (i18 == childCount - 1) {
                        i3 = i17;
                        i4 = 0;
                    } else {
                        i3 = i17;
                        i4 = i3;
                    }
                    setMargin(childAt4, i3, i4, childAt4.getMeasuredWidth());
                }
            }
            int measuredWidth4 = 0;
            while (i7 < childCount) {
                View childAt5 = getChildAt(i7);
                LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) childAt5.getLayoutParams();
                measuredWidth4 += layoutParams2.leftMargin + childAt5.getMeasuredWidth() + layoutParams2.rightMargin;
                i7++;
            }
            super.onMeasure(View.MeasureSpec.makeMeasureSpec(measuredWidth4, CommonConst.MATCH_OPPO_FREEZE_APP), i2);
        }

        private void setMargin(View view, int i, int i2, int i3) {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
            layoutParams.width = i3;
            if (isLayoutRTL()) {
                layoutParams.leftMargin = i2;
                layoutParams.rightMargin = i;
            } else {
                layoutParams.leftMargin = i;
                layoutParams.rightMargin = i2;
            }
        }

        private boolean isLayoutRTL() {
            return ViewCompat.getLayoutDirection(this) == 1;
        }

        private void setMargin(View view, int i, int i2) {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
            if (Build.VERSION.SDK_INT >= 17) {
                layoutParams.setMarginStart(i);
                layoutParams.setMarginEnd(i2);
            } else {
                layoutParams.leftMargin = i;
                layoutParams.rightMargin = i2;
            }
        }

        private void measureChildMargin(int i, int i2) {
            int i3;
            int i4;
            int i5;
            int i6;
            int childCount = getChildCount();
            int i7 = i - i2;
            int i8 = i7 / (childCount + 1);
            if (i8 < ColorTabLayout.this.mTabMinMargin) {
                int i9 = childCount - 1;
                int i10 = ((i7 - (ColorTabLayout.this.mTabMinMargin * 2)) / i9) / 2;
                for (int i11 = 0; i11 < childCount; i11++) {
                    View childAt = getChildAt(i11);
                    if (i11 == 0) {
                        i4 = i10;
                        i3 = 0;
                    } else if (i11 == i9) {
                        i3 = i10;
                        i4 = 0;
                    } else {
                        i3 = i10;
                        i4 = i3;
                    }
                    setMargin(childAt, i3, i4, childAt.getMeasuredWidth());
                }
                return;
            }
            int i12 = i8 / 2;
            for (int i13 = 0; i13 < childCount; i13++) {
                View childAt2 = getChildAt(i13);
                if (i13 == 0) {
                    i5 = i8 - ColorTabLayout.this.mTabMinMargin;
                    i6 = i12;
                } else if (i13 == childCount - 1) {
                    i6 = i8 - ColorTabLayout.this.mTabMinMargin;
                    i5 = i12;
                } else {
                    i5 = i12;
                    i6 = i5;
                }
                setMargin(childAt2, i5, i6, childAt2.getMeasuredWidth());
            }
        }

        @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            super.onLayout(z, i, i2, i3, i4);
            ColorTabLayout.this.mTabAlreadyMeasure = true;
            ValueAnimator valueAnimator = this.mIndicatorAnimator;
            if (valueAnimator != null && valueAnimator.isRunning()) {
                this.mIndicatorAnimator.cancel();
                animateIndicatorToPosition(this.mSelectedPosition, Math.round((1.0f - this.mIndicatorAnimator.getAnimatedFraction()) * this.mIndicatorAnimator.getDuration()));
                return;
            }
            updateIndicatorPosition();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateIndicatorPosition() {
            int right;
            int indicatorRight;
            int left;
            int right2;
            int i;
            View childAt = getChildAt(this.mSelectedPosition);
            TabView tabView = (TabView) getChildAt(this.mSelectedPosition);
            int left2 = -1;
            if ((tabView == null || tabView.mTextView == null) ? false : true) {
                TextView textView = tabView.mTextView;
                if (textView.getWidth() > 0) {
                    int left3 = (tabView.getLeft() + textView.getLeft()) - ColorTabLayout.this.mIndicatorPadding;
                    int left4 = tabView.getLeft() + textView.getRight() + ColorTabLayout.this.mIndicatorPadding;
                    if (this.mSelectionOffset > 0.0f && this.mSelectedPosition < getChildCount() - 1) {
                        TabView tabView2 = (TabView) getChildAt(this.mSelectedPosition + 1);
                        TextView textView2 = tabView2.mTextView;
                        if (textView2 != null) {
                            left = (tabView2.getLeft() + textView2.getLeft()) - ColorTabLayout.this.mIndicatorPadding;
                            right2 = tabView2.getLeft() + textView2.getRight() + ColorTabLayout.this.mIndicatorPadding;
                        } else {
                            left = tabView2.getLeft();
                            right2 = tabView2.getRight();
                        }
                        int i2 = left4 - left3;
                        int i3 = right2 - left;
                        int iMin = Math.min(i2, i3) / 2;
                        int i4 = ((((left4 + left3) / 2) + ((right2 + left) / 2)) - iMin) / 2;
                        float f = this.mSelectionOffset;
                        if (f <= 0.5d) {
                            i = (int) (iMin + ((i2 - iMin) * (1.0f - (f * 2.0f))));
                            left3 = (int) (left3 + ((i4 - left3) * f * 2.0f));
                        } else {
                            i = (int) (((double) iMin) + (((double) (i3 - iMin)) * (((double) f) - 0.5d) * 2.0d));
                            left3 = (int) (((double) i4) + (((double) (left - i4)) * (((double) f) - 0.5d) * 2.0d));
                        }
                        left4 = left3 + i;
                    }
                    int indicatorLeft = getIndicatorLeft(left3);
                    indicatorRight = getIndicatorRight(left4);
                    left2 = indicatorLeft;
                } else {
                    indicatorRight = -1;
                }
                right = indicatorRight;
            } else if (childAt == null || childAt.getWidth() <= 0) {
                right = -1;
            } else {
                left2 = childAt.getLeft();
                right = childAt.getRight();
                if (this.mSelectionOffset > 0.0f && this.mSelectedPosition < getChildCount() - 1) {
                    View childAt2 = getChildAt(this.mSelectedPosition + 1);
                    float left5 = this.mSelectionOffset * childAt2.getLeft();
                    float f2 = this.mSelectionOffset;
                    left2 = (int) (left5 + ((1.0f - f2) * left2));
                    right = (int) ((f2 * childAt2.getRight()) + ((1.0f - this.mSelectionOffset) * right));
                }
            }
            setIndicatorPosition(left2, right);
        }

        private int getIndicatorLeft(int i) {
            int width = ((ColorTabLayout.this.getWidth() - ColorTabLayout.this.getPaddingLeft()) - ColorTabLayout.this.getPaddingRight()) - getWidth();
            return (!isLayoutRTL() || width <= 0) ? i : i + width;
        }

        private int getIndicatorRight(int i) {
            int width = ((ColorTabLayout.this.getWidth() - ColorTabLayout.this.getPaddingLeft()) - ColorTabLayout.this.getPaddingRight()) - getWidth();
            return (!isLayoutRTL() || width <= 0) ? i : i + width;
        }

        void setIndicatorPosition(int i, int i2) {
            int i3 = (i + i2) / 2;
            int i4 = ((int) ((i2 - i) * this.mIndicatorWidthRatio)) / 2;
            int i5 = i3 - i4;
            int i6 = i3 + i4;
            if (i5 == this.mIndicatorLeft && i6 == this.mIndicatorRight) {
                return;
            }
            this.mIndicatorLeft = i5;
            this.mIndicatorRight = i6;
            ViewCompat.postInvalidateOnAnimation(ColorTabLayout.this);
        }

        void animateIndicatorToPosition(final int i, int i2) {
            final int i3;
            final int i4;
            ValueAnimator valueAnimator = this.mIndicatorAnimator;
            if (valueAnimator != null && valueAnimator.isRunning()) {
                this.mIndicatorAnimator.cancel();
            }
            boolean z = ViewCompat.getLayoutDirection(this) == 1;
            View childAt = getChildAt(i);
            if (childAt == null) {
                updateIndicatorPosition();
                return;
            }
            TabView tabView = (TabView) childAt;
            if (tabView.mTextView != null) {
                TextView textView = tabView.mTextView;
                final int i5 = this.mIndicatorLeft;
                final int i6 = this.mIndicatorRight;
                final int indicatorLeft = getIndicatorLeft((tabView.getLeft() + textView.getLeft()) - ColorTabLayout.this.mIndicatorPadding);
                final int indicatorRight = getIndicatorRight(tabView.getLeft() + textView.getRight() + ColorTabLayout.this.mIndicatorPadding);
                final int iMin = (int) (((double) Math.min(i6 - i5, indicatorRight - indicatorLeft)) * 0.3d);
                final int i7 = ((((i6 + i5) / 2) + ((indicatorLeft + indicatorRight) / 2)) - iMin) / 2;
                int indicatorAnimTime = ColorTabLayout.this.getIndicatorAnimTime(i, this.mSelectedPosition);
                int i8 = this.mIndicatorAnimTime;
                if (i8 != -1) {
                    indicatorAnimTime = i8;
                }
                ValueAnimator valueAnimator2 = new ValueAnimator();
                this.mIndicatorAnimator = valueAnimator2;
                valueAnimator2.setDuration(indicatorAnimTime);
                valueAnimator2.setInterpolator(new FastOutSlowInInterpolator());
                valueAnimator2.setIntValues(0, 1);
                valueAnimator2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.design.widget.ColorTabLayout.SlidingTabStrip.1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator3) {
                        int i9;
                        int i10;
                        float animatedFraction = valueAnimator3.getAnimatedFraction();
                        double d = animatedFraction;
                        if (d <= 0.5d) {
                            float f = animatedFraction * 2.0f;
                            int i11 = iMin;
                            int i12 = i6;
                            int i13 = i5;
                            i9 = (int) (i11 + (((i12 - i13) - i11) * (1.0f - f)));
                            i10 = (int) (i13 + ((i7 - i13) * f));
                        } else {
                            float f2 = (float) ((d - 0.5d) * 2.0d);
                            int i14 = iMin;
                            int i15 = indicatorRight;
                            int i16 = indicatorLeft;
                            i9 = (int) (i14 + (((i15 - i16) - i14) * f2));
                            int i17 = i7;
                            i10 = (int) (i17 + ((i16 - i17) * f2));
                        }
                        SlidingTabStrip.this.setIndicatorPosition(i10, i9 + i10);
                    }
                });
                valueAnimator2.addListener(new AnimatorListenerAdapter() { // from class: color.support.design.widget.ColorTabLayout.SlidingTabStrip.2
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        SlidingTabStrip slidingTabStrip = SlidingTabStrip.this;
                        slidingTabStrip.mSelectedPosition = i;
                        slidingTabStrip.mSelectionOffset = 0.0f;
                    }
                });
                valueAnimator2.start();
                return;
            }
            final int left = childAt.getLeft();
            final int right = childAt.getRight();
            if (Math.abs(i - this.mSelectedPosition) <= 1) {
                i3 = this.mIndicatorLeft;
                i4 = this.mIndicatorRight;
            } else {
                int iDpToPx = ColorTabLayout.this.dpToPx(24);
                i3 = (i >= this.mSelectedPosition ? !z : z) ? left - iDpToPx : iDpToPx + right;
                i4 = i3;
            }
            if (i3 == left && i4 == right) {
                return;
            }
            ValueAnimator valueAnimator3 = new ValueAnimator();
            this.mIndicatorAnimator = valueAnimator3;
            valueAnimator3.setInterpolator(AnimationUtils.FAST_OUT_SLOW_IN_INTERPOLATOR);
            valueAnimator3.setDuration(i2);
            valueAnimator3.setFloatValues(0.0f, 1.0f);
            valueAnimator3.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: color.support.design.widget.ColorTabLayout.SlidingTabStrip.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator4) {
                    float animatedFraction = valueAnimator4.getAnimatedFraction();
                    SlidingTabStrip.this.setIndicatorPosition(AnimationUtils.lerp(i3, left, animatedFraction), AnimationUtils.lerp(i4, right, animatedFraction));
                }
            });
            valueAnimator3.addListener(new AnimatorListenerAdapter() { // from class: color.support.design.widget.ColorTabLayout.SlidingTabStrip.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    SlidingTabStrip slidingTabStrip = SlidingTabStrip.this;
                    slidingTabStrip.mSelectedPosition = i;
                    slidingTabStrip.mSelectionOffset = 0.0f;
                }
            });
            valueAnimator3.start();
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onDraw(Canvas canvas) {
            float x;
            float f;
            super.onDraw(canvas);
            for (int i = 0; i < ColorTabLayout.this.getTabCount(); i++) {
                Tab tabAt = ColorTabLayout.this.getTabAt(i);
                if (tabAt != null && tabAt.getPointMode() != 0) {
                    int viewWidth = ColorTabLayout.this.mColorHintRedDotHelper.getViewWidth(tabAt.getPointMode(), tabAt.getPointNumber());
                    int viewHeight = ColorTabLayout.this.mColorHintRedDotHelper.getViewHeight(tabAt.getPointMode());
                    int i2 = tabAt.getPointMode() == 1 ? viewWidth / 2 : ColorTabLayout.this.mDotHorizontalOffset;
                    int i3 = viewHeight / 2;
                    if (isLayoutRTL()) {
                        x = tabAt.mView.getX() + i2;
                        f = x - viewWidth;
                    } else {
                        float x2 = (tabAt.mView.getX() + tabAt.mView.getWidth()) - i2;
                        x = x2 + viewWidth;
                        f = x2;
                    }
                    float y = tabAt.mView.getY() - i3;
                    ColorTabLayout.this.mRectF.left = f;
                    ColorTabLayout.this.mRectF.top = y;
                    ColorTabLayout.this.mRectF.right = x;
                    ColorTabLayout.this.mRectF.bottom = viewHeight + y;
                    ColorTabLayout.this.mColorHintRedDotHelper.drawRedPoint(canvas, tabAt.getPointMode(), tabAt.getPointNumber(), ColorTabLayout.this.mRectF);
                }
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip != null) {
            if (slidingTabStrip.mIndicatorBackgroundPaint != null) {
                canvas.drawRect(this.mTabStrip.mIndicatorBackgroundPaddingLeft + getScrollX(), getHeight() - this.mTabStrip.mIndicatorBackgroundHeight, (getWidth() + getScrollX()) - this.mTabStrip.mIndicatorBackgroundPaddingRight, getHeight(), this.mTabStrip.mIndicatorBackgroundPaint);
            }
            if (this.mTabStrip.mSelectedIndicatorPaint == null || this.mTabStrip.mIndicatorRight <= this.mTabStrip.mIndicatorLeft) {
                return;
            }
            int paddingLeft = getPaddingLeft() + this.mTabStrip.mIndicatorLeft;
            int paddingLeft2 = getPaddingLeft() + this.mTabStrip.mIndicatorRight;
            int scrollX = (getScrollX() + getPaddingLeft()) - this.mIndicatorPadding;
            int scrollX2 = ((getScrollX() + getWidth()) - getPaddingRight()) + this.mIndicatorPadding;
            boolean z = false;
            if (paddingLeft2 > scrollX && paddingLeft < scrollX2) {
                z = true;
            }
            if (z) {
                if (paddingLeft < scrollX) {
                    paddingLeft = scrollX;
                }
                if (paddingLeft2 > scrollX2) {
                    paddingLeft2 = scrollX2;
                }
                canvas.drawRect(paddingLeft, getHeight() - this.mTabStrip.mSelectedIndicatorHeight, paddingLeft2, getHeight(), this.mTabStrip.mSelectedIndicatorPaint);
            }
        }
    }

    private static ColorStateList createColorStateList(int i, int i2, int i3) {
        return new ColorStateList(new int[][]{new int[]{android.R.attr.state_selected, android.R.attr.state_enabled}, new int[]{-16842913, -16842910}, EMPTY_STATE_SET}, new int[]{i3, i2, i});
    }

    private int getDefaultHeight() {
        int size = this.mTabs.size();
        boolean z = false;
        for (int i = 0; i < size; i++) {
            Tab tab = this.mTabs.get(i);
            if (tab != null && tab.getIcon() != null && !TextUtils.isEmpty(tab.getText())) {
                z = true;
                break;
            }
        }
        return z ? 72 : 48;
    }

    private int getTabMinWidth() {
        int i = this.mRequestedTabMinWidth;
        if (i != -1) {
            return i;
        }
        return 0;
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup
    public FrameLayout.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return generateDefaultLayoutParams();
    }

    public static class TabLayoutOnPageChangeListener implements ViewPager.OnPageChangeListener {
        private int mPreviousScrollState;
        private int mScrollState;
        private final WeakReference<ColorTabLayout> mTabLayoutRef;

        public TabLayoutOnPageChangeListener(ColorTabLayout colorTabLayout) {
            this.mTabLayoutRef = new WeakReference<>(colorTabLayout);
        }

        @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
        public void onPageScrollStateChanged(int i) {
            this.mPreviousScrollState = this.mScrollState;
            this.mScrollState = i;
        }

        @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
        public void onPageScrolled(int i, float f, int i2) {
            ColorTabLayout colorTabLayout = this.mTabLayoutRef.get();
            if (colorTabLayout != null) {
                colorTabLayout.setScrollPosition(i, f, this.mScrollState != 2 || this.mPreviousScrollState == 1, this.mScrollState != 0);
            }
        }

        @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
        public void onPageSelected(int i) {
            ColorTabLayout colorTabLayout = this.mTabLayoutRef.get();
            if (colorTabLayout == null || colorTabLayout.getSelectedTabPosition() == i || i >= colorTabLayout.getTabCount()) {
                return;
            }
            int i2 = this.mScrollState;
            colorTabLayout.selectTab(colorTabLayout.getTabAt(i), i2 == 0 || (i2 == 2 && this.mPreviousScrollState == 0));
        }

        void reset() {
            this.mScrollState = 0;
            this.mPreviousScrollState = 0;
        }
    }

    public static class ViewPagerOnTabSelectedListener implements OnTabSelectedListener {
        private final ViewPager mViewPager;

        @Override // color.support.design.widget.ColorTabLayout.OnTabSelectedListener
        public void onTabReselected(Tab tab) {
        }

        @Override // color.support.design.widget.ColorTabLayout.OnTabSelectedListener
        public void onTabUnselected(Tab tab) {
        }

        public ViewPagerOnTabSelectedListener(ViewPager viewPager) {
            this.mViewPager = viewPager;
        }

        @Override // color.support.design.widget.ColorTabLayout.OnTabSelectedListener
        public void onTabSelected(Tab tab) {
            this.mViewPager.setCurrentItem(tab.getPosition(), false);
        }
    }

    private class PagerAdapterObserver extends DataSetObserver {
        PagerAdapterObserver() {
        }

        @Override // android.database.DataSetObserver
        public void onChanged() {
            ColorTabLayout.this.populateFromPagerAdapter();
        }

        @Override // android.database.DataSetObserver
        public void onInvalidated() {
            ColorTabLayout.this.populateFromPagerAdapter();
        }
    }

    private class AdapterChangeListener implements ViewPager.OnAdapterChangeListener {
        private boolean mAutoRefresh;

        AdapterChangeListener() {
        }

        void setAutoRefresh(boolean z) {
            this.mAutoRefresh = z;
        }

        @Override // androidx.viewpager.widget.ViewPager.OnAdapterChangeListener
        public void onAdapterChanged(@NonNull ViewPager viewPager, @Nullable PagerAdapter pagerAdapter, @Nullable PagerAdapter pagerAdapter2) {
            if (ColorTabLayout.this.mViewPager == viewPager) {
                ColorTabLayout.this.setPagerAdapter(pagerAdapter2, this.mAutoRefresh);
            }
        }
    }

    public void setIndicatorBackgroundHeight(int i) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return;
        }
        slidingTabStrip.mIndicatorBackgroundHeight = i;
    }

    public void setIndicatorBackgroundColor(int i) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return;
        }
        slidingTabStrip.mIndicatorBackgroundPaint.setColor(i);
    }

    public void setIndicatorBackgroundPaddingLeft(int i) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return;
        }
        slidingTabStrip.mIndicatorBackgroundPaddingLeft = i;
    }

    public void setIndicatorBackgroundPaddingRight(int i) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return;
        }
        slidingTabStrip.mIndicatorBackgroundPaddingRight = i;
    }

    public void setTabTextSize(float f) {
        if (this.mTabStrip != null) {
            if (isResizeText()) {
                this.mDefaultTabTextSize = f;
                this.mTabTextSize = f;
                return;
            }
            float f2 = this.mDefaultTabTextSize;
            if (f2 <= 0.0f) {
                this.mDefaultTabTextSize = f;
                this.mTabTextSize = f;
            } else if (f <= f2) {
                this.mTabTextSize = f;
            }
        }
    }

    @Deprecated
    public void setTabTextSize(float f, boolean z) {
        setTabTextSize(f);
    }

    public float getTabTextSize() {
        return this.mTabTextSize;
    }

    public int getIndicatorBackgroundHeight() {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return -1;
        }
        return slidingTabStrip.mIndicatorBackgroundHeight;
    }

    public void setIndicatorWidthRatio(float f) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return;
        }
        this.mDefaultIndicatoRatio = f;
        slidingTabStrip.mIndicatorWidthRatio = f;
    }

    public int getIndicatorBackgroundPaddingLeft() {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return -1;
        }
        return slidingTabStrip.mIndicatorBackgroundPaddingLeft;
    }

    public int getIndicatorBackgroundPaddingRight() {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return -1;
        }
        return slidingTabStrip.mIndicatorBackgroundPaddingRight;
    }

    public boolean isResizeText() {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return false;
        }
        return slidingTabStrip.mShouldResizeText;
    }

    public float getIndicatorWidthRatio() {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip == null) {
            return -1.0f;
        }
        return slidingTabStrip.mIndicatorWidthRatio;
    }

    public boolean enableTab(int i, boolean z) {
        Tab tabAt = getTabAt(i);
        if (tabAt == null || tabAt.mView == null) {
            return false;
        }
        tabAt.mView.setEnabled(z);
        return true;
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        this.mTabStrip.setSelectedIndicatorColor(z ? this.mSelectedIndicatorColor : getContext().getResources().getColor(R.color.colorTabIndicatorDisableColor));
        for (int i = 0; i < getTabCount(); i++) {
            enableTab(i, z);
        }
    }

    public void setIndicatorAnimTime(int i) {
        SlidingTabStrip slidingTabStrip = this.mTabStrip;
        if (slidingTabStrip != null) {
            slidingTabStrip.mIndicatorAnimTime = i;
        }
    }

    protected int getIndicatorAnimTime(int i, int i2) {
        return Math.min(300, (Math.abs(i - i2) * 50) + StackStateAnimator.ANIMATION_DURATION_CLOSE_REMOTE_INPUT);
    }
}
