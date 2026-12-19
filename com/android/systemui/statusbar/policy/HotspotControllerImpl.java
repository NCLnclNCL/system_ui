package com.android.systemui.statusbar.policy;

import android.app.ActivityManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.UserManager;
import android.util.Log;
import com.android.systemui.Dependency;
import com.coloros.common.util.LogUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class HotspotControllerImpl implements HotspotController, WifiManager.SoftApCallback {
    private final ArrayList<HotspotController.Callback> mCallbacks = new ArrayList<>();
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private int mHotspotState;
    private final Handler mMainHandler;
    private int mNumConnectedDevices;
    private boolean mWaitingForTerminalState;
    private final WifiManager mWifiManager;
    private static final String TAG = "HotspotController";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    private static String stateToString(int i) {
        switch (i) {
            case 10:
                return "DISABLING";
            case 11:
                return "DISABLED";
            case 12:
                return "ENABLING";
            case 13:
                return "ENABLED";
            case 14:
                return "FAILED";
            default:
                return null;
        }
    }

    public void onNumClientsChanged(int i) {
    }

    @Inject
    public HotspotControllerImpl(Context context, @Named(Dependency.MAIN_HANDLER_NAME) Handler handler) {
        this.mContext = context;
        this.mConnectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        this.mWifiManager = (WifiManager) context.getSystemService("wifi");
        this.mMainHandler = handler;
    }

    @Override // com.android.systemui.statusbar.policy.HotspotController
    public boolean isHotspotSupported() {
        return this.mConnectivityManager.isTetheringSupported() && this.mConnectivityManager.getTetherableWifiRegexs().length != 0 && UserManager.get(this.mContext).isUserAdmin(ActivityManager.getCurrentUser());
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("HotspotController state:");
        printWriter.print("  mHotspotState=");
        printWriter.println(stateToString(this.mHotspotState));
        printWriter.print("  mNumConnectedDevices=");
        printWriter.println(this.mNumConnectedDevices);
        printWriter.print("  mWaitingForTerminalState=");
        printWriter.println(this.mWaitingForTerminalState);
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(final HotspotController.Callback callback) {
        synchronized (this.mCallbacks) {
            if (callback != null) {
                if (!this.mCallbacks.contains(callback)) {
                    if (DEBUG) {
                        Log.d(TAG, "addCallback " + callback);
                    }
                    this.mCallbacks.add(callback);
                    if (this.mWifiManager != null) {
                        if (this.mCallbacks.size() == 1) {
                            this.mWifiManager.registerSoftApCallback(this, this.mMainHandler);
                        } else {
                            this.mMainHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$HotspotControllerImpl$C17PPPxxCR-pTmr2izVaDhyC9AQ
                                @Override // java.lang.Runnable
                                public final void run() {
                                    this.f$0.lambda$addCallback$0$HotspotControllerImpl(callback);
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    public /* synthetic */ void lambda$addCallback$0$HotspotControllerImpl(HotspotController.Callback callback) {
        callback.onHotspotChanged(isHotspotEnabled(), this.mNumConnectedDevices);
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(HotspotController.Callback callback) {
        if (callback == null) {
            return;
        }
        if (DEBUG) {
            Log.d(TAG, "removeCallback " + callback);
        }
        synchronized (this.mCallbacks) {
            this.mCallbacks.remove(callback);
            if (this.mCallbacks.isEmpty() && this.mWifiManager != null) {
                this.mWifiManager.unregisterSoftApCallback(this);
            }
        }
    }

    @Override // com.android.systemui.statusbar.policy.HotspotController
    public boolean isHotspotEnabled() {
        return this.mHotspotState == 13;
    }

    @Override // com.android.systemui.statusbar.policy.HotspotController
    public boolean isHotspotTransient() {
        return this.mWaitingForTerminalState || this.mHotspotState == 12;
    }

    @Override // com.android.systemui.statusbar.policy.HotspotController
    public void setHotspotEnabled(boolean z) {
        if (this.mWaitingForTerminalState) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Ignoring setHotspotEnabled; waiting for terminal state.");
            return;
        }
        if (z) {
            if (isHotspotEnabled()) {
                maybeResetSoftApState();
                fireHotspotChangedCallback();
                return;
            } else {
                this.mWaitingForTerminalState = true;
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Starting tethering");
                this.mConnectivityManager.startTethering(0, false, new ConnectivityManager.OnStartTetheringCallback() { // from class: com.android.systemui.statusbar.policy.HotspotControllerImpl.1
                    public void onTetheringFailed() {
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, HotspotControllerImpl.TAG, "onTetheringFailed");
                        HotspotControllerImpl.this.maybeResetSoftApState();
                        HotspotControllerImpl.this.fireHotspotChangedCallback();
                    }
                });
                return;
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Stopping tethering");
        this.mConnectivityManager.stopTethering(0);
    }

    @Override // com.android.systemui.statusbar.policy.HotspotController
    public int getNumConnectedDevices() {
        return this.mNumConnectedDevices;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fireHotspotChangedCallback() {
        synchronized (this.mCallbacks) {
            Iterator<HotspotController.Callback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onHotspotChanged(isHotspotEnabled(), this.mNumConnectedDevices);
            }
        }
    }

    public void onStateChanged(int i, int i2) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "HotSpot state = " + i);
        this.mHotspotState = i;
        maybeResetSoftApState();
        if (!isHotspotEnabled()) {
            this.mNumConnectedDevices = 0;
        }
        fireHotspotChangedCallback();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maybeResetSoftApState() {
        if (this.mWaitingForTerminalState) {
            int i = this.mHotspotState;
            if (i != 11 && i != 13) {
                if (i != 14) {
                    return;
                } else {
                    this.mConnectivityManager.stopTethering(0);
                }
            }
            this.mWaitingForTerminalState = false;
        }
    }

    public void onStaConnected(String str, int i) {
        this.mNumConnectedDevices = i;
        fireHotspotChangedCallback();
    }

    public void onStaDisconnected(String str, int i) {
        this.mNumConnectedDevices = i;
        fireHotspotChangedCallback();
    }

    public void onStaConnected(int i, int i2) {
        this.mNumConnectedDevices = i2;
        fireHotspotChangedCallback();
    }

    @Override // com.coloros.systemui.qs.IColorBaseHotspotController
    public void setHotspotState(int i) {
        this.mHotspotState = i;
        fireHotspotChangedCallback();
    }
}
