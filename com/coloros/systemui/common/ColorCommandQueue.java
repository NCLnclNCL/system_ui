package com.coloros.systemui.common;

import android.app.IColorStatusBar;
import android.content.Context;
import android.os.IBinder;
import android.os.Parcel;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.statusbar.common.observer.StatusBarExpandableObserver;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.stackdivider.SplitToggleHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCommandQueue extends CommandQueue {
    private static final String TAG = "ColorCommandQueue";
    private ColorStatusBar mColorStatusBar;
    private Context mContext;
    private DeviceProvisionedController mDeviceProvisionedController;
    private IBinder mRemote;

    public ColorCommandQueue(Context context) {
        super(context);
        this.mRemote = null;
        this.mColorStatusBar = new ColorStatusBar();
        this.mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
        this.mContext = context;
        registerColorStatusBarCallback(this.mColorStatusBar);
    }

    private void registerColorStatusBarCallback(ColorStatusBar colorStatusBar) {
        if (this.mRemote == null) {
            this.mRemote = ServiceManager.getService(SmallApp.SHOW_ICON);
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInterfaceToken("android.app.IStatusBarManager");
        parcelObtain.writeStrongBinder(colorStatusBar.asBinder());
        try {
            this.mRemote.transact(NotificationID.NOTIFICATION_ID_DEVELOPER_MODE, parcelObtain, null, 1);
        } catch (RemoteException unused) {
        } finally {
            parcelObtain.recycle();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class ColorStatusBar extends IColorStatusBar.Stub {
        @Override // android.app.IColorStatusBar
        public void topIsFullscreen(boolean z) throws RemoteException {
        }

        private ColorStatusBar() {
        }

        @Override // android.app.IColorStatusBar
        public void notifyMultiWindowFocusChanged(int i) throws RemoteException {
            SplitToggleHelper.getInstance().notifyMultiWindowFocusChanged(i);
        }

        @Override // android.app.IColorStatusBar
        public void toggleSplitScreen(int i) throws RemoteException {
            SplitToggleHelper.getInstance().toggleSplitScreenMode(i);
        }

        @Override // android.app.IColorStatusBar
        public void setStatusBarFunction(int i, String str) throws RemoteException {
            if (i == 1) {
                try {
                    ((PowerManager) ColorCommandQueue.this.mContext.getSystemService("power")).goToSleep(SystemClock.uptimeMillis());
                } catch (Exception unused) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorCommandQueue.TAG, "doLock error");
                }
            }
        }

        @Override // android.app.IColorStatusBar
        public void updateNavBarVisibility(final int i) throws RemoteException {
            synchronized (ColorCommandQueue.this.mLock) {
                ColorCommandQueue.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.common.-$$Lambda$ColorCommandQueue$ColorStatusBar$RigpnAwdjniTFxWJwNGLegWFBjU
                    @Override // java.lang.Runnable
                    public final void run() {
                        ColorOSNavigationBarManager.getInstance().updateNavBarVisibility(i);
                    }
                });
            }
        }

        @Override // android.app.IColorStatusBar
        public void updateNavBarVisibilityWithPkg(final int i, final String str) throws RemoteException {
            synchronized (ColorCommandQueue.this.mLock) {
                ColorCommandQueue.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.common.-$$Lambda$ColorCommandQueue$ColorStatusBar$3_bviL3oA8uVQqa38NoaWoDMll0
                    @Override // java.lang.Runnable
                    public final void run() {
                        ColorOSNavigationBarManager.getInstance().updateNavBarVisibility(i, str);
                    }
                });
            }
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue
    public boolean panelsEnabled() {
        if (ChildrenModeObserver.getInstance().isChildrenMode() || FeatureOption.isAtoVersion()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "panelsEnabled--isChildrenMode disable");
            return false;
        }
        DeviceProvisionedController deviceProvisionedController = this.mDeviceProvisionedController;
        if (!deviceProvisionedController.isUserSetup(deviceProvisionedController.getCurrentUser())) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "panelsEnabled--isDeviceProvisioned disable");
            return false;
        }
        if (StatusBarExpandableObserver.getInstance().isStatusBarExpandDisableMode()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "panelsEnabled--isStatusBarExpandDisableMode disable");
            return false;
        }
        return super.panelsEnabled();
    }
}
