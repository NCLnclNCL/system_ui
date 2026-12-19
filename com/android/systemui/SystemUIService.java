package com.android.systemui;

import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.os.SystemProperties;
import android.util.Slog;
import com.android.internal.os.BinderInternal;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.shared.plugins.PluginManagerImpl;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.common.helper.DumpHelper;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUIService extends Service {
    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        ((SystemUIApplication) getApplication()).startServicesIfNeeded();
        if (Build.IS_DEBUGGABLE && SystemProperties.getBoolean("debug.crash_sysui", false)) {
            throw new RuntimeException();
        }
        if (Build.IS_DEBUGGABLE) {
            BinderInternal.nSetBinderProxyCountEnabled(true);
            BinderInternal.nSetBinderProxyCountWatermarks(1000, 900);
            BinderInternal.setBinderProxyCountCallback(new BinderInternal.BinderProxyLimitListener() { // from class: com.android.systemui.SystemUIService.1
                public void onLimitReached(int i) {
                    Slog.w(SystemUIApplication.TAG, "uid " + i + " sent too many Binder proxies to uid " + Process.myUid());
                }
            }, (Handler) Dependency.get(Dependency.MAIN_HANDLER));
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).getBinder();
        }
        return null;
    }

    @Override // android.app.Service
    protected void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        SystemUI[] services = ((SystemUIApplication) getApplication()).getServices();
        if (ColorOSFeatureOption.isColorosSystemuiDump()) {
            DumpHelper.onSystemUIServiceDump(services, fileDescriptor, printWriter, strArr);
            return;
        }
        int i = 0;
        if (strArr == null || strArr.length == 0) {
            int length = services.length;
            while (i < length) {
                SystemUI systemUI = services[i];
                printWriter.println("dumping service: " + systemUI.getClass().getName());
                systemUI.dump(fileDescriptor, printWriter, strArr);
                i++;
            }
            if (Build.IS_DEBUGGABLE) {
                printWriter.println("dumping plugins:");
                ((PluginManagerImpl) Dependency.get(PluginManager.class)).dump(fileDescriptor, printWriter, strArr);
                return;
            }
            return;
        }
        String lowerCase = strArr[0].toLowerCase();
        int length2 = services.length;
        while (i < length2) {
            SystemUI systemUI2 = services[i];
            if (systemUI2.getClass().getName().toLowerCase().endsWith(lowerCase)) {
                systemUI2.dump(fileDescriptor, printWriter, strArr);
            }
            i++;
        }
    }
}
