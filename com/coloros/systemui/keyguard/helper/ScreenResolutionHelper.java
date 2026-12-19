package com.coloros.systemui.keyguard.helper;

import android.content.Context;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.RemoteException;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenResolutionHelper {
    private static final int SCREEN_SIZE_NONE = -1;
    private static final String TAG = "ScreenResolutionHelper";
    private static volatile ScreenResolutionHelper sInstance;
    private Context mContext;
    private DisplayManager mDisplayManager;
    private int mStableScreenWidth = -1;
    private int mStableScreenHeight = -1;
    private int mBaseScreenWidth = -1;
    private int mBaseScreenHeight = -1;
    private IWindowManager mIWindowManager = WindowManagerGlobal.getWindowManagerService();

    private ScreenResolutionHelper(Context context) {
        this.mContext = context;
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
    }

    public static ScreenResolutionHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ScreenResolutionHelper.class) {
                if (sInstance == null) {
                    sInstance = new ScreenResolutionHelper(context);
                }
            }
        }
        return sInstance;
    }

    private void updateStableDisplaySize() {
        DisplayManager displayManager = this.mDisplayManager;
        if (displayManager == null) {
            return;
        }
        Point stableDisplaySize = displayManager.getStableDisplaySize();
        this.mStableScreenWidth = stableDisplaySize.x;
        this.mStableScreenHeight = stableDisplaySize.y;
    }

    public void updateBaseDisplaySize() {
        if (this.mIWindowManager == null) {
            return;
        }
        Point point = new Point(-1, -1);
        try {
            this.mIWindowManager.getBaseDisplaySize(0, point);
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
        }
        this.mBaseScreenWidth = point.x;
        this.mBaseScreenHeight = point.y;
    }

    public int getBaseDisplayWidth() {
        if (this.mBaseScreenWidth == -1) {
            updateBaseDisplaySize();
        }
        return this.mBaseScreenWidth;
    }

    public int getBaseDisplayHeight() {
        if (this.mBaseScreenHeight == -1) {
            updateBaseDisplaySize();
        }
        return this.mBaseScreenHeight;
    }

    public int getStableDisplayWidth() {
        if (this.mStableScreenWidth == -1) {
            updateStableDisplaySize();
        }
        return this.mStableScreenWidth;
    }

    public int getStableDisplayHeight() {
        if (this.mStableScreenHeight == -1) {
            updateStableDisplaySize();
        }
        return this.mStableScreenHeight;
    }

    public float getDisplayChangeProportion() {
        if (this.mBaseScreenWidth == -1) {
            updateBaseDisplaySize();
        }
        if (this.mStableScreenWidth == -1) {
            updateStableDisplaySize();
        }
        return this.mBaseScreenWidth / this.mStableScreenWidth;
    }
}
