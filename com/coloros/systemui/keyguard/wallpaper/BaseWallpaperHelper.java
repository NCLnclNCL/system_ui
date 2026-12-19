package com.coloros.systemui.keyguard.wallpaper;

import android.app.WallpaperColors;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import com.android.internal.telephony.IccCardConstants;

/* JADX INFO: loaded from: classes2.dex */
public abstract class BaseWallpaperHelper implements OnWallpaperChangeListener {
    protected Context mContext;
    protected Handler mHandler = new Handler(Looper.getMainLooper());
    protected OnWallpaperChangeListener mWallpaperChangeListener;

    protected enum Type {
        Local,
        Engine,
        Pictorial
    }

    public void disable() {
    }

    public void enable() {
    }

    public abstract Drawable getWallpaper();

    public abstract KeyguardWallpaperInfo getWallpaperInfo();

    public void hide() {
    }

    public abstract boolean isEnable();

    public abstract boolean isEnableLockScreen();

    public void onSimStateChange(IccCardConstants.State state) {
    }

    public void onUserUnlock() {
    }

    public void show() {
    }

    public abstract Type type();

    public BaseWallpaperHelper(Context context) {
        this.mContext = context;
    }

    public void setWallpaperChangeListener(OnWallpaperChangeListener onWallpaperChangeListener) {
        this.mWallpaperChangeListener = onWallpaperChangeListener;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.OnWallpaperChangeListener
    public void onWallpaperChange(int i) {
        OnWallpaperChangeListener onWallpaperChangeListener = this.mWallpaperChangeListener;
        if (onWallpaperChangeListener != null) {
            onWallpaperChangeListener.onWallpaperChange(i);
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.OnWallpaperChangeListener
    public void onWallpaperColorChange(WallpaperColors wallpaperColors, int i, int i2) {
        OnWallpaperChangeListener onWallpaperChangeListener = this.mWallpaperChangeListener;
        if (onWallpaperChangeListener != null) {
            onWallpaperChangeListener.onWallpaperColorChange(wallpaperColors, i, i2);
        }
    }
}
