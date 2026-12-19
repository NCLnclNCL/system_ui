package com.color.compat.app.confinemode;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;
import com.coloros.reflect.RefStaticInt;
import com.coloros.reflect.RefStaticMethod;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorConfineModeManagerNative {

    @RequiresApi(api = 29)
    public static int COLOR_CONFINE_MODE_CHILDREN = 0;

    @RequiresApi(api = 29)
    public static int COLOR_CONFINE_MODE_DRIVE = 0;

    @RequiresApi(api = 29)
    public static int COLOR_CONFINE_MODE_FOCUS = 0;

    @RequiresApi(api = 29)
    public static int COLOR_CONFINE_MODE_NORMAL = 0;

    @RequiresApi(api = 29)
    public static int COLOR_PERMIT_TYPE_APPEND = 0;

    @RequiresApi(api = 29)
    public static int COLOR_PERMIT_TYPE_CLEAR = 0;

    @RequiresApi(api = 29)
    public static int COLOR_PERMIT_TYPE_CPN = 0;

    @RequiresApi(api = 29)
    public static int COLOR_PERMIT_TYPE_PKG = 0;

    @RequiresApi(api = 29)
    public static int COLOR_PERMIT_TYPE_REPLACE = 0;
    private static final String TAG = "ColorConfineModeManagerNative";
    private static Class<?> sClazz;
    private static ColorConfineModeManagerNative sInstance;
    private Object mColorConfineModeManager;

    private static class ReflectInfo {
        private static RefStaticInt COLOR_CONFINE_MODE_CHILDREN;
        private static RefStaticInt COLOR_CONFINE_MODE_DRIVE;
        private static RefStaticInt COLOR_CONFINE_MODE_FOCUS;
        private static RefStaticInt COLOR_CONFINE_MODE_NORMAL;
        private static RefStaticInt COLOR_PERMIT_TYPE_APPEND;
        private static RefStaticInt COLOR_PERMIT_TYPE_CLEAR;
        private static RefStaticInt COLOR_PERMIT_TYPE_CPN;
        private static RefStaticInt COLOR_PERMIT_TYPE_PKG;
        private static RefStaticInt COLOR_PERMIT_TYPE_REPLACE;
        private static Class<?> TYPE = RefClass.load((Class<?>) ReflectInfo.class, "com.color.confinemode.ColorConfineModeManager");
        private static RefMethod<Integer> getConfineMode;
        private static RefStaticMethod<Object> getInstance;
        private static RefMethod<Void> setConfineMode;
        private static RefMethod<Void> setPermitList;

        private ReflectInfo() {
        }
    }

    static {
        try {
            if (VersionUtils.isQ()) {
                COLOR_CONFINE_MODE_NORMAL = ReflectInfo.COLOR_CONFINE_MODE_NORMAL.get();
                COLOR_CONFINE_MODE_DRIVE = ReflectInfo.COLOR_CONFINE_MODE_DRIVE.get();
                COLOR_CONFINE_MODE_CHILDREN = ReflectInfo.COLOR_CONFINE_MODE_CHILDREN.get();
                COLOR_CONFINE_MODE_FOCUS = ReflectInfo.COLOR_CONFINE_MODE_FOCUS.get();
                COLOR_PERMIT_TYPE_CLEAR = ReflectInfo.COLOR_PERMIT_TYPE_CLEAR.get();
                COLOR_PERMIT_TYPE_REPLACE = ReflectInfo.COLOR_PERMIT_TYPE_REPLACE.get();
                COLOR_PERMIT_TYPE_APPEND = ReflectInfo.COLOR_PERMIT_TYPE_APPEND.get();
                COLOR_PERMIT_TYPE_PKG = ReflectInfo.COLOR_PERMIT_TYPE_PKG.get();
                COLOR_PERMIT_TYPE_CPN = ReflectInfo.COLOR_PERMIT_TYPE_CPN.get();
                return;
            }
            throw new UnSupportedApiVersionException("not support before Q");
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private ColorConfineModeManagerNative(Object obj) {
        this.mColorConfineModeManager = obj;
    }

    @RequiresApi(api = 29)
    public static ColorConfineModeManagerNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return getInstanceInternal();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    private static ColorConfineModeManagerNative getInstanceInternal() throws UnSupportedApiVersionException {
        try {
            if (sInstance == null) {
                sInstance = new ColorConfineModeManagerNative(ReflectInfo.getInstance.call(new Object[0]));
            }
            return sInstance;
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void setConfineMode(int i, boolean z) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.setConfineMode.callWithException(this.mColorConfineModeManager, Integer.valueOf(i), Boolean.valueOf(z));
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not support before Q");
    }

    @RequiresApi(api = 29)
    public int getConfineMode() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ((Integer) ReflectInfo.getConfineMode.callWithException(this.mColorConfineModeManager, new Object[0])).intValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not support before Q");
    }

    @RequiresApi(api = 29)
    public void setPermitList(int i, int i2, List<String> list, boolean z) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                ReflectInfo.setPermitList.callWithException(this.mColorConfineModeManager, Integer.valueOf(i), Integer.valueOf(i2), list, Boolean.valueOf(z));
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not support before Q");
    }
}
