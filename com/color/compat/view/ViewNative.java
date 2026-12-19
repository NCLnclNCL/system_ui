package com.color.compat.view;

import android.util.Log;
import android.view.View;
import androidx.annotation.RequiresApi;
import com.color.inner.view.ViewWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class ViewNative {
    private static final String TAG = "ViewNative";

    private ViewNative() {
    }

    @RequiresApi(api = 25)
    public static boolean isVisibleToUser(View view) {
        boolean zBooleanValue;
        try {
            if (VersionUtils.isQ()) {
                zBooleanValue = ViewWrapper.isVisibleToUser(view);
            } else if (VersionUtils.isP()) {
                zBooleanValue = view.isVisibleToUser();
            } else if (VersionUtils.isN_MR1()) {
                Method declaredMethod = View.class.getDeclaredMethod("isVisibleToUser", new Class[0]);
                declaredMethod.setAccessible(true);
                zBooleanValue = ((Boolean) declaredMethod.invoke(view, new Object[0])).booleanValue();
            } else {
                throw new UnSupportedApiVersionException();
            }
            return zBooleanValue;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static boolean requestAccessibilityFocus(View view) {
        try {
            return ViewWrapper.requestAccessibilityFocus(view);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }
}
