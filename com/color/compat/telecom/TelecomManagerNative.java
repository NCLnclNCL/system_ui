package com.color.compat.telecom;

import android.content.Intent;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telecom.TelecomManagerWrapper;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class TelecomManagerNative {
    private static final String TAG = "TelecomManagerNative";

    private TelecomManagerNative() {
    }

    @RequiresApi(api = 25)
    public static void addNewOutgoingCall(TelecomManager telecomManager, Intent intent) {
        try {
            if (VersionUtils.isQ()) {
                TelecomManagerWrapper.addNewOutgoingCall(telecomManager, intent);
            } else {
                if (VersionUtils.isN_MR1()) {
                    telecomManager.getClass().getMethod("addNewOutgoingCall", Intent.class).invoke(telecomManager, intent);
                    return;
                }
                throw new UnsupportedOperationException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void oppoCancelMissedCallsNotification(TelecomManager telecomManager, Bundle bundle) {
        try {
            TelecomManagerWrapper.oppoCancelMissedCallsNotification(telecomManager, bundle);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static String colorInteractWithTelecomService(TelecomManager telecomManager, int i, String str) {
        try {
            return TelecomManagerWrapper.colorInteractWithTelecomService(telecomManager, i, str);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
