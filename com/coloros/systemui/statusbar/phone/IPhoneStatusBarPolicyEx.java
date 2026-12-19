package com.coloros.systemui.statusbar.phone;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.UserManager;

/* JADX INFO: loaded from: classes2.dex */
public interface IPhoneStatusBarPolicyEx {
    default void addActionAndRegister(IntentFilter intentFilter, BroadcastReceiver broadcastReceiver) {
    }

    default boolean getBluetoothHeadset() {
        return false;
    }

    default boolean getNfcEnable() {
        return false;
    }

    default void handleBroadcast(Intent intent) {
    }

    default boolean isColorOS() {
        return false;
    }

    default boolean isManagedProfile(int i, UserManager userManager) {
        return false;
    }

    default void updateAlarm(Intent intent) {
    }

    default void updateAlarmEx() {
    }

    default void updateBluetoothBattery(Intent intent) {
    }

    default void updateBluetoothBatteryIcon(int i) {
    }

    default void updateBluetoothEx() {
    }

    default void updateHeadSet(Intent intent) {
    }

    default void updateHolidayIcon() {
    }

    default void updateLogIcon(boolean z) {
    }

    default void updateNFC(Intent intent) {
    }

    default void updateNFCIcon(int i) {
    }

    default void updateVPN(boolean z) {
    }

    default void updateVolumeZenEx(AudioManager audioManager, String str) {
    }
}
