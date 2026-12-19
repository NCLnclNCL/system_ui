package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothMapClientWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothMapClientNative {
    private static final String TAG = "MapClientNative";
    private BluetoothMapClientWrapper mBluetoothMapClientWrapper;

    @RequiresApi(api = 29)
    public BluetoothMapClientNative(BluetoothProfile bluetoothProfile) {
        this.mBluetoothMapClientWrapper = null;
        this.mBluetoothMapClientWrapper = new BluetoothMapClientWrapper(bluetoothProfile);
    }

    @RequiresApi(api = 29)
    public BluetoothProfile getDefaultProfile() {
        try {
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.getDefaultProfile();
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.getConnectedDevices();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.disconnect(bluetoothDevice);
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.connect(bluetoothDevice);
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.getConnectionState(bluetoothDevice);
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.getPriority(bluetoothDevice);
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.setPriority(bluetoothDevice, i);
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
            if (this.mBluetoothMapClientWrapper != null) {
                return this.mBluetoothMapClientWrapper.getDevicesMatchingConnectionStates(iArr);
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }
}
