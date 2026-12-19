package com.android.systemui.qs;

import android.content.Context;
import android.content.res.TypedArray;
import android.database.DataSetObserver;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import com.android.systemui.R;
import com.coloros.systemui.common.CommonConst;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
public class PseudoGridView extends ViewGroup {
    private int mHorizontalSpacing;
    private int mNumColumns;
    private int mVerticalSpacing;

    public PseudoGridView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mNumColumns = 3;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.PseudoGridView);
        int indexCount = typedArrayObtainStyledAttributes.getIndexCount();
        for (int i = 0; i < indexCount; i++) {
            int index = typedArrayObtainStyledAttributes.getIndex(i);
            if (index == 1) {
                this.mNumColumns = typedArrayObtainStyledAttributes.getInt(index, 3);
            } else if (index == 2) {
                this.mVerticalSpacing = typedArrayObtainStyledAttributes.getDimensionPixelSize(index, 0);
            } else if (index == 0) {
                this.mHorizontalSpacing = typedArrayObtainStyledAttributes.getDimensionPixelSize(index, 0);
            }
        }
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        if (View.MeasureSpec.getMode(i) == 0) {
            throw new UnsupportedOperationException("Needs a maximum width");
        }
        int size = View.MeasureSpec.getSize(i);
        int i3 = this.mNumColumns;
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec((size - ((i3 - 1) * this.mHorizontalSpacing)) / i3, CommonConst.MATCH_OPPO_FREEZE_APP);
        int childCount = getChildCount();
        int i4 = this.mNumColumns;
        int i5 = ((childCount + i4) - 1) / i4;
        int i6 = 0;
        for (int i7 = 0; i7 < i5; i7++) {
            int i8 = this.mNumColumns;
            int i9 = i7 * i8;
            int iMin = Math.min(i8 + i9, childCount);
            int iMax = 0;
            for (int i10 = i9; i10 < iMin; i10++) {
                View childAt = getChildAt(i10);
                childAt.measure(iMakeMeasureSpec, 0);
                iMax = Math.max(iMax, childAt.getMeasuredHeight());
            }
            int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(iMax, CommonConst.MATCH_OPPO_FREEZE_APP);
            while (i9 < iMin) {
                View childAt2 = getChildAt(i9);
                if (childAt2.getMeasuredHeight() != iMax) {
                    childAt2.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
                }
                i9++;
            }
            i6 += iMax;
            if (i7 > 0) {
                i6 += this.mVerticalSpacing;
            }
        }
        setMeasuredDimension(size, resolveSizeAndState(i6, i2, 0));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        boolean zIsLayoutRtl = isLayoutRtl();
        int childCount = getChildCount();
        int i5 = this.mNumColumns;
        int i6 = ((childCount + i5) - 1) / i5;
        int i7 = 0;
        for (int i8 = 0; i8 < i6; i8++) {
            int width = zIsLayoutRtl ? getWidth() : 0;
            int i9 = this.mNumColumns;
            int i10 = i8 * i9;
            int iMin = Math.min(i9 + i10, childCount);
            int i11 = width;
            int iMax = 0;
            while (i10 < iMin) {
                View childAt = getChildAt(i10);
                int measuredWidth = childAt.getMeasuredWidth();
                int measuredHeight = childAt.getMeasuredHeight();
                if (zIsLayoutRtl) {
                    i11 -= measuredWidth;
                }
                childAt.layout(i11, i7, i11 + measuredWidth, i7 + measuredHeight);
                iMax = Math.max(iMax, measuredHeight);
                if (zIsLayoutRtl) {
                    i11 -= this.mHorizontalSpacing;
                } else {
                    i11 += measuredWidth + this.mHorizontalSpacing;
                }
                i10++;
            }
            i7 += iMax;
            if (i8 > 0) {
                i7 += this.mVerticalSpacing;
            }
        }
    }

    public static class ViewGroupAdapterBridge extends DataSetObserver {
        private final BaseAdapter mAdapter;
        private boolean mReleased = false;
        private final WeakReference<ViewGroup> mViewGroup;

        public static void link(ViewGroup viewGroup, BaseAdapter baseAdapter) {
            new ViewGroupAdapterBridge(viewGroup, baseAdapter);
        }

        private ViewGroupAdapterBridge(ViewGroup viewGroup, BaseAdapter baseAdapter) {
            this.mViewGroup = new WeakReference<>(viewGroup);
            this.mAdapter = baseAdapter;
            this.mAdapter.registerDataSetObserver(this);
            refresh();
        }

        private void refresh() {
            if (this.mReleased) {
                return;
            }
            ViewGroup viewGroup = this.mViewGroup.get();
            if (viewGroup == null) {
                release();
                return;
            }
            int childCount = viewGroup.getChildCount();
            int count = this.mAdapter.getCount();
            int iMax = Math.max(childCount, count);
            int i = 0;
            while (i < iMax) {
                if (i < count) {
                    View childAt = i < childCount ? viewGroup.getChildAt(i) : null;
                    View view = this.mAdapter.getView(i, childAt, viewGroup);
                    if (childAt == null) {
                        viewGroup.addView(view);
                    } else if (childAt != view) {
                        viewGroup.removeViewAt(i);
                        viewGroup.addView(view, i);
                    }
                } else {
                    viewGroup.removeViewAt(viewGroup.getChildCount() - 1);
                }
                i++;
            }
        }

        @Override // android.database.DataSetObserver
        public void onChanged() {
            refresh();
        }

        @Override // android.database.DataSetObserver
        public void onInvalidated() {
            release();
        }

        private void release() {
            if (this.mReleased) {
                return;
            }
            this.mReleased = true;
            this.mAdapter.unregisterDataSetObserver(this);
        }
    }
}
