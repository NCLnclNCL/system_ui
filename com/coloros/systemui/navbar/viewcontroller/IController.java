package com.coloros.systemui.navbar.viewcontroller;

import com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy;

/* JADX INFO: loaded from: classes2.dex */
public interface IController<T> {
    RegionSamplingPolicy getPolicy();

    T getView();

    boolean isVisible();

    void onDestroy();

    void onNavStateChanged();

    void onPanelExpandChanged(boolean z);

    void onRotationChanged(int i);

    void setVisibility(int i);

    void setVisible(boolean z);
}
