package com.color.compat.view.accessibility;

import android.util.Log;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.annotation.RequiresApi;
import com.color.inner.view.accessibility.AccessibilityNodeInfoWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class AccessibilityNodeInfoNative {
    private static final String TAG = "AccessibilityNodeInfoNative";

    private AccessibilityNodeInfoNative() {
    }

    @RequiresApi(api = 29)
    public static CharSequence getRealClassName(AccessibilityNodeInfo accessibilityNodeInfo) {
        try {
            return AccessibilityNodeInfoWrapper.getRealClassName(accessibilityNodeInfo);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
