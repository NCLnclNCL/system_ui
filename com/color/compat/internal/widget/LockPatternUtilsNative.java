package com.color.compat.internal.widget;

import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.android.internal.widget.LockPatternUtils;
import com.color.inner.internal.widget.LockPatternUtilsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class LockPatternUtilsNative {
    private static final long INVALID_VALUE = -1;

    @RequiresApi(api = 21)
    public static int MIN_LOCK_PATTERN_SIZE = 0;

    @RequiresApi(api = 21)
    public static String PASSWORD_TYPE_KEY = null;
    private static final String TAG = "LockPatternUtilsNative";
    private LockPatternUtils mLockPatternUtils;
    private LockPatternUtilsWrapper mLockPatternUtilsWrapper;

    static {
        try {
            if (VersionUtils.isQ()) {
                PASSWORD_TYPE_KEY = "lockscreen.password_type";
                MIN_LOCK_PATTERN_SIZE = 4;
            } else {
                if (VersionUtils.isL()) {
                    PASSWORD_TYPE_KEY = "lockscreen.password_type";
                    MIN_LOCK_PATTERN_SIZE = 4;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private LockPatternUtilsNative() {
    }

    @RequiresApi(api = 21)
    public LockPatternUtilsNative(Context context) {
        try {
            if (VersionUtils.isQ()) {
                this.mLockPatternUtilsWrapper = new LockPatternUtilsWrapper(context);
            } else {
                if (VersionUtils.isL()) {
                    this.mLockPatternUtils = new LockPatternUtils(context);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    LockPatternUtilsWrapper getLockPatternUtilsWrapper() {
        try {
            if (VersionUtils.isQ()) {
                return this.mLockPatternUtilsWrapper;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
        }
    }

    LockPatternUtils getLockPatternUtils() {
        try {
            if (VersionUtils.isQ()) {
                throw new UnSupportedApiVersionException();
            }
            if (VersionUtils.isL()) {
                return this.mLockPatternUtils;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
        }
    }

    @RequiresApi(api = 23)
    public boolean isLockScreenDisabled(int i) {
        try {
            if (VersionUtils.isQ()) {
                return this.mLockPatternUtilsWrapper.isLockScreenDisabled(i);
            }
            if (VersionUtils.isM()) {
                return this.mLockPatternUtils.isLockScreenDisabled(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
        }
    }

    @RequiresApi(api = 22)
    public boolean isSecure(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.isSecure(i);
                }
            } else if (VersionUtils.isL_MR1()) {
                if (this.mLockPatternUtils != null) {
                    return this.mLockPatternUtils.isSecure(i);
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 28)
    public boolean clearLock(byte[] bArr, int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.clearLock(bArr, i);
                }
            } else if (VersionUtils.isP()) {
                if (this.mLockPatternUtils != null) {
                    this.mLockPatternUtils.getClass().getMethod("clearLock", String.class, Integer.TYPE).invoke(this.mLockPatternUtils, new String(bArr), Integer.valueOf(i));
                    return true;
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 29)
    public boolean saveLockPassword(String str, String str2, int i, int i2) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.saveLockPassword(str, str2, i, i2);
                }
                throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public boolean saveLockPassword(byte[] bArr, byte[] bArr2, int i, int i2) {
        return saveLockPassword(bArr, bArr2, i, i2, false);
    }

    private boolean saveLockPassword(byte[] bArr, byte[] bArr2, int i, int i2, boolean z) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.saveLockPassword(bArr, bArr2, i, i2, z);
                }
                throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 21)
    public int getKeyguardStoredPasswordQuality(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.getKeyguardStoredPasswordQuality(i);
                }
            } else if (VersionUtils.isL()) {
                if (this.mLockPatternUtils != null) {
                    return this.mLockPatternUtils.getKeyguardStoredPasswordQuality(i);
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 23)
    public void reportSuccessfulPasswordAttempt(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    this.mLockPatternUtilsWrapper.reportSuccessfulPasswordAttempt(i);
                    return;
                }
            } else if (VersionUtils.isM()) {
                if (this.mLockPatternUtils != null) {
                    this.mLockPatternUtils.reportSuccessfulPasswordAttempt(i);
                    return;
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 23)
    public long setLockoutAttemptDeadline(int i, int i2) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.setLockoutAttemptDeadline(i, i2);
                }
            } else if (VersionUtils.isM()) {
                if (this.mLockPatternUtils != null) {
                    return this.mLockPatternUtils.setLockoutAttemptDeadline(i, i2);
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 23)
    public boolean isVisiblePatternEnabled(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.isVisiblePatternEnabled(i);
                }
            } else if (VersionUtils.isM()) {
                if (this.mLockPatternUtils != null) {
                    return this.mLockPatternUtils.isVisiblePatternEnabled(i);
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 21)
    public boolean isTactileFeedbackEnabled() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.isTactileFeedbackEnabled();
                }
            } else if (VersionUtils.isL()) {
                if (this.mLockPatternUtils != null) {
                    return this.mLockPatternUtils.isTactileFeedbackEnabled();
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 23)
    public void setLockScreenDisabled(boolean z, int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    this.mLockPatternUtilsWrapper.setLockScreenDisabled(z, i);
                    return;
                }
            } else if (VersionUtils.isM()) {
                if (this.mLockPatternUtils != null) {
                    this.mLockPatternUtils.setLockScreenDisabled(z, i);
                    return;
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
    }

    @RequiresApi(api = 29)
    public boolean saveLockPattern(byte[] bArr, byte[] bArr2, int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.saveLockPattern(bArr, bArr2, i);
                }
                throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public byte[] verifyPattern(byte[] bArr, long j, int i) throws RequestThrottledExceptionNative {
        try {
            if (VersionUtils.isQ()) {
                if (this.mLockPatternUtilsWrapper != null) {
                    return this.mLockPatternUtilsWrapper.verifyPattern(bArr, j, i);
                }
                throw new RuntimeException("have construct LockPatternUtilsNative with context parameter");
            }
            throw new UnSupportedApiVersionException();
        } catch (LockPatternUtilsWrapper.RequestThrottledExceptionWrapper e) {
            throw new RequestThrottledExceptionNative(e);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static final class RequestThrottledExceptionNative extends Exception {
        private final LockPatternUtilsWrapper.RequestThrottledExceptionWrapper mCauseWrapper;

        private RequestThrottledExceptionNative(LockPatternUtilsWrapper.RequestThrottledExceptionWrapper requestThrottledExceptionWrapper) {
            super((Throwable) requestThrottledExceptionWrapper);
            this.mCauseWrapper = requestThrottledExceptionWrapper;
        }

        @RequiresApi(api = 29)
        public int getTimeoutMs() {
            try {
                if (VersionUtils.isQ()) {
                    return this.mCauseWrapper.getTimeoutMs();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(LockPatternUtilsNative.TAG, th.toString());
                return 0;
            }
        }
    }

    @RequiresApi(api = 29)
    public boolean isLockPasswordEnabled(int i) {
        try {
            if (VersionUtils.isQ()) {
                return this.mLockPatternUtilsWrapper.isLockPasswordEnabled(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public long getLockoutAttemptDeadline(int i) {
        try {
            if (VersionUtils.isQ()) {
                return this.mLockPatternUtilsWrapper.getLockoutAttemptDeadline(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }
}
