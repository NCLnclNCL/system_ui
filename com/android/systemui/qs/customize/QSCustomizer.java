package com.android.systemui.qs.customize;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toolbar;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSDetailClipper;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.shared.system.BackgroundExecutor;
import com.android.systemui.statusbar.phone.LightBarController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NotificationsQuickSettingsContainer;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.customize.CustomizerToolBar;
import com.coloros.systemui.qs.customize.TileAdapterExt;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class QSCustomizer extends LinearLayout implements Toolbar.OnMenuItemClickListener {
    private static final String EXTRA_QS_CUSTOMIZING = "qs_customizing";
    private static final int MENU_RESET = 1;
    private static final String TAG = "QSCustomizer";
    private boolean isShown;
    private final BackgroundExecutor mBackgroundExecutor;
    private final QSDetailClipper mClipper;
    private boolean mClosing;
    private final Animator.AnimatorListener mCollapseAnimationListener;
    private boolean mCustomizing;
    private final Animator.AnimatorListener mExpandAnimationListener;
    private TextView mHeadTitle;
    private QSTileHost mHost;
    private boolean mIsShowingNavBackdrop;
    private final KeyguardMonitor.Callback mKeyguardCallback;
    private final GridLayoutManager mLayoutManager;
    private final LightBarController mLightBarController;
    private NotificationsQuickSettingsContainer mNotifQsContainer;
    private boolean mOpening;
    private QS mQs;
    private RecyclerView mRecyclerView;
    private TileAdapter mTileAdapter;
    private final TileQueryHelper mTileQueryHelper;
    private CustomizerToolBar mToolbar;
    private int mX;
    private int mY;

    public QSCustomizer(Context context, AttributeSet attributeSet) {
        super(new ContextThemeWrapper(context, R.style.edit_theme), attributeSet);
        this.mBackgroundExecutor = BackgroundExecutor.get();
        this.mKeyguardCallback = new KeyguardMonitor.Callback() { // from class: com.android.systemui.qs.customize.-$$Lambda$QSCustomizer$3vfG7yX5fYXedXKXha3UnPdNPyM
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public final void onKeyguardShowingChanged() {
                this.f$0.lambda$new$1$QSCustomizer();
            }
        };
        this.mExpandAnimationListener = new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.customize.QSCustomizer.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (QSCustomizer.this.isShown) {
                    QSCustomizer.this.setCustomizing(true);
                }
                QSCustomizer.this.mOpening = false;
                QSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                QSCustomizer.this.mOpening = false;
                QSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
            }
        };
        this.mCollapseAnimationListener = new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.customize.QSCustomizer.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (!QSCustomizer.this.isShown) {
                    QSCustomizer.this.setVisibility(8);
                }
                QSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
                QSCustomizer.this.mRecyclerView.setAdapter(QSCustomizer.this.mTileAdapter);
                QSCustomizer.this.mClosing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                if (!QSCustomizer.this.isShown) {
                    QSCustomizer.this.setVisibility(8);
                }
                QSCustomizer.this.mNotifQsContainer.setCustomizerAnimating(false);
                QSCustomizer.this.mClosing = false;
            }
        };
        LayoutInflater.from(getContext()).inflate(R.layout.qs_customize_panel_content, this);
        this.mClipper = new QSDetailClipper(findViewById(R.id.customize_container));
        this.mToolbar = (CustomizerToolBar) findViewById(R.id.customizer_toolbar);
        this.mRecyclerView = (RecyclerView) findViewById(android.R.id.list);
        findViewById(R.id.customizer_nav).setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.qs.customize.QSCustomizer.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                QSCustomizer.this.hide();
            }
        });
        this.mTileAdapter = new TileAdapter(getContext());
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mTileQueryHelper = new TileQueryHelper(context, this.mTileAdapter);
            this.mHeadTitle = (TextView) findViewById(R.id.customizer_title);
        } else {
            this.mTileQueryHelper = new TileQueryHelper(context, this.mTileAdapter);
        }
        this.mRecyclerView.setAdapter(this.mTileAdapter);
        this.mTileAdapter.getItemTouchHelper().attachToRecyclerView(this.mRecyclerView);
        int integer = context.getResources().getInteger(R.integer.quick_settings_num_columns);
        this.mLayoutManager = new GridLayoutManager(getContext(), integer);
        this.mLayoutManager.setSpanSizeLookup(this.mTileAdapter.getSizeLookup());
        this.mRecyclerView.setLayoutManager(this.mLayoutManager);
        TileAdapterExt.getInstance().updateColume(integer);
        this.mRecyclerView.addItemDecoration(this.mTileAdapter.getItemDecoration());
        DefaultItemAnimator defaultItemAnimator = new DefaultItemAnimator();
        defaultItemAnimator.setMoveDuration(150L);
        this.mRecyclerView.setItemAnimator(defaultItemAnimator);
        this.mLightBarController = (LightBarController) Dependency.get(LightBarController.class);
        updateNavBackDrop(getResources().getConfiguration());
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateNavBackDrop(configuration);
        updateResources();
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mHeadTitle.setTypeface(Typeface.DEFAULT);
        }
    }

    private void updateResources() {
        ((ViewGroup) findViewById(R.id.customize_container)).setPadding(0, this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_quick_qs_offset_height), 0, 0);
        int integer = this.mContext.getResources().getInteger(R.integer.quick_settings_num_columns);
        this.mLayoutManager.setSpanCount(integer);
        this.mLayoutManager.setSpanSizeLookup(this.mTileAdapter.getSizeLookup());
        this.mRecyclerView.setLayoutManager(this.mLayoutManager);
        TileAdapterExt.getInstance().updateColume(integer);
    }

    private void updateNavBackDrop(Configuration configuration) {
        View viewFindViewById = findViewById(R.id.nav_bar_background);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mIsShowingNavBackdrop = configuration.smallestScreenWidthDp >= 600 || configuration.orientation != 2;
        } else {
            this.mIsShowingNavBackdrop = StatusBarUtils.isNavBarBelow(this.mContext);
        }
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(this.mIsShowingNavBackdrop ? 0 : 8);
        }
        updateNavColors();
    }

    private void updateNavColors() {
        this.mLightBarController.setQsCustomizing(this.mIsShowingNavBackdrop && this.isShown);
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
        this.mTileAdapter.setHost(qSTileHost);
    }

    public void setContainer(NotificationsQuickSettingsContainer notificationsQuickSettingsContainer) {
        this.mNotifQsContainer = notificationsQuickSettingsContainer;
    }

    public void setQs(QS qs) {
        this.mQs = qs;
    }

    public void show(int i, int i2) {
        if (this.isShown) {
            return;
        }
        int[] locationOnScreen = findViewById(R.id.customize_container).getLocationOnScreen();
        this.mX = i - locationOnScreen[0];
        this.mY = i2 - locationOnScreen[1];
        MetricsLogger.visible(getContext(), 358);
        this.isShown = true;
        this.mOpening = true;
        setTileSpecs();
        setVisibility(0);
        this.mClipper.animateCircularClip(this.mX, this.mY, true, this.mExpandAnimationListener);
        queryTiles();
        this.mNotifQsContainer.setCustomizerAnimating(true);
        this.mNotifQsContainer.setCustomizerShowing(true);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(this.mKeyguardCallback);
        updateNavColors();
    }

    public void showImmediately() {
        if (this.isShown) {
            return;
        }
        setVisibility(0);
        this.mClipper.showBackground();
        this.isShown = true;
        setTileSpecs();
        setCustomizing(true);
        queryTiles();
        this.mNotifQsContainer.setCustomizerAnimating(false);
        this.mNotifQsContainer.setCustomizerShowing(true);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(this.mKeyguardCallback);
        updateNavColors();
    }

    private void queryTiles() {
        this.mTileQueryHelper.queryTiles(this.mHost);
    }

    public void preQueryTiles() {
        this.mBackgroundExecutor.submit(new Runnable() { // from class: com.android.systemui.qs.customize.-$$Lambda$QSCustomizer$kEhzOhJtmx8YvOsktaPeIUC6SQY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$preQueryTiles$0$QSCustomizer();
            }
        });
    }

    public /* synthetic */ void lambda$preQueryTiles$0$QSCustomizer() {
        Looper.prepare();
        queryTiles();
        Looper.loop();
    }

    public void hide() {
        if (this.isShown) {
            MetricsLogger.hidden(getContext(), 358);
            this.isShown = false;
            this.mClosing = true;
            this.mOpening = false;
            this.mToolbar.dismissPopupMenus();
            setCustomizing(false);
            save();
            this.mClipper.animateCircularClip(this.mX, this.mY, false, this.mCollapseAnimationListener);
            this.mNotifQsContainer.setCustomizerAnimating(true);
            this.mNotifQsContainer.setCustomizerShowing(false);
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
            updateNavColors();
        }
    }

    public void hideImmediately() {
        if (this.isShown) {
            MetricsLogger.hidden(getContext(), 358);
            this.isShown = false;
            this.mOpening = false;
            this.mClosing = false;
            this.mToolbar.dismissPopupMenus();
            setCustomizing(false);
            save();
            setVisibility(8);
            this.mNotifQsContainer.setCustomizerAnimating(false);
            this.mRecyclerView.setAdapter(this.mTileAdapter);
            this.mNotifQsContainer.setCustomizerAnimating(true);
            this.mNotifQsContainer.setCustomizerShowing(false);
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
            updateNavColors();
        }
    }

    @Override // android.view.View
    public boolean isShown() {
        return this.isShown;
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

    @Override // android.widget.Toolbar.OnMenuItemClickListener
    public boolean onMenuItemClick(MenuItem menuItem) {
        if (menuItem.getItemId() != 1) {
            return false;
        }
        MetricsLogger.action(getContext(), 359);
        reset();
        return false;
    }

    public void reset() {
        ArrayList arrayList = new ArrayList();
        for (String str : this.mContext.getString(R.string.quick_settings_tiles_default).split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            arrayList.add(str);
        }
        this.mTileAdapter.resetTileSpecs(this.mHost, arrayList);
    }

    private void setTileSpecs() {
        ArrayList arrayList = new ArrayList();
        Iterator<QSTile> it = this.mHost.getTiles().iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getTileSpec());
        }
        this.mTileAdapter.setTileSpecs(arrayList);
        this.mRecyclerView.setAdapter(this.mTileAdapter);
    }

    private void save() {
        if (this.mTileQueryHelper.isFinished()) {
            this.mTileAdapter.saveSpecs(this.mHost);
        }
    }

    public void saveInstanceState(Bundle bundle) {
        if (this.isShown) {
            ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardCallback);
        }
        bundle.putBoolean(EXTRA_QS_CUSTOMIZING, this.mCustomizing);
    }

    public void restoreInstanceState(Bundle bundle) {
        if (bundle.getBoolean(EXTRA_QS_CUSTOMIZING)) {
            setVisibility(0);
            addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.systemui.qs.customize.QSCustomizer.2
                @Override // android.view.View.OnLayoutChangeListener
                public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    QSCustomizer.this.removeOnLayoutChangeListener(this);
                    QSCustomizer.this.showImmediately();
                }
            });
        }
    }

    public void setEditLocation(int i, int i2) {
        int[] locationOnScreen = findViewById(R.id.customize_container).getLocationOnScreen();
        this.mX = i - locationOnScreen[0];
        this.mY = i2 - locationOnScreen[1];
    }

    public /* synthetic */ void lambda$new$1$QSCustomizer() {
        if (isAttachedToWindow() && ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isShowing() && !this.mOpening) {
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                hide();
            } else {
                hideImmediately();
            }
        }
    }
}
