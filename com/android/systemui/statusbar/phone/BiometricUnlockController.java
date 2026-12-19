package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.hardware.biometrics.BiometricSourceType;
import android.metrics.LogMaker;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.Trace;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.Log;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.util.LatencyTracker;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class BiometricUnlockController extends KeyguardUpdateMonitorCallback {
    private static final float BIOMETRIC_COLLAPSE_SPEEDUP_FACTOR = 1.1f;
    private static final long BIOMETRIC_WAKELOCK_TIMEOUT_MS = 15000;
    private static final String BIOMETRIC_WAKE_LOCK_NAME = "wake-and-unlock wakelock";
    private static final boolean DEBUG_BIO_WAKELOCK = true;
    private static final int FINGERPRINT_FAILS_TO_SHOW_BOUNCER_ATTEMPTS = 4;
    private static final int MAX_FAILED_ATTEMPTS_LOCKOUT_TIMED = 5;
    public static final int MODE_DISMISS_BOUNCER = 6;
    public static final int MODE_NONE = 0;
    public static final int MODE_ONLY_WAKE = 4;
    public static final int MODE_SHOW_BOUNCER = 3;
    public static final int MODE_UNLOCK = 5;
    public static final int MODE_WAKE_AND_UNLOCK = 1;
    public static final int MODE_WAKE_AND_UNLOCK_FROM_DREAM = 7;
    public static final int MODE_WAKE_AND_UNLOCK_PULSING = 2;
    private static final String TAG = "BiometricUnlockController";
    private final Context mContext;
    private DozeScrimController mDozeScrimController;
    private final TunerService.Tunable mFaceDismissedKeyguardTunable;

    @VisibleForTesting
    protected boolean mFaceDismissesKeyguard;
    private final boolean mFaceDismissesKeyguardByDefault;
    private boolean mFadedAwayAfterWakeAndUnlock;
    private final Handler mHandler;
    private boolean mHasScreenTurnedOnSinceAuthenticating;
    private KeyguardViewMediator mKeyguardViewMediator;
    private int mLastFailAttempts;
    private final NotificationMediaManager mMediaManager;
    private final MetricsLogger mMetricsLogger;
    private int mMode;
    private BiometricSourceType mPendingAuthenticatedBioSourceType;
    private int mPendingAuthenticatedUserId;
    private boolean mPendingShowBouncer;
    private final PowerManager mPowerManager;
    private final Runnable mReleaseBiometricWakeLockRunnable;
    private final ScreenLifecycle.Observer mScreenObserver;
    private ScrimController mScrimController;
    private StatusBar mStatusBar;
    private StatusBarKeyguardViewManager mStatusBarKeyguardViewManager;
    private final StatusBarWindowController mStatusBarWindowController;
    private final UnlockMethodCache mUnlockMethodCache;
    private final KeyguardUpdateMonitor mUpdateMonitor;
    private PowerManager.WakeLock mWakeLock;
    private final int mWakeUpDelay;
    private final WakefulnessLifecycle.Observer mWakefulnessObserver;

    public BiometricUnlockController(Context context, DozeScrimController dozeScrimController, KeyguardViewMediator keyguardViewMediator, ScrimController scrimController, StatusBar statusBar, UnlockMethodCache unlockMethodCache, Handler handler, KeyguardUpdateMonitor keyguardUpdateMonitor, TunerService tunerService) {
        this(context, dozeScrimController, keyguardViewMediator, scrimController, statusBar, unlockMethodCache, handler, keyguardUpdateMonitor, tunerService, context.getResources().getInteger(ResourceUtil.android_integer_config_wakeUpDelayDoze), context.getResources().getBoolean(R.bool.config_faceAuthDismissesKeyguard));
    }

    @VisibleForTesting
    protected BiometricUnlockController(Context context, DozeScrimController dozeScrimController, KeyguardViewMediator keyguardViewMediator, ScrimController scrimController, StatusBar statusBar, UnlockMethodCache unlockMethodCache, Handler handler, KeyguardUpdateMonitor keyguardUpdateMonitor, TunerService tunerService, int i, boolean z) {
        this.mPendingAuthenticatedUserId = -1;
        this.mPendingAuthenticatedBioSourceType = null;
        this.mFaceDismissedKeyguardTunable = new TunerService.Tunable() { // from class: com.android.systemui.statusbar.phone.BiometricUnlockController.1
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public void onTuningChanged(String str, String str2) {
                boolean z2 = BiometricUnlockController.this.mFaceDismissesKeyguardByDefault;
                BiometricUnlockController biometricUnlockController = BiometricUnlockController.this;
                biometricUnlockController.mFaceDismissesKeyguard = Settings.Secure.getIntForUser(biometricUnlockController.mContext.getContentResolver(), "face_unlock_dismisses_keyguard", z2 ? 1 : 0, KeyguardUpdateMonitor.getCurrentUser()) != 0;
            }
        };
        this.mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);
        this.mReleaseBiometricWakeLockRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.BiometricUnlockController.2
            @Override // java.lang.Runnable
            public void run() {
                Log.i(BiometricUnlockController.TAG, "biometric wakelock: TIMEOUT!!");
                BiometricUnlockController.this.releaseBiometricWakeLock();
            }
        };
        this.mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.android.systemui.statusbar.phone.BiometricUnlockController.4
            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedWakingUp() {
                if (BiometricUnlockController.this.mPendingShowBouncer) {
                    BiometricUnlockController.this.showBouncer();
                }
            }
        };
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.android.systemui.statusbar.phone.BiometricUnlockController.5
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() {
                BiometricUnlockController.this.mHasScreenTurnedOnSinceAuthenticating = true;
            }
        };
        this.mContext = context;
        this.mPowerManager = (PowerManager) context.getSystemService(PowerManager.class);
        this.mUpdateMonitor = keyguardUpdateMonitor;
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this);
        this.mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        ((WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class)).addObserver(this.mWakefulnessObserver);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
        this.mStatusBarWindowController = (StatusBarWindowController) Dependency.get(StatusBarWindowController.class);
        this.mDozeScrimController = dozeScrimController;
        this.mKeyguardViewMediator = keyguardViewMediator;
        this.mScrimController = scrimController;
        this.mStatusBar = statusBar;
        this.mUnlockMethodCache = unlockMethodCache;
        this.mHandler = handler;
        this.mWakeUpDelay = i;
        this.mFaceDismissesKeyguardByDefault = z;
        tunerService.addTunable(this.mFaceDismissedKeyguardTunable, "face_unlock_dismisses_keyguard");
    }

    public void setStatusBarKeyguardViewManager(StatusBarKeyguardViewManager statusBarKeyguardViewManager) {
        this.mStatusBarKeyguardViewManager = statusBarKeyguardViewManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseBiometricWakeLock() {
        if (this.mWakeLock != null) {
            this.mHandler.removeCallbacks(this.mReleaseBiometricWakeLockRunnable);
            Log.i(TAG, "releasing biometric wakelock");
            this.mWakeLock.release();
            this.mWakeLock = null;
        }
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricAcquired(BiometricSourceType biometricSourceType) {
        Trace.beginSection("BiometricUnlockController#onBiometricAcquired");
        releaseBiometricWakeLock();
        if (!this.mUpdateMonitor.isDeviceInteractive()) {
            if (LatencyTracker.isEnabled(this.mContext)) {
                LatencyTracker.getInstance(this.mContext).onActionStart(biometricSourceType == BiometricSourceType.FACE ? 6 : 2);
            }
            this.mWakeLock = this.mPowerManager.newWakeLock(1, BIOMETRIC_WAKE_LOCK_NAME);
            Trace.beginSection("acquiring wake-and-unlock");
            this.mWakeLock.acquire();
            Trace.endSection();
            Log.i(TAG, "biometric acquired, grabbing biometric wakelock");
            this.mHandler.postDelayed(this.mReleaseBiometricWakeLockRunnable, BIOMETRIC_WAKELOCK_TIMEOUT_MS);
        }
        Trace.endSection();
    }

    private boolean pulsingOrAod() {
        ScrimState state = this.mScrimController.getState();
        return state == ScrimState.AOD || state == ScrimState.PULSING;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    /* JADX INFO: renamed from: onBiometricAuthenticated, reason: merged with bridge method [inline-methods] */
    public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
        Trace.beginSection("BiometricUnlockController#onBiometricAuthenticated");
        if (this.mUpdateMonitor.isGoingToSleep()) {
            this.mPendingAuthenticatedUserId = i;
            this.mPendingAuthenticatedBioSourceType = biometricSourceType;
            Trace.endSection();
            return;
        }
        KeyguardUtils.getKeyguardUtils(this.mContext).vibrateShortWhenVerify();
        this.mMetricsLogger.write(new LogMaker(1697).setType(10).setSubtype(toSubtype(biometricSourceType)));
        startWakeAndUnlock(calculateMode(biometricSourceType));
        if (this.mKeyguardViewMediator.isLaterLocked() && this.mUpdateMonitor.isBiometricAuthenticationSucceeded() && !KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mKeyguardViewMediator.cancelDoKeyguardLaterLocked();
        }
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0087  */
    /* JADX WARN: Code duplicated, block: B:35:0x008e  */
    /* JADX WARN: Code duplicated, block: B:37:0x0096  */
    /* JADX WARN: Code duplicated, block: B:38:0x00a2  */
    /* JADX WARN: Code duplicated, block: B:40:0x00aa  */
    /* JADX WARN: Code duplicated, block: B:42:0x00b1  */
    /* JADX WARN: Code duplicated, block: B:44:0x00b5  */
    /* JADX WARN: Code duplicated, block: B:45:0x00c0 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:46:0x00c2  */
    /* JADX WARN: Code duplicated, block: B:47:0x00c8  */
    /* JADX WARN: Code duplicated, block: B:50:0x00d9  */
    /* JADX WARN: Code duplicated, block: B:51:0x00e2  */
    /* JADX WARN: Code duplicated, block: B:54:0x00ef  */
    public void startWakeAndUnlock(int i) {
        int i2;
        Log.v(TAG, "startWakeAndUnlock(" + i + NavigationBarInflaterView.KEY_CODE_END);
        final boolean zIsDeviceInteractive = this.mUpdateMonitor.isDeviceInteractive();
        this.mMode = i;
        this.mHasScreenTurnedOnSinceAuthenticating = false;
        if (this.mMode == 2 && pulsingOrAod()) {
            this.mStatusBarWindowController.setForceDozeBrightness(true);
        }
        final boolean z = i == 1 && DozeParameters.getInstance(this.mContext).getAlwaysOn() && this.mWakeUpDelay > 0;
        Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$BiometricUnlockController$eARUOiIHQidy4dPvrf3UVu6gsv0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startWakeAndUnlock$0$BiometricUnlockController(zIsDeviceInteractive, z);
            }
        };
        if (!z) {
            runnable.run();
        }
        int i3 = this.mMode;
        if (i3 == 1 || i3 == 2) {
            i2 = this.mMode;
            if (i2 == 2) {
                Trace.beginSection("MODE_WAKE_AND_UNLOCK_PULSING");
                this.mMediaManager.updateMediaMetaData(false, true);
            } else if (i2 == 1) {
                Trace.beginSection("MODE_WAKE_AND_UNLOCK");
            } else {
                Trace.beginSection("MODE_WAKE_AND_UNLOCK_FROM_DREAM");
                this.mUpdateMonitor.awakenFromDream();
            }
            this.mStatusBarWindowController.setStatusBarFocusable(false);
            if (z) {
                this.mHandler.postDelayed(runnable, this.mWakeUpDelay);
            } else {
                this.mKeyguardViewMediator.onWakeAndUnlocking();
            }
            if (this.mStatusBar.getNavigationBarView() != null) {
                this.mStatusBar.getNavigationBarView().setWakeAndUnlocking(true);
            }
            Trace.endSection();
        } else if (i3 == 3) {
            Trace.beginSection("MODE_UNLOCK or MODE_SHOW_BOUNCER");
            if (!zIsDeviceInteractive) {
                this.mPendingShowBouncer = true;
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    KeyguardFaceUnlockHelper.getInstance(this.mContext).setPendingShowBouncer(this.mPendingShowBouncer);
                }
            } else if (!this.mStatusBarKeyguardViewManager.isOccluded()) {
                showBouncer();
            }
            Trace.endSection();
        } else if (i3 != 5) {
            if (i3 == 6) {
                Trace.beginSection("MODE_DISMISS");
                this.mStatusBarKeyguardViewManager.notifyKeyguardAuthenticated(false);
                Trace.endSection();
            } else if (i3 == 7) {
                i2 = this.mMode;
                if (i2 == 2) {
                    Trace.beginSection("MODE_WAKE_AND_UNLOCK_PULSING");
                    this.mMediaManager.updateMediaMetaData(false, true);
                } else if (i2 == 1) {
                    Trace.beginSection("MODE_WAKE_AND_UNLOCK");
                } else {
                    Trace.beginSection("MODE_WAKE_AND_UNLOCK_FROM_DREAM");
                    this.mUpdateMonitor.awakenFromDream();
                }
                this.mStatusBarWindowController.setStatusBarFocusable(false);
                if (z) {
                    this.mHandler.postDelayed(runnable, this.mWakeUpDelay);
                } else {
                    this.mKeyguardViewMediator.onWakeAndUnlocking();
                }
                if (this.mStatusBar.getNavigationBarView() != null) {
                    this.mStatusBar.getNavigationBarView().setWakeAndUnlocking(true);
                }
                Trace.endSection();
            }
        } else if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mKeyguardViewMediator.onWakeAndUnlocking();
        } else {
            Trace.beginSection("MODE_UNLOCK or MODE_SHOW_BOUNCER");
            if (!zIsDeviceInteractive) {
                this.mPendingShowBouncer = true;
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    KeyguardFaceUnlockHelper.getInstance(this.mContext).setPendingShowBouncer(this.mPendingShowBouncer);
                }
            } else if (!this.mStatusBarKeyguardViewManager.isOccluded()) {
                showBouncer();
            }
            Trace.endSection();
        }
        this.mStatusBar.notifyBiometricAuthModeChanged();
        Trace.endSection();
    }

    public /* synthetic */ void lambda$startWakeAndUnlock$0$BiometricUnlockController(boolean z, boolean z2) {
        if (!z) {
            Log.i(TAG, "bio wakelock: Authenticated, waking up...");
            this.mPowerManager.wakeUp(SystemClock.uptimeMillis(), 4, "android.policy:BIOMETRIC");
        } else if (ColorOSFeatureOption.isColorOSStyle() && this.mUpdateMonitor.isDreaming() && KeyguardFeatureOption.isSupportOnScreenFingerprint() && shouldWakeUpBySelf()) {
            KgdLogUtil.normal(TAG, "wake up from dreaming");
            this.mPowerManager.wakeUp(SystemClock.uptimeMillis(), 4, "android.policy:BIOMETRIC");
        } else if (ColorOSFeatureOption.isColorOSStyle() && !this.mUpdateMonitor.isScreenOn() && !KeyguardFeatureOption.isSupportOnScreenFingerprint() && shouldWakeUpBySelf()) {
            KgdLogUtil.normal(TAG, "wake up from screen is not on");
            this.mPowerManager.wakeUp(SystemClock.uptimeMillis(), 4, "android.policy:BIOMETRIC");
        }
        if (z2) {
            this.mKeyguardViewMediator.onWakeAndUnlocking();
        }
        Trace.beginSection("release wake-and-unlock");
        releaseBiometricWakeLock();
        Trace.endSection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBouncer() {
        if (this.mMode == 3) {
            this.mStatusBarKeyguardViewManager.showBouncer(false);
        }
        this.mStatusBarKeyguardViewManager.animateCollapsePanels(BIOMETRIC_COLLAPSE_SPEEDUP_FACTOR);
        this.mPendingShowBouncer = false;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onStartedGoingToSleep(int i) {
        resetMode();
        this.mFadedAwayAfterWakeAndUnlock = false;
        this.mPendingAuthenticatedUserId = -1;
        this.mPendingAuthenticatedBioSourceType = null;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onFinishedGoingToSleep(int i) {
        Trace.beginSection("BiometricUnlockController#onFinishedGoingToSleep");
        final BiometricSourceType biometricSourceType = this.mPendingAuthenticatedBioSourceType;
        final int i2 = this.mPendingAuthenticatedUserId;
        if (i2 != -1 && biometricSourceType != null) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$BiometricUnlockController$vuxdlMXJFOLKBJ7XnmJEfPu__e4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onFinishedGoingToSleep$1$BiometricUnlockController(i2, biometricSourceType);
                }
            });
        }
        this.mPendingAuthenticatedUserId = -1;
        this.mPendingAuthenticatedBioSourceType = null;
        Trace.endSection();
    }

    public boolean hasPendingAuthentication() {
        return this.mPendingAuthenticatedUserId != -1 && this.mUpdateMonitor.isUnlockingWithBiometricAllowed() && this.mPendingAuthenticatedUserId == KeyguardUpdateMonitor.getCurrentUser();
    }

    public int getMode() {
        return this.mMode;
    }

    private int calculateMode(BiometricSourceType biometricSourceType) {
        boolean zIsUnlockingWithBiometricAllowed = this.mUpdateMonitor.isUnlockingWithBiometricAllowed();
        boolean zIsDreaming = this.mUpdateMonitor.isDreaming();
        boolean z = !ColorOSFeatureOption.isColorOSStyle() ? biometricSourceType != BiometricSourceType.FACE || this.mFaceDismissesKeyguard : !(biometricSourceType == BiometricSourceType.FACE && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard() && !this.mStatusBarKeyguardViewManager.isBouncerShownSoon());
        KgdLogUtil.normal(TAG, "calculateMode, unlockingAllowed=" + zIsUnlockingWithBiometricAllowed + ",deviceDreaming=" + zIsDreaming + ",isDeviceInteractive=" + this.mUpdateMonitor.isDeviceInteractive() + ",isBouncerShownSoon=" + this.mStatusBarKeyguardViewManager.isBouncerShownSoon());
        if (!this.mUpdateMonitor.isDeviceInteractive()) {
            if (!this.mStatusBarKeyguardViewManager.isShowing()) {
                return 4;
            }
            if (this.mDozeScrimController.isPulsing() && zIsUnlockingWithBiometricAllowed) {
                return z ? 0 : 2;
            }
            if (zIsUnlockingWithBiometricAllowed || !this.mUnlockMethodCache.isMethodSecure()) {
                return (zIsUnlockingWithBiometricAllowed && z) ? 4 : 1;
            }
            return 3;
        }
        if (zIsUnlockingWithBiometricAllowed && zIsDreaming && !z) {
            return 7;
        }
        if (this.mStatusBarKeyguardViewManager.isShowing()) {
            if ((this.mStatusBarKeyguardViewManager.isBouncerShowing() || this.mStatusBarKeyguardViewManager.isBouncerPartiallyVisible()) && zIsUnlockingWithBiometricAllowed) {
                return 6;
            }
            if (zIsUnlockingWithBiometricAllowed) {
                return z ? 4 : 5;
            }
            if (!this.mStatusBarKeyguardViewManager.isBouncerShowing()) {
                return 3;
            }
        }
        return 0;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
        this.mMetricsLogger.write(new LogMaker(1697).setType(11).setSubtype(toSubtype(biometricSourceType)));
        if (this.mUpdateMonitor.isIgnoreKeyguardShowing() && this.mUpdateMonitor.isFingerprintAuthDetecting() && !this.mUpdateMonitor.isFingerprintAuthSucceed()) {
            KeyguardUtils.getKeyguardUtils(this.mContext).vibrateLongWhenVerifyFail();
        } else if (this.mUpdateMonitor.isKeyguardShowing() && !this.mUpdateMonitor.isBiometricAuthenticationSucceeded()) {
            KeyguardUtils.getKeyguardUtils(this.mContext).vibrateLongWhenVerifyFail();
        }
        if (biometricSourceType == BiometricSourceType.FINGERPRINT) {
            showBouncerByFingerprint();
        }
        cleanup();
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricError(int i, String str, BiometricSourceType biometricSourceType) {
        this.mMetricsLogger.write(new LogMaker(1697).setType(15).setSubtype(toSubtype(biometricSourceType)).addTaggedData(1741, Integer.valueOf(i)));
        if (this.mUpdateMonitor.isKeyguardShowing() && !this.mUpdateMonitor.isBiometricAuthenticationSucceeded() && (i == 7 || i == 7)) {
            KeyguardUtils.getKeyguardUtils(this.mContext).vibrateLongWhenVerifyFail();
        }
        if (biometricSourceType == BiometricSourceType.FINGERPRINT && i == 7) {
            showBouncerByFingerprint();
        }
        if (biometricSourceType == BiometricSourceType.FACE && i == 7) {
            showBouncerByFace();
        }
        cleanup();
    }

    private void cleanup() {
        releaseBiometricWakeLock();
    }

    public void startKeyguardFadingAway() {
        this.mHandler.postDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.BiometricUnlockController.3
            @Override // java.lang.Runnable
            public void run() {
                BiometricUnlockController.this.mStatusBarWindowController.setForceDozeBrightness(false);
            }
        }, 96L);
    }

    public void finishKeyguardFadingAway() {
        if (isWakeAndUnlock()) {
            this.mFadedAwayAfterWakeAndUnlock = true;
        }
        resetMode();
    }

    private void resetMode() {
        this.mMode = 0;
        this.mStatusBarWindowController.setForceDozeBrightness(false);
        if (this.mStatusBar.getNavigationBarView() != null) {
            this.mStatusBar.getNavigationBarView().setWakeAndUnlocking(false);
        }
        this.mStatusBar.notifyBiometricAuthModeChanged();
    }

    public boolean hasScreenTurnedOnSinceAuthenticating() {
        return this.mHasScreenTurnedOnSinceAuthenticating;
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println(" BiometricUnlockController:");
        printWriter.print("   mMode=");
        printWriter.println(this.mMode);
        printWriter.print("   mWakeLock=");
        printWriter.println(this.mWakeLock);
    }

    public boolean isWakeAndUnlock() {
        int i = this.mMode;
        return i == 1 || i == 2 || i == 7;
    }

    public boolean unlockedByWakeAndUnlock() {
        return isWakeAndUnlock() || this.mFadedAwayAfterWakeAndUnlock;
    }

    public boolean isBiometricUnlock() {
        return isWakeAndUnlock() || this.mMode == 5;
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.BiometricUnlockController$6, reason: invalid class name */
    static /* synthetic */ class AnonymousClass6 {
        static final /* synthetic */ int[] $SwitchMap$android$hardware$biometrics$BiometricSourceType = new int[BiometricSourceType.values().length];

        static {
            try {
                $SwitchMap$android$hardware$biometrics$BiometricSourceType[BiometricSourceType.FINGERPRINT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$android$hardware$biometrics$BiometricSourceType[BiometricSourceType.FACE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$android$hardware$biometrics$BiometricSourceType[BiometricSourceType.IRIS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private int toSubtype(BiometricSourceType biometricSourceType) {
        int i = AnonymousClass6.$SwitchMap$android$hardware$biometrics$BiometricSourceType[biometricSourceType.ordinal()];
        if (i == 1) {
            return 0;
        }
        if (i != 2) {
            return i != 3 ? 3 : 2;
        }
        return 1;
    }

    private void showBouncerByFingerprint() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            int fpFailedAttempts = this.mUpdateMonitor.getFpFailedAttempts();
            boolean z = fpFailedAttempts % 5 == 4;
            boolean z2 = (this.mUpdateMonitor.getFpLockoutAttemptDeadline() == 0 || fpFailedAttempts == this.mLastFailAttempts) ? false : true;
            if (z || z2) {
                if (this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
                    startWakeAndUnlock(4);
                } else {
                    startWakeAndUnlock(3);
                }
                if (!this.mUpdateMonitor.isShowFpWhenBouncer() && KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
                    this.mUpdateMonitor.cancelFingerprint("wakeUpByFingerprint and show bouncer");
                }
                collectDataOfFingerprintWakeup();
            }
            this.mLastFailAttempts = fpFailedAttempts;
        }
    }

    private void showBouncerByFace() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (this.mUpdateMonitor.getFaceLockoutAttemptDeadline() != 0 && this.mUpdateMonitor.getFaceFailedAttempts() == 5) {
                startWakeAndUnlock(3);
            }
        }
    }

    private void collectDataOfFingerprintWakeup() {
        ArrayMap arrayMap = new ArrayMap();
        arrayMap.put(KeyguardStatistic.CODE_KEYGUARD_FINGERPRINT_WAKEUP, KeyguardFeatureOption.isSupportOnScreenFingerprint() ? "2" : "1");
        KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_FINGERPRINT_UNLOCK, arrayMap);
    }

    private boolean shouldWakeUpBySelf() {
        if (KeyguardFeatureOption.isFaceNoPowerBlockSupport()) {
            return this.mMode != 0;
        }
        int i = this.mMode;
        return (i == 0 || i == 1 || i == 5 || i == 7) ? false : true;
    }
}
