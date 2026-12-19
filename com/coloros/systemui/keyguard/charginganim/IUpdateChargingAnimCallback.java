package com.coloros.systemui.keyguard.charginganim;

/* JADX INFO: loaded from: classes2.dex */
public interface IUpdateChargingAnimCallback {
    void onCancel();

    void onChargingAnimChanged();

    void onPause();

    void onResume();

    void onUpdateLevel(int i);

    boolean resumeWhenStartedWakingUp();
}
