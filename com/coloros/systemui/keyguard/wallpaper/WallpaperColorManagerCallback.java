package com.coloros.systemui.keyguard.wallpaper;

import android.graphics.Rect;

/* JADX INFO: loaded from: classes2.dex */
public interface WallpaperColorManagerCallback {
    Rect getRect();

    void onColorChanged(boolean z, int i);
}
