package com.color.compat.bluetooth;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothPan;
import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothPanWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothPanNative {
    private static final String TAG = "BluetoothPanNative";
    private BluetoothPanWrapper mBluetoothPanWrapper;
    private BluetoothPan mService;

    @RequiresApi(api = 21)
    public BluetoothPanNative(BluetoothProfile bluetoothProfile) {
        try {
            if (VersionUtils.isQ()) {
                this.mBluetoothPanWrapper = new BluetoothPanWrapper(bluetoothProfile);
            } else {
                if (VersionUtils.isL()) {
                    if (bluetoothProfile instanceof BluetoothPan) {
                        this.mService = (BluetoothPan) bluetoothProfile;
                        return;
                    }
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 21)
    @SuppressLint({"MissingPermission"})
    public List<BluetoothDevice> getConnectedDevices() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mBluetoothPanWrapper != null) {
                    return this.mBluetoothPanWrapper.getConnectedDevices();
                }
            } else if (VersionUtils.isL()) {
                if (this.mService != null) {
                    return this.mService.getConnectedDevices();
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return new ArrayList();
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothPanWrapper != null) {
                return this.mBluetoothPanWrapper.disconnect(bluetoothDevice);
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
            if (this.mBluetoothPanWrapper != null) {
                return this.mBluetoothPanWrapper.connect(bluetoothDevice);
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
            if (this.mBluetoothPanWrapper != null) {
                return this.mBluetoothPanWrapper.getConnectionState(bluetoothDevice);
            }
            return 0;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 25)
    public boolean isTetheringOn() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mBluetoothPanWrapper != null) {
                    return this.mBluetoothPanWrapper.isTetheringOn();
                }
                return false;
            }
            if (VersionUtils.isN_MR1()) {
                return this.mService != null && this.mService.isTetheringOn();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public BluetoothProfile getDefaultProfile() {
        try {
            if (this.mBluetoothPanWrapper != null) {
                return this.mBluetoothPanWrapper.getDefaultProfile();
            }
            return null;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
