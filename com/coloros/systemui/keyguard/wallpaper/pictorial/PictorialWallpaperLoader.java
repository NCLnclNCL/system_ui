package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.text.TextUtils;
import com.coloros.systemui.keyguard.util.FileUtils;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.GaussDrawable;
import com.coloros.systemui.keyguard.wallpaper.PubResource;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialWallpaperLoader {
    private static final String TAG = "PictorialWallpaperLoader";

    public interface WallpaperLoadListener {
        void onLoadWallpaperFinished(WallpaperLoadRequest wallpaperLoadRequest, GaussDrawable gaussDrawable);
    }

    private static class HolderInnerClass {
        private static final PictorialWallpaperLoader INSTANCE = new PictorialWallpaperLoader();

        private HolderInnerClass() {
        }
    }

    private PictorialWallpaperLoader() {
    }

    public static PictorialWallpaperLoader getInstance() {
        return HolderInnerClass.INSTANCE;
    }

    public static WallpaperLoadRequest createWallpaperRequest() {
        return new WallpaperLoadRequest();
    }

    public boolean loadWallpaper(Context context, WallpaperLoadRequest wallpaperLoadRequest, WallpaperLoadListener wallpaperLoadListener) {
        if (context == null) {
            KgdLogUtil.wraning(TAG, "loadWallpaper, context = null");
            return false;
        }
        if (wallpaperLoadRequest == null) {
            KgdLogUtil.wraning(TAG, "loadWallpaper, request = null");
            return false;
        }
        if (wallpaperLoadRequest.isSync()) {
            GaussDrawable gaussDrawableProcessLoadWallpaperRequest = processLoadWallpaperRequest(context, wallpaperLoadRequest);
            StringBuilder sb = new StringBuilder();
            sb.append("loadWallpaper, isSuccess = ");
            sb.append(gaussDrawableProcessLoadWallpaperRequest != null);
            KgdLogUtil.normal(TAG, sb.toString());
            if (wallpaperLoadListener != null) {
                wallpaperLoadListener.onLoadWallpaperFinished(wallpaperLoadRequest, gaussDrawableProcessLoadWallpaperRequest);
            }
        } else {
            KeyguardThreadUtil.runOnWorkThread(new WallpaperALTask(context, wallpaperLoadRequest, wallpaperLoadListener));
        }
        return true;
    }

    public GaussDrawable loadWallpaperSync(Context context, PictorialWallpaperInfo pictorialWallpaperInfo, boolean z) {
        if (context == null) {
            throw new IllegalStateException("why context is null? why? why? check it quickly!");
        }
        if (pictorialWallpaperInfo == null) {
            return null;
        }
        return processLoadWallpaperRequest(context, createWallpaperRequest().setGauss(z).setSync(true).setPictorialWallpaperInfo(pictorialWallpaperInfo));
    }

    public GaussDrawable processLoadWallpaperRequest(Context context, WallpaperLoadRequest wallpaperLoadRequest) {
        GaussDrawable gaussDrawable = null;
        if (wallpaperLoadRequest == null) {
            return null;
        }
        KgdLogUtil.normal(TAG, "processLoadWallpaperRequest Filepath " + wallpaperLoadRequest.getCacheKey());
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        wallpaperLoadRequest.getWallpaper(context, options);
        int i = options.outWidth;
        int i2 = options.outHeight;
        Bitmap bitmapFetchOneFromRecycleBin = PubResource.fetchOneFromRecycleBin();
        if (bitmapFetchOneFromRecycleBin != null && bitmapFetchOneFromRecycleBin.getWidth() >= i && bitmapFetchOneFromRecycleBin.getHeight() >= i2) {
            options.inMutable = true;
            options.inBitmap = bitmapFetchOneFromRecycleBin;
        }
        options.inJustDecodeBounds = false;
        Bitmap wallpaper = wallpaperLoadRequest.getWallpaper(context, options);
        if (wallpaper != null) {
            gaussDrawable = new GaussDrawable(wallpaper);
            if (wallpaperLoadRequest.isGauss()) {
                gaussDrawable.initGauss();
            }
            KgdLogUtil.normal(TAG, "processLoadWallpaperRequest,src is not null!");
        }
        return gaussDrawable;
    }

    private class WallpaperALTask implements Runnable {
        private Context mContext;
        private WallpaperLoadListener mListener;
        private WallpaperLoadRequest mRequest;

        WallpaperALTask(Context context, WallpaperLoadRequest wallpaperLoadRequest, WallpaperLoadListener wallpaperLoadListener) {
            this.mContext = context;
            this.mRequest = wallpaperLoadRequest;
            this.mListener = wallpaperLoadListener;
        }

        @Override // java.lang.Runnable
        public void run() {
            GaussDrawable gaussDrawableProcessLoadWallpaperRequest = PictorialWallpaperLoader.this.processLoadWallpaperRequest(this.mContext, this.mRequest);
            WallpaperLoadListener wallpaperLoadListener = this.mListener;
            if (wallpaperLoadListener != null) {
                wallpaperLoadListener.onLoadWallpaperFinished(this.mRequest, gaussDrawableProcessLoadWallpaperRequest);
            }
        }
    }

    public static class WallpaperLoadRequest {
        private boolean mGauss;
        private boolean mSync;
        private PictorialWallpaperInfo mWallpaperInfo;

        private WallpaperLoadRequest() {
        }

        public WallpaperLoadRequest setSync(boolean z) {
            this.mSync = z;
            return this;
        }

        public WallpaperLoadRequest setGauss(boolean z) {
            this.mGauss = z;
            return this;
        }

        public boolean isSync() {
            return this.mSync;
        }

        public boolean isGauss() {
            return this.mGauss;
        }

        public PictorialWallpaperInfo getPictorialWallpaperInfo() {
            return this.mWallpaperInfo;
        }

        public WallpaperLoadRequest setPictorialWallpaperInfo(PictorialWallpaperInfo pictorialWallpaperInfo) {
            this.mWallpaperInfo = pictorialWallpaperInfo;
            return this;
        }

        public String getCacheKey() {
            PictorialWallpaperInfo pictorialWallpaperInfo = this.mWallpaperInfo;
            return pictorialWallpaperInfo != null ? pictorialWallpaperInfo.getFilePath() : PictorialWallpaperInfo.NULL;
        }

        public Bitmap getWallpaper(Context context, BitmapFactory.Options options) {
            PictorialWallpaperInfo pictorialWallpaperInfo;
            Uri fileUri;
            if (context == null || (pictorialWallpaperInfo = this.mWallpaperInfo) == null || (fileUri = pictorialWallpaperInfo.getFileUri()) == null) {
                return null;
            }
            String strValueOf = String.valueOf(fileUri);
            if (TextUtils.isEmpty(strValueOf) || PictorialWallpaperInfo.NULL.equals(strValueOf)) {
                return null;
            }
            int drawableID = PictorialWallpaperInfo.getDrawableID(strValueOf);
            if (drawableID != -1) {
                Resources pictorialResources = PictorialMediator.getInstance(context).getPictorialResources();
                if (pictorialResources == null) {
                    return null;
                }
                return FileUtils.getBitmapFromFile(pictorialResources, drawableID, options);
            }
            return FileUtils.getBitmapFromUri(context, fileUri, options);
        }
    }
}
