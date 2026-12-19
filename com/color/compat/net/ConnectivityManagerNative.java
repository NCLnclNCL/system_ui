package com.color.compat.net;

import android.net.ConnectivityManager;
import android.os.Handler;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.ConnectivityManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ConnectivityManagerNative {
    private static final String TAG = "ConnManagerNative";

    public interface OnStartTetheringCallbackNative {
        @RequiresApi(api = 24)
        void onTetheringFailed();

        @RequiresApi(api = 24)
        void onTetheringStarted();
    }

    private ConnectivityManagerNative() {
    }

    @RequiresApi(api = 24)
    public static void stopTethering(ConnectivityManager connectivityManager, int i) {
        try {
            if (VersionUtils.isQ()) {
                ConnectivityManagerWrapper.stopTethering(connectivityManager, i);
            } else {
                if (VersionUtils.isN()) {
                    connectivityManager.stopTethering(i);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 24)
    public static void startTethering(ConnectivityManager connectivityManager, int i, boolean z, final OnStartTetheringCallbackNative onStartTetheringCallbackNative, Handler handler) {
        try {
            if (VersionUtils.isQ()) {
                ConnectivityManagerWrapper.startTethering(connectivityManager, i, z, onStartTetheringCallbackNative != null ? new ConnectivityManagerWrapper.OnStartTetheringCallbackWrapper() { // from class: com.color.compat.net.ConnectivityManagerNative.1
                    public void onTetheringStarted() {
                        onStartTetheringCallbackNative.onTetheringStarted();
                    }

                    public void onTetheringFailed() {
                        onStartTetheringCallbackNative.onTetheringFailed();
                    }
                } : null, handler);
            } else {
                if (VersionUtils.isN()) {
                    connectivityManager.startTethering(i, z, onStartTetheringCallbackNative != null ? new ConnectivityManager.OnStartTetheringCallback() { // from class: com.color.compat.net.ConnectivityManagerNative.2
                        public void onTetheringStarted() {
                            onStartTetheringCallbackNative.onTetheringStarted();
                        }

                        public void onTetheringFailed() {
                            onStartTetheringCallbackNative.onTetheringFailed();
                        }
                    } : null, handler);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setVpnPackageAuthorization(String str, int i, boolean z) {
        try {
            if (VersionUtils.isQ()) {
                ConnectivityManagerWrapper.setVpnPackageAuthorization(str, i, z);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static List<String> readArpFile(ConnectivityManager connectivityManager) {
        try {
            if (VersionUtils.isQ()) {
                return ConnectivityManagerWrapper.readArpFile(connectivityManager);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
