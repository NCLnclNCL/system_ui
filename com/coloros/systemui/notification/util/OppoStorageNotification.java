package com.coloros.systemui.notification.util;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Message;
import android.os.UserHandle;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.os.storage.VolumeInfo;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class OppoStorageNotification extends SystemUI {
    private static final String ACTION_BAD_STORAGE = "oppo.intent.action.BAD_STORAGE_NOTICE";
    private static final String ACTION_DO_UNMOUNT = "com.oppo.storage.unmount";
    private static final int EXTERNAL_SD_TYPE = 1;
    private static final int MSG_BAD_REMOVAL = 7;
    private static final int MSG_CHECKING = 1;
    private static final int MSG_EJECT = 8;
    private static final int MSG_MOUNTED = 4;
    private static final int MSG_MOUNTED_RO = 2;
    private static final int MSG_REMOVED = 6;
    private static final int MSG_UNMOUNTABLE = 3;
    private static final int MSG_UNMOUNTED = 5;
    private static final String PACKAGE_NAME = "package_name";
    private static final int SD_CARD_ID = 1;
    private static final String SD_TYPE = "SD_TYPE";
    private static final String SETTING_OTG_ENABLED = "OTG_ENABLED";
    private static final String STORAGE_TYPE = "storage_type";
    private static final String TAG = "OppoStorageNotification";
    private static final String TYPE_OF_SDCARD = "sdcard";
    private static final int USB_STORAGE_ID = 2;
    private NotificationManager mNotificationManager;
    private StorageManager mStorageManager;
    private BroadcastReceiver mDoUnmountReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            StorageVolume storageVolume = (StorageVolume) intent.getParcelableExtra("android.os.storage.extra.STORAGE_VOLUME");
            if (storageVolume == null) {
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "receive unmount action for null volume");
                return;
            }
            LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "receive unmount action for :" + storageVolume);
            OppoStorageNotification.this.mNotificationManager.cancelAsUser(storageVolume.getId(), OppoStorageNotification.this.isSd(storageVolume) ? 1 : 2, UserHandle.ALL);
            unmount(storageVolume.getId());
        }

        /* JADX WARN: Type inference failed for: r0v0, types: [com.coloros.systemui.notification.util.OppoStorageNotification$1$1] */
        private void unmount(final String str) {
            new Thread() { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.1.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    try {
                        OppoStorageNotification.this.mStorageManager.unmount(str);
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "unmount wrong!" + e.getMessage());
                    } catch (Exception e2) {
                        LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "unmount exception wrong!" + e2.getMessage());
                    }
                }
            }.start();
        }
    };
    private BroadcastReceiver mReadOnlyReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            String stringExtra = intent.getStringExtra(OppoStorageNotification.STORAGE_TYPE);
            String stringExtra2 = intent.getStringExtra("package_name");
            boolean zEquals = OppoStorageNotification.TYPE_OF_SDCARD.equals(stringExtra);
            LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "ReadOnlyReceiver receive action:" + action + ", type:" + stringExtra + ", caller:" + stringExtra2);
            if (action.equals(OppoStorageNotification.ACTION_BAD_STORAGE) && zEquals) {
                findSdcardAndSendNotification();
            } else {
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "only support sdcard bad storage notification from other app");
            }
        }

        private void findSdcardAndSendNotification() {
            for (StorageVolume storageVolume : OppoStorageNotification.this.mStorageManager.getStorageVolumes()) {
                if (OppoStorageNotification.this.isSd(storageVolume)) {
                    OppoStorageNotification.this.onVolumeReadOnlySdcard(storageVolume);
                    return;
                }
            }
            LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "Receiver ReadOnly from other app, but no sdcard in SM");
        }
    };
    private Handler mHandler = new Handler() { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.obj instanceof StorageVolume) {
                StorageVolume storageVolume = (StorageVolume) message.obj;
                switch (message.what) {
                    case 1:
                        OppoStorageNotification.this.onVolumeChecking(storageVolume);
                        break;
                    case 2:
                        OppoStorageNotification.this.onVolumeReadOnly(storageVolume);
                        break;
                    case 3:
                        OppoStorageNotification.this.onVolumeUnmountable(storageVolume);
                        break;
                    case 4:
                        OppoStorageNotification.this.onVolumeMounted(storageVolume);
                        break;
                    case 5:
                        OppoStorageNotification.this.onVolumeUnmounted(storageVolume);
                        break;
                    case 6:
                        OppoStorageNotification.this.onVolumeRemoved(storageVolume);
                        break;
                    case 7:
                        OppoStorageNotification.this.onVolumeBadRemoval(storageVolume);
                        break;
                    case 8:
                        OppoStorageNotification.this.onVolumeEject(storageVolume);
                        break;
                }
            }
            LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "no StorageVolume");
        }
    };
    private BroadcastReceiver mStorageStateReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            StorageVolume storageVolume = (StorageVolume) intent.getParcelableExtra("android.os.storage.extra.STORAGE_VOLUME");
            if (storageVolume == null) {
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "volume is null!");
                return;
            }
            if (isInternalStorage(storageVolume)) {
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "inner sdcard!");
                return;
            }
            if (!storageVolume.isEmulated()) {
                if (OppoStorageNotification.this.isOtgDisabledInGovernmentEnterpriseVersion()) {
                    LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "OTG is disabled in GEV, RETURN !");
                    return;
                }
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "receive action = " + action + ", volume = " + storageVolume.dump());
                if ("android.intent.action.MEDIA_CHECKING".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(1, storageVolume).sendToTarget();
                    return;
                }
                if ("android.intent.action.MEDIA_MOUNTED_RO".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(2, storageVolume).sendToTarget();
                    return;
                }
                if ("android.intent.action.MEDIA_UNMOUNTABLE".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(3, storageVolume).sendToTarget();
                    return;
                }
                if ("android.intent.action.MEDIA_MOUNTED".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(4, storageVolume).sendToTarget();
                    return;
                }
                if ("android.intent.action.MEDIA_UNMOUNTED".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(5, storageVolume).sendToTarget();
                    return;
                }
                if ("android.intent.action.MEDIA_REMOVED".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(6, storageVolume).sendToTarget();
                    return;
                } else if ("android.intent.action.MEDIA_BAD_REMOVAL".equals(action)) {
                    OppoStorageNotification.this.mHandler.obtainMessage(7, storageVolume).sendToTarget();
                    return;
                } else {
                    if ("android.intent.action.MEDIA_EJECT".equals(action)) {
                        OppoStorageNotification.this.mHandler.obtainMessage(8, storageVolume).sendToTarget();
                        return;
                    }
                    return;
                }
            }
            LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "Emulated storage!");
        }

        private boolean isInternalStorage(StorageVolume storageVolume) {
            return "/storage/sdcard0".equals(storageVolume.getPath());
        }
    };
    private final ContentObserver mOtgObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.notification.util.OppoStorageNotification.5
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            if (OppoStorageNotification.this.isOtgDisable()) {
                LogUtil.normal(LogUtil.TAG_COMMON, OppoStorageNotification.TAG, "OtgEnableObserver receive disable.");
                OppoStorageNotification.this.cancelAllOtgNotifications();
            }
        }
    };

    @Override // com.android.systemui.SystemUI
    public void start() {
        Log.d(TAG, "start: oppostoragenotificationsdddddd");
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        this.mStorageManager = (StorageManager) this.mContext.getSystemService(StorageManager.class);
        initReceiver();
    }

    private void initReceiver() {
        registerDoUnmountReceiver();
        registerStorageStateReceiver();
        registerOtherAppsRoReceiver();
        if (NotificationFeatureOption.isOppoBusinessCustomSupport()) {
            registerOtgContentObserver();
        }
    }

    private void registerDoUnmountReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_DO_UNMOUNT);
        this.mContext.registerReceiverAsUser(this.mDoUnmountReceiver, UserHandle.ALL, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void registerStorageStateReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.MEDIA_CHECKING");
        intentFilter.addAction("android.intent.action.MEDIA_MOUNTED_RO");
        intentFilter.addAction("android.intent.action.MEDIA_MOUNTED");
        intentFilter.addAction("android.intent.action.MEDIA_UNMOUNTED");
        intentFilter.addAction("android.intent.action.MEDIA_REMOVED");
        intentFilter.addAction("android.intent.action.MEDIA_BAD_REMOVAL");
        intentFilter.addAction("android.intent.action.MEDIA_UNMOUNTABLE");
        intentFilter.addAction("android.intent.action.MEDIA_EJECT");
        intentFilter.addDataScheme("file");
        this.mContext.registerReceiverAsUser(this.mStorageStateReceiver, UserHandle.ALL, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void registerOtherAppsRoReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_BAD_STORAGE);
        this.mContext.registerReceiverAsUser(this.mReadOnlyReceiver, UserHandle.ALL, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void registerOtgContentObserver() {
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(SETTING_OTG_ENABLED), false, this.mOtgObserver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeBadRemoval(StorageVolume storageVolume) {
        this.mNotificationManager.cancelAsUser(storageVolume.getId(), isSd(storageVolume) ? 1 : 2, UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeRemoved(StorageVolume storageVolume) {
        this.mNotificationManager.cancelAsUser(storageVolume.getId(), isSd(storageVolume) ? 1 : 2, UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeUnmounted(StorageVolume storageVolume) {
        this.mNotificationManager.cancelAsUser(storageVolume.getId(), isSd(storageVolume) ? 1 : 2, UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeEject(StorageVolume storageVolume) {
        this.mNotificationManager.cancelAsUser(storageVolume.getId(), isSd(storageVolume) ? 1 : 2, UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeMounted(StorageVolume storageVolume) {
        if (isSd(storageVolume)) {
            this.mNotificationManager.cancelAsUser(storageVolume.getId(), 1, UserHandle.ALL);
        } else {
            onVolumeMountedUsbStorage(storageVolume);
        }
    }

    private void onVolumeMountedUsbStorage(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.oppo_safe_umount_usbdevices_message), this.mContext.getString(R.string.oppo_usbdevices_connected_title), R.drawable.oppo_stat_sys_otg);
        builder.setOngoing(true);
        builder.setContentIntent(buildUnmountPendingIntent(storageVolume));
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 2, builder.build(), UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeReadOnly(StorageVolume storageVolume) {
        if (isSd(storageVolume)) {
            onVolumeReadOnlySdcard(storageVolume);
        } else {
            onVolumeReadOnlyUsbStorage(storageVolume);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeReadOnlySdcard(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.oppo_sdcard_connected_error_title), this.mContext.getString(R.string.oppo_sdcard_connected_error_summary), R.drawable.oppo_stat_notify_sdcard_normal);
        builder.setAutoCancel(true);
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 1, builder.build(), UserHandle.ALL);
    }

    private void onVolumeReadOnlyUsbStorage(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.oppo_usb_storage_connected_error_title), this.mContext.getString(R.string.oppo_usb_storage_connected_error_summary), R.drawable.oppo_stat_notify_usb_storage_normal);
        builder.setAutoCancel(true);
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 2, builder.build(), UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeChecking(StorageVolume storageVolume) {
        if (isSd(storageVolume)) {
            onVolumeCheckingSdcard(storageVolume);
        } else {
            onVolumeCheckingUsbStorage(storageVolume);
        }
    }

    private void onVolumeCheckingSdcard(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.ext_media_sdcard_checking_notification_title), this.mContext.getString(R.string.ext_media_sdcard_checking_notification_message), R.drawable.oppo_stat_notify_sdcard_normal);
        builder.setOngoing(true);
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 1, builder.build(), UserHandle.ALL);
    }

    private void onVolumeCheckingUsbStorage(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.ext_media_usb_storage_checking_notification_title), this.mContext.getString(R.string.ext_media_usb_storage_checking_notification_message), R.drawable.oppo_stat_notify_usb_storage_normal);
        builder.setOngoing(true);
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 2, builder.build(), UserHandle.ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVolumeUnmountable(StorageVolume storageVolume) {
        if (isSd(storageVolume)) {
            onVolumeUnmountableSdcard(storageVolume);
        } else {
            onVolumeUnmountableUsbStorage(storageVolume);
        }
    }

    private void onVolumeUnmountableSdcard(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.ext_media_sdcard_unmountable_notification_title), this.mContext.getString(R.string.ext_media_sdcard_unmountable_notification_message), R.drawable.oppo_stat_notify_sdcard_normal);
        builder.setAutoCancel(true);
        builder.setContentIntent(buildFormatContentIntent(storageVolume));
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 1, builder.build(), UserHandle.ALL);
    }

    private PendingIntent buildFormatContentIntent(StorageVolume storageVolume) {
        VolumeInfo volumeInfoFindVolumeById = this.mStorageManager.findVolumeById(storageVolume.getId());
        if (volumeInfoFindVolumeById == null) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "build format intent wrong, vol is null");
            return null;
        }
        Intent intent = new Intent("com.android.settings.MEDIA_FORMAT");
        intent.putExtra("diskId", volumeInfoFindVolumeById.getDiskId());
        intent.putExtra(SD_TYPE, 1);
        return PendingIntent.getActivity(this.mContext, 0, intent, 0);
    }

    private void onVolumeUnmountableUsbStorage(StorageVolume storageVolume) {
        Notification.Builder builder = getBuilder(this.mContext.getString(R.string.ext_media_usbstorage_unmountable_notification_title), this.mContext.getString(R.string.ext_media_usbstorage_unmountable_notification_message), R.drawable.oppo_stat_notify_sdcard_usb);
        builder.setAutoCancel(true);
        this.mNotificationManager.notifyAsUser(storageVolume.getId(), 2, builder.build(), UserHandle.ALL);
    }

    private boolean isSd(String str) {
        return str.contains("179:");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSd(StorageVolume storageVolume) {
        boolean zCheckSd = checkSd(storageVolume);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "Storage is sd card :" + zCheckSd);
        return zCheckSd;
    }

    private boolean isSd(VolumeInfo volumeInfo) {
        boolean zCheckSd = checkSd(volumeInfo);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "Vol is sd card :" + zCheckSd);
        return zCheckSd;
    }

    private boolean checkSd(StorageVolume storageVolume) {
        VolumeInfo volumeInfoFindVolumeById = this.mStorageManager.findVolumeById(storageVolume.getId());
        if (volumeInfoFindVolumeById == null || volumeInfoFindVolumeById.getDisk() == null) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "can't find Volume or disk");
            return isSd(storageVolume.getId());
        }
        return volumeInfoFindVolumeById.getDisk().isSd();
    }

    private boolean checkSd(VolumeInfo volumeInfo) {
        if (volumeInfo == null) {
            return false;
        }
        if (volumeInfo.getDisk() == null) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "can't find Volume's disk");
            return isSd(volumeInfo.getId());
        }
        return volumeInfo.getDisk().isSd();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isOtgDisable() {
        return Settings.Secure.getInt(this.mContext.getContentResolver(), SETTING_OTG_ENABLED, 1) == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelAllOtgNotifications() {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "cancel all otg notifications.");
        for (VolumeInfo volumeInfo : this.mStorageManager.getVolumes()) {
            if (!isSd(volumeInfo) && volumeInfo.type == 0) {
                this.mNotificationManager.cancelAsUser(volumeInfo.getId(), 2, UserHandle.ALL);
            }
        }
    }

    private PendingIntent buildUnmountPendingIntent(StorageVolume storageVolume) {
        Intent intent = new Intent(ACTION_DO_UNMOUNT);
        intent.putExtra("android.os.storage.extra.STORAGE_VOLUME", storageVolume);
        return PendingIntent.getBroadcast(this.mContext, storageVolume.getId().hashCode(), intent, 268435456);
    }

    private Notification.Builder getBuilder(CharSequence charSequence, CharSequence charSequence2, int i) {
        Notification.Builder category = new Notification.Builder(this.mContext, NotificationChannels.STORAGE).setSmallIcon(i).setContentTitle(charSequence).setTicker(charSequence).setShowWhen(true).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM);
        if (!TextUtils.isEmpty(charSequence2)) {
            category.setContentText(charSequence2);
        }
        return category;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isOtgDisabledInGovernmentEnterpriseVersion() {
        return NotificationFeatureOption.isOppoBusinessCustomSupport() && isOtgDisable();
    }
}
