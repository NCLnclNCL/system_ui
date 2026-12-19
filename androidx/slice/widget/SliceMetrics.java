package androidx.slice.widget;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
class SliceMetrics {
    protected void logHidden() {
    }

    protected void logTouch(int i, @NonNull Uri uri) {
    }

    protected void logVisible() {
    }

    SliceMetrics() {
    }

    @Nullable
    public static SliceMetrics getInstance(@NonNull Context context, @NonNull Uri uri) {
        if (Build.VERSION.SDK_INT >= 28) {
            return new SliceMetricsWrapper(context, uri);
        }
        return null;
    }
}
