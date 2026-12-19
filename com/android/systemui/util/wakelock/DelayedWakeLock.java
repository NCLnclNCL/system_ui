package com.android.systemui.util.wakelock;

import android.os.Handler;

/* JADX INFO: loaded from: classes2.dex */
public class DelayedWakeLock implements WakeLock {
    private static final long RELEASE_DELAY_MS = 100;
    private static final String TO_STRING_PREFIX = "[DelayedWakeLock] ";
    private final Handler mHandler;
    private final WakeLock mInner;

    public DelayedWakeLock(Handler handler, WakeLock wakeLock) {
        this.mHandler = handler;
        this.mInner = wakeLock;
    }

    @Override // com.android.systemui.util.wakelock.WakeLock
    public void acquire(String str) {
        this.mInner.acquire(str);
    }

    public /* synthetic */ void lambda$release$0$DelayedWakeLock(String str) {
        this.mInner.release(str);
    }

    @Override // com.android.systemui.util.wakelock.WakeLock
    public void release(final String str) {
        this.mHandler.postDelayed(new Runnable() { // from class: com.android.systemui.util.wakelock.-$$Lambda$DelayedWakeLock$aTG9u0wfrNahXJF_VixBxfvFqfg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$release$0$DelayedWakeLock(str);
            }
        }, 100L);
    }

    @Override // com.android.systemui.util.wakelock.WakeLock
    public Runnable wrap(Runnable runnable) {
        return WakeLock.wrapImpl(this, runnable);
    }

    public String toString() {
        return TO_STRING_PREFIX + this.mInner;
    }
}
