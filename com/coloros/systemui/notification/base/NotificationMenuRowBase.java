package com.coloros.systemui.notification.base;

import android.content.Context;
import android.content.res.Resources;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin;
import com.android.systemui.statusbar.notification.row.NotificationMenuRow;
import com.coloros.systemui.notification.view.NotificationDelete;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationMenuRowBase {
    protected NotificationMenuRowPlugin.MenuItem mDeleteItem;

    protected static NotificationMenuRowPlugin.MenuItem createDeleteItem(Context context) {
        Resources resources = context.getResources();
        return new NotificationMenuRow.NotificationMenuItem(context, resources.getString(R.string.notification_menu_delete_description), new NotificationDelete(context), R.drawable.ic_delete);
    }
}
