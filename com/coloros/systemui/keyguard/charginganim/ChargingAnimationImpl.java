package com.coloros.systemui.keyguard.charginganim;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.WindowManagerGlobal;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.charginganim.pikachuanim.WiredChargingPikachuAnimLayout;
import com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout;
import com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingSiphonAnimLayoutRealme;
import com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.WirelessChargingShiftPrompt;
import com.coloros.systemui.notification.power.ColorosBatteryManager;

/* JADX INFO: loaded from: classes2.dex */
public class ChargingAnimationImpl implements ConfigurationController.ConfigurationListener {
    public static final String ACTION_ADDITIONAL_BATTERY_CHANGED = "android.intent.action.ADDITIONAL_BATTERY_CHANGED";
    public static final int CANCEL_CHARGING_ANIM = 4;
    public static final int CHARGER_TECHNOLOGY_NORMAL = 0;
    public static final int CHARGER_TECHNOLOGY_SUPERVOOC = 2;
    public static final int CHARGER_TECHNOLOGY_SUPERVOOC2 = 20;
    public static final int CHARGER_TECHNOLOGY_VOOC = 1;
    public static final int CREATE_CHARGING_ANIM = 1;
    private static final int MSG_UPDATE_FAST_CHARGING_STATE = 1;
    private static final int MSG_WIRED_CHARGING_TO_NORMAL = 2;
    public static final int PAUSE_CHARGING_ANIM = 3;
    public static final int RESUME_CHARGING_ANIM = 2;
    private static final String TAG = "ChargingAnimationImpl";
    public static final int UPDATE_BATTERY_LEVEL = 5;
    private static final int UPDATE_FAST_CHARGING_STATE_DELAY_TIME = 1000;
    private static final int WIRED_CHARGING_TO_NORMAL_DELAY_TIME = 1000;
    private static ChargingAnimationImpl sInstance;
    private int mBatteryPlugged;
    private int mChargerTechnology;
    private ViewGroup mChargingAnimLayoutContainer;
    private ChargingSiphonAnimLayout mChargingSiphonAnimLayout;
    private ChargingSiphonAnimLayoutRealme mChargingSiphonAnimLayoutRealme;
    private boolean mColorOSThemeChanged;
    private Context mContext;
    private final BroadcastReceiver mFastChargingBroadcastReceiver;
    private final Handler mHandler;
    private boolean mHasVisibleNotification;
    private int mLevel;
    private boolean mMonitor;
    private boolean mNormalCharging;
    private boolean mScreenOn;
    private final StatusBarStateController.StateListener mStateListener;
    private int mStatusBarState;
    private final KeyguardUpdateMonitorCallback mUpdateBatteryCallback;
    private IUpdateChargingAnimCallback mUpdateChargingAnimCallback;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private boolean mUserSwitching;
    private WakefulnessLifecycle mWakefulnessLifecycle;
    private final WakefulnessLifecycle.Observer mWakefulnessObserver;
    private WiredChargingPikachuAnimLayout mWiredWiredChargingPikachuAnimLayout;
    private WirelessChargingShiftPrompt mWirelessChargingShiftPrompt;

