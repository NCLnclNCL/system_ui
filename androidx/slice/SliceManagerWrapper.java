package androidx.slice;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.os.UserHandle;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(api = 28)
@RestrictTo({RestrictTo.Scope.LIBRARY})
class SliceManagerWrapper extends SliceManager {
    private final android.app.slice.SliceManager mManager;

    SliceManagerWrapper(Context context) {
        this((android.app.slice.SliceManager) context.getSystemService(android.app.slice.SliceManager.class));
    }

    SliceManagerWrapper(android.app.slice.SliceManager sliceManager) {
        this.mManager = sliceManager;
    }

    @Override // androidx.slice.SliceManager
    @NonNull
    public Set<SliceSpec> getPinnedSpecs(@NonNull Uri uri) {
        if (Build.VERSION.SDK_INT == 28) {
            uri = maybeAddCurrentUserId(uri);
        }
        return SliceConvert.wrap(this.mManager.getPinnedSpecs(uri));
    }

    @Override // androidx.slice.SliceManager
    public int checkSlicePermission(@NonNull Uri uri, int i, int i2) {
        return this.mManager.checkSlicePermission(uri, i, i2);
    }

    @Override // androidx.slice.SliceManager
    public void grantSlicePermission(@NonNull String str, @NonNull Uri uri) {
        this.mManager.grantSlicePermission(str, uri);
    }

    @Override // androidx.slice.SliceManager
    public void revokeSlicePermission(@NonNull String str, @NonNull Uri uri) {
        this.mManager.revokeSlicePermission(str, uri);
    }

    @Override // androidx.slice.SliceManager
    public List<Uri> getPinnedSlices() {
        return this.mManager.getPinnedSlices();
    }

    private Uri maybeAddCurrentUserId(Uri uri) {
        if (uri == null || uri.getAuthority().contains("@")) {
            return uri;
        }
        String authority = uri.getAuthority();
        return uri.buildUpon().encodedAuthority(getCurrentUserId() + "@" + authority).build();
    }

    private int getCurrentUserId() {
        UserHandle userHandleMyUserHandle = Process.myUserHandle();
        try {
            return ((Integer) userHandleMyUserHandle.getClass().getDeclaredMethod("getIdentifier", new Class[0]).invoke(userHandleMyUserHandle, new Object[0])).intValue();
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException unused) {
            return 0;
        }
    }
}
