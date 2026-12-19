package com.android.systemui.statusbar;

import android.content.Context;
import android.content.Intent;
import android.service.notification.StatusBarNotification;
import android.util.FeatureFlagUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import com.android.settingslib.media.MediaOutputSliceConstants;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class MediaTransferManager {
    private final Context mContext;
    private final View.OnClickListener mOnClickHandler = new View.OnClickListener() { // from class: com.android.systemui.statusbar.MediaTransferManager.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (handleMediaTransfer(view)) {
            }
        }

        private boolean handleMediaTransfer(View view) {
            if (view.findViewById(ResourceUtil.android_id_media_seamless) == null) {
                return false;
            }
            MediaTransferManager.this.mActivityStarter.startActivity(new Intent().setAction(MediaOutputSliceConstants.ACTION_MEDIA_OUTPUT).putExtra(MediaOutputSliceConstants.EXTRA_PACKAGE_NAME, getNotificationForParent(view.getParent()).getPackageName()), false, true, 268468224);
            return true;
        }

        private StatusBarNotification getNotificationForParent(ViewParent viewParent) {
            while (viewParent != null) {
                if (viewParent instanceof ExpandableNotificationRow) {
                    return ((ExpandableNotificationRow) viewParent).getStatusBarNotification();
                }
                viewParent = viewParent.getParent();
            }
            return null;
        }
    };
    private final ActivityStarter mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);

    public MediaTransferManager(Context context) {
        this.mContext = context;
    }

    public void applyMediaTransferView(ViewGroup viewGroup, NotificationEntry notificationEntry) {
        View viewFindViewById;
        if (FeatureFlagUtils.isEnabled(this.mContext, "settings_seamless_transfer") && (viewFindViewById = viewGroup.findViewById(ResourceUtil.android_id_media_seamless)) != null) {
            viewFindViewById.setVisibility(0);
            viewFindViewById.setOnClickListener(this.mOnClickHandler);
        }
    }
}
