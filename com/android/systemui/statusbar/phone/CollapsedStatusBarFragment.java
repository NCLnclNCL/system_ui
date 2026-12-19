package com.android.systemui.statusbar.phone;

import android.app.Fragment;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.LinearLayout;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.policy.EncryptionHelper;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class CollapsedStatusBarFragment extends Fragment implements CommandQueue.Callbacks, StatusBarStateController.StateListener {
    private static final String EXTRA_PANEL_STATE = "panel_state";
    public static final int FADE_IN_DELAY = 50;
    public static final int FADE_IN_DURATION = 320;
    public static final String STATUS_BAR_ICON_MANAGER_TAG = "status_bar_icon_manager";
    public static final String TAG = "CollapsedStatusBarFragment";
    private boolean mBouncerShowing;
    private View mCenteredIconArea;
    private View mClockView;
    private CommandQueue mCommandQueue;
    private StatusBarIconController.DarkIconManager mDarkIconManager;
    private int mDisabled1;
    private KeyguardMonitor mKeyguardMonitor;
    private NetworkController mNetworkController;
    private View mNotificationIconAreaInner;
    private View mOperatorNameFrame;
    private PhoneStatusBarView mStatusBar;
    private StatusBar mStatusBarComponent;
    private StatusBarStateController mStatusBarStateController;
    private LinearLayout mSystemIconArea;
    private ICollapsedStatusBarFragmentHelper mStatusBarHelper = (ICollapsedStatusBarFragmentHelper) ColorOSSystemUiManager.getInstance().getComponent(ICollapsedStatusBarFragmentHelper.class);
    private NetworkController.SignalCallback mSignalCallback = new NetworkController.SignalCallback() { // from class: com.android.systemui.statusbar.phone.CollapsedStatusBarFragment.1
        @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
        public void setIsAirplaneMode(NetworkController.IconState iconState) {
            CollapsedStatusBarFragment.this.mCommandQueue.recomputeDisableFlags(CollapsedStatusBarFragment.this.getContext().getDisplayId(), true);
        }
    };

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mNetworkController = (NetworkController) Dependency.get(NetworkController.class);
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mStatusBarComponent = (StatusBar) SysUiServiceProvider.getComponent(getContext(), StatusBar.class);
        this.mCommandQueue = (CommandQueue) SysUiServiceProvider.getComponent(getContext(), CommandQueue.class);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (ColorOSFeatureOption.isColorOSStyle() && StatusBarUtils.getScreenHoleWidth() > 0) {
            return layoutInflater.inflate(R.layout.status_bar_with_hole, viewGroup, false);
        }
        return layoutInflater.inflate(R.layout.status_bar, viewGroup, false);
    }

    @Override // android.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mStatusBar = (PhoneStatusBarView) view;
        if (bundle != null && bundle.containsKey(EXTRA_PANEL_STATE)) {
            this.mStatusBar.restoreHierarchyState(bundle.getSparseParcelableArray(EXTRA_PANEL_STATE));
        }
        this.mDarkIconManager = new StatusBarIconController.DarkIconManager((LinearLayout) view.findViewById(R.id.statusIcons));
        this.mDarkIconManager.setShouldLog(true);
        ((StatusBarIconController) Dependency.get(StatusBarIconController.class)).addIconGroup(this.mDarkIconManager);
        this.mSystemIconArea = (LinearLayout) this.mStatusBar.findViewById(R.id.system_icon_area);
        this.mClockView = this.mStatusBar.findViewById(R.id.clock);
        ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper = this.mStatusBarHelper;
        if (iCollapsedStatusBarFragmentHelper != null) {
            iCollapsedStatusBarFragmentHelper.setContentDescriptionType(this.mClockView, getString(R.string.accessibility_type_statubar));
        }
        showSystemIconArea(false);
        showClock(false);
        initEmergencyCryptkeeperText();
        initOperatorName();
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        SparseArray<? extends Parcelable> sparseArray = new SparseArray<>();
        this.mStatusBar.saveHierarchyState(sparseArray);
        bundle.putSparseParcelableArray(EXTRA_PANEL_STATE, sparseArray);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.mCommandQueue.addCallback((CommandQueue.Callbacks) this);
        this.mStatusBarStateController.addCallback(this);
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.mCommandQueue.removeCallback((CommandQueue.Callbacks) this);
        this.mStatusBarStateController.removeCallback(this);
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        ((StatusBarIconController) Dependency.get(StatusBarIconController.class)).removeIconGroup(this.mDarkIconManager);
        if (this.mNetworkController.hasEmergencyCryptKeeperText()) {
            this.mNetworkController.removeCallback(this.mSignalCallback);
        }
    }

    public void initNotificationIconArea(NotificationIconAreaController notificationIconAreaController) {
        ViewGroup viewGroup = (ViewGroup) this.mStatusBar.findViewById(R.id.notification_icon_area);
        this.mNotificationIconAreaInner = notificationIconAreaController.getNotificationInnerAreaView();
        if (this.mNotificationIconAreaInner.getParent() != null) {
            ((ViewGroup) this.mNotificationIconAreaInner.getParent()).removeView(this.mNotificationIconAreaInner);
        }
        viewGroup.addView(this.mNotificationIconAreaInner);
        ViewGroup viewGroup2 = (ViewGroup) this.mStatusBar.findViewById(R.id.centered_icon_area);
        this.mCenteredIconArea = notificationIconAreaController.getCenteredNotificationAreaView();
        if (this.mCenteredIconArea.getParent() != null) {
            ((ViewGroup) this.mCenteredIconArea.getParent()).removeView(this.mCenteredIconArea);
        }
        viewGroup2.addView(this.mCenteredIconArea);
        showNotificationIconArea(false);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void disable(int i, int i2, int i3, boolean z) {
        ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper;
        if (i != getContext().getDisplayId()) {
            return;
        }
        int iAdjustDisableFlags = adjustDisableFlags(i2);
        int i4 = this.mDisabled1 ^ iAdjustDisableFlags;
        this.mDisabled1 = iAdjustDisableFlags;
        if ((i4 & 1048576) != 0) {
            if ((1048576 & iAdjustDisableFlags) != 0) {
                hideSystemIconArea(z);
                if (!ColorOSFeatureOption.isColorOSStyle()) {
                    hideOperatorName(z);
                }
            } else {
                showSystemIconArea(z);
                if (!ColorOSFeatureOption.isColorOSStyle()) {
                    showOperatorName(z);
                }
            }
        }
        if ((i4 & 131072) != 0) {
            if ((131072 & iAdjustDisableFlags) != 0) {
                hideNotificationIconArea(z);
                ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper2 = this.mStatusBarHelper;
                if (iCollapsedStatusBarFragmentHelper2 != null && iCollapsedStatusBarFragmentHelper2.isSureShowNotificationIconAreaDelay()) {
                    this.mStatusBarHelper.setNotificationIconAreaDelay(false);
                }
            } else {
                ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper3 = this.mStatusBarHelper;
                if (iCollapsedStatusBarFragmentHelper3 != null) {
                    iCollapsedStatusBarFragmentHelper3.showNotificationIconAreaDelayOrNot(this.mStatusBarComponent, this.mNotificationIconAreaInner, this.mCenteredIconArea, z, this.mKeyguardMonitor);
                } else {
                    showNotificationIconArea(z);
                }
            }
        }
        if ((i4 & 8388608) != 0 || this.mClockView.getVisibility() != clockHiddenMode()) {
            if ((8388608 & iAdjustDisableFlags) != 0) {
                hideClock(!ColorOSFeatureOption.isColorOSStyle() && z);
            } else {
                showClock(z);
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle() && ((this.mStatusBarStateController.getState() == 1 || this.mStatusBarStateController.getState() == 2) && this.mClockView.getVisibility() == 8)) {
            showOperatorName(z);
        } else {
            hideOperatorName(false);
            ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper4 = this.mStatusBarHelper;
            if (iCollapsedStatusBarFragmentHelper4 != null && iCollapsedStatusBarFragmentHelper4.isSureShowNotificationIconAreaDelay()) {
                this.mStatusBarHelper.showNotificationIconArea(this.mNotificationIconAreaInner, this.mCenteredIconArea, z, this.mKeyguardMonitor);
                this.mStatusBarHelper.setNotificationIconAreaDelay(false);
            }
        }
        if (!StatusBarFeatureOption.isShowOperatorName() || (iCollapsedStatusBarFragmentHelper = this.mStatusBarHelper) == null) {
            return;
        }
        iCollapsedStatusBarFragmentHelper.setCustomOperatorNameVisibility(i4, iAdjustDisableFlags, z);
    }

    protected int adjustDisableFlags(int i) {
        if (!this.mKeyguardMonitor.isLaunchTransitionFadingAway() && !this.mKeyguardMonitor.isKeyguardFadingAway() && shouldHideNotificationIcons()) {
            i |= 131072;
            if (!ColorOSFeatureOption.isColorOSStyle() || (this.mStatusBarStateController.getState() != 1 && this.mStatusBarStateController.getState() != 2)) {
                i = i | 1048576 | 8388608;
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle() && this.mStatusBarStateController.getState() == 2) {
            i |= 131072;
        }
        if (this.mStatusBarComponent.isHeadsUpShouldBeVisible()) {
            i |= 8388608;
        }
        if (this.mNetworkController != null && EncryptionHelper.IS_DATA_ENCRYPTED) {
            if (this.mNetworkController.hasEmergencyCryptKeeperText()) {
                i |= 131072;
            }
            if (!this.mNetworkController.isRadioOn()) {
                i |= 1048576;
            }
        }
        if (this.mStatusBarStateController.isDozing() && this.mStatusBarComponent.getPanel().hasCustomClock()) {
            i |= 9437184;
        }
        ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper = this.mStatusBarHelper;
        return iCollapsedStatusBarFragmentHelper != null ? iCollapsedStatusBarFragmentHelper.adjustDisableFlags(i, this.mBouncerShowing) : i;
    }

    private boolean shouldHideNotificationIcons() {
        return (!this.mStatusBar.isClosed() && this.mStatusBarComponent.hideStatusBarIconsWhenExpanded()) || this.mStatusBarComponent.hideStatusBarIconsForBouncer();
    }

    public void hideSystemIconArea(boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).setViewVisibleByDisable(false);
        }
        animateHide(this.mSystemIconArea, z);
    }

    public void showSystemIconArea(boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).setViewVisibleByDisable(true);
        }
        animateShow(this.mSystemIconArea, z);
    }

    public void hideClock(boolean z) {
        animateHiddenState(this.mClockView, clockHiddenMode(), z);
    }

    public void showClock(boolean z) {
        animateShow(this.mClockView, z);
    }

    private int clockHiddenMode() {
        return (this.mStatusBar.isClosed() || this.mKeyguardMonitor.isShowing() || this.mStatusBarStateController.isDozing()) ? 8 : 4;
    }

    public void hideNotificationIconArea(boolean z) {
        animateHide(this.mNotificationIconAreaInner, z);
        animateHide(this.mCenteredIconArea, z);
    }

    public void showNotificationIconArea(boolean z) {
        animateShow(this.mNotificationIconAreaInner, z);
        animateShow(this.mCenteredIconArea, z);
    }

    public void hideOperatorName(boolean z) {
        View view = this.mOperatorNameFrame;
        if (view != null) {
            animateHide(view, z);
        }
    }

    public void showOperatorName(boolean z) {
        if (this.mOperatorNameFrame != null) {
            if (FeatureOption.isVersionSellMode()) {
                this.mOperatorNameFrame.setVisibility(8);
                return;
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mOperatorNameFrame.requestLayout();
            }
            animateShow(this.mOperatorNameFrame, z);
        }
    }

    private void animateHiddenState(final View view, final int i, boolean z) {
        view.animate().cancel();
        if (!z) {
            view.setAlpha(0.0f);
            view.setVisibility(i);
        } else {
            view.animate().alpha(0.0f).setDuration(160L).setStartDelay(0L).setInterpolator(Interpolators.ALPHA_OUT).withEndAction(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$CollapsedStatusBarFragment$27RMKG7VU7GD3kVXbGdyl_3FVd4
                @Override // java.lang.Runnable
                public final void run() {
                    view.setVisibility(i);
                }
            });
        }
    }

    private void animateHide(View view, boolean z) {
        ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper = this.mStatusBarHelper;
        if (iCollapsedStatusBarFragmentHelper == null) {
            animateHiddenState(view, 4, z);
        } else {
            animateHiddenState(view, iCollapsedStatusBarFragmentHelper.animateHiddenState(), z);
        }
    }

    private void animateShow(View view, boolean z) {
        view.animate().cancel();
        view.setVisibility(0);
        if (!z) {
            view.setAlpha(1.0f);
            return;
        }
        view.animate().alpha(1.0f).setDuration(320L).setInterpolator(Interpolators.ALPHA_IN).setStartDelay(50L).withEndAction(null);
        if (this.mKeyguardMonitor.isKeyguardFadingAway()) {
            view.animate().setDuration(this.mKeyguardMonitor.getKeyguardFadingAwayDuration()).setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN).setStartDelay(this.mKeyguardMonitor.getKeyguardFadingAwayDelay()).start();
        }
    }

    private void initEmergencyCryptkeeperText() {
        View viewFindViewById = this.mStatusBar.findViewById(R.id.emergency_cryptkeeper_text);
        if (this.mNetworkController.hasEmergencyCryptKeeperText()) {
            if (viewFindViewById != null) {
                ((ViewStub) viewFindViewById).inflate();
            }
            this.mNetworkController.addCallback(this.mSignalCallback);
        } else if (viewFindViewById != null) {
            ((ViewGroup) viewFindViewById.getParent()).removeView(viewFindViewById);
        }
    }

    private void initOperatorName() {
        ICollapsedStatusBarFragmentHelper iCollapsedStatusBarFragmentHelper;
        if (getResources().getBoolean(R.bool.config_showOperatorNameInStatusBar)) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mOperatorNameFrame = this.mStatusBar.findViewById(R.id.operator_name);
                if (FeatureOption.isVersionSellMode()) {
                    this.mOperatorNameFrame.setVisibility(8);
                }
                if (!StatusBarFeatureOption.isShowOperatorName() || (iCollapsedStatusBarFragmentHelper = this.mStatusBarHelper) == null) {
                    return;
                }
                iCollapsedStatusBarFragmentHelper.setCustomOperatorNameView(((ViewStub) this.mStatusBar.findViewById(R.id.custom_operator_name)).inflate());
                return;
            }
            this.mOperatorNameFrame = ((ViewStub) this.mStatusBar.findViewById(R.id.operator_name)).inflate();
        }
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozingChanged(boolean z) {
        int displayId = getContext().getDisplayId();
        int i = this.mDisabled1;
        disable(displayId, i, i, false);
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onBouncerShowingChanged(boolean z) {
        this.mBouncerShowing = z;
        int displayId = getContext().getDisplayId();
        int i = this.mDisabled1;
        disable(displayId, i, i, true);
    }
}
