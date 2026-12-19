package com.coloros.systemui.notification.aon;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.biometrics.CryptoObject;
import android.hardware.face.FaceManager;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.os.UserHandle;
import com.aiunit.aon.AON.AONEventCallback;
import com.aiunit.aon.AON.AntiPeeping;
import com.aiunit.aon.common.ConnectionCallback;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.FullScreenBannerHelper;
import com.coloros.systemui.notification.helper.Helper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class AonHelper extends Helper {
    private static final int AON_PRIVACY_EVENT_UNKNOWN = -1;
    private static final int BIOMETRIC_STATE_CANCELLING = 2;
    private static final int BIOMETRIC_STATE_RUNNING = 1;
    private static final int BIOMETRIC_STATE_STOPPED = 0;
    private static final int FACE_AUTHENTICATION_ERROR = 0;
    private static final int FACE_AUTHENTICATION_FAILED = 1;
    private static final int FACE_AUTHENTICATION_STOP_DELAY = 50;
    private static final int FACE_AUTHENTICATION_SUCCEEDED = 2;
    private static final int FACE_AUTHENTICATION_UNKNOWN = -1;
    private static final int FACE_DETECT_TIMEOUT_THRESHOLD = 5000;
    private static final int MSG_START_FACE_AUTH_STATE = 10;
    private static final int MSG_STOP_FACE_AUTH_STATE = 11;
    private static final int MSG_TIMEOUT_DETECT_FACE_AUTH = 12;
    private static final String STRING_FOR_AON_SET = "SET_AON";
    private static final String STRING_FOR_FACE_AUTH_SET = "FACE_AUTH";
    private static final String TAG = "AonHelper";
    private final AONEventCallback mAONEventCallback;
    private AntiPeeping mAntPeeping;
    private final AonAppListObserver mAonAppListObserver;
    private final AonEnableObserver mAonEnableObserver;
    protected int mAuthenticationResult;
    private final Handler mBackgroundHandler;
    private Handler mCallbackHandler;
    private HandlerThread mCallbackThread;
    private boolean mCameraOpening;
    private final Runnable mCloseCamera;
    private final ConnectionCallback mCloseCameraCallback;
    private Context mContext;
    private int mCurrentUserId;
    private boolean mEncrypt;
    private final NotificationEntryManager mEntryManager;
    protected int mEventOld;
    private final FaceManager.AuthenticationCallback mFaceAuthenticationCallback;
    private CancellationSignal mFaceCancelSignal;
    private Handler mFaceHandler;
    private FaceManager mFaceManager;
    private int mFaceRunningState;
    private HandlerThread mFaceWorkThread;
    private final Handler mMainHandler;
    private final IMultiUserListener mMultiUserListener;
    private final Runnable mOpenCamera;
    private final ConnectionCallback mOpenCameraCallback;
    private final Runnable mOpenCameraFilter;
    protected Set<String> mRunningTask;
    private final Runnable mUpdateNotifications;

    public /* synthetic */ void lambda$new$0$AonHelper(int i, int i2) {
        synchronized (AonHelper.class) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mAONEventCallback onAONEvent eventType: " + i + ",event: " + i2 + ",mEventOld: " + getEventOld());
            if (i == 393219) {
                if (i2 == 24656) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mAONEventCallback onAONEvent event: " + i2 + ",break");
                } else if (i2 == 196610) {
                    if (getEventOld() != i2) {
                        setEventOld(i2);
                        if (this.mRunningTask.isEmpty()) {
                            startListeningForFaceUnlock();
                        } else if (this.mRunningTask.contains(STRING_FOR_AON_SET) && this.mRunningTask.contains(STRING_FOR_FACE_AUTH_SET)) {
                            this.mRunningTask.remove(STRING_FOR_AON_SET);
                        } else if (this.mRunningTask.contains(STRING_FOR_AON_SET)) {
                            if (getAuthenticationResult() == 2) {
                                setEncrypt(false);
                            } else {
                                setEncrypt(true);
                            }
                            this.mRunningTask.remove(STRING_FOR_AON_SET);
                        }
                    }
                } else {
                    if (this.mRunningTask.contains(STRING_FOR_AON_SET)) {
                        this.mRunningTask.remove(STRING_FOR_AON_SET);
                    }
                    if (this.mRunningTask.contains(STRING_FOR_FACE_AUTH_SET)) {
                        this.mRunningTask.remove(STRING_FOR_FACE_AUTH_SET);
                    }
                    if (getEventOld() == 196610 || getEventOld() == -1) {
                        setEncrypt(true);
                        stopListeningForFaceUnlock();
                    }
                    setEventOld(i2);
                }
            }
        }
    }

    public AonHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mEventOld = -1;
        this.mAuthenticationResult = -1;
        this.mBackgroundHandler = (Handler) Dependency.get(Dependency.BG_HANDLER);
        this.mMainHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        this.mAonEnableObserver = new AonEnableObserver() { // from class: com.coloros.systemui.notification.aon.AonHelper.1
            @Override // com.coloros.systemui.notification.aon.AonEnableObserver, com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
                if (aonHelper == null || aonHelper.isAonEnable() || !KeyguardFeatureOption.isSupportAonHardware()) {
                    return;
                }
                aonHelper.closeCamera();
            }
        };
        this.mAonAppListObserver = new AonAppListObserver() { // from class: com.coloros.systemui.notification.aon.AonHelper.2
            @Override // com.coloros.systemui.notification.aon.AonAppListObserver, com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                AonHelper.this.updateNotifications();
            }
        };
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.notification.aon.AonHelper.3
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onSwitched currentUserId: " + i);
                try {
                    if (AonHelper.this.mAntPeeping != null) {
                        AonHelper.this.mAntPeeping.destroy();
                    }
                    AonHelper.this.mCurrentUserId = i;
                    AonHelper.this.mContext = AonHelper.this.mContext.createPackageContextAsUser(AonHelper.this.mContext.getPackageName(), 0, UserHandle.of(AonHelper.this.mCurrentUserId));
                    AonHelper.this.closeCamera();
                } catch (Exception unused) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onSwitched exception..");
                }
            }
        };
        this.mUpdateNotifications = new Runnable() { // from class: com.coloros.systemui.notification.aon.AonHelper.4
            @Override // java.lang.Runnable
            public void run() {
                AonHelper.this.mEntryManager.updateNotificationsAonStateChange();
                FullScreenBannerHelper fullScreenBannerHelper = (FullScreenBannerHelper) NotificationCenterManager.getInstance().getHelper(FullScreenBannerHelper.class);
                if (fullScreenBannerHelper != null) {
                    fullScreenBannerHelper.updateFullScreenBanner(AonHelper.this.mContext);
                }
            }
        };
        this.mOpenCameraFilter = new Runnable() { // from class: com.coloros.systemui.notification.aon.AonHelper.5
            @Override // java.lang.Runnable
            public void run() {
                boolean zIsPanelContainAonNotification = AonHelper.this.isPanelContainAonNotification();
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mOpenCameraFilter run--containAonNotification: " + zIsPanelContainAonNotification);
                if (zIsPanelContainAonNotification) {
                    AonHelper.this.mAntPeeping.init(AonHelper.this.mContext, AonHelper.this.mOpenCameraCallback);
                }
            }
        };
        this.mOpenCamera = new Runnable() { // from class: com.coloros.systemui.notification.aon.AonHelper.6
            @Override // java.lang.Runnable
            public void run() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mOpenCamera run");
                AonHelper.this.mAntPeeping.init(AonHelper.this.mContext, AonHelper.this.mOpenCameraCallback);
            }
        };
        this.mCloseCamera = new Runnable() { // from class: com.coloros.systemui.notification.aon.AonHelper.7
            @Override // java.lang.Runnable
            public void run() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mCloseCamera run");
                AonHelper.this.mAntPeeping.init(AonHelper.this.mContext, AonHelper.this.mCloseCameraCallback);
            }
        };
        this.mOpenCameraCallback = new ConnectionCallback() { // from class: com.coloros.systemui.notification.aon.AonHelper.8
            @Override // com.aiunit.aon.common.ConnectionCallback
            public void onServiceConnect() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mOpenCameraCallback onServiceConnect--mCameraOpening: " + AonHelper.this.mCameraOpening);
                synchronized (AonHelper.class) {
                    if (!AonHelper.this.mCameraOpening) {
                        AonHelper.this.registerAntiPeeping();
                        AonHelper.this.clearCallback();
                    }
                }
            }

            @Override // com.aiunit.aon.common.ConnectionCallback
            public void onServiceDisconnect() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mOpenCameraCallback onServiceDisconnect");
            }
        };
        this.mCloseCameraCallback = new ConnectionCallback() { // from class: com.coloros.systemui.notification.aon.AonHelper.9
            @Override // com.aiunit.aon.common.ConnectionCallback
            public void onServiceConnect() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mCloseCameraCallback onServiceConnect--mCameraOpening: " + AonHelper.this.mCameraOpening);
                synchronized (AonHelper.class) {
                    if (AonHelper.this.mCameraOpening) {
                        AonHelper.this.unRegisterAntiPeeping();
                        AonHelper.this.clearCallback();
                    }
                }
            }

            @Override // com.aiunit.aon.common.ConnectionCallback
            public void onServiceDisconnect() {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mCloseCameraCallback onServiceDisconnect");
            }
        };
        this.mAONEventCallback = new AONEventCallback() { // from class: com.coloros.systemui.notification.aon.-$$Lambda$AonHelper$WLaH3LjQIcUdAhKy6CwviBmq5i4
            @Override // com.aiunit.aon.AON.AONEventCallback
            public final void onAONEvent(int i, int i2) {
                this.f$0.lambda$new$0$AonHelper(i, i2);
            }
        };
        this.mFaceAuthenticationCallback = new FaceManager.AuthenticationCallback() { // from class: com.coloros.systemui.notification.aon.AonHelper.10
            public void onAuthenticationError(int i, CharSequence charSequence) {
                super.onAuthenticationError(i, charSequence);
                synchronized (AonHelper.class) {
                    AonHelper.this.setAuthenticationResult(0);
                    if (AonHelper.this.mRunningTask.isEmpty()) {
                        if (i != 5) {
                            AonHelper.this.setEncrypt(true);
                            AonHelper.this.setFaceRunningState(0);
                        }
                    } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_AON_SET) && AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                        AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                        if (i != 5) {
                            AonHelper.this.setFaceRunningState(0);
                        }
                    } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                        AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                        if (i != 5) {
                            AonHelper.this.setEncrypt(true);
                            AonHelper.this.setFaceRunningState(0);
                        }
                    }
                }
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mFaceAuthenticationCallback onAuthenticationError errorCode: " + i + ",errString: " + ((Object) charSequence));
            }

            public void onAuthenticationHelp(int i, CharSequence charSequence) {
                super.onAuthenticationHelp(i, charSequence);
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "mFaceAuthenticationCallback onAuthenticationHelp helpCode: " + i + ",helpString: " + ((Object) charSequence));
            }

            public void onAuthenticationSucceeded(FaceManager.AuthenticationResult authenticationResult) {
                super.onAuthenticationSucceeded(authenticationResult);
                synchronized (AonHelper.class) {
                    AonHelper.this.setAuthenticationResult(2);
                    int userId = authenticationResult.getUserId();
                    int i = -1;
                    try {
                        try {
                            i = ActivityManager.getService().getCurrentUser().id;
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        if (userId == i) {
                            AonHelper.this.mFaceCancelSignal = null;
                            if (AonHelper.this.mRunningTask.isEmpty()) {
                                AonHelper.this.setEncrypt(false);
                            } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_AON_SET) && AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                                AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                            } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                                AonHelper.this.setEncrypt(false);
                                AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                            }
                            LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onAuthenticationSucceeded userId: " + userId);
                            AonHelper.this.setFaceRunningState(0);
                            return;
                        }
                        LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onAuthenticationSucceeded Face authenticated for wrong user: " + userId);
                        AonHelper.this.setFaceRunningState(0);
                    } catch (Throwable th) {
                        AonHelper.this.setFaceRunningState(0);
                        throw th;
                    }
                }
            }

            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                synchronized (AonHelper.class) {
                    AonHelper.this.setAuthenticationResult(1);
                    if (AonHelper.this.mRunningTask.isEmpty()) {
                        AonHelper.this.setEncrypt(true);
                    } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_AON_SET) && AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                        AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                    } else if (AonHelper.this.mRunningTask.contains(AonHelper.STRING_FOR_FACE_AUTH_SET)) {
                        AonHelper.this.setEncrypt(true);
                        AonHelper.this.mRunningTask.remove(AonHelper.STRING_FOR_FACE_AUTH_SET);
                    }
                    AonHelper.this.stopListeningForFaceUnlock();
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onAuthenticationFailed");
                }
            }

            public void onAuthenticationAcquired(int i) {
                super.onAuthenticationAcquired(i);
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, AonHelper.TAG, "onAuthenticationAcquired acquireInfo: " + i);
            }
        };
        this.mCameraOpening = false;
        this.mEncrypt = true;
        this.mFaceRunningState = 0;
        this.mContext = context;
        this.mCurrentUserId = context.getUserId();
        this.mAntPeeping = new AntiPeeping(context);
        this.mAonEnableObserver.registerForUserSwitch(context, false);
        this.mAonAppListObserver.registerForUserSwitch(context, false);
        initHandler();
        init();
    }

    public void initHandler() {
        this.mFaceWorkThread = new HandlerThread("AON Face WorkerThread");
        this.mFaceWorkThread.setPriority(10);
        this.mFaceWorkThread.start();
        this.mFaceHandler = new Handler(this.mFaceWorkThread.getLooper()) { // from class: com.coloros.systemui.notification.aon.AonHelper.11
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                switch (message.what) {
                    case 10:
                        AonHelper.this.handleStartFaceAuth();
                        break;
                    case 11:
                        AonHelper.this.handleStopFaceAuth();
                        break;
                    case 12:
                        AonHelper.this.stopListeningForFaceUnlock();
                        break;
                }
            }
        };
        this.mCallbackThread = new HandlerThread("AON Face Callback Thread");
        this.mCallbackThread.setPriority(10);
        this.mCallbackThread.start();
        this.mCallbackHandler = new Handler(this.mCallbackThread.getLooper());
    }

    public void init() {
        if (this.mContext.getPackageManager().hasSystemFeature("android.hardware.biometrics.face")) {
            this.mFaceManager = (FaceManager) this.mContext.getSystemService("face");
        }
        this.mRunningTask = new HashSet();
        if (KeyguardFeatureOption.isSupportAonHardware()) {
            MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        }
    }

    public synchronized void openCameraFilter() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "openCameraFilter");
        removeMessage();
        this.mBackgroundHandler.postAtFrontOfQueue(this.mOpenCameraFilter);
    }

    public synchronized void openCamera() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "openCamera");
        removeMessage();
        this.mBackgroundHandler.postAtFrontOfQueue(this.mOpenCamera);
    }

    public synchronized void closeCamera() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "closeCamera");
        removeMessage();
        this.mBackgroundHandler.postAtFrontOfQueue(this.mCloseCamera);
    }

    public void removeMessage() {
        if (this.mBackgroundHandler.hasCallbacks(this.mOpenCameraFilter)) {
            this.mBackgroundHandler.removeCallbacks(this.mOpenCameraFilter);
        }
        if (this.mBackgroundHandler.hasCallbacks(this.mOpenCamera)) {
            this.mBackgroundHandler.removeCallbacks(this.mOpenCamera);
        }
        if (this.mBackgroundHandler.hasCallbacks(this.mCloseCamera)) {
            this.mBackgroundHandler.removeCallbacks(this.mCloseCamera);
        }
    }

    public void registerAntiPeeping() {
        try {
            if (checkAvailable()) {
                int iRegisterAntiPeeping = this.mAntPeeping.registerAntiPeeping(this.mAONEventCallback);
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "registerAntiPeeping register result: " + iRegisterAntiPeeping);
                if (iRegisterAntiPeeping == 0) {
                    int iStart = this.mAntPeeping.start();
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "registerAntiPeeping start result: " + iStart);
                    if (iStart == 0) {
                        this.mCameraOpening = true;
                    }
                }
            } else {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "registerAntiPeeping service not prepare");
            }
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "registerAntiPeeping RemoteException");
        }
        if (this.mCameraOpening) {
            this.mRunningTask.add(STRING_FOR_AON_SET);
            this.mRunningTask.add(STRING_FOR_FACE_AUTH_SET);
            startListeningForFaceUnlock();
        }
    }

    public void unRegisterAntiPeeping() {
        try {
            if (checkAvailable()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "unRegisterAntiPeeping stop result: " + this.mAntPeeping.stop());
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "unRegisterAntiPeeping unregister result: " + this.mAntPeeping.unRegisterAntiPeeping());
            } else {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "unRegisterAntiPeeping service not prepare");
            }
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "unRegisterAntiPeeping Exception");
        }
        this.mCameraOpening = false;
        setEventOld(-1);
        setEncrypt(true);
        setAuthenticationResult(-1);
        this.mRunningTask.clear();
        stopListeningForFaceUnlock();
    }

    public boolean checkAvailable() {
        return this.mAntPeeping.prepareService() == 0;
    }

    public void clearCallback() {
        this.mAntPeeping.init(this.mContext, null);
    }

    public void startListeningForFaceUnlock() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "startListeningForFaceUnlock");
        this.mFaceHandler.removeMessages(10);
        this.mFaceHandler.removeMessages(11);
        this.mFaceHandler.obtainMessage(10).sendToTarget();
    }

    public void stopListeningForFaceUnlock() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "stopListeningForFaceUnlock");
        this.mFaceHandler.removeMessages(10);
        this.mFaceHandler.removeMessages(11);
        this.mFaceHandler.sendMessageDelayed(this.mFaceHandler.obtainMessage(11), 50L);
    }

    public void handleStartFaceAuth() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "handleStartFaceAuth");
        if (this.mFaceRunningState == 1) {
            return;
        }
        CancellationSignal cancellationSignal = this.mFaceCancelSignal;
        if (cancellationSignal != null) {
            cancellationSignal.cancel();
            this.mFaceHandler.removeMessages(12);
        }
        this.mFaceCancelSignal = new CancellationSignal();
        this.mFaceManager.authenticate((CryptoObject) null, this.mFaceCancelSignal, 0, this.mFaceAuthenticationCallback, this.mCallbackHandler, KeyguardUpdateMonitor.getCurrentUser());
        startFaceTimeoutDetect();
        setFaceRunningState(1);
    }

    public void handleStopFaceAuth() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "handleStopFaceAuth");
        this.mFaceHandler.removeMessages(12);
        if (this.mFaceRunningState == 1) {
            CancellationSignal cancellationSignal = this.mFaceCancelSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
                this.mFaceCancelSignal = null;
            }
            setFaceRunningState(0);
        }
    }

    public void startFaceTimeoutDetect() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "startFaceTimeoutDetect");
        this.mFaceHandler.removeMessages(12);
        this.mFaceHandler.sendMessageDelayed(this.mFaceHandler.obtainMessage(12), 5000L);
    }

    public void setFaceRunningState(int i) {
        this.mFaceRunningState = i;
    }

    public synchronized boolean isEncryptForAon() {
        return this.mEncrypt;
    }

    public synchronized void setEncrypt(boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setEncrypt encrypt: " + z + ",mEncrypt: " + this.mEncrypt);
        if (this.mEncrypt != z) {
            this.mEncrypt = z;
            updateNotifications();
        }
    }

    public int getEventOld() {
        return this.mEventOld;
    }

    public void setEventOld(int i) {
        this.mEventOld = i;
    }

    public int getAuthenticationResult() {
        return this.mAuthenticationResult;
    }

    public void setAuthenticationResult(int i) {
        this.mAuthenticationResult = i;
    }

    public void updateNotifications() {
        if (this.mMainHandler.hasCallbacks(this.mUpdateNotifications)) {
            this.mMainHandler.removeCallbacks(this.mUpdateNotifications);
        }
        this.mMainHandler.post(this.mUpdateNotifications);
    }

    public boolean isAonEnable() {
        return this.mAonEnableObserver.isAonEnabled();
    }

    public boolean isNotificationAonEnable(String str, int i) {
        return this.mAonEnableObserver.isAonEnabled() && isNotificationAddedAonList(str, i);
    }

    public boolean isCameraOpening() {
        boolean z;
        synchronized (AonHelper.class) {
            z = this.mCameraOpening;
        }
        return z;
    }

    private boolean isNotificationAddedAonList(String str, int i) {
        List<AonAppListObserver.AonAppInfo> appInfos = this.mAonAppListObserver.getAppInfos();
        for (int i2 = 0; i2 < appInfos.size(); i2++) {
            AonAppListObserver.AonAppInfo aonAppInfo = appInfos.get(i2);
            if (aonAppInfo != null) {
                int uid = aonAppInfo.getUid() / 100000;
                if (aonAppInfo.getPkg().equals(str) && uid == i) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPanelContainAonNotification() {
        for (NotificationEntry notificationEntry : this.mEntryManager.getNotificationData().getActiveNotifications()) {
            if (isNotificationAonEnable(notificationEntry.notification.getPackageName(), notificationEntry.notification.getUserId())) {
                return true;
            }
        }
        return false;
    }
}
