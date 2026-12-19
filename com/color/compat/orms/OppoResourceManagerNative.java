package com.color.compat.orms;

import android.view.MotionEvent;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.MethodName;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;

/* JADX INFO: loaded from: classes2.dex */
public class OppoResourceManagerNative {
    private static OppoResourceManagerNative sInstance;
    private Object mOppoResourceManager;

    private static class ReflectInfo {
        public static Class<?> TYPE = RefClass.load((Class<?>) ReflectInfo.class, "com.oppo.orms.OppoResourceManager");
        public static RefMethod<Object> getInstance;
        public static RefMethod<Boolean> isOrmsOK;

        @MethodName(name = "ormsSetNotification", params = {int.class, int.class, long.class, int.class, int.class, int.class})
        public static RefMethod notificationOfSixParams;

        @MethodName(name = "ormsSetNotification", params = {int.class, int.class})
        public static RefMethod notificationOfTwoParams;
        public static RefMethod<Integer> ormsClrPerfData;
        public static RefMethod<String> ormsGetHighPerfModeState;
        public static RefMethod<String> ormsGetPMState;
        public static RefMethod ormsSendFling;
        public static RefMethod ormsSetAction;
        public static RefMethod ormsSetBurst;
        public static RefMethod ormsSetDisplayState;
        public static RefMethod<Integer> ormsSetPerfData;
        public static RefMethod ormsSetScene;
        public static RefMethod<Integer> ormsSetScenePerfData;
        public static RefMethod ormsSetSignatureAction;

        private ReflectInfo() {
        }
    }

    private OppoResourceManagerNative(Object obj) {
        this.mOppoResourceManager = obj;
    }

    @RequiresApi(api = 29)
    public static synchronized OppoResourceManagerNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
        } else {
            throw new UnSupportedApiVersionException("should not be invoked before Q");
        }
        return getInstanceInternal();
    }

    private static OppoResourceManagerNative getInstanceInternal() throws UnSupportedApiVersionException {
        try {
            if (sInstance == null) {
                sInstance = new OppoResourceManagerNative(ReflectInfo.getInstance.callWithException(null, new Object[0]));
            }
            return sInstance;
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetNotification(int i, int i2, long j, int i3, int i4, int i5) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.notificationOfSixParams.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2), Long.valueOf(j), Integer.valueOf(i3), Integer.valueOf(i4), Integer.valueOf(i5));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetNotification(int i, int i2) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.notificationOfTwoParams.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetScene(int i, String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSetScene.callWithException(this.mOppoResourceManager, Integer.valueOf(i), str);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetDisplayState(int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSetDisplayState.callWithException(this.mOppoResourceManager, Integer.valueOf(i));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetAction(int i, int i2) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSetAction.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetBurst(int i, int i2, int i3) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSetBurst.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2), Integer.valueOf(i3));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean isOrmsOK() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.isOrmsOK.callWithException(this.mOppoResourceManager, new Object[0]).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public String ormsGetHighPerfModeState() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsGetHighPerfModeState.callWithException(this.mOppoResourceManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public String ormsGetPMState() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsGetPMState.callWithException(this.mOppoResourceManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public int ormsSetPerfData(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsSetPerfData.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2), Integer.valueOf(i3), Integer.valueOf(i4), Integer.valueOf(i5), Integer.valueOf(i6), Integer.valueOf(i7), Integer.valueOf(i8), Integer.valueOf(i9), Integer.valueOf(i10)).intValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public int ormsClrPerfData() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsClrPerfData.callWithException(this.mOppoResourceManager, new Object[0]).intValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public int ormsSetScenePerfData(int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsSetScenePerfData.callWithException(this.mOppoResourceManager, Integer.valueOf(i)).intValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSendFling(MotionEvent motionEvent, int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSendFling.callWithException(this.mOppoResourceManager, motionEvent, Integer.valueOf(i));
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void ormsSetSignatureAction(int i, int i2, String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                ReflectInfo.ormsSetSignatureAction.callWithException(this.mOppoResourceManager, Integer.valueOf(i), Integer.valueOf(i2), str);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
