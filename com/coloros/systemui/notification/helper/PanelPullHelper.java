package com.coloros.systemui.notification.helper;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.statusbar.common.observer.StatusBarExpandableObserver;
import com.coloros.systemui.common.helper.StatusBarStateHelper;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.proxy.NotificationSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class PanelPullHelper extends Helper {
    private static final String PANEL_ENABLED_ACTION = "oppo.intent.action.SUI_PANEL_ENABLE";
    public static final String SETTINGS_PANEL_BAR_EXPANDABLE = "panel_bar_expandable";
    private static final String TAG = "Notification--PanelEnabledHelper";
    private boolean mDisablePullStatusBar;
    private boolean mHomePressed;
    private PanelEnableCallback mPanelEnableCallback;
    private PanelPullEnableObserver mPanelEnableStateObserver;
    private StatusBar mStatusBar;

    public interface PanelEnableCallback {
        void notifyEnable();
    }

    public PanelPullHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mDisablePullStatusBar = false;
        this.mHomePressed = false;
        this.mPanelEnableStateObserver = new PanelPullEnableObserver() { // from class: com.coloros.systemui.notification.helper.PanelPullHelper.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                PanelPullHelper panelPullHelper = PanelPullHelper.this;
                panelPullHelper.mDisablePullStatusBar = NotificationSettingsValueProxy.getPanelDisableWhenLock(panelPullHelper.mContext);
            }
        };
        this.mStatusBar = notificationCenterManager.getStatusBar();
        this.mPanelEnableStateObserver.registerForUserSwitch(this.mContext, false);
        this.mDisablePullStatusBar = NotificationSettingsValueProxy.getPanelDisableWhenLock(this.mContext);
    }

    public boolean getDisablePullStatusBar() {
        return (getDisablePullStatusBarOnShade() || StatusBarExpandableObserver.getInstance().isStatusBarExpandDisableMode()) && StatusBarStateHelper.getBarState() == 1;
    }

    public boolean getDisablePullStatusBarOnShade() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--getDisablePullStatusBar:" + this.mDisablePullStatusBar + ",mStatusBar.isKeyguardSecure():" + this.mStatusBar.isKeyguardSecure() + ",hasKeyguardView:" + com.coloros.systemui.common.helper.KeyguardHelper.hasSecurityKeyguard());
        return this.mDisablePullStatusBar && this.mStatusBar.isKeyguardSecure() && com.coloros.systemui.common.helper.KeyguardHelper.hasSecurityKeyguard();
    }

    public boolean panelsEnabled() {
        return this.mStatusBar.panelsEnabled();
    }

    public void initPanelEnableCallback() {
        if (this.mStatusBar.panelsEnabled()) {
            Log.d(TAG, "Notification--initPanelEnableCallback: already enabled");
            sendPanelEnableBroadcast();
        } else {
            Log.d(TAG, "Notification--initPanelEnableCallback");
            this.mPanelEnableCallback = new PanelEnableCallback() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$eCDeEG44yvkLPvXX6pTgZK0rA_k
                @Override // com.coloros.systemui.notification.helper.PanelPullHelper.PanelEnableCallback
                public final void notifyEnable() {
                    this.f$0.sendPanelEnableBroadcast();
                }
            };
        }
    }

    public void sendPanelEnableBroadcast() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--send panel enable broadcast");
        Intent intent = new Intent(PANEL_ENABLED_ACTION);
        intent.setPackage("com.coloros.backuprestore");
        this.mContext.sendBroadcast(intent, "oppo.permission.OPPO_COMPONENT_SAFE");
    }

    public PanelEnableCallback getPanelEnableCallback() {
        return this.mPanelEnableCallback;
    }

    public void setPanelEnableCallback(PanelEnableCallback panelEnableCallback) {
        this.mPanelEnableCallback = panelEnableCallback;
    }

    public void setHomePressed(boolean z) {
        this.mHomePressed = z;
    }

    public boolean getHomePressed() {
        return this.mHomePressed;
    }

    private class PanelPullEnableObserver extends AbstractObserver {
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected String getKey() {
            return "oppo_status_bar_enable_when_lock";
        }

        private PanelPullEnableObserver() {
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected Uri getUri(Context context) {
            return MultiUserContentHelper.getSystemUri(this.mKey);
        }
    }
}
