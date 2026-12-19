package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import androidx.annotation.VisibleForTesting;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.text.NumberFormat;

/* JADX INFO: loaded from: classes2.dex */
public class CarrierChargingTextController {
    private static final int BATTERY_CHARGE_TIME_OUT = 512;
    private static final int BATTERY_TEMPERATURE_HIGH = 1024;
    private static final int BATTERY_TEMPERATURE_LOW = 2048;
    private static final int BATTERY_TEMPERATURE_TOO_HIGH = 8;
    private static final int BATTERY_TEMPERATURE_TOO_LOW = 16;
    private static final String NIGHT_CHARGING_PROTECTION = "charge_protection_current_state";
    private static final String TAG = "CarrierChargingTxtCtr";
    private boolean mBatteryFullCharged;
    private boolean mBatteryIsLow;
    private int mBatteryLevel;
    private KeyguardUpdateMonitor.BatteryStatus mBatteryStatus;
    private CarrierChargingTextCallback mCarrierTextCallback;
    private boolean mCharging;
    private Context mContext;
    private boolean mHasVisibleNotification;

    @VisibleForTesting
    protected KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private int mNotifyCode;
    private boolean mShowingBatteryInfo;
    private boolean mWirelessReverseCharge;
    private final WakefulnessLifecycle.Observer mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.clock.CarrierChargingTextController.1
        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onFinishedWakingUp() {
            CarrierChargingTextController.this.mCarrierTextCallback.finishedWakingUp();
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedGoingToSleep() {
            CarrierChargingTextController.this.mCarrierTextCallback.startedGoingToSleep();
        }
    };

