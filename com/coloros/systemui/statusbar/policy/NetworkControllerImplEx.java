package com.coloros.systemui.statusbar.policy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.util.SparseArray;
import com.android.systemui.statusbar.policy.MobileSignalController;
import com.color.compat.telephony.SubscriptionManagerNative;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.qs.ColorQSCarrierTextController;
import com.coloros.systemui.statusbar.observer.PrimarySlotObserver;
import com.coloros.systemui.statusbar.utils.StatusBarSettingsValueProxy;
import com.coloros.systemui.statusbar.utils.WifiUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkControllerImplEx {
    public static final String ACTION_IMS_STATE_CHANGED = "com.android.ims.IMS_STATE_CHANGED";
    private static final String ACTION_INCALLUI_CU_HD_AUDIO = "com.oppo.incallui.cu.hd.audio";
    public static final String ACTION_OPPO_START_CUSTOMIZE = "oppo.intent.action.OPPO_START_CUSTOMIZE";
    public static final String ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED = "org.codeaurora.intent.action.ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED";
    public static final String ACTION_WIFI_INVALID = "android.net.wifi.WIFI_NETWORK_INVALID";
    public static final String ACTION_WIFI_SWITCH_TO_DATA_NETWORK = "android.net.wifi.WIFI_TO_DATA";
    private static final String EXTRA_IFACE_NAME = "iface_name";
    private static final String EXTRA_INCALLUI_CU_HD_AUDIO_SHOW = "incallui_cu_hd_audio_show";
    private static final String EXTRA_WIFI_INVALID = "wifi_network_invalid";
    private static final String EXTRA_WIFI_NAME = "wlan1";
    public static final String EXTRA_WIFI_SWITCH_TO_DATA_NETWORK = "wifi_to_data";
    private static final int INVALID_SLOT_ID = -1;
    private static final String TAG = "NetworkControllerImplEx";
    private static final String WIFI2_NETWORK_CHANGE = "android.net.wifi2.WIFI_NETWORK_INVALID";
    private static final String WIFI2_STATE_CHANGE = "android.net.wifi2.STATE_CHANGE";
    private static NetworkControllerImplEx sInstance;
    private Context mContext;
    private int mMainCard;
    private boolean[] mSimInserted = {false, false};
    private boolean[] mSimForbidden = {false, false};
    private boolean[] mLastSimInserted = {false, false};
    private boolean[] mLastSimForbidden = {false, false};
    private boolean mIsWifiToData = false;
    private final PrimarySlotObserver mPrimarySlotObserver = new PrimarySlotObserver() { // from class: com.coloros.systemui.statusbar.policy.NetworkControllerImplEx.1
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            int primarySlotState = StatusBarSettingsValueProxy.getPrimarySlotState(NetworkControllerImplEx.this.mContext);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "primary slot changed:" + primarySlotState);
            NetworkControllerImplEx.this.mMainCard = primarySlotState;
        }
    };
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.statusbar.policy.NetworkControllerImplEx.2
        /* JADX WARN: Code duplicated, block: B:13:0x0029  */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            byte b;
            String action = intent.getAction();
            int iHashCode = action.hashCode();
            if (iHashCode != -504273429) {
                if (iHashCode == 1193721130 && action.equals(NetworkControllerImplEx.ACTION_INCALLUI_CU_HD_AUDIO)) {
                    b = 1;
                } else {
                    b = -1;
                }
            } else if (action.equals(NetworkControllerImplEx.ACTION_IMS_STATE_CHANGED)) {
                b = 0;
            } else {
                b = -1;
            }
            if (b == 0 || b != 1) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, NetworkControllerImplEx.TAG, "ACTION_INCALLUI_CU_HD_AUDIO, show:" + intent.getBooleanExtra(NetworkControllerImplEx.EXTRA_INCALLUI_CU_HD_AUDIO_SHOW, false));
        }
    };

    public static NetworkControllerImplEx getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new NetworkControllerImplEx(context);
        }
        return sInstance;
    }

    private NetworkControllerImplEx(Context context) {
        this.mContext = context;
        this.mPrimarySlotObserver.register(this.mContext, false);
        this.mSimInserted[0] = NetworkServiceProxy.getSimInserted(this.mContext, 0);
        this.mSimInserted[1] = NetworkServiceProxy.getSimInserted(this.mContext, 1);
        this.mSimForbidden[0] = NetworkServiceProxy.isSlotForbidden(this.mContext, 0);
        this.mSimForbidden[1] = NetworkServiceProxy.isSlotForbidden(this.mContext, 1);
        this.mMainCard = StatusBarSettingsValueProxy.getPrimarySlotState(this.mContext);
    }

    public void addAction(IntentFilter intentFilter) {
        intentFilter.addAction(ACTION_WIFI_SWITCH_TO_DATA_NETWORK);
        intentFilter.addAction(WIFI2_NETWORK_CHANGE);
        intentFilter.addAction(WIFI2_STATE_CHANGE);
        intentFilter.addAction(ACTION_OPPO_START_CUSTOMIZE);
    }

    public void registerReceiver(Looper looper) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_IMS_STATE_CHANGED);
        intentFilter.addAction(ACTION_INCALLUI_CU_HD_AUDIO);
        this.mContext.registerReceiver(this.mReceiver, intentFilter, null, new Handler(looper));
    }

    public int getMainCard() {
        return this.mMainCard;
    }

    /* JADX WARN: Code duplicated, block: B:18:0x0051  */
    public void handleBroadcast(Intent intent) {
        byte b;
        String action = intent.getAction();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleBroadcast:action = " + action);
        int iHashCode = action.hashCode();
        boolean z = false;
        if (iHashCode != -732833955) {
            if (iHashCode != 1536262175) {
                if (iHashCode == 1739549101 && action.equals(ACTION_WIFI_SWITCH_TO_DATA_NETWORK)) {
                    b = 0;
                } else {
                    b = -1;
                }
            } else if (action.equals(WIFI2_STATE_CHANGE)) {
                b = 2;
            } else {
                b = -1;
            }
        } else if (action.equals(WIFI2_NETWORK_CHANGE)) {
            b = 1;
        } else {
            b = -1;
        }
        if (b == 0) {
            this.mIsWifiToData = intent.getBooleanExtra(EXTRA_WIFI_SWITCH_TO_DATA_NETWORK, false);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ACTION_WIFI_SWITCH_TO_DATA_NETWORK, mIsWifiToData:" + this.mIsWifiToData);
            return;
        }
        if (b != 1) {
            if (b != 2) {
                return;
            }
            if (WifiUtils.INSTANCE.isWifiStateConnected(TAG, (NetworkInfo) intent.getParcelableExtra("networkInfo"))) {
                return;
            }
            ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).setWifiDouble(false);
            return;
        }
        if (TextUtils.equals(intent.getStringExtra(EXTRA_IFACE_NAME), EXTRA_WIFI_NAME)) {
            boolean booleanExtra = intent.getBooleanExtra(EXTRA_WIFI_INVALID, true);
            if (!booleanExtra && WifiUtils.INSTANCE.isDualWifiConnected(this.mContext)) {
                z = true;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "action = " + action + ", invalid = " + booleanExtra + ", doubleWifi = " + z);
            ((WifiSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(WifiSignalControllerEx.class)).setWifiDouble(z);
        }
    }

    public boolean isSimInserted(int i) {
        return this.mSimInserted[i];
    }

    public boolean[] getSimInsertedStatus() {
        return this.mSimInserted;
    }

    public boolean[] getSimForbiddenStatus() {
        return this.mSimForbidden;
    }

    public boolean[] getLastSimInserted() {
        return this.mLastSimInserted;
    }

    public boolean[] getLastSimForbidden() {
        return this.mLastSimForbidden;
    }

    public boolean isSimStateChange(int i) {
        boolean z;
        boolean[] zArr = this.mSimInserted;
        boolean z2 = zArr[i];
        boolean[] zArr2 = this.mLastSimInserted;
        if (z2 != zArr2[i]) {
            zArr2[i] = zArr[i];
            z = true;
        } else {
            z = false;
        }
        boolean[] zArr3 = this.mSimForbidden;
        boolean z3 = zArr3[i];
        boolean[] zArr4 = this.mLastSimForbidden;
        if (z3 == zArr4[i]) {
            return z;
        }
        zArr4[i] = zArr3[i];
        return true;
    }

    public void handleNotifyListeners(Intent intent, SparseArray<MobileSignalController> sparseArray) {
        if (CustomizeFeatureOption.hasSupportShowGInGPRS(this.mContext)) {
            String action = intent.getAction();
            byte b = -1;
            if (action.hashCode() == 475159355 && action.equals(ACTION_OPPO_START_CUSTOMIZE)) {
                b = 0;
            }
            if (b != 0) {
                return;
            }
            for (int i = 0; i < sparseArray.size(); i++) {
                sparseArray.valueAt(i).notifyListeners();
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0032  */
    public void handleSimStatusChange(Intent intent, SparseArray<MobileSignalController> sparseArray) {
        byte b;
        String action = intent.getAction();
        int intExtra = intent.getIntExtra("phone", -1);
        int iHashCode = action.hashCode();
        if (iHashCode != -229777127) {
            if (iHashCode == 2052218635 && action.equals(ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED)) {
                b = 1;
            } else {
                b = -1;
            }
        } else if (action.equals("android.intent.action.SIM_STATE_CHANGED")) {
            b = 0;
        } else {
            b = -1;
        }
        if ((b == 0 || b == 1) && intExtra > -1) {
            this.mSimInserted[intExtra] = NetworkServiceProxy.getSimInserted(this.mContext, intExtra);
            this.mSimForbidden[intExtra] = NetworkServiceProxy.isSlotForbidden(this.mContext, intExtra);
        }
        if (intExtra > -1 && (this.mLastSimForbidden[intExtra] != this.mSimForbidden[intExtra] || this.mLastSimInserted[intExtra] != this.mSimInserted[intExtra])) {
            for (int i = 0; i < sparseArray.size(); i++) {
                MobileSignalController mobileSignalControllerValueAt = sparseArray.valueAt(i);
                if (mobileSignalControllerValueAt.getSimSlotIndex() == intExtra) {
                    mobileSignalControllerValueAt.notifyListeners();
                }
            }
            if (ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED.equals(action)) {
                ColorQSCarrierTextController.getInstance(this.mContext).updateCarrierTextInBgThread();
            }
        }
        if (intExtra > -1) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleSimStatusChange,action = " + action + ",slotId = " + intExtra + ",mMainCard = " + this.mMainCard + ",mSimForbidden = " + this.mSimForbidden[intExtra] + ",mSimInserted  = " + this.mSimInserted[intExtra] + ",mLastSimForbidden = " + this.mLastSimForbidden[intExtra] + ",mLastSimInserted  = " + this.mLastSimInserted[intExtra]);
            this.mLastSimInserted[intExtra] = this.mSimInserted[intExtra];
            this.mLastSimForbidden[intExtra] = this.mSimForbidden[intExtra];
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleSimStatusChange slotId <= -1");
    }

    public boolean getIsWifiToData() {
        return this.mIsWifiToData;
    }

    public int getActiveDataSubscriptionId() {
        int activeDataSubscriptionId = SubscriptionManagerNative.getActiveDataSubscriptionId();
        if (activeDataSubscriptionId != -1) {
            return activeDataSubscriptionId;
        }
        int defaultSubscriptionId = getDefaultSubscriptionId();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getActiveDataSubscriptionId return -1, getDefaultSubscriptionId: " + defaultSubscriptionId);
        return defaultSubscriptionId;
    }

    private int getDefaultSubscriptionId() {
        SubscriptionManager subscriptionManagerFrom = SubscriptionManager.from(this.mContext);
        if (subscriptionManagerFrom == null) {
            return -1;
        }
        SubscriptionInfo defaultDataSubscriptionInfo = subscriptionManagerFrom.getDefaultDataSubscriptionInfo();
        if (defaultDataSubscriptionInfo == null) {
            List<SubscriptionInfo> activeSubscriptionInfoList = subscriptionManagerFrom.getActiveSubscriptionInfoList();
            if (activeSubscriptionInfoList == null || activeSubscriptionInfoList.size() <= 0) {
                return -1;
            }
            defaultDataSubscriptionInfo = activeSubscriptionInfoList.get(0);
        }
        return defaultDataSubscriptionInfo.getSubscriptionId();
    }
}
