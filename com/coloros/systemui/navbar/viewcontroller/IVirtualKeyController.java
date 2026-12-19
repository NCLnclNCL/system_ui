package com.coloros.systemui.navbar.viewcontroller;

/* JADX INFO: loaded from: classes2.dex */
public interface IVirtualKeyController extends IController {
    boolean isImmersiveEnable();

    void onBarTransition(int i);

    void setImmersiveEnable(boolean z);

    void toggleImmersive(boolean z);

    void updateImmersiveStatus(boolean z);
}
