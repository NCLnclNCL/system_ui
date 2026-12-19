package com.color.compat.hardware.fingerprint;

import android.hardware.fingerprint.FingerprintManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.hardware.fingerprint.FingerprintManagerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class FingerprintManagerNative {
    private static final String TAG = "FingerprintManagerNative";

    public interface OpticalFingerprintListenerCallbackNative {
        @RequiresApi(api = 29)
        void onOpticalFingerprintUpdate(int i);
    }

    private FingerprintManagerNative() {
    }

    @RequiresApi(api = 29)
    public static void regsiterOpticalFingerprintListener(FingerprintManager fingerprintManager, final OpticalFingerprintListenerCallbackNative opticalFingerprintListenerCallbackNative) {
        if (opticalFingerprintListenerCallbackNative != null) {
            try {
                FingerprintManagerWrapper.regsiterOpticalFingerprintListener(fingerprintManager, new FingerprintManagerWrapper.OpticalFingerprintListenerCallbackWrapper() { // from class: com.color.compat.hardware.fingerprint.FingerprintManagerNative.1
                    public void onOpticalFingerprintUpdate(int i) {
                        opticalFingerprintListenerCallbackNative.onOpticalFingerprintUpdate(i);
                    }
                });
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static void showFingerprintIcon(FingerprintManager fingerprintManager) {
        try {
            FingerprintManagerWrapper.showFingerprintIcon(fingerprintManager);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void hideFingerprintIcon(FingerprintManager fingerprintManager) {
        try {
            FingerprintManagerWrapper.hideFingerprintIcon(fingerprintManager);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static int getFailedAttempts(FingerprintManager fingerprintManager) {
        try {
            return FingerprintManagerWrapper.getFailedAttempts(fingerprintManager);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static long getLockoutAttemptDeadline(FingerprintManager fingerprintManager) {
        if (fingerprintManager == null) {
            return 0L;
        }
        try {
            return FingerprintManagerWrapper.getLockoutAttemptDeadline(fingerprintManager);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }
}
