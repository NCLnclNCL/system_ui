package com.heytap.instant.upgrade.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.TextUtils;
import android.util.Log;
import com.heytap.instant.upgrade.util.http.UpgradeResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Arrays;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/* JADX INFO: loaded from: classes.dex */
public class NetUtil {
    private static final String CHINAMOBILE_CMWAP = "cmwap";
    private static final String CHINAUNICOM3GNET = "3gwap";
    private static final String CHINAUNICOMWAP = "uniwap";
    private static TrustManager sSafeTrustManager;

    public static HttpURLConnection createUrlConnecttion(String str) {
        URL url = new URL(str);
        if (!Constants.DEBUG) {
            try {
                SSLContext sSLContext = SSLContext.getInstance("TLS");
                if (sSafeTrustManager == null) {
                    synchronized (NetUtil.class) {
                        if (sSafeTrustManager == null) {
                            sSafeTrustManager = new CustomTrustManager(systemDefaultTrustManager());
                        }
                    }
                }
                sSLContext.init(null, new TrustManager[]{sSafeTrustManager}, null);
                HttpsURLConnection.setDefaultSSLSocketFactory(sSLContext.getSocketFactory());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
        httpURLConnection.setConnectTimeout(30000);
        httpURLConnection.setReadTimeout(30000);
        return httpURLConnection;
    }

    public static byte[] getByteByStream(InputStream inputStream) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[1024];
        int i = 0;
        while (i != -1) {
            try {
                i = inputStream.read(bArr);
            } catch (IOException e) {
                e.printStackTrace();
                i = -1;
            }
            if (i != -1) {
                byteArrayOutputStream.write(bArr, 0, i);
            }
        }
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }
        return byteArrayOutputStream.toByteArray();
    }

    public static UpgradeResponse httpGet(String str, String str2, String str3, String str4) throws ProtocolException {
        if (str2 != null && !str2.equals("")) {
            str2 = str2.replace(" ", "");
            str = str + "?" + str2;
        }
        HttpURLConnection httpURLConnectionCreateUrlConnecttion = createUrlConnecttion(str);
        String str5 = "" + System.currentTimeMillis();
        String str6 = "a8a14c2671fc940ff8b7217af4d716ed6f6a914d2440f5aa" + str5 + Constants.API_INNER_UPGRADE + str2;
        String md5 = Util.getMD5((str6 + str6.length()).getBytes());
        httpURLConnectionCreateUrlConnecttion.setRequestProperty("oak", Constants.API_OAK);
        httpURLConnectionCreateUrlConnecttion.setRequestProperty("t", str5);
        httpURLConnectionCreateUrlConnecttion.setRequestProperty("ch", Constants.API_CHANNEL);
        httpURLConnectionCreateUrlConnecttion.setRequestProperty("sign", md5);
        if (!TextUtils.isEmpty(str4)) {
            httpURLConnectionCreateUrlConnecttion.setRequestProperty("openId", str4);
        } else if (!TextUtils.isEmpty(str3)) {
            httpURLConnectionCreateUrlConnecttion.setRequestProperty("id", str3);
        }
        httpURLConnectionCreateUrlConnecttion.setRequestMethod("GET");
        httpURLConnectionCreateUrlConnecttion.setDoInput(true);
        LogUtil.debugMsg("url:" + str);
        LogUtil.debugMsg("oak:a8a14c2671fc940f");
        LogUtil.debugMsg("t:" + str5);
        LogUtil.debugMsg("ch:2401");
        LogUtil.debugMsg("sign:" + md5);
        try {
            try {
                httpURLConnectionCreateUrlConnecttion.connect();
                LogUtil.debugMsg("getResponseCode:" + httpURLConnectionCreateUrlConnecttion.getResponseCode());
                String str7 = new String(getByteByStream(httpURLConnectionCreateUrlConnecttion.getInputStream()), "utf-8");
                UpgradeResponse upgradeResponse = new UpgradeResponse();
                upgradeResponse.statusCode = httpURLConnectionCreateUrlConnecttion.getResponseCode();
                upgradeResponse.content = str7;
                if (httpURLConnectionCreateUrlConnecttion != null) {
                    try {
                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                        httpURLConnectionCreateUrlConnecttion.disconnect();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                LogUtil.debugMsg("get statusCode=" + upgradeResponse.statusCode);
                LogUtil.debugMsg("get response=" + upgradeResponse.content);
                return upgradeResponse;
            } catch (IOException e2) {
                e2.printStackTrace();
                throw e2;
            }
        } catch (Throwable th) {
            if (httpURLConnectionCreateUrlConnecttion != null) {
                try {
                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                    httpURLConnectionCreateUrlConnecttion.disconnect();
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }
            throw th;
        }
    }

    public static boolean isChinaMobileWap(Context context) {
        if (context != null) {
            try {
                NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isAvailable() && 1 != activeNetworkInfo.getType() && CHINAMOBILE_CMWAP.equals(activeNetworkInfo.getExtraInfo());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public static boolean isMobileNotChinaUniocomWap(Context context) {
        if (context != null) {
            NetworkInfo activeNetworkInfo = null;
            try {
                activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (activeNetworkInfo != null && activeNetworkInfo.isAvailable() && 1 != activeNetworkInfo.getType() && !CHINAUNICOMWAP.equals(activeNetworkInfo.getExtraInfo()) && !CHINAUNICOM3GNET.equals(activeNetworkInfo.getExtraInfo())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isNetworkAvailable(Context context) {
        NetworkInfo activeNetworkInfo;
        if (context == null) {
            Log.w(Constants.TAG, "context is null");
            return false;
        }
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        return connectivityManager != null && (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) != null && activeNetworkInfo.isConnectedOrConnecting() && activeNetworkInfo.isAvailable();
    }

    private static X509TrustManager systemDefaultTrustManager() {
        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init((KeyStore) null);
            TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
            if (trustManagers.length == 1 && (trustManagers[0] instanceof X509TrustManager)) {
                return (X509TrustManager) trustManagers[0];
            }
            throw new IllegalStateException("Unexpected default trust managers:" + Arrays.toString(trustManagers));
        } catch (GeneralSecurityException unused) {
            throw new AssertionError();
        }
    }
}
