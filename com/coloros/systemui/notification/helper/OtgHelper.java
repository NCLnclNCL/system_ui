package com.coloros.systemui.notification.helper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class OtgHelper extends Helper {
    private static final String ACTION_CLOSE_OTG = "com.oppo.intent.action.ACTION_CLOSE_OTG";
    private static final long DELAY_TIME = 600000;
    public static final String OTG_STATE_PATH = "/sys/class/power_supply/usb/otg_online";
    public static final int OTG_STATE_UNDEFINE = -1;
    public static final int OTG_STATE_UNUSED = 0;
    public static final int OTG_STATE_USED = 1;
    private static final String OTG_SUPPORT = "sys.oppo.otg_support";
    private static final String OTG_SUPPORT_PROPERTY = "persist.vendor.otg.switch";
    private static final String TAG = "OtgHelper";
    private static Context sContext;
    private ContentObserver mObserver;
    private BroadcastReceiver mReceiver;

    public OtgHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        sContext = context.getApplicationContext();
        initContentObserver();
        initAlarmReceiver();
        restoreAlarmIfNeed();
    }

    private void initAlarmReceiver() {
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.helper.OtgHelper.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) throws Throwable {
                LogUtil.normal(LogUtil.TAG, OtgHelper.TAG, "receive: " + intent);
                int otgState = OtgHelper.getOtgState();
                LogUtil.normal(LogUtil.TAG, OtgHelper.TAG, "otg state:" + otgState);
                if (otgState == 0) {
                    OtgHelper.this.closeOtg();
                }
            }
        };
        this.mContext.registerReceiver(this.mReceiver, new IntentFilter(ACTION_CLOSE_OTG), "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void initContentObserver() {
        this.mObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.notification.helper.OtgHelper.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z) throws Throwable {
                boolean zIsOnFromProperty = OtgHelper.isOnFromProperty();
                int otgState = OtgHelper.getOtgState();
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, OtgHelper.TAG, "observer otg enable:" + zIsOnFromProperty + ", useState:" + otgState);
                if (zIsOnFromProperty && otgState != 1) {
                    OtgHelper.setAutoCloseAlarm();
                } else {
                    OtgHelper.cancelAutoCloseAlarm();
                }
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(OTG_SUPPORT), false, this.mObserver);
    }

    public static void setAutoCloseAlarm() {
        if (sContext != null) {
            AlarmManager alarmManager = getAlarmManager();
            PendingIntent pendingIntent = getPendingIntent();
            alarmManager.cancel(pendingIntent);
            alarmManager.setExact(2, SystemClock.elapsedRealtime() + DELAY_TIME, pendingIntent);
            LogUtil.normal(LogUtil.TAG, TAG, "set auto-close alarm!");
            return;
        }
        LogUtil.normal(LogUtil.TAG, TAG, "context not init while setting alarm");
    }

    public static void cancelAutoCloseAlarm() {
        if (sContext != null) {
            getAlarmManager().cancel(getPendingIntent());
            LogUtil.normal(LogUtil.TAG, TAG, "cancel auto-close alarm!");
        } else {
            LogUtil.normal(LogUtil.TAG, TAG, "context not init while cancelling alarm");
        }
    }

    private static AlarmManager getAlarmManager() {
        return (AlarmManager) sContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
    }

    public static PendingIntent getPendingIntent() {
        if (sContext != null) {
            return PendingIntent.getBroadcast(sContext, 0, new Intent(ACTION_CLOSE_OTG), 0);
        }
        Log.w(TAG, "context not init while getting PendingIntent");
        LogUtil.normal(LogUtil.TAG, TAG, "context not init while cancelling alarm");
        return null;
    }

    public void closeOtg() {
        if (sContext != null) {
            SystemProperties.set(OTG_SUPPORT_PROPERTY, Boolean.toString(false));
            Settings.Global.putInt(sContext.getContentResolver(), OTG_SUPPORT, 0);
            LogUtil.normal(LogUtil.TAG, TAG, "close otg for time out");
            return;
        }
        LogUtil.normal(LogUtil.TAG, TAG, "context not init while close otg");
    }

    public void restoreAlarmIfNeed() {
        if (isOnFromProperty()) {
            LogUtil.normal(LogUtil.TAG, TAG, "restoreAlarm");
            setAutoCloseAlarm();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isOnFromProperty() {
        return SystemProperties.getBoolean(OTG_SUPPORT_PROPERTY, false);
    }

    /* JADX WARN: Code duplicated, block: B:44:0x007e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static String readDriverNode(String str) throws Throwable {
        BufferedReader bufferedReader;
        StringBuilder sb;
        String line = null;
        try {
            try {
                bufferedReader = new BufferedReader(new FileReader(str));
                try {
                    line = bufferedReader.readLine();
                    try {
                        bufferedReader.close();
                    } catch (IOException e) {
                        e = e;
                        sb = new StringBuilder();
                        sb.append("bufclose_IOException_e = ");
                        sb.append(e);
                        LogUtil.normal(LogUtil.TAG, TAG, sb.toString());
                    }
                } catch (FileNotFoundException e2) {
                    e = e2;
                    LogUtil.normal(LogUtil.TAG, TAG, "FileNotFoundException_e = " + e);
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            sb.append("bufclose_IOException_e = ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG, TAG, sb.toString());
                        }
                    }
                } catch (IOException e4) {
                    e = e4;
                    LogUtil.normal(LogUtil.TAG, TAG, "IOException_e = " + e);
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException e5) {
                            e = e5;
                            sb = new StringBuilder();
                            sb.append("bufclose_IOException_e = ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG, TAG, sb.toString());
                        }
                    }
                }
            } catch (FileNotFoundException e6) {
                e = e6;
                bufferedReader = null;
            } catch (IOException e7) {
                e = e7;
                bufferedReader = null;
            } catch (Throwable th) {
                th = th;
                bufferedReader = null;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (IOException e8) {
                        LogUtil.normal(LogUtil.TAG, TAG, "bufclose_IOException_e = " + e8);
                    }
                }
                throw th;
            }
            return line;
        } catch (Throwable th2) {
            th = th2;
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            throw th;
        }
    }

    public static int getOtgState() throws Throwable {
        String driverNode = readDriverNode(OTG_STATE_PATH);
        if (driverNode == null || driverNode.isEmpty()) {
            return -1;
        }
        return !driverNode.equals("0") ? 1 : 0;
    }
}
