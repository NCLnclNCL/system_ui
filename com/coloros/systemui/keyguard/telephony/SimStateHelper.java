package com.coloros.systemui.keyguard.telephony;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.SystemProperties;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.euicc.EuiccManager;
import android.util.Log;
import android.util.SparseBooleanArray;
import com.android.internal.telephony.IccCardConstants;
import com.android.settingslib.WirelessUtils;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class SimStateHelper {
    private static final String AU_OPERATOR_TELSTRA = "TELSTRA";
    private static final String AU_OPERATOR_TELSTRA_POSTPAID = "TELSTRA_POSTPAID";
    private static final String AU_OPERATOR_TELSTRA_PREPAID = "TELSTRA_PREPAID";
    public static final int DEFAULT_PIN_REMAINS = 3;
    public static final int DEFAULT_PUK_REMAINS = 10;
    private static final String DEFAULT_SIM_SUBSCRIPTION = "persist.radio.default_sim";
    private static final String MTK_GEMINI_FEATURE = "mtk.gemini.support";
    private static final String OPERATOR_SOFTBANK = "SOFTBANK";
    private static final String OPERATOR_YMOBILE = "YMOBILE";
    private static final String OPPO_OPERATOR = "ro.oppo.operator";
    private static final String OPPO_PIN_RETRY_REMAINS_SIM_0 = "gsm.sim.retry.pin1";
    private static final String OPPO_PIN_RETRY_REMAINS_SIM_1 = "gsm.sim.retry.pin1.2";
    private static final String OPPO_PUK_RETRY_REMAINS_SIM_0 = "gsm.sim.retry.puk1";
    private static final String OPPO_PUK_RETRY_REMAINS_SIM_1 = "gsm.sim.retry.puk1.2";
    private static final String PLATFORM_QCOM_STRING = "oppo.hw.manufacturer.qualcomm";
    private static final int SIM_SLOT_ID_1 = 0;
    private static final int SIM_SLOT_ID_2 = 1;
    private static final String TAG = "SimStateHelper";
    private static int sDefaultSubScription;
    private static volatile SimStateHelper sInstance;
    private static boolean sIsMultiSimEnable;
    private static boolean sIsPukUnlockEnable;
    private static int sPhoneCount;
    private Context mContext;
    private final SparseBooleanArray mEsimLockedState = new SparseBooleanArray();
    private boolean mHasServiceSim1;
    private boolean mHasServiceSim2;
    private boolean mIsAuTelstra;
    private boolean mIsOperatorSoftBank;
    private boolean mIsOperatorYMobile;
    private HashMap<Integer, SimData> mSimDatas;

    public static SimStateHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SimStateHelper.class) {
                if (sInstance == null) {
                    sInstance = new SimStateHelper(context);
                }
            }
        }
        return sInstance;
    }

    @SuppressLint({"UseSparseArrays"})
    private SimStateHelper(Context context) {
        this.mContext = context;
        sPhoneCount = 1;
        sDefaultSubScription = 0;
        this.mSimDatas = new HashMap<>();
        loadMSimInfo();
    }

    public void handleServiceStateChanged(int i, ServiceState serviceState) {
        if (i == 0) {
            this.mHasServiceSim1 = hasService(serviceState);
        } else if (i == 1) {
            this.mHasServiceSim2 = hasService(serviceState);
        }
    }

    public boolean hasService() {
        return this.mHasServiceSim1 || this.mHasServiceSim2;
    }

    private boolean hasService(ServiceState serviceState) {
        if (serviceState != null) {
            boolean zIsEmergencyOnly = serviceState.isEmergencyOnly();
            KgdLogUtil.normal(TAG, "getVoiceRegState = " + serviceState.getVoiceRegState() + ", getDataRegState = " + serviceState.getDataRegState() + ", isEmergencyOnly = " + zIsEmergencyOnly);
            if (zIsEmergencyOnly) {
                return true;
            }
            int voiceRegState = serviceState.getVoiceRegState();
            if (voiceRegState != 1) {
                return voiceRegState == 2 || voiceRegState != 3;
            }
            if (serviceState.getDataRegState() != 1 && serviceState.getDataRegState() != 3 && serviceState.getDataRegState() != 2) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmergencyOnly(ServiceState serviceState) {
        return (serviceState == null || !serviceState.isEmergencyOnly() || isVoWifiState(0) || isVoWifiState(1)) ? false : true;
    }

    public boolean showNoNetwork() {
        return (getInstance(this.mContext).hasService() || isVoWifiState(0) || isVoWifiState(1)) ? false : true;
    }

    public boolean isVoWifiState(int i) {
        boolean zIsVoWifiState = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isVoWifiState(i);
        KgdLogUtil.normal(TAG, "isSimVoWifi = " + zIsVoWifiState + ", slotId = " + i);
        return zIsVoWifiState;
    }

    public boolean isAnySimInVoWifiState() {
        return isVoWifiState(0) || isVoWifiState(1);
    }

    public boolean isAirPlaneMode() {
        return WirelessUtils.isAirplaneModeOn(this.mContext);
    }

    public int getSimPinRemains(int i) {
        try {
            String telephonyProperty = TelephonyManager.getTelephonyProperty(i, i == 0 ? OPPO_PIN_RETRY_REMAINS_SIM_0 : OPPO_PIN_RETRY_REMAINS_SIM_1, Integer.toString(3));
            KgdLogUtil.normal(TAG, "getSimPinRemains(), slotID=" + i + ", simPinRetry=" + telephonyProperty);
            return Integer.parseInt(telephonyProperty);
        } catch (NumberFormatException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getSimPinRemains(), slotID=" + i + e.getMessage(), e);
            return 3;
        }
    }

    public int getSimPukRemains(int i) {
        try {
            String telephonyProperty = TelephonyManager.getTelephonyProperty(i, i == 0 ? OPPO_PUK_RETRY_REMAINS_SIM_0 : OPPO_PUK_RETRY_REMAINS_SIM_1, Integer.toString(10));
            KgdLogUtil.normal(TAG, "getSimPukRemains(), slotID=" + i + ", simPukRetry=" + telephonyProperty);
            return Integer.parseInt(telephonyProperty);
        } catch (NumberFormatException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getSimPukRemains(), slotID=" + i + e.getMessage(), e);
            return 10;
        }
    }

    private void loadMSimInfo() {
        if (this.mContext.getPackageManager().hasSystemFeature(PLATFORM_QCOM_STRING)) {
            TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
            if (telephonyManager != null) {
                sPhoneCount = telephonyManager.getPhoneCount();
                sIsMultiSimEnable = telephonyManager.isMultiSimEnabled();
            } else {
                Log.w(TAG, "loadMSimInfo(), get TelephonyManagerService null.");
            }
        } else {
            sIsMultiSimEnable = this.mContext.getPackageManager().hasSystemFeature(MTK_GEMINI_FEATURE);
            sPhoneCount = sIsMultiSimEnable ? 2 : 1;
            sDefaultSubScription = SystemProperties.getInt(DEFAULT_SIM_SUBSCRIPTION, 0);
        }
        sIsPukUnlockEnable = this.mContext.getResources().getBoolean(R.bool.config_enable_puk_unlock_screen);
        String str = SystemProperties.get(OPPO_OPERATOR, "");
        this.mIsOperatorSoftBank = OPERATOR_SOFTBANK.equalsIgnoreCase(str);
        this.mIsOperatorYMobile = OPERATOR_YMOBILE.equalsIgnoreCase(str);
        this.mIsAuTelstra = str.equalsIgnoreCase(AU_OPERATOR_TELSTRA) || str.equalsIgnoreCase(AU_OPERATOR_TELSTRA_PREPAID) || str.equalsIgnoreCase(AU_OPERATOR_TELSTRA_POSTPAID);
        KgdLogUtil.normal(TAG, "loadMSimInfo(), phoneCount=" + sPhoneCount + ", isMultiSimEnable=" + sIsMultiSimEnable + ", defaultSubScription=" + sDefaultSubScription + ", sIsPukUnlockEnable=" + sIsPukUnlockEnable + ", mIsOperatorSoftBank=" + this.mIsOperatorSoftBank + ", mIsOperatorYMobile=" + this.mIsOperatorYMobile + ", mIsAuTelstra=" + this.mIsAuTelstra);
    }

    public static int getPhoneCount() {
        return sPhoneCount;
    }

    public static boolean isMultiSimEnable() {
        return sIsMultiSimEnable;
    }

    public static int getDefaultSubscription() {
        return sDefaultSubScription;
    }

    public int[] getSimPinLockedIds() {
        for (int i = 0; i < sPhoneCount; i++) {
            int[] subId = SubscriptionManager.getSubId(i);
            if (subId != null && subId.length >= 1) {
                KgdLogUtil.normal(TAG, "getSimPinLockedIds(), slotId=" + i + ", subId=" + subId[0]);
                if (getSimState(subId[0]) == IccCardConstants.State.PIN_REQUIRED) {
                    return new int[]{i, subId[0]};
                }
            } else {
                KgdLogUtil.normal(TAG, "getSimPinLockedIds(), getSubId null, slotId=" + i);
            }
        }
        return null;
    }

    public int[] getSimPukLockedIds() {
        for (int i = 0; i < sPhoneCount; i++) {
            int[] subId = SubscriptionManager.getSubId(i);
            if (subId != null && subId.length >= 1) {
                KgdLogUtil.normal(TAG, "getSimPukLockedIds(), slotId=" + i + ", subId=" + subId[0]);
                if (getSimState(subId[0]) == IccCardConstants.State.PUK_REQUIRED) {
                    return new int[]{i, subId[0]};
                }
            } else {
                KgdLogUtil.normal(TAG, "getSimPukLockedIds(), getSubId null, slotId=" + i);
            }
        }
        return null;
    }

    public static boolean isPukUnlockEnable() {
        return sIsPukUnlockEnable;
    }

    public IccCardConstants.State getSimState(int i) {
        if (this.mSimDatas.containsKey(Integer.valueOf(i))) {
            return this.mSimDatas.get(Integer.valueOf(i)).mSimState;
        }
        return IccCardConstants.State.UNKNOWN;
    }

    public void handleSimStateChanged(int i, int i2, IccCardConstants.State state) {
        if (!SubscriptionManager.isValidSubscriptionId(i) && state == IccCardConstants.State.ABSENT) {
            for (SimData simData : this.mSimDatas.values()) {
                if (simData.mSlotId == i2) {
                    simData.mSimState = IccCardConstants.State.ABSENT;
                }
            }
        }
        SimData simData2 = this.mSimDatas.get(Integer.valueOf(i));
        if (simData2 == null) {
            simData2 = new SimData(i, i2, state);
            this.mSimDatas.put(Integer.valueOf(i), simData2);
        } else {
            simData2.mSubId = i;
            simData2.mSlotId = i2;
            simData2.mSimState = state;
        }
        boolean zIsEsimLocked = isEsimLocked(i);
        this.mEsimLockedState.put(i2, zIsEsimLocked);
        KgdLogUtil.normal(TAG, "handleSimStateChanged(), " + simData2 + ",isEsimLocked=" + zIsEsimLocked);
    }

    public void refreshSimState(int i, int i2, IccCardConstants.State state) {
        SimData simData = this.mSimDatas.get(Integer.valueOf(i));
        if (simData != null && simData.mSimState == IccCardConstants.State.READY && state == IccCardConstants.State.PIN_REQUIRED) {
            return;
        }
        if (simData == null) {
            simData = new SimData(i, i2, state);
            this.mSimDatas.put(Integer.valueOf(i), simData);
        } else {
            simData.mSimState = state;
        }
        boolean zIsEsimLocked = isEsimLocked(i);
        this.mEsimLockedState.put(i2, zIsEsimLocked);
        KgdLogUtil.normal(TAG, "refreshSimState(), " + simData + ",isEsimLocked=" + zIsEsimLocked);
    }

    public int getSimPinPukSubId(int i) {
        int[] subId = SubscriptionManager.getSubId(i);
        if (subId == null || subId.length < 1 || !(getSimState(subId[0]) == IccCardConstants.State.PIN_REQUIRED || getSimState(subId[0]) == IccCardConstants.State.PUK_REQUIRED)) {
            return 1;
        }
        return subId[0];
    }

    private class SimData {
        IccCardConstants.State mSimState;
        int mSlotId;
        int mSubId;

        SimData(int i, int i2, IccCardConstants.State state) {
            this.mSubId = i;
            this.mSlotId = i2;
            this.mSimState = state;
        }

        public String toString() {
            return "SimData{state=" + this.mSimState + ", slotId=" + this.mSlotId + ", subId=" + this.mSubId + "}";
        }
    }

    public boolean getIsAuTelstra() {
        return this.mIsAuTelstra;
    }

    public boolean isOperatorSoftBank() {
        return this.mIsOperatorSoftBank;
    }

    public boolean isOperatorYMobile() {
        return this.mIsOperatorYMobile;
    }

    public boolean isSimPinSecure() {
        HashMap<Integer, SimData> map = this.mSimDatas;
        if (map != null && !map.isEmpty()) {
            for (SimData simData : this.mSimDatas.values()) {
                if (simData.mSimState == IccCardConstants.State.PIN_REQUIRED || simData.mSimState == IccCardConstants.State.PUK_REQUIRED) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isEsimLocked(int i) {
        Context context;
        SubscriptionInfo activeSubscriptionInfo;
        return KeyguardFeatureOption.isSupportEsimCard() && (context = this.mContext) != null && i != -1 && ((EuiccManager) context.getSystemService("euicc")).isEnabled() && (activeSubscriptionInfo = SubscriptionManager.from(this.mContext).getActiveSubscriptionInfo(i)) != null && activeSubscriptionInfo.isEmbedded();
    }

    public boolean isEsimLockedBySlot(int i) {
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            return this.mEsimLockedState.get(i);
        }
        return false;
    }
}
