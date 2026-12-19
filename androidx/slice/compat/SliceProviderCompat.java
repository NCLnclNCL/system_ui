package androidx.slice.compat;

import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;
import android.os.StrictMode;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.collection.ArraySet;
import androidx.core.graphics.drawable.IconCompat;
import androidx.core.util.Preconditions;
import androidx.slice.Slice;
import androidx.slice.SliceItemHolder;
import androidx.slice.SliceProvider;
import androidx.slice.SliceSpec;
import androidx.slice.core.SliceHints;
import androidx.versionedparcelable.ParcelUtils;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
public class SliceProviderCompat {
    private static final String ALL_FILES = "slice_data_all_slice_files";
    public static final String ARG_SUPPORTS_VERSIONED_PARCELABLE = "supports_versioned_parcelable";
    private static final String DATA_PREFIX = "slice_data_";
    public static final String EXTRA_BIND_URI = "slice_uri";
    public static final String EXTRA_INTENT = "slice_intent";
    public static final String EXTRA_PID = "pid";
    public static final String EXTRA_PKG = "pkg";
    public static final String EXTRA_PROVIDER_PKG = "provider_pkg";
    public static final String EXTRA_RESULT = "result";
    public static final String EXTRA_SLICE = "slice";
    public static final String EXTRA_SLICE_DESCENDANTS = "slice_descendants";
    public static final String EXTRA_SUPPORTED_SPECS = "specs";
    public static final String EXTRA_SUPPORTED_SPECS_REVS = "revs";
    public static final String EXTRA_UID = "uid";
    public static final String METHOD_CHECK_PERMISSION = "check_perms";
    public static final String METHOD_GET_DESCENDANTS = "get_descendants";
    public static final String METHOD_GET_PINNED_SPECS = "get_specs";
    public static final String METHOD_GRANT_PERMISSION = "grant_perms";
    public static final String METHOD_MAP_INTENT = "map_slice";
    public static final String METHOD_MAP_ONLY_INTENT = "map_only";
    public static final String METHOD_PIN = "pin_slice";
    public static final String METHOD_REVOKE_PERMISSION = "revoke_perms";
    public static final String METHOD_SLICE = "bind_slice";
    public static final String METHOD_UNPIN = "unpin_slice";
    public static final String PERMS_PREFIX = "slice_perms_";
    private static final long SLICE_BIND_ANR = 2000;
    private static final String TAG = "SliceProviderCompat";
    String mCallback;
    private final Context mContext;
    private CompatPermissionManager mPermissionManager;
    private CompatPinnedList mPinnedList;
    private final SliceProvider mProvider;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mAnr = new Runnable() { // from class: androidx.slice.compat.SliceProviderCompat.1
        @Override // java.lang.Runnable
        public void run() {
            Process.sendSignal(Process.myPid(), 3);
            Log.wtf(SliceProviderCompat.TAG, "Timed out while handling slice callback " + SliceProviderCompat.this.mCallback);
        }
    };

    public SliceProviderCompat(SliceProvider sliceProvider, CompatPermissionManager compatPermissionManager, Context context) {
        this.mProvider = sliceProvider;
        this.mContext = context;
        String str = DATA_PREFIX + getClass().getName();
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(ALL_FILES, 0);
        Set<String> stringSet = sharedPreferences.getStringSet(ALL_FILES, Collections.emptySet());
        if (!stringSet.contains(str)) {
            ArraySet arraySet = new ArraySet(stringSet);
            arraySet.add(str);
            sharedPreferences.edit().putStringSet(ALL_FILES, arraySet).commit();
        }
        this.mPinnedList = new CompatPinnedList(this.mContext, str);
        this.mPermissionManager = compatPermissionManager;
    }

    private Context getContext() {
        return this.mContext;
    }

    public String getCallingPackage() {
        return this.mProvider.getCallingPackage();
    }

