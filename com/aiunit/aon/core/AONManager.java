package com.aiunit.aon.core;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import com.aiunit.aon.common.ConnectionCallback;
import com.aiunit.aon.utils.IAONService;
import com.aiunit.aon.utils.common.CVLog;

/* JADX INFO: loaded from: classes.dex */
public class AONManager {
    private static final String AON_SERVICE = "com.aiunit.aon.AONservice";
    private static final String CLS_NAME = "com.aiunit.aon.AONService";
    private static final String PKG_NAME = "com.aiunit.aon";
    private static final String TAG = "AONManager";
    private static ConnectionCallback mServiceConnectionStatusCallback;
    private static volatile AONManager sInstance;
    private Context mContext;
    private IAONService sAONService;
    private IBinder.DeathRecipient deathRecipient = new IBinder.DeathRecipient() { // from class: com.aiunit.aon.core.AONManager.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            CVLog.e(AONManager.TAG, "binderDied");
            AONManager.this.sAONService.asBinder().unlinkToDeath(AONManager.this.deathRecipient, 0);
            AONManager.this.sAONService = null;
        }
    };
    private ServiceConnection serviceConnection = new ServiceConnection() { // from class: com.aiunit.aon.core.AONManager.2
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            CVLog.d(AONManager.TAG, "AON service connected!");
            AONManager.this.sAONService = IAONService.Stub.asInterface(iBinder);
            try {
                AONManager.this.sAONService.asBinder().linkToDeath(AONManager.this.deathRecipient, 0);
            } catch (RemoteException e) {
                CVLog.e(AONManager.TAG, "Link to death error." + e.getMessage());
            }
            AONManager.this.notifyServiceIsConnected();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            AONManager.this.sAONService = null;
            AONManager.this.notifyServiceDisconnected();
            CVLog.d(AONManager.TAG, "service disconnected " + componentName);
        }
    };

    private AONManager() {
    }

    public static void clear() {
        mServiceConnectionStatusCallback = null;
    }

    private synchronized void connectBinderService() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.aiunit.aon", CLS_NAME));
        CVLog.d(TAG, "this.mContext.getPackageName() " + this.mContext.getPackageName() + " / intent " + intent);
        this.mContext.bindService(intent, this.serviceConnection, 1);
    }

    public static final AONManager getInstance() {
        if (sInstance == null) {
            synchronized (AONManager.class) {
                if (sInstance == null) {
                    sInstance = new AONManager();
                }
            }
        }
        return sInstance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyServiceDisconnected() {
        ConnectionCallback connectionCallback = mServiceConnectionStatusCallback;
        if (connectionCallback != null) {
            connectionCallback.onServiceDisconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyServiceIsConnected() {
        ConnectionCallback connectionCallback = mServiceConnectionStatusCallback;
        if (connectionCallback != null) {
            connectionCallback.onServiceConnect();
        }
    }

    public synchronized void release() {
        if (this.sAONService != null) {
            try {
                this.sAONService.asBinder().unlinkToDeath(this.deathRecipient, 0);
                this.mContext.unbindService(this.serviceConnection);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        mServiceConnectionStatusCallback = null;
        this.sAONService = null;
    }

    public IAONService getAONService() {
        return this.sAONService;
    }

    public String getServerState() throws RemoteException {
        CVLog.d(TAG, "getServerState");
        return getAONService().getServerState();
    }

    public String getVersionInfo() throws RemoteException {
        CVLog.d(TAG, "getVersionInfo");
        return getAONService().getVersionInfo();
    }

    public synchronized void init(Context context, ConnectionCallback connectionCallback) {
        CVLog.d(TAG, "init");
        this.mContext = context;
        mServiceConnectionStatusCallback = connectionCallback;
        if (this.sAONService != null) {
            CVLog.e(TAG, "init notifyServiceIsConnected");
            notifyServiceIsConnected();
        } else {
            CVLog.e(TAG, "init connectBinderService");
            connectBinderService();
        }
    }

    public void unBindService() {
        try {
            CVLog.d(TAG, "unbind service");
            this.mContext.unbindService(this.serviceConnection);
        } catch (Exception e) {
            CVLog.e(TAG, "unbind service connection error." + e.getMessage());
        }
    }
}
