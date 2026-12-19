package com.android.systemui.statusbar.notification;

import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import androidx.collection.ArraySet;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.NotificationPresenter;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.policy.OnHeadsUpChangedListener;
import com.coloros.common.feature.ColorOSFeatureOption;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class VisualStabilityManager implements OnHeadsUpChangedListener, Dumpable {
    private static final long TEMPORARY_REORDERING_ALLOWED_DURATION = 1000;
    private final Handler mHandler;
    private boolean mIsTemporaryReorderingAllowed;
    private boolean mPanelExpanded;
    private NotificationPresenter mPresenter;
    private boolean mPulsing;
    private boolean mReorderingAllowed;
    private boolean mScreenOn;
    private long mTemporaryReorderingStart;
    private VisibilityLocationProvider mVisibilityLocationProvider;
    private final ArrayList<Callback> mCallbacks = new ArrayList<>();
    private ArraySet<View> mAllowedReorderViews = new ArraySet<>();
    private ArraySet<NotificationEntry> mLowPriorityReorderingViews = new ArraySet<>();
    private ArraySet<View> mAddedChildren = new ArraySet<>();
    private final Runnable mOnTemporaryReorderingExpired = new Runnable() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$VisualStabilityManager$6rf_6W4K3PrMdhwP_O1LDBveJ6k
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$VisualStabilityManager();
        }
    };

    public interface Callback {
        void onReorderingAllowed();
    }

    @Inject
    public VisualStabilityManager(NotificationEntryManager notificationEntryManager, @Named(Dependency.MAIN_HANDLER_NAME) Handler handler) {
        this.mHandler = handler;
        notificationEntryManager.addNotificationEntryListener(new NotificationEntryListener() { // from class: com.android.systemui.statusbar.notification.VisualStabilityManager.1
            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onPreEntryUpdated(NotificationEntry notificationEntry) {
                if (notificationEntry.ambient != notificationEntry.getRow().isLowPriority()) {
                    VisualStabilityManager.this.mLowPriorityReorderingViews.add(notificationEntry);
                }
            }

            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onPostEntryUpdated(NotificationEntry notificationEntry) {
                VisualStabilityManager.this.mLowPriorityReorderingViews.remove(notificationEntry);
            }
        });
    }

    public void setUpWithPresenter(NotificationPresenter notificationPresenter) {
        this.mPresenter = notificationPresenter;
    }

    public void addReorderingAllowedCallback(Callback callback) {
        if (this.mCallbacks.contains(callback)) {
            return;
        }
        this.mCallbacks.add(callback);
    }

    public void setPanelExpanded(boolean z) {
        this.mPanelExpanded = z;
        updateReorderingAllowed();
    }

    public void setScreenOn(boolean z) {
        this.mScreenOn = z;
        updateReorderingAllowed();
    }

    public void setPulsing(boolean z) {
        if (this.mPulsing == z) {
            return;
        }
        this.mPulsing = z;
        updateReorderingAllowed();
    }

    public void setReorderingAllowed(boolean z) {
        this.mReorderingAllowed = z;
    }

    private void updateReorderingAllowed() {
        boolean z = ((this.mScreenOn && this.mPanelExpanded && !this.mIsTemporaryReorderingAllowed) || this.mPulsing) ? false : true;
        boolean z2 = z && !this.mReorderingAllowed;
        this.mReorderingAllowed = z;
        if (z2) {
            notifyCallbacks();
        }
    }

    private void notifyCallbacks() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            this.mCallbacks.get(i).onReorderingAllowed();
        }
        this.mCallbacks.clear();
    }

    public boolean isReorderingAllowed() {
        return this.mReorderingAllowed;
    }

    public boolean canReorderNotification(ExpandableNotificationRow expandableNotificationRow) {
        if (this.mReorderingAllowed || this.mAddedChildren.contains(expandableNotificationRow) || this.mLowPriorityReorderingViews.contains(expandableNotificationRow.getEntry())) {
            return true;
        }
        if (!this.mAllowedReorderViews.contains(expandableNotificationRow) || this.mVisibilityLocationProvider.isInVisibleLocation(expandableNotificationRow.getEntry())) {
            return ColorOSFeatureOption.isColorOSStyle() && ((NotificationMediaManager) Dependency.get(NotificationMediaManager.class)).isMediaNotification(expandableNotificationRow.getEntry());
        }
        return true;
    }

    public void setVisibilityLocationProvider(VisibilityLocationProvider visibilityLocationProvider) {
        this.mVisibilityLocationProvider = visibilityLocationProvider;
    }

    public void onReorderingFinished() {
        this.mAllowedReorderViews.clear();
        this.mAddedChildren.clear();
        this.mLowPriorityReorderingViews.clear();
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpStateChanged(NotificationEntry notificationEntry, boolean z) {
        if (z) {
            this.mAllowedReorderViews.add(notificationEntry.getRow());
        }
    }

    public void temporarilyAllowReordering() {
        this.mHandler.removeCallbacks(this.mOnTemporaryReorderingExpired);
        this.mHandler.postDelayed(this.mOnTemporaryReorderingExpired, 1000L);
        if (!this.mIsTemporaryReorderingAllowed) {
            this.mTemporaryReorderingStart = SystemClock.elapsedRealtime();
        }
        this.mIsTemporaryReorderingAllowed = true;
        updateReorderingAllowed();
    }

    public /* synthetic */ void lambda$new$0$VisualStabilityManager() {
        this.mIsTemporaryReorderingAllowed = false;
        updateReorderingAllowed();
    }

    public void notifyViewAddition(View view) {
        this.mAddedChildren.add(view);
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("VisualStabilityManager state:");
        printWriter.print("  mIsTemporaryReorderingAllowed=");
        printWriter.println(this.mIsTemporaryReorderingAllowed);
        printWriter.print("  mTemporaryReorderingStart=");
        printWriter.println(this.mTemporaryReorderingStart);
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        printWriter.print("    Temporary reordering window has been open for ");
        printWriter.print(jElapsedRealtime - (this.mIsTemporaryReorderingAllowed ? this.mTemporaryReorderingStart : jElapsedRealtime));
        printWriter.println("ms");
        printWriter.println();
    }
}
