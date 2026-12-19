package com.oppo.music.manager;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Message;
import com.oppo.music.utils.MyLog;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class AsyncRequestManager {
    private static final String TAG = "AsyncRequestManager";
    private static final int THREAD_POOL_ALIVE_TIME = 30;
    private static final int THREAD_POOL_CORE_SIZE = 0;
    private static final int THREAD_POOL_MAX_SIZE = 10;
    private static AsyncRequestManager sInstance;
    private Object mLock = new Object();
    private boolean mBlocked = false;
    private Handler mHandler = new RequestHandler();
    private ExecutorService mExecutorService = new ThreadPoolExecutor(0, 10, 30, TimeUnit.SECONDS, new LinkedBlockingQueue(), Executors.defaultThreadFactory(), new ThreadPoolExecutor.DiscardOldestPolicy());

    public interface AsyncRequestListener {
        void onRequestBack(Request request);
    }

    private AsyncRequestManager() {
    }

    public static AsyncRequestManager getInstance() {
        if (sInstance == null) {
            sInstance = new AsyncRequestManager();
        }
        return sInstance;
    }

    public void block() {
        MyLog.d(TAG, "block()");
        synchronized (this.mLock) {
            this.mBlocked = true;
        }
    }

    public void unBlock() {
        MyLog.d(TAG, "unBlock()");
        synchronized (this.mLock) {
            this.mBlocked = false;
            this.mLock.notifyAll();
        }
    }

    public boolean isBlocked() {
        boolean z;
        synchronized (this.mLock) {
            z = this.mBlocked;
        }
        return z;
    }

    public void request(final Request request, final AsyncRequestListener asyncRequestListener) {
        MyLog.d(TAG, String.format("request() request=%s", request));
        if (request != null) {
            request.setFuture(this.mExecutorService.submit(new Runnable() { // from class: com.oppo.music.manager.AsyncRequestManager.1
                @Override // java.lang.Runnable
                public void run() {
                    request.execute();
                    synchronized (AsyncRequestManager.this.mLock) {
                        if (AsyncRequestManager.this.mBlocked) {
                            try {
                                AsyncRequestManager.this.mLock.wait();
                            } catch (InterruptedException unused) {
                                MyLog.w(AsyncRequestManager.TAG, "request() has been interrupted! thread=" + Thread.currentThread().getName());
                            }
                        }
                    }
                    RequestWrap requestWrap = new RequestWrap();
                    requestWrap.mRequest = request;
                    requestWrap.mListener = asyncRequestListener;
                    Message messageObtainMessage = AsyncRequestManager.this.mHandler.obtainMessage(1);
                    messageObtainMessage.obj = requestWrap;
                    AsyncRequestManager.this.mHandler.sendMessage(messageObtainMessage);
                }
            }));
        } else {
            MyLog.e(TAG, "request() parameters are invalid!");
        }
    }

    public void destroy() {
        sInstance = null;
        this.mLock = null;
        this.mBlocked = false;
        this.mHandler.removeCallbacksAndMessages(null);
        this.mHandler = null;
        this.mExecutorService.shutdown();
        this.mExecutorService = null;
    }

    private class RequestWrap {
        public AsyncRequestListener mListener;
        public Request mRequest;

        private RequestWrap() {
        }
    }

    @SuppressLint({"HandlerLeak"})
    private class RequestHandler extends Handler {
        public static final int MSG_REQUEST_BACK = 1;
        private static final String TAG = "RequestHandler";

        private RequestHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what == 1) {
                RequestWrap requestWrap = (RequestWrap) message.obj;
                if (requestWrap != null) {
                    if (requestWrap.mListener != null) {
                        requestWrap.mListener.onRequestBack(requestWrap.mRequest);
                        return;
                    }
                    return;
                }
                MyLog.w(TAG, "handleMessage() msg.obj is empty?");
                return;
            }
            super.handleMessage(message);
        }
    }
}
