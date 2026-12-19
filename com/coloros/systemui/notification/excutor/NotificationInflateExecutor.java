package com.coloros.systemui.notification.excutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationInflateExecutor {
    private static final NotificationInflateExecutor sInstance = new NotificationInflateExecutor();
    private final ExecutorService mExecutorService = Executors.newSingleThreadExecutor();

    public static NotificationInflateExecutor get() {
        return sInstance;
    }

    public Executor getExecutors() {
        return this.mExecutorService;
    }

    public <T> Future<T> submit(Callable<T> callable) {
        return this.mExecutorService.submit(callable);
    }

    public Future<?> submit(Runnable runnable) {
        return this.mExecutorService.submit(runnable);
    }

    public <T> Future<T> submit(Runnable runnable, T t) {
        return this.mExecutorService.submit(runnable, t);
    }
}
