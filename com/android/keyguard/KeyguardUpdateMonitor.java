package com.android.keyguard;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.Instrumentation;
import android.app.PendingIntent;
import android.app.UserSwitchObserver;
import android.app.admin.DevicePolicyManager;
import android.app.trust.TrustManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.IPackageManager;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricSourceType;
import android.hardware.biometrics.CryptoObject;
import android.hardware.face.FaceManager;
import android.hardware.fingerprint.Fingerprint;
import android.hardware.fingerprint.FingerprintManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IRemoteCallback;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.Trace;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.service.dreams.IDreamManager;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseBooleanArray;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.util.Preconditions;
import com.android.internal.widget.LockPatternUtils;
import com.android.settingslib.WirelessUtils;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.TaskStackChangeListener;
import com.android.systemui.statusbar.StatusBarState;
import com.android.systemui.statusbar.phone.BiometricUnlockController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.color.compat.hardware.face.FaceManagerNative;
import com.color.compat.hardware.fingerprint.FingerprintManagerNative;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.LockTaskModeObserver;
import com.coloros.systemui.keyguard.KeyguardUpdateMonitorExt;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockStatistic;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.helper.BiometricSwitchHelper;
import com.coloros.systemui.keyguard.helper.FingerprintStateHelper;
import com.coloros.systemui.keyguard.helper.KeyguardTipsController;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFpStatistic;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class KeyguardUpdateMonitor implements TrustManager.TrustListener {
    private static final String ACTION_FACE_UNLOCK_STARTED = "com.android.facelock.FACE_UNLOCK_STARTED";
    private static final String ACTION_FACE_UNLOCK_STOPPED = "com.android.facelock.FACE_UNLOCK_STOPPED";
    private static final int BIOMETRIC_CONTINUE_DELAY_MS = 500;
    private static final int BIOMETRIC_STATE_CANCELLING = 2;
    private static final int BIOMETRIC_STATE_CANCELLING_RESTARTING = 3;
    private static final int BIOMETRIC_STATE_RUNNING = 1;
    private static final int BIOMETRIC_STATE_STOPPED = 0;
    public static final int CHECK_FP_AUTH_MODE = 3;
    public static final int CHECK_FP_DO_NOTHING = 0;
    public static final int CHECK_FP_INVALIDATE = -1;
    public static final int CHECK_FP_STOP_ALL_MODE = 1;
    public static final int CHECK_FP_TOUCH_MODE = 2;
    public static final boolean CORE_APPS_ONLY;
    private static final boolean DEBUG = true;
    private static final boolean DEBUG_SIM_STATES = true;
    private static final int DEFAULT_CHARGING_VOLTAGE_MICRO_VOLT = 5000000;
    private static final int FACE_CAMERA_OCCUPIED_RETRY_MAX = 1;
    private static final int FACE_CAMERA_OCCUPIED_TIMEOUT = 50;
    private static final ComponentName FALLBACK_HOME_COMPONENT = new ComponentName("com.android.settings", "com.android.settings.FallbackHome");
    private static final int HW_UNAVAILABLE_RETRY_MAX = 3;
    private static final int HW_UNAVAILABLE_TIMEOUT = 3000;
    private static final int IGNORE_SHOWING_ARG = 1;
    private static final String IS_FROM_SELL_MODE = "isSellMode";
    private static final int LOW_BATTERY_THRESHOLD = 20;
    private static final int MSG_AIRPLANE_MODE_CHANGED = 329;
    private static final int MSG_ASSISTANT_STACK_CHANGED = 335;
    private static final int MSG_BATTERY_UPDATE = 302;
    private static final int MSG_BIOMETRIC_AUTHENTICATION_CONTINUE = 336;
    private static final int MSG_BOOT_COMPLETED = 313;
    private static final int MSG_COLOR_OS_THEME_CHANGED = 341;
    private static final int MSG_DEVICE_POLICY_MANAGER_STATE_CHANGED = 337;
    private static final int MSG_DEVICE_PROVISIONED = 308;
    private static final int MSG_DPM_STATE_CHANGED = 309;
    private static final int MSG_DREAMING_STATE_CHANGED = 333;
    private static final int MSG_FACE_UNLOCK_STATE_CHANGED = 327;
    private static final int MSG_FINISHED_GOING_TO_SLEEP = 320;
    private static final int MSG_FINISHED_WAKING_UP = 340;
    private static final int MSG_KEYGUARD_BOUNCER_CHANGED = 322;
    private static final int MSG_KEYGUARD_RESET = 312;
    private static final int MSG_PHONE_STATE_CHANGED = 306;
    private static final int MSG_REPORT_EMERGENCY_CALL_ACTION = 318;
    private static final int MSG_RINGER_MODE_CHANGED = 305;
    private static final int MSG_SCREEN_TURNED_OFF = 332;
    private static final int MSG_SCREEN_TURNED_ON = 331;
    private static final int MSG_SERVICE_STATE_CHANGE = 330;
    private static final int MSG_SIM_STATE_CHANGE = 304;
    private static final int MSG_SIM_SUBSCRIPTION_INFO_CHANGED = 328;
    private static final int MSG_STARTED_GOING_TO_SLEEP = 321;
    private static final int MSG_STARTED_WAKING_UP = 319;
    private static final int MSG_START_FACE_AUTH_STATE = 500;
    private static final int MSG_START_FINGERPRINT_AUTH_STATE = 401;
    private static final int MSG_STOP_FACE_AUTH_STATE = 501;
    private static final int MSG_STOP_FINGERPRINT_LISTEN_STATE = 402;
    private static final int MSG_TELEPHONY_CAPABLE = 338;
    private static final int MSG_TIMEZONE_UPDATE = 339;
    private static final int MSG_TIME_UPDATE = 301;
    private static final int MSG_UPDATE_FINGERPRINT_LISTEN_STATE = 400;
    private static final int MSG_USER_INFO_CHANGED = 317;
    private static final int MSG_USER_SWITCHING = 310;
    private static final int MSG_USER_SWITCH_COMPLETE = 314;
    private static final int MSG_USER_UNLOCKED = 334;
    private static final String OPPO_ACTION_FINGERPRINT_RESET_PWD_SUCCESS = "oppo.intent.action.SET_UNLOCK_PASSWORD";
    private static final String OPPO_CAMERA_PACKAGE_NAME = "com.oppo.camera";
    private static final String TAG = "KeyguardUpdateMonitor";
    private static int sCurrentUser;
    private static boolean sDisableHandlerCheckForTesting;
    private static KeyguardUpdateMonitor sInstance;
    private boolean mAffordanceSwiping;
    private boolean mAssistantVisible;
    private boolean mAuthInterruptActive;
    private BatteryStatus mBatteryStatus;
    private Handler mBiometricCallbackHandler;
    private BiometricManager mBiometricManager;
    private BiometricUnlockController mBiometricUnlockController;
    private boolean mBootCompleted;
    private boolean mBouncer;
    private boolean mBouncerShowImmediately;
    private final Context mContext;
    private boolean mDeviceInteractive;
    private final DevicePolicyManager mDevicePolicyManager;
    private ContentObserver mDeviceProvisionedObserver;
    private final IDreamManager mDreamManager;
    private boolean mExeDismiss;
    private CancellationSignal mFaceCancelSignal;
    private Handler mFaceHandler;
    private FaceManager mFaceManager;
    private HandlerThread mFaceWorkThread;
    private boolean mFingerTouchDown;
    private CancellationSignal mFingerprintCancelSignal;
    private Handler mFingerprintHandler;
    private HandlerThread mFingerprintWorkThread;
    private Class mFpInputCallback;
    private Object mFpInputCallbackObject;
    private CancellationSignal mFpThouchCancelSignal;
    private FingerprintManager mFpm;
    private boolean mGoingToSleep;
    private boolean mHasLockscreenWallpaper;
    private boolean mHasResetPwd;
    private boolean mHasWakingUp;
    private boolean mIgnoreKeyguardShowing;
    private boolean mIsDeviceSleeping;
    private boolean mIsDreaming;
    private boolean mIsInLockTaskMode;
    private boolean mIsPasswordSuccessUnLock;
    private final boolean mIsPrimaryUser;
    private boolean mKeyguardGoingAway;
    private boolean mKeyguardIsVisible;
    private boolean mKeyguardOccluded;
    private boolean mKeyguardShowing;
    private KeyguardUpdateMonitorExt mKeyguardUpdateMonitorExt;
    private boolean mLockIconPressed;
    private LockPatternUtils mLockPatternUtils;
    private boolean mLockShade;
    private boolean mLogoutEnabled;
    private boolean mNeedsSlowUnlockTransition;
    private boolean mPendingFpFail;
    private int mPhoneState;
    private boolean mQsExpanded;
    private int mRingMode;
    private boolean mScreenOn;
    private SensorManager mSensorManager;
    private boolean mShowMagazine;

    @VisibleForTesting
    protected StrongAuthTracker mStrongAuthTracker;
    private List<SubscriptionInfo> mSubscriptionInfo;
    private SubscriptionManager mSubscriptionManager;
    private boolean mSwitchingUser;

    @VisibleForTesting
    protected boolean mTelephonyCapable;
    private TrustManager mTrustManager;
    private UserManager mUserManager;
    HashMap<Integer, SimData> mSimDatas = new HashMap<>();
    public HashMap<Integer, ServiceState> mServiceStates = new HashMap<>();
    private final List<WeakReference<KeyguardUpdateMonitorCallback>> mCallbacks = new CopyOnWriteArrayList();
    private int mFingerprintRunningState = 0;
    private int mFaceRunningState = 0;
    private int mHardwareFingerprintUnavailableRetryCount = 0;
    private int mHardwareFaceUnavailableRetryCount = 0;
    private int mFaceCameraOccupiedRetryCount = 0;
    private Runnable mRetryListeningFace = new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$TNplxcnHy3ycSi2sVZ71S93TG08
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$KeyguardUpdateMonitor();
        }
    };
    private boolean mIsShowFpWhenBouncer = false;
    private boolean mPSensorRegistered = false;
    private final StatusBarStateController.StateListener mStateListener = new StatusBarStateController.StateListener() { // from class: com.android.keyguard.KeyguardUpdateMonitor.1
        @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
        public void onQsExpandedChanged(boolean z) {
            if (KeyguardUpdateMonitor.this.mDeviceInteractive) {
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "onQsExpandedChanged: newState= " + z);
                KeyguardUpdateMonitor.this.mQsExpanded = z;
                KeyguardUpdateMonitor.this.updateFingerprintListeningState();
            }
        }

        @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
        public void onStateChanged(int i) {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "onStateChanged: " + StatusBarState.toShortString(i));
            KeyguardUpdateMonitor.this.mLockShade = i == 2;
            KeyguardUpdateMonitor.this.updateFingerprintListeningState();
        }

        @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
        public void onBouncerShowingChanged(boolean z) {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "onBouncerShowingChanged: showing= " + z);
            KeyguardUpdateMonitor.this.mBouncerShowImmediately = z;
            KeyguardUpdateMonitor.this.mShowMagazine = false;
            KeyguardUpdateMonitor.this.updateFingerprintListeningState();
        }
    };
    private final String ACTION_DEEP_PROTECT_OPEN_HIDE_APP = "com.oppo.engineer.OpenHideApp";
    private final String PRIVACY_FINGER_EXTRA = "finger_print_id";
    private final int FINGERPRINT_SIDE_FP_SCREEN_OFF_CANCEL = 16;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) { // from class: com.android.keyguard.KeyguardUpdateMonitor.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 301:
                    KeyguardUpdateMonitor.this.handleTimeUpdate();
                    break;
                case 302:
                    KeyguardUpdateMonitor.this.handleBatteryUpdate((BatteryStatus) message.obj);
                    break;
                case 303:
                case 307:
                case 311:
                case 315:
                case 316:
                case 323:
                case 324:
                case 325:
                case 326:
                default:
                    super.handleMessage(message);
                    break;
                case 304:
                    KeyguardUpdateMonitor.this.handleSimStateChange(message.arg1, message.arg2, (IccCardConstants.State) message.obj);
                    break;
                case KeyguardUpdateMonitor.MSG_RINGER_MODE_CHANGED /* 305 */:
                    KeyguardUpdateMonitor.this.handleRingerModeChange(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_PHONE_STATE_CHANGED /* 306 */:
                    KeyguardUpdateMonitor.this.handlePhoneStateChanged((String) message.obj);
                    break;
                case KeyguardUpdateMonitor.MSG_DEVICE_PROVISIONED /* 308 */:
                    KeyguardUpdateMonitor.this.handleDeviceProvisioned();
                    break;
                case KeyguardUpdateMonitor.MSG_DPM_STATE_CHANGED /* 309 */:
                    KeyguardUpdateMonitor.this.handleDevicePolicyManagerStateChanged();
                    break;
                case KeyguardUpdateMonitor.MSG_USER_SWITCHING /* 310 */:
                    KeyguardUpdateMonitor.this.handleUserSwitching(message.arg1, (IRemoteCallback) message.obj);
                    break;
                case KeyguardUpdateMonitor.MSG_KEYGUARD_RESET /* 312 */:
                    KeyguardUpdateMonitor.this.handleKeyguardReset();
                    break;
                case KeyguardUpdateMonitor.MSG_BOOT_COMPLETED /* 313 */:
                    KeyguardUpdateMonitor.this.handleBootCompleted();
                    break;
                case KeyguardUpdateMonitor.MSG_USER_SWITCH_COMPLETE /* 314 */:
                    KeyguardUpdateMonitor.this.handleUserSwitchComplete(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_USER_INFO_CHANGED /* 317 */:
                    KeyguardUpdateMonitor.this.handleUserInfoChanged(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_REPORT_EMERGENCY_CALL_ACTION /* 318 */:
                    KeyguardUpdateMonitor.this.handleReportEmergencyCallAction();
                    break;
                case KeyguardUpdateMonitor.MSG_STARTED_WAKING_UP /* 319 */:
                    Trace.traceBegin(8L, "KeyguardUpdateMonitor#handler MSG_STARTED_WAKING_UP");
                    KeyguardUpdateMonitor.this.handleStartedWakingUp();
                    Trace.traceEnd(8L);
                    break;
                case 320:
                    KeyguardUpdateMonitor.this.handleFinishedGoingToSleep(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_STARTED_GOING_TO_SLEEP /* 321 */:
                    KeyguardUpdateMonitor.this.handleStartedGoingToSleep(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_KEYGUARD_BOUNCER_CHANGED /* 322 */:
                    KeyguardUpdateMonitor.this.handleKeyguardBouncerChanged(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_FACE_UNLOCK_STATE_CHANGED /* 327 */:
                    Trace.traceBegin(8L, "KeyguardUpdateMonitor#handler MSG_FACE_UNLOCK_STATE_CHANGED");
                    KeyguardUpdateMonitor.this.handleFaceUnlockStateChanged(message.arg1 != 0, message.arg2);
                    Trace.traceEnd(8L);
                    break;
                case KeyguardUpdateMonitor.MSG_SIM_SUBSCRIPTION_INFO_CHANGED /* 328 */:
                    KeyguardUpdateMonitor.this.handleSimSubscriptionInfoChanged();
                    break;
                case KeyguardUpdateMonitor.MSG_AIRPLANE_MODE_CHANGED /* 329 */:
                    KeyguardUpdateMonitor.this.handleAirplaneModeChanged();
                    break;
                case 330:
                    KeyguardUpdateMonitor.this.handleServiceStateChange(message.arg1, (ServiceState) message.obj);
                    break;
                case KeyguardUpdateMonitor.MSG_SCREEN_TURNED_ON /* 331 */:
                    KeyguardUpdateMonitor.this.handleScreenTurnedOn();
                    break;
                case KeyguardUpdateMonitor.MSG_SCREEN_TURNED_OFF /* 332 */:
                    Trace.traceBegin(8L, "KeyguardUpdateMonitor#handler MSG_SCREEN_TURNED_ON");
                    KeyguardUpdateMonitor.this.handleScreenTurnedOff();
                    Trace.traceEnd(8L);
                    break;
                case KeyguardUpdateMonitor.MSG_DREAMING_STATE_CHANGED /* 333 */:
                    KeyguardUpdateMonitor.this.handleDreamingStateChanged(message.arg1);
                    break;
                case KeyguardUpdateMonitor.MSG_USER_UNLOCKED /* 334 */:
                    KeyguardUpdateMonitor.this.handleUserUnlocked();
                    break;
                case KeyguardUpdateMonitor.MSG_ASSISTANT_STACK_CHANGED /* 335 */:
                    KeyguardUpdateMonitor.this.setAssistantVisible(((Boolean) message.obj).booleanValue());
                    break;
                case 336:
                    KeyguardUpdateMonitor.this.updateBiometricListeningState();
                    break;
                case KeyguardUpdateMonitor.MSG_DEVICE_POLICY_MANAGER_STATE_CHANGED /* 337 */:
                    KeyguardUpdateMonitor.this.updateLogoutEnabled();
                    break;
                case KeyguardUpdateMonitor.MSG_TELEPHONY_CAPABLE /* 338 */:
                    KeyguardUpdateMonitor.this.updateTelephonyCapable(((Boolean) message.obj).booleanValue());
                    break;
                case KeyguardUpdateMonitor.MSG_TIMEZONE_UPDATE /* 339 */:
                    KeyguardUpdateMonitor.this.handleTimeZoneUpdate((String) message.obj);
                    break;
                case KeyguardUpdateMonitor.MSG_FINISHED_WAKING_UP /* 340 */:
                    KeyguardUpdateMonitor.this.handleFinishedWakingUp();
                    break;
                case KeyguardUpdateMonitor.MSG_COLOR_OS_THEME_CHANGED /* 341 */:
                    KeyguardUpdateMonitor.this.handleColorOSThemeChanged();
                    break;
            }
        }
    };
    private boolean mFaceSettingEnabledForUser = true;
    private SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionListener = new SubscriptionManager.OnSubscriptionsChangedListener() { // from class: com.android.keyguard.KeyguardUpdateMonitor.3
        @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
        public void onSubscriptionsChanged() {
            KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_SIM_SUBSCRIPTION_INFO_CHANGED);
        }
    };
    private SparseBooleanArray mUserHasTrust = new SparseBooleanArray();
    private SparseBooleanArray mUserTrustIsManaged = new SparseBooleanArray();
    private SparseBooleanArray mUserFingerprintAuthenticated = new SparseBooleanArray();
    private SparseBooleanArray mUserFaceAuthenticated = new SparseBooleanArray();
    private SparseBooleanArray mUserFaceUnlockRunning = new SparseBooleanArray();
    private SparseBooleanArray mUserFaceAuthFailed = new SparseBooleanArray();
    private final String MANUALLY_LOCK_TOGGLE = "manually_lock_toggle";
    private Runnable mUpdateBiometricListeningState = new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$w3Onnt26KGuFqBxQaSJgQd6Y_G4
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.updateBiometricListeningState();
        }
    };
    private Runnable mRetryFingerprintAuthentication = new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.4
        @Override // java.lang.Runnable
        public void run() {
            Log.w(KeyguardUpdateMonitor.TAG, "Retrying fingerprint after HW unavailable, attempt " + KeyguardUpdateMonitor.this.mHardwareFingerprintUnavailableRetryCount);
            KeyguardUpdateMonitor.this.updateFingerprintListeningState();
        }
    };
    private Runnable mRetryFaceAuthentication = new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.5
        @Override // java.lang.Runnable
        public void run() {
            Log.w(KeyguardUpdateMonitor.TAG, "Retrying face after HW unavailable, attempt " + KeyguardUpdateMonitor.this.mHardwareFaceUnavailableRetryCount);
            KeyguardUpdateMonitor.this.updateFaceListeningState();
        }
    };
    private DisplayClientState mDisplayClientState = new DisplayClientState();

    @VisibleForTesting
    protected final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.keyguard.KeyguardUpdateMonitor.6
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.TIME_TICK".equals(action) || "android.intent.action.TIME_SET".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(301);
                return;
            }
            if ("android.intent.action.TIMEZONE_CHANGED".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_TIMEZONE_UPDATE, intent.getStringExtra("time-zone")));
                return;
            }
            if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
                int intExtra = intent.getIntExtra("status", 1);
                int intExtra2 = intent.getIntExtra("plugged", 0);
                int intExtra3 = intent.getIntExtra("level", 0);
                int intExtra4 = intent.getIntExtra("notifycode", 0);
                int intExtra5 = intent.getIntExtra("health", 1);
                int intExtra6 = intent.getIntExtra("max_charging_current", -1);
                int intExtra7 = intent.getIntExtra("max_charging_voltage", -1);
                if (intExtra7 <= 0) {
                    intExtra7 = KeyguardUpdateMonitor.DEFAULT_CHARGING_VOLTAGE_MICRO_VOLT;
                }
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(302, new ColorBatteryStatus(intExtra, intExtra3, intExtra2, intExtra5, intExtra6 > 0 ? (intExtra6 / 1000) * (intExtra7 / 1000) : -1, intExtra4, intent.getIntExtra("wireless_reverse_chg_type", 0), intent.getIntExtra("wireless_deviated_chg_type", 0))));
                return;
            }
            if ("android.intent.action.SIM_STATE_CHANGED".equals(action)) {
                SimData simDataFromIntent = SimData.fromIntent(intent);
                if (intent.getBooleanExtra("rebroadcastOnUnlock", false)) {
                    if (simDataFromIntent.simState == IccCardConstants.State.ABSENT) {
                        KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_TELEPHONY_CAPABLE, true).sendToTarget();
                        return;
                    }
                    return;
                }
                Log.v(KeyguardUpdateMonitor.TAG, "action " + action + " state: " + intent.getStringExtra("ss") + " slotId: " + simDataFromIntent.slotId + " subid: " + simDataFromIntent.subId);
                KeyguardUpdateMonitor.this.mHandler.obtainMessage(304, simDataFromIntent.subId, simDataFromIntent.slotId, simDataFromIntent.simState).sendToTarget();
                return;
            }
            if ("android.media.RINGER_MODE_CHANGED".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_RINGER_MODE_CHANGED, intent.getIntExtra("android.media.EXTRA_RINGER_MODE", -1), 0));
                return;
            }
            if ("android.intent.action.PHONE_STATE".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_PHONE_STATE_CHANGED, intent.getStringExtra("state")));
                return;
            }
            if ("android.intent.action.AIRPLANE_MODE".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_AIRPLANE_MODE_CHANGED);
                return;
            }
            if ("android.intent.action.BOOT_COMPLETED".equals(action)) {
                KeyguardUpdateMonitor.this.dispatchBootCompleted();
                return;
            }
            if ("android.intent.action.SERVICE_STATE".equals(action)) {
                ServiceState serviceStateNewFromBundle = ServiceState.newFromBundle(intent.getExtras());
                int intExtra8 = intent.getIntExtra("subscription", -1);
                int intExtra9 = intent.getIntExtra("slot", -1);
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "action " + action + " serviceState=" + serviceStateNewFromBundle + " subId=" + intExtra8 + " slotId=" + intExtra9);
                SimStateHelper.getInstance(KeyguardUpdateMonitor.this.mContext).handleServiceStateChanged(intExtra9, serviceStateNewFromBundle);
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(330, intExtra8, 0, serviceStateNewFromBundle));
                return;
            }
            if ("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_DEVICE_POLICY_MANAGER_STATE_CHANGED);
                return;
            }
            if (KeyguardUpdateMonitor.OPPO_ACTION_FINGERPRINT_RESET_PWD_SUCCESS.equals(action) && intent.getBooleanExtra(KeyguardUpdateMonitor.IS_FROM_SELL_MODE, false)) {
                KeyguardUpdateMonitor.this.cancelFingerprint(KeyguardUpdateMonitor.IS_FROM_SELL_MODE);
                KeyguardUpdateMonitor.this.mHasResetPwd = true;
                KeyguardVerifyManager.getInstance(KeyguardUpdateMonitor.this.mContext).disableFbeMode();
                KeyguardUpdateMonitor.this.dispatchSellModeClearPassword();
            }
        }
    };

    @VisibleForTesting
    protected final BroadcastReceiver mBroadcastAllReceiver = new BroadcastReceiver() { // from class: com.android.keyguard.KeyguardUpdateMonitor.7
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.app.action.NEXT_ALARM_CLOCK_CHANGED".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(301);
                return;
            }
            if ("android.intent.action.USER_INFO_CHANGED".equals(action)) {
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_USER_INFO_CHANGED, intent.getIntExtra("android.intent.extra.user_handle", getSendingUserId()), 0));
                return;
            }
            if (KeyguardUpdateMonitor.ACTION_FACE_UNLOCK_STARTED.equals(action)) {
                Trace.traceBegin(8L, "KeyguardUpdateMonitor.mBroadcastAllReceiver#onReceive ACTION_FACE_UNLOCK_STARTED");
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_FACE_UNLOCK_STATE_CHANGED, 1, getSendingUserId()));
                Trace.traceEnd(8L);
            } else {
                if (KeyguardUpdateMonitor.ACTION_FACE_UNLOCK_STOPPED.equals(action)) {
                    KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_FACE_UNLOCK_STATE_CHANGED, 0, getSendingUserId()));
                    return;
                }
                if ("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED".equals(action)) {
                    KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_DPM_STATE_CHANGED);
                } else if ("android.intent.action.USER_UNLOCKED".equals(action)) {
                    KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_USER_UNLOCKED);
                } else if ("oppo.intent.action.SKIN_CHANGED".equals(action)) {
                    KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_COLOR_OS_THEME_CHANGED);
                }
            }
        }
    };
    private final FingerprintManager.LockoutResetCallback mFingerprintLockoutResetCallback = new FingerprintManager.LockoutResetCallback() { // from class: com.android.keyguard.KeyguardUpdateMonitor.8
        public void onLockoutReset() {
            KeyguardUpdateMonitor.this.handleFingerprintLockoutReset();
        }
    };
    private final FaceManager.LockoutResetCallback mFaceLockoutResetCallback = new FaceManager.LockoutResetCallback() { // from class: com.android.keyguard.KeyguardUpdateMonitor.9
        public void onLockoutReset() {
            KeyguardUpdateMonitor.this.handleFaceLockoutReset();
        }
    };
    private FingerprintManager.AuthenticationCallback mFingerprintAuthenticationCallback = new AnonymousClass10();

    @VisibleForTesting
    FaceManager.AuthenticationCallback mFaceAuthenticationCallback = new AnonymousClass11();
    private final TaskStackChangeListener mTaskStackListener = new TaskStackChangeListener() { // from class: com.android.keyguard.KeyguardUpdateMonitor.15
        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onTaskStackChangedBackground() {
            try {
                ActivityManager.StackInfo stackInfo = ActivityTaskManager.getService().getStackInfo(0, 4);
                if (stackInfo == null) {
                    return;
                }
                KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_ASSISTANT_STACK_CHANGED, Boolean.valueOf(stackInfo.visible)));
            } catch (RemoteException e) {
                Log.e(KeyguardUpdateMonitor.TAG, "unable to check task stack", e);
            }
        }
    };
    private SparseBooleanArray mFingerprintAuthDetecting = new SparseBooleanArray();
    private SensorEventListener mSensorListener = new SensorEventListener() { // from class: com.android.keyguard.KeyguardUpdateMonitor.21
        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            float[] fArr = sensorEvent.values;
            if (fArr == null || 8 != sensorEvent.sensor.getType()) {
                return;
            }
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "onSensorChanged,sensorValues[0]=" + fArr[0]);
            if (fArr[0] != 0.0f) {
                KeyguardUpdateMonitor.this.wakeAndShowBouncer();
            }
            KeyguardUpdateMonitor.this.unregisterPSensorListener();
        }
    };
    private boolean mDeviceProvisioned = isDeviceProvisionedInSettingsDb();

    /* JADX INFO: Access modifiers changed from: private */
    public String modeToString(int i) {
        if (i == 0) {
            return "DO_NOTHING";
        }
        if (i == 1) {
            return "STOP";
        }
        if (i != 2) {
            return i != 3 ? "INVALIDATE" : "AUTH_MODE";
        }
        return "TOUCH_MODE";
    }

    private boolean resolveNeedsSlowUnlockTransition() {
        return false;
    }

    static {
        try {
            CORE_APPS_ONLY = IPackageManager.Stub.asInterface(ServiceManager.getService("package")).isOnlyCoreApps();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public /* synthetic */ void lambda$new$0$KeyguardUpdateMonitor() {
        KgdLogUtil.normal(TAG, "Retrying face after camera occupied, attempt " + this.mFaceCameraOccupiedRetryCount);
        startListeningForFaceUnlock(10);
    }

    public static synchronized void setCurrentUser(int i) {
        sCurrentUser = i;
    }

    public static synchronized int getCurrentUser() {
        return sCurrentUser;
    }

    public Handler getFingerprintHandler() {
        return this.mFingerprintHandler;
    }

    public void onTrustChanged(boolean z, int i, int i2) {
        checkIsHandlerThread();
        KgdLogUtil.normal(TAG, "onTrustChanged enabled=" + z + " userId=" + i + " flags=" + i2);
        this.mUserHasTrust.put(i, z);
        for (int i3 = 0; i3 < this.mCallbacks.size(); i3++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i3).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTrustChanged(i);
                if (z && i2 != 0) {
                    keyguardUpdateMonitorCallback.onTrustGrantedWithFlags(i2, i);
                }
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (z) {
                stopListeningForFaceUnlock(true);
            } else {
                updateFingerprintListeningState();
            }
        }
    }

    public void onTrustError(CharSequence charSequence) {
        dispatchErrorMessage(charSequence);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimSubscriptionInfoChanged() {
        Log.v(TAG, "onSubscriptionInfoChanged()");
        List<SubscriptionInfo> subscriptionInfo = getSubscriptionInfo(true);
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < subscriptionInfo.size(); i++) {
            SubscriptionInfo subscriptionInfo2 = subscriptionInfo.get(i);
            if (refreshSimState(subscriptionInfo2.getSubscriptionId(), subscriptionInfo2.getSimSlotIndex())) {
                arrayList.add(subscriptionInfo2);
            }
        }
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            SimData simData = this.mSimDatas.get(Integer.valueOf(((SubscriptionInfo) arrayList.get(i2)).getSubscriptionId()));
            for (int i3 = 0; i3 < this.mCallbacks.size(); i3++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i3).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onSimStateChanged(simData.subId, simData.slotId, simData.simState);
                }
            }
        }
        for (int i4 = 0; i4 < this.mCallbacks.size(); i4++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback2 = this.mCallbacks.get(i4).get();
            if (keyguardUpdateMonitorCallback2 != null) {
                keyguardUpdateMonitorCallback2.onRefreshCarrierInfo();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAirplaneModeChanged() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onRefreshCarrierInfo();
            }
        }
    }

    public List<SubscriptionInfo> getSubscriptionInfo(boolean z) {
        List<SubscriptionInfo> activeSubscriptionInfoList = this.mSubscriptionInfo;
        if (activeSubscriptionInfoList == null || z) {
            activeSubscriptionInfoList = this.mSubscriptionManager.getActiveSubscriptionInfoList();
            KgdLogUtil.normal(TAG, "update SubscriptionInfo from SubscriptionManager");
        }
        if (activeSubscriptionInfoList == null) {
            this.mSubscriptionInfo = new ArrayList();
        } else {
            this.mSubscriptionInfo = activeSubscriptionInfoList;
        }
        return this.mSubscriptionInfo;
    }

    public void onTrustManagedChanged(boolean z, int i) {
        checkIsHandlerThread();
        this.mUserTrustIsManaged.put(i, z);
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTrustManagedChanged(i);
            }
        }
    }

    public void setKeyguardGoingAway(boolean z) {
        this.mKeyguardGoingAway = z;
        updateFingerprintListeningState();
        if (z && needVerifyPwdAfterManuallyLocked()) {
            Settings.Secure.putIntForUser(this.mContext.getContentResolver(), "manually_lock_toggle", 0, -2);
        }
    }

    public void setKeyguardOccluded(boolean z) {
        this.mAffordanceSwiping = false;
        this.mKeyguardOccluded = z;
        KgdLogUtil.normal(TAG, "setKeyguardOccluded  Occluded=" + this.mKeyguardOccluded);
        FingerprintStateHelper.getInstance(this.mContext).setKeyguardOccluded(z);
        updateBiometricListeningState();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mUserFaceAuthFailed.clear();
            if (z && this.mKeyguardShowing) {
                stopListeningForFaceUnlock(true);
            }
        }
    }

    public boolean isDreaming() {
        return this.mIsDreaming;
    }

    public void awakenFromDream() {
        IDreamManager iDreamManager;
        if (!this.mIsDreaming || (iDreamManager = this.mDreamManager) == null) {
            return;
        }
        try {
            iDreamManager.awaken();
        } catch (RemoteException unused) {
            Log.e(TAG, "Unable to awaken from dream");
        }
    }

    @VisibleForTesting
    protected void onFingerprintAuthenticated(int i) {
        Trace.traceBegin(8L, "KeyGuardUpdateMonitor#onFingerPrintAuthenticated");
        if (getUserCanSkipBouncer(i)) {
            this.mTrustManager.unlockedByBiometricForUser(i, BiometricSourceType.FINGERPRINT);
        }
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            this.mFingerprintCancelSignal = null;
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.lambda$onFinishedGoingToSleep$1$BiometricUnlockController(i, BiometricSourceType.FINGERPRINT);
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            cancelFingerprint("onFingerprintAuthenticated");
        } else {
            Handler handler = this.mHandler;
            handler.sendMessageDelayed(handler.obtainMessage(336), 500L);
        }
        this.mAssistantVisible = false;
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintAuthFailed() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricAuthFailed(BiometricSourceType.FINGERPRINT);
            }
        }
        handleFingerprintHelp(-1, this.mContext.getString(R.string.kg_fingerprint_not_recognized));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintAcquired(int i) {
        if (ColorOSFeatureOption.isColorOSStyle() && i == 1) {
            KeyguardTipsController.getInstance(this.mContext).displayKeyguardTips(1);
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$Okp3whcoh5rgnP06gt6YwalKV4E
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleFingerprintAcquired$1$KeyguardUpdateMonitor();
                }
            });
        }
        if (i != 0) {
            return;
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricAcquired(BiometricSourceType.FINGERPRINT);
            }
        }
    }

    public /* synthetic */ void lambda$handleFingerprintAcquired$1$KeyguardUpdateMonitor() {
        OnScreenFpStatistic.collectDataOfFingerprintUnlockFailed(this.mContext, getFpFailedAttempts(), this.mScreenOn, this.mContext.getString(R.string.kgd_fp_unlock_failed_partial));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintAuthenticated(int i) {
        Trace.traceBegin(8L, "KeyGuardUpdateMonitor#handlerFingerPrintAuthenticated");
        try {
            try {
                int i2 = ActivityManager.getService().getCurrentUser().id;
                if (i2 != i) {
                    Log.d(TAG, "Fingerprint authenticated for wrong user: " + i);
                    setFingerprintRunningState(0);
                    return;
                }
                if (!isFingerprintDisabled(i2)) {
                    onFingerprintAuthenticated(i2);
                    setFingerprintRunningState(0);
                    Trace.traceEnd(8L);
                } else {
                    Log.d(TAG, "Fingerprint disabled by DPM for userId: " + i2);
                    setFingerprintRunningState(0);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Failed to get current user id: ", e);
                setFingerprintRunningState(0);
            }
        } catch (Throwable th) {
            setFingerprintRunningState(0);
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintHelp(int i, String str) {
        if (ColorOSFeatureOption.isColorOSStyle() && i == 5) {
            KeyguardTipsController.getInstance(this.mContext).displayKeyguardTips(0);
            if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
                OnScreenFingerprintControl.getInstanace(this.mContext).touchEvent(false);
            }
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$OmliJcVFNkmiWYu0l_awHIcrZUY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleFingerprintHelp$2$KeyguardUpdateMonitor();
                }
            });
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricHelp(i, str, BiometricSourceType.FINGERPRINT);
            }
        }
    }

    public /* synthetic */ void lambda$handleFingerprintHelp$2$KeyguardUpdateMonitor() {
        OnScreenFpStatistic.collectDataOfFingerprintUnlockFailed(this.mContext, getFpFailedAttempts(), this.mScreenOn, this.mContext.getString(R.string.kgd_fp_unlock_failed_too_fast));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintError(int i, String str) {
        int i2;
        if (i == 5 && this.mFingerprintRunningState == 3) {
            setFingerprintRunningState(0);
            updateFingerprintListeningState();
        } else {
            setFingerprintRunningState(0);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && !KeyguardFeatureOption.isSupportOnScreenFingerprint() && i == 5) {
            KgdLogUtil.normal(TAG, "handleFingerprintError authentication has been canceled.");
            handleStopFingerprintAuth();
            updateFingerprintListeningState();
        }
        if (i == 1 && (i2 = this.mHardwareFingerprintUnavailableRetryCount) < 3) {
            this.mHardwareFingerprintUnavailableRetryCount = i2 + 1;
            this.mHandler.removeCallbacks(this.mRetryFingerprintAuthentication);
            this.mHandler.postDelayed(this.mRetryFingerprintAuthentication, 3000L);
        }
        if (i == 9) {
            this.mLockPatternUtils.requireStrongAuth(8, getCurrentUser());
        }
        if (ColorOSFeatureOption.isColorOSStyle() && i == 7) {
            cancelFingerprint("fingerprint error lockout");
            stopListeningForFaceUnlock(true);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardFeatureOption.isSupportSideFingerprint() && i == 16) {
            KgdLogUtil.normal(TAG, "fingerprint success authentication will be discard.");
            handleStopFingerprintAuth();
            handleStartFingerprintAuth();
        }
        for (int i3 = 0; i3 < this.mCallbacks.size(); i3++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i3).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricError(i, str, BiometricSourceType.FINGERPRINT);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintLockoutReset() {
        KgdLogUtil.normal(TAG, "handleFingerprintLockoutReset");
        updateFingerprintListeningState();
    }

    private void setFingerprintRunningState(int i) {
        boolean z = this.mFingerprintRunningState == 1;
        boolean z2 = i == 1;
        this.mFingerprintRunningState = i;
        Log.d(TAG, "fingerprintRunningState: " + this.mFingerprintRunningState);
        if (z != z2) {
            notifyFingerprintRunningStateChanged();
        }
    }

    private void notifyFingerprintRunningStateChanged() {
        checkIsHandlerThread();
        KgdLogUtil.normal(TAG, "notifyFingerprintRunningStateChanged");
        synchronized (this.mCallbacks) {
            for (int i = 0; i < this.mCallbacks.size(); i++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onBiometricRunningStateChanged(isFingerprintDetectionRunning(), BiometricSourceType.FINGERPRINT);
                }
            }
        }
    }

    @VisibleForTesting
    protected void onFaceAuthenticated(int i) {
        Trace.traceBegin(8L, "KeyGuardUpdateMonitor#onFaceAuthenticated");
        if (getUserCanSkipBouncer(i)) {
            this.mTrustManager.unlockedByBiometricForUser(i, BiometricSourceType.FACE);
        }
        this.mFaceCancelSignal = null;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            cancelFingerprint("onFaceAuthenticated");
            stopListeningForFaceUnlock(true);
            this.mUserFaceAuthFailed.clear();
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.lambda$onFinishedGoingToSleep$1$BiometricUnlockController(i, BiometricSourceType.FACE);
            }
        }
        Handler handler = this.mHandler;
        handler.sendMessageDelayed(handler.obtainMessage(336), 500L);
        this.mAssistantVisible = false;
        Trace.traceEnd(8L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceAuthFailed() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mUserFaceAuthFailed.put(getCurrentUser(), true);
            stopListeningForFaceUnlock(false);
        } else {
            setFaceRunningState(0);
        }
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricAuthFailed(BiometricSourceType.FACE);
            }
        }
        handleFaceHelp(-1, this.mContext.getString(R.string.kg_face_not_recognized));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceAcquired(int i) {
        if (i != 0) {
            return;
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricAcquired(BiometricSourceType.FACE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceAuthenticated(int i) {
        Trace.traceBegin(8L, "KeyGuardUpdateMonitor#handlerFaceAuthenticated");
        try {
            try {
                int i2 = ActivityManager.getService().getCurrentUser().id;
                if (i2 != i) {
                    Log.d(TAG, "Face authenticated for wrong user: " + i);
                    setFaceRunningState(0);
                    return;
                }
                if (!isFaceDisabled(i2)) {
                    onFaceAuthenticated(i2);
                    setFaceRunningState(0);
                    Trace.traceEnd(8L);
                } else {
                    Log.d(TAG, "Face authentication disabled by DPM for userId: " + i2);
                    setFaceRunningState(0);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Failed to get current user id: ", e);
                setFaceRunningState(0);
            }
        } catch (Throwable th) {
            setFaceRunningState(0);
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceHelp(int i, String str) {
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricHelp(i, str, BiometricSourceType.FACE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceError(int i, String str) {
        boolean zIsHardwareDetected;
        if (ColorOSFeatureOption.isColorOSStyle() && i == 0) {
            zIsHardwareDetected = this.mFaceManager.isHardwareDetected();
            if (zIsHardwareDetected) {
                this.mFaceCameraOccupiedRetryCount++;
                if (this.mFaceCameraOccupiedRetryCount <= 1) {
                    this.mHandler.removeCallbacks(this.mRetryListeningFace);
                    this.mHandler.postDelayed(this.mRetryListeningFace, 50L);
                    return;
                }
            }
        } else {
            zIsHardwareDetected = false;
        }
        if (i != 5) {
            setFaceRunningState(0);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && i == 7) {
            updateFingerprintListeningState();
        }
        if (i == 1) {
            int i2 = this.mHardwareFaceUnavailableRetryCount;
            if (i2 < 3) {
                this.mHardwareFaceUnavailableRetryCount = i2 + 1;
                this.mHandler.removeCallbacks(this.mRetryFaceAuthentication);
                this.mHandler.postDelayed(this.mRetryFaceAuthentication, 3000L);
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardFaceUnlockHelper.getInstance(this.mContext).showFaceTips(2);
            }
        }
        if (i == 9) {
            this.mLockPatternUtils.requireStrongAuth(8, getCurrentUser());
        }
        if (ColorOSFeatureOption.isColorOSStyle() && i == 0) {
            KeyguardFaceUnlockHelper keyguardFaceUnlockHelper = KeyguardFaceUnlockHelper.getInstance(this.mContext);
            if (zIsHardwareDetected) {
                keyguardFaceUnlockHelper.showFaceTips(1);
            } else {
                keyguardFaceUnlockHelper.showFaceTips(3);
            }
        }
        for (int i3 = 0; i3 < this.mCallbacks.size(); i3++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i3).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricError(i, str, BiometricSourceType.FACE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceLockoutReset() {
        KgdLogUtil.normal(TAG, "handleFaceLockoutReset");
        updateFaceListeningState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setFaceRunningState(int i) {
        boolean z = this.mFaceRunningState == 1;
        boolean z2 = i == 1;
        this.mFaceRunningState = i;
        Log.d(TAG, "faceRunningState: " + this.mFaceRunningState);
        if (z != z2) {
            notifyFaceRunningStateChanged();
            if (z2) {
                return;
            }
            KeyguardFakeAppLayer.getInstance(this.mContext).setFakeAppLayerVisibility(false, 200);
        }
    }

    private void notifyFaceRunningStateChanged() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBiometricRunningStateChanged(isFaceDetectionRunning(), BiometricSourceType.FACE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFaceUnlockStateChanged(boolean z, int i) {
        checkIsHandlerThread();
        this.mUserFaceUnlockRunning.put(i, z);
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onFaceUnlockStateChanged(z, i);
            }
        }
    }

    public boolean isFaceUnlockRunning(int i) {
        return this.mUserFaceUnlockRunning.get(i);
    }

    public boolean isFingerprintDetectionRunning() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return isFingerprintAuthDetecting();
        }
        return this.mFingerprintRunningState == 1;
    }

    public boolean isFaceDetectionRunning() {
        return this.mFaceRunningState == 1;
    }

    private boolean isTrustDisabled(int i) {
        return isSimPinSecure();
    }

    private boolean isFingerprintDisabled(int i) {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) this.mContext.getSystemService("device_policy");
        return !(devicePolicyManager == null || (devicePolicyManager.getKeyguardDisabledFeatures(null, i) & 32) == 0) || isSimPinSecure();
    }

    private boolean isFaceDisabled(int i) {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) this.mContext.getSystemService("device_policy");
        return !(devicePolicyManager == null || (devicePolicyManager.getKeyguardDisabledFeatures(null, i) & 128) == 0) || isSimPinSecure();
    }

    public boolean getUserCanSkipBouncer(int i) {
        return getUserHasTrust(i) || getUserUnlockedWithBiometric(i);
    }

    public boolean getUserHasTrust(int i) {
        if (!ColorOSFeatureOption.isColorOSStyle() || !ChildrenModeObserver.getInstance().isChildrenMode() || KeyguardUtils.isSystemFbeMode(this.mContext)) {
            return !isTrustDisabled(i) && this.mUserHasTrust.get(i);
        }
        KgdLogUtil.normal(TAG, "getUserHasTrust, in children mode");
        return false;
    }

    public boolean getUserUnlockedWithBiometric(int i) {
        return (this.mUserFingerprintAuthenticated.get(i) || this.mUserFaceAuthenticated.get(i)) && isUnlockingWithBiometricAllowed();
    }

    public boolean getUserTrustIsManaged(int i) {
        return this.mUserTrustIsManaged.get(i) && !isTrustDisabled(i);
    }

    public boolean isUnlockingWithBiometricAllowed() {
        return this.mStrongAuthTracker.isUnlockingWithBiometricAllowed();
    }

    public boolean isUserInLockdown(int i) {
        return this.mStrongAuthTracker.getStrongAuthForUser(i) == 32;
    }

    public boolean needsSlowUnlockTransition() {
        return this.mNeedsSlowUnlockTransition;
    }

    public StrongAuthTracker getStrongAuthTracker() {
        return this.mStrongAuthTracker;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyStrongAuthStateChanged(int i) {
        checkIsHandlerThread();
        KeyguardVerifyManager.getInstance(this.mContext).onStrongAuthStateChanged(i);
        if (needVerifyPwdAfterManuallyLocked()) {
            handleUserLockDown();
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mUserFaceAuthFailed.put(getCurrentUser(), false);
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onStrongAuthStateChanged(i);
            }
        }
    }

    public boolean isScreenOn() {
        return this.mScreenOn;
    }

    private void dispatchErrorMessage(CharSequence charSequence) {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTrustAgentErrorMessage(charSequence);
            }
        }
    }

    @VisibleForTesting
    void setAssistantVisible(boolean z) {
        this.mAssistantVisible = z;
        updateBiometricListeningState();
    }

    static class DisplayClientState {
        public boolean clearing;
        public int clientGeneration;
        public PendingIntent intent;
        public long playbackEventTime;
        public int playbackState;

        DisplayClientState() {
        }
    }

    /* JADX INFO: renamed from: com.android.keyguard.KeyguardUpdateMonitor$10, reason: invalid class name */
    class AnonymousClass10 extends FingerprintManager.AuthenticationCallback {
        AnonymousClass10() {
        }

        @Override // android.hardware.fingerprint.FingerprintManager.AuthenticationCallback
        public void onAuthenticationFailed() {
            if (!ColorOSFeatureOption.isColorOSStyle() || !KeyguardCombineUnlockMediator.getInstance(KeyguardUpdateMonitor.this.mContext).isCombineUnlockRunning() || KeyguardCombineUnlockMediator.getInstance(KeyguardUpdateMonitor.this.mContext).isCombineUnlockFail()) {
                KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onAuthenticationFailed");
                        KeyguardUpdateMonitor.this.handleFingerprintAuthFailed();
                    }
                });
                KeyguardUpdateMonitor.this.touchEven(false);
                KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$10$kcyf-MVQ9541yUnetWnfCLyQoW4
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationFailed$0$KeyguardUpdateMonitor$10();
                    }
                });
            } else {
                KeyguardUpdateMonitor.this.mPendingFpFail = true;
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager onAuthenticationFailed, pending fp failure");
            }
        }

        public /* synthetic */ void lambda$onAuthenticationFailed$0$KeyguardUpdateMonitor$10() {
            OnScreenFpStatistic.collectDataOfFingerprintUnlockFailed(KeyguardUpdateMonitor.this.mContext, KeyguardUpdateMonitor.this.getFpFailedAttempts(), KeyguardUpdateMonitor.this.mScreenOn, "AuthenticationFailed");
        }

        @Override // android.hardware.fingerprint.FingerprintManager.AuthenticationCallback
        public void onAuthenticationSucceeded(final FingerprintManager.AuthenticationResult authenticationResult) {
            if (!KeyguardUpdateMonitor.this.isKeyguardShowing() && KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "Fingerprint authenticated successful but Keyguard is not showing");
                return;
            }
            final int userId = authenticationResult.getUserId();
            KeyguardUpdateMonitor.this.mUserFingerprintAuthenticated.put(userId, true);
            KeyguardUpdateMonitor.this.mFingerTouchDown = false;
            KeyguardFakeAppLayer.getInstance(KeyguardUpdateMonitor.this.mContext).composeFakeAppLayer(true);
            KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.10.2
                @Override // java.lang.Runnable
                public void run() {
                    Trace.traceBegin(8L, "Fingerprint.AuthenticationSucceeded");
                    KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onAuthenticationSucceeded");
                    KeyguardUpdateMonitor.this.handleFingerprintAuthenticated(userId);
                    KeyguardUpdateMonitor.this.handlePrivacyFingerAuthentication(authenticationResult);
                    Trace.traceEnd(8L);
                }
            });
            if (ColorOSFeatureOption.isColorOSStyle() && KeyguardCombineUnlockMediator.getInstance(KeyguardUpdateMonitor.this.mContext).isCombineUnlockRunning()) {
                KeyguardUpdateMonitor.this.mPendingFpFail = false;
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager onAuthenticationSucceeded, stop combineunlock");
                KeyguardCombineUnlockMediator.getInstance(KeyguardUpdateMonitor.this.mContext).stopListeningForFaceByFp();
            }
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$10$_kocrlub3Z721b9E7_Zhe8q0_Xg
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onAuthenticationSucceeded$1$KeyguardUpdateMonitor$10();
                }
            });
        }

        public /* synthetic */ void lambda$onAuthenticationSucceeded$1$KeyguardUpdateMonitor$10() {
            OnScreenFpStatistic.collectDataOfFingerprintUnlockSucceed(KeyguardUpdateMonitor.this.mScreenOn, KeyguardUpdateMonitor.this.mContext);
        }

        @Override // android.hardware.fingerprint.FingerprintManager.AuthenticationCallback
        public void onAuthenticationHelp(final int i, final CharSequence charSequence) {
            KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.10.3
                @Override // java.lang.Runnable
                public void run() {
                    CharSequence charSequence2 = charSequence;
                    if (charSequence2 == null) {
                        charSequence2 = "";
                    }
                    KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onAuthenticationHelp, helpMsgId=" + i + NavigationBarInflaterView.BUTTON_SEPARATOR + ((Object) charSequence2));
                    KeyguardUpdateMonitor.this.handleFingerprintHelp(i, charSequence2.toString());
                }
            });
        }

        @Override // android.hardware.fingerprint.FingerprintManager.AuthenticationCallback
        public void onAuthenticationError(final int i, final CharSequence charSequence) {
            KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.10.4
                @Override // java.lang.Runnable
                public void run() {
                    CharSequence charSequence2 = charSequence;
                    if (charSequence2 == null) {
                        charSequence2 = "";
                    }
                    KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onAuthenticationError, errMsgId=" + i + ", errString=" + ((Object) charSequence2));
                    KeyguardUpdateMonitor.this.handleFingerprintError(i, charSequence2.toString());
                }
            });
            KeyguardUpdateMonitor.this.touchEven(false);
            if (i == 1 || i == 7) {
                KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$10$V7xBpauW7rNwEEjmyzmUrncEXhQ
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationError$2$KeyguardUpdateMonitor$10(charSequence);
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onAuthenticationError$2$KeyguardUpdateMonitor$10(CharSequence charSequence) {
            OnScreenFpStatistic.collectDataOfFingerprintUnlockFailed(KeyguardUpdateMonitor.this.mContext, KeyguardUpdateMonitor.this.getFpFailedAttempts(), KeyguardUpdateMonitor.this.mScreenOn, charSequence);
        }

        public void onAuthenticationAcquired(final int i) {
            KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.10.5
                @Override // java.lang.Runnable
                public void run() {
                    KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onAuthenticationAcquired, acquireInfo=" + i);
                    KeyguardUpdateMonitor.this.handleFingerprintAcquired(i);
                }
            });
        }

        public void onTouchDown() {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onTouchDown");
            KeyguardUpdateMonitor.this.touchEven(true);
        }

        public void onTouchUp() {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FingerprintManager, onTouchUp");
            KeyguardUpdateMonitor.this.touchEven(false);
        }
    }

    /* JADX INFO: renamed from: com.android.keyguard.KeyguardUpdateMonitor$11, reason: invalid class name */
    class AnonymousClass11 extends FaceManager.AuthenticationCallback {
        AnonymousClass11() {
        }

        public void onAuthenticationFailed() {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$11$x114SDgqf0T7BmIMTAwX2ddlocg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationFailed$0$KeyguardUpdateMonitor$11();
                    }
                });
            } else {
                KeyguardUpdateMonitor.this.handleFaceAuthFailed();
            }
        }

        public /* synthetic */ void lambda$onAuthenticationFailed$0$KeyguardUpdateMonitor$11() {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FaceManager, onAuthenticationFailed");
            KeyguardUpdateMonitor.this.handleFaceAuthFailed();
        }

        public void onAuthenticationSucceeded(FaceManager.AuthenticationResult authenticationResult) {
            if (!ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardUpdateMonitor.this.handleFaceAuthenticated(authenticationResult.getUserId());
                return;
            }
            if (!KeyguardUpdateMonitor.this.isFaceDetectionRunning() || !KeyguardUpdateMonitor.this.isKeyguardShowing()) {
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "Face authenticated return, isFaceDetectionRunning=" + KeyguardUpdateMonitor.this.isFaceDetectionRunning() + ",isKeyguardShowing=" + KeyguardUpdateMonitor.this.isKeyguardShowing());
                KeyguardUpdateMonitor.this.setFaceRunningState(0);
                return;
            }
            final int userId = authenticationResult.getUserId();
            KeyguardUpdateMonitor.this.mUserFaceAuthenticated.put(userId, true);
            if (!KeyguardFaceUnlockHelper.getInstance(KeyguardUpdateMonitor.this.mContext).isFaceAuthStayOnKeyguard(true)) {
                KeyguardFakeAppLayer.getInstance(KeyguardUpdateMonitor.this.mContext).composeFakeAppLayer(true);
            }
            KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$11$rUQuAUlbatpYEa9kOL5YfJ7R2w4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onAuthenticationSucceeded$1$KeyguardUpdateMonitor$11(userId);
                }
            });
        }

        public /* synthetic */ void lambda$onAuthenticationSucceeded$1$KeyguardUpdateMonitor$11(int i) {
            Trace.traceBegin(8L, "FaceManager.AuthenticationSucceeded");
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FaceManager, onAuthenticationSucceeded, checking=" + KeyguardUpdateMonitor.this.isFaceDetectionRunning());
            KeyguardUpdateMonitor.this.handleFaceAuthenticated(i);
            Trace.traceEnd(8L);
        }

        public void onAuthenticationHelp(final int i, final CharSequence charSequence) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$11$DMh-BoNqVg_8I2zqb7D04_0fmD0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationHelp$2$KeyguardUpdateMonitor$11(charSequence, i);
                    }
                });
            } else {
                KeyguardUpdateMonitor.this.handleFaceHelp(i, charSequence.toString());
            }
        }

        public /* synthetic */ void lambda$onAuthenticationHelp$2$KeyguardUpdateMonitor$11(CharSequence charSequence, int i) {
            if (charSequence == null) {
                charSequence = "";
            }
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FaceManager, onAuthenticationHelp, msgId=" + i + ",code=" + ((Object) charSequence));
            KeyguardUpdateMonitor.this.handleFaceHelp(i, charSequence.toString());
        }

        public void onAuthenticationError(final int i, final CharSequence charSequence) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$11$leeJDejmdgl54Ep7ltQyhPGkWkM
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationError$3$KeyguardUpdateMonitor$11(charSequence, i);
                    }
                });
            } else {
                KeyguardUpdateMonitor.this.handleFaceError(i, charSequence.toString());
            }
        }

        public /* synthetic */ void lambda$onAuthenticationError$3$KeyguardUpdateMonitor$11(CharSequence charSequence, int i) {
            if (charSequence == null) {
                charSequence = "";
            }
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FaceManager, onAuthenticationError errorCode=" + i + ",errString=" + ((Object) charSequence));
            KeyguardUpdateMonitor.this.handleFaceError(i, charSequence.toString());
        }

        public void onAuthenticationAcquired(final int i) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                KeyguardUpdateMonitor.this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$11$cXZH-mNFB_gDmzt5PKX2YdrgChg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onAuthenticationAcquired$4$KeyguardUpdateMonitor$11(i);
                    }
                });
            } else {
                KeyguardUpdateMonitor.this.handleFaceAcquired(i);
            }
        }

        public /* synthetic */ void lambda$onAuthenticationAcquired$4$KeyguardUpdateMonitor$11(int i) {
            KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "FaceManager, onAuthenticationAcquired acquireInfo=" + i);
            KeyguardUpdateMonitor.this.handleFaceAcquired(i);
        }
    }

    private static class SimData {
        public IccCardConstants.State simState;
        public int slotId;
        public int subId;

        SimData(IccCardConstants.State state, int i, int i2) {
            this.simState = state;
            this.slotId = i;
            this.subId = i2;
        }

        static SimData fromIntent(Intent intent) {
            IccCardConstants.State state;
            if (!"android.intent.action.SIM_STATE_CHANGED".equals(intent.getAction())) {
                throw new IllegalArgumentException("only handles intent ACTION_SIM_STATE_CHANGED");
            }
            String stringExtra = intent.getStringExtra("ss");
            int intExtra = intent.getIntExtra("phone", 0);
            int intExtra2 = intent.getIntExtra("subscription", -1);
            if ("ABSENT".equals(stringExtra)) {
                if ("PERM_DISABLED".equals(intent.getStringExtra("reason"))) {
                    state = IccCardConstants.State.PERM_DISABLED;
                } else {
                    state = IccCardConstants.State.ABSENT;
                }
            } else if ("READY".equals(stringExtra)) {
                state = IccCardConstants.State.READY;
            } else if ("LOCKED".equals(stringExtra)) {
                String stringExtra2 = intent.getStringExtra("reason");
                if ("PIN".equals(stringExtra2)) {
                    state = IccCardConstants.State.PIN_REQUIRED;
                } else if ("PUK".equals(stringExtra2)) {
                    state = IccCardConstants.State.PUK_REQUIRED;
                } else if (KeyguardFeatureOption.isSupportEsimCard() && "PERM_DISABLED".equals(stringExtra2)) {
                    state = IccCardConstants.State.PERM_DISABLED;
                } else {
                    state = IccCardConstants.State.UNKNOWN;
                }
            } else if ("NETWORK".equals(stringExtra)) {
                state = IccCardConstants.State.NETWORK_LOCKED;
            } else if ("CARD_IO_ERROR".equals(stringExtra)) {
                state = IccCardConstants.State.CARD_IO_ERROR;
            } else if ("LOADED".equals(stringExtra) || "IMSI".equals(stringExtra)) {
                state = IccCardConstants.State.READY;
            } else {
                state = IccCardConstants.State.UNKNOWN;
            }
            return new SimData(state, intExtra, intExtra2);
        }

        public String toString() {
            return "SimData{state=" + this.simState + ",slotId=" + this.slotId + ",subId=" + this.subId + "}";
        }
    }

    public static class BatteryStatus {
        public static final int CHARGING_FAST = 2;
        public static final int CHARGING_REGULAR = 1;
        public static final int CHARGING_SLOWLY = 0;
        public static final int CHARGING_UNKNOWN = -1;
        public final int health;
        public final int level;
        public final int maxChargingWattage;
        public final int plugged;
        public final int status;

        public BatteryStatus(int i, int i2, int i3, int i4, int i5) {
            this.status = i;
            this.level = i2;
            this.plugged = i3;
            this.health = i4;
            this.maxChargingWattage = i5;
        }

        public boolean isPluggedIn() {
            int i = this.plugged;
            return i == 1 || i == 2 || i == 4;
        }

        public boolean isPluggedInWired() {
            int i = this.plugged;
            return i == 1 || i == 2;
        }

        public boolean isCharged() {
            return this.status == 5;
        }

        public boolean isBatteryLow() {
            return this.level < 20;
        }

        public final int getChargingSpeed(int i, int i2) {
            int i3 = this.maxChargingWattage;
            if (i3 <= 0) {
                return -1;
            }
            if (i3 < i) {
                return 0;
            }
            return i3 > i2 ? 2 : 1;
        }

        public String toString() {
            return "BatteryStatus{status=" + this.status + ",level=" + this.level + ",plugged=" + this.plugged + ",health=" + this.health + ",maxChargingWattage=" + this.maxChargingWattage + "}";
        }
    }

    public static class ColorBatteryStatus extends BatteryStatus {
        private static final int BATTERY_CONNECTED_NOT_GOOD = 32;
        private final int mReverseChargeType;
        private final int mShiftPrompt;
        public final int notifyCode;

        public ColorBatteryStatus(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
            super(i, i2, i3, i4, i5);
            this.notifyCode = i6;
            this.mReverseChargeType = i7;
            this.mShiftPrompt = i8;
        }

        public boolean isConnectNotGood() {
            return this.notifyCode == 32;
        }

        public boolean isWirelessReverseCharge() {
            return this.mReverseChargeType == 1;
        }

        public boolean isWirelessShiftPrompt() {
            return this.mShiftPrompt == 1;
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitor.BatteryStatus
        public String toString() {
            return "BatteryStatus{status=" + this.status + ",level=" + this.level + ",plugged=" + this.plugged + ",health=" + this.health + ",maxChargingWattage=" + this.maxChargingWattage + ",notifyCode=" + this.notifyCode + ", mReverseChargeType=" + this.mReverseChargeType + ",mShiftPrompt=" + this.mShiftPrompt + "}";
        }
    }

    public static class StrongAuthTracker extends LockPatternUtils.StrongAuthTracker {
        private final Consumer<Integer> mStrongAuthRequiredChangedCallback;

        public StrongAuthTracker(Context context, Consumer<Integer> consumer) {
            super(context);
            this.mStrongAuthRequiredChangedCallback = consumer;
        }

        public boolean isUnlockingWithBiometricAllowed() {
            return isBiometricAllowedForUser(KeyguardUpdateMonitor.getCurrentUser());
        }

        public boolean hasUserAuthenticatedSinceBoot() {
            return (getStrongAuthForUser(KeyguardUpdateMonitor.getCurrentUser()) & 1) == 0;
        }

        public void onStrongAuthRequiredChanged(int i) {
            this.mStrongAuthRequiredChangedCallback.accept(Integer.valueOf(i));
        }
    }

    public static KeyguardUpdateMonitor getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new KeyguardUpdateMonitor(context);
        }
        return sInstance;
    }

    protected void handleStartedWakingUp() {
        Trace.traceBegin(8L, "KeyguardUpdateMonitor#handleStartedWakingUp");
        if (!KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            updateBiometricListeningState();
        } else if (this.mKeyguardOccluded && !OnScreenFingerprintControl.getInstanace(this.mContext).isTouchDownNow()) {
            cancelFingerprint("avoid flash fingerprint icon");
        }
        int size = this.mCallbacks.size();
        for (int i = 0; i < size; i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onStartedWakingUp();
            }
        }
        Trace.traceEnd(8L);
    }

    protected void handleStartedGoingToSleep(int i) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (i != 4) {
                clearBiometricRecognized();
            }
            getInstance(this.mContext).getKeyguardUpdateMonitorExt().setWakeupReason("");
        } else {
            clearBiometricRecognized();
        }
        int size = this.mCallbacks.size();
        for (int i2 = 0; i2 < size; i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onStartedGoingToSleep(i);
            }
        }
        this.mGoingToSleep = true;
        if (!KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            updateBiometricListeningState(true);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mHasWakingUp = false;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mQsExpanded = false;
            this.mBouncerShowImmediately = false;
            this.mShowMagazine = false;
            this.mLockShade = false;
            this.mExeDismiss = false;
            this.mAffordanceSwiping = false;
        }
    }

    protected void handleFinishedGoingToSleep(int i) {
        this.mGoingToSleep = false;
        int size = this.mCallbacks.size();
        for (int i2 = 0; i2 < size; i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onFinishedGoingToSleep(i);
            }
        }
        updateBiometricListeningState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenTurnedOn() {
        int size = this.mCallbacks.size();
        for (int i = 0; i < size; i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onScreenTurnedOn();
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (isFaceDetectionRunning()) {
                this.mFingerprintHandler.postDelayed(new Runnable() { // from class: com.android.keyguard.-$$Lambda$rWebVh3ytZ0BAihax8ie2HflMp0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.updateFingerprintListeningState();
                    }
                }, 100L);
            } else {
                updateFingerprintListeningState();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenTurnedOff() {
        this.mLockIconPressed = false;
        this.mHardwareFingerprintUnavailableRetryCount = 0;
        this.mHardwareFaceUnavailableRetryCount = 0;
        setPasswordLockCheckedSuccess(false);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mFaceCameraOccupiedRetryCount = 0;
        }
        int size = this.mCallbacks.size();
        for (int i = 0; i < size; i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onScreenTurnedOff();
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardFeatureOption.isSupportOnScreenFingerprint() && BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable()) {
            KeyguardThreadUtil.getWorkHandler().post(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.12
                @Override // java.lang.Runnable
                public void run() {
                    boolean zIsInLockTaskMode;
                    if (LockTaskModeObserver.getInstance().isLockTaskMode()) {
                        try {
                            zIsInLockTaskMode = ActivityManager.getService().isInLockTaskMode();
                        } catch (Exception unused) {
                            zIsInLockTaskMode = false;
                        }
                    } else {
                        zIsInLockTaskMode = false;
                    }
                    if (KeyguardUpdateMonitor.this.mIsInLockTaskMode != zIsInLockTaskMode) {
                        KeyguardUpdateMonitor.this.mIsInLockTaskMode = zIsInLockTaskMode;
                        KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "updateFingerprintListeningState for locktaskmode change " + KeyguardUpdateMonitor.this.mIsInLockTaskMode);
                        KeyguardUpdateMonitor.this.updateFingerprintListeningState();
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDreamingStateChanged(int i) {
        int size = this.mCallbacks.size();
        this.mIsDreaming = i == 1;
        for (int i2 = 0; i2 < size; i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onDreamingStateChanged(this.mIsDreaming);
            }
        }
        updateBiometricListeningState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserInfoChanged(int i) {
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onUserInfoChanged(i);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserUnlocked() {
        this.mNeedsSlowUnlockTransition = resolveNeedsSlowUnlockTransition();
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onUserUnlocked();
            }
        }
    }

    @VisibleForTesting
    protected KeyguardUpdateMonitor(Context context) {
        this.mContext = context;
        this.mSubscriptionManager = SubscriptionManager.from(context);
        this.mStrongAuthTracker = new StrongAuthTracker(context, new Consumer() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$-GZaxeQabrHzh5b8rORPTQGQVD8
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.notifyStrongAuthStateChanged(((Integer) obj).intValue());
            }
        });
        initBiometricWorkThread();
        if (!this.mDeviceProvisioned) {
            watchForDeviceProvisioning();
        }
        this.mBatteryStatus = new ColorBatteryStatus(1, 100, 0, 0, 0, 0, 0, 0);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.TIME_TICK");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        intentFilter.addAction("android.intent.action.AIRPLANE_MODE");
        intentFilter.addAction("android.intent.action.SIM_STATE_CHANGED");
        intentFilter.addAction("android.intent.action.SERVICE_STATE");
        intentFilter.addAction("android.intent.action.PHONE_STATE");
        intentFilter.addAction("android.media.RINGER_MODE_CHANGED");
        intentFilter.addAction("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED");
        intentFilter.addAction(OPPO_ACTION_FINGERPRINT_RESET_PWD_SUCCESS);
        context.registerReceiver(this.mBroadcastReceiver, intentFilter, null, this.mHandler);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.setPriority(1000);
        intentFilter2.addAction("android.intent.action.BOOT_COMPLETED");
        context.registerReceiver(this.mBroadcastReceiver, intentFilter2, null, this.mHandler);
        IntentFilter intentFilter3 = new IntentFilter();
        intentFilter3.addAction("android.intent.action.USER_INFO_CHANGED");
        intentFilter3.addAction("android.app.action.NEXT_ALARM_CLOCK_CHANGED");
        intentFilter3.addAction(ACTION_FACE_UNLOCK_STARTED);
        intentFilter3.addAction(ACTION_FACE_UNLOCK_STOPPED);
        intentFilter3.addAction("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED");
        intentFilter3.addAction("android.intent.action.USER_UNLOCKED");
        intentFilter3.addAction("oppo.intent.action.SKIN_CHANGED");
        context.registerReceiverAsUser(this.mBroadcastAllReceiver, UserHandle.ALL, intentFilter3, null, this.mHandler);
        this.mSubscriptionManager.addOnSubscriptionsChangedListener(this.mSubscriptionListener);
        try {
            ActivityManager.getService().registerUserSwitchObserver(new UserSwitchObserver() { // from class: com.android.keyguard.KeyguardUpdateMonitor.13
                public void onUserSwitching(int i, IRemoteCallback iRemoteCallback) {
                    KeyguardUpdateMonitor.this.mHandler.sendMessageAtFrontOfQueue(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_USER_SWITCHING, i, 0, iRemoteCallback));
                }

                public void onUserSwitchComplete(int i) throws RemoteException {
                    KeyguardUpdateMonitor.this.mHandler.sendMessage(KeyguardUpdateMonitor.this.mHandler.obtainMessage(KeyguardUpdateMonitor.MSG_USER_SWITCH_COMPLETE, i, 0));
                }
            }, TAG);
        } catch (RemoteException e) {
            e.rethrowAsRuntimeException();
        }
        this.mTrustManager = (TrustManager) context.getSystemService("trust");
        this.mTrustManager.registerTrustListener(this);
        this.mLockPatternUtils = new LockPatternUtils(context);
        this.mLockPatternUtils.registerStrongAuthTracker(this.mStrongAuthTracker);
        this.mDreamManager = IDreamManager.Stub.asInterface(ServiceManager.getService("dreams"));
        if (this.mContext.getPackageManager().hasSystemFeature("android.hardware.fingerprint")) {
            this.mFpm = (FingerprintManager) context.getSystemService("fingerprint");
        }
        if (this.mContext.getPackageManager().hasSystemFeature("android.hardware.biometrics.face")) {
            this.mFaceManager = (FaceManager) context.getSystemService("face");
        }
        if (this.mFpm != null || this.mFaceManager != null) {
            this.mBiometricManager = (BiometricManager) context.getSystemService(BiometricManager.class);
        }
        updateBiometricListeningState();
        FingerprintManager fingerprintManager = this.mFpm;
        if (fingerprintManager != null) {
            fingerprintManager.addLockoutResetCallback(this.mFingerprintLockoutResetCallback);
        }
        FaceManager faceManager = this.mFaceManager;
        if (faceManager != null) {
            faceManager.addLockoutResetCallback(this.mFaceLockoutResetCallback);
        }
        ActivityManagerWrapper.getInstance().registerTaskStackListener(this.mTaskStackListener);
        this.mUserManager = (UserManager) context.getSystemService(UserManager.class);
        this.mIsPrimaryUser = this.mUserManager.isPrimaryUser();
        this.mDevicePolicyManager = (DevicePolicyManager) context.getSystemService(DevicePolicyManager.class);
        this.mLogoutEnabled = this.mDevicePolicyManager.isLogoutEnabled();
        updateAirplaneModeState();
        initKeyguardUpdateMonitorExt();
    }

    private void updateAirplaneModeState() {
        if (!WirelessUtils.isAirplaneModeOn(this.mContext) || this.mHandler.hasMessages(MSG_AIRPLANE_MODE_CHANGED)) {
            return;
        }
        this.mHandler.sendEmptyMessage(MSG_AIRPLANE_MODE_CHANGED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBiometricListeningState() {
        KgdLogUtil.normal(TAG, "updateBiometricListeningState");
        updateBiometricListeningState(false);
    }

    private void updateBiometricListeningState(boolean z) {
        updateFingerprintListeningState(z);
        updateFaceListeningState();
    }

    private void updateFingerprintListeningState(boolean z) {
        boolean z2 = true;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            removeFingerprintMsg();
            if (z) {
                setIgnoreKeyguardShowing(true);
                Message messageObtainMessage = this.mFingerprintHandler.obtainMessage(400);
                messageObtainMessage.arg1 = 1;
                this.mFingerprintHandler.sendMessage(messageObtainMessage);
                return;
            }
            this.mFingerprintHandler.sendEmptyMessage(400);
            return;
        }
        if (this.mHandler.hasMessages(336)) {
            return;
        }
        this.mHandler.removeCallbacks(this.mRetryFingerprintAuthentication);
        boolean zShouldListenForFingerprint = shouldListenForFingerprint();
        int i = this.mFingerprintRunningState;
        if (i != 1 && i != 3) {
            z2 = false;
        }
        if (z2 && !zShouldListenForFingerprint) {
            stopListeningForFingerprint();
        } else {
            if (z2 || !zShouldListenForFingerprint) {
                return;
            }
            startListeningForFingerprint();
        }
    }

    public void updateFingerprintListeningState() {
        updateFingerprintListeningState(false);
    }

    public void onAuthInterruptDetected(boolean z) {
        Log.d(TAG, "onAuthInterruptDetected(" + z + NavigationBarInflaterView.KEY_CODE_END);
        if (this.mAuthInterruptActive == z) {
            return;
        }
        this.mAuthInterruptActive = z;
        updateFaceListeningState();
    }

    public void requestFaceAuth() {
        Log.d(TAG, "requestFaceAuth()");
        updateFaceListeningState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFaceListeningState() {
        if (ColorOSFeatureOption.isColorOSStyle() || this.mHandler.hasMessages(336)) {
            return;
        }
        this.mHandler.removeCallbacks(this.mRetryFaceAuthentication);
        boolean zShouldListenForFace = shouldListenForFace();
        if (this.mFaceRunningState == 1 && !zShouldListenForFace) {
            stopListeningForFace();
        } else {
            if (this.mFaceRunningState == 1 || !zShouldListenForFace) {
                return;
            }
            startListeningForFace();
        }
    }

    private boolean shouldListenForFingerprintAssistant() {
        return this.mAssistantVisible && this.mKeyguardOccluded && !this.mUserFingerprintAuthenticated.get(getCurrentUser(), false) && !this.mUserHasTrust.get(getCurrentUser(), false);
    }

    private boolean shouldListenForFaceAssistant() {
        return this.mAssistantVisible && this.mKeyguardOccluded && !this.mUserFaceAuthenticated.get(getCurrentUser(), false) && !this.mUserHasTrust.get(getCurrentUser(), false);
    }

    private boolean shouldListenForFingerprint() {
        return (this.mKeyguardIsVisible || !this.mDeviceInteractive || ((this.mBouncer && !this.mKeyguardGoingAway) || this.mGoingToSleep || shouldListenForFingerprintAssistant() || (this.mKeyguardOccluded && this.mIsDreaming))) && !this.mSwitchingUser && !isFingerprintDisabled(getCurrentUser()) && !(this.mKeyguardGoingAway && this.mDeviceInteractive) && this.mIsPrimaryUser;
    }

    private boolean shouldListenForFace() {
        boolean z = this.mKeyguardIsVisible && this.mDeviceInteractive && !this.mGoingToSleep;
        int currentUser = getCurrentUser();
        StringBuilder sb = new StringBuilder();
        sb.append("shouldListenForFace, mBouncer=");
        sb.append(this.mBouncer);
        sb.append(",mAuthInterruptActive=");
        sb.append(this.mAuthInterruptActive);
        sb.append(",mKeyguardIsVisible=");
        sb.append(this.mKeyguardIsVisible);
        sb.append(",mDeviceInteractive=");
        sb.append(this.mDeviceInteractive);
        sb.append(",!mGoingToSleep=");
        sb.append(!this.mGoingToSleep);
        sb.append(",shouldListenForFaceAssistant=");
        sb.append(shouldListenForFaceAssistant());
        sb.append(",!mSwitchingUser=");
        sb.append(!this.mSwitchingUser);
        sb.append(",!getUserCanSkipBouncer=");
        sb.append(!getUserCanSkipBouncer(currentUser));
        sb.append(",!isFaceDisabled=");
        sb.append(!isFaceDisabled(currentUser));
        sb.append(",!mKeyguardGoingAway=");
        sb.append(!this.mKeyguardGoingAway);
        sb.append(",mFaceSettingEnabledForUser=");
        sb.append(this.mFaceSettingEnabledForUser);
        sb.append(",mIsPrimaryUser=");
        sb.append(this.mIsPrimaryUser);
        KgdLogUtil.normal(TAG, sb.toString());
        return ((!this.mBouncer && !this.mAuthInterruptActive && !z && !shouldListenForFaceAssistant()) || this.mSwitchingUser || getUserCanSkipBouncer(currentUser) || isFaceDisabled(currentUser) || this.mKeyguardGoingAway || !this.mFaceSettingEnabledForUser || this.mLockIconPressed || !this.mUserManager.isUserUnlocked(currentUser) || !this.mIsPrimaryUser) ? false : true;
    }

    public void onLockIconPressed() {
        this.mLockIconPressed = true;
        this.mUserFaceAuthenticated.put(getCurrentUser(), false);
        updateFaceListeningState();
    }

    private void startListeningForFingerprint() {
        int i = this.mFingerprintRunningState;
        if (i == 2) {
            setFingerprintRunningState(3);
            return;
        }
        if (i == 3) {
            return;
        }
        Log.v(TAG, "startListeningForFingerprint()");
        int currentUser = getCurrentUser();
        if (isUnlockWithFingerprintPossible(currentUser)) {
            CancellationSignal cancellationSignal = this.mFingerprintCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
            }
            this.mFingerprintCancelSignal = new CancellationSignal();
            this.mFpm.authenticate(null, this.mFingerprintCancelSignal, 0, this.mFingerprintAuthenticationCallback, null, currentUser);
            setFingerprintRunningState(1);
        }
    }

    private void startListeningForFace() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            startListeningForFaceUnlock(7);
            return;
        }
        if (this.mFaceRunningState == 2) {
            setFaceRunningState(3);
            return;
        }
        Log.v(TAG, "startListeningForFace()");
        int currentUser = getCurrentUser();
        if (isUnlockWithFacePossible(currentUser)) {
            CancellationSignal cancellationSignal = this.mFaceCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
            }
            this.mFaceCancelSignal = new CancellationSignal();
            this.mFaceManager.authenticate((CryptoObject) null, this.mFaceCancelSignal, 0, this.mFaceAuthenticationCallback, (Handler) null, currentUser);
            setFaceRunningState(1);
        }
    }

    public boolean isUnlockingWithBiometricsPossible(int i) {
        return isUnlockWithFacePossible(i) || isUnlockWithFingerprintPossible(i);
    }

    public boolean isUnlockWithFingerprintPossible(int i) {
        FingerprintManager fingerprintManager = this.mFpm;
        return fingerprintManager != null && fingerprintManager.isHardwareDetected() && !isFingerprintDisabled(i) && this.mFpm.getEnrolledFingerprints(i).size() > 0;
    }

    public boolean isUnlockWithFacePossible(int i) {
        KgdLogUtil.normal(TAG, "isUnlockWithFacePossible, mSwitchingUser=" + this.mSwitchingUser + ",UserCanSkipBouncer=" + getUserCanSkipBouncer(i) + ",isFaceDisabled=" + isFaceDisabled(i) + ",mIsPrimaryUser=" + this.mIsPrimaryUser);
        FaceManager faceManager = this.mFaceManager;
        return faceManager != null && faceManager.isHardwareDetected() && !isFaceDisabled(i) && this.mFaceManager.hasEnrolledTemplates(i);
    }

    private void stopListeningForFingerprint() {
        Log.v(TAG, "stopListeningForFingerprint()");
        if (this.mFingerprintRunningState == 1) {
            CancellationSignal cancellationSignal = this.mFingerprintCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
                this.mFingerprintCancelSignal = null;
            }
            setFingerprintRunningState(2);
        }
        if (this.mFingerprintRunningState == 3) {
            setFingerprintRunningState(2);
        }
    }

    private void stopListeningForFace() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            stopListeningForFaceUnlock(true);
            return;
        }
        Log.v(TAG, "stopListeningForFace()");
        if (this.mFaceRunningState == 1) {
            CancellationSignal cancellationSignal = this.mFaceCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
                this.mFaceCancelSignal = null;
            }
            setFaceRunningState(2);
        }
        if (this.mFaceRunningState == 3) {
            setFaceRunningState(2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isDeviceProvisionedInSettingsDb() {
        return Settings.Global.getInt(this.mContext.getContentResolver(), "device_provisioned", 0) != 0;
    }

    private void watchForDeviceProvisioning() {
        this.mDeviceProvisionedObserver = new ContentObserver(this.mHandler) { // from class: com.android.keyguard.KeyguardUpdateMonitor.14
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                super.onChange(z);
                KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.this;
                keyguardUpdateMonitor.mDeviceProvisioned = keyguardUpdateMonitor.isDeviceProvisionedInSettingsDb();
                if (KeyguardUpdateMonitor.this.mDeviceProvisioned) {
                    KeyguardUpdateMonitor.this.mHandler.sendEmptyMessage(KeyguardUpdateMonitor.MSG_DEVICE_PROVISIONED);
                }
                Log.d(KeyguardUpdateMonitor.TAG, "DEVICE_PROVISIONED state = " + KeyguardUpdateMonitor.this.mDeviceProvisioned);
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("device_provisioned"), false, this.mDeviceProvisionedObserver);
        boolean zIsDeviceProvisionedInSettingsDb = isDeviceProvisionedInSettingsDb();
        if (zIsDeviceProvisionedInSettingsDb != this.mDeviceProvisioned) {
            this.mDeviceProvisioned = zIsDeviceProvisionedInSettingsDb;
            if (this.mDeviceProvisioned) {
                this.mHandler.sendEmptyMessage(MSG_DEVICE_PROVISIONED);
            }
        }
    }

    public void setHasLockscreenWallpaper(boolean z) {
        checkIsHandlerThread();
        if (z != this.mHasLockscreenWallpaper) {
            this.mHasLockscreenWallpaper = z;
            for (int size = this.mCallbacks.size() - 1; size >= 0; size--) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(size).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onHasLockscreenWallpaperChanged(z);
                }
            }
        }
    }

    public boolean hasLockscreenWallpaper() {
        return this.mHasLockscreenWallpaper;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDevicePolicyManagerStateChanged() {
        updateFingerprintListeningState();
        for (int size = this.mCallbacks.size() - 1; size >= 0; size--) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(size).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onDevicePolicyManagerStateChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserSwitching(int i, IRemoteCallback iRemoteCallback) {
        Trace.traceBegin(8L, "handleUserSwitching userId " + i);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardFeatureOption.updateGlobalThemeFeature(this.mContext);
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onUserSwitching(i);
            }
        }
        try {
            iRemoteCallback.sendResult((Bundle) null);
        } catch (RemoteException unused) {
        }
        Trace.traceEnd(8L);
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            OnScreenFingerprintControl.getInstanace(this.mContext).registerOpticalFpListener();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserSwitchComplete(int i) {
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onUserSwitchComplete(i);
            }
        }
        setSwitchingUser(false);
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceUnlockByScreenOn() && this.mHasWakingUp) {
            startListeningForFaceUnlock(9);
        }
    }

    public void dispatchBootCompleted() {
        this.mHandler.sendEmptyMessage(MSG_BOOT_COMPLETED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBootCompleted() {
        if (this.mBootCompleted) {
            return;
        }
        this.mBootCompleted = true;
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onBootCompleted();
            }
        }
    }

    public boolean hasBootCompleted() {
        return this.mBootCompleted;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceProvisioned() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onDeviceProvisioned();
            }
        }
        if (this.mDeviceProvisionedObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mDeviceProvisionedObserver);
            this.mDeviceProvisionedObserver = null;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardVerifyManager.getInstance(this.mContext).setSystemRebootWhenSetupWizardFinish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePhoneStateChanged(String str) {
        Log.d(TAG, "handlePhoneStateChanged(" + str + NavigationBarInflaterView.KEY_CODE_END);
        if (TelephonyManager.EXTRA_STATE_IDLE.equals(str)) {
            this.mPhoneState = 0;
        } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(str)) {
            this.mPhoneState = 2;
        } else if (TelephonyManager.EXTRA_STATE_RINGING.equals(str)) {
            this.mPhoneState = 1;
        }
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onPhoneStateChanged(this.mPhoneState);
            }
        }
    }

    public void setStatusBarStateController(StatusBarStateController statusBarStateController) {
        statusBarStateController.addCallback(this.mStateListener);
    }

    public void rmStatusBarStateController(StatusBarStateController statusBarStateController) {
        statusBarStateController.removeCallback(this.mStateListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRingerModeChange(int i) {
        Log.d(TAG, "handleRingerModeChange(" + i + NavigationBarInflaterView.KEY_CODE_END);
        this.mRingMode = i;
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onRingerModeChanged(i);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTimeUpdate() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardStatistic.onTimeChanged(this.mContext);
            OnScreenFpStatistic.onTimeChanged(this.mContext);
        }
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTimeChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTimeZoneUpdate(String str) {
        Log.d(TAG, "handleTimeZoneUpdate");
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardStatistic.onTimeChanged(this.mContext);
            OnScreenFpStatistic.onTimeChanged(this.mContext);
        }
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTimeZoneChanged(TimeZone.getTimeZone(str));
                keyguardUpdateMonitorCallback.onTimeChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryUpdate(BatteryStatus batteryStatus) {
        boolean zIsBatteryUpdateInteresting = isBatteryUpdateInteresting(this.mBatteryStatus, batteryStatus);
        this.mBatteryStatus = batteryStatus;
        if (zIsBatteryUpdateInteresting) {
            for (int i = 0; i < this.mCallbacks.size(); i++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onRefreshBatteryInfo(batteryStatus);
                }
            }
        }
    }

    @VisibleForTesting
    void updateTelephonyCapable(boolean z) {
        if (z == this.mTelephonyCapable) {
            return;
        }
        this.mTelephonyCapable = z;
        Iterator<WeakReference<KeyguardUpdateMonitorCallback>> it = this.mCallbacks.iterator();
        while (it.hasNext()) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = it.next().get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onTelephonyCapable(this.mTelephonyCapable);
            }
        }
    }

    @VisibleForTesting
    void handleSimStateChange(int i, int i2, IccCardConstants.State state) {
        boolean z;
        checkIsHandlerThread();
        Log.d(TAG, "handleSimStateChange(subId=" + i + ", slotId=" + i2 + ", state=" + state + NavigationBarInflaterView.KEY_CODE_END);
        boolean z2 = true;
        if (SubscriptionManager.isValidSubscriptionId(i)) {
            z = false;
        } else {
            Log.w(TAG, "invalid subId in handleSimStateChange()");
            if (state == IccCardConstants.State.ABSENT) {
                updateTelephonyCapable(true);
                for (SimData simData : this.mSimDatas.values()) {
                    if (simData.slotId == i2) {
                        simData.simState = IccCardConstants.State.ABSENT;
                    }
                }
                z = true;
            } else {
                if (state != IccCardConstants.State.CARD_IO_ERROR) {
                    return;
                }
                updateTelephonyCapable(true);
                z = false;
            }
        }
        SimData simData2 = this.mSimDatas.get(Integer.valueOf(i));
        if (simData2 == null) {
            this.mSimDatas.put(Integer.valueOf(i), new SimData(state, i2, i));
        } else {
            if (simData2.simState == state && simData2.subId == i && simData2.slotId == i2) {
                z2 = false;
            }
            simData2.simState = state;
            simData2.subId = i;
            simData2.slotId = i2;
        }
        SimStateHelper.getInstance(this.mContext).handleSimStateChanged(i, i2, state);
        if ((z2 || z) && state != IccCardConstants.State.UNKNOWN) {
            for (int i3 = 0; i3 < this.mCallbacks.size(); i3++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i3).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onSimStateChanged(i, i2, state);
                }
            }
        }
    }

    @VisibleForTesting
    void handleServiceStateChange(int i, ServiceState serviceState) {
        KgdLogUtil.normal(TAG, "handleServiceStateChange(subId=" + i);
        int i2 = 0;
        if (!SubscriptionManager.isValidSubscriptionId(i)) {
            Log.w(TAG, "invalid subId in handleServiceStateChange()");
            if (ColorOSFeatureOption.isColorOSStyle()) {
                while (i2 < this.mCallbacks.size()) {
                    KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
                    if (keyguardUpdateMonitorCallback != null) {
                        keyguardUpdateMonitorCallback.onRefreshCarrierInfo();
                    }
                    i2++;
                }
                return;
            }
            return;
        }
        updateTelephonyCapable(true);
        this.mServiceStates.put(Integer.valueOf(i), serviceState);
        while (i2 < this.mCallbacks.size()) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback2 = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback2 != null) {
                keyguardUpdateMonitorCallback2.onRefreshCarrierInfo();
                keyguardUpdateMonitorCallback2.onServiceStateChanged(i, serviceState);
            }
            i2++;
        }
    }

    public boolean isKeyguardVisible() {
        return this.mKeyguardIsVisible;
    }

    public void onKeyguardVisibilityChanged(boolean z) {
        checkIsHandlerThread();
        Log.d(TAG, "onKeyguardVisibilityChanged(" + z + NavigationBarInflaterView.KEY_CODE_END);
        this.mKeyguardIsVisible = z;
        KeyguardVerifyManager.getInstance(this.mContext).handleKeyguardVisibilityChanged(z);
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onKeyguardVisibilityChangedRaw(z);
            }
        }
        updateBiometricListeningState();
        if (ColorOSFeatureOption.isColorOSStyle() && !z && this.mHasWakingUp) {
            stopListeningForFaceUnlock(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleKeyguardReset() {
        Log.d(TAG, "handleKeyguardReset");
        updateBiometricListeningState();
        this.mNeedsSlowUnlockTransition = resolveNeedsSlowUnlockTransition();
        setExeDismiss(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleKeyguardBouncerChanged(int i) {
        Log.d(TAG, "handleKeyguardBouncerChanged(" + i + NavigationBarInflaterView.KEY_CODE_END);
        boolean z = i == 1;
        this.mBouncer = z;
        if (ColorOSFeatureOption.isColorOSStyle() && !this.mBouncer) {
            this.mExeDismiss = false;
            this.mUserFaceAuthFailed.clear();
        }
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onKeyguardBouncerChanged(z);
            }
        }
        KeyguardTipsController.getInstance(this.mContext).displayKeyguardTips(-1);
        updateBiometricListeningState();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (this.mHasWakingUp) {
                if (this.mBouncer) {
                    startListeningForFaceUnlock(1);
                    return;
                } else {
                    stopListeningForFaceUnlock(true);
                    return;
                }
            }
            if (this.mBouncer && !KeyguardFeatureOption.isSupportMotorHardWare()) {
                startListeningForFaceUnlock(1);
            }
            KeyguardFaceUnlockHelper.getInstance(this.mContext).setPendingShowBouncer(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleReportEmergencyCallAction() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onEmergencyCallAction();
            }
        }
    }

    private boolean isBatteryUpdateInteresting(BatteryStatus batteryStatus, BatteryStatus batteryStatus2) {
        boolean zIsPluggedIn = batteryStatus2.isPluggedIn();
        boolean zIsPluggedIn2 = batteryStatus.isPluggedIn();
        boolean z = zIsPluggedIn2 && zIsPluggedIn && batteryStatus.status != batteryStatus2.status;
        if (zIsPluggedIn2 != zIsPluggedIn || z || batteryStatus.level != batteryStatus2.level) {
            return true;
        }
        if (zIsPluggedIn && batteryStatus2.maxChargingWattage != batteryStatus.maxChargingWattage) {
            return true;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && (batteryStatus2 instanceof ColorBatteryStatus) && (batteryStatus instanceof ColorBatteryStatus)) {
            if (KeyguardFeatureOption.isSupportWirelessCharging()) {
                if (batteryStatus.plugged != batteryStatus2.plugged) {
                    return true;
                }
                ColorBatteryStatus colorBatteryStatus = (ColorBatteryStatus) batteryStatus2;
                ColorBatteryStatus colorBatteryStatus2 = (ColorBatteryStatus) batteryStatus;
                if (colorBatteryStatus.isWirelessReverseCharge() != colorBatteryStatus2.isWirelessReverseCharge() || colorBatteryStatus.isWirelessShiftPrompt() != colorBatteryStatus2.isWirelessShiftPrompt()) {
                    return true;
                }
            }
            if (((ColorBatteryStatus) batteryStatus2).notifyCode != ((ColorBatteryStatus) batteryStatus).notifyCode) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: removeCallback, reason: merged with bridge method [inline-methods] */
    public void lambda$removeCallback$3$KeyguardUpdateMonitor(final KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Log.wtf(TAG, "must call on mHandler's thread " + this.mHandler.getLooper().getThread() + ", not " + Thread.currentThread());
            this.mHandler.post(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$3oiVaMlREZWG4EOVd5AA5XtANn8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$removeCallback$3$KeyguardUpdateMonitor(keyguardUpdateMonitorCallback);
                }
            });
            return;
        }
        checkIsHandlerThread();
        Log.v(TAG, "*** unregister callback for " + keyguardUpdateMonitorCallback);
        for (int size = this.mCallbacks.size() + (-1); size >= 0; size--) {
            if (this.mCallbacks.get(size).get() == keyguardUpdateMonitorCallback) {
                this.mCallbacks.remove(size);
            }
        }
    }

    /* JADX INFO: renamed from: registerCallback, reason: merged with bridge method [inline-methods] */
    public void lambda$registerCallback$4$KeyguardUpdateMonitor(final KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Log.wtf(TAG, "must call on mHandler's thread " + this.mHandler.getLooper().getThread() + ", not " + Thread.currentThread());
            this.mHandler.post(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$tFbXtW0pVXslNQYIZwhnVUebN-c
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$registerCallback$4$KeyguardUpdateMonitor(keyguardUpdateMonitorCallback);
                }
            });
            return;
        }
        checkIsHandlerThread();
        Log.v(TAG, "*** register callback for " + keyguardUpdateMonitorCallback);
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            if (this.mCallbacks.get(i).get() == keyguardUpdateMonitorCallback) {
                Log.e(TAG, "Object tried to add another callback", new Exception("Called by"));
                return;
            }
        }
        this.mCallbacks.add(new WeakReference<>(keyguardUpdateMonitorCallback));
        lambda$removeCallback$3$KeyguardUpdateMonitor(null);
        sendUpdates(keyguardUpdateMonitorCallback);
    }

    public boolean isSwitchingUser() {
        return this.mSwitchingUser;
    }

    public void setSwitchingUser(boolean z) {
        this.mSwitchingUser = z;
        this.mHandler.post(this.mUpdateBiometricListeningState);
    }

    private void sendUpdates(KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback) {
        keyguardUpdateMonitorCallback.onRefreshBatteryInfo(this.mBatteryStatus);
        keyguardUpdateMonitorCallback.onTimeChanged();
        keyguardUpdateMonitorCallback.onRingerModeChanged(this.mRingMode);
        keyguardUpdateMonitorCallback.onPhoneStateChanged(this.mPhoneState);
        keyguardUpdateMonitorCallback.onRefreshCarrierInfo();
        keyguardUpdateMonitorCallback.onClockVisibilityChanged();
        keyguardUpdateMonitorCallback.onKeyguardVisibilityChangedRaw(this.mKeyguardIsVisible);
        keyguardUpdateMonitorCallback.onTelephonyCapable(this.mTelephonyCapable);
        Iterator<Map.Entry<Integer, SimData>> it = this.mSimDatas.entrySet().iterator();
        while (it.hasNext()) {
            SimData value = it.next().getValue();
            keyguardUpdateMonitorCallback.onSimStateChanged(value.subId, value.slotId, value.simState);
        }
    }

    public void sendKeyguardReset() {
        this.mHandler.obtainMessage(MSG_KEYGUARD_RESET).sendToTarget();
    }

    public void sendKeyguardBouncerChanged(boolean z) {
        Log.d(TAG, "sendKeyguardBouncerChanged(" + z + NavigationBarInflaterView.KEY_CODE_END);
        Message messageObtainMessage = this.mHandler.obtainMessage(MSG_KEYGUARD_BOUNCER_CHANGED);
        messageObtainMessage.arg1 = z ? 1 : 0;
        messageObtainMessage.sendToTarget();
    }

    public void reportSimUnlocked(int i) {
        Log.v(TAG, "reportSimUnlocked(subId=" + i + NavigationBarInflaterView.KEY_CODE_END);
        handleSimStateChange(i, SubscriptionManager.getSlotIndex(i), IccCardConstants.State.READY);
    }

    public void reportEmergencyCallAction(boolean z) {
        if (!z) {
            this.mHandler.obtainMessage(MSG_REPORT_EMERGENCY_CALL_ACTION).sendToTarget();
        } else {
            checkIsHandlerThread();
            handleReportEmergencyCallAction();
        }
    }

    public boolean isDeviceProvisioned() {
        return this.mDeviceProvisioned;
    }

    public ServiceState getServiceState(int i) {
        return this.mServiceStates.get(Integer.valueOf(i));
    }

    public void clearBiometricRecognized() {
        this.mUserFingerprintAuthenticated.clear();
        this.mUserFaceAuthenticated.clear();
        this.mTrustManager.clearAllBiometricRecognized(BiometricSourceType.FINGERPRINT);
        this.mTrustManager.clearAllBiometricRecognized(BiometricSourceType.FACE);
        this.mUserFaceAuthFailed.clear();
    }

    public boolean isSimPinVoiceSecure() {
        return isSimPinSecure();
    }

    public boolean isSimPinSecure() {
        Iterator<SubscriptionInfo> it = getSubscriptionInfo(false).iterator();
        while (it.hasNext()) {
            if (isSimPinSecure(getSimState(it.next().getSubscriptionId()))) {
                return true;
            }
        }
        return false;
    }

    public IccCardConstants.State getSimState(int i) {
        if (this.mSimDatas.containsKey(Integer.valueOf(i))) {
            return this.mSimDatas.get(Integer.valueOf(i)).simState;
        }
        return IccCardConstants.State.UNKNOWN;
    }

    public boolean isOOS() {
        int phoneCount = TelephonyManager.getDefault().getPhoneCount();
        boolean z = true;
        for (int i = 0; i < phoneCount; i++) {
            int[] subId = SubscriptionManager.getSubId(i);
            if (subId != null && subId.length >= 1) {
                Log.d(TAG, "slot id:" + i + " subId:" + subId[0]);
                ServiceState serviceState = this.mServiceStates.get(Integer.valueOf(subId[0]));
                if (serviceState != null) {
                    if (serviceState.isEmergencyOnly()) {
                        z = false;
                    }
                    if (serviceState.getVoiceRegState() != 1 && serviceState.getVoiceRegState() != 3) {
                        z = false;
                    }
                    Log.d(TAG, "is emergency: " + serviceState.isEmergencyOnly());
                    Log.d(TAG, "voice state: " + serviceState.getVoiceRegState());
                } else {
                    Log.d(TAG, "state is NULL");
                }
            }
        }
        Log.d(TAG, "is Emergency supported: " + z);
        return z;
    }

    private boolean refreshSimState(int i, int i2) {
        IccCardConstants.State stateIntToState;
        int simState = TelephonyManager.from(this.mContext).getSimState(i2);
        try {
            stateIntToState = IccCardConstants.State.intToState(simState);
        } catch (IllegalArgumentException unused) {
            Log.w(TAG, "Unknown sim state: " + simState);
            stateIntToState = IccCardConstants.State.UNKNOWN;
        }
        SimData simData = this.mSimDatas.get(Integer.valueOf(i));
        boolean z = true;
        if (simData == null) {
            this.mSimDatas.put(Integer.valueOf(i), new SimData(stateIntToState, i2, i));
        } else {
            z = simData.simState != stateIntToState;
            simData.subId = i;
            simData.slotId = i2;
            simData.simState = stateIntToState;
        }
        if (z) {
            SimStateHelper.getInstance(this.mContext).refreshSimState(i, i2, stateIntToState);
        }
        return z;
    }

    public static boolean isSimPinSecure(IccCardConstants.State state) {
        return state == IccCardConstants.State.PIN_REQUIRED || state == IccCardConstants.State.PUK_REQUIRED || state == IccCardConstants.State.PERM_DISABLED;
    }

    public DisplayClientState getCachedDisplayClientState() {
        return this.mDisplayClientState;
    }

    public void dispatchStartedWakingUp() {
        synchronized (this) {
            this.mDeviceInteractive = true;
        }
        this.mHandler.sendEmptyMessage(MSG_STARTED_WAKING_UP);
    }

    public void dispatchStartedGoingToSleep(int i) {
        this.mIsDeviceSleeping = true;
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(MSG_STARTED_GOING_TO_SLEEP, i, 0));
    }

    public void dispatchFinishedGoingToSleep(int i) {
        synchronized (this) {
            this.mDeviceInteractive = false;
        }
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(320, i, 0));
    }

    public void dispatchScreenTurnedOn() {
        synchronized (this) {
            this.mScreenOn = true;
        }
        this.mIsDeviceSleeping = false;
        this.mHandler.sendEmptyMessage(MSG_SCREEN_TURNED_ON);
    }

    public void dispatchScreenTurnedOff() {
        synchronized (this) {
            this.mScreenOn = false;
        }
        this.mHandler.sendEmptyMessage(MSG_SCREEN_TURNED_OFF);
    }

    public void dispatchDreamingStarted() {
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(MSG_DREAMING_STATE_CHANGED, 1, 0));
    }

    public void dispatchDreamingStopped() {
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(MSG_DREAMING_STATE_CHANGED, 0, 0));
    }

    public boolean isDeviceInteractive() {
        return this.mDeviceInteractive;
    }

    public boolean isGoingToSleep() {
        return this.mGoingToSleep;
    }

    public int getNextSubIdForState(IccCardConstants.State state) {
        List<SubscriptionInfo> subscriptionInfo = getSubscriptionInfo(false);
        int i = -1;
        int i2 = Integer.MAX_VALUE;
        for (int i3 = 0; i3 < subscriptionInfo.size(); i3++) {
            int subscriptionId = subscriptionInfo.get(i3).getSubscriptionId();
            int slotIndex = SubscriptionManager.getSlotIndex(subscriptionId);
            if (state == getSimState(subscriptionId) && i2 > slotIndex) {
                i = subscriptionId;
                i2 = slotIndex;
            }
        }
        return i;
    }

    public SubscriptionInfo getSubscriptionInfoForSubId(int i) {
        List<SubscriptionInfo> subscriptionInfo = getSubscriptionInfo(false);
        for (int i2 = 0; i2 < subscriptionInfo.size(); i2++) {
            SubscriptionInfo subscriptionInfo2 = subscriptionInfo.get(i2);
            if (i == subscriptionInfo2.getSubscriptionId()) {
                return subscriptionInfo2;
            }
        }
        return null;
    }

    public boolean isLogoutEnabled() {
        return this.mLogoutEnabled;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLogoutEnabled() {
        checkIsHandlerThread();
        boolean zIsLogoutEnabled = this.mDevicePolicyManager.isLogoutEnabled();
        if (this.mLogoutEnabled != zIsLogoutEnabled) {
            this.mLogoutEnabled = zIsLogoutEnabled;
            for (int i = 0; i < this.mCallbacks.size(); i++) {
                KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
                if (keyguardUpdateMonitorCallback != null) {
                    keyguardUpdateMonitorCallback.onLogoutEnabledChanged();
                }
            }
        }
    }

    private void checkIsHandlerThread() {
        if (sDisableHandlerCheckForTesting || ColorOSFeatureOption.isColorOSStyle() || this.mHandler.getLooper().isCurrentThread()) {
            return;
        }
        Log.wtf(TAG, "must call on mHandler's thread " + this.mHandler.getLooper().getThread() + ", not " + Thread.currentThread());
    }

    @VisibleForTesting
    public static void disableHandlerCheckForTesting(Instrumentation instrumentation) {
        Preconditions.checkNotNull(instrumentation, "Must only call this method in tests!");
        sDisableHandlerCheckForTesting = true;
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("KeyguardUpdateMonitor state:");
        printWriter.println("  SIM States:");
        Iterator<SimData> it = this.mSimDatas.values().iterator();
        while (it.hasNext()) {
            printWriter.println("    " + it.next().toString());
        }
        printWriter.println("  Subs:");
        if (this.mSubscriptionInfo != null) {
            for (int i = 0; i < this.mSubscriptionInfo.size(); i++) {
                printWriter.println("    " + this.mSubscriptionInfo.get(i));
            }
        }
        printWriter.println("  Service states:");
        Iterator<Integer> it2 = this.mServiceStates.keySet().iterator();
        while (it2.hasNext()) {
            int iIntValue = it2.next().intValue();
            printWriter.println("    " + iIntValue + "=" + this.mServiceStates.get(Integer.valueOf(iIntValue)));
        }
        FingerprintManager fingerprintManager = this.mFpm;
        if (fingerprintManager != null && fingerprintManager.isHardwareDetected()) {
            int currentUser = ActivityManager.getCurrentUser();
            int strongAuthForUser = this.mStrongAuthTracker.getStrongAuthForUser(currentUser);
            printWriter.println("  Fingerprint state (user=" + currentUser + NavigationBarInflaterView.KEY_CODE_END);
            StringBuilder sb = new StringBuilder();
            sb.append("    allowed=");
            sb.append(isUnlockingWithBiometricAllowed());
            printWriter.println(sb.toString());
            printWriter.println("    auth'd=" + this.mUserFingerprintAuthenticated.get(currentUser));
            printWriter.println("    authSinceBoot=" + getStrongAuthTracker().hasUserAuthenticatedSinceBoot());
            printWriter.println("    disabled(DPM)=" + isFingerprintDisabled(currentUser));
            printWriter.println("    possible=" + isUnlockWithFingerprintPossible(currentUser));
            printWriter.println("    listening: actual=" + this.mFingerprintRunningState + " expected=" + (shouldListenForFingerprint() ? 1 : 0));
            StringBuilder sb2 = new StringBuilder();
            sb2.append("    strongAuthFlags=");
            sb2.append(Integer.toHexString(strongAuthForUser));
            printWriter.println(sb2.toString());
            printWriter.println("    trustManaged=" + getUserTrustIsManaged(currentUser));
        }
        FaceManager faceManager = this.mFaceManager;
        if (faceManager == null || !faceManager.isHardwareDetected()) {
            return;
        }
        int currentUser2 = ActivityManager.getCurrentUser();
        int strongAuthForUser2 = this.mStrongAuthTracker.getStrongAuthForUser(currentUser2);
        printWriter.println("  Face authentication state (user=" + currentUser2 + NavigationBarInflaterView.KEY_CODE_END);
        StringBuilder sb3 = new StringBuilder();
        sb3.append("    allowed=");
        sb3.append(isUnlockingWithBiometricAllowed());
        printWriter.println(sb3.toString());
        printWriter.println("    auth'd=" + this.mUserFaceAuthenticated.get(currentUser2));
        printWriter.println("    authSinceBoot=" + getStrongAuthTracker().hasUserAuthenticatedSinceBoot());
        printWriter.println("    disabled(DPM)=" + isFaceDisabled(currentUser2));
        printWriter.println("    possible=" + isUnlockWithFacePossible(currentUser2));
        printWriter.println("    strongAuthFlags=" + Integer.toHexString(strongAuthForUser2));
        printWriter.println("    trustManaged=" + getUserTrustIsManaged(currentUser2));
        printWriter.println("    enabledByUser=" + this.mFaceSettingEnabledForUser);
    }

    public boolean isFingerprintAuthDetecting() {
        return this.mFingerprintAuthDetecting.get(getCurrentUser());
    }

    public void setFingerprintAuthDetecting(boolean z) {
        this.mFingerprintAuthDetecting.put(getCurrentUser(), z);
    }

    public boolean isKeyguardOccluded() {
        return this.mKeyguardOccluded;
    }

    public void startFingerprintForAuthenticate() {
        removeFingerprintMsg();
        this.mFingerprintHandler.obtainMessage(MSG_START_FINGERPRINT_AUTH_STATE).sendToTarget();
    }

    public void cancelFingerprint(String str) {
        removeFingerprintMsg();
        this.mFingerprintHandler.obtainMessage(MSG_STOP_FINGERPRINT_LISTEN_STATE).sendToTarget();
        KgdLogUtil.normal(TAG, "cancelFingerprint for reason : " + str);
    }

    private void removeFingerprintMsg() {
        this.mFingerprintHandler.removeMessages(400);
        this.mFingerprintHandler.removeMessages(MSG_START_FINGERPRINT_AUTH_STATE);
        this.mFingerprintHandler.removeMessages(MSG_STOP_FINGERPRINT_LISTEN_STATE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartFingerprintAuth() {
        if (isFingerprintAuthDetecting()) {
            return;
        }
        KgdLogUtil.normal(TAG, "startFingerprintForAuthenticate");
        int currentUser = getCurrentUser();
        if (isUnlockWithFingerprintPossible(currentUser)) {
            CancellationSignal cancellationSignal = this.mFingerprintCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
            }
            this.mFingerprintCancelSignal = new CancellationSignal();
            this.mFpm.authenticate(null, this.mFingerprintCancelSignal, 0, this.mFingerprintAuthenticationCallback, this.mBiometricCallbackHandler, currentUser);
            setFingerprintAuthDetecting(true);
            setFingerprintRunningState(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStopFingerprintAuth() {
        if (isFingerprintAuthDetecting() || this.mFpThouchCancelSignal != null) {
            KgdLogUtil.normal(TAG, "cancelFingerprint");
            KeyguardTipsController.getInstance(this.mContext).displayKeyguardTips(-1);
            if (this.mFpThouchCancelSignal != null) {
                KgdLogUtil.normal(TAG, "handleStopFingerprintAuth, stop Touch-mode");
                this.mFpThouchCancelSignal.cancel();
                this.mFpThouchCancelSignal = null;
            }
            if (this.mFingerprintCancelSignal != null) {
                KgdLogUtil.normal(TAG, "handleStopFingerprintAuth, stop Auth-mode");
                this.mFingerprintCancelSignal.cancel();
                this.mFingerprintCancelSignal = null;
            }
            this.mFingerprintAuthDetecting.clear();
            setFingerprintRunningState(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getFpMode(boolean z) {
        if (!KeyguardFeatureOption.isSupportFingerprintUnlock()) {
            return 0;
        }
        if (LockDeadUtil.isLockDeadState()) {
            return 1;
        }
        if (!BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable()) {
            KgdLogUtil.normal(TAG, "checkFpMode, isFingerprintUnlockEnable = false");
            return 1;
        }
        if (getUserHasTrust(getCurrentUser())) {
            KgdLogUtil.normal(TAG, "checkFpMode, current user has trust");
            return 1;
        }
        if (isBiometricAuthenticationSucceeded()) {
            KgdLogUtil.normal(TAG, "checkFpMode, mBiometricAuthSuccess");
            return 1;
        }
        if (this.mKeyguardOccluded && FingerprintStateHelper.getInstance(this.mContext).shouldRealseFingerprintForOtherApp() && !this.mBouncer) {
            KgdLogUtil.normal(TAG, "checkFpMode,fingerprint authenticaiton should be release. ");
            return 1;
        }
        if (isSimPinSecure()) {
            KgdLogUtil.normal(TAG, "checkFpMode, sim pin/puk");
            return 2;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode() && !KeyguardUtils.isSystemFbeMode(this.mContext)) {
            KgdLogUtil.normal(TAG, "checkFpMode, in children mode");
            return 1;
        }
        KeyguardVerifyManager keyguardVerifyManager = KeyguardVerifyManager.getInstance(this.mContext);
        if (keyguardVerifyManager.needVerify()) {
            KgdLogUtil.normal(TAG, "checkFpMode, need verify password");
            return 2;
        }
        if (shouldBiometricLockoutAttemptDeadline() && !ChildrenModeObserver.getInstance().isChildrenMode()) {
            KgdLogUtil.normal(TAG, "checkFpMode, lock out, return");
            return 2;
        }
        if (!isUnlockingWithBiometricAllowed() && (!keyguardVerifyManager.isSystemReboot() || keyguardVerifyManager.needVerifyPwdWhenSysRebooted())) {
            KgdLogUtil.normal(TAG, "checkFpMode, unlocking with biometric not allowed");
            return 1;
        }
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            if (this.mBouncer && !this.mIsShowFpWhenBouncer && this.mScreenOn) {
                KgdLogUtil.normal(TAG, "checkFpMode, mBouncer SecurityContainerShowing");
                return 1;
            }
            if (((this.mQsExpanded || this.mLockShade) && !this.mIsShowFpWhenBouncer) || this.mShowMagazine || this.mAffordanceSwiping || (this.mBouncerShowImmediately && !this.mIsShowFpWhenBouncer)) {
                StringBuilder sb = new StringBuilder();
                sb.append("checkFpMode, other panel is expanded, return mQsExpanded = ");
                sb.append(this.mQsExpanded);
                sb.append(" , mLockShade = ");
                sb.append(this.mLockShade);
                sb.append(" , !mIsShowFpWhenBouncer=");
                sb.append(!this.mIsShowFpWhenBouncer);
                sb.append(" , mShowMagazine = ");
                sb.append(this.mShowMagazine);
                sb.append(" , mBouncerShowImmediately = ");
                sb.append(this.mBouncerShowImmediately);
                sb.append(" , mAffordanceSwiping = ");
                sb.append(this.mAffordanceSwiping);
                KgdLogUtil.normal(TAG, sb.toString());
                return 1;
            }
            OnScreenFingerprintControl instanace = OnScreenFingerprintControl.getInstanace(this.mContext);
            boolean zIsShowInScreenOffSwitch = instanace.isShowInScreenOffSwitch();
            if (this.mKeyguardOccluded && !this.mExeDismiss && (this.mScreenOn || !zIsShowInScreenOffSwitch || this.mPhoneState != 0 || FingerprintStateHelper.getInstance(this.mContext).isAppForground(OPPO_CAMERA_PACKAGE_NAME))) {
                KgdLogUtil.normal(TAG, " occluded in OSFingerprint device");
                return 1;
            }
            if (!this.mScreenOn && !zIsShowInScreenOffSwitch) {
                KgdLogUtil.normal(TAG, "checkFpMode, do not show in ScreenOff");
                return 1;
            }
            if (!this.mScreenOn && (!instanace.hasDreamingStart() || !isKeyguardShowing())) {
                KgdLogUtil.normal(TAG, "checkFpMode, do not show before DreamingStart");
                return 0;
            }
            if (!this.mScreenOn && this.mIsInLockTaskMode) {
                KgdLogUtil.normal(TAG, "checkFpMode, mIsInLockTaskMode");
                return 0;
            }
            if (isOffCallingState()) {
                KgdLogUtil.normal(TAG, "checkFpMode, in calling state");
                if (instanace.isTouchDownNow()) {
                    ((PowerManager) this.mContext.getSystemService("power")).wakeUp(SystemClock.uptimeMillis(), "com.android.keyguard.FPinCall");
                }
                return 1;
            }
            if (!this.mScreenOn && OnScreenFingerprintAODShowMech.getInstance(this.mContext).doNotShowInAOD() && !instanace.isTouchDownNow()) {
                KgdLogUtil.normal(TAG, "checkFpMode, AODShowMech in hide state");
                return 1;
            }
            if (this.mGoingToSleep) {
                KgdLogUtil.normal(TAG, "checkFpMode, mGoingToSleep = true");
                return 0;
            }
        }
        if ((!z && !this.mKeyguardShowing && !FingerprintStateHelper.getInstance(this.mContext).isLockLater()) || shouldListenForFingerprintAssistant()) {
            KgdLogUtil.normal(TAG, "checkFpMode, mKeyguardIsVisible = " + this.mKeyguardIsVisible + " , mBouncer = " + this.mBouncer + " , mKeyguardOccluded = " + this.mKeyguardOccluded + " , mKeyguardShowing = " + this.mKeyguardShowing + " , shouldListenForFingerprintAssistant = " + shouldListenForFingerprintAssistant());
            return 1;
        }
        if (!z && !this.mKeyguardShowing && (this.mDeviceInteractive || this.mScreenOn)) {
            KgdLogUtil.normal(TAG, "checkFpMode,keyguard is not showing and screen on. ");
            return 1;
        }
        if (this.mHasResetPwd) {
            KgdLogUtil.normal(TAG, "checkFpMode, mHasResetPwd = true");
            return 1;
        }
        if (isFingerprintDisabled(getCurrentUser())) {
            KgdLogUtil.normal(TAG, "checkFpMode, isFingerprintDisabled");
            return 1;
        }
        if (this.mSwitchingUser) {
            KgdLogUtil.normal(TAG, "checkFpMode, mSwitchingUser ");
            return 1;
        }
        if (!this.mIsPrimaryUser) {
            KgdLogUtil.normal(TAG, "checkFpMode, not PrimaryUser ");
            return 1;
        }
        if (!this.mIsPasswordSuccessUnLock) {
            return 3;
        }
        KgdLogUtil.normal(TAG, "checkFpMode, mIsPasswordSuccessUnLock");
        return 1;
    }

    private void initBiometricWorkThread() {
        HandlerThread handlerThread = new HandlerThread("Keyguard Biometric Callback Thread");
        handlerThread.setPriority(10);
        handlerThread.start();
        this.mBiometricCallbackHandler = new Handler(handlerThread.getLooper());
        this.mFingerprintWorkThread = new HandlerThread("Keyguard Fingerprint WorkerThread");
        this.mFingerprintWorkThread.setPriority(10);
        this.mFingerprintWorkThread.start();
        this.mFingerprintHandler = new Handler(this.mFingerprintWorkThread.getLooper()) { // from class: com.android.keyguard.KeyguardUpdateMonitor.16
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int fpMode;
                switch (message.what) {
                    case 400:
                        fpMode = KeyguardUpdateMonitor.this.getFpMode(message.arg1 == 1);
                        break;
                    case KeyguardUpdateMonitor.MSG_START_FINGERPRINT_AUTH_STATE /* 401 */:
                        fpMode = 3;
                        break;
                    case KeyguardUpdateMonitor.MSG_STOP_FINGERPRINT_LISTEN_STATE /* 402 */:
                        fpMode = 1;
                        break;
                    default:
                        fpMode = 0;
                        break;
                }
                KgdLogUtil.normal(KeyguardUpdateMonitor.TAG, "checkFpMode = " + KeyguardUpdateMonitor.this.modeToString(fpMode));
                if (fpMode == 1) {
                    KeyguardUpdateMonitor.this.handleStopFingerprintAuth();
                    return;
                }
                if (fpMode == 2) {
                    KeyguardUpdateMonitor.this.handleStopFingerprintAuth();
                    KeyguardUpdateMonitor.this.startFpTouchMode();
                } else {
                    if (fpMode != 3) {
                        return;
                    }
                    KeyguardUpdateMonitor.this.handleStartFingerprintAuth();
                }
            }
        };
        this.mFaceWorkThread = new HandlerThread("Keyguard Face WorkerThread");
        this.mFaceWorkThread.setPriority(10);
        this.mFaceWorkThread.start();
        this.mFaceHandler = new Handler(this.mFaceWorkThread.getLooper()) { // from class: com.android.keyguard.KeyguardUpdateMonitor.17
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i = message.what;
                if (i == 500) {
                    KeyguardUpdateMonitor.this.handleStartFaceAuth(message.arg1);
                } else {
                    if (i != KeyguardUpdateMonitor.MSG_STOP_FACE_AUTH_STATE) {
                        return;
                    }
                    KeyguardUpdateMonitor.this.handleStopFaceAuth(((Boolean) message.obj).booleanValue());
                }
            }
        };
    }

    public void startListeningForFaceUnlock(int i) {
        this.mFaceHandler.removeMessages(500);
        this.mFaceHandler.removeMessages(MSG_STOP_FACE_AUTH_STATE);
        Message messageObtainMessage = this.mFaceHandler.obtainMessage(500);
        messageObtainMessage.arg1 = i;
        messageObtainMessage.sendToTarget();
    }

    public void stopListeningForFaceUnlock(boolean z) {
        this.mFaceHandler.removeMessages(500);
        this.mFaceHandler.removeMessages(MSG_STOP_FACE_AUTH_STATE);
        Message messageObtainMessage = this.mFaceHandler.obtainMessage(MSG_STOP_FACE_AUTH_STATE);
        messageObtainMessage.obj = Boolean.valueOf(z);
        messageObtainMessage.sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartFaceAuth(int i) {
        Log.v(TAG, "startListeningForFaceUnlock(), startType=" + i);
        this.mHandler.removeCallbacks(this.mRetryListeningFace);
        int currentUser = getCurrentUser();
        UserManager userManager = this.mUserManager;
        if (userManager != null && !userManager.isUserUnlocked(currentUser)) {
            KgdLogUtil.normal(TAG, "handleStartFaceAuth, user is locked");
            return;
        }
        KeyguardFaceUnlockHelper keyguardFaceUnlockHelper = KeyguardFaceUnlockHelper.getInstance(this.mContext);
        if (isUnlockWithFacePossible(currentUser) && keyguardFaceUnlockHelper.canExecuteFaceUnlock(i)) {
            this.mUserFaceAuthFailed.clear();
            if (this.mFaceRunningState == 1 && i != 10) {
                KgdLogUtil.normal(TAG, "handleStartFaceAuth, face is running and no longer authenticating repeatedly");
                keyguardFaceUnlockHelper.startFaceAuth(i);
                return;
            }
            CancellationSignal cancellationSignal = this.mFaceCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
            }
            this.mFaceCancelSignal = new CancellationSignal();
            this.mFaceManager.authenticate((CryptoObject) null, this.mFaceCancelSignal, i, this.mFaceAuthenticationCallback, this.mBiometricCallbackHandler, currentUser);
            setFaceRunningState(1);
            keyguardFaceUnlockHelper.startFaceAuth(i);
        }
        KeyguardFaceUnlockHelper.getInstance(this.mContext).setPendingShowBouncer(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStopFaceAuth(boolean z) {
        Log.v(TAG, "stopListeningForFaceUnlock()");
        this.mHandler.removeCallbacks(this.mRetryListeningFace);
        KeyguardFaceUnlockHelper keyguardFaceUnlockHelper = KeyguardFaceUnlockHelper.getInstance(this.mContext);
        if (this.mFaceRunningState == 1) {
            CancellationSignal cancellationSignal = this.mFaceCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
                this.mFaceCancelSignal = null;
            }
            keyguardFaceUnlockHelper.removeFaceTimeoutDetect();
            if (!isBiometricAuthenticationSucceeded() && !isFaceAuthFailed() && !keyguardFaceUnlockHelper.getPowerOff()) {
                keyguardFaceUnlockHelper.stopFillLightControl();
            }
        }
        if (z || !this.mKeyguardIsVisible) {
            keyguardFaceUnlockHelper.downMotor();
        }
        KeyguardCombineUnlockMediator.getInstance(this.mContext).resetCombineUnlockRunningState();
        setFaceRunningState(0);
    }

    public boolean isOffCallingState() {
        return (this.mScreenOn || this.mPhoneState == 0) ? false : true;
    }

    public boolean isBouncer() {
        return this.mBouncer;
    }

    public boolean isFaceAuthSucceed() {
        return this.mUserFaceAuthenticated.get(getCurrentUser(), false);
    }

    public boolean isFingerprintAuthSucceed() {
        return this.mUserFingerprintAuthenticated.get(getCurrentUser(), false);
    }

    public boolean isFaceAuthFailed() {
        return this.mUserFaceAuthFailed.get(getCurrentUser(), false);
    }

    public boolean isUserUnlock() {
        UserManager userManager = this.mUserManager;
        if (userManager != null) {
            return userManager.isUserUnlocked(getCurrentUser());
        }
        return false;
    }

    private void initKeyguardUpdateMonitorExt() {
        this.mKeyguardUpdateMonitorExt = new KeyguardUpdateMonitorExt(this.mContext, this);
        this.mKeyguardUpdateMonitorExt.setMonitorCallback(this.mCallbacks);
    }

    public KeyguardUpdateMonitorExt getKeyguardUpdateMonitorExt() {
        return this.mKeyguardUpdateMonitorExt;
    }

    public boolean isKeyguardGoingAway() {
        return this.mKeyguardGoingAway;
    }

    public void updateIsShowFpWhenBouncer(boolean z) {
        KgdLogUtil.normal(TAG, "updateIsShowFpWhenBouncer(), isShow=" + z);
        this.mIsShowFpWhenBouncer = z;
    }

    public LockPatternUtils getLockPatternUtils() {
        return this.mLockPatternUtils;
    }

    public TrustManager getTrustManager() {
        return this.mTrustManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchSellModeClearPassword() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onSellModeClearedPassword();
            }
        }
    }

    public void handleFinishedWakingUp() {
        this.mHasWakingUp = true;
    }

    public void dispatchFinishedWakingUp() {
        this.mHandler.sendEmptyMessage(MSG_FINISHED_WAKING_UP);
    }

    public void sendMagazineShowing(boolean z) {
        if (this.mShowMagazine != z) {
            Log.d(TAG, "sendMagazineShowing(" + z + NavigationBarInflaterView.KEY_CODE_END);
            this.mBouncerShowImmediately = false;
            this.mShowMagazine = z;
            updateFingerprintListeningState();
            if (this.mShowMagazine) {
                stopListeningForFaceUnlock(true);
            }
        }
    }

    public void setExeDismiss(boolean z) {
        Log.d(TAG, "setExeDismiss(" + z + NavigationBarInflaterView.KEY_CODE_END);
        this.mExeDismiss = z;
    }

    public void setKeyguardShowing(boolean z) {
        Log.d(TAG, "setKeyguardShowing(" + z + NavigationBarInflaterView.KEY_CODE_END);
        this.mKeyguardShowing = z;
        if (!z) {
            this.mHasResetPwd = false;
            KeyguardFaceUnlockHelper.getInstance(this.mContext).setPowerOn(false);
            setPasswordLockCheckedSuccess(false);
            return;
        }
        setIgnoreKeyguardShowing(false);
    }

    public void setAffordance(boolean z) {
        if (this.mAffordanceSwiping != z) {
            Log.d(TAG, "setAffordance(" + z + NavigationBarInflaterView.KEY_CODE_END);
            this.mAffordanceSwiping = z;
            updateFingerprintListeningState();
        }
    }

    public boolean isKeyguardShowing() {
        return this.mKeyguardShowing;
    }

    private void setIgnoreKeyguardShowing(boolean z) {
        Log.d(TAG, "setIgnoreKeyguardShowing(" + z + NavigationBarInflaterView.KEY_CODE_END);
        this.mIgnoreKeyguardShowing = z;
    }

    public boolean isIgnoreKeyguardShowing() {
        return this.mIgnoreKeyguardShowing;
    }

    @TargetApi(29)
    public int getFpFailedAttempts() {
        return FingerprintManagerNative.getFailedAttempts(this.mFpm);
    }

    @TargetApi(29)
    public long getFpLockoutAttemptDeadline() {
        return FingerprintManagerNative.getLockoutAttemptDeadline(this.mFpm);
    }

    public boolean shouldBiometricLockoutAttemptDeadline() {
        return this.mLockPatternUtils.getLockoutAttemptDeadline(getCurrentUser()) != 0 || getFpLockoutAttemptDeadline() > 0 || getFaceLockoutAttemptDeadline() > 0;
    }

    @TargetApi(29)
    public int getFaceFailedAttempts() {
        return new FaceManagerNative().getFailedAttempts(this.mContext);
    }

    @TargetApi(29)
    public long getFaceLockoutAttemptDeadline() {
        return new FaceManagerNative().getLockoutAttemptDeadline(this.mContext);
    }

    public boolean isShowFpWhenBouncer() {
        return this.mIsShowFpWhenBouncer;
    }

    public boolean isHasWakingUp() {
        return this.mHasWakingUp;
    }

    public boolean isDeviceSleeping() {
        return this.mIsDeviceSleeping;
    }

    public void resetBiometricLockout() {
        if (ChildrenModeObserver.getInstance().isChildrenMode()) {
            KgdLogUtil.normal(TAG, "no reset biometric lockout in children mode");
            return;
        }
        BiometricManager biometricManager = this.mBiometricManager;
        if (biometricManager != null) {
            biometricManager.resetLockout(new byte[]{0});
        }
    }

    public boolean isBiometricAuthenticationSucceeded() {
        return this.mUserFaceAuthenticated.get(getCurrentUser(), false) || this.mUserFingerprintAuthenticated.get(getCurrentUser(), false);
    }

    public int getPhoneState() {
        return this.mPhoneState;
    }

    public boolean isMagazineShown() {
        return this.mShowMagazine;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleColorOSThemeChanged() {
        KeyguardFeatureOption.updateGlobalThemeFeature(this.mContext);
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onColorOSThemeChanged();
            }
        }
    }

    public void setFpFailPendingState(boolean z) {
        this.mPendingFpFail = z;
    }

    public void onCombineUnlockFail() {
        if (!isBiometricAuthenticationSucceeded() && this.mPendingFpFail) {
            this.mPendingFpFail = false;
            KgdLogUtil.normal(TAG, "FingerprintManager onAuthenticationFailed, onCombineUnlockFail");
            KeyguardCombineUnlockStatistic.collectDataOfCombineUnlockResult(this.mContext, 3);
            this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.18
                @Override // java.lang.Runnable
                public void run() {
                    KeyguardUpdateMonitor.this.handleFingerprintAuthFailed();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPrivacyFinger(int i) {
        String string = Settings.Secure.getString(this.mContext.getContentResolver(), "hide_app_shortcut_finger");
        if (TextUtils.isEmpty(string)) {
            return false;
        }
        return TextUtils.equals(string, String.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePrivacyFingerAuthentication(final FingerprintManager.AuthenticationResult authenticationResult) {
        if (RealmeFeatureOption.isRealme()) {
            AsyncTask.execute(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.19
                @Override // java.lang.Runnable
                public void run() {
                    FingerprintManager.AuthenticationResult authenticationResult2 = authenticationResult;
                    Fingerprint fingerprint = authenticationResult2 != null ? authenticationResult2.getFingerprint() : null;
                    if (fingerprint != null) {
                        int biometricId = fingerprint.getBiometricId();
                        if (KeyguardUpdateMonitor.this.isPrivacyFinger(biometricId)) {
                            Intent intent = new Intent("com.oppo.engineer.OpenHideApp");
                            intent.putExtra("finger_print_id", String.valueOf(biometricId));
                            intent.setPackage("com.coloros.safecenter");
                            KeyguardUpdateMonitor.this.mContext.sendBroadcast(intent);
                        }
                    }
                }
            });
        }
    }

    public boolean needVerifyPwdAfterManuallyLocked() {
        return RealmeFeatureOption.isRealme() && Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "manually_lock_toggle", -1, -2) == 1;
    }

    private void handleUserLockDown() {
        if (RealmeFeatureOption.isRealme() && isKeyguardShowing()) {
            handleUpdateSecurityMessage(1001);
            if (isFaceDetectionRunning()) {
                stopListeningForFaceUnlock(true);
            }
            if (KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard() && isFaceAuthSucceed()) {
                this.mUserFaceAuthenticated.put(getCurrentUser(), false);
            }
        }
    }

    private void handleUpdateSecurityMessage(int i) {
        for (int i2 = 0; i2 < this.mCallbacks.size(); i2++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mCallbacks.get(i2).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.updateSecurityMessage(i);
            }
        }
    }

    public boolean isFingerTouchDownNow() {
        return this.mFingerTouchDown;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void touchEven(boolean z) {
        boolean z2 = this.mFingerTouchDown;
        this.mFingerTouchDown = z;
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() || z2 == z) {
            return;
        }
        KeyguardFakeAppLayer.getInstance(this.mContext).setFakeAppLayerVisibility(z, !z ? 200 : 0);
    }

    public void setPasswordLockCheckedSuccess(boolean z) {
        this.mIsPasswordSuccessUnLock = z;
    }

    public void setBiometricUnlockController(BiometricUnlockController biometricUnlockController) {
        this.mBiometricUnlockController = biometricUnlockController;
    }

    public void initFingerprintTouchFunction() {
        if (KeyguardFeatureOption.isSupportFingerprintUnlock() && !KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            try {
                this.mFpInputCallback = Class.forName("android.hardware.fingerprint.FingerprintManager$FingerprintInputCallback");
                KgdLogUtil.normal(TAG, "initFingerprintTouchFunction mFpInputCallback = " + this.mFpInputCallback);
                this.mFpInputCallbackObject = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{this.mFpInputCallback}, new JavaProxyInvocationHandler());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startFpTouchMode() {
        if (!KeyguardFeatureOption.isSupportFingerprintUnlock() || KeyguardFeatureOption.isSupportOnScreenFingerprint() || this.mFpThouchCancelSignal != null || this.mFpm == null || this.mFpInputCallback == null) {
            return;
        }
        try {
            this.mFpThouchCancelSignal = new CancellationSignal();
            this.mFpm.getClass().getMethod("setTouchEventListener", this.mFpInputCallback, this.mFpThouchCancelSignal.getClass()).invoke(this.mFpm, this.mFpInputCallbackObject, this.mFpThouchCancelSignal);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class JavaProxyInvocationHandler implements InvocationHandler {
        public JavaProxyInvocationHandler() {
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            if (!"onTouchDown".equals(method.getName())) {
                return "";
            }
            KeyguardUpdateMonitor.this.onFpTouchDown();
            return "";
        }
    }

    public void onFpTouchDown() {
        if (isWakeAndShowBoncer()) {
            registerPSensorListener();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isWakeAndShowBoncer() {
        return (this.mFpThouchCancelSignal == null || (this.mBouncer && this.mScreenOn)) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wakeAndShowBouncer() {
        this.mHandler.post(new Runnable() { // from class: com.android.keyguard.KeyguardUpdateMonitor.20
            @Override // java.lang.Runnable
            public void run() {
                if (KeyguardUpdateMonitor.this.mBiometricUnlockController == null || !KeyguardUpdateMonitor.this.isWakeAndShowBoncer()) {
                    return;
                }
                KeyguardUpdateMonitor.this.mBiometricUnlockController.startWakeAndUnlock(3);
            }
        });
    }

    private void registerPSensorListener() {
        if (this.mPSensorRegistered) {
            return;
        }
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$6DCR90ytco5rQP03gNToFNbdsAA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$registerPSensorListener$5$KeyguardUpdateMonitor();
            }
        });
    }

    public /* synthetic */ void lambda$registerPSensorListener$5$KeyguardUpdateMonitor() {
        KgdLogUtil.normal(TAG, "registerPSensorListener");
        this.mPSensorRegistered = true;
        SensorManager sensorManager = this.mSensorManager;
        if (sensorManager != null) {
            sensorManager.registerListener(this.mSensorListener, sensorManager.getDefaultSensor(8), 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterPSensorListener() {
        if (this.mPSensorRegistered) {
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.android.keyguard.-$$Lambda$KeyguardUpdateMonitor$txi_pU9HTDR9Rr7UB42BeHR4bwI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$unregisterPSensorListener$6$KeyguardUpdateMonitor();
                }
            });
        }
    }

    public /* synthetic */ void lambda$unregisterPSensorListener$6$KeyguardUpdateMonitor() {
        KgdLogUtil.normal(TAG, "unregisterPSensorListener");
        this.mPSensorRegistered = false;
        SensorManager sensorManager = this.mSensorManager;
        if (sensorManager != null) {
            sensorManager.unregisterListener(this.mSensorListener);
        }
    }
}
