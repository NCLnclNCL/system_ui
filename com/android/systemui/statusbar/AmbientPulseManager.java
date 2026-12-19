package com.android.systemui.statusbar;

import android.content.Context;
import android.content.res.Resources;
import android.util.ArraySet;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import java.util.Iterator;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class AmbientPulseManager extends AlertingNotificationManager {

    @VisibleForTesting
    protected long mExtensionTime;
    protected final ArraySet<OnAmbientChangedListener> mListeners = new ArraySet<>();

    public interface OnAmbientChangedListener {
        void onAmbientStateChanged(NotificationEntry notificationEntry, boolean z);
    }

    @Override // com.android.systemui.statusbar.AlertingNotificationManager
    public int getContentFlag() {
        return 8;
    }

    @Inject
    public AmbientPulseManager(Context context) {
        Resources resources = context.getResources();
        this.mAutoDismissNotificationDecay = resources.getInteger(R.integer.ambient_notification_decay);
        this.mMinimumDisplayTime = resources.getInteger(R.integer.ambient_notification_minimum_time);
        this.mExtensionTime = resources.getInteger(R.integer.ambient_notification_extension_time);
    }

    public void addListener(OnAmbientChangedListener onAmbientChangedListener) {
        this.mListeners.add(onAmbientChangedListener);
    }

    public void removeListener(OnAmbientChangedListener onAmbientChangedListener) {
        this.mListeners.remove(onAmbientChangedListener);
    }

    public void extendPulse() {
        AmbientEntry topEntry = getTopEntry();
        if (topEntry == null) {
            return;
        }
        topEntry.extendPulse();
    }

    @Override // com.android.systemui.statusbar.AlertingNotificationManager
    protected void onAlertEntryAdded(AlertingNotificationManager.AlertEntry alertEntry) {
        NotificationEntry notificationEntry = alertEntry.mEntry;
        notificationEntry.setAmbientPulsing(true);
        Iterator<OnAmbientChangedListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onAmbientStateChanged(notificationEntry, true);
        }
    }

    @Override // com.android.systemui.statusbar.AlertingNotificationManager
    protected void onAlertEntryRemoved(AlertingNotificationManager.AlertEntry alertEntry) {
        NotificationEntry notificationEntry = alertEntry.mEntry;
        notificationEntry.setAmbientPulsing(false);
        Iterator<OnAmbientChangedListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onAmbientStateChanged(notificationEntry, false);
        }
        notificationEntry.freeContentViewWhenSafe(8);
    }

    @Override // com.android.systemui.statusbar.AlertingNotificationManager
    protected AlertingNotificationManager.AlertEntry createAlertEntry() {
        return new AmbientEntry();
    }

    private AmbientEntry getTopEntry() {
        AlertingNotificationManager.AlertEntry alertEntry = null;
        if (this.mAlertEntries.isEmpty()) {
            return null;
        }
        for (AlertingNotificationManager.AlertEntry alertEntry2 : this.mAlertEntries.values()) {
            if (alertEntry == null || alertEntry2.compareTo(alertEntry) < 0) {
                alertEntry = alertEntry2;
            }
        }
        return (AmbientEntry) alertEntry;
    }

    private final class AmbientEntry extends AlertingNotificationManager.AlertEntry {
        private boolean extended;

        private AmbientEntry() {
            super();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void extendPulse() {
            if (this.extended) {
                return;
            }
            this.extended = true;
            updateEntry(false);
        }

        @Override // com.android.systemui.statusbar.AlertingNotificationManager.AlertEntry
        public void reset() {
            super.reset();
            this.extended = false;
        }

        @Override // com.android.systemui.statusbar.AlertingNotificationManager.AlertEntry
        protected long calculateFinishTime() {
            return super.calculateFinishTime() + (this.extended ? AmbientPulseManager.this.mExtensionTime : 0L);
        }
    }
}
