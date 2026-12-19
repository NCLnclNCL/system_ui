package com.coloros.systemui.qs.tiles;

import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.WorkModeTile;
import com.android.systemui.statusbar.phone.ManagedProfileController;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorWorkModeTile extends WorkModeTile {
    @Inject
    public ColorWorkModeTile(QSHost qSHost, ManagedProfileController managedProfileController) {
        super(qSHost, managedProfileController);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.WorkModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        super.handleUpdateState(booleanState, obj);
        if (booleanState.value) {
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_workmode_active);
        } else {
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_workmode_inactive);
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_workmode_inactive);
    }
}
