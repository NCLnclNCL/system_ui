package com.coloros.systemui.notification.envelope;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.PowerManager;
import android.os.RemoteException;
import android.view.IOppoWindowManagerImpl;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AutoOpenNotificationHandler {
    private static final String TAG = "AutoOpenNotificationHandler";
    private Context mContext;
    private Notification mPendingEnvelope;
    private Object mLock = new Object();
    private boolean mNeedScreenOnAction = false;
    private boolean mNeedUnLockAction = false;
    private boolean mRegistered = false;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.envelope.AutoOpenNotificationHandler.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            synchronized (AutoOpenNotificationHandler.this.mLock) {
                if (action.equals("android.intent.action.SCREEN_ON") && AutoOpenNotificationHandler.this.mNeedScreenOnAction && AutoOpenNotificationHandler.this.mPendingEnvelope != null) {
                    AutoOpenNotificationHandler.this.unLockScreen();
                } else if (action.equals("android.intent.action.USER_PRESENT") && AutoOpenNotificationHandler.this.mNeedUnLockAction && AutoOpenNotificationHandler.this.mPendingEnvelope != null) {
                    AutoOpenNotificationHandler.this.openNotification();
                }
            }
        }
    };

    public AutoOpenNotificationHandler(Context context) {
        this.mContext = context;
        registerAutoOpenNotificationReceiver();
    }

    public void onScreenOff(Notification notification) {
        synchronized (this.mLock) {
            this.mPendingEnvelope = notification;
            this.mNeedScreenOnAction = true;
            wakeUpScreen();
        }
    }

    public void onKeyguardStatus(Notification notification) {
        synchronized (this.mLock) {
            this.mPendingEnvelope = notification;
            this.mNeedUnLockAction = true;
            unLockScreen();
        }
    }

    private void wakeUpScreen() {
        this.mNeedUnLockAction = true;
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager.isInteractive()) {
            return;
        }
        PowerManager.WakeLock wakeLockNewWakeLock = powerManager.newWakeLock(805306378, "AutoOpenNotificationHandler : wakeUpScreen");
        wakeLockNewWakeLock.acquire();
        wakeLockNewWakeLock.release();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unLockScreen() {
        this.mNeedScreenOnAction = false;
        KeyguardManager keyguardManager = (KeyguardManager) this.mContext.getSystemService("keyguard");
        IOppoWindowManagerImpl iOppoWindowManagerImpl = new IOppoWindowManagerImpl();
        if (keyguardManager.inKeyguardRestrictedInputMode()) {
            try {
                iOppoWindowManagerImpl.requestKeyguard("unlockOrShowSecurity");
            } catch (RemoteException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--RequestKeyguard failed");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openNotification() {
        try {
            try {
                this.mPendingEnvelope.contentIntent.send();
            } catch (PendingIntent.CanceledException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open notification");
            }
        } finally {
            this.mNeedScreenOnAction = false;
            this.mNeedUnLockAction = false;
            this.mPendingEnvelope = null;
        }
    }

    public void registerAutoOpenNotificationReceiver() {
        synchronized (this.mLock) {
            if (!this.mRegistered) {
                this.mRegistered = true;
                this.mContext.registerReceiver(this.mReceiver, new IntentFilter());
            }
        }
    }

    public void unRegisterAutoOpenNotificationReceiver() {
        synchronized (this.mLock) {
            if (this.mRegistered) {
                this.mRegistered = false;
                this.mContext.unregisterReceiver(this.mReceiver);
            }
        }
    }
}
