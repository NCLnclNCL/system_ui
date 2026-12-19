package com.coloros.systemui.qs.tiles;

import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.GlobalSetting;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.HotspotTile;
import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.HotspotController;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.WifiApStateReceiver;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.observer.ThermalObserver;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorHotspotTile extends HotspotTile {
    private static final String EXCLUSIVE_DATA_ACTIVED = "exclusive_data_actived";
    private static final String OPPO_WIFI_AP_SETTINGS_ACTION = "android.settings.OPPO_WIFI_AP_SETTINGS";
    private final GlobalSetting mAirplaneMode;
    private boolean mExclusiveData;
    private boolean mIsHighTemperature;
    private final ContentObserver mSettingsObserver;
    private ThermalObserver mThermalObserver;
    private final IReceiverListener mWifiApStateChanged;

    public /* synthetic */ void lambda$new$0$ColorHotspotTile(Context context, Intent intent) {
        this.mHotspotController.setHotspotState(intent.getIntExtra("wifi_state", 14));
    }

    @Inject
    public ColorHotspotTile(QSHost qSHost, HotspotController hotspotController, DataSaverController dataSaverController) {
        super(qSHost, hotspotController, dataSaverController);
        this.mSettingsObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.tiles.ColorHotspotTile.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                ColorHotspotTile colorHotspotTile = ColorHotspotTile.this;
                colorHotspotTile.mExclusiveData = Settings.System.getIntForUser(colorHotspotTile.mContext.getContentResolver(), ColorHotspotTile.EXCLUSIVE_DATA_ACTIVED, 0, -2) == 1;
                ColorHotspotTile.this.refreshState();
            }
        };
        this.mWifiApStateChanged = new IReceiverListener() { // from class: com.coloros.systemui.qs.tiles.-$$Lambda$ColorHotspotTile$Nh-4tl1nacB9jB5zN_IPBv_4zK8
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                this.f$0.lambda$new$0$ColorHotspotTile(context, intent);
            }
        };
        this.mThermalObserver = new ThermalObserver() { // from class: com.coloros.systemui.qs.tiles.ColorHotspotTile.2
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                ColorHotspotTile colorHotspotTile = ColorHotspotTile.this;
                colorHotspotTile.mIsHighTemperature = QsSettingsValueProxy.getThermalHigh(colorHotspotTile.mContext, 0) == 1;
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "mIsHighTemperature: " + ColorHotspotTile.this.mIsHighTemperature);
                ColorHotspotTile.this.refreshState();
            }
        };
        this.mExclusiveData = Settings.System.getIntForUser(this.mContext.getContentResolver(), EXCLUSIVE_DATA_ACTIVED, 0, -2) == 1;
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(EXCLUSIVE_DATA_ACTIVED), false, this.mSettingsObserver, -1);
        this.mAirplaneMode = new GlobalSetting(this.mContext, this.mHandler, "airplane_mode_on") { // from class: com.coloros.systemui.qs.tiles.ColorHotspotTile.3
            @Override // com.android.systemui.qs.GlobalSetting
            protected void handleValueChanged(int i) {
                ColorHotspotTile.this.refreshState();
            }
        };
        WifiApStateReceiver.getInstance().addListener(this.mWifiApStateChanged);
    }

    @Override // com.android.systemui.qs.tiles.HotspotTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        super.handleSetListening(z);
        this.mAirplaneMode.setListening(z);
        if (z) {
            this.mIsHighTemperature = QsSettingsValueProxy.getThermalHigh(this.mContext, 0) == 1;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "mIsHighTemperature: " + this.mIsHighTemperature);
            this.mThermalObserver.registerForUserSwitch(this.mContext, -1, false);
            return;
        }
        this.mThermalObserver.unregister(this.mContext);
    }

    @Override // com.android.systemui.qs.tiles.HotspotTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (StatusBarUtils.isFastClick(0)) {
            return;
        }
        boolean z = ((QSTile.BooleanState) this.mState).value;
        if ((z || !this.mDataSaverController.isDataSaverEnabled()) && this.mAirplaneMode.getValue() == 0 && !this.mExclusiveData && !this.mIsHighTemperature) {
            refreshState(z ? null : ARG_SHOW_TRANSIENT_ENABLING);
            this.mHotspotController.setHotspotEnabled(!z);
        }
    }

    @Override // com.android.systemui.qs.tiles.HotspotTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        Intent intent = new Intent(OPPO_WIFI_AP_SETTINGS_ACTION);
        intent.addFlags(805339136);
        return intent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.HotspotTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        int numConnectedDevices;
        boolean zIsDataSaverEnabled;
        int i;
        boolean z = obj == ARG_SHOW_TRANSIENT_ENABLING;
        if (booleanState.slash == null) {
            booleanState.slash = new QSTile.SlashState();
        }
        boolean z2 = z || this.mHotspotController.isHotspotTransient();
        checkIfRestrictionEnforcedByAdminOnly(booleanState, "no_config_tethering");
        if (obj instanceof HotspotTile.CallbackInfo) {
            HotspotTile.CallbackInfo callbackInfo = (HotspotTile.CallbackInfo) obj;
            booleanState.value = z || callbackInfo.isHotspotEnabled;
            numConnectedDevices = callbackInfo.numConnectedDevices;
            zIsDataSaverEnabled = callbackInfo.isDataSaverEnabled;
        } else {
            booleanState.value = z || this.mHotspotController.isHotspotEnabled();
            numConnectedDevices = this.mHotspotController.getNumConnectedDevices();
            zIsDataSaverEnabled = this.mDataSaverController.isDataSaverEnabled();
        }
        booleanState.label = this.mContext.getString(R.string.quick_settings_hotspot_label);
        booleanState.isTransient = z2;
        booleanState.slash.isSlashed = (booleanState.value || booleanState.isTransient) ? false : true;
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.contentDescription = booleanState.label;
        boolean z3 = zIsDataSaverEnabled || this.mAirplaneMode.getValue() != 0 || this.mExclusiveData || this.mIsHighTemperature;
        boolean z4 = booleanState.value || booleanState.isTransient;
        if (booleanState.isTransient) {
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_hotspot_anim);
        } else {
            if (z3) {
                i = R.drawable.status_bar_qs_hotspot_unavailable;
            } else {
                i = booleanState.value ? R.drawable.status_bar_qs_hotspot_active : R.drawable.status_bar_qs_hotspot_inactive;
            }
            booleanState.icon = QSTileImpl.ResourceIcon.get(i);
        }
        if (z3) {
            booleanState.state = 0;
        } else {
            booleanState.state = z4 ? 2 : 1;
        }
        booleanState.secondaryLabel = getSecondaryLabel(z4, z2, zIsDataSaverEnabled, numConnectedDevices);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_hotspot_inactive);
    }

    @Override // com.android.systemui.qs.tiles.HotspotTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleDestroy() {
        super.handleDestroy();
        this.mContext.getContentResolver().unregisterContentObserver(this.mSettingsObserver);
        WifiApStateReceiver.getInstance().removeListener(this.mWifiApStateChanged);
    }
}
