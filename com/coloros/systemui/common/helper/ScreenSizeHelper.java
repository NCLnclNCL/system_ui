package com.coloros.systemui.common.helper;

import android.content.Context;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.RemoteException;
import android.util.Size;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenSizeHelper {
    private static final int SCREEN_WIDTH_NODE = -1;
    private static final String TAG = "ScreenSizeHelper";
    private static volatile ScreenSizeHelper sInstance;
    private Context mContext;
    private DisplayManager mDisplayManager;
    private Size mScreenSize;
    private int mStableScreenWidth = -1;
    private IWindowManager mIWindowManager = WindowManagerGlobal.getWindowManagerService();

    private ScreenSizeHelper(Context context) {
        this.mContext = context;
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
    }

    public static ScreenSizeHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ScreenSizeHelper.class) {
                if (sInstance == null) {
                    sInstance = new ScreenSizeHelper(context);
                }
            }
        }
        return sInstance;
    }

    public int getStableDisplayWidthSize() {
        DisplayManager displayManager = this.mDisplayManager;
        if (displayManager == null) {
            return -1;
        }
        if (this.mStableScreenWidth == -1) {
            this.mStableScreenWidth = displayManager.getStableDisplaySize().x;
        }
        return this.mStableScreenWidth;
    }

    public int getBaseDisplayWidthSize() {
        try {
            Point point = new Point();
            this.mIWindowManager.getBaseDisplaySize(0, point);
            return point.x;
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
            return -1;
        }
    }

    public int getStableDisplayDensity() {
        try {
            return this.mIWindowManager.getInitialDisplayDensity(0);
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
            return 480;
        }
    }

    public int getBaseDisplayDensity() {
        try {
            return this.mIWindowManager.getBaseDisplayDensity(0);
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
            return 480;
        }
    }

    public int getBaseDisplayHeightSize() {
        try {
            Point point = new Point();
            this.mIWindowManager.getBaseDisplaySize(0, point);
            return point.y;
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
            return -1;
        }
    }

    public void setScreenSize(Size size) {
        this.mScreenSize = size;
    }

    public Size getScreenSize() {
        return this.mScreenSize;
    }
}
