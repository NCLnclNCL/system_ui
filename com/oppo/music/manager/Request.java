package com.oppo.music.manager;

import java.util.concurrent.Future;

/* JADX INFO: loaded from: classes.dex */
public abstract class Request {
    protected Future<?> mFuture;

    public abstract void execute();

    public void setFuture(Future<?> future) {
        this.mFuture = future;
    }

    public void cancleRequest() {
        Future<?> future = this.mFuture;
        if (future != null) {
            future.cancel(true);
        }
    }
}
