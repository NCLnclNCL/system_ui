package androidx.slice;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.os.Bundle;
import androidx.annotation.RestrictTo;
import androidx.remotecallback.CallbackBase;
import androidx.remotecallback.CallbackHandlerRegistry;
import androidx.remotecallback.CallbackReceiver;
import androidx.remotecallback.ProviderRelayReceiver;
import androidx.remotecallback.RemoteCallback;
import androidx.slice.SliceProviderWithCallbacks;

/* JADX INFO: loaded from: classes.dex */
public abstract class SliceProviderWithCallbacks<T extends SliceProviderWithCallbacks> extends SliceProvider implements CallbackReceiver<T>, CallbackBase<T> {
    String mAuthority;

    @Override // android.content.ContentProvider
    public void attachInfo(Context context, ProviderInfo providerInfo) {
        super.attachInfo(context, providerInfo);
        this.mAuthority = providerInfo.authority;
    }

    @Override // androidx.slice.SliceProvider, android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if (ProviderRelayReceiver.METHOD_PROVIDER_CALLBACK.equals(str)) {
            CallbackHandlerRegistry.sInstance.invokeCallback(getContext(), this, bundle);
            return null;
        }
        return super.call(str, str2, bundle);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.remotecallback.CallbackReceiver
    public T createRemoteCallback(Context context) {
        return (T) CallbackHandlerRegistry.sInstance.getAndResetStub(getClass(), context, this.mAuthority);
    }

    @Override // androidx.remotecallback.CallbackBase
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public RemoteCallback toRemoteCallback(Class<T> cls, Context context, String str, Bundle bundle, String str2) {
        if (str == null) {
            throw new IllegalStateException("ContentProvider must be attached before creating callbacks");
        }
        Intent intent = new Intent(ProviderRelayReceiver.ACTION_PROVIDER_RELAY);
        intent.setComponent(new ComponentName(context.getPackageName(), ProviderRelayReceiver.class.getName()));
        bundle.putString(RemoteCallback.EXTRA_METHOD, str2);
        bundle.putString(ProviderRelayReceiver.EXTRA_AUTHORITY, str);
        intent.putExtras(bundle);
        return new RemoteCallback(context, 1, intent, cls.getName(), bundle);
    }
}
