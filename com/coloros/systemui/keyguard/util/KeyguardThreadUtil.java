package com.coloros.systemui.keyguard.util;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardThreadUtil {
    private static final String TAG = "ThreadUtil";
    private static final Handler sWorkHandler;
    private static Handler sMainHandler = new Handler(Looper.getMainLooper());
    private static HandlerThread sWorkThread = new HandlerThread("KeyguardWorkerThread");

    static {
        sWorkThread.start();
        sWorkHandler = new Handler(sWorkThread.getLooper());
    }

    private KeyguardThreadUtil() {
    }

    public static Looper getWorkLooper() {
        return sWorkThread.getLooper();
    }

    public static Handler getWorkHandler() {
        return sWorkHandler;
    }

    public static boolean hasSameTaskInWorkLooper(Runnable runnable) {
        return sWorkHandler.hasCallbacks(runnable);
    }

    public static boolean hasSameTaskInMainLooper(Runnable runnable) {
        return sMainHandler.hasCallbacks(runnable);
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

    public static void runOnUiThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            sMainHandler.post(runnable);
        }
    }

    public static void runOnUiThreadAtFront(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            sMainHandler.postAtFrontOfQueue(runnable);
        }
    }

    public static void runOnUiThreadDelay(Runnable runnable, long j) {
        sMainHandler.postDelayed(runnable, j);
    }

    public static void removeCallbacksInUiThread(Runnable runnable) {
        sMainHandler.removeCallbacks(runnable);
    }

    public static Looper getMainLooper() {
        return sMainHandler.getLooper();
    }

    public static Handler getMainHandler() {
        return sMainHandler;
    }
}
