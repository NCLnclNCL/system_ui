package com.android.systemui.statusbar.notification.row.wrapper;

import android.app.Notification;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.android.internal.graphics.ColorUtils;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationCustomViewWrapper extends NotificationViewWrapper {
    private static final int VIEW_INVERT_KEEP = 1;
    private static final int VIEW_INVERT_STATE = -1;
    private boolean mIsLegacy;
    private boolean mIsNeedUpdatePadding;
    private int mLegacyColor;

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    protected boolean shouldClearBackgroundOnReapply() {
        return false;
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public boolean shouldClipToRounding(boolean z, boolean z2) {
        return true;
    }

    protected NotificationCustomViewWrapper(Context context, View view, ExpandableNotificationRow expandableNotificationRow) {
        super(context, view, expandableNotificationRow);
        boolean z = false;
        this.mIsNeedUpdatePadding = false;
        this.mLegacyColor = expandableNotificationRow.getContext().getColor(R.color.notification_legacy_background_color);
        if (expandableNotificationRow.getStatusBarNotification() != null) {
            Notification notification = expandableNotificationRow.getStatusBarNotification().getNotification();
            if (notification != null && notification.contentView != null && notification.bigContentView != null) {
                z = true;
            }
            this.mIsNeedUpdatePadding = z;
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper, com.android.systemui.statusbar.TransformableView
    public void setVisible(boolean z) {
        super.setVisible(z);
        this.mView.setAlpha(z ? 1.0f : 0.0f);
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public void onContentUpdated(ExpandableNotificationRow expandableNotificationRow) {
        super.onContentUpdated(expandableNotificationRow);
        if (needsInversion(this.mBackgroundColor, this.mView)) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                setViewInvert(this.mView, 1);
            } else {
                invertViewLuminosity(this.mView);
            }
            float[] fArr = {0.0f, 0.0f, 0.0f};
            ColorUtils.colorToHSL(this.mBackgroundColor, fArr);
            if (this.mBackgroundColor == 0 || fArr[2] <= 0.5d) {
                return;
            }
            fArr[2] = 1.0f - fArr[2];
            this.mBackgroundColor = ColorUtils.HSLToColor(fArr);
        }
    }

    private void setViewInvert(View view, int i) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        if (i == 1) {
            invertViewLuminosity(view);
            i = -1;
        }
        int i2 = 0;
        while (true) {
            ViewGroup viewGroup = (ViewGroup) view;
            if (i2 >= viewGroup.getChildCount()) {
                return;
            }
            View childAt = viewGroup.getChildAt(i2);
            if (childAt instanceof ViewGroup) {
                setViewInvert(childAt, i);
            } else if ((childAt instanceof ImageView) && i == -1 && !childAt.isForceDarkAllowed()) {
                invertViewLuminosity(childAt);
            }
            i2++;
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public int getCustomBackgroundColor() {
        int customBackgroundColor = super.getCustomBackgroundColor();
        return (customBackgroundColor == 0 && this.mIsLegacy) ? this.mLegacyColor : customBackgroundColor;
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public void setLegacy(boolean z) {
        super.setLegacy(z);
        this.mIsLegacy = z;
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public boolean isNeedUpdatePadding() {
        return this.mIsNeedUpdatePadding;
    }
}
