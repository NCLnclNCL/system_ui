package com.coloros.systemui.keyguard.helper;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class LauncherMessenger implements Handler.Callback {
    private static final String LAUNCHER_CLASS_FOR_KEYGUARD_BIND = "com.oppo.keyguardservice.KeyGuardDismissedService";
    private static final String LAUNCHER_PKG = "com.oppo.launcher";
    public static final int MSG_HIDE_LAUNCHER_CONTENT = 1;
    public static final int MSG_SHOW_LAUNCHER_CONTENT = 2;
    private static final String TAG = "LauncherMessenger";
    private static volatile LauncherMessenger sInstance;
    private Context mContext;
    private Message mMessage;
    private Message mMessageBackUp;
    private Messenger mMessenger;
    private boolean mServiceConnecting;
    private boolean mLauncherPageHided = false;
    private boolean mLauncherHasHide = false;
    private ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.coloros.systemui.keyguard.helper.LauncherMessenger.1
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r3v3, types: [com.coloros.systemui.keyguard.helper.LauncherMessenger] */
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LauncherMessenger.this.mServiceConnecting = false;
            LauncherMessenger.this.mMessenger = new Messenger(iBinder);
            if (LauncherMessenger.this.mMessageBackUp != null) {
                try {
                    try {
                        LauncherMessenger.this.mMessenger.send(LauncherMessenger.this.mMessageBackUp);
                        LauncherMessenger.this.setLauncherPageHided(false);
                    } catch (RemoteException e) {
                        KgdLogUtil.wraning(LauncherMessenger.TAG, "onServiceConnected RemoteException = " + e);
                    }
                } finally {
                    LauncherMessenger.this.mMessageBackUp = null;
                }
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            LauncherMessenger.this.mMessenger = null;
        }
    };
    private final Runnable mBindLauncherServiceRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.helper.LauncherMessenger.2
        @Override // java.lang.Runnable
        public void run() {
            ComponentName componentName = new ComponentName("com.oppo.launcher", LauncherMessenger.LAUNCHER_CLASS_FOR_KEYGUARD_BIND);
            Intent intent = new Intent();
            intent.setComponent(componentName);
            LauncherMessenger.this.mContext.bindService(intent, LauncherMessenger.this.mServiceConnection, 1);
        }
    };
    private Handler mHandler = new Handler(this);

    public static LauncherMessenger getInstance(Context context) {
        if (sInstance == null) {
            synchronized (LauncherMessenger.class) {
                if (sInstance == null) {
                    sInstance = new LauncherMessenger(context.getApplicationContext());
                }
            }
        }
        return sInstance;
    }

    private LauncherMessenger(Context context) {
        this.mContext = context;
    }

    public void sendMessage(int i, boolean z) {
        if (LogUtil.sNormal) {
            KgdLogUtil.normal(TAG, "sendMessage what = " + i + ",  force = " + z);
        }
        if (z) {
            setLauncherPageHided(i != 1);
        }
        if (this.mHandler.hasMessages(i)) {
            this.mHandler.removeMessages(i);
        }
        if (i == 2) {
            if (!this.mLauncherHasHide) {
                return;
            } else {
                this.mLauncherHasHide = false;
            }
        } else {
            this.mLauncherHasHide = true;
        }
        this.mHandler.sendEmptyMessage(i);
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        int i = message.what;
        if (i != 1) {
            if (i == 2) {
                if (this.mLauncherPageHided) {
                    sendMessageToLauncher(message.what);
                } else if (this.mServiceConnecting) {
                    this.mMessageBackUp = Message.obtain((Handler) null, 2);
                    this.mMessageBackUp.arg1 = 0;
                }
            } else {
                KgdLogUtil.wraning(TAG, "Unhandled message");
                return false;
            }
        } else if (!this.mLauncherPageHided) {
            sendMessageToLauncher(message.what);
        }
        return true;
    }

    private void unBindLauncherService() {
        if (this.mMessenger != null) {
            this.mContext.unbindService(this.mServiceConnection);
        }
    }

    private void bindLauncherService() {
        this.mServiceConnecting = true;
        if (KeyguardThreadUtil.hasSameTaskInWorkLooper(this.mBindLauncherServiceRunnable)) {
            return;
        }
        KeyguardThreadUtil.runOnWorkThread(this.mBindLauncherServiceRunnable);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v3 */
    /* JADX WARN: Type inference failed for: r0v4, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r0v6 */
    private void sendMessageToLauncher(int i) {
        if (LogUtil.sNormal) {
            KgdLogUtil.normal(TAG, "sendMessageToLauncher what = " + i + " mMessenger = " + this.mMessenger);
        }
        this.mMessage = Message.obtain((Handler) null, i);
        ?? r0 = i != 1 ? 0 : 1;
        Message message = this.mMessage;
        message.arg1 = r0;
        Messenger messenger = this.mMessenger;
        if (messenger == null) {
            bindLauncherService();
            return;
        }
        try {
            messenger.send(message);
            setLauncherPageHided(r0);
        } catch (RemoteException e) {
            KgdLogUtil.wraning(TAG, "sendMessageToLauncher RemoteException = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLauncherPageHided(boolean z) {
        if (LogUtil.sNormal) {
            KgdLogUtil.normal(TAG, "setLauncherPageHided before = " + this.mLauncherPageHided + " after = " + z);
        }
        this.mLauncherPageHided = z;
    }
}
