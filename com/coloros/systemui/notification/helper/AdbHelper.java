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

/* JADX INFO: loaded from: classes2.dex */
public class AdbHelper extends Helper {
    private static final String ACTION_CLOSE_ADB = "com.oppo.intent.action.ACTION_CLOSE_ADB";
    private static final String Aging_TEST_PROPERTY = "SPECIAL_OPPO_CONFIG";
    private static final long DELAY_TIME = 600000;
    private static final String ENGINEER_MODE_PROPERTY = "persist.sys.adb.engineermode";
    private static final String FULL_LOG_PROPERTY = "persist.sys.assert.panic";
    private static final String OPPO_FACTORY_MODE = "ro.oppo.factory_mode";
    private static final String RELEASE_TYPE_PROPERTY = "ro.build.release_type";
    private static final String TAG = "AdbHelper";
    private ContentObserver mObserver;
    private BroadcastReceiver mReceiver;
    private boolean mUsbConnected;

    public AdbHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mUsbConnected = isUsbCharge(this.mContext);
        initContentObserver();
        initAlarmReceiver();
        restoreAlarmIfNeed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isUsbCharge(Context context) {
        Intent intentRegisterReceiver = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        if (intentRegisterReceiver == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "not get battery status");
            return false;
        }
        boolean z = intentRegisterReceiver.getIntExtra("plugged", -1) == 2;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "usb charge:" + z);
        return z;
    }

    private void initAlarmReceiver() {
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.helper.AdbHelper.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                Log.d(AdbHelper.TAG, "receive: " + intent);
                String action = intent.getAction();
                if ("android.intent.action.ACTION_POWER_CONNECTED".equals(action)) {
                    AdbHelper adbHelper = AdbHelper.this;
                    adbHelper.mUsbConnected = adbHelper.isUsbCharge(context);
                    if (AdbHelper.this.mUsbConnected) {
                        AdbHelper.this.cancelAutoCloseAlarm();
                        return;
                    }
                    return;
                }
                if ("android.intent.action.ACTION_POWER_DISCONNECTED".equals(action)) {
                    AdbHelper.this.mUsbConnected = false;
                    if (AdbHelper.isAdbEnabled(context)) {
                        AdbHelper.this.setAutoCloseAlarm();
                        return;
                    }
                    return;
                }
                if (!AdbHelper.ACTION_CLOSE_ADB.equals(action) || AdbHelper.this.isUsbCharge(context)) {
                    return;
                }
                AdbHelper.this.closeAdb();
            }
        };
        IntentFilter intentFilter = new IntentFilter(ACTION_CLOSE_ADB);
        intentFilter.addAction("android.intent.action.ACTION_POWER_CONNECTED");
        intentFilter.addAction("android.intent.action.ACTION_POWER_DISCONNECTED");
        this.mContext.registerReceiver(this.mReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void initContentObserver() {
        this.mObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.notification.helper.AdbHelper.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                boolean zIsAdbEnabled = AdbHelper.isAdbEnabled(AdbHelper.this.mContext);
                if (LogUtil.sNormal) {
                    Log.d(AdbHelper.TAG, "observer adb enable:" + zIsAdbEnabled);
                }
                if (zIsAdbEnabled) {
                    if (AdbHelper.this.mUsbConnected) {
                        return;
                    }
                    AdbHelper.this.setAutoCloseAlarm();
                    return;
                }
                AdbHelper.this.cancelAutoCloseAlarm();
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("adb_enabled"), false, this.mObserver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isAdbEnabled(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), "adb_enabled", 0) == 1;
    }

    public void setAutoCloseAlarm() {
        if (this.mContext != null) {
            if (shouldNotAutoClose()) {
                return;
            }
            AlarmManager alarmManager = getAlarmManager();
            PendingIntent pendingIntent = getPendingIntent();
            alarmManager.cancel(pendingIntent);
            alarmManager.setExact(2, SystemClock.elapsedRealtime() + DELAY_TIME, pendingIntent);
            Log.d(TAG, "set auto-close alarm");
            return;
        }
        Log.w(TAG, "context not init while settings alarm");
    }

    public void cancelAutoCloseAlarm() {
        if (this.mContext != null) {
            if (isAdbEnabled(this.mContext)) {
                getAlarmManager().cancel(getPendingIntent());
                Log.d(TAG, "cancel auto-close alarm");
                return;
            }
            return;
        }
        Log.d(TAG, "context not init while canceling alarm");
    }

    private AlarmManager getAlarmManager() {
        return (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
    }

    private PendingIntent getPendingIntent() {
        return PendingIntent.getBroadcast(this.mContext, 0, new Intent(ACTION_CLOSE_ADB), 0);
    }

    public void closeAdb() {
        if (this.mContext != null) {
            if (shouldNotAutoClose()) {
                return;
            }
            Settings.Global.putInt(this.mContext.getContentResolver(), "adb_enabled", 0);
            Log.i(TAG, "close adb for time out");
            return;
        }
        Log.w(TAG, "context not init while close adb");
    }

    public boolean shouldNotAutoClose() {
        return isDebugVersion() || isEngineerMode() || fullLogOn() || isAgingTest() || isATOVersion();
    }

    private boolean isDebugVersion() {
        boolean z = SystemProperties.getBoolean(RELEASE_TYPE_PROPERTY, false);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is release version: " + z);
        return !z;
    }

    private boolean isEngineerMode() {
        boolean z = SystemProperties.getInt(ENGINEER_MODE_PROPERTY, 1) == 0;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is engineer mode: " + z);
        return z;
    }

    private boolean fullLogOn() {
        boolean z = SystemProperties.getBoolean(FULL_LOG_PROPERTY, false);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is full log on: " + z);
        return z;
    }

    private boolean isATOVersion() {
        boolean zEquals = SystemProperties.get(OPPO_FACTORY_MODE, "0").equals("1");
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is ATO version: " + zEquals);
        return zEquals;
    }

    private boolean isAgingTest() {
        boolean zEquals = "1".equals(SystemProperties.get(Aging_TEST_PROPERTY));
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is Aging test: " + zEquals);
        return zEquals;
    }

    public void restoreAlarmIfNeed() {
        if (this.mContext != null) {
            boolean zIsAdbEnabled = isAdbEnabled(this.mContext);
            StringBuilder sb = new StringBuilder();
            sb.append("adb ");
            sb.append(zIsAdbEnabled ? "enabled" : "disabled");
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, sb.toString());
            if (zIsAdbEnabled) {
                setAutoCloseAlarm();
                return;
            }
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "AdbHelper not init");
    }
}
