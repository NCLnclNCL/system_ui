package com.android.settingslib.media;

import android.app.Notification;
import android.content.Context;
import android.util.Log;
import com.android.internal.annotations.VisibleForTesting;
import com.android.settingslib.bluetooth.BluetoothCallback;
import com.android.settingslib.bluetooth.CachedBluetoothDevice;
import com.android.settingslib.bluetooth.LocalBluetoothManager;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class LocalMediaManager implements BluetoothCallback {
    private static final Comparator<MediaDevice> COMPARATOR = Comparator.naturalOrder();
    private static final String TAG = "LocalMediaManager";
    private BluetoothMediaManager mBluetoothMediaManager;
    private Context mContext;

    @VisibleForTesting
    MediaDevice mCurrentConnectedDevice;
    private LocalBluetoothManager mLocalBluetoothManager;

    @VisibleForTesting
    MediaDevice mPhoneDevice;
    private final Collection<DeviceCallback> mCallbacks = new ArrayList();

    @VisibleForTesting
    final MediaDeviceCallback mMediaDeviceCallback = new MediaDeviceCallback();

    @VisibleForTesting
    List<MediaDevice> mMediaDevices = new ArrayList();

    public interface DeviceCallback {
        void onDeviceListUpdate(List<MediaDevice> list);

        void onSelectedDeviceStateChanged(MediaDevice mediaDevice, int i);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaDeviceState {
        public static final int STATE_CONNECTED = 1;
        public static final int STATE_CONNECTING = 2;
        public static final int STATE_DISCONNECTED = 3;
    }

    public void registerCallback(DeviceCallback deviceCallback) {
        synchronized (this.mCallbacks) {
            this.mCallbacks.add(deviceCallback);
        }
    }

    public void unregisterCallback(DeviceCallback deviceCallback) {
        synchronized (this.mCallbacks) {
            this.mCallbacks.remove(deviceCallback);
        }
    }

    public LocalMediaManager(Context context, String str, Notification notification) {
        this.mContext = context;
        this.mLocalBluetoothManager = LocalBluetoothManager.getInstance(context, null);
        LocalBluetoothManager localBluetoothManager = this.mLocalBluetoothManager;
        if (localBluetoothManager == null) {
            Log.e(TAG, "Bluetooth is not supported on this device");
        } else {
            this.mBluetoothMediaManager = new BluetoothMediaManager(context, localBluetoothManager, notification);
        }
    }

    @VisibleForTesting
    LocalMediaManager(Context context, LocalBluetoothManager localBluetoothManager, BluetoothMediaManager bluetoothMediaManager, InfoMediaManager infoMediaManager) {
        this.mContext = context;
        this.mLocalBluetoothManager = localBluetoothManager;
        this.mBluetoothMediaManager = bluetoothMediaManager;
    }

    public void connectDevice(MediaDevice mediaDevice) {
        MediaDevice mediaDeviceById = getMediaDeviceById(this.mMediaDevices, mediaDevice.getId());
        if (mediaDeviceById instanceof BluetoothMediaDevice) {
            CachedBluetoothDevice cachedDevice = ((BluetoothMediaDevice) mediaDeviceById).getCachedDevice();
            if (!cachedDevice.isConnected() && !cachedDevice.isBusy()) {
                cachedDevice.connect(true);
                return;
            }
        }
        MediaDevice mediaDevice2 = this.mCurrentConnectedDevice;
        if (mediaDeviceById == mediaDevice2) {
            Log.d(TAG, "connectDevice() this device all ready connected! : " + mediaDeviceById.getName());
            return;
        }
        if (mediaDevice2 != null && !(mediaDevice instanceof InfoMediaDevice)) {
            mediaDevice2.disconnect();
        }
        boolean zConnect = mediaDeviceById.connect();
        if (zConnect) {
            this.mCurrentConnectedDevice = mediaDeviceById;
        }
        dispatchSelectedDeviceStateChanged(mediaDeviceById, zConnect ? 1 : 3);
    }

    void dispatchSelectedDeviceStateChanged(MediaDevice mediaDevice, int i) {
        synchronized (this.mCallbacks) {
            Iterator<DeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onSelectedDeviceStateChanged(mediaDevice, i);
            }
        }
    }

    public void startScan() {
        this.mMediaDevices.clear();
        this.mBluetoothMediaManager.registerCallback(this.mMediaDeviceCallback);
        this.mBluetoothMediaManager.startScan();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addPhoneDeviceIfNecessary() {
        if (this.mMediaDevices.size() <= 0 || this.mMediaDevices.contains(this.mPhoneDevice)) {
            return;
        }
        if (this.mPhoneDevice == null) {
            this.mPhoneDevice = new PhoneMediaDevice(this.mContext, this.mLocalBluetoothManager);
        }
        this.mMediaDevices.add(this.mPhoneDevice);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removePhoneMediaDeviceIfNecessary() {
        if (this.mMediaDevices.size() == 1 && this.mMediaDevices.contains(this.mPhoneDevice)) {
            this.mMediaDevices.clear();
        }
    }

    void dispatchDeviceListUpdate() {
        synchronized (this.mCallbacks) {
            Collections.sort(this.mMediaDevices, COMPARATOR);
            Iterator<DeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceListUpdate(new ArrayList(this.mMediaDevices));
            }
        }
    }

    public void stopScan() {
        this.mBluetoothMediaManager.unregisterCallback(this.mMediaDeviceCallback);
        this.mBluetoothMediaManager.stopScan();
    }

    public MediaDevice getMediaDeviceById(List<MediaDevice> list, String str) {
        for (MediaDevice mediaDevice : list) {
            if (mediaDevice.getId().equals(str)) {
                return mediaDevice;
            }
        }
        Log.i(TAG, "getMediaDeviceById() can't found device");
        return null;
    }

    public MediaDevice getCurrentConnectedDevice() {
        return this.mCurrentConnectedDevice;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public MediaDevice updateCurrentConnectedDevice() {
        for (MediaDevice mediaDevice : this.mMediaDevices) {
            if ((mediaDevice instanceof BluetoothMediaDevice) && isConnected(((BluetoothMediaDevice) mediaDevice).getCachedDevice())) {
                return mediaDevice;
            }
        }
        if (this.mMediaDevices.contains(this.mPhoneDevice)) {
            return this.mPhoneDevice;
        }
        return null;
    }

    private boolean isConnected(CachedBluetoothDevice cachedBluetoothDevice) {
        return cachedBluetoothDevice.isActiveDevice(2) || cachedBluetoothDevice.isActiveDevice(21);
    }

    class MediaDeviceCallback implements MediaManager.MediaDeviceCallback {
        MediaDeviceCallback() {
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onDeviceAdded(MediaDevice mediaDevice) {
            if (LocalMediaManager.this.mMediaDevices.contains(mediaDevice)) {
                return;
            }
            LocalMediaManager.this.mMediaDevices.add(mediaDevice);
            LocalMediaManager.this.addPhoneDeviceIfNecessary();
            LocalMediaManager.this.dispatchDeviceListUpdate();
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onDeviceListAdded(List<MediaDevice> list) {
            for (MediaDevice mediaDevice : list) {
                LocalMediaManager localMediaManager = LocalMediaManager.this;
                if (localMediaManager.getMediaDeviceById(localMediaManager.mMediaDevices, mediaDevice.getId()) == null) {
                    LocalMediaManager.this.mMediaDevices.add(mediaDevice);
                }
            }
            LocalMediaManager.this.addPhoneDeviceIfNecessary();
            LocalMediaManager localMediaManager2 = LocalMediaManager.this;
            localMediaManager2.mCurrentConnectedDevice = localMediaManager2.updateCurrentConnectedDevice();
            updatePhoneMediaDeviceSummary();
            LocalMediaManager.this.dispatchDeviceListUpdate();
        }

        private void updatePhoneMediaDeviceSummary() {
            if (LocalMediaManager.this.mPhoneDevice != null) {
                ((PhoneMediaDevice) LocalMediaManager.this.mPhoneDevice).updateSummary(LocalMediaManager.this.mCurrentConnectedDevice == LocalMediaManager.this.mPhoneDevice);
            }
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onDeviceRemoved(MediaDevice mediaDevice) {
            if (LocalMediaManager.this.mMediaDevices.contains(mediaDevice)) {
                LocalMediaManager.this.mMediaDevices.remove(mediaDevice);
                LocalMediaManager.this.removePhoneMediaDeviceIfNecessary();
                LocalMediaManager.this.dispatchDeviceListUpdate();
            }
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onDeviceListRemoved(List<MediaDevice> list) {
            LocalMediaManager.this.mMediaDevices.removeAll(list);
            LocalMediaManager.this.removePhoneMediaDeviceIfNecessary();
            LocalMediaManager.this.dispatchDeviceListUpdate();
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onConnectedDeviceChanged(String str) {
            LocalMediaManager localMediaManager = LocalMediaManager.this;
            MediaDevice mediaDeviceById = localMediaManager.getMediaDeviceById(localMediaManager.mMediaDevices, str);
            if (mediaDeviceById == LocalMediaManager.this.mCurrentConnectedDevice) {
                Log.d(LocalMediaManager.TAG, "onConnectedDeviceChanged() this device all ready connected!");
                return;
            }
            LocalMediaManager.this.mCurrentConnectedDevice = mediaDeviceById;
            updatePhoneMediaDeviceSummary();
            LocalMediaManager.this.dispatchDeviceListUpdate();
        }

        @Override // com.android.settingslib.media.MediaManager.MediaDeviceCallback
        public void onDeviceAttributesChanged() {
            LocalMediaManager.this.addPhoneDeviceIfNecessary();
            LocalMediaManager.this.removePhoneMediaDeviceIfNecessary();
            LocalMediaManager.this.dispatchDeviceListUpdate();
        }
    }
}
