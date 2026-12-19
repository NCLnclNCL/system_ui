package com.coloros.systemui.smartlock;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SmartlockMediator {
    public static final String CMD_GRANT_TRUST = "grant_trust";
    public static final String CMD_REVOKE_TRUST = "revoke_trust";
    public static final String FUNCTION_STATUS_ACTIVE = "active";
    public static final String FUNCTION_STATUS_CLOSE = "close";
    public static final String FUNCTION_STATUS_OPEN = "open";
    public static final String FUNCTION_STATUS_STOP = "stop";
    private static final String KEY_ENABLE_TRUST_AGENT_FINISHED = "key_enable_trust_agent_finished";
    public static final int MODE_CLOSE = 0;
    public static final int MODE_ON_BODY = 1;
    public static final int MODE_TRUST_DEVICES = 16;
    public static final int MODE_TRUST_PLACES = 256;
    public static final String REQUEST_TRUST_AGENT_CMD = "request_trust_agent_cmd";
    private static final String SHARED_PREFERENCES_NAME = "sp_smart_lock_mediator";
    private static final String SMART_LOCK_CLASS_NAME = "com.coloros.systemui.smartlock.SmartLockTrustAgentService";
    public static final String SMART_LOCK_ENABLE = "smart_lock_enable";
    private static final String SMART_LOCK_PKG_NAME = "com.android.systemui";
    private static final String SMART_LOCK_SERVICE_ACTION = "com.coloros.smartlcok.SMART_LOCK";
    private static final String SMART_LOCK_SERVICE_PACKAGE_NAME = "com.coloros.smartlock";
    public static final String SMART_LOCK_TYPE_DEVICE = "trust_device";
    public static final String SMART_LOCK_TYPE_ON_BODY = "on_body";
    public static final String SMART_LOCK_TYPE_PLACE = "trust_place";
    private static final String TAG = "SmartlockMediator";
    public static final int UPDATE_MODE_DEFAULT = 65536;
    public static final int UPDATE_MODE_LOCK = 65537;
    public static final int UPDATE_MODE_NOLOCK = 65539;
    public static final int UPDATE_MODE_UNLOCK = 65538;
    private static SmartlockMediator sInstance;
    private Context mContext;
    private boolean mIsSmartLockEnable;
    private ISmartLockInterface mSmartlockService;
    private final StartSmartlockServiceRunnable mStartSmartlockServiceRunnable = new StartSmartlockServiceRunnable();
    private boolean mIsSmartLockTrust = false;
    private KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.smartlock.SmartlockMediator.1
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserUnlocked() {
            KgdLogUtil.normal(SmartlockMediator.TAG, "onUserUnlocked");
            SmartlockMediator.this.openConnection();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitching(int i) {
            super.onUserSwitching(i);
            SmartlockMediator.this.onDestroy();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            super.onUserSwitchComplete(i);
            SmartlockMediator.this.registerSmartlockState();
            SmartlockMediator.this.openConnection();
            SmartlockMediator.this.checkSmartLockActiveState();
            if (SmartlockMediator.this.isSmartLockEnable()) {
                return;
            }
            KgdLogUtil.normal(SmartlockMediator.TAG, "onUserSwitchComplete smartLock disabled, requestTrustAgent CMD_REVOKE_TRUST");
            SmartlockMediator.this.requestTrustAgent(SmartlockMediator.CMD_REVOKE_TRUST);
        }
    };
    private ContentObserver mSmartlockSwitchObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.smartlock.SmartlockMediator.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            SmartlockMediator.this.handleUpdateSmartlockState();
            SmartlockMediator.this.openConnection();
        }
    };
    private ISmartLockCallback mSmartLockCallback = new ISmartLockCallback.Stub() { // from class: com.coloros.systemui.smartlock.SmartlockMediator.3
        @Override // com.coloros.systemui.smartlock.ISmartLockCallback.Stub, android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockCallback
        public void process(int i, String str) {
            if (i == 256 && (SmartlockMediator.FUNCTION_STATUS_ACTIVE.equals(str) || "stop".equals(str))) {
                KgdLogUtil.normal(SmartlockMediator.TAG, "receive trust place state changed. updateSmartlockTrustState.");
                boolean zEquals = TextUtils.equals(SmartlockMediator.FUNCTION_STATUS_ACTIVE, str);
                if (zEquals != SmartlockMediator.this.mIsSmartLockTrust) {
                    SmartlockMediator.this.mIsSmartLockTrust = zEquals;
                    return;
                }
                return;
            }
            String activeTypeString = SmartlockMediator.this.getActiveTypeString(i);
            if (TextUtils.isEmpty(activeTypeString)) {
                return;
            }
            HashMap map = new HashMap();
            map.put(activeTypeString, str);
            KeyguardStatistic.sendEventData(SmartlockMediator.this.mContext, KeyguardStatistic.EVENT_SMARTLOCK_STATUS, map);
        }
    };
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.coloros.systemui.smartlock.SmartlockMediator.4
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            SmartlockMediator.this.mSmartlockService = ISmartLockInterface.Stub.asInterface(iBinder);
            KgdLogUtil.normal(SmartlockMediator.TAG, "onServiceConnected.");
            try {
                SmartlockMediator.this.mSmartlockService.register(SmartlockMediator.this.mSmartLockCallback);
            } catch (RemoteException e) {
                KgdLogUtil.normal(SmartlockMediator.TAG, "onServiceConnected RemoteException = " + e.getMessage());
            }
            SmartlockMediator.this.checkSmartLockActiveState();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            SmartlockMediator.this.mSmartlockService = null;
            KgdLogUtil.normal(SmartlockMediator.TAG, "onServiceDisconnected.");
        }
    };
    private final Runnable mStopSmartlockServiceRunnable = new Runnable() { // from class: com.coloros.systemui.smartlock.SmartlockMediator.5
        @Override // java.lang.Runnable
        public void run() {
            if (SmartlockMediator.this.mSmartlockService != null) {
                KgdLogUtil.normal(SmartlockMediator.TAG, "mStopPictorialServiceiRunnable run begin mSmartlockService.hashCode() = " + SmartlockMediator.this.mSmartlockService.hashCode());
            } else {
                KgdLogUtil.normal(SmartlockMediator.TAG, "mStopPictorialServiceiRunnable run begin mSmartlockService is null!");
            }
            if (SmartlockMediator.this.mSmartlockService != null) {
                SmartlockMediator.this.mSmartlockService = null;
                SmartlockMediator.this.mContext.unbindService(SmartlockMediator.this.mConnection);
                SmartlockMediator.this.mContext.stopService(new Intent().setAction(SmartlockMediator.SMART_LOCK_SERVICE_ACTION).setPackage(SmartlockMediator.SMART_LOCK_SERVICE_PACKAGE_NAME));
            }
        }
    };

    public String getActiveTypeString(int i) {
        if (i == 1) {
            return SMART_LOCK_TYPE_ON_BODY;
        }
        if (i == 16) {
            return SMART_LOCK_TYPE_DEVICE;
        }
        if (i == 256) {
            return SMART_LOCK_TYPE_PLACE;
        }
        return null;
    }

    public static synchronized SmartlockMediator getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new SmartlockMediator(context.getApplicationContext());
        }
        return sInstance;
    }

    private SmartlockMediator(Context context) {
        this.mContext = context;
        handleUpdateSmartlockState();
        enableTrustAgent();
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
    }

    private void enableTrustAgent() {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.smartlock.-$$Lambda$SmartlockMediator$FxRZ0Y-N7RgNYhnS3w0zhozp9Bw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$enableTrustAgent$0$SmartlockMediator();
            }
        });
    }

    public /* synthetic */ void lambda$enableTrustAgent$0$SmartlockMediator() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(SHARED_PREFERENCES_NAME, 0);
        int iMyUserId = UserHandle.myUserId();
        if (!sharedPreferences.getBoolean(KEY_ENABLE_TRUST_AGENT_FINISHED, false)) {
            KgdLogUtil.normal(TAG, "enable trust agent start");
            LockPatternUtils lockPatternUtils = new LockPatternUtils(this.mContext);
            List enabledTrustAgents = lockPatternUtils.getEnabledTrustAgents(iMyUserId);
            if (enabledTrustAgents == null) {
                enabledTrustAgents = new ArrayList();
            }
            ComponentName componentName = new ComponentName("com.android.systemui", SMART_LOCK_CLASS_NAME);
            if (!enabledTrustAgents.contains(componentName)) {
                KgdLogUtil.normal(TAG, "enable smartlock trust agent");
                enabledTrustAgents.add(componentName);
            }
            lockPatternUtils.setEnabledTrustAgents(enabledTrustAgents, iMyUserId);
            sharedPreferences.edit().putBoolean(KEY_ENABLE_TRUST_AGENT_FINISHED, true).apply();
            return;
        }
        KgdLogUtil.normal(TAG, "trust agent already enabled in user " + iMyUserId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUpdateSmartlockState() {
        int intForUser;
        try {
            intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), SMART_LOCK_ENABLE, KeyguardUpdateMonitor.getCurrentUser());
        } catch (Settings.SettingNotFoundException e) {
            KgdLogUtil.trace(TAG, "handleUpdateSmartlockState:", e);
            intForUser = 0;
        }
        this.mIsSmartLockEnable = intForUser == 1;
        KgdLogUtil.normal(TAG, "handleUpdateSmartlockState, currentUser = " + KeyguardUpdateMonitor.getCurrentUser() + ",mIsSmartLockEnable = " + this.mIsSmartLockEnable);
    }

    public void registerSmartlockState() {
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(SMART_LOCK_ENABLE), false, this.mSmartlockSwitchObserver, KeyguardUpdateMonitor.getCurrentUser());
    }

    public void unRegisterSmartlockState() {
        this.mContext.getContentResolver().unregisterContentObserver(this.mSmartlockSwitchObserver);
    }

    private class StartSmartlockServiceRunnable implements Runnable {
        private StartSmartlockServiceRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (SmartlockMediator.this.mSmartlockService == null) {
                Intent intent = new Intent();
                intent.setAction(SmartlockMediator.SMART_LOCK_SERVICE_ACTION);
                intent.setPackage(SmartlockMediator.SMART_LOCK_SERVICE_PACKAGE_NAME);
                try {
                    SmartlockMediator.this.mContext.bindServiceAsUser(intent, SmartlockMediator.this.mConnection, 1, new UserHandle(KeyguardUpdateMonitor.getCurrentUser()));
                } catch (Exception e) {
                    KgdLogUtil.normal(SmartlockMediator.TAG, "mStartSmartlockServiceRunnable Exception = " + e.getMessage());
                }
            }
            if (SmartlockMediator.this.mSmartlockService != null) {
                KgdLogUtil.normal(SmartlockMediator.TAG, "mStartSmartlockServiceRunnable run end, mSmartlockService.hashCode() = " + SmartlockMediator.this.mSmartlockService.hashCode());
                return;
            }
            KgdLogUtil.normal(SmartlockMediator.TAG, "mStartSmartlockServiceRunnable run end, mSmartlockService is null!");
        }
    }

    public void openConnection() {
        handleUpdateSmartlockState();
        if (!KeyguardUpdateMonitor.getInstance(this.mContext).isUserUnlock()) {
            KgdLogUtil.normal(TAG, "user locked, unable to start service");
            return;
        }
        if (!KeyguardUpdateMonitor.getInstance(this.mContext).isDeviceProvisioned()) {
            KgdLogUtil.normal(TAG, "have not gone through the setup wizard, unable to start service");
            return;
        }
        if (KeyguardUtils.isSystemFbeMode(this.mContext)) {
            KgdLogUtil.normal(TAG, "fbe mode, unable to start service");
        } else if (this.mSmartlockService == null && isSmartLockEnable()) {
            startServices();
        }
    }

    public void startServices() {
        if (!KeyguardThreadUtil.hasSameTaskInWorkLooper(this.mStartSmartlockServiceRunnable)) {
            KeyguardThreadUtil.runOnWorkThread(this.mStartSmartlockServiceRunnable);
            return;
        }
        KgdLogUtil.normal(TAG, "ThreadUtil already has the task mStartSmartlockServiceRunnable = " + this.mStartSmartlockServiceRunnable);
    }

    public void closeConnection() {
        KgdLogUtil.normal(TAG, "closeConnection begin");
        if (this.mSmartlockService != null) {
            KgdLogUtil.normal(TAG, "now mStopSmartlockServiceRunnable = " + this.mStopSmartlockServiceRunnable);
            if (!KeyguardThreadUtil.hasSameTaskInWorkLooper(this.mStopSmartlockServiceRunnable)) {
                KeyguardThreadUtil.runOnWorkThread(this.mStopSmartlockServiceRunnable);
            } else {
                KgdLogUtil.normal(TAG, "stopProviderService ThreadUtil already has the task mStopPictorialServiceiRunnable = " + this.mStopSmartlockServiceRunnable);
            }
        } else {
            KgdLogUtil.normal(TAG, "closeConnection mSmartlockService = null");
        }
        KgdLogUtil.normal(TAG, "closeConnection end");
    }

    public boolean isSmartLockEnable() {
        return this.mIsSmartLockEnable;
    }

    public void checkSmartLockActiveState() {
        if (KeyguardVerifyManager.getInstance(this.mContext).isStrongAuthTimeOut()) {
            if (this.mIsSmartLockTrust) {
                KgdLogUtil.normal(TAG, "checkSmartLockActiveState, isStrongAuthTimeOut, check false.");
                requestTrustAgent(CMD_REVOKE_TRUST);
                return;
            }
            return;
        }
        boolean zIsSmartLockActiveMode = false;
        ISmartLockInterface iSmartLockInterface = this.mSmartlockService;
        if (iSmartLockInterface != null) {
            try {
                zIsSmartLockActiveMode = iSmartLockInterface.isSmartLockActiveMode();
                if (zIsSmartLockActiveMode) {
                    requestTrustAgent(CMD_GRANT_TRUST);
                } else {
                    requestTrustAgent(CMD_REVOKE_TRUST);
                }
            } catch (RemoteException e) {
                KgdLogUtil.normal(TAG, "isSmartLockActiveMode Exception = " + e.getMessage());
            }
        }
        KgdLogUtil.normal(TAG, "checkSmartLockActiveState, isActive = " + zIsSmartLockActiveMode);
        if (zIsSmartLockActiveMode != this.mIsSmartLockTrust) {
            this.mIsSmartLockTrust = zIsSmartLockActiveMode;
        }
    }

    public void notifySmartLock(int i) {
        KgdLogUtil.normal(TAG, "notifySmartLock,mode=" + i);
        ISmartLockInterface iSmartLockInterface = this.mSmartlockService;
        if (iSmartLockInterface != null) {
            try {
                iSmartLockInterface.notifySmartLock(i);
            } catch (RemoteException e) {
                KgdLogUtil.normal(TAG, "notifySmartLock Exception = " + e.getMessage());
            }
        }
    }

    public int getActiveMode() {
        int smartLockMode;
        ISmartLockInterface iSmartLockInterface = this.mSmartlockService;
        if (iSmartLockInterface != null) {
            try {
                smartLockMode = iSmartLockInterface.getSmartLockMode();
            } catch (Exception e) {
                KgdLogUtil.normal(TAG, "getActiveMode Exception = " + e.getMessage());
                smartLockMode = 0;
            }
        } else {
            smartLockMode = 0;
        }
        KgdLogUtil.normal(TAG, "getActiveMode, mode = " + smartLockMode);
        return smartLockMode;
    }

    public void requestTrustAgent(String str) {
        Intent intent = new Intent(this.mContext, (Class<?>) SmartLockTrustAgentService.class);
        intent.putExtra(REQUEST_TRUST_AGENT_CMD, str);
        this.mContext.startServiceAsUser(intent, new UserHandle(KeyguardUpdateMonitor.getCurrentUser()));
    }

    public void onCreate() {
        registerSmartlockState();
        openConnection();
    }

    public void onDestroy() {
        unRegisterSmartlockState();
        closeConnection();
    }

    public void onStartedGoingToSleep() {
        notifySmartLock(65537);
        checkSmartLockActiveState();
    }

    public void onScreenTurningOn() {
        openConnection();
        checkSmartLockActiveState();
    }

    public void onKeyguardDone() {
        notifySmartLock(65538);
        if (KeyguardUpdateMonitor.getInstance(this.mContext).getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
            String activeTypeString = getActiveTypeString(getActiveMode());
            if (TextUtils.isEmpty(activeTypeString)) {
                return;
            }
            HashMap map = new HashMap();
            map.put(KeyguardStatistic.KEY_KEYGUARD_SMARTLOCK_MODE, activeTypeString);
            KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_SMARTLOCK_UNLOCK, map);
        }
    }
}
