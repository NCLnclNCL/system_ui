package com.coloros.backup.sdk.v2.host;

import android.app.OppoWhiteListManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.text.TextUtils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.backup.sdk.utils.BackupRestoreSrv;
import com.coloros.backup.sdk.v2.common.host.BREngineConfig;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig;
import com.coloros.backup.sdk.v2.common.utils.BRExceptionHandler;
import com.coloros.backup.sdk.v2.common.utils.BRLog;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.coloros.backup.sdk.v2.common.utils.FileUtils;
import com.coloros.backup.sdk.v2.common.utils.StaticHandler;
import com.coloros.backup.sdk.v2.exception.ServiceConnectFailException;
import com.coloros.backup.sdk.v2.host.listener.BRListener;
import com.coloros.backup.sdk.v2.host.process.BREngine;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class BRPluginProxy {
    private static final int BR_RETRY_TIMES = 3;
    private static final long PROTECT_TIME = 300000;
    private static final int RETRY_DURATION = 1500;
    private static final int SERVICE_CONNECT_RETRY_TIMES = 3;
    private static final String TAG = "BRPluginProxy";
    private static final long UPDATE_DELAY_TIME = 60000;
    private BREngine mBREngine;
    protected BREngineConfig mBREngineConfig;
    private BRExceptionHandler mBRExceptionHandler;
    protected BRListener mBRListener;
    protected BRPluginConfig mBRPluginConfig;
    private ServiceConnection mConn;
    private Context mContext;
    private HashMap<String, ParcelFileDescriptor> mFileDescriptorMap;
    private BRPluginServiceInfo mInfo;
    private final Object mInstallLock;
    private Intent mIntent;
    private volatile boolean mIsDestroy;
    private volatile boolean mIsServiceConnected;
    private volatile boolean mIsWaitReturn;
    private Messenger mMessenger;
    private Handler mPluginProtectHandler;
    private Handler mReceiverMsgHandler;
    private Handler mReceiverWorkHandler;
    private Messenger mService;
    private final Object mServiceConnectLock;
    private final Bundle mWaitForReturnLock;

    private static class ReceiverHandler extends StaticHandler<BRPluginProxy> {
        public ReceiverHandler(BRPluginProxy bRPluginProxy, Looper looper) {
            super(bRPluginProxy, looper);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.coloros.backup.sdk.v2.common.utils.StaticHandler
        public void handleMessage(Message message, BRPluginProxy bRPluginProxy) {
            BRLog.d(BRPluginProxy.TAG, "ReceiverHandler" + message.toString());
            switch (message.what) {
                case 0:
                case 1:
                case 5:
                case 6:
                case 7:
                case 8:
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                    bRPluginProxy.receiveReturn(((Bundle) message.obj).getBundle(Constants.MessagerConstants.RETURN_KEY));
                    break;
                case 2:
                    Message messageObtain = Message.obtain(message);
                    messageObtain.what = 0;
                    bRPluginProxy.mReceiverWorkHandler.sendMessage(messageObtain);
                    break;
                case 3:
                    Bundle bundle = ((Bundle) message.obj).getBundle(Constants.MessagerConstants.ARGS_KEY);
                    bundle.setClassLoader(bRPluginProxy.mContext.getClassLoader());
                    BRLog.d(BRPluginProxy.TAG, "ReceiverHandler:" + message.what + NavigationBarInflaterView.BUTTON_SEPARATOR + bundle.getInt(BRListener.ProgressConstants.MAX_COUNT, Integer.MIN_VALUE) + ", " + bundle.getInt(BRListener.ProgressConstants.COMPLETED_COUNT, Integer.MIN_VALUE));
                    bRPluginProxy.mBRListener.onProgressChanged(bRPluginProxy, bundle);
                    bRPluginProxy.updatePluginProtect();
                    break;
                case 4:
                    bRPluginProxy.mBRListener.onError(bRPluginProxy, ((Bundle) message.obj).getBundle(Constants.MessagerConstants.ARGS_KEY));
                    break;
            }
        }
    }

    private static class ReceiverWorkHandler extends StaticHandler<BRPluginProxy> {
        public ReceiverWorkHandler(BRPluginProxy bRPluginProxy, Looper looper) {
            super(bRPluginProxy, looper);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.coloros.backup.sdk.v2.common.utils.StaticHandler
        public void handleMessage(Message message, BRPluginProxy bRPluginProxy) {
            BRLog.d(BRPluginProxy.TAG, "ReceiverHandler, handleMessage, msg = " + message.toString());
            if (message.what != 0) {
                return;
            }
            if (message.obj == null) {
                BRLog.w(BRPluginProxy.TAG, "ReceiverHandler msg.obj == null");
            } else {
                bRPluginProxy.handleMsg((Intent) ((Bundle) message.obj).getParcelable(Constants.MessagerConstants.ARGS_KEY), message.arg1 == 0);
            }
        }
    }

    private static class PluginProtectHandler extends StaticHandler<BRPluginProxy> {
        public PluginProtectHandler(BRPluginProxy bRPluginProxy, Looper looper) {
            super(bRPluginProxy, looper);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.coloros.backup.sdk.v2.common.utils.StaticHandler
        public void handleMessage(Message message, BRPluginProxy bRPluginProxy) {
            BRLog.d(BRPluginProxy.TAG, "PluginProtectHandler" + message.toString());
            if (message.what != 14) {
                return;
            }
            bRPluginProxy.addPluginProtect();
        }
    }

    public BRPluginProxy(Context context, BRPluginServiceInfo bRPluginServiceInfo) {
        this(context, null, bRPluginServiceInfo, null, null);
    }

    public BRPluginProxy(Context context, BREngine bREngine, BRPluginServiceInfo bRPluginServiceInfo, Looper looper, Looper looper2) {
        this.mWaitForReturnLock = new Bundle();
        this.mServiceConnectLock = new Object();
        this.mInstallLock = new Object();
        this.mFileDescriptorMap = new HashMap<>();
        this.mConn = new ServiceConnection() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.8
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                BRLog.d(BRPluginProxy.TAG, "onServiceConnected, " + componentName);
                BRPluginProxy.this.mService = new Messenger(iBinder);
                synchronized (BRPluginProxy.this.mServiceConnectLock) {
                    BRPluginProxy.this.mIsServiceConnected = true;
                    BRPluginProxy.this.mServiceConnectLock.notifyAll();
                }
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                BRLog.d(BRPluginProxy.TAG, "onServiceDisconnected" + componentName);
                BRPluginProxy.this.mIsServiceConnected = false;
                BRPluginProxy.this.mService = null;
                synchronized (BRPluginProxy.this.mWaitForReturnLock) {
                    BRPluginProxy.this.mWaitForReturnLock.notifyAll();
                }
            }
        };
        this.mContext = context;
        this.mInfo = bRPluginServiceInfo;
        this.mIntent = bRPluginServiceInfo.getIntent();
        this.mBREngine = bREngine;
        if (looper != null) {
            this.mReceiverMsgHandler = new ReceiverHandler(this, looper);
        }
        if (looper2 != null) {
            this.mReceiverWorkHandler = new ReceiverWorkHandler(this, looper2);
        }
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper != null) {
            this.mPluginProtectHandler = new PluginProtectHandler(this, mainLooper);
        }
    }

    public void setBRListener(BRListener bRListener) {
        this.mBRListener = bRListener;
    }

    public void setBRExceptionHandler(BRExceptionHandler bRExceptionHandler) {
        this.mBRExceptionHandler = bRExceptionHandler;
    }

    public BRPluginServiceInfo getServiceInfo() {
        return this.mInfo;
    }

    public BRPluginConfig getBRPluginConfig() {
        return this.mBRPluginConfig;
    }

    public BREngineConfig getBREngineConfig() {
        return this.mBREngineConfig;
    }

    public String getPluginBackupPath() {
        if (this.mBREngineConfig.getBRType() == 0) {
            return this.mBREngineConfig.getBackupRootPath() + File.separator + this.mBRPluginConfig.getBackupFolder();
        }
        if (this.mBREngineConfig.getBRType() != 1) {
            return null;
        }
        return this.mBREngineConfig.getRestoreRootPath() + File.separator + this.mBRPluginConfig.getBackupFolder();
    }

    public void doPause(Bundle bundle) {
        sendMessage(9, bundle, 0);
    }

    public void doContinue(Bundle bundle) {
        sendMessage(10, bundle, 0);
    }

    public void cancel(Bundle bundle) {
        if (!this.mIsDestroy) {
            sendMessage(11, bundle, 0);
        }
        releaseFileDescriptors();
    }

    /* JADX INFO: Removed unreachable split cross block B:27:0x0055 */
    public void runOne(Bundle bundle) {
        int i = 0;
        ServiceConnectFailException e = null;
        while (i < 3) {
            try {
                if (this.mBREngineConfig.getBRType() == 0) {
                    create(bundle);
                    prepare(bundle);
                    backup(bundle);
                    destroy(bundle);
                    break;
                }
                if (this.mBREngineConfig.getBRType() != 1) {
                    break;
                }
                create(bundle);
                prepare(bundle);
                restore(bundle);
                destroy(bundle);
                break;
            } catch (ServiceConnectFailException e2) {
                e = e2;
                i++;
                try {
                    BRLog.e(TAG, "runOne retryTimes:" + i + ", " + e);
                } catch (Exception e3) {
                    BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
                    if (bRExceptionHandler != null) {
                        bRExceptionHandler.catchThrowable(1, e3);
                    }
                    e3.printStackTrace();
                    return;
                }
            }
        }
        if (i == 3) {
            this.mBRListener.onError(this, BRListener.ErrorHelper.buildErrorBundle(1, e.toString()));
        }
    }

    /* JADX INFO: Removed unreachable split cross block B:25:0x004f */
    public void runPreview(Bundle bundle) {
        int i = 0;
        ServiceConnectFailException e = null;
        while (i < 3) {
            try {
                if (this.mBREngineConfig.getBRType() != 0 && this.mBREngineConfig.getBRType() != 1) {
                    break;
                }
                create(bundle);
                preview(bundle);
                destroy(bundle);
                break;
            } catch (ServiceConnectFailException e2) {
                e = e2;
                i++;
                try {
                    BRLog.e(TAG, "runPreview retryTimes:" + i + ", " + e);
                } catch (Exception e3) {
                    BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
                    if (bRExceptionHandler != null) {
                        bRExceptionHandler.catchThrowable(1, e3);
                    }
                    e3.printStackTrace();
                    return;
                }
            }
        }
        if (i == 3) {
            this.mBRListener.onError(this, BRListener.ErrorHelper.buildErrorBundle(1, e.toString()));
        }
    }

    public void runBeginByManual(Bundle bundle) {
        try {
            if (this.mBREngineConfig.getBRType() == 0 || this.mBREngineConfig.getBRType() == 1) {
                create(bundle);
                prepare(bundle);
            }
        } catch (Exception e) {
            BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
            if (bRExceptionHandler != null) {
                bRExceptionHandler.catchThrowable(1, e);
            }
            e.printStackTrace();
        }
    }

    public void runStepByManual(Bundle bundle) {
        try {
            if (this.mBREngineConfig.getBRType() == 0) {
                backup(bundle);
            } else if (this.mBREngineConfig.getBRType() == 1) {
                restore(bundle);
            }
        } catch (Exception e) {
            BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
            if (bRExceptionHandler != null) {
                bRExceptionHandler.catchThrowable(1, e);
            }
            e.printStackTrace();
        }
    }

    public void runEndByManual(Bundle bundle) {
        try {
            if (this.mBREngineConfig.getBRType() == 0 || this.mBREngineConfig.getBRType() == 1) {
                destroy(bundle);
            }
        } catch (Exception e) {
            BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
            if (bRExceptionHandler != null) {
                bRExceptionHandler.catchThrowable(1, e);
            }
            e.printStackTrace();
        }
    }

    protected void create(final Bundle bundle) throws ServiceConnectFailException {
        BRLog.d(TAG, "onCreate ");
        addPluginProtect();
        this.mIsDestroy = false;
        this.mMessenger = new Messenger(this.mReceiverMsgHandler);
        connectServiceBlock();
        Bundle bundleWaitForReturn = waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.1
            @Override // java.lang.Runnable
            public void run() {
                BRPluginProxy.this.createInner(bundle);
            }
        });
        if (bundleWaitForReturn != null) {
            this.mBRPluginConfig = new BRPluginConfig(bundleWaitForReturn);
            BRLog.d(TAG, "onCreate load config:" + this.mBRPluginConfig);
            this.mBRListener.onPluginCreate(this, bundle);
            return;
        }
        BRLog.e(TAG, "onCreate result == null, load config failed!");
        throw new RuntimeException("load config failed!");
    }

    protected void preview(final Bundle bundle) throws ServiceConnectFailException {
        this.mBRListener.onPluginPreview(this, waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.2
            @Override // java.lang.Runnable
            public void run() {
                bundle.putString(Constants.MessagerConstants.PATH_KEY, BRPluginProxy.this.getPluginBackupPath());
                BRPluginProxy.this.sendMessage(13, bundle, 1);
            }
        }));
    }

    protected void prepare(final Bundle bundle) throws ServiceConnectFailException {
        this.mBRListener.onPluginPrepare(this, waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.3
            @Override // java.lang.Runnable
            public void run() {
                bundle.putString(Constants.MessagerConstants.PATH_KEY, BRPluginProxy.this.getPluginBackupPath());
                BRPluginProxy.this.sendMessage(6, bundle, 1);
            }
        }));
    }

    protected void backup(final Bundle bundle) throws ServiceConnectFailException {
        waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.4
            @Override // java.lang.Runnable
            public void run() {
                BRPluginProxy.this.sendMessage(7, bundle, 1);
            }
        });
    }

    protected void restore(final Bundle bundle) throws ServiceConnectFailException {
        waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.5
            @Override // java.lang.Runnable
            public void run() {
                BRPluginProxy.this.sendMessage(8, bundle, 1);
            }
        });
    }

    protected void destroy(final Bundle bundle) throws ServiceConnectFailException {
        this.mIsDestroy = true;
        Bundle bundleWaitForReturn = waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.6
            @Override // java.lang.Runnable
            public void run() {
                BRPluginProxy.this.sendMessage(12, bundle, 1);
            }
        });
        this.mContext.unbindService(this.mConn);
        this.mBRListener.onPluginEnd(this, bundleWaitForReturn);
        releaseFileDescriptors();
        removePluginProtect();
    }

    public Bundle invokeMethod(Bundle bundle, String str, Bundle bundle2) {
        BRLog.d(TAG, "invokeMethod");
        int i = 0;
        Bundle bundleCreateAndInvokeMethod = null;
        ServiceConnectFailException e = null;
        while (i < 3) {
            try {
                try {
                    bundleCreateAndInvokeMethod = createAndInvokeMethod(bundle, str, bundle2);
                    break;
                } catch (ServiceConnectFailException e2) {
                    e = e2;
                    i++;
                    BRLog.e(TAG, "createAndInvokeMethod retryTimes:" + i + ", " + e);
                }
            } catch (Exception e3) {
                e3.printStackTrace();
            }
        }
        if (i == 3) {
            this.mBRListener.onError(this, BRListener.ErrorHelper.buildErrorBundle(1, e.toString()));
        }
        return bundleCreateAndInvokeMethod;
    }

    private Bundle createAndInvokeMethod(Bundle bundle, final String str, final Bundle bundle2) throws ServiceConnectFailException {
        if (!this.mIsServiceConnected) {
            create(bundle);
        }
        return waitForReturn(new Runnable() { // from class: com.coloros.backup.sdk.v2.host.BRPluginProxy.7
            @Override // java.lang.Runnable
            public void run() {
                BRPluginProxy.this.invokeMethodInner(str, bundle2);
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:10:0x0013 A[Catch: all -> 0x0046, TryCatch #0 {, blocks: (B:7:0x000c, B:8:0x000f, B:10:0x0013, B:12:0x0017, B:13:0x0020, B:16:0x0029, B:17:0x002d, B:18:0x003a, B:19:0x003b), top: B:27:0x000c, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:12:0x0017 A[Catch: all -> 0x0046, TRY_LEAVE, TryCatch #0 {, blocks: (B:7:0x000c, B:8:0x000f, B:10:0x0013, B:12:0x0017, B:13:0x0020, B:16:0x0029, B:17:0x002d, B:18:0x003a, B:19:0x003b), top: B:27:0x000c, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:31:0x002d A[SYNTHETIC] */
    private Bundle waitForReturn(Runnable runnable) throws ServiceConnectFailException {
        if (this.mService == null) {
            BRLog.e(TAG, "waitForReturn, mService == null");
            throw new ServiceConnectFailException();
        }
        this.mIsWaitReturn = true;
        synchronized (this.mWaitForReturnLock) {
            if (runnable != null) {
                runnable.run();
                while (this.mIsWaitReturn) {
                    if (this.mService != null) {
                        BRLog.e(TAG, "waitForReturn, mService == null");
                        throw new ServiceConnectFailException();
                    }
                    this.mWaitForReturnLock.putBundle(Constants.MessagerConstants.RETURN_KEY, null);
                    try {
                        this.mWaitForReturnLock.wait(5000L);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                while (this.mIsWaitReturn) {
                    if (this.mService != null) {
                        BRLog.e(TAG, "waitForReturn, mService == null");
                        throw new ServiceConnectFailException();
                    }
                    this.mWaitForReturnLock.putBundle(Constants.MessagerConstants.RETURN_KEY, null);
                    this.mWaitForReturnLock.wait(5000L);
                }
            }
            throw th;
        }
        return this.mWaitForReturnLock.getBundle(Constants.MessagerConstants.RETURN_KEY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void receiveReturn(Bundle bundle) {
        synchronized (this.mWaitForReturnLock) {
            this.mIsWaitReturn = false;
            this.mWaitForReturnLock.putBundle(Constants.MessagerConstants.RETURN_KEY, bundle);
            this.mWaitForReturnLock.notify();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createInner(Bundle bundle) {
        if (bundle == null) {
            return;
        }
        Bundle bundle2 = bundle.getBundle(Constants.MessagerConstants.CONFIG_KEY);
        BREngineConfig bREngineConfig = new BREngineConfig(bundle2);
        BRPluginConfig[] localBRPlugins = BRPluginSource.getLocalBRPlugins(this.mContext);
        ArrayList arrayList = new ArrayList();
        BRLog.d(TAG, "mServiceInfo: " + this.mInfo);
        int length = localBRPlugins.length;
        for (int i = 0; i < length; i++) {
            BRPluginConfig bRPluginConfig = localBRPlugins[i];
            if (this.mInfo.getUniqueID().equals(bRPluginConfig.getUniqueID()) && this.mInfo.getVersion() == bRPluginConfig.getVersion()) {
                String[] targetPackage = bRPluginConfig.getTargetPackage();
                String packageName = this.mIntent.getComponent().getPackageName();
                for (String str : targetPackage) {
                    if (packageName.equals(str)) {
                        addShareLibs(this.mContext, str, localBRPlugins[i]);
                        arrayList.add(localBRPlugins[i].getBundle());
                        BRLog.d(TAG, "add brPluginConfigs: " + localBRPlugins[i]);
                        break;
                    }
                }
            }
        }
        Bundle bundle3 = new Bundle();
        bundle3.putParcelableArray(Constants.LoadBundle.PLUGINS, (Parcelable[]) arrayList.toArray(new Bundle[0]));
        bundle3.putBundle(Constants.MessagerConstants.CONFIG_KEY, bundle2);
        int bRType = bREngineConfig.getBRType();
        if (bRType == 0) {
            bundle3.putInt(Constants.LoadBundle.BR_TYPE, 0);
        } else if (bRType == 1) {
            bundle3.putInt(Constants.LoadBundle.BR_TYPE, 1);
        }
        sendMessage(0, bundle3, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendMessage(int i, Bundle bundle, int i2) {
        BRLog.d(TAG, "sendMessage:" + i + ", async:" + i2);
        if (this.mService == null) {
            BRLog.e(TAG, "sendMessage mService == null");
            return;
        }
        try {
            Bundle bundle2 = new Bundle();
            bundle2.putBundle(Constants.MessagerConstants.ARGS_KEY, bundle);
            Message messageObtain = Message.obtain(null, i, i2, 0, bundle2);
            messageObtain.replyTo = this.mMessenger;
            this.mService.send(messageObtain);
        } catch (Exception e) {
            e.printStackTrace();
            BRLog.d(TAG, "sendMessage " + e);
            BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
            if (bRExceptionHandler != null) {
                bRExceptionHandler.catchThrowable(1, e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invokeMethodInner(String str, Bundle bundle) {
        BRLog.d(TAG, "invokeMethod:" + str);
        if (this.mService == null) {
            BRLog.e(TAG, "sendMessage service == null");
            return;
        }
        try {
            Bundle bundle2 = new Bundle();
            bundle2.putBundle(Constants.MessagerConstants.ARGS_KEY, bundle);
            bundle2.putString(Constants.MessagerConstants.METHOD_KEY, str);
            Message messageObtain = Message.obtain(null, 1, 1, 0, bundle2);
            messageObtain.replyTo = this.mMessenger;
            this.mService.send(messageObtain);
        } catch (Exception e) {
            e.printStackTrace();
            BRLog.d(TAG, "sendMessage " + e);
        }
    }

    private void sendIntentMsg(Intent intent, boolean z) {
        BRLog.d(TAG, "sendIntentMsg:" + intent + ", async:" + z);
        if (this.mService == null) {
            BRLog.e(TAG, "sendIntentMsg mService == null");
            return;
        }
        try {
            Bundle bundle = new Bundle();
            Bundle bundle2 = new Bundle();
            bundle2.putParcelable(Constants.MessagerConstants.INTENT_KEY, intent);
            bundle.putBundle(Constants.MessagerConstants.ARGS_KEY, bundle2);
            Message messageObtain = Message.obtain(null, 2, z ? 0 : 1, 0, bundle);
            messageObtain.replyTo = this.mMessenger;
            this.mService.send(messageObtain);
        } catch (Exception e) {
            e.printStackTrace();
            BRLog.d(TAG, "sendIntentMsg " + e);
            BRExceptionHandler bRExceptionHandler = this.mBRExceptionHandler;
            if (bRExceptionHandler != null) {
                bRExceptionHandler.catchThrowable(1, e);
            }
        }
    }

    private void connectServiceBlock() {
        this.mContext.bindService(this.mIntent, this.mConn, 1);
        int i = 0;
        while (i < 3 && !this.mIsServiceConnected) {
            i++;
            synchronized (this.mServiceConnectLock) {
                try {
                    this.mServiceConnectLock.wait(i * 1500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public String toString() {
        return "BRPluginProxy_[" + this.mInfo.getUniqueID() + NavigationBarInflaterView.SIZE_MOD_END;
    }

    public void setBREngineConfig(BREngineConfig bREngineConfig) {
        this.mBREngineConfig = bREngineConfig;
    }

    public void handleMsg(Intent intent, boolean z) {
        BRLog.d(TAG, "onReceiveMsg: " + intent + NavigationBarInflaterView.BUTTON_SEPARATOR + z);
        if (intent != null) {
            String action = intent.getAction();
            Intent intentRestoreTar = null;
            if (Constants.MessagerConstants.INTENT_GET_FD.equals(action)) {
                intentRestoreTar = getFileDescriptor(intent);
            } else if (Constants.MessagerConstants.INTENT_BACKUP_APP_DATA.equals(action)) {
                intentRestoreTar = backupAppData(intent);
            } else if (Constants.MessagerConstants.INTENT_RESTORE_APP_DATA.equals(action)) {
                intentRestoreTar = restoreAppData(intent);
            } else if (Constants.MessagerConstants.INTENT_TAR.equals(action)) {
                intentRestoreTar = tar(intent);
            } else if (Constants.MessagerConstants.INTENT_RESTORE_TAR.equals(action)) {
                intentRestoreTar = restoreTar(intent);
            } else if (Constants.MessagerConstants.INTENT_INVOKE_PLUGIN_METHOD.equals(action)) {
                handleInvokeMethod(this.mBREngine, intent);
            } else {
                Constants.MessagerConstants.INTENT_INSTALL_APP.equals(action);
            }
            if (intentRestoreTar != null) {
                sendIntentMsg(intentRestoreTar, true);
            }
        }
    }

    private Intent getFileDescriptor(Intent intent) {
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_GET_FD_FILE_PATH);
        int intExtra = intent.getIntExtra(Constants.MessagerConstants.INTENT_GET_FD_FILE_FLAG, 939524096);
        File file = new File(stringExtra);
        if (!file.exists()) {
            FileUtils.mkdirs(file.getParentFile());
        }
        ParcelFileDescriptor parcelFileDescriptorOpen = null;
        try {
            parcelFileDescriptorOpen = ParcelFileDescriptor.open(file, intExtra);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        if (parcelFileDescriptorOpen != null) {
            BRLog.d(TAG, "open file success: " + stringExtra);
            this.mFileDescriptorMap.put(stringExtra, parcelFileDescriptorOpen);
        }
        intent.putExtra(Constants.MessagerConstants.INTENT_FD_KEY, parcelFileDescriptorOpen);
        return intent;
    }

    private Intent backupAppData(Intent intent) {
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_BACKUP_SRC_FOLDER);
        String stringExtra2 = intent.getStringExtra(Constants.MessagerConstants.INTENT_BACKUP_DST_FOLDER);
        if (!TextUtils.isEmpty(stringExtra2) && !TextUtils.isEmpty(stringExtra2)) {
            FileUtils.mkdirs(new File(stringExtra2));
            int iBackup = new BackupRestoreSrv().backup(stringExtra, stringExtra2);
            BRLog.d(TAG, "BackupRestoreSrv backup result: " + iBackup);
            intent.putExtra(Constants.MessagerConstants.INTENT_BACKUP_RESTORE_APP_DATA_RESULT, iBackup);
            return intent;
        }
        BRLog.e(TAG, "check: backupSrcFolder, backupDstFolder: " + stringExtra + ", " + stringExtra2);
        return null;
    }

    private Intent restoreAppData(Intent intent) {
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_RESTORE_SRC_FOLDER);
        String stringExtra2 = intent.getStringExtra(Constants.MessagerConstants.INTENT_RESTORE_DST_FOLDER);
        if (!TextUtils.isEmpty(stringExtra2) && !TextUtils.isEmpty(stringExtra2)) {
            FileUtils.mkdirs(new File(stringExtra2));
            int iRestore = new BackupRestoreSrv().restore(stringExtra, stringExtra2);
            BRLog.d(TAG, "BackupRestoreSrv restore result: " + iRestore);
            intent.putExtra(Constants.MessagerConstants.INTENT_BACKUP_RESTORE_APP_DATA_RESULT, iRestore);
            return intent;
        }
        BRLog.e(TAG, "check: restoreSrcFolder, restoreDstFolder: " + stringExtra + ", " + stringExtra2);
        return null;
    }

    private Intent tar(Intent intent) {
        int i;
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_TAR_FILE);
        String stringExtra2 = intent.getStringExtra(Constants.MessagerConstants.INTENT_TAR_SOURCE_FOLDER);
        String stringExtra3 = intent.getStringExtra(Constants.MessagerConstants.INTENT_TAR_EXCLUDE_ARGS);
        if (!TextUtils.isEmpty(stringExtra) && !TextUtils.isEmpty(stringExtra2)) {
            if (FileUtils.isEmptyFolder(new File(stringExtra2))) {
                i = 1;
                BRLog.d(TAG, "tar empty folder:" + stringExtra2);
            } else {
                int iTar = new BackupRestoreSrv().tar(stringExtra, stringExtra2, "");
                if (iTar != 0) {
                    File file = new File(stringExtra);
                    if (file.exists()) {
                        FileUtils.deleteFileOrFolder(file);
                    }
                    BRLog.i(TAG, "tar app data error, delete the file");
                }
                BRLog.i(TAG, "delete srcFolder:" + stringExtra2);
                FileUtils.deleteFileOrFolder(new File(stringExtra2));
                i = iTar;
            }
            BRLog.d(TAG, "BackupRestoreSrv tar result: " + i);
            intent.putExtra(Constants.MessagerConstants.INTENT_TAR, i);
            return intent;
        }
        BRLog.e(TAG, "check: tarFilePath, srcFolder, excludeAgrs: " + stringExtra + ", " + stringExtra2 + ", " + stringExtra3);
        return null;
    }

    private Intent restoreTar(Intent intent) {
        int iUnTar;
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_RESTORE_TAR_FILE);
        String stringExtra2 = intent.getStringExtra(Constants.MessagerConstants.INTENT_RESTORE_TAR_PACKAGE);
        String stringExtra3 = intent.getStringExtra(Constants.MessagerConstants.INTENT_TAR_EXCLUDE_ARGS);
        String stringExtra4 = intent.getStringExtra(Constants.MessagerConstants.INTENT_RESTORE_TAR_APP_DATA_DST_FOLDER);
        File dir = this.mContext.getDir(stringExtra2 + "_rtmp", 0);
        ApplicationInfo appInfo = getAppInfo(this.mContext, stringExtra2);
        if (appInfo == null) {
            intent.putExtra(Constants.MessagerConstants.INTENT_TAR, 1);
            BRLog.w(TAG, "app is not installed: " + stringExtra2);
            return intent;
        }
        String absolutePath = dir.getAbsolutePath();
        if (stringExtra4 == null) {
            stringExtra4 = appInfo.dataDir;
        }
        String str = absolutePath + "/data/data/" + appInfo.packageName;
        String str2 = absolutePath + "/" + appInfo.packageName;
        File file = new File(absolutePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        int i = -1;
        if (new File(stringExtra).exists()) {
            BRLog.d(TAG, "File(appDataTar)!= null");
            BackupRestoreSrv backupRestoreSrv = new BackupRestoreSrv();
            if (stringExtra3 != null) {
                iUnTar = backupRestoreSrv.unTar(stringExtra, absolutePath, "--exclude=" + stringExtra3);
            } else {
                iUnTar = backupRestoreSrv.unTar(stringExtra, absolutePath);
            }
            BRLog.d(TAG, "unTarResult : " + iUnTar);
            if (iUnTar != 0) {
                File file2 = new File(absolutePath);
                if (file2.exists()) {
                    FileUtils.deleteFileOrFolder(file2);
                }
                BRLog.d(TAG, "dearchive failed");
            }
            if (iUnTar == 0) {
                if (new File(str).exists() || !new File(str2).exists()) {
                    str2 = str;
                } else {
                    BRLog.d(TAG, "tarPath = " + str2);
                }
                int iRestore = backupRestoreSrv.restore(str2, stringExtra4);
                if (iRestore < 0) {
                    iRestore = backupRestoreSrv.restore(str2, stringExtra4);
                    BRLog.d(TAG, "restore data fail ,so try one more time.");
                }
                if (iRestore < 0) {
                    BRLog.d(TAG, "app data restore fail");
                } else {
                    i = 1;
                }
            }
            if (file.exists()) {
                backupRestoreSrv.cleardir(file.getAbsolutePath());
            }
        } else {
            BRLog.d(TAG, "no tar app data exit");
        }
        intent.putExtra(Constants.MessagerConstants.INTENT_TAR, i);
        return intent;
    }

    private void handleInvokeMethod(BREngine bREngine, Intent intent) {
        String stringExtra = intent.getStringExtra(Constants.MessagerConstants.INTENT_INVOKE_PLUGIN_METHOD_PLUGIN_ID);
        String stringExtra2 = intent.getStringExtra(Constants.MessagerConstants.INTENT_INVOKE_PLUGIN_METHOD_NAME);
        Bundle bundleExtra = intent.getBundleExtra(Constants.MessagerConstants.INTENT_INVOKE_PLUGIN_METHOD_ARGS);
        BRLog.d(TAG, "invokeMethod:" + stringExtra2);
        intent.putExtra(Constants.MessagerConstants.INTENT_INVOKE_PLUGIN_METHOD_RESULT, bREngine.invokeOtherPluginMethod(stringExtra, stringExtra2, bundleExtra));
        sendIntentMsg(intent, true);
    }

    private void releaseFileDescriptors() {
        for (Map.Entry<String, ParcelFileDescriptor> entry : this.mFileDescriptorMap.entrySet()) {
            try {
                ParcelFileDescriptor value = entry.getValue();
                if (value != null) {
                    value.close();
                }
            } catch (IOException e) {
                BRLog.w(TAG, "close fileDescriptor failed, path:" + entry.getKey() + e);
            }
        }
    }

    private void addShareLibs(Context context, String str, BRPluginConfig bRPluginConfig) {
        if (bRPluginConfig.isUseParentClass()) {
            return;
        }
        String[] dexPath = bRPluginConfig.getDexPath();
        String[] strArr = getAppInfo(context, str).sharedLibraryFiles;
        if (dexPath == null || strArr == null || strArr.length <= 0) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        for (String str2 : dexPath) {
            arrayList.add(str2);
        }
        for (String str3 : strArr) {
            arrayList.add(str3);
        }
        bRPluginConfig.putValue(BRPluginConfig.DEX_PATHS, (String[]) arrayList.toArray(new String[0]));
    }

    private ApplicationInfo getAppInfo(Context context, String str) {
        try {
            return context.getPackageManager().getApplicationInfo(str, 1024);
        } catch (PackageManager.NameNotFoundException unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addPluginProtect() {
        try {
            new OppoWhiteListManager(this.mContext).addStageProtectInfo(this.mInfo.getPackageName(), PROTECT_TIME);
        } catch (NoSuchMethodError unused) {
            BRLog.e(TAG, "NoSuchMethodError");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePluginProtect() {
        Handler handler = this.mPluginProtectHandler;
        if (handler == null || handler.hasMessages(14)) {
            return;
        }
        this.mPluginProtectHandler.sendEmptyMessageDelayed(14, 60000L);
    }

    private void removePluginProtect() {
        String packageName = this.mInfo.getPackageName();
        Handler handler = this.mPluginProtectHandler;
        if (handler != null) {
            handler.removeMessages(14);
        }
        try {
            new OppoWhiteListManager(this.mContext).removeStageProtectInfo(packageName);
        } catch (NoSuchMethodError unused) {
            BRLog.e(TAG, "NoSuchMethodError");
        }
    }
}
