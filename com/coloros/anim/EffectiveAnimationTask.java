package com.coloros.anim;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import androidx.annotation.Nullable;
import com.coloros.anim.utils.ColorLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveAnimationTask<T> {
    public static Executor EXECUTOR = Executors.newCachedThreadPool();
    private static final int MSG_ON_RESULT = 1001;
    private final Set<EffectiveAnimationListener<Throwable>> failureListeners;
    private final Handler mHandler;

    @Nullable
    private volatile EffectiveAnimationResult<T> result;
    private final Set<EffectiveAnimationListener<T>> successListeners;

    public EffectiveAnimationTask(Callable<EffectiveAnimationResult<T>> callable) {
        this(callable, false);
    }

    EffectiveAnimationTask(Callable<EffectiveAnimationResult<T>> callable, boolean z) {
        this.successListeners = new LinkedHashSet(1);
        this.failureListeners = new LinkedHashSet(1);
        this.mHandler = new Handler(Looper.getMainLooper()) { // from class: com.coloros.anim.EffectiveAnimationTask.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                if (message.what != 1001) {
                    return;
                }
                EffectiveAnimationTask.this.notifyListenersInMainThread();
            }
        };
        this.result = null;
        if (z) {
            try {
                setResult(callable.call());
                return;
            } catch (Throwable th) {
                setResult(new EffectiveAnimationResult<>(th));
                return;
            }
        }
        EXECUTOR.execute(new EffectiveFutureTask(callable));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setResult(@Nullable EffectiveAnimationResult<T> effectiveAnimationResult) {
        if (this.result != null) {
            throw new IllegalStateException("A task may only be set once.");
        }
        this.result = effectiveAnimationResult;
        ColorLog.i("Load anim composition done,setting result!!!");
        notifyListeners();
    }

    public synchronized EffectiveAnimationTask<T> addListener(EffectiveAnimationListener<T> effectiveAnimationListener) {
        if (this.result != null && this.result.getValue() != null) {
            ColorLog.i("EffectiveAnimationTask addListener listener.onResult");
            effectiveAnimationListener.onResult(this.result.getValue());
            return this;
        }
        this.successListeners.add(effectiveAnimationListener);
        return this;
    }

    public synchronized EffectiveAnimationTask<T> removeListener(EffectiveAnimationListener<T> effectiveAnimationListener) {
        this.successListeners.remove(effectiveAnimationListener);
        return this;
    }

    public synchronized EffectiveAnimationTask<T> addFailureListener(EffectiveAnimationListener<Throwable> effectiveAnimationListener) {
        if (this.result != null && this.result.getException() != null) {
            effectiveAnimationListener.onResult(this.result.getException());
            return this;
        }
        this.failureListeners.add(effectiveAnimationListener);
        return this;
    }

    public synchronized EffectiveAnimationTask<T> removeFailureListener(EffectiveAnimationListener<Throwable> effectiveAnimationListener) {
        this.failureListeners.remove(effectiveAnimationListener);
        return this;
    }

    private void notifyListeners() {
        Message messageObtainMessage = this.mHandler.obtainMessage(1001);
        messageObtainMessage.setAsynchronous(true);
        this.mHandler.sendMessageAtFrontOfQueue(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyListenersInMainThread() {
        boolean z = Looper.getMainLooper() == Looper.myLooper();
        if (this.result == null || !z) {
            return;
        }
        EffectiveAnimationResult<T> effectiveAnimationResult = this.result;
        if (effectiveAnimationResult.getValue() != null) {
            notifySuccessListeners(effectiveAnimationResult.getValue());
        } else {
            notifyFailureListeners(effectiveAnimationResult.getException());
        }
    }

    private synchronized void notifySuccessListeners(T t) {
        Iterator it = new ArrayList(this.successListeners).iterator();
        while (it.hasNext()) {
            ((EffectiveAnimationListener) it.next()).onResult(t);
        }
    }

    private synchronized void notifyFailureListeners(Throwable th) {
        ArrayList arrayList = new ArrayList(this.failureListeners);
        if (arrayList.isEmpty()) {
            Log.w(L.TAG, "EffectiveAnimation encountered an error but no failure listener was added.", th);
            return;
        }
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            ((EffectiveAnimationListener) it.next()).onResult(th);
        }
    }

    private class EffectiveFutureTask extends FutureTask<EffectiveAnimationResult<T>> {
        EffectiveFutureTask(Callable<EffectiveAnimationResult<T>> callable) {
            super(callable);
        }

        @Override // java.util.concurrent.FutureTask
        protected void done() {
            if (isCancelled()) {
                return;
            }
            try {
                EffectiveAnimationTask.this.setResult(get());
            } catch (InterruptedException | ExecutionException e) {
                EffectiveAnimationTask.this.setResult(new EffectiveAnimationResult(e));
            }
        }
    }
}
