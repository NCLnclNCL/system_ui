package com.color.support.util;

import android.os.Build;
import android.util.Log;
import android.widget.TextView;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTextViewCompatUtil {
    private static final String TAG = "ColorTextViewCompatUtil";

    public static boolean setParaSpacing(TextView textView, float f) {
        try {
            reflectSetParaSpacing(textView, f);
            return true;
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
            return false;
        }
    }

    public static float getParaSpacing(TextView textView) {
        try {
            return reflectGetParaSpacing(textView);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
            return 0.0f;
        }
    }

    private static void reflectSetParaSpacing(TextView textView, float f) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            Method declaredMethod = Class.forName("android.view.OppoBaseView").getDeclaredMethod("setParaSpacing", Float.TYPE);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(textView, Float.valueOf(f));
        } else {
            Method declaredMethod2 = Class.forName("android.widget.TextView").getDeclaredMethod("setParaSpacing", Float.TYPE);
            declaredMethod2.setAccessible(true);
            declaredMethod2.invoke(textView, Float.valueOf(f));
        }
    }

    private static float reflectGetParaSpacing(TextView textView) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            Method declaredMethod = Class.forName("android.view.OppoBaseView").getDeclaredMethod("getParaSpacing", new Class[0]);
            declaredMethod.setAccessible(true);
            return ((Float) declaredMethod.invoke(textView, new Object[0])).floatValue();
        }
        Method declaredMethod2 = Class.forName("android.widget.TextView").getDeclaredMethod("getParaSpacing", new Class[0]);
        declaredMethod2.setAccessible(true);
        return ((Float) declaredMethod2.invoke(textView, new Object[0])).floatValue();
    }
}
