package com.color.compat.telephony;

import android.telephony.TelephonyManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.TelephonyManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class TelephonyManagerNative {

    @RequiresApi(api = 29)
    public static int NETWORK_CLASS_2_G = 1;

    @RequiresApi(api = 29)
    public static int NETWORK_CLASS_3_G = 2;

    @RequiresApi(api = 29)
    public static int NETWORK_CLASS_4_G = 3;

    @RequiresApi(api = 25)
    public static int NETWORK_CLASS_UNKNOWN = 0;
    private static final String TAG = "TelephonyManagerNative";

    static {
        try {
            if (VersionUtils.isQ()) {
                NETWORK_CLASS_UNKNOWN = 0;
            } else {
                if (VersionUtils.isN_MR1()) {
                    NETWORK_CLASS_UNKNOWN = 0;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private TelephonyManagerNative() {
    }

    @RequiresApi(api = 25)
    public static int getNetworkClass(TelephonyManager telephonyManager, int i) {
        int networkClass;
        int i2 = NETWORK_CLASS_UNKNOWN;
        try {
            if (VersionUtils.isQ()) {
                networkClass = TelephonyManagerWrapper.getNetworkClass(telephonyManager, i);
            } else if (VersionUtils.isN_MR1()) {
                networkClass = TelephonyManager.getNetworkClass(i);
            } else {
                throw new UnsupportedOperationException();
            }
            return networkClass;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return i2;
        }
    }

    @RequiresApi(api = 29)
    public static String getTelephonyProperty(TelephonyManager telephonyManager, int i, String str, String str2) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.getTelephonyProperty(telephonyManager, i, str, str2);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean isMultiSimEnabled(TelephonyManager telephonyManager) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.isMultiSimEnabled(telephonyManager);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static String getIccAuthentication(TelephonyManager telephonyManager, int i, int i2, int i3, String str) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.getIccAuthentication(telephonyManager, i, i2, i3, str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean setRoamingOverride(TelephonyManager telephonyManager, List<String> list, List<String> list2, List<String> list3, List<String> list4) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.setRoamingOverride(telephonyManager, list, list2, list3, list4);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static int getPreferredNetworkType(TelephonyManager telephonyManager, int i) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.getPreferredNetworkType(telephonyManager, i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static String getSimCountryIso(TelephonyManager telephonyManager, int i) {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.getSimCountryIso(telephonyManager, i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }

    @RequiresApi(api = 26)
    public static boolean hasIccCard(TelephonyManager telephonyManager, int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return TelephonyManagerWrapper.hasIccCard(telephonyManager, i);
            }
            if (VersionUtils.isO()) {
                return ((Boolean) telephonyManager.getClass().getMethod("hasIccCard", Integer.TYPE).invoke(telephonyManager, Integer.valueOf(i))).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before O");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
