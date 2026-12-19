package com.coloros.systemui.aod.aodclock.util;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

/* JADX INFO: loaded from: classes2.dex */
public class AodThreadUtil {
    private static final Handler sWorkHandler;
    private static HandlerThread sWorkThread = new HandlerThread("AodWorkerThread");

    static {
        sWorkThread.start();
        sWorkHandler = new Handler(sWorkThread.getLooper());
    }

    private AodThreadUtil() {
    }

    public static void runOnWorkThread(Runnable runnable) {
        if (Looper.myLooper() == sWorkThread.getLooper()) {
            runnable.run();
        } else {
            sWorkHandler.post(runnable);
        }
    }

    public static void runOnWorkThreadDelay(Runnable runnable, long j) {
        sWorkHandler.postDelayed(runnable, j);
    }

    public static void removeCallbacksInWorkThread(Runnable runnable) {
        sWorkHandler.removeCallbacks(runnable);
    }

    public static boolean hasCallbacksInWorkThread(Runnable runnable) {
        return sWorkHandler.hasCallbacks(runnable);
    }
}
