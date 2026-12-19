package com.color.compat.deepthinker;

import android.common.ColorFrameworkFactory;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.deepthinker.IColorDeepThinkerManager;
import com.coloros.deepthinker.sdk.aidl.proton.appactionpredict.PredictAABResult;
import com.coloros.deepthinker.sdk.aidl.proton.appactionpredict.PredictResult;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.DeepSleepPredictResult;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.SleepRecord;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.TotalPredictResult;
import com.coloros.deepthinker.sdk.aidl.proton.nextapp.INextApp;
import com.coloros.eventhub.sdk.aidl.EventRequestConfig;
import com.coloros.eventhub.sdk.aidl.IEventCallback;
import com.coloros.eventhub.sdk.aidl.TriggerEvent;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDeepThinkerManagerNative {
    private static final String TAG = "ColorDeepThinkerManagerNative";

    private ColorDeepThinkerManagerNative() {
    }

    @RequiresApi(api = 29)
    public static DeepSleepPredictResult getPredictResultWithFeedBack(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (DeepSleepPredictResult) colorDeepThinkerManager.getClass().getMethod("getPredictResultWithFeedBack", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<String> getNextAppResult(Context context, int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getNextAppResult", Integer.TYPE).invoke(colorDeepThinkerManager, Integer.valueOf(i));
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static long getNextAppPredictTime(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return ((Long) colorDeepThinkerManager.getClass().getMethod("getNextAppPredictTime", new Class[0]).invoke(colorDeepThinkerManager, new Object[0])).longValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static INextApp getNextAppBinder(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (INextApp) colorDeepThinkerManager.getClass().getMethod("getNextAppBinder", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<String> getNextAppResultWithInput(Context context, List<String> list, int i) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getNextAppResultWithInput", List.class, Integer.TYPE).invoke(colorDeepThinkerManager, list, Integer.valueOf(i));
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static int getAlgorithmPlatformVersion(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return ((Integer) colorDeepThinkerManager.getClass().getMethod("getAlgorithmPlatformVersion", new Class[0]).invoke(colorDeepThinkerManager, new Object[0])).intValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static PredictAABResult getPredictAABResult(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (PredictAABResult) colorDeepThinkerManager.getClass().getMethod("getPredictAABResult", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static PredictResult getAppPredictResult(Context context, String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (PredictResult) colorDeepThinkerManager.getClass().getMethod("getAppPredictResult", String.class).invoke(colorDeepThinkerManager, str);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<PredictResult> getAppPredictResultMap(Context context, String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getAppPredictResultMap", String.class).invoke(colorDeepThinkerManager, str);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static DeepSleepPredictResult getDeepSleepPredictResult(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (DeepSleepPredictResult) colorDeepThinkerManager.getClass().getMethod("getDeepSleepPredictResult", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static SleepRecord getLastDeepSleepRecord(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (SleepRecord) colorDeepThinkerManager.getClass().getMethod("getLastDeepSleepRecord", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static TotalPredictResult getDeepSleepTotalPredictResult(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (TotalPredictResult) colorDeepThinkerManager.getClass().getMethod("getDeepSleepTotalPredictResult", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static int getAppType(Context context, String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return ((Integer) colorDeepThinkerManager.getClass().getMethod("getAppType", String.class).invoke(colorDeepThinkerManager, str)).intValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static Map getAppTypeMap(Context context, List<String> list) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (Map) colorDeepThinkerManager.getClass().getMethod("getAppTypeMap", List.class).invoke(colorDeepThinkerManager, list);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static void triggerHookEvent(Context context, TriggerEvent triggerEvent) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                colorDeepThinkerManager.getClass().getMethod("triggerHookEvent", TriggerEvent.class).invoke(colorDeepThinkerManager, triggerEvent);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static void triggerHookEvent(Context context, int i, int i2, String str, Bundle bundle) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                colorDeepThinkerManager.getClass().getMethod("triggerHookEvent", Integer.TYPE, Integer.TYPE, String.class, Build.class).invoke(colorDeepThinkerManager, Integer.valueOf(i), Integer.valueOf(i2), str, bundle);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static void triggerHookEventAsync(Context context, Handler handler, int i, int i2, String str, Bundle bundle) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                colorDeepThinkerManager.getClass().getMethod("triggerHookEventAsync", Handler.class, Integer.TYPE, Integer.TYPE, String.class, Bundle.class).invoke(colorDeepThinkerManager, handler, Integer.valueOf(i), Integer.valueOf(i2), str, bundle);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static boolean registerCallback(Context context, IEventCallback iEventCallback, EventRequestConfig eventRequestConfig) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return ((Boolean) colorDeepThinkerManager.getClass().getMethod("registerCallback", IEventCallback.class, EventRequestConfig.class).invoke(colorDeepThinkerManager, iEventCallback, eventRequestConfig)).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static boolean unregisterCallback(Context context, IEventCallback iEventCallback) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return ((Boolean) colorDeepThinkerManager.getClass().getMethod("unregisterCallback", IEventCallback.class).invoke(colorDeepThinkerManager, iEventCallback)).booleanValue();
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<String> getAppQueueSortedByTime(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getAppQueueSortedByTime", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<String> getAppQueueSortedByCount(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getAppQueueSortedByCount", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static List<String> getAppQueueSortedByComplex(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                IColorDeepThinkerManager colorDeepThinkerManager = ColorFrameworkFactory.getInstance().getColorDeepThinkerManager(context);
                return (List) colorDeepThinkerManager.getClass().getMethod("getAppQueueSortedByComplex", new Class[0]).invoke(colorDeepThinkerManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
