package com.coloros.systemui.qs.tiles;

import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.RotationLockTile;
import com.android.systemui.statusbar.policy.RotationLockController;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorRotationLockTile extends RotationLockTile {
    @Inject
    public ColorRotationLockTile(QSHost qSHost, RotationLockController rotationLockController) {
        super(qSHost, rotationLockController);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.RotationLockTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        boolean zIsRotationLocked = this.mController.isRotationLocked();
        booleanState.value = !zIsRotationLocked;
        booleanState.label = this.mContext.getString(R.string.quick_settings_rotation_unlocked_label);
        booleanState.icon = QSTileImpl.ResourceIcon.get(zIsRotationLocked ? R.drawable.status_bar_qs_rotation_inactive : R.drawable.status_bar_qs_rotation_active);
        booleanState.contentDescription = getAccessibilityString(zIsRotationLocked);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.state = booleanState.value ? 2 : 1;
    }

    @Override // com.android.systemui.qs.tiles.RotationLockTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.quick_settings_rotation_unlocked_label);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_rotation_inactive);
    }
}
