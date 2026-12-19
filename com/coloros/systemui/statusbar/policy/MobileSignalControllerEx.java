package com.coloros.systemui.statusbar.policy;

import android.content.Context;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import android.telephony.SubscriptionInfo;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.statusbar.network.ColorATTSignalIcons;
import com.coloros.customize.systemui.statusbar.policy.MobileSignalExpController;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.statusbar.network.ColorCuSignalIcons;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class MobileSignalControllerEx {
    private static final String TAG = "MobileSignalControllerEx";
    private static MobileSignalControllerEx sInstance;
    private static ColorSignalIcons sTelecom;
    private Context mContext;
    private NetworkControllerImplEx mNetworkControllerImpEx;
    private boolean mShowVolteIcon;
    private int[] mDataActivityState = {0, 0};
    private boolean[] mDataConnected = {false, false};
    private boolean[] mIsFiveG = {false, false};
    private boolean mIsWifiConnected = false;
    private int[] mDataNetType = {0, 0};
    private boolean[] mIsInCall = {false, false};
    private int mVolteIcon = 0;
    private int mVowifiIcon = 0;
    private int mNoVolteIcon = 0;
    private int[] mDataActivityIcons = {0, 0};
    private String mVolteContenDescription = "";
    private String mVowifiContenDescription = "";
    private boolean[] mShouldShowVolte = {false, false};
    private boolean[] mShouldShowVowifi = {false, false};
    private int[] mCardTypeFromTint = {-1, -1};
    private int[] mLastDataNetType = {0, 0};

    public static MobileSignalControllerEx getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new MobileSignalControllerEx(context);
        }
        return sInstance;
    }

    private MobileSignalControllerEx(Context context) {
        this.mShowVolteIcon = false;
        this.mContext = context;
        initTelCom();
        this.mShowVolteIcon = this.mContext.getResources().getBoolean(R.bool.config_display_volte);
        this.mNetworkControllerImpEx = (NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class);
    }

    private void initTelCom() {
        if (StatusBarFeatureOption.isCuSignalViewLayout()) {
            sTelecom = new ColorCuSignalIcons();
        } else if (CustomizeFeatureOption.isAttSignalViewLayout()) {
            sTelecom = new ColorATTSignalIcons();
        } else {
            sTelecom = new ColorSignalIcons();
        }
    }

    private boolean shouldShowVolte(int i, ServiceState serviceState, int i2) {
        if (((MobileSignalExpController) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalExpController.class)).hasRegisteredOnCHVolteNet(serviceState, i2)) {
            return false;
        }
        return i == 13 || i == 18 || i == 139 || i == 19 || i == 100 || i == 20 || i == 21;
    }

    public void updateVolteOrVowifiIcon(int i, boolean z, int i2, int i3, boolean z2, boolean z3, boolean z4, int i4, ServiceState serviceState, boolean z5) {
        boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        boolean[] zArr = {false, false};
        boolean z6 = simInsertedStatus[0] && simInsertedStatus[1];
        zArr[0] = simInsertedStatus[0] && !simForbiddenStatus[0];
        zArr[1] = simInsertedStatus[1] && !simForbiddenStatus[1];
        if (i4 == 0) {
            this.mShouldShowVowifi[i] = false;
            this.mShouldShowVolte[i] = this.mShowVolteIcon && z && z4 && (z2 || z3) && shouldShowVolte(i3, serviceState, i);
        } else if (1 == i4) {
            this.mShouldShowVolte[i] = false;
            this.mShouldShowVowifi[i] = z5 && (z2 || z3) && this.mIsWifiConnected;
        } else {
            this.mShouldShowVowifi[i] = false;
            this.mShouldShowVolte[i] = false;
        }
        for (int i5 = 0; i5 <= 1; i5++) {
            boolean[] zArr2 = this.mShouldShowVolte;
            zArr2[i5] = zArr2[i5] && zArr[i5];
            boolean[] zArr3 = this.mShouldShowVowifi;
            zArr3[i5] = zArr3[i5] && zArr[i5];
        }
        updateVolteIcon(z6);
        updateVowifiIcon(z6);
        updateNoVolteIcon(i, z);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateVolteOrVowifiIcon : ,slotId = " + i + ",simInsert1 = " + simInsertedStatus[0] + ",simInsert2 = " + simInsertedStatus[1] + ",simForbidden1 = " + simForbiddenStatus[0] + ",simForbidden2 = " + simForbiddenStatus[1] + ",mVolteIcon = " + StatusBarUtils.getResourceName(this.mVolteIcon, this.mContext) + ",mVowifiIcon = " + StatusBarUtils.getResourceName(this.mVowifiIcon, this.mContext) + ",isVolteSwitchOn = " + z + ",voiceNetType = " + i2 + ",dataNetType = " + i3 + ",voiceCapable = " + z2 + ",dataCapable = " + z3 + ",imsRegistered = " + z4 + ",registerTech = " + i4 + ",isWfcCallingEnabledbyUser = " + z5 + ",isWifiConnected = " + this.mIsWifiConnected);
    }

    public boolean isVolteOrVowifiStatusChange(int i, boolean z, boolean z2, int i2) {
        return ((i2 == 0 && (z || z2)) == this.mShouldShowVolte[i] && (i2 == 1 && (z || z2)) == this.mShouldShowVowifi[i]) ? false : true;
    }

    public boolean isAnySimInVoWifiState() {
        boolean[] zArr = this.mShouldShowVowifi;
        return zArr[0] || zArr[1];
    }

    public boolean isVoWifiState(int i) {
        return this.mShouldShowVowifi[i];
    }

    public void resetVolteStatus() {
        boolean[] zArr = this.mShouldShowVolte;
        zArr[0] = false;
        zArr[1] = false;
    }

    private void updateVolteIcon(boolean z) {
        boolean[] zArr = this.mShouldShowVolte;
        if (zArr[0] && zArr[1]) {
            this.mVolteIcon = ColorSignalIcons.getVolteIcon(3);
            this.mVolteContenDescription = this.mContext.getString(R.string.accessibility_sim12_volte);
            return;
        }
        if (this.mShouldShowVolte[0] && z) {
            this.mVolteIcon = ColorSignalIcons.getVolteIcon(1);
            this.mVolteContenDescription = this.mContext.getString(R.string.accessibility_sim1_volte);
            return;
        }
        if (this.mShouldShowVolte[1] && z) {
            this.mVolteIcon = ColorSignalIcons.getVolteIcon(2);
            this.mVolteContenDescription = this.mContext.getString(R.string.accessibility_sim2_volte);
            return;
        }
        boolean[] zArr2 = this.mShouldShowVolte;
        if (zArr2[0] || zArr2[1]) {
            this.mVolteIcon = ColorSignalIcons.getVolteIcon(0);
            this.mVolteContenDescription = this.mContext.getString(R.string.accessibility_sim_volte);
        } else {
            this.mVolteIcon = 0;
            this.mVolteContenDescription = "";
        }
    }

    private void updateNoVolteIcon(int i, boolean z) {
        int mainCard = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getMainCard();
        if (StatusBarFeatureOption.isCtHdSupport() && i == mainCard && this.mCardTypeFromTint[i] == 1 && !this.mShouldShowVolte[i] && z) {
            this.mNoVolteIcon = ColorSignalIcons.getNoHdIcon();
        } else {
            this.mNoVolteIcon = 0;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateNoVolteIcon:slotId = " + i + ",isVolteSwitchOn = " + z + ",mCardType = " + this.mCardTypeFromTint[i] + ",mNoVolte = " + StatusBarUtils.getResourceName(this.mNoVolteIcon, this.mContext) + ",MainCard = " + mainCard);
    }

    /* JADX WARN: Code duplicated, block: B:16:0x003e  */
    public boolean getMobileStrengthIconVisibility(int i, boolean z) {
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
        boolean z2 = !z;
        if (z2 && simInsertedStatus[0] && simInsertedStatus[1]) {
            if (simForbiddenStatus[0] && simForbiddenStatus[1]) {
                if (i == 0) {
                    z2 = true;
                } else {
                    z2 = false;
                }
            } else if (simForbiddenStatus[i]) {
                z2 = false;
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getMobileStrengthIconVisibility :slotId = " + i + " SimForbin[" + simForbiddenStatus[0] + ", " + simForbiddenStatus[1] + "] SimInserted[" + simInsertedStatus[0] + ", " + simInsertedStatus[1] + "] visible = " + z2 + " isAirplane = " + z);
        return z2;
    }

    private void updateVowifiIcon(boolean z) {
        boolean[] zArr = this.mShouldShowVowifi;
        if (zArr[0] && zArr[1]) {
            this.mVowifiIcon = ColorSignalIcons.getVowifiIcon(3);
            this.mVowifiContenDescription = this.mContext.getString(R.string.accessibility_vowifi);
        } else if (this.mShouldShowVowifi[0] && z) {
            this.mVowifiIcon = ColorSignalIcons.getVowifiIcon(1);
            this.mVowifiContenDescription = this.mContext.getString(R.string.accessibility_vowifi);
        } else if (this.mShouldShowVowifi[1] && z) {
            this.mVowifiIcon = ColorSignalIcons.getVowifiIcon(2);
            this.mVowifiContenDescription = this.mContext.getString(R.string.accessibility_vowifi);
        } else {
            boolean[] zArr2 = this.mShouldShowVowifi;
            if (zArr2[0] || zArr2[1]) {
                this.mVowifiIcon = ColorSignalIcons.getVowifiIcon(0);
                this.mVowifiContenDescription = this.mContext.getString(R.string.accessibility_vowifi);
            } else {
                this.mVowifiIcon = 0;
                this.mVowifiContenDescription = "";
            }
        }
        ((MobileSignalExpController) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalExpController.class)).updateVoWifiCarrierText(this.mShouldShowVowifi);
    }

    public int getVolteIcon() {
        return this.mVolteIcon;
    }

    public String getVolteContenDescription() {
        return this.mVolteContenDescription;
    }

    public String getVowifiContenDescription() {
        return this.mVowifiContenDescription;
    }

    public int getVowifiIcon() {
        return this.mVowifiIcon;
    }

    public int getNoVolteIcon() {
        return this.mNoVolteIcon;
    }

    public int getDataActivityIcon(int i) {
        return this.mDataActivityIcons[i];
    }

    public int getSignalStrengthIcon(int i, int i2, boolean z) {
        if (!z) {
            return sTelecom.getNoServiceIcon(this.mContext, i);
        }
        return sTelecom.getSignalStrength(this.mContext, i, i2);
    }

    public void setIsFiveG(int i, boolean z) {
        this.mIsFiveG[i] = z;
    }

    public int getDataTypeIcon(int i, int i2, boolean z) {
        int oppoDataType = getOppoDataType(i, i2);
        if (z) {
            return sTelecom.getDataTypeIcon(this.mContext, i, oppoDataType);
        }
        return 0;
    }

    public int getOppoDataType(int i, int i2) {
        return ((MobileSignalExpController) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalExpController.class)).getOppoDataType(i, sTelecom.getOppoDataType(i2), i2);
    }

    public boolean isFiveG() {
        return isFiveG(0) || isFiveG(1);
    }

    public int updateDataTypeByCallState(int i, int i2, ServiceState serviceState, int i3) {
        if (serviceState == null) {
            return this.mDataNetType[i];
        }
        int dataNetworkType = serviceState.getDataNetworkType();
        if (i2 == 2 || i2 == 1) {
            this.mIsInCall[i] = true;
        } else {
            this.mIsInCall[i] = false;
        }
        return updateDataType(i, dataNetworkType, serviceState, i3);
    }

    public int updateDataType(int i, int i2, ServiceState serviceState, int i3) {
        if (serviceState == null) {
            return i2;
        }
        int[] iArr = this.mDataNetType;
        iArr[i] = i2;
        this.mCardTypeFromTint[i] = i3;
        if (this.mIsInCall[i] && !this.mShouldShowVolte[i] && (iArr[i] == 13 || iArr[i] == 19)) {
            this.mDataNetType[i] = serviceState.getVoiceNetworkType();
            int[] iArr2 = this.mDataNetType;
            if (iArr2[i] == 0 || iArr2[i] == 18 || this.mShouldShowVolte[i]) {
                this.mDataNetType[i] = serviceState.getDataNetworkType();
            }
        } else if (i2 == 0 || i2 == 18) {
            int[] iArr3 = this.mDataNetType;
            if (iArr3[i] != 100) {
                iArr3[i] = serviceState.getVoiceNetworkType();
            }
        }
        int nrState = serviceState.getNrState();
        if (nrState == 3 || nrState == 2) {
            this.mDataNetType[i] = 100;
        }
        int[] iArr4 = this.mDataNetType;
        if (iArr4[i] == 13 || iArr4[i] == 19) {
            if (serviceState != null && serviceState.isUsingCarrierAggregation()) {
                this.mDataNetType[i] = 19;
            } else {
                this.mDataNetType[i] = 13;
            }
        }
        if (!StatusBarFeatureOption.isCmccVolteIcon()) {
            ColorSignalIcons colorSignalIcons = sTelecom;
            if (i3 == 1 && this.mDataNetType[i] == 13 && StatusBarFeatureOption.isCaSupport()) {
                this.mDataNetType[i] = 19;
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateDataType : slotId = " + i + ",isInCall = " + this.mIsInCall[i] + ",dataType = " + i2 + ",nrState = " + nrState + ",mDataNetType = " + this.mDataNetType[i] + ",carType = " + i3);
        return this.mDataNetType[i];
    }

    public void updateDataActivityState(int i, int i2) {
        int[] iArr = this.mDataActivityState;
        if (iArr[i] != i2) {
            iArr[i] = i2;
            this.mDataActivityIcons[i] = this.mDataConnected[i] ? sTelecom.getDataActivityDirection(this.mContext, i, i2) : 0;
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateDataActivityState:slotId = " + i + " dataState = " + i2 + " resourceName = " + StatusBarUtils.getResourceName(this.mDataActivityIcons[i], this.mContext));
        }
    }

    public void updateDataConnected(int i, boolean z) {
        boolean[] zArr = this.mDataConnected;
        if (zArr[i] != z) {
            zArr[i] = z;
            this.mDataActivityIcons[i] = z ? sTelecom.getDataActivityDirection(this.mContext, i, this.mDataActivityState[i]) : 0;
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateDataConnected:slotId = " + i + " dataConnected = " + z + " resourceName = " + StatusBarUtils.getResourceName(this.mDataActivityIcons[i], this.mContext));
        }
    }

    public boolean isDataTypeChanged(int i, int i2) {
        int[] iArr = this.mLastDataNetType;
        if (iArr[i] == i2) {
            return false;
        }
        iArr[i] = i2;
        return true;
    }

    public int updateFiveGSignalStrength(int i, SignalStrength signalStrength, boolean z) {
        if (!FeatureOption.isPlatformMtk() || signalStrength == null) {
            return 0;
        }
        if (!signalStrength.isGsm() && z) {
            return signalStrength.getCdmaLevel();
        }
        return signalStrength.getLevel();
    }

    /* JADX WARN: Code duplicated, block: B:28:0x0066  */
    public int updateSignalStrength(int i, ServiceState serviceState, SignalStrength signalStrength, SubscriptionInfo subscriptionInfo, boolean z) {
        int level;
        int i2 = 0;
        if (z) {
            if (subscriptionInfo != null) {
                ((MobileSignalExpController) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalExpController.class)).setMccMnc(i, subscriptionInfo);
                this.mCardTypeFromTint[i] = subscriptionInfo.getIconTint();
                level = NetworkServiceProxy.getSignalStrengthLevel(this.mContext, signalStrength, i, this.mCardTypeFromTint[i]);
            } else {
                level = signalStrength.getLevel();
            }
            int[] colorOSLevel = NetworkServiceProxy.getColorOSLevel(signalStrength);
            if (serviceState == null || colorOSLevel == null || colorOSLevel.length != 2) {
                i2 = level;
            } else {
                int voiceRegState = serviceState.getVoiceRegState();
                int dataRegState = serviceState.getDataRegState();
                if (this.mCardTypeFromTint[i] == 1) {
                    if (dataRegState != 0 && voiceRegState == 0) {
                        level = colorOSLevel[0];
                    }
                    i2 = this.mIsInCall[i] ? colorOSLevel[0] : (voiceRegState == 0 || dataRegState != 0) ? level : colorOSLevel[1];
                } else if (voiceRegState == 0 || dataRegState != 0) {
                    i2 = level;
                } else {
                    i2 = colorOSLevel[1];
                }
            }
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateSignalStrength:slotId = " + i + ",connected = " + z + ",currentLevel = " + i2);
        return i2;
    }

    public boolean isFiveG(int i) {
        int[] iArr = this.mDataNetType;
        return iArr[i] == 100 || iArr[i] == 20 || iArr[i] == 21;
    }

    public void setWifiConnected(boolean z) {
        this.mIsWifiConnected = z;
    }
}
