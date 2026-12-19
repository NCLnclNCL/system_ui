package com.color.compat.os;

import android.os.Parcel;
import android.util.ArraySet;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.ParcelWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ParcelNative {
    private static final String TAG = "ParcelNative";

    private ParcelNative() {
    }

    @RequiresApi(api = 21)
    public static final String[] readStringArray(Parcel parcel) {
        try {
            if (VersionUtils.isQ()) {
                return ParcelWrapper.readStringArray(parcel);
            }
            if (VersionUtils.isL()) {
                return parcel.readStringArray();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static ArraySet<? extends Object> readArraySet(Parcel parcel, ClassLoader classLoader) {
        return ParcelWrapper.readArraySet(parcel, classLoader);
    }

    @RequiresApi(api = 29)
    public static void writeArraySet(Parcel parcel, ArraySet<? extends Object> arraySet) {
        ParcelWrapper.writeArraySet(parcel, arraySet);
    }
}
