package com.color.compat.telephony;

import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.SubscriptionManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class SubscriptionManagerNative {
    private static final String TAG = "SubscriptionManagerNative";

    private SubscriptionManagerNative() {
    }

    @RequiresApi(api = 29)
    public static int getDefaultVoicePhoneId() {
        try {
            if (VersionUtils.isQ()) {
                return SubscriptionManagerWrapper.getDefaultVoicePhoneId();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static SubscriptionInfo getDefaultVoiceSubscriptionInfo(SubscriptionManager subscriptionManager) {
        try {
            if (VersionUtils.isQ()) {
                return SubscriptionManagerWrapper.getDefaultVoiceSubscriptionInfo(subscriptionManager);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static int setDisplayName(SubscriptionManager subscriptionManager, String str, int i, int i2) {
        try {
            if (VersionUtils.isQ()) {
                return SubscriptionManagerWrapper.setDisplayName(subscriptionManager, str, i, i2);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 29)
    public static int getActiveDataSubscriptionId() {
        try {
            if (VersionUtils.isQ()) {
                return SubscriptionManagerWrapper.getActiveDataSubscriptionId();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
