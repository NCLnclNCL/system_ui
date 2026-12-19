package com.android.systemui.qs;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import com.android.systemui.R;
import com.coloros.systemui.common.CommonConst;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class TileLayout extends ViewGroup implements QSPanel.QSTileLayout {
    private static final String TAG = "TileLayout";
    private static final float TILE_ASPECT = 1.2f;
    protected int mCellHeight;
    protected int mCellMarginHorizontal;
    private int mCellMarginTop;
    protected int mCellMarginVertical;
    protected int mCellWidth;
    protected int mColumns;
    private boolean mListening;
    protected int mMaxAllowedRows;
    protected final ArrayList<QSPanel.TileRecord> mRecords;
    protected int mRows;
    protected int mSidePadding;

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public TileLayout(Context context) {
        this(context, null);
    }

    public TileLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mRows = 1;
        this.mRecords = new ArrayList<>();
        this.mMaxAllowedRows = 3;
        setFocusableInTouchMode(true);
        updateResources();
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public int getOffsetTop(QSPanel.TileRecord tileRecord) {
        return getTop();
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void setListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mListening = z;
        Iterator<QSPanel.TileRecord> it = this.mRecords.iterator();
        while (it.hasNext()) {
            it.next().tile.setListening(this, this.mListening);
        }
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void addTile(QSPanel.TileRecord tileRecord) {
        this.mRecords.add(tileRecord);
        tileRecord.tile.setListening(this, this.mListening);
        addTileView(tileRecord);
    }

    protected void addTileView(QSPanel.TileRecord tileRecord) {
        addView(tileRecord.tileView);
    }

    @Override // com.android.systemui.qs.QSPanel.QSTileLayout
    public void removeTile(QSPanel.TileRecord tileRecord) {
        this.mRecords.remove(tileRecord);
        tileRecord.tile.setListening(this, false);
        removeView(tileRecord.tileView);
    }

    @Override // android.view.ViewGroup
    public void removeAllViews() {
        Iterator<QSPanel.TileRecord> it = this.mRecords.iterator();
        while (it.hasNext()) {
            it.next().tile.setListening(this, false);
        }
        this.mRecords.clear();
        super.removeAllViews();
    }

    public boolean updateResources() {
        Resources resources = this.mContext.getResources();
        int iMax = Math.max(1, resources.getInteger(R.integer.quick_settings_num_columns));
        this.mCellHeight = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_tile_height);
        this.mCellMarginHorizontal = resources.getDimensionPixelSize(R.dimen.qs_tile_margin_horizontal);
        this.mCellMarginVertical = resources.getDimensionPixelSize(R.dimen.qs_tile_margin_vertical);
        this.mCellMarginTop = resources.getDimensionPixelSize(R.dimen.qs_tile_margin_top);
        this.mSidePadding = resources.getDimensionPixelOffset(R.dimen.qs_tile_layout_margin_side);
        this.mMaxAllowedRows = Math.max(1, getResources().getInteger(R.integer.quick_settings_max_rows));
        if (this.mColumns == iMax) {
            return false;
        }
        this.mColumns = iMax;
        requestLayout();
        return true;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int size = this.mRecords.size();
        int size2 = View.MeasureSpec.getSize(i);
        int paddingStart = (size2 - getPaddingStart()) - getPaddingEnd();
        if (View.MeasureSpec.getMode(i2) == 0) {
            int i3 = this.mColumns;
            this.mRows = ((size + i3) - 1) / i3;
        }
        int i4 = paddingStart - (this.mSidePadding * 2);
        int i5 = this.mCellMarginHorizontal;
        int i6 = this.mColumns;
        this.mCellWidth = (i4 - (i5 * i6)) / i6;
        View viewUpdateAccessibilityOrder = this;
        for (QSPanel.TileRecord tileRecord : this.mRecords) {
            if (tileRecord.tileView.getVisibility() != 8) {
                tileRecord.tileView.measure(exactly(this.mCellWidth), exactly(this.mCellHeight));
                viewUpdateAccessibilityOrder = tileRecord.tileView.updateAccessibilityOrder(viewUpdateAccessibilityOrder);
            }
        }
        int i7 = this.mCellHeight;
        int i8 = this.mCellMarginVertical;
        int i9 = this.mRows;
        int i10 = ((i7 + i8) * i9) + (i9 != 0 ? this.mCellMarginTop - i8 : 0);
        if (i10 < 0) {
            i10 = 0;
        }
        setMeasuredDimension(size2, i10);
    }

    public boolean updateMaxRows(int i, int i2) {
        int size = View.MeasureSpec.getSize(i) - this.mCellMarginTop;
        int i3 = this.mCellMarginVertical;
        int i4 = this.mRows;
        this.mRows = (size + i3) / (this.mCellHeight + i3);
        int i5 = this.mRows;
        int i6 = this.mMaxAllowedRows;
        if (i5 >= i6) {
            this.mRows = i6;
        } else if (i5 <= 1) {
            this.mRows = 1;
        }
        int i7 = this.mRows;
        int i8 = this.mColumns;
        if (i7 > ((i2 + i8) - 1) / i8) {
            this.mRows = ((i2 + i8) - 1) / i8;
        }
        return i4 != this.mRows;
    }

    protected static int exactly(int i) {
        return View.MeasureSpec.makeMeasureSpec(i, CommonConst.MATCH_OPPO_FREEZE_APP);
    }

    protected void layoutTileRecords(int i) {
        boolean z = getLayoutDirection() == 1;
        int iMin = Math.min(i, this.mRows * this.mColumns);
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        while (i2 < iMin) {
            if (i3 == this.mColumns) {
                i4++;
                i3 = 0;
            }
            QSPanel.TileRecord tileRecord = this.mRecords.get(i2);
            int rowTop = getRowTop(i4);
            int columnStart = getColumnStart(z ? (this.mColumns - i3) - 1 : i3);
            tileRecord.tileView.layout(columnStart, rowTop, this.mCellWidth + columnStart, tileRecord.tileView.getMeasuredHeight() + rowTop);
            i2++;
            i3++;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        layoutTileRecords(this.mRecords.size());
    }

    private int getRowTop(int i) {
        return (i * (this.mCellHeight + this.mCellMarginVertical)) + this.mCellMarginTop;
    }

    protected int getColumnStart(int i) {
        int paddingStart = getPaddingStart() + this.mSidePadding;
        int i2 = this.mCellMarginHorizontal;
        return paddingStart + (i2 / 2) + (i * (this.mCellWidth + i2));
    }

    public int getNumVisibleTiles() {
        return this.mRecords.size();
    }
}
