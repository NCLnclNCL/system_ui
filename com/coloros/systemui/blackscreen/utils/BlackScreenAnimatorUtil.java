package com.coloros.systemui.blackscreen.utils;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.TimeInterpolator;
import android.view.View;
import android.view.animation.OppoBezierInterpolator;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenAnimatorUtil {
    private static final long DURATION_EXIT = 500;
    private static final long DURATION_RESTORE = 500;
    private static final String TAG = "BlackScreenAnimatorUtil";
    private static final Supplier<OppoBezierInterpolator> mInterpolator = new Supplier() { // from class: com.coloros.systemui.blackscreen.utils.-$$Lambda$BlackScreenAnimatorUtil$89DTOO5eH3ba4Cp8aRexppYZjyk
        @Override // java.util.function.Supplier
        public final Object get() {
            return BlackScreenAnimatorUtil.lambda$static$0();
        }
    };

    static /* synthetic */ OppoBezierInterpolator lambda$static$0() {
        return new OppoBezierInterpolator(0.22d, 0.0d, 0.1d, 1.0d, true);
    }

    public static Animator getExitAnimator(View view, float f, float f2) {
        if (view == null) {
            return null;
        }
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(view, PropertyValuesHolder.ofFloat("translationY", f, f2));
        objectAnimatorOfPropertyValuesHolder.setDuration((long) (((f2 - f) * 500.0f) / f2));
        view.clearAnimation();
        return objectAnimatorOfPropertyValuesHolder;
    }

    public static Animator getRestoreAnimator(View view, float f, float f2) {
        if (view == null) {
            return null;
        }
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(view, PropertyValuesHolder.ofFloat("translationY", f, f2));
        objectAnimatorOfPropertyValuesHolder.setInterpolator((TimeInterpolator) mInterpolator.get());
        objectAnimatorOfPropertyValuesHolder.setDuration(500L);
        view.clearAnimation();
        return objectAnimatorOfPropertyValuesHolder;
    }
}
