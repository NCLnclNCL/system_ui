package com.android.systemui.statusbar.phone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.biometrics.BiometricSourceType;
import android.os.Build;
import android.os.Trace;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class UnlockMethodCache {
    private static final String AUTH_BROADCAST_KEY = "debug_trigger_auth";
    private static final boolean DEBUG_AUTH_WITH_ADB = false;
    private static final String TAG = "UnlockMethodCache";
    private static UnlockMethodCache sInstance;
    private boolean mCanSkipBouncer;
    private Context mContext;
    private final KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private final LockPatternUtils mLockPatternUtils;
    private boolean mSecure;
    private boolean mTrustManaged;
    private boolean mTrusted;
    private final ArrayList<OnUnlockMethodChangedListener> mListeners = new ArrayList<>();
    private boolean mDebugUnlocked = false;
    private final KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.UnlockMethodCache.2
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onTrustChanged(int i) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onTrustManagedChanged(int i) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStartedWakingUp() {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        /* JADX INFO: renamed from: onBiometricAuthenticated */
        public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
            Trace.beginSection("KeyguardUpdateMonitorCallback#onBiometricAuthenticated");
            if (UnlockMethodCache.this.mKeyguardUpdateMonitor.isUnlockingWithBiometricAllowed()) {
                UnlockMethodCache.this.update(false);
                Trace.endSection();
            } else {
                Trace.endSection();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onFaceUnlockStateChanged(boolean z, int i) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStrongAuthStateChanged(int i) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onScreenTurnedOff() {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            UnlockMethodCache.this.update(false);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                UnlockMethodCache.this.update(false);
            }
        }
    };

    public interface OnUnlockMethodChangedListener {
        void onUnlockMethodStateChanged();
    }

    private UnlockMethodCache(Context context) {
        this.mLockPatternUtils = new LockPatternUtils(context);
        this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        KeyguardUpdateMonitor.getInstance(context).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
        update(true);
        boolean z = Build.IS_DEBUGGABLE;
        this.mContext = context;
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.UnlockMethodCache$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
        }

        AnonymousClass1() {
        }
    }

    public static UnlockMethodCache getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new UnlockMethodCache(context);
        }
        return sInstance;
    }

    public boolean isMethodSecure() {
        return this.mSecure;
    }

    public boolean isTrusted() {
        return this.mTrusted;
    }

    public boolean canSkipBouncer() {
        return this.mCanSkipBouncer || (ColorOSFeatureOption.isColorOSStyle() && !KeyguardUtils.isSystemFbeMode(this.mContext) && ChildrenModeObserver.getInstance().isChildrenMode());
    }

    public void addListener(OnUnlockMethodChangedListener onUnlockMethodChangedListener) {
        this.mListeners.add(onUnlockMethodChangedListener);
    }

    public void removeListener(OnUnlockMethodChangedListener onUnlockMethodChangedListener) {
        this.mListeners.remove(onUnlockMethodChangedListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update(boolean z) {
        boolean z2;
        Trace.beginSection("UnlockMethodCache#update");
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        boolean zIsSecure = this.mLockPatternUtils.isSecure(currentUser);
        if (!zIsSecure || this.mKeyguardUpdateMonitor.getUserCanSkipBouncer(currentUser)) {
            z2 = true;
        } else {
            boolean z3 = Build.IS_DEBUGGABLE;
            z2 = false;
        }
        boolean userTrustIsManaged = this.mKeyguardUpdateMonitor.getUserTrustIsManaged(currentUser);
        boolean userHasTrust = this.mKeyguardUpdateMonitor.getUserHasTrust(currentUser);
        if (((zIsSecure == this.mSecure && z2 == this.mCanSkipBouncer && userTrustIsManaged == this.mTrustManaged) ? false : true) || z) {
            NotificationCenterManager notificationCenterManager = NotificationCenterManager.getInstance();
            if (notificationCenterManager != null) {
                AonHelper aonHelper = (AonHelper) notificationCenterManager.getHelper(AonHelper.class);
                if (zIsSecure && z2 != this.mCanSkipBouncer && aonHelper != null && aonHelper.isAonEnable() && !SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
                    if (z2 && this.mKeyguardUpdateMonitor.isFaceAuthSucceed() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard()) {
                        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "update: face auth succeed to show peep notification");
                        aonHelper.setEncrypt(false);
                    } else {
                        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "update: lock to hide peep notification");
                        aonHelper.setEncrypt(true);
                    }
                }
            }
            this.mSecure = zIsSecure;
            this.mCanSkipBouncer = z2;
            this.mTrusted = userHasTrust;
            this.mTrustManaged = userTrustIsManaged;
            notifyListeners();
        }
        Trace.endSection();
    }

    private void notifyListeners() {
        Iterator<OnUnlockMethodChangedListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onUnlockMethodStateChanged();
        }
    }

    public boolean isTrustManaged() {
        return this.mTrustManaged;
    }
}
