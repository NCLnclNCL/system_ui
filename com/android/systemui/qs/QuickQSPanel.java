package com.android.systemui.qs;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.android.systemui.Dependency;
import com.android.systemui.DumpController;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.qs.customize.ColorQSCustomizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class QuickQSPanel extends QSPanel {
    public static final String NUM_QUICK_TILES = "sysui_qqs_count";
    private static final String TAG = "QuickQSPanel";
    private static int mDefaultMaxTiles;
    private boolean mDisabledByPolicy;
    protected QSPanel mFullPanel;
    private int mMaxTiles;
    private final TunerService.Tunable mNumTiles;

    @Override // com.android.systemui.qs.QSPanel
    protected void addDivider() {
    }

    @Override // android.view.View
    public void setPadding(int i, int i2, int i3, int i4) {
    }

    @Inject
    public QuickQSPanel(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, DumpController dumpController) {
        super(context, attributeSet, dumpController);
        this.mNumTiles = new TunerService.Tunable() { // from class: com.android.systemui.qs.QuickQSPanel.1
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public void onTuningChanged(String str, String str2) {
                QuickQSPanel quickQSPanel = QuickQSPanel.this;
                quickQSPanel.setMaxTiles(QuickQSPanel.getNumQuickTiles(quickQSPanel.mContext));
            }
        };
        if (this.mFooter != null) {
            removeView(this.mFooter.getView());
        }
        if (this.mTileLayout != null) {
            for (int i = 0; i < this.mRecords.size(); i++) {
                this.mTileLayout.removeTile(this.mRecords.get(i));
            }
            removeView((View) this.mTileLayout);
        }
        mDefaultMaxTiles = getResources().getInteger(R.integer.quick_qs_panel_max_columns);
        this.mTileLayout = new HeaderTileLayout(context);
        this.mTileLayout.setListening(this.mListening);
        addView((View) this.mTileLayout, 0);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            return;
        }
        super.setPadding(0, 0, 0, 0);
    }

    @Override // com.android.systemui.qs.QSPanel, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this.mNumTiles, NUM_QUICK_TILES);
    }

    @Override // com.android.systemui.qs.QSPanel, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this.mNumTiles);
    }

    public void setQSPanelAndHeader(QSPanel qSPanel, View view) {
        this.mFullPanel = qSPanel;
    }

    @Override // com.android.systemui.qs.QSPanel
    protected boolean shouldShowDetail() {
        return !this.mExpanded;
    }

    @Override // com.android.systemui.qs.QSPanel
    protected void drawTile(QSPanel.TileRecord tileRecord, QSTile.State state) {
        if (state instanceof QSTile.SignalState) {
            QSTile.SignalState signalState = new QSTile.SignalState();
            state.copyTo(signalState);
            signalState.activityIn = false;
            signalState.activityOut = false;
            state = signalState;
        }
        super.drawTile(tileRecord, state);
    }

    @Override // com.android.systemui.qs.QSPanel
    public void setHost(QSTileHost qSTileHost, ColorQSCustomizer colorQSCustomizer) {
        super.setHost(qSTileHost, colorQSCustomizer);
        setTiles(this.mHost.getTiles());
    }

    public void setMaxTiles(int i) {
        this.mMaxTiles = i;
        if (this.mHost != null) {
            setTiles(this.mHost.getTiles());
        }
    }

    @Override // com.android.systemui.qs.QSPanel, com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if ("qs_show_brightness".equals(str)) {
            super.onTuningChanged(str, "0");
        }
    }

    @Override // com.android.systemui.qs.QSPanel
    public void setTiles(Collection<QSTile> collection) {
        ArrayList arrayList = new ArrayList();
        Iterator<QSTile> it = collection.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next());
            if (arrayList.size() == this.mMaxTiles) {
                break;
            }
        }
        super.setTiles(arrayList, true);
    }

    public static int getNumQuickTiles(Context context) {
        return ((TunerService) Dependency.get(TunerService.class)).getValue(NUM_QUICK_TILES, mDefaultMaxTiles);
    }

    void setDisabledByPolicy(boolean z) {
        if (z != this.mDisabledByPolicy) {
            this.mDisabledByPolicy = z;
            setVisibility(z ? 8 : 0);
        }
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (this.mDisabledByPolicy) {
            if (getVisibility() == 8) {
                return;
            } else {
                i = 8;
            }
        }
        super.setVisibility(i);
    }

    private static class HeaderTileLayout extends TileLayout {
        private Rect mClippingBounds;
        private boolean mListening;

        public HeaderTileLayout(Context context) {
            super(context);
            this.mClippingBounds = new Rect();
            setClipChildren(false);
            setClipToPadding(false);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
            layoutParams.gravity = 1;
            setLayoutParams(layoutParams);
        }

        @Override // android.view.View
        protected void onConfigurationChanged(Configuration configuration) {
            super.onConfigurationChanged(configuration);
            updateResources();
        }

        @Override // android.view.View
        public void onFinishInflate() {
            updateResources();
        }

        private ViewGroup.LayoutParams generateTileLayoutParams() {
            return new ViewGroup.LayoutParams(this.mCellWidth, this.mCellHeight);
        }

        @Override // com.android.systemui.qs.TileLayout
        protected void addTileView(QSPanel.TileRecord tileRecord) {
            addView(tileRecord.tileView, getChildCount(), generateTileLayoutParams());
        }

        @Override // com.android.systemui.qs.TileLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mClippingBounds.set(0, 0, i3 - i, 10000);
                setClipBounds(this.mClippingBounds);
            }
            calculateColumns();
            int i5 = 0;
            while (i5 < this.mRecords.size()) {
                this.mRecords.get(i5).tileView.setVisibility(i5 < this.mColumns ? 0 : 8);
                i5++;
            }
            setAccessibilityOrder();
            layoutTileRecords(this.mColumns);
        }

        @Override // com.android.systemui.qs.TileLayout, com.android.systemui.qs.QSPanel.QSTileLayout
        public boolean updateResources() {
            this.mCellWidth = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_quick_tile_size);
            this.mCellHeight = this.mCellWidth;
            return false;
        }

        private boolean calculateColumns() {
            int i = this.mColumns;
            int size = this.mRecords.size();
            if (size == 0) {
                this.mColumns = 0;
                return true;
            }
            int measuredWidth = (getMeasuredWidth() - getPaddingStart()) - getPaddingEnd();
            int iMax = (measuredWidth - (this.mCellWidth * size)) / Math.max(1, size - 1);
            if (iMax > 0) {
                this.mCellMarginHorizontal = iMax;
                this.mColumns = size;
            } else {
                this.mColumns = this.mCellWidth == 0 ? 1 : Math.min(size, measuredWidth / this.mCellWidth);
                if (this.mColumns > 1) {
                    this.mCellMarginHorizontal = (measuredWidth - (this.mColumns * this.mCellWidth)) / (this.mColumns - 1);
                } else {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, QuickQSPanel.TAG, "mColumns: " + this.mColumns);
                }
            }
            return this.mColumns != i;
        }

        private void setAccessibilityOrder() {
            if (this.mRecords == null || this.mRecords.size() <= 0) {
                return;
            }
            View viewUpdateAccessibilityOrder = this;
            for (QSPanel.TileRecord tileRecord : this.mRecords) {
                if (tileRecord.tileView.getVisibility() != 8) {
                    viewUpdateAccessibilityOrder = tileRecord.tileView.updateAccessibilityOrder(viewUpdateAccessibilityOrder);
                }
            }
            this.mRecords.get(this.mRecords.size() - 1).tileView.setAccessibilityTraversalBefore(R.id.expand_indicator);
        }

        @Override // com.android.systemui.qs.TileLayout, android.view.View
        protected void onMeasure(int i, int i2) {
            for (QSPanel.TileRecord tileRecord : this.mRecords) {
                if (tileRecord.tileView.getVisibility() != 8) {
                    tileRecord.tileView.measure(exactly(this.mCellWidth), exactly(this.mCellHeight));
                }
            }
            int i3 = this.mCellHeight;
            if (i3 < 0) {
                i3 = 0;
            }
            setMeasuredDimension(View.MeasureSpec.getSize(i), i3);
        }

        @Override // com.android.systemui.qs.TileLayout, com.android.systemui.qs.QSPanel.QSTileLayout
        public int getNumVisibleTiles() {
            return this.mColumns;
        }

        @Override // com.android.systemui.qs.TileLayout
        protected int getColumnStart(int i) {
            return getPaddingStart() + (i * (this.mCellWidth + this.mCellMarginHorizontal));
        }
    }
}
