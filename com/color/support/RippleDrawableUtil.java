package com.color.support;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import androidx.annotation.DrawableRes;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class RippleDrawableUtil {
    public static Drawable getRippleDrawable(Context context, @DrawableRes int i, int i2) {
        Drawable drawable = context.getDrawable(i);
        if (Build.VERSION.SDK_INT < 23 && (drawable instanceof RippleDrawable)) {
            setRadiusAdaptation((RippleDrawable) drawable, i2);
        }
        return drawable;
    }

    public static void setRadiusAdaptation(RippleDrawable rippleDrawable, int i) {
        if (Build.VERSION.SDK_INT >= 23) {
            rippleDrawable.setRadius(i);
            return;
        }
        try {
            Method declaredMethod = Class.forName("android.graphics.drawable.RippleDrawable").getDeclaredMethod("setMaxRadius", Integer.TYPE);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(rippleDrawable, Integer.valueOf(i));
        } catch (Exception unused) {
        }
    }
}
