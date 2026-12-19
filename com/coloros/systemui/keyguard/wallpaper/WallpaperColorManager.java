package com.coloros.systemui.keyguard.wallpaper;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.util.Log;
import androidx.core.view.ViewCompat;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.ref.WeakReference;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class WallpaperColorManager {
    private static final float SCALE_RATE = 0.25f;
    private static final String TAG = "WallpaperColorManager";
    private static volatile WallpaperColorManager sInstance;
    private Bitmap mCurrentWallpaper;
    private ArrayList<WeakReference<WallpaperColorManagerCallback>> mCallbacks = new ArrayList<>();
    private Matrix mScaleMatrix = new Matrix();

    private int getSuggestColor(boolean z) {
        if (z) {
            return ViewCompat.MEASURED_STATE_MASK;
        }
        return -1;
    }

    public static WallpaperColorManager getInstance() {
        if (sInstance == null) {
            synchronized (WallpaperColorManager.class) {
                if (sInstance == null) {
                    sInstance = new WallpaperColorManager();
                }
            }
        }
        return sInstance;
    }

    private WallpaperColorManager() {
        this.mScaleMatrix.postScale(0.25f, 0.25f);
    }

    public synchronized void registerCallback(WallpaperColorManagerCallback wallpaperColorManagerCallback) {
        KgdLogUtil.normal(TAG, "registerCallback " + wallpaperColorManagerCallback);
        if (wallpaperColorManagerCallback == null) {
            Log.w(TAG, "can't register a null listener");
            return;
        }
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            if (this.mCallbacks.get(i).get() == wallpaperColorManagerCallback) {
                Log.w(TAG, "already add a same listener");
                return;
            }
        }
        this.mCallbacks.add(new WeakReference<>(wallpaperColorManagerCallback));
        removeCallback(null);
        sendUpdates(wallpaperColorManagerCallback);
    }

    public synchronized void removeCallback(WallpaperColorManagerCallback wallpaperColorManagerCallback) {
        KgdLogUtil.normal(TAG, "removeCallback " + wallpaperColorManagerCallback);
        for (int size = this.mCallbacks.size() + (-1); size >= 0; size--) {
            if (this.mCallbacks.get(size).get() == wallpaperColorManagerCallback) {
                this.mCallbacks.remove(size);
            }
        }
    }

    private void sendUpdates(final WallpaperColorManagerCallback wallpaperColorManagerCallback) {
        if (wallpaperColorManagerCallback != null) {
            Bitmap bitmap = this.mCurrentWallpaper;
            if (bitmap != null && !bitmap.isRecycled()) {
                KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$WallpaperColorManager$N1G3Dk4FqqrTD1cOUowoz9KvwYw
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$sendUpdates$1$WallpaperColorManager(wallpaperColorManagerCallback);
                    }
                });
                return;
            } else {
                KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$WallpaperColorManager$RRlzQ6crP_pRPgQk6b1nkXbTATg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$sendUpdates$2$WallpaperColorManager(wallpaperColorManagerCallback);
                    }
                });
                return;
            }
        }
        Log.w(TAG, "the callback is null");
    }

    public /* synthetic */ void lambda$sendUpdates$1$WallpaperColorManager(final WallpaperColorManagerCallback wallpaperColorManagerCallback) {
        Rect rect = new Rect(wallpaperColorManagerCallback.getRect());
        rect.scale(0.25f);
        final boolean zIsLightWallpaper = KeyguardUtils.isLightWallpaper(this.mCurrentWallpaper, rect);
        KgdLogUtil.normal(TAG, "onColorChanged " + wallpaperColorManagerCallback + " isLight = " + zIsLightWallpaper);
        KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$WallpaperColorManager$83SxuCrtw90VBJnIJYNmQxrU-WA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$0$WallpaperColorManager(wallpaperColorManagerCallback, zIsLightWallpaper);
            }
        });
    }

    public /* synthetic */ void lambda$null$0$WallpaperColorManager(WallpaperColorManagerCallback wallpaperColorManagerCallback, boolean z) {
        wallpaperColorManagerCallback.onColorChanged(z, getSuggestColor(z));
    }

    public /* synthetic */ void lambda$sendUpdates$2$WallpaperColorManager(WallpaperColorManagerCallback wallpaperColorManagerCallback) {
        wallpaperColorManagerCallback.onColorChanged(false, getSuggestColor(false));
    }

    public void updateWallpaper(Bitmap bitmap) {
        if (bitmap == null) {
            this.mCurrentWallpaper = null;
        } else {
            this.mCurrentWallpaper = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), this.mScaleMatrix, true);
        }
        handleWallpaperChanged();
    }

    private synchronized void handleWallpaperChanged() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            WallpaperColorManagerCallback wallpaperColorManagerCallback = this.mCallbacks.get(i).get();
            if (wallpaperColorManagerCallback != null) {
                sendUpdates(wallpaperColorManagerCallback);
            }
        }
    }
}
