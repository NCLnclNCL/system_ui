package com.color.compat.telephony;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.telephony.MccTableWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class MccTableNative {
    private static final String TAG = "MccTableNative";

    private MccTableNative() {
    }

    @RequiresApi(api = 29)
    public static String countryCodeForMcc(int i) {
        try {
            if (VersionUtils.isQ()) {
                return MccTableWrapper.countryCodeForMcc(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }

    @RequiresApi(api = 29)
    public static String defaultLanguageForMcc(int i) {
        try {
            return MccTableWrapper.defaultLanguageForMcc(i);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }
}