    @VisibleForTesting
    protected final KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.clock.CarrierChargingTextController.2
        /* JADX WARN: Code duplicated, block: B:23:0x007f  */
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onRefreshBatteryInfo(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
            boolean z;
            if (batteryStatus instanceof KeyguardUpdateMonitor.ColorBatteryStatus) {
                KeyguardUpdateMonitor.ColorBatteryStatus colorBatteryStatus = (KeyguardUpdateMonitor.ColorBatteryStatus) batteryStatus;
                CarrierChargingTextController.this.mNotifyCode = colorBatteryStatus.notifyCode;
                CarrierChargingTextController.this.mWirelessReverseCharge = colorBatteryStatus.isWirelessReverseCharge();
            } else {
                CarrierChargingTextController.this.mNotifyCode = 0;
                CarrierChargingTextController.this.mWirelessReverseCharge = false;
            }
            CarrierChargingTextController.this.mBatteryStatus = batteryStatus;
            CarrierChargingTextController.this.mCharging = ((batteryStatus.status == 2 || batteryStatus.status == 5) && batteryStatus.isPluggedIn()) || CarrierChargingTextController.this.mWirelessReverseCharge;
            CarrierChargingTextController.this.mBatteryLevel = batteryStatus.level;
            CarrierChargingTextController.this.mBatteryFullCharged = batteryStatus.isCharged();
            CarrierChargingTextController.this.mBatteryIsLow = batteryStatus.isBatteryLow();
            CarrierChargingTextController carrierChargingTextController = CarrierChargingTextController.this;
            if (!carrierChargingTextController.mCharging && !CarrierChargingTextController.this.mBatteryIsLow) {
                CarrierChargingTextController carrierChargingTextController2 = CarrierChargingTextController.this;
                z = carrierChargingTextController2.isTemperatureLowOrHigh(carrierChargingTextController2.mNotifyCode);
            }
            carrierChargingTextController.mShowingBatteryInfo = z;
            KgdLogUtil.normal(CarrierChargingTextController.TAG, "onRefreshBatteryInfo : mBatteryFullCharged=" + CarrierChargingTextController.this.mBatteryFullCharged + ", mBatteryLevel=" + CarrierChargingTextController.this.mBatteryLevel + ", status=" + batteryStatus.status + ", mCharging=" + CarrierChargingTextController.this.mCharging + ", notifyCode=" + CarrierChargingTextController.this.mNotifyCode + ", mWirelessReverseCharge=" + CarrierChargingTextController.this.mWirelessReverseCharge);
            CarrierChargingTextController.this.updateChargingText();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onVisibleNotificationChange(boolean z) {
            CarrierChargingTextController.this.mHasVisibleNotification = z;
            CarrierChargingTextController.this.updateChargingText();
        }
    };
    private ContentObserver mNightChargingProtectionObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.CarrierChargingTextController.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            CarrierChargingTextController carrierChargingTextController = CarrierChargingTextController.this;
            carrierChargingTextController.mIsChargingProtectionState = carrierChargingTextController.getCurrentChargeProtectionState();
            CarrierChargingTextController.this.updateChargingText();
        }
    };
    private WakefulnessLifecycle mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);
    private boolean mIsChargingProtectionState = getCurrentChargeProtectionState();

    public interface CarrierChargingTextCallback {
        default void finishedWakingUp() {
        }

        default void startedGoingToSleep() {
        }

        default void updateCarrierInfo(String str) {
        }
    }

    private boolean isChargingStop(int i) {
        return (i & 536) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTemperatureLowOrHigh(int i) {
        return (i & 3072) != 0;
    }

    public CarrierChargingTextController(Context context) {
        this.mContext = context;
        this.mHasVisibleNotification = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().hasVisibleNotification();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean getCurrentChargeProtectionState() {
        return Settings.System.getInt(this.mContext.getContentResolver(), NIGHT_CHARGING_PROTECTION, 0) == 1;
    }

    public void updateChargingText() {
        String chargeInfo;
        if (this.mShowingBatteryInfo) {
            try {
                chargeInfo = getChargeInfo();
            } catch (Exception e) {
                KgdLogUtil.trace(TAG, "get charge info failed!", e);
                chargeInfo = null;
            }
        } else {
            chargeInfo = null;
        }
        postToCallback(chargeInfo);
    }

    private String getChargeInfo() {
        if (this.mCharging) {
            if (this.mBatteryFullCharged) {
                return isTemperatureLowOrHigh(this.mNotifyCode) ? "" : getContext().getString(R.string.keyguard_charged);
            }
            if (!this.mWirelessReverseCharge) {
                if (this.mIsChargingProtectionState) {
                    return getContext().getString(R.string.night_charging_optimization_info);
                }
                if (this.mHasVisibleNotification) {
                    return getContext().getResources().getString(R.string.keyguard_charging_progress, NumberFormat.getPercentInstance().format(this.mBatteryLevel / 100.0f));
                }
                return getContext().getString(R.string.keyguard_flash_plugged_in);
            }
            return getContext().getString(R.string.keyguard_wireless_reverse_charging);
        }
        if (!this.mBatteryIsLow) {
            return null;
        }
        if (isChargingStop(this.mNotifyCode)) {
            return "";
        }
        KeyguardUpdateMonitor.BatteryStatus batteryStatus = this.mBatteryStatus;
        return (batteryStatus == null || !batteryStatus.isPluggedIn()) ? getContext().getString(R.string.keyguard_low_battery) : "";
    }

    public void setListening(CarrierChargingTextCallback carrierChargingTextCallback) {
        if (carrierChargingTextCallback != null) {
            this.mCarrierTextCallback = carrierChargingTextCallback;
            this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
            this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
            this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
            registerNightChargingProtectiong();
            return;
        }
        this.mCarrierTextCallback = null;
        KeyguardUpdateMonitor keyguardUpdateMonitor = this.mKeyguardUpdateMonitor;
        if (keyguardUpdateMonitor != null) {
            keyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
            this.mWakefulnessLifecycle.removeObserver(this.mWakefulnessObserver);
        }
        unRegisterNightChargingProtectiong();
    }

    private void registerNightChargingProtectiong() {
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(NIGHT_CHARGING_PROTECTION), false, this.mNightChargingProtectionObserver, 0);
    }

    private void unRegisterNightChargingProtectiong() {
        this.mContext.getContentResolver().unregisterContentObserver(this.mNightChargingProtectionObserver);
    }

    @VisibleForTesting
    protected void postToCallback(final String str) {
        Handler handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        final CarrierChargingTextCallback carrierChargingTextCallback = this.mCarrierTextCallback;
        if (carrierChargingTextCallback != null) {
            handler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.clock.-$$Lambda$CarrierChargingTextController$nF0cJKAQATBLdxEuaAo4Ov5E5aQ
                @Override // java.lang.Runnable
                public final void run() {
                    carrierChargingTextCallback.updateCarrierInfo(str);
                }
            });
        }
    }

    private Context getContext() {
        return this.mContext.getApplicationContext();
    }
}
