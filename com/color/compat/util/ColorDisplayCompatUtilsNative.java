package com.color.compat.util;

import androidx.annotation.RequiresApi;
import com.color.util.ColorDisplayCompatUtils;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDisplayCompatUtilsNative {
    private static final String TAG = "ColorDisplayCompatUtilsNative";

    private ColorDisplayCompatUtilsNative() {
    }

    @RequiresApi(api = 29)
    public static int getAppCutoutMode(ColorDisplayCompatUtils colorDisplayCompatUtils, String str) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ((Integer) ColorDisplayCompatUtils.class.getMethod("getAppCutoutMode", String.class).invoke(colorDisplayCompatUtils, str)).intValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
