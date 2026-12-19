package androidx.slice;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public abstract class SliceManager {
    public abstract int checkSlicePermission(@NonNull Uri uri, int i, int i2);

    @NonNull
    public abstract List<Uri> getPinnedSlices();

    @NonNull
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public abstract Set<SliceSpec> getPinnedSpecs(@NonNull Uri uri);

    public abstract void grantSlicePermission(@NonNull String str, @NonNull Uri uri);

    public abstract void revokeSlicePermission(@NonNull String str, @NonNull Uri uri);

    @NonNull
    public static SliceManager getInstance(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= 28) {
            return new SliceManagerWrapper(context);
        }
        return new SliceManagerCompat(context);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    SliceManager() {
    }
}
