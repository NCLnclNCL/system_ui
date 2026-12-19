package com.coloros.systemui.navbar;

import com.android.systemui.statusbar.phone.NavigationBarView;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public interface IColorNavigationBarController {
    void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr);

    boolean isGestureUpGuideBarShown();

    void onBarTransition(int i);

    void onDestroy();

    void onPanelExpandChanged(boolean z);

    void onTopWindowChanged();

    void setNavigationBar(NavigationBarView navigationBarView);

    void startGestureUpGuideBarAnimation(int i, int i2);

    void toggleVirtualKeyImmersive();

    void updateNavBarVisibility(int i);

    void updateNavBarVisibility(int i, String str);
}
