package com.android.systemui.statusbar.notification;

import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.ArrayMap;
import android.util.Log;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.statusbar.NotificationLifetimeExtender;
import com.android.systemui.statusbar.NotificationPresenter;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.NotificationRemoveInterceptor;
import com.android.systemui.statusbar.NotificationUiAdjustment;
import com.android.systemui.statusbar.NotificationUpdateHandler;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.collection.NotificationRowBinder;
import com.android.systemui.statusbar.notification.logging.NotificationLogger;
import com.android.systemui.statusbar.notification.row.NotificationContentInflater;
import com.android.systemui.statusbar.notification.stack.NotificationListContainer;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.android.systemui.util.leak.LeakDetector;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.PrivacyHelper;
import com.coloros.systemui.notification.helper.WakeupScreenHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationEntryManager implements Dumpable, NotificationContentInflater.InflationCallback, NotificationUpdateHandler, VisualStabilityManager.Callback {
    public static final int UNDEFINED_DISMISS_REASON = 0;
    private Context mContext;
    private NotificationListenerService.RankingMap mLatestRankingMap;
    private NotificationListContainer mListContainer;
    private NotificationRowBinder mNotificationRowBinder;
    private NotificationPresenter mPresenter;
    private NotificationRemoteInputManager mRemoteInputManager;
    private NotificationRemoveInterceptor mRemoveInterceptor;
    private static final String TAG = "NotificationEntryMgr";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    @VisibleForTesting
    protected final HashMap<String, NotificationEntry> mPendingNotifications = new HashMap<>();
    private final Map<NotificationEntry, NotificationLifetimeExtender> mRetainedNotifications = new ArrayMap();

    @VisibleForTesting
    final ArrayList<NotificationLifetimeExtender> mNotificationLifetimeExtenders = new ArrayList<>();
    private final List<NotificationEntryListener> mNotificationEntryListeners = new ArrayList();

    @VisibleForTesting
    protected NotificationData mNotificationData = new NotificationData();

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("NotificationEntryManager state:");
        printWriter.print("  mPendingNotifications=");
        if (this.mPendingNotifications.size() == 0) {
            printWriter.println(PictorialWallpaperInfo.NULL);
        } else {
            Iterator<NotificationEntry> it = this.mPendingNotifications.values().iterator();
            while (it.hasNext()) {
                printWriter.println(it.next().notification);
            }
        }
        printWriter.println("  Lifetime-extended notifications:");
        if (this.mRetainedNotifications.isEmpty()) {
            printWriter.println("    None");
            return;
        }
        for (Map.Entry<NotificationEntry, NotificationLifetimeExtender> entry : this.mRetainedNotifications.entrySet()) {
            printWriter.println("    " + entry.getKey().notification + " retained by " + entry.getValue().getClass().getName());
        }
    }

    public NotificationEntryManager(Context context) {
        this.mContext = context;
    }

    public void addNotificationEntryListener(NotificationEntryListener notificationEntryListener) {
        this.mNotificationEntryListeners.add(notificationEntryListener);
    }

    public void setNotificationRemoveInterceptor(NotificationRemoveInterceptor notificationRemoveInterceptor) {
        this.mRemoveInterceptor = notificationRemoveInterceptor;
    }

    private NotificationRemoteInputManager getRemoteInputManager() {
        if (this.mRemoteInputManager == null) {
            this.mRemoteInputManager = (NotificationRemoteInputManager) Dependency.get(NotificationRemoteInputManager.class);
        }
        return this.mRemoteInputManager;
    }

    public void setRowBinder(NotificationRowBinder notificationRowBinder) {
        this.mNotificationRowBinder = notificationRowBinder;
    }

    public void setUpWithPresenter(NotificationPresenter notificationPresenter, NotificationListContainer notificationListContainer, HeadsUpManager headsUpManager) {
        this.mPresenter = notificationPresenter;
        this.mNotificationData.setHeadsUpManager(headsUpManager);
        this.mListContainer = notificationListContainer;
    }

    public void addNotificationLifetimeExtenders(List<NotificationLifetimeExtender> list) {
        Iterator<NotificationLifetimeExtender> it = list.iterator();
        while (it.hasNext()) {
            addNotificationLifetimeExtender(it.next());
        }
    }

    public void addNotificationLifetimeExtender(NotificationLifetimeExtender notificationLifetimeExtender) {
        this.mNotificationLifetimeExtenders.add(notificationLifetimeExtender);
        notificationLifetimeExtender.setCallback(new NotificationLifetimeExtender.NotificationSafeToRemoveCallback() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationEntryManager$B9Rprc7VWCrqKYHxmFbKGPst6oI
            @Override // com.android.systemui.statusbar.NotificationLifetimeExtender.NotificationSafeToRemoveCallback
            public final void onSafeToRemove(String str) {
                this.f$0.lambda$addNotificationLifetimeExtender$0$NotificationEntryManager(str);
            }
        });
    }

    public /* synthetic */ void lambda$addNotificationLifetimeExtender$0$NotificationEntryManager(String str) {
        removeNotification(str, this.mLatestRankingMap, 0);
    }

    public NotificationData getNotificationData() {
        return this.mNotificationData;
    }

    @Override // com.android.systemui.statusbar.notification.VisualStabilityManager.Callback
    public void onReorderingAllowed() {
        updateNotifications();
    }

    public void performRemoveNotification(StatusBarNotification statusBarNotification, int i) {
        removeNotificationInternal(statusBarNotification.getKey(), null, obtainVisibility(statusBarNotification.getKey()), false, true, i);
    }

    private NotificationVisibility obtainVisibility(String str) {
        return NotificationVisibility.obtain(str, this.mNotificationData.getRank(str), this.mNotificationData.getActiveNotifications().size(), true, NotificationLogger.getNotificationLocation(getNotificationData().get(str)));
    }

    private void abortExistingInflation(String str) {
        if (this.mPendingNotifications.containsKey(str)) {
            this.mPendingNotifications.get(str).abortTask();
            this.mPendingNotifications.remove(str);
        }
        NotificationEntry notificationEntry = this.mNotificationData.get(str);
        if (notificationEntry != null) {
            notificationEntry.abortTask();
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.InflationCallback
    public void handleInflationException(StatusBarNotification statusBarNotification, Exception exc) {
        removeNotificationInternal(statusBarNotification.getKey(), null, null, true, false, 4);
        Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
        while (it.hasNext()) {
            it.next().onInflationError(statusBarNotification, exc);
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.InflationCallback
    public void onAsyncInflationFinished(NotificationEntry notificationEntry, int i) {
        this.mPendingNotifications.remove(notificationEntry.key);
        if (!notificationEntry.isRowRemoved()) {
            if (this.mNotificationData.get(notificationEntry.key) == null) {
                Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
                while (it.hasNext()) {
                    it.next().onEntryInflated(notificationEntry, i);
                }
                this.mNotificationData.add(notificationEntry);
                Iterator<NotificationEntryListener> it2 = this.mNotificationEntryListeners.iterator();
                while (it2.hasNext()) {
                    it2.next().onBeforeNotificationAdded(notificationEntry);
                }
                updateNotifications();
                Iterator<NotificationEntryListener> it3 = this.mNotificationEntryListeners.iterator();
                while (it3.hasNext()) {
                    it3.next().onNotificationAdded(notificationEntry);
                }
            } else {
                Iterator<NotificationEntryListener> it4 = this.mNotificationEntryListeners.iterator();
                while (it4.hasNext()) {
                    it4.next().onEntryReinflated(notificationEntry);
                }
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((WakeupScreenHelper) NotificationCenterManager.getInstance().getHelper(WakeupScreenHelper.class)).pokeWakeLock(notificationEntry.notification);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            EnvelopeHelper.updateEnvelopePublicContentView(this.mContext, notificationEntry);
            ((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).updateEncryptPublicContentView(this.mContext, notificationEntry);
        }
    }

    @Override // com.android.systemui.statusbar.NotificationUpdateHandler
    public void removeNotification(String str, NotificationListenerService.RankingMap rankingMap, int i) {
        removeNotificationInternal(str, rankingMap, obtainVisibility(str), false, false, i);
    }

    private void removeNotificationInternal(String str, NotificationListenerService.RankingMap rankingMap, NotificationVisibility notificationVisibility, boolean z, boolean z2, int i) {
        NotificationRemoveInterceptor notificationRemoveInterceptor = this.mRemoveInterceptor;
        if (notificationRemoveInterceptor == null || !notificationRemoveInterceptor.onNotificationRemoveRequested(str, i)) {
            NotificationEntry notificationEntry = this.mNotificationData.get(str);
            abortExistingInflation(str);
            boolean z3 = false;
            if (notificationEntry != null) {
                boolean zIsRowDismissed = notificationEntry.isRowDismissed();
                if (!z && !zIsRowDismissed) {
                    for (NotificationLifetimeExtender notificationLifetimeExtender : this.mNotificationLifetimeExtenders) {
                        if (notificationLifetimeExtender.shouldExtendLifetime(notificationEntry)) {
                            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "remove Notificatoin shouldExtendLifetime extender: " + notificationLifetimeExtender + "--key: " + notificationEntry.key);
                            this.mLatestRankingMap = rankingMap;
                            extendLifetime(notificationEntry, notificationLifetimeExtender);
                            z3 = true;
                            break;
                        }
                    }
                }
                if (z3) {
                    return;
                }
                cancelLifetimeExtension(notificationEntry);
                if (notificationEntry.rowExists()) {
                    notificationEntry.removeRow();
                }
                handleGroupSummaryRemoved(str);
                this.mNotificationData.remove(str, rankingMap);
                updateNotifications();
                ((LeakDetector) Dependency.get(LeakDetector.class)).trackGarbage(notificationEntry);
                boolean z4 = z2 | zIsRowDismissed;
                Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
                while (it.hasNext()) {
                    it.next().onEntryRemoved(notificationEntry, notificationVisibility, z4);
                }
            }
        }
    }

    private void handleGroupSummaryRemoved(String str) {
        List<NotificationEntry> children;
        NotificationEntry notificationEntry = this.mNotificationData.get(str);
        if (notificationEntry != null && notificationEntry.rowExists() && notificationEntry.isSummaryWithChildren()) {
            if ((notificationEntry.notification.getOverrideGroupKey() == null || notificationEntry.isRowDismissed()) && (children = notificationEntry.getChildren()) != null) {
                for (int i = 0; i < children.size(); i++) {
                    NotificationEntry notificationEntry2 = children.get(i);
                    boolean z = (notificationEntry.notification.getNotification().flags & 64) != 0;
                    boolean z2 = getRemoteInputManager().shouldKeepForRemoteInputHistory(notificationEntry2) || getRemoteInputManager().shouldKeepForSmartReplyHistory(notificationEntry2);
                    if (!z && !z2) {
                        notificationEntry2.setKeepInParent(true);
                        notificationEntry2.removeRow();
                    }
                }
            }
        }
    }

    private void addNotificationInternal(final StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) throws InflationException {
        String key = statusBarNotification.getKey();
        if (DEBUG) {
            Log.d(TAG, "addNotification key=" + key);
        }
        this.mNotificationData.updateRanking(rankingMap);
        NotificationListenerService.Ranking ranking = new NotificationListenerService.Ranking();
        rankingMap.getRanking(key, ranking);
        NotificationEntry notificationEntry = new NotificationEntry(statusBarNotification, ranking);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).initEntryPostTime(statusBarNotification, notificationEntry);
        }
        ((LeakDetector) Dependency.get(LeakDetector.class)).trackInstance(notificationEntry);
        requireBinder().inflateViews(notificationEntry, new Runnable() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationEntryManager$lOGPG9l6kx5UZEzr26g7h2LQR6w
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addNotificationInternal$1$NotificationEntryManager(statusBarNotification);
            }
        });
        abortExistingInflation(key);
        this.mPendingNotifications.put(key, notificationEntry);
        Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
        while (it.hasNext()) {
            it.next().onPendingEntryAdded(notificationEntry);
        }
    }

    public /* synthetic */ void lambda$addNotificationInternal$1$NotificationEntryManager(StatusBarNotification statusBarNotification) {
        performRemoveNotification(statusBarNotification, 2);
    }

    @Override // com.android.systemui.statusbar.NotificationUpdateHandler
    public void addNotification(StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) {
        try {
            addNotificationInternal(statusBarNotification, rankingMap);
        } catch (InflationException e) {
            handleInflationException(statusBarNotification, e);
        }
    }

    private void updateNotificationInternal(final StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) throws InflationException {
        if (DEBUG) {
            Log.d(TAG, "updateNotification(" + statusBarNotification + NavigationBarInflaterView.KEY_CODE_END);
        }
        String key = statusBarNotification.getKey();
        abortExistingInflation(key);
        NotificationEntry notificationEntry = this.mNotificationData.get(key);
        if (notificationEntry == null) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            notificationEntry.setClose(false);
            ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).initEntryPostTime(statusBarNotification, notificationEntry);
        }
        cancelLifetimeExtension(notificationEntry);
        this.mNotificationData.update(notificationEntry, rankingMap, statusBarNotification);
        Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
        while (it.hasNext()) {
            it.next().onPreEntryUpdated(notificationEntry);
        }
        requireBinder().inflateViews(notificationEntry, new Runnable() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationEntryManager$RJEcTAo4cuGvAgvl2zrMgzSF4kM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateNotificationInternal$2$NotificationEntryManager(statusBarNotification);
            }
        });
        updateNotifications();
        if (DEBUG) {
            boolean zIsNotificationForCurrentProfiles = ((NotificationData.KeyguardEnvironment) Dependency.get(NotificationData.KeyguardEnvironment.class)).isNotificationForCurrentProfiles(statusBarNotification);
            StringBuilder sb = new StringBuilder();
            sb.append("notification is ");
            sb.append(zIsNotificationForCurrentProfiles ? "" : "not ");
            sb.append("for you");
            Log.d(TAG, sb.toString());
        }
        Iterator<NotificationEntryListener> it2 = this.mNotificationEntryListeners.iterator();
        while (it2.hasNext()) {
            it2.next().onPostEntryUpdated(notificationEntry);
        }
    }

    public /* synthetic */ void lambda$updateNotificationInternal$2$NotificationEntryManager(StatusBarNotification statusBarNotification) {
        performRemoveNotification(statusBarNotification, 2);
    }

    @Override // com.android.systemui.statusbar.NotificationUpdateHandler
    public void updateNotification(StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) {
        try {
            updateNotificationInternal(statusBarNotification, rankingMap);
        } catch (InflationException e) {
            handleInflationException(statusBarNotification, e);
        }
    }

    public void updateNotifications() {
        this.mNotificationData.filterAndSort();
        if (this.mPresenter != null) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mPresenter.updateNotificationViews(this.mPendingNotifications.size() != 0);
            } else {
                this.mPresenter.updateNotificationViews();
            }
        }
    }

    public void updateNotificationsNoneFilter() {
        NotificationPresenter notificationPresenter = this.mPresenter;
        if (notificationPresenter != null) {
            notificationPresenter.updateNotificationViews();
        }
    }

    public void updateNotificationsAonStateChange() {
        NotificationListContainer notificationListContainer = this.mListContainer;
        if (notificationListContainer != null && (notificationListContainer instanceof NotificationStackScrollLayout)) {
            ((NotificationStackScrollLayout) notificationListContainer).requestAnimationOnViewResizeCustom();
        }
        NotificationPresenter notificationPresenter = this.mPresenter;
        if (notificationPresenter != null) {
            notificationPresenter.updateNotificationViews();
        }
    }

    @Override // com.android.systemui.statusbar.NotificationUpdateHandler
    public void updateNotificationRanking(NotificationListenerService.RankingMap rankingMap) {
        ArrayList<NotificationEntry> arrayList = new ArrayList();
        arrayList.addAll(this.mNotificationData.getActiveNotifications());
        arrayList.addAll(this.mPendingNotifications.values());
        ArrayMap arrayMap = new ArrayMap();
        ArrayMap arrayMap2 = new ArrayMap();
        for (NotificationEntry notificationEntry : arrayList) {
            arrayMap.put(notificationEntry.key, NotificationUiAdjustment.extractFromNotificationEntry(notificationEntry));
            arrayMap2.put(notificationEntry.key, Integer.valueOf(notificationEntry.importance));
        }
        this.mNotificationData.updateRanking(rankingMap);
        updateRankingOfPendingNotifications(rankingMap);
        for (NotificationEntry notificationEntry2 : arrayList) {
            requireBinder().onNotificationRankingUpdated(notificationEntry2, (Integer) arrayMap2.get(notificationEntry2.key), (NotificationUiAdjustment) arrayMap.get(notificationEntry2.key), NotificationUiAdjustment.extractFromNotificationEntry(notificationEntry2));
        }
        updateNotifications();
        Iterator<NotificationEntryListener> it = this.mNotificationEntryListeners.iterator();
        while (it.hasNext()) {
            it.next().onNotificationRankingUpdated(rankingMap);
        }
    }

    private void updateRankingOfPendingNotifications(NotificationListenerService.RankingMap rankingMap) {
        if (rankingMap == null) {
            return;
        }
        NotificationListenerService.Ranking ranking = new NotificationListenerService.Ranking();
        for (NotificationEntry notificationEntry : this.mPendingNotifications.values()) {
            rankingMap.getRanking(notificationEntry.key, ranking);
            notificationEntry.populateFromRanking(ranking);
        }
    }

    public Iterable<NotificationEntry> getPendingNotificationsIterator() {
        return this.mPendingNotifications.values();
    }

    private void extendLifetime(NotificationEntry notificationEntry, NotificationLifetimeExtender notificationLifetimeExtender) {
        NotificationLifetimeExtender notificationLifetimeExtender2 = this.mRetainedNotifications.get(notificationEntry);
        if (notificationLifetimeExtender2 != null && notificationLifetimeExtender2 != notificationLifetimeExtender) {
            notificationLifetimeExtender2.setShouldManageLifetime(notificationEntry, false);
        }
        this.mRetainedNotifications.put(notificationEntry, notificationLifetimeExtender);
        notificationLifetimeExtender.setShouldManageLifetime(notificationEntry, true);
    }

    private void cancelLifetimeExtension(NotificationEntry notificationEntry) {
        NotificationLifetimeExtender notificationLifetimeExtenderRemove = this.mRetainedNotifications.remove(notificationEntry);
        if (notificationLifetimeExtenderRemove != null) {
            notificationLifetimeExtenderRemove.setShouldManageLifetime(notificationEntry, false);
        }
    }

    private NotificationRowBinder requireBinder() {
        NotificationRowBinder notificationRowBinder = this.mNotificationRowBinder;
        if (notificationRowBinder != null) {
            return notificationRowBinder;
        }
        throw new RuntimeException("You must initialize NotificationEntryManager by callingsetRowBinder() before using.");
    }

    public void removeNotificationEntryListener(NotificationEntryListener notificationEntryListener) {
        if (this.mNotificationEntryListeners.contains(notificationEntryListener)) {
            this.mNotificationEntryListeners.remove(notificationEntryListener);
        }
    }
}
