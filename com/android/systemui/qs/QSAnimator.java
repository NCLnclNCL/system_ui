package com.android.systemui.qs;

import android.util.Log;
import android.view.View;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.plugins.qs.QSTileView;
import com.android.systemui.tuner.TunerService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class QSAnimator implements QSHost.Callback, PagedTileLayout.PageListener, TouchAnimator.Listener, View.OnLayoutChangeListener, View.OnAttachStateChangeListener, TunerService.Tunable {
    private static final String ALLOW_FANCY_ANIMATION = "sysui_qs_fancy_anim";
    public static final float EXPANDED_TILE_DELAY = 0.86f;
    private static final String MOVE_FULL_ROWS = "sysui_qs_move_whole_rows";
    private static final String TAG = "QSAnimator";
    private boolean mAllowFancy;
    private TouchAnimator mBrightnessAnimator;
    private TouchAnimator mFirstPageAnimator;
    private TouchAnimator mFirstPageDelayedAnimator;
    private boolean mFullRows;
    private QSTileHost mHost;
    private float mLastPosition;
    private TouchAnimator mNonfirstPageAnimator;
    private TouchAnimator mNonfirstPageDelayedAnimator;
    private int mNumQuickTiles;
    private boolean mOnKeyguard;
    private PagedTileLayout mPagedLayout;
    private final QS mQs;
    private final QSPanel mQsPanel;
    private final QuickQSPanel mQuickQsPanel;
    private TouchAnimator mTranslationXAnimator;
    private TouchAnimator mTranslationYAnimator;
    private final ArrayList<View> mAllViews = new ArrayList<>();
    private final ArrayList<View> mQuickQsViews = new ArrayList<>();
    private boolean mOnFirstPage = true;
    private final TouchAnimator.Listener mNonFirstPageListener = new TouchAnimator.ListenerAdapter() { // from class: com.android.systemui.qs.QSAnimator.1
        @Override // com.android.systemui.qs.TouchAnimator.ListenerAdapter, com.android.systemui.qs.TouchAnimator.Listener
        public void onAnimationAtEnd() {
            QSAnimator.this.mQuickQsPanel.setVisibility(4);
        }

        @Override // com.android.systemui.qs.TouchAnimator.ListenerAdapter, com.android.systemui.qs.TouchAnimator.Listener
        public void onAnimationStarted() {
            QSAnimator.this.mQuickQsPanel.setVisibility(0);
        }
    };
    private Runnable mUpdateAnimators = new Runnable() { // from class: com.android.systemui.qs.QSAnimator.2
        @Override // java.lang.Runnable
        public void run() {
            QSAnimator.this.updateAnimators();
            QSAnimator qSAnimator = QSAnimator.this;
            qSAnimator.setPosition(qSAnimator.mLastPosition);
        }
    };

    public QSAnimator(QS qs, QuickQSPanel quickQSPanel, QSPanel qSPanel) {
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
        }
        this.mOnFirstPage = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v14, types: [com.android.systemui.qs.TouchAnimator$Builder] */
    /* JADX WARN: Type inference failed for: r1v8, types: [com.android.systemui.qs.TouchAnimator$Builder] */
    /* JADX WARN: Type inference failed for: r26v0 */
    /* JADX WARN: Type inference failed for: r26v1 */
    /* JADX WARN: Type inference failed for: r26v2 */
    /* JADX WARN: Type inference failed for: r26v3 */
    /* JADX WARN: Type inference failed for: r26v4 */
    /* JADX WARN: Type inference failed for: r26v5 */
    /* JADX WARN: Type inference failed for: r26v6 */
    /* JADX WARN: Type inference failed for: r7v1 */
    /* JADX WARN: Type inference failed for: r7v2, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v3, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r8v15 */
    /* JADX WARN: Type inference failed for: r8v21 */
    /* JADX WARN: Type inference failed for: r8v22 */
    /* JADX WARN: Type inference failed for: r8v23 */
    /* JADX WARN: Type inference failed for: r8v24 */
    /* JADX WARN: Type inference failed for: r8v4, types: [com.android.systemui.qs.QSPanel$QSTileLayout] */
    public void updateAnimators() {
        ?? r7;
        float f;
        Collection<QSTile> collection;
        int i;
        float f2;
        int i2;
        ?? r26;
        ?? r27;
        TouchAnimator.Builder builder = new TouchAnimator.Builder();
        TouchAnimator.Builder builder2 = new TouchAnimator.Builder();
        TouchAnimator.Builder builder3 = new TouchAnimator.Builder();
        if (this.mQsPanel.getHost() == null) {
            return;
        }
        Collection<QSTile> tiles = this.mQsPanel.getHost().getTiles();
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        clearAnimationState();
        this.mAllViews.clear();
        this.mQuickQsViews.clear();
        Object tileLayout = this.mQsPanel.getTileLayout();
        this.mAllViews.add((View) tileLayout);
        int measuredHeight = this.mQs.getView() != null ? this.mQs.getView().getMeasuredHeight() : 0;
        int measuredWidth = this.mQs.getView() != null ? this.mQs.getView().getMeasuredWidth() : 0;
        int bottom = (measuredHeight - this.mQs.getHeader().getBottom()) + this.mQs.getHeader().getPaddingBottom();
        float f3 = bottom;
        builder.addFloat(tileLayout, "translationY", f3, 0.0f);
        Iterator<QSTile> it = tiles.iterator();
        int i3 = 0;
        int i4 = 0;
        ?? r8 = tileLayout;
        while (it.hasNext()) {
            QSTile next = it.next();
            it = it;
            QSTileView tileView = this.mQsPanel.getTileView(next);
            if (tileView == null) {
                Log.e(TAG, "tileView is null " + next.getTileSpec());
                collection = tiles;
                i = bottom;
                i2 = measuredWidth;
                f2 = f3;
            } else {
                collection = tiles;
                View iconView = tileView.getIcon().getIconView();
                i = bottom;
                View view = this.mQs.getView();
                f2 = f3;
                i2 = measuredWidth;
                if (i3 < this.mQuickQsPanel.getTileLayout().getNumVisibleTiles() && this.mAllowFancy) {
                    QSTileView tileView2 = this.mQuickQsPanel.getTileView(next);
                    if (tileView2 != null) {
                        int i5 = iArr[0];
                        getRelativePosition(iArr, tileView2.getIcon().getIconView(), view);
                        getRelativePosition(iArr2, iconView, view);
                        int i6 = iArr2[0] - iArr[0];
                        int i7 = iArr2[1] - iArr[1];
                        i4 = iArr[0] - i5;
                        if (i3 < r8.getNumVisibleTiles()) {
                            builder2.addFloat(tileView2, "translationX", 0.0f, i6);
                            builder3.addFloat(tileView2, "translationY", 0.0f, i7);
                            builder2.addFloat(tileView, "translationX", -i6, 0.0f);
                            builder3.addFloat(tileView, "translationY", -i7, 0.0f);
                        } else {
                            builder.addFloat(tileView2, "alpha", 1.0f, 0.0f);
                            builder3.addFloat(tileView2, "translationY", 0.0f, i7);
                            builder2.addFloat(tileView2, "translationX", 0.0f, this.mQsPanel.isLayoutRtl() ? i6 - i2 : i6 + i2);
                        }
                        this.mQuickQsViews.add(tileView.getIconWithBackground());
                        this.mAllViews.add(tileView.getIcon());
                        this.mAllViews.add(tileView2);
                        r27 = r8;
                    }
                    r8 = r8;
                } else {
                    ?? r28 = r8;
                    if (this.mFullRows && isIconInAnimatedRow(i3)) {
                        iArr[0] = iArr[0] + i4;
                        getRelativePosition(iArr2, iconView, view);
                        int i8 = iArr2[0] - iArr[0];
                        int i9 = iArr2[1] - iArr[1];
                        builder.addFloat(tileView, "translationY", f2, 0.0f);
                        builder2.addFloat(tileView, "translationX", -i8, 0.0f);
                        float f4 = -i9;
                        builder3.addFloat(tileView, "translationY", f4, 0.0f);
                        builder3.addFloat(iconView, "translationY", f4, 0.0f);
                        this.mAllViews.add(iconView);
                        r27 = r28;
                    } else {
                        iArr = iArr;
                        builder.addFloat(tileView, "alpha", 0.0f, 1.0f);
                        bottom = i;
                        builder.addFloat(tileView, "translationY", -bottom, 0.0f);
                        r26 = r28;
                    }
                    this.mAllViews.add(tileView);
                    i3++;
                    tiles = collection;
                    f3 = f2;
                    measuredWidth = i2;
                    iArr = iArr;
                    r8 = r26;
                    r8 = r8;
                }
                bottom = i;
                r26 = r27;
                this.mAllViews.add(tileView);
                i3++;
                tiles = collection;
                f3 = f2;
                measuredWidth = i2;
                iArr = iArr;
                r8 = r26;
                r8 = r8;
            }
            bottom = i;
            tiles = collection;
            f3 = f2;
            measuredWidth = i2;
            r8 = r8;
        }
        Collection<QSTile> collection2 = tiles;
        ?? r29 = r8;
        float f5 = f3;
        if (this.mAllowFancy) {
            View brightnessView = this.mQsPanel.getBrightnessView();
            if (brightnessView != null) {
                builder.addFloat(brightnessView, "translationY", f5, 0.0f);
                this.mBrightnessAnimator = new TouchAnimator.Builder().addFloat(brightnessView, "alpha", 0.0f, 1.0f).setStartDelay(0.5f).build();
                this.mAllViews.add(brightnessView);
            } else {
                this.mBrightnessAnimator = null;
            }
            this.mFirstPageAnimator = builder.setListener(this).build();
            ?? r9 = r29;
            this.mFirstPageDelayedAnimator = new TouchAnimator.Builder().setStartDelay(0.86f).addFloat(r9, "alpha", 0.0f, 1.0f).addFloat(this.mQsPanel.getDivider(), "alpha", 0.0f, 1.0f).addFloat(this.mQsPanel.getFooter().getView(), "alpha", 0.0f, 1.0f).build();
            this.mAllViews.add(this.mQsPanel.getDivider());
            this.mAllViews.add(this.mQsPanel.getFooter().getView());
            if (collection2.size() <= 3) {
                f = 1.0f;
            } else {
                f = collection2.size() <= 6 ? 0.4f : 0.0f;
            }
            PathInterpolatorBuilder pathInterpolatorBuilder = new PathInterpolatorBuilder(0.0f, 0.0f, f, 1.0f);
            builder2.setInterpolator(pathInterpolatorBuilder.getXInterpolator());
            builder3.setInterpolator(pathInterpolatorBuilder.getYInterpolator());
            this.mTranslationXAnimator = builder2.build();
            this.mTranslationYAnimator = builder3.build();
            r7 = r9;
        } else {
            r7 = r29;
        }
        this.mNonfirstPageAnimator = new TouchAnimator.Builder().addFloat(this.mQuickQsPanel, "alpha", 1.0f, 0.0f).addFloat(this.mQsPanel.getDivider(), "alpha", 0.0f, 1.0f).setListener(this.mNonFirstPageListener).setEndDelay(0.5f).build();
        this.mNonfirstPageDelayedAnimator = new TouchAnimator.Builder().setStartDelay(0.14f).addFloat(r7, "alpha", 0.0f, 1.0f).build();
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
            this.mQuickQsPanel.setAlpha(1.0f);
            this.mFirstPageAnimator.setPosition(f);
            this.mFirstPageDelayedAnimator.setPosition(f);
            this.mTranslationXAnimator.setPosition(f);
            this.mTranslationYAnimator.setPosition(f);
            TouchAnimator touchAnimator = this.mBrightnessAnimator;
            if (touchAnimator != null) {
                touchAnimator.setPosition(f);
                return;
            }
            return;
        }
        this.mNonfirstPageAnimator.setPosition(f);
        this.mNonfirstPageDelayedAnimator.setPosition(f);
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
