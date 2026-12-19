package com.coloros.systemui.aod.common;

import com.coloros.systemui.aod.aodclock.off.widget.ColorCurvedDisplayView;

/* JADX INFO: loaded from: classes2.dex */
public class DreamHelper {
    private static DreamHelper sDreamHelper;
    private IDreamPolicy mDreamPolicy;

    public static DreamHelper getInstance() {
        if (sDreamHelper == null) {
            sDreamHelper = new DreamHelper();
        }
        return sDreamHelper;
    }

    public void initDreamHelper(IDreamPolicy iDreamPolicy) {
        this.mDreamPolicy = iDreamPolicy;
    }

    public void updateNextPosition(int i) {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.updateNextPosition(i);
        }
    }

    public void setAodDozeScreenState(int i) {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.setAodDozeScreenState(i);
        }
    }

    public void onStartDozing() {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.onStartDozing();
        }
    }

    public void onDreamingStarted() {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.onDreamingStarted();
        }
    }

    public void removeCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView) {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.removeCurvedDisplayView(colorCurvedDisplayView);
        }
    }

    public void addCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView) {
        IDreamPolicy iDreamPolicy = this.mDreamPolicy;
        if (iDreamPolicy != null) {
            iDreamPolicy.addCurvedDisplayView(colorCurvedDisplayView);
        }
    }
}
