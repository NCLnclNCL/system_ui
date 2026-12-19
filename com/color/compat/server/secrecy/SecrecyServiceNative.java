package com.color.compat.server.secrecy;

import android.os.IBinder;
import androidx.annotation.RequiresApi;
import com.color.compat.os.ServiceManagerNative;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class SecrecyServiceNative {
    private static final String SECRECY_SERVICE = "secrecy";
    private static final String TAG = "SecrecyServiceNative";
    private static Object mSecrecyService;

    @RequiresApi(api = 29)
    public SecrecyServiceNative() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                IBinder iBinderCheckService = ServiceManagerNative.checkService(SECRECY_SERVICE);
                if (iBinderCheckService != null) {
                    mSecrecyService = Class.forName("android.secrecy.ISecrecyService$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinderCheckService);
                    return;
                }
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public boolean isSecrecySupport() throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ((Boolean) mSecrecyService.getClass().getDeclaredMethod("isSecrecySupport", new Class[0]).invoke(mSecrecyService, new Object[0])).booleanValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public boolean getSecrecyState(int i) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return ((Boolean) mSecrecyService.getClass().getDeclaredMethod("getSecrecyState", Integer.TYPE).invoke(mSecrecyService, Integer.valueOf(i))).booleanValue();
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
