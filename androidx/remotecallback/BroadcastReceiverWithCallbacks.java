package androidx.remotecallback;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.RestrictTo;
import androidx.remotecallback.CallbackReceiver;

/* JADX INFO: loaded from: classes.dex */
public abstract class BroadcastReceiverWithCallbacks<T extends CallbackReceiver> extends BroadcastReceiver implements CallbackReceiver<T>, CallbackBase<T> {
    public static final String ACTION_BROADCAST_CALLBACK = "androidx.remotecallback.action.BROADCAST_CALLBACK";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (ACTION_BROADCAST_CALLBACK.equals(intent.getAction())) {
            CallbackHandlerRegistry.sInstance.invokeCallback(context, this, intent);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.remotecallback.CallbackReceiver
    public T createRemoteCallback(Context context) {
        return (T) CallbackHandlerRegistry.sInstance.getAndResetStub(getClass(), context, null);
    }

    @Override // androidx.remotecallback.CallbackBase
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public RemoteCallback toRemoteCallback(Class<T> cls, Context context, String str, Bundle bundle, String str2) {
        Intent intent = new Intent(ACTION_BROADCAST_CALLBACK);
        intent.setComponent(new ComponentName(context.getPackageName(), cls.getName()));
        bundle.putString(RemoteCallback.EXTRA_METHOD, str2);
        intent.putExtras(bundle);
        return new RemoteCallback(context, 0, intent, cls.getName(), bundle);
    }
}
