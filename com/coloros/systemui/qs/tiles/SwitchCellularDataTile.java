package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.util.Utils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class SwitchCellularDataTile extends QSTileImpl<QSTile.SignalState> {
    private static final String ACTION_SIM_SETTINGS = "oppo.intent.action.simsettings.SET_DEFAULT_INTERNET";
    private static final String LOG_TAG = "SwitchCellularDataTile";
    private static final String OPPO_MULTI_SIM_NETWORK_PRIMARY_SLOT = "oppo_multi_sim_network_primary_slot";
    private static final int SIM1_MODE = 1;
    private static final int SIM2_MODE = 2;
    private static final int SIM_MODE_ALL = 3;
    private static final int SIM_MODE_NONE = 0;
    private static final int SLOT_1 = 0;
    private static final int SLOT_2 = 1;
    private ColorOSTelephonyManager mColorOSTelephonyManager;
    private ContentObserver mDataPrimaryObserver;
    private boolean mIsDataObserverRegistered;
    private final NetworkController mNetworkController;
    private final CellSignalCallback mSignalCallback;
    private int mSimState;
    private int mSoltId;
    private PhoneStateListener mSwitchDataPhoneStateListener;
    private TelecomManager mTelecomManager;
    private TelephonyManager mTelephonyManager;
    private boolean mUnavailable;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 0;
    }

    @Inject
    public SwitchCellularDataTile(QSHost qSHost) {
        super(qSHost);
        this.mSignalCallback = new CellSignalCallback();
        this.mUnavailable = true;
        this.mSimState = -1;
        this.mSoltId = -1;
        this.mDataPrimaryObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.tiles.SwitchCellularDataTile.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, SwitchCellularDataTile.this.TAG, "PrimarySlotId is changed");
                SwitchCellularDataTile switchCellularDataTile = SwitchCellularDataTile.this;
                switchCellularDataTile.mSoltId = switchCellularDataTile.getPrimarySlotId(switchCellularDataTile.mContext);
            }
        };
        this.mSwitchDataPhoneStateListener = new PhoneStateListener() { // from class: com.coloros.systemui.qs.tiles.SwitchCellularDataTile.2
            @Override // android.telephony.PhoneStateListener
            public void onCallStateChanged(int i, String str) {
                super.onCallStateChanged(i, str);
                SwitchCellularDataTile.this.refreshState();
            }

            @Override // android.telephony.PhoneStateListener
            public void onServiceStateChanged(ServiceState serviceState) {
                super.onServiceStateChanged(serviceState);
                SwitchCellularDataTile.this.refreshState();
            }
        };
        this.mNetworkController = (NetworkController) Dependency.get(NetworkController.class);
        this.mColorOSTelephonyManager = ColorOSTelephonyManager.getDefault(this.mContext);
        this.mSoltId = getPrimarySlotId(this.mContext);
        registerObserver(Settings.Global.getUriFor("oppo_multi_sim_network_primary_slot"), false, this.mDataPrimaryObserver);
        this.mIsDataObserverRegistered = true;
        this.mTelephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        this.mTelephonyManager.listen(this.mSwitchDataPhoneStateListener, 33);
        this.mTelecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
        SimStateHelper.getInstance(this.mContext);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleDestroy() {
        super.handleDestroy();
        if (this.mIsDataObserverRegistered) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mDataPrimaryObserver);
            this.mIsDataObserverRegistered = false;
        }
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.SignalState newTileState() {
        return new QSTile.SignalState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        int i;
        if (this.mUnavailable || (i = this.mSoltId) == -1) {
            return;
        }
        if (i == 0) {
            this.mSoltId = 1;
        } else if (i == 1) {
            this.mSoltId = 0;
        }
        setPrimarySlotId(this.mSoltId);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.SignalState signalState, Object obj) {
        CallbackInfo callbackInfo = (CallbackInfo) obj;
        if (callbackInfo == null) {
            callbackInfo = this.mSignalCallback.mInfo;
        }
        signalState.label = this.mContext.getString(R.string.state_button_switch_cellular_data);
        int i = this.mSoltId;
        if (i == 0) {
            signalState.icon = QSTileImpl.ResourceIcon.get(signalState.state == 2 ? R.drawable.status_bar_qs_sim_card1_active : R.drawable.status_bar_qs_sim_card1_unavailable);
        } else if (i == 1) {
            signalState.icon = QSTileImpl.ResourceIcon.get(signalState.state == 2 ? R.drawable.status_bar_qs_sim_card2_active : R.drawable.status_bar_qs_sim_card2_unavailable);
        }
        this.mSimState = getSimState();
        boolean z = this.mSimState == 3;
        boolean zIsSimEnabled = isSimEnabled();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "mSimState= " + this.mSimState + " isEnabledSwitch=" + z + " isEnabledSim=" + zIsSimEnabled + " cb.noSim=" + callbackInfo.noSim + "  airplaneModeEnabled=" + callbackInfo.airplaneModeEnabled);
        this.mUnavailable = callbackInfo.airplaneModeEnabled || callbackInfo.noSim || !zIsSimEnabled || ColorOSTelephonyManager.getDefault(this.mContext).isColorHasSoftSimCard() || !z || this.mTelecomManager.isInCall();
        int i2 = this.mSimState;
        if (i2 == 0) {
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_no_sim_card_unavailable);
            signalState.state = 0;
        } else if (i2 == 1) {
            signalState.state = 0;
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_sim_card1_unavailable);
        } else if (i2 == 2) {
            signalState.state = 0;
            signalState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_sim_card2_unavailable);
        } else if (i2 == 3) {
            if (callbackInfo.airplaneModeEnabled) {
                signalState.state = 0;
            } else {
                signalState.state = 2;
            }
        }
        if (this.mUnavailable) {
            signalState.state = 0;
        }
    }

    private boolean isSimEnabled() {
        boolean[] simForbiddenStatus = ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getSimForbiddenStatus();
        return (NetworkServiceProxy.isSimInserted(this.mContext, 0) ? simForbiddenStatus[0] ^ true : false) && (NetworkServiceProxy.isSimInserted(this.mContext, 1) ? simForbiddenStatus[1] ^ true : false);
    }

    private int getSimState() {
        boolean zHasIccCardGemini = this.mColorOSTelephonyManager.hasIccCardGemini(0);
        boolean zHasIccCardGemini2 = this.mColorOSTelephonyManager.hasIccCardGemini(1);
        boolean z = zHasIccCardGemini && !zHasIccCardGemini2;
        boolean z2 = !zHasIccCardGemini && zHasIccCardGemini2;
        boolean z3 = zHasIccCardGemini && zHasIccCardGemini2;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "has SIM1=" + zHasIccCardGemini + "   has SIM2=" + zHasIccCardGemini2);
        if (z) {
            return 1;
        }
        if (z2) {
            return 2;
        }
        return z3 ? 3 : 0;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        if (((QSTile.SignalState) this.mState).state == 0) {
            return null;
        }
        return new Intent(ACTION_SIM_SETTINGS);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleSetListening(boolean z) {
        if (z) {
            this.mNetworkController.addCallback((NetworkController.SignalCallback) this.mSignalCallback);
        } else {
            this.mNetworkController.removeCallback((NetworkController.SignalCallback) this.mSignalCallback);
        }
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_switch_cellular_data);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_no_sim_card_inactive);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        boolean z = this.mTelephonyManager.getPhoneCount() > 1;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "isMultiSimSupported= " + z);
        return this.mNetworkController.hasMobileDataFeature() && ActivityManager.getCurrentUser() == 0 && z;
    }

    private static final class CallbackInfo {
        boolean airplaneModeEnabled;
        boolean noSim;

        private CallbackInfo() {
        }
    }

    private Intent getSwitchDataSettingIntent() {
        Intent intent = new Intent("codeaurora.intent.action.MOBILE_NETWORK_SETTINGS");
        int defaultDataSubscriptionId = SubscriptionManager.getDefaultDataSubscriptionId();
        if (this.mContext != null && intent.resolveActivity(this.mContext.getPackageManager()) != null) {
            intent.putExtra(Utils.EXTRA_SLOT_ID, SubscriptionManager.getSlotIndex(defaultDataSubscriptionId));
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Using vendor network settings for sub: " + defaultDataSubscriptionId);
        } else {
            intent = new Intent("android.settings.NETWORK_OPERATOR_SETTINGS");
            if (defaultDataSubscriptionId != -1) {
                intent.putExtra("android.provider.extra.SUB_ID", SubscriptionManager.getDefaultDataSubscriptionId());
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Using default network settings for sub: " + defaultDataSubscriptionId);
        }
        return intent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getPrimarySlotId(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), "oppo_multi_sim_network_primary_slot", 0);
    }

    private void setPrimarySlotId(int i) {
        if (i >= 0) {
            Settings.Global.putInt(this.mContext.getContentResolver(), "oppo_multi_sim_network_primary_slot", i);
            refreshState();
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setPrimarySlotId error slotId = " + i);
    }

    private void registerObserver(Uri uri, boolean z, ContentObserver contentObserver) {
        this.mContext.getContentResolver().registerContentObserver(uri, z, contentObserver);
    }

    private final class CellSignalCallback implements NetworkController.SignalCallback {
        private final CallbackInfo mInfo;

        private CellSignalCallback() {
            this.mInfo = new CallbackInfo();
        }

        @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
        public void setNoSims(boolean z, boolean z2) {
            CallbackInfo callbackInfo = this.mInfo;
            callbackInfo.noSim = z;
            SwitchCellularDataTile.this.refreshState(callbackInfo);
        }

        @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
        public void setIsAirplaneMode(NetworkController.IconState iconState) {
            this.mInfo.airplaneModeEnabled = iconState.visible;
            SwitchCellularDataTile.this.refreshState(this.mInfo);
        }
    }
}
