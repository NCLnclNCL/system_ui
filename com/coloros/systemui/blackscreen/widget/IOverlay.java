package com.coloros.systemui.blackscreen.widget;

import android.view.View;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes2.dex */
public interface IOverlay {
    View getComponent();

    WindowManager.LayoutParams getWindowParams();

    void init(WindowManager windowManager);

    void initWindowParams();

    void setVisibility();

    void updateWindowParams();
}
