package com.color.compat.graphics;

import android.graphics.BitmapFactory;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.graphics.BitmapFactoryWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BitmapFactoryNative {
    private static final String TAG = "BitmapFactoryNative";

    public static class OptionsNative {
        @RequiresApi(api = 29)
        public static boolean getInPostProc(BitmapFactory.Options options) {
            try {
                if (VersionUtils.isQ()) {
                    return BitmapFactoryWrapper.OptionsWrapper.getInPostProc(options);
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(BitmapFactoryNative.TAG, th.toString());
                return false;
            }
        }

        @RequiresApi(api = 29)
        public static void setInPostProc(BitmapFactory.Options options, boolean z) {
            try {
                if (VersionUtils.isQ()) {
                    BitmapFactoryWrapper.OptionsWrapper.setInPostProc(options, z);
                    return;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(BitmapFactoryNative.TAG, th.toString());
            }
        }
    }
}
