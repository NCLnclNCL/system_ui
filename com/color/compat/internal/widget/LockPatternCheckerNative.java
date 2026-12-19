package com.color.compat.internal.widget;

import android.os.AsyncTask;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.android.internal.widget.LockPatternChecker;
import com.android.internal.widget.LockPatternUtils;
import com.color.inner.internal.widget.LockPatternCheckerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class LockPatternCheckerNative {
    private static final String TAG = "LockPatternCheckerNative";

    public interface OnCheckCallbackNative {
        @RequiresApi(api = 23)
        void onCancelled();

        @RequiresApi(api = 23)
        void onChecked(boolean z, int i);

        @RequiresApi(api = 23)
        void onEarlyMatched();
    }

    public interface OnVerifyCallbackNative {
        @RequiresApi(api = 23)
        void onVerified(byte[] bArr, int i);
    }

    private LockPatternCheckerNative() {
    }

    @RequiresApi(api = 23)
    public static AsyncTask<?, ?, ?> verifyPattern(LockPatternUtilsNative lockPatternUtilsNative, byte[] bArr, long j, int i, final OnVerifyCallbackNative onVerifyCallbackNative) {
        try {
            if (VersionUtils.isQ()) {
                return LockPatternCheckerWrapper.verifyPattern(lockPatternUtilsNative.getLockPatternUtilsWrapper(), bArr, j, i, new LockPatternCheckerWrapper.OnVerifyCallbackWrapper() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.1
                    public void onVerified(byte[] bArr2, int i2) {
                        onVerifyCallbackNative.onVerified(bArr2, i2);
                    }
                });
            }
            if (VersionUtils.isM()) {
                return LockPatternChecker.verifyPattern(lockPatternUtilsNative.getLockPatternUtils(), LockPatternUtils.byteArrayToPattern(bArr), j, i, new LockPatternChecker.OnVerifyCallback() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.2
                    public void onVerified(byte[] bArr2, int i2) {
                        onVerifyCallbackNative.onVerified(bArr2, i2);
                    }
                });
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 23)
    public static AsyncTask<?, ?, ?> checkPassword(LockPatternUtilsNative lockPatternUtilsNative, String str, int i, final OnCheckCallbackNative onCheckCallbackNative) {
        try {
            if (VersionUtils.isQ()) {
                return checkPassword(lockPatternUtilsNative, str != null ? str.getBytes() : null, i, onCheckCallbackNative);
            }
            if (VersionUtils.isM()) {
                return LockPatternChecker.checkPassword(lockPatternUtilsNative.getLockPatternUtils(), str, i, new LockPatternChecker.OnCheckCallback() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.3
                    public void onEarlyMatched() {
                        onCheckCallbackNative.onEarlyMatched();
                    }

                    public void onChecked(boolean z, int i2) {
                        onCheckCallbackNative.onChecked(z, i2);
                    }

                    public void onCancelled() {
                        onCheckCallbackNative.onCancelled();
                    }
                });
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static AsyncTask<?, ?, ?> checkPassword(LockPatternUtilsNative lockPatternUtilsNative, byte[] bArr, int i, final OnCheckCallbackNative onCheckCallbackNative) {
        try {
            if (VersionUtils.isQ()) {
                return LockPatternCheckerWrapper.checkPassword(lockPatternUtilsNative.getLockPatternUtilsWrapper(), bArr, i, new LockPatternCheckerWrapper.OnCheckCallbackWrapper() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.4
                    public void onEarlyMatched() {
                        onCheckCallbackNative.onEarlyMatched();
                    }

                    public void onChecked(boolean z, int i2) {
                        onCheckCallbackNative.onChecked(z, i2);
                    }

                    public void onCancelled() {
                        onCheckCallbackNative.onCancelled();
                    }
                });
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 23)
    public static AsyncTask<?, ?, ?> checkPattern(LockPatternUtilsNative lockPatternUtilsNative, byte[] bArr, int i, final OnCheckCallbackNative onCheckCallbackNative) {
        try {
            if (VersionUtils.isQ()) {
                return LockPatternCheckerWrapper.checkPattern(lockPatternUtilsNative.getLockPatternUtilsWrapper(), bArr, i, new LockPatternCheckerWrapper.OnCheckCallbackWrapper() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.5
                    public void onEarlyMatched() {
                        onCheckCallbackNative.onEarlyMatched();
                    }

                    public void onChecked(boolean z, int i2) {
                        onCheckCallbackNative.onChecked(z, i2);
                    }

                    public void onCancelled() {
                        onCheckCallbackNative.onCancelled();
                    }
                });
            }
            if (VersionUtils.isM()) {
                return LockPatternChecker.checkPattern(lockPatternUtilsNative.getLockPatternUtils(), LockPatternUtils.byteArrayToPattern(bArr), i, new LockPatternChecker.OnCheckCallback() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.6
                    public void onEarlyMatched() {
                        onCheckCallbackNative.onEarlyMatched();
                    }

                    public void onChecked(boolean z, int i2) {
                        onCheckCallbackNative.onChecked(z, i2);
                    }

                    public void onCancelled() {
                        onCheckCallbackNative.onCancelled();
                    }
                });
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static AsyncTask<?, ?, ?> verifyTiedProfileChallenge(LockPatternUtilsNative lockPatternUtilsNative, byte[] bArr, boolean z, long j, int i, final OnVerifyCallbackNative onVerifyCallbackNative) {
        try {
            if (VersionUtils.isQ()) {
                return LockPatternCheckerWrapper.verifyTiedProfileChallenge(lockPatternUtilsNative.getLockPatternUtilsWrapper(), bArr, z, j, i, new LockPatternCheckerWrapper.OnVerifyCallbackWrapper() { // from class: com.color.compat.internal.widget.LockPatternCheckerNative.7
                    public void onVerified(byte[] bArr2, int i2) {
                        onVerifyCallbackNative.onVerified(bArr2, i2);
                    }
                });
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
