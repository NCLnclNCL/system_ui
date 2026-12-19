package androidx.remotecallback;

import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.RestrictTo;
import androidx.remotecallback.CallbackReceiver;

/* JADX INFO: loaded from: classes.dex */
public class AppWidgetProviderWithCallbacks<T extends CallbackReceiver> extends AppWidgetProvider implements CallbackReceiver<T>, CallbackBase<T> {
    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (BroadcastReceiverWithCallbacks.ACTION_BROADCAST_CALLBACK.equals(intent.getAction())) {
            CallbackHandlerRegistry.sInstance.invokeCallback(context, this, intent);
        } else {
            super.onReceive(context, intent);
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
        Intent intent = new Intent(BroadcastReceiverWithCallbacks.ACTION_BROADCAST_CALLBACK);
        intent.setComponent(new ComponentName(context.getPackageName(), cls.getName()));
        bundle.putString(RemoteCallback.EXTRA_METHOD, str2);
        intent.putExtras(bundle);
        return new RemoteCallback(context, 0, intent, cls.getName(), bundle);
    }
}
