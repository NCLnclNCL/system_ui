package com.coloros.systemui.qs.tiles;

import android.content.res.Resources;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.WifiTile;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.systemui.common.util.StatusBarUtils;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorWifiTile extends WifiTile {
    @Inject
    public ColorWifiTile(QSHost qSHost, NetworkController networkController, ActivityStarter activityStarter) {
        super(qSHost, networkController, activityStarter);
    }

    @Override // com.android.systemui.qs.tiles.WifiTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleClick() {
        if (StatusBarUtils.isFastClick(0)) {
            return;
        }
        if (((QSTile.SignalState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        this.mClicked = true;
        ((QSTile.SignalState) this.mState).copyTo(this.mStateBeforeClick);
        boolean z = ((QSTile.SignalState) this.mState).value;
        refreshState(z ? null : ARG_SHOW_TRANSIENT_ENABLING);
        this.mController.setWifiEnabled(!z);
        this.mExpectDisabled = z;
        if (this.mExpectDisabled) {
            this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.qs.tiles.-$$Lambda$ColorWifiTile$PJFk1qZPFB8yZ2osm_8aCBMhQ-o
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleClick$0$ColorWifiTile();
                }
            }, 350L);
        }
    }

    public /* synthetic */ void lambda$handleClick$0$ColorWifiTile() {
        if (this.mExpectDisabled) {
            this.mExpectDisabled = false;
            refreshState();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.WifiTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.SignalState signalState, Object obj) {
        CharSequence string;
        if (obj == RESET_DO_ANIM) {
            signalState.doAnim = false;
            return;
        }
        if (DEBUG) {
            Log.d(this.TAG, "handleUpdateState arg=" + obj);
        }
        WifiTile.CallbackInfo callbackInfo = this.mSignalCallback.mInfo;
        if (this.mExpectDisabled) {
            if (callbackInfo.enabled) {
                return;
            } else {
                this.mExpectDisabled = false;
            }
        }
        boolean z = obj == ARG_SHOW_TRANSIENT_ENABLING;
        boolean z2 = callbackInfo.enabled && callbackInfo.wifiSignalIconId > 0 && callbackInfo.ssid != null;
        if (signalState.value != callbackInfo.enabled) {
            this.mDetailAdapter.setItemsVisible(callbackInfo.enabled);
            fireToggleStateChanged(callbackInfo.enabled);
        }
        if (signalState.slash == null) {
            signalState.slash = new QSTile.SlashState();
            signalState.slash.rotation = 6.0f;
        }
        signalState.slash.isSlashed = false;
        boolean z3 = z || callbackInfo.isTransient;
        if (z2) {
            string = getSecondaryLabel(z3, callbackInfo.statusLabel);
        } else {
            string = z3 ? this.mContext.getString(R.string.quick_settings_wifi_secondary_label_transient) : "";
        }
        signalState.secondaryLabel = string;
        signalState.state = 2;
        signalState.dualTarget = true;
        signalState.value = z || callbackInfo.enabled;
        StringBuffer stringBuffer = new StringBuffer();
        Resources resources = this.mContext.getResources();
        if (z3) {
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_anim);
            signalState.label = resources.getString(R.string.quick_settings_wifi_label);
        } else if (!signalState.value) {
            signalState.slash.isSlashed = true;
            signalState.state = 1;
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_inactive);
            signalState.label = resources.getString(R.string.quick_settings_wifi_label);
        } else if (z2) {
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_active);
            signalState.label = removeDoubleQuotes(callbackInfo.ssid);
        } else {
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_active);
            signalState.label = resources.getString(R.string.quick_settings_wifi_label);
        }
        stringBuffer.append(this.mContext.getString(R.string.quick_settings_wifi_label));
        stringBuffer.append(NavigationBarInflaterView.BUTTON_SEPARATOR);
        if (signalState.value && z2) {
            stringBuffer.append(callbackInfo.wifiSignalContentDescription);
            stringBuffer.append(NavigationBarInflaterView.BUTTON_SEPARATOR);
            stringBuffer.append(removeDoubleQuotes(callbackInfo.ssid));
            if (!TextUtils.isEmpty(signalState.secondaryLabel)) {
                stringBuffer.append(NavigationBarInflaterView.BUTTON_SEPARATOR);
                stringBuffer.append(signalState.secondaryLabel);
            }
        }
        signalState.contentDescription = stringBuffer.toString();
        signalState.dualLabelContentDescription = resources.getString(R.string.accessibility_quick_settings_open_settings, getTileLabel());
        signalState.expandedAccessibilityClassName = Switch.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_inactive);
    }
}
