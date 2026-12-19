package com.android.systemui.recents;

import android.app.ActivityTaskManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.Region;
import android.hardware.input.InputManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.accessibility.AccessibilityManager;
import androidx.core.view.InputDeviceCompat;
import com.android.internal.policy.ScreenDecorationsUtils;
import com.android.systemui.Dumpable;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.recents.IOverviewProxy;
import com.android.systemui.shared.recents.ISystemUiProxy;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.android.systemui.statusbar.phone.NavigationModeController;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarWindowCallback;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import com.android.systemui.statusbar.policy.CallbackController;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.navbar.observer.VirtualKeyCombinationTypeObserver;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class OverviewProxyService implements CallbackController<OverviewProxyListener>, NavigationModeController.ModeChangedListener, Dumpable {
    private static final String ACTION_QUICKSTEP = "android.intent.action.QUICKSTEP_SERVICE";
    private static final long BACKOFF_MILLIS = 1000;
    private static final long DEFERRED_CALLBACK_MILLIS = 5000;
    private static final long MAX_BACKOFF_MILLIS = 600000;
    public static final String TAG_OPS = "OverviewProxyService";
    private Region mActiveNavBarRegion;
    private boolean mBound;
    private int mConnectionBackoffAttempts;
    private final Context mContext;
    private final DeviceProvisionedController mDeviceProvisionedController;
    private final Handler mHandler;
    private boolean mIsEnabled;
    private float mNavBarButtonAlpha;
    private final NavigationBarController mNavBarController;
    private int mNavBarMode;
    private IOverviewProxy mOverviewProxy;
    private final Intent mQuickStepIntent;
    private final ComponentName mRecentsComponentName;
    private MotionEvent mStatusBarGestureDownEvent;
    private final StatusBarWindowController mStatusBarWinController;
    private boolean mSupportsRoundedCornersOnWindows;
    private int mSysUiStateFlags;
    private float mWindowCornerRadius;
    private final Runnable mConnectionRunnable = new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$2FrwSEVJnaHX9GGsAnD2I96htxU
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.internalConnectToCurrentUser();
        }
    };
    private final List<OverviewProxyListener> mConnectionCallbacks = new ArrayList();
    private int mCurrentBoundedUserId = -1;
    private ISystemUiProxy mSysUiProxy = new AnonymousClass1();
    private final Runnable mDeferredConnectionCallback = new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$53s1j2vSUNo_EjM7u2nSTJl32gM
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$OverviewProxyService();
        }
    };
    private final BroadcastReceiver mLauncherStateChangedReceiver = new BroadcastReceiver() { // from class: com.android.systemui.recents.OverviewProxyService.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            OverviewProxyService.this.updateEnabledState();
            OverviewProxyService.this.startConnectionToCurrentUser();
        }
    };
    private final ServiceConnection mOverviewServiceConnection = new ServiceConnection() { // from class: com.android.systemui.recents.OverviewProxyService.3
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            OverviewProxyService.this.mConnectionBackoffAttempts = 0;
            OverviewProxyService.this.mHandler.removeCallbacks(OverviewProxyService.this.mDeferredConnectionCallback);
            try {
                iBinder.linkToDeath(OverviewProxyService.this.mOverviewServiceDeathRcpt, 0);
                OverviewProxyService overviewProxyService = OverviewProxyService.this;
                overviewProxyService.mCurrentBoundedUserId = overviewProxyService.mDeviceProvisionedController.getCurrentUser();
                OverviewProxyService.this.mOverviewProxy = IOverviewProxy.Stub.asInterface(iBinder);
                Bundle bundle = new Bundle();
                bundle.putBinder(QuickStepContract.KEY_EXTRA_SYSUI_PROXY, OverviewProxyService.this.mSysUiProxy.asBinder());
                bundle.putFloat(QuickStepContract.KEY_EXTRA_WINDOW_CORNER_RADIUS, OverviewProxyService.this.mWindowCornerRadius);
                bundle.putBoolean(QuickStepContract.KEY_EXTRA_SUPPORTS_WINDOW_CORNERS, OverviewProxyService.this.mSupportsRoundedCornersOnWindows);
                try {
                    OverviewProxyService.this.mOverviewProxy.onInitialize(bundle);
                } catch (RemoteException e) {
                    OverviewProxyService.this.mCurrentBoundedUserId = -1;
                    Log.e(OverviewProxyService.TAG_OPS, "Failed to call onInitialize()", e);
                }
                OverviewProxyService.this.dispatchNavButtonBounds();
                OverviewProxyService.this.updateSystemUiStateFlags();
                OverviewProxyService.this.notifyConnectionChanged();
            } catch (RemoteException e2) {
                Log.e(OverviewProxyService.TAG_OPS, "Lost connection to launcher service", e2);
                OverviewProxyService.this.disconnectFromLauncherService();
                OverviewProxyService.this.retryConnectionWithBackoff();
            }
        }

        @Override // android.content.ServiceConnection
        public void onNullBinding(ComponentName componentName) {
            Log.w(OverviewProxyService.TAG_OPS, "Null binding of '" + componentName + "', try reconnecting");
            OverviewProxyService.this.mCurrentBoundedUserId = -1;
            OverviewProxyService.this.retryConnectionWithBackoff();
        }

        @Override // android.content.ServiceConnection
        public void onBindingDied(ComponentName componentName) {
            Log.w(OverviewProxyService.TAG_OPS, "Binding died of '" + componentName + "', try reconnecting");
            OverviewProxyService.this.mCurrentBoundedUserId = -1;
            OverviewProxyService.this.retryConnectionWithBackoff();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            OverviewProxyService.this.mCurrentBoundedUserId = -1;
        }
    };
    private final DeviceProvisionedController.DeviceProvisionedListener mDeviceProvisionedCallback = new DeviceProvisionedController.DeviceProvisionedListener() { // from class: com.android.systemui.recents.OverviewProxyService.4
        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSetupChanged() {
            Log.d(OverviewProxyService.TAG_OPS, "onUserSetupChanged: isCurrentUserSetup = " + OverviewProxyService.this.mDeviceProvisionedController.isCurrentUserSetup());
            if (OverviewProxyService.this.mDeviceProvisionedController.isCurrentUserSetup()) {
                OverviewProxyService.this.internalConnectToCurrentUser();
            }
        }

        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSwitched() {
            Log.d(OverviewProxyService.TAG_OPS, "onUserSwitched");
            OverviewProxyService.this.mConnectionBackoffAttempts = 0;
            OverviewProxyService.this.internalConnectToCurrentUser();
        }
    };
    private final StatusBarWindowCallback mStatusBarWindowCallback = new StatusBarWindowCallback() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$b7uhSpdl46tRQQQT8ZW7Bieyg6A
        @Override // com.android.systemui.statusbar.phone.StatusBarWindowCallback
        public final void onStateChanged(boolean z, boolean z2, boolean z3) {
            this.f$0.onStatusBarStateChanged(z, z2, z3);
        }
    };
    private final IBinder.DeathRecipient mOverviewServiceDeathRcpt = new IBinder.DeathRecipient() { // from class: com.android.systemui.recents.-$$Lambda$FF1twVzMKp_FAsQO2IsbqUbCb-s
        @Override // android.os.IBinder.DeathRecipient
        public final void binderDied() {
            this.f$0.cleanupAfterDeath();
        }
    };

    public interface OverviewProxyListener {
        default void notifyInjectAllEvent(MotionEvent motionEvent, MotionEvent motionEvent2, List<MotionEvent> list) {
        }

        default void notifyInjectEvent(MotionEvent motionEvent, MotionEvent motionEvent2) {
        }

        default void notifyKeyEvent(int i) {
        }

        default void onAssistantGestureCompletion(float f) {
        }

        default void onAssistantProgress(float f) {
        }

        default void onConnectionChanged(boolean z) {
        }

        default void onGetAppIcon(Bitmap bitmap) {
        }

        default void onNavBarButtonAlphaChanged(float f, boolean z) {
        }

        default void onOverviewShown(boolean z) {
        }

        default void onQuickScrubStarted() {
        }

        default void onQuickStepStarted() {
        }

        default void onSystemUiStateChanged(int i) {
        }

        default void startAssistant(Bundle bundle) {
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.recents.OverviewProxyService$1, reason: invalid class name */
    class AnonymousClass1 extends ISystemUiProxy.Stub {
        AnonymousClass1() {
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void startScreenPinning(final int i) {
            if (verifyCaller("startScreenPinning")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$gf7wUE1qIRz6uZ2klN6hqV9xFfM
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$startScreenPinning$0$OverviewProxyService$1(i);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$startScreenPinning$0$OverviewProxyService$1(int i) {
            StatusBar statusBar = (StatusBar) SysUiServiceProvider.getComponent(OverviewProxyService.this.mContext, StatusBar.class);
            if (statusBar != null) {
                statusBar.showScreenPinningRequest(i, false);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void stopScreenPinning() {
            if (verifyCaller("stopScreenPinning")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$WjFAUijOf0iWbjyxz5nDkhLz-xA
                        @Override // java.lang.Runnable
                        public final void run() {
                            OverviewProxyService.AnonymousClass1.lambda$stopScreenPinning$1();
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        static /* synthetic */ void lambda$stopScreenPinning$1() {
            try {
                ActivityTaskManager.getService().stopSystemLockTaskMode();
            } catch (RemoteException unused) {
                Log.e(OverviewProxyService.TAG_OPS, "Failed to stop screen pinning");
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onStatusBarMotionEvent(final MotionEvent motionEvent) {
            if (verifyCaller("onStatusBarMotionEvent")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$2LCvhYvor9KUdkD8Lozm_8CbJlE
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onStatusBarMotionEvent$2$OverviewProxyService$1(motionEvent);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$onStatusBarMotionEvent$2$OverviewProxyService$1(MotionEvent motionEvent) {
            StatusBar statusBar = (StatusBar) SysUiServiceProvider.getComponent(OverviewProxyService.this.mContext, StatusBar.class);
            if (statusBar != null) {
                statusBar.dispatchNotificationsPanelTouchEvent(motionEvent);
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    OverviewProxyService.this.mStatusBarGestureDownEvent = MotionEvent.obtain(motionEvent);
                }
                if (actionMasked == 1 || actionMasked == 3) {
                    OverviewProxyService.this.mStatusBarGestureDownEvent.recycle();
                    OverviewProxyService.this.mStatusBarGestureDownEvent = null;
                }
                motionEvent.recycle();
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onSplitScreenInvoked() {
            if (verifyCaller("onSplitScreenInvoked")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    Divider divider = (Divider) SysUiServiceProvider.getComponent(OverviewProxyService.this.mContext, Divider.class);
                    if (divider != null) {
                        divider.onDockedFirstAnimationFrame();
                    }
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onOverviewShown(final boolean z) {
            if (verifyCaller("onOverviewShown")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$o_Nvl9rNrEnvxnQlEkJ_hCsmmfI
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onOverviewShown$3$OverviewProxyService$1(z);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$onOverviewShown$3$OverviewProxyService$1(boolean z) {
            for (int size = OverviewProxyService.this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
                ((OverviewProxyListener) OverviewProxyService.this.mConnectionCallbacks.get(size)).onOverviewShown(z);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public Rect getNonMinimizedSplitScreenSecondaryBounds() {
            if (!verifyCaller("getNonMinimizedSplitScreenSecondaryBounds")) {
                return null;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                Divider divider = (Divider) SysUiServiceProvider.getComponent(OverviewProxyService.this.mContext, Divider.class);
                if (divider != null) {
                    return divider.getView().getNonMinimizedSplitScreenSecondaryBounds();
                }
                return null;
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void setNavBarButtonAlpha(final float f, final boolean z) {
            if (verifyCaller("setNavBarButtonAlpha")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mNavBarButtonAlpha = f;
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$dMl_i-5aLm6UXcbb7W1OvCrMhAM
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$setNavBarButtonAlpha$4$OverviewProxyService$1(f, z);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$setNavBarButtonAlpha$4$OverviewProxyService$1(float f, boolean z) {
            OverviewProxyService.this.notifyNavBarButtonAlphaChanged(f, z);
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void setBackButtonAlpha(float f, boolean z) {
            setNavBarButtonAlpha(f, z);
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onAssistantProgress(final float f) {
            if (verifyCaller("onAssistantProgress")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$HkSs0hra3pArt93DbnvuWmlgXvE
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onAssistantProgress$5$OverviewProxyService$1(f);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$onAssistantProgress$5$OverviewProxyService$1(float f) {
            OverviewProxyService.this.notifyAssistantProgress(f);
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onAssistantGestureCompletion(final float f) {
            if (verifyCaller("onAssistantGestureCompletion")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$tM0ScuR2E6sp4f29_cYFeTNI-IA
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onAssistantGestureCompletion$6$OverviewProxyService$1(f);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$onAssistantGestureCompletion$6$OverviewProxyService$1(float f) {
            OverviewProxyService.this.notifyAssistantGestureCompletion(f);
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void startAssistant(final Bundle bundle) {
            if (verifyCaller("startAssistant")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    OverviewProxyService.this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$1$lzBDCxnJTcDNIZHX5ISOsfuKOL0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$startAssistant$7$OverviewProxyService$1(bundle);
                        }
                    });
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        public /* synthetic */ void lambda$startAssistant$7$OverviewProxyService$1(Bundle bundle) {
            OverviewProxyService.this.notifyStartAssistant(bundle);
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public Bundle monitorGestureInput(String str, int i) {
            if (!verifyCaller("monitorGestureInput")) {
                return null;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                Parcelable parcelableMonitorGestureInput = InputManager.getInstance().monitorGestureInput(str, i);
                Bundle bundle = new Bundle();
                bundle.putParcelable(QuickStepContract.KEY_EXTRA_INPUT_MONITOR, parcelableMonitorGestureInput);
                return bundle;
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void notifyAccessibilityButtonClicked(int i) {
            if (verifyCaller("notifyAccessibilityButtonClicked")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    AccessibilityManager.getInstance(OverviewProxyService.this.mContext).notifyAccessibilityButtonClicked(i);
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void notifyAccessibilityButtonLongClicked() {
            if (verifyCaller("notifyAccessibilityButtonLongClicked")) {
                long jClearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    Intent intent = new Intent("com.android.internal.intent.action.CHOOSE_ACCESSIBILITY_BUTTON");
                    intent.addFlags(268468224);
                    OverviewProxyService.this.mContext.startActivityAsUser(intent, UserHandle.CURRENT);
                } finally {
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                }
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void onGetAppIcon(Bitmap bitmap) {
            for (int size = OverviewProxyService.this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
                ((OverviewProxyListener) OverviewProxyService.this.mConnectionCallbacks.get(size)).onGetAppIcon(bitmap);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void notifyInjectAllEvent(MotionEvent motionEvent, MotionEvent motionEvent2, List<MotionEvent> list) {
            for (int size = OverviewProxyService.this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
                ((OverviewProxyListener) OverviewProxyService.this.mConnectionCallbacks.get(size)).notifyInjectAllEvent(motionEvent, motionEvent2, list);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void notifyInjectEvent(MotionEvent motionEvent, MotionEvent motionEvent2) {
            for (int size = OverviewProxyService.this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
                ((OverviewProxyListener) OverviewProxyService.this.mConnectionCallbacks.get(size)).notifyInjectEvent(motionEvent, motionEvent2);
            }
        }

        @Override // com.android.systemui.shared.recents.ISystemUiProxy
        public void notifyKeyEvent(int i) {
            for (int size = OverviewProxyService.this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
                ((OverviewProxyListener) OverviewProxyService.this.mConnectionCallbacks.get(size)).notifyKeyEvent(i);
            }
        }

        private boolean verifyCaller(String str) {
            int identifier = Binder.getCallingUserHandle().getIdentifier();
            if (identifier == OverviewProxyService.this.mCurrentBoundedUserId) {
                return true;
            }
            Log.w(OverviewProxyService.TAG_OPS, "Launcher called sysui with invalid user: " + identifier + ", reason: " + str);
            return false;
        }
    }

    public /* synthetic */ void lambda$new$0$OverviewProxyService() {
        Log.w(TAG_OPS, "Binder supposed established connection but actual connection to service timed out, trying again");
        retryConnectionWithBackoff();
    }

    @Inject
    public OverviewProxyService(Context context, DeviceProvisionedController deviceProvisionedController, NavigationBarController navigationBarController, NavigationModeController navigationModeController, StatusBarWindowController statusBarWindowController) {
        this.mNavBarMode = 0;
        Log.d(TAG_OPS, "OverviewProxyService start");
        this.mContext = context;
        this.mHandler = new Handler();
        this.mNavBarController = navigationBarController;
        this.mStatusBarWinController = statusBarWindowController;
        this.mDeviceProvisionedController = deviceProvisionedController;
        this.mConnectionBackoffAttempts = 0;
        this.mRecentsComponentName = ComponentName.unflattenFromString(context.getString(ResourceUtil.android_string_config_recentsComponentName));
        this.mQuickStepIntent = new Intent(ACTION_QUICKSTEP).setPackage(this.mRecentsComponentName.getPackageName());
        this.mWindowCornerRadius = ScreenDecorationsUtils.getWindowCornerRadius(this.mContext.getResources());
        this.mSupportsRoundedCornersOnWindows = ScreenDecorationsUtils.supportsRoundedCornersOnWindows(this.mContext.getResources());
        this.mNavBarButtonAlpha = 1.0f;
        this.mNavBarMode = navigationModeController.addListener(this);
        updateEnabledState();
        this.mDeviceProvisionedController.addCallback(this.mDeviceProvisionedCallback);
        IntentFilter intentFilter = new IntentFilter("android.intent.action.PACKAGE_ADDED");
        intentFilter.addDataScheme("package");
        intentFilter.addDataSchemeSpecificPart(this.mRecentsComponentName.getPackageName(), 0);
        intentFilter.addAction("android.intent.action.PACKAGE_CHANGED");
        this.mContext.registerReceiver(this.mLauncherStateChangedReceiver, intentFilter);
        statusBarWindowController.registerCallback(this.mStatusBarWindowCallback);
    }

    public void notifyBackAction(boolean z, int i, int i2, boolean z2, boolean z3) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG_OPS, "notifyBackAction: , completed: " + z + ", downX: " + i + ", downY: " + i2 + ", isButton: " + z2);
        try {
            if (this.mOverviewProxy != null) {
                this.mOverviewProxy.onBackAction(z, i, i2, z2, z3);
            }
        } catch (RemoteException e) {
            Log.e(TAG_OPS, "Failed to notify back action", e);
        }
    }

    public void setSystemUiStateFlag(int i, boolean z, int i2) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG_OPS, "setSystemUiStateFlag: , flag: " + i + ", displayId: " + i2 + ", enabled: " + z);
        if (i2 != 0) {
            return;
        }
        int i3 = this.mSysUiStateFlags;
        int i4 = z ? i | i3 : (~i) & i3;
        if (this.mSysUiStateFlags != i4) {
            this.mSysUiStateFlags = i4;
            notifySystemUiStateChanged(this.mSysUiStateFlags);
            notifySystemUiStateFlags(this.mSysUiStateFlags);
        }
    }

    public int getSystemUiStateFlags() {
        return this.mSysUiStateFlags;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSystemUiStateFlags() {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG_OPS, "updateSystemUiStateFlags: ");
        NavigationBarFragment defaultNavigationBarFragment = this.mNavBarController.getDefaultNavigationBarFragment();
        NavigationBarView navigationBarView = this.mNavBarController.getNavigationBarView(this.mContext.getDisplayId());
        this.mSysUiStateFlags = 0;
        if (defaultNavigationBarFragment != null) {
            defaultNavigationBarFragment.updateSystemUiStateFlags(-1);
        }
        if (navigationBarView != null) {
            navigationBarView.updateSystemUiStateFlags();
        }
        StatusBarWindowController statusBarWindowController = this.mStatusBarWinController;
        if (statusBarWindowController != null) {
            statusBarWindowController.notifyStateChangedCallbacks();
        }
        notifySystemUiStateFlags(this.mSysUiStateFlags);
    }

    private void notifySystemUiStateFlags(int i) {
        StringBuilder sb = new StringBuilder();
        sb.append("notifySystemUiStateFlags: , flags: ");
        sb.append(i);
        sb.append(", mOverviewProxy not null: ");
        sb.append(this.mOverviewProxy != null);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG_OPS, sb.toString());
        try {
            if (this.mOverviewProxy != null) {
                this.mOverviewProxy.onSystemUiStateChanged(i);
            }
        } catch (RemoteException e) {
            Log.e(TAG_OPS, "Failed to notify sysui state change", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStatusBarStateChanged(boolean z, boolean z2, boolean z3) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG_OPS, "onStatusBarStateChanged: , keyguardShowing: " + z + ", keyguardOccluded: " + z2 + ", bouncerShowing: " + z3);
        int displayId = this.mContext.getDisplayId();
        setSystemUiStateFlag(64, z && !z2, displayId);
        setSystemUiStateFlag(512, z && z2, displayId);
        setSystemUiStateFlag(8, z3, displayId);
    }

    public void onActiveNavBarRegionChanges(Region region) {
        this.mActiveNavBarRegion = region;
        dispatchNavButtonBounds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchNavButtonBounds() {
        Region region;
        StringBuilder sb = new StringBuilder();
        sb.append("dispatchNavButtonBounds: , mActiveNavBarRegion not null: ");
        sb.append(this.mActiveNavBarRegion != null);
        sb.append(", mOverviewProxy not null: ");
        sb.append(this.mOverviewProxy != null);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG_OPS, sb.toString());
        IOverviewProxy iOverviewProxy = this.mOverviewProxy;
        if (iOverviewProxy == null || (region = this.mActiveNavBarRegion) == null) {
            return;
        }
        try {
            iOverviewProxy.onActiveNavBarRegionChanges(region);
        } catch (RemoteException e) {
            Log.e(TAG_OPS, "Failed to call onActiveNavBarRegionChanges()", e);
        }
    }

    public float getBackButtonAlpha() {
        return this.mNavBarButtonAlpha;
    }

    public void cleanupAfterDeath() {
        if (this.mStatusBarGestureDownEvent != null) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.recents.-$$Lambda$OverviewProxyService$eCc1ukzT5yAkIaX2QrSVYaZKqYk
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$cleanupAfterDeath$1$OverviewProxyService();
                }
            });
        }
        startConnectionToCurrentUser();
    }

    public /* synthetic */ void lambda$cleanupAfterDeath$1$OverviewProxyService() {
        StatusBar statusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        if (statusBar != null) {
            this.mStatusBarGestureDownEvent.setAction(3);
            statusBar.dispatchNotificationsPanelTouchEvent(this.mStatusBarGestureDownEvent);
            this.mStatusBarGestureDownEvent.recycle();
            this.mStatusBarGestureDownEvent = null;
        }
    }

    public void startConnectionToCurrentUser() {
        if (this.mHandler.getLooper() != Looper.myLooper()) {
            this.mHandler.post(this.mConnectionRunnable);
        } else {
            internalConnectToCurrentUser();
        }
    }

    public void startConnectionToCurrentUserIfNeeded() {
        if (this.mBound && this.mCurrentBoundedUserId == this.mDeviceProvisionedController.getCurrentUser() && this.mOverviewProxy != null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG_OPS, "skip redundant bind: mBound = " + this.mBound + ", mCurrentBoundedUserId = " + this.mCurrentBoundedUserId + ", currentUser = " + this.mDeviceProvisionedController.getCurrentUser() + ", mOverviewProxy = " + this.mOverviewProxy);
            return;
        }
        internalConnectToCurrentUser();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void internalConnectToCurrentUser() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG_OPS, "internalConnectToCurrentUser");
        disconnectFromLauncherService();
        if (!this.mDeviceProvisionedController.isCurrentUserSetup() || !isEnabled()) {
            Log.v(TAG_OPS, "Cannot attempt connection, is setup " + this.mDeviceProvisionedController.isCurrentUserSetup() + ", is enabled " + isEnabled());
            return;
        }
        this.mHandler.removeCallbacks(this.mConnectionRunnable);
        try {
            this.mBound = this.mContext.bindServiceAsUser(new Intent(ACTION_QUICKSTEP).setPackage(this.mRecentsComponentName.getPackageName()), this.mOverviewServiceConnection, InputDeviceCompat.SOURCE_HDMI, UserHandle.of(this.mDeviceProvisionedController.getCurrentUser()));
        } catch (SecurityException e) {
            Log.e(TAG_OPS, "Unable to bind because of security error", e);
        }
        if (this.mBound) {
            this.mHandler.postDelayed(this.mDeferredConnectionCallback, DEFERRED_CALLBACK_MILLIS);
        } else {
            retryConnectionWithBackoff();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void retryConnectionWithBackoff() {
        if (this.mHandler.hasCallbacks(this.mConnectionRunnable)) {
            return;
        }
        long jMin = (long) Math.min(Math.scalb(1000.0f, this.mConnectionBackoffAttempts), 600000.0f);
        this.mHandler.postDelayed(this.mConnectionRunnable, jMin);
        this.mConnectionBackoffAttempts++;
        Log.w(TAG_OPS, "Failed to connect on attempt " + this.mConnectionBackoffAttempts + " will try again in " + jMin + "ms");
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(OverviewProxyListener overviewProxyListener) {
        this.mConnectionCallbacks.add(overviewProxyListener);
        overviewProxyListener.onConnectionChanged(this.mOverviewProxy != null);
        overviewProxyListener.onNavBarButtonAlphaChanged(this.mNavBarButtonAlpha, false);
        overviewProxyListener.onSystemUiStateChanged(this.mSysUiStateFlags);
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(OverviewProxyListener overviewProxyListener) {
        this.mConnectionCallbacks.remove(overviewProxyListener);
    }

    public boolean shouldShowSwipeUpUI() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, "shouldShowSwipeUpUI", "isEnabled:" + isEnabled() + " isLegacyMode:" + QuickStepContract.isLegacyMode(this.mNavBarMode));
        return isEnabled() && !QuickStepContract.isLegacyMode(this.mNavBarMode);
    }

    public boolean isOriginalGestureNavigation() {
        int virtualKeyCombinationType = VirtualKeyCombinationTypeObserver.getInstance().getVirtualKeyCombinationType();
        return virtualKeyCombinationType == 2 || virtualKeyCombinationType == 3;
    }

    public boolean isEnabled() {
        return this.mIsEnabled;
    }

    public IOverviewProxy getProxy() {
        return this.mOverviewProxy;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectFromLauncherService() {
        if (this.mBound) {
            this.mContext.unbindService(this.mOverviewServiceConnection);
            this.mBound = false;
        }
        IOverviewProxy iOverviewProxy = this.mOverviewProxy;
        if (iOverviewProxy != null) {
            iOverviewProxy.asBinder().unlinkToDeath(this.mOverviewServiceDeathRcpt, 0);
            this.mOverviewProxy = null;
            notifyNavBarButtonAlphaChanged(1.0f, false);
            notifyConnectionChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyNavBarButtonAlphaChanged(float f, boolean z) {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onNavBarButtonAlphaChanged(f, z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyConnectionChanged() {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onConnectionChanged(this.mOverviewProxy != null);
        }
    }

    public void notifyQuickStepStarted() {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onQuickStepStarted();
        }
    }

    public void notifyQuickScrubStarted() {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onQuickScrubStarted();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAssistantProgress(float f) {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onAssistantProgress(f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAssistantGestureCompletion(float f) {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onAssistantGestureCompletion(f);
        }
    }

    private void notifySystemUiStateChanged(int i) {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).onSystemUiStateChanged(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyStartAssistant(Bundle bundle) {
        for (int size = this.mConnectionCallbacks.size() - 1; size >= 0; size--) {
            this.mConnectionCallbacks.get(size).startAssistant(bundle);
        }
    }

    public void notifyAssistantVisibilityChanged(float f) {
        try {
            if (this.mOverviewProxy != null) {
                this.mOverviewProxy.onAssistantVisibilityChanged(f);
            }
        } catch (RemoteException e) {
            Log.e(TAG_OPS, "Failed to call onAssistantVisibilityChanged()", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateEnabledState() {
        this.mIsEnabled = this.mContext.getPackageManager().resolveServiceAsUser(this.mQuickStepIntent, 1048576, ActivityManagerWrapper.getInstance().getCurrentUserId()) != null;
    }

    @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
    public void onNavigationModeChanged(int i) {
        this.mNavBarMode = i;
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("OverviewProxyService state:");
        printWriter.print("  recentsComponentName=");
        printWriter.println(this.mRecentsComponentName);
        printWriter.print("  isConnected=");
        printWriter.println(this.mOverviewProxy != null);
        printWriter.print("  isCurrentUserSetup=");
        printWriter.println(this.mDeviceProvisionedController.isCurrentUserSetup());
        printWriter.print("  connectionBackoffAttempts=");
        printWriter.println(this.mConnectionBackoffAttempts);
        printWriter.print("  quickStepIntent=");
        printWriter.println(this.mQuickStepIntent);
        printWriter.print("  quickStepIntentResolved=");
        printWriter.println(isEnabled());
        printWriter.print("  mSysUiStateFlags=");
        printWriter.println(this.mSysUiStateFlags);
        printWriter.println("    " + QuickStepContract.getSystemUiStateString(this.mSysUiStateFlags));
        printWriter.print("    backGestureDisabled=");
        printWriter.println(QuickStepContract.isBackGestureDisabled(this.mSysUiStateFlags));
        printWriter.print("    assistantGestureDisabled=");
        printWriter.println(QuickStepContract.isAssistantGestureDisabled(this.mSysUiStateFlags));
    }
}
