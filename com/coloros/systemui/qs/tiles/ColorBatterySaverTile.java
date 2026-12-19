package com.coloros.systemui.qs.tiles;

import android.content.Context;
import android.provider.Settings;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.BatterySaverTile;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.notification.NotificationFeatureOption;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBatterySaverTile extends BatterySaverTile {
    private static final String SETTING_POWER_SAVE_MODE_DISABLE_CONFIG_CUSTOM = "power_save_mode_disable_config_custom";

    @Inject
    public ColorBatterySaverTile(QSHost qSHost, BatteryController batteryController) {
        super(qSHost, batteryController);
    }

    @Override // com.android.systemui.qs.tiles.BatterySaverTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        super.handleClick();
    }

    @Override // com.android.systemui.qs.tiles.BatterySaverTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_powersavingmode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.BatterySaverTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        int i;
        int i2;
        if (this.mPowerSave) {
            i = 2;
        } else {
            i = isFeaturePowerSaveDisabled(this.mContext) ? 0 : 1;
        }
        booleanState.state = i;
        if (booleanState.state == 2) {
            i2 = R.drawable.status_bar_qs_battery_active;
        } else {
            i2 = booleanState.state == 1 ? R.drawable.status_bar_qs_battery_inactive : R.drawable.status_bar_qs_battery_unavailable;
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(i2);
        booleanState.label = this.mContext.getString(R.string.state_button_powersavingmode);
        booleanState.contentDescription = booleanState.label;
        booleanState.value = this.mPowerSave;
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.showRippleEffect = this.mSetting.getValue() == 0;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_battery_inactive);
    }

    private boolean isFeaturePowerSaveDisabled(Context context) {
        boolean z;
        if (!FeatureOption.isOppoBusinessCustomSupport()) {
            return false;
        }
        if (Settings.Secure.getInt(context.getContentResolver(), SETTING_POWER_SAVE_MODE_DISABLE_CONFIG_CUSTOM, 0) == 1) {
            if (Settings.Global.getInt(context.getContentResolver(), "low_power", 0) == 1) {
                Settings.Global.putInt(context.getContentResolver(), "low_power", 0);
            }
            z = true;
        } else {
            z = false;
        }
        return NotificationFeatureOption.isDisablePowerSave() || z;
    }
}
