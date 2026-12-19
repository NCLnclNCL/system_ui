package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothHidHostWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothHidHostNative {
    private static final String TAG = "BluetoothPanNative";
    private BluetoothHidHostWrapper mBluetoothHidHostWrapper;

    @RequiresApi(api = 29)
    public BluetoothHidHostNative(BluetoothProfile bluetoothProfile) {
        this.mBluetoothHidHostWrapper = null;
        this.mBluetoothHidHostWrapper = new BluetoothHidHostWrapper(bluetoothProfile);
    }

    @RequiresApi(api = 29)
    public BluetoothProfile getDefaultProfile() {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.getDefaultProfile();
            }
            return null;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public List<BluetoothDevice> getConnectedDevices() {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.getConnectedDevices();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.disconnect(bluetoothDevice);
            }
            return false;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public boolean connect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.connect(bluetoothDevice);
            }
            return false;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public int getConnectionState(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.getConnectionState(bluetoothDevice);
            }
            return 0;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 29)
    public int getPriority(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.getPriority(bluetoothDevice);
            }
            return 0;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 29)
    public boolean setPriority(BluetoothDevice bluetoothDevice, int i) {
        try {
            if (this.mBluetoothHidHostWrapper != null) {
                return this.mBluetoothHidHostWrapper.setPriority(bluetoothDevice, i);
            }
            return false;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }
}
