package com.coloros.systemui.keyguard;

import android.content.Context;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.phone.UnlockMethodCache;
import com.color.compat.internal.widget.LockPatternUtilsNative;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.powersave.KeyguardSuperPowerSaveCtrl;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper;
import com.coloros.systemui.keyguard.watcher.ColorKeyguardWatcher;
import com.coloros.systemui.smartlock.SmartlockMediator;
import java.lang.ref.WeakReference;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardUpdateMonitorExt {
    public static final int CLICK_TO_LOCK = 1;
    public static final int FACE_UNLOCK_AUTH_RESULT_FAILED = 100;
    public static final int FINGERPRINT_AUTH_MAX_FAILED_ATTEMPTS = 5;
    public static final int FINGERPRINT_FAILED_REASON_MOVE_TOO_FAST = 8;
    public static final int FINGERPRINT_FAILED_TIMES_TO_ENTER_SECURE_CONTAINER = 3;
    public static final int FINGERPRINT_FAILED_TIMES_TO_ENTER_SECURE_CONTAINER_OSFP_SCREENOFF = 2;
    public static final int PULL_DOWN_TO_LOCK = 0;
    private static final String TAG = "KeyguardUpdateMonitorExt";
    private List<WeakReference<KeyguardUpdateMonitorCallback>> mCallbacks;
    private boolean mColorKeyguardLoad;
    private Context mContext;
    private boolean mDragDownToLock;
    private boolean mHasVisibleNotification;
    private boolean mIsLightWallpaper;
    private LockPatternUtilsNative mLockPatternUtilsNative;
    private boolean mShowWireChargingAnimator;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private String mWakeupReson;
    private boolean mAlarmExitOnKgd = false;
    private final ColorKeyguardWatcher.Observer mColorKeyguardObserver = new ColorKeyguardWatcher.Observer() { // from class: com.coloros.systemui.keyguard.KeyguardUpdateMonitorExt.1
        @Override // com.coloros.systemui.keyguard.watcher.ColorKeyguardWatcher.Observer
        public void onColorKeyguardLoad(boolean z) {
            KgdLogUtil.normal(KeyguardUpdateMonitorExt.TAG, "onColorKeyguardLoad success = " + z);
            KeyguardUpdateMonitorExt.this.handleColorKeyguardLoad(z);
        }
    };

    public KeyguardUpdateMonitorExt(Context context, KeyguardUpdateMonitor keyguardUpdateMonitor) {
        this.mContext = context;
        this.mUpdateMonitor = keyguardUpdateMonitor;
        ColorKeyguardWatcher.getInstance().addCallback(this.mColorKeyguardObserver);
        if (KeyguardFeatureOption.isSuperPowerModeSupport()) {
            KeyguardSuperPowerSaveCtrl.getInstance(context).registerSuperPowerSaveObserver();
        }
    }

    public void setMonitorCallback(List<WeakReference<KeyguardUpdateMonitorCallback>> list) {
        this.mCallbacks = list;
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x003e, code lost:
    
        r0 = true;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean shouldStayInNormalKgd(int r5, int r6) {
        /*
            r4 = this;
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r1 = "shouldStayInNormalKgd failCount = "
            r0.append(r1)
            r0.append(r5)
            java.lang.String r1 = ", failReason = "
            r0.append(r1)
            r0.append(r6)
            java.lang.String r0 = r0.toString()
            java.lang.String r1 = "KeyguardUpdateMonitorExt"
            com.coloros.systemui.keyguard.util.KgdLogUtil.normal(r1, r0)
            boolean r0 = com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption.isSupportOnScreenFingerprint()
            r1 = 3
            r2 = 0
            r3 = 1
            if (r0 == 0) goto L56
            r0 = 100
            if (r6 != r0) goto L30
            if (r5 >= r1) goto L2f
            r2 = r3
        L2f:
            return r2
        L30:
            com.android.keyguard.KeyguardUpdateMonitor r0 = r4.mUpdateMonitor
            boolean r0 = r0.isDeviceInteractive()
            if (r0 == 0) goto L3b
            if (r5 < r1) goto L40
            goto L3e
        L3b:
            r0 = 2
            if (r5 < r0) goto L40
        L3e:
            r0 = r3
            goto L41
        L40:
            r0 = r2
        L41:
            r1 = 8
            if (r6 != r1) goto L4d
            com.android.keyguard.KeyguardUpdateMonitor r4 = r4.mUpdateMonitor
            boolean r4 = r4.isScreenOn()
            if (r4 != 0) goto L52
        L4d:
            if (r0 != 0) goto L52
            r4 = 5
            if (r5 < r4) goto L53
        L52:
            r2 = r3
        L53:
            r4 = r2 ^ 1
            return r4
        L56:
            if (r5 >= r1) goto L59
            r2 = r3
        L59:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.coloros.systemui.keyguard.KeyguardUpdateMonitorExt.shouldStayInNormalKgd(int, int):boolean");
    }

    public boolean isColorKeyguardLoad() {
        return this.mColorKeyguardLoad;
    }

    public void handleColorKeyguardLoad(boolean z) {
        if (z == this.mColorKeyguardLoad) {
            return;
        }
        this.mColorKeyguardLoad = z;
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onColorKeyguardLoad(z);
            }
        }
    }

    public boolean hasVisibleNotification() {
        return this.mHasVisibleNotification;
    }

    public void updateVisibleNotification(boolean z) {
        if (this.mHasVisibleNotification != z) {
            this.mHasVisibleNotification = z;
            for (int i = 0; i < this.mCallbacks.size(); i++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onVisibleNotificationChange(z);
                }
            }
        }
    }

    public boolean isChargingAnimatorShow() {
        return this.mShowWireChargingAnimator;
    }

    public void updateVisibleWiredChargingAnimator(boolean z) {
        this.mShowWireChargingAnimator = z;
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onChargingVisibilityChange(z);
            }
        }
    }

    public boolean isLockScreenShowLocalWallpaper() {
        return KeyguardUtils.isDefaultKeyguardInSettings(this.mContext) && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned() && !PictorialMediator.getInstance(this.mContext).isAutoPlaySwitchOn() && !isColorKeyguardLoad();
    }

    public void onSystemRebooted() {
        LockDeadUtil.updateLockDeadState(this.mContext);
        KeyguardVerifyManager.getInstance(this.mContext).handleSystemRebooted();
    }

    public void onKeyguardDone() {
        KeyguardVerifyManager.getInstance(this.mContext).handleKeyguardDone();
        if (!KeyguardFeatureOption.isSupportKeyguardExpVersion()) {
            SmartlockMediator.getInstance(this.mContext).onKeyguardDone();
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).resetBiometricLockout();
        PictorialWallpaperHelper.getInstance(this.mContext).onKeyguardDone();
        KeyguardUpdateMonitor.getInstance(this.mContext).setFpFailPendingState(false);
        KeyguardCombineUnlockMediator.getInstance(this.mContext).resetDozeFaceView();
    }

    public boolean allowLockKeyguard(int i) {
        if (((StatusBarStateController) Dependency.get(StatusBarStateController.class)).getState() != 1) {
            return false;
        }
        return !(isColorKeyguardLoad() && i == 0) && UnlockMethodCache.getInstance(this.mContext).canSkipBouncer() && this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser());
    }

    public boolean processLockWhenTrustEnable(int i) {
        if (!allowLockKeyguard(i)) {
            return false;
        }
        KgdLogUtil.normal(TAG, "processLockWhenTrustEnable type " + i + ", " + FeatureOption.isOppoVersionExp());
        if (i == 0) {
            onDragDownToLock();
            KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_COUNTS_PULL_DOWN_LOCK, null);
        } else if (1 == i) {
            KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_COUNTS_CLICK_LOCK, null);
        }
        if (FeatureOption.isOppoVersionExp()) {
            this.mUpdateMonitor.onLockIconPressed();
            this.mUpdateMonitor.getLockPatternUtils().requireCredentialEntry(KeyguardUpdateMonitor.getCurrentUser());
        } else {
            SmartlockMediator.getInstance(this.mContext).requestTrustAgent(SmartlockMediator.CMD_REVOKE_TRUST);
        }
        return true;
    }

    private void onDragDownToLock() {
        this.mDragDownToLock = true;
    }

    public boolean isDragDownToLock() {
        return this.mDragDownToLock;
    }

    public void clearDragDownState() {
        this.mDragDownToLock = false;
    }

    public boolean isDismissKeyguardByPressedLockIcon() {
        return TalkbackObserver.isTalkbackEnabled(this.mContext) && ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).getState() == 1 && !UnlockMethodCache.getInstance(this.mContext).canSkipBouncer();
    }

    public void setWakeupReason(String str) {
        this.mWakeupReson = str;
    }

    public boolean shouldShowKgdAnim() {
        return KeyguardViewMediator.REQUEST_COMMAND_SYSTEM_POWER_ON.equals(this.mWakeupReson) || KeyguardViewMediator.REQUEST_COMMAND_DOUBLE_TAP_SCREEN.equals(this.mWakeupReson);
    }

    public boolean isAlarmExitOnKgd() {
        return this.mAlarmExitOnKgd;
    }

    public void setAlarmExitOnKgdValue(boolean z) {
        this.mAlarmExitOnKgd = z;
    }

    public boolean isNightMode() {
        return 32 == (this.mContext.getResources().getConfiguration().uiMode & 48);
    }

    public void handleResolutionChanged() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onResolutionChanged();
            }
        }
    }

    public void setIsLightWallpaper(boolean z) {
        this.mIsLightWallpaper = z;
    }

    public boolean isLightWallpaper() {
        return this.mIsLightWallpaper;
    }

    public void dispatchSuperPowerSaveChanged(boolean z) {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onSuperPowerSaveChanged(z);
            }
        }
    }

    public void initLockPatternUtilsNative() {
        this.mLockPatternUtilsNative = new LockPatternUtilsNative(this.mContext);
    }

    public LockPatternUtilsNative getLockPatternUtilsNative() {
        return this.mLockPatternUtilsNative;
    }
}
