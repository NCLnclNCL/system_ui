package com.android.systemui.statusbar.policy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.CellSignalStrengthNr;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsMmTelManager;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.feature.MmTelFeature;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.ImsException;
import com.android.ims.ImsManager;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.telephony.PhoneConstants;
import com.android.settingslib.Utils;
import com.android.settingslib.graph.SignalDrawable;
import com.android.settingslib.net.SignalStrengthUtil;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.customize.systemui.statusbar.policy.MobileSignalExpController;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.qs.ColorQSCarrierTextController;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import java.io.PrintWriter;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class MobileSignalController extends SignalController<MobileState, MobileIconGroup> {
    private static final int NETWORK_TYPE_LTE_CA_5GE = 21;
    private int mCallState;
    private ImsMmTelManager.CapabilityCallback mCapabilityCallback;
    private CellSignalStrengthNr mCellSignalStrengthNr;
    private FiveGServiceClient mClient;
    private NetworkControllerImpl.Config mConfig;
    private int mDataNetType;
    private int mDataState;
    private MobileIconGroup mDefaultIcons;
    private final NetworkControllerImpl.SubscriptionDefaults mDefaults;

    @VisibleForTesting
    FiveGServiceClient.FiveGServiceState mFiveGState;

    @VisibleForTesting
    FiveGStateListener mFiveGStateListener;
    private ImsManager mImsManager;
    private ImsManager.Connector mImsManagerConnector;
    private final ImsMmTelManager.RegistrationCallback mImsRegistrationCallback;

    @VisibleForTesting
    boolean mInflateSignalStrengths;
    private boolean mIsPhoneLinstenerRegisted;
    private PhoneConstants.DataState mMMSDataState;
    private final String mNetworkNameDefault;
    private final String mNetworkNameSeparator;
    final SparseArray<MobileIconGroup> mNetworkToIconLookup;
    private final ContentObserver mObserver;
    private final TelephonyManager mPhone;

    @VisibleForTesting
    final PhoneStateListener mPhoneStateListener;
    private ServiceState mServiceState;
    private SignalStrength mSignalStrength;
    SubscriptionInfo mSubscriptionInfo;
    private final BroadcastReceiver mVolteSwitchObserver;

    public MobileSignalController(Context context, NetworkControllerImpl.Config config, boolean z, TelephonyManager telephonyManager, CallbackHandler callbackHandler, NetworkControllerImpl networkControllerImpl, SubscriptionInfo subscriptionInfo, NetworkControllerImpl.SubscriptionDefaults subscriptionDefaults, Looper looper) {
        StringBuilder sb = new StringBuilder();
        sb.append("MobileSignalController(");
        sb.append(ColorOSFeatureOption.isOppoSystemuiNetworkUi() ? subscriptionInfo.getSimSlotIndex() : subscriptionInfo.getSubscriptionId());
        sb.append(NavigationBarInflaterView.KEY_CODE_END);
        super(sb.toString(), context, 0, callbackHandler, networkControllerImpl);
        this.mDataNetType = 0;
        this.mDataState = 0;
        this.mMMSDataState = PhoneConstants.DataState.DISCONNECTED;
        this.mInflateSignalStrengths = false;
        this.mCallState = 0;
        this.mIsPhoneLinstenerRegisted = true;
        this.mCapabilityCallback = new ImsMmTelManager.CapabilityCallback() { // from class: com.android.systemui.statusbar.policy.MobileSignalController.3
            @Override // android.telephony.ims.ImsMmTelManager.CapabilityCallback
            public void onCapabilitiesStatusChanged(MmTelFeature.MmTelCapabilities mmTelCapabilities) {
                ((MobileState) MobileSignalController.this.mCurrentState).voiceCapable = mmTelCapabilities.isCapable(1);
                ((MobileState) MobileSignalController.this.mCurrentState).videoCapable = mmTelCapabilities.isCapable(2);
                if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                    String str = MobileSignalController.this.mTag;
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append("onCapabilitiesStatusChanged isVoiceCapable = ");
                    sb2.append(((MobileState) MobileSignalController.this.mCurrentState).voiceCapable);
                    sb2.append(" isVideoCapable = ");
                    sb2.append(((MobileState) MobileSignalController.this.mCurrentState).videoCapable);
                    sb2.append(" RegistrationTech = ");
                    sb2.append(MobileSignalController.this.mImsManager == null ? 0 : MobileSignalController.this.mImsManager.getRegistrationTech());
                    Log.d(str, sb2.toString());
                } else {
                    Log.d(MobileSignalController.this.mTag, "onCapabilitiesStatusChanged isVoiceCapable=" + ((MobileState) MobileSignalController.this.mCurrentState).voiceCapable + " isVideoCapable=" + ((MobileState) MobileSignalController.this.mCurrentState).videoCapable);
                }
                MobileSignalController.this.notifyListenersIfNecessary();
                if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi() || MobileSignalController.this.isDirty()) {
                    return;
                }
                if (((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isVolteOrVowifiStatusChange(MobileSignalController.this.getSimSlotIndex(), ((MobileState) MobileSignalController.this.mCurrentState).voiceCapable, ((MobileState) MobileSignalController.this.mCurrentState).videoCapable, MobileSignalController.this.mImsManager == null ? -1 : MobileSignalController.this.mImsManager.getRegistrationTech())) {
                    MobileSignalController.this.notifyListeners();
                }
            }
        };
        this.mImsRegistrationCallback = new ImsMmTelManager.RegistrationCallback() { // from class: com.android.systemui.statusbar.policy.MobileSignalController.4
            public void onRegistered(int i) {
                Log.d(MobileSignalController.this.mTag, "onRegistered imsTransportType=" + i);
                ((MobileState) MobileSignalController.this.mCurrentState).imsRegistered = true;
                MobileSignalController.this.notifyListenersIfNecessary();
            }

            public void onRegistering(int i) {
                Log.d(MobileSignalController.this.mTag, "onRegistering imsTransportType=" + i);
                ((MobileState) MobileSignalController.this.mCurrentState).imsRegistered = false;
                MobileSignalController.this.notifyListenersIfNecessary();
            }

            public void onUnregistered(ImsReasonInfo imsReasonInfo) {
                Log.d(MobileSignalController.this.mTag, "onDeregistered imsReasonInfo=" + imsReasonInfo);
                ((MobileState) MobileSignalController.this.mCurrentState).imsRegistered = false;
                MobileSignalController.this.notifyListenersIfNecessary();
            }
        };
        this.mVolteSwitchObserver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.policy.MobileSignalController.5
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                Log.d(MobileSignalController.this.mTag, "action=" + intent.getAction());
                if (MobileSignalController.this.mConfig.showVolteIcon) {
                    MobileSignalController.this.notifyListeners();
                }
            }
        };
        this.mNetworkToIconLookup = new SparseArray<>();
        this.mConfig = config;
        this.mPhone = telephonyManager;
        this.mDefaults = subscriptionDefaults;
        this.mSubscriptionInfo = subscriptionInfo;
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            this.mFiveGStateListener = new FiveGStateListener();
            this.mFiveGState = new FiveGServiceClient.FiveGServiceState();
        }
        this.mPhoneStateListener = new MobilePhoneStateListener(looper);
        this.mNetworkNameSeparator = getStringIfExists(R.string.status_bar_network_name_separator);
        this.mNetworkNameDefault = getStringIfExists(ResourceUtil.android_string_lockscreen_carrier_default);
        mapIconSets();
        String string = subscriptionInfo.getCarrierName() != null ? subscriptionInfo.getCarrierName().toString() : this.mNetworkNameDefault;
        MobileState mobileState = (MobileState) this.mLastState;
        ((MobileState) this.mCurrentState).networkName = string;
        mobileState.networkName = string;
        MobileState mobileState2 = (MobileState) this.mLastState;
        ((MobileState) this.mCurrentState).networkNameData = string;
        mobileState2.networkNameData = string;
        MobileState mobileState3 = (MobileState) this.mLastState;
        ((MobileState) this.mCurrentState).enabled = z;
        mobileState3.enabled = z;
        MobileState mobileState4 = (MobileState) this.mLastState;
        MobileState mobileState5 = (MobileState) this.mCurrentState;
        MobileIconGroup mobileIconGroup = this.mDefaultIcons;
        mobileState5.iconGroup = mobileIconGroup;
        mobileState4.iconGroup = mobileIconGroup;
        updateDataSim();
        int simSlotIndex = this.mSubscriptionInfo.getSimSlotIndex();
        setSimSlotIndex(simSlotIndex);
        this.mImsManagerConnector = new ImsManager.Connector(this.mContext, simSlotIndex, new ImsManager.Connector.Listener() { // from class: com.android.systemui.statusbar.policy.MobileSignalController.1
            public void connectionReady(ImsManager imsManager) throws ImsException {
                Log.d(MobileSignalController.this.mTag, "ImsManager: connection ready.");
                MobileSignalController.this.mImsManager = imsManager;
                MobileSignalController.this.setListeners();
            }

            public void connectionUnavailable() {
                Log.d(MobileSignalController.this.mTag, "ImsManager: connection unavailable.");
                MobileSignalController.this.removeListeners();
            }
        });
        this.mObserver = new ContentObserver(new Handler(looper)) { // from class: com.android.systemui.statusbar.policy.MobileSignalController.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z2) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, MobileSignalController.this.mTag, "onChange--------");
                MobileSignalController.this.updateTelephony();
            }
        };
    }

    public void setConfiguration(NetworkControllerImpl.Config config) {
        this.mConfig = config;
        updateInflateSignalStrength();
        mapIconSets();
        updateTelephony();
    }

    public int getDataContentDescription() {
        return getIcons().mDataContentDescription;
    }

    public void setAirplaneMode(boolean z) {
        ((MobileState) this.mCurrentState).airplaneMode = z;
        notifyListenersIfNecessary();
    }

    public void setUserSetupComplete(boolean z) {
        ((MobileState) this.mCurrentState).userSetup = z;
        notifyListenersIfNecessary();
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public void updateConnectivity(BitSet bitSet, BitSet bitSet2) {
        boolean z = bitSet2.get(this.mTransportType);
        ((MobileState) this.mCurrentState).isDefault = bitSet.get(this.mTransportType);
        int i = 1;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            MobileState mobileState = (MobileState) this.mCurrentState;
            if (!z && ((MobileState) this.mCurrentState).isDefault) {
                i = 0;
            }
            mobileState.inetCondition = i;
        } else {
            ((MobileState) this.mCurrentState).inetCondition = 1;
        }
        notifyListenersIfNecessary();
    }

    public void setCarrierNetworkChangeMode(boolean z) {
        ((MobileState) this.mCurrentState).carrierNetworkChangeMode = z;
        updateTelephony();
    }

    public void setSubs(SubscriptionInfo subscriptionInfo) {
        if (this.mSubscriptionInfo != subscriptionInfo) {
            this.mSubscriptionInfo = subscriptionInfo;
            if (this.mSubscriptionInfo.getIconTint() == 1) {
                ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).updateDataType(getSimSlotIndex(), this.mDataNetType, this.mServiceState, this.mSubscriptionInfo.getIconTint());
                notifyListeners();
            }
        }
    }

    public void registerListener() {
        this.mPhone.listen(this.mPhoneStateListener, 66017);
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("mobile_data"), true, this.mObserver);
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("mobile_data" + this.mSubscriptionInfo.getSubscriptionId()), true, this.mObserver);
        this.mContext.registerReceiver(this.mVolteSwitchObserver, new IntentFilter("org.codeaurora.intent.action.ACTION_ENHANCE_4G_SWITCH"));
        this.mImsManagerConnector.connect();
        this.mIsPhoneLinstenerRegisted = true;
    }

    public void unregisterListener() {
        this.mPhone.listen(this.mPhoneStateListener, 0);
        this.mContext.getContentResolver().unregisterContentObserver(this.mObserver);
        this.mContext.unregisterReceiver(this.mVolteSwitchObserver);
        this.mImsManagerConnector.disconnect();
        this.mIsPhoneLinstenerRegisted = false;
    }

    private void mapIconSets() {
        this.mNetworkToIconLookup.clear();
        this.mNetworkToIconLookup.put(5, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(6, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(12, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(14, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(3, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(17, TelephonyIcons.THREE_G);
        this.mNetworkToIconLookup.put(20, TelephonyIcons.FIVE_G_SA);
        if (!this.mConfig.showAtLeast3G) {
            this.mNetworkToIconLookup.put(0, TelephonyIcons.UNKNOWN);
            this.mNetworkToIconLookup.put(2, TelephonyIcons.E);
            this.mNetworkToIconLookup.put(4, TelephonyIcons.ONE_X);
            this.mNetworkToIconLookup.put(7, TelephonyIcons.ONE_X);
            this.mDefaultIcons = TelephonyIcons.G;
        } else {
            this.mNetworkToIconLookup.put(0, TelephonyIcons.THREE_G);
            this.mNetworkToIconLookup.put(2, TelephonyIcons.THREE_G);
            this.mNetworkToIconLookup.put(4, TelephonyIcons.THREE_G);
            this.mNetworkToIconLookup.put(7, TelephonyIcons.THREE_G);
            this.mDefaultIcons = TelephonyIcons.THREE_G;
        }
        MobileIconGroup mobileIconGroup = TelephonyIcons.THREE_G;
        MobileIconGroup mobileIconGroup2 = TelephonyIcons.THREE_G;
        if (this.mConfig.hspaDataDistinguishable) {
            mobileIconGroup = TelephonyIcons.H;
            mobileIconGroup2 = TelephonyIcons.H_PLUS;
        }
        this.mNetworkToIconLookup.put(8, mobileIconGroup);
        this.mNetworkToIconLookup.put(9, mobileIconGroup);
        this.mNetworkToIconLookup.put(10, mobileIconGroup);
        this.mNetworkToIconLookup.put(15, mobileIconGroup2);
        if (this.mConfig.show4gForLte) {
            this.mNetworkToIconLookup.put(13, TelephonyIcons.FOUR_G);
            if (this.mConfig.hideLtePlus) {
                this.mNetworkToIconLookup.put(19, TelephonyIcons.FOUR_G);
            } else {
                this.mNetworkToIconLookup.put(19, TelephonyIcons.FOUR_G_PLUS);
            }
        } else {
            this.mNetworkToIconLookup.put(13, TelephonyIcons.LTE);
            if (this.mConfig.hideLtePlus) {
                this.mNetworkToIconLookup.put(19, TelephonyIcons.LTE);
            } else {
                this.mNetworkToIconLookup.put(19, TelephonyIcons.LTE_PLUS);
            }
        }
        this.mNetworkToIconLookup.put(21, TelephonyIcons.LTE_CA_5G_E);
        this.mNetworkToIconLookup.put(18, TelephonyIcons.WFC);
    }

    private void updateInflateSignalStrength() {
        this.mInflateSignalStrengths = SignalStrengthUtil.shouldInflateSignalStrength(this.mContext, this.mSubscriptionInfo.getSubscriptionId());
    }

    private int getNumLevels() {
        return this.mInflateSignalStrengths ? 6 : 5;
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public int getCurrentIconId() {
        if (((MobileState) this.mCurrentState).iconGroup == TelephonyIcons.CARRIER_NETWORK_CHANGE) {
            return SignalDrawable.getCarrierChangeState(getNumLevels());
        }
        if (((MobileState) this.mCurrentState).connected) {
            int i = ((MobileState) this.mCurrentState).level;
            if (this.mInflateSignalStrengths) {
                i++;
            }
            boolean z = true;
            boolean z2 = ((MobileState) this.mCurrentState).userSetup && (((MobileState) this.mCurrentState).iconGroup == TelephonyIcons.DATA_DISABLED || ((MobileState) this.mCurrentState).iconGroup == TelephonyIcons.NOT_DEFAULT_DATA);
            boolean z3 = ((MobileState) this.mCurrentState).inetCondition == 0;
            if (!z2 && !z3) {
                z = false;
            }
            return SignalDrawable.getState(i, getNumLevels(), this.mConfig.hideNoInternetState ? false : z);
        }
        if (((MobileState) this.mCurrentState).enabled) {
            return SignalDrawable.getEmptyState(getNumLevels());
        }
        return 0;
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public int getQsCurrentIconId() {
        return getCurrentIconId();
    }

    private boolean isVolteSwitchOn() {
        ImsManager imsManager = this.mImsManager;
        return imsManager != null && imsManager.isEnhanced4gLteModeSettingEnabledByUser();
    }

    private int getVolteResId() {
        int voiceNetworkType = getVoiceNetworkType();
        if ((((MobileState) this.mCurrentState).voiceCapable || ((MobileState) this.mCurrentState).videoCapable) && ((MobileState) this.mCurrentState).imsRegistered) {
            return R.drawable.ic_volte;
        }
        int i = this.mDataNetType;
        if (i == 13 || i == 19 || voiceNetworkType == 13 || voiceNetworkType == 19) {
            return R.drawable.ic_volte_no_voice;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setListeners() {
        ImsManager imsManager = this.mImsManager;
        if (imsManager == null) {
            Log.e(this.mTag, "setListeners mImsManager is null");
            return;
        }
        try {
            imsManager.addCapabilitiesCallback(this.mCapabilityCallback);
            this.mImsManager.addRegistrationCallback(this.mImsRegistrationCallback);
            Log.d(this.mTag, "addCapabilitiesCallback " + this.mCapabilityCallback + " into " + this.mImsManager);
            Log.d(this.mTag, "addRegistrationCallback " + this.mImsRegistrationCallback + " into " + this.mImsManager);
        } catch (ImsException unused) {
            Log.d(this.mTag, "unable to addCapabilitiesCallback callback.");
        }
        queryImsState();
    }

    private void queryImsState() {
        TelephonyManager telephonyManagerCreateForSubscriptionId = this.mPhone.createForSubscriptionId(this.mSubscriptionInfo.getSubscriptionId());
        ((MobileState) this.mCurrentState).voiceCapable = telephonyManagerCreateForSubscriptionId.isVolteAvailable();
        ((MobileState) this.mCurrentState).videoCapable = telephonyManagerCreateForSubscriptionId.isVideoTelephonyAvailable();
        ((MobileState) this.mCurrentState).imsRegistered = this.mPhone.isImsRegistered(this.mSubscriptionInfo.getSubscriptionId());
        if (DEBUG) {
            Log.d(this.mTag, "queryImsState tm=" + telephonyManagerCreateForSubscriptionId + " phone=" + this.mPhone + " voiceCapable=" + ((MobileState) this.mCurrentState).voiceCapable + " videoCapable=" + ((MobileState) this.mCurrentState).videoCapable + " imsResitered=" + ((MobileState) this.mCurrentState).imsRegistered);
        }
        notifyListenersIfNecessary();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeListeners() {
        ImsManager imsManager = this.mImsManager;
        if (imsManager == null) {
            Log.e(this.mTag, "removeListeners mImsManager is null");
            return;
        }
        try {
            imsManager.removeCapabilitiesCallback(this.mCapabilityCallback);
            this.mImsManager.removeRegistrationListener(this.mImsRegistrationCallback);
            Log.d(this.mTag, "removeCapabilitiesCallback " + this.mCapabilityCallback + " from " + this.mImsManager);
            Log.d(this.mTag, "removeRegistrationCallback " + this.mImsRegistrationCallback + " from " + this.mImsManager);
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                ((MobileState) this.mCurrentState).imsRegistered = false;
                ((MobileState) this.mCurrentState).voiceCapable = false;
                ((MobileState) this.mCurrentState).videoCapable = false;
                if (((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isVolteOrVowifiStatusChange(getSimSlotIndex(), false, false, -1)) {
                    notifyListeners();
                }
            }
        } catch (ImsException unused) {
            Log.d(this.mTag, "unable to remove callback.");
        }
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public void notifyListeners(NetworkController.SignalCallback signalCallback) {
        NetworkController.IconState iconState;
        String str;
        NetworkController.IconState iconState2;
        int i;
        int volteResId;
        int dataTypeIcon;
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi() || this.mIsPhoneLinstenerRegisted) {
            MobileIconGroup icons = getIcons();
            boolean z = (((MobileState) this.mCurrentState).iconGroup == TelephonyIcons.DATA_DISABLED || ((MobileState) this.mCurrentState).iconGroup == TelephonyIcons.NOT_DEFAULT_DATA) && ((MobileState) this.mCurrentState).userSetup;
            String stringIfExists = getStringIfExists(getContentDescription());
            String stringIfExists2 = getStringIfExists(icons.mDataContentDescription);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                if (this.mDataNetType == 100) {
                    stringIfExists2 = this.mContext.getString(R.string.data_connection_5g);
                } else if (!isDataDisabled() && ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getOppoDataType(getSimSlotIndex(), this.mDataNetType) == 9) {
                    stringIfExists2 = getStringIfExists(R.string.quick_settings_data_connection_4_5G);
                }
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                stringIfExists2 = ((MobileSignalExpController) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalExpController.class)).updateDataContentDescription(this.mDataNetType, stringIfExists2, ((MobileState) this.mCurrentState).dataConnected, getSimSlotIndex());
            }
            if (((MobileState) this.mCurrentState).inetCondition == 0) {
                stringIfExists2 = this.mContext.getString(R.string.data_connection_no_internet);
            }
            String str2 = stringIfExists2;
            boolean z2 = ((MobileState) this.mCurrentState).dataConnected || z;
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                iconState = new NetworkController.IconState(!((MobileState) this.mCurrentState).airplaneMode, ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getSignalStrengthIcon(getSimSlotIndex(), ((MobileState) this.mCurrentState).level, Utils.isInService(this.mServiceState)), stringIfExists);
            } else {
                iconState = new NetworkController.IconState(((MobileState) this.mCurrentState).enabled && !((MobileState) this.mCurrentState).airplaneMode, getCurrentIconId(), stringIfExists);
            }
            if (((MobileState) this.mCurrentState).dataSim) {
                int i2 = (z2 || this.mConfig.alwaysShowDataRatIcon) ? icons.mQsDataType : 0;
                iconState2 = new NetworkController.IconState(((MobileState) this.mCurrentState).enabled && !((MobileState) this.mCurrentState).isEmergency, getQsCurrentIconId(), stringIfExists);
                str = ((MobileState) this.mCurrentState).isEmergency ? null : ((MobileState) this.mCurrentState).networkName;
                i = i2;
            } else {
                str = null;
                iconState2 = null;
                i = 0;
            }
            boolean z3 = ((MobileState) this.mCurrentState).dataConnected && !((MobileState) this.mCurrentState).carrierNetworkChangeMode && ((MobileState) this.mCurrentState).activityIn;
            boolean z4 = ((MobileState) this.mCurrentState).dataConnected && !((MobileState) this.mCurrentState).carrierNetworkChangeMode && ((MobileState) this.mCurrentState).activityOut;
            boolean z5 = (((MobileState) this.mCurrentState).isDefault || z) & z2;
            int i3 = (z5 || this.mConfig.alwaysShowDataRatIcon || this.mConfig.alwaysShowNetworkTypeIcon) ? icons.mDataType : 0;
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                MobileSignalControllerEx mobileSignalControllerEx = (MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class);
                int simSlotIndex = getSimSlotIndex();
                boolean zIsVolteSwitchOn = isVolteSwitchOn();
                int voiceNetworkType = getVoiceNetworkType();
                int i4 = this.mDataNetType;
                boolean z6 = ((MobileState) this.mCurrentState).voiceCapable;
                boolean z7 = ((MobileState) this.mCurrentState).videoCapable;
                boolean z8 = ((MobileState) this.mCurrentState).imsRegistered;
                ImsManager imsManager = this.mImsManager;
                int registrationTech = imsManager == null ? 0 : imsManager.getRegistrationTech();
                ServiceState serviceState = this.mServiceState;
                ImsManager imsManager2 = this.mImsManager;
                mobileSignalControllerEx.updateVolteOrVowifiIcon(simSlotIndex, zIsVolteSwitchOn, voiceNetworkType, i4, z6, z7, z8, registrationTech, serviceState, imsManager2 != null && imsManager2.isWfcEnabledByUser());
                dataTypeIcon = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).getDataTypeIcon(getSimSlotIndex(), this.mDataNetType, Utils.isInService(this.mServiceState));
                volteResId = 0;
            } else {
                volteResId = (this.mConfig.showVolteIcon && isVolteSwitchOn()) ? getVolteResId() : 0;
                dataTypeIcon = i3;
            }
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                String str3 = this.mTag;
                StringBuilder sb = new StringBuilder();
                sb.append("notifyListeners:subid = ");
                sb.append(this.mSubscriptionInfo.getSubscriptionId());
                sb.append(",mobileSignalVisible = ");
                sb.append(iconState.visible);
                sb.append(",mDataNetType:");
                sb.append(this.mDataNetType);
                sb.append(",hasService = ");
                sb.append(Utils.isInService(this.mServiceState));
                sb.append(",voiceNetType = ");
                sb.append(getVoiceNetworkType());
                sb.append("/,level = ");
                sb.append(((MobileState) this.mCurrentState).level);
                sb.append(",signalStrengthIcon = ");
                sb.append(StatusBarUtils.getResourceName(iconState.icon, this.mContext));
                sb.append(",dataTypeIcon = ");
                sb.append(StatusBarUtils.getResourceName(dataTypeIcon, this.mContext));
                sb.append(",voiceRegType = ");
                ServiceState serviceState2 = this.mServiceState;
                sb.append(serviceState2 != null ? Integer.valueOf(serviceState2.getVoiceRegState()) : null);
                sb.append(",dataRegType = ");
                ServiceState serviceState3 = this.mServiceState;
                sb.append(serviceState3 != null ? Integer.valueOf(serviceState3.getDataRegState()) : null);
                sb.append(",mCurrentState.dataSim = ");
                sb.append(((MobileState) this.mCurrentState).dataSim);
                sb.append(",dataContentDescription = ");
                sb.append(str2);
                sb.append(",description = ");
                sb.append(str);
                sb.append(",qsIcon = ");
                sb.append(iconState2);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, str3, sb.toString());
            } else if (DEBUG) {
                Log.d(this.mTag, "notifyListeners mConfig.alwaysShowNetworkTypeIcon=" + this.mConfig.alwaysShowNetworkTypeIcon + "  mDataNetType:" + this.mDataNetType + "/" + TelephonyManager.getNetworkTypeName(this.mDataNetType) + " voiceNetType=" + getVoiceNetworkType() + "/" + TelephonyManager.getNetworkTypeName(getVoiceNetworkType()) + " showDataIcon=" + z5 + " mConfig.alwaysShowDataRatIcon=" + this.mConfig.alwaysShowDataRatIcon + " icons.mDataType=" + icons.mDataType + " mConfig.showVolteIcon=" + this.mConfig.showVolteIcon + " isVolteSwitchOn=" + isVolteSwitchOn() + " volteIcon=" + volteResId);
            }
            NetworkController.IconState iconState3 = iconState;
            signalCallback.setMobileDataIndicators(iconState, iconState2, dataTypeIcon, i, z3, z4, volteResId, str2, str, icons.mIsWide, this.mSubscriptionInfo.getSubscriptionId(), ((MobileState) this.mCurrentState).roaming);
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                signalCallback.on5gConnected(((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isFiveG() && iconState3.visible && Utils.isInService(this.mServiceState));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.statusbar.policy.SignalController
    public MobileState cleanState() {
        return new MobileState();
    }

    private boolean isCdma() {
        SignalStrength signalStrength = this.mSignalStrength;
        return (signalStrength == null || signalStrength.isGsm()) ? false : true;
    }

    public boolean isEmergencyOnly() {
        ServiceState serviceState = this.mServiceState;
        return serviceState != null && serviceState.isEmergencyOnly();
    }

    private boolean isRoaming() {
        ServiceState serviceState;
        if (isCarrierNetworkChangeActive()) {
            return false;
        }
        if (isCdma() && (serviceState = this.mServiceState) != null) {
            int cdmaEriIconMode = serviceState.getCdmaEriIconMode();
            if (this.mServiceState.getCdmaEriIconIndex() != 1) {
                return cdmaEriIconMode == 0 || cdmaEriIconMode == 1;
            }
            return false;
        }
        ServiceState serviceState2 = this.mServiceState;
        return serviceState2 != null && serviceState2.getRoaming();
    }

    private boolean isCarrierNetworkChangeActive() {
        return ((MobileState) this.mCurrentState).carrierNetworkChangeMode;
    }

    public void handleBroadcast(Intent intent) {
        String action = intent.getAction();
        if (action.equals("android.provider.Telephony.SPN_STRINGS_UPDATED")) {
            updateNetworkName(intent.getBooleanExtra("showSpn", false), intent.getStringExtra("spn"), intent.getStringExtra("spnData"), intent.getBooleanExtra("showPlmn", false), intent.getStringExtra("plmn"));
            notifyListenersIfNecessary();
            return;
        }
        if (action.equals("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED")) {
            updateDataSim();
            notifyListenersIfNecessary();
            return;
        }
        if (action.equals("android.intent.action.ANY_DATA_STATE")) {
            String stringExtra = intent.getStringExtra("apnType");
            String stringExtra2 = intent.getStringExtra("state");
            if ("mms".equals(stringExtra)) {
                if (DEBUG) {
                    Log.d(this.mTag, "handleBroadcast MMS connection state=" + stringExtra2);
                }
                this.mMMSDataState = PhoneConstants.DataState.valueOf(stringExtra2);
                updateTelephony();
            }
        }
    }

    private void updateDataSim() {
        int defaultDataSubId = this.mDefaults.getDefaultDataSubId();
        if (SubscriptionManager.isValidSubscriptionId(defaultDataSubId)) {
            ((MobileState) this.mCurrentState).dataSim = defaultDataSubId == this.mSubscriptionInfo.getSubscriptionId();
        } else {
            ((MobileState) this.mCurrentState).dataSim = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCarrierSpecificDataIcon() {
        if (this.mConfig.patternOfCarrierSpecificDataIcon != null && this.mConfig.patternOfCarrierSpecificDataIcon.length() != 0) {
            Pattern patternCompile = Pattern.compile(this.mConfig.patternOfCarrierSpecificDataIcon);
            for (String str : new String[]{this.mServiceState.getOperatorAlphaLongRaw(), this.mServiceState.getOperatorAlphaShortRaw()}) {
                if (!TextUtils.isEmpty(str) && patternCompile.matcher(str).find()) {
                    return true;
                }
            }
        }
        return false;
    }

    void updateNetworkName(boolean z, String str, String str2, boolean z2, String str3) {
        if (CHATTY) {
            Log.d("CarrierLabel", "updateNetworkName showSpn=" + z + " spn=" + str + " dataSpn=" + str2 + " showPlmn=" + z2 + " plmn=" + str3);
        }
        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        if (z2 && str3 != null) {
            sb.append(str3);
            sb2.append(str3);
        }
        if (z && str != null) {
            if (sb.length() != 0) {
                sb.append(this.mNetworkNameSeparator);
            }
            sb.append(str);
        }
        if (sb.length() != 0) {
            ((MobileState) this.mCurrentState).networkName = sb.toString();
        } else {
            ((MobileState) this.mCurrentState).networkName = this.mNetworkNameDefault;
        }
        if (z && str2 != null) {
            if (sb2.length() != 0) {
                sb2.append(this.mNetworkNameSeparator);
            }
            sb2.append(str2);
        }
        if (sb2.length() != 0) {
            ((MobileState) this.mCurrentState).networkNameData = sb2.toString();
        } else {
            ((MobileState) this.mCurrentState).networkNameData = this.mNetworkNameDefault;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateTelephony() {
        int voiceNetworkType;
        ServiceState serviceState;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, this.mTag, "updateTelephonySignalStrength: hasService=" + Utils.isInService(this.mServiceState) + " isDataDisabled =" + isDataDisabled() + " ss=" + this.mSignalStrength);
        } else if (DEBUG) {
            Log.d(this.mTag, "updateTelephonySignalStrength: hasService=" + Utils.isInService(this.mServiceState) + " ss=" + this.mSignalStrength);
        }
        boolean z = true;
        int voiceNetworkType2 = 0;
        ((MobileState) this.mCurrentState).connected = Utils.isInService(this.mServiceState) && this.mSignalStrength != null;
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            ((MobileState) this.mCurrentState).level = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).updateSignalStrength(getSimSlotIndex(), this.mServiceState, this.mSignalStrength, this.mSubscriptionInfo, ((MobileState) this.mCurrentState).connected);
            this.mDataNetType = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).updateDataType(getSimSlotIndex(), this.mDataNetType, this.mServiceState, this.mSubscriptionInfo.getIconTint());
            updateDataSim();
        } else if (((MobileState) this.mCurrentState).connected) {
            if (!this.mSignalStrength.isGsm() && this.mConfig.alwaysShowCdmaRssi) {
                ((MobileState) this.mCurrentState).level = this.mSignalStrength.getCdmaLevel();
            } else {
                ((MobileState) this.mCurrentState).level = this.mSignalStrength.getLevel();
                if (this.mConfig.showRsrpSignalLevelforLTE) {
                    if (DEBUG) {
                        Log.d(this.mTag, "updateTelephony CS:" + this.mServiceState.getVoiceNetworkType() + "/" + TelephonyManager.getNetworkTypeName(this.mServiceState.getVoiceNetworkType()) + ", PS:" + this.mServiceState.getDataNetworkType() + "/" + TelephonyManager.getNetworkTypeName(this.mServiceState.getDataNetworkType()));
                    }
                    int dataNetworkType = this.mServiceState.getDataNetworkType();
                    if (dataNetworkType == 13 || dataNetworkType == 19) {
                        ((MobileState) this.mCurrentState).level = getAlternateLteLevel(this.mSignalStrength);
                    } else if (dataNetworkType == 0 && ((voiceNetworkType = this.mServiceState.getVoiceNetworkType()) == 13 || voiceNetworkType == 19)) {
                        ((MobileState) this.mCurrentState).level = getAlternateLteLevel(this.mSignalStrength);
                    }
                }
            }
        }
        MobileIconGroup nr5GIconGroup = getNr5GIconGroup();
        if (nr5GIconGroup != null) {
            ((MobileState) this.mCurrentState).iconGroup = nr5GIconGroup;
        } else if (this.mNetworkToIconLookup.indexOfKey(this.mDataNetType) >= 0) {
            ((MobileState) this.mCurrentState).iconGroup = this.mNetworkToIconLookup.get(this.mDataNetType);
        } else {
            ((MobileState) this.mCurrentState).iconGroup = this.mDefaultIcons;
        }
        if (this.mDataNetType == 20) {
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                if (this.mFiveGState.isNrIconTypeValid()) {
                    ((MobileState) this.mCurrentState).iconGroup = this.mFiveGState.getIconGroup();
                    if (DEBUG) {
                        Log.d(this.mTag, "get 5G SA icon from side-car");
                    }
                }
                int nrLevel = getNrLevel();
                if (nrLevel > this.mFiveGState.getSignalLevel()) {
                    ((MobileState) this.mCurrentState).level = nrLevel;
                    if (DEBUG) {
                        Log.d(this.mTag, "get 5G SA sinal strength from AOSP");
                    }
                } else {
                    ((MobileState) this.mCurrentState).level = this.mFiveGState.getSignalLevel();
                    if (DEBUG) {
                        Log.d(this.mTag, "get 5G SA sinal strength from side-car");
                    }
                }
            }
        } else if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi() && nr5GIconGroup == null && isSideCarNsaValid()) {
            ((MobileState) this.mCurrentState).iconGroup = this.mFiveGState.getIconGroup();
            if (DEBUG) {
                Log.d(this.mTag, "get 5G NSA icon from side-car");
            }
        }
        ((MobileState) this.mCurrentState).dataConnected = ((MobileState) this.mCurrentState).connected && (this.mDataState == 2 || this.mMMSDataState == PhoneConstants.DataState.CONNECTED);
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            MobileSignalControllerEx mobileSignalControllerEx = (MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class);
            int simSlotIndex = getSimSlotIndex();
            if (!((MobileState) this.mCurrentState).connected || (this.mDataState != 2 && this.mMMSDataState != PhoneConstants.DataState.CONNECTED)) {
                z = false;
            }
            mobileSignalControllerEx.updateDataConnected(simSlotIndex, z);
        }
        ((MobileState) this.mCurrentState).roaming = isRoaming();
        if (isCarrierNetworkChangeActive()) {
            ((MobileState) this.mCurrentState).iconGroup = TelephonyIcons.CARRIER_NETWORK_CHANGE;
        } else if (isDataDisabled() && !this.mConfig.alwaysShowDataRatIcon) {
            if (this.mSubscriptionInfo.getSubscriptionId() != this.mDefaults.getDefaultDataSubId()) {
                ((MobileState) this.mCurrentState).iconGroup = TelephonyIcons.NOT_DEFAULT_DATA;
            } else {
                ((MobileState) this.mCurrentState).iconGroup = TelephonyIcons.DATA_DISABLED;
            }
        }
        if (isEmergencyOnly() != ((MobileState) this.mCurrentState).isEmergency) {
            ((MobileState) this.mCurrentState).isEmergency = isEmergencyOnly();
            this.mNetworkController.recalculateEmergency();
        }
        if (((MobileState) this.mCurrentState).networkName.equals(this.mNetworkNameDefault) && (serviceState = this.mServiceState) != null && !TextUtils.isEmpty(serviceState.getOperatorAlphaShort())) {
            ((MobileState) this.mCurrentState).networkName = this.mServiceState.getOperatorAlphaShort();
        }
        if (((MobileState) this.mCurrentState).networkNameData.equals(this.mNetworkNameDefault) && this.mServiceState != null && ((MobileState) this.mCurrentState).dataSim && !TextUtils.isEmpty(this.mServiceState.getDataOperatorAlphaShort())) {
            ((MobileState) this.mCurrentState).networkNameData = this.mServiceState.getDataOperatorAlphaShort();
        }
        if (this.mConfig.alwaysShowNetworkTypeIcon && nr5GIconGroup == null) {
            if (((MobileState) this.mCurrentState).connected) {
                if (isDataNetworkTypeAvailable()) {
                    voiceNetworkType2 = this.mDataNetType;
                } else {
                    voiceNetworkType2 = getVoiceNetworkType();
                }
            }
            if (this.mNetworkToIconLookup.indexOfKey(voiceNetworkType2) >= 0) {
                ((MobileState) this.mCurrentState).iconGroup = this.mNetworkToIconLookup.get(voiceNetworkType2);
            } else {
                ((MobileState) this.mCurrentState).iconGroup = this.mDefaultIcons;
            }
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, this.mTag, "mCurrentState=" + this.mCurrentState + " mLastState=" + this.mLastState);
        notifyListenersIfNecessary();
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi() && !isDirty() && ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isDataTypeChanged(getSimSlotIndex(), this.mDataNetType)) {
            notifyListeners();
        }
    }

    private MobileIconGroup getNr5GIconGroup() {
        ServiceState serviceState = this.mServiceState;
        if (serviceState == null) {
            return null;
        }
        int nrState = serviceState.getNrState();
        if (nrState == 3) {
            if (this.mServiceState.getNrFrequencyRange() == 4 && this.mConfig.nr5GIconMap.containsKey(1)) {
                return this.mConfig.nr5GIconMap.get(1);
            }
            if (this.mConfig.nr5GIconMap.containsKey(2)) {
                return this.mConfig.nr5GIconMap.get(2);
            }
        } else if (nrState == 2) {
            if (this.mConfig.nr5GIconMap.containsKey(3)) {
                return this.mConfig.nr5GIconMap.get(3);
            }
        } else if (nrState == 1 && this.mConfig.nr5GIconMap.containsKey(4)) {
            return this.mConfig.nr5GIconMap.get(4);
        }
        return null;
    }

    private boolean isDataDisabled() {
        return !this.mPhone.isDataCapable();
    }

    private boolean isDataNetworkTypeAvailable() {
        if (this.mDataNetType == 0) {
            return false;
        }
        int dataNetworkType = getDataNetworkType();
        int voiceNetworkType = getVoiceNetworkType();
        return !(dataNetworkType == 6 || dataNetworkType == 12 || dataNetworkType == 14 || dataNetworkType == 13 || dataNetworkType == 19) || !(voiceNetworkType == 16 || voiceNetworkType == 7 || voiceNetworkType == 4) || isCallIdle();
    }

    private boolean isCallIdle() {
        return this.mCallState == 0;
    }

    private int getVoiceNetworkType() {
        ServiceState serviceState = this.mServiceState;
        if (serviceState != null) {
            return serviceState.getVoiceNetworkType();
        }
        return 0;
    }

    private int getDataNetworkType() {
        ServiceState serviceState = this.mServiceState;
        if (serviceState != null) {
            return serviceState.getDataNetworkType();
        }
        return 0;
    }

    private int getAlternateLteLevel(SignalStrength signalStrength) {
        int lteDbm = signalStrength.getLteDbm();
        if (lteDbm == Integer.MAX_VALUE) {
            int level = signalStrength.getLevel();
            if (DEBUG) {
                Log.d(this.mTag, "getAlternateLteLevel lteRsrp:INVALID  signalStrengthLevel = " + level);
            }
            return level;
        }
        int i = 0;
        if (lteDbm <= -44) {
            if (lteDbm >= -97) {
                i = 4;
            } else if (lteDbm >= -105) {
                i = 3;
            } else if (lteDbm >= -113) {
                i = 2;
            } else if (lteDbm >= -120) {
                i = 1;
            }
        }
        if (DEBUG) {
            Log.d(this.mTag, "getAlternateLteLevel lteRsrp:" + lteDbm + " rsrpLevel = " + i);
        }
        return i;
    }

    @VisibleForTesting
    void setActivity(int i) {
        if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).updateDataActivityState(getSimSlotIndex(), i);
        }
        ((MobileState) this.mCurrentState).activityIn = i == 3 || i == 1;
        ((MobileState) this.mCurrentState).activityOut = i == 3 || i == 2;
        notifyListenersIfNecessary();
    }

    public void registerFiveGStateListener(FiveGServiceClient fiveGServiceClient) {
        fiveGServiceClient.registerListener(this.mSubscriptionInfo.getSimSlotIndex(), this.mFiveGStateListener);
        this.mClient = fiveGServiceClient;
    }

    public void unregisterFiveGStateListener(FiveGServiceClient fiveGServiceClient) {
        fiveGServiceClient.unregisterListener(this.mSubscriptionInfo.getSimSlotIndex());
    }

    private boolean isDataRegisteredOnLte() {
        int dataNetworkType = getDataNetworkType();
        return dataNetworkType == 13 || dataNetworkType == 19;
    }

    private boolean isSideCarNsaValid() {
        return this.mFiveGState.isNrIconTypeValid() && isDataRegisteredOnLte();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCellSignalStrengthNrValid() {
        CellSignalStrengthNr cellSignalStrengthNr = this.mCellSignalStrengthNr;
        return cellSignalStrengthNr != null && cellSignalStrengthNr.isValid();
    }

    private int getNrLevel() {
        CellSignalStrengthNr cellSignalStrengthNr = this.mCellSignalStrengthNr;
        if (cellSignalStrengthNr != null) {
            return cellSignalStrengthNr.getLevel();
        }
        return 0;
    }

    @Override // com.android.systemui.statusbar.policy.SignalController
    public void dump(PrintWriter printWriter) {
        super.dump(printWriter);
        printWriter.println("  mSubscription=" + this.mSubscriptionInfo + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mServiceState=" + this.mServiceState + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mSignalStrength=" + this.mSignalStrength + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mDataState=" + this.mDataState + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mDataNetType=" + this.mDataNetType + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mInflateSignalStrengths=" + this.mInflateSignalStrengths + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  isDataDisabled=" + isDataDisabled() + NavigationBarInflaterView.BUTTON_SEPARATOR);
        printWriter.println("  mFiveGState=" + this.mFiveGState + NavigationBarInflaterView.BUTTON_SEPARATOR);
    }

    class MobilePhoneStateListener extends PhoneStateListener {
        public MobilePhoneStateListener(Looper looper) {
            super(looper);
        }

        @Override // android.telephony.PhoneStateListener
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            String str;
            if (SignalController.DEBUG) {
                String str2 = MobileSignalController.this.mTag;
                StringBuilder sb = new StringBuilder();
                sb.append("onSignalStrengthsChanged signalStrength=");
                sb.append(signalStrength);
                if (signalStrength == null) {
                    str = "";
                } else {
                    str = " level=" + signalStrength.getLevel();
                }
                sb.append(str);
                Log.d(str2, sb.toString());
            }
            MobileSignalController.this.mSignalStrength = signalStrength;
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                updateCellSignalStrengthNr(signalStrength);
            }
            MobileSignalController.this.updateTelephony();
        }

        private void updateCellSignalStrengthNr(SignalStrength signalStrength) {
            List cellSignalStrengths;
            if (signalStrength == null || (cellSignalStrengths = MobileSignalController.this.mSignalStrength.getCellSignalStrengths(CellSignalStrengthNr.class)) == null || cellSignalStrengths.size() <= 0) {
                MobileSignalController.this.mCellSignalStrengthNr = null;
            } else {
                MobileSignalController.this.mCellSignalStrengthNr = (CellSignalStrengthNr) cellSignalStrengths.get(0);
            }
            if (MobileSignalController.this.mDataNetType != 20 || MobileSignalController.this.isCellSignalStrengthNrValid() || MobileSignalController.this.mClient == null) {
                return;
            }
            MobileSignalController.this.mClient.queryNrSignalStrength(MobileSignalController.this.mSubscriptionInfo.getSimSlotIndex());
        }

        @Override // android.telephony.PhoneStateListener
        public void onServiceStateChanged(ServiceState serviceState) {
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, MobileSignalController.this.mTag, "onServiceStateChanged voiceState=" + serviceState.getVoiceRegState() + " dataState=" + serviceState.getDataRegState());
            } else if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onServiceStateChanged voiceState=" + serviceState.getVoiceRegState() + " dataState=" + serviceState.getDataRegState());
            }
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                MobileSignalController.this.mServiceState = serviceState;
            } else {
                MobileSignalController.this.mServiceState = new ServiceState(serviceState);
                SimStateHelper.getInstance(MobileSignalController.this.mContext).handleServiceStateChanged(MobileSignalController.this.getSimSlotIndex(), MobileSignalController.this.mServiceState);
                ColorQSCarrierTextController.getInstance(MobileSignalController.this.mContext).updateCarrierText();
            }
            if (MobileSignalController.this.mServiceState != null) {
                updateDataNetType(MobileSignalController.this.mServiceState.getDataNetworkType());
            }
            MobileSignalController.this.updateTelephony();
        }

        @Override // android.telephony.PhoneStateListener
        public void onDataConnectionStateChanged(int i, int i2) {
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, MobileSignalController.this.mTag, "onDataConnectionStateChanged: state=" + i + " type=" + i2);
            } else if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onDataConnectionStateChanged: state=" + i + " type=" + i2);
            }
            MobileSignalController.this.mDataState = i;
            if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                updateDataNetType(i2);
            }
            MobileSignalController.this.updateTelephony();
        }

        private void updateDataNetType(int i) {
            MobileSignalController.this.mDataNetType = i;
            if (MobileSignalController.this.mDataNetType == 13) {
                if (MobileSignalController.this.isCarrierSpecificDataIcon()) {
                    MobileSignalController.this.mDataNetType = 21;
                } else {
                    if (MobileSignalController.this.mServiceState == null || !MobileSignalController.this.mServiceState.isUsingCarrierAggregation()) {
                        return;
                    }
                    MobileSignalController.this.mDataNetType = 19;
                }
            }
        }

        @Override // android.telephony.PhoneStateListener
        public void onDataActivity(int i) {
            if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onDataActivity: direction=" + i);
            }
            MobileSignalController.this.setActivity(i);
        }

        public void onCarrierNetworkChange(boolean z) {
            if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onCarrierNetworkChange: active=" + z);
            }
            ((MobileState) MobileSignalController.this.mCurrentState).carrierNetworkChangeMode = z;
            MobileSignalController.this.updateTelephony();
        }

        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int i, String str) {
            if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onCallStateChanged: state=" + i);
            }
            if (ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
                MobileSignalController.this.mDataNetType = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).updateDataTypeByCallState(MobileSignalController.this.getSimSlotIndex(), i, MobileSignalController.this.mServiceState, MobileSignalController.this.mSubscriptionInfo.getIconTint());
            }
            MobileSignalController.this.mCallState = i;
            MobileSignalController.this.updateTelephony();
        }
    }

    class FiveGStateListener implements FiveGServiceClient.IFiveGStateListener {
        FiveGStateListener() {
        }

        @Override // com.android.systemui.statusbar.policy.FiveGServiceClient.IFiveGStateListener
        public void onStateChanged(FiveGServiceClient.FiveGServiceState fiveGServiceState) {
            if (SignalController.DEBUG) {
                Log.d(MobileSignalController.this.mTag, "onStateChanged: state=" + fiveGServiceState);
            }
            MobileSignalController mobileSignalController = MobileSignalController.this;
            mobileSignalController.mFiveGState = fiveGServiceState;
            mobileSignalController.updateTelephony();
            MobileSignalController.this.notifyListeners();
        }
    }

    static class MobileIconGroup extends SignalController.IconGroup {
        final int mDataContentDescription;
        final int mDataType;
        final boolean mIsWide;
        final int mQsDataType;

        public MobileIconGroup(String str, int[][] iArr, int[][] iArr2, int[] iArr3, int i, int i2, int i3, int i4, int i5, int i6, int i7, boolean z) {
            super(str, iArr, iArr2, iArr3, i, i2, i3, i4, i5);
            this.mDataContentDescription = i6;
            this.mDataType = i7;
            this.mIsWide = z;
            this.mQsDataType = i7;
        }
    }

    public static class MobileState extends SignalController.State {
        boolean airplaneMode;
        boolean carrierNetworkChangeMode;
        boolean dataConnected;
        boolean dataSim;
        boolean imsRegistered;
        boolean isDefault;
        boolean isEmergency;
        String networkName;
        String networkNameData;
        boolean roaming;
        boolean userSetup;
        boolean videoCapable;
        boolean voiceCapable;

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        public /* bridge */ /* synthetic */ String toString() {
            return super.toString();
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        public void copyFrom(SignalController.State state) {
            super.copyFrom(state);
            MobileState mobileState = (MobileState) state;
            this.dataSim = mobileState.dataSim;
            this.networkName = mobileState.networkName;
            this.networkNameData = mobileState.networkNameData;
            this.dataConnected = mobileState.dataConnected;
            this.isDefault = mobileState.isDefault;
            this.isEmergency = mobileState.isEmergency;
            this.airplaneMode = mobileState.airplaneMode;
            this.carrierNetworkChangeMode = mobileState.carrierNetworkChangeMode;
            this.userSetup = mobileState.userSetup;
            this.roaming = mobileState.roaming;
            this.imsRegistered = mobileState.imsRegistered;
            this.voiceCapable = mobileState.voiceCapable;
            this.videoCapable = mobileState.videoCapable;
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        protected void toString(StringBuilder sb) {
            super.toString(sb);
            sb.append(',');
            sb.append("dataSim=");
            sb.append(this.dataSim);
            sb.append(',');
            sb.append("networkName=");
            sb.append(this.networkName);
            sb.append(',');
            sb.append("networkNameData=");
            sb.append(this.networkNameData);
            sb.append(',');
            sb.append("dataConnected=");
            sb.append(this.dataConnected);
            sb.append(',');
            sb.append("roaming=");
            sb.append(this.roaming);
            sb.append(',');
            sb.append("isDefault=");
            sb.append(this.isDefault);
            sb.append(',');
            sb.append("isEmergency=");
            sb.append(this.isEmergency);
            sb.append(',');
            sb.append("airplaneMode=");
            sb.append(this.airplaneMode);
            sb.append(',');
            sb.append("carrierNetworkChangeMode=");
            sb.append(this.carrierNetworkChangeMode);
            sb.append(',');
            sb.append("userSetup=");
            sb.append(this.userSetup);
            sb.append(',');
            sb.append("imsRegistered=");
            sb.append(this.imsRegistered);
            sb.append(',');
            sb.append("voiceCapable=");
            sb.append(this.voiceCapable);
            sb.append(',');
            sb.append("videoCapable=");
            sb.append(this.videoCapable);
        }

        @Override // com.android.systemui.statusbar.policy.SignalController.State
        public boolean equals(Object obj) {
            if (super.equals(obj)) {
                MobileState mobileState = (MobileState) obj;
                if (Objects.equals(mobileState.networkName, this.networkName) && Objects.equals(mobileState.networkNameData, this.networkNameData) && mobileState.dataSim == this.dataSim && mobileState.dataConnected == this.dataConnected && mobileState.isEmergency == this.isEmergency && mobileState.airplaneMode == this.airplaneMode && mobileState.carrierNetworkChangeMode == this.carrierNetworkChangeMode && mobileState.userSetup == this.userSetup && mobileState.isDefault == this.isDefault && mobileState.roaming == this.roaming && mobileState.imsRegistered == this.imsRegistered && mobileState.voiceCapable == this.voiceCapable && mobileState.videoCapable == this.videoCapable) {
                    return true;
                }
            }
            return false;
        }
    }
}
