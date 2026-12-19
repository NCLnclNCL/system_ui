package com.coloros.systemui.common.helper;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import com.android.systemui.R;
import com.coloros.common.feature.FeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNotificationChannels {
    public static final String BLOCK_BANNER_CHANNEL = "BLOCK_BANNER";
    public static final String CHANNEL_DND_NOTICE = "channel_dnd_notice";
    public static final String CHANNEL_DND_STATUS_NOTICE = "channel_dnd_status_notice";
    public static final String ENVELOPE_CHANNEL = "ENVELOPE";
    public static final String REPAIRER_MODE_NOTICE = "repairer_mode_notice";

    public static void createAll(Context context, NotificationManager notificationManager) {
        if (!FeatureOption.isOppoVersionExp()) {
            notificationManager.createNotificationChannel(new NotificationChannel(ENVELOPE_CHANNEL, context.getString(R.string.envelope_settings_assit_name), 4));
        }
        notificationManager.createNotificationChannel(new NotificationChannel(BLOCK_BANNER_CHANNEL, context.getString(R.string.state_button_no_disturb), 4));
        if (notificationManager.getNotificationChannel(CHANNEL_DND_NOTICE) != null) {
            notificationManager.deleteNotificationChannel(CHANNEL_DND_NOTICE);
        }
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_DND_STATUS_NOTICE, context.getString(R.string.dnd_notice_channel_name), 4);
        notificationChannel.setVibrationPattern(null);
        notificationChannel.setSound(null, null);
        notificationManager.createNotificationChannel(notificationChannel);
        notificationManager.createNotificationChannel(new NotificationChannel(REPAIRER_MODE_NOTICE, context.getString(R.string.maintenance_space_status_notice), 4));
    }
}
