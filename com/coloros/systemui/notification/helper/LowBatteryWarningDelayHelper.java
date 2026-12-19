package com.coloros.systemui.notification.helper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import androidx.core.app.NotificationCompat;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class LowBatteryWarningDelayHelper extends Helper {
    public static final String ACTION_LOW_BATTERY_WARNING_HOLD = "android.systemui.action.LOW_BATTERY_WARNING_HOLD";
    public static final String ACTION_SUPER_POWER_READY_NOTIFY = "oppo.intent.action.superpowersave.ready";
    private static final long DELAY_MILLS = 30000;
    private static final String TAG = "LowBatteryDialogDelayHelper";
    private boolean mBeforeUnlock;
    private boolean mHasHoldWarningShow;
    private boolean mHoldLowBatteryWarning;
    private boolean mNeedShowDialog;
    private boolean mTimeOut;
    private boolean mWarningBeforeUnlock;

    public LowBatteryWarningDelayHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mHoldLowBatteryWarning = false;
        this.mNeedShowDialog = false;
        this.mHasHoldWarningShow = false;
        this.mBeforeUnlock = false;
        this.mTimeOut = false;
        this.mWarningBeforeUnlock = false;
        this.mHoldLowBatteryWarning = false;
    }

    public void endHold() {
        this.mTimeOut = true;
        this.mHoldLowBatteryWarning = false;
        this.mNeedShowDialog = false;
        this.mHasHoldWarningShow = true;
    }

    public void startRecord() {
        this.mHoldLowBatteryWarning = true;
        this.mBeforeUnlock = true;
    }

    public void startHoldDelay() {
        this.mBeforeUnlock = false;
        ((AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM)).set(2, SystemClock.elapsedRealtime() + 30000, PendingIntent.getBroadcast(this.mContext, 0, new Intent(ACTION_LOW_BATTERY_WARNING_HOLD), 0));
    }

    public void setNeedShowWarning(boolean z) {
        this.mNeedShowDialog = z;
    }

    public boolean isNeedShowWarning() {
        return this.mNeedShowDialog;
    }

    public boolean isWarningHold() {
        return this.mHoldLowBatteryWarning;
    }

    public boolean isBeforeUnlock() {
        return this.mBeforeUnlock;
    }

    public boolean isTimeOut() {
        return this.mTimeOut;
    }

    public void setTimeOut(boolean z) {
        this.mTimeOut = z;
    }

    public boolean hasHoldWarningShow() {
        return this.mHasHoldWarningShow;
    }

    public void setWarningBeforeUnlock(boolean z) {
        this.mWarningBeforeUnlock = z;
    }

    public boolean isWarningBeforeUnlock() {
        return this.mWarningBeforeUnlock;
    }
}
