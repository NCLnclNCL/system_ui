package com.color.compat.app;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefInt;
import com.coloros.reflect.RefMethod;
import com.coloros.reflect.RefObject;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorHansFreezeManagerNative {

    @RequiresApi(api = 29)
    public static String FREEZE_LEVEL = null;

    @RequiresApi(api = 29)
    public static int FREEZE_LEVEL_FOUR = 0;

    @RequiresApi(api = 29)
    public static int FREEZE_LEVEL_ONE = 0;

    @RequiresApi(api = 29)
    public static int FREEZE_LEVEL_THREE = 0;

    @RequiresApi(api = 29)
    public static int FREEZE_LEVEL_TWO = 0;

    @RequiresApi(api = 29)
    public static String FREEZE_TYPE_ADD = null;

    @RequiresApi(api = 29)
    public static String FREEZE_TYPE_RM = null;

    @RequiresApi(api = 29)
    public static String PACKAGE = null;
    private static final String TAG = "ColorHansFreezeManagerNative";

    @RequiresApi(api = 29)
    public static String UID;
    private static ColorHansFreezeManagerNative sInstance;
    private Object mColorHansFreezeManagerNative;

    @RequiresApi(api = 29)
    public interface ColorHansCallBackNative {
        void notifyRecordData(Bundle bundle, String str);
    }

    private static class ReflectInfo {
        public static RefObject<String> FREEZE_LEVEL;
        public static RefInt FREEZE_LEVEL_FOUR;
        public static RefInt FREEZE_LEVEL_ONE;
        public static RefInt FREEZE_LEVEL_THREE;
        public static RefInt FREEZE_LEVEL_TWO;
        public static RefObject<String> FREEZE_TYPE_ADD;
        public static RefObject<String> FREEZE_TYPE_RM;
        public static RefObject<String> PACKAGE;
        public static Class<?> TYPE = RefClass.load((Class<?>) ReflectInfo.class, "com.color.app.ColorHansFreezeManager");
        public static RefObject<String> UID;
        public static RefMethod<Object> getInstance;
        public static RefMethod<Boolean> registerHansListener;
        public static RefMethod<Boolean> setAppFreeze;
        public static RefMethod<Boolean> unregisterHansListener;

        private ReflectInfo() {
        }
    }

    static {
        try {
            if (VersionUtils.isQ()) {
                FREEZE_LEVEL_ONE = ReflectInfo.FREEZE_LEVEL_ONE.get(null);
                FREEZE_LEVEL_TWO = ReflectInfo.FREEZE_LEVEL_TWO.get(null);
                FREEZE_LEVEL_THREE = ReflectInfo.FREEZE_LEVEL_THREE.get(null);
                FREEZE_LEVEL_FOUR = ReflectInfo.FREEZE_LEVEL_FOUR.get(null);
                UID = ReflectInfo.UID.get(null);
                PACKAGE = ReflectInfo.PACKAGE.get(null);
                FREEZE_LEVEL = ReflectInfo.FREEZE_LEVEL.get(null);
                FREEZE_TYPE_ADD = ReflectInfo.FREEZE_TYPE_ADD.get(null);
                FREEZE_TYPE_RM = ReflectInfo.FREEZE_TYPE_RM.get(null);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private ColorHansFreezeManagerNative(Object obj) {
        this.mColorHansFreezeManagerNative = obj;
    }

    @RequiresApi(api = 29)
    public static ColorHansFreezeManagerNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            return getInstanceInternal();
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }

    private static ColorHansFreezeManagerNative getInstanceInternal() throws UnSupportedApiVersionException {
        try {
            if (sInstance == null) {
                sInstance = new ColorHansFreezeManagerNative(ReflectInfo.getInstance.callWithException(null, new Object[0]));
            }
            return sInstance;
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean registerHansListener(Context context, ColorHansCallBackNative colorHansCallBackNative) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.registerHansListener.callWithException(this.mColorHansFreezeManagerNative, context, createColorHansCallBackProxy(colorHansCallBackNative)).booleanValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }

    @RequiresApi(api = 29)
    public boolean unregisterHansListener(Context context, ColorHansCallBackNative colorHansCallBackNative) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.unregisterHansListener.callWithException(this.mColorHansFreezeManagerNative, context, createColorHansCallBackProxy(colorHansCallBackNative)).booleanValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }

    @RequiresApi(api = 29)
    public boolean setAppFreeze(Context context, ArrayList<Bundle> arrayList, String str) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ReflectInfo.setAppFreeze.callWithException(this.mColorHansFreezeManagerNative, context, arrayList, str).booleanValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }

    private Object createColorHansCallBackProxy(ColorHansCallBackNative colorHansCallBackNative) throws UnSupportedApiVersionException {
        try {
            ColorHansCallBackProxy colorHansCallBackProxy = new ColorHansCallBackProxy(colorHansCallBackNative);
            Class<?> cls = Class.forName("com.color.app.ColorHansFreezeManager$ColorHansCallBack");
            return Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, colorHansCallBackProxy);
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    private static class ColorHansCallBackProxy implements InvocationHandler {
        private final ColorHansCallBackNative mCallBack;

        public ColorHansCallBackProxy(ColorHansCallBackNative colorHansCallBackNative) {
            this.mCallBack = colorHansCallBackNative;
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            if (method.getName().equals("notifyRecordData")) {
                this.mCallBack.notifyRecordData((Bundle) objArr[0], (String) objArr[1]);
                return null;
            }
            return method.invoke(this.mCallBack, objArr);
        }
    }
}
