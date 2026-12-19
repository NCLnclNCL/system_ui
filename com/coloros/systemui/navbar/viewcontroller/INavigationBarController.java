package com.coloros.systemui.navbar.viewcontroller;

import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
public interface INavigationBarController extends IController {
    void dispatchPanelExpandChanged(boolean z);

    void dispatchRotationChanged(int i);

    void dispatchSplitScreenChanged(boolean z);

    void dispatchTopWindowChanged();

    void init(View view);

    void onBarTransition(int i);

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    void onDestroy();

    void onDragStateChanged(boolean z);

    void setGestureSideGuideBarController(IGestureSideGuideBarController iGestureSideGuideBarController);

    void setGestureUpGuideBarController(IGestureUpGuideBarController iGestureUpGuideBarController);

    void setVirtualKeyController(IVirtualKeyController iVirtualKeyController);

    void startGestureUpGuideBarAnimation(int i, int i2);

    void toggleVirtualKeyImmersive();

    void updateNavBarVisibility(int i);

    void updateNavBarVisibility(int i, String str);
}
