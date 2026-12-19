package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Intent;
import android.provider.Settings;
import android.service.notification.ZenModeConfig;
import android.text.TextUtils;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.DndTile;
import com.android.systemui.statusbar.policy.ZenModeController;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDndTile extends DndTile {
    @Inject
    public ColorDndTile(QSHost qSHost, ZenModeController zenModeController, ActivityStarter activityStarter) {
        super(qSHost, zenModeController, activityStarter);
    }

    @Override // com.android.systemui.qs.tiles.DndTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_holidaymode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.DndTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (this.mController == null) {
            return;
        }
        int iIntValue = obj instanceof Integer ? ((Integer) obj).intValue() : this.mController.getZen();
        boolean z = iIntValue != 0;
        boolean z2 = booleanState.value != z;
        if (booleanState.slash == null) {
            booleanState.slash = new QSTile.SlashState();
        }
        booleanState.dualTarget = true;
        booleanState.value = z;
        booleanState.state = booleanState.value ? 2 : 1;
        booleanState.slash.isSlashed = !booleanState.value;
        booleanState.label = getTileLabel();
        booleanState.secondaryLabel = TextUtils.emptyIfNull(ZenModeConfig.getDescription(this.mContext, iIntValue != 0, this.mController.getConfig(), false));
        booleanState.icon = QSTileImpl.ResourceIcon.get(booleanState.value ? R.drawable.status_bar_qs_dnd_active : R.drawable.status_bar_qs_dnd_inactive);
        checkIfRestrictionEnforcedByAdminOnly(booleanState, "no_adjust_volume");
        if (iIntValue == 1) {
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_dnd) + ", " + ((Object) booleanState.secondaryLabel);
        } else if (iIntValue == 2) {
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_dnd) + ", " + this.mContext.getString(R.string.accessibility_quick_settings_dnd_none_on) + ", " + ((Object) booleanState.secondaryLabel);
        } else if (iIntValue == 3) {
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_dnd) + ", " + this.mContext.getString(R.string.accessibility_quick_settings_dnd_alarms_on) + ", " + ((Object) booleanState.secondaryLabel);
        } else {
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_dnd);
        }
        if (z2) {
            fireToggleStateChanged(booleanState.value);
        }
        booleanState.dualLabelContentDescription = this.mContext.getResources().getString(R.string.accessibility_quick_settings_open_settings, getTileLabel());
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_dnd_inactive);
    }

    @Override // com.android.systemui.qs.tiles.DndTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (((QSTile.BooleanState) this.mState).value) {
            this.mController.setZen(0, null, this.TAG);
        } else {
            if (!shouldShowDndDialog()) {
                showDetail(true);
                return;
            }
            Intent intent = new Intent("android.settings.DND_SECURITY");
            intent.addFlags(268435456);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
        }
    }

    private boolean shouldShowDndDialog() {
        if (ActivityManager.getCurrentUser() == 0) {
            return !this.mContext.getSharedPreferences(DndTile.PREFERENCE_DND_FIRST_NOTICE, 0).getBoolean(DndTile.KEY_DONOT_SHOW_ANYMORE, false);
        }
        return Settings.Secure.getIntForUser(this.mContext.getContentResolver(), DndTile.PREFERENCE_DND_FIRST_NOTICE, 0, -2) == 0;
    }
}
