package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothMapWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothMapNative {
    private static final String TAG = "BluetoothMapNative";
    private BluetoothMapWrapper mBluetoothMapWrapper;

    @RequiresApi(api = 29)
    public BluetoothMapNative(BluetoothProfile bluetoothProfile) {
        this.mBluetoothMapWrapper = null;
        this.mBluetoothMapWrapper = new BluetoothMapWrapper(bluetoothProfile);
    }

    @RequiresApi(api = 29)
    public BluetoothProfile getDefaultProfile() {
        try {
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.getDefaultProfile();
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
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.getConnectedDevices();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.disconnect(bluetoothDevice);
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
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.connect(bluetoothDevice);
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
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.getConnectionState(bluetoothDevice);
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
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.getPriority(bluetoothDevice);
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
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.setPriority(bluetoothDevice, i);
            }
            return false;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] iArr) {
        try {
            if (this.mBluetoothMapWrapper != null) {
                return this.mBluetoothMapWrapper.getDevicesMatchingConnectionStates(iArr);
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }
}