    public Bundle call(String str, String str2, Bundle bundle) {
        if (str.equals(METHOD_SLICE)) {
            Slice sliceHandleBindSlice = handleBindSlice((Uri) bundle.getParcelable(EXTRA_BIND_URI), getSpecs(bundle), getCallingPackage());
            Bundle bundle2 = new Bundle();
            if (ARG_SUPPORTS_VERSIONED_PARCELABLE.equals(str2)) {
                synchronized (SliceItemHolder.sSerializeLock) {
                    bundle2.putParcelable(EXTRA_SLICE, sliceHandleBindSlice != null ? ParcelUtils.toParcelable(sliceHandleBindSlice) : null);
                }
            } else {
                bundle2.putParcelable(EXTRA_SLICE, sliceHandleBindSlice != null ? sliceHandleBindSlice.toBundle() : null);
            }
            return bundle2;
        }
        if (str.equals(METHOD_MAP_INTENT)) {
            Uri uriOnMapIntentToUri = this.mProvider.onMapIntentToUri((Intent) bundle.getParcelable(EXTRA_INTENT));
            Bundle bundle3 = new Bundle();
            if (uriOnMapIntentToUri != null) {
                Slice sliceHandleBindSlice2 = handleBindSlice(uriOnMapIntentToUri, getSpecs(bundle), getCallingPackage());
                if (ARG_SUPPORTS_VERSIONED_PARCELABLE.equals(str2)) {
                    synchronized (SliceItemHolder.sSerializeLock) {
                        bundle3.putParcelable(EXTRA_SLICE, sliceHandleBindSlice2 != null ? ParcelUtils.toParcelable(sliceHandleBindSlice2) : null);
                    }
                } else {
                    bundle3.putParcelable(EXTRA_SLICE, sliceHandleBindSlice2 != null ? sliceHandleBindSlice2.toBundle() : null);
                }
            } else {
                bundle3.putParcelable(EXTRA_SLICE, null);
            }
            return bundle3;
        }
        if (str.equals(METHOD_MAP_ONLY_INTENT)) {
            Uri uriOnMapIntentToUri2 = this.mProvider.onMapIntentToUri((Intent) bundle.getParcelable(EXTRA_INTENT));
            Bundle bundle4 = new Bundle();
            bundle4.putParcelable(EXTRA_SLICE, uriOnMapIntentToUri2);
            return bundle4;
        }
        if (str.equals(METHOD_PIN)) {
            Uri uri = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            if (this.mPinnedList.addPin(uri, bundle.getString("pkg"), getSpecs(bundle))) {
                handleSlicePinned(uri);
            }
            return null;
        }
        if (str.equals(METHOD_UNPIN)) {
            Uri uri2 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            if (this.mPinnedList.removePin(uri2, bundle.getString("pkg"))) {
                handleSliceUnpinned(uri2);
            }
            return null;
        }
        if (str.equals(METHOD_GET_PINNED_SPECS)) {
            Uri uri3 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            Bundle bundle5 = new Bundle();
            ArraySet<SliceSpec> specs = this.mPinnedList.getSpecs(uri3);
            if (specs.size() == 0) {
                throw new IllegalStateException(uri3 + " is not pinned");
            }
            addSpecs(bundle5, specs);
            return bundle5;
        }
        if (str.equals(METHOD_GET_DESCENDANTS)) {
            Uri uri4 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            Bundle bundle6 = new Bundle();
            bundle6.putParcelableArrayList(EXTRA_SLICE_DESCENDANTS, new ArrayList<>(handleGetDescendants(uri4)));
            return bundle6;
        }
        if (str.equals(METHOD_CHECK_PERMISSION)) {
            Uri uri5 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            bundle.getString("pkg");
            int i = bundle.getInt(EXTRA_PID);
            int i2 = bundle.getInt(EXTRA_UID);
            Bundle bundle7 = new Bundle();
            bundle7.putInt("result", this.mPermissionManager.checkSlicePermission(uri5, i, i2));
            return bundle7;
        }
        if (str.equals(METHOD_GRANT_PERMISSION)) {
            Uri uri6 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            String string = bundle.getString("pkg");
            if (Binder.getCallingUid() != Process.myUid()) {
                throw new SecurityException("Only the owning process can manage slice permissions");
            }
            this.mPermissionManager.grantSlicePermission(uri6, string);
        } else if (str.equals(METHOD_REVOKE_PERMISSION)) {
            Uri uri7 = (Uri) bundle.getParcelable(EXTRA_BIND_URI);
            String string2 = bundle.getString("pkg");
            if (Binder.getCallingUid() != Process.myUid()) {
                throw new SecurityException("Only the owning process can manage slice permissions");
            }
            this.mPermissionManager.revokeSlicePermission(uri7, string2);
        }
        return null;
    }

