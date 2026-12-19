package com.android.systemui.qs;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.Property;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Scroller;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.android.systemui.R;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.qs.widget.ColorQSPageIndicator;
import java.util.ArrayList;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class PagedTileLayout extends ViewPager implements QSPanel.QSTileLayout {
    private static final long BOUNCE_ANIMATION_DURATION = 450;
    private static final float BOUNCE_ANIMATION_TENSION = 1.3f;
    private static final String CURRENT_PAGE = "current_page";
    private static final boolean DEBUG = false;
    private static final int REVEAL_SCROLL_DURATION_MILLIS = 750;
    private static final Interpolator SCROLL_CUBIC = new Interpolator() { // from class: com.android.systemui.qs.-$$Lambda$PagedTileLayout$fHkBmUM3ca-ZV4_eDd9ap-VT7Ho
        @Override // android.animation.TimeInterpolator
        public final float getInterpolation(float f) {
            return PagedTileLayout.lambda$static$0(f);
        }
    };
    private static final String TAG = "PagedTileLayout";
    private static final int TILE_ANIMATION_STAGGER_DELAY = 85;
    private final PagerAdapter mAdapter;
    private AnimatorSet mBounceAnimatorSet;
    private final Rect mClippingRect;
    private ColorQSPageIndicator mColorQSPageIndicator;
    private boolean mDistributeTiles;
    private int mHorizontalClipBound;
    private float mLastExpansion;
    private int mLastMaxHeight;
    private int mLayoutDirection;
    private int mLayoutOrientation;
    private boolean mListening;
    private final ViewPager.OnPageChangeListener mOnPageChangeListener;
    private PageIndicator mPageIndicator;
    private float mPageIndicatorPosition;
    private PageListener mPageListener;
    private int mPageToRestore;
    private final ArrayList<TilePage> mPages;
    private Scroller mScroller;
    private final ArrayList<QSPanel.TileRecord> mTiles;

    public interface PageListener {
        void onPageChanged(boolean z);
    }

    static /* synthetic */ float lambda$static$0(float f) {
        float f2 = f - 1.0f;
        return (f2 * f2 * f2) + 1.0f;
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public PagedTileLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTiles = new ArrayList<>();
        this.mPages = new ArrayList<>();
        this.mDistributeTiles = false;
        this.mPageToRestore = -1;
        this.mLastMaxHeight = -1;
        this.mOnPageChangeListener = new ViewPager.SimpleOnPageChangeListener() { // from class: com.android.systemui.qs.PagedTileLayout.2
            @Override // androidx.viewpager.widget.ViewPager.SimpleOnPageChangeListener, androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int i) {
                PagedTileLayout.this.updateSelected();
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    if (PagedTileLayout.this.mPageIndicator == null) {
                        return;
                    }
                } else {
                    PagedTileLayout.this.mColorQSPageIndicator.onPageSelected(i);
                }
                if (PagedTileLayout.this.mPageListener != null) {
                    PageListener pageListener = PagedTileLayout.this.mPageListener;
                    boolean z = false;
                    if (!PagedTileLayout.this.isLayoutRtl() ? i == 0 : i == PagedTileLayout.this.mPages.size() - 1) {
                        z = true;
                    }
                    pageListener.onPageChanged(z);
                }
            }

            @Override // androidx.viewpager.widget.ViewPager.SimpleOnPageChangeListener, androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int i, float f, int i2) {
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    if (PagedTileLayout.this.mPageIndicator == null) {
                        return;
                    }
                    PagedTileLayout.this.mPageIndicatorPosition = i + f;
                    PagedTileLayout.this.mPageIndicator.setLocation(PagedTileLayout.this.mPageIndicatorPosition);
                } else {
                    PagedTileLayout.this.mColorQSPageIndicator.onPageScrolled(i, f, i2);
                }
                if (PagedTileLayout.this.mPageListener != null) {
                    PageListener pageListener = PagedTileLayout.this.mPageListener;
                    boolean z = true;
                    if (i2 != 0 || (!PagedTileLayout.this.isLayoutRtl() ? i != 0 : i != PagedTileLayout.this.mPages.size() - 1)) {
                        z = false;
                    }
                    pageListener.onPageChanged(z);
                }
            }

            @Override // androidx.viewpager.widget.ViewPager.SimpleOnPageChangeListener, androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int i) {
                PagedTileLayout.this.mColorQSPageIndicator.onPageScrollStateChanged(i);
            }
        };
        this.mAdapter = new PagerAdapter() { // from class: com.android.systemui.qs.PagedTileLayout.3
            @Override // androidx.viewpager.widget.PagerAdapter
            public boolean isViewFromObject(View view, Object obj) {
                return view == obj;
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
                viewGroup.removeView((View) obj);
                PagedTileLayout.this.updateListening();
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public Object instantiateItem(ViewGroup viewGroup, int i) {
                if (PagedTileLayout.this.isLayoutRtl()) {
                    i = (PagedTileLayout.this.mPages.size() - 1) - i;
                }
                ViewGroup viewGroup2 = (ViewGroup) PagedTileLayout.this.mPages.get(i);
                if (viewGroup2.getParent() != null) {
                    viewGroup.removeView(viewGroup2);
                }
                viewGroup.addView(viewGroup2);
                PagedTileLayout.this.updateListening();
                return viewGroup2;
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public int getCount() {
                return PagedTileLayout.this.mPages.size();
            }
        };
        this.mScroller = new Scroller(context, SCROLL_CUBIC);
        setAdapter(this.mAdapter);
        setOnPageChangeListener(this.mOnPageChangeListener);
        setCurrentItem(0, false);
        this.mLayoutOrientation = getResources().getConfiguration().orientation;
        this.mLayoutDirection = getLayoutDirection();
        this.mClippingRect = new Rect();
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void saveInstanceState(Bundle bundle) {
        bundle.putInt(CURRENT_PAGE, getCurrentItem());
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void restoreInstanceState(Bundle bundle) {
        this.mPageToRestore = bundle.getInt(CURRENT_PAGE, -1);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.mLayoutOrientation != configuration.orientation) {
            this.mLayoutOrientation = configuration.orientation;
            setCurrentItem(0, false);
            this.mPageToRestore = 0;
        }
    }

    @Override // android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        if (this.mLayoutDirection != i) {
            this.mLayoutDirection = i;
            setAdapter(this.mAdapter);
            setCurrentItem(0, false);
            this.mPageToRestore = 0;
        }
    }

    @Override // androidx.viewpager.widget.ViewPager
    public void setCurrentItem(int i, boolean z) {
        if (isLayoutRtl()) {
            i = (this.mPages.size() - 1) - i;
        }
        super.setCurrentItem(i, z);
    }

    private int getCurrentPageNumber() {
        int currentItem = getCurrentItem();
        return this.mLayoutDirection == 1 ? (this.mPages.size() - 1) - currentItem : currentItem;
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void setListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mListening = z;
        updateListening();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateListening() {
        for (TilePage tilePage : this.mPages) {
            tilePage.setListening(tilePage.getParent() == null ? false : this.mListening);
        }
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.View
    public void computeScroll() {
        if (!this.mScroller.isFinished() && this.mScroller.computeScrollOffset()) {
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                beginFakeDrag();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "computeScroll beginFakeDrag");
            }
            fakeDragBy(getScrollX() - this.mScroller.getCurrX());
            postInvalidateOnAnimation();
            return;
        }
        if (isFakeDragging()) {
            endFakeDrag();
            this.mBounceAnimatorSet.start();
            setOffscreenPageLimit(1);
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            setOffscreenPageLimit(this.mPages.size() - 1);
        }
        super.computeScroll();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mPages.add((TilePage) LayoutInflater.from(getContext()).inflate(R.layout.qs_paged_page, (ViewGroup) this, false));
        this.mAdapter.notifyDataSetChanged();
    }

    public void setPageIndicator(PageIndicator pageIndicator) {
        this.mPageIndicator = pageIndicator;
        this.mPageIndicator.setNumPages(this.mPages.size());
        this.mPageIndicator.setLocation(this.mPageIndicatorPosition);
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public int getOffsetTop(QSPanel.TileRecord tileRecord) {
        ViewGroup viewGroup = (ViewGroup) tileRecord.tileView.getParent();
        if (viewGroup == null) {
            return 0;
        }
        return viewGroup.getTop() + getTop();
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void addTile(QSPanel.TileRecord tileRecord) {
        this.mTiles.add(tileRecord);
        this.mDistributeTiles = true;
        requestLayout();
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void removeTile(QSPanel.TileRecord tileRecord) {
        if (this.mTiles.remove(tileRecord)) {
            this.mDistributeTiles = true;
            requestLayout();
        }
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void setExpansion(float f) {
        this.mLastExpansion = f;
        updateSelected();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSelected() {
        float f = this.mLastExpansion;
        if (f <= 0.0f || f >= 1.0f) {
            boolean z = this.mLastExpansion == 1.0f;
            setImportantForAccessibility(4);
            int currentPageNumber = getCurrentPageNumber();
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                int i = 0;
                while (i < this.mPages.size()) {
                    this.mPages.get(i).setSelected(i == currentPageNumber ? z : false);
                    i++;
                }
            }
            setImportantForAccessibility(0);
        }
    }

    public void setPageListener(PageListener pageListener) {
        this.mPageListener = pageListener;
    }

    private void distributeTiles() {
        emptyAndInflateOrRemovePages();
        int iMaxTiles = this.mPages.get(0).maxTiles();
        int size = this.mTiles.size();
        int i = 0;
        for (int i2 = 0; i2 < size; i2++) {
            QSPanel.TileRecord tileRecord = this.mTiles.get(i2);
            if (this.mPages.get(i).mRecords.size() == iMaxTiles) {
                i++;
            }
            this.mPages.get(i).addTile(tileRecord);
        }
    }

    private void emptyAndInflateOrRemovePages() {
        int iMaxTiles;
        int size = this.mTiles.size();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            iMaxTiles = Math.max(size / this.mPages.get(0).maxTiles(), 1);
        } else {
            iMaxTiles = size / this.mPages.get(0).maxTiles();
        }
        int iMax = iMaxTiles + (size % this.mPages.get(0).maxTiles() == 0 ? 0 : 1);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            iMax = Math.max(iMax, 1);
        }
        int size2 = this.mPages.size();
        for (int i = 0; i < size2; i++) {
            this.mPages.get(i).removeAllViews();
        }
        if (size2 == iMax) {
            return;
        }
        while (this.mPages.size() < iMax) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "Adding page, mPages.size() = " + this.mPages.size() + " numPages = " + iMax + " nTiles = " + size);
            this.mPages.add((TilePage) LayoutInflater.from(getContext()).inflate(R.layout.qs_paged_page, (ViewGroup) this, false));
        }
        while (this.mPages.size() > iMax) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Removing page, mPages.size() = " + this.mPages.size() + " numPages = " + iMax + " nTiles = " + size);
            ArrayList<TilePage> arrayList = this.mPages;
            arrayList.remove(arrayList.size() - 1);
        }
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mPageIndicator.setNumPages(this.mPages.size());
        } else {
            this.mColorQSPageIndicator.setDotsCount(this.mPages.size());
        }
        setAdapter(this.mAdapter);
        this.mAdapter.notifyDataSetChanged();
        int i2 = this.mPageToRestore;
        if (i2 != -1) {
            setCurrentItem(i2, false);
            this.mPageToRestore = -1;
        }
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public boolean updateResources() {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            if (Util.isLandscape(this.mContext)) {
                setClipChildren(true);
                setClipToPadding(true);
            } else {
                setClipChildren(false);
                setClipToPadding(false);
            }
        }
        this.mHorizontalClipBound = getContext().getResources().getDimensionPixelSize(R.dimen.notification_side_paddings);
        setPadding(0, 0, 0, getContext().getResources().getDimensionPixelSize(R.dimen.qs_paged_tile_layout_padding_bottom));
        boolean zUpdateResources = false;
        for (int i = 0; i < this.mPages.size(); i++) {
            zUpdateResources |= this.mPages.get(i).updateResources();
        }
        if (zUpdateResources) {
            this.mDistributeTiles = true;
            requestLayout();
        }
        return zUpdateResources;
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            return;
        }
        Rect rect = this.mClippingRect;
        int i5 = this.mHorizontalClipBound;
        rect.set(i5, 0, (i3 - i) - i5, i4 - i2);
        setClipBounds(this.mClippingRect);
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.View
    protected void onMeasure(int i, int i2) {
        int size = this.mTiles.size();
        if (this.mDistributeTiles || this.mLastMaxHeight != View.MeasureSpec.getSize(i2)) {
            this.mLastMaxHeight = View.MeasureSpec.getSize(i2);
            if (this.mPages.get(0).updateMaxRows(i2, size) || this.mDistributeTiles) {
                this.mDistributeTiles = false;
                distributeTiles();
            }
            int i3 = this.mPages.get(0).mRows;
            for (int i4 = 0; i4 < this.mPages.size(); i4++) {
                this.mPages.get(i4).mRows = i3;
            }
        }
        super.onMeasure(i, i2);
        int childCount = getChildCount();
        int i5 = 0;
        for (int i6 = 0; i6 < childCount; i6++) {
            int measuredHeight = getChildAt(i6).getMeasuredHeight();
            if (measuredHeight > i5) {
                i5 = measuredHeight;
            }
        }
        setMeasuredDimension(getMeasuredWidth(), i5 + getPaddingBottom());
    }

    public int getColumnCount() {
        if (this.mPages.size() == 0) {
            return 0;
        }
        return this.mPages.get(0).mColumns;
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public int getNumVisibleTiles() {
        if (this.mPages.size() == 0) {
            return 0;
        }
        return this.mPages.get(getCurrentPageNumber()).mRecords.size();
    }

    public void startTileReveal(Set<String> set, final Runnable runnable) {
        if (set.isEmpty() || this.mPages.size() < 2 || getScrollX() != 0 || !beginFakeDrag()) {
            return;
        }
        int size = this.mPages.size() - 1;
        TilePage tilePage = this.mPages.get(size);
        ArrayList arrayList = new ArrayList();
        for (QSPanel.TileRecord tileRecord : tilePage.mRecords) {
            if (set.contains(tileRecord.tile.getTileSpec())) {
                arrayList.add(setupBounceAnimator(tileRecord.tileView, arrayList.size()));
            }
        }
        if (arrayList.isEmpty()) {
            endFakeDrag();
            return;
        }
        this.mBounceAnimatorSet = new AnimatorSet();
        this.mBounceAnimatorSet.playTogether(arrayList);
        this.mBounceAnimatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.PagedTileLayout.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                PagedTileLayout.this.mBounceAnimatorSet = null;
                runnable.run();
            }
        });
        setOffscreenPageLimit(size);
        int width = getWidth() * size;
        Scroller scroller = this.mScroller;
        int scrollX = getScrollX();
        int scrollY = getScrollY();
        if (isLayoutRtl()) {
            width = -width;
        }
        scroller.startScroll(scrollX, scrollY, width, 0, 750);
        postInvalidateOnAnimation();
    }

    private static Animator setupBounceAnimator(View view, int i) {
        view.setAlpha(0.0f);
        view.setScaleX(0.0f);
        view.setScaleY(0.0f);
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(view, PropertyValuesHolder.ofFloat((Property<?, Float>) View.ALPHA, 1.0f), PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_X, 1.0f), PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_Y, 1.0f));
        objectAnimatorOfPropertyValuesHolder.setDuration(BOUNCE_ANIMATION_DURATION);
        objectAnimatorOfPropertyValuesHolder.setStartDelay(i * 85);
        objectAnimatorOfPropertyValuesHolder.setInterpolator(new OvershootInterpolator(1.3f));
        return objectAnimatorOfPropertyValuesHolder;
    }

    public static class TilePage extends TileLayout {
        public TilePage(Context context, AttributeSet attributeSet) {
            super(context, attributeSet);
        }

        public boolean isFull() {
            return this.mRecords.size() >= maxTiles();
        }

        public int maxTiles() {
            return Math.max(this.mColumns * this.mRows, 1);
        }

        @Override // com.android.systemui.qs.TileLayout, com.android.systemui.qs.QSPanel.QSTileLayout
        public boolean updateResources() {
            int dimensionPixelSize = getContext().getResources().getDimensionPixelSize(R.dimen.notification_side_paddings);
            setPadding(dimensionPixelSize, 0, dimensionPixelSize, 0);
            return super.updateResources();
        }
    }

    public int getMaxNumInFirstPage() {
        if (this.mPages.size() == 0) {
            return 0;
        }
        return this.mPages.get(0).mRecords.size();
    }

    public void setColorPageIndicator(ColorQSPageIndicator colorQSPageIndicator) {
        this.mColorQSPageIndicator = colorQSPageIndicator;
        this.mColorQSPageIndicator.setDotsCount(this.mPages.size());
    }
}
