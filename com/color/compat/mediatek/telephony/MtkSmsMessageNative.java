package com.color.compat.mediatek.telephony;

import android.content.Context;
import android.telephony.SmsMessage;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.mediatek.telephony.MtkSmsMessageWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class MtkSmsMessageNative {
    private static final int INVALID_INT_RESULT = -1;
    private static final long INVALID_LONG_RESULT = -1;
    private static final String TAG = "SmsMessageNative";
    private MtkSmsMessageWrapper mMtkSmsMessageWrapper;

    MtkSmsMessageNative(MtkSmsMessageWrapper mtkSmsMessageWrapper) {
        this.mMtkSmsMessageWrapper = mtkSmsMessageWrapper;
    }

    @RequiresApi(api = 27)
    public static int[] calculateLength(CharSequence charSequence, boolean z, Context context) {
        try {
            if (!context.getPackageManager().hasSystemFeature("mtk.gemini.support")) {
                return null;
            }
            if (VersionUtils.isQ()) {
                return MtkSmsMessageWrapper.calculateLength(charSequence, z);
            }
            if (VersionUtils.isO_MR1()) {
                Object objInvoke = Class.forName("mediatek.telephony.MtkSmsMessage").getMethod("calculateLength", CharSequence.class, Boolean.TYPE).invoke(null, charSequence, Boolean.valueOf(z));
                if (objInvoke == null || !(objInvoke instanceof int[])) {
                    return null;
                }
                return (int[]) objInvoke;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public int getStatusOnIcc() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getStatusOnIcc();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public boolean isStatusReportMessage() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.isStatusReportMessage();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public int getIndexOnIcc() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getIndexOnIcc();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public String getServiceCenterAddress() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getServiceCenterAddress();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getDisplayOriginatingAddress() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getDisplayOriginatingAddress();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getDestinationAddress() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getDestinationAddress();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public SmsMessage.MessageClass getMessageClass() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getMessageClass();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getDisplayMessageBody() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getDisplayMessageBody();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public long getTimestampMillis() {
        try {
            if (VersionUtils.isQ()) {
                return this.mMtkSmsMessageWrapper.getTimestampMillis();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }
}
