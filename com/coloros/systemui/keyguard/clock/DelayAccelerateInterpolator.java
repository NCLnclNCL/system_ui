package com.coloros.systemui.keyguard.clock;

import android.view.animation.AccelerateInterpolator;

/* JADX INFO: loaded from: classes2.dex */
public class DelayAccelerateInterpolator extends AccelerateInterpolator {
    private float start;

    public DelayAccelerateInterpolator(float f) {
        this.start = f;
    }

    @Override // android.view.animation.AccelerateInterpolator, android.animation.TimeInterpolator
    public float getInterpolation(float f) {
        float f2 = this.start;
        if (f > f2) {
            return super.getInterpolation((f - f2) / (1.0f - f2));
        }
        return 0.0f;
    }
}
