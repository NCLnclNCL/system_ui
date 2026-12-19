package com.color.compat.zoomwindow;

import android.os.Bundle;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.color.zoomwindow.ColorZoomWindowInfo;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefInt;
import com.coloros.reflect.RefObject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorZoomWindowInfoNative {
    private static final String UNSUPPORT_THROWABLE = "not supported before Q";

    private static class ReflectInfo {
        public static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) ColorZoomWindowInfo.class);
        public static RefObject<String> cpnName;
        public static RefObject<Bundle> extension;
        public static RefInt inputMethodType;
        public static RefInt lastExitMethod;

        private ReflectInfo() {
        }
    }

    private ColorZoomWindowInfoNative() {
    }

    @RequiresApi(api = 29)
    public static String getCpnName(ColorZoomWindowInfo colorZoomWindowInfo) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.cpnName.getWithException(colorZoomWindowInfo);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static void setCpnName(ColorZoomWindowInfo colorZoomWindowInfo, String str) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.cpnName.set(colorZoomWindowInfo, str);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static int getLastExitMethod(ColorZoomWindowInfo colorZoomWindowInfo) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.lastExitMethod.getWithException(colorZoomWindowInfo);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static void setLastExitMethod(ColorZoomWindowInfo colorZoomWindowInfo, int i) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.lastExitMethod.set(colorZoomWindowInfo, i);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static int getInputMethodType(ColorZoomWindowInfo colorZoomWindowInfo) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.inputMethodType.getWithException(colorZoomWindowInfo);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static void setInputMethodType(ColorZoomWindowInfo colorZoomWindowInfo, int i) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.inputMethodType.set(colorZoomWindowInfo, i);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static Bundle getExtension(ColorZoomWindowInfo colorZoomWindowInfo) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.extension.getWithException(colorZoomWindowInfo);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }

    @RequiresApi(api = 29)
    public static void setExtension(ColorZoomWindowInfo colorZoomWindowInfo, Bundle bundle) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.extension.set(colorZoomWindowInfo, bundle);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException(UNSUPPORT_THROWABLE);
    }
}
