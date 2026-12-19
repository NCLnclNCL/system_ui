package com.color.compat.content.res;

import android.content.res.AssetManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.res.AssetManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.MethodName;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefConstructor;

/* JADX INFO: loaded from: classes2.dex */
public class AssetManagerNative {
    private static final String TAG = "AssetManagerNative";
    private static Class<?> TYPE = RefClass.load(AssetManagerNative.class, (Class<?>) AssetManager.class);

    @MethodName(name = "assetManagerRefConstructor", params = {})
    private static RefConstructor<AssetManager> mAssetManagerRefConstructor;

    private AssetManagerNative() {
    }

    @RequiresApi(api = 21)
    public static int addAssetPath(AssetManager assetManager, String str) {
        try {
            if (VersionUtils.isQ()) {
                return AssetManagerWrapper.addAssetPath(assetManager, str);
            }
            if (VersionUtils.isL()) {
                return assetManager.addAssetPath(str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 21)
    public static AssetManager createAssetManager() {
        try {
            if (VersionUtils.isQ()) {
                return AssetManagerWrapper.createAssetManager();
            }
            if (VersionUtils.isL()) {
                return mAssetManagerRefConstructor.newInstance();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
