package com.color.compat.deepthinker;

import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.DeepSleepCluster;

/* JADX INFO: loaded from: classes2.dex */
public class DeepSleepClusterNative {
    private DeepSleepClusterNative() {
    }

    @RequiresApi(api = 29)
    public static DeepSleepCluster clone(DeepSleepCluster deepSleepCluster) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return (DeepSleepCluster) DeepSleepCluster.class.getMethod("clone", new Class[0]).invoke(deepSleepCluster, new Object[0]);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }
}
