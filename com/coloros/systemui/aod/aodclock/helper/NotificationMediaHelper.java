package com.coloros.systemui.aod.aodclock.helper;

import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.text.TextUtils;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.NotificationMediaManager;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationMediaHelper {
    private static NotificationMediaHelper sMediaHelper;
    private final NotificationMediaManager mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);

    private NotificationMediaHelper() {
    }

    public static NotificationMediaHelper getInstance() {
        if (sMediaHelper == null) {
            sMediaHelper = new NotificationMediaHelper();
        }
        return sMediaHelper;
    }

    public void addMetadataCallback(NotificationMediaManager.MediaListener mediaListener) {
        NotificationMediaManager notificationMediaManager = this.mMediaManager;
        if (notificationMediaManager != null) {
            notificationMediaManager.addCallback(mediaListener);
        }
    }

    public void removeMetadataCallback(NotificationMediaManager.MediaListener mediaListener) {
        NotificationMediaManager notificationMediaManager = this.mMediaManager;
        if (notificationMediaManager != null) {
            notificationMediaManager.removeCallback(mediaListener);
        }
    }

    public boolean isCurrentMediaSessionNotification(String str) {
        return TextUtils.equals(getMediaNotificationKey(), str);
    }

    public String getMediaNotificationKey() {
        return this.mMediaManager.getMediaNotificationKey();
    }

    public boolean hasMediaSessionNotification() {
        return this.mMediaManager.getMediaMetadata() != null;
    }

    public MediaMetadata getMediaMetadata() {
        return this.mMediaManager.getMediaMetadata();
    }

    public Icon getMediaMetaIcon() {
        return this.mMediaManager.getMediaIcon();
    }
}
