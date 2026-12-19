package com.android.systemui.statusbar.phone;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.AlarmManager;
import android.app.SynchronousUserSwitchObserver;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserManager;
import android.service.notification.ZenModeConfig;
import android.telecom.TelecomManager;
import android.text.format.DateFormat;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.android.internal.telephony.IccCardConstants;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.appops.AppOpsController;
import com.android.systemui.qs.tiles.DndTile;
import com.android.systemui.qs.tiles.RotationLockTile;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.policy.BluetoothController;
import com.android.systemui.statusbar.policy.CastController;
import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.HotspotController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.LocationController;
import com.android.systemui.statusbar.policy.NextAlarmController;
import com.android.systemui.statusbar.policy.RotationLockController;
import com.android.systemui.statusbar.policy.SensorPrivacyController;
import com.android.systemui.statusbar.policy.UserInfoController;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.qs.privacy.PrivacyItem;
import com.coloros.systemui.qs.privacy.PrivacyItemController;
import com.coloros.systemui.qs.privacy.PrivacyType;
import com.coloros.systemui.statusbar.phone.IPhoneStatusBarPolicyEx;
import com.coloros.systemui.statusbar.phone.StatusBarStatistic;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneStatusBarPolicy implements BluetoothController.Callback, CommandQueue.Callbacks, RotationLockController.RotationLockControllerCallback, DataSaverController.Listener, LocationController.LocationChangeCallback, ZenModeController.Callback, DeviceProvisionedController.DeviceProvisionedListener, KeyguardMonitor.Callback, PrivacyItemController.Callback, IPhoneStatusBarPolicyEx {
    public static final int LOCATION_STATUS_ICON_ID = 2131234711;
    protected final AlarmManager mAlarmManager;
    protected final Context mContext;
    protected boolean mCurrentUserSetup;
    protected final StatusBarIconController mIconController;
    private AlarmManager.AlarmClockInfo mNextAlarm;
    private final PrivacyItemController mPrivacyItemController;
    protected final String mSlotAlarmClock;
    protected final String mSlotBluetooth;
    private final String mSlotCamera;
    private final String mSlotCast;
    private final String mSlotDataSaver;
    private final String mSlotHeadset;
    private final String mSlotHotspot;
    private final String mSlotLocation;
    private final String mSlotManagedProfile;
    private final String mSlotMicrophone;
    private final String mSlotRotate;
    private final String mSlotSensorsOff;
    private final String mSlotTty;
    private final String mSlotVolume;
    protected final String mSlotZen;
    private final UserManager mUserManager;
    private boolean mVolumeVisible;
    private boolean mZenVisible;
    private static final String TAG = "PhoneStatusBarPolicy";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);
    protected final Handler mHandler = new Handler();
    private final UiOffloadThread mUiOffloadThread = (UiOffloadThread) Dependency.get(UiOffloadThread.class);
    IccCardConstants.State mSimState = IccCardConstants.State.READY;
    private boolean mManagedProfileIconVisible = false;
    private final SynchronousUserSwitchObserver mUserSwitchListener = new AnonymousClass1();
    private final HotspotController.Callback mHotspotCallback = new HotspotController.Callback() { // from class: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy.2
        @Override // com.android.systemui.statusbar.policy.HotspotController.Callback
        public void onHotspotChanged(boolean z, int i) {
            if (PhoneStatusBarPolicy.this.isColorOS()) {
                return;
            }
            PhoneStatusBarPolicy.this.mIconController.setIconVisibility(PhoneStatusBarPolicy.this.mSlotHotspot, z);
        }
    };
    private final CastController.Callback mCastCallback = new CastController.Callback() { // from class: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy.3
        @Override // com.android.systemui.statusbar.policy.CastController.Callback
        public void onCastDevicesChanged() {
            PhoneStatusBarPolicy.this.updateCast();
        }
    };
    private final NextAlarmController.NextAlarmChangeCallback mNextAlarmCallback = new NextAlarmController.NextAlarmChangeCallback() { // from class: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy.4
        @Override // com.android.systemui.statusbar.policy.NextAlarmController.NextAlarmChangeCallback
        public void onNextAlarmChanged(AlarmManager.AlarmClockInfo alarmClockInfo) {
            PhoneStatusBarPolicy.this.mNextAlarm = alarmClockInfo;
            PhoneStatusBarPolicy.this.updateAlarm();
        }
    };
    private final SensorPrivacyController.OnSensorPrivacyChangedListener mSensorPrivacyListener = new AnonymousClass5();
    private BroadcastReceiver mIntentReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy.6
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:29:0x0076  */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, PhoneStatusBarPolicy.TAG, "receive action: " + action);
            switch (action) {
                case "android.media.RINGER_MODE_CHANGED":
                case "android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION":
                    PhoneStatusBarPolicy.this.updateVolumeZen();
                    break;
                case "android.intent.action.SIM_STATE_CHANGED":
                    if (!intent.getBooleanExtra("rebroadcastOnUnlock", false)) {
                        PhoneStatusBarPolicy.this.updateSimState(intent);
                        break;
                    }
                    break;
                case "android.telecom.action.CURRENT_TTY_MODE_CHANGED":
                    PhoneStatusBarPolicy.this.updateTTY(intent.getIntExtra("android.telecom.intent.extra.CURRENT_TTY_MODE", 0));
                    break;
                case "android.intent.action.MANAGED_PROFILE_AVAILABLE":
                case "android.intent.action.MANAGED_PROFILE_UNAVAILABLE":
                case "android.intent.action.MANAGED_PROFILE_REMOVED":
                    PhoneStatusBarPolicy.this.updateManagedProfile();
                    break;
                case "android.intent.action.HEADSET_PLUG":
                    PhoneStatusBarPolicy.this.updateHeadsetPlug(intent);
                    PhoneStatusBarPolicy.this.updateHeadSet(intent);
                    break;
            }
            PhoneStatusBarPolicy.this.handleBroadcast(intent);
        }
    };
    private Runnable mRemoveCastIconRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy.7
        @Override // java.lang.Runnable
        public void run() {
            if (PhoneStatusBarPolicy.DEBUG) {
                Log.v(PhoneStatusBarPolicy.TAG, "updateCast: hiding icon NOW");
            }
            PhoneStatusBarPolicy.this.mIconController.setIconVisibility(PhoneStatusBarPolicy.this.mSlotCast, false);
        }
    };
    private final CastController mCast = (CastController) Dependency.get(CastController.class);
    private final HotspotController mHotspot = (HotspotController) Dependency.get(HotspotController.class);
    private BluetoothController mBluetooth = (BluetoothController) Dependency.get(BluetoothController.class);
    private final NextAlarmController mNextAlarmController = (NextAlarmController) Dependency.get(NextAlarmController.class);
    private final UserInfoController mUserInfoController = (UserInfoController) Dependency.get(UserInfoController.class);
    private final RotationLockController mRotationLockController = (RotationLockController) Dependency.get(RotationLockController.class);
    private final DataSaverController mDataSaver = (DataSaverController) Dependency.get(DataSaverController.class);
    private final ZenModeController mZenController = (ZenModeController) Dependency.get(ZenModeController.class);
    private final DeviceProvisionedController mProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
    private final KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    private final LocationController mLocationController = (LocationController) Dependency.get(LocationController.class);
    private final SensorPrivacyController mSensorPrivacyController = (SensorPrivacyController) Dependency.get(SensorPrivacyController.class);

    public PhoneStatusBarPolicy(Context context, StatusBarIconController statusBarIconController) {
        this.mContext = context;
        this.mIconController = statusBarIconController;
        this.mAlarmManager = (AlarmManager) context.getSystemService(NotificationCompat.CATEGORY_ALARM);
        this.mUserManager = (UserManager) this.mContext.getSystemService("user");
        this.mPrivacyItemController = new PrivacyItemController(context, (AppOpsController) Dependency.get(AppOpsController.class), (Handler) Dependency.get(Dependency.MAIN_HANDLER), (Looper) Dependency.get(Dependency.QS_BG_LOOPER));
        this.mSlotCast = context.getString(ResourceUtil.android_string_status_bar_cast);
        this.mSlotHotspot = context.getString(ResourceUtil.android_string_status_bar_hotspot);
        this.mSlotBluetooth = context.getString(ResourceUtil.android_string_status_bar_bluetooth);
        this.mSlotTty = context.getString(ResourceUtil.android_string_status_bar_tty);
        this.mSlotZen = context.getString(ResourceUtil.android_string_status_bar_zen);
        this.mSlotVolume = context.getString(ResourceUtil.android_string_status_bar_volume);
        this.mSlotAlarmClock = context.getString(ResourceUtil.android_string_status_bar_alarm_clock);
        this.mSlotManagedProfile = context.getString(ResourceUtil.android_string_status_bar_managed_profile);
        this.mSlotRotate = context.getString(ResourceUtil.android_string_status_bar_rotate);
        this.mSlotHeadset = context.getString(ResourceUtil.android_string_status_bar_headset);
        this.mSlotDataSaver = context.getString(ResourceUtil.android_string_status_bar_data_saver);
        this.mSlotLocation = context.getString(ResourceUtil.android_string_status_bar_location);
        this.mSlotMicrophone = context.getString(ResourceUtil.android_string_status_bar_microphone);
        this.mSlotCamera = context.getString(ResourceUtil.android_string_status_bar_camera);
        this.mSlotSensorsOff = context.getString(ResourceUtil.android_string_status_bar_sensors_off);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.media.RINGER_MODE_CHANGED");
        intentFilter.addAction("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION");
        intentFilter.addAction("android.intent.action.HEADSET_PLUG");
        intentFilter.addAction("android.intent.action.SIM_STATE_CHANGED");
        intentFilter.addAction("android.intent.action.MANAGED_PROFILE_AVAILABLE");
        intentFilter.addAction("android.intent.action.MANAGED_PROFILE_UNAVAILABLE");
        intentFilter.addAction("android.intent.action.MANAGED_PROFILE_REMOVED");
        if (!isColorOS()) {
            intentFilter.addAction("android.telecom.action.CURRENT_TTY_MODE_CHANGED");
            this.mContext.registerReceiver(this.mIntentReceiver, intentFilter, null, this.mHandler);
        } else {
            addActionAndRegister(intentFilter, this.mIntentReceiver);
        }
        try {
            ActivityManager.getService().registerUserSwitchObserver(this.mUserSwitchListener, TAG);
        } catch (RemoteException unused) {
        }
        updateTTY();
        updateBluetooth();
        this.mIconController.setIcon(this.mSlotAlarmClock, R.drawable.stat_sys_alarm, null);
        this.mIconController.setIconVisibility(this.mSlotAlarmClock, false);
        this.mIconController.setIcon(this.mSlotZen, R.drawable.stat_sys_dnd, null);
        this.mIconController.setIconVisibility(this.mSlotZen, false);
        this.mIconController.setIcon(this.mSlotVolume, RealmeFeatureOption.isRealme() ? R.drawable.realme_stat_sys_ringer_vibrate : R.drawable.stat_sys_ringer_vibrate, null);
        this.mIconController.setIconVisibility(this.mSlotVolume, false);
        updateVolumeZen();
        this.mIconController.setIcon(this.mSlotCast, R.drawable.stat_sys_cast, null);
        this.mIconController.setIconVisibility(this.mSlotCast, false);
        this.mIconController.setIcon(this.mSlotManagedProfile, R.drawable.stat_sys_managed_profile_status, this.mContext.getString(R.string.accessibility_managed_profile));
        this.mIconController.setIconVisibility(this.mSlotManagedProfile, this.mManagedProfileIconVisible);
        this.mIconController.setIcon(this.mSlotDataSaver, R.drawable.stat_sys_data_saver, context.getString(R.string.accessibility_data_saver_on));
        this.mIconController.setIconVisibility(this.mSlotDataSaver, false);
        this.mIconController.setIcon(this.mSlotMicrophone, R.drawable.stat_sys_mic_none, PrivacyType.TYPE_MICROPHONE.getName(this.mContext));
        this.mIconController.setIconVisibility(this.mSlotMicrophone, false);
        this.mIconController.setIcon(this.mSlotCamera, R.drawable.stat_sys_camera, PrivacyType.TYPE_CAMERA.getName(this.mContext));
        this.mIconController.setIconVisibility(this.mSlotCamera, false);
        this.mIconController.setIcon(this.mSlotLocation, R.drawable.stat_sys_location, this.mContext.getString(R.string.accessibility_location_active));
        this.mIconController.setIconVisibility(this.mSlotLocation, false);
        if (!isColorOS()) {
            boolean z = this.mContext.getResources().getBoolean(ResourceUtil.android_bool_config_wifi_softap_ieee80211ac_supported);
            if (FeatureOption.isPlatformQcom() ? this.mContext.getResources().getBoolean(ResourceUtil.android_bool_config_wifi_softap_ieee80211ax_supported) : false) {
                this.mIconController.setIcon(this.mSlotHotspot, R.drawable.stat_sys_wifi_6_hotspot, this.mContext.getString(R.string.accessibility_status_bar_hotspot));
            } else if (z) {
                this.mIconController.setIcon(this.mSlotHotspot, R.drawable.stat_sys_wifi_5_hotspot, this.mContext.getString(R.string.accessibility_status_bar_hotspot));
            } else {
                this.mIconController.setIcon(this.mSlotHotspot, R.drawable.stat_sys_hotspot, this.mContext.getString(R.string.accessibility_status_bar_hotspot));
            }
            this.mIconController.setIconVisibility(this.mSlotHotspot, this.mHotspot.isHotspotEnabled());
            this.mIconController.setIcon(this.mSlotSensorsOff, R.drawable.stat_sys_sensors_off, this.mContext.getString(R.string.accessibility_sensors_off_active));
            this.mIconController.setIconVisibility(this.mSlotSensorsOff, this.mSensorPrivacyController.isSensorPrivacyEnabled());
        }
        this.mRotationLockController.addCallback(this);
        this.mBluetooth.addCallback(this);
        this.mProvisionedController.addCallback(this);
        this.mZenController.addCallback(this);
        this.mCast.addCallback(this.mCastCallback);
        this.mHotspot.addCallback(this.mHotspotCallback);
        this.mNextAlarmController.addCallback(this.mNextAlarmCallback);
        this.mDataSaver.addCallback(this);
        this.mKeyguardMonitor.addCallback(this);
        this.mPrivacyItemController.addCallback(this);
        this.mSensorPrivacyController.addCallback(this.mSensorPrivacyListener);
        this.mLocationController.addCallback(this);
        ((CommandQueue) SysUiServiceProvider.getComponent(this.mContext, CommandQueue.class)).addCallback((CommandQueue.Callbacks) this);
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onZenChanged(int i) {
        updateVolumeZen();
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onConfigChanged(ZenModeConfig zenModeConfig) {
        updateVolumeZen();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAlarm() {
        if (isColorOS()) {
            updateAlarmEx();
            return;
        }
        AlarmManager.AlarmClockInfo nextAlarmClock = this.mAlarmManager.getNextAlarmClock(-2);
        boolean z = nextAlarmClock != null && nextAlarmClock.getTriggerTime() > 0;
        this.mIconController.setIcon(this.mSlotAlarmClock, this.mZenController.getZen() == 2 ? R.drawable.stat_sys_alarm_dim : R.drawable.stat_sys_alarm, buildAlarmContentDescription());
        this.mIconController.setIconVisibility(this.mSlotAlarmClock, this.mCurrentUserSetup && z);
    }

    private String buildAlarmContentDescription() {
        AlarmManager.AlarmClockInfo alarmClockInfo = this.mNextAlarm;
        if (alarmClockInfo == null) {
            return this.mContext.getString(R.string.status_bar_alarm);
        }
        return formatNextAlarm(alarmClockInfo, this.mContext);
    }

    private static String formatNextAlarm(AlarmManager.AlarmClockInfo alarmClockInfo, Context context) {
        if (alarmClockInfo == null) {
            return "";
        }
        return context.getString(R.string.accessibility_quick_settings_alarm, DateFormat.format(DateFormat.getBestDateTimePattern(Locale.getDefault(), DateFormat.is24HourFormat(context, ActivityManager.getCurrentUser()) ? "EHm" : "Ehma"), alarmClockInfo.getTriggerTime()).toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateSimState(Intent intent) {
        String stringExtra = intent.getStringExtra("ss");
        if ("ABSENT".equals(stringExtra)) {
            this.mSimState = IccCardConstants.State.ABSENT;
            return;
        }
        if ("CARD_IO_ERROR".equals(stringExtra)) {
            this.mSimState = IccCardConstants.State.CARD_IO_ERROR;
            return;
        }
        if ("CARD_RESTRICTED".equals(stringExtra)) {
            this.mSimState = IccCardConstants.State.CARD_RESTRICTED;
            return;
        }
        if ("READY".equals(stringExtra)) {
            this.mSimState = IccCardConstants.State.READY;
            return;
        }
        if ("LOCKED".equals(stringExtra)) {
            String stringExtra2 = intent.getStringExtra("reason");
            if ("PIN".equals(stringExtra2)) {
                this.mSimState = IccCardConstants.State.PIN_REQUIRED;
                return;
            } else if ("PUK".equals(stringExtra2)) {
                this.mSimState = IccCardConstants.State.PUK_REQUIRED;
                return;
            } else {
                this.mSimState = IccCardConstants.State.NETWORK_LOCKED;
                return;
            }
        }
        this.mSimState = IccCardConstants.State.UNKNOWN;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:30:0x00b2  */
    public final void updateVolumeZen() {
        boolean z;
        String string;
        int i;
        AudioManager audioManager = (AudioManager) this.mContext.getSystemService("audio");
        int zen = this.mZenController.getZen();
        String string2 = null;
        int i2 = 0;
        boolean z2 = true;
        if (DndTile.isVisible(this.mContext) || DndTile.isCombinedIcon(this.mContext)) {
            z = zen != 0;
            string = this.mContext.getString(R.string.quick_settings_dnd_label);
            i = R.drawable.stat_sys_dnd;
        } else {
            if (zen == 2) {
                string = this.mContext.getString(R.string.interruption_level_none);
            } else if (zen == 1) {
                string = this.mContext.getString(R.string.interruption_level_priority);
            } else {
                string = null;
                z = false;
                i = 0;
            }
            i = R.drawable.stat_sys_dnd;
            z = true;
        }
        if (ZenModeConfig.isZenOverridingRinger(zen, this.mZenController.getConsolidatedPolicy())) {
            z2 = false;
        } else {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateVolumeZen: ringerModeInternal = " + audioManager.getRingerModeInternal());
            if (audioManager.getRingerModeInternal() == 1) {
                i2 = RealmeFeatureOption.isRealme() ? R.drawable.realme_stat_sys_ringer_vibrate : R.drawable.stat_sys_ringer_vibrate;
                string2 = this.mContext.getString(R.string.accessibility_ringer_vibrate);
            } else if (audioManager.getRingerModeInternal() == 0) {
                i2 = R.drawable.stat_sys_ringer_silent;
                string2 = this.mContext.getString(R.string.accessibility_ringer_silent);
            } else {
                z2 = false;
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateVolumeZen: zenVisible = " + z + ", zen = " + zen + ", volumeVisible = " + z2);
        if (z) {
            this.mIconController.setIcon(this.mSlotZen, i, string);
        }
        if (z != this.mZenVisible) {
            this.mIconController.setIconVisibility(this.mSlotZen, z);
            this.mZenVisible = z;
        }
        if (z2) {
            this.mIconController.setIcon(this.mSlotVolume, i2, string2);
        }
        if (z2 != this.mVolumeVisible) {
            this.mIconController.setIconVisibility(this.mSlotVolume, z2);
            this.mVolumeVisible = z2;
        }
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, this.mSlotVolume, "1", z2 ? "1" : "0");
        if (!isColorOS()) {
            updateAlarm();
        }
        updateVolumeZenEx(audioManager, this.mSlotVolume);
    }

    @Override // com.android.systemui.statusbar.policy.BluetoothController.Callback
    public void onBluetoothDevicesChanged() {
        updateBluetooth();
    }

    @Override // com.android.systemui.statusbar.policy.BluetoothController.Callback
    public void onBluetoothStateChange(boolean z) {
        updateBluetooth();
    }

    private final void updateBluetooth() {
        if (isColorOS()) {
            updateBluetoothEx();
            return;
        }
        String string = this.mContext.getString(R.string.accessibility_quick_settings_bluetooth_on);
        boolean zIsBluetoothEnabled = false;
        BluetoothController bluetoothController = this.mBluetooth;
        if (bluetoothController != null && bluetoothController.isBluetoothConnected()) {
            string = this.mContext.getString(R.string.accessibility_bluetooth_connected);
            zIsBluetoothEnabled = this.mBluetooth.isBluetoothEnabled();
        }
        this.mIconController.setIcon(this.mSlotBluetooth, R.drawable.stat_sys_data_bluetooth_connected, string);
        this.mIconController.setIconVisibility(this.mSlotBluetooth, zIsBluetoothEnabled);
    }

    private final void updateTTY() {
        TelecomManager telecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
        if (telecomManager == null) {
            updateTTY(0);
        } else {
            updateTTY(telecomManager.getCurrentTtyMode());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateTTY(int i) {
        if (isColorOS()) {
            return;
        }
        boolean z = i != 0;
        if (DEBUG) {
            Log.v(TAG, "updateTTY: enabled: " + z);
        }
        if (z) {
            if (DEBUG) {
                Log.v(TAG, "updateTTY: set TTY on");
            }
            this.mIconController.setIcon(this.mSlotTty, R.drawable.stat_sys_tty_mode, this.mContext.getString(R.string.accessibility_tty_enabled));
            this.mIconController.setIconVisibility(this.mSlotTty, true);
            return;
        }
        if (DEBUG) {
            Log.v(TAG, "updateTTY: set TTY off");
        }
        this.mIconController.setIconVisibility(this.mSlotTty, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCast() {
        boolean z;
        Iterator<CastController.CastDevice> it = this.mCast.getCastDevices().iterator();
        while (true) {
            if (!it.hasNext()) {
                z = false;
                break;
            }
            CastController.CastDevice next = it.next();
            if (next.state == 1 || next.state == 2) {
                z = true;
                break;
            }
        }
        if (DEBUG) {
            Log.v(TAG, "updateCast: isCasting: " + z);
        }
        this.mHandler.removeCallbacks(this.mRemoveCastIconRunnable);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateCast: isCasting = " + z);
        if (z) {
            this.mIconController.setIcon(this.mSlotCast, R.drawable.stat_sys_cast, this.mContext.getString(R.string.accessibility_casting));
            this.mIconController.setIconVisibility(this.mSlotCast, true);
        } else {
            if (DEBUG) {
                Log.v(TAG, "updateCast: hiding icon in 3 sec...");
            }
            this.mHandler.postDelayed(this.mRemoveCastIconRunnable, 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateManagedProfile() {
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicy$0YjhmxnSstzZ2dpboZJyd_6m3ZY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateManagedProfile$1$PhoneStatusBarPolicy();
            }
        });
    }

    public /* synthetic */ void lambda$updateManagedProfile$1$PhoneStatusBarPolicy() {
        final boolean zIsManagedProfile;
        try {
            int lastResumedActivityUserId = ActivityTaskManager.getService().getLastResumedActivityUserId();
            if (isColorOS()) {
                zIsManagedProfile = isManagedProfile(lastResumedActivityUserId, this.mUserManager);
            } else {
                zIsManagedProfile = this.mUserManager.isManagedProfile(lastResumedActivityUserId);
            }
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicy$YM0uV7RxWF1vum7Ry4pqt2v34fA
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$0$PhoneStatusBarPolicy(zIsManagedProfile);
                }
            });
        } catch (RemoteException e) {
            Log.w(TAG, "updateManagedProfile: ", e);
        }
    }

    public /* synthetic */ void lambda$null$0$PhoneStatusBarPolicy(boolean z) {
        boolean z2;
        if (!z || (this.mKeyguardMonitor.isShowing() && !this.mKeyguardMonitor.isOccluded())) {
            z2 = false;
        } else {
            z2 = true;
            this.mIconController.setIcon(this.mSlotManagedProfile, R.drawable.stat_sys_managed_profile_status, this.mContext.getString(R.string.accessibility_managed_profile));
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateManagedProfile: showIcon = " + z2);
        if (this.mManagedProfileIconVisible != z2) {
            this.mIconController.setIconVisibility(this.mSlotManagedProfile, z2);
            this.mManagedProfileIconVisible = z2;
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy$1, reason: invalid class name */
    class AnonymousClass1 extends SynchronousUserSwitchObserver {
        AnonymousClass1() {
        }

        public /* synthetic */ void lambda$onUserSwitching$0$PhoneStatusBarPolicy$1() {
            PhoneStatusBarPolicy.this.mUserInfoController.reloadUserInfo();
        }

        public void onUserSwitching(int i) throws RemoteException {
            PhoneStatusBarPolicy.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicy$1$4_BI5ieR2ylfAj9z5SwNfbqaqk4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUserSwitching$0$PhoneStatusBarPolicy$1();
                }
            });
        }

        public void onUserSwitchComplete(int i) throws RemoteException {
            PhoneStatusBarPolicy.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicy$1$lONTSmykfPe64DIHRuLayVCRwlI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUserSwitchComplete$1$PhoneStatusBarPolicy$1();
                }
            });
        }

        public /* synthetic */ void lambda$onUserSwitchComplete$1$PhoneStatusBarPolicy$1() {
            PhoneStatusBarPolicy.this.updateAlarm();
            PhoneStatusBarPolicy.this.updateManagedProfile();
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy$5, reason: invalid class name */
    class AnonymousClass5 implements SensorPrivacyController.OnSensorPrivacyChangedListener {
        AnonymousClass5() {
        }

        @Override // com.android.systemui.statusbar.policy.SensorPrivacyController.OnSensorPrivacyChangedListener
        public void onSensorPrivacyChanged(final boolean z) {
            if (PhoneStatusBarPolicy.this.isColorOS()) {
                return;
            }
            PhoneStatusBarPolicy.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PhoneStatusBarPolicy$5$UApHxsPG0BIvDnX5FCFYX6op1Fs
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onSensorPrivacyChanged$0$PhoneStatusBarPolicy$5(z);
                }
            });
        }

        public /* synthetic */ void lambda$onSensorPrivacyChanged$0$PhoneStatusBarPolicy$5(boolean z) {
            PhoneStatusBarPolicy.this.mIconController.setIconVisibility(PhoneStatusBarPolicy.this.mSlotSensorsOff, z);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void appTransitionStarting(int i, long j, long j2, boolean z) {
        if (this.mContext.getDisplayId() == i) {
            updateManagedProfile();
        }
    }

    @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
    public void onKeyguardShowingChanged() {
        updateManagedProfile();
    }

    @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
    public void onUserSetupChanged() {
        DeviceProvisionedController deviceProvisionedController = this.mProvisionedController;
        boolean zIsUserSetup = deviceProvisionedController.isUserSetup(deviceProvisionedController.getCurrentUser());
        if (this.mCurrentUserSetup == zIsUserSetup) {
            return;
        }
        this.mCurrentUserSetup = zIsUserSetup;
        updateAlarm();
    }

    @Override // com.android.systemui.statusbar.policy.RotationLockController.RotationLockControllerCallback
    public void onRotationLockStateChanged(boolean z, boolean z2) {
        if (isColorOS()) {
            return;
        }
        boolean zIsCurrentOrientationLockPortrait = RotationLockTile.isCurrentOrientationLockPortrait(this.mRotationLockController, this.mContext);
        if (z) {
            if (zIsCurrentOrientationLockPortrait) {
                this.mIconController.setIcon(this.mSlotRotate, R.drawable.stat_sys_rotate_portrait, this.mContext.getString(R.string.accessibility_rotation_lock_on_portrait));
            } else {
                this.mIconController.setIcon(this.mSlotRotate, R.drawable.stat_sys_rotate_landscape, this.mContext.getString(R.string.accessibility_rotation_lock_on_landscape));
            }
            this.mIconController.setIconVisibility(this.mSlotRotate, true);
            return;
        }
        this.mIconController.setIconVisibility(this.mSlotRotate, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHeadsetPlug(Intent intent) {
        boolean z = intent.getIntExtra("state", 0) != 0;
        boolean z2 = intent.getIntExtra("microphone", 0) != 0;
        if (z) {
            this.mIconController.setIcon(this.mSlotHeadset, z2 ? R.drawable.stat_sys_headset_mic : R.drawable.stat_sys_headset, this.mContext.getString(z2 ? R.string.accessibility_status_bar_headset : R.string.accessibility_status_bar_headphones));
            this.mIconController.setIconVisibility(this.mSlotHeadset, true);
            return;
        }
        this.mIconController.setIconVisibility(this.mSlotHeadset, false);
    }

    @Override // com.android.systemui.statusbar.policy.DataSaverController.Listener
    public void onDataSaverChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDataSaverChanged: isDataSaving = " + z);
        this.mIconController.setIconVisibility(this.mSlotDataSaver, z);
    }

    @Override // com.android.systemui.statusbar.policy.LocationController.LocationChangeCallback
    public void onLocationActiveChanged(boolean z) {
        updateLocation();
    }

    private void updateLocation() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateLocation: isLocationActive = " + this.mLocationController.isLocationActive());
        if (this.mLocationController.isLocationActive()) {
            this.mIconController.setIconVisibility(this.mSlotLocation, true);
        } else {
            this.mIconController.setIconVisibility(this.mSlotLocation, false);
        }
    }

    @Override // com.coloros.systemui.qs.privacy.PrivacyItemController.Callback
    public void privacyChanged(List<PrivacyItem> list) {
        updatePrivacyItems(list);
    }

    private void updatePrivacyItems(List<PrivacyItem> list) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "PrivacyItemList = " + list.toString());
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        boolean z4 = false;
        for (PrivacyItem privacyItem : list) {
            if (privacyItem == null) {
                if (DEBUG) {
                    Log.e(TAG, "updatePrivacyItems - null item found");
                    StringWriter stringWriter = new StringWriter();
                    this.mPrivacyItemController.dump(null, new PrintWriter(stringWriter), null);
                    Log.e(TAG, stringWriter.toString());
                }
            } else {
                int i = AnonymousClass8.$SwitchMap$com$coloros$systemui$qs$privacy$PrivacyType[privacyItem.getPrivacyType().ordinal()];
                if (i == 1) {
                    z2 = true;
                } else if (i == 2) {
                    z4 = true;
                } else if (i == 3) {
                    z3 = true;
                }
            }
        }
        this.mIconController.setIconVisibility(this.mSlotCamera, z2);
        this.mIconController.setIconVisibility(this.mSlotMicrophone, z3);
        if (isColorOS()) {
            return;
        }
        StatusBarIconController statusBarIconController = this.mIconController;
        String str = this.mSlotLocation;
        if (z4 && this.mLocationController.isLocationEnabled()) {
            z = true;
        }
        statusBarIconController.setIconVisibility(str, z);
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.PhoneStatusBarPolicy$8, reason: invalid class name */
    static /* synthetic */ class AnonymousClass8 {
        static final /* synthetic */ int[] $SwitchMap$com$coloros$systemui$qs$privacy$PrivacyType = new int[PrivacyType.values().length];

        static {
            try {
                $SwitchMap$com$coloros$systemui$qs$privacy$PrivacyType[PrivacyType.TYPE_CAMERA.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$privacy$PrivacyType[PrivacyType.TYPE_LOCATION.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$coloros$systemui$qs$privacy$PrivacyType[PrivacyType.TYPE_MICROPHONE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }
}
