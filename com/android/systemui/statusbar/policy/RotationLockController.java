package com.android.systemui.statusbar.policy;

/* JADX INFO: loaded from: classes2.dex */
public interface RotationLockController extends Listenable, CallbackController<RotationLockControllerCallback> {

    public interface RotationLockControllerCallback {
        void onRotationLockStateChanged(boolean z, boolean z2);
    }

    int getRotationLockOrientation();

    boolean isRotationLockAffordanceVisible();

    boolean isRotationLocked();

    void setRotationLocked(boolean z);

    void setRotationLockedAtAngle(boolean z, int i);
}
