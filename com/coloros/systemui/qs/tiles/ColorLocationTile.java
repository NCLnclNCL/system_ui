package com.coloros.systemui.qs.tiles;

import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.LocationTile;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.LocationController;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLocationTile extends LocationTile {
    @Inject
    public ColorLocationTile(QSHost qSHost, LocationController locationController, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
        super(qSHost, locationController, keyguardMonitor, activityStarter);
    }

    @Override // com.android.systemui.qs.tiles.LocationTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        this.mClicked = true;
        super.handleClick();
    }

    @Override // com.android.systemui.qs.tiles.LocationTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_gps);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.LocationTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        if (booleanState.slash == null) {
            booleanState.slash = new QSTile.SlashState();
        }
        boolean zIsLocationEnabled = this.mController.isLocationEnabled();
        if (booleanState.value != zIsLocationEnabled && zIsLocationEnabled && this.mClicked) {
            booleanState.doAnim = true;
            this.mClicked = false;
        }
        booleanState.animIcon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_location_anim);
        booleanState.value = zIsLocationEnabled;
        checkIfRestrictionEnforcedByAdminOnly(booleanState, "no_share_location");
        if (!booleanState.disabledByPolicy) {
            checkIfRestrictionEnforcedByAdminOnly(booleanState, "no_config_location");
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(zIsLocationEnabled ? R.drawable.status_bar_qs_location_active : R.drawable.status_bar_qs_location_inactive);
        booleanState.slash.isSlashed = !booleanState.value;
        if (zIsLocationEnabled) {
            booleanState.label = this.mContext.getString(R.string.state_button_gps);
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_location_on);
        } else {
            booleanState.label = this.mContext.getString(R.string.state_button_gps);
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_location_off);
        }
        booleanState.state = booleanState.value ? 2 : 1;
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_location_inactive);
    }
}
