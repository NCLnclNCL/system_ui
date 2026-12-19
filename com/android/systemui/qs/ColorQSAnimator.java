package com.android.systemui.qs;

import android.util.Log;
import android.view.View;
import android.view.animation.OppoBezierInterpolator;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.plugins.qs.QSTileView;
import com.android.systemui.tuner.TunerService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSAnimator implements QSHost.Callback, PagedTileLayout.PageListener, TouchAnimator.Listener, View.OnLayoutChangeListener, View.OnAttachStateChangeListener, TunerService.Tunable {
    private static final String ALLOW_FANCY_ANIMATION = "sysui_qs_fancy_anim";
    private static final String MOVE_FULL_ROWS = "sysui_qs_move_whole_rows";
    private static final String TAG = "ColorQSAnimator";
    private static final int TILE_DIFF = 20;
    private boolean mAllowFancy;
    private TouchAnimator mFirstDisappearAnimator;
    private TouchAnimator mFirstPageAnimator;
    private TouchAnimator mFirstPageDelayedAnimator;
    private TouchAnimator mFirstRowAnimator;
    private boolean mFullRows;
    private QSTileHost mHost;
    private float mLastPosition;
    private TouchAnimator mNonfirstPageAnimator;
    private TouchAnimator mNonfirstPageDelayedAnimator;
    private TouchAnimator mNonfirstPageQuickPanelAnimator;
    private int mNumQuickTiles;
    private boolean mOnKeyguard;
    private PagedTileLayout mPagedLayout;
    private final QS mQs;
    private final QSPanel mQsPanel;
    private final QuickQSPanel mQuickQsPanel;
    private TouchAnimator mSecondDisappearAnimator;
    private TouchAnimator mSecondRowAnimator;
    private TouchAnimator mThirdRowAnimator;
    private TouchAnimator mTranslationXAnimator;
    private TouchAnimator mTranslationYAnimator;
    private final ArrayList<View> mAllViews = new ArrayList<>();
    private final ArrayList<View> mQuickQsViews = new ArrayList<>();
    private boolean mOnFirstPage = true;
    private int mFirstRowYDiff = 0;
    private final TouchAnimator.Listener mNonFirstPageListener = new TouchAnimator.ListenerAdapter() { // from class: com.android.systemui.qs.ColorQSAnimator.1
        @Override // com.android.systemui.qs.TouchAnimator.ListenerAdapter, com.android.systemui.qs.TouchAnimator.Listener
        public void onAnimationAtEnd() {
            ColorQSAnimator.this.mQuickQsPanel.setVisibility(4);
        }

        @Override // com.android.systemui.qs.TouchAnimator.ListenerAdapter, com.android.systemui.qs.TouchAnimator.Listener
        public void onAnimationStarted() {
            ColorQSAnimator.this.mQuickQsPanel.setVisibility(0);
        }
    };
    private Runnable mUpdateAnimators = new Runnable() { // from class: com.android.systemui.qs.ColorQSAnimator.2
        @Override // java.lang.Runnable
        public void run() {
            ColorQSAnimator.this.updateAnimators();
            ColorQSAnimator colorQSAnimator = ColorQSAnimator.this;
            colorQSAnimator.setPosition(colorQSAnimator.mLastPosition);
        }
    };

    public ColorQSAnimator(QS qs, QuickQSPanel quickQSPanel, QSPanel qSPanel) {
        this.mQs = qs;
        this.mQuickQsPanel = quickQSPanel;
        this.mQsPanel = qSPanel;
        this.mQsPanel.addOnAttachStateChangeListener(this);
        qs.getView().addOnLayoutChangeListener(this);
        if (this.mQsPanel.isAttachedToWindow()) {
            onViewAttachedToWindow(null);
        }
        QSPanel.QSTileLayout tileLayout = this.mQsPanel.getTileLayout();
        if (tileLayout instanceof PagedTileLayout) {
            this.mPagedLayout = (PagedTileLayout) tileLayout;
        } else {
            Log.w(TAG, "QS Not using page layout");
        }
        qSPanel.setPageListener(this);
    }

    public void onRtlChanged() {
        updateAnimators();
    }

    public void setOnKeyguard(boolean z) {
        this.mOnKeyguard = z;
        this.mQuickQsPanel.setVisibility(this.mOnKeyguard ? 4 : 0);
        if (this.mOnKeyguard) {
            clearAnimationState();
        }
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
        qSTileHost.addCallback(this);
        updateAnimators();
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewAttachedToWindow(View view) {
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, ALLOW_FANCY_ANIMATION, MOVE_FULL_ROWS, QuickQSPanel.NUM_QUICK_TILES);
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewDetachedFromWindow(View view) {
        QSTileHost qSTileHost = this.mHost;
        if (qSTileHost != null) {
            qSTileHost.removeCallback(this);
        }
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if (ALLOW_FANCY_ANIMATION.equals(str)) {
            this.mAllowFancy = TunerService.parseIntegerSwitch(str2, true);
            if (!this.mAllowFancy) {
                clearAnimationState();
            }
        } else if (MOVE_FULL_ROWS.equals(str)) {
            this.mFullRows = TunerService.parseIntegerSwitch(str2, true);
        } else if (QuickQSPanel.NUM_QUICK_TILES.equals(str)) {
            QuickQSPanel quickQSPanel = this.mQuickQsPanel;
            this.mNumQuickTiles = QuickQSPanel.getNumQuickTiles(this.mQs.getContext());
            clearAnimationState();
        }
        updateAnimators();
    }

    @Override // com.android.systemui.qs.PagedTileLayout.PageListener
    public void onPageChanged(boolean z) {
        if (this.mOnFirstPage == z) {
            return;
        }
        if (!z) {
            clearAnimationState();
        } else {
            this.mQuickQsPanel.setTranslationY(0.0f);
        }
        this.mOnFirstPage = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAnimators() {
        Object obj;
        int i;
        double d;
        TouchAnimator.Builder builder;
        TouchAnimator.Builder builder2;
        TouchAnimator.Builder builder3;
        TouchAnimator.Builder builder4;
        int i2;
        TouchAnimator.Builder builder5 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder6 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder7 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder8 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder9 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder10 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder11 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder12 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder13 = new TouchAnimator.Builder();
        if (this.mQsPanel.getHost() == null) {
            return;
        }
        Collection<QSTile> tiles = this.mQsPanel.getHost().getTiles();
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        double maxNumInFirstPage = this.mPagedLayout.getMaxNumInFirstPage();
        TouchAnimator.Builder builder14 = builder5;
        TouchAnimator.Builder builder15 = builder6;
        double columnCount = this.mPagedLayout.getColumnCount();
        int iCeil = (int) Math.ceil(maxNumInFirstPage / columnCount);
        clearAnimationState();
        this.mAllViews.clear();
        this.mQuickQsViews.clear();
        Object tileLayout = this.mQsPanel.getTileLayout();
        this.mAllViews.add((View) tileLayout);
        int measuredWidth = this.mQs.getView() != null ? this.mQs.getView().getMeasuredWidth() : 0;
        TouchAnimator.Builder builder16 = builder7;
        float bottom = (this.mQsPanel.getBottom() - this.mQs.getHeader().getBottom()) + this.mQs.getHeader().getPaddingBottom();
        builder10.addFloat(tileLayout, "translationY", bottom, 0.0f);
        Iterator<QSTile> it = tiles.iterator();
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        while (it.hasNext()) {
            it = it;
            QSTile next = it.next();
            tileLayout = tileLayout;
            QSTileView tileView = this.mQsPanel.getTileView(next);
            if (tileView == null) {
                Log.e(TAG, "tileView is null " + next.getTileSpec());
                i = measuredWidth;
                d = maxNumInFirstPage;
            } else {
                d = maxNumInFirstPage;
                View iconView = tileView.getIcon().getIconView();
                View view = this.mQs.getView();
                i = measuredWidth;
                if (i3 < this.mQuickQsPanel.getTileLayout().getNumVisibleTiles() && this.mAllowFancy) {
                    QSTileView tileView2 = this.mQuickQsPanel.getTileView(next);
                    if (tileView2 != null) {
                        int i6 = iArr2[0];
                        getRelativePosition(iArr, tileView2.getIcon().getIconView(), view);
                        getRelativePosition(iArr2, iconView, view);
                        int i7 = iArr2[0] - iArr[0];
                        int i8 = iArr2[1] - iArr[1];
                        TouchAnimator.Builder builder17 = builder10;
                        if (i3 < this.mPagedLayout.getColumnCount()) {
                            builder11.addFloat(tileView2, "translationX", 0.0f, i7);
                            builder12.addFloat(tileView2, "translationY", 0.0f, i8);
                            builder11.addFloat(tileView, "translationX", -i7, 0.0f);
                            builder12.addFloat(tileView, "translationY", -i8, 0.0f);
                            if (this.mOnFirstPage) {
                                this.mFirstRowYDiff = i8;
                            }
                            i2 = iArr2[0];
                            i5 = iArr2[0] - i6;
                            this.mQuickQsViews.add(tileView.getIconWithBackground());
                            builder8 = builder8;
                            iArr = iArr;
                            builder2 = builder15;
                            builder = builder17;
                            builder9 = builder9;
                        } else {
                            if (i3 < this.mQuickQsPanel.getTileLayout().getNumVisibleTiles()) {
                                int columnCount2 = (i3 - this.mPagedLayout.getColumnCount()) + 1;
                                builder11.addFloat(tileView2, "translationX", 0.0f, (i4 + (i5 * columnCount2)) - iArr[0]);
                                builder12.addFloat(tileView2, "translationY", 0.0f, this.mFirstRowYDiff);
                                if (columnCount2 == 1) {
                                    builder9.addFloat(tileView2, "alpha", 1.0f, 0.0f);
                                } else if (columnCount2 == 2) {
                                    builder8.addFloat(tileView2, "alpha", 1.0f, 0.0f);
                                }
                                builder2 = builder15;
                                builder2.addFloat(tileView, "alpha", 0.0f, 1.0f);
                                builder2.addFloat(tileView, "translationY", -20.0f, 0.0f);
                                builder = builder17;
                            } else {
                                builder2 = builder15;
                                builder = builder17;
                                builder.addFloat(tileView2, "alpha", 1.0f, 0.0f);
                                builder12.addFloat(tileView2, "translationY", 0.0f, i8);
                                builder11.addFloat(tileView2, "translationX", 0.0f, this.mQsPanel.isLayoutRtl() ? i7 - i : i7 + i);
                            }
                            i2 = i4;
                        }
                        this.mAllViews.add(tileView.getIcon());
                        this.mAllViews.add(tileView2);
                        i4 = i2;
                    }
                } else {
                    builder8 = builder8;
                    builder = builder10;
                    iArr = iArr;
                    builder2 = builder15;
                    builder9 = builder9;
                    if (this.mFullRows && isIconInAnimatedRow(i3)) {
                        builder2.addFloat(tileView, "alpha", 0.0f, 1.0f);
                        builder2.addFloat(tileView, "translationY", -20.0f, 0.0f);
                        this.mAllViews.add(tileView);
                    } else {
                        if (d > 0.0d) {
                            double d2 = i3;
                            if (d2 >= d) {
                                d2 %= d;
                            }
                            int i9 = (int) (d2 / columnCount);
                            if (i9 != 0) {
                                if (i9 == 1) {
                                    builder3 = builder16;
                                    builder2.addFloat(tileView, "alpha", 0.0f, 1.0f);
                                    builder2.addFloat(tileView, "translationY", -20.0f, 0.0f);
                                } else if (i9 == 2) {
                                    builder3 = builder16;
                                    builder3.addFloat(tileView, "alpha", 0.0f, 1.0f);
                                    builder3.addFloat(tileView, "translationY", -20.0f, 0.0f);
                                } else {
                                    builder3 = builder16;
                                    builder3.addFloat(tileView, "alpha", 0.0f, 1.0f);
                                    builder3.addFloat(tileView, "translationY", -20.0f, 0.0f);
                                }
                                builder4 = builder14;
                            } else {
                                builder3 = builder16;
                                builder4 = builder14;
                                builder4.addFloat(tileView, "alpha", 0.0f, 1.0f);
                                builder4.addFloat(tileView, "translationY", -20.0f, 0.0f);
                                getRelativePosition(iArr2, iconView, view);
                            }
                        }
                        this.mAllViews.add(tileView);
                        i3++;
                        builder16 = builder3;
                        builder14 = builder4;
                        builder9 = builder9;
                        maxNumInFirstPage = d;
                        iArr = iArr;
                        builder10 = builder;
                        builder15 = builder2;
                        measuredWidth = i;
                        builder8 = builder8;
                    }
                }
                builder4 = builder14;
                builder3 = builder16;
                this.mAllViews.add(tileView);
                i3++;
                builder16 = builder3;
                builder14 = builder4;
                builder9 = builder9;
                maxNumInFirstPage = d;
                iArr = iArr;
                builder10 = builder;
                builder15 = builder2;
                measuredWidth = i;
                builder8 = builder8;
            }
            measuredWidth = i;
            maxNumInFirstPage = d;
        }
        Object obj2 = tileLayout;
        TouchAnimator.Builder builder18 = builder8;
        TouchAnimator.Builder builder19 = builder10;
        TouchAnimator.Builder builder20 = builder14;
        TouchAnimator.Builder builder21 = builder15;
        TouchAnimator.Builder builder22 = builder16;
        TouchAnimator.Builder builder23 = builder9;
        if (this.mAllowFancy) {
            this.mFirstRowAnimator = builder20.setStartDelay(0.6f).setEndDelay(0.3f).build();
            if (iCeil < 3) {
                this.mSecondRowAnimator = builder21.setStartDelay(0.9f).build();
            } else {
                this.mSecondRowAnimator = builder21.setStartDelay(0.7f).setEndDelay(0.2f).build();
            }
            this.mThirdRowAnimator = builder22.setStartDelay(0.9f).build();
            this.mFirstDisappearAnimator = builder18.setStartDelay(0.06f).setEndDelay(0.79f).build();
            this.mSecondDisappearAnimator = builder23.setStartDelay(0.3f).setEndDelay(0.55f).build();
            this.mFirstPageAnimator = builder19.setListener(this).build();
            builder13.setInterpolator(new OppoBezierInterpolator(0.76d, 0.0d, 0.24d, 1.0d, true));
            obj = obj2;
            this.mFirstPageDelayedAnimator = builder13.setStartDelay(0.2f).setEndDelay(0.35f).addFloat(obj, "alpha", 0.0f, 1.0f).build();
            builder11.setInterpolator(new OppoBezierInterpolator(0.76d, 0.0d, 0.24d, 1.0d, true));
            this.mTranslationXAnimator = builder11.build();
            this.mTranslationYAnimator = builder12.setEndDelay(0.3f).build();
        } else {
            obj = obj2;
        }
        this.mNonfirstPageAnimator = new TouchAnimator.Builder().addFloat(obj, "translationY", bottom, 0.0f).build();
        this.mNonfirstPageDelayedAnimator = new TouchAnimator.Builder().addFloat(this.mQuickQsPanel, "alpha", 1.0f, 0.0f).setListener(this.mNonFirstPageListener).setEndDelay(0.8f).build();
        this.mNonfirstPageQuickPanelAnimator = new TouchAnimator.Builder().addFloat(this.mQuickQsPanel, "translationY", 0.0f, this.mFirstRowYDiff).setEndDelay(0.3f).build();
    }

    private boolean isIconInAnimatedRow(int i) {
        PagedTileLayout pagedTileLayout = this.mPagedLayout;
        if (pagedTileLayout == null) {
            return false;
        }
        int columnCount = pagedTileLayout.getColumnCount();
        return i < (((this.mNumQuickTiles + columnCount) - 1) / columnCount) * columnCount;
    }

    private void getRelativePosition(int[] iArr, View view, View view2) {
        iArr[0] = (view.getWidth() / 2) + 0;
        iArr[1] = 0;
        getRelativePositionInt(iArr, view, view2);
    }

    private void getRelativePositionInt(int[] iArr, View view, View view2) {
        if (view == view2 || view == null) {
            return;
        }
        if (!(view instanceof PagedTileLayout.TilePage)) {
            iArr[0] = iArr[0] + view.getLeft();
            iArr[1] = iArr[1] + view.getTop();
        }
        getRelativePositionInt(iArr, (View) view.getParent(), view2);
    }

    public void setPosition(float f) {
        if (this.mFirstPageAnimator == null || this.mOnKeyguard) {
            return;
        }
        this.mLastPosition = f;
        if (this.mOnFirstPage && this.mAllowFancy) {
            this.mFirstRowAnimator.setPosition(f);
            this.mSecondRowAnimator.setPosition(f);
            this.mThirdRowAnimator.setPosition(f);
            this.mFirstDisappearAnimator.setPosition(f);
            this.mSecondDisappearAnimator.setPosition(f);
            this.mQuickQsPanel.setAlpha(1.0f);
            this.mFirstPageAnimator.setPosition(f);
            this.mFirstPageDelayedAnimator.setPosition(f);
            this.mTranslationXAnimator.setPosition(f);
            this.mTranslationYAnimator.setPosition(f);
            return;
        }
        this.mFirstRowAnimator.setPosition(f);
        this.mSecondRowAnimator.setPosition(f);
        this.mThirdRowAnimator.setPosition(f);
        this.mNonfirstPageAnimator.setPosition(f);
        this.mNonfirstPageDelayedAnimator.setPosition(f);
        this.mNonfirstPageQuickPanelAnimator.setPosition(f);
    }

    @Override // com.android.systemui.qs.TouchAnimator.Listener
    public void onAnimationAtStart() {
        this.mQuickQsPanel.setVisibility(0);
    }

    @Override // com.android.systemui.qs.TouchAnimator.Listener
    public void onAnimationAtEnd() {
        this.mQuickQsPanel.setVisibility(4);
        int size = this.mQuickQsViews.size();
        for (int i = 0; i < size; i++) {
            this.mQuickQsViews.get(i).setVisibility(0);
        }
    }

    @Override // com.android.systemui.qs.TouchAnimator.Listener
    public void onAnimationStarted() {
        this.mQuickQsPanel.setVisibility(this.mOnKeyguard ? 4 : 0);
        if (this.mOnFirstPage) {
            int size = this.mQuickQsViews.size();
            for (int i = 0; i < size; i++) {
                this.mQuickQsViews.get(i).setVisibility(4);
            }
        }
    }

    private void clearAnimationState() {
        int size = this.mAllViews.size();
        this.mQuickQsPanel.setAlpha(0.0f);
        for (int i = 0; i < size; i++) {
            View view = this.mAllViews.get(i);
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
            view.setTranslationY(0.0f);
        }
        int size2 = this.mQuickQsViews.size();
        for (int i2 = 0; i2 < size2; i2++) {
            this.mQuickQsViews.get(i2).setVisibility(0);
        }
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.mQsPanel.post(this.mUpdateAnimators);
    }

    @Override // com.android.systemui.qs.QSHost.Callback
    public void onTilesChanged() {
        this.mQsPanel.post(this.mUpdateAnimators);
    }
}
