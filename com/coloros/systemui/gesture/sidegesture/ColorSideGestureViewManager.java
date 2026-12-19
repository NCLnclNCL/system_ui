package com.coloros.systemui.gesture.sidegesture;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.RemoteException;
import android.view.Display;
import android.view.WindowManager;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGestureViewManager {
    private Bitmap mAppIcon;
    private Bitmap mBackIcon;
    private SideGestureCallback mCallback;
    private Context mContext;
    private Bitmap mDisableIcon;
    private Display mDisplay;
    private boolean mHasCreated = false;
    private ColorSideGestureNavView mNavLeftView;
    private ColorSideGestureNavView mNavRightView;
    private int mRotation;
    private StatusBar mStatusBar;
    private WindowManager mWindowManager;

    public ColorSideGestureViewManager(Context context, StatusBar statusBar, WindowManager windowManager, Display display, SideGestureCallback sideGestureCallback) {
        this.mContext = context;
        this.mStatusBar = statusBar;
        this.mWindowManager = windowManager;
        this.mDisplay = display;
        this.mCallback = sideGestureCallback;
        this.mRotation = this.mDisplay.getRotation();
        this.mNavLeftView = new ColorSideGestureNavView(this.mContext, 0, this.mRotation, this.mCallback);
        this.mNavRightView = new ColorSideGestureNavView(this.mContext, 1, this.mRotation, this.mCallback);
    }

    public void createView() {
        if (!this.mHasCreated) {
            if (this.mNavLeftView == null) {
                this.mNavLeftView = new ColorSideGestureNavView(this.mContext, 0, this.mRotation, this.mCallback);
            }
            this.mNavLeftView.setVisibility(8);
            this.mNavLeftView.onConfigChanged(this.mRotation);
            this.mWindowManager.addView(this.mNavLeftView, getSideViewLayoutParams(0));
            if (this.mNavRightView == null) {
                this.mNavRightView = new ColorSideGestureNavView(this.mContext, 1, this.mRotation, this.mCallback);
            }
            this.mNavRightView.setVisibility(8);
            this.mNavRightView.onConfigChanged(this.mRotation);
            this.mWindowManager.addView(this.mNavRightView, getSideViewLayoutParams(1));
        }
        createIcon();
        this.mHasCreated = true;
    }

    public void destroyView() {
        if (this.mHasCreated) {
            this.mWindowManager.removeView(this.mNavLeftView);
            this.mWindowManager.removeView(this.mNavRightView);
        }
        recycleIcon();
        this.mHasCreated = false;
    }

    public void onGetAppIcon(Bitmap bitmap) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureViewManager icon : " + bitmap);
        if (bitmap == null) {
            this.mAppIcon = this.mDisableIcon;
            this.mNavLeftView.setAppIcon(this.mAppIcon);
            this.mNavRightView.setAppIcon(this.mAppIcon);
        } else {
            Bitmap bitmap2 = this.mAppIcon;
            if (bitmap2 != this.mDisableIcon) {
                recycleBitmap(bitmap2);
            }
            this.mAppIcon = adjustBitmap(bitmap);
            this.mNavLeftView.setAppIcon(this.mAppIcon);
            this.mNavRightView.setAppIcon(this.mAppIcon);
        }
    }

    public void onConfigChanged() {
        this.mRotation = this.mDisplay.getRotation();
        this.mWindowManager.updateViewLayout(this.mNavLeftView, getSideViewLayoutParams(0));
        this.mWindowManager.updateViewLayout(this.mNavRightView, getSideViewLayoutParams(1));
        this.mNavLeftView.onConfigChanged(this.mRotation);
        this.mNavRightView.onConfigChanged(this.mRotation);
    }

    public void onSwipeFailed() {
        this.mNavLeftView.resetState();
        this.mNavRightView.resetState();
    }

    public boolean isExitAnimFinished(int i) {
        return (i == 0 ? this.mNavLeftView : this.mNavRightView).isExitAnimFinished();
    }

    public void onUpdateGestureView(GesturePointContainer gesturePointContainer) {
        if (gesturePointContainer.getSide() == 0) {
            this.mNavLeftView.onUpdateGestureView(gesturePointContainer);
        } else if (gesturePointContainer.getSide() == 1) {
            this.mNavRightView.onUpdateGestureView(gesturePointContainer);
        }
    }

    public void onGestureFinished(GesturePointContainer gesturePointContainer) {
        if (gesturePointContainer.getSide() == 0) {
            this.mNavLeftView.onGestureFinished(gesturePointContainer);
        } else if (gesturePointContainer.getSide() == 1) {
            this.mNavRightView.onGestureFinished(gesturePointContainer);
        }
    }

    public void onDownEvent(int i, boolean z) {
        if (i == 0) {
            this.mNavLeftView.onDownEvent();
        } else if (i == 1) {
            this.mNavRightView.onDownEvent();
        }
        if (z) {
            this.mAppIcon = this.mDisableIcon;
            this.mNavLeftView.setAppIcon(this.mAppIcon);
            this.mNavRightView.setAppIcon(this.mAppIcon);
        } else {
            try {
                if (((OverviewProxyService) Dependency.get(OverviewProxyService.class)).getProxy() != null) {
                    ((OverviewProxyService) Dependency.get(OverviewProxyService.class)).getProxy().getPreAppIcon();
                }
                LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureViewManager getNextAppIcon");
            } catch (RemoteException unused) {
            }
        }
    }

    public void onUpEvent(int i) {
        if (i == 0) {
            this.mNavLeftView.onUpEvent();
        } else if (i == 1) {
            this.mNavRightView.onUpEvent();
        }
    }

    public boolean isDisableIcon() {
        return this.mAppIcon == this.mDisableIcon;
    }

    private WindowManager.LayoutParams getSideViewLayoutParams(int i) {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.type = 2027;
        layoutParams.format = 1;
        layoutParams.flags = 25167672;
        if (i == 0) {
            layoutParams.setTitle("ColorSideGestureLeft");
            layoutParams.height = ColorSideGestureConfiguration.getWindowHeight(this.mRotation);
            layoutParams.width = ColorSideGestureConfiguration.getWindowWidth();
            layoutParams.gravity = 51;
            layoutParams.x = 0;
            layoutParams.y = ColorSideGestureConfiguration.getScreenHeight(this.mRotation) - ColorSideGestureConfiguration.getWindowHeight(this.mRotation);
        } else if (i == 1) {
            layoutParams.setTitle("ColorSideGestureRight");
            layoutParams.height = ColorSideGestureConfiguration.getWindowHeight(this.mRotation);
            layoutParams.width = ColorSideGestureConfiguration.getWindowWidth();
            layoutParams.gravity = 51;
            layoutParams.x = ColorSideGestureConfiguration.getScreenWidth(this.mRotation) - ColorSideGestureConfiguration.getWindowWidth();
            layoutParams.y = ColorSideGestureConfiguration.getScreenHeight(this.mRotation) - ColorSideGestureConfiguration.getWindowHeight(this.mRotation);
        }
        return layoutParams;
    }

    private void createIcon() {
        recycleBitmap(this.mBackIcon);
        this.mBackIcon = BitmapFactory.decodeResource(this.mContext.getResources(), R.drawable.navbar_side_gesture_back);
        this.mNavLeftView.setBackIcon(this.mBackIcon);
        this.mNavRightView.setBackIcon(this.mBackIcon);
        recycleBitmap(this.mDisableIcon);
        this.mDisableIcon = BitmapFactory.decodeResource(this.mContext.getResources(), R.drawable.navbar_side_gesture_disable);
        this.mNavLeftView.setDisableIcon(this.mDisableIcon);
        this.mNavRightView.setDisableIcon(this.mDisableIcon);
    }

    private void recycleIcon() {
        recycleBitmap(this.mBackIcon);
        recycleBitmap(this.mDisableIcon);
        recycleBitmap(this.mAppIcon);
    }

    private void recycleBitmap(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        bitmap.recycle();
    }

    private Bitmap adjustBitmap(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float iconSize = ColorSideGestureConfiguration.getIconSize() / width;
        float iconSize2 = ColorSideGestureConfiguration.getIconSize() / height;
        Matrix matrix = new Matrix();
        matrix.postScale(iconSize, iconSize2);
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
    }
}
