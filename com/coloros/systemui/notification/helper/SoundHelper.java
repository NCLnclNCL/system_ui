package com.coloros.systemui.notification.helper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.Prefs;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.util.NotificationConstants;
import com.coloros.systemui.notification.util.NotificationUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SoundHelper extends Helper {
    private static final String TAG = "Notification--SoundHelper";
    private BroadcastReceiver mBroadcastReceiver;

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.SoundHelper$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (LogUtil.sNormal) {
                Log.d(SoundHelper.TAG, "onReceive:" + intent.getAction());
            }
            if ("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED".equals(intent.getAction())) {
                ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$SoundHelper$1$qEqvlDsYSl5fpOoKxW8QNwWJWXA
                    @Override // java.lang.Runnable
                    public final void run() throws Throwable {
                        this.f$0.lambda$onReceive$0$SoundHelper$1();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onReceive$0$SoundHelper$1() throws Throwable {
            SoundHelper.this.saveNotificationSoundPath();
            SoundHelper.this.saveSmsNotificationSoundPath();
        }
    }

    public SoundHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mBroadcastReceiver = new AnonymousClass1();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveNotificationSoundPath() throws Throwable {
        try {
            String string = Settings.System.getString(this.mContext.getContentResolver(), "notification_sound");
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--saveNotificationSoundPath:uri:" + string);
            if (TextUtils.isEmpty(string)) {
                return;
            }
            String pathFromUri = NotificationUtil.getPathFromUri(this.mContext, Uri.parse(string));
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--saveNotificationSoundPath:path:" + pathFromUri);
            if (TextUtils.isEmpty(pathFromUri)) {
                return;
            }
            if (NotificationUtil.isExternalFile(string)) {
                pathFromUri = NotificationUtil.copyFileToPrivateDir(this.mContext, pathFromUri);
                Log.d(TAG, "Notification--saveNotificationSoundPath--copyFileToPrivateDir:" + pathFromUri);
                if (TextUtils.isEmpty(pathFromUri)) {
                    return;
                }
            }
            Prefs.putString(this.mContext, NotificationConstants.NOTIFICATION_SOUND_PATH, pathFromUri);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--saveNotificationSoundPath--e:" + e.getMessage(), e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSmsNotificationSoundPath() throws Throwable {
        try {
            String string = Settings.System.getString(this.mContext.getContentResolver(), ColorSettings.System.OPPO_SMS_NOTIFICATION_SOUND);
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--saveSmsNotificationSoundPath--uri:" + string);
            if (TextUtils.isEmpty(string)) {
                return;
            }
            String pathFromUri = NotificationUtil.getPathFromUri(this.mContext, Uri.parse(string));
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--saveSmsNotificationSoundPath--path:" + pathFromUri);
            if (TextUtils.isEmpty(pathFromUri)) {
                return;
            }
            if (NotificationUtil.isExternalFile(string)) {
                pathFromUri = NotificationUtil.copyFileToPrivateDir(this.mContext, pathFromUri);
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--saveSmsNotificationSoundPath--copyFileToPrivateDir:" + pathFromUri);
                if (TextUtils.isEmpty(pathFromUri)) {
                    return;
                }
            }
            Prefs.putString(this.mContext, NotificationConstants.MEDIA_AUDIO_PATH + string, pathFromUri);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--saveSmsNotificationSoundPath--e:" + e.getMessage(), e);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.SoundHelper$2, reason: invalid class name */
    class AnonymousClass2 extends ContentObserver {
        AnonymousClass2(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, SoundHelper.TAG, "Notification--onChange--notification_sound--selfChange:" + z);
            ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$SoundHelper$2$Wgslaqp7PeF60vQNTF8zXA8F6P4
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    this.f$0.lambda$onChange$0$SoundHelper$2();
                }
            });
        }

        public /* synthetic */ void lambda$onChange$0$SoundHelper$2() throws Throwable {
            SoundHelper.this.saveNotificationSoundPath();
        }
    }

    @Override // com.coloros.systemui.notification.helper.Helper
    public void initHelper(Handler handler) {
        try {
            this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("notification_sound"), true, new AnonymousClass2(handler));
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--notification_sound--e:" + e.getMessage(), e);
        }
        try {
            this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(ColorSettings.System.OPPO_SMS_NOTIFICATION_SOUND), true, new AnonymousClass3(handler));
        } catch (Exception e2) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--notification_sound--e:" + e2.getMessage(), e2);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.SoundHelper$3, reason: invalid class name */
    class AnonymousClass3 extends ContentObserver {
        AnonymousClass3(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, SoundHelper.TAG, "Notification--onChange--oppo_sms_notification_sound--selfChange:" + z);
            ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$SoundHelper$3$hseb69yZwpbUzJw9ibEFJOz4FdE
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    this.f$0.lambda$onChange$0$SoundHelper$3();
                }
            });
        }

        public /* synthetic */ void lambda$onChange$0$SoundHelper$3() throws Throwable {
            SoundHelper.this.saveSmsNotificationSoundPath();
        }
    }
}
