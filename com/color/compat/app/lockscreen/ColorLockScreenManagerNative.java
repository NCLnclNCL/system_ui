package com.color.compat.app.lockscreen;

import androidx.annotation.RequiresApi;
import com.color.lockscreen.IColorLockScreenCallback;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLockScreenManagerNative {
    private static ColorLockScreenManagerNative sInstance;
    private Object mColorLockScreenManager;

    private ColorLockScreenManagerNative(Object obj) {
        this.mColorLockScreenManager = null;
        this.mColorLockScreenManager = obj;
    }

    @RequiresApi(api = 29)
    public static synchronized ColorLockScreenManagerNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
        } else {
            throw new UnSupportedApiVersionException("Not supported before Q");
        }
        return getInstanceInternal();
    }

    private static ColorLockScreenManagerNative getInstanceInternal() throws UnSupportedApiVersionException {
        try {
            if (sInstance == null) {
                sInstance = new ColorLockScreenManagerNative(Class.forName("com.color.lockscreen.ColorLockScreenManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]));
            }
            return sInstance;
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void setPackagesState(Map<String, Integer> map) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                this.mColorLockScreenManager.getClass().getMethod("setPackagesState", Map.class).invoke(this.mColorLockScreenManager, map);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean registerLockScreenCallback(IColorLockScreenCallback iColorLockScreenCallback) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ((Boolean) this.mColorLockScreenManager.getClass().getMethod("registerLockScreenCallback", IColorLockScreenCallback.class).invoke(this.mColorLockScreenManager, iColorLockScreenCallback)).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean unregisterLockScreenCallback(IColorLockScreenCallback iColorLockScreenCallback) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ((Boolean) this.mColorLockScreenManager.getClass().getMethod("unregisterLockScreenCallback", IColorLockScreenCallback.class).invoke(this.mColorLockScreenManager, iColorLockScreenCallback)).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
