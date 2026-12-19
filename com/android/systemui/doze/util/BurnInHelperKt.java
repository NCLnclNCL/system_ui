package com.android.systemui.doze.util;

import android.util.MathUtils;
import kotlin.Metadata;

/* JADX INFO: compiled from: BurnInHelper.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001a\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\u001a\u0016\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\b\u001a \u0010\t\u001a\u00020\u00012\u0006\u0010\n\u001a\u00020\u00012\u0006\u0010\u0006\u001a\u00020\u00012\u0006\u0010\u000b\u001a\u00020\u0001H\u0002\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0082T¢\u0006\u0002\n\u0000\"\u000e\u0010\u0002\u001a\u00020\u0001X\u0082T¢\u0006\u0002\n\u0000\"\u000e\u0010\u0003\u001a\u00020\u0001X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"BURN_IN_PREVENTION_PERIOD_X", "", "BURN_IN_PREVENTION_PERIOD_Y", "MILLIS_PER_MINUTES", "getBurnInOffset", "", "amplitude", "xAxis", "", "zigzag", "x", "period", "SystemUI_realmeRelease"}, k = 2, mv = {1, 1, 15})
public final class BurnInHelperKt {
    private static final float BURN_IN_PREVENTION_PERIOD_X = 83.0f;
    private static final float BURN_IN_PREVENTION_PERIOD_Y = 521.0f;
    private static final float MILLIS_PER_MINUTES = 60000.0f;

    public static final int getBurnInOffset(int i, boolean z) {
        return (int) zigzag(System.currentTimeMillis() / MILLIS_PER_MINUTES, i, z ? BURN_IN_PREVENTION_PERIOD_X : BURN_IN_PREVENTION_PERIOD_Y);
    }

    private static final float zigzag(float f, float f2, float f3) {
        float f4 = 2;
        float f5 = (f % f3) / (f3 / f4);
        if (f5 > 1) {
            f5 = f4 - f5;
        }
        return MathUtils.lerp(0.0f, f2, f5);
    }
}
