package com.coloros.systemui.keyguard.wallpaper;

/* JADX INFO: loaded from: classes2.dex */
public class LocalKeyguardWallpaperInfo extends KeyguardWallpaperInfo {
    public static final String DEFINE_LOCAL_PATH = "default";

    @Override // com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo
    public String getFilePath() {
        return DEFINE_LOCAL_PATH;
    }

    public LocalKeyguardWallpaperInfo() {
        this.mType = 0;
        this.mColor = -1;
    }
}
