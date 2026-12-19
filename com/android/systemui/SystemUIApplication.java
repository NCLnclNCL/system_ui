package com.android.systemui;

import android.app.ActivityThread;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.ArraySet;
import android.util.Log;
import android.util.TimingsTraceLog;
import com.android.systemui.plugins.OverlayPlugin;
import com.android.systemui.plugins.PluginListener;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.smartlock.SmartLockTrustAgentService;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUIApplication extends Application implements SysUiServiceProvider {
    private static final boolean DEBUG = false;
    public static final String TAG = "SystemUIService";
    private boolean mBootCompleted;
    private final Map<Class<?>, Object> mComponents = new HashMap();
    private SystemUI[] mServices;
    private boolean mServicesStarted;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        ColorOSSystemUiManager.getInstance().init(getApplicationContext());
        setTheme(R.style.Theme_SystemUI);
        SystemUIFactory.createFromConfig(this);
        if (Process.myUserHandle().equals(UserHandle.SYSTEM)) {
            IntentFilter intentFilter = new IntentFilter("android.intent.action.BOOT_COMPLETED");
            intentFilter.setPriority(1000);
            registerReceiver(new BroadcastReceiver() { // from class: com.android.systemui.SystemUIApplication.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if (SystemUIApplication.this.mBootCompleted) {
                        return;
                    }
                    SystemUIApplication.this.unregisterReceiver(this);
                    SystemUIApplication.this.mBootCompleted = true;
                    if (SystemUIApplication.this.mServicesStarted) {
                        int length = SystemUIApplication.this.mServices.length;
                        for (int i = 0; i < length; i++) {
                            SystemUIApplication.this.mServices[i].onBootCompleted();
                        }
                    }
                }
            }, intentFilter);
            registerReceiver(new BroadcastReceiver() { // from class: com.android.systemui.SystemUIApplication.2
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if ("android.intent.action.LOCALE_CHANGED".equals(intent.getAction()) && SystemUIApplication.this.mBootCompleted) {
                        NotificationChannels.createAll(context);
                    }
                }
            }, new IntentFilter("android.intent.action.LOCALE_CHANGED"));
        } else {
            String strCurrentProcessName = ActivityThread.currentProcessName();
            ApplicationInfo applicationInfo = getApplicationInfo();
            if (strCurrentProcessName != null) {
                if (strCurrentProcessName.startsWith(applicationInfo.processName + ":")) {
                    return;
                }
            }
            startSecondaryUserServicesIfNeeded();
        }
        if (FeatureOption.isOppoVersionExp()) {
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.systemui.-$$Lambda$SystemUIApplication$wDq-zvVRZlOxQGQ9w9iAZ99yh24
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCreate$0$SystemUIApplication();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onCreate$0$SystemUIApplication() {
        getPackageManager().setComponentEnabledSetting(new ComponentName(getApplicationContext(), (Class<?>) SmartLockTrustAgentService.class), 2, 1);
    }

    public void startServicesIfNeeded() {
        startServicesIfNeeded(getResources().getStringArray(R.array.config_systemUIServiceComponents));
    }

    void startSecondaryUserServicesIfNeeded() {
        startServicesIfNeeded(getResources().getStringArray(R.array.config_systemUIServiceComponentsPerUser));
    }

    private void startServicesIfNeeded(String[] strArr) {
        if (this.mServicesStarted) {
            return;
        }
        this.mServices = new SystemUI[strArr.length];
        if (!this.mBootCompleted && "1".equals(SystemProperties.get("sys.boot_completed"))) {
            this.mBootCompleted = true;
        }
        Log.v(TAG, "Starting SystemUI services for user " + Process.myUserHandle().getIdentifier() + ".");
        TimingsTraceLog timingsTraceLog = new TimingsTraceLog("SystemUIBootTiming", PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM);
        timingsTraceLog.traceBegin("StartServices");
        int length = strArr.length;
        for (int i = 0; i < length; i++) {
            String str = strArr[i];
            timingsTraceLog.traceBegin("StartServices" + str);
            long jCurrentTimeMillis = System.currentTimeMillis();
            try {
                Class<?> cls = Class.forName(str);
                Object objNewInstance = cls.newInstance();
                if (objNewInstance instanceof SystemUI.Injector) {
                    objNewInstance = ((SystemUI.Injector) objNewInstance).apply(this);
                }
                this.mServices[i] = (SystemUI) objNewInstance;
                SystemUI[] systemUIArr = this.mServices;
                systemUIArr[i].mContext = this;
                systemUIArr[i].mComponents = this.mComponents;
                systemUIArr[i].start();
                timingsTraceLog.traceEnd();
                long jCurrentTimeMillis2 = System.currentTimeMillis() - jCurrentTimeMillis;
                if (jCurrentTimeMillis2 > 1000) {
                    Log.w(TAG, "Initialization of " + cls.getName() + " took " + jCurrentTimeMillis2 + " ms");
                }
                if (this.mBootCompleted) {
                    this.mServices[i].onBootCompleted();
                }
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IllegalAccessException e2) {
                throw new RuntimeException(e2);
            } catch (InstantiationException e3) {
                throw new RuntimeException(e3);
            }
        }
        ((InitController) Dependency.get(InitController.class)).executePostInitTasks();
        timingsTraceLog.traceEnd();
        ((PluginManager) Dependency.get(PluginManager.class)).addPluginListener((PluginListener) new AnonymousClass3(new Handler(Looper.getMainLooper())), OverlayPlugin.class, true);
        this.mServicesStarted = true;
    }

    /* JADX INFO: renamed from: com.android.systemui.SystemUIApplication$3, reason: invalid class name */
    class AnonymousClass3 implements PluginListener<OverlayPlugin> {
        private ArraySet<OverlayPlugin> mOverlays = new ArraySet<>();
        final /* synthetic */ Handler val$mainHandler;

        AnonymousClass3(Handler handler) {
            this.val$mainHandler = handler;
        }

        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginConnected(final OverlayPlugin overlayPlugin, Context context) {
            this.val$mainHandler.post(new Runnable() { // from class: com.android.systemui.SystemUIApplication.3.1
                @Override // java.lang.Runnable
                public void run() {
                    StatusBar statusBar = (StatusBar) SystemUIApplication.this.getComponent(StatusBar.class);
                    if (statusBar != null) {
                        overlayPlugin.setup(statusBar.getStatusBarWindow(), statusBar.getNavigationBarView(), AnonymousClass3.this.new Callback(overlayPlugin));
                    }
                }
            });
        }

        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginDisconnected(final OverlayPlugin overlayPlugin) {
            this.val$mainHandler.post(new Runnable() { // from class: com.android.systemui.SystemUIApplication.3.2
                @Override // java.lang.Runnable
                public void run() {
                    AnonymousClass3.this.mOverlays.remove(overlayPlugin);
                    ((StatusBarWindowController) Dependency.get(StatusBarWindowController.class)).setForcePluginOpen(AnonymousClass3.this.mOverlays.size() != 0);
                }
            });
        }

        /* JADX INFO: renamed from: com.android.systemui.SystemUIApplication$3$Callback */
        class Callback implements OverlayPlugin.Callback {
            private final OverlayPlugin mPlugin;

            Callback(OverlayPlugin overlayPlugin) {
                this.mPlugin = overlayPlugin;
            }

            @Override // com.android.systemui.plugins.OverlayPlugin.Callback
            public void onHoldStatusBarOpenChange() {
                if (this.mPlugin.holdStatusBarOpen()) {
                    AnonymousClass3.this.mOverlays.add(this.mPlugin);
                } else {
                    AnonymousClass3.this.mOverlays.remove(this.mPlugin);
                }
                AnonymousClass3.this.val$mainHandler.post(new AnonymousClass1());
            }

            /* JADX INFO: renamed from: com.android.systemui.SystemUIApplication$3$Callback$1, reason: invalid class name */
            class AnonymousClass1 implements Runnable {
                AnonymousClass1() {
                }

                @Override // java.lang.Runnable
                public void run() {
                    ((StatusBarWindowController) Dependency.get(StatusBarWindowController.class)).setStateListener(new StatusBarWindowController.OtherwisedCollapsedListener() { // from class: com.android.systemui.-$$Lambda$SystemUIApplication$3$Callback$1$sx3y3YDR9PfTcBFpqL5skj6JDUg
                        @Override // com.android.systemui.statusbar.phone.StatusBarWindowController.OtherwisedCollapsedListener
                        public final void setWouldOtherwiseCollapse(boolean z) {
                            this.f$0.lambda$run$1$SystemUIApplication$3$Callback$1(z);
                        }
                    });
                    ((StatusBarWindowController) Dependency.get(StatusBarWindowController.class)).setForcePluginOpen(AnonymousClass3.this.mOverlays.size() != 0);
                }

                public /* synthetic */ void lambda$run$1$SystemUIApplication$3$Callback$1(final boolean z) {
                    AnonymousClass3.this.mOverlays.forEach(new Consumer() { // from class: com.android.systemui.-$$Lambda$SystemUIApplication$3$Callback$1$GBjM7bRF2eBL0Kx0C57cP2k1sOg
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((OverlayPlugin) obj).setCollapseDesired(z);
                        }
                    });
                }
            }
        }
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        if (this.mServicesStarted) {
            int length = this.mServices.length;
            for (int i = 0; i < length; i++) {
                SystemUI[] systemUIArr = this.mServices;
                if (systemUIArr[i] != null) {
                    systemUIArr[i].onConfigurationChanged(configuration);
                }
            }
        }
    }

    @Override // com.android.systemui.SysUiServiceProvider
    public <T> T getComponent(Class<T> cls) {
        return (T) this.mComponents.get(cls);
    }

    public SystemUI[] getServices() {
        return this.mServices;
    }
}
