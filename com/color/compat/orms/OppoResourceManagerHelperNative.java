package com.color.compat.orms;

import androidx.annotation.RequiresApi;
import com.android.systemui.statusbar.notification.stack.StackStateAnimator;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.wallpapersetter.ImageProcess;

/* JADX INFO: loaded from: classes2.dex */
public class OppoResourceManagerHelperNative {

    @RequiresApi(api = 29)
    public static int ACTION_AGAINST_IDLE = 16;

    @RequiresApi(api = 29)
    public static int ACTION_ANIMATION = 11;

    @RequiresApi(api = 29)
    public static int ACTION_AUDIO_PLAYBACK = 2;

    @RequiresApi(api = 29)
    public static int ACTION_BURST_ANR = 19;

    @RequiresApi(api = 29)
    public static int ACTION_BURST_BM = 20;

    @RequiresApi(api = 29)
    public static int ACTION_BURST_GC = 17;

    @RequiresApi(api = 29)
    public static int ACTION_BURST_LM = 18;

    @RequiresApi(api = 29)
    public static int ACTION_DOWNLOAD = 3;

    @RequiresApi(api = 29)
    public static int ACTION_IDLE = 0;

    @RequiresApi(api = 29)
    public static int ACTION_INSTALLATION = 15;

    @RequiresApi(api = 29)
    public static int ACTION_INSTALLATION_PRO = 28;

    @RequiresApi(api = 29)
    public static int ACTION_IO = 12;

    @RequiresApi(api = 29)
    public static int ACTION_LAUNCH = 13;

    @RequiresApi(api = 29)
    public static int ACTION_LAUNCH1 = 22;

    @RequiresApi(api = 29)
    public static int ACTION_LAUNCH_GPU_CPU = 27;

    @RequiresApi(api = 29)
    public static int ACTION_LAUNCH_PRO = 29;

    @RequiresApi(api = 29)
    public static int ACTION_NONE = 1;

    @RequiresApi(api = 29)
    public static int ACTION_PREVIEW = 5;

    @RequiresApi(api = 29)
    public static int ACTION_PRE_LAUNCH = 10;

    @RequiresApi(api = 29)
    public static int ACTION_REG_NETWORK = 26;

    @RequiresApi(api = 29)
    public static int ACTION_RESUME = 9;

    @RequiresApi(api = 29)
    public static int ACTION_SCROLLING_H = 8;

    @RequiresApi(api = 29)
    public static int ACTION_SCROLLING_V = 7;

    @RequiresApi(api = 29)
    public static int ACTION_SNAPSHOT = 14;

    @RequiresApi(api = 29)
    public static int ACTION_VIDEO_ENCODING = 6;

    @RequiresApi(api = 29)
    public static int ACTION_VIDEO_PLAYBACK = 4;

    @RequiresApi(api = 29)
    public static int BURST_TYPE_GC = 1;

    @RequiresApi(api = 29)
    public static int BURST_TYPE_LM = 2;
    private static OppoResourceManagerHelperNative sInstance;
    private Object mOppoResourceManagerHelper;

    @RequiresApi(api = 29)
    public static Boolean ORMS_STATICS_ON = false;

    @RequiresApi(api = 29)
    public static int SCENE_NORMAL = 0;

    @RequiresApi(api = 29)
    public static int SCENE_MUSIC = 1;

    @RequiresApi(api = 29)
    public static int SCENE_CAMERA = 2;

    @RequiresApi(api = 29)
    public static int SCENE_BROWSER = 3;

    @RequiresApi(api = 29)
    public static int SCENE_LIGHT_GAME = 4;

    @RequiresApi(api = 29)
    public static int SCENE_HEAVY_GAME = 5;

    @RequiresApi(api = 29)
    public static int SCENE_BENCHMARK = 6;

    @RequiresApi(api = 29)
    public static int SCENE_VIDEO = 7;

    @RequiresApi(api = 29)
    public static int SCENE_LISTVIEW = 8;

    @RequiresApi(api = 29)
    public static int SCENE_GALLERY = 9;

    @RequiresApi(api = 29)
    public static int SCENE_NAVIGATION = 10;

    @RequiresApi(api = 29)
    public static int SCENE_EBOOK = 11;

    @RequiresApi(api = 29)
    public static int SCENE_LAUNCHER = 12;

    @RequiresApi(api = 29)
    public static int SCENE_BOOT = 13;

    @RequiresApi(api = 29)
    public static int SCENE_IO = 14;

    @RequiresApi(api = 29)
    public static int SCENE_SUPERAPP = 15;

    @RequiresApi(api = 29)
    public static int SCENE_POWERSAVE = 16;

    @RequiresApi(api = 29)
    public static int SCENE_ORIGINAL = 17;

    @RequiresApi(api = 29)
    public static int SCENE_SUPERGAME = 18;

    @RequiresApi(api = 29)
    public static int SCENE_OPTIMGAME = 19;

    @RequiresApi(api = 29)
    public static int SCENE_HEAVY_GPU = 20;

    @RequiresApi(api = 29)
    public static int SCENE_BEAUTY_CAMERA = 21;

    @RequiresApi(api = 29)
    public static int TIME_LAUNCH = 2000;

    @RequiresApi(api = 29)
    public static int TIME_PRE_LAUNCH = StackStateAnimator.ANIMATION_DURATION_CLOSE_REMOTE_INPUT;

    @RequiresApi(api = 29)
    public static int TIME_ANIMATION = ImageProcess.BRIGHT_WALLPAPER_BRIGHTNESS;

    @RequiresApi(api = 29)
    public static int TIME_ANIMATION_100 = 100;

    @RequiresApi(api = 29)
    public static int TIME_ANIMATION_300 = 300;

    @RequiresApi(api = 29)
    public static int TIME_ANIMATION_500 = 500;

    @RequiresApi(api = 29)
    public static int TIME_INSTALLATION = 30000;

    @RequiresApi(api = 29)
    public static int TIME_MAX = 600000;

    @RequiresApi(api = 29)
    public static int TIME_DEX2OAT = NotificationID.NOTIFCATION_ID_BASE_ENVELOPE;

    @RequiresApi(api = 29)
    public static int TIME_BURST = 199;

    @RequiresApi(api = 29)
    public static int TIME_BM = 50;

    @RequiresApi(api = 29)
    public static int TIME_SERVICE_DELAY = 100000;

    @RequiresApi(api = 29)
    public static String VERSION = "V1_0";

    private static class ReflectInfo {
        public static Class<?> TYPE = RefClass.load((Class<?>) ReflectInfo.class, "com.oppo.orms.OppoResourceManagerHelper");
        public static RefMethod<Object> getInstance;
        public static RefMethod<String> getLocalSignature;

        private ReflectInfo() {
        }
    }

    private OppoResourceManagerHelperNative(Object obj) {
        this.mOppoResourceManagerHelper = obj;
    }

    @RequiresApi(api = 29)
    public static synchronized OppoResourceManagerHelperNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
        } else {
            throw new UnSupportedApiVersionException("Not supported before Q");
        }
        return getInstanceInternal();
    }

    private static OppoResourceManagerHelperNative getInstanceInternal() throws UnSupportedApiVersionException {
        try {
            if (sInstance == null) {
                sInstance = new OppoResourceManagerHelperNative(ReflectInfo.getInstance.callWithException(null, new Object[0]));
            }
            return sInstance;
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public static String getLocalSignature() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ReflectInfo.getLocalSignature.callWithException(null, new Object[0]);
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
