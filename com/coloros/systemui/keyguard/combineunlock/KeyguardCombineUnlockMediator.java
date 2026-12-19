package com.coloros.systemui.keyguard.combineunlock;

import android.content.Context;
import android.database.ContentObserver;
import android.hardware.biometrics.BiometricSourceType;
import android.os.SystemClock;
import android.util.SparseBooleanArray;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCombineUnlockMediator extends KeyguardCombineUnlockDozeViewCtrl {
    private static final int FACE_DETECT_TIMEOUT_THRESHOLD_START_BY_FINGERPRINT = 1200;
    private static final String KEY_FACE_FP_COMBINE_UNLOCK = "fingerprint_face_combination_unlock_switch";
    private static final String TAG = "KeyguardCombineUnlockMediator";
    private static KeyguardCombineUnlockMediator sInstance;
    private boolean mCombineUnlockInScreenOff;
    private ContentObserver mFaceFpCombineObserver;
    private long mStartFaceTimeoutDetectStamp;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private SparseBooleanArray mUserCombineUnlockFail;

    public static KeyguardCombineUnlockMediator getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new KeyguardCombineUnlockMediator(context);
        }
        return sInstance;
    }

    private KeyguardCombineUnlockMediator(Context context) {
        super(context);
        this.mUserCombineUnlockFail = new SparseBooleanArray();
        this.mFaceFpCombineObserver = new ContentObserver(KeyguardThreadUtil.getWorkHandler()) { // from class: com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                KeyguardCombineUnlockMediator.this.handleFaceFpCombineSwitchChange();
            }
        };
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || KeyguardFeatureOption.isSupportMotorHardWare()) {
            return;
        }
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.combineunlock.-$$Lambda$KeyguardCombineUnlockMediator$kWibdRBjXRXMG8J5Z39jdnwiO3A
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$KeyguardCombineUnlockMediator();
            }
        });
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(KEY_FACE_FP_COMBINE_UNLOCK), false, this.mFaceFpCombineObserver, -2);
        handleFaceFpCombineSwitchChange();
    }

    public /* synthetic */ void lambda$new$0$KeyguardCombineUnlockMediator() {
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this);
    }

    public void startListeningForFaceByFP() {
        if (KeyguardFeatureOption.isSupportFaceUnlock() && !KeyguardFeatureOption.isSupportMotorHardWare() && shouldStartCombineUnlock()) {
            KgdLogUtil.normal(TAG, "startListeningForFaceByFP");
            this.mCombineUnlockRunning = true;
            this.mUserCombineUnlockFail.clear();
            KeyguardUpdateMonitor keyguardUpdateMonitor = this.mUpdateMonitor;
            if (keyguardUpdateMonitor != null && !keyguardUpdateMonitor.isHasWakingUp()) {
                this.mCombineUnlockInScreenOff = true;
                KeyguardFaceUnlockHelper.getInstance(this.mContext).setShowFrontCameraAnim(false);
            } else {
                this.mCombineUnlockInScreenOff = false;
            }
            updateDozeFaceViewAnim(true);
            KeyguardUpdateMonitor keyguardUpdateMonitor2 = this.mUpdateMonitor;
            if (keyguardUpdateMonitor2 != null) {
                keyguardUpdateMonitor2.startListeningForFaceUnlock(8);
            }
            KeyguardCombineUnlockStatistic.collectDataOfCombineUnlockResult(this.mContext, 0);
        }
    }

    public void stopListeningForFaceByFp() {
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || KeyguardFeatureOption.isSupportMotorHardWare()) {
            return;
        }
        if (this.mCombineUnlockRunning) {
            KgdLogUtil.normal(TAG, "stopListeningForFaceByFP");
            KeyguardUpdateMonitor keyguardUpdateMonitor = this.mUpdateMonitor;
            if (keyguardUpdateMonitor != null) {
                keyguardUpdateMonitor.stopListeningForFaceUnlock(true);
            }
        }
        updateDozeFaceViewAnim(false);
    }

    public void stopFaceCheck(boolean z) {
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || KeyguardFeatureOption.isSupportMotorHardWare()) {
            return;
        }
        KgdLogUtil.normal(TAG, "stopFaceCheck");
        if (this.mCombineUnlockRunning) {
            long jElapsedRealtime = !z ? (this.mStartFaceTimeoutDetectStamp + 1200) - SystemClock.elapsedRealtime() : 0L;
            KgdLogUtil.normal(TAG, "timeDelta=" + jElapsedRealtime);
            if (jElapsedRealtime > 0) {
                KeyguardFaceUnlockHelper.getInstance(this.mContext).startFaceTimeoutDetectWithDelay(jElapsedRealtime);
                return;
            } else {
                if (this.mUpdateMonitor != null) {
                    this.mUserCombineUnlockFail.put(KeyguardUpdateMonitor.getCurrentUser(), true);
                    updateDozeFaceViewAnim(false);
                    this.mUpdateMonitor.stopListeningForFaceUnlock(true);
                    this.mUpdateMonitor.onCombineUnlockFail();
                    return;
                }
                return;
            }
        }
        updateDozeFaceViewAnim(false);
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onDreamingStateChanged(boolean z) {
        if (z) {
            return;
        }
        updateDozeFaceViewAnim(false);
    }

    public void notifyScreenTurnedOn() {
        composeDozeViewLayerImpl(false);
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    /* JADX INFO: renamed from: onBiometricAuthenticated */
    public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
        if (biometricSourceType == BiometricSourceType.FACE && this.mCombineUnlockRunning) {
            KeyguardCombineUnlockStatistic.collectDataOfCombineUnlockResult(this.mContext, 2);
        } else if (biometricSourceType == BiometricSourceType.FINGERPRINT && this.mCombineUnlockRunning) {
            KeyguardCombineUnlockStatistic.collectDataOfCombineUnlockResult(this.mContext, 1);
        }
        this.mCombineUnlockRunning = false;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricError(int i, String str, BiometricSourceType biometricSourceType) {
        if (biometricSourceType != BiometricSourceType.FACE || i == 5) {
            return;
        }
        this.mCombineUnlockRunning = false;
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
        if (biometricSourceType == BiometricSourceType.FACE) {
            this.mCombineUnlockRunning = false;
        }
    }

    public void resetCombineUnlockRunningState() {
        this.mCombineUnlockRunning = false;
    }

    public void resetCombineUnlockInScreenOffState() {
        this.mCombineUnlockInScreenOff = false;
    }

    public boolean isCombineUnlockRunning() {
        return this.mCombineUnlockRunning;
    }

    public boolean isCombineUnlockInScreenOff() {
        return this.mCombineUnlockInScreenOff;
    }

    public void setStartFaceTimeoutDetectStamp(long j) {
        if (this.mFaceFpCombineUnlock) {
            KgdLogUtil.normal(TAG, "setStartFaceTimeoutDetectStamp,timestamp=" + j);
            this.mStartFaceTimeoutDetectStamp = j;
        }
    }

    private boolean shouldStartCombineUnlock() {
        if (this.mFaceFpCombineUnlock && this.mUpdateMonitor.isKeyguardShowing()) {
            return ((this.mUpdateMonitor.isKeyguardOccluded() && !this.mUpdateMonitor.isBouncer() && this.mUpdateMonitor.isScreenOn()) || this.mUpdateMonitor.isFaceDetectionRunning()) ? false : true;
        }
        return false;
    }

    public boolean isCombineUnlockFail() {
        return this.mUserCombineUnlockFail.get(KeyguardUpdateMonitor.getCurrentUser(), false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceFpCombineSwitchChange() {
        if (KeyguardFeatureOption.isSupportMotorHardWare()) {
            this.mFaceFpCombineUnlock = false;
            return;
        }
        int secureIntValue = MultiUserContentHelper.getSecureIntValue(this.mContext, KEY_FACE_FP_COMBINE_UNLOCK, 0);
        this.mFaceFpCombineUnlock = secureIntValue == 1;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "handleFaceFpCombineSwitchChange, val=" + secureIntValue);
    }
}
