package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.telephony.SubscriptionInfo;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.statusbar.policy.SecurityController;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.Utils;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.statusbar.widget.ATTMobileSignalGroupView;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController;
import com.coloros.systemui.statusbar.policy.WifiSignalControllerEx;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SignalClusterView extends LinearLayout implements NetworkController.SignalCallback, SecurityController.SecurityControllerCallback, TunerService.Tunable, DarkIconDispatcher.DarkReceiver, NetworkSpeedMonitorController.NetworkSpeedChanged, ConfigurationController.ConfigurationListener, WifiSignalControllerEx.Callback {
    static final String TAG = "SignalClusterView";
    private boolean mActivityEnabled;
    private ImageView mAirplane;
    private String mAirplaneContentDescription;
    private int mAirplaneIconId;
    private float mDarkIntensity;
    private final DisplayMetrics mDisplayMetrics;
    private boolean mForceUpdate;
    private int mIconTint;
    private boolean mIsAirplaneMode;
    private boolean mIsNotQSChild;
    private int mLastWifiStrengthId;
    private boolean mLastWifiVisible;
    private int mLayoutLeft;
    private LinearLayout mMobileSignalGroup;
    private ArrayList mNeedControllerViews;
    private NetworkSpeedMonitorController mNetworkMonitor;
    private NetworkSpeedView mNetworkSpeedTv;
    private NoSimView mNoSimView;
    private ImageView mNoSims;
    private int mNoVolteIconId;
    private ImageView mNoVolteImag;
    private int mOrientation;
    private List<MobileSignalGroupView> mPhoneStates;
    private TextView mPlmnTv;
    private int mScreenHeight;
    private int mScreenWidth;
    private TextView mSellModeDisplay;
    private final Rect mTintArea;
    private int mVolteIconId;
    private ImageView mVolteImag;
    private int mVowifiIconId;
    private ImageView mVowifiImag;
    private ImageView mWifi;
    private ImageView mWifiActivity;
    private int mWifiActivityId;
    private String mWifiDescription;
    private ViewGroup mWifiGroup;
    private boolean mWifiIn;
    private ImageView mWifiLeftIcon;
    private boolean mWifiOut;
    private int mWifiStrengthId;
    private boolean mWifiVisible;

    private int getWifiActivityId(boolean z, boolean z2) {
        if (z && z2) {
            return R.drawable.stat_signal_activity_wifi_inout;
        }
        if (z) {
            return R.drawable.stat_signal_activity_wifi_in;
        }
        return z2 ? R.drawable.stat_signal_activity_wifi_out : R.drawable.stat_signal_activity_wifi_none;
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setEthernetIndicators(NetworkController.IconState iconState) {
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setMobileDataEnabled(boolean z) {
    }

    public SignalClusterView(Context context) {
        this(context, null);
    }

    public SignalClusterView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public SignalClusterView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mTintArea = new Rect();
        this.mDisplayMetrics = (DisplayMetrics) Dependency.get(DisplayMetrics.class);
        this.mWifiVisible = false;
        this.mLastWifiVisible = false;
        this.mWifiStrengthId = 0;
        this.mLastWifiStrengthId = -1;
        this.mIsAirplaneMode = false;
        this.mAirplaneIconId = 0;
        this.mPhoneStates = new ArrayList();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
        this.mVolteIconId = 0;
        this.mVowifiIconId = 0;
        this.mNoVolteIconId = 0;
        this.mIsNotQSChild = true;
        this.mNeedControllerViews = new ArrayList();
        getResources().getValue(R.dimen.status_bar_icon_scale_factor, new TypedValue(), true);
        addOnAttachStateChangeListener(new Utils.DisableStateTracker(0, 2) { // from class: com.coloros.systemui.statusbar.widget.SignalClusterView.1
            @Override // com.android.systemui.util.Utils.DisableStateTracker, android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
                super.onViewAttachedToWindow(view);
            }

            @Override // com.android.systemui.util.Utils.DisableStateTracker, android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                super.onViewDetachedFromWindow(view);
                SignalClusterView.this.removeOnAttachStateChangeListener(this);
            }
        });
        this.mNetworkMonitor = (NetworkSpeedMonitorController) ColorOSSystemUiManager.getInstance().getComponent(NetworkSpeedMonitorController.class);
        updateActivityEnabled();
    }

    public void setIsNotQSChild(Boolean bool) {
        this.mIsNotQSChild = bool.booleanValue();
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if (!StatusBarIconController.ICON_BLACKLIST.equals(str)) {
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mWifiGroup = (ViewGroup) findViewById(R.id.wifi_combo);
        this.mWifi = (ImageView) findViewById(R.id.wifi_signal);
        this.mWifiActivity = (ImageView) findViewById(R.id.wifi_inout);
        this.mAirplane = (ImageView) findViewById(R.id.airplane);
        this.mNoSims = (ImageView) findViewById(R.id.no_sims);
        this.mVolteImag = (ImageView) findViewById(R.id.volte_imag);
        this.mVowifiImag = (ImageView) findViewById(R.id.vowifi_imag);
        this.mNoVolteImag = (ImageView) findViewById(R.id.noVolte_imag);
        this.mMobileSignalGroup = (LinearLayout) findViewById(R.id.mobile_signal_group);
        this.mPlmnTv = (TextView) findViewById(R.id.plmn_text);
        this.mNetworkSpeedTv = (NetworkSpeedView) findViewById(R.id.network);
        this.mWifiLeftIcon = (ImageView) findViewById(R.id.wifi_left);
        if (this.mIsNotQSChild) {
            initViewsShowState();
        }
        if (StatusBarFeatureOption.isCuSignalViewLayout() || StatusBarFeatureOption.isCtaSupport()) {
            this.mNoSimView = (NoSimView) ((LayoutInflater) this.mContext.getSystemService("layout_inflater")).inflate(R.layout.oppo_no_sim, (ViewGroup) null);
        }
    }

    @Override // com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController.NetworkSpeedChanged
    public void onChanged(long j, int i) {
        this.mNetworkSpeedTv.speedChanged(j);
        if (FeatureOption.isVersionSellMode()) {
            setViewVisibility(this.mNetworkSpeedTv, 8);
        } else {
            setViewVisibility(this.mNetworkSpeedTv, i);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        for (MobileSignalGroupView mobileSignalGroupView : this.mPhoneStates) {
            if (mobileSignalGroupView.mMobileGroup.getParent() == null) {
                this.mMobileSignalGroup.addView(mobileSignalGroupView.mMobileGroup);
            }
        }
        this.mOrientation = getResources().getConfiguration().orientation;
        this.mScreenWidth = Math.min(this.mDisplayMetrics.widthPixels, this.mDisplayMetrics.heightPixels);
        this.mScreenHeight = Math.max(this.mDisplayMetrics.widthPixels, this.mDisplayMetrics.heightPixels);
        applyWifiIndicators();
        applyMobileDataIndicators();
        applyIconTint();
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, StatusBarIconController.ICON_BLACKLIST);
        if (this.mIsNotQSChild) {
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
        }
        ((NetworkController) Dependency.get(NetworkController.class)).addCallback((NetworkController.SignalCallback) this);
        ((SecurityController) Dependency.get(SecurityController.class)).addCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        this.mNetworkMonitor.registerNetworkSpeedObserver(this.mContext);
        this.mNetworkMonitor.registerNetworkSpeedChanged(this);
        this.mNetworkMonitor.initNetworkSpeed();
        ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        if (this.mIsNotQSChild) {
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
        }
        ((NetworkController) Dependency.get(NetworkController.class)).removeCallback((NetworkController.SignalCallback) this);
        ((SecurityController) Dependency.get(SecurityController.class)).removeCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        this.mNetworkMonitor.unRegisterNetworkSpeedObserver(this.mContext);
        this.mNetworkMonitor.unRegisterNetworkSpeedChanged(this);
        ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).removeCallback(this);
        this.mMobileSignalGroup.removeAllViews();
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int width;
        super.onLayout(z, i, i2, i3, i4);
        int[] locationOnScreen = getLocationOnScreen();
        if (this.mLayoutLeft != locationOnScreen[0]) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged before onLayout");
            this.mLayoutLeft = locationOnScreen[0];
            applyIconTint();
        }
        int cutoutWidth = ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).getCutoutWidth();
        if (cutoutWidth <= 0 || !this.mIsNotQSChild) {
            return;
        }
        int i5 = this.mScreenWidth;
        if (this.mOrientation == 2) {
            i5 = this.mScreenHeight;
            cutoutWidth = 0;
        }
        if (isLayoutRtl()) {
            width = ((i5 - cutoutWidth) / 2) - (locationOnScreen[0] + getWidth());
        } else {
            width = locationOnScreen[0] - ((i5 + cutoutWidth) / 2);
        }
        boolean zCalculateViewShowState = calculateViewShowState(width);
        applyViewVisibility(zCalculateViewShowState);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onLayout: rect[0] = " + locationOnScreen[0] + "change =" + zCalculateViewShowState + "mNetworkSpeedTv =" + getViewState(this.mNetworkSpeedTv).toString() + ",mWifiGroup =" + getViewState(this.mWifiGroup).toString() + ",mVowifiImag =" + getViewState(this.mVowifiImag).toString() + ",mNoVolteImag = " + getViewState(this.mNoVolteImag).toString() + ",mVolteImag =" + getViewState(this.mVolteImag).toString() + "Size =" + this.mNeedControllerViews.size());
    }

    private void initViewsShowState() {
        NetworkSpeedView networkSpeedView = this.mNetworkSpeedTv;
        networkSpeedView.setTag(R.id.signal_cluster_view_state_tag, new ViewShowState(true, networkSpeedView.getVisibility()));
        this.mNeedControllerViews.add(this.mNetworkSpeedTv);
        ViewGroup viewGroup = this.mWifiGroup;
        viewGroup.setTag(R.id.signal_cluster_view_state_tag, new ViewShowState(true, viewGroup.getVisibility()));
        this.mNeedControllerViews.add(this.mWifiGroup);
        ImageView imageView = this.mVowifiImag;
        imageView.setTag(R.id.signal_cluster_view_state_tag, new ViewShowState(true, imageView.getVisibility()));
        this.mNeedControllerViews.add(this.mVowifiImag);
        ImageView imageView2 = this.mNoVolteImag;
        imageView2.setTag(R.id.signal_cluster_view_state_tag, new ViewShowState(true, imageView2.getVisibility()));
        this.mNeedControllerViews.add(this.mNoVolteImag);
        ImageView imageView3 = this.mVolteImag;
        imageView3.setTag(R.id.signal_cluster_view_state_tag, new ViewShowState(true, imageView3.getVisibility()));
        this.mNeedControllerViews.add(this.mVolteImag);
    }

    private boolean calculateViewShowState(int i) {
        boolean z;
        int size = this.mNeedControllerViews.size();
        if (i < 0) {
            z = false;
            int i2 = 0;
            for (int i3 = 0; i3 <= size - 1; i3++) {
                View view = (View) this.mNeedControllerViews.get(i3);
                ViewShowState viewState = getViewState(view);
                if (viewState != null && viewState.shouldShowView && viewState.viewVisibility == 0) {
                    if (i + i2 < 0) {
                        viewState.shouldShowView = false;
                        z = true;
                    }
                    ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
                    int width = view.getWidth() + marginLayoutParams.getMarginStart() + marginLayoutParams.getMarginEnd();
                    i2 += width;
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "width =" + width + ",totalWidth =" + i2 + "freeWidth =" + i);
                }
            }
        } else {
            z = false;
            int i4 = 0;
            int i5 = -1;
            for (int i6 = size - 1; i6 >= 0; i6--) {
                View view2 = (View) this.mNeedControllerViews.get(i6);
                ViewShowState viewState2 = getViewState(view2);
                if (viewState2 != null && !viewState2.shouldShowView && viewState2.viewVisibility == 0) {
                    ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) view2.getLayoutParams();
                    int width2 = view2.getWidth() + marginLayoutParams2.getMarginStart() + marginLayoutParams2.getMarginEnd();
                    i4 += width2;
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "width =" + width2 + ",totalWidth =" + i4 + "freedWidth =" + i);
                    if (i - i4 >= 0) {
                        viewState2.shouldShowView = true;
                        z = true;
                    } else if (i5 == -1) {
                        i5 = i6;
                    }
                }
                if (i5 != -1 && i6 < i5 && viewState2 != null && viewState2.shouldShowView && viewState2.viewVisibility == 0) {
                    viewState2.shouldShowView = false;
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "i =" + i6 + ",index =" + i5);
                    z = true;
                }
            }
        }
        return z;
    }

    private void applyViewVisibility(boolean z) {
        final ViewShowState viewState;
        if (z) {
            for (int i = 0; i <= this.mNeedControllerViews.size() - 1; i++) {
                final View view = (View) this.mNeedControllerViews.get(i);
                if (view != null && (viewState = getViewState(view)) != null) {
                    post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.-$$Lambda$SignalClusterView$q9czIrt9Laj8aou4s61r03Af2b0
                        @Override // java.lang.Runnable
                        public final void run() {
                            View view2 = view;
                            SignalClusterView.ViewShowState viewShowState = viewState;
                            view2.setVisibility((viewShowState.shouldShowView && viewShowState.viewVisibility == 0) ? 0 : 8);
                        }
                    });
                }
            }
        }
    }

    @Override // com.android.systemui.statusbar.policy.SecurityController.SecurityControllerCallback
    public void onStateChanged() {
        post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.SignalClusterView.2
            @Override // java.lang.Runnable
            public void run() {
                SignalClusterView.this.applyWifiIndicators();
                SignalClusterView.this.applyMobileDataIndicators();
            }
        });
    }

    private void updateActivityEnabled() {
        this.mActivityEnabled = this.mContext.getResources().getBoolean(R.bool.config_showActivity);
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setWifiIndicators(boolean z, NetworkController.IconState iconState, NetworkController.IconState iconState2, boolean z2, boolean z3, String str, boolean z4, String str2) {
        this.mWifiVisible = iconState.visible;
        this.mWifiStrengthId = !((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).getMWifiDouble() ? iconState.icon : ColorSignalIcons.OPPO_WIFI_SIGNAL_STRENGTH[0][ColorSignalIcons.OPPO_WIFI_SIGNAL_STRENGTH[0].length - 1];
        this.mWifiDescription = iconState.contentDescription;
        this.mWifiIn = z2 && this.mActivityEnabled && this.mWifiVisible;
        this.mWifiOut = z3 && this.mActivityEnabled && this.mWifiVisible;
        this.mWifiActivityId = getWifiActivityId(this.mWifiIn, this.mWifiOut);
        applyWifiIndicators();
        if (this.mLastWifiVisible != this.mWifiVisible) {
            applyMobileDataIndicators();
        }
        this.mLastWifiVisible = this.mWifiVisible;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setMobileDataIndicators(NetworkController.IconState iconState, NetworkController.IconState iconState2, int i, int i2, boolean z, boolean z2, int i3, String str, String str2, boolean z3, int i4, boolean z4) {
        MobileSignalGroupView state = getState(i4);
        if (state == null) {
            return;
        }
        state.mMobileVisible = iconState.visible;
        state.mMobileStrengthId = iconState.icon;
        state.mMobileTypeId = i;
        state.mMobileDescription = iconState.contentDescription;
        state.mMobileTypeDescription = str;
        state.mRoaming = z4;
        state.mActivityIn = z && this.mActivityEnabled;
        state.mActivityOut = z2 && this.mActivityEnabled;
        state.mDataActivityId = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getDataActivityIcon(state.mSlotId);
        state.mNetworkName = str2;
        this.mVolteIconId = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getVolteIcon();
        this.mVowifiIconId = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getVowifiIcon();
        this.mNoVolteIconId = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getNoVolteIcon();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setMobileDataIndicators: slotId = " + state.mSlotId + ",subId = " + i4 + ",mobileTypeId = " + state.mMobileTypeId + ",mobileStrengthId = " + state.mMobileStrengthId + ",size = " + this.mPhoneStates.size() + ",mIsAirplaneMode = " + this.mIsAirplaneMode);
        applyMobileDataIndicators();
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setNoSims(boolean z, boolean z2) {
        applyMobileDataIndicators();
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setSubs(List<SubscriptionInfo> list) {
        for (SubscriptionInfo subscriptionInfo : list) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "set subinfo subId = " + subscriptionInfo.getSubscriptionId() + " simSlotIndex = " + subscriptionInfo.getSimSlotIndex() + " carrierName = " + ((Object) subscriptionInfo.getCarrierName()) + " iconTint = " + subscriptionInfo.getIconTint());
        }
        if (hasCorrectSubs(list)) {
            return;
        }
        this.mPhoneStates.clear();
        LinearLayout linearLayout = this.mMobileSignalGroup;
        if (linearLayout != null) {
            linearLayout.removeAllViews();
        }
        int size = list.size();
        for (int i = 0; i < size; i++) {
            inflatePhoneState(list.get(i).getSimSlotIndex(), list.get(i).getSubscriptionId());
        }
        if (isAttachedToWindow()) {
            applyIconTint();
        }
    }

    private void updateNoSimView() {
        if ((StatusBarFeatureOption.isCtaSupport() || StatusBarFeatureOption.isCuSignalViewLayout()) && !NetworkServiceProxy.isSingleSimcard(getContext()) && this.mMobileSignalGroup != null && this.mNoSimView != null) {
            boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "simInserted[" + simInsertedStatus[0] + " , " + simInsertedStatus[1] + "] childCount: " + this.mMobileSignalGroup.getChildCount() + " mIsAirplaneMode:" + this.mIsAirplaneMode);
            if (this.mIsAirplaneMode) {
                this.mMobileSignalGroup.removeView(this.mNoSimView);
                setViewVisibility(this.mVolteImag, 8);
                return;
            }
            if (simInsertedStatus[0] && simInsertedStatus[1]) {
                this.mMobileSignalGroup.removeView(this.mNoSimView);
                for (MobileSignalGroupView mobileSignalGroupView : this.mPhoneStates) {
                    if (this.mMobileSignalGroup.indexOfChild(mobileSignalGroupView.mMobileGroup) == -1) {
                        if (mobileSignalGroupView.mSlotId == 0) {
                            this.mMobileSignalGroup.addView(mobileSignalGroupView.mMobileGroup, 0);
                        } else {
                            this.mMobileSignalGroup.addView(mobileSignalGroupView.mMobileGroup);
                        }
                    }
                }
                return;
            }
            if (simInsertedStatus[0] && this.mMobileSignalGroup.getChildCount() >= 1) {
                if (this.mMobileSignalGroup.indexOfChild(this.mNoSimView) == -1) {
                    this.mMobileSignalGroup.addView(this.mNoSimView, 1);
                }
                this.mNoSimView.updateVisible(2);
                for (MobileSignalGroupView mobileSignalGroupView2 : this.mPhoneStates) {
                    if (this.mMobileSignalGroup.indexOfChild(mobileSignalGroupView2.mMobileGroup) == -1 && simInsertedStatus[mobileSignalGroupView2.mSlotId]) {
                        this.mMobileSignalGroup.addView(mobileSignalGroupView2.mMobileGroup, 0);
                    }
                }
                return;
            }
            if (simInsertedStatus[1]) {
                if (this.mMobileSignalGroup.indexOfChild(this.mNoSimView) == -1) {
                    this.mMobileSignalGroup.addView(this.mNoSimView, 0);
                }
                this.mNoSimView.updateVisible(1);
                for (MobileSignalGroupView mobileSignalGroupView3 : this.mPhoneStates) {
                    if (this.mMobileSignalGroup.indexOfChild(mobileSignalGroupView3.mMobileGroup) == -1 && simInsertedStatus[mobileSignalGroupView3.mSlotId]) {
                        this.mMobileSignalGroup.addView(mobileSignalGroupView3.mMobileGroup);
                    }
                }
                return;
            }
            if (simInsertedStatus[0] || simInsertedStatus[1]) {
                return;
            }
            this.mMobileSignalGroup.removeAllViews();
            this.mMobileSignalGroup.addView(this.mNoSimView);
            setViewVisibility(this.mVolteImag, 8);
            this.mNoSimView.updateVisible(3);
            return;
        }
        if (this.mIsAirplaneMode) {
            setViewVisibility(this.mNoSims, 8);
        } else if (this.mPhoneStates.size() == 0) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mPhoneStates' size is 0, show no sim icon");
            setViewVisibility(this.mNoSims, 0);
        } else {
            setViewVisibility(this.mNoSims, 8);
        }
    }

    private boolean hasCorrectSubs(List<SubscriptionInfo> list) {
        int size = list.size();
        if (size != this.mPhoneStates.size()) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (this.mPhoneStates.get(i).mSubId != list.get(i).getSubscriptionId()) {
                return false;
            }
        }
        return true;
    }

    private MobileSignalGroupView getState(int i) {
        for (MobileSignalGroupView mobileSignalGroupView : this.mPhoneStates) {
            if (mobileSignalGroupView.mSubId == i) {
                return mobileSignalGroupView;
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Unexpected subscription " + i);
        return null;
    }

    private MobileSignalGroupView inflatePhoneState(int i, int i2) {
        MobileSignalGroupView mobileSignalGroupView;
        if (StatusBarFeatureOption.isCuSignalViewLayout()) {
            mobileSignalGroupView = new CuMobileSignalGroupView(this.mContext, i, i2);
        } else if (CustomizeFeatureOption.isAttSignalViewLayout()) {
            mobileSignalGroupView = new ATTMobileSignalGroupView(this.mContext, i, i2);
        } else {
            mobileSignalGroupView = new MobileSignalGroupView(this.mContext, i, i2);
        }
        LinearLayout linearLayout = this.mMobileSignalGroup;
        if (linearLayout != null) {
            linearLayout.addView(mobileSignalGroupView.mMobileGroup);
        }
        this.mPhoneStates.add(mobileSignalGroupView);
        return mobileSignalGroupView;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setIsAirplaneMode(NetworkController.IconState iconState) {
        this.mIsAirplaneMode = iconState.visible;
        this.mAirplaneIconId = iconState.icon;
        this.mAirplaneContentDescription = iconState.contentDescription;
        this.mForceUpdate = true;
        applyMobileDataIndicators();
        this.mForceUpdate = false;
    }

    public boolean dispatchPopulateAccessibilityEventInternal(AccessibilityEvent accessibilityEvent) {
        ViewGroup viewGroup;
        if (this.mWifiVisible && (viewGroup = this.mWifiGroup) != null && viewGroup.getContentDescription() != null) {
            accessibilityEvent.getText().add(this.mWifiGroup.getContentDescription());
        }
        Iterator<MobileSignalGroupView> it = this.mPhoneStates.iterator();
        while (it.hasNext()) {
            it.next().populateAccessibilityEvent(accessibilityEvent);
        }
        return super.dispatchPopulateAccessibilityEventInternal(accessibilityEvent);
    }

    @Override // android.widget.LinearLayout, android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        ImageView imageView = this.mWifi;
        if (imageView != null) {
            imageView.setImageDrawable(null);
            this.mLastWifiStrengthId = -1;
        }
        ImageView imageView2 = this.mAirplane;
        if (imageView2 == null) {
            return;
        }
        imageView2.setImageDrawable(null);
        applyWifiIndicators();
        applyMobileDataIndicators();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyWifiIndicators() {
        ViewGroup viewGroup = this.mWifiGroup;
        if (viewGroup == null) {
            return;
        }
        if (this.mWifiVisible) {
            setIconForView(this.mWifi, this.mWifiStrengthId);
            int i = this.mWifiActivityId;
            if (i != 0) {
                setIconForView(this.mWifiActivity, i);
            }
            setViewVisibility(this.mWifiActivity, this.mWifiActivityId != 0 ? 0 : 8);
            updateWifiLeftIcon();
            StatusBarUtils.setContentDescription(this.mWifiGroup, this.mWifiDescription, this.mContext.getString(R.string.accessibility_type_statubar), null);
            setViewVisibility(this.mWifiGroup, 0);
            return;
        }
        setViewVisibility(viewGroup, 8);
    }

    private void updateWifiLeftIcon() {
        int mWifiLeftIcon = ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).getMWifiLeftIcon();
        if (mWifiLeftIcon != 0) {
            setIconForView(this.mWifiLeftIcon, mWifiLeftIcon);
            setViewVisibility(this.mWifiLeftIcon, 0);
        } else {
            setViewVisibility(this.mWifiLeftIcon, 8);
        }
    }

    @Override // com.coloros.systemui.statusbar.policy.WifiSignalControllerEx.Callback
    public void onWifiTechnicalStandardChange() {
        updateWifiLeftIcon();
    }

    private void updateMobileIconVisibility() {
        MobileSignalGroupView next;
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
        Iterator<MobileSignalGroupView> it = this.mPhoneStates.iterator();
        while (it.hasNext() && (next = it.next()) != null) {
            if (simInsertedStatus[0] && simInsertedStatus[1]) {
                if (simForbiddenStatus[0] && simForbiddenStatus[1]) {
                    next.mMobileVisible = false;
                    if (next.mSlotId == 0) {
                        next.mMobileVisible = true;
                    }
                } else if (simForbiddenStatus[0] && !simForbiddenStatus[1] && next.mSlotId == 0) {
                    next.mMobileVisible = false;
                } else if (!simForbiddenStatus[0] && simForbiddenStatus[1] && next.mSlotId == 1) {
                    next.mMobileVisible = false;
                }
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateMobileIconVisibility : slot = " + next.mSlotId + ",MobileVisible = " + next.mMobileVisible);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyMobileDataIndicators() {
        if (this.mMobileSignalGroup == null) {
            return;
        }
        if (this.mPhoneStates.size() > 0) {
            updateMobileIconVisibility();
        }
        for (MobileSignalGroupView mobileSignalGroupView : this.mPhoneStates) {
            if (this.mWifiVisible && this.mWifiStrengthId != 0) {
                mobileSignalGroupView.mDataActivityId = 0;
            } else {
                boolean z = this.mLastWifiVisible;
                boolean z2 = this.mWifiVisible;
                if (z != z2 && !z2) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "update DataActivityIcon by wifi visible change");
                    mobileSignalGroupView.mDataActivityId = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getDataActivityIcon(mobileSignalGroupView.mSlotId);
                }
            }
            mobileSignalGroupView.apply(this.mForceUpdate, this.mIsAirplaneMode);
        }
        updateVolteAndVowifiIcon();
        if (this.mIsAirplaneMode) {
            setIconForView(this.mAirplane, this.mAirplaneIconId);
            this.mAirplane.setContentDescription(this.mAirplaneContentDescription);
            setViewVisibility(this.mAirplane, 0);
        } else {
            setViewVisibility(this.mAirplane, 8);
        }
        updateNoSimView();
    }

    private void updateVolteAndVowifiIcon() {
        if (this.mVolteIconId != 0 && !this.mIsAirplaneMode && this.mPhoneStates.size() > 0) {
            setIconForView(this.mVolteImag, this.mVolteIconId);
            setViewVisibility(this.mVolteImag, 0);
            StatusBarUtils.setContentDescription(this.mVolteImag, ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getVolteContenDescription(), this.mContext.getString(R.string.accessibility_type_statubar), null);
        } else {
            setViewVisibility(this.mVolteImag, 8);
        }
        if (this.mVowifiIconId != 0 && this.mPhoneStates.size() > 0 && this.mWifiVisible) {
            setIconForView(this.mVowifiImag, this.mVowifiIconId);
            setViewVisibility(this.mVowifiImag, 0);
            StatusBarUtils.setContentDescription(this.mVowifiImag, ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getVowifiContenDescription(), this.mContext.getString(R.string.accessibility_type_statubar), null);
        } else {
            setViewVisibility(this.mVowifiImag, 8);
        }
        if (this.mNoVolteIconId != 0 && !this.mIsAirplaneMode && this.mPhoneStates.size() > 0) {
            setIconForView(this.mNoVolteImag, this.mNoVolteIconId);
            setViewVisibility(this.mNoVolteImag, 0);
        } else {
            setViewVisibility(this.mNoVolteImag, 8);
        }
    }

    private void setIconForView(ImageView imageView, int i) {
        if (i == 0) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "iconId is 0");
        } else {
            imageView.setImageDrawable(this.mContext.getDrawable(i).mutate());
        }
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        boolean z = (i == this.mIconTint && f == this.mDarkIntensity && this.mTintArea.equals(rect)) ? false : true;
        this.mIconTint = i;
        this.mDarkIntensity = f;
        this.mTintArea.set(rect);
        if (z && isAttachedToWindow()) {
            applyIconTint();
        }
    }

    private void applyIconTint() {
        ImageView imageView = this.mAirplane;
        setTint(imageView, DarkIconDispatcher.getTint(this.mTintArea, imageView, this.mIconTint));
        ImageView imageView2 = this.mNoSims;
        setTint(imageView2, DarkIconDispatcher.getTint(this.mTintArea, imageView2, this.mIconTint));
        ImageView imageView3 = this.mWifi;
        setTint(imageView3, DarkIconDispatcher.getTint(this.mTintArea, imageView3, this.mIconTint));
        ImageView imageView4 = this.mWifiActivity;
        setTint(imageView4, DarkIconDispatcher.getTint(this.mTintArea, imageView4, this.mIconTint));
        ImageView imageView5 = this.mVolteImag;
        setTint(imageView5, DarkIconDispatcher.getTint(this.mTintArea, imageView5, this.mIconTint));
        ImageView imageView6 = this.mVowifiImag;
        setTint(imageView6, DarkIconDispatcher.getTint(this.mTintArea, imageView6, this.mIconTint));
        ImageView imageView7 = this.mNoVolteImag;
        setTint(imageView7, DarkIconDispatcher.getTint(this.mTintArea, imageView7, this.mIconTint));
        ImageView imageView8 = this.mWifiLeftIcon;
        setTint(imageView8, DarkIconDispatcher.getTint(this.mTintArea, imageView8, this.mIconTint));
        TextView textView = this.mPlmnTv;
        textView.setTextColor(DarkIconDispatcher.getTint(this.mTintArea, textView, this.mIconTint));
        this.mNetworkSpeedTv.setIconTint(this.mIconTint, this.mDarkIntensity, this.mTintArea);
        for (int i = 0; i < this.mPhoneStates.size(); i++) {
            this.mPhoneStates.get(i).setIconTint(this.mIconTint, this.mDarkIntensity, this.mTintArea);
        }
        NoSimView noSimView = this.mNoSimView;
        if (noSimView != null) {
            noSimView.setIconTint(this.mIconTint, this.mDarkIntensity, this.mTintArea);
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        this.mForceUpdate = true;
        applyWifiIndicators();
        applyMobileDataIndicators();
        this.mForceUpdate = false;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mOrientation = configuration.orientation;
    }

    private void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    private static ViewShowState getViewState(View view) {
        if (view == null) {
            return null;
        }
        return (ViewShowState) view.getTag(R.id.signal_cluster_view_state_tag);
    }

    private void setViewVisibility(final View view, final int i) {
        if (view == null) {
            return;
        }
        final ViewShowState viewState = getViewState(view);
        if (viewState != null && this.mIsNotQSChild) {
            viewState.viewVisibility = i;
            if (i == 8) {
                viewState.shouldShowView = true;
            }
            post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.-$$Lambda$SignalClusterView$zPGHnhhGKdRiHg9Yx_PIhbbn1NI
                @Override // java.lang.Runnable
                public final void run() {
                    SignalClusterView.lambda$setViewVisibility$1(view, viewState, i);
                }
            });
            return;
        }
        post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.-$$Lambda$SignalClusterView$VZnf06epBEPIBOlz6aVdK1rQ5Dg
            @Override // java.lang.Runnable
            public final void run() {
                view.setVisibility(i);
            }
        });
    }

    static /* synthetic */ void lambda$setViewVisibility$1(View view, ViewShowState viewShowState, int i) {
        if (!viewShowState.shouldShowView) {
            i = 8;
        }
        view.setVisibility(i);
    }

    public class ViewShowState {
        public boolean shouldShowView;
        public int viewVisibility;

        public ViewShowState(boolean z, int i) {
            this.shouldShowView = z;
            this.viewVisibility = i;
        }

        public String toString() {
            return "ViewShowState(shouldShowView=" + this.shouldShowView + " viewVisibility=" + this.viewVisibility + " )";
        }
    }
}
