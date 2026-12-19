package com.coloros.systemui.qs.customize;

import android.annotation.SuppressLint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorPagerGridLayoutManager extends RecyclerView.LayoutManager implements RecyclerView.SmoothScroller.ScrollVectorProvider {
    public static final int HORIZONTAL = 1;
    private static final int LAYOUT_MODEL_HEIGHT_COLUMN = 0;
    private static final int LAYOUT_MODEL_ROW_COLUMN = 1;
    private static final String TAG = "ColorPagerGridLayoutManager";
    public static final int VERTICAL = 0;
    private boolean mAllowContinuousScroll;
    private Callback mCallback;
    private boolean mChangeSelectInScrolling;
    private int mColumns;
    private int mHeightUsed;
    private final SparseArray<Rect> mItemFrames;
    private int mItemHeight;
    private int mItemWidth;
    private int mLastPageCount;
    private int mLastPageIndex;
    private int mLayoutModel;
    private int mMaxScrollX;
    private int mMaxScrollY;
    private int mOffsetX;
    private int mOffsetY;
    private int mOnePageSize;

    @OrientationType
    private int mOrientation;
    private boolean mPageCountChanged;
    private boolean mReInit;
    private RecyclerView mRecyclerView;
    private boolean mReverseLayout;
    private int mRows;
    private int mScrollState;
    private boolean mShouldReverseLayout;
    private int mWidthUsed;

    public interface Callback {
        default void onLayoutComplete(RecyclerView recyclerView, int i, int i2, int i3, int i4) {
        }

        default void onPageScrollStateChanged(int i) {
        }

        default void onPageScrolled(int i, float f, int i2) {
        }

        default void onPageSelect(int i, int i2) {
        }

        default void onPageSizeChanged(int i) {
        }
    }

    public @interface OrientationType {
    }

    private ColorPagerGridLayoutManager(@NonNull Builder builder) {
        this.mItemFrames = new SparseArray<>();
        this.mOffsetX = 0;
        this.mOffsetY = 0;
        this.mItemWidth = 0;
        this.mItemHeight = 0;
        this.mWidthUsed = 0;
        this.mHeightUsed = 0;
        this.mScrollState = 0;
        this.mAllowContinuousScroll = true;
        this.mReverseLayout = false;
        this.mChangeSelectInScrolling = true;
        this.mLastPageCount = -1;
        this.mLastPageIndex = -1;
        this.mCallback = null;
        this.mLayoutModel = 0;
        this.mReInit = true;
        this.mPageCountChanged = false;
        this.mOrientation = builder.mOrientation;
        this.mReverseLayout = builder.mReverseLayout;
        if (builder.mItemHeight != 0) {
            updateItemHeightAndColumn(builder.mItemHeight, builder.mColumns);
        } else {
            updateRowAndColumn(builder.mRows, builder.mColumns);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onAttachedToWindow(RecyclerView recyclerView) {
        super.onAttachedToWindow(recyclerView);
        this.mRecyclerView = recyclerView;
    }

    private void resolveShouldLayoutReverse() {
        if (this.mOrientation == 0 || !isLayoutRTL()) {
            this.mShouldReverseLayout = this.mReverseLayout;
        } else {
            this.mShouldReverseLayout = !this.mReverseLayout;
        }
    }

    protected boolean isLayoutRTL() {
        return getLayoutDirection() == 1;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        resolveShouldLayoutReverse();
        if (state.isPreLayout()) {
            return;
        }
        init();
        if (getItemCount() == 0 || getUsableWidth() <= 0 || getUsableHeight() <= 0 || this.mOnePageSize <= 0) {
            removeAndRecycleAllViews(recycler);
            setPageCount(0);
            setPageIndex(0, false);
            return;
        }
        setPageCount(getTotalPageCount());
        setPageIndex(getPageIndexByOffset(), false);
        int itemCount = getItemCount() / this.mOnePageSize;
        if (getItemCount() % this.mOnePageSize != 0) {
            itemCount++;
        }
        if (canScrollHorizontally()) {
            this.mMaxScrollX = (itemCount - 1) * getUsableWidthWithGap();
            this.mMaxScrollY = 0;
            int i = this.mOffsetX;
            int i2 = this.mMaxScrollX;
            if (i > i2) {
                this.mOffsetX = i2;
            }
        } else {
            this.mMaxScrollX = 0;
            this.mMaxScrollY = (itemCount - 1) * getUsableHeightWithGap();
            int i3 = this.mOffsetY;
            int i4 = this.mMaxScrollY;
            if (i3 > i4) {
                this.mOffsetY = i4;
            }
        }
        this.mWidthUsed = getUsableWidth() - this.mItemWidth;
        this.mHeightUsed = getUsableHeight() - this.mItemHeight;
        for (int i5 = 0; i5 < this.mOnePageSize * 2; i5++) {
            getItemFrameByPosition(i5);
        }
        recycleAndFillItems(recycler, state, true);
    }

    private void init() {
        if (this.mReInit) {
            this.mReInit = false;
            if (this.mLayoutModel == 0) {
                this.mRows = Math.max(1, getUsableHeight() / this.mItemHeight);
            } else {
                this.mItemHeight = getUsableHeight() / this.mRows;
            }
            int usableWidth = getUsableWidth();
            int i = this.mColumns;
            this.mItemWidth = usableWidth / i;
            this.mOnePageSize = this.mRows * i;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onLayoutCompleted(RecyclerView.State state) {
        super.onLayoutCompleted(state);
        if (this.mOnePageSize <= 0 || state.isPreLayout()) {
            return;
        }
        setPageCount(getTotalPageCount());
        setPageIndex(getPageIndexByOffset(), false);
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onLayoutComplete(this.mRecyclerView, this.mRows, this.mColumns, this.mItemWidth, this.mItemHeight);
        }
    }

    @SuppressLint({"CheckResult"})
    private void recycleAndFillItems(RecyclerView.Recycler recycler, RecyclerView.State state, boolean z) {
        if (state.isPreLayout()) {
            return;
        }
        Rect rect = new Rect(0, 0, this.mMaxScrollX + getUsableWidthWithGap(), this.mMaxScrollY + getUsableHeightWithGap());
        int itemCount = getItemCount();
        detachAndScrapAttachedViews(recycler);
        if (z) {
            for (int i = 0; i < itemCount; i++) {
                addOrRemove(recycler, rect, i);
            }
        } else {
            for (int i2 = itemCount - 1; i2 >= 0; i2--) {
                addOrRemove(recycler, rect, i2);
            }
        }
    }

    private void addOrRemove(RecyclerView.Recycler recycler, Rect rect, int i) {
        int usableWidthWithGap;
        int usableWidthWithGap2;
        View viewForPosition = recycler.getViewForPosition(i);
        Rect itemFrameByPosition = getItemFrameByPosition(i);
        if (!Rect.intersects(rect, itemFrameByPosition)) {
            removeAndRecycleView(viewForPosition, recycler);
            return;
        }
        addView(viewForPosition);
        measureChildWithMargins(viewForPosition, this.mWidthUsed, this.mHeightUsed);
        RecyclerView.LayoutParams layoutParams = (RecyclerView.LayoutParams) viewForPosition.getLayoutParams();
        int marginStart = (itemFrameByPosition.left - this.mOffsetX) + layoutParams.getMarginStart() + getPaddingStart();
        int paddingTop = (itemFrameByPosition.top - this.mOffsetY) + layoutParams.topMargin + getPaddingTop();
        int marginEnd = ((itemFrameByPosition.right - this.mOffsetX) - layoutParams.getMarginEnd()) + getPaddingStart();
        int paddingTop2 = ((itemFrameByPosition.bottom - this.mOffsetY) - layoutParams.bottomMargin) + getPaddingTop();
        if (this.mShouldReverseLayout) {
            usableWidthWithGap = getUsableWidthWithGap() - marginEnd;
            usableWidthWithGap2 = getUsableWidthWithGap() - marginStart;
        } else {
            usableWidthWithGap = marginStart;
            usableWidthWithGap2 = marginEnd;
        }
        layoutDecorated(viewForPosition, usableWidthWithGap, paddingTop, usableWidthWithGap2, paddingTop2);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public int scrollHorizontallyBy(int i, RecyclerView.Recycler recycler, RecyclerView.State state) {
        int i2 = this.mShouldReverseLayout ? -i : i;
        int i3 = this.mOffsetX;
        int i4 = i3 + i2;
        int i5 = this.mMaxScrollX;
        if (i4 > i5) {
            i2 = i5 - i3;
        } else if (i4 < 0) {
            i2 = 0 - i3;
        }
        this.mOffsetX += i2;
        int pageIndexByOffset = getPageIndexByOffset();
        if (this.mCallback != null) {
            float usableWidthWithGap = (this.mOffsetX % getUsableWidthWithGap()) / getUsableWidthWithGap();
            this.mCallback.onPageScrolled(((double) usableWidthWithGap) > 0.5d ? pageIndexByOffset - 1 : pageIndexByOffset, usableWidthWithGap, (int) (getUsableWidthWithGap() * usableWidthWithGap));
        }
        if (this.mScrollState == 2) {
            setPageIndex(pageIndexByOffset, true);
        }
        offsetChildrenHorizontal(-i2);
        if (i2 > 0 && !this.mShouldReverseLayout) {
            recycleAndFillItems(recycler, state, true);
        } else {
            recycleAndFillItems(recycler, state, false);
        }
        return i;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public int scrollVerticallyBy(int i, RecyclerView.Recycler recycler, RecyclerView.State state) {
        int i2 = this.mOffsetY;
        int i3 = i2 + i;
        int i4 = this.mMaxScrollY;
        if (i3 > i4) {
            i = i4 - i2;
        } else if (i3 < 0) {
            i = 0 - i2;
        }
        this.mOffsetY += i;
        int pageIndexByOffset = getPageIndexByOffset();
        if (this.mCallback != null) {
            float usableHeightWithGap = (this.mOffsetY % getUsableHeightWithGap()) / getUsableHeightWithGap();
            this.mCallback.onPageScrolled(((double) usableHeightWithGap) > 0.5d ? pageIndexByOffset - 1 : pageIndexByOffset, usableHeightWithGap, (int) (getUsableHeightWithGap() * usableHeightWithGap));
        }
        setPageIndex(pageIndexByOffset, true);
        offsetChildrenVertical(-i);
        if (i > 0) {
            recycleAndFillItems(recycler, state, true);
        } else {
            recycleAndFillItems(recycler, state, false);
        }
        return i;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onScrollStateChanged(int i) {
        this.mScrollState = i;
        super.onScrollStateChanged(i);
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onPageScrollStateChanged(i);
        }
        if (i == 0) {
            setPageIndex(getPageIndexByOffset(), false);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
        return new RecyclerView.LayoutParams(-2, -2);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onMeasure(@NonNull RecyclerView.Recycler recycler, @NonNull RecyclerView.State state, int i, int i2) {
        super.onMeasure(recycler, state, i, i2);
        int size = View.MeasureSpec.getSize(i);
        int mode = View.MeasureSpec.getMode(i);
        int size2 = View.MeasureSpec.getSize(i2);
        int mode2 = View.MeasureSpec.getMode(i2);
        if (mode != 1073741824 && size > 0) {
            mode = 1073741824;
        }
        if (mode2 != 1073741824 && size2 > 0) {
            mode2 = 1073741824;
        }
        setMeasuredDimension(View.MeasureSpec.makeMeasureSpec(size, mode), View.MeasureSpec.makeMeasureSpec(size2, mode2));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.SmoothScroller.ScrollVectorProvider
    public PointF computeScrollVectorForPosition(int i) {
        if (getChildCount() == 0) {
            return null;
        }
        View childAt = getChildAt(0);
        if (childAt == null) {
            return null;
        }
        int i2 = (i < getPosition(childAt)) != this.mShouldReverseLayout ? -1 : 1;
        if (this.mOrientation == 1) {
            return new PointF(i2, 0.0f);
        }
        return new PointF(0.0f, i2);
    }

    private void resetState() {
        this.mItemFrames.clear();
        this.mOffsetX = 0;
        this.mOffsetY = 0;
        this.mScrollState = 0;
    }

    private Rect getItemFrameByPosition(int i) {
        int usableWidthWithGap;
        Rect rect = this.mItemFrames.get(i);
        if (rect == null) {
            rect = new Rect();
            int i2 = i / this.mOnePageSize;
            int usableHeightWithGap = 0;
            if (canScrollHorizontally()) {
                usableWidthWithGap = (getUsableWidthWithGap() * i2) + 0;
            } else {
                usableHeightWithGap = (getUsableHeightWithGap() * i2) + 0;
                usableWidthWithGap = 0;
            }
            int i3 = i % this.mOnePageSize;
            int i4 = this.mColumns;
            int i5 = i3 / i4;
            int i6 = i3 - (i4 * i5);
            int i7 = this.mItemWidth;
            int i8 = usableWidthWithGap + (i6 * i7);
            int i9 = this.mItemHeight;
            int i10 = usableHeightWithGap + (i5 * i9);
            rect.left = i8;
            rect.top = i10;
            rect.right = i8 + i7;
            rect.bottom = i10 + i9;
            this.mItemFrames.put(i, rect);
        }
        return rect;
    }

    private int getUsableWidth() {
        return (getWidth() - getPaddingStart()) - getPaddingEnd();
    }

    private int getUsableHeight() {
        return (getHeight() - getPaddingTop()) - getPaddingBottom();
    }

    private int getUsableWidthWithGap() {
        RecyclerView recyclerView = this.mRecyclerView;
        if (recyclerView != null && !recyclerView.getClipToPadding()) {
            return getWidth();
        }
        return getUsableWidth();
    }

    private int getUsableHeightWithGap() {
        RecyclerView recyclerView = this.mRecyclerView;
        if (recyclerView != null && !recyclerView.getClipToPadding()) {
            return getHeight();
        }
        return getUsableHeight();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public boolean canScrollHorizontally() {
        return this.mOrientation == 1;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public boolean canScrollVertically() {
        return this.mOrientation == 0;
    }

    int findNextPageFirstPos() {
        int totalPageCount = this.mLastPageIndex + 1;
        if (totalPageCount >= getTotalPageCount()) {
            totalPageCount = getTotalPageCount() - 1;
        }
        return totalPageCount * this.mOnePageSize;
    }

    int findPrePageFirstPos() {
        int i = this.mLastPageIndex - 1;
        if (i < 0) {
            i = 0;
        }
        return i * this.mOnePageSize;
    }

    int[] getSnapOffset(int i) {
        int i2;
        int i3;
        int[] iArr = new int[2];
        int[] pageLeftTopByPosition = getPageLeftTopByPosition(i);
        if (this.mShouldReverseLayout) {
            i2 = this.mOffsetX;
            i3 = pageLeftTopByPosition[0];
        } else {
            i2 = pageLeftTopByPosition[0];
            i3 = this.mOffsetX;
        }
        iArr[0] = i2 - i3;
        iArr[1] = pageLeftTopByPosition[1] - this.mOffsetY;
        return iArr;
    }

    private int[] getPageLeftTopByPosition(int i) {
        int[] iArr = new int[2];
        int pageIndexByPos = getPageIndexByPos(i);
        if (canScrollHorizontally()) {
            iArr[0] = pageIndexByPos * getUsableWidthWithGap();
            iArr[1] = 0;
        } else {
            iArr[0] = 0;
            iArr[1] = pageIndexByPos * getUsableHeightWithGap();
        }
        return iArr;
    }

    public View findSnapView() {
        if (getFocusedChild() != null) {
            return getFocusedChild();
        }
        if (getChildCount() <= 0) {
            return null;
        }
        int pageIndexByOffset = getPageIndexByOffset() * this.mOnePageSize;
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt != null && getPosition(childAt) == pageIndexByOffset) {
                return getChildAt(i);
            }
        }
        return getChildAt(0);
    }

    private void setPageCount(int i) {
        if (i >= 0) {
            if (i != this.mLastPageCount) {
                this.mPageCountChanged = true;
                Callback callback = this.mCallback;
                if (callback != null) {
                    callback.onPageSizeChanged(i);
                }
            }
            this.mLastPageCount = i;
        }
    }

    private void setPageIndex(int i, boolean z) {
        Callback callback;
        if (i != this.mLastPageIndex || this.mPageCountChanged) {
            this.mPageCountChanged = false;
            if (isAllowContinuousScroll() || !z) {
                this.mLastPageIndex = i;
            }
            if ((!z || this.mChangeSelectInScrolling) && i >= 0 && (callback = this.mCallback) != null) {
                callback.onPageSelect(i, this.mScrollState);
            }
        }
    }

    public boolean isShouldReverseLayout() {
        return this.mShouldReverseLayout;
    }

    public void setChangeSelectInScrolling(boolean z) {
        this.mChangeSelectInScrolling = z;
    }

    @OrientationType
    public int setOrientationType(@OrientationType int i) {
        if (this.mOrientation == i || this.mScrollState != 0) {
            return this.mOrientation;
        }
        this.mOrientation = i;
        this.mItemFrames.clear();
        int i2 = this.mOffsetX;
        this.mOffsetX = (this.mOffsetY / getUsableHeight()) * getUsableWidth();
        this.mOffsetY = (i2 / getUsableWidth()) * getUsableHeight();
        int i3 = this.mMaxScrollX;
        this.mMaxScrollX = (this.mMaxScrollY / getUsableHeight()) * getUsableWidth();
        this.mMaxScrollY = (i3 / getUsableWidth()) * getUsableHeight();
        return this.mOrientation;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void scrollToPosition(int i) {
        scrollToPage(getPageIndexByPos(i));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int i) {
        smoothScrollToPage(getPageIndexByPos(i));
    }

    public void smoothPrePage() {
        smoothScrollToPage(getPageIndexByOffset() - 1);
    }

    public void smoothNextPage() {
        smoothScrollToPage(getPageIndexByOffset() + 1);
    }

    public void smoothScrollToPage(int i) {
        if (i < 0 || i >= this.mLastPageCount) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "qs", "pageIndex is outOfIndex, must in [0, " + this.mLastPageCount + ").");
            return;
        }
        if (this.mRecyclerView == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "qs", "RecyclerView Not Found!");
            return;
        }
        int pageIndexByOffset = getPageIndexByOffset();
        if (Math.abs(i - pageIndexByOffset) > 3) {
            if (i > pageIndexByOffset) {
                scrollToPage(i - 3);
            } else if (i < pageIndexByOffset) {
                scrollToPage(i + 3);
            }
        }
        ColorPagerGridSmoothScroller colorPagerGridSmoothScroller = new ColorPagerGridSmoothScroller(this.mRecyclerView);
        colorPagerGridSmoothScroller.setTargetPosition(i * this.mOnePageSize);
        startSmoothScroll(colorPagerGridSmoothScroller);
    }

    public void prePage() {
        scrollToPage(getPageIndexByOffset() - 1);
    }

    public void nextPage() {
        scrollToPage(getPageIndexByOffset() + 1);
    }

    public void scrollToPage(int i) {
        int usableWidth;
        int usableHeight;
        if (i < 0 || i >= this.mLastPageCount) {
            Log.e(TAG, "pageIndex = " + i + " is out of bounds, mast in [0, " + this.mLastPageCount + NavigationBarInflaterView.KEY_CODE_END);
            return;
        }
        if (this.mRecyclerView == null) {
            Log.e(TAG, "RecyclerView Not Found!");
            return;
        }
        if (canScrollVertically()) {
            usableHeight = (getUsableHeight() * i) - this.mOffsetY;
            usableWidth = 0;
        } else {
            if (this.mShouldReverseLayout) {
                usableWidth = (getUsableWidth() * i) + this.mOffsetX;
            } else {
                usableWidth = (getUsableWidth() * i) - this.mOffsetX;
            }
            usableHeight = 0;
        }
        this.mRecyclerView.scrollBy(usableWidth, usableHeight);
        setPageIndex(i, false);
    }

    public boolean isAllowContinuousScroll() {
        return this.mAllowContinuousScroll;
    }

    public void setAllowContinuousScroll(boolean z) {
        this.mAllowContinuousScroll = z;
    }

    public int getTotalPageCount() {
        if (getItemCount() <= 0) {
            return 0;
        }
        int itemCount = getItemCount() / this.mOnePageSize;
        return getItemCount() % this.mOnePageSize != 0 ? itemCount + 1 : itemCount;
    }

    public int getOnePageSize() {
        return this.mOnePageSize;
    }

    public int getPageIndexByPos(int i) {
        return i / this.mOnePageSize;
    }

    public int getPageIndexByOffset() {
        int i;
        if (canScrollVertically()) {
            int usableHeightWithGap = getUsableHeightWithGap();
            int i2 = this.mOffsetY;
            if (i2 <= 0 || usableHeightWithGap <= 0) {
                return 0;
            }
            i = i2 / usableHeightWithGap;
            if (i2 % usableHeightWithGap <= usableHeightWithGap / 2) {
                return i;
            }
        } else {
            int usableWidthWithGap = getUsableWidthWithGap();
            int i3 = this.mOffsetX;
            if (i3 <= 0 || usableWidthWithGap <= 0) {
                return 0;
            }
            i = i3 / usableWidthWithGap;
            if (i3 % usableWidthWithGap <= usableWidthWithGap / 2) {
                return i;
            }
        }
        return i + 1;
    }

    public int getCurrentPageLastPos() {
        int pageIndexByOffset = getPageIndexByOffset();
        if (pageIndexByOffset < getTotalPageCount() - 1 || getItemCount() % this.mOnePageSize == 0) {
            return ((pageIndexByOffset + 1) * this.mOnePageSize) - 1;
        }
        return getItemCount() - 1;
    }

    public boolean isCurrentPageFull() {
        return (getCurrentPageLastPos() + 1) % this.mOnePageSize == 0;
    }

    public void updateRowAndColumn(int i, int i2) {
        this.mLayoutModel = 1;
        this.mRows = i;
        this.mColumns = i2;
        this.mItemHeight = 0;
        this.mReInit = true;
        resetState();
        RecyclerView recyclerView = this.mRecyclerView;
        if (recyclerView != null) {
            recyclerView.requestLayout();
        }
    }

    public void updateItemHeightAndColumn(int i, int i2) {
        this.mLayoutModel = 0;
        this.mRows = 0;
        this.mColumns = i2;
        this.mItemHeight = i;
        this.mReInit = true;
        resetState();
        RecyclerView recyclerView = this.mRecyclerView;
        if (recyclerView != null) {
            recyclerView.requestLayout();
        }
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }

    public static class Builder {
        private int mItemHeight;
        private int mRows = 1;
        private int mColumns = 1;
        private int mOrientation = 1;
        private boolean mReverseLayout = false;

        Builder setRowsAndColumns(@IntRange(from = 1) int i, @IntRange(from = 1) int i2) {
            this.mRows = i;
            this.mColumns = i2;
            return this;
        }

        Builder setItemHeightAndColumn(@IntRange(from = 1) int i, @IntRange(from = 1) int i2) {
            this.mColumns = i2;
            this.mItemHeight = i;
            return this;
        }

        public Builder setOrientation(@OrientationType int i) {
            this.mOrientation = i;
            return this;
        }

        public Builder setReverseLayout(boolean z) {
            this.mReverseLayout = z;
            return this;
        }

        public ColorPagerGridLayoutManager build() {
            return new ColorPagerGridLayoutManager(this);
        }
    }
}
