package com.color.compat.hardware.display;

import android.hardware.display.DisplayManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.hardware.display.DisplayManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class DisplayManagerNative {
    private static final String TAG = "DisplayManagerNative";

    private DisplayManagerNative() {
    }

    @RequiresApi(api = 28)
    public static void setTemporaryAutoBrightnessAdjustment(DisplayManager displayManager, float f) {
        try {
            if (VersionUtils.isQ()) {
                DisplayManagerWrapper.setTemporaryAutoBrightnessAdjustment(displayManager, f);
            } else {
                if (VersionUtils.isP()) {
                    displayManager.setTemporaryAutoBrightnessAdjustment(f);
                    return;
                }
                throw new UnSupportedApiVersionException("can not support before P");
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static void enterBenchmarkMode(DisplayManager displayManager, boolean z) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isP()) {
                displayManager.getClass().getMethod("enterBenchmarkMode", Boolean.TYPE).invoke(displayManager, Boolean.valueOf(z));
                return;
            }
            throw new UnsupportedOperationException("Not supported before P");
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            throw new UnSupportedApiVersionException(th);
        }
    }
}
