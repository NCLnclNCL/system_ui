package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Display;
import android.view.WindowManager;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintDisplayControl extends OnScreenFingerprintBaseControl implements OnScreenFingerprintAODShowMech.OnScreenFingerprintAODShowMechListener {
    protected static final int DOZE_DURATION = 500;
    protected static final int DOZE_MAX_DURATION = 10000;
    protected static final int DOZE_WITH_ANIM_DURATION = 2500;
    protected static final int SWITCH_ANIM_DURATION = 800;
    private static final String TAG = "OnScreenFingerprintDisplayControl";
    protected static final int WAKELOCK_EXTRA_HOLDING_DURATION = 300;
    private static final String WAKE_DETAILS = "oppo.wakeup.systemui:clean up";
    private static final int WAKE_REASON = 11;
    public static boolean sServiceRequest;
    protected OnScreenFingerprintAODShowMech mAODShowMech;
    protected boolean mCanRequestDraw;
    private Method mMethodSetDozeOverride;
    private PowerManager mPowerManager;
    protected boolean mScreenTurnedOff;
    protected boolean mShowInAOD;
    protected Runnable mSuspendRunnable;
    protected boolean mTouchDown;
    protected KeyguardUpdateMonitor mUpdateMonitor;
    private PowerManager.WakeLock mWakelock;
    private int mWakelockCount;
    private long mWakelockTimeStamp;
    protected WindowManager mWindowMgr;

    public boolean hasDreamingStart() {
        return false;
    }

    public OnScreenFingerprintDisplayControl(Context context) {
        super(context);
        this.mSuspendRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintDisplayControl.1
            @Override // java.lang.Runnable
            public void run() {
                OnScreenFingerprintDisplayControl.this.toDisplayDozeSuspend();
            }
        };
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mWindowMgr = (WindowManager) context.getSystemService("window");
        this.mPowerManager = (PowerManager) context.getSystemService("power");
        this.mScreenTurnedOff = !this.mPowerManager.isScreenOn();
        this.mWakelock = this.mPowerManager.newWakeLock(1, TAG);
        this.mWakelock.setReferenceCounted(false);
        this.mAODShowMech = OnScreenFingerprintAODShowMech.getInstance(context);
        this.mAODShowMech.registerListener(this);
        try {
            this.mMethodSetDozeOverride = this.mPowerManager.getClass().getMethod("setDozeOverride", Integer.TYPE, Integer.TYPE);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "Can not get method setDozeOverride");
        }
        if (this.mScreenTurnedOff && KeyguardFeatureOption.isSupportOnScreenFingerprint() && this.mOnFingerprintOpticalAnimCtrl != null) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "SystemUI reboot while screen off !!!");
            this.mPowerManager.wakeUp(SystemClock.uptimeMillis(), 11, WAKE_DETAILS);
            this.mPowerManager.goToSleep(SystemClock.uptimeMillis(), 11, 0);
            OnScreenFingerprintAODShowMech.getInstance(this.mContext).updateAODClockClient(true);
            this.mOnFingerprintOpticalAnimCtrl.setDreamingStart();
        }
    }

    public void setVisibilityInAOD(int i) {
        synchronized (this) {
            if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "setVisibilityInAOD state=" + i);
                this.mShowInAOD = i == 0;
                this.mCanRequestDraw = i != 2;
                if (!this.mCanRequestDraw && !this.mShowInAOD) {
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "setVisibilityInAOD, set display to off");
                    setDozeOverride(1);
                }
                if (this.mShowInAOD) {
                    if (this.mUpdateMonitor.isFingerprintAuthDetecting()) {
                        this.mOnFingerprintOpticalAnimCtrl.restoreIconDrawable(false);
                    }
                    this.mUpdateMonitor.updateFingerprintListeningState();
                } else if (!this.mTouchDown) {
                    this.mUpdateMonitor.cancelFingerprint("setVisibilityInAOD");
                }
            }
        }
    }

    public boolean isTouchDownNow() {
        return this.mTouchDown;
    }

    public void endDraw() {
        if (sWorkerHandler.hasCallbacks(this.mSuspendRunnable)) {
            this.mSuspendRunnable.run();
        }
    }

    public void requestDraw() {
        requestDraw(10000);
    }

    protected void requestDraw(int i) {
        if (this.mScreenTurnedOff && this.mCanRequestDraw && !skipDrawAsPhoneCall() && hasDreamingStart()) {
            toDisplayDoze(i);
        }
    }

    public boolean skipDrawAsPhoneCall() {
        boolean zIsOffCallingState = KeyguardUpdateMonitor.getInstance(this.mContext).isOffCallingState();
        if (zIsOffCallingState) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "skipDrawAsPhoneCall");
        }
        return zIsOffCallingState;
    }

    private void toDisplayDoze(int i) {
        this.mWakelockCount++;
        long j = i;
        long jElapsedRealtime = SystemClock.elapsedRealtime() + j;
        if (jElapsedRealtime > this.mWakelockTimeStamp || !this.mWakelock.isHeld()) {
            this.mWakelockTimeStamp = jElapsedRealtime;
            this.mWakelock.acquire(i + 300);
        }
        setDozeOverride(3);
        sWorkerHandler.postDelayed(this.mSuspendRunnable, j);
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "toDisplayDoze duration=" + i + ", count=" + this.mWakelockCount + ", timeStamp=" + jElapsedRealtime + ", wakeLockTimeStamp=" + this.mWakelockTimeStamp);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toDisplayDozeSuspend() {
        this.mWakelockCount--;
        int i = this.mShowInAOD ? 4 : 1;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "toDisplayDozeSuspend count=" + this.mWakelockCount + ", state=" + Display.stateToString(i));
        if (this.mWakelockCount <= 0) {
            this.mWakelockCount = 0;
            sWorkerHandler.removeCallbacks(this.mSuspendRunnable);
            if (hasDreamingStart()) {
                setDozeOverride(i);
            }
            this.mWakelock.release();
        }
    }

    public void setDozeOverride(int i) {
        Method method = this.mMethodSetDozeOverride;
        if (method != null) {
            try {
                method.invoke(this.mPowerManager, Integer.valueOf(i), 0);
                return;
            } catch (Exception e) {
                KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
                return;
            }
        }
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "Can not get method setDozeOverride");
    }
}
