package com.color.compat.os.storage;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.storage.VolumeInfoWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeInfoNative {

    @RequiresApi(api = 29)
    public static int STATE_MOUNTED = 2;
    private static final String TAG = "VolumeInfoNative";
    private VolumeInfoWrapper mVolumeInfoWrapper;

    private VolumeInfoNative() {
    }

    @RequiresApi(api = 29)
    public VolumeInfoNative(VolumeInfoWrapper volumeInfoWrapper) {
        this.mVolumeInfoWrapper = volumeInfoWrapper;
    }

    @RequiresApi(api = 29)
    public String getId() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.getId();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public File getPath() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.getPath();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getStringPath() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.getStringPath();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getFsType() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.getFsType();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public String getFsUuid() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.getFsUuid();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public boolean isSd() {
        try {
            if (VersionUtils.isQ()) {
                return this.mVolumeInfoWrapper.isSd();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return false;
        }
    }
}
