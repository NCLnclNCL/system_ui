package androidx.slice.widget;

import android.content.Context;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(api = 28)
@RestrictTo({RestrictTo.Scope.LIBRARY})
class SliceMetricsWrapper extends SliceMetrics {
    private final android.app.slice.SliceMetrics mSliceMetrics;

    SliceMetricsWrapper(@NonNull Context context, @NonNull Uri uri) {
        this.mSliceMetrics = new android.app.slice.SliceMetrics(context, uri);
    }

    @Override // androidx.slice.widget.SliceMetrics
    protected void logVisible() {
        this.mSliceMetrics.logVisible();
    }

    @Override // androidx.slice.widget.SliceMetrics
    protected void logHidden() {
        this.mSliceMetrics.logHidden();
    }

    @Override // androidx.slice.widget.SliceMetrics
    protected void logTouch(int i, @NonNull Uri uri) {
        this.mSliceMetrics.logTouch(i, uri);
    }
}
