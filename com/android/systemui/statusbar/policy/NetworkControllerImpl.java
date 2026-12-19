package com.android.systemui.statusbar.policy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.provider.Settings;
import android.telephony.CarrierConfigManager;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.MathUtils;
import android.util.SparseArray;
import androidx.slice.core.SliceHints;
import com.android.internal.annotations.GuardedBy;
import com.android.internal.annotations.VisibleForTesting;
import com.android.settingslib.net.DataUsageController;
import com.android.systemui.ConfigurationChangedReceiver;
import com.android.systemui.DemoMode;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.settings.CurrentUserTracker;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.qs.ColorQSCarrierTextController;
import com.coloros.systemui.statusbar.policy.CallbackHandlerEx;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NetworkControllerImpl extends BroadcastReceiver implements NetworkController, DemoMode, DataUsageController.NetworkNameProvider, ConfigurationChangedReceiver, Dumpable {
    private static final int EMERGENCY_ASSUMED_VOICE_CONTROLLER = 400;
    private static final int EMERGENCY_FIRST_CONTROLLER = 100;
    private static final int EMERGENCY_NO_CONTROLLERS = 0;
    private static final int EMERGENCY_NO_SUB = 300;
    private static final int EMERGENCY_VOICE_CONTROLLER = 200;
    private final AccessPointControllerImpl mAccessPoints;
    private int mActiveMobileDataSubscription;
    private boolean mAirplaneMode;
    private final CallbackHandler mCallbackHandler;
    private Config mConfig;
    private final BitSet mConnectedTransports;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private List<SubscriptionInfo> mCurrentSubscriptions;
    private int mCurrentUserId;
    private final DataSaverController mDataSaverController;
    private final DataUsageController mDataUsageController;
    private MobileSignalController mDefaultSignalController;
    private boolean mDemoInetCondition;
    private boolean mDemoMode;
    private WifiSignalController.WifiState mDemoWifiState;
    private int mEmergencySource;

    @VisibleForTesting
    final EthernetSignalController mEthernetSignalController;

    @VisibleForTesting
    FiveGServiceClient mFiveGServiceClient;
    private final boolean mHasMobileDataFeature;
    private boolean mHasNoSubs;
    private boolean mInetCondition;
    private boolean mIsEmergency;

    @VisibleForTesting
    ServiceState mLastServiceState;

    @VisibleForTesting
    boolean mListening;
    private Locale mLocale;
    private final Object mLock;

    @VisibleForTesting
    final SparseArray<MobileSignalController> mMobileSignalControllers;
    private final TelephonyManager mPhone;
    private PhoneStateListener mPhoneStateListener;
    private final Handler mReceiverHandler;
    private final Runnable mRegisterListeners;
    private boolean mSimDetected;
    private final SubscriptionDefaults mSubDefaults;
    private SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionListener;
    private final SubscriptionManager mSubscriptionManager;
    private boolean mUserSetup;
    private final CurrentUserTracker mUserTracker;
    private final BitSet mValidatedTransports;
    private final WifiManager mWifiManager;

    @VisibleForTesting
    final WifiSignalController mWifiSignalController;
    static final String TAG = "NetworkController";
    static final boolean DEBUG = Log.isLoggable(TAG, 3);
    static final boolean CHATTY = Log.isLoggable("NetworkControllerChat", 3);

    @Inject
    public NetworkControllerImpl(Context context, @Named(Dependency.BG_LOOPER_NAME) Looper looper, DeviceProvisionedController deviceProvisionedController) {
        this(context, (ConnectivityManager) context.getSystemService("connectivity"), (TelephonyManager) context.getSystemService("phone"), (WifiManager) context.getSystemService("wifi"), SubscriptionManager.from(context), Config.readConfig(context), looper, new CallbackHandlerEx(), new AccessPointControllerImpl(context), new DataUsageController(context), new SubscriptionDefaults(), deviceProvisionedController);
        this.mReceiverHandler.post(this.mRegisterListeners);
    }

    @VisibleForTesting
    NetworkControllerImpl(Context context, ConnectivityManager connectivityManager, TelephonyManager telephonyManager, WifiManager wifiManager, SubscriptionManager subscriptionManager, Config config, Looper looper, CallbackHandler callbackHandler, AccessPointControllerImpl accessPointControllerImpl, DataUsageController dataUsageController, SubscriptionDefaults subscriptionDefaults, final DeviceProvisionedController deviceProvisionedController) {
        this.mLock = new Object();
        this.mActiveMobileDataSubscription = -1;
        this.mMobileSignalControllers = new SparseArray<>();
        this.mConnectedTransports = new BitSet();
        this.mValidatedTransports = new BitSet();
        this.mAirplaneMode = false;
        this.mLocale = null;
        this.mCurrentSubscriptions = new ArrayList();
        this.mRegisterListeners = new Runnable() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.9
            @Override // java.lang.Runnable
            public void run() {
                NetworkControllerImpl.this.registerListeners();
            }
        };
        this.mContext = context;
        this.mConfig = config;
        this.mReceiverHandler = new Handler(looper);
        this.mCallbackHandler = callbackHandler;
        this.mDataSaverController = new DataSaverControllerImpl(context);
        this.mSubscriptionManager = subscriptionManager;
        this.mSubDefaults = subscriptionDefaults;
        this.mConnectivityManager = connectivityManager;
        this.mHasMobileDataFeature = this.mConnectivityManager.isNetworkSupported(0);
        this.mPhone = telephonyManager;
        this.mWifiManager = wifiManager;
        this.mLocale = this.mContext.getResources().getConfiguration().locale;
        this.mAccessPoints = accessPointControllerImpl;
        this.mDataUsageController = dataUsageController;
        this.mDataUsageController.setNetworkController(this);
        this.mDataUsageController.setCallback(new DataUsageController.Callback() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.1
            @Override // com.android.settingslib.net.DataUsageController.Callback
            public void onMobileDataEnabled(boolean z) {
                NetworkControllerImpl.this.mCallbackHandler.setMobileDataEnabled(z);
            }
        });
        this.mWifiSignalController = new WifiSignalController(this.mContext, this.mHasMobileDataFeature, this.mCallbackHandler, this, this.mWifiManager);
        this.mEthernetSignalController = new EthernetSignalController(this.mContext, this.mCallbackHandler, this);
        updateAirplaneMode(true);
        this.mUserTracker = new CurrentUserTracker(this.mContext) { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.2
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i) {
                NetworkControllerImpl.this.onUserSwitched(i);
            }
        };
        this.mUserTracker.startTracking();
        deviceProvisionedController.addCallback(new DeviceProvisionedController.DeviceProvisionedListener() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.3
            @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
            public void onUserSetupChanged() {
                NetworkControllerImpl networkControllerImpl = NetworkControllerImpl.this;
                DeviceProvisionedController deviceProvisionedController2 = deviceProvisionedController;
                networkControllerImpl.setUserSetupComplete(deviceProvisionedController2.isUserSetup(deviceProvisionedController2.getCurrentUser()));
            }
        });
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            this.mFiveGServiceClient = FiveGServiceClient.getInstance(context);
        }
        this.mConnectivityManager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.4
            private Network mLastNetwork;
            private NetworkCapabilities mLastNetworkCapabilities;

            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                NetworkCapabilities networkCapabilities2 = this.mLastNetworkCapabilities;
                boolean z = networkCapabilities2 != null && networkCapabilities2.hasCapability(16);
                boolean zHasCapability = networkCapabilities.hasCapability(16);
                if (network.equals(this.mLastNetwork) && networkCapabilities.equalsTransportTypes(this.mLastNetworkCapabilities) && zHasCapability == z) {
                    return;
                }
                this.mLastNetwork = network;
                this.mLastNetworkCapabilities = networkCapabilities;
                NetworkControllerImpl.this.updateConnectivity();
            }
        }, this.mReceiverHandler);
        this.mPhoneStateListener = new PhoneStateListener(looper) { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.5
            @Override // android.telephony.PhoneStateListener
            public void onActiveDataSubscriptionIdChanged(int i) {
                NetworkControllerImpl.this.mActiveMobileDataSubscription = i;
                NetworkControllerImpl.this.doUpdateMobileControllers();
            }
        };
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public DataSaverController getDataSaverController() {
        return this.mDataSaverController;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerListeners() {
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            MobileSignalController mobileSignalControllerValueAt = this.mMobileSignalControllers.valueAt(i);
            mobileSignalControllerValueAt.registerListener();
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                mobileSignalControllerValueAt.registerFiveGStateListener(this.mFiveGServiceClient);
            }
        }
        if (this.mSubscriptionListener == null) {
            this.mSubscriptionListener = new SubListener();
        }
        this.mSubscriptionManager.addOnSubscriptionsChangedListener(this.mSubscriptionListener);
        this.mPhone.listen(this.mPhoneStateListener, 4194304);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.wifi.RSSI_CHANGED");
        intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        intentFilter.addAction("android.net.wifi.STATE_CHANGE");
        intentFilter.addAction("android.intent.action.SIM_STATE_CHANGED");
        intentFilter.addAction("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED");
        intentFilter.addAction("android.intent.action.ACTION_DEFAULT_VOICE_SUBSCRIPTION_CHANGED");
        intentFilter.addAction("android.intent.action.SERVICE_STATE");
        intentFilter.addAction("android.provider.Telephony.SPN_STRINGS_UPDATED");
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        intentFilter.addAction("android.net.conn.INET_CONDITION_ACTION");
        intentFilter.addAction("android.intent.action.AIRPLANE_MODE");
        intentFilter.addAction("android.telephony.action.CARRIER_CONFIG_CHANGED");
        intentFilter.addAction("android.intent.action.ANY_DATA_STATE");
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            intentFilter.addAction(NetworkControllerImplEx.ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED);
            intentFilter.addAction(NetworkControllerImplEx.ACTION_WIFI_INVALID);
            ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).addAction(intentFilter);
        }
        this.mContext.registerReceiver(this, intentFilter, null, this.mReceiverHandler);
        this.mListening = true;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).registerReceiver(this.mReceiverHandler.getLooper());
            this.mReceiverHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$NetworkControllerImpl$4U4fPYc4pdCrI_ch6wKvin8iUeI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$registerListeners$0$NetworkControllerImpl();
                }
            });
        }
        updateMobileControllers();
    }

    public /* synthetic */ void lambda$registerListeners$0$NetworkControllerImpl() {
        if (this.mLastServiceState == null) {
            this.mLastServiceState = this.mPhone.getServiceState();
            if (this.mMobileSignalControllers.size() == 0) {
                SimStateHelper.getInstance(this.mContext).handleServiceStateChanged(0, this.mLastServiceState);
                ColorQSCarrierTextController.getInstance(this.mContext).updateCarrierText();
            }
        }
    }

    private void unregisterListeners() {
        this.mListening = false;
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            MobileSignalController mobileSignalControllerValueAt = this.mMobileSignalControllers.valueAt(i);
            mobileSignalControllerValueAt.unregisterListener();
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                mobileSignalControllerValueAt.unregisterFiveGStateListener(this.mFiveGServiceClient);
            }
        }
        this.mSubscriptionManager.removeOnSubscriptionsChangedListener(this.mSubscriptionListener);
        this.mContext.unregisterReceiver(this);
    }

    public int getConnectedWifiLevel() {
        return this.mWifiSignalController.getState().level;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public NetworkController.AccessPointController getAccessPointController() {
        return this.mAccessPoints;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public DataUsageController getMobileDataController() {
        return this.mDataUsageController;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public void addEmergencyListener(NetworkController.EmergencyListener emergencyListener) {
        this.mCallbackHandler.setListening(emergencyListener, true);
        this.mCallbackHandler.setEmergencyCallsOnly(isEmergencyOnly());
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public void removeEmergencyListener(NetworkController.EmergencyListener emergencyListener) {
        this.mCallbackHandler.setListening(emergencyListener, false);
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public boolean hasMobileDataFeature() {
        return this.mHasMobileDataFeature;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public boolean hasVoiceCallingFeature() {
        return this.mPhone.getPhoneType() != 0;
    }

    private MobileSignalController getDataController() {
        int defaultDataSubId = this.mSubDefaults.getDefaultDataSubId();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getDataController dataSubId:" + defaultDataSubId + ",SubscriptionManager.getDefaultDataSubscriptionId:" + SubscriptionManager.getDefaultDataSubscriptionId());
        if (!SubscriptionManager.isValidSubscriptionId(defaultDataSubId)) {
            if (DEBUG) {
                Log.e(TAG, "No data sim selected");
            }
            return this.mDefaultSignalController;
        }
        if (this.mMobileSignalControllers.indexOfKey(defaultDataSubId) >= 0) {
            return this.mMobileSignalControllers.get(defaultDataSubId);
        }
        if (DEBUG) {
            Log.e(TAG, "Cannot find controller for data sub: " + defaultDataSubId);
        }
        return this.mDefaultSignalController;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController, com.android.settingslib.net.DataUsageController.NetworkNameProvider
    public String getMobileDataNetworkName() {
        MobileSignalController dataController = getDataController();
        return dataController != null ? dataController.getState().networkNameData : "";
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public int getNumberSubscriptions() {
        return this.mMobileSignalControllers.size();
    }

    public boolean isEmergencyOnly() {
        if (this.mMobileSignalControllers.size() == 0) {
            this.mEmergencySource = 0;
            ServiceState serviceState = this.mLastServiceState;
            return serviceState != null && serviceState.isEmergencyOnly();
        }
        int defaultVoiceSubId = this.mSubDefaults.getDefaultVoiceSubId();
        if (!SubscriptionManager.isValidSubscriptionId(defaultVoiceSubId)) {
            for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
                MobileSignalController mobileSignalControllerValueAt = this.mMobileSignalControllers.valueAt(i);
                if (mobileSignalControllerValueAt == null) {
                    return true;
                }
                if (!mobileSignalControllerValueAt.getState().isEmergency) {
                    this.mEmergencySource = mobileSignalControllerValueAt.mSubscriptionInfo.getSubscriptionId() + 100;
                    if (DEBUG) {
                        Log.d(TAG, "Found emergency " + mobileSignalControllerValueAt.mTag);
                    }
                    return false;
                }
            }
        }
        if (this.mMobileSignalControllers.indexOfKey(defaultVoiceSubId) >= 0) {
            this.mEmergencySource = defaultVoiceSubId + 200;
            if (DEBUG) {
                Log.d(TAG, "Getting emergency from " + defaultVoiceSubId);
            }
            return this.mMobileSignalControllers.get(defaultVoiceSubId).getState().isEmergency;
        }
        if (this.mMobileSignalControllers.size() == 1) {
            this.mEmergencySource = this.mMobileSignalControllers.keyAt(0) + 400;
            if (DEBUG) {
                Log.d(TAG, "Getting assumed emergency from " + this.mMobileSignalControllers.keyAt(0));
            }
            return this.mMobileSignalControllers.valueAt(0).getState().isEmergency;
        }
        if (DEBUG) {
            Log.e(TAG, "Cannot find controller for voice sub: " + defaultVoiceSubId);
        }
        this.mEmergencySource = defaultVoiceSubId + 300;
        return true;
    }

    void recalculateEmergency() {
        this.mIsEmergency = isEmergencyOnly();
        this.mCallbackHandler.setEmergencyCallsOnly(this.mIsEmergency);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.android.systemui.statusbar.policy.NetworkController, com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(NetworkController.SignalCallback signalCallback) {
        signalCallback.setSubs(this.mCurrentSubscriptions);
        signalCallback.setIsAirplaneMode(new NetworkController.IconState(this.mAirplaneMode, R.drawable.stat_sys_airplane_mode, R.string.accessibility_airplane_mode, this.mContext));
        signalCallback.setNoSims(this.mHasNoSubs, this.mSimDetected);
        this.mWifiSignalController.notifyListeners(signalCallback);
        this.mEthernetSignalController.notifyListeners(signalCallback);
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).notifyListeners(signalCallback);
        }
        this.mCallbackHandler.setListening(signalCallback, true);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.android.systemui.statusbar.policy.NetworkController, com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(NetworkController.SignalCallback signalCallback) {
        this.mCallbackHandler.setListening(signalCallback, false);
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.android.systemui.statusbar.policy.NetworkControllerImpl$6] */
    @Override // com.android.systemui.statusbar.policy.NetworkController
    public void setWifiEnabled(final boolean z) {
        new AsyncTask<Void, Void, Void>() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.6
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public Void doInBackground(Void... voidArr) {
                NetworkControllerImpl.this.mWifiManager.setWifiEnabled(z);
                return null;
            }
        }.execute(new Void[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onUserSwitched(int i) {
        this.mCurrentUserId = i;
        this.mAccessPoints.onUserSwitched(i);
        updateConnectivity();
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onReceive: intent=" + intent);
        }
        switch (intent.getAction()) {
            case "android.net.conn.CONNECTIVITY_CHANGE":
            case "android.net.conn.INET_CONDITION_ACTION":
                updateConnectivity();
                return;
            case "android.intent.action.AIRPLANE_MODE":
                refreshLocale();
                updateAirplaneMode(false);
                return;
            case "android.intent.action.ACTION_DEFAULT_VOICE_SUBSCRIPTION_CHANGED":
                recalculateEmergency();
                return;
            case "android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED":
                break;
            case "android.intent.action.SIM_STATE_CHANGED":
                if (intent.getBooleanExtra("rebroadcastOnUnlock", false)) {
                    return;
                }
                if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                    ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).handleSimStatusChange(intent, this.mMobileSignalControllers);
                }
                updateMobileControllers();
                return;
            case "android.intent.action.SERVICE_STATE":
                this.mLastServiceState = ServiceState.newFromBundle(intent.getExtras());
                if (this.mMobileSignalControllers.size() == 0) {
                    recalculateEmergency();
                    if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                        SimStateHelper.getInstance(this.mContext).handleServiceStateChanged(intent.getIntExtra("slot", -1), this.mLastServiceState);
                        ColorQSCarrierTextController.getInstance(this.mContext).updateCarrierText();
                        return;
                    }
                    return;
                }
                return;
            case "android.telephony.action.CARRIER_CONFIG_CHANGED":
                this.mConfig = Config.readConfig(this.mContext);
                this.mReceiverHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$ybM43k5QVX_SxWbQACu1XwL3Knk
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.handleConfigurationChanged();
                    }
                });
                return;
            case "org.codeaurora.intent.action.ACTION_UICC_MANUAL_PROVISION_STATUS_CHANGED":
                ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).handleSimStatusChange(intent, this.mMobileSignalControllers);
                return;
            case "oppo.intent.action.OPPO_START_CUSTOMIZE":
                ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).handleNotifyListeners(intent, this.mMobileSignalControllers);
                return;
            default:
                int intExtra = intent.getIntExtra("subscription", -1);
                if (SubscriptionManager.isValidSubscriptionId(intExtra)) {
                    if (this.mMobileSignalControllers.indexOfKey(intExtra) >= 0) {
                        this.mMobileSignalControllers.get(intExtra).handleBroadcast(intent);
                        return;
                    } else {
                        updateMobileControllers();
                        return;
                    }
                }
                this.mWifiSignalController.handleBroadcast(intent);
                return;
        }
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).handleBroadcast(intent);
        }
        this.mConfig = Config.readConfig(this.mContext);
        this.mReceiverHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$ybM43k5QVX_SxWbQACu1XwL3Knk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.handleConfigurationChanged();
            }
        });
    }

    @Override // com.android.systemui.ConfigurationChangedReceiver
    public void onConfigurationChanged(Configuration configuration) {
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            refreshLocale();
        } else {
            this.mConfig = Config.readConfig(this.mContext);
            this.mReceiverHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.7
                @Override // java.lang.Runnable
                public void run() {
                    NetworkControllerImpl.this.handleConfigurationChanged();
                }
            });
        }
    }

    @VisibleForTesting
    void handleConfigurationChanged() {
        updateMobileControllers();
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).setConfiguration(this.mConfig);
        }
        refreshLocale();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMobileControllers() {
        if (this.mListening) {
            doUpdateMobileControllers();
        }
    }

    private void filterMobileSubscriptionInSameGroup(List<SubscriptionInfo> list) {
        if (list.size() == 2) {
            SubscriptionInfo subscriptionInfo = list.get(0);
            SubscriptionInfo subscriptionInfo2 = list.get(1);
            if (subscriptionInfo.getGroupUuid() == null || !subscriptionInfo.getGroupUuid().equals(subscriptionInfo2.getGroupUuid())) {
                return;
            }
            if (subscriptionInfo.isOpportunistic() || subscriptionInfo2.isOpportunistic()) {
                if (CarrierConfigManager.getDefaultConfig().getBoolean("always_show_primary_signal_bar_in_opportunistic_network_boolean")) {
                    if (!subscriptionInfo.isOpportunistic()) {
                        subscriptionInfo = subscriptionInfo2;
                    }
                    list.remove(subscriptionInfo);
                } else {
                    if (subscriptionInfo.getSubscriptionId() == this.mActiveMobileDataSubscription) {
                        subscriptionInfo = subscriptionInfo2;
                    }
                    list.remove(subscriptionInfo);
                }
            }
        }
    }

    @VisibleForTesting
    void doUpdateMobileControllers() {
        List activeSubscriptionInfoList = this.mSubscriptionManager.getActiveSubscriptionInfoList(false);
        if (activeSubscriptionInfoList == null) {
            activeSubscriptionInfoList = Collections.emptyList();
        }
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi() && activeSubscriptionInfoList != null) {
            Iterator<SubscriptionInfo> it = activeSubscriptionInfoList.iterator();
            while (it.hasNext()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "doUpdateMobileControllers: " + it.next());
            }
        }
        filterMobileSubscriptionInSameGroup(activeSubscriptionInfoList);
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi() && hasCorrectMobileControllers(activeSubscriptionInfoList)) {
            updateNoSims();
            return;
        }
        synchronized (this.mLock) {
            setCurrentSubscriptionsLocked(activeSubscriptionInfoList);
        }
        updateNoSims();
        recalculateEmergency();
    }

    @VisibleForTesting
    protected void updateNoSims() {
        boolean z = this.mHasMobileDataFeature && this.mMobileSignalControllers.size() == 0;
        boolean zHasAnySim = hasAnySim();
        if (z == this.mHasNoSubs && zHasAnySim == this.mSimDetected) {
            return;
        }
        this.mHasNoSubs = z;
        this.mSimDetected = zHasAnySim;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi() && this.mHasNoSubs) {
            ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).resetVolteStatus();
        }
        this.mCallbackHandler.setNoSims(this.mHasNoSubs, this.mSimDetected);
    }

    private boolean hasAnySim() {
        int simCount = this.mPhone.getSimCount();
        for (int i = 0; i < simCount; i++) {
            int simState = this.mPhone.getSimState(i);
            if (simState != 1 && simState != 0) {
                return true;
            }
        }
        return false;
    }

    @GuardedBy({"mLock"})
    @VisibleForTesting
    public void setCurrentSubscriptionsLocked(List<SubscriptionInfo> list) {
        int i;
        Collections.sort(list, new Comparator<SubscriptionInfo>() { // from class: com.android.systemui.statusbar.policy.NetworkControllerImpl.8
            @Override // java.util.Comparator
            public int compare(SubscriptionInfo subscriptionInfo, SubscriptionInfo subscriptionInfo2) {
                int simSlotIndex;
                int simSlotIndex2;
                if (subscriptionInfo.getSimSlotIndex() == subscriptionInfo2.getSimSlotIndex()) {
                    simSlotIndex = subscriptionInfo.getSubscriptionId();
                    simSlotIndex2 = subscriptionInfo2.getSubscriptionId();
                } else {
                    simSlotIndex = subscriptionInfo.getSimSlotIndex();
                    simSlotIndex2 = subscriptionInfo2.getSimSlotIndex();
                }
                return simSlotIndex - simSlotIndex2;
            }
        });
        this.mCurrentSubscriptions = list;
        SparseArray sparseArray = new SparseArray();
        for (int i2 = 0; i2 < this.mMobileSignalControllers.size(); i2++) {
            sparseArray.put(this.mMobileSignalControllers.keyAt(i2), this.mMobileSignalControllers.valueAt(i2));
        }
        this.mMobileSignalControllers.clear();
        int size = list.size();
        int i3 = 0;
        while (i3 < size) {
            int subscriptionId = list.get(i3).getSubscriptionId();
            if (sparseArray.indexOfKey(subscriptionId) >= 0) {
                if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "update mobile signal conntroller subId = " + subscriptionId + " simSlotIndex = " + list.get(i3).getSimSlotIndex() + " carrierName = " + ((Object) list.get(i3).getCarrierName()) + " iconTint = " + list.get(i3).getIconTint());
                    ((MobileSignalController) sparseArray.get(subscriptionId)).setSubs(list.get(i3));
                }
                this.mMobileSignalControllers.put(subscriptionId, (MobileSignalController) sparseArray.get(subscriptionId));
                sparseArray.remove(subscriptionId);
                i = size;
            } else {
                if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "create mobile signal conntroller subId = " + subscriptionId + " simSlotIndex = " + list.get(i3).getSimSlotIndex() + " carrierName = " + ((Object) list.get(i3).getCarrierName()) + " iconTint = " + list.get(i3).getIconTint());
                }
                i = size;
                MobileSignalController mobileSignalController = new MobileSignalController(this.mContext, this.mConfig, this.mHasMobileDataFeature, this.mPhone.createForSubscriptionId(subscriptionId), this.mCallbackHandler, this, list.get(i3), this.mSubDefaults, this.mReceiverHandler.getLooper());
                mobileSignalController.setUserSetupComplete(this.mUserSetup);
                this.mMobileSignalControllers.put(subscriptionId, mobileSignalController);
                if (list.get(i3).getSimSlotIndex() == 0) {
                    this.mDefaultSignalController = mobileSignalController;
                }
                if (this.mListening) {
                    mobileSignalController.registerListener();
                    if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                        mobileSignalController.registerFiveGStateListener(this.mFiveGServiceClient);
                    }
                }
            }
            i3++;
            size = i;
        }
        if (this.mListening) {
            for (int i4 = 0; i4 < sparseArray.size(); i4++) {
                int iKeyAt = sparseArray.keyAt(i4);
                if (sparseArray.get(iKeyAt) == this.mDefaultSignalController) {
                    this.mDefaultSignalController = null;
                }
                ((MobileSignalController) sparseArray.get(iKeyAt)).unregisterListener();
                if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                    ((MobileSignalController) sparseArray.get(iKeyAt)).unregisterFiveGStateListener(this.mFiveGServiceClient);
                }
            }
        }
        this.mCallbackHandler.setSubs(list);
        notifyAllListeners();
        pushConnectivityToSignals();
        updateAirplaneMode(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setUserSetupComplete(final boolean z) {
        this.mReceiverHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$NetworkControllerImpl$8S0AEfzpddaLuo_a_D4xFAJ8V58
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setUserSetupComplete$1$NetworkControllerImpl(z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleSetUserSetupComplete, reason: merged with bridge method [inline-methods] */
    public void lambda$setUserSetupComplete$1$NetworkControllerImpl(boolean z) {
        this.mUserSetup = z;
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).setUserSetupComplete(this.mUserSetup);
        }
    }

    @VisibleForTesting
    boolean hasCorrectMobileControllers(List<SubscriptionInfo> list) {
        if (list.size() != this.mMobileSignalControllers.size()) {
            return false;
        }
        Iterator<SubscriptionInfo> it = list.iterator();
        while (it.hasNext()) {
            if (this.mMobileSignalControllers.indexOfKey(it.next().getSubscriptionId()) < 0) {
                return false;
            }
        }
        return true;
    }

    private void updateAirplaneMode(boolean z) {
        boolean z2 = Settings.Global.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) == 1;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateAirplaneMode airplaneMode=" + z2 + " mAirplaneMode=" + this.mAirplaneMode + " force=" + z);
        }
        if (z2 != this.mAirplaneMode || z) {
            this.mAirplaneMode = z2;
            for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
                this.mMobileSignalControllers.valueAt(i).setAirplaneMode(this.mAirplaneMode);
            }
            notifyListeners();
        }
    }

    private void refreshLocale() {
        Locale locale = this.mContext.getResources().getConfiguration().locale;
        if (locale.equals(this.mLocale)) {
            return;
        }
        this.mLocale = locale;
        this.mWifiSignalController.refreshLocale();
        notifyAllListeners();
    }

    private void notifyAllListeners() {
        notifyListeners();
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).notifyListeners();
        }
        this.mWifiSignalController.notifyListeners();
        this.mEthernetSignalController.notifyListeners();
    }

    private void notifyListeners() {
        this.mCallbackHandler.setIsAirplaneMode(new NetworkController.IconState(this.mAirplaneMode, R.drawable.stat_sys_airplane_mode, R.string.accessibility_airplane_mode, this.mContext));
        this.mCallbackHandler.setNoSims(this.mHasNoSubs, this.mSimDetected);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConnectivity() {
        this.mConnectedTransports.clear();
        this.mValidatedTransports.clear();
        for (NetworkCapabilities networkCapabilities : this.mConnectivityManager.getDefaultNetworkCapabilitiesForUser(this.mCurrentUserId)) {
            for (int i : networkCapabilities.getTransportTypes()) {
                this.mConnectedTransports.set(i);
                if (networkCapabilities.hasCapability(16)) {
                    this.mValidatedTransports.set(i);
                }
            }
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateConnectivity: mConnectedTransports=" + this.mConnectedTransports);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateConnectivity: mValidatedTransports=" + this.mValidatedTransports);
        this.mInetCondition = this.mValidatedTransports.isEmpty() ^ true;
        pushConnectivityToSignals();
    }

    private void pushConnectivityToSignals() {
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).updateConnectivity(this.mConnectedTransports, this.mValidatedTransports);
        }
        this.mWifiSignalController.updateConnectivity(this.mConnectedTransports, this.mValidatedTransports);
        this.mEthernetSignalController.updateConnectivity(this.mConnectedTransports, this.mValidatedTransports);
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("NetworkController state:");
        printWriter.println("  - telephony ------");
        printWriter.print("  hasVoiceCallingFeature()=");
        printWriter.println(hasVoiceCallingFeature());
        printWriter.println("  - connectivity ------");
        printWriter.print("  mConnectedTransports=");
        printWriter.println(this.mConnectedTransports);
        printWriter.print("  mValidatedTransports=");
        printWriter.println(this.mValidatedTransports);
        printWriter.print("  mInetCondition=");
        printWriter.println(this.mInetCondition);
        printWriter.print("  mAirplaneMode=");
        printWriter.println(this.mAirplaneMode);
        printWriter.print("  mLocale=");
        printWriter.println(this.mLocale);
        printWriter.print("  mLastServiceState=");
        printWriter.println(this.mLastServiceState);
        printWriter.print("  mIsEmergency=");
        printWriter.println(this.mIsEmergency);
        printWriter.print("  mEmergencySource=");
        printWriter.println(emergencyToString(this.mEmergencySource));
        for (int i = 0; i < this.mMobileSignalControllers.size(); i++) {
            this.mMobileSignalControllers.valueAt(i).dump(printWriter);
        }
        this.mWifiSignalController.dump(printWriter);
        this.mEthernetSignalController.dump(printWriter);
        this.mAccessPoints.dump(printWriter);
    }

    private static final String emergencyToString(int i) {
        if (i > 300) {
            return "ASSUMED_VOICE_CONTROLLER(" + (i - 200) + NavigationBarInflaterView.KEY_CODE_END;
        }
        if (i > 300) {
            return "NO_SUB(" + (i - 300) + NavigationBarInflaterView.KEY_CODE_END;
        }
        if (i > 200) {
            return "VOICE_CONTROLLER(" + (i - 200) + NavigationBarInflaterView.KEY_CODE_END;
        }
        if (i <= 100) {
            return i == 0 ? "NO_CONTROLLERS" : "UNKNOWN_SOURCE";
        }
        return "FIRST_CONTROLLER(" + (i - 100) + NavigationBarInflaterView.KEY_CODE_END;
    }

    /* JADX WARN: Code duplicated, block: B:202:0x03d6  */
    /* JADX WARN: Code duplicated, block: B:70:0x015f  */
    @Override // com.android.systemui.DemoMode
    public void dispatchDemoCommand(String str, Bundle bundle) {
        int i;
        byte b;
        MobileSignalController.MobileIconGroup mobileIconGroup;
        byte b2;
        if (!this.mDemoMode && str.equals(DemoMode.COMMAND_ENTER)) {
            if (DEBUG) {
                Log.d(TAG, "Entering demo mode");
            }
            unregisterListeners();
            this.mDemoMode = true;
            this.mDemoInetCondition = this.mInetCondition;
            this.mDemoWifiState = this.mWifiSignalController.getState();
            this.mDemoWifiState.ssid = "DemoMode";
            return;
        }
        if (this.mDemoMode && str.equals(DemoMode.COMMAND_EXIT)) {
            if (DEBUG) {
                Log.d(TAG, "Exiting demo mode");
            }
            this.mDemoMode = false;
            updateMobileControllers();
            for (int i2 = 0; i2 < this.mMobileSignalControllers.size(); i2++) {
                this.mMobileSignalControllers.valueAt(i2).resetLastState();
            }
            this.mWifiSignalController.resetLastState();
            this.mReceiverHandler.post(this.mRegisterListeners);
            notifyAllListeners();
            return;
        }
        if (this.mDemoMode && str.equals(DemoMode.COMMAND_NETWORK)) {
            String string = bundle.getString("airplane");
            if (string != null) {
                this.mCallbackHandler.setIsAirplaneMode(new NetworkController.IconState(string.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW), R.drawable.stat_sys_airplane_mode, R.string.accessibility_airplane_mode, this.mContext));
            }
            String string2 = bundle.getString("fully");
            if (string2 != null) {
                this.mDemoInetCondition = Boolean.parseBoolean(string2);
                BitSet bitSet = new BitSet();
                if (this.mDemoInetCondition) {
                    bitSet.set(this.mWifiSignalController.mTransportType);
                }
                this.mWifiSignalController.updateConnectivity(bitSet, bitSet);
                for (int i3 = 0; i3 < this.mMobileSignalControllers.size(); i3++) {
                    MobileSignalController mobileSignalControllerValueAt = this.mMobileSignalControllers.valueAt(i3);
                    if (this.mDemoInetCondition) {
                        bitSet.set(mobileSignalControllerValueAt.mTransportType);
                    }
                    mobileSignalControllerValueAt.updateConnectivity(bitSet, bitSet);
                }
            }
            String string3 = bundle.getString("wifi");
            if (string3 != null) {
                boolean zEquals = string3.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW);
                String string4 = bundle.getString("level");
                if (string4 != null) {
                    this.mDemoWifiState.level = string4.equals(PictorialWallpaperInfo.NULL) ? -1 : Math.min(Integer.parseInt(string4), WifiIcons.WIFI_LEVEL_COUNT - 1);
                    WifiSignalController.WifiState wifiState = this.mDemoWifiState;
                    wifiState.connected = wifiState.level >= 0;
                }
                String string5 = bundle.getString(SliceHints.HINT_ACTIVITY);
                if (string5 != null) {
                    int iHashCode = string5.hashCode();
                    if (iHashCode != 3365) {
                        if (iHashCode != 110414) {
                            if (iHashCode == 100357129 && string5.equals("inout")) {
                                b2 = 0;
                            } else {
                                b2 = -1;
                            }
                        } else if (string5.equals("out")) {
                            b2 = 2;
                        } else {
                            b2 = -1;
                        }
                    } else if (string5.equals("in")) {
                        b2 = 1;
                    } else {
                        b2 = -1;
                    }
                    if (b2 == 0) {
                        this.mWifiSignalController.setActivity(3);
                    } else if (b2 == 1) {
                        this.mWifiSignalController.setActivity(1);
                    } else if (b2 == 2) {
                        this.mWifiSignalController.setActivity(2);
                    } else {
                        this.mWifiSignalController.setActivity(0);
                    }
                } else {
                    this.mWifiSignalController.setActivity(0);
                }
                String string6 = bundle.getString("ssid");
                if (string6 != null) {
                    this.mDemoWifiState.ssid = string6;
                }
                this.mDemoWifiState.enabled = zEquals;
                this.mWifiSignalController.notifyListeners();
            }
            String string7 = bundle.getString("sims");
            if (string7 != null) {
                int iConstrain = MathUtils.constrain(Integer.parseInt(string7), 1, 8);
                ArrayList arrayList = new ArrayList();
                if (iConstrain != this.mMobileSignalControllers.size()) {
                    this.mMobileSignalControllers.clear();
                    int activeSubscriptionInfoCountMax = this.mSubscriptionManager.getActiveSubscriptionInfoCountMax();
                    for (int i4 = activeSubscriptionInfoCountMax; i4 < activeSubscriptionInfoCountMax + iConstrain; i4++) {
                        arrayList.add(addSignalController(i4, i4));
                    }
                    this.mCallbackHandler.setSubs(arrayList);
                    for (int i5 = 0; i5 < this.mMobileSignalControllers.size(); i5++) {
                        this.mMobileSignalControllers.get(this.mMobileSignalControllers.keyAt(i5)).notifyListeners();
                    }
                }
            }
            String string8 = bundle.getString("nosim");
            if (string8 != null) {
                this.mHasNoSubs = string8.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW);
                this.mCallbackHandler.setNoSims(this.mHasNoSubs, this.mSimDetected);
            }
            String string9 = bundle.getString("mobile");
            if (string9 != null) {
                boolean zEquals2 = string9.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW);
                String string10 = bundle.getString("datatype");
                String string11 = bundle.getString("slot");
                int iConstrain2 = MathUtils.constrain(TextUtils.isEmpty(string11) ? 0 : Integer.parseInt(string11), 0, 8);
                ArrayList arrayList2 = new ArrayList();
                while (this.mMobileSignalControllers.size() <= iConstrain2) {
                    int size = this.mMobileSignalControllers.size();
                    arrayList2.add(addSignalController(size, size));
                }
                if (!arrayList2.isEmpty()) {
                    this.mCallbackHandler.setSubs(arrayList2);
                }
                MobileSignalController mobileSignalControllerValueAt2 = this.mMobileSignalControllers.valueAt(iConstrain2);
                mobileSignalControllerValueAt2.getState().dataSim = string10 != null;
                mobileSignalControllerValueAt2.getState().isDefault = string10 != null;
                mobileSignalControllerValueAt2.getState().dataConnected = string10 != null;
                if (string10 != null) {
                    MobileSignalController.MobileState state = mobileSignalControllerValueAt2.getState();
                    if (string10.equals("1x")) {
                        mobileIconGroup = TelephonyIcons.ONE_X;
                    } else if (string10.equals("3g")) {
                        mobileIconGroup = TelephonyIcons.THREE_G;
                    } else if (string10.equals("4g")) {
                        mobileIconGroup = TelephonyIcons.FOUR_G;
                    } else if (string10.equals("4g+")) {
                        mobileIconGroup = TelephonyIcons.FOUR_G_PLUS;
                    } else if (string10.equals("e")) {
                        mobileIconGroup = TelephonyIcons.E;
                    } else if (string10.equals("g")) {
                        mobileIconGroup = TelephonyIcons.G;
                    } else if (string10.equals("h")) {
                        mobileIconGroup = TelephonyIcons.H;
                    } else if (string10.equals("h+")) {
                        mobileIconGroup = TelephonyIcons.H_PLUS;
                    } else if (string10.equals("lte")) {
                        mobileIconGroup = TelephonyIcons.LTE;
                    } else if (string10.equals("lte+")) {
                        mobileIconGroup = TelephonyIcons.LTE_PLUS;
                    } else if (string10.equals("dis")) {
                        mobileIconGroup = TelephonyIcons.DATA_DISABLED;
                    } else {
                        mobileIconGroup = string10.equals("not") ? TelephonyIcons.NOT_DEFAULT_DATA : TelephonyIcons.UNKNOWN;
                    }
                    state.iconGroup = mobileIconGroup;
                }
                if (bundle.containsKey("roam")) {
                    mobileSignalControllerValueAt2.getState().roaming = TestModeReceiver.EXTRA_TEST_MODE_SHOW.equals(bundle.getString("roam"));
                }
                String string12 = bundle.getString("level");
                if (string12 != null) {
                    mobileSignalControllerValueAt2.getState().level = string12.equals(PictorialWallpaperInfo.NULL) ? -1 : Math.min(Integer.parseInt(string12), 5);
                    mobileSignalControllerValueAt2.getState().connected = mobileSignalControllerValueAt2.getState().level >= 0;
                }
                if (bundle.containsKey("inflate")) {
                    for (int i6 = 0; i6 < this.mMobileSignalControllers.size(); i6++) {
                        this.mMobileSignalControllers.valueAt(i6).mInflateSignalStrengths = "true".equals(bundle.getString("inflate"));
                    }
                }
                String string13 = bundle.getString(SliceHints.HINT_ACTIVITY);
                if (string13 != null) {
                    mobileSignalControllerValueAt2.getState().dataConnected = true;
                    int iHashCode2 = string13.hashCode();
                    if (iHashCode2 != 3365) {
                        if (iHashCode2 != 110414) {
                            if (iHashCode2 == 100357129 && string13.equals("inout")) {
                                b = 0;
                            } else {
                                b = -1;
                            }
                        } else if (string13.equals("out")) {
                            b = 2;
                        } else {
                            b = -1;
                        }
                    } else if (string13.equals("in")) {
                        b = 1;
                    } else {
                        b = -1;
                    }
                    if (b == 0) {
                        i = 0;
                        mobileSignalControllerValueAt2.setActivity(3);
                    } else if (b == 1) {
                        i = 0;
                        mobileSignalControllerValueAt2.setActivity(1);
                    } else if (b == 2) {
                        i = 0;
                        mobileSignalControllerValueAt2.setActivity(2);
                    } else {
                        i = 0;
                        mobileSignalControllerValueAt2.setActivity(0);
                    }
                } else {
                    i = 0;
                    mobileSignalControllerValueAt2.setActivity(0);
                }
                mobileSignalControllerValueAt2.getState().enabled = zEquals2;
                mobileSignalControllerValueAt2.notifyListeners();
            } else {
                i = 0;
            }
            String string14 = bundle.getString("carriernetworkchange");
            if (string14 != null) {
                boolean zEquals3 = string14.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW);
                while (i < this.mMobileSignalControllers.size()) {
                    this.mMobileSignalControllers.valueAt(i).setCarrierNetworkChangeMode(zEquals3);
                    i++;
                }
            }
        }
    }

    private SubscriptionInfo addSignalController(int i, int i2) {
        SubscriptionInfo subscriptionInfo = new SubscriptionInfo(i, "", i2, "", "", 0, 0, "", 0, null, null, null, "", false, null, null);
        MobileSignalController mobileSignalController = new MobileSignalController(this.mContext, this.mConfig, this.mHasMobileDataFeature, this.mPhone.createForSubscriptionId(subscriptionInfo.getSubscriptionId()), this.mCallbackHandler, this, subscriptionInfo, this.mSubDefaults, this.mReceiverHandler.getLooper());
        this.mMobileSignalControllers.put(i, mobileSignalController);
        mobileSignalController.getState().userSetup = true;
        return subscriptionInfo;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public boolean hasEmergencyCryptKeeperText() {
        return EncryptionHelper.IS_DATA_ENCRYPTED;
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController
    public boolean isRadioOn() {
        return !this.mAirplaneMode;
    }

    private class SubListener extends SubscriptionManager.OnSubscriptionsChangedListener {
        private SubListener() {
        }

        @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
        public void onSubscriptionsChanged() {
            NetworkControllerImpl.this.updateMobileControllers();
        }
    }

    public static class SubscriptionDefaults {
        public int getDefaultVoiceSubId() {
            return SubscriptionManager.getDefaultVoiceSubscriptionId();
        }

        public int getDefaultDataSubId() {
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                return ((NetworkControllerImplEx) ColorOSSystemUiManager.getInstance().getComponent(NetworkControllerImplEx.class)).getActiveDataSubscriptionId();
            }
            return SubscriptionManager.getDefaultDataSubscriptionId();
        }
    }

    @VisibleForTesting
    static class Config {
        static final int NR_CONNECTED = 2;
        static final int NR_CONNECTED_MMWAVE = 1;
        static final int NR_NOT_RESTRICTED = 3;
        static final int NR_RESTRICTED = 4;
        private static final Map<String, Integer> NR_STATUS_STRING_TO_INDEX = new HashMap(4);
        boolean hspaDataDistinguishable;
        Map<Integer, MobileSignalController.MobileIconGroup> nr5GIconMap = new HashMap();
        boolean showAtLeast3G = false;
        boolean alwaysShowCdmaRssi = false;
        boolean show4gForLte = false;
        boolean hideLtePlus = false;
        boolean inflateSignalStrengths = false;
        boolean alwaysShowDataRatIcon = false;
        public String patternOfCarrierSpecificDataIcon = "";
        boolean showRsrpSignalLevelforLTE = false;
        boolean hideNoInternetState = false;
        boolean showVolteIcon = false;
        boolean alwaysShowNetworkTypeIcon = false;

        Config() {
        }

        static {
            NR_STATUS_STRING_TO_INDEX.put("connected_mmwave", 1);
            NR_STATUS_STRING_TO_INDEX.put("connected", 2);
            NR_STATUS_STRING_TO_INDEX.put("not_restricted", 3);
            NR_STATUS_STRING_TO_INDEX.put("restricted", 4);
        }

        static Config readConfig(Context context) {
            Config config = new Config();
            Resources resources = context.getResources();
            config.showAtLeast3G = resources.getBoolean(R.bool.config_showMin3G);
            config.alwaysShowCdmaRssi = resources.getBoolean(ResourceUtil.android_bool_config_alwaysUseCdmaRssi);
            config.hspaDataDistinguishable = resources.getBoolean(R.bool.config_hspa_data_distinguishable);
            config.inflateSignalStrengths = resources.getBoolean(R.bool.config_inflateSignalStrength);
            config.alwaysShowNetworkTypeIcon = context.getResources().getBoolean(R.bool.config_alwaysShowTypeIcon);
            config.showRsrpSignalLevelforLTE = resources.getBoolean(R.bool.config_showRsrpSignalLevelforLTE);
            config.hideNoInternetState = resources.getBoolean(R.bool.config_hideNoInternetState);
            config.showVolteIcon = resources.getBoolean(R.bool.config_display_volte);
            CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService("carrier_config");
            SubscriptionManager.from(context);
            PersistableBundle configForSubId = carrierConfigManager.getConfigForSubId(SubscriptionManager.getDefaultDataSubscriptionId());
            if (configForSubId != null) {
                config.alwaysShowDataRatIcon = configForSubId.getBoolean("always_show_data_rat_icon_bool");
                config.show4gForLte = configForSubId.getBoolean("show_4g_for_lte_data_icon_bool");
                config.hideLtePlus = configForSubId.getBoolean("hide_lte_plus_data_icon_bool");
                config.patternOfCarrierSpecificDataIcon = configForSubId.getString("show_carrier_data_icon_pattern_string");
                String string = configForSubId.getString("5g_icon_configuration_string");
                if (!TextUtils.isEmpty(string)) {
                    for (String str : string.trim().split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
                        add5GIconMapping(str, config);
                    }
                }
            }
            return config;
        }

        @VisibleForTesting
        static void add5GIconMapping(String str, Config config) {
            String[] strArrSplit = str.trim().toLowerCase().split(":");
            if (strArrSplit.length != 2) {
                if (NetworkControllerImpl.DEBUG) {
                    Log.e(NetworkControllerImpl.TAG, "Invalid 5G icon configuration, config = " + str);
                    return;
                }
                return;
            }
            String str2 = strArrSplit[0];
            String str3 = strArrSplit[1];
            if (!str3.equals("none") && NR_STATUS_STRING_TO_INDEX.containsKey(str2) && TelephonyIcons.ICON_NAME_TO_ICON.containsKey(str3)) {
                config.nr5GIconMap.put(NR_STATUS_STRING_TO_INDEX.get(str2), TelephonyIcons.ICON_NAME_TO_ICON.get(str3));
            }
        }
    }
}
