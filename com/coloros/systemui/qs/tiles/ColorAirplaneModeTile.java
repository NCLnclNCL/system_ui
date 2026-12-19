package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.os.SystemProperties;
import android.widget.Switch;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.AirplaneModeTile;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.customize.systemui.qs.tiles.ColorAirplaneModeTileEx;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.StatusBarUtils;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAirplaneModeTile extends AirplaneModeTile {
    @Override // com.android.systemui.qs.tiles.AirplaneModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Inject
    public ColorAirplaneModeTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost, activityStarter);
    }

    @Override // com.android.systemui.qs.tiles.AirplaneModeTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.quick_settings_airplane_mode_label);
    }

    @Override // com.android.systemui.qs.tiles.AirplaneModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleClick() {
        if (StatusBarUtils.isFastClick(4)) {
            return;
        }
        if (CustomizeFeatureOption.isAirplanemodeConfirm() && ((ColorAirplaneModeTileEx) ColorOSSystemUiManager.getInstance().getComponent(ColorAirplaneModeTileEx.class)).showDialog()) {
            return;
        }
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        boolean z = ((QSTile.BooleanState) this.mState).value;
        MetricsLogger.action(this.mContext, getMetricsCategory(), !z);
        if (!z && Boolean.parseBoolean(SystemProperties.get("ril.cdma.inecmmode"))) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("com.android.internal.intent.action.ACTION_SHOW_NOTICE_ECM_BLOCK_OTHERS"), 0);
        } else {
            setEnabled(!z);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.AirplaneModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        checkIfRestrictionEnforcedByAdminOnly(booleanState, "no_airplane_mode");
        boolean z = (obj instanceof Integer ? ((Integer) obj).intValue() : this.mSetting.getValue()) != 0;
        booleanState.value = z;
        booleanState.label = this.mContext.getString(R.string.quick_settings_airplane_mode_label);
        booleanState.icon = QSTileImpl.ResourceIcon.get(z ? R.drawable.status_bar_qs_airplane_active : R.drawable.status_bar_qs_airplane_inactive);
        if (booleanState.slash == null) {
            booleanState.slash = new QSTile.SlashState();
        }
        booleanState.slash.isSlashed = !z;
        booleanState.state = z ? 2 : 1;
        booleanState.contentDescription = booleanState.label;
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_airplane_inactive);
    }
}
