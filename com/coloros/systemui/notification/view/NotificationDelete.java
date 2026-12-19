package com.coloros.systemui.notification.view;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import com.android.systemui.statusbar.notification.row.NotificationGuts;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationDelete extends LinearLayout implements NotificationGuts.GutsContent, View.OnClickListener {
    private NotificationGuts mGutsContainer;

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public int getActualHeight() {
        return 0;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public View getContentView() {
        return this;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean handleCloseControls(boolean z, boolean z2) {
        return false;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean shouldBeSaved() {
        return false;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean willBeRemoved() {
        return false;
    }

    public NotificationDelete(Context context) {
        super(context);
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public void setGutsParent(NotificationGuts notificationGuts) {
        this.mGutsContainer = notificationGuts;
    }
}
