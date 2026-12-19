package org.codeaurora.internal;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.ServiceManager;

/* JADX INFO: loaded from: classes3.dex */
public class ServiceUtil {
    public static boolean unbindService(ServiceConnection serviceConnection) {
        return true;
    }

    private ServiceUtil() {
    }

    public static boolean bindService(Context context, ServiceConnection serviceConnection) {
        IBinder service = ServiceManager.getService("extphone");
        boolean z = service != null;
        if (z) {
            serviceConnection.onServiceConnected(new ComponentName("com.qualcomm.qti.internal.telephony", "com.qualcomm.qti.internal.telephonycom.qualcomm.qti.internal.telephony.ExtTelephonyServiceImpl"), service);
        }
        return z;
    }
}
