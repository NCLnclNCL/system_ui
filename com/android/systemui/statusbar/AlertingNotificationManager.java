package com.android.systemui.statusbar;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.ArrayMap;
import android.util.ArraySet;
import android.util.Log;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Stream;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AlertingNotificationManager implements NotificationLifetimeExtender {
    private static final String TAG = "AlertNotifManager";
    protected int mAutoDismissNotificationDecay;
    protected int mMinimumDisplayTime;
    protected NotificationLifetimeExtender.NotificationSafeToRemoveCallback mNotificationLifetimeFinishedCallback;
    protected final Clock mClock = new Clock();
    protected final ArrayMap<String, AlertEntry> mAlertEntries = new ArrayMap<>();
    protected final ArraySet<NotificationEntry> mExtendedLifetimeAlertEntries = new ArraySet<>();

    @VisibleForTesting
    public Handler mHandler = new Handler(Looper.getMainLooper());

    public abstract int getContentFlag();

    protected abstract void onAlertEntryAdded(AlertEntry alertEntry);

    protected abstract void onAlertEntryRemoved(AlertEntry alertEntry);

    public void showNotification(NotificationEntry notificationEntry) {
        if (Log.isLoggable(TAG, 2)) {
            Log.v(TAG, "showNotification");
        }
        addAlertEntry(notificationEntry);
        updateNotification(notificationEntry.key, true);
        notificationEntry.setInterruption();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationStatisticUtil.updateHeadsUs(notificationEntry.notification);
        }
    }

    public boolean removeNotification(String str, boolean z) {
        if (Log.isLoggable(TAG, 2)) {
            Log.v(TAG, "removeNotification");
        }
        AlertEntry alertEntry = this.mAlertEntries.get(str);
        if (alertEntry == null) {
            return true;
        }
        if (z || canRemoveImmediately(str)) {
            removeAlertEntry(str);
            return true;
        }
        alertEntry.removeAsSoonAsPossible();
        return false;
    }

    public void updateNotification(String str, boolean z) {
        if (Log.isLoggable(TAG, 2)) {
            Log.v(TAG, "updateNotification");
        }
        AlertEntry alertEntry = this.mAlertEntries.get(str);
        if (alertEntry == null) {
            return;
        }
        alertEntry.mEntry.sendAccessibilityEvent(2048);
        if (z) {
            alertEntry.updateEntry(true);
        }
    }

    public void releaseAllImmediately() {
        if (Log.isLoggable(TAG, 2)) {
            Log.v(TAG, "releaseAllImmediately");
        }
        Iterator it = new ArraySet(this.mAlertEntries.keySet()).iterator();
        while (it.hasNext()) {
            removeAlertEntry((String) it.next());
        }
    }

    public NotificationEntry getEntry(String str) {
        AlertEntry alertEntry = this.mAlertEntries.get(str);
        if (alertEntry != null) {
            return alertEntry.mEntry;
        }
        return null;
    }

    public Stream<NotificationEntry> getAllEntries() {
        return this.mAlertEntries.values().stream().map(new Function() { // from class: com.android.systemui.statusbar.-$$Lambda$AlertingNotificationManager$p-A8-yzC_BK0PtkudKAmBZE-xfo
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((AlertingNotificationManager.AlertEntry) obj).mEntry;
            }
        });
    }

    public boolean hasNotifications() {
        return !this.mAlertEntries.isEmpty();
    }

    public boolean isAlerting(String str) {
        return this.mAlertEntries.containsKey(str);
    }

    protected final void addAlertEntry(NotificationEntry notificationEntry) {
        AlertEntry alertEntryCreateAlertEntry = createAlertEntry();
        alertEntryCreateAlertEntry.setEntry(notificationEntry);
        this.mAlertEntries.put(notificationEntry.key, alertEntryCreateAlertEntry);
        onAlertEntryAdded(alertEntryCreateAlertEntry);
        notificationEntry.sendAccessibilityEvent(2048);
    }

    protected final void removeAlertEntry(String str) {
        AlertEntry alertEntry = this.mAlertEntries.get(str);
        if (alertEntry == null) {
            return;
        }
        NotificationEntry notificationEntry = alertEntry.mEntry;
        this.mAlertEntries.remove(str);
        onAlertEntryRemoved(alertEntry);
        notificationEntry.sendAccessibilityEvent(2048);
        alertEntry.reset();
        if (this.mExtendedLifetimeAlertEntries.contains(notificationEntry)) {
            NotificationLifetimeExtender.NotificationSafeToRemoveCallback notificationSafeToRemoveCallback = this.mNotificationLifetimeFinishedCallback;
            if (notificationSafeToRemoveCallback != null) {
                notificationSafeToRemoveCallback.onSafeToRemove(str);
            }
            this.mExtendedLifetimeAlertEntries.remove(notificationEntry);
        }
    }

    protected AlertEntry createAlertEntry() {
        return new AlertEntry();
    }

    protected boolean canRemoveImmediately(String str) {
        AlertEntry alertEntry = this.mAlertEntries.get(str);
        return alertEntry == null || alertEntry.wasShownLongEnough() || alertEntry.mEntry.isRowDismissed();
    }

    @Override // com.android.systemui.statusbar.NotificationLifetimeExtender
    public void setCallback(NotificationLifetimeExtender.NotificationSafeToRemoveCallback notificationSafeToRemoveCallback) {
        this.mNotificationLifetimeFinishedCallback = notificationSafeToRemoveCallback;
    }

    @Override // com.android.systemui.statusbar.NotificationLifetimeExtender
    public boolean shouldExtendLifetime(NotificationEntry notificationEntry) {
        return !canRemoveImmediately(notificationEntry.key);
    }

    @Override // com.android.systemui.statusbar.NotificationLifetimeExtender
    public void setShouldManageLifetime(NotificationEntry notificationEntry, boolean z) {
        if (z) {
            this.mExtendedLifetimeAlertEntries.add(notificationEntry);
            this.mAlertEntries.get(notificationEntry.key).removeAsSoonAsPossible();
        } else {
            this.mExtendedLifetimeAlertEntries.remove(notificationEntry);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public class AlertEntry implements Comparable<AlertEntry> {
        public long mEarliestRemovaltime;
        public NotificationEntry mEntry;
        public long mPostTime;
        protected Runnable mRemoveAlertRunnable;

        protected boolean isSticky() {
            return false;
        }

        protected AlertEntry() {
        }

        public /* synthetic */ void lambda$setEntry$0$AlertingNotificationManager$AlertEntry(NotificationEntry notificationEntry) {
            AlertingNotificationManager.this.removeAlertEntry(notificationEntry.key);
        }

        public void setEntry(final NotificationEntry notificationEntry) {
            setEntry(notificationEntry, new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$AlertingNotificationManager$AlertEntry$H0BO9fDKgUoiMeVuexcatZzpMyY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setEntry$0$AlertingNotificationManager$AlertEntry(notificationEntry);
                }
            });
        }

        public void setEntry(NotificationEntry notificationEntry, Runnable runnable) {
            this.mEntry = notificationEntry;
            this.mRemoveAlertRunnable = runnable;
            this.mPostTime = calculatePostTime();
            updateEntry(true);
        }

        public void updateEntry(boolean z) {
            if (Log.isLoggable(AlertingNotificationManager.TAG, 2)) {
                Log.v(AlertingNotificationManager.TAG, "updateEntry");
            }
            long jCurrentTimeMillis = AlertingNotificationManager.this.mClock.currentTimeMillis();
            this.mEarliestRemovaltime = ((long) AlertingNotificationManager.this.mMinimumDisplayTime) + jCurrentTimeMillis;
            if (z) {
                this.mPostTime = Math.max(this.mPostTime, jCurrentTimeMillis);
            }
            removeAutoRemovalCallbacks();
            if (isSticky()) {
                return;
            }
            AlertingNotificationManager.this.mHandler.postDelayed(this.mRemoveAlertRunnable, Math.max(calculateFinishTime() - jCurrentTimeMillis, AlertingNotificationManager.this.mMinimumDisplayTime));
        }

        public boolean wasShownLongEnough() {
            return this.mEarliestRemovaltime < AlertingNotificationManager.this.mClock.currentTimeMillis();
        }

        @Override // java.lang.Comparable
        public int compareTo(AlertEntry alertEntry) {
            long j = this.mPostTime;
            long j2 = alertEntry.mPostTime;
            if (j < j2) {
                return 1;
            }
            if (j == j2) {
                return this.mEntry.key.compareTo(alertEntry.mEntry.key);
            }
            return -1;
        }

        public void reset() {
            this.mEntry = null;
            removeAutoRemovalCallbacks();
            this.mRemoveAlertRunnable = null;
        }

        public void removeAutoRemovalCallbacks() {
            if (this.mRemoveAlertRunnable != null) {
                AlertingNotificationManager.this.mHandler.removeCallbacks(this.mRemoveAlertRunnable);
            }
        }

        public void removeAsSoonAsPossible() {
            if (this.mRemoveAlertRunnable != null) {
                removeAutoRemovalCallbacks();
                AlertingNotificationManager.this.mHandler.postDelayed(this.mRemoveAlertRunnable, this.mEarliestRemovaltime - AlertingNotificationManager.this.mClock.currentTimeMillis());
            }
        }

        protected long calculatePostTime() {
            return AlertingNotificationManager.this.mClock.currentTimeMillis();
        }

        protected long calculateFinishTime() {
            return this.mPostTime + ((long) AlertingNotificationManager.this.mAutoDismissNotificationDecay);
        }
    }

    protected static final class Clock {
        protected Clock() {
        }

        public long currentTimeMillis() {
            return SystemClock.elapsedRealtime();
        }
    }
}
