package com.coloros.systemui.qs;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.SystemProperties;
import android.provider.Settings;
import android.telephony.CarrierConfigManager;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import androidx.annotation.VisibleForTesting;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.customize.systemui.qs.ColorQSCarrierTextControllerEx;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import com.google.android.collect.Lists;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSCarrierTextController implements NetworkController.EmergencyListener {
    private static final String ACTION_OPPO_START_CUSTOMIZE = "oppo.intent.action.OPPO_START_CUSTOMIZE";
    private static final String GAP_OF_STRING = " ";
    private static final String POSTFIX_3G = "3G";
    private static final String POSTFIX_4G = "4G";
    private static final int SIM_NUM = 2;
    private static final String TAG = "ColorQSCarrierTextController";
    private static ColorQSCarrierTextController sInstance;
    private ColorDataUsageController mColorDataUsageController;
    private ColorOSTelephonyManager mColorPhone;
    private Context mContext;

    @VisibleForTesting
    protected boolean mDisplayOpportunisticSubscriptionCarrierText;
    private boolean mEmergencyShouldUpdate;
    private final boolean mIsEmergencyCallCapable;
    private boolean mIsRegister;

    @VisibleForTesting
    protected KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private boolean mLastEmergencyShouldUpdate;
    private NetworkController mNetworkController;
    private CharSequence mNoSimSeparator;
    private CharSequence mSeparator;
    private boolean mShowDateUsage;
    private boolean[] mSimErrorState;
    private final int mSimSlotsNumber;
    private boolean mTelephonyCapable;
    private WifiManager mWifiManager;
    private final ArrayList<WeakReference<CarrierTextCallback>> mCarrierTextCallbacks = Lists.newArrayList();

    @VisibleForTesting
    protected final KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.qs.ColorQSCarrierTextController.1
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onRefreshCarrierInfo() {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierTextController.TAG, "onRefreshCarrierInfo(), mTelephonyCapable: " + ColorQSCarrierTextController.this.mTelephonyCapable);
            ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onTelephonyCapable(boolean z) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierTextController.TAG, "onTelephonyCapable() mTelephonyCapable: " + z);
            ColorQSCarrierTextController.this.mTelephonyCapable = z;
            ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            if (i2 < 0 || i2 >= ColorQSCarrierTextController.this.mSimSlotsNumber) {
                LogUtil.internal(LogUtil.TAG_STATUSBAR, ColorQSCarrierTextController.TAG, "onSimStateChanged() - slotId invalid: " + i2 + " mTelephonyCapable: " + ColorQSCarrierTextController.this.mTelephonyCapable);
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierTextController.TAG, "onSimStateChanged: " + ColorQSCarrierTextController.this.getStatusForIccState(state));
            if (ColorQSCarrierTextController.this.getStatusForIccState(state) == StatusMode.SimIoError) {
                ColorQSCarrierTextController.this.mSimErrorState[i2] = true;
                ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
            } else if (ColorQSCarrierTextController.this.mSimErrorState[i2]) {
                ColorQSCarrierTextController.this.mSimErrorState[i2] = false;
                ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
            } else {
                ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
            }
        }
    };
    private int mActiveMobileDataSubscription = -1;
    private PhoneStateListener mPhoneStateListener = new PhoneStateListener() { // from class: com.coloros.systemui.qs.ColorQSCarrierTextController.2
        @Override // android.telephony.PhoneStateListener
        public void onActiveDataSubscriptionIdChanged(int i) {
            ColorQSCarrierTextController.this.mActiveMobileDataSubscription = i;
            if (ColorQSCarrierTextController.this.mKeyguardUpdateMonitor != null) {
                ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
            }
        }
    };
    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.qs.ColorQSCarrierTextController.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !"oppo.intent.action.OPPO_START_CUSTOMIZE".equals(intent.getAction())) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierTextController.TAG, "onReceive action: oppo.intent.action.OPPO_START_CUSTOMIZE");
            ColorQSCarrierTextController.this.updateCarrierTextInBgThread();
        }
    };

    public interface CarrierTextCallback {
        default void updateCarrierInfo(ColorCarrierTextCallbackInfo colorCarrierTextCallbackInfo) {
        }
    }

    private enum StatusMode {
        Normal,
        NetworkLocked,
        SimMissing,
        SimMissingLocked,
        SimPukLocked,
        SimLocked,
        SimPermDisabled,
        SimNotReady,
        SimIoError,
        SimUnknown
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.EmergencyListener
    public void setEmergencyCallsOnly(boolean z) {
        this.mEmergencyShouldUpdate = z;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setEmergencyCallsOnly mEmergencyShouldUpdate=" + this.mEmergencyShouldUpdate + " mLastEmergencyShouldUpdate=" + this.mLastEmergencyShouldUpdate);
        if (this.mEmergencyShouldUpdate != this.mLastEmergencyShouldUpdate) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setEmergencyCallsOnly updateCarrierText");
            updateCarrierText();
        }
        this.mLastEmergencyShouldUpdate = this.mEmergencyShouldUpdate;
    }

    private ColorQSCarrierTextController(Context context) {
        this.mContext = context;
        this.mIsEmergencyCallCapable = context.getResources().getBoolean(ResourceUtil.android_bool_config_voice_capable);
        this.mWifiManager = (WifiManager) context.getSystemService("wifi");
        this.mSimSlotsNumber = ((TelephonyManager) context.getSystemService("phone")).getPhoneCount();
        this.mSimErrorState = new boolean[this.mSimSlotsNumber];
        this.mColorDataUsageController = new ColorDataUsageController(this.mContext, (NetworkController) Dependency.get(NetworkController.class));
        updateDisplayOpportunisticSubscriptionCarrierText(SystemProperties.getBoolean("persist.radio.display_opportunistic_carrier", false));
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("oppo.intent.action.OPPO_START_CUSTOMIZE");
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        this.mNetworkController = (NetworkController) Dependency.get(NetworkController.class);
        this.mEmergencyShouldUpdate = false;
        this.mLastEmergencyShouldUpdate = false;
    }

    @VisibleForTesting
    public void updateDisplayOpportunisticSubscriptionCarrierText(boolean z) {
        this.mDisplayOpportunisticSubscriptionCarrierText = z;
    }

    public static ColorQSCarrierTextController getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ColorQSCarrierTextController(context.getApplicationContext());
        }
        return sInstance;
    }

    public void setSeparator(CharSequence charSequence, CharSequence charSequence2) {
        this.mNoSimSeparator = charSequence;
        this.mSeparator = charSequence2;
    }

    public void setListening(CarrierTextCallback carrierTextCallback) {
        for (int i = 0; i < this.mCarrierTextCallbacks.size(); i++) {
            if (this.mCarrierTextCallbacks.get(i).get() == carrierTextCallback) {
                return;
            }
        }
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        if (carrierTextCallback != null) {
            this.mCarrierTextCallbacks.add(new WeakReference<>(carrierTextCallback));
            if (ConnectivityManager.from(this.mContext).isNetworkSupported(0)) {
                if (!this.mIsRegister) {
                    this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
                    this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
                    telephonyManager.listen(this.mPhoneStateListener, 4194304);
                    this.mIsRegister = true;
                }
            } else {
                this.mKeyguardUpdateMonitor = null;
                carrierTextCallback.updateCarrierInfo(new ColorCarrierTextCallbackInfo("", "", null, false, null));
                this.mIsRegister = false;
            }
            this.mNetworkController.addEmergencyListener(this);
            return;
        }
        removeCallback(carrierTextCallback);
        if (this.mCarrierTextCallbacks.size() < 1) {
            KeyguardUpdateMonitor keyguardUpdateMonitor = this.mKeyguardUpdateMonitor;
            if (keyguardUpdateMonitor != null) {
                keyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
            }
            telephonyManager.listen(this.mPhoneStateListener, 0);
            this.mIsRegister = false;
        }
        this.mNetworkController.removeEmergencyListener(this);
    }

    private void removeCallback(CarrierTextCallback carrierTextCallback) {
        for (int size = this.mCarrierTextCallbacks.size() - 1; size >= 0; size--) {
            if (this.mCarrierTextCallbacks.get(size).get() == carrierTextCallback) {
                this.mCarrierTextCallbacks.remove(size);
            }
        }
    }

    private void filterMobileSubscriptionInSameGroup(List<SubscriptionInfo> list) {
        if (list.size() == 2) {
            SubscriptionInfo subscriptionInfo = list.get(0);
            SubscriptionInfo subscriptionInfo2 = list.get(1);
            if (subscriptionInfo.getGroupUuid() == null || !subscriptionInfo.getGroupUuid().equals(subscriptionInfo2.getGroupUuid())) {
                return;
            }
            if (subscriptionInfo.isOpportunistic() || subscriptionInfo2.isOpportunistic()) {
                if (CarrierConfigManager.getDefaultConfig().getBoolean("always_show_primary_signal_bar_in_opportunistic_network_boolean")) {
                    if (!subscriptionInfo.isOpportunistic()) {
                        subscriptionInfo = subscriptionInfo2;
                    }
                    list.remove(subscriptionInfo);
                } else {
                    if (subscriptionInfo.getSubscriptionId() == this.mActiveMobileDataSubscription) {
                        subscriptionInfo = subscriptionInfo2;
                    }
                    list.remove(subscriptionInfo);
                }
            }
        }
    }

    protected List<SubscriptionInfo> getSubscriptionInfo() {
        new ArrayList();
        if (this.mDisplayOpportunisticSubscriptionCarrierText) {
            List activeSubscriptionInfoList = ((SubscriptionManager) this.mContext.getSystemService("telephony_subscription_service")).getActiveSubscriptionInfoList(false);
            if (activeSubscriptionInfoList == null) {
                return new ArrayList();
            }
            filterMobileSubscriptionInSameGroup(activeSubscriptionInfoList);
            return activeSubscriptionInfoList;
        }
        return this.mKeyguardUpdateMonitor.getSubscriptionInfo(false);
    }

    private CharSequence createCarrierNameFromSpn(int i) {
        if (this.mColorPhone == null) {
            this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
        }
        String strColorGetOemSpn = this.mColorPhone.colorGetOemSpn(i);
        if (!TextUtils.isEmpty(strColorGetOemSpn)) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "createCarrierNameFromSubscriberOrSpn mSimSlot =" + i + ", oemSpn =" + strColorGetOemSpn);
            return strColorGetOemSpn;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "oemSpn is null");
        return null;
    }

    private boolean needShowNoSim() {
        String str = SystemProperties.get("android.telephony.mcc_change");
        String str2 = SystemProperties.get("android.telephony.mcc_change2");
        return "440".equals(str) || "441".equals(str) || "410".equals(str) || "440".equals(str2) || "441".equals(str2) || "410".equals(str2);
    }

    public void updateCarrierTextInBgThread() {
        AsyncTask.execute(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$Ey2YtrDrcEk_vdZ1h_xrF6sDOGg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateCarrierText();
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:33:0x00fe  */
    /* JADX WARN: Code duplicated, block: B:35:0x010a  */
    /* JADX WARN: Code duplicated, block: B:43:0x0179  */
    /* JADX WARN: Instruction removed from duplicated block: B:35:0x010a, please report this as an issue */
    public void updateCarrierText() {
        CharSequence string;
        boolean z;
        List<SubscriptionInfo> list;
        int[] iArr;
        CharSequence charSequence;
        CharSequence string2;
        CharSequence carrierTextForSimState;
        ServiceState serviceState;
        if (this.mKeyguardUpdateMonitor == null) {
            return;
        }
        List<SubscriptionInfo> subscriptionInfo = getSubscriptionInfo();
        int size = subscriptionInfo.size();
        int[] iArr2 = new int[size];
        int[] iArr3 = new int[this.mSimSlotsNumber];
        for (int i = 0; i < this.mSimSlotsNumber; i++) {
            iArr3[i] = -1;
        }
        CharSequence[] charSequenceArr = new CharSequence[size];
        boolean z2 = Settings.Global.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) == 1;
        int i2 = 0;
        boolean z3 = false;
        boolean z4 = true;
        while (i2 < size) {
            int subscriptionId = subscriptionInfo.get(i2).getSubscriptionId();
            charSequenceArr[i2] = "";
            iArr2[i2] = subscriptionId;
            iArr3[subscriptionInfo.get(i2).getSimSlotIndex()] = i2;
            IccCardConstants.State simState = this.mKeyguardUpdateMonitor.getSimState(subscriptionId);
            int simSlotIndex = subscriptionInfo.get(i2).getSimSlotIndex();
            CharSequence charSequenceCreateCarrierNameFromSpn = createCarrierNameFromSpn(simSlotIndex);
            if (CustomizeFeatureOption.isSupportNetworkStatus()) {
                charSequenceCreateCarrierNameFromSpn = appendNetworkTypeCarrierName(charSequenceCreateCarrierNameFromSpn, subscriptionInfo.get(i2));
            }
            int i3 = size;
            if (FeatureOption.isOppoVersionExp()) {
                iArr = iArr3;
                if (SimStateHelper.getInstance(this.mContext).isVoWifiState(subscriptionInfo.get(i2).getSimSlotIndex()) && isOperatorNeedShowVoWifi(subscriptionInfo.get(i2))) {
                    String strCreateCarrierInfoForExpOperator = ((ColorQSCarrierTextControllerEx) ColorOSSystemUiManager.getInstance().getComponent(ColorQSCarrierTextControllerEx.class)).createCarrierInfoForExpOperator(charSequenceCreateCarrierNameFromSpn, subscriptionInfo.get(i2));
                    StringBuilder sb = new StringBuilder();
                    list = subscriptionInfo;
                    sb.append("createCarrierInfoForExpOperator carrierInfoForExpOperator= ");
                    sb.append(strCreateCarrierInfoForExpOperator);
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
                    boolean zIsEmpty = strCreateCarrierInfoForExpOperator.isEmpty();
                    charSequence = strCreateCarrierInfoForExpOperator;
                    if (zIsEmpty) {
                    }
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText nameFromSpn: " + ((Object) charSequence));
                    string2 = charSequence;
                    if (z2) {
                        string2 = charSequence;
                        if (!SimStateHelper.getInstance(this.mContext).isVoWifiState(simSlotIndex)) {
                            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "slot:" + simSlotIndex + "isAirPlaneMode, and no vowifi.");
                            string2 = getContext().getString(R.string.kg_no_service);
                        }
                    }
                    carrierTextForSimState = getCarrierTextForSimState(simState, string2);
                    if (this.mEmergencyShouldUpdate && SimStateHelper.getInstance(this.mContext).isEmergencyOnly(this.mKeyguardUpdateMonitor.mServiceStates.get(Integer.valueOf(subscriptionId)))) {
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText emergency_calls_only");
                        carrierTextForSimState = getContext().getString(R.string.emergency_calls_only);
                    }
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText carrierTextForSimState: " + ((Object) carrierTextForSimState));
                    if (carrierTextForSimState != null) {
                        charSequenceArr[i2] = carrierTextForSimState;
                        z4 = false;
                    }
                    if (simState != IccCardConstants.State.READY && (serviceState = this.mKeyguardUpdateMonitor.mServiceStates.get(Integer.valueOf(subscriptionId))) != null && serviceState.getDataRegState() == 0 && (serviceState.getRilDataRadioTechnology() != 18 || (this.mWifiManager.isWifiEnabled() && this.mWifiManager.getConnectionInfo() != null && this.mWifiManager.getConnectionInfo().getBSSID() != null))) {
                        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "SIM ready and in service: subId=" + subscriptionId);
                        z3 = true;
                    }
                    i2++;
                    size = i3;
                    subscriptionInfo = list;
                    iArr3 = iArr;
                } else {
                    list = subscriptionInfo;
                }
            } else {
                list = subscriptionInfo;
                iArr = iArr3;
            }
            charSequence = charSequenceCreateCarrierNameFromSpn;
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText nameFromSpn: " + ((Object) charSequence));
            string2 = charSequence;
            if (z2) {
                string2 = charSequence;
                if (!SimStateHelper.getInstance(this.mContext).isVoWifiState(simSlotIndex)) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "slot:" + simSlotIndex + "isAirPlaneMode, and no vowifi.");
                    string2 = getContext().getString(R.string.kg_no_service);
                }
            }
            carrierTextForSimState = getCarrierTextForSimState(simState, string2);
            if (this.mEmergencyShouldUpdate) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText emergency_calls_only");
                carrierTextForSimState = getContext().getString(R.string.emergency_calls_only);
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateCarrierText carrierTextForSimState: " + ((Object) carrierTextForSimState));
            if (carrierTextForSimState != null) {
                charSequenceArr[i2] = carrierTextForSimState;
                z4 = false;
            }
            if (simState != IccCardConstants.State.READY) {
            }
            i2++;
            size = i3;
            subscriptionInfo = list;
            iArr3 = iArr;
        }
        if (!(z3 && SimStateHelper.getInstance(this.mContext).isAnySimInVoWifiState()) && z2) {
            string = getContext().getString(R.string.airplane_mode);
        } else if (z4) {
            if (needShowNoSim()) {
                string = getContext().getString(R.string.keyguard_carrier_no_sim);
            } else if (SimStateHelper.getInstance(this.mContext).showNoNetwork()) {
                string = concatenate(getContext().getString(R.string.keyguard_carrier_no_sim), getContext().getString(R.string.kg_no_network), this.mNoSimSeparator);
            } else {
                string = makeCarrierStringOnEmergencyCapable(getMissingSimMessage(), getContext().getString(R.string.emergency_calls_only));
            }
        } else {
            string = SimStateHelper.getInstance(this.mContext).showNoNetwork() ? getContext().getString(R.string.kg_no_network) : null;
        }
        if (TextUtils.isEmpty(string) && (!z2 || SimStateHelper.getInstance(this.mContext).isAnySimInVoWifiState())) {
            string = joinNotEmpty(this.mSeparator, charSequenceArr);
        }
        CharSequence charSequence2 = string;
        int length = iArr2.length;
        int i4 = 0;
        while (true) {
            if (i4 >= length) {
                z = false;
                break;
            } else {
                if (SubscriptionManager.isValidSubscriptionId(iArr2[i4])) {
                    z = true;
                    break;
                }
                i4++;
            }
        }
        String dataUsageInfo = (z && !z2 && this.mShowDateUsage && NetworkServiceProxy.isAnySimEnabled(this.mContext)) ? this.mColorDataUsageController.getDataUsageInfo() : "";
        if (TextUtils.isEmpty(charSequence2)) {
            return;
        }
        postToCallback(new ColorCarrierTextCallbackInfo(dataUsageInfo, charSequence2, charSequenceArr, !z4, iArr2, z2));
    }

    @VisibleForTesting
    protected void postToCallback(final ColorCarrierTextCallbackInfo colorCarrierTextCallbackInfo) {
        Handler handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        for (int i = 0; i < this.mCarrierTextCallbacks.size(); i++) {
            final CarrierTextCallback carrierTextCallback = this.mCarrierTextCallbacks.get(i).get();
            if (carrierTextCallback != null) {
                handler.post(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSCarrierTextController$fyxZ-X-oROHV9chBxoGSMuhErCM
                    @Override // java.lang.Runnable
                    public final void run() {
                        carrierTextCallback.updateCarrierInfo(colorCarrierTextCallbackInfo);
                    }
                });
            }
        }
    }

    private Context getContext() {
        return this.mContext;
    }

    private String getMissingSimMessage() {
        return this.mTelephonyCapable ? getContext().getString(R.string.keyguard_carrier_no_sim) : "";
    }

    private CharSequence getCarrierTextForSimState(IccCardConstants.State state, CharSequence charSequence) {
        switch (getStatusForIccState(state)) {
            case Normal:
                if (charSequence == null) {
                    charSequence = "";
                }
                return charSequence;
            case SimNotReady:
                return getContext().getString(R.string.emergency_calls_only);
            case NetworkLocked:
                return makeCarrierStringOnEmergencyCapable(this.mContext.getText(R.string.keyguard_network_locked_message), charSequence);
            case SimMissing:
            case SimMissingLocked:
            case SimUnknown:
            default:
                return null;
            case SimPermDisabled:
                return makeCarrierStringOnEmergencyCapable(getContext().getText(R.string.keyguard_permanent_disabled_sim_message_short), charSequence);
            case SimLocked:
                return makeCarrierStringOnEmergencyCapable(getContext().getText(R.string.keyguard_sim_locked_message), charSequence);
            case SimPukLocked:
                return makeCarrierStringOnEmergencyCapable(getContext().getText(R.string.keyguard_sim_puk_locked_message), charSequence);
            case SimIoError:
                return makeCarrierStringOnEmergencyCapable(getContext().getText(R.string.keyguard_sim_error_message_short), charSequence);
        }
    }

    private CharSequence makeCarrierStringOnEmergencyCapable(CharSequence charSequence, CharSequence charSequence2) {
        return this.mIsEmergencyCallCapable ? concatenate(charSequence, charSequence2, this.mNoSimSeparator) : charSequence;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public StatusMode getStatusForIccState(IccCardConstants.State state) {
        if (state == null) {
            return StatusMode.Normal;
        }
        if (!KeyguardUpdateMonitor.getInstance(this.mContext).isDeviceProvisioned() && (state == IccCardConstants.State.ABSENT || state == IccCardConstants.State.PERM_DISABLED)) {
            state = IccCardConstants.State.NETWORK_LOCKED;
        }
        switch (AnonymousClass4.$SwitchMap$com$android$internal$telephony$IccCardConstants$State[state.ordinal()]) {
            case 1:
                return StatusMode.SimMissing;
            case 2:
                return StatusMode.SimMissingLocked;
            case 3:
                return StatusMode.SimNotReady;
            case 4:
                return StatusMode.SimLocked;
            case 5:
                return StatusMode.SimPukLocked;
            case 6:
                return StatusMode.Normal;
            case 7:
                return StatusMode.SimPermDisabled;
            case 8:
                return StatusMode.SimUnknown;
            case 9:
                return StatusMode.SimIoError;
            default:
                return StatusMode.SimUnknown;
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.ColorQSCarrierTextController$4, reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$com$android$internal$telephony$IccCardConstants$State = new int[IccCardConstants.State.values().length];

        static {
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.ABSENT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.NETWORK_LOCKED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.NOT_READY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PIN_REQUIRED.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PUK_REQUIRED.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.READY.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PERM_DISABLED.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.UNKNOWN.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.CARD_IO_ERROR.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode = new int[StatusMode.values().length];
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.Normal.ordinal()] = 1;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimNotReady.ordinal()] = 2;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.NetworkLocked.ordinal()] = 3;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimMissing.ordinal()] = 4;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimPermDisabled.ordinal()] = 5;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimMissingLocked.ordinal()] = 6;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimLocked.ordinal()] = 7;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimPukLocked.ordinal()] = 8;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimIoError.ordinal()] = 9;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$ColorQSCarrierTextController$StatusMode[StatusMode.SimUnknown.ordinal()] = 10;
            } catch (NoSuchFieldError unused19) {
            }
        }
    }

    private static CharSequence concatenate(CharSequence charSequence, CharSequence charSequence2, CharSequence charSequence3) {
        boolean z = !TextUtils.isEmpty(charSequence);
        boolean z2 = !TextUtils.isEmpty(charSequence2);
        if (!z || !z2) {
            if (z) {
                return charSequence;
            }
            return z2 ? charSequence2 : "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(charSequence);
        sb.append(charSequence3);
        sb.append(charSequence2);
        return sb.toString();
    }

    private static CharSequence joinNotEmpty(CharSequence charSequence, CharSequence[] charSequenceArr) {
        int length = charSequenceArr.length;
        if (length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
        for (int i = 0; i < length; i++) {
            if (!TextUtils.isEmpty(charSequenceArr[i]) && (length < 2 || !simForbiddenStatus[i])) {
                if (!TextUtils.isEmpty(sb)) {
                    sb.append(charSequence);
                }
                sb.append(charSequenceArr[i]);
            }
        }
        if (simForbiddenStatus[0] && simForbiddenStatus[1] && simInsertedStatus[0] && simInsertedStatus[1]) {
            sb.append(charSequenceArr[0]);
        }
        return sb.toString();
    }

    public static final class ColorCarrierTextCallbackInfo {
        public boolean airplaneMode;
        public final boolean anySimReady;
        public final CharSequence carrierText;
        public final String dataUsage;
        public final CharSequence[] listOfCarriers;
        public final int[] subscriptionIds;

        @VisibleForTesting
        public ColorCarrierTextCallbackInfo(String str, CharSequence charSequence, CharSequence[] charSequenceArr, boolean z, int[] iArr) {
            this(str, charSequence, charSequenceArr, z, iArr, false);
        }

        @VisibleForTesting
        public ColorCarrierTextCallbackInfo(String str, CharSequence charSequence, CharSequence[] charSequenceArr, boolean z, int[] iArr, boolean z2) {
            this.dataUsage = str;
            this.carrierText = charSequence;
            this.listOfCarriers = charSequenceArr;
            this.anySimReady = z;
            this.subscriptionIds = iArr;
            this.airplaneMode = z2;
        }
    }

    private String appendNetworkTypeCarrierName(CharSequence charSequence, SubscriptionInfo subscriptionInfo) {
        StringBuilder sb = new StringBuilder();
        String strNetworkClassToString = get5GNetworkClass(subscriptionInfo.getSimSlotIndex());
        if (strNetworkClassToString.isEmpty()) {
            strNetworkClassToString = networkClassToString(TelephonyManager.getNetworkClass(getNetworkType(subscriptionInfo.getSubscriptionId())));
        }
        if (!TextUtils.isEmpty(charSequence) && !TextUtils.isEmpty(this.mSeparator)) {
            String[] strArrSplit = charSequence.toString().split(this.mSeparator.toString(), 2);
            for (int i = 0; i < strArrSplit.length; i++) {
                if (!TextUtils.isEmpty(strArrSplit[i])) {
                    if (!TextUtils.isEmpty(strNetworkClassToString)) {
                        strArrSplit[i] = strArrSplit[i] + GAP_OF_STRING + strNetworkClassToString;
                    }
                    if (i <= 0 || !strArrSplit[i].equals(strArrSplit[i - 1])) {
                        if (i > 0) {
                            sb.append(this.mSeparator);
                        }
                        sb.append(strArrSplit[i]);
                    }
                }
            }
        } else {
            sb.append(charSequence);
        }
        return sb.toString();
    }

    private int getNetworkType(int i) {
        ServiceState serviceState = this.mKeyguardUpdateMonitor.mServiceStates.get(Integer.valueOf(i));
        if (serviceState == null || !(serviceState.getDataRegState() == 0 || serviceState.getVoiceRegState() == 0)) {
            return 0;
        }
        int dataNetworkType = serviceState.getDataNetworkType();
        return dataNetworkType == 0 ? serviceState.getVoiceNetworkType() : dataNetworkType;
    }

    private String networkClassToString(int i) {
        String[] strArr = {"", "", POSTFIX_3G, POSTFIX_4G};
        String str = i < strArr.length ? strArr[i] : null;
        return str == null ? "" : str;
    }

    protected boolean isOperatorNeedShowVoWifi(SubscriptionInfo subscriptionInfo) {
        IccCardConstants.State simState = this.mKeyguardUpdateMonitor.getSimState(subscriptionInfo.getSubscriptionId());
        return (simState == IccCardConstants.State.PIN_REQUIRED || simState == IccCardConstants.State.PUK_REQUIRED) ? false : true;
    }

    private String get5GNetworkClass(int i) {
        return (SubscriptionManager.isValidSlotIndex(i) && ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isFiveG(i)) ? this.mContext.getString(R.string.data_connection_5g) : "";
    }

    public void setShowDateUsage(boolean z) {
        this.mShowDateUsage = z;
    }
}
