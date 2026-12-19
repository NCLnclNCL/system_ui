package com.color.compat.net.wifi;

import android.net.wifi.WifiConfiguration;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.wifi.WifiConfigurationWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class WifiConfigurationNative {
    private static final String TAG = "WifiConfigurationNative";

    private WifiConfigurationNative() {
    }

    @RequiresApi(api = 23)
    public static int getApChannel(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getApChannel(wifiConfiguration);
            }
            if (VersionUtils.isM()) {
                return wifiConfiguration.apChannel;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 23)
    public static void setApChannel(WifiConfiguration wifiConfiguration, int i) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setApChannel(wifiConfiguration, i);
            } else {
                if (VersionUtils.isM()) {
                    wifiConfiguration.apChannel = i;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 23)
    public static int getApBand(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getApBand(wifiConfiguration);
            }
            if (VersionUtils.isM()) {
                return wifiConfiguration.apBand;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 23)
    public static void setApBand(WifiConfiguration wifiConfiguration, int i) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setApBand(wifiConfiguration, i);
            } else {
                if (VersionUtils.isM()) {
                    wifiConfiguration.apBand = i;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setWapiPsk(WifiConfiguration wifiConfiguration, String str) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setWapiPsk(wifiConfiguration, str);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setWapiPskType(WifiConfiguration wifiConfiguration, int i) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setWapiPskType(wifiConfiguration, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setWapiCertSel(WifiConfiguration wifiConfiguration, String str) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setWapiCertSel(wifiConfiguration, str);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setWapiCertSelMode(WifiConfiguration wifiConfiguration, int i) {
        try {
            if (VersionUtils.isQ()) {
                WifiConfigurationWrapper.setWapiCertSelMode(wifiConfiguration, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static String getWapiPsk(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getWapiPsk(wifiConfiguration);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }

    @RequiresApi(api = 29)
    public static int getWapiPskType(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getWapiPskType(wifiConfiguration);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static String getWapiCertSel(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getWapiCertSel(wifiConfiguration);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }

    @RequiresApi(api = 29)
    public static int getWapiCertSelMode(WifiConfiguration wifiConfiguration) {
        try {
            if (VersionUtils.isQ()) {
                return WifiConfigurationWrapper.getWapiCertSelMode(wifiConfiguration);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    public static class KeyMgmtNative {
        private KeyMgmtNative() {
        }

        @RequiresApi(api = 29)
        public static int getWapiPSK() {
            try {
                if (VersionUtils.isQ()) {
                    return WifiConfigurationWrapper.KeyMgmtWrapper.getWapiPSK();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(WifiConfigurationNative.TAG, th.toString());
                return -1;
            }
        }

        @RequiresApi(api = 29)
        public static int getWapiCERT() {
            try {
                if (VersionUtils.isQ()) {
                    return WifiConfigurationWrapper.KeyMgmtWrapper.getWapiCERT();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(WifiConfigurationNative.TAG, th.toString());
                return -1;
            }
        }
    }
}
