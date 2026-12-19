package com.android.systemui.statusbar.policy;

import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.ConnectivityManager;
import android.net.NetworkScoreManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import com.android.internal.annotations.VisibleForTesting;
import com.android.settingslib.wifi.WifiStatusTracker;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import com.coloros.systemui.statusbar.policy.WifiSignalControllerEx;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class WifiSignalController extends SignalController<WifiState, SignalController.IconGroup> {
    private final String RSSI_LEVEL;
    private final SignalController.IconGroup mDefaultWifiIconGroup;
    private final boolean mHasMobileData;
    ContentObserver mRssiChangeObserver;
    private final SignalController.IconGroup mWifi4IconGroup;
    private final SignalController.IconGroup mWifi5IconGroup;
    private final SignalController.IconGroup mWifi6IconGroup;
    private final WifiStatusTracker mWifiTracker;

    public WifiSignalController(Context context, boolean z, CallbackHandler callbackHandler, NetworkControllerImpl networkControllerImpl, WifiManager wifiManager) {
        super("WifiSignalController", context, 1, callbackHandler, networkControllerImpl);
        this.RSSI_LEVEL = "rssi_level";
        this.mRssiChangeObserver = new ContentObserver(new Handler()) { // from class: com.android.systemui.statusbar.policy.WifiSignalController.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z2) {
                int i = Settings.System.getInt(WifiSignalController.this.mContext.getContentResolver(), "rssi_level", 0);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, WifiSignalController.this.mTag, "mRssiChangeObserver onChange: rssi_level = " + i + " current level = " + ((WifiState) WifiSignalController.this.mCurrentState).level);
                if (i < 0 || i > 4 || i == ((WifiState) WifiSignalController.this.mCurrentState).level) {
                    return;
                }
                ((WifiState) WifiSignalController.this.mCurrentState).level = i;
                WifiSignalController.this.notifyListenersIfNecessary();
            }
        };
        this.mWifiTracker = new WifiStatusTracker(this.mContext, wifiManager, (NetworkScoreManager) context.getSystemService(NetworkScoreManager.class), (ConnectivityManager) context.getSystemService(ConnectivityManager.class), new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$WifiSignalController$AffzGdHvQakHA4bIzi_tW1MVLCY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.handleStatusUpdated();
            }
        });
        this.mWifiTracker.setListening(true);
        this.mHasMobileData = z;
        if (wifiManager != null) {
            wifiManager.registerTrafficStateCallback(new WifiTrafficStateCallback(), null);
        }
        this.mDefaultWifiIconGroup = new SignalController.IconGroup("Wi-Fi Icons", ColorOSFeatureOption.isOppoSystemuiNetworkUi() ? ColorSignalIcons.OPPO_WIFI_SIGNAL_STRENGTH : WifiIcons.WIFI_SIGNAL_STRENGTH, WifiIcons.QS_WIFI_SIGNAL_STRENGTH, AccessibilityContentDescriptions.WIFI_CONNECTION_STRENGTH, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, AccessibilityContentDescriptions.WIFI_NO_CONNECTION);
        this.mWifi4IconGroup = new SignalController.IconGroup("Wi-Fi 4 Icons", WifiIcons.WIFI_4_SIGNAL_STRENGTH, WifiIcons.QS_WIFI_4_SIGNAL_STRENGTH, AccessibilityContentDescriptions.WIFI_CONNECTION_STRENGTH, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, AccessibilityContentDescriptions.WIFI_NO_CONNECTION);
        this.mWifi5IconGroup = new SignalController.IconGroup("Wi-Fi 5 Icons", WifiIcons.WIFI_5_SIGNAL_STRENGTH, WifiIcons.QS_WIFI_5_SIGNAL_STRENGTH, AccessibilityContentDescriptions.WIFI_CONNECTION_STRENGTH, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, AccessibilityContentDescriptions.WIFI_NO_CONNECTION);
        this.mWifi6IconGroup = new SignalController.IconGroup("Wi-Fi 6 Icons", WifiIcons.WIFI_6_SIGNAL_STRENGTH, WifiIcons.QS_WIFI_6_SIGNAL_STRENGTH, AccessibilityContentDescriptions.WIFI_CONNECTION_STRENGTH, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, WifiIcons.WIFI_NO_NETWORK, WifiIcons.QS_WIFI_NO_NETWORK, AccessibilityContentDescriptions.WIFI_NO_CONNECTION);
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("rssi_level"), true, this.mRssiChangeObserver);
        WifiState wifiState = (WifiState) this.mCurrentState;
        WifiState wifiState2 = (WifiState) this.mLastState;
        SignalController.IconGroup iconGroup = this.mDefaultWifiIconGroup;
        wifiState2.iconGroup = iconGroup;
        wifiState.iconGroup = iconGroup;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.statusbar.policy.SignalController
    public WifiState cleanState() {
        return new WifiState();
    }

    void refreshLocale() {
        this.mWifiTracker.refreshLocale();
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public void notifyListeners(NetworkController.SignalCallback signalCallback) {
        this.mContext.getResources().getBoolean(R.bool.config_showWifiIndicatorWhenEnabled);
        boolean z = !ColorOSFeatureOption.isOppoSystemuiNetworkUi() ? !((WifiState) this.mCurrentState).enabled || (!((WifiState) this.mCurrentState).connected && this.mHasMobileData) : !((WifiState) this.mCurrentState).enabled || ((!((WifiState) this.mCurrentState).connected && this.mHasMobileData) || ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getIsWifiToData());
        MobileSignalControllerEx.getInstance(this.mContext).setWifiConnected(((WifiState) this.mCurrentState).enabled);
        String str = z ? ((WifiState) this.mCurrentState).ssid : null;
        boolean z2 = z && ((WifiState) this.mCurrentState).ssid != null;
        String stringIfExists = getStringIfExists(getContentDescription());
        if (((WifiState) this.mCurrentState).inetCondition == 0) {
            stringIfExists = stringIfExists + NavigationBarInflaterView.BUTTON_SEPARATOR + this.mContext.getString(R.string.data_connection_no_internet);
        }
        signalCallback.setWifiIndicators(((WifiState) this.mCurrentState).enabled, new NetworkController.IconState(z, getCurrentIconId(), stringIfExists), new NetworkController.IconState(((WifiState) this.mCurrentState).connected, getQsCurrentIconId(), stringIfExists), z2 && ((WifiState) this.mCurrentState).activityIn, z2 && ((WifiState) this.mCurrentState).activityOut, str, ((WifiState) this.mCurrentState).isTransient, ((WifiState) this.mCurrentState).statusLabel);
    }

    private void updateIconGroup() {
        if (((WifiState) this.mCurrentState).wifiGenerationVersion == 4) {
            ((WifiState) this.mCurrentState).iconGroup = this.mWifi4IconGroup;
            return;
        }
        if (((WifiState) this.mCurrentState).wifiGenerationVersion == 5) {
            ((WifiState) this.mCurrentState).iconGroup = ((WifiState) this.mCurrentState).isReady ? this.mWifi6IconGroup : this.mWifi5IconGroup;
        } else if (((WifiState) this.mCurrentState).wifiGenerationVersion == 6) {
            ((WifiState) this.mCurrentState).iconGroup = this.mWifi6IconGroup;
        } else {
            ((WifiState) this.mCurrentState).iconGroup = this.mDefaultWifiIconGroup;
        }
    }

    public void handleBroadcast(Intent intent) {
        boolean z = false;
        if (FeatureOption.isPlatformQcom()) {
            this.mWifiTracker.handleBroadcast(intent);
        } else {
            this.mWifiTracker.handleBroadcast(intent, false);
        }
        ((WifiState) this.mCurrentState).enabled = this.mWifiTracker.enabled;
        ((WifiState) this.mCurrentState).connected = this.mWifiTracker.connected;
        ((WifiState) this.mCurrentState).ssid = this.mWifiTracker.ssid;
        ((WifiState) this.mCurrentState).rssi = this.mWifiTracker.rssi;
        ((WifiState) this.mCurrentState).level = this.mWifiTracker.level;
        ((WifiState) this.mCurrentState).statusLabel = this.mWifiTracker.statusLabel;
        ((WifiState) this.mCurrentState).wifiGenerationVersion = this.mWifiTracker.wifiGeneration;
        WifiState wifiState = (WifiState) this.mCurrentState;
        if (this.mWifiTracker.vhtMax8SpatialStreamsSupport && this.mWifiTracker.twtSupport) {
            z = true;
        }
        wifiState.isReady = z;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).handleBroadcast(intent);
            ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).setWifiLeftIconState(this.mContext, ((WifiState) this.mCurrentState).wifiGenerationVersion, ((WifiState) this.mCurrentState).isReady);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "WifiSignalController", "wifi Broadcast action = " + intent.getAction() + " state=" + this.mWifiTracker.state + " enabled=" + this.mWifiTracker.enabled + " connected=" + this.mWifiTracker.connected + " ssid=" + this.mWifiTracker.ssid + " rssi=" + this.mWifiTracker.rssi + " level=" + this.mWifiTracker.level + " wifiGenerationVersion = " + ((WifiState) this.mCurrentState).wifiGenerationVersion + " isReady = " + ((WifiState) this.mCurrentState).isReady);
        }
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            updateIconGroup();
        }
        notifyListenersIfNecessary();
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi() || isDirty()) {
            return;
        }
        boolean zIsWifiDoubleChanged = ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).isWifiDoubleChanged(((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).getMWifiDouble());
        boolean zIsWifiToDataChanged = ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).isWifiToDataChanged(((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getIsWifiToData());
        if (zIsWifiDoubleChanged || zIsWifiToDataChanged || intent.getAction().equals(NetworkControllerImplEx.ACTION_WIFI_INVALID)) {
            notifyListeners();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStatusUpdated() {
        ((WifiState) this.mCurrentState).statusLabel = this.mWifiTracker.statusLabel;
        notifyListenersIfNecessary();
    }

    @VisibleForTesting
    void setActivity(int i) {
        ((WifiState) this.mCurrentState).activityIn = i == 3 || i == 1;
        ((WifiState) this.mCurrentState).activityOut = i == 3 || i == 2;
        notifyListenersIfNecessary();
    }

    private class WifiTrafficStateCallback implements WifiManager.TrafficStateCallback {
        private WifiTrafficStateCallback() {
        }

        public void onStateChanged(int i) {
            WifiSignalController.this.setActivity(i);
        }
    }

    static class WifiState extends SignalController.State {
        boolean isReady;
        boolean isTransient;
        String ssid;
        String statusLabel;
        int wifiGenerationVersion;

        WifiState() {
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        public void copyFrom(SignalController.State state) {
            super.copyFrom(state);
            WifiState wifiState = (WifiState) state;
            this.ssid = wifiState.ssid;
            this.wifiGenerationVersion = wifiState.wifiGenerationVersion;
            this.isReady = wifiState.isReady;
            this.isTransient = wifiState.isTransient;
            this.statusLabel = wifiState.statusLabel;
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        protected void toString(StringBuilder sb) {
            super.toString(sb);
            sb.append(",ssid=");
            sb.append(this.ssid);
            sb.append(",wifiGenerationVersion=");
            sb.append(this.wifiGenerationVersion);
            sb.append(",isReady=");
            sb.append(this.isReady);
            sb.append(",isTransient=");
            sb.append(this.isTransient);
            sb.append(",statusLabel=");
            sb.append(this.statusLabel);
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        public boolean equals(Object obj) {
            if (!super.equals(obj)) {
                return false;
            }
            WifiState wifiState = (WifiState) obj;
            return Objects.equals(wifiState.ssid, this.ssid) && wifiState.wifiGenerationVersion == this.wifiGenerationVersion && wifiState.isReady == this.isReady && wifiState.isTransient == this.isTransient && TextUtils.equals(wifiState.statusLabel, this.statusLabel);
        }
    }
}
