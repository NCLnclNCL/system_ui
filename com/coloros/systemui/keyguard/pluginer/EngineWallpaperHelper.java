package com.coloros.systemui.keyguard.pluginer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper;
import com.coloros.systemui.keyguard.wallpaper.GaussDrawable;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManager;
import com.coloros.systemui.keyguard.watcher.ColorKeyguardWatcher;

/* JADX INFO: loaded from: classes2.dex */
public class EngineWallpaperHelper extends BaseWallpaperHelper implements ColorKeyguardWatcher.Observer {
    private static final String TAG = "EngineWallpaperHelper";
    private ColorKeyguardWatcher mColorKeyguardWatcher;
    private boolean mEnable;
    private EngineWallpaperInfo mEngineWallpaperInfo;
    private Drawable mGaussDrawable;

    public EngineWallpaperHelper(Context context) {
        super(context);
        this.mColorKeyguardWatcher = ColorKeyguardWatcher.getInstance();
        this.mColorKeyguardWatcher.addCallback((ColorKeyguardWatcher.Observer) this);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public EngineWallpaperInfo getWallpaperInfo() {
        EngineWallpaperInfo engineWallpaperInfo = this.mEngineWallpaperInfo;
        if (engineWallpaperInfo != null) {
            return engineWallpaperInfo;
        }
        this.mEngineWallpaperInfo = new EngineWallpaperInfo();
        return this.mEngineWallpaperInfo;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public Drawable getWallpaper() {
        return this.mGaussDrawable;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnable() {
        return isEnableLockScreen();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnableLockScreen() {
        return !KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public BaseWallpaperHelper.Type type() {
        return BaseWallpaperHelper.Type.Engine;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void enable() {
        super.enable();
        this.mEnable = true;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void disable() {
        super.disable();
        this.mGaussDrawable = null;
        this.mEnable = false;
    }

    @Override // com.coloros.systemui.keyguard.watcher.ColorKeyguardWatcher.Observer
    public void onSetBackground(Drawable drawable) {
        if (drawable == null) {
            this.mGaussDrawable = null;
            if (this.mEnable) {
                KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(false);
                WallpaperColorManager.getInstance().updateWallpaper(null);
            }
        } else if (drawable instanceof BitmapDrawable) {
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            if (bitmap != null && !bitmap.isRecycled()) {
                if (this.mEnable) {
                    KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(KeyguardUtils.isLightWallpaper(bitmap));
                    WallpaperColorManager.getInstance().updateWallpaper(bitmap);
                }
                this.mGaussDrawable = new GaussDrawable(bitmap);
            } else {
                this.mGaussDrawable = null;
                if (this.mEnable) {
                    KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(false);
                    WallpaperColorManager.getInstance().updateWallpaper(null);
                }
            }
        } else {
            this.mGaussDrawable = drawable;
        }
        if (drawable != null) {
            KgdLogUtil.normal(TAG, "drawable : " + drawable.getIntrinsicWidth() + ", " + drawable.getIntrinsicHeight());
        }
        onWallpaperChange(2);
    }
}
