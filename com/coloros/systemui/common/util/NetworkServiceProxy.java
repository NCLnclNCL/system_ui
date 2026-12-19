package com.coloros.systemui.common.util;

import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.SignalStrength;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import com.coloros.systemui.statusbar.utils.StatusBarSettingsValueProxy;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkServiceProxy {
    public static final String TAG = "NetworkServiceProxy";

    public static int getPhoneCount() {
        return TelephonyManager.getDefault().getPhoneCount();
    }

    public static boolean isSimInserted(Context context, int i) {
        return ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).isSimInserted(i);
    }

    public static boolean getSimInserted(Context context, int i) {
        return ColorOSTelephonyManager.getDefault(context).hasIccCardGemini(i);
    }

    public static String getSpn(Context context, int i) {
        return ColorOSTelephonyManager.getDefault(context).colorGetOemSpn(i);
    }

    public static int getSubIdBySlot(Context context, int i) {
        return ColorOSTelephonyManager.colorgetSubId(context, i);
    }

    public static int getSlotBySubId(Context context, int i) {
        return ColorOSTelephonyManager.colorgetSlotId(context, i);
    }

    public static boolean isUsableSubIdValue(int i) {
        return SubscriptionManager.isUsableSubIdValue(i);
    }

    public static boolean isSlotForbidden(Context context, int i) {
        try {
            return !ColorOSTelephonyManager.getDefault(context).colorIsQcomSubActive(i);
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Exception = " + e);
            return false;
        }
    }

    public static int getNetworkType(Context context, int i) {
        ColorOSTelephonyManager colorOSTelephonyManager = ColorOSTelephonyManager.getDefault(context);
        int networkTypeGemini = colorOSTelephonyManager.getNetworkTypeGemini(i);
        return networkTypeGemini == 0 ? colorOSTelephonyManager.getVoiceNetworkTypeGemini(i) : networkTypeGemini;
    }

    public static boolean isRoaming(Context context, int i) {
        return ColorOSTelephonyManager.getDefault(context).isNetworkRoamingGemini(i);
    }

    public static boolean isSoftSimCard(Context context, int i) {
        if (context == null) {
            return false;
        }
        int iColorGetSoftSimCardSlotId = ColorOSTelephonyManager.getDefault(context).colorGetSoftSimCardSlotId();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isSoftSimCard softSlotId=" + iColorGetSoftSimCardSlotId + " slotId=" + i);
        return i == iColorGetSoftSimCardSlotId;
    }

    public static String getNetworkOperator(Context context, int i) {
        return ColorOSTelephonyManager.getDefault(context).getNetworkOperatorGemini(i);
    }

    public static String getNetworkCountryIso(int i, String str) {
        return getTelephonyProperty(i, "gsm.operator.iso-country", str);
    }

    public static int getDataConnectedSlotId(Context context) {
        return ColorOSTelephonyManager.getDefault(context).colorGetDataSubscription();
    }

    private static String getTelephonyProperty(int i, String str, String str2) {
        String[] strArrSplit;
        String str3 = SystemProperties.get(str);
        String str4 = (TextUtils.isEmpty(str3) || (strArrSplit = str3.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) == null || i >= strArrSplit.length) ? null : strArrSplit[i];
        return str4 == null ? str2 : str4;
    }

    public static int getSignalStrengthLevel(Context context, SignalStrength signalStrength, int i, int i2) {
        int i3;
        int[] colorOSLevel = getColorOSLevel(signalStrength);
        if (colorOSLevel == null) {
            return 0;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getSignalStrengthLevel: [" + colorOSLevel[0] + " " + colorOSLevel[1] + "] cardType: " + i2);
        if (i2 == 1 && isMainCard(context, i)) {
            i3 = colorOSLevel[1];
        } else {
            i3 = colorOSLevel[0];
        }
        if (i3 == 0) {
            i3 = colorOSLevel[0] != 0 ? colorOSLevel[0] : colorOSLevel[1];
        }
        return i3;
    }

    public static int[] getColorOSLevel(SignalStrength signalStrength) {
        try {
            Method declaredMethod = SignalStrength.class.getDeclaredMethod("getColorOSLevel", new Class[0]);
            declaredMethod.setAccessible(true);
            return (int[]) declaredMethod.invoke(signalStrength, new Object[0]);
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "Exception: " + e.getMessage());
            return null;
        }
    }

    public static boolean isMainCard(Context context, int i) {
        boolean[] simInsertedStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimInsertedStatus();
        int i2 = Settings.Global.getInt(context.getContentResolver(), StatusBarSettingsValueProxy.KEY_PRIMARY_SLOT, 0);
        if (simInsertedStatus[i]) {
            return !simInsertedStatus[1 - i] || i == i2;
        }
        return false;
    }

    public static boolean isSingleSimcard(Context context) {
        return ColorOSTelephonyManager.getDefault(context).isOppoSingleSimCard();
    }

    public static boolean hasSoftSimCard(Context context) {
        if (context == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "hasSoftSimCard false, context is null");
            return false;
        }
        boolean zIsColorHasSoftSimCard = ColorOSTelephonyManager.getDefault(context).isColorHasSoftSimCard();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "hasSoftSimCard " + zIsColorHasSoftSimCard);
        return zIsColorHasSoftSimCard;
    }

    public static boolean isAnySimEnabled(Context context) {
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        return (isSimInserted(context, 0) ? simForbiddenStatus[0] ^ true : false) || (isSimInserted(context, 1) ? simForbiddenStatus[1] ^ true : false);
    }
}
