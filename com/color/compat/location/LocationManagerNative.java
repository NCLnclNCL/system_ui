package com.color.compat.location;

import android.location.LocationManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.location.LocationManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class LocationManagerNative {
    private static final String TAG = "LocationManagerNative";

    private LocationManagerNative() {
    }

    @RequiresApi(api = 29)
    public static void getLocAppsOp(LocationManager locationManager, int i, LocAppsOpNative locAppsOpNative) {
        try {
            if (!VersionUtils.isQ()) {
                throw new UnSupportedApiVersionException();
            }
            if (locationManager == null) {
                return;
            }
            LocationManagerWrapper.getLocAppsOp(locationManager, i, locAppsOpNative.getLocAppsOpWrapper());
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setLocAppsOp(LocationManager locationManager, int i, LocAppsOpNative locAppsOpNative) {
        if (locationManager == null) {
            return;
        }
        LocationManagerWrapper.setLocAppsOp(locationManager, i, locAppsOpNative.getLocAppsOpWrapper());
    }

    @RequiresApi(api = 29)
    public static List<String> getInUsePackagesList(LocationManager locationManager) {
        if (locationManager == null) {
            Log.e(TAG, "locationManager must be not null");
            return null;
        }
        try {
            if (VersionUtils.isQ()) {
                return LocationManagerWrapper.getInUsePackagesList(locationManager);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
