package androidx.slice;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.annotation.WorkerThread;
import java.util.Collection;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public abstract class SliceViewManager {

    public interface SliceCallback {
        void onSliceUpdated(@NonNull Slice slice);
    }

    @Nullable
    public abstract Slice bindSlice(@NonNull Intent intent);

    @Nullable
    public abstract Slice bindSlice(@NonNull Uri uri);

    @NonNull
    @WorkerThread
    public abstract Collection<Uri> getSliceDescendants(@NonNull Uri uri);

    @Nullable
    public abstract Uri mapIntentToUri(@NonNull Intent intent);

    public abstract void pinSlice(@NonNull Uri uri);

    public abstract void registerSliceCallback(@NonNull Uri uri, @NonNull SliceCallback sliceCallback);

    public abstract void registerSliceCallback(@NonNull Uri uri, @NonNull Executor executor, @NonNull SliceCallback sliceCallback);

    public abstract void unpinSlice(@NonNull Uri uri);

    public abstract void unregisterSliceCallback(@NonNull Uri uri, @NonNull SliceCallback sliceCallback);

    @NonNull
    public static SliceViewManager getInstance(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= 28) {
            return new SliceViewManagerWrapper(context);
        }
        return new SliceViewManagerCompat(context);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    SliceViewManager() {
    }
}
