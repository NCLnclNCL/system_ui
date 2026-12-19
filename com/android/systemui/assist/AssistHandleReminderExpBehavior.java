package com.android.systemui.assist;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.OppoScreenDragUtil;
import androidx.annotation.Nullable;
import com.android.internal.config.sysui.SystemUiDeviceConfigFlags;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.PackageManagerWrapper;
import com.android.systemui.shared.system.TaskStackChangeListener;
import com.coloros.common.feature.ColorOSFeatureOption;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes2.dex */
final class AssistHandleReminderExpBehavior implements AssistHandleBehaviorController.BehaviorController {
    private static final int COLOR_DEFAULT_LEARNING_COUNT = 4;
    private static final int DEFAULT_LEARNING_COUNT = 10;
    private static final long DEFAULT_SHOW_AND_GO_DELAYED_SHORT_DELAY_MS = 150;
    private static final boolean DEFAULT_SHOW_WHEN_TAUGHT = false;
    private static final boolean DEFAULT_SUPPRESS_ON_APPS = true;
    private static final boolean DEFAULT_SUPPRESS_ON_LAUNCHER = false;
    private static final boolean DEFAULT_SUPPRESS_ON_LOCKSCREEN = true;
    private static final String LEARNED_HINT_LAST_SHOWN_KEY = "reminder_exp_learned_hint_last_shown";
    private static final String LEARNING_EVENT_COUNT_KEY = "reminder_exp_learning_event_count";
    private static final String LEARNING_TIME_ELAPSED_KEY = "reminder_exp_learning_time_elapsed";

    @Nullable
    private AssistHandleCallbacks mAssistHandleCallbacks;
    private int mConsecutiveTaskSwitches;

    @Nullable
    private Context mContext;

