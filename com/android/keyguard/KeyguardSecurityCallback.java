package com.android.keyguard;

/* JADX INFO: loaded from: classes.dex */
public interface KeyguardSecurityCallback {
    void dismiss(boolean z, int i);

    boolean isVerifyUnlockOnly();

    default void onCancelClicked() {
    }

    void onKeyguardBackPressed();

    void reportUnlockAttempt(int i, boolean z, int i2);

    void reset();

    void userActivity();
}
