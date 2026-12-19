package com.android.systemui.statusbar;

import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.phone.NotificationListenerWithPlugins;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.util.MCSUtil;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
@SuppressLint({"OverrideAbstract"})
public class NotificationListener extends NotificationListenerWithPlugins {
    private static final String TAG = "NotificationListener";
    private final Context mContext;
    private final NotificationRemoteInputManager mRemoteInputManager = (NotificationRemoteInputManager) Dependency.get(NotificationRemoteInputManager.class);
    private final NotificationEntryManager mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
    private final NotificationGroupManager mGroupManager = (NotificationGroupManager) Dependency.get(NotificationGroupManager.class);
    private final ArrayList<NotificationSettingsListener> mSettingsListeners = new ArrayList<>();
    public Map<String, Bundle> mExtras = new HashMap();

    public interface NotificationSettingsListener {
        default void onStatusBarIconsBehaviorChanged(boolean z) {
        }
    }

    public NotificationListener(Context context) {
        this.mContext = context;
    }

    public void addNotificationSettingsListener(NotificationSettingsListener notificationSettingsListener) {
        this.mSettingsListeners.add(notificationSettingsListener);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onListenerConnected() {
        onPluginConnected();
        final StatusBarNotification[] activeNotifications = getActiveNotifications();
        if (activeNotifications == null) {
            Log.w(TAG, "onListenerConnected unable to get active notifications.");
            return;
        }
        final NotificationListenerService.RankingMap currentRanking = getCurrentRanking();
        ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$NotificationListener$IqvG8K3BFQSXJ_G1S_U_QONW3G4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onListenerConnected$0$NotificationListener(activeNotifications, currentRanking);
            }
        });
        onSilentStatusBarIconsVisibilityChanged(((NotificationManager) this.mContext.getSystemService(NotificationManager.class)).shouldHideSilentStatusBarIcons());
    }

    public /* synthetic */ void lambda$onListenerConnected$0$NotificationListener(StatusBarNotification[] statusBarNotificationArr, NotificationListenerService.RankingMap rankingMap) {
        for (StatusBarNotification statusBarNotification : statusBarNotificationArr) {
            this.mEntryManager.addNotification(statusBarNotification, rankingMap);
        }
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationPosted(final StatusBarNotification statusBarNotification, final NotificationListenerService.RankingMap rankingMap) {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "onNotificationPosted sbn: " + statusBarNotification);
        if (statusBarNotification == null || onPluginNotificationPosted(statusBarNotification, rankingMap)) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mExtras.put(statusBarNotification.getKey(), statusBarNotification.getNotification().extras);
        }
        ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$NotificationListener$NvFmU0XrVPuc5pizHcri9I0apkw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onNotificationPosted$1$NotificationListener(statusBarNotification, rankingMap);
            }
        });
    }

    public /* synthetic */ void lambda$onNotificationPosted$1$NotificationListener(StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationStatisticUtil.onNotificationPosted(this.mContext, statusBarNotification, NotificationCenterManager.getInstance().getStatusBar().getBarState());
        }
        RemoteInputController.processForRemoteInput(statusBarNotification.getNotification(), this.mContext);
        String key = statusBarNotification.getKey();
        boolean z = this.mEntryManager.getNotificationData().get(key) != null;
        if (ColorOSFeatureOption.isColorOSStyle() && z) {
            StatusBarNotification statusBarNotification2 = this.mEntryManager.getNotificationData().get(statusBarNotification.getKey()).notification;
            if (MCSUtil.isHighPriority(statusBarNotification2) && MCSUtil.isImportantPriority(statusBarNotification)) {
                NotificationStatisticUtil.dropPushHighNotification(this.mContext, statusBarNotification2);
            }
        }
        if (!StatusBar.ENABLE_CHILD_NOTIFICATIONS && this.mGroupManager.isChildInGroupWithSummary(statusBarNotification)) {
            if (z) {
                this.mEntryManager.removeNotification(key, rankingMap, 0);
                return;
            } else {
                this.mEntryManager.getNotificationData().updateRanking(rankingMap);
                return;
            }
        }
        if (z) {
            this.mEntryManager.updateNotification(statusBarNotification, rankingMap);
        } else {
            this.mEntryManager.addNotification(statusBarNotification, rankingMap);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationStatisticUtil.collectAddMcsNotification(this.mContext, statusBarNotification);
        }
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRemoved(final StatusBarNotification statusBarNotification, final NotificationListenerService.RankingMap rankingMap, final int i) {
        if (statusBarNotification == null || onPluginNotificationRemoved(statusBarNotification, rankingMap)) {
            return;
        }
        final String key = statusBarNotification.getKey();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mExtras.remove(key);
        }
        ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$NotificationListener$pYQmXDkOCfZMtAKfNrbpMOOSwdw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onNotificationRemoved$2$NotificationListener(statusBarNotification, i, key, rankingMap);
            }
        });
    }

    public /* synthetic */ void lambda$onNotificationRemoved$2$NotificationListener(StatusBarNotification statusBarNotification, int i, String str, NotificationListenerService.RankingMap rankingMap) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationStatisticUtil.onNotificationRemoved(this.mContext, statusBarNotification, i, NotificationCenterManager.getInstance().getStatusBar().getBarState(), this.mGroupManager);
        }
        this.mEntryManager.removeNotification(str, rankingMap, i);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            NotificationStatisticUtil.collectRemoveMcsNotification(this.mContext, statusBarNotification);
        }
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRemoved(StatusBarNotification statusBarNotification, NotificationListenerService.RankingMap rankingMap) {
        onNotificationRemoved(statusBarNotification, rankingMap, 0);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRankingUpdate(NotificationListenerService.RankingMap rankingMap) {
        if (rankingMap != null) {
            final NotificationListenerService.RankingMap rankingMapOnPluginRankingUpdate = onPluginRankingUpdate(rankingMap);
            ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$NotificationListener$MPB4hTnfgfJz099PViVIkkbEBIE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNotificationRankingUpdate$3$NotificationListener(rankingMapOnPluginRankingUpdate);
                }
            });
        }
    }

    public /* synthetic */ void lambda$onNotificationRankingUpdate$3$NotificationListener(NotificationListenerService.RankingMap rankingMap) {
        this.mEntryManager.updateNotificationRanking(rankingMap);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onSilentStatusBarIconsVisibilityChanged(boolean z) {
        Iterator<NotificationSettingsListener> it = this.mSettingsListeners.iterator();
        while (it.hasNext()) {
            it.next().onStatusBarIconsBehaviorChanged(z);
        }
    }

    public void registerAsSystemService() {
        try {
            registerAsSystemService(this.mContext, new ComponentName(this.mContext.getPackageName(), getClass().getCanonicalName()), -1);
        } catch (RemoteException e) {
            Log.e(TAG, "Unable to register notification listener", e);
        }
    }
}
