package androidx.remotecallback;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public interface CallbackReceiver<T> {
    T createRemoteCallback(Context context);
}
