package com.color.compat.app;

import android.app.OppoActivityManager;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;

/* JADX INFO: loaded from: classes2.dex */
public class OppoActivityManagerNative {
    public static Class<?> TYPE = RefClass.load(OppoActivityManagerNative.class, (Class<?>) OppoActivityManager.class);
    public static RefMethod<Void> activeGc;
    public static RefMethod<Void> setHansController;
    private final OppoActivityManager mOppoActivityManager;

    @RequiresApi(api = 29)
    public OppoActivityManagerNative(OppoActivityManager oppoActivityManager) {
        this.mOppoActivityManager = oppoActivityManager;
    }

    @RequiresApi(api = 29)
    public void setHansController(ColorHansControllerNative colorHansControllerNative) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                setHansController.callWithException(this.mOppoActivityManager, colorHansControllerNative.getColorHansController());
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public void activeGc(int[] iArr) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                activeGc.callWithException(this.mOppoActivityManager, iArr);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
