package com.android.settingslib.media;

import android.bluetooth.BluetoothClass;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import com.android.settingslib.R;
import com.android.settingslib.bluetooth.BluetoothUtils;
import com.android.settingslib.bluetooth.CachedBluetoothDevice;

/* JADX INFO: loaded from: classes.dex */
public class BluetoothMediaDevice extends MediaDevice {
    private static final String TAG = "BluetoothMediaDevice";
    private CachedBluetoothDevice mCachedDevice;

    @Override // com.android.settingslib.media.MediaDevice
    public void disconnect() {
    }

    BluetoothMediaDevice(Context context, CachedBluetoothDevice cachedBluetoothDevice) {
        super(context, 3);
        this.mCachedDevice = cachedBluetoothDevice;
        initDeviceRecord();
    }

    @Override // com.android.settingslib.media.MediaDevice
    public String getName() {
        return this.mCachedDevice.getName();
    }

    @Override // com.android.settingslib.media.MediaDevice
    public String getSummary() {
        if (isConnected() || this.mCachedDevice.isBusy()) {
            return this.mCachedDevice.getConnectionSummary();
        }
        return this.mContext.getString(R.string.bluetooth_disconnected);
    }

    @Override // com.android.settingslib.media.MediaDevice
    public Drawable getIcon() {
        return (Drawable) BluetoothUtils.getBtRainbowDrawableWithDescription(this.mContext, this.mCachedDevice).first;
    }

    @Override // com.android.settingslib.media.MediaDevice
    public String getId() {
        return MediaDeviceUtils.getId(this.mCachedDevice);
    }

    @Override // com.android.settingslib.media.MediaDevice
    public boolean connect() {
        boolean active = this.mCachedDevice.setActive();
        setConnectedRecord();
        Log.d(TAG, "connect() device : " + getName() + ", is selected : " + active);
        return active;
    }

    public CachedBluetoothDevice getCachedDevice() {
        return this.mCachedDevice;
    }

    @Override // com.android.settingslib.media.MediaDevice
    protected boolean isCarKitDevice() {
        BluetoothClass bluetoothClass = this.mCachedDevice.getDevice().getBluetoothClass();
        if (bluetoothClass == null) {
            return false;
        }
        int deviceClass = bluetoothClass.getDeviceClass();
        return deviceClass == 1032 || deviceClass == 1056;
    }

    @Override // com.android.settingslib.media.MediaDevice
    public boolean isConnected() {
        return this.mCachedDevice.getBondState() == 12 && this.mCachedDevice.isConnected();
    }
}
