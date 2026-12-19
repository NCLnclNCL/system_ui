package com.color.compat.app.splitscreen;

import android.content.Intent;
import androidx.annotation.RequiresApi;
import com.color.splitscreen.ColorSplitScreenManager;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSplitScreenManagerNative {
    private static final String TAG = "ColorSplitScreenNative";

    private ColorSplitScreenManagerNative() {
    }

    @RequiresApi(api = 29)
    public static int splitScreenForEdgePanel(Intent intent, int i) throws UnSupportedApiVersionException {
        if (intent == null) {
            throw new IllegalArgumentException("splitScreenForEdgePanel intent=null");
        }
        if (VersionUtils.isQ()) {
            try {
                return ColorSplitScreenManager.getInstance().splitScreenForEdgePanel(intent, i);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
