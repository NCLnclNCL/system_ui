package com.coloros.customize.systemui.statusbar.policy;

import android.content.Context;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.text.TextUtils;
import android.util.SparseArray;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.ColorQSCarrierTextController;

/* JADX INFO: loaded from: classes2.dex */
public class MobileSignalExpController {
    private static final String[] SHOW_ATLEAST_G_MCCMNC = {"26201", "20416", "20402", "20420", "26002"};
    private static final String TAG = "MobileSignalExpController";
    private static MobileSignalExpController sInstance;
    private ColorOSTelephonyManager mColorPhone;
    private Context mContext;
    private final String[] mShowLteInstead4GMccMncs = {"26006", "26007", "26098", "26201"};
    private final String[] mShowLteInstead4GRegionOrOperators = {"PL"};
    private final String[] mHasCHVolteMccMncs = {"22801", "23420", "20404", "20408", "21405", "21407", "23410", "26203", "26207", "20801", "20810", "23415", "26202", "26209", "22210", "21401", "26801", "22601", "26003", "26005", "21403", "21404", "26803", "26806"};
    private final String[] mShow4Dot5GRegionOrOperators = {"TR", "TELCEL"};
    private boolean[] mShouldUpdateVowifiText = {false, false};
    private boolean[] mLastUpdateVowifiText = {false, false};
    private SparseArray<String> mMccMncMap = new SparseArray<>();

    private MobileSignalExpController(Context context) {
        this.mContext = context;
        this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
    }

    public static MobileSignalExpController getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new MobileSignalExpController(context);
        }
        return sInstance;
    }

    public void setMccMnc(int i, SubscriptionInfo subscriptionInfo) {
        String simOperatorGemini = subscriptionInfo.getMccString() + subscriptionInfo.getMncString();
        if (TextUtils.isEmpty(subscriptionInfo.getMccString()) || TextUtils.isEmpty(subscriptionInfo.getMncString())) {
            simOperatorGemini = this.mColorPhone.getSimOperatorGemini(i);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setMccMnc slotId = " + i + " MccMnc: " + simOperatorGemini);
        this.mMccMncMap.put(i, simOperatorGemini);
    }

    public boolean isDisplay4Dot5GNet() {
        for (String str : this.mShow4Dot5GRegionOrOperators) {
            if (str.equalsIgnoreCase(StatusBarUtils.getOperator()) || str.equalsIgnoreCase(StatusBarUtils.getCurRegion())) {
                return true;
            }
        }
        return false;
    }

    public boolean isShow4Dot5GInstead4G() {
        return "TR".equalsIgnoreCase(StatusBarUtils.getCurRegion());
    }

    public boolean hasRegisteredOnCHVolteNet(ServiceState serviceState, int i) {
        String dataOperatorNumeric;
        ColorOSTelephonyManager colorOSTelephonyManager;
        String simOperatorGemini = null;
        if (serviceState != null) {
            simOperatorGemini = serviceState.getVoiceOperatorNumeric();
            dataOperatorNumeric = serviceState.getDataOperatorNumeric();
        } else {
            dataOperatorNumeric = null;
        }
        if ((simOperatorGemini == null || dataOperatorNumeric == null) && (colorOSTelephonyManager = this.mColorPhone) != null) {
            simOperatorGemini = colorOSTelephonyManager.getSimOperatorGemini(i);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "hasRegisteredOnCHVolteNet---voiceMccMncStr = " + simOperatorGemini + " dataMccMncStr = " + dataOperatorNumeric);
        String[] strArr = this.mHasCHVolteMccMncs;
        int length = strArr.length;
        for (int i2 = 0; i2 < length; i2++) {
            String str = strArr[i2];
            if (str.equals(simOperatorGemini) || str.equals(dataOperatorNumeric)) {
                return true;
            }
        }
        return false;
    }

    public boolean isShowLTEInstead4G(int i) {
        for (String str : this.mShowLteInstead4GMccMncs) {
            if (str.equals(this.mMccMncMap.get(i))) {
                LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isShowLTEInstead4G slotId = " + i + "MccMnc: " + this.mMccMncMap.get(i));
                return true;
            }
        }
        for (String str2 : this.mShowLteInstead4GRegionOrOperators) {
            if (str2.equalsIgnoreCase(StatusBarUtils.getOperator()) || str2.equalsIgnoreCase(StatusBarUtils.getCurRegion())) {
                return true;
            }
        }
        return CustomizeFeatureOption.isLteInstead4G();
    }

    public void updateVoWifiCarrierText(boolean[] zArr) {
        boolean[] zArr2 = this.mShouldUpdateVowifiText;
        zArr2[0] = zArr[0];
        zArr2[1] = zArr[1];
        boolean[] zArr3 = this.mLastUpdateVowifiText;
        if (zArr3[0] != zArr2[0] || zArr3[1] != zArr2[1]) {
            ColorQSCarrierTextController.getInstance(this.mContext).updateCarrierText();
        }
        boolean[] zArr4 = this.mLastUpdateVowifiText;
        boolean[] zArr5 = this.mShouldUpdateVowifiText;
        zArr4[0] = zArr5[0];
        zArr4[1] = zArr5[1];
    }

    public String updateDataContentDescription(int i, String str, boolean z, int i2) {
        if (FeatureOption.isOppoVersionExp() && !z) {
            return null;
        }
        if (CustomizeFeatureOption.isLteInstead4G()) {
            if (i == 13 || i == 18) {
                return this.mContext.getString(R.string.data_connection_lte);
            }
            return (i == 139 || i == 19) ? this.mContext.getString(R.string.data_connection_lte_plus) : str;
        }
        if (CustomizeFeatureOption.isAttSignalViewLayout()) {
            if (i != 13) {
                if (i == 15) {
                    return this.mContext.getString(R.string.data_connection_4g);
                }
                if (i != 139 && i != 18 && i != 19) {
                    return str;
                }
            }
            return this.mContext.getString(R.string.data_connection_4g_lte);
        }
        if (!showAtLeastGIcon(i2)) {
            return str;
        }
        if (i == 2) {
            return this.mContext.getString(R.string.data_connection_gprs);
        }
        if (i != 15) {
            switch (i) {
                case 8:
                case 9:
                case 10:
                    break;
                default:
                    return str;
            }
        }
        return this.mContext.getString(R.string.data_connection_3g);
    }

    public int getOppoDataType(int i, int i2, int i3) {
        int i4;
        int i5 = (CustomizeFeatureOption.isSupportShowGInGPRS() && i3 == 1) ? 0 : i2;
        int i6 = 7;
        if (i2 == 7) {
            if (!isShow4Dot5GInstead4G()) {
                if (isShowLTEInstead4G(i)) {
                    i4 = 10;
                    return i4;
                }
                return i6;
            }
            return 9;
        }
        i6 = 8;
        if (i2 == 8) {
            if (!isDisplay4Dot5GNet()) {
                if (isShowLTEInstead4G(i)) {
                    i4 = 11;
                    return i4;
                }
                return i6;
            }
            return 9;
        }
        if (i2 == 5 || i2 == 6) {
            if (showAtLeastGIcon(i)) {
                i2 = 3;
            }
        } else {
            if (i2 != 1) {
                return i5;
            }
            if (showAtLeastGIcon(i)) {
                i2 = 2;
            }
        }
        return i2;
    }

    private boolean showAtLeastGIcon(int i) {
        String str = this.mMccMncMap.get(i);
        for (String str2 : SHOW_ATLEAST_G_MCCMNC) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }
}
