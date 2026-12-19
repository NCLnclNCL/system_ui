package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Handler;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.GlobalSetting;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.CastTile;
import com.android.systemui.statusbar.policy.CastController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCastTile extends CastTile {
    private static final int WIFI_SHARING_STATE_ENABLED = 113;
    private CastGloablSettings mGloablSettings;
    private final WifiManager mWifiManager;

    @Inject
    public ColorCastTile(QSHost qSHost, CastController castController, KeyguardMonitor keyguardMonitor, NetworkController networkController, ActivityStarter activityStarter) {
        super(qSHost, castController, keyguardMonitor, networkController, activityStarter);
        this.mGloablSettings = new CastGloablSettings(this.mContext, this.mHandler, "wifi_display_on");
        this.mWifiManager = (WifiManager) this.mContext.getSystemService("wifi");
    }

    @Override // com.android.systemui.qs.tiles.CastTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return (this.mWifiManager.is5GHzBandSupported() || StatusBarFeatureOption.isWifiDisplayEnabled()) && (!StatusBarFeatureOption.isCastTileNotSupport() || ActivityManager.getCurrentUser() == 0);
    }

    private boolean isWifiSharingStateEnable() {
        return this.mWifiManager.getWifiApState() == 113;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        if (isWifiSharingStateEnable()) {
            return;
        }
        super.handleLongClick();
    }

    @Override // com.android.systemui.qs.tiles.CastTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (getState().state == 0 || isWifiSharingStateEnable()) {
            return;
        }
        if (this.mGloablSettings.getValue() == 0) {
            this.mGloablSettings.setValue(1);
            this.mActivityStarter.postStartActivityDismissingKeyguard(getLongClickIntent(), 0);
        } else {
            this.mGloablSettings.setValue(0);
        }
    }

    @Override // com.android.systemui.qs.tiles.CastTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        CastGloablSettings castGloablSettings = this.mGloablSettings;
        if (castGloablSettings == null) {
            return;
        }
        if (z) {
            castGloablSettings.setListening(true);
        } else {
            castGloablSettings.setListening(false);
        }
    }

    @Override // com.android.systemui.qs.tiles.CastTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_cast);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.CastTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        int i;
        booleanState.label = this.mContext.getString(R.string.state_button_cast);
        booleanState.contentDescription = booleanState.label;
        booleanState.value = this.mGloablSettings.getValue() == 1;
        booleanState.state = booleanState.value ? 2 : 1;
        if (isWifiSharingStateEnable()) {
            booleanState.state = 0;
        }
        if (booleanState.state == 2) {
            i = R.drawable.status_bar_qs_cast_active;
        } else {
            i = booleanState.state == 1 ? R.drawable.status_bar_qs_cast_inactive : R.drawable.status_bar_qs_cast_unavailable;
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(i);
    }

    private class CastGloablSettings extends GlobalSetting {
        public CastGloablSettings(Context context, Handler handler, String str) {
            super(context, handler, str);
        }

        @Override // com.android.systemui.qs.GlobalSetting
        public void handleValueChanged(int i) {
            ColorCastTile.this.refreshState();
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_cast_inactive);
    }
}
