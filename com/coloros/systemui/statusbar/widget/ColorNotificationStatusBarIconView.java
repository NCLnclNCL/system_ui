package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.service.notification.StatusBarNotification;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.statusbar.StatusBarIconView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNotificationStatusBarIconView extends StatusBarIconView {
    static final String TAG = "ColorStatusBarIconView";
    public boolean mIsIconChanged;
    public boolean mLastNightMode;
    public boolean mNightMode;

    @Override // com.android.systemui.statusbar.StatusBarIconView
    public boolean set(StatusBarIcon statusBarIcon) {
        if (getStatusBarIcon() != null) {
            this.mIsIconChanged = true;
        }
        return super.set(statusBarIcon);
    }

    @Override // com.android.systemui.statusbar.StatusBarIconView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        this.mNightMode = (configuration.uiMode & 48) == 32;
        super.onConfigurationChanged(configuration);
    }

    public ColorNotificationStatusBarIconView(Context context, String str, StatusBarNotification statusBarNotification) {
        super(context, str, statusBarNotification);
        this.mNightMode = (context.getResources().getConfiguration().uiMode & 48) == 32;
        this.mLastNightMode = this.mNightMode;
    }
}
