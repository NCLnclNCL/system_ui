package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadset;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothHeadsetWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothHeadsetNative {
    private BluetoothHeadsetNative() {
    }

    @RequiresApi(api = 29)
    public static BluetoothDevice getActiveDevice(BluetoothHeadset bluetoothHeadset) {
        try {
            return BluetoothHeadsetWrapper.getActiveDevice(bluetoothHeadset);
        } catch (Exception unused) {
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean connect(BluetoothHeadset bluetoothHeadset, BluetoothDevice bluetoothDevice) {
        try {
            return BluetoothHeadsetWrapper.connect(bluetoothHeadset, bluetoothDevice);
        } catch (Exception unused) {
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static boolean disconnect(BluetoothHeadset bluetoothHeadset, BluetoothDevice bluetoothDevice) {
        try {
            return BluetoothHeadsetWrapper.disconnect(bluetoothHeadset, bluetoothDevice);
        } catch (Exception unused) {
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static int getPriority(BluetoothHeadset bluetoothHeadset, BluetoothDevice bluetoothDevice) {
        try {
            return BluetoothHeadsetWrapper.getPriority(bluetoothHeadset, bluetoothDevice);
        } catch (Exception unused) {
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static boolean setPriority(BluetoothHeadset bluetoothHeadset, BluetoothDevice bluetoothDevice, int i) {
        try {
            return BluetoothHeadsetWrapper.setPriority(bluetoothHeadset, bluetoothDevice, i);
        } catch (Exception unused) {
            return false;
        }
    }
}
