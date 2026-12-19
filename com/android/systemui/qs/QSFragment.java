package com.android.systemui.qs;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.SparseArray;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.phone.NotificationsQuickSettingsContainer;
import com.android.systemui.statusbar.policy.RemoteInputQuickSettingsDisabler;
import com.android.systemui.util.InjectionInflationController;
import com.android.systemui.util.LifecycleFragment;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.qs.ColorQSBottomImpl;
import com.coloros.systemui.qs.ColorQSContainerImpl;
import com.coloros.systemui.qs.ColorQSExpandImpl;
import com.coloros.systemui.qs.SuperPowerSaveHelper;
import com.coloros.systemui.qs.customize.ColorQSCustomizer;
import com.coloros.systemui.qs.helper.IQSFragmentHelper;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class QSFragment extends LifecycleFragment implements QS, CommandQueue.Callbacks {
    private static final boolean DEBUG = false;
    private static final String EXTRA_EXPANDED = "expanded";
    private static final String EXTRA_FOOTER_STATE = "footer_state";
    private static final String EXTRA_LISTENING = "listening";
    private static final String TAG = "QS";
    private QSContainerImpl mContainer;
    private long mDelay;
    private QSFooter mFooter;
    protected QuickStatusBarHeader mHeader;
    private boolean mHeaderAnimating;
    private final QSTileHost mHost;
    private final InjectionInflationController mInjectionInflater;
    private boolean mKeyguardShowing;
    private int mLayoutDirection;
    private boolean mListening;
    private QS.HeightListener mPanelView;
    private QSAnimator mQSAnimator;
    private ColorQSCustomizer mQSCustomizer;
    private QSDetail mQSDetail;
    protected QSPanel mQSPanel;
    private boolean mQsDisabled;
    private boolean mQsExpanded;
    private final RemoteInputQuickSettingsDisabler mRemoteInputQuickSettingsDisabler;
    private boolean mStackScrollerOverscrolling;
    private final Rect mQsBounds = new Rect();
    private float mLastQSExpansion = -1.0f;
    public IQSFragmentHelper mQSFragmentHelper = (IQSFragmentHelper) ColorOSSystemUiManager.getInstance().getComponent(IQSFragmentHelper.class);
    private final ViewTreeObserver.OnPreDrawListener mStartHeaderSlidingIn = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.qs.QSFragment.3
        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            QSFragment.this.getView().getViewTreeObserver().removeOnPreDrawListener(this);
            QSFragment.this.getView().animate().translationY(0.0f).setStartDelay(QSFragment.this.mDelay).setDuration(448L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setListener(QSFragment.this.mAnimateHeaderSlidingInListener).start();
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                QSFragment.this.getView().setY(-QSFragment.this.mHeader.getHeight());
                return true;
            }
            QSFragment.this.getView().setY((-QSFragment.this.mHeader.getHeight()) - QSFragment.this.mQSFragmentHelper.getQSBottom().getHeight());
            return true;
        }
    };
    private final Animator.AnimatorListener mAnimateHeaderSlidingInListener = new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.QSFragment.4
        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            QSFragment.this.mHeaderAnimating = false;
            QSFragment.this.updateQsState();
        }
    };

    @Override // com.android.systemui.plugins.qs.QS
    public void setHasNotifications(boolean z) {
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setHeaderClickable(boolean z) {
    }

    @Inject
    public QSFragment(RemoteInputQuickSettingsDisabler remoteInputQuickSettingsDisabler, InjectionInflationController injectionInflationController, Context context, QSTileHost qSTileHost) {
        this.mRemoteInputQuickSettingsDisabler = remoteInputQuickSettingsDisabler;
        this.mInjectionInflater = injectionInflationController;
        ((CommandQueue) SysUiServiceProvider.getComponent(context, CommandQueue.class)).observe(getLifecycle(), this);
        this.mHost = qSTileHost;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, @Nullable ViewGroup viewGroup, Bundle bundle) {
        return this.mInjectionInflater.injectable(layoutInflater.cloneInContext(new ContextThemeWrapper(getContext(), R.style.qs_theme))).inflate(R.layout.qs_panel, viewGroup, false);
    }

    @Override // android.app.Fragment
    public void onViewCreated(View view, @Nullable Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mQSPanel = (QSPanel) view.findViewById(R.id.quick_settings_panel);
        this.mQSDetail = (QSDetail) view.findViewById(R.id.qs_detail);
        this.mHeader = (QuickStatusBarHeader) view.findViewById(R.id.header);
        this.mFooter = (QSFooter) view.findViewById(R.id.qs_footer);
        this.mQSDetail.setQsPanel(this.mQSPanel, this.mHeader, (View) this.mFooter);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mContainer = (QSContainerImpl) view.findViewById(R.id.quick_settings_container);
            this.mQSAnimator = new QSAnimator(this, (QuickQSPanel) this.mHeader.findViewById(R.id.quick_qs_panel), this.mQSPanel);
        } else {
            this.mQSFragmentHelper.setQsBottom((ColorQSBottomImpl) view.findViewById(R.id.qs_bottom));
            this.mQSFragmentHelper.setQsAnimator(new ColorQSAnimator(this, (QuickQSPanel) this.mHeader.findViewById(R.id.quick_qs_panel), this.mQSPanel));
            this.mQSFragmentHelper.setQsContainer((ColorQSContainerImpl) view.findViewById(R.id.quick_settings_container));
            this.mQSFragmentHelper.setQsExpand((ColorQSExpandImpl) view.findViewById(R.id.qs_expand));
        }
        this.mQSCustomizer = (ColorQSCustomizer) view.findViewById(R.id.qs_customize);
        this.mQSCustomizer.setQs(this);
        if (bundle != null) {
            setExpanded(bundle.getBoolean(EXTRA_EXPANDED));
            setListening(bundle.getBoolean(EXTRA_LISTENING));
            setEditLocation(view);
            this.mQSCustomizer.restoreInstanceState(bundle);
            if (this.mQsExpanded) {
                this.mQSPanel.getTileLayout().restoreInstanceState(bundle);
            }
        }
        setHost(this.mHost);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            SuperPowerSaveHelper.getInstance().setQSTileHost(this.mHost);
        }
        if (Util.isLeftHoleExist() && bundle != null && bundle.containsKey(EXTRA_FOOTER_STATE)) {
            Object obj = this.mFooter;
            if (obj instanceof View) {
                ((View) obj).restoreHierarchyState(bundle.getSparseParcelableArray(EXTRA_FOOTER_STATE));
            }
        }
    }

    @Override // com.android.systemui.util.LifecycleFragment, android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.mListening) {
            setListening(false);
        }
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putBoolean(EXTRA_EXPANDED, this.mQsExpanded);
        bundle.putBoolean(EXTRA_LISTENING, this.mListening);
        this.mQSCustomizer.saveInstanceState(bundle);
        if (this.mQsExpanded) {
            this.mQSPanel.getTileLayout().saveInstanceState(bundle);
        }
        if (Util.isLeftHoleExist()) {
            SparseArray<Parcelable> sparseArray = new SparseArray<>();
            Object obj = this.mFooter;
            if (obj instanceof View) {
                ((View) obj).saveHierarchyState(sparseArray);
            }
            bundle.putSparseParcelableArray(EXTRA_FOOTER_STATE, sparseArray);
        }
    }

    @VisibleForTesting
    boolean isListening() {
        return this.mListening;
    }

    @VisibleForTesting
    boolean isExpanded() {
        return this.mQsExpanded;
    }

    @Override // com.android.systemui.plugins.qs.QS
    public View getHeader() {
        return this.mHeader;
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setPanelView(QS.HeightListener heightListener) {
        this.mPanelView = heightListener;
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        setEditLocation(getView());
        if (configuration.getLayoutDirection() != this.mLayoutDirection) {
            this.mLayoutDirection = configuration.getLayoutDirection();
            QSAnimator qSAnimator = this.mQSAnimator;
            if (qSAnimator != null) {
                qSAnimator.onRtlChanged();
            }
            if (ColorOSFeatureOption.isColorOSQuickSettings() && this.mQSFragmentHelper.getQSAnimator() != null) {
                this.mQSFragmentHelper.getQSAnimator().onRtlChanged();
            }
        }
        updateQsState();
        this.mQSFragmentHelper.updateBrightnessVisible(Util.isLandscape(getContext()), this.mQSCustomizer.isCustomizing());
        this.mHeader.setCustomizer(this.mQSCustomizer.isCustomizing());
    }

    private void setEditLocation(View view) {
        View viewFindViewById = view.findViewById(android.R.id.edit);
        int[] locationOnScreen = viewFindViewById.getLocationOnScreen();
        this.mQSCustomizer.setEditLocation(locationOnScreen[0] + (viewFindViewById.getWidth() / 2), locationOnScreen[1] + (viewFindViewById.getHeight() / 2));
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setContainer(ViewGroup viewGroup) {
        if (viewGroup instanceof NotificationsQuickSettingsContainer) {
            this.mQSCustomizer.setContainer((NotificationsQuickSettingsContainer) viewGroup);
        }
    }

    @Override // com.android.systemui.plugins.qs.QS
    public boolean isCustomizing() {
        return this.mQSCustomizer.isCustomizing();
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mQSPanel.setHost(qSTileHost, this.mQSCustomizer);
        this.mHeader.setQSPanel(this.mQSPanel);
        this.mFooter.setQSPanel(this.mQSPanel);
        this.mQSDetail.setHost(qSTileHost);
        QSAnimator qSAnimator = this.mQSAnimator;
        if (qSAnimator != null) {
            qSAnimator.setHost(qSTileHost);
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mQSFragmentHelper.getQSBottom().setQSPanel(this.mQSPanel);
            this.mQSFragmentHelper.getQSAnimator().setHost(qSTileHost);
            this.mQSFragmentHelper.getQsExpand().setQSPanel(this.mQSPanel);
            this.mQSFragmentHelper.getQsExpand().setQsDetail(this.mQSDetail);
            this.mQSFragmentHelper.getQsExpand().setHost(qSTileHost);
            if (FeatureOption.isLightOs()) {
                return;
            }
            this.mQSCustomizer.preQueryTiles();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void disable(int i, int i2, int i3, boolean z) {
        if (i != getContext().getDisplayId()) {
            return;
        }
        int iAdjustDisableFlags = this.mRemoteInputQuickSettingsDisabler.adjustDisableFlags(i3);
        boolean z2 = (iAdjustDisableFlags & 1) != 0;
        if (z2 == this.mQsDisabled) {
            return;
        }
        this.mQsDisabled = z2;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mContainer.disable(i2, iAdjustDisableFlags, z);
        } else {
            this.mQSFragmentHelper.getQsContainer().disable(i2, iAdjustDisableFlags, z);
        }
        this.mHeader.disable(i2, iAdjustDisableFlags, z);
        this.mFooter.disable(i2, iAdjustDisableFlags, z);
        updateQsState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateQsState() {
        boolean z = true;
        int i = 0;
        boolean z2 = this.mQsExpanded || this.mStackScrollerOverscrolling || this.mHeaderAnimating;
        this.mQSPanel.setExpanded(this.mQsExpanded);
        this.mQSDetail.setExpanded(this.mQsExpanded);
        this.mHeader.setVisibility((this.mQsExpanded || !this.mKeyguardShowing || this.mHeaderAnimating) ? 0 : 4);
        this.mHeader.setExpanded((this.mKeyguardShowing && !this.mHeaderAnimating) || (this.mQsExpanded && !this.mStackScrollerOverscrolling));
        this.mFooter.setVisibility((this.mQsDisabled || !(this.mQsExpanded || !this.mKeyguardShowing || this.mHeaderAnimating)) ? 4 : 0);
        this.mFooter.setExpanded((this.mKeyguardShowing && !this.mHeaderAnimating) || (this.mQsExpanded && !this.mStackScrollerOverscrolling));
        this.mQSPanel.setVisibility((this.mQsDisabled || !z2) ? 4 : 0);
        ColorQSExpandImpl qsExpand = this.mQSFragmentHelper.getQsExpand();
        if ((!this.mKeyguardShowing || this.mHeaderAnimating) && (!this.mQsExpanded || this.mStackScrollerOverscrolling)) {
            z = false;
        }
        qsExpand.setExpanded(z);
        this.mQSFragmentHelper.getQsExpand().setVisibility((this.mQsDisabled || Util.isLandscape(getContext()) || !(this.mQsExpanded || !this.mKeyguardShowing || this.mHeaderAnimating)) ? 4 : 0);
        ColorQSBottomImpl qSBottom = this.mQSFragmentHelper.getQSBottom();
        if (this.mQsDisabled || (!this.mQsExpanded && this.mKeyguardShowing && !this.mHeaderAnimating)) {
            i = 4;
        }
        qSBottom.setVisibility(i);
    }

    public QSPanel getQsPanel() {
        return this.mQSPanel;
    }

    public QSFooter getFooter() {
        return this.mFooter;
    }

    public ColorQSCustomizer getCustomizer() {
        return this.mQSCustomizer;
    }

    @Override // com.android.systemui.plugins.qs.QS
    public boolean isShowingDetail() {
        return this.mQSPanel.isShowingCustomize() || this.mQSDetail.isShowingDetail();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, "QS", "StatusBarEvent--onInterceptTouchEvent--isCustomizing(): " + isCustomizing() + "--event: " + motionEvent);
        return isCustomizing();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setExpanded(boolean z) {
        this.mQsExpanded = z;
        this.mQSPanel.setListening(this.mListening, this.mQsExpanded);
        updateQsState();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setKeyguardShowing(boolean z) {
        this.mKeyguardShowing = z;
        this.mLastQSExpansion = -1.0f;
        QSAnimator qSAnimator = this.mQSAnimator;
        if (qSAnimator != null) {
            qSAnimator.setOnKeyguard(z);
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mQSFragmentHelper.getQSBottom().setKeyguardShowing(z);
            this.mQSFragmentHelper.getQSAnimator().setOnKeyguard(z);
            this.mQSCustomizer.setKeyguardShowing(z);
        }
        this.mFooter.setKeyguardShowing(z);
        updateQsState();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setOverscrolling(boolean z) {
        this.mStackScrollerOverscrolling = z;
        updateQsState();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setListening(boolean z) {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            if (this.mListening == z) {
                return;
            }
            this.mQSFragmentHelper.getQsContainer().setListening(z);
            this.mQSFragmentHelper.getQsExpand().setListening(z);
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setQsListening(z);
            if (z) {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setDisplayColorInQS();
            } else {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).resetDisplayColor();
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "QS", "setListening " + z);
        this.mListening = z;
        this.mHeader.setListening(z);
        this.mFooter.setListening(z);
        this.mQSPanel.setListening(this.mListening, this.mQsExpanded);
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setHeaderListening(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "QS", "setHeaderListening " + z);
        this.mHeader.setListening(z);
        this.mFooter.setListening(z);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mQSFragmentHelper.getQsContainer().setListening(z);
            this.mQSFragmentHelper.getQsExpand().setListening(z);
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setQsListening(z);
            if (z) {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setDisplayColorInQS();
            } else {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).resetDisplayColor();
            }
        }
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setQsExpansion(float f, float f2) {
        int bottom;
        if (this.mQsDisabled || getQsMinExpansionHeight() > 0) {
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mContainer.setExpansion(f);
            } else {
                this.mQSFragmentHelper.getQsContainer().setExpansion(f);
            }
            float f3 = f - 1.0f;
            if (!this.mHeaderAnimating) {
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    View view = getView();
                    if (this.mKeyguardShowing) {
                        f2 = this.mHeader.getHeight() * f3;
                    }
                    view.setTranslationY(f2);
                } else {
                    int height = this.mHeader.getHeight() + this.mQSFragmentHelper.getQSBottom().getHeight();
                    View view2 = getView();
                    if (this.mKeyguardShowing) {
                        f2 = height * f3;
                    }
                    view2.setTranslationY(f2);
                }
            }
            if (f == this.mLastQSExpansion) {
                return;
            }
            this.mLastQSExpansion = f;
            boolean z = f == 1.0f;
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                bottom = (this.mQSPanel.getBottom() - this.mHeader.getBottom()) + this.mHeader.getPaddingBottom() + this.mFooter.getHeight();
            } else {
                bottom = (this.mQSPanel.getBottom() - this.mHeader.getBottom()) + this.mHeader.getPaddingBottom();
                this.mFooter.setTranslation(this.mKeyguardShowing, f3, bottom, f);
                this.mQSFragmentHelper.getQSBottom().setExpansion(this.mKeyguardShowing ? 1.0f : f);
                this.mQSFragmentHelper.getQsExpand().setExpansion(this.mKeyguardShowing ? 1.0f : f);
                this.mQSFragmentHelper.getQsExpand().setTranslationY(this.mKeyguardShowing ? bottom * f3 : 0.0f);
                this.mHeader.setTranslationY(this.mKeyguardShowing ? f3 * bottom : 0.0f);
            }
            float f4 = f3 * bottom;
            this.mHeader.setExpansion(this.mKeyguardShowing, f, f4);
            this.mFooter.setExpansion(this.mKeyguardShowing ? 1.0f : f);
            this.mQSPanel.getQsTileRevealController().setExpansion(f);
            this.mQSPanel.getTileLayout().setExpansion(f);
            this.mQSPanel.setTranslationY(f4);
            this.mQSDetail.setFullyExpanded(z);
            if (!z && !ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mQsBounds.top = (int) (-this.mQSPanel.getTranslationY());
                this.mQsBounds.right = this.mQSPanel.getWidth();
                this.mQsBounds.bottom = this.mQSPanel.getHeight();
                this.mQSPanel.setClipBounds(this.mQsBounds);
            } else {
                this.mQSPanel.setClipBounds(null);
            }
            QSAnimator qSAnimator = this.mQSAnimator;
            if (qSAnimator != null) {
                qSAnimator.setPosition(f);
            }
            if (!ColorOSFeatureOption.isColorOSQuickSettings() || this.mQSFragmentHelper.getQSAnimator() == null) {
                return;
            }
            this.mQSFragmentHelper.getQSAnimator().setPosition(f);
        }
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void animateHeaderSlidingIn(long j) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "QS", "animateHeaderSlidingIn");
        if (this.mQsExpanded) {
            return;
        }
        ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setDisplayColorInQS();
        this.mHeaderAnimating = true;
        this.mDelay = j;
        getView().getViewTreeObserver().addOnPreDrawListener(this.mStartHeaderSlidingIn);
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void animateHeaderSlidingOut() {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            setHeaderListening(false);
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).resetDisplayColor();
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "QS", "animateHeaderSlidingOut setHeaderListening false");
        this.mHeaderAnimating = true;
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            getView().animate().y((-this.mHeader.getHeight()) - this.mQSFragmentHelper.getQSBottom().getHeight()).setStartDelay(0L).setDuration(360L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.QSFragment.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (QSFragment.this.getView() != null) {
                        QSFragment.this.getView().animate().setListener(null);
                    }
                    QSFragment.this.mHeaderAnimating = false;
                    QSFragment.this.updateQsState();
                }
            }).start();
        } else {
            getView().animate().y(-this.mHeader.getHeight()).setStartDelay(0L).setDuration(360L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.QSFragment.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (QSFragment.this.getView() != null) {
                        QSFragment.this.getView().animate().setListener(null);
                    }
                    QSFragment.this.mHeaderAnimating = false;
                    QSFragment.this.updateQsState();
                }
            }).start();
        }
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setExpandClickListener(View.OnClickListener onClickListener) {
        this.mFooter.setExpandClickListener(onClickListener);
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void closeDetail() {
        this.mQSPanel.closeDetail();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void notifyCustomizeChanged() {
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mContainer.updateExpansion();
        } else {
            this.mQSFragmentHelper.getQsContainer().updateExpansion();
            if (getContext() != null) {
                this.mQSFragmentHelper.updateBrightnessVisible(Util.isLandscape(getContext()), this.mQSCustomizer.isCustomizing());
                this.mHeader.setCustomizer(this.mQSCustomizer.isCustomizing());
            }
        }
        this.mQSPanel.setVisibility(!this.mQSCustomizer.isCustomizing() ? 0 : 4);
        this.mFooter.setVisibility(this.mQSCustomizer.isCustomizing() ? 4 : 0);
        this.mPanelView.onQsHeightChanged();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public int getDesiredHeight() {
        if (this.mQSCustomizer.isCustomizing()) {
            return getView().getHeight();
        }
        if (this.mQSDetail.isClosingDetail()) {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mQSPanel.getLayoutParams();
            return layoutParams.topMargin + layoutParams.bottomMargin + this.mQSPanel.getMeasuredHeight() + getView().getPaddingBottom();
        }
        return getView().getMeasuredHeight();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void setHeightOverride(int i) {
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mContainer.setHeightOverride(i);
        } else {
            this.mQSFragmentHelper.getQsContainer().setHeightOverride(i);
        }
    }

    @Override // com.android.systemui.plugins.qs.QS
    public int getQsMinExpansionHeight() {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            return this.mHeader.getHeight() + this.mQSFragmentHelper.getQSBottom().getHeight();
        }
        return this.mHeader.getHeight();
    }

    @Override // com.android.systemui.plugins.qs.QS
    public void hideImmediately() {
        getView().animate().cancel();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            getView().setY(-this.mHeader.getHeight());
        } else {
            getView().setY((-this.mHeader.getHeight()) - this.mQSFragmentHelper.getQSBottom().getHeight());
        }
    }
}
