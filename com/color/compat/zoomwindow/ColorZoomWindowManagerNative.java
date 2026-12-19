package com.color.compat.zoomwindow;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.color.zoomwindow.ColorZoomWindowInfo;
import com.color.zoomwindow.ColorZoomWindowManager;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefInt;

/* JADX INFO: loaded from: classes2.dex */
public class ColorZoomWindowManagerNative {

    @RequiresApi(api = 29)
    public static int FLAG_CLICKED_FULL_SCREEN_BUTTON = 0;

    @RequiresApi(api = 29)
    public static int FLAG_CLICK_OUTSIDE_ZOOM = 0;

    @RequiresApi(api = 29)
    public static int FLAG_EXIT_ZOOM_BY_OTHERS = 0;

    @RequiresApi(api = 29)
    public static int FLAG_UNSUPPORT_ZOOM = 0;
    private static final String TAG = "ColorZoomWindowManagerNative";
    private ColorZoomWindowManager mColorZoomWindowManager;

    private static class ReflectInfo {
        public static RefInt FLAG_CLICKED_FULL_SCREEN_BUTTON;
        public static RefInt FLAG_CLICK_OUTSIDE_ZOOM;
        public static RefInt FLAG_EXIT_ZOOM_BY_OTHERS;
        public static RefInt FLAG_UNSUPPORT_ZOOM;
        public static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) ColorZoomWindowManager.class);

        private ReflectInfo() {
        }
    }

    static {
        try {
            if (VersionUtils.isQ()) {
                FLAG_CLICK_OUTSIDE_ZOOM = ReflectInfo.FLAG_CLICK_OUTSIDE_ZOOM.get(null);
                FLAG_UNSUPPORT_ZOOM = ReflectInfo.FLAG_UNSUPPORT_ZOOM.get(null);
                FLAG_CLICKED_FULL_SCREEN_BUTTON = ReflectInfo.FLAG_CLICKED_FULL_SCREEN_BUTTON.get(null);
                FLAG_EXIT_ZOOM_BY_OTHERS = ReflectInfo.FLAG_EXIT_ZOOM_BY_OTHERS.get(null);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private ColorZoomWindowManagerNative(ColorZoomWindowManager colorZoomWindowManager) {
        this.mColorZoomWindowManager = null;
        this.mColorZoomWindowManager = colorZoomWindowManager;
    }

    @RequiresApi(api = 29)
    public static ColorZoomWindowManagerNative getInstance() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return new ColorZoomWindowManagerNative(ColorZoomWindowManager.getInstance());
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public ColorZoomWindowInfo getCurrentZoomWindowState() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return this.mColorZoomWindowManager.getCurrentZoomWindowState();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
