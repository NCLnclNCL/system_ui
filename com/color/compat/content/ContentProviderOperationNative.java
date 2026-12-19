package com.color.compat.content;

import android.content.ContentProviderOperation;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.ContentProviderOperationWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class ContentProviderOperationNative {
    private static final String TAG = "ContentProviderOperationNative";

    private ContentProviderOperationNative() {
    }

    @RequiresApi(api = 29)
    public static int getType(ContentProviderOperation contentProviderOperation) {
        try {
            return ContentProviderOperationWrapper.getType(contentProviderOperation);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }
}
