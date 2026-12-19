package com.android.settingslib.media;

import android.app.Notification;
import android.content.Context;
import android.util.Log;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaManager {
    private static final String TAG = "MediaManager";
    protected Context mContext;
    protected Notification mNotification;
    protected final Collection<MediaDeviceCallback> mCallbacks = new ArrayList();
    protected final List<MediaDevice> mMediaDevices = new ArrayList();

    public interface MediaDeviceCallback {
        void onConnectedDeviceChanged(String str);

        void onDeviceAdded(MediaDevice mediaDevice);

        void onDeviceAttributesChanged();

        void onDeviceListAdded(List<MediaDevice> list);

        void onDeviceListRemoved(List<MediaDevice> list);

        void onDeviceRemoved(MediaDevice mediaDevice);
    }

    public abstract void startScan();

    public abstract void stopScan();

    MediaManager(Context context, Notification notification) {
        this.mContext = context;
        this.mNotification = notification;
    }

    protected void registerCallback(MediaDeviceCallback mediaDeviceCallback) {
        synchronized (this.mCallbacks) {
            if (!this.mCallbacks.contains(mediaDeviceCallback)) {
                this.mCallbacks.add(mediaDeviceCallback);
            }
        }
    }

    protected void unregisterCallback(MediaDeviceCallback mediaDeviceCallback) {
        synchronized (this.mCallbacks) {
            if (this.mCallbacks.contains(mediaDeviceCallback)) {
                this.mCallbacks.remove(mediaDeviceCallback);
            }
        }
    }

    protected MediaDevice findMediaDevice(String str) {
        for (MediaDevice mediaDevice : this.mMediaDevices) {
            if (mediaDevice.getId().equals(str)) {
                return mediaDevice;
            }
        }
        Log.e(TAG, "findMediaDevice() can't found device");
        return null;
    }

    protected void dispatchDeviceAdded(MediaDevice mediaDevice) {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceAdded(mediaDevice);
            }
        }
    }

    protected void dispatchDeviceRemoved(MediaDevice mediaDevice) {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceRemoved(mediaDevice);
            }
        }
    }

    protected void dispatchDeviceListAdded() {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceListAdded(new ArrayList(this.mMediaDevices));
            }
        }
    }

    protected void dispatchDeviceListRemoved(List<MediaDevice> list) {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceListRemoved(list);
            }
        }
    }

    protected void dispatchConnectedDeviceChanged(String str) {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onConnectedDeviceChanged(str);
            }
        }
    }

    protected void dispatchDataChanged() {
        synchronized (this.mCallbacks) {
            Iterator<MediaDeviceCallback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceAttributesChanged();
            }
        }
    }
}
