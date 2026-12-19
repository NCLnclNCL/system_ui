package com.android.systemui.assist;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import android.provider.DeviceConfig;
import android.util.Log;
import androidx.annotation.Nullable;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.app.AssistUtils;
import com.android.internal.config.sysui.SystemUiDeviceConfigFlags;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.DumpController;
import com.android.systemui.Dumpable;
import com.android.systemui.ScreenDecorations;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.statusbar.phone.NavigationModeController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.util.NavBarUtils;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes2.dex */
public final class AssistHandleBehaviorController implements AssistHandleCallbacks, Dumpable {
    private static final long DEFAULT_SHOWN_FREQUENCY_THRESHOLD_MS = 0;
    private static final String TAG = "AssistHandleBehavior";
    private final AssistUtils mAssistUtils;
    private final Map<AssistHandleBehavior, BehaviorController> mBehaviorMap;
    private final Context mContext;
    private AssistHandleBehavior mCurrentBehavior;
    private final Handler mHandler;
    private long mHandlesLastHiddenAt;
    private boolean mHandlesShowing;
    private final Runnable mHideHandles;
    private boolean mInGesturalMode;
    private final PhenotypeHelper mPhenotypeHelper;
    private final Supplier<ScreenDecorations> mScreenDecorationsSupplier;
    private final Runnable mShowAndGo;
    private static final long DEFAULT_SHOW_AND_GO_DURATION_MS = TimeUnit.SECONDS.toMillis(3);
    private static final AssistHandleBehavior DEFAULT_BEHAVIOR = AssistHandleBehavior.REMINDER_EXP;

    interface BehaviorController {
        default void dump(PrintWriter printWriter, String str) {
        }

        default void onAssistantGesturePerformed() {
        }

        void onModeActivated(Context context, AssistHandleCallbacks assistHandleCallbacks);

        default void onModeDeactivated() {
        }
    }

