package com.heytap.instant.upgrade.install;

import android.content.Context;
import android.content.Intent;
import android.util.SparseArray;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/* JADX INFO: loaded from: classes.dex */
class EventResultDispatcher {
    static final String EXTRA_ID = "EventResultDispatcher.EXTRA_ID";
    public static final String EXTRA_LEGACY_STATUS = "android.content.pm.extra.LEGACY_STATUS";
    static final int GENERATE_NEW_ID = Integer.MIN_VALUE;
    private final Object mLock = new Object();
    private final SparseArray<EventResult> mResults = new SparseArray<>();
    private final SparseArray<EventResultObserver> mObservers = new SparseArray<>();
    private int mCounter = -2147483647;

    private class EventResult {
        public final int legacyStatus;

        @Nullable
        public final String message;
        public final int status;

        private EventResult(int i, int i2, @Nullable String str) {
            this.status = i;
            this.legacyStatus = i2;
            this.message = str;
        }
    }

    interface EventResultObserver {
        void onResult(int i, int i2, @Nullable String str);
    }

    class OutOfIdsException extends Exception {
        OutOfIdsException() {
        }
    }

    EventResultDispatcher() {
    }

    int addObserver(int i, @NonNull EventResultObserver eventResultObserver) {
        synchronized (this.mLock) {
            int iIndexOfKey = -1;
            try {
                if (i == Integer.MIN_VALUE) {
                    i = getNewId();
                } else {
                    iIndexOfKey = this.mResults.indexOfKey(i);
                }
                if (iIndexOfKey >= 0) {
                    EventResult eventResultValueAt = this.mResults.valueAt(iIndexOfKey);
                    eventResultObserver.onResult(eventResultValueAt.status, eventResultValueAt.legacyStatus, eventResultValueAt.message);
                    this.mResults.removeAt(iIndexOfKey);
                } else {
                    this.mObservers.put(i, eventResultObserver);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return i;
    }

    public int getNewId() {
        int i;
        synchronized (this.mLock) {
            if (this.mCounter == Integer.MAX_VALUE) {
                throw new OutOfIdsException();
            }
            this.mCounter++;
            i = this.mCounter - 1;
        }
        return i;
    }

    void onEventReceived(@NonNull Context context, @NonNull Intent intent) {
        EventResultObserver eventResultObserverValueAt;
        int i = 0;
        int intExtra = intent.getIntExtra("android.content.pm.extra.STATUS", 0);
        int intExtra2 = intent.getIntExtra(EXTRA_ID, 0);
        String stringExtra = intent.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
        int intExtra3 = intent.getIntExtra(EXTRA_LEGACY_STATUS, 0);
        synchronized (this.mLock) {
            int size = this.mObservers.size();
            while (true) {
                if (i >= size) {
                    eventResultObserverValueAt = null;
                    break;
                } else {
                    if (this.mObservers.keyAt(i) == intExtra2) {
                        eventResultObserverValueAt = this.mObservers.valueAt(i);
                        this.mObservers.removeAt(i);
                        break;
                    }
                    i++;
                }
            }
            if (eventResultObserverValueAt != null) {
                eventResultObserverValueAt.onResult(intExtra, intExtra3, stringExtra);
            } else {
                this.mResults.put(intExtra2, new EventResult(intExtra, intExtra3, stringExtra));
            }
        }
    }

    void removeObserver(int i) {
        synchronized (this.mLock) {
            this.mObservers.delete(i);
        }
    }
}
