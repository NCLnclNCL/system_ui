package com.android.settingslib.media;

import android.app.Notification;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.util.Log;
import com.android.settingslib.bluetooth.A2dpProfile;
import com.android.settingslib.bluetooth.BluetoothCallback;
import com.android.settingslib.bluetooth.CachedBluetoothDevice;
import com.android.settingslib.bluetooth.CachedBluetoothDeviceManager;
import com.android.settingslib.bluetooth.HearingAidProfile;
import com.android.settingslib.bluetooth.LocalBluetoothManager;
import com.android.settingslib.bluetooth.LocalBluetoothProfileManager;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class BluetoothMediaManager extends MediaManager implements BluetoothCallback, LocalBluetoothProfileManager.ServiceListener {
    private static final String TAG = "BluetoothMediaManager";
    private CachedBluetoothDeviceManager mCachedBluetoothDeviceManager;
    private final DeviceAttributeChangeCallback mDeviceAttributeChangeCallback;
    private boolean mIsA2dpProfileReady;
    private boolean mIsHearingAidProfileReady;
    private MediaDevice mLastAddedDevice;
    private MediaDevice mLastRemovedDevice;
    private LocalBluetoothManager mLocalBluetoothManager;
    private LocalBluetoothProfileManager mProfileManager;

    @Override // com.android.settingslib.bluetooth.LocalBluetoothProfileManager.ServiceListener
    public void onServiceDisconnected() {
    }

    BluetoothMediaManager(Context context, LocalBluetoothManager localBluetoothManager, Notification notification) {
        super(context, notification);
        this.mDeviceAttributeChangeCallback = new DeviceAttributeChangeCallback();
        this.mIsA2dpProfileReady = false;
        this.mIsHearingAidProfileReady = false;
        this.mLocalBluetoothManager = localBluetoothManager;
        this.mProfileManager = this.mLocalBluetoothManager.getProfileManager();
        this.mCachedBluetoothDeviceManager = this.mLocalBluetoothManager.getCachedDeviceManager();
    }

    @Override // com.android.settingslib.media.MediaManager
    public void startScan() {
        this.mLocalBluetoothManager.getEventManager().registerCallback(this);
        buildBluetoothDeviceList();
        dispatchDeviceListAdded();
        addServiceListenerIfNecessary();
    }

    private void addServiceListenerIfNecessary() {
        if (this.mIsA2dpProfileReady && this.mIsHearingAidProfileReady) {
            return;
        }
        this.mProfileManager.addServiceListener(this);
    }

    private void buildBluetoothDeviceList() {
        this.mMediaDevices.clear();
        addConnectableA2dpDevices();
        addConnectableHearingAidDevices();
    }

    private void addConnectableA2dpDevices() {
        A2dpProfile a2dpProfile = this.mProfileManager.getA2dpProfile();
        if (a2dpProfile == null) {
            Log.w(TAG, "addConnectableA2dpDevices() a2dp profile is null!");
            return;
        }
        for (BluetoothDevice bluetoothDevice : a2dpProfile.getConnectableDevices()) {
            CachedBluetoothDevice cachedBluetoothDeviceFindDevice = this.mCachedBluetoothDeviceManager.findDevice(bluetoothDevice);
            if (cachedBluetoothDeviceFindDevice == null) {
                Log.w(TAG, "Can't found CachedBluetoothDevice : " + bluetoothDevice.getName());
            } else {
                Log.d(TAG, "addConnectableA2dpDevices() device : " + cachedBluetoothDeviceFindDevice.getName() + ", is connected : " + cachedBluetoothDeviceFindDevice.isConnected() + ", is preferred : " + a2dpProfile.isPreferred(bluetoothDevice));
                if (a2dpProfile.isPreferred(bluetoothDevice) && 12 == cachedBluetoothDeviceFindDevice.getBondState()) {
                    addMediaDevice(cachedBluetoothDeviceFindDevice);
                }
            }
        }
        this.mIsA2dpProfileReady = a2dpProfile.isProfileReady();
    }

    private void addConnectableHearingAidDevices() {
        HearingAidProfile hearingAidProfile = this.mProfileManager.getHearingAidProfile();
        if (hearingAidProfile == null) {
            Log.w(TAG, "addConnectableHearingAidDevices() hap profile is null!");
            return;
        }
        ArrayList arrayList = new ArrayList();
        for (BluetoothDevice bluetoothDevice : hearingAidProfile.getConnectableDevices()) {
            CachedBluetoothDevice cachedBluetoothDeviceFindDevice = this.mCachedBluetoothDeviceManager.findDevice(bluetoothDevice);
            if (cachedBluetoothDeviceFindDevice == null) {
                Log.w(TAG, "Can't found CachedBluetoothDevice : " + bluetoothDevice.getName());
            } else {
                Log.d(TAG, "addConnectableHearingAidDevices() device : " + cachedBluetoothDeviceFindDevice.getName() + ", is connected : " + cachedBluetoothDeviceFindDevice.isConnected() + ", is preferred : " + hearingAidProfile.isPreferred(bluetoothDevice));
                long hiSyncId = hearingAidProfile.getHiSyncId(bluetoothDevice);
                if (!arrayList.contains(Long.valueOf(hiSyncId)) && hearingAidProfile.isPreferred(bluetoothDevice) && 12 == cachedBluetoothDeviceFindDevice.getBondState()) {
                    arrayList.add(Long.valueOf(hiSyncId));
                    addMediaDevice(cachedBluetoothDeviceFindDevice);
                }
            }
        }
        this.mIsHearingAidProfileReady = hearingAidProfile.isProfileReady();
    }

    private void addMediaDevice(CachedBluetoothDevice cachedBluetoothDevice) {
        if (findMediaDevice(MediaDeviceUtils.getId(cachedBluetoothDevice)) == null) {
            BluetoothMediaDevice bluetoothMediaDevice = new BluetoothMediaDevice(this.mContext, cachedBluetoothDevice);
            cachedBluetoothDevice.registerCallback(this.mDeviceAttributeChangeCallback);
            this.mLastAddedDevice = bluetoothMediaDevice;
            this.mMediaDevices.add(bluetoothMediaDevice);
        }
    }

    @Override // com.android.settingslib.media.MediaManager
    public void stopScan() {
        this.mLocalBluetoothManager.getEventManager().unregisterCallback(this);
        unregisterDeviceAttributeChangeCallback();
    }

    private void unregisterDeviceAttributeChangeCallback() {
        Iterator<MediaDevice> it = this.mMediaDevices.iterator();
        while (it.hasNext()) {
            ((BluetoothMediaDevice) it.next()).getCachedDevice().unregisterCallback(this.mDeviceAttributeChangeCallback);
        }
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onBluetoothStateChanged(int i) {
        if (12 == i) {
            buildBluetoothDeviceList();
            dispatchDeviceListAdded();
            addServiceListenerIfNecessary();
        } else if (10 == i) {
            ArrayList arrayList = new ArrayList();
            for (MediaDevice mediaDevice : this.mMediaDevices) {
                ((BluetoothMediaDevice) mediaDevice).getCachedDevice().unregisterCallback(this.mDeviceAttributeChangeCallback);
                arrayList.add(mediaDevice);
            }
            this.mMediaDevices.removeAll(arrayList);
            dispatchDeviceListRemoved(arrayList);
        }
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onAudioModeChanged() {
        dispatchDataChanged();
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onDeviceAdded(CachedBluetoothDevice cachedBluetoothDevice) {
        if (isCachedDeviceConnected(cachedBluetoothDevice)) {
            addMediaDevice(cachedBluetoothDevice);
            dispatchDeviceAdded(cachedBluetoothDevice);
        }
    }

    private boolean isCachedDeviceConnected(CachedBluetoothDevice cachedBluetoothDevice) {
        boolean zIsConnectedHearingAidDevice = cachedBluetoothDevice.isConnectedHearingAidDevice();
        boolean zIsConnectedA2dpDevice = cachedBluetoothDevice.isConnectedA2dpDevice();
        Log.d(TAG, "isCachedDeviceConnected() cachedDevice : " + cachedBluetoothDevice + ", is hearing aid connected : " + zIsConnectedHearingAidDevice + ", is a2dp connected : " + zIsConnectedA2dpDevice);
        return zIsConnectedHearingAidDevice || zIsConnectedA2dpDevice;
    }

    private void dispatchDeviceAdded(CachedBluetoothDevice cachedBluetoothDevice) {
        if (this.mLastAddedDevice == null || MediaDeviceUtils.getId(cachedBluetoothDevice) != this.mLastAddedDevice.getId()) {
            return;
        }
        dispatchDeviceAdded(this.mLastAddedDevice);
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onDeviceDeleted(CachedBluetoothDevice cachedBluetoothDevice) {
        if (isCachedDeviceConnected(cachedBluetoothDevice)) {
            return;
        }
        removeMediaDevice(cachedBluetoothDevice);
        dispatchDeviceRemoved(cachedBluetoothDevice);
    }

    private void removeMediaDevice(CachedBluetoothDevice cachedBluetoothDevice) {
        MediaDevice mediaDeviceFindMediaDevice = findMediaDevice(MediaDeviceUtils.getId(cachedBluetoothDevice));
        if (mediaDeviceFindMediaDevice != null) {
            cachedBluetoothDevice.unregisterCallback(this.mDeviceAttributeChangeCallback);
            this.mLastRemovedDevice = mediaDeviceFindMediaDevice;
            this.mMediaDevices.remove(mediaDeviceFindMediaDevice);
        }
    }

    void dispatchDeviceRemoved(CachedBluetoothDevice cachedBluetoothDevice) {
        if (this.mLastRemovedDevice == null || MediaDeviceUtils.getId(cachedBluetoothDevice) != this.mLastRemovedDevice.getId()) {
            return;
        }
        dispatchDeviceRemoved(this.mLastRemovedDevice);
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onProfileConnectionStateChanged(CachedBluetoothDevice cachedBluetoothDevice, int i, int i2) {
        Log.d(TAG, "onProfileConnectionStateChanged() device: " + cachedBluetoothDevice + ", state: " + i + ", bluetoothProfile: " + i2);
        updateMediaDeviceListIfNecessary(cachedBluetoothDevice);
    }

    private void updateMediaDeviceListIfNecessary(CachedBluetoothDevice cachedBluetoothDevice) {
        if (10 == cachedBluetoothDevice.getBondState()) {
            removeMediaDevice(cachedBluetoothDevice);
            dispatchDeviceRemoved(cachedBluetoothDevice);
        } else if (findMediaDevice(MediaDeviceUtils.getId(cachedBluetoothDevice)) != null) {
            dispatchDataChanged();
        }
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onAclConnectionStateChanged(CachedBluetoothDevice cachedBluetoothDevice, int i) {
        Log.d(TAG, "onAclConnectionStateChanged() device: " + cachedBluetoothDevice + ", state: " + i);
        updateMediaDeviceListIfNecessary(cachedBluetoothDevice);
    }

    @Override // com.android.settingslib.bluetooth.BluetoothCallback
    public void onActiveDeviceChanged(CachedBluetoothDevice cachedBluetoothDevice, int i) {
        String id;
        Log.d(TAG, "onActiveDeviceChanged : device : " + cachedBluetoothDevice + ", profile : " + i);
        if (21 == i) {
            if (cachedBluetoothDevice != null) {
                dispatchConnectedDeviceChanged(MediaDeviceUtils.getId(cachedBluetoothDevice));
            }
        } else if (2 == i) {
            MediaDevice mediaDeviceFindActiveHearingAidDevice = findActiveHearingAidDevice();
            if (cachedBluetoothDevice == null) {
                id = mediaDeviceFindActiveHearingAidDevice == null ? PhoneMediaDevice.ID : mediaDeviceFindActiveHearingAidDevice.getId();
            } else {
                id = MediaDeviceUtils.getId(cachedBluetoothDevice);
            }
            dispatchConnectedDeviceChanged(id);
        }
    }

    private MediaDevice findActiveHearingAidDevice() {
        HearingAidProfile hearingAidProfile = this.mProfileManager.getHearingAidProfile();
        if (hearingAidProfile == null) {
            return null;
        }
        for (BluetoothDevice bluetoothDevice : hearingAidProfile.getActiveDevices()) {
            if (bluetoothDevice != null) {
                return findMediaDevice(MediaDeviceUtils.getId(bluetoothDevice));
            }
        }
        return null;
    }

    @Override // com.android.settingslib.bluetooth.LocalBluetoothProfileManager.ServiceListener
    public void onServiceConnected() {
        if (!this.mIsA2dpProfileReady || !this.mIsHearingAidProfileReady) {
            buildBluetoothDeviceList();
            dispatchDeviceListAdded();
        }
        if (this.mIsA2dpProfileReady && this.mIsHearingAidProfileReady) {
            this.mProfileManager.removeServiceListener(this);
        }
    }

    private class DeviceAttributeChangeCallback implements CachedBluetoothDevice.Callback {
        private DeviceAttributeChangeCallback() {
        }

        @Override // com.android.settingslib.bluetooth.CachedBluetoothDevice.Callback
        public void onDeviceAttributesChanged() {
            BluetoothMediaManager.this.dispatchDataChanged();
        }
    }
}
