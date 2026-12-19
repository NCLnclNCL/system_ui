package com.coloros.common.thread;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes2.dex */
public class ThreadManager {
    private static final String TAG = "ThreadManager";
    private static ThreadManager sThreadManager = new ThreadManager();
    private Handler mHandler;
    private HandlerThread mHandlerThread;
    private Handler mMainHandler;
    private ExecutorService mThreadExecutor;

    public static ThreadManager getInstance() {
        return sThreadManager;
    }

    private ThreadManager() {
    }

    public void start() {
        this.mMainHandler = new Handler(Looper.getMainLooper());
        this.mHandlerThread = new HandlerThread(TAG);
        this.mHandlerThread.start();
        if (this.mHandlerThread.getLooper() != null) {
            this.mHandler = new Handler(this.mHandlerThread.getLooper());
        }
    }

    public Handler getMainHandler() {
        return this.mMainHandler;
    }

    public Handler getThreadHandler() {
        return this.mHandler;
    }

    public void postInThread(Runnable runnable) {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.post(runnable);
        }
    }

    public void postInThreadDelay(Runnable runnable, int i) {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.postDelayed(runnable, i);
        }
    }

    public void postInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            this.mMainHandler.post(runnable);
        }
    }

    public void initThreadPool(int i) {
        if (this.mThreadExecutor == null) {
            this.mThreadExecutor = Executors.newFixedThreadPool(i);
        }
    }

    public void initThreadPool() {
        if (this.mThreadExecutor == null) {
            this.mThreadExecutor = Executors.newFixedThreadPool(3);
        }
    }

    public void postInTheadPool(Runnable runnable) {
        initThreadPool();
        this.mThreadExecutor.execute(runnable);
    }
}
