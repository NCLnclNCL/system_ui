package com.color.compat.net;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.net.WebAddressWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class WebAddressNative {
    private static final String TAG = "WebAddressNative";
    private WebAddressWrapper mWebAddressWrapper;

    private WebAddressNative() {
    }

    @RequiresApi(api = 29)
    public WebAddressNative(String str) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                this.mWebAddressWrapper = new WebAddressWrapper(str);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public String toString() {
        return this.mWebAddressWrapper.toString();
    }

    @RequiresApi(api = 29)
    public String getScheme() {
        return this.mWebAddressWrapper.getScheme();
    }

    @RequiresApi(api = 29)
    public String getHost() {
        return this.mWebAddressWrapper.getHost();
    }

    @RequiresApi(api = 29)
    public void setPath(String str) {
        this.mWebAddressWrapper.setPath(str);
    }

    @RequiresApi(api = 29)
    public String getPath() {
        return this.mWebAddressWrapper.getPath();
    }
}
