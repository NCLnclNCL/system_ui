package com.coloros.backup.sdk.v2.component.plugin;

import android.util.Log;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class LockManager {
    private static final String TAG = "LockManager";
    private static LockManager sInstance;
    private volatile HashMap<String, BooleanLock> mLockMap = new HashMap<>();

    private LockManager() {
    }

    public static synchronized LockManager getInstance() {
        if (sInstance == null) {
            sInstance = new LockManager();
        }
        return sInstance;
    }

    public static class BooleanLock {
        private final String mKey;
        private boolean mIsOK = false;
        private Object mResult = null;

        public BooleanLock(String str) {
            this.mKey = str;
        }

        public boolean isOK() {
            return this.mIsOK;
        }

        public void setOK(boolean z) {
            this.mIsOK = z;
        }

        public void setResult(Object obj) {
            this.mResult = obj;
        }

        public Object getResult() {
            return this.mResult;
        }

        public String getKey() {
            return this.mKey;
        }

        public int hashCode() {
            return this.mKey.hashCode();
        }
    }

    public BooleanLock applyLock(String... strArr) {
        BooleanLock booleanLock;
        synchronized (this.mLockMap) {
            StringBuilder sb = new StringBuilder();
            for (String str : strArr) {
                sb.append(str);
                sb.append("|");
            }
            String string = sb.toString();
            while (this.mLockMap.containsKey(string)) {
                Log.w(TAG, "applyLock the same lock is used, waitting for release. Lock: " + this.mLockMap.get(string));
                try {
                    this.mLockMap.wait(1000L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            booleanLock = new BooleanLock(string);
            this.mLockMap.put(string, booleanLock);
        }
        return booleanLock;
    }

    public BooleanLock getLock(String... strArr) {
        BooleanLock booleanLock;
        synchronized (this.mLockMap) {
            StringBuilder sb = new StringBuilder();
            for (String str : strArr) {
                sb.append(str);
                sb.append("|");
            }
            booleanLock = this.mLockMap.get(sb.toString());
        }
        return booleanLock;
    }

    public Object waitResult(BooleanLock booleanLock) {
        while (!booleanLock.isOK()) {
            synchronized (booleanLock) {
                try {
                    booleanLock.wait(100L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        Object result = booleanLock.getResult();
        synchronized (this.mLockMap) {
            this.mLockMap.remove(booleanLock.getKey());
            this.mLockMap.notify();
            Log.i(TAG, "waitResult over, release lock: " + booleanLock);
        }
        return result;
    }

    public void notifyLock(BooleanLock booleanLock) {
        if (booleanLock != null) {
            synchronized (booleanLock) {
                booleanLock.setOK(true);
                booleanLock.notify();
            }
        }
    }
}
