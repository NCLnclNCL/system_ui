package androidx.slice.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.collection.ArraySet;
import androidx.lifecycle.LiveData;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import androidx.slice.SliceMetadata;
import androidx.slice.SliceSpec;
import androidx.slice.SliceSpecs;
import androidx.slice.SliceStructure;
import androidx.slice.SliceUtils;
import androidx.slice.SliceViewManager;
import androidx.slice.core.SliceQuery;
import java.io.InputStream;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public final class SliceLiveData {

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static final SliceSpec OLD_BASIC = new SliceSpec("androidx.app.slice.BASIC", 1);

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static final SliceSpec OLD_LIST = new SliceSpec("androidx.app.slice.LIST", 1);

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static final Set<SliceSpec> SUPPORTED_SPECS = new ArraySet(Arrays.asList(SliceSpecs.BASIC, SliceSpecs.LIST, SliceSpecs.LIST_V2, OLD_BASIC, OLD_LIST));
    private static final String TAG = "SliceLiveData";

    public interface OnErrorListener {
        public static final int ERROR_INVALID_INPUT = 3;
        public static final int ERROR_SLICE_NO_LONGER_PRESENT = 2;
        public static final int ERROR_STRUCTURE_CHANGED = 1;
        public static final int ERROR_UNKNOWN = 0;

        @Retention(RetentionPolicy.SOURCE)
        public @interface ErrorType {
        }

        void onSliceError(int i, @Nullable Throwable th);
    }

    @NonNull
    public static LiveData<Slice> fromUri(@NonNull Context context, @NonNull Uri uri) {
        return new SliceLiveDataImpl(context.getApplicationContext(), uri);
    }

    @NonNull
    public static LiveData<Slice> fromIntent(@NonNull Context context, @NonNull Intent intent) {
        return new SliceLiveDataImpl(context.getApplicationContext(), intent);
    }

    @NonNull
    public static LiveData<Slice> fromStream(@NonNull Context context, @NonNull InputStream inputStream, OnErrorListener onErrorListener) {
        return fromStream(context, SliceViewManager.getInstance(context), inputStream, onErrorListener);
    }

    @NonNull
    public static CachedSliceLiveData fromCachedSlice(@NonNull Context context, @NonNull InputStream inputStream, OnErrorListener onErrorListener) {
        return fromStream(context, SliceViewManager.getInstance(context), inputStream, onErrorListener);
    }

    @NonNull
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public static CachedSliceLiveData fromStream(@NonNull Context context, SliceViewManager sliceViewManager, @NonNull InputStream inputStream, OnErrorListener onErrorListener) {
        return new CachedSliceLiveData(context, sliceViewManager, inputStream, onErrorListener);
    }

    public static class CachedSliceLiveData extends LiveData<Slice> {
        private boolean mActive;
        final Context mContext;
        private boolean mInitialSliceLoaded;
        private InputStream mInput;
        private final OnErrorListener mListener;
        private boolean mLive;
        private boolean mSliceCallbackRegistered;
        final SliceViewManager mSliceViewManager;
        SliceStructure mStructure;
        List<Uri> mPendingUri = new ArrayList();
        List<Context> mPendingContext = new ArrayList();
        List<Intent> mPendingIntent = new ArrayList();
        private final Runnable mUpdateSlice = new Runnable() { // from class: androidx.slice.widget.SliceLiveData.CachedSliceLiveData.3
            @Override // java.lang.Runnable
            public void run() {
                CachedSliceLiveData.this.updateSlice();
            }
        };
        final SliceViewManager.SliceCallback mSliceCallback = new SliceViewManager.SliceCallback() { // from class: androidx.slice.widget.SliceLiveData.CachedSliceLiveData.4
            @Override // androidx.slice.SliceViewManager.SliceCallback
            public void onSliceUpdated(@NonNull Slice slice) {
                if (CachedSliceLiveData.this.mPendingUri.size() > 0) {
                    if (slice == null) {
                        CachedSliceLiveData.this.onSliceError(2, null);
                        return;
                    }
                    if (!CachedSliceLiveData.this.mStructure.equals(new SliceStructure(slice))) {
                        CachedSliceLiveData.this.onSliceError(1, null);
                        return;
                    }
                    if (SliceMetadata.from(CachedSliceLiveData.this.mContext, slice).getLoadingState() == 2) {
                        for (int i = 0; i < CachedSliceLiveData.this.mPendingUri.size(); i++) {
                            SliceItem sliceItemFindItem = SliceQuery.findItem(slice, CachedSliceLiveData.this.mPendingUri.get(i));
                            if (sliceItemFindItem != null) {
                                try {
                                    sliceItemFindItem.fireAction(CachedSliceLiveData.this.mPendingContext.get(i), CachedSliceLiveData.this.mPendingIntent.get(i));
                                } catch (PendingIntent.CanceledException e) {
                                    CachedSliceLiveData.this.onSliceError(0, e);
                                    return;
                                }
                            } else {
                                CachedSliceLiveData.this.onSliceError(0, new NullPointerException());
                                return;
                            }
                        }
                        CachedSliceLiveData.this.mPendingUri.clear();
                        CachedSliceLiveData.this.mPendingContext.clear();
                        CachedSliceLiveData.this.mPendingIntent.clear();
                    }
                }
                CachedSliceLiveData.this.postValue(slice);
            }
        };
        Uri mUri = null;

        CachedSliceLiveData(Context context, SliceViewManager sliceViewManager, InputStream inputStream, OnErrorListener onErrorListener) {
            this.mContext = context;
            this.mSliceViewManager = sliceViewManager;
            this.mListener = onErrorListener;
            this.mInput = inputStream;
        }

        public void parseStream() {
            loadInitialSlice();
        }

        public void goLive() {
            goLive(null, null, null);
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        protected synchronized void loadInitialSlice() {
            if (this.mInitialSliceLoaded) {
                return;
            }
            try {
                Slice slice = SliceUtils.parseSlice(this.mContext, this.mInput, "UTF-8", new SliceUtils.SliceActionListener() { // from class: androidx.slice.widget.SliceLiveData.CachedSliceLiveData.1
                    @Override // androidx.slice.SliceUtils.SliceActionListener
                    public void onSliceAction(Uri uri, Context context, Intent intent) {
                        CachedSliceLiveData.this.goLive(uri, context, intent);
                    }
                });
                this.mStructure = new SliceStructure(slice);
                this.mUri = slice.getUri();
                if (Looper.getMainLooper().getThread() == Thread.currentThread()) {
                    setValue(slice);
                } else {
                    postValue(slice);
                }
            } catch (Exception e) {
                this.mListener.onSliceError(3, e);
            }
            this.mInput = null;
            this.mInitialSliceLoaded = true;
        }

        void goLive(Uri uri, Context context, Intent intent) {
            this.mLive = true;
            if (uri != null) {
                this.mPendingUri.add(uri);
                this.mPendingContext.add(context);
                this.mPendingIntent.add(intent);
            }
            if (!this.mActive || this.mSliceCallbackRegistered) {
                return;
            }
            AsyncTask.execute(this.mUpdateSlice);
            this.mSliceViewManager.registerSliceCallback(this.mUri, this.mSliceCallback);
            this.mSliceCallbackRegistered = true;
        }

        @Override // androidx.lifecycle.LiveData
        protected void onActive() {
            this.mActive = true;
            if (!this.mInitialSliceLoaded) {
                AsyncTask.execute(new Runnable() { // from class: androidx.slice.widget.SliceLiveData.CachedSliceLiveData.2
                    @Override // java.lang.Runnable
                    public void run() {
                        CachedSliceLiveData.this.loadInitialSlice();
                    }
                });
            }
            if (!this.mLive || this.mSliceCallbackRegistered) {
                return;
            }
            AsyncTask.execute(this.mUpdateSlice);
            this.mSliceViewManager.registerSliceCallback(this.mUri, this.mSliceCallback);
            this.mSliceCallbackRegistered = true;
        }

        @Override // androidx.lifecycle.LiveData
        protected void onInactive() {
            this.mActive = false;
            if (this.mLive && this.mSliceCallbackRegistered) {
                this.mSliceViewManager.unregisterSliceCallback(this.mUri, this.mSliceCallback);
                this.mSliceCallbackRegistered = false;
            }
        }

        void onSliceError(int i, Throwable th) {
            this.mListener.onSliceError(i, th);
            if (this.mLive) {
                if (this.mSliceCallbackRegistered) {
                    this.mSliceViewManager.unregisterSliceCallback(this.mUri, this.mSliceCallback);
                    this.mSliceCallbackRegistered = false;
                }
                this.mLive = false;
            }
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        protected void updateSlice() {
            try {
                this.mSliceCallback.onSliceUpdated(this.mSliceViewManager.bindSlice(this.mUri));
            } catch (Exception e) {
                this.mListener.onSliceError(0, e);
            }
        }
    }

    private static class SliceLiveDataImpl extends LiveData<Slice> {
        final Intent mIntent;
        final SliceViewManager.SliceCallback mSliceCallback;
        final SliceViewManager mSliceViewManager;
        private final Runnable mUpdateSlice;
        Uri mUri;

        SliceLiveDataImpl(Context context, Uri uri) {
            this.mUpdateSlice = new Runnable() { // from class: androidx.slice.widget.SliceLiveData.SliceLiveDataImpl.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Slice sliceBindSlice = SliceLiveDataImpl.this.mUri != null ? SliceLiveDataImpl.this.mSliceViewManager.bindSlice(SliceLiveDataImpl.this.mUri) : SliceLiveDataImpl.this.mSliceViewManager.bindSlice(SliceLiveDataImpl.this.mIntent);
                        if (SliceLiveDataImpl.this.mUri == null && sliceBindSlice != null) {
                            SliceLiveDataImpl.this.mUri = sliceBindSlice.getUri();
                            SliceLiveDataImpl.this.mSliceViewManager.registerSliceCallback(SliceLiveDataImpl.this.mUri, SliceLiveDataImpl.this.mSliceCallback);
                        }
                        SliceLiveDataImpl.this.postValue(sliceBindSlice);
                    } catch (Exception e) {
                        Log.e(SliceLiveData.TAG, "Error binding slice", e);
                        SliceLiveDataImpl.this.postValue(null);
                    }
                }
            };
            this.mSliceCallback = new SliceViewManager.SliceCallback() { // from class: androidx.slice.widget.SliceLiveData.SliceLiveDataImpl.2
                @Override // androidx.slice.SliceViewManager.SliceCallback
                public void onSliceUpdated(@NonNull Slice slice) {
                    SliceLiveDataImpl.this.postValue(slice);
                }
            };
            this.mSliceViewManager = SliceViewManager.getInstance(context);
            this.mUri = uri;
            this.mIntent = null;
        }

        SliceLiveDataImpl(Context context, Intent intent) {
            this.mUpdateSlice = new Runnable() { // from class: androidx.slice.widget.SliceLiveData.SliceLiveDataImpl.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Slice sliceBindSlice = SliceLiveDataImpl.this.mUri != null ? SliceLiveDataImpl.this.mSliceViewManager.bindSlice(SliceLiveDataImpl.this.mUri) : SliceLiveDataImpl.this.mSliceViewManager.bindSlice(SliceLiveDataImpl.this.mIntent);
                        if (SliceLiveDataImpl.this.mUri == null && sliceBindSlice != null) {
                            SliceLiveDataImpl.this.mUri = sliceBindSlice.getUri();
                            SliceLiveDataImpl.this.mSliceViewManager.registerSliceCallback(SliceLiveDataImpl.this.mUri, SliceLiveDataImpl.this.mSliceCallback);
                        }
                        SliceLiveDataImpl.this.postValue(sliceBindSlice);
                    } catch (Exception e) {
                        Log.e(SliceLiveData.TAG, "Error binding slice", e);
                        SliceLiveDataImpl.this.postValue(null);
                    }
                }
            };
            this.mSliceCallback = new SliceViewManager.SliceCallback() { // from class: androidx.slice.widget.SliceLiveData.SliceLiveDataImpl.2
                @Override // androidx.slice.SliceViewManager.SliceCallback
                public void onSliceUpdated(@NonNull Slice slice) {
                    SliceLiveDataImpl.this.postValue(slice);
                }
            };
            this.mSliceViewManager = SliceViewManager.getInstance(context);
            this.mUri = null;
            this.mIntent = intent;
        }

        @Override // androidx.lifecycle.LiveData
        protected void onActive() {
            AsyncTask.execute(this.mUpdateSlice);
            Uri uri = this.mUri;
            if (uri != null) {
                this.mSliceViewManager.registerSliceCallback(uri, this.mSliceCallback);
            }
        }

        @Override // androidx.lifecycle.LiveData
        protected void onInactive() {
            Uri uri = this.mUri;
            if (uri != null) {
                this.mSliceViewManager.unregisterSliceCallback(uri, this.mSliceCallback);
            }
        }
    }

    private SliceLiveData() {
    }
}
