package com.coloros.systemui.aod.aodclock.off.battery;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryStatus {
    private static final String WIRELESS_REVERSE_CHG_TYPE = "wireless_reverse_chg_type";
    private Context mContext;
    private boolean mIsPluggedWireless;
    private boolean mIsReverseChargeType;
    private boolean mIsCharging = false;
    private boolean mIsFull = false;
    private int mLevel = -1;

    public BatteryStatus(Context context) {
        this.mContext = context;
    }

    public boolean isCharging() {
        return this.mIsCharging;
    }

    public void setIsCharging(boolean z) {
        this.mIsCharging = z;
    }

    public boolean isFull() {
        return this.mIsFull;
    }

    public void setIsFull(boolean z) {
        this.mIsFull = z;
    }

    public int getLevel() {
        return this.mLevel;
    }

    public void setLevel(int i) {
        this.mLevel = i;
    }

    public boolean isReverseChargeType() {
        return this.mIsReverseChargeType;
    }

    public void setReverseChargeType(boolean z) {
        this.mIsReverseChargeType = z;
    }

    public boolean isPluggedWireless() {
        return this.mIsPluggedWireless;
    }

    public void setPluggedWireless(boolean z) {
        this.mIsPluggedWireless = z;
    }

    public boolean shouldShowChargingIcon() {
        return !this.mIsFull && (this.mIsCharging || this.mIsPluggedWireless || this.mIsReverseChargeType);
    }

    public boolean isLowBattery() {
        return this.mLevel <= 10 && !this.mIsCharging;
    }

    public void updateInfo() {
        Intent intentRegisterReceiver = this.mContext.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"), "oppo.permission.OPPO_COMPONENT_SAFE", null);
        if (intentRegisterReceiver != null) {
            int intExtra = intentRegisterReceiver.getIntExtra("plugged", 1);
            int intExtra2 = intentRegisterReceiver.getIntExtra("status", -1);
            boolean z = intExtra == 4;
            boolean z2 = intentRegisterReceiver.getIntExtra(WIRELESS_REVERSE_CHG_TYPE, 0) == 1;
            setIsCharging(intExtra != 0);
            setIsFull(intExtra2 == 5);
            setLevel(intentRegisterReceiver.getIntExtra("level", -1));
            setPluggedWireless(z);
            setReverseChargeType(z2);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BatteryStatus)) {
            return false;
        }
        BatteryStatus batteryStatus = (BatteryStatus) obj;
        return this.mIsCharging == batteryStatus.mIsCharging && this.mIsFull == batteryStatus.mIsFull && this.mIsPluggedWireless == batteryStatus.mIsPluggedWireless && this.mIsReverseChargeType == batteryStatus.mIsReverseChargeType && this.mLevel == batteryStatus.mLevel;
    }

    public int hashCode() {
        return Objects.hash(Boolean.valueOf(this.mIsCharging), Boolean.valueOf(this.mIsFull), Boolean.valueOf(this.mIsPluggedWireless), Boolean.valueOf(this.mIsReverseChargeType), Integer.valueOf(this.mLevel));
    }

    public String toString() {
        return "BatteryStatus{mIsCharging = " + this.mIsCharging + ", mIsFull = " + this.mIsFull + ", mIsPluggedWireless = " + this.mIsPluggedWireless + ", mIsReverseChargeType = " + this.mIsReverseChargeType + ", mLevel=" + this.mLevel + '}';
    }
}
