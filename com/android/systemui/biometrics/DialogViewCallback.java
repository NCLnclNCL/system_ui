package com.android.systemui.biometrics;

/* JADX INFO: loaded from: classes2.dex */
public interface DialogViewCallback {
    void onErrorShown();

    void onNegativePressed();

    void onPositivePressed();

    void onTryAgainPressed();

    void onUserCanceled();
}
