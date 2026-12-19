package com.coloros.systemui.aod.common;

import com.coloros.systemui.aod.aodclock.off.widget.ColorCurvedDisplayView;

/* JADX INFO: loaded from: classes2.dex */
public interface IDreamPolicy {
    void addCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView);

    void onDreamingStarted();

    void onStartDozing();

    void removeCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView);

    void setAodDozeScreenState(int i);

    void updateNextPosition(int i);
}
