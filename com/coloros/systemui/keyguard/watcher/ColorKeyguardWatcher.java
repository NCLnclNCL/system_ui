package com.coloros.systemui.keyguard.watcher;

import android.graphics.drawable.Drawable;
import com.android.systemui.statusbar.policy.CallbackController;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardWatcher implements CallbackController<Observer> {
    private ConcurrentLinkedQueue<Observer> mObserver;

    public interface Observer {
        default void onColorKeyguardLoad(boolean z) {
        }

        default void onSetBackground(Drawable drawable) {
        }
    }

    private static final class Inner {
        private static final ColorKeyguardWatcher INSTANCE = new ColorKeyguardWatcher();

        private Inner() {
        }
    }

    private ColorKeyguardWatcher() {
        this.mObserver = new ConcurrentLinkedQueue<>();
    }

    public static ColorKeyguardWatcher getInstance() {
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

    public void dispatchColorKeyguardLoad(boolean z) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onColorKeyguardLoad(z);
        }
    }

    public void dispatchSetBackground(Drawable drawable) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onSetBackground(drawable);
        }
    }
}
