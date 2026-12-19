package com.android.keyguard;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.SystemProperties;
import android.telephony.CarrierConfigManager;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import com.android.internal.telephony.IccCardConstants;
import com.android.settingslib.WirelessUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.statusbar.policy.FiveGServiceClient;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class CarrierTextController {
    private static final boolean DEBUG = true;
    private static final String TAG = "CarrierTextController";
    private CarrierTextCallback mCarrierTextCallback;
    private Context mContext;

    @VisibleForTesting
    protected boolean mDisplayOpportunisticSubscriptionCarrierText;
    private FiveGServiceClient mFiveGServiceClient;
    private final boolean mIsEmergencyCallCapable;

    @VisibleForTesting
    protected KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private CharSequence mSeparator;
    private boolean mShowAirplaneMode;
    private boolean mShowMissingSim;
    private boolean[] mSimErrorState;
    private final int mSimSlotsNumber;
    private boolean mTelephonyCapable;
    private WifiManager mWifiManager;
    private final WakefulnessLifecycle.Observer mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.android.keyguard.CarrierTextController.1
        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onFinishedWakingUp() {
            CarrierTextController.this.mCarrierTextCallback.finishedWakingUp();
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedGoingToSleep() {
            CarrierTextController.this.mCarrierTextCallback.startedGoingToSleep();
        }
    };

    @VisibleForTesting
    protected final KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.keyguard.CarrierTextController.2
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onRefreshCarrierInfo() {
            Log.d(CarrierTextController.TAG, "onRefreshCarrierInfo(), mTelephonyCapable: " + Boolean.toString(CarrierTextController.this.mTelephonyCapable));
            CarrierTextController.this.updateCarrierText();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onTelephonyCapable(boolean z) {
            Log.d(CarrierTextController.TAG, "onTelephonyCapable() mTelephonyCapable: " + Boolean.toString(z));
            CarrierTextController.this.mTelephonyCapable = z;
            CarrierTextController.this.updateCarrierText();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            if (i2 < 0 || i2 >= CarrierTextController.this.mSimSlotsNumber) {
                Log.d(CarrierTextController.TAG, "onSimStateChanged() - slotId invalid: " + i2 + " mTelephonyCapable: " + Boolean.toString(CarrierTextController.this.mTelephonyCapable));
                return;
            }
            Log.d(CarrierTextController.TAG, "onSimStateChanged: " + CarrierTextController.this.getStatusForIccState(state));
            if (CarrierTextController.this.getStatusForIccState(state) == StatusMode.SimIoError) {
                CarrierTextController.this.mSimErrorState[i2] = true;
                CarrierTextController.this.updateCarrierText();
            } else if (CarrierTextController.this.mSimErrorState[i2]) {
                CarrierTextController.this.mSimErrorState[i2] = false;
                CarrierTextController.this.updateCarrierText();
            }
        }
    };
    private int mActiveMobileDataSubscription = -1;
    private PhoneStateListener mPhoneStateListener = new PhoneStateListener() { // from class: com.android.keyguard.CarrierTextController.3
        @Override // android.telephony.PhoneStateListener
        public void onActiveDataSubscriptionIdChanged(int i) {
            CarrierTextController.this.mActiveMobileDataSubscription = i;
            if (CarrierTextController.this.mKeyguardUpdateMonitor != null) {
                CarrierTextController.this.updateCarrierText();
            }
        }
    };
    private WakefulnessLifecycle mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);

    public interface CarrierTextCallback {
        default void finishedWakingUp() {
        }

        default void startedGoingToSleep() {
        }

        default void updateCarrierInfo(CarrierTextCallbackInfo carrierTextCallbackInfo) {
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

    public CarrierTextController(Context context, CharSequence charSequence, boolean z, boolean z2) {
        this.mContext = context;
        this.mIsEmergencyCallCapable = context.getResources().getBoolean(ResourceUtil.android_bool_config_voice_capable);
        this.mShowAirplaneMode = z;
        this.mShowMissingSim = z2;
        this.mWifiManager = (WifiManager) context.getSystemService("wifi");
        this.mSeparator = charSequence;
        this.mSimSlotsNumber = ((TelephonyManager) context.getSystemService("phone")).getPhoneCount();
        this.mSimErrorState = new boolean[this.mSimSlotsNumber];
        updateDisplayOpportunisticSubscriptionCarrierText(SystemProperties.getBoolean("persist.radio.display_opportunistic_carrier", false));
    }

    private CharSequence updateCarrierTextWithSimIoError(CharSequence charSequence, CharSequence[] charSequenceArr, int[] iArr, boolean z) {
        CharSequence carrierTextForSimState = getCarrierTextForSimState(IccCardConstants.State.CARD_IO_ERROR, "");
        int i = 0;
        while (true) {
            boolean[] zArr = this.mSimErrorState;
            if (i >= zArr.length) {
                return charSequence;
            }
            if (zArr[i]) {
                if (z) {
                    return concatenate(carrierTextForSimState, getContext().getText(ResourceUtil.android_string_emergency_calls_only), this.mSeparator);
                }
                if (iArr[i] != -1) {
                    int i2 = iArr[i];
                    charSequenceArr[i2] = concatenate(carrierTextForSimState, charSequenceArr[i2], this.mSeparator);
                } else {
                    charSequence = concatenate(charSequence, carrierTextForSimState, this.mSeparator);
                }
            }
            i++;
        }
    }

    public void setListening(CarrierTextCallback carrierTextCallback) {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            return;
        }
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        if (carrierTextCallback != null) {
            this.mCarrierTextCallback = carrierTextCallback;
            if (ConnectivityManager.from(this.mContext).isNetworkSupported(0)) {
                this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
                this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
                this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
                telephonyManager.listen(this.mPhoneStateListener, 4194304);
                return;
            }
            this.mKeyguardUpdateMonitor = null;
            carrierTextCallback.updateCarrierInfo(new CarrierTextCallbackInfo("", null, false, null));
            return;
        }
        this.mCarrierTextCallback = null;
        KeyguardUpdateMonitor keyguardUpdateMonitor = this.mKeyguardUpdateMonitor;
        if (keyguardUpdateMonitor != null) {
            keyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
            this.mWakefulnessLifecycle.removeObserver(this.mWakefulnessObserver);
        }
        telephonyManager.listen(this.mPhoneStateListener, 0);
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

    @VisibleForTesting
    public void updateDisplayOpportunisticSubscriptionCarrierText() {
        this.mDisplayOpportunisticSubscriptionCarrierText = SystemProperties.getBoolean("persist.radio.display_opportunistic_carrier", false);
    }

    @VisibleForTesting
    public void updateDisplayOpportunisticSubscriptionCarrierText(boolean z) {
        this.mDisplayOpportunisticSubscriptionCarrierText = z;
    }

    protected List<SubscriptionInfo> getSubscriptionInfo() {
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

    protected void updateCarrierText() {
        boolean z;
        ServiceState serviceState;
        boolean z2 = getContext().getResources().getBoolean(R.bool.config_show_customize_carrier_name);
        List<SubscriptionInfo> subscriptionInfo = getSubscriptionInfo();
        int size = subscriptionInfo.size();
        int[] iArr = new int[size];
        Log.d(TAG, "updateCarrierText(): " + size);
        int[] iArr2 = new int[this.mSimSlotsNumber];
        for (int i = 0; i < this.mSimSlotsNumber; i++) {
            iArr2[i] = -1;
        }
        CharSequence[] charSequenceArr = new CharSequence[size];
        int i2 = 0;
        boolean z3 = false;
        boolean z4 = true;
        while (true) {
            if (i2 >= size) {
                break;
            }
            int subscriptionId = subscriptionInfo.get(i2).getSubscriptionId();
            charSequenceArr[i2] = "";
            iArr[i2] = subscriptionId;
            iArr2[subscriptionInfo.get(i2).getSimSlotIndex()] = i2;
            IccCardConstants.State simState = this.mKeyguardUpdateMonitor.getSimState(subscriptionId);
            CharSequence carrierName = subscriptionInfo.get(i2).getCarrierName();
            if (z2) {
                carrierName = getCustomizeCarrierName(carrierName, subscriptionInfo.get(i2));
            }
            CharSequence carrierTextForSimState = getCarrierTextForSimState(simState, carrierName);
            if (carrierTextForSimState != null) {
                charSequenceArr[i2] = carrierTextForSimState;
                z4 = false;
            }
            if (simState == IccCardConstants.State.READY && (serviceState = this.mKeyguardUpdateMonitor.mServiceStates.get(Integer.valueOf(subscriptionId))) != null && serviceState.getDataRegState() == 0 && (serviceState.getRilDataRadioTechnology() != 18 || (this.mWifiManager.isWifiEnabled() && this.mWifiManager.getConnectionInfo() != null && this.mWifiManager.getConnectionInfo().getBSSID() != null))) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "SIM ready and in service: subId=" + subscriptionId);
                z3 = true;
            }
            i2++;
        }
        CharSequence charSequenceMakeCarrierStringOnEmergencyCapable = null;
        if (z4) {
            if (size != 0) {
                charSequenceMakeCarrierStringOnEmergencyCapable = makeCarrierStringOnEmergencyCapable(getMissingSimMessage(), subscriptionInfo.get(0).getCarrierName());
            } else {
                CharSequence text = getContext().getText(ResourceUtil.android_string_emergency_calls_only);
                Intent intentRegisterReceiver = getContext().registerReceiver(null, new IntentFilter("android.provider.Telephony.SPN_STRINGS_UPDATED"));
                if (intentRegisterReceiver != null) {
                    String stringExtra = intentRegisterReceiver.getBooleanExtra("showSpn", false) ? intentRegisterReceiver.getStringExtra("spn") : "";
                    String stringExtra2 = intentRegisterReceiver.getBooleanExtra("showPlmn", false) ? intentRegisterReceiver.getStringExtra("plmn") : "";
                    Log.d(TAG, "Getting plmn/spn sticky brdcst " + stringExtra2 + "/" + stringExtra);
                    text = Objects.equals(stringExtra2, stringExtra) ? stringExtra2 : concatenate(stringExtra2, stringExtra, this.mSeparator);
                }
                charSequenceMakeCarrierStringOnEmergencyCapable = makeCarrierStringOnEmergencyCapable(getMissingSimMessage(), text);
            }
        }
        CharSequence charSequenceUpdateCarrierTextWithSimIoError = updateCarrierTextWithSimIoError(charSequenceMakeCarrierStringOnEmergencyCapable, charSequenceArr, iArr2, z4);
        if (z3 || !WirelessUtils.isAirplaneModeOn(this.mContext)) {
            z = false;
        } else {
            charSequenceUpdateCarrierTextWithSimIoError = getAirplaneModeMessage();
            z = true;
        }
        if (TextUtils.isEmpty(charSequenceUpdateCarrierTextWithSimIoError) && !z) {
            charSequenceUpdateCarrierTextWithSimIoError = joinNotEmpty(this.mSeparator, charSequenceArr);
        }
        postToCallback(new CarrierTextCallbackInfo(charSequenceUpdateCarrierTextWithSimIoError, charSequenceArr, true ^ z4, iArr, z));
    }

    @VisibleForTesting
    protected void postToCallback(final CarrierTextCallbackInfo carrierTextCallbackInfo) {
        Handler handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        final CarrierTextCallback carrierTextCallback = this.mCarrierTextCallback;
        if (carrierTextCallback != null) {
            handler.post(new Runnable() { // from class: com.android.keyguard.-$$Lambda$CarrierTextController$Mi-Je6zX1bpo5TwEBp8HSL1qzz0
                @Override // java.lang.Runnable
                public final void run() {
                    carrierTextCallback.updateCarrierInfo(carrierTextCallbackInfo);
                }
            });
        }
    }

    private Context getContext() {
        return this.mContext;
    }

    private String getMissingSimMessage() {
        return (this.mShowMissingSim && this.mTelephonyCapable) ? getContext().getString(R.string.keyguard_missing_sim_message_short) : "";
    }

    private String getAirplaneModeMessage() {
        return this.mShowAirplaneMode ? getContext().getString(R.string.airplane_mode) : "";
    }

    private CharSequence getCarrierTextForSimState(IccCardConstants.State state, CharSequence charSequence) {
        switch (getStatusForIccState(state)) {
            case Normal:
                return charSequence;
            case SimNotReady:
                return "";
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
                return makeCarrierStringOnLocked(getContext().getText(R.string.keyguard_sim_locked_message), charSequence);
            case SimPukLocked:
                return makeCarrierStringOnLocked(getContext().getText(R.string.keyguard_sim_puk_locked_message), charSequence);
            case SimIoError:
                return makeCarrierStringOnEmergencyCapable(getContext().getText(R.string.keyguard_sim_error_message_short), charSequence);
        }
    }

    private CharSequence makeCarrierStringOnEmergencyCapable(CharSequence charSequence, CharSequence charSequence2) {
        return this.mIsEmergencyCallCapable ? concatenate(charSequence, charSequence2, this.mSeparator) : charSequence;
    }

    private CharSequence makeCarrierStringOnLocked(CharSequence charSequence, CharSequence charSequence2) {
        boolean z = !TextUtils.isEmpty(charSequence);
        boolean z2 = !TextUtils.isEmpty(charSequence2);
        if (z && z2) {
            return this.mContext.getString(R.string.keyguard_carrier_name_with_sim_locked_template, charSequence2, charSequence);
        }
        if (z) {
            return charSequence;
        }
        return z2 ? charSequence2 : "";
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

    /* JADX INFO: renamed from: com.android.keyguard.CarrierTextController$4, reason: invalid class name */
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
            $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode = new int[StatusMode.values().length];
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.Normal.ordinal()] = 1;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimNotReady.ordinal()] = 2;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.NetworkLocked.ordinal()] = 3;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimMissing.ordinal()] = 4;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimPermDisabled.ordinal()] = 5;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimMissingLocked.ordinal()] = 6;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimLocked.ordinal()] = 7;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimPukLocked.ordinal()] = 8;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimIoError.ordinal()] = 9;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[StatusMode.SimUnknown.ordinal()] = 10;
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
        for (int i = 0; i < length; i++) {
            if (!TextUtils.isEmpty(charSequenceArr[i])) {
                if (!TextUtils.isEmpty(sb)) {
                    sb.append(charSequence);
                }
                sb.append(charSequenceArr[i]);
            }
        }
        return sb.toString();
    }

    private static List<CharSequence> append(List<CharSequence> list, CharSequence charSequence) {
        if (!TextUtils.isEmpty(charSequence)) {
            list.add(charSequence);
        }
        return list;
    }

    private CharSequence getCarrierHelpTextForSimState(IccCardConstants.State state, String str, String str2) {
        int i;
        int i2 = AnonymousClass4.$SwitchMap$com$android$keyguard$CarrierTextController$StatusMode[getStatusForIccState(state).ordinal()];
        if (i2 == 3) {
            i = R.string.keyguard_instructions_when_pattern_disabled;
        } else if (i2 == 4) {
            i = R.string.keyguard_missing_sim_instructions_long;
        } else if (i2 != 5) {
            i = i2 != 6 ? 0 : R.string.keyguard_missing_sim_instructions;
        } else {
            i = R.string.keyguard_permanent_disabled_sim_instructions;
        }
        return this.mContext.getText(i);
    }

    public static final class CarrierTextCallbackInfo {
        public boolean airplaneMode;
        public final boolean anySimReady;
        public final CharSequence carrierText;
        public final CharSequence[] listOfCarriers;
        public final int[] subscriptionIds;

        @VisibleForTesting
        public CarrierTextCallbackInfo(CharSequence charSequence, CharSequence[] charSequenceArr, boolean z, int[] iArr) {
            this(charSequence, charSequenceArr, z, iArr, false);
        }

        @VisibleForTesting
        public CarrierTextCallbackInfo(CharSequence charSequence, CharSequence[] charSequenceArr, boolean z, int[] iArr, boolean z2) {
            this.carrierText = charSequence;
            this.listOfCarriers = charSequenceArr;
            this.anySimReady = z;
            this.subscriptionIds = iArr;
            this.airplaneMode = z2;
        }
    }

    private String getCustomizeCarrierName(CharSequence charSequence, SubscriptionInfo subscriptionInfo) {
        StringBuilder sb = new StringBuilder();
        String strNetworkClassToString = networkClassToString(TelephonyManager.getNetworkClass(getNetworkType(subscriptionInfo.getSubscriptionId())));
        String str = get5GNetworkClass(subscriptionInfo);
        if (str == null) {
            str = strNetworkClassToString;
        }
        if (!TextUtils.isEmpty(charSequence)) {
            String[] strArrSplit = charSequence.toString().split(this.mSeparator.toString(), 2);
            for (int i = 0; i < strArrSplit.length; i++) {
                strArrSplit[i] = getLocalString(strArrSplit[i], R.array.origin_carrier_names, R.array.locale_carrier_names);
                if (!TextUtils.isEmpty(strArrSplit[i])) {
                    if (!TextUtils.isEmpty(str)) {
                        strArrSplit[i] = strArrSplit[i] + " " + str;
                    }
                    if (i <= 0 || !strArrSplit[i].equals(strArrSplit[i - 1])) {
                        if (i > 0) {
                            sb.append(this.mSeparator);
                        }
                        sb.append(strArrSplit[i]);
                    }
                }
            }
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
        int[] iArr = {R.string.config_rat_unknown, R.string.config_rat_2g, R.string.config_rat_3g, R.string.config_rat_4g};
        String string = i < iArr.length ? getContext().getResources().getString(iArr[i]) : null;
        return string == null ? "" : string;
    }

    private String getLocalString(String str, int i, int i2) {
        String[] stringArray = getContext().getResources().getStringArray(i);
        String[] stringArray2 = getContext().getResources().getStringArray(i2);
        for (int i3 = 0; i3 < stringArray.length; i3++) {
            if (stringArray[i3].equalsIgnoreCase(str)) {
                return stringArray2[i3];
            }
        }
        return str;
    }

    private String get5GNetworkClass(SubscriptionInfo subscriptionInfo) {
        int simSlotIndex = subscriptionInfo.getSimSlotIndex();
        int subscriptionId = subscriptionInfo.getSubscriptionId();
        if (this.mFiveGServiceClient == null) {
            this.mFiveGServiceClient = FiveGServiceClient.getInstance(this.mContext);
            this.mFiveGServiceClient.registerCallback(this.mCallback);
        }
        if (this.mFiveGServiceClient.getCurrentServiceState(simSlotIndex).isNrIconTypeValid() && isDataRegisteredOnLte(subscriptionId)) {
            return this.mContext.getResources().getString(R.string.data_connection_5g);
        }
        return null;
    }

    private boolean isDataRegisteredOnLte(int i) {
        int dataNetworkType = ((TelephonyManager) this.mContext.getSystemService("phone")).getDataNetworkType(i);
        return dataNetworkType == 13 || dataNetworkType == 19;
    }
}
