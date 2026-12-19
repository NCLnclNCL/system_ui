package com.color.compat.app;

import android.app.ColorStatusBarManager;
import android.app.StatusBarManager;
import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;
import com.coloros.systemui.notification.smallApp.SmallApp;

/* JADX INFO: loaded from: classes2.dex */
public class ColorStatusBarManagerNative {
    private static final String TAG = "ColorStatusBarManagerNative";

    @RequiresApi(api = 29)
    public static int TOGGLE_SPLIT_SCREEN_FROM_MENU;

    @RequiresApi(api = 29)
    public static int TOGGLE_SPLIT_SCREEN_FROM_NONE;

    @RequiresApi(api = 29)
    public static int TOGGLE_SPLIT_SCREEN_FROM_RECENT;

    @RequiresApi(api = 29)
    public static int TOGGLE_SPLIT_SCREEN_FROM_SERVICE;
    public static Class<?> TYPE = RefClass.load(ColorStatusBarManagerNative.class, (Class<?>) StatusBarManager.class);
    public static RefMethod<Boolean> getTopIsFullscreen;
    public static RefMethod<Boolean> setStatusBarFunction;
    private ColorStatusBarManager mColorStatusBarManager;
    private Object mStatusBarManager;

    static {
        try {
            if (VersionUtils.isQ()) {
                TOGGLE_SPLIT_SCREEN_FROM_NONE = -1;
                TOGGLE_SPLIT_SCREEN_FROM_SERVICE = 1;
                TOGGLE_SPLIT_SCREEN_FROM_MENU = 2;
                TOGGLE_SPLIT_SCREEN_FROM_RECENT = 3;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 27)
    public ColorStatusBarManagerNative(Context context) {
        try {
            if (VersionUtils.isQ()) {
                this.mColorStatusBarManager = new ColorStatusBarManager();
            } else {
                if (VersionUtils.isO_MR1()) {
                    this.mStatusBarManager = context.getSystemService(SmallApp.SHOW_ICON);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public boolean getTopIsFullscreen() {
        try {
            if (this.mColorStatusBarManager != null) {
                if (VersionUtils.isQ()) {
                    return this.mColorStatusBarManager.getTopIsFullscreen();
                }
                if (VersionUtils.isO()) {
                    return getTopIsFullscreen.call(this.mStatusBarManager, new Object[0]).booleanValue();
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return false;
    }

    @RequiresApi(api = 29)
    public void notifyClickTop() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mColorStatusBarManager != null) {
                    this.mColorStatusBarManager.notifyClickTop();
                    return;
                }
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public void toggleSplitScreen(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mColorStatusBarManager != null) {
                    this.mColorStatusBarManager.toggleSplitScreen(i);
                    return;
                }
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 27)
    public boolean setStatusBarFunction(int i) {
        try {
            if (VersionUtils.isQ()) {
                if (this.mColorStatusBarManager != null) {
                    return this.mColorStatusBarManager.setStatusBarFunction(i, (String) null);
                }
            } else if (VersionUtils.isO_MR1()) {
                if (this.mStatusBarManager != null) {
                    return getTopIsFullscreen.call(this.mStatusBarManager, Integer.valueOf(i)).booleanValue();
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return false;
    }
}
