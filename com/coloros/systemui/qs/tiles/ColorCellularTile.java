package com.coloros.systemui.qs.tiles;

import android.content.res.Resources;
import android.telephony.ColorOSTelephonyManager;
import android.text.TextUtils;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.CellularTile;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;
import com.coloros.systemui.statusbar.policy.WifiSignalControllerEx;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCellularTile extends CellularTile {
    private ColorOSTelephonyManager mColorPhone;
    private boolean mLastWifiVisible;
    private final WifiSignalCallback mWifiSignalCallback;
    private int mWifiStrengthId;
    private boolean mWifiVisible;

    @Inject
    public ColorCellularTile(QSHost qSHost, NetworkController networkController, ActivityStarter activityStarter) {
        super(qSHost, networkController, activityStarter);
        this.mWifiSignalCallback = new WifiSignalCallback();
        this.mWifiVisible = false;
        this.mWifiStrengthId = 0;
        this.mLastWifiVisible = false;
        this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
        if (FeatureOption.isOppoVersionExp()) {
            this.mController.observe(getLifecycle(), this.mWifiSignalCallback);
        }
    }

    @Override // com.android.systemui.qs.tiles.CellularTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (StatusBarUtils.isFastClick(2) || getState().state == 0) {
            return;
        }
        if (this.mDataController.isMobileDataEnabled()) {
            this.mDataController.setMobileDataEnabled(false);
        } else {
            this.mDataController.setMobileDataEnabled(true);
        }
        refreshState();
    }

    @Override // com.android.systemui.qs.tiles.CellularTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_netdata);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.CellularTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.SignalState signalState, Object obj) {
        int i;
        Object string;
        CellularTile.CallbackInfo callbackInfo = (CellularTile.CallbackInfo) obj;
        if (callbackInfo == null) {
            callbackInfo = this.mSignalCallback.mInfo;
        }
        Resources resources = this.mContext.getResources();
        signalState.label = resources.getString(R.string.state_button_netdata);
        boolean zIsAnySimEnabled = NetworkServiceProxy.isAnySimEnabled(this.mContext);
        boolean zIsMobileDataSupported = this.mDataController.isMobileDataSupported();
        boolean zIsMobileDataEnabled = this.mDataController.isMobileDataEnabled();
        boolean z = zIsMobileDataSupported && zIsMobileDataEnabled;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "isMobileDataSupported = " + zIsMobileDataSupported + " isMobileDataEnabled = " + zIsMobileDataEnabled + " isSimEnabled =" + zIsAnySimEnabled);
        signalState.value = z;
        signalState.expandedAccessibilityClassName = Switch.class.getName();
        if (callbackInfo.noSim) {
            signalState.state = 0;
            signalState.secondaryLabel = resources.getString(R.string.keyguard_missing_sim_message_short);
        } else if (callbackInfo.airplaneModeEnabled) {
            signalState.state = 0;
            signalState.secondaryLabel = resources.getString(R.string.status_bar_airplane);
        } else if (z) {
            signalState.state = 2;
            LogUtil.internal(LogUtil.TAG_STATUSBAR, this.TAG, "cb.multipleSubs=" + callbackInfo.multipleSubs + " cb.dataSubscriptionName=" + ((Object) callbackInfo.dataSubscriptionName) + " getMobileDataContentName(cb)=" + ((Object) getMobileDataContentName(callbackInfo)));
            signalState.secondaryLabel = appendMobileDataType(callbackInfo.multipleSubs ? callbackInfo.dataSubscriptionName : "", getMobileDataContentName(callbackInfo));
        } else {
            signalState.state = 1;
            signalState.secondaryLabel = resources.getString(R.string.cell_data_off);
        }
        if (!zIsAnySimEnabled || StatusBarFeatureOption.isCelluarDisabledByCustomize() || (StatusBarFeatureOption.isIgnoreDataSetting() && ColorOSTelephonyManager.getDefault(this.mContext).isColorHasSoftSimCard())) {
            signalState.state = 0;
        }
        if (signalState.state == 2) {
            i = R.drawable.status_bar_qs_data_active;
        } else {
            i = signalState.state == 1 ? R.drawable.status_bar_qs_data_inactive : R.drawable.status_bar_qs_data_unavailable;
        }
        signalState.icon = QSTileImpl.ResourceIcon.get(i);
        if (signalState.state == 1) {
            string = resources.getString(R.string.cell_data_off_content_description);
        } else {
            string = signalState.secondaryLabel;
        }
        signalState.contentDescription = ((Object) signalState.label) + ", " + string;
    }

    @Override // com.android.systemui.qs.tiles.CellularTile
    protected CharSequence getMobileDataContentName(CellularTile.CallbackInfo callbackInfo) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, this.TAG, "cb.roaming=" + callbackInfo.roaming + " cb.dataContentDescription=" + ((Object) callbackInfo.dataContentDescription));
        boolean z = (FeatureOption.isOppoVersionExp() && this.mWifiVisible && this.mWifiStrengthId != 0) ? false : true;
        if (callbackInfo.roaming && z && !TextUtils.isEmpty(callbackInfo.dataContentDescription)) {
            return this.mContext.getString(R.string.mobile_data_text_format, this.mContext.getString(R.string.data_connection_roaming), callbackInfo.dataContentDescription.toString());
        }
        if (callbackInfo.roaming) {
            return this.mContext.getString(R.string.data_connection_roaming);
        }
        if (z) {
            return callbackInfo.dataContentDescription;
        }
        return null;
    }

    @Override // com.android.systemui.qs.tiles.CellularTile
    protected CharSequence appendMobileDataType(CharSequence charSequence, CharSequence charSequence2) {
        if (TextUtils.isEmpty(charSequence2)) {
            return charSequence;
        }
        return TextUtils.isEmpty(charSequence) ? charSequence2 : this.mContext.getString(R.string.status_bar_qs_mobile_carrier_text_format, charSequence, charSequence2);
    }

    private boolean isSimEnabled() {
        try {
            boolean zColorIsQcomSubActive = NetworkServiceProxy.isSimInserted(this.mContext, 0) ? this.mColorPhone.colorIsQcomSubActive(0) : false;
            return (zColorIsQcomSubActive || !NetworkServiceProxy.isSimInserted(this.mContext, 1)) ? zColorIsQcomSubActive : this.mColorPhone.colorIsQcomSubActive(1);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "get sim state error");
            return false;
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_data_inactive);
    }

    public final class WifiSignalCallback implements NetworkController.SignalCallback {
        public WifiSignalCallback() {
        }

        @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
        public void setWifiIndicators(boolean z, NetworkController.IconState iconState, NetworkController.IconState iconState2, boolean z2, boolean z3, String str, boolean z4, String str2) {
            ColorCellularTile.this.mWifiVisible = iconState.visible;
            ColorCellularTile.this.mWifiStrengthId = !((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).getMWifiDouble() ? iconState.icon : ColorSignalIcons.OPPO_WIFI_SIGNAL_STRENGTH[0][ColorSignalIcons.OPPO_WIFI_SIGNAL_STRENGTH[0].length - 1];
            if (ColorCellularTile.this.mLastWifiVisible != ColorCellularTile.this.mWifiVisible) {
                ColorCellularTile colorCellularTile = ColorCellularTile.this;
                colorCellularTile.refreshState(colorCellularTile.mSignalCallback.mInfo);
            }
            ColorCellularTile colorCellularTile2 = ColorCellularTile.this;
            colorCellularTile2.mLastWifiVisible = colorCellularTile2.mWifiVisible;
        }
    }
}
