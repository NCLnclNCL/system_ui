package com.coloros.systemui.navbar.utils;

import android.os.Handler;
import android.os.SystemClock;

/* JADX INFO: loaded from: classes2.dex */
public class DelaySyncUtil {
    private Runnable mCallback;
    private final long mDelayDuration;
    private final Handler mHandler;
    private long mLastSyncTime;
    private boolean mHasStarted = false;
    private boolean mHasScheduled = false;
    private Runnable mRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.utils.-$$Lambda$DelaySyncUtil$JectU9YV9y9sEtSSdeHTfQOkJxo
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.syncCallback();
        }
    };

    public DelaySyncUtil(Handler handler, long j) {
        this.mHandler = handler;
        this.mDelayDuration = j;
    }

    public void addCallback(final Runnable runnable) {
        this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.navbar.utils.-$$Lambda$DelaySyncUtil$ZMucB1JFjNTEbsGQMVOH2hlHVwE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addCallback$0$DelaySyncUtil(runnable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: scheduleCallback, reason: merged with bridge method [inline-methods] */
    public void lambda$addCallback$0$DelaySyncUtil(Runnable runnable) {
        this.mCallback = runnable;
        if (!this.mHasStarted) {
            this.mHasStarted = true;
            syncCallback();
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis() - this.mLastSyncTime;
        long jAbs = Math.abs(jUptimeMillis);
        long j = this.mDelayDuration;
        if (jAbs >= j) {
            if (this.mHandler.hasCallbacks(this.mRunnable)) {
                this.mHandler.removeCallbacks(this.mRunnable);
            }
            syncCallback();
        } else {
            if (this.mHasScheduled) {
                return;
            }
            this.mHandler.postDelayed(this.mRunnable, j - jUptimeMillis);
            this.mHasScheduled = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncCallback() {
        this.mHasScheduled = false;
        this.mCallback.run();
        this.mLastSyncTime = SystemClock.uptimeMillis();
    }
}
