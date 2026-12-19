package com.coloros.systemui.qs.nodisturb;

import android.app.ActivityManager;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.provider.Settings;
import com.coloros.systemui.common.util.NotificationID;

/* JADX INFO: loaded from: classes2.dex */
public class NoDisturbService extends Service {
    private NotificationManager mNotificationManager;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        this.mNotificationManager = (NotificationManager) getSystemService("notification");
        setBlockBannerState(getApplicationContext(), 0);
        this.mNotificationManager.cancel(NotificationID.NOTIFCATION_ID_NO_DISTURB);
        stopSelf();
        return super.onStartCommand(intent, i, i2);
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
    }

    private void setBlockBannerState(Context context, int i) {
        Settings.Secure.putIntForUser(context.getContentResolver(), NoDisturbController.SETTING_KEY_NO_DISTURB, i, ActivityManager.getCurrentUser());
    }
}
