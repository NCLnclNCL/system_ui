package com.coloros.systemui.qs.nodisturb;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.Settings;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.settings.CurrentUserTracker;
import com.coloros.systemui.common.helper.ColorNotificationChannels;
import com.coloros.systemui.common.util.NotificationID;

/* JADX INFO: loaded from: classes2.dex */
public class NoDisturbController {
    public static final String CANCEL_ACTION = "com.coloros.qs.nodisturbservice";
    public static final String SETTING_KEY_NO_DISTURB = "qs_no_disturb";
    private static final String TAG_NO_DISTURB = "no_disturb";
    private Callback mCallback;
    private Context mContext;
    private NotificationManager mNotificationManager;
    private final CurrentUserTracker mUserTracker;
    private ContentObserver mSettingKeyBlockBannerObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.nodisturb.NoDisturbController.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            if (NoDisturbController.this.mCallback != null) {
                NoDisturbController.this.updateNoDisturbStatus();
                NoDisturbController.this.mCallback.updateSettingblockBannerrIcon(NoDisturbController.this.checkBlockBannerStatus());
            }
        }
    };
    private final Handler mBackgroundHandler = new Handler((Looper) Dependency.get(Dependency.QS_BG_LOOPER));

    public interface Callback {
        void updateSettingblockBannerrIcon(boolean z);
    }

    public NoDisturbController(Context context) {
        this.mContext = context;
        this.mNotificationManager = (NotificationManager) context.getSystemService(NotificationManager.class);
        context.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(SETTING_KEY_NO_DISTURB), true, this.mSettingKeyBlockBannerObserver, -1);
        this.mUserTracker = new AnonymousClass1(context);
        this.mUserTracker.startTracking();
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.nodisturb.NoDisturbController$1, reason: invalid class name */
    class AnonymousClass1 extends CurrentUserTracker {
        AnonymousClass1(Context context) {
            super(context);
        }

        @Override // com.android.systemui.settings.CurrentUserTracker
        public void onUserSwitched(int i) {
            if (NoDisturbController.this.mCallback != null) {
                NoDisturbController.this.mBackgroundHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.nodisturb.-$$Lambda$NoDisturbController$1$T12JuFOjI6DMiVrjM0P-8-ektfg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onUserSwitched$0$NoDisturbController$1();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onUserSwitched$0$NoDisturbController$1() {
            NoDisturbController.this.updateNoDisturbStatus();
            NoDisturbController.this.mCallback.updateSettingblockBannerrIcon(NoDisturbController.this.checkBlockBannerStatus());
        }
    }

    private void sendNotification() {
        Notification.Builder ongoing = new Notification.Builder(this.mContext, ColorNotificationChannels.BLOCK_BANNER_CHANNEL).addAction(R.drawable.app_icon, this.mContext.getString(R.string.coloros_ep_notification_acticon), cancelNotificationIntent()).setSmallIcon(R.drawable.app_icon).setContentTitle(this.mContext.getString(R.string.coloros_ep_notification_title)).setStyle(new Notification.BigTextStyle()).setContentText(this.mContext.getString(R.string.coloros_ep_notification_message)).setOngoing(true);
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.notifyAsUser(TAG_NO_DISTURB, NotificationID.NOTIFCATION_ID_NO_DISTURB, ongoing.build(), UserHandle.CURRENT);
        }
    }

    private void cancelNotification() {
        this.mNotificationManager.cancelAsUser(TAG_NO_DISTURB, NotificationID.NOTIFCATION_ID_NO_DISTURB, UserHandle.CURRENT);
    }

    private PendingIntent cancelNotificationIntent() {
        return PendingIntent.getService(this.mContext, 2, new Intent(CANCEL_ACTION), 134217728);
    }

    public void addCallback(Callback callback) {
        this.mCallback = callback;
        if (this.mCallback != null) {
            updateNoDisturbStatus();
            this.mCallback.updateSettingblockBannerrIcon(checkBlockBannerStatus());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkBlockBannerStatus() {
        return Settings.Secure.getIntForUser(this.mContext.getContentResolver(), SETTING_KEY_NO_DISTURB, 0, ActivityManager.getCurrentUser()) == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNoDisturbStatus() {
        if (checkBlockBannerStatus()) {
            sendNotification();
        } else {
            cancelNotification();
        }
    }
}
