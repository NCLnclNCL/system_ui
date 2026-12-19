package com.coloros.systemui.qs.tiles;

import android.content.IntentFilter;
import android.os.UserHandle;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.NfcTile;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.qs.tiles.ColorNfcTileFelicaEx;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNfcTile extends NfcTile {
    private static final int REFRESH_GUARD_TIME_OUT = 5000;
    private Runnable mRefreshRunnable;

    @Inject
    public ColorNfcTile(QSHost qSHost) {
        super(qSHost);
        this.mRefreshRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.ColorNfcTile.1
            @Override // java.lang.Runnable
            public void run() {
                ColorNfcTile.this.refreshState(ColorNfcTile.END_TRANSIENT);
            }
        };
    }

    @Override // com.android.systemui.qs.tiles.NfcTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (z) {
            this.mContext.registerReceiverAsUser(this.mNfcReceiver, UserHandle.ALL, new IntentFilter("android.nfc.action.ADAPTER_STATE_CHANGED"), null, null);
        } else {
            this.mContext.unregisterReceiver(this.mNfcReceiver);
        }
    }

    @Override // com.android.systemui.qs.tiles.NfcTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (CustomizeFeatureOption.isSupportJapanFelica()) {
            ((ColorNfcTileFelicaEx) ColorOSSystemUiManager.getInstance().getComponent(ColorNfcTileFelicaEx.class)).handleClick();
            return;
        }
        if (getAdapter() == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "NFC adapter is null");
            return;
        }
        if (!getAdapter().isEnabled()) {
            startRefreshGuardTimer();
            refreshState(ARG_SHOW_TRANSIENT_ENABLING);
            getAdapter().enable();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "set NFC enabled");
            return;
        }
        stopRefreshGuardTimer();
        refreshState(END_TRANSIENT);
        getAdapter().disable();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "set NFC disabled");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.NfcTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        int i;
        int i2 = 1;
        boolean z = getAdapter() != null && getAdapter().isEnabled();
        if (obj == ARG_SHOW_TRANSIENT_ENABLING) {
            booleanState.isTransient = true;
        }
        if (obj == END_TRANSIENT) {
            booleanState.isTransient = false;
        }
        if (booleanState.value != z) {
            booleanState.isTransient = false;
        }
        if (CustomizeFeatureOption.isSupportJapanFelica()) {
            ((ColorNfcTileFelicaEx) ColorOSSystemUiManager.getInstance().getComponent(ColorNfcTileFelicaEx.class)).handleUpdateState(booleanState);
        } else {
            booleanState.value = z;
            if (getAdapter() == null) {
                i2 = 0;
            } else if (booleanState.value || booleanState.isTransient) {
                i2 = 2;
            }
            booleanState.state = i2;
        }
        if (booleanState.isTransient) {
            i = R.drawable.status_bar_qs_nfc_anim;
        } else {
            i = booleanState.value ? R.drawable.status_bar_qs_nfc_active : R.drawable.status_bar_qs_nfc_inactive;
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(i);
        booleanState.label = this.mContext.getString(R.string.quick_settings_nfc_label);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.contentDescription = booleanState.label;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_nfc_inactive);
    }

    private void startRefreshGuardTimer() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "startRefreshGuardTimer");
        if (this.mHandler.hasCallbacks(this.mRefreshRunnable)) {
            this.mHandler.removeCallbacks(this.mRefreshRunnable);
        }
        this.mHandler.postDelayed(this.mRefreshRunnable, 5000L);
    }

    private void stopRefreshGuardTimer() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "stopRefreshGuardTimer");
        if (this.mHandler.hasCallbacks(this.mRefreshRunnable)) {
            this.mHandler.removeCallbacks(this.mRefreshRunnable);
        }
    }
}
