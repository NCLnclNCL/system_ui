package androidx.slice;

import android.annotation.SuppressLint;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.collection.ArrayMap;
import androidx.slice.widget.SliceLiveData;
import com.coloros.systemui.common.CommonConst;
import java.util.Collection;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(api = 28)
@RestrictTo({RestrictTo.Scope.LIBRARY})
class SliceViewManagerWrapper extends SliceViewManagerBase {
    private static final String TAG = "SliceViewManagerWrapper";
    private final ArrayMap<String, String> mCachedAuthorities;
    private final ArrayMap<String, Boolean> mCachedSuspendFlags;
    private final android.app.slice.SliceManager mManager;
    private final Set<android.app.slice.SliceSpec> mSpecs;

    SliceViewManagerWrapper(Context context) {
        this(context, (android.app.slice.SliceManager) context.getSystemService(android.app.slice.SliceManager.class));
    }

    SliceViewManagerWrapper(Context context, android.app.slice.SliceManager sliceManager) {
        super(context);
        this.mCachedSuspendFlags = new ArrayMap<>();
        this.mCachedAuthorities = new ArrayMap<>();
        this.mManager = sliceManager;
        this.mSpecs = SliceConvert.unwrap(SliceLiveData.SUPPORTED_SPECS);
    }

    @Override // androidx.slice.SliceViewManager
    public void pinSlice(@NonNull Uri uri) {
        try {
            this.mManager.pinSlice(uri, this.mSpecs);
        } catch (RuntimeException e) {
            ContentProviderClient contentProviderClientAcquireContentProviderClient = this.mContext.getContentResolver().acquireContentProviderClient(uri);
            if (contentProviderClientAcquireContentProviderClient == null) {
                throw new IllegalArgumentException("No provider found for " + uri);
            }
            contentProviderClientAcquireContentProviderClient.release();
            throw e;
        }
    }

    @Override // androidx.slice.SliceViewManager
    public void unpinSlice(@NonNull Uri uri) {
        if (this.mManager.getPinnedSlices().contains(uri)) {
            this.mManager.unpinSlice(uri);
        }
    }

    @Override // androidx.slice.SliceViewManager
    @Nullable
    public Slice bindSlice(@NonNull Uri uri) {
        if (isAuthoritySuspended(uri.getAuthority())) {
            return null;
        }
        return SliceConvert.wrap(this.mManager.bindSlice(uri, this.mSpecs), this.mContext);
    }

    @Override // androidx.slice.SliceViewManager
    @Nullable
    public Slice bindSlice(@NonNull Intent intent) {
        if (isPackageSuspended(intent)) {
            return null;
        }
        return SliceConvert.wrap(this.mManager.bindSlice(intent, this.mSpecs), this.mContext);
    }

    private boolean isPackageSuspended(Intent intent) {
        if (intent.getComponent() != null) {
            return isPackageSuspended(intent.getComponent().getPackageName());
        }
        if (intent.getPackage() != null) {
            return isPackageSuspended(intent.getPackage());
        }
        if (intent.getData() != null) {
            return isAuthoritySuspended(intent.getData().getAuthority());
        }
        return false;
    }

    private boolean isAuthoritySuspended(String str) {
        String str2 = this.mCachedAuthorities.get(str);
        if (str2 == null) {
            ProviderInfo providerInfoResolveContentProvider = this.mContext.getPackageManager().resolveContentProvider(str, 0);
            if (providerInfoResolveContentProvider == null) {
                return false;
            }
            str2 = providerInfoResolveContentProvider.packageName;
            this.mCachedAuthorities.put(str, str2);
        }
        return isPackageSuspended(str2);
    }

    private boolean isPackageSuspended(String str) {
        Boolean bool = this.mCachedSuspendFlags.get(str);
        if (bool == null) {
            try {
                Boolean boolValueOf = Boolean.valueOf((this.mContext.getPackageManager().getApplicationInfo(str, 0).flags & CommonConst.MATCH_OPPO_FREEZE_APP) != 0);
                this.mCachedSuspendFlags.put(str, boolValueOf);
                bool = boolValueOf;
            } catch (PackageManager.NameNotFoundException unused) {
                return false;
            }
        }
        return bool.booleanValue();
    }

    @Override // androidx.slice.SliceViewManager
    @SuppressLint({"WrongThread"})
    public Collection<Uri> getSliceDescendants(Uri uri) {
        try {
            return this.mManager.getSliceDescendants(uri);
        } catch (RuntimeException e) {
            ContentProviderClient contentProviderClientAcquireContentProviderClient = this.mContext.getContentResolver().acquireContentProviderClient(uri);
            if (contentProviderClientAcquireContentProviderClient == null) {
                throw new IllegalArgumentException("No provider found for " + uri);
            }
            contentProviderClientAcquireContentProviderClient.release();
            throw e;
        }
    }

    @Override // androidx.slice.SliceViewManager
    @Nullable
    public Uri mapIntentToUri(@NonNull Intent intent) {
        return this.mManager.mapIntentToUri(intent);
    }
}
