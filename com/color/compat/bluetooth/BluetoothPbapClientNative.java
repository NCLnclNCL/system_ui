package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothPbapClientWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothPbapClientNative {
    private static final String TAG = "BluetoothPbapClient";
    private BluetoothPbapClientWrapper mBluetoothPbapClientWrapper;

    @RequiresApi(api = 29)
    public BluetoothPbapClientNative(BluetoothProfile bluetoothProfile) {
        this.mBluetoothPbapClientWrapper = null;
        this.mBluetoothPbapClientWrapper = new BluetoothPbapClientWrapper(bluetoothProfile);
    }

    @RequiresApi(api = 29)
    public BluetoothProfile getDefaultProfile() {
        try {
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.getDefaultProfile();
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.getConnectedDevices();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.disconnect(bluetoothDevice);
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.connect(bluetoothDevice);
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.getConnectionState(bluetoothDevice);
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.getPriority(bluetoothDevice);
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.setPriority(bluetoothDevice, i);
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
            if (this.mBluetoothPbapClientWrapper != null) {
                return this.mBluetoothPbapClientWrapper.getDevicesMatchingConnectionStates(iArr);
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }
}
