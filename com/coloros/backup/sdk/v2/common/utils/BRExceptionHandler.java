package com.coloros.backup.sdk.v2.common.utils;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class BRExceptionHandler {
    public static final int FATAL = 0;
    public static final int RETRY = 2;
    public static final int SKIP = 1;
    private ExceptionListener mExceptionListener;
    private ArrayList<Throwable> mThrowables = new ArrayList<>();

    public interface ExceptionListener {
        void uncaughtFatal(Throwable th);

        void uncaughtWarning(Throwable[] thArr);
    }

    public interface RetryCallBack {
        void doRetry();
    }

    public void setExceptionListener(ExceptionListener exceptionListener) {
        this.mExceptionListener = exceptionListener;
    }

    public void catchThrowable(int i, Throwable th, RetryCallBack retryCallBack) {
        if (i != 0) {
            if (i == 1) {
                this.mThrowables.add(th);
                return;
            } else if (i != 2) {
                return;
            }
        }
        ExceptionListener exceptionListener = this.mExceptionListener;
        if (exceptionListener != null) {
            exceptionListener.uncaughtFatal(th);
        }
        if (retryCallBack != null) {
            retryCallBack.doRetry();
        }
    }

    public void catchThrowable(int i, Throwable th) {
        catchThrowable(i, th, null);
    }

    public void reportWarnings() {
        ExceptionListener exceptionListener = this.mExceptionListener;
        if (exceptionListener != null) {
            exceptionListener.uncaughtWarning((Throwable[]) this.mThrowables.toArray(new Throwable[0]));
        }
        this.mThrowables.clear();
    }
}
