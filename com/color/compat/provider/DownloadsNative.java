package com.color.compat.provider;

import android.net.Uri;
import androidx.annotation.RequiresApi;
import com.android.settingslib.SliceBroadcastRelay;
import com.color.inner.provider.DownloadsWrapper;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.oppo.music.provider.MediaUtil;

/* JADX INFO: loaded from: classes2.dex */
public class DownloadsNative {

    @RequiresApi(api = 29)
    public static Uri CONTENT_URI = DownloadsWrapper.Impl.CONTENT_URI;

    @RequiresApi(api = 29)
    public static String ACTION_DOWNLOAD_COMPLETED = "android.intent.action.DOWNLOAD_COMPLETED";

    @RequiresApi(api = 29)
    public static String COLUMN_URI = SliceBroadcastRelay.EXTRA_URI;

    @RequiresApi(api = 29)
    public static String COLUMN_APP_DATA = "entity";

    @RequiresApi(api = 29)
    public static String COLUMN_FILE_NAME_HINT = "hint";

    @RequiresApi(api = 29)
    public static String _DATA = MediaUtil.AudioThumb.AudioThumbColumns.DATA;

    @RequiresApi(api = 29)
    public static String COLUMN_MIME_TYPE = "mimetype";

    @RequiresApi(api = 29)
    public static String COLUMN_DESTINATION = "destination";

    @RequiresApi(api = 29)
    public static String COLUMN_VISIBILITY = "visibility";

    @RequiresApi(api = 29)
    public static String COLUMN_STATUS = "status";

    @RequiresApi(api = 29)
    public static String COLUMN_NOTIFICATION_PACKAGE = "notificationpackage";

    @RequiresApi(api = 29)
    public static String COLUMN_NOTIFICATION_CLASS = "notificationclass";

    @RequiresApi(api = 29)
    public static String COLUMN_REFERER = "referer";

    @RequiresApi(api = 29)
    public static String COLUMN_TITLE = ColorSearchIndexablesContract.RawData.COLUMN_TITLE;

    @RequiresApi(api = 29)
    public static String COLUMN_DESCRIPTION = "description";

    @RequiresApi(api = 29)
    public static int DESTINATION_FILE_URI = 4;

    @RequiresApi(api = 29)
    public static int VISIBILITY_VISIBLE_NOTIFY_COMPLETED = 1;

    private DownloadsNative() {
    }

    @RequiresApi(api = 29)
    public static boolean isStatusSuccess(int i) {
        return DownloadsWrapper.isStatusSuccess(i);
    }

    @RequiresApi(api = 29)
    public static boolean isStatusCompleted(int i) {
        return DownloadsWrapper.isStatusCompleted(i);
    }
}