    private Collection<Uri> handleGetDescendants(Uri uri) {
        this.mCallback = "onGetSliceDescendants";
        return this.mProvider.onGetSliceDescendants(uri);
    }

    private void handleSlicePinned(Uri uri) {
        this.mCallback = "onSlicePinned";
        this.mHandler.postDelayed(this.mAnr, SLICE_BIND_ANR);
        try {
            this.mProvider.onSlicePinned(uri);
            this.mProvider.handleSlicePinned(uri);
        } finally {
            this.mHandler.removeCallbacks(this.mAnr);
        }
    }

    private void handleSliceUnpinned(Uri uri) {
        this.mCallback = "onSliceUnpinned";
        this.mHandler.postDelayed(this.mAnr, SLICE_BIND_ANR);
        try {
            this.mProvider.onSliceUnpinned(uri);
            this.mProvider.handleSliceUnpinned(uri);
        } finally {
            this.mHandler.removeCallbacks(this.mAnr);
        }
    }

    private Slice handleBindSlice(Uri uri, Set<SliceSpec> set, String str) {
        if (str == null) {
            str = getContext().getPackageManager().getNameForUid(Binder.getCallingUid());
        }
        if (this.mPermissionManager.checkSlicePermission(uri, Binder.getCallingPid(), Binder.getCallingUid()) != 0) {
            return this.mProvider.createPermissionSlice(uri, str);
        }
        return onBindSliceStrict(uri, set);
    }

