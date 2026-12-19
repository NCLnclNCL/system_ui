package com.coloros.systemui.keyguard.security.verify;

import android.os.RemoteException;
import android.text.TextUtils;
import com.android.internal.widget.LockPatternUtils;
import com.android.internal.widget.VerifyCredentialResponse;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes2.dex */
public class RpmbCheckTask implements Runnable {
    private static final String TAG = "RpmbCheckTask";
    private boolean mIsPattern;
    private LockPatternUtils mLockPatternUtils;
    private int mRequestedQuality;
    private int mUserId;
    private String mVerifyEntry;
    public int state;

    public RpmbCheckTask(String str, int i, boolean z, int i2, LockPatternUtils lockPatternUtils) {
        this.mVerifyEntry = str;
        this.mRequestedQuality = i;
        this.mIsPattern = z;
        this.mUserId = i2;
        this.mLockPatternUtils = lockPatternUtils;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.internal.widget.LockPatternUtils$RequestThrottledException */
    @Override // java.lang.Runnable
    public void run() {
        try {
            KgdLogUtil.normal(TAG, "checkRpmbWhenInput(), " + toString());
            final byte[] bArrVerifyCredential = verifyCredential(this.mVerifyEntry);
            RpmbChecker.checkPassword(bArrVerifyCredential, false, new RpmbChecker.OnCheckPasswordCallback() { // from class: com.coloros.systemui.keyguard.security.verify.-$$Lambda$RpmbCheckTask$oseaHG8m7hQEMrO36L-UGapOjxI
                @Override // com.coloros.systemui.keyguard.security.verify.RpmbChecker.OnCheckPasswordCallback
                public final void onChecked(boolean z, byte[] bArr, String str) throws Throwable {
                    this.f$0.lambda$run$1$RpmbCheckTask(bArrVerifyCredential, z, bArr, str);
                }
            });
        } catch (LockPatternUtils.RequestThrottledException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "checkRpmbWhenInput(), e=" + e.getMessage(), e);
        }
    }

    public /* synthetic */ void lambda$run$1$RpmbCheckTask(byte[] bArr, boolean z, byte[] bArr2, String str) throws Throwable {
        KgdLogUtil.normal(TAG, "checkRpmbWhenInput(), matched=" + z);
        if (z) {
            if (!TextUtils.equals(this.mVerifyEntry, str)) {
                RpmbChecker.checkToken(bArr, new RpmbChecker.OnCheckTokenCallback() { // from class: com.coloros.systemui.keyguard.security.verify.-$$Lambda$RpmbCheckTask$3SBMpUUEVQWlcW35YZ1f5bd-Sjs
                    @Override // com.coloros.systemui.keyguard.security.verify.RpmbChecker.OnCheckTokenCallback
                    public final void onChecked(boolean z2, byte[] bArr3) throws Throwable {
                        this.f$0.lambda$null$0$RpmbCheckTask(z2, bArr3);
                    }
                });
            } else {
                KgdLogUtil.normal(TAG, "checkRpmbWhenInput(), checkPassword over.");
            }
        }
    }

    public /* synthetic */ void lambda$null$0$RpmbCheckTask(boolean z, byte[] bArr) throws Throwable {
        KgdLogUtil.normal(TAG, "checkRpmbWhenInput(), checkToken, matched=" + z);
        if (z) {
            RpmbChecker.modifyPasswordPrivacyByChallenge(bArr, this.mRequestedQuality, this.mVerifyEntry);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.internal.widget.LockPatternUtils$RequestThrottledException */
    private byte[] verifyCredential(String str) throws LockPatternUtils.RequestThrottledException {
        try {
            VerifyCredentialResponse verifyCredentialResponseVerifyCredential = this.mLockPatternUtils.getLockSettings().verifyCredential(str.getBytes(StandardCharsets.UTF_8), this.mIsPattern ? 1 : 2, 0L, this.mUserId);
            int responseCode = verifyCredentialResponseVerifyCredential.getResponseCode();
            KgdLogUtil.normal(TAG, "verifyCredential(), responseCode=" + responseCode);
            if (responseCode == 0) {
                return verifyCredentialResponseVerifyCredential.getPayload();
            }
            if (responseCode != 1) {
                return null;
            }
            throw new LockPatternUtils.RequestThrottledException(verifyCredentialResponseVerifyCredential.getTimeout());
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_KEYGUARD, TAG, "verifyCredential(), return null, e=" + e.getMessage(), e);
            return null;
        }
    }

    boolean isSameAs(RpmbCheckTask rpmbCheckTask) {
        return rpmbCheckTask != null && TextUtils.equals(rpmbCheckTask.mVerifyEntry, this.mVerifyEntry) && rpmbCheckTask.mRequestedQuality == this.mRequestedQuality && rpmbCheckTask.mIsPattern == this.mIsPattern && rpmbCheckTask.mUserId == this.mUserId;
    }

    public String toString() {
        return "RpmbCheckTask{entry=" + this.mVerifyEntry.hashCode() + ", quality=" + this.mRequestedQuality + ", isPattern=" + this.mIsPattern + ", uIndex=" + this.mUserId + "}";
    }

    boolean isSystemUserTask() {
        return this.mUserId == 0;
    }
}
