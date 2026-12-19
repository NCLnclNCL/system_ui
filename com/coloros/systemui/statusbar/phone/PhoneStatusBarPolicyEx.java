package com.coloros.systemui.statusbar.phone;

import android.app.AlarmManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadset;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.nfc.NfcAdapter;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.PhoneStatusBarPolicy;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.statusbar.policy.SecurityController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.customize.systemui.qs.tileimpl.QSTileImplHelper;
import com.coloros.customize.systemui.statusbar.common.observer.PhoneMuteStateCustomObserver;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.nodisturb.NoDisturbController;
import com.coloros.systemui.statusbar.observer.HighPerformanceObserver;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneStatusBarPolicyEx extends PhoneStatusBarPolicy implements SecurityController.SecurityControllerCallback {
    private static final String ACTION_BATTERY_LEVEL_CHANGED = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED";
    private static final String ACTION_BLUETOOTH_TRANSFER_STATE = "com.android.bluetooth.opp.action.TRANSFER_STATE";
    private static final String AU = "AU";
    private static final int[] BT_BATTERY_BLACK = {R.drawable.stat_bt_battery_black_0, R.drawable.stat_bt_battery_black_1, R.drawable.stat_bt_battery_black_2, R.drawable.stat_bt_battery_black_3, R.drawable.stat_bt_battery_black_4, R.drawable.stat_bt_battery_black_5, R.drawable.stat_bt_battery_black_6, R.drawable.stat_bt_battery_black_7, R.drawable.stat_bt_battery_black_8, R.drawable.stat_bt_battery_black_9};
    private static final int BT_BATTERY_PERCENT_10 = 10;
    private static final int BT_BATTERY_PERCENT_2 = 2;
    private static final String EXTRA_STATE_BLUETOOTH = "com.android.bluetooth.opp.extra.STATE";
    private static final String LOGGING_STATUS_KEY = "log_switch_type";
    private static final int STATE_DOWNLOADED = 4;
    private static final int STATE_DOWNLOADING = 3;
    private static final int STATE_UPLOADED = 2;
    private static final int STATE_UPLOADING = 1;
    private static final String TAG = "PhoneStatusBarPolicyEx";
    private static final double TEN = 10.0d;
    private static final int THOUSAND = 1000;
    private int mBlueToothDownTimes;
    private int mBlueToothUpTimes;
    private int mBluetoothBatteryLevel;
    private boolean mBluetoothConnected;
    private boolean mBluetoothEnabled;
    private BluetoothHeadset mBluetoothHeadset;
    private BluetoothProfile.ServiceListener mBluetoothProfileServiceListener;
    private boolean mBluetoothTransfer;
    private boolean mCurrentVolumeVisible;
    private int mHeadSetMic;
    private int mHeadSetState;
    private long mHeadsetStartRealTime;
    private String mHeadsetStartTime;
    private boolean mHighPerformanceMode;
    private HighPerformanceObserver mHighPerformanceObserver;
    private NfcAdapter mNfcAdapter;
    private final NoDisturbController mNoDisturbController;
    private PhoneMuteStateCustomObserver mPhoneMuteStateCustomObserver;
    private final SecurityController mSecurityController;
    private final String mSlotHighPerformance;
    private final String mSlotLogging;
    private final String mSlotNfc;
    private final String mSlotSOS;
    private final String mSlotSettingKeyBlockBanner;
    private final String mSlotVPN;

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public boolean isColorOS() {
        return true;
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void handleBroadcast(Intent intent) {
        int i;
        int i2;
        String action = intent.getAction();
        if (action == null) {
        }
        int intExtra = 0;
        switch (action) {
            case "android.intent.action.ALARM_CHANGED":
                updateAlarm(intent);
                break;
            case "android.bluetooth.adapter.action.STATE_CHANGED":
            case "android.bluetooth.adapter.action.CONNECTION_STATE_CHANGED":
            case "com.android.bluetooth.opp.action.TRANSFER_STATE":
                if (action.equals(ACTION_BLUETOOTH_TRANSFER_STATE)) {
                    intExtra = intent.getIntExtra(EXTRA_STATE_BLUETOOTH, 0);
                    if (intExtra == 3) {
                        this.mBlueToothDownTimes++;
                    } else if (intExtra == 1) {
                        this.mBlueToothUpTimes++;
                    } else if (intExtra == 4 && (i2 = this.mBlueToothDownTimes) > 0) {
                        this.mBlueToothDownTimes = i2 - 1;
                    } else if (intExtra == 2 && (i = this.mBlueToothUpTimes) > 0) {
                        this.mBlueToothUpTimes = i - 1;
                    }
                }
                LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "ACTION_BLUETOOTH_STATE_CHANGED state = " + intExtra);
                updateBluetoothEx();
                break;
            case "android.nfc.action.ADAPTER_STATE_CHANGED":
                updateNFC(intent);
                break;
            case "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED":
                updateBluetoothBattery(intent);
                break;
            case "android.bluetooth.headset.profile.action.ACTIVE_DEVICE_CHANGED":
                updateBluetoothBattery(intent);
                break;
        }
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void addActionAndRegister(IntentFilter intentFilter, BroadcastReceiver broadcastReceiver) {
        intentFilter.addAction("android.intent.action.ALARM_CHANGED");
        intentFilter.addAction("android.bluetooth.adapter.action.STATE_CHANGED");
        intentFilter.addAction("android.bluetooth.adapter.action.CONNECTION_STATE_CHANGED");
        intentFilter.addAction(ACTION_BLUETOOTH_TRANSFER_STATE);
        intentFilter.addAction("android.intent.action.USER_SWITCHED");
        intentFilter.addAction("android.nfc.action.ADAPTER_STATE_CHANGED");
        intentFilter.addAction(ACTION_BATTERY_LEVEL_CHANGED);
        intentFilter.addAction("android.intent.action.USER_UNLOCKED");
        intentFilter.addAction("android.bluetooth.headset.profile.action.ACTIVE_DEVICE_CHANGED");
        this.mContext.registerReceiverAsUser(broadcastReceiver, UserHandle.ALL, intentFilter, null, this.mHandler);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public boolean getBluetoothHeadset() {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter != null) {
            return defaultAdapter.getProfileProxy(this.mContext, this.mBluetoothProfileServiceListener, 1);
        }
        return false;
    }

    public PhoneStatusBarPolicyEx(Context context, StatusBarIconController statusBarIconController) {
        super(context, statusBarIconController);
        this.mSlotLogging = "logging";
        this.mSlotSOS = "sos";
        this.mSlotHighPerformance = "high_performance";
        this.mSlotSettingKeyBlockBanner = "block_banner";
        this.mBluetoothBatteryLevel = -1;
        this.mHeadsetStartRealTime = -1L;
        this.mHeadSetState = -1;
        this.mHeadSetMic = -1;
        this.mBlueToothUpTimes = 0;
        this.mBlueToothDownTimes = 0;
        this.mBluetoothEnabled = false;
        this.mBluetoothTransfer = false;
        this.mBluetoothConnected = false;
        this.mBluetoothHeadset = null;
        this.mNfcAdapter = null;
        this.mBluetoothProfileServiceListener = new BluetoothProfile.ServiceListener() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx.1
            @Override // android.bluetooth.BluetoothProfile.ServiceListener
            public void onServiceConnected(int i, BluetoothProfile bluetoothProfile) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, PhoneStatusBarPolicyEx.TAG, "onServiceConnected: ");
                PhoneStatusBarPolicyEx.this.mBluetoothHeadset = (BluetoothHeadset) bluetoothProfile;
                PhoneStatusBarPolicyEx.this.updateBluetoothBattery(null);
            }

            @Override // android.bluetooth.BluetoothProfile.ServiceListener
            public void onServiceDisconnected(int i) {
                PhoneStatusBarPolicyEx.this.mBluetoothHeadset = null;
            }
        };
        this.mHighPerformanceObserver = new HighPerformanceObserver() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx.2
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                PhoneStatusBarPolicyEx phoneStatusBarPolicyEx = PhoneStatusBarPolicyEx.this;
                phoneStatusBarPolicyEx.mHighPerformanceMode = CommonSettingsValueProxy.getHighPerformanceModeState(phoneStatusBarPolicyEx.mContext) == 1;
                PhoneStatusBarPolicyEx.this.updateHighPerformanceIcon();
            }
        };
        this.mPhoneMuteStateCustomObserver = new PhoneMuteStateCustomObserver() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx.3
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                AudioManager audioManager = (AudioManager) PhoneStatusBarPolicyEx.this.mContext.getSystemService("audio");
                PhoneStatusBarPolicyEx phoneStatusBarPolicyEx = PhoneStatusBarPolicyEx.this;
                phoneStatusBarPolicyEx.updateVolumeZenEx(audioManager, phoneStatusBarPolicyEx.mContext.getString(ResourceUtil.android_string_status_bar_volume));
            }
        };
        this.mSlotVPN = context.getString(ResourceUtil.android_string_status_bar_vpn);
        this.mSlotNfc = context.getString(ResourceUtil.android_string_status_bar_nfc);
        this.mSecurityController = (SecurityController) Dependency.get(SecurityController.class);
        this.mSecurityController.addCallback(this);
        ((NetworkController) Dependency.get(NetworkController.class)).addEmergencyListener(new NetworkController.EmergencyListener() { // from class: com.coloros.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicyEx$zivDGV4SKHy9FoimyryCCzEstOs
            @Override // com.android.systemui.statusbar.policy.NetworkController.EmergencyListener
            public final void setEmergencyCallsOnly(boolean z) {
                this.f$0.lambda$new$1$PhoneStatusBarPolicyEx(z);
            }
        });
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("zen_mode"), false, new ContentObserver(this.mHandler) { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx.4
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                PhoneStatusBarPolicyEx.this.updateHolidayIcon();
            }
        });
        boolean z = SystemProperties.getBoolean("persist.sys.assert.panic", false) || Settings.System.getInt(this.mContext.getContentResolver(), LOGGING_STATUS_KEY, 0) != 0;
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(LOGGING_STATUS_KEY), true, new ContentObserver(this.mHandler) { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx.5
            @Override // android.database.ContentObserver
            public void onChange(boolean z2) {
                boolean z3 = Settings.System.getInt(PhoneStatusBarPolicyEx.this.mContext.getContentResolver(), PhoneStatusBarPolicyEx.LOGGING_STATUS_KEY, 0) != 0;
                PhoneStatusBarPolicyEx.this.updateLogIcon(z3);
                LogUtil.setNormalDebugState(z3);
            }
        });
        this.mHighPerformanceMode = CommonSettingsValueProxy.getHighPerformanceModeState(this.mContext) == 1;
        this.mHighPerformanceObserver.register(this.mContext, 0, true);
        this.mIconController.setIcon("high_performance", R.drawable.stat_sys_high_performance, this.mContext.getString(R.string.accessibility_high_performance));
        updateHighPerformanceIcon();
        this.mIconController.setIcon("logging", R.drawable.stat_sys_logging, this.mContext.getString(R.string.accessibility_log));
        updateLogIcon(z);
        this.mIconController.setIcon(this.mSlotVPN, R.drawable.stat_notification_vpn, this.mContext.getString(R.string.accessibility_vpn));
        this.mIconController.setIconVisibility(this.mSlotVPN, false);
        this.mIconController.setIcon(this.mSlotNfc, R.drawable.stat_sys_nfc, this.mContext.getString(R.string.accessibility_nfc));
        this.mIconController.setIconVisibility(this.mSlotNfc, getNfcEnable());
        this.mIconController.setIcon("sos", R.drawable.stat_sys_sos, this.mContext.getString(R.string.accessibility_sos));
        this.mIconController.setIconVisibility("sos", false);
        updateHolidayIcon();
        getBluetoothHeadset();
        this.mIconController.setIcon("block_banner", R.drawable.oppo_ic_sysbar_tool_block_banner_on, this.mContext.getString(R.string.state_button_no_disturb));
        this.mNoDisturbController = new NoDisturbController(this.mContext);
        this.mNoDisturbController.addCallback(new NoDisturbController.Callback() { // from class: com.coloros.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicyEx$amRAqhxmg4HViWKgFThTOnK0Ey8
            @Override // com.coloros.systemui.qs.nodisturb.NoDisturbController.Callback
            public final void updateSettingblockBannerrIcon(boolean z2) {
                this.f$0.lambda$new$2$PhoneStatusBarPolicyEx(z2);
            }
        });
        if (FeatureOption.isOppoBusinessCustomSupport()) {
            this.mPhoneMuteStateCustomObserver.register(this.mContext, 0, true);
        }
    }

    public /* synthetic */ void lambda$new$1$PhoneStatusBarPolicyEx(final boolean z) {
        this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicyEx$zDxeWD9lZpOV_PKHK0380rDuc80
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$0$PhoneStatusBarPolicyEx(z);
            }
        });
    }

    public /* synthetic */ void lambda$new$2$PhoneStatusBarPolicyEx(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateSettingblockBannerrIcon: blockBannerIconStatus = " + z);
        this.mIconController.setIconVisibility("block_banner", z);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateHolidayIcon() {
        boolean z = Settings.Global.getInt(this.mContext.getContentResolver(), "zen_mode", 0) != 0;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "State of holidy_mode is :" + z + ", we refresh HolidayIcon now!");
        this.mIconController.setIconVisibility(this.mSlotZen, z);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateLogIcon(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateLogIcon status:" + z);
        this.mIconController.setIconVisibility("logging", z);
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, "logging", "1", z ? "1" : "0");
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateNFC(Intent intent) {
        if (!this.mContext.getPackageManager().hasSystemFeature("android.hardware.nfc")) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateNFC...nfc disable ");
            return;
        }
        int intExtra = intent.getIntExtra("android.nfc.extra.ADAPTER_STATE", -1);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateNFCIcon...mNFCState = " + intExtra);
        updateNFCIcon(intExtra);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public boolean getNfcEnable() {
        if (!this.mContext.getPackageManager().hasSystemFeature("android.hardware.nfc")) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getNfcEnable...nfc disable ");
            return false;
        }
        if (this.mNfcAdapter == null) {
            try {
                this.mNfcAdapter = NfcAdapter.getDefaultAdapter(this.mContext);
            } catch (Exception unused) {
                this.mNfcAdapter = null;
                LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "mNfcAdapter == null");
                return false;
            }
        }
        NfcAdapter nfcAdapter = this.mNfcAdapter;
        if (nfcAdapter == null) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "mNfcAdapter == null");
            return false;
        }
        boolean zIsEnabled = nfcAdapter.isEnabled();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getNfcEnable_nfcState = " + zIsEnabled);
        return zIsEnabled;
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateNFCIcon(int i) {
        StringBuilder sb = new StringBuilder();
        sb.append(" updateNFCIcon() ，mNFCState = ");
        sb.append(i == 3);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
        if (i != 1 && i == 3) {
            this.mIconController.setIconVisibility(this.mSlotNfc, true);
        } else {
            this.mIconController.setIconVisibility(this.mSlotNfc, false);
        }
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, this.mSlotNfc, "1", i == 3 ? "1" : "0");
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateHeadSet(Intent intent) {
        int intExtra = intent.getIntExtra("state", -1);
        int intExtra2 = intent.getIntExtra("microphone", -1);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateHeadSet, headSetState=" + intExtra + ", headSetMic=" + intExtra2);
        if (intExtra == -1 || intExtra2 == -1) {
            return;
        }
        if (this.mHeadSetMic != intExtra2) {
            this.mHeadSetMic = intExtra2;
        }
        if (this.mHeadSetState != intExtra) {
            this.mHeadSetState = intExtra;
            if (this.mHeadSetState == 1) {
                this.mHeadsetStartTime = Util.getCurrTimeAsStr();
                this.mHeadsetStartRealTime = SystemClock.elapsedRealtime();
                return;
            }
            boolean z = this.mHeadSetMic == 1;
            if (this.mHeadsetStartRealTime != -1) {
                this.mHeadsetStartRealTime = (SystemClock.elapsedRealtime() - this.mHeadsetStartRealTime) / 1000;
                StatusBarStatistic.collectHeadSetPluggedInEvent(this.mContext, StatusBarStatistic.HEADSET_PLUGGED_IN_ID, this.mHeadsetStartTime, this.mHeadsetStartRealTime, z);
                this.mHeadsetStartRealTime = -1L;
            }
        }
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateAlarmEx() {
        AlarmManager.AlarmClockInfo nextAlarmClock = this.mAlarmManager.getNextAlarmClock(-2);
        boolean z = nextAlarmClock != null && nextAlarmClock.getTriggerTime() > 0;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "google's alarm updateAlarmEx() , alarmSet=" + z + "mCurrentUserSetup: " + this.mCurrentUserSetup);
        this.mIconController.setIconVisibility(this.mSlotAlarmClock, this.mCurrentUserSetup && z);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateAlarm(Intent intent) {
        boolean booleanExtra = intent.getBooleanExtra("alarmSet", false);
        Object[] objArr = new Object[1];
        objArr[0] = booleanExtra ? "VISIBLE" : "GONE";
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, String.format("AlarmClock: %s", objArr));
        this.mIconController.setIconVisibility(this.mSlotAlarmClock, booleanExtra);
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, this.mSlotAlarmClock, "1", booleanExtra ? "1" : "0");
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateBluetoothBattery(Intent intent) {
        int btBatteryPercent = getBtBatteryPercent(intent);
        this.mBluetoothBatteryLevel = getBtBatteryLevel(btBatteryPercent);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateBluetoothBattery  btBatteryPercent = " + btBatteryPercent + " mBluetoothBatteryLevel = " + this.mBluetoothBatteryLevel + " mBluetoothConnected = " + this.mBluetoothConnected);
        updateBluetoothBatteryIcon(this.mBluetoothBatteryLevel);
    }

    @Override // com.android.systemui.statusbar.policy.SecurityController.SecurityControllerCallback
    public void onStateChanged() {
        final boolean zIsVpnEnabled = this.mSecurityController.isVpnEnabled();
        this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicyEx$PzF4Mtz-Q8qwrXJX5Ur_e5C-cDY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onStateChanged$3$PhoneStatusBarPolicyEx(zIsVpnEnabled);
            }
        });
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    /* JADX INFO: renamed from: updateVPN, reason: merged with bridge method [inline-methods] */
    public void lambda$onStateChanged$3$PhoneStatusBarPolicyEx(boolean z) {
        this.mIconController.setIconVisibility(this.mSlotVPN, z);
        Object[] objArr = new Object[1];
        objArr[0] = z ? "VISIBLE" : "GONE";
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, String.format("vpn: %s", objArr));
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateBluetoothBatteryIcon(int i) {
        this.mIconController.setIcon(this.mSlotBluetooth, getBtBatteryRes(i), getBtBatteryDesc(i));
        this.mIconController.setIconVisibility(this.mSlotBluetooth, i >= 0 || this.mBluetoothEnabled);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateBluetoothEx() {
        boolean z;
        String string = this.mContext.getString(R.string.accessibility_bluetooth_disconnected);
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        int i = R.drawable.stat_sys_data_bluetooth;
        if (defaultAdapter != null) {
            z = defaultAdapter.getState() == 12;
            this.mBluetoothEnabled = z;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateBluetoothEx bluetoothEnabled=" + z + " adapter.getConnectionState()=" + defaultAdapter.getConnectionState() + " mBlueToothDownTimes=" + this.mBlueToothDownTimes + " mBlueToothUpTimes=" + this.mBlueToothUpTimes + " mBluetoothBatteryLevel = " + this.mBluetoothBatteryLevel);
            if (defaultAdapter.getConnectionState() == 2) {
                i = R.drawable.stat_sys_data_bluetooth_connected_ing;
                string = this.mContext.getString(R.string.accessibility_bluetooth_connected);
                this.mBluetoothConnected = true;
            } else {
                this.mBluetoothConnected = false;
            }
            if (z && this.mBlueToothDownTimes + this.mBlueToothUpTimes > 0) {
                i = R.drawable.stat_sys_bluetooth_acquiring_anim;
                this.mBluetoothTransfer = true;
            } else {
                this.mBlueToothDownTimes = 0;
                this.mBlueToothUpTimes = 0;
                this.mBluetoothTransfer = false;
            }
        } else {
            this.mBluetoothEnabled = false;
            this.mBluetoothTransfer = false;
            this.mBlueToothDownTimes = 0;
            this.mBlueToothUpTimes = 0;
            z = false;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateBluetoothEx mBluetoothConnected=" + this.mBluetoothConnected + ", bluetoothEnabled=" + z + " mBluetoothTransfer = " + this.mBluetoothTransfer + " mBluetoothBatteryLevel = " + this.mBluetoothBatteryLevel);
        this.mIconController.setIcon(this.mSlotBluetooth, i, string);
        this.mIconController.setIconVisibility(this.mSlotBluetooth, z);
        if (z) {
            updateBluetoothBatteryIcon(this.mBluetoothBatteryLevel);
        }
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, this.mSlotBluetooth, "1", z ? "1" : "0");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateSOS, reason: merged with bridge method [inline-methods] */
    public void lambda$null$0$PhoneStatusBarPolicyEx(boolean z) {
        boolean zEquals = AU.equals(StatusBarUtils.getCurRegion());
        boolean zIsAnySimInVoWifiState = ((MobileSignalControllerEx) ColorOSSystemUiManager.getInstance().getComponent(MobileSignalControllerEx.class)).isAnySimInVoWifiState();
        boolean z2 = z && zEquals && !zIsAnySimInVoWifiState;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateSOS: show = " + z2 + ", emergencyOnly = " + z + ", isAuArea = " + zEquals + ", isAnySimInVoWifiState = " + zIsAnySimInVoWifiState);
        this.mIconController.setIconVisibility("sos", z2);
    }

    private int getBtBatteryPercent(Intent intent) {
        BluetoothDevice bluetoothDevice;
        BluetoothHeadset bluetoothHeadset = this.mBluetoothHeadset;
        if (bluetoothHeadset != null) {
            BluetoothDevice activeDevice = bluetoothHeadset.getActiveDevice();
            if (activeDevice != null) {
                return activeDevice.getBatteryLevel();
            }
        } else if (intent != null && (bluetoothDevice = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE")) != null) {
            return bluetoothDevice.getBatteryLevel();
        }
        return -1;
    }

    private int getBtBatteryLevel(int i) {
        if (i <= -1) {
            return -1;
        }
        if (i < 2) {
            return 0;
        }
        if (i < 10) {
            return 1;
        }
        int iCeil = (int) Math.ceil(((double) i) / TEN);
        int[] iArr = BT_BATTERY_BLACK;
        if (iCeil >= iArr.length) {
            iCeil = iArr.length - 1;
        }
        return iCeil;
    }

    private String getBtBatteryDesc(int i) {
        String string = this.mContext.getString(R.string.accessibility_bluetooth_disconnected);
        if (i > 0 && this.mBluetoothTransfer) {
            return this.mContext.getString(R.string.accessibility_bluetooth_connected);
        }
        if (i < 0 || i >= BT_BATTERY_BLACK.length) {
            return string;
        }
        return null;
    }

    private int getBtBatteryRes(int i) {
        if (i > 0 && this.mBluetoothTransfer) {
            return R.drawable.stat_sys_bluetooth_acquiring_anim;
        }
        if (i >= 0) {
            int[] iArr = BT_BATTERY_BLACK;
            if (i < iArr.length) {
                return iArr[i];
            }
        }
        if (this.mBluetoothTransfer) {
            return R.drawable.stat_sys_bluetooth_acquiring_anim;
        }
        return this.mBluetoothConnected ? R.drawable.stat_sys_data_bluetooth_connected_ing : R.drawable.stat_sys_data_bluetooth;
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public boolean isManagedProfile(int i, UserManager userManager) {
        return i != 999 && userManager.isManagedProfile(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHighPerformanceIcon() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mHighPerformanceMode = " + this.mHighPerformanceMode);
        this.mIconController.setIconVisibility("high_performance", this.mHighPerformanceMode);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx
    public void updateVolumeZenEx(AudioManager audioManager, String str) {
        if (FeatureOption.isOppoBusinessCustomSupport()) {
            String string = null;
            int i = 0;
            boolean z = true;
            if (!QSTileImplHelper.getInstance(this.mContext).isDisableVolumeMute(audioManager)) {
                z = false;
            } else if (audioManager.getRingerModeInternal() == 1) {
                i = RealmeFeatureOption.isRealme() ? R.drawable.realme_stat_sys_ringer_vibrate : R.drawable.stat_sys_ringer_vibrate;
                string = this.mContext.getString(R.string.accessibility_ringer_vibrate);
            } else {
                i = R.drawable.stat_sys_ringer_silent;
                string = this.mContext.getString(R.string.accessibility_ringer_silent);
            }
            if (z) {
                this.mIconController.setIcon(str, i, string);
            }
            if (z != this.mCurrentVolumeVisible) {
                this.mIconController.setIconVisibility(str, z);
                this.mCurrentVolumeVisible = z;
            }
        }
    }
}
