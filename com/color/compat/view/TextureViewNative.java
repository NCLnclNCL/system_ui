package com.color.compat.view;

import android.util.Log;
import android.view.TextureView;
import androidx.annotation.RequiresApi;
import com.color.inner.view.TextureViewWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class TextureViewNative {
    private static final String TAG = "TextureViewNative";

    private TextureViewNative() {
    }

    @RequiresApi(api = 29)
    public static void setCallBackSizeChangeWhenLayerUpdate(TextureView textureView, boolean z) {
        try {
            TextureViewWrapper.setCallBackSizeChangeWhenLayerUpdate(textureView, z);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
