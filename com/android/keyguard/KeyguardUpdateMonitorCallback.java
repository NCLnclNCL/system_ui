package com.android.keyguard;

import android.graphics.Bitmap;
import android.hardware.biometrics.BiometricSourceType;
import android.os.SystemClock;
import android.telephony.ServiceState;
import com.android.internal.telephony.IccCardConstants;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes.dex */
public class KeyguardUpdateMonitorCallback {
    private static final long VISIBILITY_CHANGED_COLLAPSE_MS = 1000;
    private boolean mShowing;
    private long mVisibilityChangedCalled;

    public void onBiometricAcquired(BiometricSourceType biometricSourceType) {
    }

    public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
    }

    public void onBiometricAuthenticated(int i, BiometricSourceType biometricSourceType) {
    }

    public void onBiometricError(int i, String str, BiometricSourceType biometricSourceType) {
    }

    public void onBiometricHelp(int i, String str, BiometricSourceType biometricSourceType) {
    }

    public void onBiometricRunningStateChanged(boolean z, BiometricSourceType biometricSourceType) {
    }

    public void onBootCompleted() {
    }

    public void onChargingVisibilityChange(boolean z) {
    }

    public void onClockVisibilityChanged() {
    }

    public void onColorKeyguardLoad(boolean z) {
    }

    public void onColorOSThemeChanged() {
    }

    public void onDevicePolicyManagerStateChanged() {
    }

    public void onDeviceProvisioned() {
    }

    public void onDreamingStateChanged(boolean z) {
    }

    public void onEmergencyCallAction() {
    }

    public void onFaceUnlockStateChanged(boolean z, int i) {
    }

    @Deprecated
    public void onFinishedGoingToSleep(int i) {
    }

    public void onHasLockscreenWallpaperChanged(boolean z) {
    }

    public void onKeyguardBouncerChanged(boolean z) {
    }

    public void onKeyguardVisibilityChanged(boolean z) {
    }

    public void onLogoutEnabledChanged() {
    }

    public void onPhoneStateChanged(int i) {
    }

    public void onRefreshBatteryInfo(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
    }

    public void onRefreshCarrierInfo() {
    }

    public void onResolutionChanged() {
    }

    public void onRingerModeChanged(int i) {
    }

    @Deprecated
    public void onScreenTurnedOff() {
    }

    @Deprecated
    public void onScreenTurnedOn() {
    }

    public void onSellModeClearedPassword() {
    }

    public void onServiceStateChanged(int i, ServiceState serviceState) {
    }

    public void onSetBackground(Bitmap bitmap) {
    }

    public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
    }

    @Deprecated
    public void onStartedGoingToSleep(int i) {
    }

    @Deprecated
    public void onStartedWakingUp() {
    }

    public void onStrongAuthStateChanged(int i) {
    }

    public void onSuperPowerSaveChanged(boolean z) {
    }

    public void onTelephonyCapable(boolean z) {
    }

    public void onTimeChanged() {
    }

    public void onTimeZoneChanged(TimeZone timeZone) {
    }

    public void onTrustAgentErrorMessage(CharSequence charSequence) {
    }

    public void onTrustChanged(int i) {
    }

    public void onTrustGrantedWithFlags(int i, int i2) {
    }

    public void onTrustManagedChanged(int i) {
    }

    public void onUserInfoChanged(int i) {
    }

    public void onUserSwitchComplete(int i) {
    }

    public void onUserSwitching(int i) {
    }

    public void onUserUnlocked() {
    }

    public void onVisibleNotificationChange(boolean z) {
    }

    public void updateSecurityMessage(int i) {
    }

    public void onKeyguardVisibilityChangedRaw(boolean z) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (z != this.mShowing || jElapsedRealtime - this.mVisibilityChangedCalled >= 1000) {
            onKeyguardVisibilityChanged(z);
            this.mVisibilityChangedCalled = jElapsedRealtime;
            this.mShowing = z;
        }
    }
}
