package com.coloros.systemui.keyguard.charginganim.siphonanim.wireless;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class WirelessChargingShiftPrompt {
    private static final int HIDE = 1;
    private static final String KEY_SHOW_SHIFT_PROMPT = "key_show_shift_prompt";
    private static final String LOCATION_BIAS_STATE = "location_bias_reminder_state";
    private static final String NOTIFY_SHIFT_PROMPT_ACTION = "action.shift.prompt";
    private static final int NOTIFY_SHIFT_PROMPT_ID = 10;
    private static final int SHOW = 0;
    private static final String SP_SHOW_SHIFT_PROMPT = "sp_show_shift_prompt";
    private static final String TAG = "WirelessChargingShiftPrompt";
    private static WirelessChargingShiftPrompt sShiftPrompt;
    private Context mContext;
    private int mLevel;
    private NotificationManager mNotificationManager;
    private Activity mShiftPromptActivity;
    private final Handler mHandler = new Handler(Looper.getMainLooper(), null) { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.WirelessChargingShiftPrompt.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                WirelessChargingShiftPrompt.this.handleShow();
            } else {
                if (i != 1) {
                    return;
                }
                WirelessChargingShiftPrompt.this.handleHide();
            }
        }
    };
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.WirelessChargingShiftPrompt.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (WirelessChargingShiftPrompt.NOTIFY_SHIFT_PROMPT_ACTION.equals(intent.getAction())) {
                WirelessChargingShiftPrompt.this.showShiftPrompt();
            }
        }
    };

    private WirelessChargingShiftPrompt(Context context) {
        this.mContext = context;
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService(NotificationManager.class);
    }

    public static WirelessChargingShiftPrompt makeWirelessChargingShiftPrompt(Context context) {
        if (sShiftPrompt == null) {
            sShiftPrompt = new WirelessChargingShiftPrompt(context);
        }
        return sShiftPrompt;
    }

    public void show() {
        int value = getValue(this.mContext);
        int intForUser = Settings.System.getIntForUser(this.mContext.getContentResolver(), LOCATION_BIAS_STATE, 1, KeyguardUpdateMonitor.getCurrentUser());
        KgdLogUtil.normal(TAG, "show, showShiftPromptFromSettings=" + intForUser + ", showShiftPromptFromValue=" + value);
        if (intForUser != 1 || value == 0) {
            return;
        }
        if (!AppInfoUtil.getTopIsFullscreen()) {
            showShiftPrompt();
        } else {
            this.mContext.registerReceiver(this.mBroadcastReceiver, new IntentFilter(NOTIFY_SHIFT_PROMPT_ACTION));
            notifyShiftPrompt();
        }
    }

    public void hide() {
        this.mHandler.removeMessages(0);
        if (this.mHandler.hasMessages(1)) {
            return;
        }
        this.mHandler.obtainMessage(1).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showShiftPrompt() {
        this.mHandler.removeMessages(1);
        if (this.mHandler.hasMessages(0)) {
            return;
        }
        this.mHandler.obtainMessage(0).sendToTarget();
    }

    public void setShiftPromptActivity(Activity activity) {
        this.mShiftPromptActivity = activity;
    }

    public void setLevel(int i) {
        this.mLevel = i;
        Activity activity = this.mShiftPromptActivity;
        if (activity != null) {
            ((WirelessChargingShiftPromptActivity) activity).updateLevelView(this.mLevel);
        }
    }

    public int getLevel() {
        return this.mLevel;
    }

    public static void saveValue(Context context, int i) {
        context.getSharedPreferences(SP_SHOW_SHIFT_PROMPT, 0).edit().putInt(KEY_SHOW_SHIFT_PROMPT, i).apply();
    }

    public static int getValue(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SP_SHOW_SHIFT_PROMPT, 0);
        try {
            return sharedPreferences.getInt(KEY_SHOW_SHIFT_PROMPT, -1);
        } catch (Exception unused) {
            int i = !sharedPreferences.getBoolean(KEY_SHOW_SHIFT_PROMPT, true) ? 1 : 0;
            KgdLogUtil.wraning(TAG, "data format error, return " + i);
            return i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShow() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.android.systemui", "com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.WirelessChargingShiftPromptActivity"));
        intent.setFlags(343932928);
        this.mContext.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHide() {
        Activity activity = this.mShiftPromptActivity;
        if (activity != null) {
            activity.finish();
        }
    }

    private void notifyShiftPrompt() {
        this.mNotificationManager.notify(TAG, 10, new Notification.Builder(this.mContext, NotificationChannels.ALERTS).setSmallIcon(R.drawable.wireless_charging_shift_prompt_notify_icon).setContentText(this.mContext.getString(R.string.keyguard_wireless_shift_prompt_summary)).setAutoCancel(true).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM).setContentIntent(PendingIntent.getBroadcast(this.mContext, 0, new Intent(NOTIFY_SHIFT_PROMPT_ACTION), 0)).build());
    }

    public void cancelNotifyShiftPrompt() {
        this.mNotificationManager.cancel(TAG, 10);
    }
}
