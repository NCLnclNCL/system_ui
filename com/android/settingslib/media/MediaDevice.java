package com.android.settingslib.media;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaDevice implements Comparable<MediaDevice> {
    private static final String TAG = "MediaDevice";
    private int mConnectedRecord;
    protected Context mContext;
    protected int mType;

    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaDeviceType {
        public static final int TYPE_BLUETOOTH_DEVICE = 3;
        public static final int TYPE_CAST_DEVICE = 2;
        public static final int TYPE_PHONE_DEVICE = 1;
    }

    public abstract boolean connect();

    public abstract void disconnect();

    public abstract Drawable getIcon();

    public abstract String getId();

    public abstract String getName();

    public abstract String getSummary();

    protected boolean isCarKitDevice() {
        return false;
    }

    public abstract boolean isConnected();

    MediaDevice(Context context, int i) {
        this.mType = i;
        this.mContext = context;
    }

    void initDeviceRecord() {
        ConnectionRecordManager.getInstance().fetchLastSelectedDevice(this.mContext);
        this.mConnectedRecord = ConnectionRecordManager.getInstance().fetchConnectionRecord(this.mContext, getId());
    }

    void setConnectedRecord() {
        this.mConnectedRecord++;
        ConnectionRecordManager.getInstance().setConnectionRecord(this.mContext, getId(), this.mConnectedRecord);
    }

    @Override // java.lang.Comparable
    public int compareTo(MediaDevice mediaDevice) {
        if (isConnected() ^ mediaDevice.isConnected()) {
            return isConnected() ? -1 : 1;
        }
        if (this.mType == 1) {
            return -1;
        }
        if (mediaDevice.mType == 1) {
            return 1;
        }
        if (isCarKitDevice()) {
            return -1;
        }
        if (mediaDevice.isCarKitDevice()) {
            return 1;
        }
        String lastSelectedDevice = ConnectionRecordManager.getInstance().getLastSelectedDevice();
        if (TextUtils.equals(lastSelectedDevice, getId())) {
            return -1;
        }
        if (TextUtils.equals(lastSelectedDevice, mediaDevice.getId())) {
            return 1;
        }
        int i = this.mConnectedRecord;
        int i2 = mediaDevice.mConnectedRecord;
        if (i != i2 && (i2 > 0 || i > 0)) {
            return mediaDevice.mConnectedRecord - this.mConnectedRecord;
        }
        int i3 = this.mType;
        int i4 = mediaDevice.mType;
        return i3 == i4 ? getName().compareToIgnoreCase(mediaDevice.getName()) : i3 - i4;
    }

    public boolean equals(Object obj) {
        if (obj instanceof MediaDevice) {
            return ((MediaDevice) obj).getId().equals(getId());
        }
        return false;
    }
}
