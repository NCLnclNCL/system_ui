package com.coloros.systemui.keyguard.watcher;

import com.android.systemui.statusbar.policy.CallbackController;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialStateWatcher implements CallbackController<Observer> {
    private ConcurrentLinkedQueue<Observer> mObserver;

    public interface Observer {
        default void onBackToKeyguard() {
        }

        default void onPictorialAutoSwitchChange(boolean z) {
        }

        default void onPictorialMainSwitchChange(boolean z) {
        }

        default void onPictorialPreloadViewLoad(boolean z) {
        }

        default void onUnLockKeyguard() {
        }
    }

    private static final class Inner {
        private static final PictorialStateWatcher INSTANCE = new PictorialStateWatcher();

        private Inner() {
        }
    }

    private PictorialStateWatcher() {
        this.mObserver = new ConcurrentLinkedQueue<>();
    }

    public static PictorialStateWatcher getInstance() {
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

    public void dispatchPictorialAutoSwitchChange(boolean z) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onPictorialAutoSwitchChange(z);
        }
    }

    public void dispatchPictorialMainSwitchChange(boolean z) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onPictorialMainSwitchChange(z);
        }
    }

    public void dispatchBackToKeyguard() {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onBackToKeyguard();
        }
    }

    public void dispatchUnLockKeyguard() {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onUnLockKeyguard();
        }
    }

    public void dispatchPictorialPreloadViewLoad(boolean z) {
        Iterator<Observer> it = this.mObserver.iterator();
        while (it.hasNext()) {
            it.next().onPictorialPreloadViewLoad(z);
        }
    }
}
