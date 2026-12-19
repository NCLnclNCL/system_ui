package com.color.compat.orms;

import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;

/* JADX INFO: loaded from: classes2.dex */
public class OppoResourceManagerUtilNative {
    private static OppoResourceManagerUtilNative sInstance;
    private Object mOppoResourceManagerUtil;

    private static class ReflectInfo {
        public static Class<?> TYPE = RefClass.load((Class<?>) ReflectInfo.class, "com.oppo.orms.OppoResourceManagerUtil");
        public static RefMethod<Object> getInstance;
        public static RefMethod<String> ormsGetPMState;

        private ReflectInfo() {
        }
    }

    private OppoResourceManagerUtilNative(Object obj) {
        this.mOppoResourceManagerUtil = obj;
    }

    @RequiresApi(api = 29)
    public static synchronized OppoResourceManagerUtilNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
        } else {
            throw new UnSupportedApiVersionException("should not be invoked before Q");
        }
        return getInstanceInternal();
    }

    private static OppoResourceManagerUtilNative getInstanceInternal() throws UnSupportedApiVersionException {
        if (sInstance == null) {
            try {
                sInstance = new OppoResourceManagerUtilNative(ReflectInfo.getInstance.callWithException(null, new Object[0]));
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        return sInstance;
    }

    @RequiresApi(api = 29)
    public String ormsGetPMState() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.ormsGetPMState.callWithException(this.mOppoResourceManagerUtil, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
