package com.coloros.systemui.qs.customize;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.ContextThemeWrapper;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.statusbar.phone.LightBarController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NotificationsQuickSettingsContainer;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.ColorQSDetailClipper;
import com.coloros.systemui.qs.helper.QSTileHostHelper;
import com.coloros.systemui.qs.widget.ColorQSPageIndicator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSCustomizer extends LinearLayout implements ColorTileQueryHelper.ColorTileStateListener {
    private static final String EXTRA_QS_CUSTOMIZING = "qs_customizing";
    private static final int MENU_RESET = 1;
    private static final int SHOW_PAGE_DURATION = 1000;
    private static final String TAG = "QSCustomizer";
    private static final int TOP_TILE_MIN_COUNT = 6;
    private static final int TURN_PAGE_THRESHOLD = 100;
    private ColorQSPageIndicator mBottomIndicator;
    private final ColorQSDetailClipper mClipper;
    private boolean mClosing;
    private final Animator.AnimatorListener mCollapseAnimationListener;
    private View mCustomizeContainer;
    private boolean mCustomizing;
    private final Animator.AnimatorListener mExpandAnimationListener;
    private final Handler mHandler;
    private TextView mHeadTitle;
    private QSTileHost mHost;
    private boolean mIsShowingNavBackdrop;
    private boolean mIsShown;
    private final KeyguardMonitor.Callback mKeyguardCallback;
    private ColorPagerGridLayoutManager mLayoutManagerBottom;
    private ColorPagerGridLayoutManager mLayoutManagerTop;
    private final LightBarController mLightBarController;
    private View mNavButton;
    private NotificationsQuickSettingsContainer mNotifQsContainer;
    private boolean mOpening;
    private QS mQs;
    private RecyclerView mRecyclerViewBottom;
    private RecyclerView mRecyclerViewTop;
    private TextView mTextAddLabel;
    private TextView mTextMoveLabel;
    private ColorTileAdapter mTileAdapter;
    private ColorTileAdapter mTileAdapterBottom;
    private final ColorTileQueryHelper mTileQueryHelper;
    private CustomizerToolBar mToolbar;
    private ColorQSPageIndicator mTopIndicator;
    private View.DragShadowBuilder mTransparentShadowBuilder;
    private int mX;
    private int mY;

    static /* synthetic */ boolean lambda$setContainer$0(View view, DragEvent dragEvent) {
        return true;
    }

    @Override // android.view.View
    public boolean onDragEvent(DragEvent dragEvent) {
        return true;
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public ColorQSCustomizer(Context context, AttributeSet attributeSet) {
        super(new ContextThemeWrapper(context, R.style.edit_theme), attributeSet);
        this.mTransparentShadowBuilder = new View.DragShadowBuilder() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.1
            @Override // android.view.View.DragShadowBuilder
            public void onDrawShadow(Canvas canvas) {
            }
        };
        this.mKeyguardCallback = new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.7
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public void onKeyguardShowingChanged() {
                if (ColorQSCustomizer.this.isAttachedToWindow() && ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isShowing() && !ColorQSCustomizer.this.mOpening) {
                    ColorQSCustomizer.this.hideImmediately();
                }
            }
        };
        this.mExpandAnimationListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.8
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (ColorQSCustomizer.this.mIsShown) {
                    ColorQSCustomizer.this.setCustomizing(true);
                }
                ColorQSCustomizer.this.mOpening = false;
                ColorQSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                ColorQSCustomizer.this.mOpening = false;
                ColorQSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
            }
        };
        this.mCollapseAnimationListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.9
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (!ColorQSCustomizer.this.mIsShown) {
                    ColorQSCustomizer.this.setVisibility(8);
                }
                ColorQSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
                ColorQSCustomizer.this.mRecyclerViewTop.setAdapter(ColorQSCustomizer.this.mTileAdapter);
                ColorQSCustomizer.this.mClosing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                if (!ColorQSCustomizer.this.mIsShown) {
                    ColorQSCustomizer.this.setVisibility(8);
                }
                ColorQSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
                ColorQSCustomizer.this.mClosing = false;
            }
        };
        LayoutInflater.from(getContext()).inflate(R.layout.qs_customize_panel_content, this);
        this.mCustomizeContainer = findViewById(R.id.customize_container);
        this.mClipper = new ColorQSDetailClipper(this.mCustomizeContainer);
        this.mNavButton = findViewById(R.id.customizer_nav);
        this.mHeadTitle = (TextView) findViewById(R.id.customizer_title);
        this.mTopIndicator = (ColorQSPageIndicator) findViewById(R.id.indicator_top);
        this.mBottomIndicator = (ColorQSPageIndicator) findViewById(R.id.indicator_bottom);
        this.mRecyclerViewTop = (RecyclerView) findViewById(R.id.list_top);
        this.mRecyclerViewBottom = (RecyclerView) findViewById(R.id.list_bottom);
        this.mTextMoveLabel = (TextView) findViewById(R.id.text_move_label);
        this.mTextAddLabel = (TextView) findViewById(R.id.text_add_label);
        this.mToolbar = (CustomizerToolBar) findViewById(R.id.customizer_toolbar);
        this.mToolbar.setCustomizer(this);
        this.mHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
        int integer = context.getResources().getInteger(R.integer.quick_settings_num_columns);
        int dimensionPixelOffset = context.getResources().getDimensionPixelOffset(R.dimen.qs_tile_height);
        initClick();
        this.mTileAdapter = new ColorTileAdapter(getContext());
        this.mTileAdapter.updateMinCount(6);
        this.mTileAdapter.setNeedShowAppLabel(false);
        this.mTileQueryHelper = new ColorTileQueryHelper(context, this);
        this.mRecyclerViewTop.setAdapter(this.mTileAdapter);
        this.mLayoutManagerTop = new ColorPagerGridLayoutManager.Builder().setItemHeightAndColumn(dimensionPixelOffset, integer).build();
        this.mRecyclerViewTop.setLayoutManager(this.mLayoutManagerTop);
        new ColorPagerGridSnapHelper().attachToRecyclerView(this.mRecyclerViewTop);
        TileAdapterExt.getInstance().updateColume(integer);
        this.mRecyclerViewTop.addItemDecoration(this.mTileAdapter.getItemDecoration());
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        Point point = new Point();
        if (windowManager != null) {
            windowManager.getDefaultDisplay().getRealSize(point);
        }
        ColorItemAnimator colorItemAnimator = new ColorItemAnimator();
        colorItemAnimator.setMoveDuration(150L);
        colorItemAnimator.setChangeDuration(300L);
        colorItemAnimator.setMaxInPageTranslation(point.x > point.y ? point.y : point.x);
        this.mRecyclerViewTop.setItemAnimator(colorItemAnimator);
        this.mLayoutManagerTop.setCallback(new AnonymousClass2());
        this.mTileAdapterBottom = new ColorTileAdapter(getContext());
        this.mTileAdapterBottom.setNeedShowAppLabel(true);
        this.mLayoutManagerBottom = new ColorPagerGridLayoutManager.Builder().setItemHeightAndColumn(dimensionPixelOffset, integer).build();
        this.mRecyclerViewBottom.setAdapter(this.mTileAdapterBottom);
        this.mRecyclerViewBottom.setLayoutManager(this.mLayoutManagerBottom);
        this.mRecyclerViewBottom.addItemDecoration(this.mTileAdapterBottom.getItemDecoration());
        new ColorPagerGridSnapHelper().attachToRecyclerView(this.mRecyclerViewBottom);
        ColorItemAnimator colorItemAnimator2 = new ColorItemAnimator();
        colorItemAnimator2.setMoveDuration(150L);
        colorItemAnimator2.setChangeDuration(300L);
        colorItemAnimator2.setMaxInPageTranslation(point.x > point.y ? point.y : point.x);
        this.mRecyclerViewBottom.setItemAnimator(colorItemAnimator2);
        this.mLayoutManagerBottom.setCallback(new AnonymousClass3());
        this.mLightBarController = (LightBarController) Dependency.get(LightBarController.class);
        updateNavBackDrop(getResources().getConfiguration());
        ColorPagerDragHelper colorPagerDragHelper = new ColorPagerDragHelper(new AnonymousClass4());
        this.mRecyclerViewTop.setOnDragListener(colorPagerDragHelper);
        ColorPagerDragHelper colorPagerDragHelper2 = new ColorPagerDragHelper(new ColorPagerDragHelper.Callback() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.5
            @Override // com.coloros.systemui.qs.customize.ColorPagerDragHelper.Callback
            public boolean canReceiveItem() {
                return (ColorQSCustomizer.this.mTileAdapter == null || ColorQSCustomizer.this.mTileAdapter.isMinCount()) ? false : true;
            }

            @Override // com.coloros.systemui.qs.customize.ColorPagerDragHelper.Callback
            public void onDragEnd() {
                if (ColorQSCustomizer.this.mTileAdapterBottom != null) {
                    ColorQSCustomizer.this.mTileAdapterBottom.setTilesChanged(true);
                }
            }
        });
        this.mRecyclerViewBottom.setOnDragListener(colorPagerDragHelper2);
        colorPagerDragHelper.mTag = "top";
        colorPagerDragHelper2.mTag = "bottom";
        colorPagerDragHelper.addObserver(colorPagerDragHelper2);
        colorPagerDragHelper2.addObserver(colorPagerDragHelper);
        this.mTopIndicator.setUseOriginalRTL(true);
        this.mBottomIndicator.setUseOriginalRTL(true);
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.customize.ColorQSCustomizer$2, reason: invalid class name */
    class AnonymousClass2 implements ColorPagerGridLayoutManager.Callback {
        AnonymousClass2() {
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageSizeChanged(int i) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCustomizer.TAG, "top indicator onPageSizeChanged:" + i);
            ColorQSCustomizer.this.mTopIndicator.setDotsCount(i);
            ColorQSCustomizer.this.mTopIndicator.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$2$0r0kh1_aneSVMN0VV7Bp5Thwq4w
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onPageSizeChanged$0$ColorQSCustomizer$2();
                }
            });
        }

        public /* synthetic */ void lambda$onPageSizeChanged$0$ColorQSCustomizer$2() {
            ColorQSCustomizer.this.mTopIndicator.requestLayout();
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageSelect(int i, int i2) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCustomizer.TAG, "top indicator onPageSelect:" + i + " scrollState:" + i2);
            if (i2 == 0) {
                ColorQSCustomizer.this.mTopIndicator.setCurrentPosition(i);
            } else {
                ColorQSCustomizer.this.mTopIndicator.onPageSelected(i);
            }
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageScrolled(int i, float f, int i2) {
            ColorQSCustomizer.this.mTopIndicator.onPageScrolled(i, f, i2);
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageScrollStateChanged(int i) {
            ColorQSCustomizer.this.mTopIndicator.onPageScrollStateChanged(i);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.customize.ColorQSCustomizer$3, reason: invalid class name */
    class AnonymousClass3 implements ColorPagerGridLayoutManager.Callback {
        AnonymousClass3() {
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageSizeChanged(int i) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCustomizer.TAG, "bottom indicator onPageSizeChanged:" + i);
            ColorQSCustomizer.this.mBottomIndicator.setDotsCount(i);
            ColorQSCustomizer.this.mBottomIndicator.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$3$WRYSbfyvlwj_b0xNJiA1n8twfTQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onPageSizeChanged$0$ColorQSCustomizer$3();
                }
            });
        }

        public /* synthetic */ void lambda$onPageSizeChanged$0$ColorQSCustomizer$3() {
            ColorQSCustomizer.this.mBottomIndicator.requestLayout();
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageSelect(int i, int i2) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCustomizer.TAG, "bottom indicator onPageSelect:" + i + " scrollState:" + i2);
            if (i2 == 0) {
                ColorQSCustomizer.this.mBottomIndicator.setCurrentPosition(i);
            } else {
                ColorQSCustomizer.this.mBottomIndicator.onPageSelected(i);
            }
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageScrolled(int i, float f, int i2) {
            ColorQSCustomizer.this.mBottomIndicator.onPageScrolled(i, f, i2);
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onPageScrollStateChanged(int i) {
            ColorQSCustomizer.this.mBottomIndicator.onPageScrollStateChanged(i);
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerGridLayoutManager.Callback
        public void onLayoutComplete(RecyclerView recyclerView, int i, int i2, int i3, int i4) {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) recyclerView.getLayoutParams();
            int i5 = i * i4;
            if (layoutParams.height != i5) {
                layoutParams.height = i5 + recyclerView.getPaddingTop() + recyclerView.getPaddingBottom();
                layoutParams.weight = 0.0f;
                recyclerView.setLayoutParams(layoutParams);
            }
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.customize.ColorQSCustomizer$4, reason: invalid class name */
    class AnonymousClass4 implements ColorPagerDragHelper.Callback {
        AnonymousClass4() {
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerDragHelper.Callback
        public void onMinCountDrag(boolean z) {
            ColorQSCustomizer.this.mTextMoveLabel.setText(z ? R.string.drag_to_remove_disabled : R.string.drag_to_remove_tiles);
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerDragHelper.Callback
        public boolean canReceiveItem() {
            return (ColorQSCustomizer.this.mTileAdapterBottom == null || ColorQSCustomizer.this.mTileAdapterBottom.isMinCount()) ? false : true;
        }

        @Override // com.coloros.systemui.qs.customize.ColorPagerDragHelper.Callback
        public void onDragEnd() {
            if (ColorQSCustomizer.this.mRecyclerViewTop != null) {
                ColorQSCustomizer.this.mRecyclerViewTop.postDelayed(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$4$iK5N0gYqi_TTgotJVWGxA0HUC7w
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDragEnd$0$ColorQSCustomizer$4();
                    }
                }, 450L);
            }
        }

        public /* synthetic */ void lambda$onDragEnd$0$ColorQSCustomizer$4() {
            ColorQSCustomizer.this.save();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 1) {
            updateDragShadow(this.mTransparentShadowBuilder);
            cancelDragAndDrop();
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateNavBackDrop(configuration);
        updateResources();
        this.mHeadTitle.setTypeface(Typeface.DEFAULT);
        this.mTextMoveLabel.setTypeface(Typeface.DEFAULT);
        this.mTextAddLabel.setTypeface(Typeface.DEFAULT);
    }

    private void updateResources() {
        this.mCustomizeContainer.setPadding(0, this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_top_padding), 0, 0);
        if (ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(this.mContext)) {
            this.mCustomizeContainer.setBackgroundColor(getResources().getColor(R.color.status_bar_qs_compass_normal_color, null));
        }
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mToolbar.getLayoutParams();
        layoutParams.height = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_tool_bar_height);
        this.mToolbar.setLayoutParams(layoutParams);
        int integer = this.mContext.getResources().getInteger(R.integer.quick_settings_num_columns);
        int dimensionPixelOffset = this.mContext.getResources().getDimensionPixelOffset(R.dimen.qs_tile_height);
        this.mLayoutManagerTop.updateItemHeightAndColumn(dimensionPixelOffset, integer);
        this.mLayoutManagerBottom.updateItemHeightAndColumn(dimensionPixelOffset, integer);
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mRecyclerViewTop.getLayoutParams();
        layoutParams2.height = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_top_content_height);
        layoutParams2.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_content_margin_top);
        this.mRecyclerViewTop.setLayoutParams(layoutParams2);
        LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) this.mRecyclerViewBottom.getLayoutParams();
        layoutParams3.height = 0;
        layoutParams3.weight = 1.0f;
        layoutParams3.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_content_margin_top);
        this.mRecyclerViewBottom.setLayoutParams(layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) this.mTopIndicator.getLayoutParams();
        layoutParams4.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_indicator_margin_top);
        this.mTopIndicator.setLayoutParams(layoutParams4);
        this.mTopIndicator.setCurrentPosition(0);
        LinearLayout.LayoutParams layoutParams5 = (LinearLayout.LayoutParams) this.mBottomIndicator.getLayoutParams();
        layoutParams5.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_indicator_margin_top);
        this.mBottomIndicator.setLayoutParams(layoutParams5);
        this.mBottomIndicator.setCurrentPosition(0);
        View viewFindViewById = findViewById(R.id.divider);
        LinearLayout.LayoutParams layoutParams6 = (LinearLayout.LayoutParams) viewFindViewById.getLayoutParams();
        layoutParams6.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_divider_margin_vertical);
        layoutParams6.bottomMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_edit_divider_margin_vertical);
        viewFindViewById.setLayoutParams(layoutParams6);
    }

    private void updateNavBackDrop(Configuration configuration) {
        View viewFindViewById = findViewById(R.id.nav_bar_background);
        this.mIsShowingNavBackdrop = StatusBarUtils.isNavBarBelow(this.mContext);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(this.mIsShowingNavBackdrop ? 0 : 8);
        }
        updateNavColors();
    }

    private void updateNavColors() {
        this.mLightBarController.setQsCustomizing(this.mIsShowingNavBackdrop && this.mIsShown);
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
        this.mTileAdapter.setHost(qSTileHost);
    }

    public void setContainer(NotificationsQuickSettingsContainer notificationsQuickSettingsContainer) {
        this.mNotifQsContainer = notificationsQuickSettingsContainer;
        this.mNotifQsContainer.setOnDragListener(new View.OnDragListener() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$3JjX-mjpMIae2IeDQif1XY8OEkI
            @Override // android.view.View.OnDragListener
            public final boolean onDrag(View view, DragEvent dragEvent) {
                return ColorQSCustomizer.lambda$setContainer$0(view, dragEvent);
            }
        });
    }

    public void setQs(QS qs) {
        this.mQs = qs;
    }

    public void show(int i, int i2) {
        if (this.mIsShown) {
            return;
        }
        int[] locationOnScreen = this.mCustomizeContainer.getLocationOnScreen();
        this.mX = i - locationOnScreen[0];
        this.mY = i2 - locationOnScreen[1];
        MetricsLogger.visible(getContext(), 358);
        this.mIsShown = true;
        this.mOpening = true;
        initAdapter();
        setTileSpecs();
        setVisibility(0);
        this.mClipper.animateCircularClip(this.mX, this.mY, true, this.mExpandAnimationListener);
        lambda$preQueryTiles$1$ColorQSCustomizer();
        this.mNotifQsContainer.setCustomizerAnimating(true);
        this.mNotifQsContainer.setCustomizerShowing(true);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(this.mKeyguardCallback);
        updateNavColors();
    }

    public void showImmediately() {
        if (this.mIsShown) {
            return;
        }
        setVisibility(0);
        this.mIsShown = true;
        initAdapter();
        setTileSpecs();
        setCustomizing(true);
        lambda$preQueryTiles$1$ColorQSCustomizer();
        this.mNotifQsContainer.setCustomizerAnimating(false);
        this.mNotifQsContainer.setCustomizerShowing(true);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(this.mKeyguardCallback);
        updateNavColors();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: queryTiles, reason: merged with bridge method [inline-methods] */
    public void lambda$preQueryTiles$1$ColorQSCustomizer() {
        this.mTileQueryHelper.queryTiles(this.mHost);
    }

    public void preQueryTiles() {
        this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$miMaAW_aURLRFfTIcWlLLl9h9L0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$preQueryTiles$1$ColorQSCustomizer();
            }
        });
    }

    public void hide() {
        if (this.mIsShown) {
            MetricsLogger.hidden(getContext(), 358);
            this.mIsShown = false;
            this.mClosing = true;
            this.mOpening = false;
            setCustomizing(false);
            this.mToolbar.dismissPopupMenus();
            save();
            this.mClipper.animateCircularClip(this.mX, this.mY, false, this.mCollapseAnimationListener);
            this.mNotifQsContainer.setCustomizerAnimating(true);
            this.mNotifQsContainer.setCustomizerShowing(false);
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
            updateNavColors();
        }
    }

    public void hideImmediately() {
        if (this.mIsShown) {
            MetricsLogger.hidden(getContext(), 358);
            this.mIsShown = false;
            this.mOpening = false;
            this.mClosing = false;
            setCustomizing(false);
            this.mToolbar.dismissPopupMenus();
            save();
            setVisibility(8);
            this.mNotifQsContainer.setCustomizerAnimating(false);
            this.mRecyclerViewTop.setAdapter(this.mTileAdapter);
            this.mNotifQsContainer.setCustomizerAnimating(true);
            this.mNotifQsContainer.setCustomizerShowing(false);
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
            updateNavColors();
        }
    }

    @Override // android.view.View
    public boolean isShown() {
        return this.mIsShown;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCustomizing(boolean z) {
        this.mCustomizing = z;
        this.mQs.notifyCustomizeChanged();
    }

    public boolean isClosing() {
        return this.mClosing;
    }

    public boolean isCustomizing() {
        return this.mCustomizing || this.mOpening;
    }

    public void reset() {
        ArrayList<String> arrayList = new ArrayList<>();
        for (String str : QSTileHostHelper.getDefaultTileString(this.mContext).split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            arrayList.add(str);
        }
        this.mTileAdapter.resetTileSpecs(this.mHost, arrayList);
        updateTiles(arrayList, this.mTileQueryHelper.getAllTiles());
    }

    private void setTileSpecs() {
        ArrayList arrayList = new ArrayList();
        Iterator<QSTile> it = this.mHost.getTiles().iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getTileSpec());
        }
        this.mTileAdapter.setTileSpecs(arrayList);
        this.mRecyclerViewTop.setAdapter(this.mTileAdapter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        if (this.mTileQueryHelper.isFinished()) {
            this.mTileAdapter.saveSpecs(this.mHost);
        }
    }

    public void initAdapter() {
        this.mTileAdapter.setTilesChanged(false);
        this.mTileAdapterBottom.setTilesChanged(false);
    }

    private void updateTiles(ArrayList<String> arrayList, List<ColorTileQueryHelper.ColorTileInfo> list) {
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        for (String str : arrayList) {
            for (ColorTileQueryHelper.ColorTileInfo colorTileInfo : list) {
                if (str.equals(colorTileInfo.spec)) {
                    arrayList2.add(colorTileInfo);
                    break;
                }
            }
        }
        for (ColorTileQueryHelper.ColorTileInfo colorTileInfo2 : list) {
            if (!arrayList.contains(colorTileInfo2.spec)) {
                arrayList3.add(colorTileInfo2);
            }
        }
        onCurrentTilesChanged(arrayList2);
        onStockTilesChanged(arrayList3);
    }

    public void saveInstanceState(Bundle bundle) {
        if (this.mIsShown) {
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
        }
        bundle.putBoolean(EXTRA_QS_CUSTOMIZING, this.mCustomizing);
    }

    public void restoreInstanceState(Bundle bundle) {
        if (bundle.getBoolean(EXTRA_QS_CUSTOMIZING)) {
            setVisibility(0);
            addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.coloros.systemui.qs.customize.ColorQSCustomizer.6
                @Override // android.view.View.OnLayoutChangeListener
                public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    ColorQSCustomizer.this.removeOnLayoutChangeListener(this);
                    ColorQSCustomizer.this.showImmediately();
                }
            });
        }
    }

    public void setEditLocation(int i, int i2) {
        int[] locationOnScreen = this.mCustomizeContainer.getLocationOnScreen();
        this.mX = i - locationOnScreen[0];
        this.mY = i2 - locationOnScreen[1];
    }

    private void initClick() {
        this.mToolbar.initClick();
        this.mNavButton.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorQSCustomizer$gvLfN4IGqQjm3QskqI9hzb1wLfg
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initClick$2$ColorQSCustomizer(view);
            }
        });
    }

    public /* synthetic */ void lambda$initClick$2$ColorQSCustomizer(View view) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mNavButton clicked");
        hide();
    }

    @Override // com.coloros.systemui.qs.customize.ColorTileQueryHelper.ColorTileStateListener
    public void onCurrentTilesChanged(List<ColorTileQueryHelper.ColorTileInfo> list) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onCurrentTilesChanged:" + list);
        this.mTileAdapter.onTilesChanged(list);
    }

    @Override // com.coloros.systemui.qs.customize.ColorTileQueryHelper.ColorTileStateListener
    public void onStockTilesChanged(List<ColorTileQueryHelper.ColorTileInfo> list) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onStockTilesChanged:" + list);
        this.mTileAdapterBottom.onTilesChanged(list);
    }

    public void setKeyguardShowing(boolean z) {
        ColorQSDetailClipper colorQSDetailClipper;
        if (!z || (colorQSDetailClipper = this.mClipper) == null) {
            return;
        }
        colorQSDetailClipper.cancelAnimator();
    }
}
