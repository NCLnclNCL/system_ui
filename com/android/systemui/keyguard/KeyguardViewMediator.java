package com.android.systemui.keyguard;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.StatusBarManager;
import android.app.trust.TrustManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.UserInfo;
import android.graphics.Bitmap;
import android.hardware.biometrics.BiometricSourceType;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.support.v4.media.session.PlaybackStateCompat;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.EventLog;
import android.util.Log;
import android.util.Slog;
import android.util.SparseArray;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.internal.policy.IKeyguardDismissCallback;
import com.android.internal.policy.IKeyguardDrawnCallback;
import com.android.internal.policy.IKeyguardExitCallback;
import com.android.internal.policy.IKeyguardStateCallback;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.util.LatencyTracker;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardDisplayManager;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.SystemUIFactory;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.statusbar.phone.BiometricUnlockController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NotificationPanelView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.focusmode.FocusAodData;
import com.coloros.systemui.aod.focusmode.FocusUtils;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.manager.ColorOSAodManager;
import com.coloros.systemui.keyguard.KeyguardCrashHandler;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.helper.BiometricSwitchHelper;
import com.coloros.systemui.keyguard.helper.FingerprintStateHelper;
import com.coloros.systemui.keyguard.helper.LauncherMessenger;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.qs.SuperPowerSaveHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardViewMediator extends SystemUI {
    public static final int AWAKE_INTERVAL_DEFAULT_MS = 10000;
    private static final boolean DEBUG = true;
    private static final boolean DEBUG_SIM_STATES = true;
    private static final String DELAYED_KEYGUARD_ACTION = "com.android.internal.policy.impl.PhoneWindowManager.DELAYED_KEYGUARD";
    private static final String DELAYED_LOCK_PROFILE_ACTION = "com.android.internal.policy.impl.PhoneWindowManager.DELAYED_LOCK";
    private static final int DISMISS = 11;
    private static final int HIDE = 2;
    private static final int KEYGUARD_DISPLAY_TIMEOUT_DELAY_DEFAULT = 30000;
    private static final int KEYGUARD_DONE = 7;
    private static final int KEYGUARD_DONE_DRAWING = 8;
    private static final int KEYGUARD_DONE_DRAWING_TIMEOUT_MS = 2000;
    private static final int KEYGUARD_DONE_PENDING_TIMEOUT = 13;
    private static final long KEYGUARD_DONE_PENDING_TIMEOUT_MS = 3000;
    private static final int KEYGUARD_LOCK_AFTER_DELAY_DEFAULT = 5000;
    private static final int KEYGUARD_LOCK_SIM_SECURE_TIMEOUT_MS = 2000;
    private static final int KEYGUARD_TIMEOUT = 10;
    private static final int NOTIFY_FINISHED_GOING_TO_SLEEP = 5;
    private static final int NOTIFY_SCREEN_TURNED_OFF = 16;
    private static final int NOTIFY_SCREEN_TURNED_ON = 15;
    private static final int NOTIFY_SCREEN_TURNING_ON = 6;
    private static final int NOTIFY_STARTED_GOING_TO_SLEEP = 17;
    private static final int NOTIFY_STARTED_WAKING_UP = 14;
    public static final int OFF_BECAUSE_OF_PROX_SENSOR = 4;
    private static final String OPPO_ACTION_LOCK_FINDPHONE_KEYGUARD = "oppo.intent.action.lock_findphone_keyguard";
    private static final String OPPO_COMPONENT_SAFE_PERMISSION = "oppo.permission.OPPO_COMPONENT_SAFE";
    public static final String OPTION_FORCE_SHOW = "force_show";
    private static final String REQUEST_COMMAND_ALARM_EXIT_ON_KGD = "alarm_exit_on_keyguard";
    private static final String REQUEST_COMMAND_CANCEL_WHILE_SCREEN_OFF = "cancelRecognitionByScreenOff";
    public static final String REQUEST_COMMAND_DOUBLE_TAP_SCREEN = "oppo.wakeup.gesture:DOUBLE_TAP_SCREEN";
    private static final String REQUEST_COMMAND_ON_SYSTEM_REBOOTED = "system.rebooted";
    public static final String REQUEST_COMMAND_SYSTEM_POWER_ON = "android.policy:POWER";
    private static final String REQUEST_COMMAND_UNLOCK_OR_SHOW_SECURITY = "unlockOrShowSecurity";
    private static final String REQUEST_COMMAND_WAKE_UP_DUE_TO_LIFT_HAND = "oppo.wakeup.gesture:LIFT_HAND";
    private static final int RESET = 3;
    private static final int SET_OCCLUDED = 9;
    private static final int SHOW = 1;
    private static final int START_KEYGUARD_EXIT_ANIM = 12;
    private static final String SYSTEMUI_PERMISSION = "com.android.systemui.permission.SELF";
    private static final int SYSTEM_READY = 18;
    private static final String TAG = "KeyguardViewMediator";
    private static final Intent USER_PRESENT_INTENT = new Intent("android.intent.action.USER_PRESENT").addFlags(606076928);
    private static final int VERIFY_UNLOCK = 4;
    private AlarmManager mAlarmManager;
    private boolean mAodShowing;
    private AudioManager mAudioManager;
    private boolean mBootCompleted;
    private boolean mBootSendUserPresent;
    private CharSequence mCustomMessage;
    private int mDelayedProfileShowingSequence;
    private int mDelayedShowingSequence;
    private boolean mDeviceInteractive;
    private IKeyguardDrawnCallback mDrawnCallback;
    private IKeyguardExitCallback mExitSecureCallback;
    private KeyguardFakeAppLayer mFakeAppLayer;
    private boolean mGoingToSleep;
    private boolean mHasPlayUnLockSound;
    private Animation mHideAnimation;
    private boolean mHiding;
    private boolean mInputRestricted;
    private boolean mIsLaterLocked;
    private KeyguardDisplayManager mKeyguardDisplayManager;
    private boolean mLockLater;
    private LockPatternUtils mLockPatternUtils;
    private int mLockSoundId;
    private int mLockSoundStreamId;
    private float mLockSoundVolume;
    private SoundPool mLockSounds;
    private OnScreenFingerprintControl mOSFingerprintControl;
    private PowerManager mPM;
    private boolean mPendingLock;
    private boolean mPendingReset;
    private boolean mPulsing;
    private PowerManager.WakeLock mShowKeyguardWakeLock;
    private boolean mShowing;
    private Handler mShowingStateIPCHandler;
    private boolean mShuttingDown;
    private StatusBarKeyguardViewManager mStatusBarKeyguardViewManager;
    private StatusBarManager mStatusBarManager;
    private boolean mSystemReady;
    private TrustManager mTrustManager;
    private int mTrustedSoundId;
    private int mUiSoundsStreamType;
    private int mUnlockSoundId;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private boolean mWakeAndUnlocking;
    private WorkLockActivityController mWorkLockController;
    private final UiOffloadThread mUiOffloadThread = (UiOffloadThread) Dependency.get(UiOffloadThread.class);
    private boolean mExternallyEnabled = true;
    private boolean mNeedToReshowWhenReenabled = false;
    private boolean mOccluded = false;
    private final DismissCallbackRegistry mDismissCallbackRegistry = new DismissCallbackRegistry();
    private final SparseArray<IccCardConstants.State> mLastSimStates = new SparseArray<>();
    private String mPhoneState = TelephonyManager.EXTRA_STATE_IDLE;
    private boolean mWaitingUntilKeyguardVisible = false;
    private boolean mKeyguardDonePending = false;
    private boolean mHideAnimationRun = false;
    private boolean mHideAnimationRunning = false;
    private boolean mFirstUnlock = true;
    private final ArrayList<IKeyguardStateCallback> mKeyguardStateCallbacks = new ArrayList<>();
    KeyguardUpdateMonitorCallback mUpdateCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.keyguard.KeyguardViewMediator.1
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserInfoChanged(int i) {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitching(int i) {
            synchronized (KeyguardViewMediator.this) {
                KeyguardViewMediator.this.resetKeyguardDonePendingLocked();
                if (!KeyguardViewMediator.this.mLockPatternUtils.isLockScreenDisabled(i)) {
                    KeyguardViewMediator.this.resetStateLocked();
                } else {
                    KeyguardViewMediator.this.dismiss(null, null);
                }
                KeyguardViewMediator.this.adjustStatusBarLocked();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            UserInfo userInfo;
            if (i == 0 || (userInfo = UserManager.get(KeyguardViewMediator.this.mContext).getUserInfo(i)) == null || KeyguardViewMediator.this.mLockPatternUtils.isSecure(i)) {
                return;
            }
            if (userInfo.isGuest() || userInfo.isDemo()) {
                KeyguardViewMediator.this.dismiss(null, null);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onClockVisibilityChanged() {
            KeyguardViewMediator.this.adjustStatusBarLocked();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onDeviceProvisioned() {
            KeyguardViewMediator.this.sendUserPresentBroadcast();
            synchronized (KeyguardViewMediator.this) {
                if (KeyguardViewMediator.this.mustNotUnlockCurrentUser()) {
                    KeyguardViewMediator.this.doKeyguardLocked(null);
                }
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            Log.d(KeyguardViewMediator.TAG, "onSimStateChanged(subId=" + i + ", slotId=" + i2 + ",state=" + state + NavigationBarInflaterView.KEY_CODE_END);
            int size = KeyguardViewMediator.this.mKeyguardStateCallbacks.size();
            boolean zIsSimPinSecure = KeyguardViewMediator.this.mUpdateMonitor.isSimPinSecure();
            boolean z = true;
            for (int i3 = size - 1; i3 >= 0; i3--) {
                try {
                    ((IKeyguardStateCallback) KeyguardViewMediator.this.mKeyguardStateCallbacks.get(i3)).onSimSecureStateChanged(zIsSimPinSecure);
                } catch (RemoteException e) {
                    Slog.w(KeyguardViewMediator.TAG, "Failed to call onSimSecureStateChanged", e);
                    if (e instanceof DeadObjectException) {
                        KeyguardViewMediator.this.mKeyguardStateCallbacks.remove(i3);
                    }
                }
            }
            synchronized (KeyguardViewMediator.this) {
                IccCardConstants.State state2 = (IccCardConstants.State) KeyguardViewMediator.this.mLastSimStates.get(i2);
                if (state2 != IccCardConstants.State.PIN_REQUIRED && state2 != IccCardConstants.State.PUK_REQUIRED) {
                    z = false;
                }
                KeyguardViewMediator.this.mLastSimStates.append(i2, state);
            }
            switch (AnonymousClass8.$SwitchMap$com$android$internal$telephony$IccCardConstants$State[state.ordinal()]) {
                case 1:
                case 2:
                    synchronized (KeyguardViewMediator.this) {
                        if (KeyguardViewMediator.this.shouldWaitForProvisioning()) {
                            if (KeyguardViewMediator.this.mShowing) {
                                KeyguardViewMediator.this.resetStateLocked();
                            } else {
                                Log.d(KeyguardViewMediator.TAG, "ICC_ABSENT isn't showing, we need to show the keyguard since the device isn't provisioned yet.");
                                KeyguardViewMediator.this.doKeyguardLocked(null);
                            }
                        }
                        if ((state == IccCardConstants.State.ABSENT || KeyguardFeatureOption.isSupportEsimCard()) && z) {
                            Log.d(KeyguardViewMediator.TAG, "SIM moved to ABSENT when the previous state was locked. Reset the state.");
                            KeyguardViewMediator.this.resetStateLocked();
                        }
                        break;
                    }
                    return;
                case 3:
                case 4:
                    synchronized (KeyguardViewMediator.this) {
                        if (!ColorOSFeatureOption.isColorOSStyle() || SimStateHelper.getInstance(KeyguardViewMediator.this.mContext).getSimState(i) != IccCardConstants.State.READY) {
                            if (KeyguardViewMediator.this.mShowing) {
                                if (KeyguardViewMediator.this.mUpdateMonitor.isFaceAuthSucceed() && KeyguardFaceUnlockHelper.getInstance(KeyguardViewMediator.this.mContext).isFaceAuthStayOnKeyguard()) {
                                    KgdLogUtil.normal(KeyguardViewMediator.TAG, "onSimStateChanged, face auth stay on Keyguard, clearBiometricRecognized");
                                    KeyguardViewMediator.this.mUpdateMonitor.clearBiometricRecognized();
                                }
                                KeyguardViewMediator.this.resetStateLocked();
                            } else {
                                Log.d(KeyguardViewMediator.TAG, "INTENT_VALUE_ICC_LOCKED and keygaurd isn't showing; need to show keyguard so user can enter sim pin");
                                KeyguardViewMediator.this.doKeyguardLocked(null);
                            }
                            return;
                        }
                        KgdLogUtil.normal(KeyguardViewMediator.TAG, "onSimStateChanged(), subId=" + i + ", already READY, don't to lock.");
                        return;
                    }
                case 5:
                    synchronized (KeyguardViewMediator.this) {
                        if (!KeyguardViewMediator.this.mShowing) {
                            Log.d(KeyguardViewMediator.TAG, "PERM_DISABLED and keygaurd isn't showing.");
                            KeyguardViewMediator.this.doKeyguardLocked(null);
                        } else {
                            Log.d(KeyguardViewMediator.TAG, "PERM_DISABLED, resetStateLocked toshow permanently disabled message in lockscreen.");
                            KeyguardViewMediator.this.resetStateLocked();
                        }
                        break;
                    }
                    return;
                case 6:
                    synchronized (KeyguardViewMediator.this) {
                        Log.d(KeyguardViewMediator.TAG, "READY, reset state? " + KeyguardViewMediator.this.mShowing);
                        if (KeyguardViewMediator.this.mShowing && z) {
                            Log.d(KeyguardViewMediator.TAG, "SIM moved to READY when the previous state was locked. Reset the state.");
                            KeyguardViewMediator.this.resetStateLocked();
                        }
                        break;
                    }
                    return;
                default:
                    Log.v(KeyguardViewMediator.TAG, "Unspecific state: " + state);
                    return;
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
            int currentUser = KeyguardUpdateMonitor.getCurrentUser();
            if (KeyguardViewMediator.this.mLockPatternUtils.isSecure(currentUser)) {
                KeyguardViewMediator.this.mLockPatternUtils.getDevicePolicyManager().reportFailedBiometricAttempt(currentUser);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        /* JADX INFO: renamed from: onBiometricAuthenticated */
        public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
            if (KeyguardViewMediator.this.mLockPatternUtils.isSecure(i)) {
                KeyguardViewMediator.this.mLockPatternUtils.getDevicePolicyManager().reportSuccessfulBiometricAttempt(i);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onTrustChanged(int i) {
            if (i == KeyguardUpdateMonitor.getCurrentUser()) {
                synchronized (KeyguardViewMediator.this) {
                    KeyguardViewMediator.this.notifyTrustedChangedLocked(KeyguardViewMediator.this.mUpdateMonitor.getUserHasTrust(i));
                }
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onHasLockscreenWallpaperChanged(boolean z) {
            synchronized (KeyguardViewMediator.this) {
                KeyguardViewMediator.this.notifyHasLockscreenWallpaperChanged(z);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSellModeClearedPassword() {
            synchronized (KeyguardViewMediator.this) {
                KgdLogUtil.normal(KeyguardViewMediator.TAG, "onSellModeClearedPassword(), reset keyguard.");
                KeyguardViewMediator.this.resetStateLocked();
            }
        }
    };
    ViewMediatorCallback mViewMediatorCallback = new ViewMediatorCallback() { // from class: com.android.systemui.keyguard.KeyguardViewMediator.2
        @Override // com.android.keyguard.ViewMediatorCallback
        public void userActivity() {
            KeyguardViewMediator.this.userActivity();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void keyguardDone(boolean z, int i) {
            if (i != ActivityManager.getCurrentUser()) {
                return;
            }
            KeyguardViewMediator.this.tryKeyguardDone();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void keyguardDoneDrawing() {
            Trace.traceBegin(8L, "KeyguardViewMediator.mViewMediatorCallback#keyguardDoneDrawing");
            KeyguardViewMediator.this.mHandler.sendEmptyMessage(8);
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void setNeedsInput(boolean z) {
            KeyguardViewMediator.this.mStatusBarKeyguardViewManager.setNeedsInput(z);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void keyguardDonePending(boolean z, int i) {
            Trace.traceBegin(8L, "KeyguardViewMediator.mViewMediatorCallback#keyguardDonePending");
            if (i == ActivityManager.getCurrentUser()) {
                KeyguardViewMediator.this.mKeyguardDonePending = true;
                KeyguardViewMediator.this.mHideAnimationRun = true;
                KeyguardViewMediator.this.mHideAnimationRunning = true;
                KeyguardViewMediator.this.mStatusBarKeyguardViewManager.startPreHideAnimation(KeyguardViewMediator.this.mHideAnimationFinishedRunnable);
                KeyguardViewMediator.this.mHandler.sendEmptyMessageDelayed(13, KeyguardViewMediator.KEYGUARD_DONE_PENDING_TIMEOUT_MS);
                Trace.traceEnd(8L);
                return;
            }
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void keyguardGone() {
            Trace.traceBegin(8L, "KeyguardViewMediator.mViewMediatorCallback#keyguardGone");
            KeyguardViewMediator.this.mKeyguardDisplayManager.hide();
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void readyForKeyguardDone() {
            Trace.traceBegin(8L, "KeyguardViewMediator.mViewMediatorCallback#readyForKeyguardDone");
            if (KeyguardViewMediator.this.mKeyguardDonePending) {
                KeyguardViewMediator.this.mKeyguardDonePending = false;
                KeyguardViewMediator.this.tryKeyguardDone();
            }
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void resetKeyguard() {
            KeyguardViewMediator.this.resetStateLocked();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void onCancelClicked() {
            KeyguardViewMediator.this.mStatusBarKeyguardViewManager.onCancelClicked();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void onKeyguardBackPressed() {
            KeyguardViewMediator.this.mStatusBarKeyguardViewManager.onKeyguardBackPressed();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void onBouncerVisiblityChanged(boolean z) {
            synchronized (KeyguardViewMediator.this) {
                KeyguardViewMediator.this.adjustStatusBarLocked(z);
            }
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void playTrustedSound() {
            KeyguardViewMediator.this.playTrustedSound();
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public boolean isScreenOn() {
            return KeyguardViewMediator.this.mDeviceInteractive;
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public int getBouncerPromptReason() {
            int currentUser = ActivityManager.getCurrentUser();
            boolean zIsTrustUsuallyManaged = KeyguardViewMediator.this.mTrustManager.isTrustUsuallyManaged(currentUser);
            boolean z = zIsTrustUsuallyManaged || KeyguardViewMediator.this.mUpdateMonitor.isUnlockingWithBiometricsPossible(currentUser);
            KeyguardUpdateMonitor.StrongAuthTracker strongAuthTracker = KeyguardViewMediator.this.mUpdateMonitor.getStrongAuthTracker();
            int strongAuthForUser = strongAuthTracker.getStrongAuthForUser(currentUser);
            if (z && !strongAuthTracker.hasUserAuthenticatedSinceBoot()) {
                return 1;
            }
            if (z && (strongAuthForUser & 16) != 0) {
                return 2;
            }
            if (z && (strongAuthForUser & 2) != 0) {
                return 3;
            }
            if (!zIsTrustUsuallyManaged || (strongAuthForUser & 4) == 0) {
                return (!z || (strongAuthForUser & 8) == 0) ? 0 : 5;
            }
            return 4;
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public CharSequence consumeCustomMessage() {
            CharSequence charSequence = KeyguardViewMediator.this.mCustomMessage;
            KeyguardViewMediator.this.mCustomMessage = null;
            return charSequence;
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void dismissKeyguard() {
            KgdLogUtil.normal(KeyguardViewMediator.TAG, "dismissKeyguard callback");
            KeyguardViewMediator.this.dismiss(null, null);
        }

        @Override // com.android.keyguard.ViewMediatorCallback
        public void doKeyguardNotifyLock() throws Throwable {
            KgdLogUtil.normal(KeyguardViewMediator.TAG, "doKeyguardNotifyLock callback");
            KeyguardViewMediator.this.doKeyguardLocked(null);
        }
    };
    private final BroadcastReceiver mDelayedLockBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.keyguard.KeyguardViewMediator.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (KeyguardViewMediator.DELAYED_KEYGUARD_ACTION.equals(intent.getAction())) {
                int intExtra = intent.getIntExtra("seq", 0);
                Log.d(KeyguardViewMediator.TAG, "received DELAYED_KEYGUARD_ACTION with seq = " + intExtra + ", mDelayedShowingSequence = " + KeyguardViewMediator.this.mDelayedShowingSequence);
                synchronized (KeyguardViewMediator.this) {
                    if (KeyguardViewMediator.this.mDelayedShowingSequence == intExtra) {
                        KeyguardViewMediator.this.doKeyguardLocked(null);
                    }
                }
                KeyguardViewMediator.this.mIsLaterLocked = false;
                return;
            }
            if (KeyguardViewMediator.DELAYED_LOCK_PROFILE_ACTION.equals(intent.getAction())) {
                int intExtra2 = intent.getIntExtra("seq", 0);
                int intExtra3 = intent.getIntExtra("android.intent.extra.USER_ID", 0);
                if (intExtra3 != 0) {
                    synchronized (KeyguardViewMediator.this) {
                        if (KeyguardViewMediator.this.mDelayedProfileShowingSequence == intExtra2) {
                            KeyguardViewMediator.this.lockProfile(intExtra3);
                        }
                    }
                }
            }
        }
    };
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.keyguard.KeyguardViewMediator.5
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) throws Throwable {
            if ("android.intent.action.ACTION_SHUTDOWN".equals(intent.getAction())) {
                synchronized (KeyguardViewMediator.this) {
                    KeyguardViewMediator.this.mShuttingDown = true;
                }
            }
            if (KeyguardViewMediator.OPPO_ACTION_LOCK_FINDPHONE_KEYGUARD.equals(intent.getAction())) {
                KgdLogUtil.normal(KeyguardViewMediator.TAG, "onReceive: find my phone, mShowing " + KeyguardViewMediator.this.mShowing);
                LockDeadUtil.updateLockDeadState(KeyguardViewMediator.this.mContext);
                if (!KeyguardViewMediator.this.mShowing) {
                    KeyguardViewMediator.this.doKeyguardLocked(null);
                } else {
                    KeyguardViewMediator.this.resetStateLocked();
                }
            }
        }
    };
    private Handler mHandler = new Handler(Looper.myLooper(), null, true) { // from class: com.android.systemui.keyguard.KeyguardViewMediator.6
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 1:
                    KeyguardViewMediator.this.handleShow((Bundle) message.obj);
                    return;
                case 2:
                    KeyguardViewMediator.this.handleHide();
                    return;
                case 3:
                    KeyguardViewMediator.this.handleReset();
                    return;
                case 4:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage VERIFY_UNLOCK");
                    KeyguardViewMediator.this.handleVerifyUnlock();
                    Trace.traceEnd(8L);
                    return;
                case 5:
                    KeyguardViewMediator.this.handleNotifyFinishedGoingToSleep();
                    return;
                case 6:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage NOTIFY_SCREEN_TURNING_ON");
                    KeyguardViewMediator.this.handleNotifyScreenTurningOn((IKeyguardDrawnCallback) message.obj);
                    Trace.traceEnd(8L);
                    return;
                case 7:
                    KeyguardViewMediator.this.handleKeyguardDone();
                    return;
                case 8:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage KEYGUARD_DONE_DRAWING");
                    KeyguardViewMediator.this.handleKeyguardDoneDrawing();
                    Trace.traceEnd(8L);
                    return;
                case 9:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage SET_OCCLUDED");
                    KeyguardViewMediator.this.handleSetOccluded(message.arg1 != 0, message.arg2 != 0);
                    Trace.traceEnd(8L);
                    return;
                case 10:
                    synchronized (KeyguardViewMediator.this) {
                        KeyguardViewMediator.this.doKeyguardLocked((Bundle) message.obj);
                        break;
                    }
                    return;
                case 11:
                    DismissMessage dismissMessage = (DismissMessage) message.obj;
                    KeyguardViewMediator.this.handleDismiss(dismissMessage.getCallback(), dismissMessage.getMessage());
                    return;
                case 12:
                    StartKeyguardExitAnimParams startKeyguardExitAnimParams = (StartKeyguardExitAnimParams) message.obj;
                    KeyguardViewMediator.this.handleStartKeyguardExitAnimation(startKeyguardExitAnimParams.startTime, startKeyguardExitAnimParams.fadeoutDuration);
                    FalsingManagerFactory.getInstance(KeyguardViewMediator.this.mContext).onSucccessfulUnlock();
                    return;
                case 13:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage KEYGUARD_DONE_PENDING_TIMEOUT");
                    Log.w(KeyguardViewMediator.TAG, "Timeout while waiting for activity drawn!");
                    Trace.traceEnd(8L);
                    return;
                case 14:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage NOTIFY_STARTED_WAKING_UP");
                    KeyguardViewMediator.this.handleNotifyStartedWakingUp();
                    Trace.traceEnd(8L);
                    return;
                case 15:
                    Trace.traceBegin(8L, "KeyguardViewMediator#handleMessage NOTIFY_SCREEN_TURNED_ON");
                    KeyguardViewMediator.this.handleNotifyScreenTurnedOn();
                    Trace.traceEnd(8L);
                    return;
                case 16:
                    KeyguardViewMediator.this.handleNotifyScreenTurnedOff();
                    return;
                case 17:
                    KeyguardViewMediator.this.handleNotifyStartedGoingToSleep();
                    return;
                case 18:
                    KeyguardViewMediator.this.handleSystemReady();
                    return;
                default:
                    return;
            }
        }
    };
    private final Runnable mKeyguardGoingAwayRunnable = new AnonymousClass7();
    private final Runnable mHideAnimationFinishedRunnable = new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$k6pAp5zgE8i-fpCJKwKX2Ojqibw
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$7$KeyguardViewMediator();
        }
    };

    public void onShortPowerPressedGoHome() {
    }

    /* JADX INFO: renamed from: com.android.systemui.keyguard.KeyguardViewMediator$8, reason: invalid class name */
    static /* synthetic */ class AnonymousClass8 {
        static final /* synthetic */ int[] $SwitchMap$com$android$internal$telephony$IccCardConstants$State = new int[IccCardConstants.State.values().length];

        static {
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.NOT_READY.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.ABSENT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PIN_REQUIRED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PUK_REQUIRED.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.PERM_DISABLED.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$IccCardConstants$State[IccCardConstants.State.READY.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    public void userActivity() {
        this.mPM.userActivity(SystemClock.uptimeMillis(), false);
    }

    boolean mustNotUnlockCurrentUser() {
        return UserManager.isSplitSystemUser() && KeyguardUpdateMonitor.getCurrentUser() == 0;
    }

    private void setupLocked() throws Throwable {
        int integer;
        this.mPM = (PowerManager) this.mContext.getSystemService("power");
        this.mTrustManager = (TrustManager) this.mContext.getSystemService("trust");
        this.mFakeAppLayer = KeyguardFakeAppLayer.getInstance(this.mContext);
        this.mOSFingerprintControl = OnScreenFingerprintControl.getInstanace(this.mContext);
        HandlerThread handlerThread = new HandlerThread("showingStateIPCThread");
        handlerThread.setPriority(10);
        handlerThread.start();
        this.mShowingStateIPCHandler = new Handler(handlerThread.getLooper());
        this.mShowKeyguardWakeLock = this.mPM.newWakeLock(1, "show keyguard");
        this.mShowKeyguardWakeLock.setReferenceCounted(false);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(OPPO_ACTION_LOCK_FINDPHONE_KEYGUARD);
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        final KeyguardCustomizeManager keyguardCustomizeManager = KeyguardCustomizeManager.getInstance();
        keyguardCustomizeManager.addOnLockDeadChangeListener(new KeyguardCustomizeManager.OnPropertyChangeListener() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$ugOsB58G7nTy6eR3P1-qK624HmI
            @Override // com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager.OnPropertyChangeListener
            public final void onChange() throws Throwable {
                this.f$0.lambda$setupLocked$0$KeyguardViewMediator(keyguardCustomizeManager);
            }
        });
        keyguardCustomizeManager.addOnPasswordChangeChangeListener(new KeyguardCustomizeManager.OnPropertyChangeListener() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$nkoufSGqRT85KcunZ7eFB8HC3us
            @Override // com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager.OnPropertyChangeListener
            public final void onChange() {
                keyguardCustomizeManager.checkPasswordChangePolicy(KeyguardFeatureOption.isSupportFingerprintUnlock());
            }
        });
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction("android.intent.action.ACTION_SHUTDOWN");
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter2);
        IntentFilter intentFilter3 = new IntentFilter();
        intentFilter3.addAction(DELAYED_KEYGUARD_ACTION);
        intentFilter3.addAction(DELAYED_LOCK_PROFILE_ACTION);
        this.mContext.registerReceiver(this.mDelayedLockBroadcastReceiver, intentFilter3, "com.android.systemui.permission.SELF", null);
        this.mKeyguardDisplayManager = new KeyguardDisplayManager(this.mContext, new InjectionInflationController(SystemUIFactory.getInstance().getRootComponent()));
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mLockPatternUtils = new LockPatternUtils(this.mContext);
        KeyguardUpdateMonitor.setCurrentUser(ActivityManager.getCurrentUser());
        if (this.mContext.getResources().getBoolean(R.bool.config_enableKeyguardService)) {
            setShowingLocked((shouldWaitForProvisioning() || this.mLockPatternUtils.isLockScreenDisabled(KeyguardUpdateMonitor.getCurrentUser())) ? false : true, this.mAodShowing, true);
        } else {
            setShowingLocked(false, this.mAodShowing, true);
        }
        this.mStatusBarKeyguardViewManager = SystemUIFactory.getInstance().createStatusBarKeyguardViewManager(this.mContext, this.mViewMediatorCallback, this.mLockPatternUtils);
        ContentResolver contentResolver = this.mContext.getContentResolver();
        this.mDeviceInteractive = this.mPM.isInteractive();
        this.mOSFingerprintControl.setInteractive(this.mDeviceInteractive);
        this.mLockSounds = new SoundPool.Builder().setMaxStreams(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(13).setContentType(4).build()).build();
        String string = Settings.Global.getString(contentResolver, "lock_sound");
        if (string != null) {
            this.mLockSoundId = this.mLockSounds.load(string, 1);
        }
        if (string == null || this.mLockSoundId == 0) {
            Log.w(TAG, "failed to load lock sound from " + string);
        }
        String string2 = Settings.Global.getString(contentResolver, "unlock_sound");
        if (string2 != null) {
            this.mUnlockSoundId = this.mLockSounds.load(string2, 1);
        }
        if (string2 == null || this.mUnlockSoundId == 0) {
            Log.w(TAG, "failed to load unlock sound from " + string2);
        }
        String string3 = Settings.Global.getString(contentResolver, "trusted_sound");
        if (string3 != null) {
            this.mTrustedSoundId = this.mLockSounds.load(string3, 1);
        }
        if (string3 == null || this.mTrustedSoundId == 0) {
            Log.w(TAG, "failed to load trusted sound from " + string3);
        }
        if (KeyguardFeatureOption.isSupportSideFingerprint()) {
            integer = this.mContext.getResources().getInteger(R.integer.color_config_lockSoundVolumeDb_for_side_fingerprint);
        } else {
            integer = this.mContext.getResources().getInteger(ResourceUtil.android_integer_config_lockSoundVolumeDb);
        }
        this.mLockSoundVolume = (float) Math.pow(10.0d, integer / 20.0f);
        this.mHideAnimation = AnimationUtils.loadAnimation(this.mContext, ResourceUtil.android_anim_lock_screen_behind_enter);
        this.mWorkLockController = new WorkLockActivityController(this.mContext);
        KeyguardUtils.setStatusBarShow(true);
        Looper looper = this.mHandler.getLooper();
        try {
            looper.getClass().getMethod("setTraceTag", Long.TYPE).invoke(looper, Long.valueOf(PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID));
        } catch (Exception unused) {
        }
        this.mUpdateMonitor.getKeyguardUpdateMonitorExt().initLockPatternUtilsNative();
    }

    public /* synthetic */ void lambda$setupLocked$0$KeyguardViewMediator(KeyguardCustomizeManager keyguardCustomizeManager) throws Throwable {
        if (keyguardCustomizeManager.needLockDeadByMdm()) {
            if (!this.mShowing) {
                doKeyguardLocked(null);
                return;
            } else {
                resetStateLocked();
                return;
            }
        }
        resetStateLocked();
        LockDeadUtil.updateLockDeadState(this.mContext);
        if (LockDeadUtil.isLockDeadState()) {
            LocalBroadcastManager.getInstance(this.mContext).sendBroadcast(new Intent(OPPO_ACTION_LOCK_FINDPHONE_KEYGUARD));
        }
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        synchronized (this) {
            setupLocked();
        }
        putComponent(KeyguardViewMediator.class, this);
    }

    public void onSystemReady() {
        this.mHandler.obtainMessage(18).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSystemReady() {
        synchronized (this) {
            Log.d(TAG, "onSystemReady");
            this.mSystemReady = true;
            doKeyguardLocked(null);
            this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateCallback);
            this.mUpdateMonitor.initFingerprintTouchFunction();
        }
        maybeSendUserPresentBroadcast();
    }

    public void onStartedGoingToSleep(int i) {
        Trace.traceBegin(8L, "onStartedGoingToSleep " + i);
        Log.d(TAG, "onStartedGoingToSleep(" + i + NavigationBarInflaterView.KEY_CODE_END);
        synchronized (this) {
            this.mDeviceInteractive = false;
            this.mGoingToSleep = true;
            int currentUser = KeyguardUpdateMonitor.getCurrentUser();
            boolean z = this.mLockPatternUtils.getPowerButtonInstantlyLocks(currentUser) || !this.mLockPatternUtils.isSecure(currentUser);
            long lockTimeout = getLockTimeout(KeyguardUpdateMonitor.getCurrentUser());
            this.mLockLater = false;
            FingerprintStateHelper.getInstance(this.mContext).setLockLater(false);
            this.mIsLaterLocked = false;
            if (this.mExitSecureCallback != null) {
                Log.d(TAG, "pending exit secure callback cancelled");
                try {
                    this.mExitSecureCallback.onKeyguardExitResult(false);
                } catch (RemoteException e) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e);
                }
                this.mExitSecureCallback = null;
                if (!this.mExternallyEnabled) {
                    hideLocked();
                }
            } else if (this.mShowing) {
                this.mPendingReset = true;
            } else if ((i == 3 && lockTimeout > 0) || (i == 2 && !z)) {
                doKeyguardLaterLocked(lockTimeout);
                this.mLockLater = true;
                this.mIsLaterLocked = true;
                FingerprintStateHelper.getInstance(this.mContext).setLockLater(true);
            } else if (i == 4) {
                KgdLogUtil.normal(TAG, "onStartedGoingToSleep OFF_BECAUSE_OF_PROX_SENSOR");
            } else if (!this.mLockPatternUtils.isLockScreenDisabled(currentUser)) {
                this.mPendingLock = true;
            }
            if (this.mPendingLock) {
                playSounds(true);
            }
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).dispatchStartedGoingToSleep(i);
        this.mFakeAppLayer.onStartGoingToSleep();
        this.mOSFingerprintControl.onStartGoingToSleep();
        KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$N2qmcZSyDUwXm8B6z7SoVpl6iDE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onStartedGoingToSleep$2$KeyguardViewMediator();
            }
        });
        notifyStartedGoingToSleep();
        Trace.traceEnd(8L);
    }

    public /* synthetic */ void lambda$onStartedGoingToSleep$2$KeyguardViewMediator() {
        KeyguardDisplayManager keyguardDisplayManager = this.mKeyguardDisplayManager;
        if (keyguardDisplayManager != null) {
            keyguardDisplayManager.show();
        }
    }

    public void onFinishedGoingToSleep(int i, boolean z) {
        Trace.traceBegin(8L, "onFinishedGoingToSleep " + i);
        Log.d(TAG, "onFinishedGoingToSleep(" + i + NavigationBarInflaterView.KEY_CODE_END);
        synchronized (this) {
            this.mDeviceInteractive = false;
            this.mGoingToSleep = false;
            this.mWakeAndUnlocking = false;
            resetKeyguardDonePendingLocked();
            this.mHideAnimationRun = false;
            notifyFinishedGoingToSleep();
            if (z) {
                Log.i(TAG, "Camera gesture was triggered, preventing Keyguard locking.");
                ((PowerManager) this.mContext.getSystemService(PowerManager.class)).wakeUp(SystemClock.uptimeMillis(), 5, "com.android.systemui:CAMERA_GESTURE_PREVENT_LOCK");
                this.mPendingLock = false;
                this.mPendingReset = false;
            }
            if (this.mPendingReset) {
                resetStateLocked();
                this.mPendingReset = false;
            }
            if (this.mPendingLock) {
                doKeyguardLocked(null);
                this.mPendingLock = false;
            }
            if (!this.mLockLater && !z) {
                doKeyguardForChildProfilesLocked();
            }
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).dispatchFinishedGoingToSleep(i);
        Trace.traceEnd(8L);
    }

    private long getLockTimeout(int i) {
        ContentResolver contentResolver = this.mContext.getContentResolver();
        long j = Settings.Secure.getInt(contentResolver, "lock_screen_lock_after_timeout", 5000);
        long maximumTimeToLock = this.mLockPatternUtils.getDevicePolicyManager().getMaximumTimeToLock(null, i);
        return maximumTimeToLock <= 0 ? j : Math.max(Math.min(maximumTimeToLock - Math.max(Settings.System.getInt(contentResolver, "screen_off_timeout", 30000), 0L), j), 0L);
    }

    private void doKeyguardLaterLocked() throws Throwable {
        long lockTimeout = getLockTimeout(KeyguardUpdateMonitor.getCurrentUser());
        if (lockTimeout == 0) {
            doKeyguardLocked(null);
        } else {
            doKeyguardLaterLocked(lockTimeout);
        }
    }

    private void doKeyguardLaterLocked(long j) {
        long jElapsedRealtime = SystemClock.elapsedRealtime() + j;
        Intent intent = new Intent(DELAYED_KEYGUARD_ACTION);
        intent.putExtra("seq", this.mDelayedShowingSequence);
        intent.addFlags(268435456);
        this.mAlarmManager.setExactAndAllowWhileIdle(2, jElapsedRealtime, PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456));
        Log.d(TAG, "setting alarm to turn off keyguard, seq = " + this.mDelayedShowingSequence);
        doKeyguardLaterForChildProfilesLocked();
    }

    private void doKeyguardLaterForChildProfilesLocked() {
        for (int i : UserManager.get(this.mContext).getEnabledProfileIds(UserHandle.myUserId())) {
            if (this.mLockPatternUtils.isSeparateProfileChallengeEnabled(i)) {
                long lockTimeout = getLockTimeout(i);
                if (lockTimeout == 0) {
                    doKeyguardForChildProfilesLocked();
                } else {
                    long jElapsedRealtime = SystemClock.elapsedRealtime() + lockTimeout;
                    Intent intent = new Intent(DELAYED_LOCK_PROFILE_ACTION);
                    intent.putExtra("seq", this.mDelayedProfileShowingSequence);
                    intent.putExtra("android.intent.extra.USER_ID", i);
                    intent.addFlags(268435456);
                    this.mAlarmManager.setExactAndAllowWhileIdle(2, jElapsedRealtime, PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456));
                }
            }
        }
    }

    private void doKeyguardForChildProfilesLocked() {
        for (int i : UserManager.get(this.mContext).getEnabledProfileIds(UserHandle.myUserId())) {
            if (this.mLockPatternUtils.isSeparateProfileChallengeEnabled(i)) {
                lockProfile(i);
            }
        }
    }

    public void cancelDoKeyguardLaterLocked() {
        this.mDelayedShowingSequence++;
    }

    private void cancelDoKeyguardForChildProfilesLocked() {
        this.mDelayedProfileShowingSequence++;
    }

    public void onStartedWakingUp() {
        Trace.traceBegin(8L, "KeyguardViewMediator#onStartedWakingUp");
        synchronized (this) {
            this.mDeviceInteractive = true;
            cancelDoKeyguardLaterLocked();
            cancelDoKeyguardForChildProfilesLocked();
            Log.d(TAG, "onStartedWakingUp, seq = " + this.mDelayedShowingSequence);
            notifyStartedWakingUp();
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).dispatchStartedWakingUp();
        maybeSendUserPresentBroadcast();
        Trace.traceEnd(8L);
    }

    public void onScreenTurningOn(IKeyguardDrawnCallback iKeyguardDrawnCallback) {
        Trace.traceBegin(8L, "KeyguardViewMediator#onScreenTurningOn");
        notifyScreenOn(iKeyguardDrawnCallback);
        this.mOSFingerprintControl.onScreenTurningOn();
        Trace.traceEnd(8L);
    }

    public void onScreenTurnedOn() {
        Trace.traceBegin(8L, "KeyguardViewMediator#onScreenTurnedOn");
        notifyScreenTurnedOn();
        this.mUpdateMonitor.dispatchScreenTurnedOn();
        KeyguardCombineUnlockMediator.getInstance(this.mContext).notifyScreenTurnedOn();
        this.mOSFingerprintControl.onScreenTurnedOn();
        Trace.traceEnd(8L);
    }

    public void onScreenTurnedOff() {
        notifyScreenTurnedOff();
        this.mUpdateMonitor.dispatchScreenTurnedOff();
        this.mOSFingerprintControl.onScreenTurnedOff();
        this.mUpdateMonitor.getKeyguardUpdateMonitorExt().setAlarmExitOnKgdValue(false);
    }

    private void maybeSendUserPresentBroadcast() {
        if (this.mSystemReady && this.mLockPatternUtils.isLockScreenDisabled(KeyguardUpdateMonitor.getCurrentUser())) {
            sendUserPresentBroadcast();
        } else if (this.mSystemReady && shouldWaitForProvisioning()) {
            getLockPatternUtils().userPresent(KeyguardUpdateMonitor.getCurrentUser());
        }
    }

    public void onDreamingStarted() {
        Log.d(TAG, "onDreamingStarted");
        KeyguardUpdateMonitor.getInstance(this.mContext).dispatchDreamingStarted();
        synchronized (this) {
            if (this.mDeviceInteractive && this.mLockPatternUtils.isSecure(KeyguardUpdateMonitor.getCurrentUser())) {
                doKeyguardLaterLocked();
            }
        }
        if (AodFeatureOptions.isSupportRamLessAod()) {
            if (FocusUtils.isShowFocusClock(this.mContext)) {
                ColorOSAodManager.getInstance().updateFocusAodArea(this.mContext, FocusAodData.getInstance(this.mContext).getAodTopRegionZero());
            } else {
                ColorOSAodManager.getInstance().updateFingerArea(this.mContext);
            }
        }
        this.mOSFingerprintControl.onDreamingStart();
    }

    public void onDreamingStopped() {
        Log.d(TAG, "onDreamingStopped");
        KeyguardUpdateMonitor.getInstance(this.mContext).dispatchDreamingStopped();
        synchronized (this) {
            if (this.mDeviceInteractive) {
                cancelDoKeyguardLaterLocked();
            }
        }
        this.mOSFingerprintControl.onDreamingStop();
    }

    public void setKeyguardEnabled(boolean z) {
        synchronized (this) {
            try {
                Log.d(TAG, "setKeyguardEnabled(" + z + NavigationBarInflaterView.KEY_CODE_END);
                this.mExternallyEnabled = z;
                KeyguardFaceUnlockHelper.getInstance(this.mContext).setKeyguardEnabled(this.mExternallyEnabled);
                if (!z && this.mShowing) {
                    if (this.mExitSecureCallback != null) {
                        Log.d(TAG, "in process of verifyUnlock request, ignoring");
                        return;
                    }
                    Log.d(TAG, "remembering to reshow, hiding keyguard, disabling status bar expansion");
                    this.mNeedToReshowWhenReenabled = true;
                    updateInputRestrictedLocked();
                    hideLocked();
                } else if (z && this.mNeedToReshowWhenReenabled) {
                    Log.d(TAG, "previously hidden, reshowing, reenabling status bar expansion");
                    this.mNeedToReshowWhenReenabled = false;
                    updateInputRestrictedLocked();
                    if (this.mExitSecureCallback != null) {
                        Log.d(TAG, "onKeyguardExitResult(false), resetting");
                        try {
                            this.mExitSecureCallback.onKeyguardExitResult(false);
                        } catch (RemoteException e) {
                            Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e);
                        }
                        this.mExitSecureCallback = null;
                        resetStateLocked();
                    } else {
                        showLocked(null);
                        this.mWaitingUntilKeyguardVisible = true;
                        this.mHandler.sendEmptyMessageDelayed(8, 2000L);
                        Log.d(TAG, "waiting until mWaitingUntilKeyguardVisible is false");
                        while (this.mWaitingUntilKeyguardVisible) {
                            try {
                                wait();
                            } catch (InterruptedException unused) {
                                Thread.currentThread().interrupt();
                            }
                        }
                        Log.d(TAG, "done waiting for mWaitingUntilKeyguardVisible");
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void verifyUnlock(IKeyguardExitCallback iKeyguardExitCallback) {
        Trace.traceBegin(8L, "KeyguardViewMediator#verifyUnlock");
        synchronized (this) {
            Log.d(TAG, "verifyUnlock");
            if (shouldWaitForProvisioning()) {
                Log.d(TAG, "ignoring because device isn't provisioned");
                try {
                    iKeyguardExitCallback.onKeyguardExitResult(false);
                } catch (RemoteException e) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e);
                }
            } else if (this.mExternallyEnabled) {
                Log.w(TAG, "verifyUnlock called when not externally disabled");
                try {
                    iKeyguardExitCallback.onKeyguardExitResult(false);
                } catch (RemoteException e2) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e2);
                }
            } else if (this.mExitSecureCallback != null) {
                try {
                    iKeyguardExitCallback.onKeyguardExitResult(false);
                } catch (RemoteException e3) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e3);
                }
            } else if (!isSecure()) {
                this.mExternallyEnabled = true;
                KeyguardFaceUnlockHelper.getInstance(this.mContext).setKeyguardEnabled(this.mExternallyEnabled);
                this.mNeedToReshowWhenReenabled = false;
                updateInputRestricted();
                try {
                    iKeyguardExitCallback.onKeyguardExitResult(true);
                } catch (RemoteException e4) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e4);
                }
            } else {
                try {
                    iKeyguardExitCallback.onKeyguardExitResult(false);
                } catch (RemoteException e5) {
                    Slog.w(TAG, "Failed to call onKeyguardExitResult(false)", e5);
                }
            }
            throw th;
        }
        Trace.traceEnd(8L);
    }

    public boolean isShowingAndNotOccluded() {
        return this.mShowing && !this.mOccluded;
    }

    public void setOccluded(boolean z, boolean z2) {
        Trace.traceBegin(8L, "KeyguardViewMediator#setOccluded");
        Log.d(TAG, "setOccluded " + z);
        this.mHandler.removeMessages(9);
        this.mHandler.sendMessage(this.mHandler.obtainMessage(9, z ? 1 : 0, z2 ? 1 : 0));
        Trace.traceEnd(8L);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardFaceUnlockHelper.getInstance(this.mContext).setOccluded(z);
        }
    }

    public boolean isHiding() {
        return this.mHiding;
    }

    public boolean isLaterLocked() {
        return this.mIsLaterLocked;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetOccluded(boolean z, boolean z2) {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleSetOccluded");
        synchronized (this) {
            if (this.mHiding && z) {
                startKeyguardExitAnimation(0L, 0L);
            }
            if (this.mOccluded != z) {
                this.mOccluded = z;
                this.mUpdateMonitor.setKeyguardOccluded(z);
                this.mStatusBarKeyguardViewManager.setOccluded(z, !KeyguardUpdateMonitor.getInstance(this.mContext).isSimPinSecure() && z2 && this.mDeviceInteractive);
                adjustStatusBarLocked();
            }
        }
        Trace.traceEnd(8L);
    }

    public void doKeyguardTimeout(Bundle bundle) {
        if (bundle != null) {
            final Bitmap bitmap = (Bitmap) bundle.getParcelable(StatusBar.SYSTEM_DIALOG_REASON_SCREENSHOT);
            if (bitmap != null) {
                KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.systemui.keyguard.KeyguardViewMediator.3
                    @Override // java.lang.Runnable
                    public void run() {
                        KeyguardViewMediator.this.mFakeAppLayer.setScreenshot(bitmap);
                    }
                });
                return;
            } else {
                Log.d(TAG, "doKeyguardTimeout option null");
                return;
            }
        }
        Log.d(TAG, "doKeyguardTimeout");
        this.mHandler.removeMessages(10);
        this.mHandler.sendMessageAtFrontOfQueue(this.mHandler.obtainMessage(10, bundle));
    }

    public boolean isInputRestricted() {
        return this.mShowing || this.mNeedToReshowWhenReenabled;
    }

    private void updateInputRestricted() {
        synchronized (this) {
            updateInputRestrictedLocked();
        }
    }

    private void updateInputRestrictedLocked() {
        boolean zIsInputRestricted = isInputRestricted();
        if (this.mInputRestricted != zIsInputRestricted) {
            this.mInputRestricted = zIsInputRestricted;
            for (int size = this.mKeyguardStateCallbacks.size() - 1; size >= 0; size--) {
                IKeyguardStateCallback iKeyguardStateCallback = this.mKeyguardStateCallbacks.get(size);
                try {
                    iKeyguardStateCallback.onInputRestrictedStateChanged(zIsInputRestricted);
                } catch (RemoteException e) {
                    Slog.w(TAG, "Failed to call onDeviceProvisioned", e);
                    if (e instanceof DeadObjectException) {
                        this.mKeyguardStateCallbacks.remove(iKeyguardStateCallback);
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doKeyguardLocked(Bundle bundle) throws Throwable {
        if (KeyguardUpdateMonitor.CORE_APPS_ONLY) {
            Log.d(TAG, "doKeyguard: not showing because booting to cryptkeeper");
            return;
        }
        if (!this.mExternallyEnabled) {
            Log.d(TAG, "doKeyguard: not showing because externally disabled");
            this.mNeedToReshowWhenReenabled = true;
            return;
        }
        if (this.mStatusBarKeyguardViewManager.isShowing()) {
            Log.d(TAG, "doKeyguard: not showing because it is already showing");
            resetStateLocked();
            return;
        }
        if (!mustNotUnlockCurrentUser() || !this.mUpdateMonitor.isDeviceProvisioned()) {
            boolean z = this.mUpdateMonitor.isSimPinSecure() || ((SubscriptionManager.isValidSubscriptionId(this.mUpdateMonitor.getNextSubIdForState(IccCardConstants.State.ABSENT)) || SubscriptionManager.isValidSubscriptionId(this.mUpdateMonitor.getNextSubIdForState(IccCardConstants.State.PERM_DISABLED))) && (SystemProperties.getBoolean("keyguard.no_require_sim", false) ^ true));
            if (!z && shouldWaitForProvisioning()) {
                Log.d(TAG, "doKeyguard: not showing because device isn't provisioned and the sim is not locked or missing");
                return;
            }
            boolean z2 = bundle != null && bundle.getBoolean(OPTION_FORCE_SHOW, false);
            if (this.mLockPatternUtils.isLockScreenDisabled(KeyguardUpdateMonitor.getCurrentUser()) && !z && !z2) {
                Log.d(TAG, "doKeyguard: not showing because lockscreen is off");
                return;
            } else if (this.mLockPatternUtils.checkVoldPassword(KeyguardUpdateMonitor.getCurrentUser())) {
                Log.d(TAG, "Not showing lock screen since just decrypted");
                setShowingLocked(false, this.mAodShowing);
                hideLocked();
                return;
            }
        }
        Log.d(TAG, "doKeyguard: showing the lock screen");
        this.mHasPlayUnLockSound = false;
        showLocked(bundle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void lockProfile(int i) {
        this.mTrustManager.setDeviceLockedForUser(i, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldWaitForProvisioning() {
        return (this.mUpdateMonitor.isDeviceProvisioned() || isSecure()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDismiss(IKeyguardDismissCallback iKeyguardDismissCallback, CharSequence charSequence) {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleDismiss");
        if (this.mShowing) {
            if (iKeyguardDismissCallback != null) {
                this.mDismissCallbackRegistry.addCallback(iKeyguardDismissCallback);
            }
            this.mCustomMessage = charSequence;
            this.mStatusBarKeyguardViewManager.dismissAndCollapse();
        } else if (iKeyguardDismissCallback != null) {
            new DismissCallbackWrapper(iKeyguardDismissCallback).notifyDismissError();
        }
        Trace.traceEnd(8L);
    }

    public void dismiss(IKeyguardDismissCallback iKeyguardDismissCallback, CharSequence charSequence) {
        this.mHandler.obtainMessage(11, new DismissMessage(iKeyguardDismissCallback, charSequence)).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetStateLocked() {
        Log.e(TAG, "resetStateLocked");
        this.mHandler.sendMessage(this.mHandler.obtainMessage(3));
    }

    private void verifyUnlockLocked() {
        Log.d(TAG, "verifyUnlockLocked");
        this.mHandler.sendEmptyMessage(4);
    }

    private void notifyStartedGoingToSleep() {
        Log.d(TAG, "notifyStartedGoingToSleep");
        this.mHandler.sendEmptyMessage(17);
    }

    private void notifyFinishedGoingToSleep() {
        Log.d(TAG, "notifyFinishedGoingToSleep");
        this.mHandler.sendEmptyMessage(5);
    }

    private void notifyStartedWakingUp() {
        Log.d(TAG, "notifyStartedWakingUp");
        this.mHandler.sendEmptyMessage(14);
    }

    private void notifyScreenOn(IKeyguardDrawnCallback iKeyguardDrawnCallback) {
        Log.d(TAG, "notifyScreenOn");
        this.mHandler.sendMessage(this.mHandler.obtainMessage(6, iKeyguardDrawnCallback));
    }

    private void notifyScreenTurnedOn() {
        Log.d(TAG, "notifyScreenTurnedOn");
        this.mHandler.sendMessage(this.mHandler.obtainMessage(15));
    }

    private void notifyScreenTurnedOff() {
        Log.d(TAG, "notifyScreenTurnedOff");
        this.mHandler.sendMessage(this.mHandler.obtainMessage(16));
    }

    private void showLocked(Bundle bundle) {
        Trace.traceBegin(8L, "KeyguardViewMediator#showLocked aqcuiring mShowKeyguardWakeLock");
        Log.d(TAG, "showLocked");
        this.mShowKeyguardWakeLock.acquire();
        if (!this.mHandler.hasMessages(1)) {
            this.mHandler.sendMessageAtFrontOfQueue(this.mHandler.obtainMessage(1, bundle));
        }
        Trace.traceEnd(8L);
    }

    private void hideLocked() {
        Trace.traceBegin(8L, "KeyguardViewMediator#hideLocked");
        Log.d(TAG, "hideLocked");
        if (Looper.myLooper() == Looper.getMainLooper()) {
            handleHide();
        } else {
            Handler handler = this.mHandler;
            handler.sendMessageAtFrontOfQueue(handler.obtainMessage(2));
        }
        Trace.traceEnd(8L);
    }

    public boolean isSecure() {
        return isSecure(KeyguardUpdateMonitor.getCurrentUser());
    }

    public boolean isSecure(int i) {
        return this.mLockPatternUtils.isSecure(i) || KeyguardUpdateMonitor.getInstance(this.mContext).isSimPinSecure();
    }

    public void setSwitchingUser(boolean z) {
        KeyguardUpdateMonitor.getInstance(this.mContext).setSwitchingUser(z);
    }

    public void setCurrentUser(int i) {
        KeyguardUpdateMonitor.setCurrentUser(i);
        synchronized (this) {
            notifyTrustedChangedLocked(this.mUpdateMonitor.getUserHasTrust(i));
        }
    }

    public void keyguardDone() {
        Trace.traceBegin(8L, "KeyguardViewMediator#keyguardDone");
        Log.d(TAG, "keyguardDone()");
        userActivity();
        EventLog.writeEvent(70000, 2);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            handleKeyguardDone();
        } else {
            Handler handler = this.mHandler;
            handler.sendMessageAtFrontOfQueue(handler.obtainMessage(7));
        }
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void tryKeyguardDone() {
        if (!this.mKeyguardDonePending && this.mHideAnimationRun && !this.mHideAnimationRunning) {
            handleKeyguardDone();
        } else {
            if (this.mHideAnimationRun) {
                return;
            }
            this.mHideAnimationRun = true;
            this.mHideAnimationRunning = true;
            this.mStatusBarKeyguardViewManager.startPreHideAnimation(this.mHideAnimationFinishedRunnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleKeyguardDone() {
        Trace.traceBegin(8L, "handleKeyguardDone");
        final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$mFsUTJO27ferqTk7kQw3sOLv8yU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleKeyguardDone$3$KeyguardViewMediator(currentUser);
            }
        });
        Log.d(TAG, "handleKeyguardDone");
        synchronized (this) {
            resetKeyguardDonePendingLocked();
        }
        this.mUpdateMonitor.getKeyguardUpdateMonitorExt().onKeyguardDone();
        if (this.mGoingToSleep) {
            Log.i(TAG, "Device is going to sleep, aborting keyguardDone");
            updateActivityLockScreenState(this.mShowing, this.mAodShowing);
            this.mUpdateMonitor.clearBiometricRecognized();
            return;
        }
        IKeyguardExitCallback iKeyguardExitCallback = this.mExitSecureCallback;
        if (iKeyguardExitCallback != null) {
            try {
                iKeyguardExitCallback.onKeyguardExitResult(true);
            } catch (RemoteException e) {
                Slog.w(TAG, "Failed to call onKeyguardExitResult()", e);
            }
            this.mExitSecureCallback = null;
            this.mExternallyEnabled = true;
            KeyguardFaceUnlockHelper.getInstance(this.mContext).setKeyguardEnabled(this.mExternallyEnabled);
            this.mNeedToReshowWhenReenabled = false;
            updateInputRestricted();
        }
        handleHide();
        LauncherMessenger.getInstance(this.mContext).sendMessage(2, false);
        Trace.traceEnd(8L);
    }

    public /* synthetic */ void lambda$handleKeyguardDone$3$KeyguardViewMediator(int i) {
        if (this.mLockPatternUtils.isSecure(i)) {
            this.mLockPatternUtils.getDevicePolicyManager().reportKeyguardDismissed(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendUserPresentBroadcast() {
        synchronized (this) {
            if (this.mBootCompleted) {
                final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
                final UserHandle userHandle = new UserHandle(currentUser);
                final UserManager userManager = (UserManager) this.mContext.getSystemService("user");
                this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$46NCjKcw7zemUffIguiaIbd5NnM
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$sendUserPresentBroadcast$4$KeyguardViewMediator(userManager, userHandle, currentUser);
                    }
                });
            } else {
                this.mBootSendUserPresent = true;
            }
        }
    }

    public /* synthetic */ void lambda$sendUserPresentBroadcast$4$KeyguardViewMediator(UserManager userManager, UserHandle userHandle, int i) {
        for (int i2 : userManager.getProfileIdsWithDisabled(userHandle.getIdentifier())) {
            this.mContext.sendBroadcastAsUser(USER_PRESENT_INTENT, UserHandle.of(i2));
        }
        getLockPatternUtils().userPresent(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleKeyguardDoneDrawing() {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleKeyguardDoneDrawing");
        synchronized (this) {
            if (this.mWaitingUntilKeyguardVisible) {
                Log.d(TAG, "handleKeyguardDoneDrawing: notifying mWaitingUntilKeyguardVisible");
                this.mWaitingUntilKeyguardVisible = false;
                notifyAll();
                this.mHandler.removeMessages(8);
            }
        }
        Trace.traceEnd(8L);
    }

    private void playSounds(boolean z) {
        playSound(z ? this.mLockSoundId : this.mUnlockSoundId);
    }

    private void playSound(final int i) {
        if (i != 0 && Settings.System.getIntForUser(this.mContext.getContentResolver(), "lockscreen_sounds_enabled", 1, -2) == 1) {
            this.mLockSounds.stop(this.mLockSoundStreamId);
            if (this.mAudioManager == null) {
                this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
                AudioManager audioManager = this.mAudioManager;
                if (audioManager == null) {
                    return;
                } else {
                    this.mUiSoundsStreamType = audioManager.getUiSoundsStreamType();
                }
            }
            this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$MwbBHbLGyKB-5Z0qAnOegZyyz6A
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$playSound$5$KeyguardViewMediator(i);
                }
            });
        }
    }

    public /* synthetic */ void lambda$playSound$5$KeyguardViewMediator(int i) {
        if (this.mAudioManager.isStreamMute(this.mUiSoundsStreamType)) {
            return;
        }
        SoundPool soundPool = this.mLockSounds;
        float f = this.mLockSoundVolume;
        int iPlay = soundPool.play(i, f, f, 1, 0, 1.0f);
        synchronized (this) {
            this.mLockSoundStreamId = iPlay;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playTrustedSound() {
        playSound(this.mTrustedSoundId);
    }

    private void updateActivityLockScreenState(final boolean z, final boolean z2) {
        KgdLogUtil.normal(TAG, "updateActivityLockScreenState(), lockscreen shown = " + this.mShowing + ", aodShowing = " + z2);
        Runnable runnable = new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$ML-p8gU1SEO3lIAOfL0LA4tKG2Y
            @Override // java.lang.Runnable
            public final void run() {
                KeyguardViewMediator.lambda$updateActivityLockScreenState$6(z, z2);
            }
        };
        Handler handler = this.mShowingStateIPCHandler;
        if (handler != null) {
            handler.post(runnable);
        } else {
            this.mUiOffloadThread.submit(runnable);
        }
    }

    static /* synthetic */ void lambda$updateActivityLockScreenState$6(boolean z, boolean z2) {
        try {
            KgdLogUtil.normal(TAG, "setLockScreenShown");
            ActivityTaskManager.getService().setLockScreenShown(z, z2);
        } catch (RemoteException unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShow(Bundle bundle) {
        Trace.traceBegin(8L, "handleShow");
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        if (this.mLockPatternUtils.isSecure(currentUser)) {
            this.mLockPatternUtils.getDevicePolicyManager().reportKeyguardSecured(currentUser);
        }
        synchronized (this) {
            if (!this.mSystemReady) {
                Log.d(TAG, "ignoring handleShow because system is not ready.");
                return;
            }
            Log.d(TAG, "handleShow");
            boolean zIsTouchDownNow = KeyguardFeatureOption.isSupportOnScreenFingerprint() ? this.mOSFingerprintControl.isTouchDownNow() : this.mUpdateMonitor.isFingerTouchDownNow();
            if (!this.mUpdateMonitor.isFaceDetectionRunning() && !zIsTouchDownNow && !this.mUpdateMonitor.isFingerprintAuthSucceed()) {
                this.mFakeAppLayer.setFakeAppLayerVisibility(false, 0);
                KeyguardUtils.setStatusBarShow(true);
            }
            setShowingLocked(true, this.mAodShowing);
            this.mStatusBarKeyguardViewManager.show(bundle);
            this.mHiding = false;
            this.mWakeAndUnlocking = false;
            this.mOSFingerprintControl.setHasHideIconByQs(false);
            resetKeyguardDonePendingLocked();
            this.mHideAnimationRun = false;
            adjustStatusBarLocked();
            userActivity();
            this.mUpdateMonitor.setKeyguardGoingAway(false);
            this.mShowKeyguardWakeLock.release();
            this.mKeyguardDisplayManager.show();
            Trace.traceEnd(8L);
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.keyguard.KeyguardViewMediator$7, reason: invalid class name */
    class AnonymousClass7 implements Runnable {
        AnonymousClass7() {
        }

        @Override // java.lang.Runnable
        public void run() {
            Trace.traceBegin(8L, "KeyGuardGoingAwayRunnable.run");
            Log.d(KeyguardViewMediator.TAG, "keyguardGoingAway");
            KeyguardViewMediator.this.mStatusBarKeyguardViewManager.keyguardGoingAway();
            boolean zIsFaceAuthStayOnKeyguard = KeyguardFaceUnlockHelper.getInstance(KeyguardViewMediator.this.mContext).isFaceAuthStayOnKeyguard();
            final int i = (KeyguardViewMediator.this.mStatusBarKeyguardViewManager.shouldDisableWindowAnimationsForUnlock() || (KeyguardViewMediator.this.mWakeAndUnlocking && !KeyguardViewMediator.this.mPulsing) || (KeyguardViewMediator.this.mUpdateMonitor.isBiometricAuthenticationSucceeded() && !zIsFaceAuthStayOnKeyguard)) ? 2 : 0;
            if (KeyguardViewMediator.this.mStatusBarKeyguardViewManager.isGoingToNotificationShade() || (KeyguardViewMediator.this.mWakeAndUnlocking && KeyguardViewMediator.this.mPulsing)) {
                i |= 1;
            }
            if (KeyguardViewMediator.this.mStatusBarKeyguardViewManager.isUnlockWithWallpaper()) {
                i |= 4;
            }
            if (KeyguardViewMediator.this.mUpdateMonitor.isFaceAuthSucceed() && zIsFaceAuthStayOnKeyguard) {
                LauncherMessenger.getInstance(KeyguardViewMediator.this.mContext).sendMessage(1, false);
            }
            if (SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
                i |= 2;
            }
            KeyguardViewMediator.this.mUpdateMonitor.setKeyguardGoingAway(true);
            KeyguardViewMediator.this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$7$KooXr448I10DQHquWhJeRDn4i_w
                @Override // java.lang.Runnable
                public final void run() {
                    KeyguardViewMediator.AnonymousClass7.lambda$run$0(i);
                }
            });
            Trace.traceEnd(8L);
        }

        static /* synthetic */ void lambda$run$0(int i) {
            try {
                ActivityTaskManager.getService().keyguardGoingAway(i);
            } catch (RemoteException e) {
                Log.e(KeyguardViewMediator.TAG, "Error while calling WindowManager", e);
            }
        }
    }

    public /* synthetic */ void lambda$new$7$KeyguardViewMediator() {
        this.mHideAnimationRunning = false;
        tryKeyguardDone();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHide() {
        Trace.traceBegin(8L, "handleHide");
        if (this.mAodShowing) {
            ((PowerManager) this.mContext.getSystemService(PowerManager.class)).wakeUp(SystemClock.uptimeMillis(), 4, "com.android.systemui:BOUNCER_DOZING");
        }
        synchronized (this) {
            Log.d(TAG, "handleHide");
            if (mustNotUnlockCurrentUser()) {
                Log.d(TAG, "Split system user, quit unlocking.");
                return;
            }
            boolean z = true;
            this.mHiding = true;
            if (!KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard() || !this.mUpdateMonitor.isFaceAuthSucceed()) {
                z = false;
            }
            if (this.mShowing && !this.mOccluded && (!this.mUpdateMonitor.isBiometricAuthenticationSucceeded() || (!this.mUpdateMonitor.isFingerprintAuthSucceed() && z))) {
                this.mKeyguardGoingAwayRunnable.run();
            } else {
                handleStartKeyguardExitAnimation(SystemClock.uptimeMillis() + this.mHideAnimation.getStartOffset(), this.mHideAnimation.getDuration());
            }
            this.mFakeAppLayer.setScreenshot(null);
            Trace.traceEnd(8L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartKeyguardExitAnimation(long j, long j2) {
        if (this.mShowing) {
            if (this.mFakeAppLayer.unlockWithoutTransition()) {
                j2 = 0;
            }
            Trace.traceBegin(8L, "handleStartKeyguardExitAnimation");
            Log.d(TAG, "handleStartKeyguardExitAnimation startTime=" + j + " fadeoutDuration=" + j2);
            synchronized (this) {
                if (!this.mHiding) {
                    setShowingLocked(this.mShowing, this.mAodShowing, true);
                    return;
                }
                this.mHiding = false;
                if (this.mFirstUnlock) {
                    this.mFirstUnlock = false;
                    KeyguardUtils.setStatusBarShow(false);
                }
                if (this.mWakeAndUnlocking && this.mDrawnCallback != null) {
                    this.mStatusBarKeyguardViewManager.getViewRootImpl().setReportNextDraw();
                    notifyDrawn(this.mDrawnCallback);
                    this.mDrawnCallback = null;
                }
                if (TelephonyManager.EXTRA_STATE_IDLE.equals(this.mPhoneState) && !this.mHasPlayUnLockSound) {
                    playSounds(false);
                    this.mHasPlayUnLockSound = true;
                }
                this.mWakeAndUnlocking = false;
                setShowingLocked(false, this.mAodShowing);
                this.mDismissCallbackRegistry.notifyDismissSucceeded();
                this.mStatusBarKeyguardViewManager.hide(j, j2);
                resetKeyguardDonePendingLocked();
                this.mHideAnimationRun = false;
                adjustStatusBarLocked();
                sendUserPresentBroadcast();
                KeyguardCrashHandler.getInstance().clear(this.mContext);
                if (KeyguardCustomizeManager.getInstance().isCustomVersion()) {
                    KeyguardCustomizeManager.getInstance().checkPasswordChangePolicy(KeyguardFeatureOption.isSupportFingerprintUnlock());
                }
                if (ColorOSFeatureOption.isColorOSStyle() && SimStateHelper.getInstance(this.mContext).isSimPinSecure()) {
                    KgdLogUtil.normal(TAG, "handleStartKeyguardExitAnimation(), sim secure, lock keyguard later.");
                    doKeyguardLaterLocked(2000L);
                }
                FingerprintStateHelper.getInstance(this.mContext).setLockLater(false);
                Trace.traceEnd(8L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void adjustStatusBarLocked() {
        adjustStatusBarLocked(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void adjustStatusBarLocked(boolean z) {
        if (this.mStatusBarManager == null) {
            this.mStatusBarManager = (StatusBarManager) this.mContext.getSystemService(SmallApp.SHOW_ICON);
        }
        if (this.mStatusBarManager == null) {
            Log.w(TAG, "Could not get status bar manager");
            return;
        }
        int i = (z || isShowingAndNotOccluded()) ? 18874368 : 0;
        Log.d(TAG, "adjustStatusBarLocked: mShowing=" + this.mShowing + " mOccluded=" + this.mOccluded + " isSecure=" + isSecure() + " force=" + z + " --> flags=0x" + Integer.toHexString(i));
        this.mStatusBarManager.disable(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleReset() {
        synchronized (this) {
            Log.d(TAG, "handleReset");
            this.mStatusBarKeyguardViewManager.reset(true);
            this.mStatusBarKeyguardViewManager.updateKeyguardStatusViewVisibility();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVerifyUnlock() {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleVerifyUnlock");
        synchronized (this) {
            Log.d(TAG, "handleVerifyUnlock");
            setShowingLocked(true, this.mAodShowing);
            this.mStatusBarKeyguardViewManager.dismissAndCollapse();
        }
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyStartedGoingToSleep() {
        synchronized (this) {
            Log.d(TAG, "handleNotifyStartedGoingToSleep");
            this.mStatusBarKeyguardViewManager.onStartedGoingToSleep();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyFinishedGoingToSleep() {
        synchronized (this) {
            Log.d(TAG, "handleNotifyFinishedGoingToSleep");
            this.mStatusBarKeyguardViewManager.onFinishedGoingToSleep();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyStartedWakingUp() {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleMotifyStartedWakingUp");
        synchronized (this) {
            Log.d(TAG, "handleNotifyWakingUp");
            this.mStatusBarKeyguardViewManager.onStartedWakingUp();
        }
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyScreenTurningOn(IKeyguardDrawnCallback iKeyguardDrawnCallback) {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleNotifyScreenTurningOn");
        synchronized (this) {
            Log.d(TAG, "handleNotifyScreenTurningOn");
            this.mStatusBarKeyguardViewManager.onScreenTurningOn();
            if (iKeyguardDrawnCallback != null) {
                if (this.mWakeAndUnlocking) {
                    this.mDrawnCallback = iKeyguardDrawnCallback;
                } else {
                    notifyDrawn(iKeyguardDrawnCallback);
                }
            }
        }
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyScreenTurnedOn() {
        Trace.traceBegin(8L, "KeyguardViewMediator#handleNotifyScreenTurnedOn");
        if (!KeyguardUtils.getKeyguardUtils(this.mContext).isClosedSuperFirewall()) {
            this.mKeyguardDisplayManager.hide();
        }
        if (LatencyTracker.isEnabled(this.mContext)) {
            LatencyTracker.getInstance(this.mContext).onActionEnd(5);
        }
        synchronized (this) {
            Log.d(TAG, "handleNotifyScreenTurnedOn");
            this.mStatusBarKeyguardViewManager.onScreenTurnedOn();
        }
        KeyguardCustomizeManager.getInstance().onScreenTuringOnOrOff(true);
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyScreenTurnedOff() {
        synchronized (this) {
            Log.d(TAG, "handleNotifyScreenTurnedOff");
            if (this.mShowing) {
                this.mKeyguardDisplayManager.show();
            }
            this.mDrawnCallback = null;
        }
        KeyguardCustomizeManager.getInstance().onScreenTuringOnOrOff(false);
    }

    private void notifyDrawn(IKeyguardDrawnCallback iKeyguardDrawnCallback) {
        Trace.traceBegin(8L, "KeyguardViewMediator#notifyDrawn");
        try {
            Log.d(TAG, "notifyDrawn");
            iKeyguardDrawnCallback.onDrawn();
        } catch (RemoteException e) {
            Slog.w(TAG, "Exception calling onDrawn():", e);
        }
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetKeyguardDonePendingLocked() {
        this.mKeyguardDonePending = false;
        this.mHandler.removeMessages(13);
    }

    @Override // com.android.systemui.SystemUI
    public void onBootCompleted() {
        this.mUpdateMonitor.dispatchBootCompleted();
        synchronized (this) {
            this.mBootCompleted = true;
            if (this.mBootSendUserPresent) {
                sendUserPresentBroadcast();
            }
        }
    }

    public void onWakeAndUnlocking() {
        Trace.traceBegin(8L, "KeyguardViewMediator#onWakeAndUnlocking");
        this.mWakeAndUnlocking = true;
        keyguardDone();
        Trace.traceEnd(8L);
    }

    public StatusBarKeyguardViewManager registerStatusBar(StatusBar statusBar, ViewGroup viewGroup, NotificationPanelView notificationPanelView, BiometricUnlockController biometricUnlockController, ViewGroup viewGroup2) {
        this.mStatusBarKeyguardViewManager.registerStatusBar(statusBar, viewGroup, notificationPanelView, biometricUnlockController, this.mDismissCallbackRegistry, viewGroup2);
        return this.mStatusBarKeyguardViewManager;
    }

    public void startKeyguardExitAnimation(long j, long j2) {
        Trace.traceBegin(8L, "KeyguardViewMediator#startKeyguardExitAnimation");
        if (Looper.myLooper() == Looper.getMainLooper()) {
            handleStartKeyguardExitAnimation(j, j2);
            FalsingManagerFactory.getInstance(this.mContext).onSucccessfulUnlock();
        } else {
            Handler handler = this.mHandler;
            handler.sendMessageAtFrontOfQueue(handler.obtainMessage(12, new StartKeyguardExitAnimParams(j, j2)));
        }
        Trace.traceEnd(8L);
    }

    public ViewMediatorCallback getViewMediatorCallback() {
        return this.mViewMediatorCallback;
    }

    public LockPatternUtils getLockPatternUtils() {
        return this.mLockPatternUtils;
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print("  mSystemReady: ");
        printWriter.println(this.mSystemReady);
        printWriter.print("  mBootCompleted: ");
        printWriter.println(this.mBootCompleted);
        printWriter.print("  mBootSendUserPresent: ");
        printWriter.println(this.mBootSendUserPresent);
        printWriter.print("  mExternallyEnabled: ");
        printWriter.println(this.mExternallyEnabled);
        printWriter.print("  mShuttingDown: ");
        printWriter.println(this.mShuttingDown);
        printWriter.print("  mNeedToReshowWhenReenabled: ");
        printWriter.println(this.mNeedToReshowWhenReenabled);
        printWriter.print("  mShowing: ");
        printWriter.println(this.mShowing);
        printWriter.print("  mInputRestricted: ");
        printWriter.println(this.mInputRestricted);
        printWriter.print("  mOccluded: ");
        printWriter.println(this.mOccluded);
        printWriter.print("  mDelayedShowingSequence: ");
        printWriter.println(this.mDelayedShowingSequence);
        printWriter.print("  mExitSecureCallback: ");
        printWriter.println(this.mExitSecureCallback);
        printWriter.print("  mDeviceInteractive: ");
        printWriter.println(this.mDeviceInteractive);
        printWriter.print("  mGoingToSleep: ");
        printWriter.println(this.mGoingToSleep);
        printWriter.print("  mHiding: ");
        printWriter.println(this.mHiding);
        printWriter.print("  mWaitingUntilKeyguardVisible: ");
        printWriter.println(this.mWaitingUntilKeyguardVisible);
        printWriter.print("  mKeyguardDonePending: ");
        printWriter.println(this.mKeyguardDonePending);
        printWriter.print("  mHideAnimationRun: ");
        printWriter.println(this.mHideAnimationRun);
        printWriter.print("  mPendingReset: ");
        printWriter.println(this.mPendingReset);
        printWriter.print("  mPendingLock: ");
        printWriter.println(this.mPendingLock);
        printWriter.print("  mWakeAndUnlocking: ");
        printWriter.println(this.mWakeAndUnlocking);
        printWriter.print("  mDrawnCallback: ");
        printWriter.println(this.mDrawnCallback);
    }

    public void setAodShowing(boolean z) {
        setShowingLocked(this.mShowing, z);
    }

    public void setPulsing(boolean z) {
        this.mPulsing = z;
    }

    private static class StartKeyguardExitAnimParams {
        long fadeoutDuration;
        long startTime;

        private StartKeyguardExitAnimParams(long j, long j2) {
            this.startTime = j;
            this.fadeoutDuration = j2;
        }
    }

    private void setShowingLocked(boolean z, boolean z2) throws Throwable {
        setShowingLocked(z, z2, false);
    }

    private void setShowingLocked(boolean z, boolean z2, boolean z3) throws Throwable {
        KgdLogUtil.normal(TAG, "setShowingLocked, showing=" + z + ",aodShowing=" + z2 + ",forceCallbacks=" + z3);
        boolean z4 = (z == this.mShowing && z2 == this.mAodShowing && !z3) ? false : true;
        if (z4) {
            this.mShowing = z;
            this.mAodShowing = z2;
            this.mUpdateMonitor.setKeyguardShowing(z);
            if (z4) {
                notifyDefaultDisplayCallbacks(z);
            }
            updateActivityLockScreenState(z, z2);
            if (z && z2) {
                this.mOSFingerprintControl.enableAODShowMech();
            }
            if (ColorOSFeatureOption.isColorOSStyle() && KeyguardFeatureOption.isSupportOnScreenFingerprint() && BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable() && !this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser()) && !OnScreenFingerprintControl.sServiceRequest) {
                OnScreenFingerprintControl.highlightControl(this.mContext, z);
            }
            if (!ColorOSFeatureOption.isColorOSStyle() || z) {
                return;
            }
            this.mUpdateMonitor.stopListeningForFaceUnlock(true);
            KeyguardFaceUnlockHelper.getInstance(this.mContext).stopFillLightControl();
            this.mUpdateMonitor.clearBiometricRecognized();
        }
    }

    private void notifyDefaultDisplayCallbacks(boolean z) {
        for (int size = this.mKeyguardStateCallbacks.size() - 1; size >= 0; size--) {
            IKeyguardStateCallback iKeyguardStateCallback = this.mKeyguardStateCallbacks.get(size);
            try {
                iKeyguardStateCallback.onShowingStateChanged(z);
            } catch (RemoteException e) {
                Slog.w(TAG, "Failed to call onShowingStateChanged", e);
                if (e instanceof DeadObjectException) {
                    this.mKeyguardStateCallbacks.remove(iKeyguardStateCallback);
                }
            }
        }
        updateInputRestrictedLocked();
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.keyguard.-$$Lambda$KeyguardViewMediator$AmklPAU2EmUJK7eghON3boP9IPM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyDefaultDisplayCallbacks$8$KeyguardViewMediator();
            }
        });
    }

    public /* synthetic */ void lambda$notifyDefaultDisplayCallbacks$8$KeyguardViewMediator() {
        this.mTrustManager.reportKeyguardShowingChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyTrustedChangedLocked(boolean z) {
        for (int size = this.mKeyguardStateCallbacks.size() - 1; size >= 0; size--) {
            try {
                this.mKeyguardStateCallbacks.get(size).onTrustedChanged(z);
            } catch (RemoteException e) {
                Slog.w(TAG, "Failed to call notifyTrustedChangedLocked", e);
                if (e instanceof DeadObjectException) {
                    this.mKeyguardStateCallbacks.remove(size);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyHasLockscreenWallpaperChanged(boolean z) {
        for (int size = this.mKeyguardStateCallbacks.size() - 1; size >= 0; size--) {
            try {
                this.mKeyguardStateCallbacks.get(size).onHasLockscreenWallpaperChanged(z);
            } catch (RemoteException e) {
                Slog.w(TAG, "Failed to call onHasLockscreenWallpaperChanged", e);
                if (e instanceof DeadObjectException) {
                    this.mKeyguardStateCallbacks.remove(size);
                }
            }
        }
    }

    public void addStateMonitorCallback(IKeyguardStateCallback iKeyguardStateCallback) {
        synchronized (this) {
            this.mKeyguardStateCallbacks.add(iKeyguardStateCallback);
            try {
                iKeyguardStateCallback.onSimSecureStateChanged(this.mUpdateMonitor.isSimPinSecure());
                iKeyguardStateCallback.onShowingStateChanged(this.mShowing);
                iKeyguardStateCallback.onInputRestrictedStateChanged(this.mInputRestricted);
                iKeyguardStateCallback.onTrustedChanged(this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser()));
                iKeyguardStateCallback.onHasLockscreenWallpaperChanged(this.mUpdateMonitor.hasLockscreenWallpaper());
            } catch (RemoteException e) {
                Slog.w(TAG, "Failed to call to IKeyguardStateCallback", e);
            }
        }
    }

    private static class DismissMessage {
        private final IKeyguardDismissCallback mCallback;
        private final CharSequence mMessage;

        DismissMessage(IKeyguardDismissCallback iKeyguardDismissCallback, CharSequence charSequence) {
            this.mCallback = iKeyguardDismissCallback;
            this.mMessage = charSequence;
        }

        public IKeyguardDismissCallback getCallback() {
            return this.mCallback;
        }

        public CharSequence getMessage() {
            return this.mMessage;
        }
    }

    public void requestKeyguard(String str) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        if (REQUEST_COMMAND_ALARM_EXIT_ON_KGD.equals(str)) {
            this.mUpdateMonitor.getKeyguardUpdateMonitorExt().setAlarmExitOnKgdValue(true);
            return;
        }
        if (REQUEST_COMMAND_UNLOCK_OR_SHOW_SECURITY.equals(str)) {
            dismiss(null, null);
            return;
        }
        if ("FocusedAppChanged".equals(str)) {
            this.mFakeAppLayer.setScreenshot(null);
            return;
        }
        int i = 0;
        if ("HideFakeAppLayer".equals(str)) {
            this.mFakeAppLayer.composeFakeAppLayer(false);
            return;
        }
        if (REQUEST_COMMAND_SYSTEM_POWER_ON.equals(str) || REQUEST_COMMAND_WAKE_UP_DUE_TO_LIFT_HAND.equals(str) || REQUEST_COMMAND_DOUBLE_TAP_SCREEN.equals(str)) {
            KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setWakeupReason(str);
            if (KeyguardFeatureOption.isSupportMotorHardWare() && (REQUEST_COMMAND_DOUBLE_TAP_SCREEN.equals(str) || REQUEST_COMMAND_WAKE_UP_DUE_TO_LIFT_HAND.equals(str))) {
                return;
            }
            KeyguardFaceUnlockHelper keyguardFaceUnlockHelper = KeyguardFaceUnlockHelper.getInstance(this.mContext);
            if (str.equals(REQUEST_COMMAND_SYSTEM_POWER_ON)) {
                keyguardFaceUnlockHelper.setPowerOn(true);
            }
            byte b = -1;
            int iHashCode = str.hashCode();
            if (iHashCode != -504272431) {
                if (iHashCode == -219746172 && str.equals(REQUEST_COMMAND_DOUBLE_TAP_SCREEN)) {
                    b = 0;
                }
            } else if (str.equals(REQUEST_COMMAND_WAKE_UP_DUE_TO_LIFT_HAND)) {
                b = 1;
            }
            if (b == 0) {
                i = 5;
            } else if (b == 1) {
                i = 6;
            }
            if (!keyguardFaceUnlockHelper.isFaceUnlockByScreenOn() || this.mIsLaterLocked) {
                return;
            }
            KgdLogUtil.normal(TAG, "requestKeyguard, startListeningForFace");
            this.mUpdateMonitor.startListeningForFaceUnlock(i);
            return;
        }
        if (REQUEST_COMMAND_CANCEL_WHILE_SCREEN_OFF.equals(str)) {
            KeyguardFaceUnlockHelper.getInstance(this.mContext).setPowerOff(true);
            this.mUpdateMonitor.stopListeningForFaceUnlock(true);
        } else if (REQUEST_COMMAND_ON_SYSTEM_REBOOTED.equals(str)) {
            this.mUpdateMonitor.getKeyguardUpdateMonitorExt().onSystemRebooted();
        }
    }

    public void onFinishedWakingUp() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            Log.d(TAG, "onFinishedWakingUp()");
            this.mUpdateMonitor.dispatchFinishedWakingUp();
        }
    }
}
