package com.color.compat.os;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.IHwBinderWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class IHwBinderNative {
    private static final String TAG = "IHwBinderNative";
    private IHwBinderWrapper mIHwBinderWrapper;

    @RequiresApi(api = 29)
    public IHwBinderNative(Object obj) {
        this.mIHwBinderWrapper = null;
        try {
            if (VersionUtils.isQ()) {
                this.mIHwBinderWrapper = new IHwBinderWrapper(obj);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            Log.d(TAG, "IHwBinderNative: " + th.toString());
        }
    }

    @RequiresApi(api = 29)
    public void linkToDeath(DeathRecipientNative deathRecipientNative, long j) {
        try {
            if (!VersionUtils.isQ()) {
                throw new UnSupportedApiVersionException("Not supported before Q");
            }
            this.mIHwBinderWrapper.linkToDeath(deathRecipientNative.mDeathRecipientWrapper, j);
        } catch (Throwable th) {
            Log.d(TAG, "IHwBinderNative: " + th.toString());
        }
    }

    public static abstract class DeathRecipientNative {
        private final IHwBinderWrapper.DeathRecipientWrapper mDeathRecipientWrapper = new IHwBinderWrapper.DeathRecipientWrapper() { // from class: com.color.compat.os.IHwBinderNative.DeathRecipientNative.1
            public void serviceDied(long j) {
                DeathRecipientNative.this.serviceDied(j);
            }
        };

        public abstract void serviceDied(long j);
    }
}
