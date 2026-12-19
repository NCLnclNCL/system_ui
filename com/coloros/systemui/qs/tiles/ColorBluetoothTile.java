package com.coloros.systemui.qs.tiles;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.BluetoothTile;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.BluetoothController;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.BluetoothStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.util.StatusBarUtils;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBluetoothTile extends BluetoothTile implements IReceiverListener {
    private static final int REFRESH_GUARD_TIME_OUT = 5000;
    private boolean mAvoidRefresh;
    private Runnable mRefreshRunnable;

    private void startRefreshGuardTimer() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "startRefreshGuardTimer");
        this.mAvoidRefresh = true;
        if (this.mHandler.hasCallbacks(this.mRefreshRunnable)) {
            this.mHandler.removeCallbacks(this.mRefreshRunnable);
        }
        this.mHandler.postDelayed(this.mRefreshRunnable, 5000L);
    }

    private void stopRefreshGuardTimer() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "stopRefreshGuardTimer");
        this.mAvoidRefresh = false;
        if (this.mHandler.hasCallbacks(this.mRefreshRunnable)) {
            this.mHandler.removeCallbacks(this.mRefreshRunnable);
        }
    }

    @Inject
    public ColorBluetoothTile(QSHost qSHost, BluetoothController bluetoothController, ActivityStarter activityStarter) {
        super(qSHost, bluetoothController, activityStarter);
        this.mAvoidRefresh = false;
        this.mRefreshRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.ColorBluetoothTile.1
            @Override // java.lang.Runnable
            public void run() {
                ColorBluetoothTile.this.mAvoidRefresh = false;
                ColorBluetoothTile.this.refreshState();
            }
        };
        BluetoothStateReceiver.getInstance().addListener(this);
    }

    @Override // com.android.systemui.qs.tiles.BluetoothTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (StatusBarUtils.isFastClick(1)) {
            return;
        }
        boolean z = ((QSTile.BooleanState) this.mState).value;
        this.mClicked = true;
        if (!z) {
            startRefreshGuardTimer();
        } else {
            stopRefreshGuardTimer();
        }
        refreshState(z ? null : ARG_SHOW_TRANSIENT_ENABLING);
        this.mController.setBluetoothEnabled(true ^ z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.BluetoothTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        boolean z = obj == ARG_SHOW_TRANSIENT_ENABLING;
        boolean z2 = z || this.mController.isBluetoothEnabled();
        boolean zIsBluetoothConnected = this.mController.isBluetoothConnected();
        boolean zIsBluetoothConnecting = this.mController.isBluetoothConnecting();
        if (z2 || !this.mAvoidRefresh) {
            boolean z3 = z || zIsBluetoothConnecting || this.mController.getBluetoothState() == 11;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "enabled=" + this.mController.isBluetoothEnabled() + " tranEnable=" + z + " connected=" + zIsBluetoothConnected + " connecting=" + zIsBluetoothConnecting);
            if (booleanState.isTransient != z3 && !z3 && this.mClicked) {
                this.mClicked = false;
                stopRefreshGuardTimer();
            }
            booleanState.isTransient = z3;
            booleanState.dualTarget = true;
            booleanState.value = z2;
            if (booleanState.slash == null) {
                booleanState.slash = new QSTile.SlashState();
            }
            booleanState.slash.isSlashed = !z2;
            booleanState.label = this.mContext.getString(R.string.quick_settings_bluetooth_label);
            booleanState.secondaryLabel = TextUtils.emptyIfNull(getSecondaryLabel(z2, zIsBluetoothConnecting, zIsBluetoothConnected, booleanState.isTransient));
            if (z2) {
                if (zIsBluetoothConnected) {
                    booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_active);
                    if (!TextUtils.isEmpty(this.mController.getConnectedDeviceName())) {
                        booleanState.label = this.mController.getConnectedDeviceName();
                    }
                    booleanState.contentDescription = this.mContext.getString(R.string.accessibility_bluetooth_name, booleanState.label) + ", " + ((Object) booleanState.secondaryLabel);
                } else if (booleanState.isTransient) {
                    booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_anim);
                    booleanState.contentDescription = booleanState.secondaryLabel;
                } else {
                    booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_active);
                    booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_bluetooth) + NavigationBarInflaterView.BUTTON_SEPARATOR + this.mContext.getString(R.string.accessibility_not_connected);
                }
                booleanState.state = 2;
            } else {
                booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_inactive);
                booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_bluetooth);
                booleanState.state = 1;
            }
            booleanState.dualLabelContentDescription = this.mContext.getResources().getString(R.string.accessibility_quick_settings_open_settings, getTileLabel());
            booleanState.expandedAccessibilityClassName = Switch.class.getName();
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_inactive);
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public void onReceive(Context context, Intent intent) {
        refreshState();
    }
}
