package com.coloros.systemui.keyguard.pluginer;

import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;

/* JADX INFO: loaded from: classes2.dex */
public class EngineWallpaperInfo extends KeyguardWallpaperInfo {
    private static final String DEFINE_ENGINE_PATH = "engine";

    @Override // com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo
    public String getFilePath() {
        return DEFINE_ENGINE_PATH;
    }

    public EngineWallpaperInfo() {
        this.mType = 2;
        this.mColor = -1;
    }
}
