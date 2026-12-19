package com.coloros.systemui.keyguard.wallpaper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class KeyguardWallpaperInfo {
    public static final int KEYGUARD_TEXT_DEFAULT_COLOR_WHITE = -1;
    private static final String TAG = "KeyguardWallpaperInfo";
    public static final int WALLPAPER_TYPE_ENGINE = 2;
    public static final int WALLPAPER_TYPE_LOCAL = 0;
    public static final int WALLPAPER_TYPE_PICTORIAL = 1;
    public int mType = 0;
    protected int mColor = -1;

    public abstract String getFilePath();

    public boolean isLocalType() {
        return this.mType == 0;
    }

    public boolean isPictorialType() {
        return this.mType == 1;
    }

    public boolean isEngineType() {
        return this.mType == 2;
    }

    public int getColor() {
        return this.mColor;
    }

    public KeyguardWallpaperInfo setColor(Integer num) {
        if (num != null) {
            this.mColor = num.intValue();
        }
        return this;
    }
}