    @Nullable
    private ComponentName mDefaultHome;
    private final Handler mHandler;
    private boolean mIsDozing;
    private boolean mIsLauncherShowing;
    private boolean mIsLearned;
    private boolean mIsNavBarHidden;
    private long mLastLearningTimestamp;
    private long mLearnedHintLastShownEpochDay;
    private int mLearningCount;
    private long mLearningTimeElapsed;
    private boolean mOnLockscreen;
    private final PhenotypeHelper mPhenotypeHelper;
    private int mRunningTaskId;
    private static final long DEFAULT_LEARNING_TIME_MS = TimeUnit.DAYS.toMillis(10);
    private static final long COLOR_DEFAULT_LEARNING_TIME_MS = TimeUnit.DAYS.toMillis(3);
    private static final long DEFAULT_SHOW_AND_GO_DELAYED_LONG_DELAY_MS = TimeUnit.SECONDS.toMillis(1);
    private static final long COLOR_DEFAULT_SHOW_AND_GO_DELAYED_LONG_DELAY_MS = TimeUnit.SECONDS.toMillis(3);
    private static final long DEFAULT_SHOW_AND_GO_DELAY_RESET_TIMEOUT_MS = TimeUnit.SECONDS.toMillis(3);
    private static final String[] DEFAULT_HOME_CHANGE_ACTIONS = {PackageManagerWrapper.ACTION_PREFERRED_ACTIVITY_CHANGED, "android.intent.action.BOOT_COMPLETED", "android.intent.action.PACKAGE_ADDED", "android.intent.action.PACKAGE_CHANGED", "android.intent.action.PACKAGE_REMOVED"};
    private final StatusBarStateController.StateListener mStatusBarStateListener = new StatusBarStateController.StateListener() { // from class: com.android.systemui.assist.AssistHandleReminderExpBehavior.1
        @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
        public void onStateChanged(int i) {
            AssistHandleReminderExpBehavior.this.handleStatusBarStateChanged(i);
        }

        @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
        public void onDozingChanged(boolean z) {
            AssistHandleReminderExpBehavior.this.handleDozingChanged(z);
        }
    };
    private final TaskStackChangeListener mTaskStackChangeListener = new TaskStackChangeListener() { // from class: com.android.systemui.assist.AssistHandleReminderExpBehavior.2
        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onTaskMovedToFront(ActivityManager.RunningTaskInfo runningTaskInfo) {
            AssistHandleReminderExpBehavior.this.handleTaskStackTopChanged(runningTaskInfo.taskId, runningTaskInfo.topActivity);
        }

        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onTaskCreated(int i, ComponentName componentName) {
            AssistHandleReminderExpBehavior.this.handleTaskStackTopChanged(i, componentName);
        }
    };
    private final OverviewProxyService.OverviewProxyListener mOverviewProxyListener = new OverviewProxyService.OverviewProxyListener() { // from class: com.android.systemui.assist.AssistHandleReminderExpBehavior.3
        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void onOverviewShown(boolean z) {
            AssistHandleReminderExpBehavior.this.handleOverviewShown();
        }

        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void onSystemUiStateChanged(int i) {
            AssistHandleReminderExpBehavior.this.handleSystemUiStateChanged(i);
        }
    };
    private final BroadcastReceiver mDefaultHomeBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.assist.AssistHandleReminderExpBehavior.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AssistHandleReminderExpBehavior.this.mDefaultHome = AssistHandleReminderExpBehavior.getCurrentDefaultHome();
        }
    };
    private final Runnable mResetConsecutiveTaskSwitches = new Runnable() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleReminderExpBehavior$pwcnWUhYSvHUPTaX_vnnVqcvKYA
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.resetConsecutiveTaskSwitches();
        }
    };
    private final StatusBarStateController mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
    private final ActivityManagerWrapper mActivityManagerWrapper = ActivityManagerWrapper.getInstance();
    private final OverviewProxyService mOverviewProxyService = (OverviewProxyService) Dependency.get(OverviewProxyService.class);
    private final IntentFilter mDefaultHomeIntentFilter = new IntentFilter();

    private static boolean isNavBarHidden(int i) {
        return (i & 2) != 0;
    }

    private boolean onLockscreen(int i) {
        return i == 1 || i == 2;
    }

    AssistHandleReminderExpBehavior(Handler handler, PhenotypeHelper phenotypeHelper) {
        this.mHandler = handler;
        this.mPhenotypeHelper = phenotypeHelper;
        for (String str : DEFAULT_HOME_CHANGE_ACTIONS) {
            this.mDefaultHomeIntentFilter.addAction(str);
        }
    }

    @Override // com.android.systemui.assist.AssistHandleBehaviorController.BehaviorController
    public void onModeActivated(Context context, AssistHandleCallbacks assistHandleCallbacks) {
        this.mContext = context;
        this.mAssistHandleCallbacks = assistHandleCallbacks;
        this.mConsecutiveTaskSwitches = 0;
        this.mDefaultHome = getCurrentDefaultHome();
        context.registerReceiver(this.mDefaultHomeBroadcastReceiver, this.mDefaultHomeIntentFilter);
        this.mOnLockscreen = onLockscreen(this.mStatusBarStateController.getState());
        this.mIsDozing = this.mStatusBarStateController.isDozing();
        this.mStatusBarStateController.addCallback(this.mStatusBarStateListener);
        ActivityManager.RunningTaskInfo runningTask = this.mActivityManagerWrapper.getRunningTask();
        this.mRunningTaskId = runningTask == null ? 0 : runningTask.taskId;
        this.mActivityManagerWrapper.registerTaskStackListener(this.mTaskStackChangeListener);
        this.mOverviewProxyService.addCallback(this.mOverviewProxyListener);
        this.mLearningTimeElapsed = Settings.Secure.getLong(context.getContentResolver(), LEARNING_TIME_ELAPSED_KEY, 0L);
        this.mLearningCount = Settings.Secure.getInt(context.getContentResolver(), LEARNING_EVENT_COUNT_KEY, 0);
        this.mLearnedHintLastShownEpochDay = Settings.Secure.getLong(context.getContentResolver(), LEARNED_HINT_LAST_SHOWN_KEY, 0L);
        this.mLastLearningTimestamp = SystemClock.uptimeMillis();
        callbackForCurrentState(false);
    }

    @Override // com.android.systemui.assist.AssistHandleBehaviorController.BehaviorController
    public void onModeDeactivated() {
        this.mAssistHandleCallbacks = null;
        Context context = this.mContext;
        if (context != null) {
            context.unregisterReceiver(this.mDefaultHomeBroadcastReceiver);
            Settings.Secure.putLong(this.mContext.getContentResolver(), LEARNING_TIME_ELAPSED_KEY, 0L);
            Settings.Secure.putInt(this.mContext.getContentResolver(), LEARNING_EVENT_COUNT_KEY, 0);
            Settings.Secure.putLong(this.mContext.getContentResolver(), LEARNED_HINT_LAST_SHOWN_KEY, 0L);
            this.mContext = null;
        }
        this.mStatusBarStateController.removeCallback(this.mStatusBarStateListener);
        this.mActivityManagerWrapper.unregisterTaskStackListener(this.mTaskStackChangeListener);
        this.mOverviewProxyService.removeCallback(this.mOverviewProxyListener);
    }

    @Override // com.android.systemui.assist.AssistHandleBehaviorController.BehaviorController
    public void onAssistantGesturePerformed() {
        Context context = this.mContext;
        if (context == null) {
            return;
        }
        ContentResolver contentResolver = context.getContentResolver();
        int i = this.mLearningCount + 1;
        this.mLearningCount = i;
        Settings.Secure.putLong(contentResolver, LEARNING_EVENT_COUNT_KEY, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @Nullable
    public static ComponentName getCurrentDefaultHome() {
        ArrayList<ResolveInfo> arrayList = new ArrayList();
        ComponentName homeActivities = PackageManagerWrapper.getInstance().getHomeActivities(arrayList);
        if (homeActivities != null) {
            return homeActivities;
        }
        int i = Integer.MIN_VALUE;
        while (true) {
            ComponentName componentName = null;
            for (ResolveInfo resolveInfo : arrayList) {
                if (resolveInfo.priority > i) {
                    componentName = resolveInfo.activityInfo.getComponentName();
                    i = resolveInfo.priority;
                } else if (resolveInfo.priority == i) {
                }
            }
            return componentName;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStatusBarStateChanged(int i) {
        boolean zOnLockscreen = onLockscreen(i);
        if (this.mOnLockscreen == zOnLockscreen) {
            return;
        }
        resetConsecutiveTaskSwitches();
        this.mOnLockscreen = zOnLockscreen;
        callbackForCurrentState(!zOnLockscreen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDozingChanged(boolean z) {
        if (this.mIsDozing == z) {
            return;
        }
        resetConsecutiveTaskSwitches();
        this.mIsDozing = z;
        callbackForCurrentState(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTaskStackTopChanged(int i, @Nullable ComponentName componentName) {
        if (this.mRunningTaskId == i || componentName == null) {
            return;
        }
        this.mRunningTaskId = i;
        this.mIsLauncherShowing = componentName.equals(this.mDefaultHome);
        if (this.mIsLauncherShowing) {
            resetConsecutiveTaskSwitches();
        } else {
            rescheduleConsecutiveTaskSwitchesReset();
            this.mConsecutiveTaskSwitches++;
        }
        callbackForCurrentState(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSystemUiStateChanged(int i) {
        boolean zIsNavBarHidden = isNavBarHidden(i);
        if (this.mIsNavBarHidden == zIsNavBarHidden) {
            return;
        }
        resetConsecutiveTaskSwitches();
        this.mIsNavBarHidden = zIsNavBarHidden;
        callbackForCurrentState(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOverviewShown() {
        resetConsecutiveTaskSwitches();
        callbackForCurrentState(false);
    }

    private void callbackForCurrentState(boolean z) {
        updateLearningStatus();
        if (this.mIsLearned) {
            callbackForLearnedState(z);
        } else {
            callbackForUnlearnedState();
        }
    }

    private void callbackForLearnedState(boolean z) {
        if (this.mAssistHandleCallbacks == null) {
            return;
        }
        if (this.mIsDozing || this.mIsNavBarHidden || this.mOnLockscreen || !getShowWhenTaught()) {
            this.mAssistHandleCallbacks.hide();
            return;
        }
        if (z) {
            long epochDay = LocalDate.now().toEpochDay();
            if (this.mLearnedHintLastShownEpochDay < epochDay) {
                Context context = this.mContext;
                if (context != null) {
                    Settings.Secure.putLong(context.getContentResolver(), LEARNED_HINT_LAST_SHOWN_KEY, epochDay);
                }
                this.mLearnedHintLastShownEpochDay = epochDay;
                this.mAssistHandleCallbacks.showAndGo();
            }
        }
    }

    private void callbackForUnlearnedState() {
        if (this.mAssistHandleCallbacks == null) {
            return;
        }
        if (this.mIsDozing || this.mIsNavBarHidden || isSuppressed()) {
            this.mAssistHandleCallbacks.hide();
            return;
        }
        if (this.mOnLockscreen) {
            this.mAssistHandleCallbacks.showAndStay();
            return;
        }
        if (this.mIsLauncherShowing) {
            this.mAssistHandleCallbacks.showAndGo();
        } else if (this.mConsecutiveTaskSwitches == 1) {
            this.mAssistHandleCallbacks.showAndGoDelayed(getShowAndGoDelayedShortDelayMs(), false);
        } else {
            this.mAssistHandleCallbacks.showAndGoDelayed(getShowAndGoDelayedLongDelayMs(), true);
        }
    }

    private boolean isSuppressed() {
        if (ColorOSFeatureOption.isColorOSStyle() && OppoScreenDragUtil.isDragState()) {
            return true;
        }
        if (this.mOnLockscreen) {
            return getSuppressOnLockscreen();
        }
        if (this.mIsLauncherShowing) {
            return getSuppressOnLauncher();
        }
        return getSuppressOnApps();
    }

    private void updateLearningStatus() {
        if (this.mContext == null) {
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis();
        this.mLearningTimeElapsed += jUptimeMillis - this.mLastLearningTimestamp;
        this.mLastLearningTimestamp = jUptimeMillis;
        Settings.Secure.putLong(this.mContext.getContentResolver(), LEARNING_TIME_ELAPSED_KEY, this.mLearningTimeElapsed);
        this.mIsLearned = this.mLearningCount >= getLearningCount() || this.mLearningTimeElapsed >= getLearningTimeMs();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetConsecutiveTaskSwitches() {
        this.mHandler.removeCallbacks(this.mResetConsecutiveTaskSwitches);
        this.mConsecutiveTaskSwitches = 0;
    }

    private void rescheduleConsecutiveTaskSwitchesReset() {
        this.mHandler.removeCallbacks(this.mResetConsecutiveTaskSwitches);
        this.mHandler.postDelayed(this.mResetConsecutiveTaskSwitches, getShowAndGoDelayResetTimeoutMs());
    }

    private long getLearningTimeMs() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_LEARN_TIME_MS, ColorOSFeatureOption.isColorOSStyle() ? COLOR_DEFAULT_LEARNING_TIME_MS : DEFAULT_LEARNING_TIME_MS);
    }

    private int getLearningCount() {
        return this.mPhenotypeHelper.getInt(SystemUiDeviceConfigFlags.ASSIST_HANDLES_LEARN_COUNT, ColorOSFeatureOption.isColorOSStyle() ? 4 : 10);
    }

    private long getShowAndGoDelayedShortDelayMs() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAYED_SHORT_DELAY_MS, 150L);
    }

    private long getShowAndGoDelayedLongDelayMs() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAYED_LONG_DELAY_MS, ColorOSFeatureOption.isColorOSStyle() ? COLOR_DEFAULT_SHOW_AND_GO_DELAYED_LONG_DELAY_MS : DEFAULT_SHOW_AND_GO_DELAYED_LONG_DELAY_MS);
    }

    private long getShowAndGoDelayResetTimeoutMs() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAY_RESET_TIMEOUT_MS, DEFAULT_SHOW_AND_GO_DELAY_RESET_TIMEOUT_MS);
    }

    private boolean getSuppressOnLockscreen() {
        return this.mPhenotypeHelper.getBoolean(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_LOCKSCREEN, true);
    }

    private boolean getSuppressOnLauncher() {
        return this.mPhenotypeHelper.getBoolean(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_LAUNCHER, false);
    }

    private boolean getSuppressOnApps() {
        return this.mPhenotypeHelper.getBoolean(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_APPS, true);
    }

    private boolean getShowWhenTaught() {
        return this.mPhenotypeHelper.getBoolean(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_WHEN_TAUGHT, false);
    }

    @Override // com.android.systemui.assist.AssistHandleBehaviorController.BehaviorController
    public void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "Current AssistHandleReminderExpBehavior State:");
        printWriter.println(str + "   mOnLockscreen=" + this.mOnLockscreen);
        printWriter.println(str + "   mIsDozing=" + this.mIsDozing);
        printWriter.println(str + "   mRunningTaskId=" + this.mRunningTaskId);
        printWriter.println(str + "   mDefaultHome=" + this.mDefaultHome);
        printWriter.println(str + "   mIsNavBarHidden=" + this.mIsNavBarHidden);
        printWriter.println(str + "   mIsLauncherShowing=" + this.mIsLauncherShowing);
        printWriter.println(str + "   mConsecutiveTaskSwitches=" + this.mConsecutiveTaskSwitches);
        printWriter.println(str + "   mIsLearned=" + this.mIsLearned);
        printWriter.println(str + "   mLastLearningTimestamp=" + this.mLastLearningTimestamp);
        printWriter.println(str + "   mLearningTimeElapsed=" + this.mLearningTimeElapsed);
        printWriter.println(str + "   mLearningCount=" + this.mLearningCount);
        printWriter.println(str + "   mLearnedHintLastShownEpochDay=" + this.mLearnedHintLastShownEpochDay);
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("   mAssistHandleCallbacks present: ");
        sb.append(this.mAssistHandleCallbacks != null);
        printWriter.println(sb.toString());
        printWriter.println(str + "   Phenotype Flags:");
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_LEARN_TIME_MS + "=" + getLearningTimeMs());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_LEARN_COUNT + "=" + getLearningCount());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAYED_SHORT_DELAY_MS + "=" + getShowAndGoDelayedShortDelayMs());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAYED_LONG_DELAY_MS + "=" + getShowAndGoDelayedLongDelayMs());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DELAY_RESET_TIMEOUT_MS + "=" + getShowAndGoDelayResetTimeoutMs());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_LOCKSCREEN + "=" + getSuppressOnLockscreen());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_LAUNCHER + "=" + getSuppressOnLauncher());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SUPPRESS_ON_APPS + "=" + getSuppressOnApps());
        printWriter.println(str + "      " + SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_WHEN_TAUGHT + "=" + getShowWhenTaught());
    }
}
