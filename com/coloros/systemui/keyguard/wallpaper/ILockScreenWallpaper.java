package com.coloros.systemui.keyguard.wallpaper;

import android.graphics.drawable.Drawable;
import android.os.UserHandle;

/* JADX INFO: loaded from: classes2.dex */
public interface ILockScreenWallpaper {
    Drawable getDrawable();

    void setCurrentUser(int i);

    void setSelectedUser(UserHandle userHandle);
}
