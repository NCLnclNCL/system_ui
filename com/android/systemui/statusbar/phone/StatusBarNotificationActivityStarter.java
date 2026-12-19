package com.android.systemui.statusbar.phone;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;
import android.service.dreams.IDreamManager;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import android.view.RemoteAnimationAdapter;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.statusbar.IStatusBarService;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.internal.widget.LockPatternUtils;
import com.android.systemui.ActivityIntentHelper;
import com.android.systemui.Dependency;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.bubbles.BubbleController;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationPresenter;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.RemoteInputController;
import com.android.systemui.statusbar.notification.ActivityLaunchAnimator;
import com.android.systemui.statusbar.notification.NotificationActivityStarter;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.logging.NotificationLogger;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.policy.HeadsUpUtil;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.HeadsUpHelper;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarNotificationActivityStarter implements NotificationActivityStarter {
    private static final int USER_CLONER = 999;
    private final ActivityIntentHelper mActivityIntentHelper;
    private final ActivityLaunchAnimator mActivityLaunchAnimator;
    private final ActivityStarter mActivityStarter;
    private final AssistManager mAssistManager;
    private final Handler mBackgroundHandler;
    private final IStatusBarService mBarService;
    private final BubbleController mBubbleController;
    private final CommandQueue mCommandQueue;
    private final Context mContext;
    private final IDreamManager mDreamManager;
    private final NotificationEntryManager mEntryManager;
    private final NotificationGroupManager mGroupManager;
    private final HeadsUpManagerPhone mHeadsUpManager;
    private boolean mIsCollapsingToShowActivityOverLockscreen;
    private final KeyguardManager mKeyguardManager;
    private final KeyguardMonitor mKeyguardMonitor;
    private final LockPatternUtils mLockPatternUtils;
    private final NotificationLockscreenUserManager mLockscreenUserManager;
    private final Handler mMainThreadHandler;
    private final MetricsLogger mMetricsLogger;
    private final NotificationInterruptionStateProvider mNotificationInterruptionStateProvider;
    private final NotificationPanelView mNotificationPanel;
    private final NotificationPresenter mPresenter;
    private final NotificationRemoteInputManager mRemoteInputManager;
    private final ShadeController mShadeController;
    private final StatusBarRemoteInputCallback mStatusBarRemoteInputCallback;
    private final StatusBarStateController mStatusBarStateController;
    private static final String TAG = "NotificationClickHandler";
    protected static final boolean DEBUG = Log.isLoggable(TAG, 3);

    public StatusBarNotificationActivityStarter(Context context, CommandQueue commandQueue, AssistManager assistManager, NotificationPanelView notificationPanelView, NotificationPresenter notificationPresenter, NotificationEntryManager notificationEntryManager, HeadsUpManagerPhone headsUpManagerPhone, ActivityStarter activityStarter, ActivityLaunchAnimator activityLaunchAnimator, IStatusBarService iStatusBarService, StatusBarStateController statusBarStateController, KeyguardManager keyguardManager, IDreamManager iDreamManager, NotificationRemoteInputManager notificationRemoteInputManager, StatusBarRemoteInputCallback statusBarRemoteInputCallback, NotificationGroupManager notificationGroupManager, NotificationLockscreenUserManager notificationLockscreenUserManager, ShadeController shadeController, KeyguardMonitor keyguardMonitor, NotificationInterruptionStateProvider notificationInterruptionStateProvider, MetricsLogger metricsLogger, LockPatternUtils lockPatternUtils, Handler handler, Handler handler2, ActivityIntentHelper activityIntentHelper, BubbleController bubbleController) {
        this.mContext = context;
        this.mNotificationPanel = notificationPanelView;
        this.mPresenter = notificationPresenter;
        this.mHeadsUpManager = headsUpManagerPhone;
        this.mActivityLaunchAnimator = activityLaunchAnimator;
        this.mBarService = iStatusBarService;
        this.mCommandQueue = commandQueue;
        this.mKeyguardManager = keyguardManager;
        this.mDreamManager = iDreamManager;
        this.mRemoteInputManager = notificationRemoteInputManager;
        this.mLockscreenUserManager = notificationLockscreenUserManager;
        this.mShadeController = shadeController;
        this.mKeyguardMonitor = keyguardMonitor;
        this.mActivityStarter = activityStarter;
        this.mEntryManager = notificationEntryManager;
        this.mStatusBarStateController = statusBarStateController;
        this.mNotificationInterruptionStateProvider = notificationInterruptionStateProvider;
        this.mMetricsLogger = metricsLogger;
        this.mAssistManager = assistManager;
        this.mGroupManager = notificationGroupManager;
        this.mLockPatternUtils = lockPatternUtils;
        this.mBackgroundHandler = handler2;
        this.mEntryManager.addNotificationEntryListener(new NotificationEntryListener() { // from class: com.android.systemui.statusbar.phone.StatusBarNotificationActivityStarter.1
            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onPendingEntryAdded(NotificationEntry notificationEntry) {
                StatusBarNotificationActivityStarter.this.handleFullScreenIntent(notificationEntry);
            }
        });
        this.mStatusBarRemoteInputCallback = statusBarRemoteInputCallback;
        this.mMainThreadHandler = handler;
        this.mActivityIntentHelper = activityIntentHelper;
        this.mBubbleController = bubbleController;
    }

    @Override // com.android.systemui.statusbar.notification.NotificationActivityStarter
    public void onNotificationClicked(final StatusBarNotification statusBarNotification, final ExpandableNotificationRow expandableNotificationRow) {
        if (this.mStatusBarStateController.getState() == 0) {
            collapseOnMainThread();
        }
        final RemoteInputController controller = this.mRemoteInputManager.getController();
        if (controller.isRemoteInputActive(expandableNotificationRow.getEntry()) && !TextUtils.isEmpty(expandableNotificationRow.getActiveRemoteInputText())) {
            controller.closeRemoteInputs();
            return;
        }
        Notification notification = statusBarNotification.getNotification();
        final PendingIntent pendingIntent = notification.contentIntent != null ? notification.contentIntent : notification.fullScreenIntent;
        boolean zIsBubble = expandableNotificationRow.getEntry().isBubble();
        if (pendingIntent == null && !zIsBubble) {
            Log.e(TAG, "onNotificationClicked called for non-clickable notification!");
            return;
        }
        final String key = statusBarNotification.getKey();
        final boolean z = (pendingIntent == null || !pendingIntent.isActivity() || zIsBubble) ? false : true;
        boolean z2 = z && this.mActivityIntentHelper.wouldLaunchResolverActivity(pendingIntent.getIntent(), this.mLockscreenUserManager.getCurrentUserId());
        final boolean zIsOccluded = this.mShadeController.isOccluded();
        boolean z3 = this.mKeyguardMonitor.isShowing() && pendingIntent != null && this.mActivityIntentHelper.wouldShowOverLockscreen(pendingIntent.getIntent(), this.mLockscreenUserManager.getCurrentUserId());
        final boolean z4 = z3;
        ActivityStarter.OnDismissAction onDismissAction = new ActivityStarter.OnDismissAction() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$yPRbQ0J1oyZW5IHADurUixbhRxg
            @Override // com.android.systemui.plugins.ActivityStarter.OnDismissAction
            public final boolean onDismiss() {
                return this.f$0.lambda$onNotificationClicked$0$StatusBarNotificationActivityStarter(statusBarNotification, expandableNotificationRow, controller, pendingIntent, key, z, zIsOccluded, z4);
            }
        };
        if (z3) {
            this.mIsCollapsingToShowActivityOverLockscreen = true;
            onDismissAction.onDismiss();
        } else {
            this.mActivityStarter.dismissKeyguardThenExecute(onDismissAction, null, z2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:20:0x004b  */
    /* JADX INFO: renamed from: handleNotificationClickAfterKeyguardDismissed, reason: merged with bridge method [inline-methods] */
    public boolean lambda$onNotificationClicked$0$StatusBarNotificationActivityStarter(final StatusBarNotification statusBarNotification, final ExpandableNotificationRow expandableNotificationRow, final RemoteInputController remoteInputController, final PendingIntent pendingIntent, final String str, final boolean z, final boolean z2, boolean z3) {
        final StatusBarNotification statusBarNotification2;
        HeadsUpManagerPhone headsUpManagerPhone = this.mHeadsUpManager;
        if (headsUpManagerPhone != null && headsUpManagerPhone.isAlerting(str)) {
            if (this.mPresenter.isPresenterFullyCollapsed()) {
                HeadsUpUtil.setIsClickedHeadsUpNotification(expandableNotificationRow, true);
            }
            this.mHeadsUpManager.removeNotification(statusBarNotification.getKey(), true);
        }
        if (shouldAutoCancel(statusBarNotification) && this.mGroupManager.isOnlyChildInGroup(statusBarNotification)) {
            StatusBarNotification statusBarNotification3 = this.mGroupManager.getLogicalGroupSummary(statusBarNotification).notification;
            if (shouldAutoCancel(statusBarNotification3)) {
                statusBarNotification2 = statusBarNotification3;
            } else {
                statusBarNotification2 = null;
            }
        } else {
            statusBarNotification2 = null;
        }
        Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$H4WWHLQEcsZwa09U0GneoOwngZE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleNotificationClickAfterKeyguardDismissed$1$StatusBarNotificationActivityStarter(statusBarNotification, expandableNotificationRow, remoteInputController, pendingIntent, str, z, z2, statusBarNotification2);
            }
        };
        if (z3) {
            this.mShadeController.addPostCollapseAction(runnable);
            this.mShadeController.collapsePanel(true);
        } else if (this.mKeyguardMonitor.isShowing() && this.mShadeController.isOccluded()) {
            this.mShadeController.addAfterKeyguardGoneRunnable(runnable);
            this.mShadeController.collapsePanel();
        } else {
            this.mBackgroundHandler.postAtFrontOfQueue(runnable);
        }
        return !this.mNotificationPanel.isFullyCollapsed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleNotificationClickAfterPanelCollapsed, reason: merged with bridge method [inline-methods] */
    public void lambda$handleNotificationClickAfterKeyguardDismissed$1$StatusBarNotificationActivityStarter(StatusBarNotification statusBarNotification, ExpandableNotificationRow expandableNotificationRow, RemoteInputController remoteInputController, PendingIntent pendingIntent, String str, boolean z, boolean z2, StatusBarNotification statusBarNotification2) {
        try {
            ActivityManager.getService().resumeAppSwitches();
        } catch (RemoteException unused) {
        }
        if (z) {
            int identifier = pendingIntent.getCreatorUserHandle().getIdentifier();
            if (this.mLockPatternUtils.isSeparateProfileChallengeEnabled(identifier) && this.mKeyguardManager.isDeviceLocked(identifier) && this.mStatusBarRemoteInputCallback.startWorkChallengeIfNecessary(identifier, pendingIntent.getIntentSender(), str)) {
                collapseOnMainThread();
                return;
            }
        }
        NotificationEntry entry = expandableNotificationRow.getEntry();
        boolean zIsBubble = entry.isBubble();
        Intent intentPutExtra = null;
        CharSequence charSequence = !TextUtils.isEmpty(entry.remoteInputText) ? entry.remoteInputText : null;
        if (!TextUtils.isEmpty(charSequence) && !remoteInputController.isSpinning(entry.key)) {
            intentPutExtra = new Intent().putExtra("android.remoteInputDraft", charSequence.toString());
        }
        if (zIsBubble) {
            expandBubbleStackOnMainThread(str);
        } else {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                NotificationCenterManager.getInstance().handleAppForNotification(statusBarNotification);
            }
            startNotificationIntent(pendingIntent, intentPutExtra, expandableNotificationRow, z2, z);
        }
        if (z || zIsBubble) {
            this.mAssistManager.hideAssist();
        }
        if (shouldCollapse()) {
            collapseOnMainThread();
        }
        try {
            this.mBarService.onNotificationClick(str, NotificationVisibility.obtain(str, this.mEntryManager.getNotificationData().getRank(str), this.mEntryManager.getNotificationData().getActiveNotifications().size(), true, NotificationLogger.getNotificationLocation(this.mEntryManager.getNotificationData().get(str))));
        } catch (RemoteException unused2) {
        }
        if (!zIsBubble) {
            if (statusBarNotification2 != null) {
                removeNotification(statusBarNotification2);
            }
            if (shouldAutoCancel(statusBarNotification) || this.mRemoteInputManager.isNotificationKeptForRemoteInputHistory(str)) {
                removeNotification(statusBarNotification);
            }
        }
        this.mIsCollapsingToShowActivityOverLockscreen = false;
    }

    private void expandBubbleStackOnMainThread(final String str) {
        if (Looper.getMainLooper().isCurrentThread()) {
            this.mBubbleController.expandStackAndSelectBubble(str);
        } else {
            this.mMainThreadHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$SAG_ctHvOhll_OxtSg-OBbXZGGw
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$expandBubbleStackOnMainThread$2$StatusBarNotificationActivityStarter(str);
                }
            });
        }
    }

    public /* synthetic */ void lambda$expandBubbleStackOnMainThread$2$StatusBarNotificationActivityStarter(String str) {
        this.mBubbleController.expandStackAndSelectBubble(str);
    }

    private void startNotificationIntent(PendingIntent pendingIntent, Intent intent, ExpandableNotificationRow expandableNotificationRow, boolean z, boolean z2) {
        RemoteAnimationAdapter launchAnimation = this.mActivityLaunchAnimator.getLaunchAnimation(expandableNotificationRow, z);
        if (launchAnimation != null) {
            try {
                ActivityTaskManager.getService().registerRemoteAnimationForNextActivityStart(pendingIntent.getCreatorPackage(), launchAnimation);
            } catch (PendingIntent.CanceledException | RemoteException e) {
                Log.w(TAG, "Sending contentIntent failed: " + e);
                return;
            }
        }
        int iSendAndReturnResult = pendingIntent.sendAndReturnResult(this.mContext, 0, intent, null, null, null, StatusBar.getActivityOptions(launchAnimation));
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "startNotificationIntent invoked for intent: " + pendingIntent.getIntent() + "--launchResult: " + iSendAndReturnResult);
        this.mActivityLaunchAnimator.setLaunchResult(iSendAndReturnResult, z2);
    }

    @Override // com.android.systemui.statusbar.notification.NotificationActivityStarter
    public void startNotificationGutsIntent(final Intent intent, final int i, final ExpandableNotificationRow expandableNotificationRow) {
        this.mActivityStarter.dismissKeyguardThenExecute(new ActivityStarter.OnDismissAction() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$BHXXQuNeMgt9h5jtot_NHlUnaKo
            @Override // com.android.systemui.plugins.ActivityStarter.OnDismissAction
            public final boolean onDismiss() {
                return this.f$0.lambda$startNotificationGutsIntent$6$StatusBarNotificationActivityStarter(i, intent, expandableNotificationRow);
            }
        }, null, false);
    }

    public /* synthetic */ boolean lambda$startNotificationGutsIntent$6$StatusBarNotificationActivityStarter(final int i, final Intent intent, final ExpandableNotificationRow expandableNotificationRow) {
        AsyncTask.execute(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$d-qAb22PqFuKcQx5m-fGxNy181E
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$5$StatusBarNotificationActivityStarter(i, intent, expandableNotificationRow);
            }
        });
        return true;
    }

    public /* synthetic */ void lambda$null$5$StatusBarNotificationActivityStarter(int i, Intent intent, ExpandableNotificationRow expandableNotificationRow) {
        int iStartActivities;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            try {
                iStartActivities = TaskStackBuilder.create(this.mContext).addNextIntentWithParentStack(intent).startActivities(StatusBar.getActivityOptions(null), UserHandle.getUserId(i) == 999 ? UserHandle.OWNER : UserHandle.getUserHandleForUid(i));
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "failed to start detail activity:" + e);
                iStartActivities = -92;
            }
            this.mActivityLaunchAnimator.setLaunchResult(iStartActivities, true);
            this.mMainThreadHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$e3ryWscPM4YLLJw9xySX9PlCCyU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$3$StatusBarNotificationActivityStarter();
                }
            });
            return;
        }
        this.mActivityLaunchAnimator.setLaunchResult(TaskStackBuilder.create(this.mContext).addNextIntentWithParentStack(intent).startActivities(StatusBar.getActivityOptions(this.mActivityLaunchAnimator.getLaunchAnimation(expandableNotificationRow, this.mShadeController.isOccluded())), new UserHandle(UserHandle.getUserId(i))), true);
        if (shouldCollapse()) {
            this.mMainThreadHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$TSAETmly9Tu-2kqQhaHObxqWOeo
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$4$StatusBarNotificationActivityStarter();
                }
            });
        }
    }

    public /* synthetic */ void lambda$null$3$StatusBarNotificationActivityStarter() {
        this.mCommandQueue.animateCollapsePanels(2, true);
    }

    public /* synthetic */ void lambda$null$4$StatusBarNotificationActivityStarter() {
        this.mCommandQueue.animateCollapsePanels(2, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFullScreenIntent(final NotificationEntry notificationEntry) {
        if (this.mNotificationInterruptionStateProvider.shouldHeadsUp(notificationEntry) || notificationEntry.notification.getNotification().fullScreenIntent == null) {
            return;
        }
        if (shouldSuppressFullScreenIntent(notificationEntry)) {
            if (DEBUG) {
                Log.d(TAG, "No Fullscreen intent: suppressed by DND: " + notificationEntry.key);
                return;
            }
            return;
        }
        if (notificationEntry.importance < 4) {
            if (DEBUG) {
                Log.d(TAG, "No Fullscreen intent: not important enough: " + notificationEntry.key);
                return;
            }
            return;
        }
        ((UiOffloadThread) Dependency.get(UiOffloadThread.class)).submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$zLqLQQkSFj0iQaMqD-oKX7X1wmE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleFullScreenIntent$7$StatusBarNotificationActivityStarter(notificationEntry);
            }
        });
        if (DEBUG) {
            Log.d(TAG, "Notification has fullScreenIntent; sending fullScreenIntent");
        }
        try {
            notificationEntry.notification.getNotification().fullScreenIntent.send();
            notificationEntry.notifyFullScreenIntentLaunched();
            this.mMetricsLogger.count("note_fullscreen", 1);
        } catch (PendingIntent.CanceledException unused) {
        }
    }

    public /* synthetic */ void lambda$handleFullScreenIntent$7$StatusBarNotificationActivityStarter(NotificationEntry notificationEntry) {
        try {
            if (NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class) == null || !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isAwakenNotification(notificationEntry.notification)) {
                return;
            }
            this.mDreamManager.awaken();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // com.android.systemui.statusbar.notification.NotificationActivityStarter
    public boolean isCollapsingToShowActivityOverLockscreen() {
        return this.mIsCollapsingToShowActivityOverLockscreen;
    }

    private static boolean shouldAutoCancel(StatusBarNotification statusBarNotification) {
        int i = statusBarNotification.getNotification().flags;
        return (i & 16) == 16 && (i & 64) == 0;
    }

    private void collapseOnMainThread() {
        if (Looper.getMainLooper().isCurrentThread()) {
            this.mShadeController.collapsePanel();
            return;
        }
        Handler handler = this.mMainThreadHandler;
        final ShadeController shadeController = this.mShadeController;
        shadeController.getClass();
        handler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$XDmf1V0qHGBRkx-V63RRNIpOXuQ
            @Override // java.lang.Runnable
            public final void run() {
                shadeController.collapsePanel();
            }
        });
    }

    private boolean shouldCollapse() {
        return (this.mStatusBarStateController.getState() == 0 && this.mActivityLaunchAnimator.isAnimationPending()) ? false : true;
    }

    private boolean shouldSuppressFullScreenIntent(NotificationEntry notificationEntry) {
        if (this.mPresenter.isDeviceInVrMode()) {
            return true;
        }
        return notificationEntry.shouldSuppressFullScreenIntent();
    }

    private void removeNotification(final StatusBarNotification statusBarNotification) {
        this.mMainThreadHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$NB5bC9BNG5fFnXESajqFQuzYCY4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$removeNotification$9$StatusBarNotificationActivityStarter(statusBarNotification);
            }
        });
    }

    public /* synthetic */ void lambda$removeNotification$9$StatusBarNotificationActivityStarter(final StatusBarNotification statusBarNotification) {
        Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarNotificationActivityStarter$yv9o0BiL8Fjz0nhGdCK0d4Cczxk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$8$StatusBarNotificationActivityStarter(statusBarNotification);
            }
        };
        if (this.mPresenter.isCollapsing()) {
            this.mShadeController.addPostCollapseAction(runnable);
        } else {
            runnable.run();
        }
    }

    public /* synthetic */ void lambda$null$8$StatusBarNotificationActivityStarter(StatusBarNotification statusBarNotification) {
        this.mEntryManager.performRemoveNotification(statusBarNotification, 1);
    }
}
