package com.coloros.systemui.keyguard.watcher;

import android.app.WallpaperColors;
import com.android.systemui.statusbar.policy.CallbackController;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes2.dex */
public class WallpaperChangeWatcher implements CallbackController<Observer> {
    private ConcurrentLinkedQueue<Observer> mObserver;

    public interface Observer {
        default void onWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo) {
        }

        default void onWallpaperColorChange(WallpaperColors wallpaperColors, int i, int i2) {
        }
    }

    private static final class Inner {
        private static final WallpaperChangeWatcher INSTANCE = new WallpaperChangeWatcher();

        private Inner() {
        }
    }

    private WallpaperChangeWatcher() {
        this.mObserver = new ConcurrentLinkedQueue<>();
    }

    public static WallpaperChangeWatcher getInstance() {
        return Inner.INSTANCE;
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(Observer observer) {
        if (observer == null || this.mObserver.contains(observer)) {
            return;
        }
        this.mObserver.add(observer);
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(Observer observer) {
        if (observer == null || !this.mObserver.contains(observer)) {
            return;
        }
        this.mObserver.remove(observer);
    }

    public void dispatchWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onWallpaperChange(keyguardWallpaperInfo);
        }
    }

    public void dispatchWallpaperColorChange(WallpaperColors wallpaperColors, int i, int i2) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onWallpaperColorChange(wallpaperColors, i, i2);
        }
    }
}
