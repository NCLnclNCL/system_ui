package com.color.compat.hypnus;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.oppo.hypnus.HypnusManager;

/* JADX INFO: loaded from: classes2.dex */
public class HypnusManagerNative {
    private static final String TAG = "HypnusManagerNative";
    private HypnusManager mHypnusManager;

    @RequiresApi(api = 28)
    public HypnusManagerNative() {
        try {
            if (VersionUtils.isP()) {
                this.mHypnusManager = HypnusManager.getHypnusManager();
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 28)
    public String hypnusGetBenchModeState() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isP()) {
                return (String) this.mHypnusManager.getClass().getMethod("hypnusGetBenchModeState", new Class[0]).invoke(this.mHypnusManager, new Object[0]);
            }
            throw new UnSupportedApiVersionException("should not be invoked before P");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
