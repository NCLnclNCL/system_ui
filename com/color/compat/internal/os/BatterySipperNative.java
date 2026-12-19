package com.color.compat.internal.os;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.android.internal.os.BatterySipper;
import com.color.inner.internal.os.BatterySipperWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BatterySipperNative {
    private static final double DEFAULT_VALUE = 0.0d;
    private static final String TAG = "BatterySipperNative";
    private BatterySipper mBatterySipper;
    private BatterySipperWrapper mBatterySipperWrapper;

    BatterySipperNative(BatterySipperWrapper batterySipperWrapper) {
        try {
            if (VersionUtils.isQ()) {
                this.mBatterySipperWrapper = batterySipperWrapper;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    BatterySipperNative(BatterySipper batterySipper) {
        try {
            if (VersionUtils.isO()) {
                this.mBatterySipper = batterySipper;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 26)
    public double sumPower() {
        try {
            if (VersionUtils.isQ()) {
                return this.mBatterySipperWrapper.sumPower();
            }
            if (VersionUtils.isO()) {
                return this.mBatterySipper.sumPower();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return DEFAULT_VALUE;
        }
    }

    @RequiresApi(api = 29)
    public String getPkgName() {
        try {
            if (VersionUtils.isQ()) {
                return this.mBatterySipperWrapper.getPkgName();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public double getScreenPowerMah() {
        try {
            if (VersionUtils.isQ()) {
                return this.mBatterySipperWrapper.getScreenPowerMah();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return DEFAULT_VALUE;
        }
    }

    @RequiresApi(api = 29)
    public double getTotalSmearedPowerMah() {
        try {
            if (VersionUtils.isQ()) {
                return this.mBatterySipperWrapper.getTotalSmearedPowerMah();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return DEFAULT_VALUE;
        }
    }

    @RequiresApi(api = 26)
    public int getUid() {
        try {
            if (VersionUtils.isQ()) {
                return this.mBatterySipperWrapper.getUid();
            }
            if (VersionUtils.isO()) {
                return this.mBatterySipper.getUid();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }
}
