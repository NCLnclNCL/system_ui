package com.android.systemui.doze;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.util.TimeUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import java.io.PrintWriter;
import java.lang.reflect.Array;
import java.text.SimpleDateFormat;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class DozeLog {
    private static final boolean ENABLED = true;
    static final SimpleDateFormat FORMAT;
    public static final int PULSE_REASON_DOCKING = 6;
    public static final int PULSE_REASON_INTENT = 0;
    public static final int PULSE_REASON_NONE = -1;
    public static final int PULSE_REASON_NOTIFICATION = 1;
    public static final int PULSE_REASON_SENSOR_LONG_PRESS = 5;
    public static final int PULSE_REASON_SENSOR_SIGMOTION = 2;
    public static final int PULSE_REASON_SENSOR_WAKE_LOCK_SCREEN = 8;
    public static final int REASONS = 10;
    public static final int REASON_SENSOR_DOUBLE_TAP = 4;
    public static final int REASON_SENSOR_PICKUP = 3;
    public static final int REASON_SENSOR_TAP = 9;
    public static final int REASON_SENSOR_WAKE_UP = 7;
    private static final int SIZE;
    private static int sCount;
    private static SummaryStats sEmergencyCallStats;
    private static final KeyguardUpdateMonitorCallback sKeyguardCallback;
    private static String[] sMessages;
    private static SummaryStats sNotificationPulseStats;
    private static SummaryStats sPickupPulseNearVibrationStats;
    private static SummaryStats sPickupPulseNotNearVibrationStats;
    private static int sPosition;
    private static SummaryStats[][] sProxStats;
    private static boolean sPulsing;
    private static boolean sRegisterKeyguardCallback;
    private static SummaryStats sScreenOnNotPulsingStats;
    private static SummaryStats sScreenOnPulsingStats;
    private static long sSince;
    private static long[] sTimes;
    private static final String TAG = "DozeLog";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    static {
        SIZE = Build.IS_DEBUGGABLE ? 400 : 50;
        FORMAT = new SimpleDateFormat("MM-dd HH:mm:ss.SSS");
        sRegisterKeyguardCallback = true;
        sKeyguardCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.doze.DozeLog.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onEmergencyCallAction() {
                DozeLog.traceEmergencyCall();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardBouncerChanged(boolean z) {
                DozeLog.traceKeyguardBouncerChanged(z);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onStartedWakingUp() {
                DozeLog.traceScreenOn();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onFinishedGoingToSleep(int i) {
                DozeLog.traceScreenOff(i);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                DozeLog.traceKeyguard(z);
            }
        };
    }

    public static void tracePickupWakeUp(Context context, boolean z) {
        init(context);
        log("pickupWakeUp withinVibrationThreshold=" + z);
        (z ? sPickupPulseNearVibrationStats : sPickupPulseNotNearVibrationStats).append();
    }

    public static void tracePulseStart(int i) {
        sPulsing = true;
        log("pulseStart reason=" + reasonToString(i));
    }

    public static void tracePulseFinish() {
        sPulsing = false;
        log("pulseFinish");
    }

    public static void traceNotificationPulse(Context context) {
        init(context);
        log("notificationPulse");
        sNotificationPulseStats.append();
    }

    private static void init(Context context) {
        synchronized (DozeLog.class) {
            if (sMessages == null) {
                sTimes = new long[SIZE];
                sMessages = new String[SIZE];
                sSince = System.currentTimeMillis();
                sPickupPulseNearVibrationStats = new SummaryStats();
                sPickupPulseNotNearVibrationStats = new SummaryStats();
                sNotificationPulseStats = new SummaryStats();
                sScreenOnPulsingStats = new SummaryStats();
                sScreenOnNotPulsingStats = new SummaryStats();
                sEmergencyCallStats = new SummaryStats();
                sProxStats = (SummaryStats[][]) Array.newInstance((Class<?>) SummaryStats.class, 10, 2);
                for (int i = 0; i < 10; i++) {
                    sProxStats[i][0] = new SummaryStats();
                    sProxStats[i][1] = new SummaryStats();
                }
                log("init");
                if (sRegisterKeyguardCallback) {
                    KeyguardUpdateMonitor.getInstance(context).lambda$registerCallback$4$KeyguardUpdateMonitor(sKeyguardCallback);
                }
            }
        }
    }

    public static void traceDozing(Context context, boolean z) {
        sPulsing = false;
        init(context);
        log("dozing " + z);
    }

    public static void traceFling(boolean z, boolean z2, boolean z3, boolean z4) {
        log("fling expand=" + z + " aboveThreshold=" + z2 + " thresholdNeeded=" + z3 + " screenOnFromTouch=" + z4);
    }

    public static void traceEmergencyCall() {
        log("emergencyCall");
        sEmergencyCallStats.append();
    }

    public static void traceKeyguardBouncerChanged(boolean z) {
        log("bouncer " + z);
    }

    public static void traceScreenOn() {
        log("screenOn pulsing=" + sPulsing);
        (sPulsing ? sScreenOnPulsingStats : sScreenOnNotPulsingStats).append();
        sPulsing = false;
    }

    public static void traceScreenOff(int i) {
        log("screenOff why=" + i);
    }

    public static void traceMissedTick(String str) {
        log("missedTick by=" + str);
    }

    public static void traceTimeTickScheduled(long j, long j2) {
        log("timeTickScheduled at=" + FORMAT.format(new Date(j)) + " triggerAt=" + FORMAT.format(new Date(j2)));
    }

    public static void traceKeyguard(boolean z) {
        log("keyguard " + z);
        if (z) {
            return;
        }
        sPulsing = false;
    }

    public static void traceState(DozeMachine.State state) {
        log("state " + state);
    }

    public static void traceWakeDisplay(boolean z) {
        log("wakeDisplay " + z);
    }

    public static void traceProximityResult(Context context, boolean z, long j, int i) {
        init(context);
        log("proximityResult reason=" + reasonToString(i) + " near=" + z + " millis=" + j);
        sProxStats[i][!z ? 1 : 0].append();
    }

    public static String reasonToString(int i) {
        switch (i) {
            case 0:
                return Constants.MessagerConstants.INTENT_KEY;
            case 1:
                return "notification";
            case 2:
                return "sigmotion";
            case 3:
                return "pickup";
            case 4:
                return "doubletap";
            case 5:
                return "longpress";
            case 6:
                return "docking";
            case 7:
                return "wakeup";
            case 8:
                return "wakelockscreen";
            case 9:
                return "tap";
            default:
                throw new IllegalArgumentException("bad reason: " + i);
        }
    }

    public static void dump(PrintWriter printWriter) {
        synchronized (DozeLog.class) {
            if (sMessages == null) {
                return;
            }
            printWriter.println("  Doze log:");
            int i = ((sPosition - sCount) + SIZE) % SIZE;
            for (int i2 = 0; i2 < sCount; i2++) {
                int i3 = (i + i2) % SIZE;
                printWriter.print("    ");
                printWriter.print(FORMAT.format(new Date(sTimes[i3])));
                printWriter.print(' ');
                printWriter.println(sMessages[i3]);
            }
            printWriter.print("  Doze summary stats (for ");
            TimeUtils.formatDuration(System.currentTimeMillis() - sSince, printWriter);
            printWriter.println("):");
            sPickupPulseNearVibrationStats.dump(printWriter, "Pickup pulse (near vibration)");
            sPickupPulseNotNearVibrationStats.dump(printWriter, "Pickup pulse (not near vibration)");
            sNotificationPulseStats.dump(printWriter, "Notification pulse");
            sScreenOnPulsingStats.dump(printWriter, "Screen on (pulsing)");
            sScreenOnNotPulsingStats.dump(printWriter, "Screen on (not pulsing)");
            sEmergencyCallStats.dump(printWriter, "Emergency call");
            for (int i4 = 0; i4 < 10; i4++) {
                String strReasonToString = reasonToString(i4);
                sProxStats[i4][0].dump(printWriter, "Proximity near (" + strReasonToString + NavigationBarInflaterView.KEY_CODE_END);
                sProxStats[i4][1].dump(printWriter, "Proximity far (" + strReasonToString + NavigationBarInflaterView.KEY_CODE_END);
            }
        }
    }

    private static void log(String str) {
        synchronized (DozeLog.class) {
            if (sMessages == null) {
                return;
            }
            sTimes[sPosition] = System.currentTimeMillis();
            sMessages[sPosition] = str;
            sPosition = (sPosition + 1) % SIZE;
            sCount = Math.min(sCount + 1, SIZE);
            if (DEBUG) {
                Log.d(TAG, str);
            }
        }
    }

    public static void tracePulseDropped(Context context, boolean z, DozeMachine.State state, boolean z2) {
        init(context);
        log("pulseDropped pulsePending=" + z + " state=" + state + " blocked=" + z2);
    }

    public static void tracePulseTouchDisabledByProx(Context context, boolean z) {
        init(context);
        log("pulseTouchDisabledByProx " + z);
    }

    public static void setRegisterKeyguardCallback(boolean z) {
        synchronized (DozeLog.class) {
            if (sRegisterKeyguardCallback != z && sMessages != null) {
                throw new IllegalStateException("Cannot change setRegisterKeyguardCallback after init()");
            }
            sRegisterKeyguardCallback = z;
        }
    }

    public static void traceSensor(Context context, int i) {
        init(context);
        log("sensor type=" + reasonToString(i));
    }

    private static class SummaryStats {
        private int mCount;

        private SummaryStats() {
        }

        public void append() {
            this.mCount++;
        }

        public void dump(PrintWriter printWriter, String str) {
            if (this.mCount == 0) {
                return;
            }
            printWriter.print("    ");
            printWriter.print(str);
            printWriter.print(": n=");
            printWriter.print(this.mCount);
            printWriter.print(" (");
            printWriter.print((((double) this.mCount) / (System.currentTimeMillis() - DozeLog.sSince)) * 1000.0d * 60.0d * 60.0d);
            printWriter.print("/hr)");
            printWriter.println();
        }
    }
}
