package com.color.compat.telephony;

import android.os.Looper;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.PhoneStateListenerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneStateListenerNative extends PhoneStateListenerWrapper {

    @RequiresApi(api = 29)
    public static int LISTEN_SRVCC_STATE_CHANGED = 16384;
    private static final String TAG = "PhoneStateListenerNative";

    @RequiresApi(api = 29)
    public PhoneStateListenerNative(Looper looper) {
        super(looper);
    }

    @RequiresApi(api = 29)
    public void onSrvccStateChanged(int i) {
        super.onSrvccStateChanged(i);
    }

    @RequiresApi(api = 29)
    public void onCallStateChanged(int i, String str) {
        super.onCallStateChanged(i, str);
    }

    @RequiresApi(api = 29)
    public int getSubId() {
        return super.getSubId();
    }

    @RequiresApi(api = 29)
    public void setSubId(int i) {
        super.setSubId(i);
    }
}
