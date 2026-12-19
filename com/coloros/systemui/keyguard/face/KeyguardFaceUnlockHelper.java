package com.coloros.systemui.keyguard.face;

import android.content.Context;
import android.hardware.biometrics.BiometricSourceType;
import android.hardware.face.FaceManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockHelper extends KeyguardFaceUnlockMotorControl {
    public static final int FACEUNLOCK_TIPS_CAMERA_ERROR = 3;
    public static final int FACEUNLOCK_TIPS_CAMERA_OCCUPIED = 1;
    public static final int FACEUNLOCK_TIPS_FACEUNLOCK_NOT_AVAILABLE = 2;
    private static final int FACEUNLOCK_TIPS_HIDE_DELAY = 3000;
    public static final int FACEUNLOCK_TIPS_NO_SHOW = 0;
    public static final int FACE_DETECT_TIMEOUT_THRESHOLD = 5000;
    private static final String TAG = "KeyguardFaceUnlockHelper";
    private static volatile KeyguardFaceUnlockHelper sInstance;
    private static Handler sMainHandler = new Handler(Looper.getMainLooper());
    private boolean mBouncerPartiallyVisible;
    private KeyguardCombineUnlockMediator mCombineUnlockMediator;
    private Context mContext;
    private int mCurrentFaceTipsStatus;
    private boolean mExternallyEnabled;
    private int mFaceFailCode;
    private FaceManager mFaceManager;
    private int mFaceStartType;
    private Runnable mFaceTimeoutDetectRunnable;
    private Runnable mFaceTipsHideRunnable;
    private KeyguardFaceUnlockFillLightCtrl mFillLightCtrl;
    private boolean mIsOccluded;
    private boolean mPendingShowBouncer;
    private boolean mPowerOff;
    private boolean mPowerOn;
    private boolean mShowFrontCameraAnim;
    private StatusBarKeyguardViewManager mStatusBarKeyguardViewManager;
    private KeyguardUpdateMonitor mUpdateMonitor;

    public static KeyguardFaceUnlockHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (KeyguardFaceUnlockHelper.class) {
                if (sInstance == null) {
                    sInstance = new KeyguardFaceUnlockHelper(context);
                }
            }
        }
        return sInstance;
    }

    private KeyguardFaceUnlockHelper(Context context) {
        super(context);
        this.mCurrentFaceTipsStatus = 0;
        this.mFaceStartType = -1;
        this.mShowFrontCameraAnim = true;
        this.mExternallyEnabled = true;
        this.mFaceTimeoutDetectRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper.1
            @Override // java.lang.Runnable
            public void run() {
                KgdLogUtil.normal(KeyguardFaceUnlockHelper.TAG, "Face detect timeout");
                if (KeyguardFaceUnlockHelper.this.mUpdateMonitor.isFaceDetectionRunning()) {
                    KeyguardUtils.getKeyguardUtils(KeyguardFaceUnlockHelper.this.mContext).vibrateShortWhenVerify();
                }
                if (KeyguardFaceUnlockHelper.this.mCombineUnlockMediator == null || !KeyguardFaceUnlockHelper.this.mCombineUnlockMediator.isCombineUnlockRunning()) {
                    KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEvent(KeyguardFaceUnlockHelper.this.mContext, KeyguardFaceUnlockHelper.this.mFaceFailCode);
                    KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEventWhileFillLight(KeyguardFaceUnlockHelper.this.mContext, false, KeyguardFaceUnlockHelper.this.mFaceFailCode);
                    KeyguardFaceUnlockHelper.this.mUpdateMonitor.stopListeningForFaceUnlock(false);
                    return;
                }
                KeyguardFaceUnlockHelper.this.mCombineUnlockMediator.stopFaceCheck(true);
            }
        };
        this.mFaceTipsHideRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$RhcH8uyPizjpe7wYEmdJ3AX3jwg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.hideFaceTips();
            }
        };
        if (!KeyguardFeatureOption.isSupportFaceUnlock()) {
            KgdLogUtil.normal(TAG, "KeyguardFaceUnlockHelper, not support face unlock!");
            return;
        }
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockHelper$1D1d5admMFTZ7EjTDr9qr-kM5eQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$KeyguardFaceUnlockHelper();
            }
        });
        if (this.mContext.getPackageManager().hasSystemFeature("android.hardware.biometrics.face")) {
            this.mFaceManager = (FaceManager) context.getSystemService("face");
        }
        this.mFillLightCtrl = KeyguardFaceUnlockFillLightCtrl.getInstance(this.mContext);
        this.mCombineUnlockMediator = KeyguardCombineUnlockMediator.getInstance(this.mContext);
    }

    public /* synthetic */ void lambda$new$0$KeyguardFaceUnlockHelper() {
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this);
    }

    public void startFaceAuth(int i) {
        KeyguardCombineUnlockMediator keyguardCombineUnlockMediator;
        this.mFaceStartType = i;
        if (i != 8 && (keyguardCombineUnlockMediator = this.mCombineUnlockMediator) != null) {
            keyguardCombineUnlockMediator.resetCombineUnlockRunningState();
            this.mCombineUnlockMediator.resetCombineUnlockInScreenOffState();
        }
        this.mFaceFailCode = -1;
        startFillLightControl();
        KeyguardFakeAppLayer.getInstance(this.mContext).setFakeAppLayerVisibility(true, 0);
        upMotor();
        hideFaceTips();
        startFaceTimeoutDetect();
        KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockStartEvent(this.mContext, i);
    }

    public void startFaceTimeoutDetect() {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            KeyguardCombineUnlockMediator keyguardCombineUnlockMediator = this.mCombineUnlockMediator;
            if (keyguardCombineUnlockMediator != null) {
                keyguardCombineUnlockMediator.setStartFaceTimeoutDetectStamp(SystemClock.elapsedRealtime());
            }
            sMainHandler.removeCallbacks(this.mFaceTimeoutDetectRunnable);
            sMainHandler.postDelayed(this.mFaceTimeoutDetectRunnable, 5000L);
        }
    }

    public void removeFaceTimeoutDetect() {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            sMainHandler.removeCallbacks(this.mFaceTimeoutDetectRunnable);
        }
    }

    public boolean canExecuteFaceUnlock(int i) {
        if (!KeyguardFeatureOption.isSupportFaceUnlock()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, not support face unlock!");
            return false;
        }
        if (LockDeadUtil.isLockDeadState()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, isLockDeadState return");
            return false;
        }
        KeyguardVerifyManager keyguardVerifyManager = KeyguardVerifyManager.getInstance(this.mContext);
        if (keyguardVerifyManager.needVerify()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, need verify password");
            return false;
        }
        if (!isFaceUnlockEnable()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, not enable");
            return false;
        }
        if (this.mUpdateMonitor.isSimPinSecure()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, sim pin secure");
            return false;
        }
        if (this.mUpdateMonitor.shouldBiometricLockoutAttemptDeadline()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, lock out");
            return false;
        }
        if (!this.mUpdateMonitor.isUnlockingWithBiometricAllowed() && (!keyguardVerifyManager.isSystemReboot() || keyguardVerifyManager.needVerifyPwdWhenSysRebooted())) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, unlocking with biometric not allowed");
            return false;
        }
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        if (this.mUpdateMonitor.getUserCanSkipBouncer(currentUser)) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, user can skip bouncer");
            return false;
        }
        if (this.mUpdateMonitor.getUserHasTrust(currentUser)) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, current user has trust");
            return false;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, in children mode");
            return false;
        }
        if (this.mIsOccluded && !this.mUpdateMonitor.isBouncer() && !this.mCombineUnlockMediator.isCombineUnlockRunning()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, in occluded but not in bouncer");
            return false;
        }
        if (this.mIsOccluded && !this.mUpdateMonitor.isHasWakingUp() && this.mUpdateMonitor.isBouncer()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, in occluded and not wakeup");
            return false;
        }
        if (!this.mUpdateMonitor.isScreenOn() && KeyguardFeatureOption.isSupportMotorHardWare() && (i == 1 || i == 4)) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, screen off in bouncer");
            return false;
        }
        if (this.mPendingShowBouncer && KeyguardFeatureOption.isSupportMotorHardWare()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, show bouncer from sleeping to wake up");
            return false;
        }
        if (!this.mExternallyEnabled && !this.mUpdateMonitor.isKeyguardShowing()) {
            KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, not start because externally disabled");
            return false;
        }
        if (i != 1 || this.mUpdateMonitor.isKeyguardShowing()) {
            return true;
        }
        KgdLogUtil.normal(TAG, "canExecuteFaceUnlock, not start because keyguard is not showing");
        return false;
    }

    private void startFillLightControl() {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            KeyguardCombineUnlockMediator keyguardCombineUnlockMediator = this.mCombineUnlockMediator;
            if (keyguardCombineUnlockMediator != null && keyguardCombineUnlockMediator.isCombineUnlockInScreenOff()) {
                KgdLogUtil.normal(TAG, "combine unlock in screen off, not starting");
            } else {
                this.mFillLightCtrl.startListeningFillLight();
            }
        }
    }

    public void stopFillLightControl() {
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || KeyguardFeatureOption.isSupportFaceUnlock3dSupport()) {
            return;
        }
        this.mFillLightCtrl.stopFillLightControl();
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onStartedWakingUp() {
        setPowerOff(false);
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onStartedGoingToSleep(int i) {
        setPowerOn(false);
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onScreenTurnedOff() {
        KeyguardFaceUnlockFillLightCtrl keyguardFaceUnlockFillLightCtrl;
        if (KeyguardFeatureOption.isSupportFaceUnlock() && isFaceUnlockFillLightEnable() && (keyguardFaceUnlockFillLightCtrl = this.mFillLightCtrl) != null) {
            keyguardFaceUnlockFillLightCtrl.onScreenTurnedOff();
        }
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    /* JADX INFO: renamed from: onBiometricAuthenticated */
    public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
        if (biometricSourceType != BiometricSourceType.FACE) {
            return;
        }
        KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEventWhileFillLight(this.mContext, true, -1);
        if (isFaceAuthStayOnKeyguard()) {
            stopFillLightControl();
        }
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
        if (biometricSourceType != BiometricSourceType.FACE) {
            return;
        }
        int i = this.mFaceFailCode;
        if (i == 0 || i == 1 || i == 2 || i == 3 || i == 7 || i == 9 || i == -1) {
            this.mFaceFailCode = 0;
        }
        KeyguardCombineUnlockMediator keyguardCombineUnlockMediator = this.mCombineUnlockMediator;
        if (keyguardCombineUnlockMediator != null && !keyguardCombineUnlockMediator.isCombineUnlockRunning()) {
            KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEvent(this.mContext, this.mFaceFailCode);
            KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEventWhileFillLight(this.mContext, false, this.mFaceFailCode);
        }
        stopFillLightControl();
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricError(int i, String str, BiometricSourceType biometricSourceType) {
        KeyguardCombineUnlockMediator keyguardCombineUnlockMediator;
        if (biometricSourceType != BiometricSourceType.FACE) {
            return;
        }
        if (i == 0) {
            FaceManager faceManager = this.mFaceManager;
            if (faceManager != null && faceManager.isHardwareDetected()) {
                this.mFaceFailCode = 9;
            } else {
                this.mFaceFailCode = 2;
            }
        } else if (i == 1) {
            this.mFaceFailCode = 1;
        }
        if (i != 5 && (keyguardCombineUnlockMediator = this.mCombineUnlockMediator) != null && !keyguardCombineUnlockMediator.isCombineUnlockRunning()) {
            KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEvent(this.mContext, this.mFaceFailCode);
            KeyguardFaceUnlockStatistic.collectDataOfFaceUnlockFailEventWhileFillLight(this.mContext, false, this.mFaceFailCode);
        }
        if (getPowerOff()) {
            return;
        }
        stopFillLightControl();
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricHelp(int i, String str, BiometricSourceType biometricSourceType) {
        if (biometricSourceType != BiometricSourceType.FACE) {
            return;
        }
        if (i == 1 || i == 2) {
            this.mFaceFailCode = 3;
            return;
        }
        if (i == 6) {
            this.mFaceFailCode = 14;
            return;
        }
        if (i == 106) {
            this.mFaceFailCode = 8;
            return;
        }
        if (i != 115) {
            switch (i) {
                case 101:
                    this.mFaceFailCode = 6;
                    break;
                case 102:
                    this.mFaceFailCode = 4;
                    break;
                case 103:
                    this.mFaceFailCode = 5;
                    break;
                default:
                    switch (i) {
                        case 111:
                            this.mFaceFailCode = 10;
                            break;
                        case 112:
                            this.mFaceFailCode = 11;
                            break;
                        case 113:
                            this.mFaceFailCode = 12;
                            break;
                        default:
                            this.mFaceFailCode = 7;
                            break;
                    }
                    break;
            }
            return;
        }
        this.mFaceFailCode = 13;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onResolutionChanged() {
        if (isFaceUnlockFillLightEnable()) {
            this.mFillLightCtrl.handleResolutionChanged();
        }
    }

    public void showFaceTips(int i) {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            KgdLogUtil.normal(TAG, "showFaceTips(), status=" + i);
            this.mCurrentFaceTipsStatus = i;
            LockIconHelper.getInstance(this.mContext).showTips(getFaceErrorTips());
            startFaceTipsHideRunnable();
        }
    }

    private void startFaceTipsHideRunnable() {
        if (sMainHandler.hasCallbacks(this.mFaceTipsHideRunnable)) {
            sMainHandler.removeCallbacks(this.mFaceTipsHideRunnable);
        }
        sMainHandler.postDelayed(this.mFaceTipsHideRunnable, 3000L);
    }

    public void removeFaceTipsHide() {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            sMainHandler.removeCallbacks(this.mFaceTipsHideRunnable);
        }
    }

    public void hideFaceTips() {
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            removeFaceTipsHide();
            LockIconHelper.getInstance(this.mContext).hideTips();
            this.mCurrentFaceTipsStatus = 0;
        }
    }

    public String getFaceErrorTips() {
        int i = this.mCurrentFaceTipsStatus;
        if (i == 1) {
            return this.mContext.getString(R.string.keyguard_faceunlock_tips_camera_occupied);
        }
        if (i == 2) {
            return this.mContext.getString(R.string.keyguard_faceunlock_tips_faceunlock_not_available);
        }
        if (i != 3) {
            return null;
        }
        return this.mContext.getString(R.string.keyguard_faceunlock_tips_camera_error);
    }

    public void setPowerOn(boolean z) {
        this.mPowerOn = z;
        if (this.mPowerOn) {
            this.mPowerOff = false;
        }
    }

    public void setPowerOff(boolean z) {
        this.mPowerOff = z;
        if (this.mPowerOff) {
            this.mPowerOn = false;
        }
    }

    public boolean getPowerOn() {
        return this.mPowerOn;
    }

    public boolean getPowerOff() {
        return this.mPowerOff;
    }

    public void setPendingShowBouncer(boolean z) {
        this.mPendingShowBouncer = z;
    }

    public void setOccluded(boolean z) {
        if (!KeyguardFeatureOption.isSupportFaceUnlock()) {
            KgdLogUtil.normal(TAG, "setOccluded, not support face unlock!");
            return;
        }
        this.mIsOccluded = z;
        if (z) {
            return;
        }
        hideFaceTips();
        if (this.mUpdateMonitor.isHasWakingUp()) {
            boolean zIsAlarmExitOnKgd = this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isAlarmExitOnKgd();
            if (!KeyguardFeatureOption.isSupportMotorHardWare() && this.mUpdateMonitor.isKeyguardShowing() && !zIsAlarmExitOnKgd) {
                KgdLogUtil.normal(TAG, "StartListeningForFace due to occluded change to false for not support motor hardware");
                KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockHelper$cMXyxTe3vmE-e0NWmPSCE2Y4XdM
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$setOccluded$1$KeyguardFaceUnlockHelper();
                    }
                });
            }
            this.mUpdateMonitor.getKeyguardUpdateMonitorExt().setAlarmExitOnKgdValue(false);
            return;
        }
        if (isFaceUnlockByScreenOn() && this.mPowerOn && this.mUpdateMonitor.isDeviceInteractive() && !this.mUpdateMonitor.isHasWakingUp()) {
            KgdLogUtil.normal(TAG, "StartListeningForFace due to occluded change to false when PowerOff-To-PowerOn quickly");
            KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockHelper$gxcv7fPf3pdNAFwz5ewGGXQoPRI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setOccluded$2$KeyguardFaceUnlockHelper();
                }
            });
        }
    }

    public /* synthetic */ void lambda$setOccluded$1$KeyguardFaceUnlockHelper() {
        this.mUpdateMonitor.startListeningForFaceUnlock(3);
    }

    public /* synthetic */ void lambda$setOccluded$2$KeyguardFaceUnlockHelper() {
        this.mUpdateMonitor.startListeningForFaceUnlock(3);
    }

    public void startFaceTimeoutDetectWithDelay(long j) {
        if (sMainHandler.hasCallbacks(this.mFaceTimeoutDetectRunnable)) {
            sMainHandler.removeCallbacks(this.mFaceTimeoutDetectRunnable);
            sMainHandler.postDelayed(this.mFaceTimeoutDetectRunnable, j);
        }
    }

    public void setShowFrontCameraAnim(boolean z) {
        this.mShowFrontCameraAnim = z;
    }

    public boolean canShowFrontCameraAnim() {
        boolean z = this.mShowFrontCameraAnim;
        this.mShowFrontCameraAnim = true;
        return z;
    }

    public boolean isFaceAuthStayOnKeyguard() {
        return isFaceAuthStayOnKeyguard(false);
    }

    public boolean isFaceAuthStayOnKeyguard(boolean z) {
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || this.mUpdateMonitor == null) {
            return false;
        }
        if (z) {
            StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
            this.mBouncerPartiallyVisible = statusBarKeyguardViewManager != null ? statusBarKeyguardViewManager.isBouncerPartiallyVisible() : false;
        }
        return (!isFaceUnlockStayOn() || this.mBouncerPartiallyVisible || this.mUpdateMonitor.isBouncer() || !this.mUpdateMonitor.isKeyguardShowing() || this.mFaceStartType == 8) ? false : true;
    }

    public void setKeyguardEnabled(boolean z) {
        this.mExternallyEnabled = z;
    }

    public void setStatusBarKeyguardViewManager(StatusBarKeyguardViewManager statusBarKeyguardViewManager) {
        this.mStatusBarKeyguardViewManager = statusBarKeyguardViewManager;
    }
}
