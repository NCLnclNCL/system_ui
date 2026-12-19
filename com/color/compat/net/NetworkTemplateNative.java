package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.NetworkTemplateWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkTemplateNative {
    private static final String TAG = "NetworkTemplateNative";
    NetworkTemplateWrapper mNetworkTemplateWrapper;

    @RequiresApi(api = 29)
    public NetworkTemplateNative(NetworkTemplateWrapper networkTemplateWrapper) {
        this.mNetworkTemplateWrapper = networkTemplateWrapper;
    }

    @RequiresApi(api = 29)
    public static NetworkTemplateNative buildTemplateMobileAll(String str) {
        try {
            if (VersionUtils.isQ()) {
                return new NetworkTemplateNative(NetworkTemplateWrapper.buildTemplateMobileAll(str));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