    AssistHandleBehaviorController(final Context context, AssistUtils assistUtils, Handler handler) {
        this(context, assistUtils, handler, new Supplier() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$YVZbhjPAFxzfykYNnZr-_WVxBbM
            @Override // java.util.function.Supplier
            public final Object get() {
                return AssistHandleBehaviorController.lambda$new$0(context);
            }
        }, new PhenotypeHelper(), null);
    }

    static /* synthetic */ ScreenDecorations lambda$new$0(Context context) {
        return (ScreenDecorations) SysUiServiceProvider.getComponent(context, ScreenDecorations.class);
    }

    @VisibleForTesting
    AssistHandleBehaviorController(Context context, AssistUtils assistUtils, Handler handler, Supplier<ScreenDecorations> supplier, PhenotypeHelper phenotypeHelper, @Nullable BehaviorController behaviorController) {
        this.mHideHandles = new Runnable() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$XubZVLOT9vWCBnL-QqZRgbOELVA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.hideHandles();
            }
        };
        this.mShowAndGo = new Runnable() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$oeveMWAQo5jd5bG1H5Ci7Dy4X74
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.showAndGoInternal();
            }
        };
        this.mBehaviorMap = new EnumMap(AssistHandleBehavior.class);
        this.mHandlesShowing = false;
        this.mCurrentBehavior = AssistHandleBehavior.OFF;
        this.mContext = context;
        this.mAssistUtils = assistUtils;
        this.mHandler = handler;
        this.mScreenDecorationsSupplier = supplier;
        this.mPhenotypeHelper = phenotypeHelper;
        this.mBehaviorMap.put(AssistHandleBehavior.OFF, new AssistHandleOffBehavior());
        this.mBehaviorMap.put(AssistHandleBehavior.LIKE_HOME, new AssistHandleLikeHomeBehavior());
        this.mBehaviorMap.put(AssistHandleBehavior.REMINDER_EXP, new AssistHandleReminderExpBehavior(handler, phenotypeHelper));
        if (behaviorController != null) {
            this.mBehaviorMap.put(AssistHandleBehavior.TEST, behaviorController);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mInGesturalMode = NavBarUtils.INSTANCE.isGesturalMode(context);
            NavStateObserver.getInstance().addListener(new IObserverListener() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$XmmqnuLTh5Qv7vsVkw0LLH6Z8Bo
                @Override // com.coloros.systemui.common.observer.IObserverListener
                public final void onChange(boolean z) {
                    this.f$0.lambda$new$1$AssistHandleBehaviorController(z);
                }
            });
        } else {
            this.mInGesturalMode = QuickStepContract.isGesturalMode(((NavigationModeController) Dependency.get(NavigationModeController.class)).addListener(new NavigationModeController.ModeChangedListener() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$UX7PPcltnlTgxyL7MxmLbVmQRcI
                @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
                public final void onNavigationModeChanged(int i) {
                    this.f$0.handleNavigationModeChange(i);
                }
            }));
        }
        setBehavior(getBehaviorMode());
        PhenotypeHelper phenotypeHelper2 = this.mPhenotypeHelper;
        final Handler handler2 = this.mHandler;
        handler2.getClass();
        phenotypeHelper2.addOnPropertiesChangedListener(new Executor() { // from class: com.android.systemui.assist.-$$Lambda$LfzJt661qZfn2w-6SYHFbD3aMy0
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                handler2.post(runnable);
            }
        }, new DeviceConfig.OnPropertiesChangedListener() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$BjXttSFgwlGnsLK_jGFQ2dOOgf4
            public final void onPropertiesChanged(DeviceConfig.Properties properties) {
                this.f$0.lambda$new$2$AssistHandleBehaviorController(properties);
            }
        });
        ((DumpController) Dependency.get(DumpController.class)).addListener(this);
    }

    public /* synthetic */ void lambda$new$1$AssistHandleBehaviorController(boolean z) {
        handleNavigationModeChange(-1);
    }

    public /* synthetic */ void lambda$new$2$AssistHandleBehaviorController(DeviceConfig.Properties properties) {
        if (properties.getKeyset().contains(SystemUiDeviceConfigFlags.ASSIST_HANDLES_BEHAVIOR_MODE)) {
            setBehavior(properties.getString(SystemUiDeviceConfigFlags.ASSIST_HANDLES_BEHAVIOR_MODE, (String) null));
        }
    }

    @Override // com.android.systemui.assist.AssistHandleCallbacks
    public void hide() {
        clearPendingCommands();
        this.mHandler.post(this.mHideHandles);
    }

    @Override // com.android.systemui.assist.AssistHandleCallbacks
    public void showAndGo() {
        clearPendingCommands();
        this.mHandler.post(this.mShowAndGo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAndGoInternal() {
        maybeShowHandles(false);
        this.mHandler.postDelayed(this.mHideHandles, getShowAndGoDuration());
    }

    @Override // com.android.systemui.assist.AssistHandleCallbacks
    public void showAndGoDelayed(long j, boolean z) {
        clearPendingCommands();
        if (z) {
            this.mHandler.post(this.mHideHandles);
        }
        this.mHandler.postDelayed(this.mShowAndGo, j);
    }

    @Override // com.android.systemui.assist.AssistHandleCallbacks
    public void showAndStay() {
        clearPendingCommands();
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.assist.-$$Lambda$AssistHandleBehaviorController$wyAB-EkgECkVVYYSHtFBFYUQ9Gk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showAndStay$3$AssistHandleBehaviorController();
            }
        });
    }

    public /* synthetic */ void lambda$showAndStay$3$AssistHandleBehaviorController() {
        maybeShowHandles(true);
    }

    boolean areHandlesShowing() {
        return this.mHandlesShowing;
    }

    void onAssistantGesturePerformed() {
        this.mBehaviorMap.get(this.mCurrentBehavior).onAssistantGesturePerformed();
    }

    void setBehavior(AssistHandleBehavior assistHandleBehavior) {
        if (this.mCurrentBehavior == assistHandleBehavior) {
            return;
        }
        if (!this.mBehaviorMap.containsKey(assistHandleBehavior)) {
            Log.e(TAG, "Unsupported behavior requested: " + assistHandleBehavior.toString());
            return;
        }
        if (this.mInGesturalMode) {
            this.mBehaviorMap.get(this.mCurrentBehavior).onModeDeactivated();
            this.mBehaviorMap.get(assistHandleBehavior).onModeActivated(this.mContext, this);
        }
        this.mCurrentBehavior = assistHandleBehavior;
    }

    private void setBehavior(@Nullable String str) {
        try {
            setBehavior(AssistHandleBehavior.valueOf(str));
        } catch (IllegalArgumentException | NullPointerException e) {
            Log.e(TAG, "Invalid behavior: " + str, e);
        }
    }

    private boolean handlesUnblocked(boolean z) {
        return (z || ((SystemClock.elapsedRealtime() - this.mHandlesLastHiddenAt) > getShownFrequencyThreshold() ? 1 : ((SystemClock.elapsedRealtime() - this.mHandlesLastHiddenAt) == getShownFrequencyThreshold() ? 0 : -1)) >= 0) && this.mAssistUtils.getAssistComponentForUser(KeyguardUpdateMonitor.getCurrentUser()) != null && FeatureOption.isOppoVersionExp();
    }

    private long getShownFrequencyThreshold() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOWN_FREQUENCY_THRESHOLD_MS, 0L);
    }

    private long getShowAndGoDuration() {
        return this.mPhenotypeHelper.getLong(SystemUiDeviceConfigFlags.ASSIST_HANDLES_SHOW_AND_GO_DURATION_MS, DEFAULT_SHOW_AND_GO_DURATION_MS);
    }

    private String getBehaviorMode() {
        return this.mPhenotypeHelper.getString(SystemUiDeviceConfigFlags.ASSIST_HANDLES_BEHAVIOR_MODE, DEFAULT_BEHAVIOR.toString());
    }

    private void maybeShowHandles(boolean z) {
        if (!this.mHandlesShowing && handlesUnblocked(z)) {
            ScreenDecorations screenDecorations = this.mScreenDecorationsSupplier.get();
            if (screenDecorations == null) {
                Log.w(TAG, "Couldn't show handles, ScreenDecorations unavailable");
            } else {
                this.mHandlesShowing = true;
                screenDecorations.lambda$setAssistHintVisible$2$ScreenDecorations(true);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideHandles() {
        if (this.mHandlesShowing) {
            ScreenDecorations screenDecorations = this.mScreenDecorationsSupplier.get();
            if (screenDecorations == null) {
                Log.w(TAG, "Couldn't hide handles, ScreenDecorations unavailable");
                return;
            }
            this.mHandlesShowing = false;
            this.mHandlesLastHiddenAt = SystemClock.elapsedRealtime();
            screenDecorations.lambda$setAssistHintVisible$2$ScreenDecorations(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNavigationModeChange(int i) {
        boolean zIsGesturalMode;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            zIsGesturalMode = NavBarUtils.INSTANCE.isGesturalMode(this.mContext);
        } else {
            zIsGesturalMode = QuickStepContract.isGesturalMode(i);
        }
        if (this.mInGesturalMode == zIsGesturalMode) {
            return;
        }
        this.mInGesturalMode = zIsGesturalMode;
        if (this.mInGesturalMode) {
            this.mBehaviorMap.get(this.mCurrentBehavior).onModeActivated(this.mContext, this);
        } else {
            this.mBehaviorMap.get(this.mCurrentBehavior).onModeDeactivated();
            hide();
        }
    }

    private void clearPendingCommands() {
        this.mHandler.removeCallbacks(this.mHideHandles);
        this.mHandler.removeCallbacks(this.mShowAndGo);
    }

    @VisibleForTesting
    void setInGesturalModeForTest(boolean z) {
        this.mInGesturalMode = z;
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("Current AssistHandleBehaviorController State:");
        printWriter.println("   mHandlesShowing=" + this.mHandlesShowing);
        printWriter.println("   mHandlesLastHiddenAt=" + this.mHandlesLastHiddenAt);
        printWriter.println("   mInGesturalMode=" + this.mInGesturalMode);
        printWriter.println("   Phenotype Flags:");
        printWriter.println("      assist_handles_show_and_go_duration_ms=" + getShowAndGoDuration());
        printWriter.println("      assist_handles_shown_frequency_threshold_ms=" + getShownFrequencyThreshold());
        printWriter.println("      assist_handles_behavior_mode=" + getBehaviorMode());
        printWriter.println("   mCurrentBehavior=" + this.mCurrentBehavior.toString());
        this.mBehaviorMap.get(this.mCurrentBehavior).dump(printWriter, "   ");
    }
}
