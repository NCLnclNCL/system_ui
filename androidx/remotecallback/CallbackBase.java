package androidx.remotecallback;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.RestrictTo;

/* JADX INFO: loaded from: classes.dex */
@RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
public interface CallbackBase<T> {
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    RemoteCallback toRemoteCallback(Class<T> cls, Context context, String str, Bundle bundle, String str2);
}