    private Slice onBindSliceStrict(Uri uri, Set<SliceSpec> set) {
        StrictMode.ThreadPolicy threadPolicy = StrictMode.getThreadPolicy();
        this.mCallback = "onBindSlice";
        this.mHandler.postDelayed(this.mAnr, SLICE_BIND_ANR);
        try {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectAll().penaltyDeath().build());
            SliceProvider.setSpecs(set);
            try {
                try {
                    Slice sliceOnBindSlice = this.mProvider.onBindSlice(uri);
                    SliceProvider.setSpecs(null);
                    this.mHandler.removeCallbacks(this.mAnr);
                    StrictMode.setThreadPolicy(threadPolicy);
                    return sliceOnBindSlice;
                } catch (Throwable th) {
                    SliceProvider.setSpecs(null);
                    this.mHandler.removeCallbacks(this.mAnr);
                    throw th;
                }
            } catch (Exception e) {
                Log.wtf(TAG, "Slice with URI " + uri.toString() + " is invalid.", e);
                SliceProvider.setSpecs(null);
                this.mHandler.removeCallbacks(this.mAnr);
                StrictMode.setThreadPolicy(threadPolicy);
                return null;
            }
        } catch (Throwable th2) {
            StrictMode.setThreadPolicy(threadPolicy);
            throw th2;
        }
    }

    public static Slice bindSlice(Context context, Uri uri, Set<SliceSpec> set) {
        ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
        if (providerHolderAcquireClient.mProvider == null) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }
        try {
            Bundle bundle = new Bundle();
            bundle.putParcelable(EXTRA_BIND_URI, uri);
            addSpecs(bundle, set);
            return parseSlice(context, providerHolderAcquireClient.mProvider.call(METHOD_SLICE, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle));
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to bind slice", e);
            return null;
        } finally {
            providerHolderAcquireClient.close();
        }
    }

    public static void addSpecs(Bundle bundle, Set<SliceSpec> set) {
        ArrayList<String> arrayList = new ArrayList<>();
        ArrayList<Integer> arrayList2 = new ArrayList<>();
        for (SliceSpec sliceSpec : set) {
            arrayList.add(sliceSpec.getType());
            arrayList2.add(Integer.valueOf(sliceSpec.getRevision()));
        }
        bundle.putStringArrayList(EXTRA_SUPPORTED_SPECS, arrayList);
        bundle.putIntegerArrayList(EXTRA_SUPPORTED_SPECS_REVS, arrayList2);
    }

    public static Set<SliceSpec> getSpecs(Bundle bundle) {
        ArraySet arraySet = new ArraySet();
        ArrayList<String> stringArrayList = bundle.getStringArrayList(EXTRA_SUPPORTED_SPECS);
        ArrayList<Integer> integerArrayList = bundle.getIntegerArrayList(EXTRA_SUPPORTED_SPECS_REVS);
        if (stringArrayList != null && integerArrayList != null) {
            for (int i = 0; i < stringArrayList.size(); i++) {
                arraySet.add(new SliceSpec(stringArrayList.get(i), integerArrayList.get(i).intValue()));
            }
        }
        return arraySet;
    }

    public static Slice bindSlice(Context context, Intent intent, Set<SliceSpec> set) {
        Preconditions.checkNotNull(intent, Constants.MessagerConstants.INTENT_KEY);
        Preconditions.checkArgument((intent.getComponent() == null && intent.getPackage() == null && intent.getData() == null) ? false : true, String.format("Slice intent must be explicit %s", intent));
        ContentResolver contentResolver = context.getContentResolver();
        Uri data = intent.getData();
        if (data != null && "vnd.android.slice".equals(contentResolver.getType(data))) {
            return bindSlice(context, data, set);
        }
        Intent intent2 = new Intent(intent);
        if (!intent2.hasCategory("android.app.slice.category.SLICE")) {
            intent2.addCategory("android.app.slice.category.SLICE");
        }
        List<ResolveInfo> listQueryIntentContentProviders = context.getPackageManager().queryIntentContentProviders(intent2, 0);
        if (listQueryIntentContentProviders == null || listQueryIntentContentProviders.isEmpty()) {
            ResolveInfo resolveInfoResolveActivity = context.getPackageManager().resolveActivity(intent, 128);
            if (resolveInfoResolveActivity == null || resolveInfoResolveActivity.activityInfo == null || resolveInfoResolveActivity.activityInfo.metaData == null || !resolveInfoResolveActivity.activityInfo.metaData.containsKey(SliceHints.SLICE_METADATA_KEY)) {
                return null;
            }
            return bindSlice(context, Uri.parse(resolveInfoResolveActivity.activityInfo.metaData.getString(SliceHints.SLICE_METADATA_KEY)), set);
        }
        Uri uriBuild = new Uri.Builder().scheme("content").authority(listQueryIntentContentProviders.get(0).providerInfo.authority).build();
        ProviderHolder providerHolderAcquireClient = acquireClient(contentResolver, uriBuild);
        if (providerHolderAcquireClient.mProvider == null) {
            throw new IllegalArgumentException("Unknown URI " + uriBuild);
        }
        try {
            Bundle bundle = new Bundle();
            bundle.putParcelable(EXTRA_INTENT, intent);
            addSpecs(bundle, set);
            return parseSlice(context, providerHolderAcquireClient.mProvider.call(METHOD_MAP_INTENT, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle));
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to bind slice", e);
            return null;
        } finally {
            providerHolderAcquireClient.close();
        }
    }

    private static Slice parseSlice(final Context context, Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        synchronized (SliceItemHolder.sSerializeLock) {
            try {
                SliceItemHolder.sHandler = new SliceItemHolder.HolderHandler() { // from class: androidx.slice.compat.SliceProviderCompat.2
                    @Override // androidx.slice.SliceItemHolder.HolderHandler
                    public void handle(SliceItemHolder sliceItemHolder, String str) {
                        if (sliceItemHolder.mVersionedParcelable instanceof IconCompat) {
                            IconCompat iconCompat = (IconCompat) sliceItemHolder.mVersionedParcelable;
                            iconCompat.checkResource(context);
                            if (iconCompat.getType() == 2 && iconCompat.getResId() == 0) {
                                sliceItemHolder.mVersionedParcelable = null;
                            }
                        }
                    }
                };
                bundle.setClassLoader(SliceProviderCompat.class.getClassLoader());
                Parcelable parcelable = bundle.getParcelable(EXTRA_SLICE);
                if (parcelable != null) {
                    if (parcelable instanceof Bundle) {
                        Slice slice = new Slice((Bundle) parcelable);
                        SliceItemHolder.sHandler = null;
                        return slice;
                    }
                    Slice slice2 = (Slice) ParcelUtils.fromParcelable(parcelable);
                    SliceItemHolder.sHandler = null;
                    return slice2;
                }
                SliceItemHolder.sHandler = null;
                return null;
            } catch (Throwable th) {
                SliceItemHolder.sHandler = null;
                throw th;
            }
        }
    }

    public static void pinSlice(Context context, Uri uri, Set<SliceSpec> set) {
        ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
        if (providerHolderAcquireClient.mProvider == null) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }
        try {
            try {
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_BIND_URI, uri);
                bundle.putString("pkg", context.getPackageName());
                addSpecs(bundle, set);
                providerHolderAcquireClient.mProvider.call(METHOD_PIN, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
            } catch (RemoteException e) {
                Log.e(TAG, "Unable to pin slice", e);
            }
        } finally {
            providerHolderAcquireClient.close();
        }
    }

    public static void unpinSlice(Context context, Uri uri, Set<SliceSpec> set) {
        if (getPinnedSlices(context).contains(uri)) {
            ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
            try {
                if (providerHolderAcquireClient.mProvider == null) {
                    throw new IllegalArgumentException("Unknown URI " + uri);
                }
                try {
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(EXTRA_BIND_URI, uri);
                    bundle.putString("pkg", context.getPackageName());
                    addSpecs(bundle, set);
                    providerHolderAcquireClient.mProvider.call(METHOD_UNPIN, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                } catch (RemoteException e) {
                    Log.e(TAG, "Unable to unpin slice", e);
                }
            } finally {
                providerHolderAcquireClient.close();
            }
        }
    }

    public static Set<SliceSpec> getPinnedSpecs(Context context, Uri uri) {
        ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
        if (providerHolderAcquireClient.mProvider == null) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }
        try {
            try {
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_BIND_URI, uri);
                Bundle bundleCall = providerHolderAcquireClient.mProvider.call(METHOD_GET_PINNED_SPECS, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                if (bundleCall != null) {
                    return getSpecs(bundleCall);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Unable to get pinned specs", e);
            }
            return null;
        } finally {
            providerHolderAcquireClient.close();
        }
    }

    /* JADX WARN: Code duplicated, block: B:46:0x00d5 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:51:0x00e0 A[Catch: RemoteException -> 0x00e4, TryCatch #3 {RemoteException -> 0x00e4, blocks: (B:25:0x0081, B:32:0x00a9, B:35:0x00af, B:47:0x00d7, B:51:0x00e0, B:50:0x00dc, B:52:0x00e3), top: B:69:0x0081, inners: #0 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x00d7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:73:? A[Catch: RemoteException -> 0x00e4, SYNTHETIC, TRY_LEAVE, TryCatch #3 {RemoteException -> 0x00e4, blocks: (B:25:0x0081, B:32:0x00a9, B:35:0x00af, B:47:0x00d7, B:51:0x00e0, B:50:0x00dc, B:52:0x00e3), top: B:69:0x0081, inners: #0 }] */
    public static Uri mapIntentToUri(Context context, Intent intent) throws Throwable {
        Throwable th;
        Throwable th2;
        Preconditions.checkNotNull(intent, Constants.MessagerConstants.INTENT_KEY);
        Preconditions.checkArgument((intent.getComponent() == null && intent.getPackage() == null && intent.getData() == null) ? false : true, String.format("Slice intent must be explicit %s", intent));
        ContentResolver contentResolver = context.getContentResolver();
        Uri data = intent.getData();
        if (data != null && "vnd.android.slice".equals(contentResolver.getType(data))) {
            return data;
        }
        Intent intent2 = new Intent(intent);
        if (!intent2.hasCategory("android.app.slice.category.SLICE")) {
            intent2.addCategory("android.app.slice.category.SLICE");
        }
        List<ResolveInfo> listQueryIntentContentProviders = context.getPackageManager().queryIntentContentProviders(intent2, 0);
        if (listQueryIntentContentProviders == null || listQueryIntentContentProviders.isEmpty()) {
            ResolveInfo resolveInfoResolveActivity = context.getPackageManager().resolveActivity(intent, 128);
            if (resolveInfoResolveActivity == null || resolveInfoResolveActivity.activityInfo == null || resolveInfoResolveActivity.activityInfo.metaData == null || !resolveInfoResolveActivity.activityInfo.metaData.containsKey(SliceHints.SLICE_METADATA_KEY)) {
                return null;
            }
            return Uri.parse(resolveInfoResolveActivity.activityInfo.metaData.getString(SliceHints.SLICE_METADATA_KEY));
        }
        Uri uriBuild = new Uri.Builder().scheme("content").authority(listQueryIntentContentProviders.get(0).providerInfo.authority).build();
        try {
            ProviderHolder providerHolderAcquireClient = acquireClient(contentResolver, uriBuild);
            try {
                if (providerHolderAcquireClient.mProvider == null) {
                    throw new IllegalArgumentException("Unknown URI " + uriBuild);
                }
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_INTENT, intent);
                Bundle bundleCall = providerHolderAcquireClient.mProvider.call(METHOD_MAP_ONLY_INTENT, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                if (bundleCall == null) {
                    if (providerHolderAcquireClient != null) {
                        providerHolderAcquireClient.close();
                    }
                    return null;
                }
                Uri uri = (Uri) bundleCall.getParcelable(EXTRA_SLICE);
                if (providerHolderAcquireClient != null) {
                    providerHolderAcquireClient.close();
                }
                return uri;
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    th = th3;
                    th2 = th4;
                    if (providerHolderAcquireClient != null) {
                        throw th2;
                    }
                    if (th == null) {
                        providerHolderAcquireClient.close();
                        throw th2;
                    }
                    providerHolderAcquireClient.close();
                    throw th2;
                }
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to map slice", e);
        }
    }

    @NonNull
    public static Collection<Uri> getSliceDescendants(Context context, @NonNull Uri uri) {
        try {
            ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
            Throwable th = null;
            try {
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_BIND_URI, uri);
                Bundle bundleCall = providerHolderAcquireClient.mProvider.call(METHOD_GET_DESCENDANTS, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                if (bundleCall != null) {
                    ArrayList parcelableArrayList = bundleCall.getParcelableArrayList(EXTRA_SLICE_DESCENDANTS);
                    if (providerHolderAcquireClient != null) {
                        providerHolderAcquireClient.close();
                    }
                    return parcelableArrayList;
                }
                if (providerHolderAcquireClient != null) {
                    providerHolderAcquireClient.close();
                }
                return Collections.emptyList();
            } catch (Throwable th2) {
                if (providerHolderAcquireClient != null) {
                    if (0 != 0) {
                        try {
                            providerHolderAcquireClient.close();
                        } catch (Throwable th3) {
                            th.addSuppressed(th3);
                        }
                    } else {
                        providerHolderAcquireClient.close();
                    }
                }
                throw th2;
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to get slice descendants", e);
        }
        Log.e(TAG, "Unable to get slice descendants", e);
        return Collections.emptyList();
    }

    public static int checkSlicePermission(Context context, String str, Uri uri, int i, int i2) {
        try {
            ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
            Throwable th = null;
            try {
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_BIND_URI, uri);
                bundle.putString("pkg", str);
                bundle.putInt(EXTRA_PID, i);
                bundle.putInt(EXTRA_UID, i2);
                Bundle bundleCall = providerHolderAcquireClient.mProvider.call(METHOD_CHECK_PERMISSION, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                if (bundleCall != null) {
                    int i3 = bundleCall.getInt("result");
                    if (providerHolderAcquireClient != null) {
                        providerHolderAcquireClient.close();
                    }
                    return i3;
                }
                if (providerHolderAcquireClient == null) {
                    return -1;
                }
                providerHolderAcquireClient.close();
                return -1;
            } catch (Throwable th2) {
                if (providerHolderAcquireClient != null) {
                    if (0 != 0) {
                        try {
                            providerHolderAcquireClient.close();
                        } catch (Throwable th3) {
                            th.addSuppressed(th3);
                        }
                    } else {
                        providerHolderAcquireClient.close();
                    }
                }
                throw th2;
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to check slice permission", e);
            return -1;
        }
        Log.e(TAG, "Unable to check slice permission", e);
        return -1;
    }

    public static void grantSlicePermission(Context context, String str, String str2, Uri uri) {
        try {
            ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
            Throwable th = null;
            try {
                try {
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(EXTRA_BIND_URI, uri);
                    bundle.putString(EXTRA_PROVIDER_PKG, str);
                    bundle.putString("pkg", str2);
                    providerHolderAcquireClient.mProvider.call(METHOD_GRANT_PERMISSION, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                    if (providerHolderAcquireClient != null) {
                        providerHolderAcquireClient.close();
                    }
                } catch (Throwable th2) {
                    th = th2;
                    throw th;
                }
            } catch (Throwable th3) {
                if (providerHolderAcquireClient != null) {
                    if (th != null) {
                        try {
                            providerHolderAcquireClient.close();
                        } catch (Throwable th4) {
                            th.addSuppressed(th4);
                        }
                    } else {
                        providerHolderAcquireClient.close();
                    }
                }
                throw th3;
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to get slice descendants", e);
        }
    }

    public static void revokeSlicePermission(Context context, String str, String str2, Uri uri) {
        try {
            ProviderHolder providerHolderAcquireClient = acquireClient(context.getContentResolver(), uri);
            Throwable th = null;
            try {
                try {
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(EXTRA_BIND_URI, uri);
                    bundle.putString(EXTRA_PROVIDER_PKG, str);
                    bundle.putString("pkg", str2);
                    providerHolderAcquireClient.mProvider.call(METHOD_REVOKE_PERMISSION, ARG_SUPPORTS_VERSIONED_PARCELABLE, bundle);
                    if (providerHolderAcquireClient != null) {
                        providerHolderAcquireClient.close();
                    }
                } catch (Throwable th2) {
                    th = th2;
                    throw th;
                }
            } catch (Throwable th3) {
                if (providerHolderAcquireClient != null) {
                    if (th != null) {
                        try {
                            providerHolderAcquireClient.close();
                        } catch (Throwable th4) {
                            th.addSuppressed(th4);
                        }
                    } else {
                        providerHolderAcquireClient.close();
                    }
                }
                throw th3;
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to get slice descendants", e);
        }
    }

    public static List<Uri> getPinnedSlices(Context context) {
        ArrayList arrayList = new ArrayList();
        Iterator<String> it = context.getSharedPreferences(ALL_FILES, 0).getStringSet(ALL_FILES, Collections.emptySet()).iterator();
        while (it.hasNext()) {
            arrayList.addAll(new CompatPinnedList(context, it.next()).getPinnedSlices());
        }
        return arrayList;
    }

    private static ProviderHolder acquireClient(ContentResolver contentResolver, Uri uri) {
        ContentProviderClient contentProviderClientAcquireUnstableContentProviderClient = contentResolver.acquireUnstableContentProviderClient(uri);
        if (contentProviderClientAcquireUnstableContentProviderClient == null) {
            throw new IllegalArgumentException("No provider found for " + uri);
        }
        return new ProviderHolder(contentProviderClientAcquireUnstableContentProviderClient);
    }

    private static class ProviderHolder implements AutoCloseable {
        final ContentProviderClient mProvider;

        ProviderHolder(ContentProviderClient contentProviderClient) {
            this.mProvider = contentProviderClient;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (this.mProvider == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 24) {
                this.mProvider.close();
            } else {
                this.mProvider.release();
            }
        }
    }
}
