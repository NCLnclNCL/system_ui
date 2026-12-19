package com.coloros.systemui.edgepanel;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.NoSuchElementException;

/* JADX INFO: loaded from: classes2.dex */
public class EdgePanelHelper implements IEdgePanelHelper, Dumpable {
    private static final String ACTION_EDGE_PANEL_SERVICE = "oppo.intent.action.EDGE_PANEL_SERVICE";
    private static final String CLASS_EDGE_PANEL_SERVICE = "com.coloros.edgepanel.service.EdgePanelService";
    private static final int DELAY_DEFERRED = 2000;
    private static final int DELAY_SWITCH_ON = 1000;
    private static final String INITILIZATION_SIDEBAR_METADATA = "initialization";
    private static final int MAX_REBIND_COUNT = 30;
    private static final String PACKAGE_EDGE_PANEL_SERVICE_FLOAT = "com.coloros.floatassistant";
    private static final String PACKAGE_EDGE_PANEL_SERVICE_SIDEBAR = "com.coloros.smartsidebar";
    private static final String SEPARATE_SIDEBAR_METADATA = "versionAlias";
    private static final String TAG = "EdgePanelHelper";
    private final ComponentName mCn;
    private int mConnectionBackoffAttempts;
    private final Context mContext;
    private IEdgePanelCallback mEdgePanelCallBackProxy;
    private final Handler mHandler;
    private int mRebindCount;
    private final HandlerThread mThread;
    private final Runnable mBindService = new Runnable() { // from class: com.coloros.systemui.edgepanel.-$$Lambda$EdgePanelHelper$H3dtntYcPe24a8VNlWgOI4T3950
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.bindService();
        }
    };
    private final DeviceProvisionedController mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
    private final IBinder.DeathRecipient mEdgePanelDeathRcpt = new IBinder.DeathRecipient() { // from class: com.coloros.systemui.edgepanel.-$$Lambda$EdgePanelHelper$KRjGZIR2DY8KN_lJabsqu2FG8bE
        @Override // android.os.IBinder.DeathRecipient
        public final void binderDied() {
            this.f$0.rebindService();
        }
    };
    private final ServiceConnection mEdgePanelConnection = new ServiceConnection() { // from class: com.coloros.systemui.edgepanel.EdgePanelHelper.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onServiceConnected()");
            EdgePanelHelper.this.mEdgePanelCallBackProxy = IEdgePanelCallback.Stub.asInterface(iBinder);
            try {
                iBinder.linkToDeath(EdgePanelHelper.this.mEdgePanelDeathRcpt, 0);
            } catch (RemoteException e) {
                LogUtil.trace(LogUtil.TAG_EP, EdgePanelHelper.TAG, "Lost connection to launcher service " + e.getMessage(), e);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onServiceDisconnected() componentName = " + componentName);
            EdgePanelHelper.this.rebindService();
        }

        @Override // android.content.ServiceConnection
        public void onBindingDied(ComponentName componentName) {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onBindingDied() componentName = " + componentName);
            EdgePanelHelper.this.rebindService();
        }

        @Override // android.content.ServiceConnection
        public void onNullBinding(ComponentName componentName) {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onNullBinding() componentName = " + componentName);
            EdgePanelHelper.this.rebindService();
        }
    };
    private final DeviceProvisionedController.DeviceProvisionedListener mDeviceProvisionedCallback = new DeviceProvisionedController.DeviceProvisionedListener() { // from class: com.coloros.systemui.edgepanel.EdgePanelHelper.2
        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSetupChanged() {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onUserSetupChanged() current userId = " + ActivityManager.getCurrentUser());
            if (EdgePanelHelper.this.mDeviceProvisionedController.isCurrentUserSetup()) {
                LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onUserSetupChanged() user has setup and execute bind service");
                EdgePanelHelper.this.mHandler.postDelayed(EdgePanelHelper.this.mBindService, 1000L);
            }
        }
    };
    private final IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.edgepanel.EdgePanelHelper.3
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onUserSwitched()");
        }

        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onUnlocked() {
            LogUtil.normal(LogUtil.TAG_EP, EdgePanelHelper.TAG, "onUnlocked() user switch complete and execute bind service");
            EdgePanelHelper.this.mConnectionBackoffAttempts = 0;
            EdgePanelHelper.this.bindService();
        }
    };
    private final Intent mIntent = new Intent(ACTION_EDGE_PANEL_SERVICE);

    public EdgePanelHelper(Context context) {
        this.mContext = context;
        this.mCn = new ComponentName(isNewSideBarPackage() ? PACKAGE_EDGE_PANEL_SERVICE_SIDEBAR : PACKAGE_EDGE_PANEL_SERVICE_FLOAT, CLASS_EDGE_PANEL_SERVICE);
        this.mIntent.setComponent(this.mCn);
        if (!isNewSideBarPackage()) {
            LogUtil.normal(LogUtil.TAG_EP, TAG, "Check if FloatAssist need to enabled");
            enableFloatAssistApp();
        }
        this.mThread = new HandlerThread(TAG, 10);
        this.mThread.start();
        this.mHandler = new Handler(this.mThread.getLooper());
    }

    @Override // com.coloros.systemui.edgepanel.IEdgePanelHelper
    public void switchOn() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "switchOn()");
        this.mDeviceProvisionedController.addCallback(this.mDeviceProvisionedCallback);
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        this.mRebindCount = 0;
        this.mHandler.removeCallbacksAndMessages(null);
        this.mHandler.postDelayed(this.mBindService, 1000L);
    }

    @Override // com.coloros.systemui.edgepanel.IEdgePanelHelper
    public void switchOff() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "switchOff()");
        unbindService();
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
        this.mDeviceProvisionedController.removeCallback(this.mDeviceProvisionedCallback);
        this.mHandler.removeCallbacksAndMessages(null);
    }

    @Override // com.coloros.systemui.edgepanel.IEdgePanelHelper
    public void onDockedStackExistsChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "onDockedStackExistsChanged: exists = " + z);
        IEdgePanelCallback iEdgePanelCallback = this.mEdgePanelCallBackProxy;
        if (iEdgePanelCallback != null) {
            try {
                iEdgePanelCallback.onDockedStackExistsChanged(z);
            } catch (RemoteException e) {
                LogUtil.trace(LogUtil.TAG_EP, TAG, "onDockedStackExistsChanged floatAssist error : e = " + e.getMessage(), e);
            }
        }
    }

    @Override // com.coloros.systemui.edgepanel.IEdgePanelHelper
    public void onMinimize(boolean z) {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "onMinimize: anim = " + z);
        IEdgePanelCallback iEdgePanelCallback = this.mEdgePanelCallBackProxy;
        if (iEdgePanelCallback != null) {
            try {
                iEdgePanelCallback.onMinimize(z);
            } catch (RemoteException e) {
                LogUtil.trace(LogUtil.TAG_EP, TAG, "onMinimize floatAssist error : e = " + e.getMessage(), e);
            }
        }
    }

    private void enableFloatAssistApp() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "Start Check FloatAssist");
        PackageManager packageManager = this.mContext.getPackageManager();
        try {
            if (packageManager.getApplicationEnabledSetting(PACKAGE_EDGE_PANEL_SERVICE_FLOAT) == 1) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_EP, TAG, "Enable FloatAssist");
            packageManager.setApplicationEnabledSetting(PACKAGE_EDGE_PANEL_SERVICE_FLOAT, 1, 0);
        } catch (IllegalArgumentException e) {
            LogUtil.trace(LogUtil.TAG_EP, TAG, "Enable floatAssist error : e = " + e.getMessage(), e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bindService() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "bindService");
        unbindService();
        if (!this.mDeviceProvisionedController.isCurrentUserSetup()) {
            LogUtil.normal(LogUtil.TAG_EP, TAG, "Cannot attempt to connection, is setup " + this.mDeviceProvisionedController.isCurrentUserSetup());
            return;
        }
        this.mHandler.removeCallbacks(this.mBindService);
        boolean zBindServiceAsUser = false;
        try {
            if (this.mContext != null && MultiUserContentHelper.isCurrentUserUnlocked(this.mContext)) {
                int currentUser = ActivityManager.getCurrentUser();
                UserHandle userHandle = new UserHandle(currentUser);
                LogUtil.normal(LogUtil.TAG_EP, TAG, "bindService() userId = " + currentUser + "; userHandle = " + userHandle);
                zBindServiceAsUser = this.mContext.bindServiceAsUser(this.mIntent, this.mEdgePanelConnection, 1, userHandle);
            }
            LogUtil.normal(LogUtil.TAG_EP, TAG, "bindService() bound = " + zBindServiceAsUser);
        } catch (SecurityException e) {
            LogUtil.trace(LogUtil.TAG_EP, TAG, "bindService() Unable to bind because of security error " + e.getMessage(), e);
        }
        if (zBindServiceAsUser) {
            return;
        }
        this.mConnectionBackoffAttempts++;
        int i = this.mConnectionBackoffAttempts * 2000;
        this.mHandler.postDelayed(this.mBindService, i);
        LogUtil.normal(LogUtil.TAG_EP, TAG, "Failed to connect on attempt " + this.mConnectionBackoffAttempts + " will try again in " + i + "ms");
    }

    private void unbindService() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "unbindService");
        IEdgePanelCallback iEdgePanelCallback = this.mEdgePanelCallBackProxy;
        if (iEdgePanelCallback != null) {
            try {
                iEdgePanelCallback.asBinder().unlinkToDeath(this.mEdgePanelDeathRcpt, 0);
            } catch (NoSuchElementException e) {
                LogUtil.trace(LogUtil.TAG_EP, TAG, "unbindService: e = " + e.getMessage(), e);
            }
            Context context = this.mContext;
            if (context != null) {
                try {
                    context.unbindService(this.mEdgePanelConnection);
                } catch (Throwable th) {
                    LogUtil.trace(LogUtil.TAG_EP, TAG, "Service is killed or unbind." + th.getMessage(), th);
                }
            }
            this.mEdgePanelCallBackProxy = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebindService() {
        this.mRebindCount++;
        LogUtil.normal(LogUtil.TAG_EP, TAG, "rebindService: mRebindCount = " + this.mRebindCount);
        if (this.mRebindCount >= 30) {
            LogUtil.normal(LogUtil.TAG_EP, TAG, "rebindService: mRebindCount beyond upper limit 30");
        } else {
            if (this.mHandler.hasCallbacks(this.mBindService)) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_EP, TAG, "rebindService: post connection runnable after 2000ms");
            this.mHandler.postDelayed(this.mBindService, 2000L);
        }
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("EdgePanelHelper state:");
        printWriter.print("  mConnectionBackoffAttempts=");
        printWriter.println(this.mConnectionBackoffAttempts);
        printWriter.print("  isCurrentUserSetup=");
        printWriter.println(this.mDeviceProvisionedController.isCurrentUserSetup());
        printWriter.print("  isConnected=");
        printWriter.println(this.mEdgePanelCallBackProxy != null);
        printWriter.print("  mEdgePanelIntent=");
        printWriter.println(this.mIntent);
    }

    private boolean isNewSideBarPackage() {
        Bundle bundle;
        try {
            boolean zIsPackageExist = AppInfoUtil.isPackageExist(this.mContext, PACKAGE_EDGE_PANEL_SERVICE_SIDEBAR);
            boolean zEquals = (!zIsPackageExist || (bundle = this.mContext.getPackageManager().getApplicationInfo(PACKAGE_EDGE_PANEL_SERVICE_SIDEBAR, 128).metaData) == null) ? false : INITILIZATION_SIDEBAR_METADATA.equals(bundle.getString(SEPARATE_SIDEBAR_METADATA));
            LogUtil.normal(LogUtil.TAG_EP, TAG, "isNewPackageInstalled = " + zIsPackageExist + ", hasSeparateMetaData = " + zEquals);
            return zIsPackageExist && zEquals;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_EP, TAG, "Get application info error " + e.getMessage(), e);
            return false;
        }
    }
}
