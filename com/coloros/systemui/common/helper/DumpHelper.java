package com.coloros.systemui.common.helper;

import android.os.Build;
import android.os.SystemProperties;
import android.util.Log;
import com.android.systemui.Dependency;
import com.android.systemui.SystemUI;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.shared.plugins.PluginManagerImpl;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationFeatureOption;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class DumpHelper {
    private static final String BATTERY_WARNING = "BatteryWarning";
    private static final String ENABLE = "1";
    private static final String INTERNAL = "Internal";
    private static final String INTERNAL_KEYGUARD = "Keyguard";
    private static final String INTERNAL_NOTIFICATION = "Notification";
    private static final String INTERNAL_OTHERS = "Others";
    private static final String INTERNAL_STATUSBAR = "Statusbar";
    private static final String LOG = "Log";
    private static final String TAG = "DumpHelper";
    private static final String TRACE = "Trace";

    public static void onSystemUIServiceDump(SystemUI[] systemUIArr, FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        if (strArr == null || strArr.length == 0) {
            for (SystemUI systemUI : systemUIArr) {
                if (systemUI != null) {
                    printWriter.println("dumping service: " + systemUI.getClass().getName());
                    systemUI.dump(fileDescriptor, printWriter, strArr);
                }
            }
            if (Build.IS_DEBUGGABLE) {
                printWriter.println("dumping plugins:");
                ((PluginManagerImpl) Dependency.get(PluginManager.class)).dump(fileDescriptor, printWriter, strArr);
                return;
            }
            return;
        }
        String str = strArr[0];
        StringBuilder sb = new StringBuilder(TAG);
        for (String str2 : strArr) {
            sb.append(" ");
            sb.append(str2);
        }
        Log.i(TAG, "Dumping service with dumpsys " + sb.toString());
        int length = systemUIArr.length;
        boolean z = false;
        for (int i = 0; i < length; i++) {
            SystemUI systemUI2 = systemUIArr[i];
            String name = systemUI2.getClass().getName();
            if (name.contains(str)) {
                printWriter.println("=====================");
                printWriter.println("dump service " + name);
                systemUI2.dump(fileDescriptor, printWriter, strArr);
                z = true;
            }
        }
        if (str == null || z) {
            return;
        }
        byte b = -1;
        int iHashCode = str.hashCode();
        if (iHashCode != -1240273681) {
            if (iHashCode == 76580 && str.equals(LOG)) {
                b = 0;
            }
        } else if (str.equals(BATTERY_WARNING)) {
            b = 1;
        }
        if (b == 0) {
            if (strArr.length == 3) {
                openLog(strArr[1], "1".equals(strArr[2]), printWriter);
            }
        } else {
            if (b == 1) {
                if ("off".equals(strArr[1])) {
                    NotificationFeatureOption.setBattWarningAllowed(false);
                    SystemProperties.set(NotificationFeatureOption.PROP_ALLOW_BATTERY_WARNING, "false");
                    printWriter.println("disable BatteryWarning");
                    return;
                } else {
                    if ("on".equals(strArr[1])) {
                        NotificationFeatureOption.setBattWarningAllowed(true);
                        SystemProperties.set(NotificationFeatureOption.PROP_ALLOW_BATTERY_WARNING, "true");
                        printWriter.println("enable BatteryWarning");
                        return;
                    }
                    printWriter.println("set bettery warning argument error");
                    return;
                }
            }
            printWriter.println("dump SystemUIService argument error");
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:23:0x0066  */
    private static void openLog(String str, boolean z, PrintWriter printWriter) {
        byte b;
        printWriter.println("open log, type = " + str + ", on = " + z);
        switch (str) {
            case "Others":
                b = 4;
                break;
            case "Statusbar":
                b = 1;
                break;
            case "Trace":
                b = 5;
                break;
            case "Keyguard":
                b = 2;
                break;
            case "Internal":
                b = 0;
                break;
            case "Notification":
                b = 3;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            LogUtil.setInternalDebugState(z);
            return;
        }
        if (b == 1) {
            LogUtil.setInternalStatusbarDebugState(z);
            return;
        }
        if (b == 2) {
            LogUtil.setInternalKeyguardDebugState(z);
            return;
        }
        if (b == 3) {
            LogUtil.setInternalNotificationDebugState(z);
        } else if (b == 4) {
            LogUtil.setInternalOthersDebugState(z);
        } else {
            if (b != 5) {
                return;
            }
            LogUtil.setTraceDebugState(z);
        }
    }
}
