package com.color.compat.telephony;

import android.telephony.SmsMessage;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.SmsMessageWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class SmsMessageNative {
    private static final int ENCODING_UNKNOWN = 0;
    private static final String TAG = "SmsMessageNative";

    private SmsMessageNative() {
    }

    @RequiresApi(api = 24)
    public static int getSubId(SmsMessage smsMessage) {
        try {
            if (VersionUtils.isQ()) {
                return SmsMessageWrapper.getSubId(smsMessage);
            }
            if (VersionUtils.isN()) {
                return smsMessage.getSubId();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "getSubId, " + th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 24)
    public static void setSubId(SmsMessage smsMessage, int i) {
        try {
            if (VersionUtils.isQ()) {
                SmsMessageWrapper.setSubId(smsMessage, i);
            } else {
                if (VersionUtils.isN()) {
                    smsMessage.setSubId(i);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, "setSubId, " + th.toString());
        }
    }

    @RequiresApi(api = 24)
    public static boolean isWrappedSmsMessageNull(SmsMessage smsMessage) {
        try {
            if (VersionUtils.isQ()) {
                return SmsMessageWrapper.isWrappedSmsMessageNull(smsMessage);
            }
            if (VersionUtils.isN()) {
                return smsMessage.mWrappedSmsMessage == null;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isWrappedSmsMessageNull, " + th.toString());
            return true;
        }
    }

    @RequiresApi(api = 24)
    public static String getDestinationAddress(SmsMessage smsMessage) {
        try {
            if (VersionUtils.isQ()) {
                return SmsMessageWrapper.getDestinationAddress(smsMessage);
            }
            if (VersionUtils.isN()) {
                return (String) smsMessage.getClass().getDeclaredMethod("getDestinationAddress", new Class[0]).invoke(smsMessage, new Object[0]);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "getDestinationAddress, " + th.toString());
            return null;
        }
    }

    @RequiresApi(api = 24)
    public static SmsMessage.SubmitPdu getSubmitPdu(String str, String str2, String str3, boolean z, int i) {
        SmsMessage.SubmitPdu submitPdu;
        try {
            if (VersionUtils.isQ()) {
                submitPdu = SmsMessageWrapper.getSubmitPdu(str, str2, str3, z, i);
            } else {
                if (!VersionUtils.isN()) {
                    throw new UnSupportedApiVersionException();
                }
                submitPdu = (SmsMessage.SubmitPdu) Class.forName("android.telephony.SmsMessage").getMethod("getSubmitPdu", String.class, String.class, String.class, Boolean.TYPE, Integer.TYPE).invoke(null, str, str2, str3, Boolean.valueOf(z), Integer.valueOf(i));
            }
            return submitPdu;
        } catch (Throwable th) {
            Log.e(TAG, "getSubmitPdu, " + th.toString());
            return null;
        }
    }

    @RequiresApi(api = 24)
    public static boolean hasEmsSupport() {
        try {
            if (VersionUtils.isQ()) {
                return SmsMessageWrapper.hasEmsSupport();
            }
            if (VersionUtils.isN()) {
                return SmsMessage.hasEmsSupport();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "hasEmsSupport, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public static int getEncodingType(SmsMessage smsMessage) {
        int iIntValue;
        try {
            if (VersionUtils.isQ()) {
                iIntValue = SmsMessageWrapper.getEncodingType(smsMessage);
            } else if (VersionUtils.isN()) {
                iIntValue = ((Integer) smsMessage.getClass().getDeclaredMethod("getEncodingType", new Class[0]).invoke(smsMessage, new Object[0])).intValue();
            } else {
                throw new UnSupportedApiVersionException();
            }
            return iIntValue;
        } catch (Throwable th) {
            Log.e(TAG, "getEncodingType, " + th.toString());
            return 0;
        }
    }
}
