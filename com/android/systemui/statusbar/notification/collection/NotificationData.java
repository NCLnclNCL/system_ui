package com.android.systemui.statusbar.notification.collection;

import android.app.Notification;
import android.app.NotificationChannel;
import android.service.notification.NotificationListenerService;
import android.service.notification.SnoozeCriterion;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.ArrayMap;
import androidx.core.app.NotificationManagerCompat;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.notification.NotificationFilter;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.NotificationDataBase;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.notification.util.MCSUtil;
import com.coloros.systemui.notification.util.NotificationConstants;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationData extends NotificationDataBase {
    private KeyguardEnvironment mEnvironment;
    private HeadsUpManager mHeadsUpManager;
    private NotificationMediaManager mMediaManager;
    private NotificationListenerService.RankingMap mRankingMap;
    private final NotificationFilter mNotificationFilter = (NotificationFilter) Dependency.get(NotificationFilter.class);
    private final ArrayMap<String, NotificationEntry> mEntries = new ArrayMap<>();
    private final ArrayList<NotificationEntry> mSortedAndFiltered = new ArrayList<>();
    private final ArrayList<NotificationEntry> mFilteredForUser = new ArrayList<>();
    private final NotificationGroupManager mGroupManager = (NotificationGroupManager) Dependency.get(NotificationGroupManager.class);
    private final NotificationListenerService.Ranking mTmpRanking = new NotificationListenerService.Ranking();

    @VisibleForTesting
    protected final Comparator<NotificationEntry> mRankingComparator = new Comparator<NotificationEntry>() { // from class: com.android.systemui.statusbar.notification.collection.NotificationData.1
        private final NotificationListenerService.Ranking mRankingA = new NotificationListenerService.Ranking();
        private final NotificationListenerService.Ranking mRankingB = new NotificationListenerService.Ranking();

        @Override // java.util.Comparator
        public int compare(NotificationEntry notificationEntry, NotificationEntry notificationEntry2) {
            int importance;
            int rank;
            int rank2;
            StatusBarNotification statusBarNotification = notificationEntry.notification;
            StatusBarNotification statusBarNotification2 = notificationEntry2.notification;
            int importance2 = 3;
            if (NotificationData.this.mRankingMap != null) {
                NotificationData.this.getRanking(notificationEntry.key, this.mRankingA);
                NotificationData.this.getRanking(notificationEntry2.key, this.mRankingB);
                importance2 = this.mRankingA.getImportance();
                importance = this.mRankingB.getImportance();
                rank = this.mRankingA.getRank();
                rank2 = this.mRankingB.getRank();
            } else {
                importance = 3;
                rank = 0;
                rank2 = 0;
            }
            String mediaNotificationKey = NotificationData.this.getMediaManager().getMediaNotificationKey();
            boolean z = notificationEntry.key.equals(mediaNotificationKey) && importance2 > 1;
            boolean z2 = notificationEntry2.key.equals(mediaNotificationKey) && importance > 1;
            boolean z3 = importance2 >= 4 && NotificationData.isSystemNotification(statusBarNotification);
            boolean z4 = importance >= 4 && NotificationData.isSystemNotification(statusBarNotification2);
            boolean zIsHeadsUp = notificationEntry.getRow().isHeadsUp();
            boolean zIsHeadsUp2 = notificationEntry2.getRow().isHeadsUp();
            notificationEntry.setIsTopBucket(zIsHeadsUp || z || z3 || notificationEntry.isHighPriority());
            notificationEntry2.setIsTopBucket(zIsHeadsUp2 || z2 || z4 || notificationEntry2.isHighPriority());
            if (zIsHeadsUp != zIsHeadsUp2) {
                return zIsHeadsUp ? -1 : 1;
            }
            if (zIsHeadsUp) {
                return NotificationData.this.mHeadsUpManager.compare(notificationEntry, notificationEntry2);
            }
            if (notificationEntry.getRow().showingAmbientPulsing() != notificationEntry2.getRow().showingAmbientPulsing()) {
                return notificationEntry.getRow().showingAmbientPulsing() ? -1 : 1;
            }
            if (z != z2) {
                return z ? -1 : 1;
            }
            if (z3 != z4) {
                return z3 ? -1 : 1;
            }
            if (notificationEntry.isHighPriority() != notificationEntry2.isHighPriority()) {
                return Boolean.compare(notificationEntry.isHighPriority(), notificationEntry2.isHighPriority()) * (-1);
            }
            return rank != rank2 ? rank - rank2 : Long.compare(statusBarNotification2.getNotification().when, statusBarNotification.getNotification().when);
        }
    };
    private final Comparator<NotificationEntry> mCustomRankingComparator = new Comparator<NotificationEntry>() { // from class: com.android.systemui.statusbar.notification.collection.NotificationData.2
        private final NotificationListenerService.Ranking mRankingA = new NotificationListenerService.Ranking();
        private final NotificationListenerService.Ranking mRankingB = new NotificationListenerService.Ranking();

        @Override // java.util.Comparator
        public int compare(NotificationEntry notificationEntry, NotificationEntry notificationEntry2) {
            int importance;
            StatusBarNotification statusBarNotification = notificationEntry.notification;
            StatusBarNotification statusBarNotification2 = notificationEntry2.notification;
            int importance2 = 3;
            if (NotificationData.this.mRankingMap != null) {
                NotificationData.this.getRanking(notificationEntry.key, this.mRankingA);
                NotificationData.this.getRanking(notificationEntry2.key, this.mRankingB);
                importance2 = this.mRankingA.getImportance();
                importance = this.mRankingB.getImportance();
            } else {
                importance = 3;
            }
            boolean zIsMediaNotification = NotificationData.this.getMediaManager().isMediaNotification(notificationEntry);
            boolean zIsMediaNotification2 = NotificationData.this.getMediaManager().isMediaNotification(notificationEntry2);
            boolean z = true;
            boolean z2 = importance2 >= 4;
            boolean z3 = importance >= 4;
            boolean z4 = z2 && NotificationData.isSystemNotification(statusBarNotification);
            boolean z5 = z3 && NotificationData.isSystemNotification(statusBarNotification2);
            boolean zIsNotificationStowed = NotificationData.this.isNotificationStowed(statusBarNotification);
            boolean zIsNotificationStowed2 = NotificationData.this.isNotificationStowed(statusBarNotification2);
            boolean zIsImportantColorized = NotificationData.this.isImportantColorized(statusBarNotification.getNotification(), importance2);
            boolean zIsImportantColorized2 = NotificationData.this.isImportantColorized(statusBarNotification2.getNotification(), importance);
            boolean zIsHeadsUp = notificationEntry.getRow().isHeadsUp();
            boolean zIsHeadsUp2 = notificationEntry2.getRow().isHeadsUp();
            int sortPriority = MCSUtil.getSortPriority(notificationEntry);
            int sortPriority2 = MCSUtil.getSortPriority(notificationEntry2);
            boolean z6 = sortPriority >= 1;
            boolean z7 = sortPriority2 >= 1;
            if (!zIsHeadsUp && !zIsMediaNotification && !z4 && !notificationEntry.isHighPriority() && !z6) {
                z = false;
            }
            notificationEntry.setIsTopBucket(z);
            notificationEntry2.setIsTopBucket(zIsHeadsUp2 || zIsMediaNotification2 || z5 || notificationEntry2.isHighPriority() || z7);
            if (zIsHeadsUp != zIsHeadsUp2) {
                return zIsHeadsUp ? -1 : 1;
            }
            if (zIsHeadsUp) {
                return NotificationData.this.mHeadsUpManager.compare(notificationEntry, notificationEntry2);
            }
            if (notificationEntry.getRow().showingAmbientPulsing() != notificationEntry2.getRow().showingAmbientPulsing()) {
                return notificationEntry.getRow().showingAmbientPulsing() ? -1 : 1;
            }
            if (zIsNotificationStowed != zIsNotificationStowed2) {
                return zIsNotificationStowed ? 1 : -1;
            }
            if (zIsMediaNotification != zIsMediaNotification2) {
                return zIsMediaNotification ? -1 : 1;
            }
            if (zIsMediaNotification) {
                return Long.compare(NotificationUtil.getCreationTime(statusBarNotification2.getNotification()), NotificationUtil.getCreationTime(statusBarNotification.getNotification()));
            }
            if (z4 != z5) {
                return z4 ? -1 : 1;
            }
            if (sortPriority != sortPriority2) {
                return sortPriority > sortPriority2 ? -1 : 1;
            }
            if (zIsImportantColorized != zIsImportantColorized2) {
                return zIsImportantColorized ? -1 : 1;
            }
            if (notificationEntry.isHighPriority() == notificationEntry2.isHighPriority()) {
                return Long.compare(NotificationData.this.getNotificationRankTime(statusBarNotification2), NotificationData.this.getNotificationRankTime(statusBarNotification));
            }
            return Boolean.compare(notificationEntry.isHighPriority(), notificationEntry2.isHighPriority()) * (-1);
        }
    };

    public interface KeyguardEnvironment {
        boolean isDeviceProvisioned();

        boolean isNotificationForCurrentProfiles(StatusBarNotification statusBarNotification);
    }

    public void setHeadsUpManager(HeadsUpManager headsUpManager) {
        this.mHeadsUpManager = headsUpManager;
    }

    private KeyguardEnvironment getEnvironment() {
        if (this.mEnvironment == null) {
            this.mEnvironment = (KeyguardEnvironment) Dependency.get(KeyguardEnvironment.class);
        }
        return this.mEnvironment;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public NotificationMediaManager getMediaManager() {
        if (this.mMediaManager == null) {
            this.mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        }
        return this.mMediaManager;
    }

    public ArrayList<NotificationEntry> getActiveNotifications() {
        return this.mSortedAndFiltered;
    }

    /* JADX WARN: Code duplicated, block: B:19:0x004f A[Catch: all -> 0x005b, TryCatch #0 {, blocks: (B:4:0x0010, B:6:0x001a, B:8:0x002a, B:20:0x0054, B:19:0x004f, B:16:0x0044, B:21:0x0057), top: B:27:0x0010 }] */
    public ArrayList<NotificationEntry> getNotificationsForCurrentUser() {
        this.mFilteredForUser.clear();
        int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
        synchronized (this.mEntries) {
            int size = this.mEntries.size();
            for (int i = 0; i < size; i++) {
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i);
                StatusBarNotification statusBarNotification = notificationEntryValueAt.notification;
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    boolean zIsNotificationForCurrentProfiles = getEnvironment().isNotificationForCurrentProfiles(statusBarNotification);
                    boolean z = currentUserId == 0 && this.mNotificationFilter.notificationSendByMultiApp(statusBarNotification);
                    if (zIsNotificationForCurrentProfiles || z) {
                        this.mFilteredForUser.add(notificationEntryValueAt);
                    }
                } else if (getEnvironment().isNotificationForCurrentProfiles(statusBarNotification)) {
                    this.mFilteredForUser.add(notificationEntryValueAt);
                }
            }
        }
        return this.mFilteredForUser;
    }

    public NotificationEntry get(String str) {
        return this.mEntries.get(str);
    }

    public void add(NotificationEntry notificationEntry) {
        synchronized (this.mEntries) {
            this.mEntries.put(notificationEntry.notification.getKey(), notificationEntry);
        }
        this.mGroupManager.onEntryAdded(notificationEntry);
        updateRankingAndSort(this.mRankingMap);
    }

    public NotificationEntry remove(String str, NotificationListenerService.RankingMap rankingMap) {
        NotificationEntry notificationEntryRemove;
        synchronized (this.mEntries) {
            notificationEntryRemove = this.mEntries.remove(str);
        }
        if (notificationEntryRemove == null) {
            return null;
        }
        this.mGroupManager.onEntryRemoved(notificationEntryRemove);
        updateRankingAndSort(rankingMap);
        return notificationEntryRemove;
    }

    public void update(NotificationEntry notificationEntry, NotificationListenerService.RankingMap rankingMap, StatusBarNotification statusBarNotification) {
        updateRanking(rankingMap);
        StatusBarNotification statusBarNotification2 = notificationEntry.notification;
        notificationEntry.notification = statusBarNotification;
        this.mGroupManager.onEntryUpdated(notificationEntry, statusBarNotification2);
    }

    public void updateRanking(NotificationListenerService.RankingMap rankingMap) {
        updateRankingAndSort(rankingMap);
    }

    public void updateAppOp(int i, int i2, String str, String str2, boolean z) {
        synchronized (this.mEntries) {
            int size = this.mEntries.size();
            for (int i3 = 0; i3 < size; i3++) {
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i3);
                if (i2 == notificationEntryValueAt.notification.getUid() && str.equals(notificationEntryValueAt.notification.getPackageName()) && str2.equals(notificationEntryValueAt.key)) {
                    if (z) {
                        notificationEntryValueAt.mActiveAppOps.add(Integer.valueOf(i));
                    } else {
                        notificationEntryValueAt.mActiveAppOps.remove(Integer.valueOf(i));
                    }
                }
            }
        }
    }

    public boolean isHighPriority(StatusBarNotification statusBarNotification) {
        if (this.mRankingMap == null) {
            return false;
        }
        getRanking(statusBarNotification.getKey(), this.mTmpRanking);
        if (this.mTmpRanking.getImportance() < 3 && !hasHighPriorityCharacteristics(this.mTmpRanking.getChannel(), statusBarNotification)) {
            if (!this.mGroupManager.isSummaryOfGroup(statusBarNotification)) {
                return false;
            }
            Iterator<NotificationEntry> it = this.mGroupManager.getLogicalChildren(statusBarNotification).iterator();
            while (it.hasNext()) {
                if (isHighPriority(it.next().notification)) {
                }
            }
            return false;
        }
        return true;
    }

    private boolean hasHighPriorityCharacteristics(NotificationChannel notificationChannel, StatusBarNotification statusBarNotification) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            HeadsUpHelper headsUpHelper = (HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class);
            if (headsUpHelper.isSmallApp(statusBarNotification)) {
                return headsUpHelper.getImportanceOfSmallApp(statusBarNotification, 3) >= 3;
            }
        }
        if (isImportantOngoing(statusBarNotification.getNotification()) || statusBarNotification.getNotification().hasMediaSession() || hasPerson(statusBarNotification.getNotification()) || hasStyle(statusBarNotification.getNotification(), Notification.MessagingStyle.class)) {
            return notificationChannel == null || !notificationChannel.hasUserSetImportance();
        }
        return false;
    }

    private boolean isImportantOngoing(Notification notification) {
        return notification.isForegroundService() && this.mTmpRanking.getImportance() >= 2;
    }

    private boolean hasStyle(Notification notification, Class cls) {
        return cls.equals(notification.getNotificationStyle());
    }

    private boolean hasPerson(Notification notification) {
        ArrayList parcelableArrayList = notification.extras != null ? notification.extras.getParcelableArrayList("android.people.list") : new ArrayList();
        return (parcelableArrayList == null || parcelableArrayList.isEmpty()) ? false : true;
    }

    public boolean isAmbient(String str) {
        if (this.mRankingMap == null) {
            return false;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.isAmbient();
    }

    public int getVisibilityOverride(String str) {
        if (this.mRankingMap == null) {
            return NotificationManagerCompat.IMPORTANCE_UNSPECIFIED;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getVisibilityOverride();
    }

    public int getImportance(String str) {
        if (this.mRankingMap == null) {
            return NotificationManagerCompat.IMPORTANCE_UNSPECIFIED;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getImportance();
    }

    public String getOverrideGroupKey(String str) {
        if (this.mRankingMap == null) {
            return null;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getOverrideGroupKey();
    }

    public List<SnoozeCriterion> getSnoozeCriteria(String str) {
        if (this.mRankingMap == null) {
            return null;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getSnoozeCriteria();
    }

    public NotificationChannel getChannel(String str) {
        if (this.mRankingMap == null) {
            return null;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getChannel();
    }

    public int getRank(String str) {
        if (this.mRankingMap == null) {
            return 0;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.getRank();
    }

    public boolean shouldHide(String str) {
        if (this.mRankingMap == null) {
            return false;
        }
        getRanking(str, this.mTmpRanking);
        return this.mTmpRanking.isSuspended();
    }

    private void updateRankingAndSort(NotificationListenerService.RankingMap rankingMap) {
        if (rankingMap != null) {
            this.mRankingMap = rankingMap;
            synchronized (this.mEntries) {
                int size = this.mEntries.size();
                for (int i = 0; i < size; i++) {
                    NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i);
                    if (getRanking(notificationEntryValueAt.key, this.mTmpRanking)) {
                        StatusBarNotification statusBarNotificationCloneLight = notificationEntryValueAt.notification.cloneLight();
                        String overrideGroupKey = getOverrideGroupKey(notificationEntryValueAt.key);
                        if (!Objects.equals(statusBarNotificationCloneLight.getOverrideGroupKey(), overrideGroupKey)) {
                            notificationEntryValueAt.notification.setOverrideGroupKey(overrideGroupKey);
                            this.mGroupManager.onEntryUpdated(notificationEntryValueAt, statusBarNotificationCloneLight);
                        }
                        notificationEntryValueAt.populateFromRanking(this.mTmpRanking);
                        notificationEntryValueAt.setIsHighPriority(isHighPriority(notificationEntryValueAt.notification));
                    }
                }
            }
        }
        filterAndSort();
    }

    @VisibleForTesting
    protected boolean getRanking(String str, NotificationListenerService.Ranking ranking) {
        return this.mRankingMap.getRanking(str, ranking);
    }

    /* JADX WARN: Code duplicated, block: B:37:0x0093 A[Catch: all -> 0x00f4, TryCatch #0 {, blocks: (B:4:0x0008, B:7:0x0013, B:9:0x0021, B:11:0x0027, B:15:0x0031, B:17:0x003f, B:20:0x0047, B:22:0x004d, B:23:0x0051, B:25:0x0057, B:27:0x005d, B:29:0x007b, B:31:0x0081, B:37:0x0093, B:38:0x0098, B:34:0x008a, B:39:0x009c), top: B:59:0x0008 }] */
    public void filterAndSort() {
        this.mSortedAndFiltered.clear();
        synchronized (this.mEntries) {
            int size = this.mEntries.size();
            int i = 0;
            while (true) {
                boolean z = true;
                if (i >= size) {
                    break;
                }
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i);
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    if (!FeatureOption.isOppoVersionExp() || notificationEntryValueAt.notification.isClearable()) {
                        z = false;
                    }
                    KeyguardHelper keyguardHelper = (KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class);
                    if (keyguardHelper != null && keyguardHelper.shouldResetPostTime() && !z && !keyguardHelper.isWhiteListNotificationOnKeygurad(notificationEntryValueAt)) {
                        notificationEntryValueAt.postTime = 0L;
                    }
                }
                if (ColorOSFeatureOption.isColorOSStyle() && !FeatureOption.isOppoVersionExp()) {
                    NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
                    notificationCenterHelper.checkEntryInStowMap(notificationEntryValueAt.notification);
                    setGroupSummaryStowOption(notificationEntryValueAt.notification);
                    if (!this.mNotificationFilter.shouldFilterOut(notificationEntryValueAt) && (notificationCenterHelper.isShowingStow() || !notificationCenterHelper.shouldStowed(notificationEntryValueAt.notification))) {
                        this.mSortedAndFiltered.add(notificationEntryValueAt);
                    }
                } else if (!this.mNotificationFilter.shouldFilterOut(notificationEntryValueAt)) {
                    this.mSortedAndFiltered.add(notificationEntryValueAt);
                }
                i++;
            }
        }
        if (FeatureOption.isOppoVersionExp() || FeatureOption.isCtsSupport() || !ColorOSFeatureOption.isColorOSStyle()) {
            if (this.mSortedAndFiltered.size() == 1) {
                this.mRankingComparator.compare(this.mSortedAndFiltered.get(0), this.mSortedAndFiltered.get(0));
                return;
            } else {
                Collections.sort(this.mSortedAndFiltered, this.mRankingComparator);
                return;
            }
        }
        if (this.mSortedAndFiltered.size() == 1) {
            this.mCustomRankingComparator.compare(this.mSortedAndFiltered.get(0), this.mSortedAndFiltered.get(0));
        } else {
            Collections.sort(this.mSortedAndFiltered, this.mCustomRankingComparator);
        }
    }

    public void dump(PrintWriter printWriter, String str) {
        int size = this.mSortedAndFiltered.size();
        printWriter.print(str);
        printWriter.println("active notifications: " + size);
        int i = 0;
        while (i < size) {
            dumpEntry(printWriter, str, i, this.mSortedAndFiltered.get(i));
            i++;
        }
        synchronized (this.mEntries) {
            int size2 = this.mEntries.size();
            printWriter.print(str);
            printWriter.println("inactive notifications: " + (size2 - i));
            int i2 = 0;
            for (int i3 = 0; i3 < size2; i3++) {
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i3);
                if (!this.mSortedAndFiltered.contains(notificationEntryValueAt)) {
                    dumpEntry(printWriter, str, i2, notificationEntryValueAt);
                    i2++;
                }
            }
        }
    }

    private void dumpEntry(PrintWriter printWriter, String str, int i, NotificationEntry notificationEntry) {
        getRanking(notificationEntry.key, this.mTmpRanking);
        printWriter.print(str);
        printWriter.println("  [" + i + "] key=" + notificationEntry.key + " icon=" + notificationEntry.icon);
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        printWriter.print(str);
        printWriter.println("      pkg=" + statusBarNotification.getPackageName() + " id=" + statusBarNotification.getId() + " importance=" + this.mTmpRanking.getImportance());
        printWriter.print(str);
        StringBuilder sb = new StringBuilder();
        sb.append("      notification=");
        sb.append(statusBarNotification.getNotification());
        printWriter.println(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isSystemNotification(StatusBarNotification statusBarNotification) {
        String packageName = statusBarNotification.getPackageName();
        return SystemMediaRouteProvider.PACKAGE_NAME.equals(packageName) || "com.android.systemui".equals(packageName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long getNotificationRankTime(StatusBarNotification statusBarNotification) {
        return this.mGroupManager.isSummaryOfGroup(statusBarNotification) ? this.mGroupManager.getNotificationGroup(statusBarNotification).lastChildrenTime : NotificationUtil.getCreationTime(statusBarNotification.getNotification());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isImportantColorized(Notification notification, int i) {
        if (i < 2) {
            return false;
        }
        return notification.isColorized();
    }

    public List<NotificationEntry> updateEntryStowState(StatusBarNotification statusBarNotification, int i, boolean z) {
        ArrayList arrayList = new ArrayList();
        NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
        String packageName = statusBarNotification.getPackageName();
        int uid = statusBarNotification.getUid();
        synchronized (this.mEntries) {
            int size = this.mEntries.size();
            for (int i2 = 0; i2 < size; i2++) {
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i2);
                if ((!z && TextUtils.equals(notificationEntryValueAt.notification.getPackageName(), packageName) && uid == notificationEntryValueAt.notification.getUid()) || (z && TextUtils.equals(notificationCenterHelper.getSmallAppPkg(statusBarNotification), notificationCenterHelper.getSmallAppPkg(notificationEntryValueAt.notification)))) {
                    notificationEntryValueAt.notification.getNotification().extras.putInt(NotificationConstants.KEY_OPTION_STOW, i);
                    arrayList.add(notificationEntryValueAt);
                }
            }
        }
        return arrayList;
    }

    public List<NotificationEntry> updateEntryStowStateAndIgnoreSmallApp(String str, int i, int i2) {
        ArrayList arrayList = new ArrayList();
        synchronized (this.mEntries) {
            int size = this.mEntries.size();
            for (int i3 = 0; i3 < size; i3++) {
                NotificationEntry notificationEntryValueAt = this.mEntries.valueAt(i3);
                if (TextUtils.equals(str, notificationEntryValueAt.notification.getPackageName()) && i == notificationEntryValueAt.notification.getUid()) {
                    notificationEntryValueAt.notification.getNotification().extras.putInt(NotificationConstants.KEY_OPTION_STOW, i2);
                    arrayList.add(notificationEntryValueAt);
                }
            }
        }
        return arrayList;
    }

    private void setGroupSummaryStowOption(StatusBarNotification statusBarNotification) {
        if (this.mGroupManager.isSummaryOfGroup(statusBarNotification)) {
            NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
            if (notificationCenterHelper.shouldStowed(statusBarNotification) && !shouldGroupSummaryStow(statusBarNotification, notificationCenterHelper)) {
                notificationCenterHelper.setNotificationStowOption(statusBarNotification.getNotification(), 1);
            } else {
                if (notificationCenterHelper.shouldStowed(statusBarNotification) || !shouldGroupSummaryStow(statusBarNotification, notificationCenterHelper)) {
                    return;
                }
                notificationCenterHelper.setNotificationStowOption(statusBarNotification.getNotification(), -1);
            }
        }
    }

    private boolean shouldGroupSummaryStow(StatusBarNotification statusBarNotification, NotificationCenterHelper notificationCenterHelper) {
        Iterator<NotificationEntry> it = this.mGroupManager.getLogicalChildren(statusBarNotification).iterator();
        while (it.hasNext()) {
            if (!notificationCenterHelper.shouldStowed(it.next().notification)) {
                return false;
            }
        }
        return true;
    }
}