    public void onAttachedToWindow() {
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateBatteryCallback);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        updateChargingAnimation(1);
    }

    public void onDetachedFromWindow() {
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateBatteryCallback);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        updateChargingAnimation(4);
    }

    private ChargingAnimationImpl() {
        this.mLevel = -1;
        this.mHandler = new Handler() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i = message.what;
                if (i == 1) {
                    ChargingAnimationImpl.this.updateFastChargingState(message.arg1 != 0, message.arg2);
                } else {
                    if (i != 2) {
                        return;
                    }
                    ChargingAnimationImpl.this.handleWiredChargingToNormal();
                }
            }
        };
        this.mUpdateBatteryCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.2
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onRefreshBatteryInfo(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
                boolean z = batteryStatus.status == 2 && batteryStatus.isPluggedIn();
                ChargingAnimationImpl.this.updateNormalChargingState(z, batteryStatus.plugged);
                if (ChargingAnimationImpl.this.mLevel != batteryStatus.level) {
                    ChargingAnimationImpl.this.mLevel = batteryStatus.level;
                    if (z) {
                        ChargingAnimationImpl.this.updateChargingAnimation(5);
                    }
                }
                if (KeyguardFeatureOption.isSupportWirelessCharging()) {
                    ChargingAnimationImpl.this.updateWirelessChargingShiftPrompt(batteryStatus);
                }
                if (z) {
                    return;
                }
                BatteryLevelToDecimalHelper.getInstance(ChargingAnimationImpl.this.mContext).setHideDecimalLevel(false);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onVisibleNotificationChange(boolean z) {
                ChargingAnimationImpl.this.mHasVisibleNotification = z;
                ChargingAnimationImpl.this.updateChargingAnimation(z ? 3 : 2);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorKeyguardLoad(boolean z) {
                if (z) {
                    if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback != null) {
                        ChargingAnimationImpl.this.mUpdateChargingAnimCallback.onCancel();
                        return;
                    }
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorOSThemeChanged() {
                ChargingAnimationImpl.this.mColorOSThemeChanged = true;
                if (ChargingAnimationImpl.this.mUserSwitching) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(4);
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                super.onResolutionChanged();
                if (ChargingAnimationImpl.this.mUserSwitching) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(4);
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitching(int i) {
                super.onUserSwitching(i);
                ChargingAnimationImpl.this.mUserSwitching = true;
                ChargingAnimationImpl.this.updateChargingAnimation(4);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitchComplete(int i) {
                super.onUserSwitchComplete(i);
                ChargingAnimationImpl.this.mUserSwitching = false;
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.3
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                ChargingAnimationImpl.this.mStatusBarState = i;
                if (ChargingAnimationImpl.this.mStatusBarState == 1) {
                    ChargingAnimationImpl.this.updateChargingAnimation(2);
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(3);
                if (ChargingAnimationImpl.this.mUpdateMonitor.isKeyguardShowing()) {
                    return;
                }
                WindowManagerGlobal.getInstance().trimMemory(20);
            }
        };
        this.mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.4
            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedGoingToSleep() {
                ChargingAnimationImpl.this.mScreenOn = false;
                ChargingAnimationImpl.this.updateChargingAnimation(3);
            }

            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onStartedWakingUp() {
                ChargingAnimationImpl.this.mScreenOn = true;
                if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback == null || !ChargingAnimationImpl.this.mUpdateChargingAnimCallback.resumeWhenStartedWakingUp()) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(2);
            }

            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedWakingUp() {
                if (!ChargingAnimationImpl.this.mScreenOn) {
                    ChargingAnimationImpl.this.mScreenOn = true;
                }
                if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback == null || ChargingAnimationImpl.this.mUpdateChargingAnimCallback.resumeWhenStartedWakingUp()) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(2);
            }
        };
        this.mFastChargingBroadcastReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.5
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.intent.action.ADDITIONAL_BATTERY_CHANGED".equals(intent.getAction())) {
                    boolean booleanExtra = intent.getBooleanExtra(ColorosBatteryManager.EXTRA_CHARGE_FAST_CHARGER, false);
                    int intExtra = intent.getIntExtra("chargertechnology", 0);
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, ChargingAnimationImpl.TAG, "onReceive, battery flash state change, state=" + booleanExtra + ", chargerTechnology=" + intExtra);
                    ChargingAnimationImpl.this.mHandler.removeMessages(1);
                    if (!booleanExtra || !KeyguardFeatureOption.isSupportSuperVoocCharging()) {
                        ChargingAnimationImpl.this.mHandler.sendMessage(ChargingAnimationImpl.this.mHandler.obtainMessage(1, booleanExtra ? 1 : 0, intExtra));
                    } else {
                        ChargingAnimationImpl.this.mHandler.sendMessageDelayed(ChargingAnimationImpl.this.mHandler.obtainMessage(1, booleanExtra ? 1 : 0, intExtra), 1000L);
                    }
                }
            }
        };
    }

    private ChargingAnimationImpl(Context context) {
        this.mLevel = -1;
        this.mHandler = new Handler() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i = message.what;
                if (i == 1) {
                    ChargingAnimationImpl.this.updateFastChargingState(message.arg1 != 0, message.arg2);
                } else {
                    if (i != 2) {
                        return;
                    }
                    ChargingAnimationImpl.this.handleWiredChargingToNormal();
                }
            }
        };
        this.mUpdateBatteryCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.2
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onRefreshBatteryInfo(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
                boolean z = batteryStatus.status == 2 && batteryStatus.isPluggedIn();
                ChargingAnimationImpl.this.updateNormalChargingState(z, batteryStatus.plugged);
                if (ChargingAnimationImpl.this.mLevel != batteryStatus.level) {
                    ChargingAnimationImpl.this.mLevel = batteryStatus.level;
                    if (z) {
                        ChargingAnimationImpl.this.updateChargingAnimation(5);
                    }
                }
                if (KeyguardFeatureOption.isSupportWirelessCharging()) {
                    ChargingAnimationImpl.this.updateWirelessChargingShiftPrompt(batteryStatus);
                }
                if (z) {
                    return;
                }
                BatteryLevelToDecimalHelper.getInstance(ChargingAnimationImpl.this.mContext).setHideDecimalLevel(false);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onVisibleNotificationChange(boolean z) {
                ChargingAnimationImpl.this.mHasVisibleNotification = z;
                ChargingAnimationImpl.this.updateChargingAnimation(z ? 3 : 2);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorKeyguardLoad(boolean z) {
                if (z) {
                    if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback != null) {
                        ChargingAnimationImpl.this.mUpdateChargingAnimCallback.onCancel();
                        return;
                    }
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorOSThemeChanged() {
                ChargingAnimationImpl.this.mColorOSThemeChanged = true;
                if (ChargingAnimationImpl.this.mUserSwitching) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(4);
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                super.onResolutionChanged();
                if (ChargingAnimationImpl.this.mUserSwitching) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(4);
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitching(int i) {
                super.onUserSwitching(i);
                ChargingAnimationImpl.this.mUserSwitching = true;
                ChargingAnimationImpl.this.updateChargingAnimation(4);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitchComplete(int i) {
                super.onUserSwitchComplete(i);
                ChargingAnimationImpl.this.mUserSwitching = false;
                ChargingAnimationImpl.this.updateChargingAnimation(1);
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.3
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                ChargingAnimationImpl.this.mStatusBarState = i;
                if (ChargingAnimationImpl.this.mStatusBarState == 1) {
                    ChargingAnimationImpl.this.updateChargingAnimation(2);
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(3);
                if (ChargingAnimationImpl.this.mUpdateMonitor.isKeyguardShowing()) {
                    return;
                }
                WindowManagerGlobal.getInstance().trimMemory(20);
            }
        };
        this.mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.4
            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedGoingToSleep() {
                ChargingAnimationImpl.this.mScreenOn = false;
                ChargingAnimationImpl.this.updateChargingAnimation(3);
            }

            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onStartedWakingUp() {
                ChargingAnimationImpl.this.mScreenOn = true;
                if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback == null || !ChargingAnimationImpl.this.mUpdateChargingAnimCallback.resumeWhenStartedWakingUp()) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(2);
            }

            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedWakingUp() {
                if (!ChargingAnimationImpl.this.mScreenOn) {
                    ChargingAnimationImpl.this.mScreenOn = true;
                }
                if (ChargingAnimationImpl.this.mUpdateChargingAnimCallback == null || ChargingAnimationImpl.this.mUpdateChargingAnimCallback.resumeWhenStartedWakingUp()) {
                    return;
                }
                ChargingAnimationImpl.this.updateChargingAnimation(2);
            }
        };
        this.mFastChargingBroadcastReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl.5
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if ("android.intent.action.ADDITIONAL_BATTERY_CHANGED".equals(intent.getAction())) {
                    boolean booleanExtra = intent.getBooleanExtra(ColorosBatteryManager.EXTRA_CHARGE_FAST_CHARGER, false);
                    int intExtra = intent.getIntExtra("chargertechnology", 0);
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, ChargingAnimationImpl.TAG, "onReceive, battery flash state change, state=" + booleanExtra + ", chargerTechnology=" + intExtra);
                    ChargingAnimationImpl.this.mHandler.removeMessages(1);
                    if (!booleanExtra || !KeyguardFeatureOption.isSupportSuperVoocCharging()) {
                        ChargingAnimationImpl.this.mHandler.sendMessage(ChargingAnimationImpl.this.mHandler.obtainMessage(1, booleanExtra ? 1 : 0, intExtra));
                    } else {
                        ChargingAnimationImpl.this.mHandler.sendMessageDelayed(ChargingAnimationImpl.this.mHandler.obtainMessage(1, booleanExtra ? 1 : 0, intExtra), 1000L);
                    }
                }
            }
        };
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);
    }

    public static synchronized ChargingAnimationImpl getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ChargingAnimationImpl(context);
        }
        return sInstance;
    }

    public void setChargingAnimLayoutContainer(ViewGroup viewGroup) {
        this.mChargingAnimLayoutContainer = viewGroup;
    }

    public boolean isScreenOn() {
        return this.mScreenOn;
    }

    public boolean isCharging() {
        return this.mNormalCharging;
    }

    public boolean isWiredNormalChargingType() {
        return isWiredCharging() && this.mChargerTechnology == 0;
    }

    public boolean isWiredVoocChargingType() {
        return isWiredVoocChargerTechnology() || isWiredSuperVoocChargerTechnology() || isWiredSuperVooc2ChargerTechnology();
    }

    public boolean isWirelessNormalChargingType() {
        return isWirelessCharging() && this.mChargerTechnology == 0;
    }

    public boolean isWirelessVoocChargingType() {
        return isWirelessVoocChargerTechnology() || isWirelessSuperVoocChargerTechnology() || isWirelessSuperVooc2ChargerTechnology();
    }

    public boolean isWiredVoocChargerTechnology() {
        return isWiredCharging() && this.mChargerTechnology == 1;
    }

    public boolean isWiredSuperVoocChargerTechnology() {
        return isWiredCharging() && this.mChargerTechnology == 2;
    }

    public boolean isWiredSuperVooc2ChargerTechnology() {
        return isWiredCharging() && this.mChargerTechnology == 20;
    }

    public boolean isWirelessVoocChargerTechnology() {
        return isWirelessCharging() && this.mChargerTechnology == 1;
    }

    public boolean isWirelessSuperVoocChargerTechnology() {
        return isWirelessCharging() && this.mChargerTechnology == 2;
    }

    public boolean isWirelessSuperVooc2ChargerTechnology() {
        return isWirelessCharging() && this.mChargerTechnology == 20;
    }

    private boolean isWiredCharging() {
        int i = this.mBatteryPlugged;
        return i == 1 || i == 2;
    }

    private boolean isWirelessCharging() {
        return this.mBatteryPlugged == 4;
    }

    private boolean isShouldResume() {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "isShouldResume, isKeyguardShowing=" + isKeyguardShowing() + ", mScreenOn=" + this.mScreenOn + ", mHasVisibleNotification=" + this.mHasVisibleNotification);
        return isKeyguardShowing() && this.mScreenOn && !this.mHasVisibleNotification;
    }

    public boolean isKeyguardShowing() {
        return this.mStatusBarState == 1;
    }

    public boolean isColorOSThemeChanged() {
        return this.mColorOSThemeChanged;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNormalChargingState(boolean z, int i) {
        if (this.mNormalCharging == z && this.mBatteryPlugged == i) {
            return;
        }
        if (z) {
            this.mNormalCharging = true;
            this.mBatteryPlugged = i;
            this.mChargerTechnology = 0;
            updateChargingAnimation(1);
            return;
        }
        updateChargingAnimation(4);
        this.mBatteryPlugged = 0;
        this.mNormalCharging = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFastChargingState(boolean z, int i) {
        if (z) {
            if ((i == 1 || i == 2 || i == 20) && this.mChargerTechnology != i) {
                this.mChargerTechnology = i;
                addChargingAnimLayout();
                return;
            }
            return;
        }
        if (!isCharging() || i != 0 || this.mChargerTechnology == 0 || this.mHandler.hasMessages(2)) {
            return;
        }
        this.mHandler.sendEmptyMessageDelayed(2, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateWirelessChargingShiftPrompt(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
        if (batteryStatus instanceof KeyguardUpdateMonitor.ColorBatteryStatus) {
            if (((KeyguardUpdateMonitor.ColorBatteryStatus) batteryStatus).isWirelessShiftPrompt()) {
                this.mWirelessChargingShiftPrompt = WirelessChargingShiftPrompt.makeWirelessChargingShiftPrompt(this.mContext);
                this.mWirelessChargingShiftPrompt.setLevel(this.mLevel);
                this.mWirelessChargingShiftPrompt.show();
            } else {
                WirelessChargingShiftPrompt wirelessChargingShiftPrompt = this.mWirelessChargingShiftPrompt;
                if (wirelessChargingShiftPrompt != null) {
                    wirelessChargingShiftPrompt.hide();
                    this.mWirelessChargingShiftPrompt.cancelNotifyShiftPrompt();
                    this.mWirelessChargingShiftPrompt = null;
                }
            }
        }
        if (batteryStatus.status != 5 || this.mWirelessChargingShiftPrompt == null) {
            return;
        }
        WirelessChargingShiftPrompt.saveValue(this.mContext, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleWiredChargingToNormal() {
        if (isCharging()) {
            updateChargingAnimation(4);
            this.mChargerTechnology = 0;
            updateChargingAnimation(1);
        }
    }

    public void updateChargingAnimation(int i) {
        int i2;
        if (!isCharging()) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateChargingAnimation, it's not charging");
            return;
        }
        if (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad()) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateChargingAnimation, it is third theme style");
            return;
        }
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateChargingAnimation, state=" + i);
        if (i == 1) {
            makeChargingAnim();
            return;
        }
        if (i == 2) {
            if (this.mUpdateChargingAnimCallback == null || !isShouldResume()) {
                return;
            }
            this.mUpdateChargingAnimCallback.onResume();
            return;
        }
        if (i == 3) {
            IUpdateChargingAnimCallback iUpdateChargingAnimCallback = this.mUpdateChargingAnimCallback;
            if (iUpdateChargingAnimCallback != null) {
                iUpdateChargingAnimCallback.onPause();
                return;
            }
            return;
        }
        if (i == 4) {
            this.mHandler.removeMessages(2);
            IUpdateChargingAnimCallback iUpdateChargingAnimCallback2 = this.mUpdateChargingAnimCallback;
            if (iUpdateChargingAnimCallback2 != null) {
                iUpdateChargingAnimCallback2.onCancel();
                return;
            }
            return;
        }
        if (i == 5) {
            IUpdateChargingAnimCallback iUpdateChargingAnimCallback3 = this.mUpdateChargingAnimCallback;
            if (iUpdateChargingAnimCallback3 != null && (i2 = this.mLevel) >= 0) {
                iUpdateChargingAnimCallback3.onUpdateLevel(i2);
            }
            WirelessChargingShiftPrompt wirelessChargingShiftPrompt = this.mWirelessChargingShiftPrompt;
            if (wirelessChargingShiftPrompt != null) {
                wirelessChargingShiftPrompt.setLevel(this.mLevel);
                return;
            }
            return;
        }
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateChargingAnimation, the state is invalid");
    }

    private void makeChargingAnim() {
        ChargingSiphonAnimLayoutRealme chargingSiphonAnimLayoutRealme;
        if (this.mChargingAnimLayoutContainer == null) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "makeChargingAnim, mChargingAnimLayoutContainer is null");
            return;
        }
        ChargingSiphonAnimLayout chargingSiphonAnimLayout = this.mChargingSiphonAnimLayout;
        if (chargingSiphonAnimLayout != null) {
            chargingSiphonAnimLayout.stopAllAnimation();
            this.mChargingSiphonAnimLayout.removeCancelAnimationRunnable();
        }
        if (RealmeFeatureOption.isRealme() && (chargingSiphonAnimLayoutRealme = this.mChargingSiphonAnimLayoutRealme) != null) {
            chargingSiphonAnimLayoutRealme.stopAllAnimation();
            this.mChargingSiphonAnimLayoutRealme.removeCancelAnimationRunnable();
        }
        if (!this.mMonitor) {
            this.mMonitor = true;
            addObserverAndCallback();
            registerFastChargingBroadcastReceiver();
            this.mScreenOn = this.mUpdateMonitor.isDeviceInteractive();
            this.mStatusBarState = ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).getState();
        }
        addChargingAnimLayout();
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0045  */
    private void addChargingAnimLayout() {
        boolean z;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.mContext);
        if (isWiredSuperVoocChargerTechnology() && KeyguardFeatureOption.isHasPikachuAnimationFeature() && KeyguardFeatureOption.isFastChargingPikachuType()) {
            ChargingSiphonAnimLayout chargingSiphonAnimLayout = this.mChargingSiphonAnimLayout;
            if (chargingSiphonAnimLayout != null) {
                this.mChargingAnimLayoutContainer.removeView(chargingSiphonAnimLayout);
                this.mChargingSiphonAnimLayout = null;
            }
            if (this.mWiredWiredChargingPikachuAnimLayout == null) {
                this.mWiredWiredChargingPikachuAnimLayout = (WiredChargingPikachuAnimLayout) layoutInflaterFrom.inflate(R.layout.kgd_wired_charging_pikachu_anim_layout, this.mChargingAnimLayoutContainer, false);
            }
            WiredChargingPikachuAnimLayout wiredChargingPikachuAnimLayout = this.mWiredWiredChargingPikachuAnimLayout;
            if (wiredChargingPikachuAnimLayout != null) {
                z = true;
                this.mChargingAnimLayoutContainer.addView(wiredChargingPikachuAnimLayout);
                this.mUpdateChargingAnimCallback = this.mWiredWiredChargingPikachuAnimLayout;
            } else {
                z = false;
            }
        } else {
            z = false;
        }
        if (RealmeFeatureOption.isRealme()) {
            if (this.mChargingSiphonAnimLayoutRealme == null) {
                this.mChargingSiphonAnimLayoutRealme = (ChargingSiphonAnimLayoutRealme) layoutInflaterFrom.inflate(R.layout.kgd_charging_siphon_anim_layout_realme, this.mChargingAnimLayoutContainer, false);
                this.mChargingAnimLayoutContainer.addView(this.mChargingSiphonAnimLayoutRealme);
                this.mUpdateChargingAnimCallback = this.mChargingSiphonAnimLayoutRealme;
            }
        } else if (this.mChargingSiphonAnimLayout == null && !z) {
            this.mChargingSiphonAnimLayout = (ChargingSiphonAnimLayout) layoutInflaterFrom.inflate(R.layout.kgd_charging_siphon_anim_layout, this.mChargingAnimLayoutContainer, false);
            this.mChargingAnimLayoutContainer.addView(this.mChargingSiphonAnimLayout);
            this.mUpdateChargingAnimCallback = this.mChargingSiphonAnimLayout;
        }
        if (this.mChargingAnimLayoutContainer.getVisibility() != 0) {
            this.mChargingAnimLayoutContainer.setVisibility(0);
        }
        IUpdateChargingAnimCallback iUpdateChargingAnimCallback = this.mUpdateChargingAnimCallback;
        if (iUpdateChargingAnimCallback != null) {
            iUpdateChargingAnimCallback.onChargingAnimChanged();
        }
        updateChargingAnimation(2);
        updateChargingAnimation(5);
    }

    public void cancelChargingAnim() {
        ChargingSiphonAnimLayoutRealme chargingSiphonAnimLayoutRealme;
        if (this.mMonitor) {
            this.mMonitor = false;
            removeObserverAndCallback();
            unregisterFastChargingBroadcastReceiver();
        }
        ChargingSiphonAnimLayout chargingSiphonAnimLayout = this.mChargingSiphonAnimLayout;
        if (chargingSiphonAnimLayout != null) {
            this.mChargingAnimLayoutContainer.removeView(chargingSiphonAnimLayout);
            this.mChargingSiphonAnimLayout = null;
        }
        if (RealmeFeatureOption.isRealme() && (chargingSiphonAnimLayoutRealme = this.mChargingSiphonAnimLayoutRealme) != null) {
            this.mChargingAnimLayoutContainer.removeView(chargingSiphonAnimLayoutRealme);
            this.mChargingSiphonAnimLayoutRealme = null;
        }
        WiredChargingPikachuAnimLayout wiredChargingPikachuAnimLayout = this.mWiredWiredChargingPikachuAnimLayout;
        if (wiredChargingPikachuAnimLayout != null) {
            this.mChargingAnimLayoutContainer.removeView(wiredChargingPikachuAnimLayout);
            this.mWiredWiredChargingPikachuAnimLayout = null;
        }
        this.mUpdateChargingAnimCallback = null;
        this.mChargingAnimLayoutContainer.setVisibility(8);
    }

    private void addObserverAndCallback() {
        this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this.mStateListener);
    }

    private void removeObserverAndCallback() {
        this.mWakefulnessLifecycle.removeObserver(this.mWakefulnessObserver);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this.mStateListener);
    }

    private void registerFastChargingBroadcastReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.ADDITIONAL_BATTERY_CHANGED");
        this.mContext.registerReceiver(this.mFastChargingBroadcastReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    private void unregisterFastChargingBroadcastReceiver() {
        this.mContext.unregisterReceiver(this.mFastChargingBroadcastReceiver);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        if (this.mUserSwitching) {
            return;
        }
        updateChargingAnimation(4);
        updateChargingAnimation(1);
    }
}
