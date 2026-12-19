package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkStats;
import android.net.wifi.WifiManager;
import android.os.INetworkManagementService;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class TrafficStatsHelper {
    private static final String TAG = "TrafficStatsHelper";
    private static final int TRAFFIC_STATS_COLUMN = 8;

    public static String readInStream(FileInputStream fileInputStream) {
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[1024];
            while (true) {
                int i = fileInputStream.read(bArr);
                if (i != -1) {
                    byteArrayOutputStream.write(bArr, 0, i);
                } else {
                    byteArrayOutputStream.close();
                    fileInputStream.close();
                    return byteArrayOutputStream.toString("utf-8");
                }
            }
        } catch (IOException unused) {
            return null;
        }
    }

    public static long getMobileRxBytes() {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "readInStream = " + inStream);
            j = readLong(inStream, StatusBarFeatureOption.isMtkGeminiSupport() ? "\nccmni0:" : "\nrmnet0:", 0);
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException" + e.getMessage(), e);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getMobileRxBytes is: " + j);
        return j;
    }

    public static long getMobileTxBytes() {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "readInStream = " + inStream);
            j = readLong(inStream, StatusBarFeatureOption.isMtkGeminiSupport() ? "\nccmni0:" : "\nrmnet0:", 8);
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException" + e.getMessage(), e);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getMobileTxBytes is: " + j);
        return j;
    }

    public static long getWifiRxBytes() {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            j = readLong(inStream, "wlan0:", 0);
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Exception: " + e.getMessage(), e);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getWifiRxBytes is: " + j);
        return j;
    }

    public static long getWifiTxBytes() {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            j = readLong(inStream, "wlan0:", 8);
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException: " + e.getMessage(), e);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getWifiTxBytes is: " + j);
        return j;
    }

    public static long getTotalBytes(Context context, boolean z, boolean z2) {
        String interfaceName;
        LinkProperties linkProperties;
        boolean zContains = SystemProperties.get("sys.usb.config").contains("rndis");
        WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
        if (wifiManager.getWifiApState() == 13 || wifiManager.getWifiApState() == 113) {
            zContains = true;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        Network[] allNetworks = connectivityManager.getAllNetworks();
        long otherDataTxBytes = 0;
        if (allNetworks == null) {
            return 0L;
        }
        String[] strArr = new String[allNetworks.length];
        Network activeNetwork = connectivityManager.getActiveNetwork();
        String interfaceName2 = (activeNetwork == null || (linkProperties = connectivityManager.getLinkProperties(activeNetwork)) == null) ? "" : linkProperties.getInterfaceName();
        for (int i = 0; i < allNetworks.length; i++) {
            LinkProperties linkProperties2 = connectivityManager.getLinkProperties(allNetworks[i]);
            strArr[i] = "";
            if (linkProperties2 != null && (interfaceName = linkProperties2.getInterfaceName()) != null) {
                strArr[i] = interfaceName;
            }
        }
        if (interfaceName2 != null) {
            for (int i2 = 0; i2 < strArr.length; i2++) {
                if (strArr[i2].contains("wlan") && interfaceName2.contains("wlan")) {
                    arrayList2.add(strArr[i2]);
                } else if ((strArr[i2].contains("rmnet") || strArr[i2].contains("ccmni")) && (interfaceName2.contains("rmnet") || interfaceName2.contains("ccmni"))) {
                    arrayList.add(strArr[i2]);
                } else if ((interfaceName2.contains("tun0") && strArr[i2].contains("tun0")) || ((interfaceName2.contains("tun4") && strArr[i2].contains("tun4")) || ((interfaceName2.contains("ppp0") && strArr[i2].contains("ppp0")) || ((interfaceName2.contains("eth0") && strArr[i2].contains("eth0")) || (interfaceName2.contains("bt-pan") && strArr[i2].contains("bt-pan")))))) {
                    arrayList3.add(strArr[i2]);
                }
            }
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, " getTotalBytes: activeIfaceName = " + interfaceName2 + " validMobileData" + arrayList + ", validWifiData = " + arrayList2 + ",validVpnData = " + arrayList3 + ",isUsbTethering = " + zContains);
        NetworkStats.Entry total = null;
        if (zContains) {
            try {
                total = INetworkManagementService.Stub.asInterface(ServiceManager.getService("network_management")).getNetworkStatsTethering(1).getTotal((NetworkStats.Entry) null);
            } catch (RemoteException unused) {
            } catch (IllegalStateException e) {
                LogUtil.normal(LogUtil.TAG, TAG, "invoke error!" + e);
            }
        }
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "received = " + z + ", readInStream = " + inStream);
            if (z) {
                if (arrayList2.size() > 0) {
                    for (int i3 = 0; i3 < arrayList2.size(); i3++) {
                        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "received_validWifiData.get(" + i3 + ") = " + ((String) arrayList2.get(i3)));
                        otherDataTxBytes += readLong(inStream, (String) arrayList2.get(i3), 0);
                    }
                }
                if (arrayList.size() > 0) {
                    int[] iArr = new int[arrayList.size()];
                    for (int i4 = 0; i4 < arrayList.size(); i4++) {
                        iArr[i4] = inStream.indexOf('\n' + ((String) arrayList.get(i4)) + ":");
                    }
                    for (int i5 = 0; i5 < iArr.length; i5++) {
                        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "received_startPosTemp[" + i5 + "] = " + iArr[i5]);
                        otherDataTxBytes += readLong(inStream, iArr[i5], 0);
                    }
                }
                if (arrayList3.size() > 0) {
                    otherDataTxBytes += getOtherDataRxBytes(arrayList3);
                }
                if (zContains && total != null) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "UsbTethering rxBytes: " + total.rxBytes);
                    otherDataTxBytes += total.rxBytes;
                }
            }
            if (!z2) {
                return otherDataTxBytes;
            }
            if (arrayList2.size() > 0) {
                for (int i6 = 0; i6 < arrayList2.size(); i6++) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "transmitted_validWifiData.get(" + i6 + ") = " + ((String) arrayList2.get(i6)));
                    otherDataTxBytes += readLong(inStream, (String) arrayList2.get(i6), 8);
                }
            }
            if (arrayList.size() > 0) {
                int[] iArr2 = new int[arrayList.size()];
                for (int i7 = 0; i7 < arrayList.size(); i7++) {
                    iArr2[i7] = inStream.indexOf('\n' + ((String) arrayList.get(i7)) + ":");
                }
                for (int i8 = 0; i8 < iArr2.length; i8++) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "transmitted_startPosTemp[" + i8 + "] = " + iArr2[i8]);
                    otherDataTxBytes += readLong(inStream, iArr2[i8], 8);
                }
            }
            if (arrayList3.size() > 0) {
                otherDataTxBytes += getOtherDataTxBytes(arrayList3);
            }
            if (!zContains || total == null) {
                return otherDataTxBytes;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "UsbTethering rxBytes: " + total.txBytes);
            return otherDataTxBytes + total.txBytes;
        } catch (FileNotFoundException e2) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException: " + e2.getMessage(), e2);
            return otherDataTxBytes;
        }
    }

    private static long getOtherDataRxBytes(ArrayList<String> arrayList) {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            if (arrayList.size() > 0) {
                long j2 = 0;
                for (int i = 0; i < arrayList.size(); i++) {
                    try {
                        j2 += readLong(inStream, arrayList.get(i), 0);
                    } catch (FileNotFoundException e) {
                        e = e;
                        j = j2;
                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException" + e.getMessage(), e);
                    }
                }
                j = j2;
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getOtherDataRxBytes:Bytes = " + j);
            return j;
        } catch (FileNotFoundException e2) {
            e = e2;
        }
        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException" + e.getMessage(), e);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getOtherDataRxBytes:Bytes = " + j);
        return j;
    }

    public static long getOtherDataTxBytes(ArrayList<String> arrayList) {
        long j = 0;
        try {
            String inStream = readInStream(new FileInputStream(new File("/proc/net/dev")));
            if (inStream == null) {
                return 0L;
            }
            for (int i = 0; i < arrayList.size(); i++) {
                j += readLong(inStream, arrayList.get(i), 8);
            }
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException" + e.getMessage(), e);
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getOtherDataTxBytes:Bytes = " + j);
        return j;
    }

    public static long getUidRxBytes(int i) {
        String inStream;
        try {
            File file = new File("/proc/uid_stat/" + String.valueOf(i) + "/tcp_rcv");
            if (!file.exists() || (inStream = readInStream(new FileInputStream(file))) == null) {
                return 0L;
            }
            return Long.parseLong(inStream.trim());
        } catch (FileNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "FileNotFoundException: " + e.getMessage(), e);
            return 0L;
        }
    }

    public static long getUidTxBytes(int i) {
        String inStream;
        try {
            File file = new File("/proc/uid_stat/" + String.valueOf(i) + "/tcp_snd");
            if (!file.exists() || (inStream = readInStream(new FileInputStream(file))) == null) {
                return 0L;
            }
            return Long.parseLong(inStream.trim());
        } catch (FileNotFoundException e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "FileNotFoundException: " + e.getMessage());
            return 0L;
        }
    }

    private static long readLong(String str, String str2, int i) {
        return readLong(str, str.indexOf(str2), i);
    }

    private static long readLong(String str, int i, int i2) {
        if (i != -1) {
            Matcher matcher = Pattern.compile(" \\d+").matcher(str.substring(i));
            int i3 = 0;
            while (matcher.find()) {
                if (i3 == i2) {
                    return Long.parseLong(matcher.group().trim());
                }
                i3++;
            }
        }
        return 0L;
    }
}
