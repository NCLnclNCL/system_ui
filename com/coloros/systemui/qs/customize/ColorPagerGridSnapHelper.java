package com.coloros.systemui.qs.customize;

import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ColorPagerGridSnapHelper extends SnapHelper {
    private int mFlingThreshold = 1000;
    private RecyclerView mRecyclerView;

    @Override // androidx.recyclerview.widget.SnapHelper
    public void attachToRecyclerView(@Nullable RecyclerView recyclerView) throws IllegalStateException {
        super.attachToRecyclerView(recyclerView);
        this.mRecyclerView = recyclerView;
    }

    @Override // androidx.recyclerview.widget.SnapHelper
    @Nullable
    public int[] calculateDistanceToFinalSnap(@NonNull RecyclerView.LayoutManager layoutManager, @NonNull View view) {
        return layoutManager instanceof ColorPagerGridLayoutManager ? ((ColorPagerGridLayoutManager) layoutManager).getSnapOffset(layoutManager.getPosition(view)) : new int[2];
    }

    @Override // androidx.recyclerview.widget.SnapHelper
    @Nullable
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {
        if (layoutManager instanceof ColorPagerGridLayoutManager) {
            return ((ColorPagerGridLayoutManager) layoutManager).findSnapView();
        }
        return null;
    }

    @Override // androidx.recyclerview.widget.SnapHelper
    public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int i, int i2) {
        if (layoutManager instanceof ColorPagerGridLayoutManager) {
            ColorPagerGridLayoutManager colorPagerGridLayoutManager = (ColorPagerGridLayoutManager) layoutManager;
            if (colorPagerGridLayoutManager.isShouldReverseLayout()) {
                i = -i;
            }
            if (colorPagerGridLayoutManager.canScrollHorizontally()) {
                int i3 = this.mFlingThreshold;
                if (i > i3) {
                    return colorPagerGridLayoutManager.findNextPageFirstPos();
                }
                if (i < (-i3)) {
                    return colorPagerGridLayoutManager.findPrePageFirstPos();
                }
            } else if (colorPagerGridLayoutManager.canScrollVertically()) {
                int i4 = this.mFlingThreshold;
                if (i2 > i4) {
                    return colorPagerGridLayoutManager.findNextPageFirstPos();
                }
                if (i2 < (-i4)) {
                    return colorPagerGridLayoutManager.findPrePageFirstPos();
                }
            }
        }
        return -1;
    }

    @Override // androidx.recyclerview.widget.SnapHelper, androidx.recyclerview.widget.RecyclerView.OnFlingListener
    public boolean onFling(int i, int i2) {
        RecyclerView.LayoutManager layoutManager = this.mRecyclerView.getLayoutManager();
        if (layoutManager == null || this.mRecyclerView.getAdapter() == null) {
            return false;
        }
        int i3 = this.mFlingThreshold;
        return (Math.abs(i2) > i3 || Math.abs(i) > i3) && snapFromFling(layoutManager, i, i2);
    }

    private boolean snapFromFling(@NonNull RecyclerView.LayoutManager layoutManager, int i, int i2) {
        LinearSmoothScroller linearSmoothScrollerCreateScroller;
        int iFindTargetSnapPosition;
        if (!(layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) || (linearSmoothScrollerCreateScroller = createScroller(layoutManager)) == null || (iFindTargetSnapPosition = findTargetSnapPosition(layoutManager, i, i2)) == -1) {
            return false;
        }
        linearSmoothScrollerCreateScroller.setTargetPosition(iFindTargetSnapPosition);
        layoutManager.startSmoothScroll(linearSmoothScrollerCreateScroller);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.recyclerview.widget.SnapHelper
    public LinearSmoothScroller createScroller(RecyclerView.LayoutManager layoutManager) {
        if (layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider) {
            return new ColorPagerGridSmoothScroller(this.mRecyclerView);
        }
        return null;
    }

    public void setFlingThreshold(int i) {
        this.mFlingThreshold = i;
    }
}
