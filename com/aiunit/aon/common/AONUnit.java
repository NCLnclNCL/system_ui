package com.aiunit.aon.common;

import android.content.Context;
import android.os.Looper;
import android.os.Process;
import android.os.RemoteException;
import com.aiunit.aon.AON.constants.AONError;
import com.aiunit.aon.core.AONManager;
import com.aiunit.aon.utils.IAONService;
import com.aiunit.aon.utils.common.CVLog;
import com.aiunit.aon.utils.common.CVStatus;

/* JADX INFO: loaded from: classes.dex */
public abstract class AONUnit {
    protected static final int PIXEL_LIMIT = 20000000;
    private static final String TAG = "AONUnit";
    private AONManager mAONManager;
    protected IAONService service = null;

    public abstract int getEngineType();

    protected AONUnit(Context context) {
    }

    private boolean checkInWorkThread() {
        return Thread.currentThread() != Looper.getMainLooper().getThread();
    }

    public void destroy() {
        AONManager aONManager = this.mAONManager;
        if (aONManager != null) {
            aONManager.release();
            this.mAONManager = null;
        }
    }

    public void init(Context context, ConnectionCallback connectionCallback) {
        if (context == null) {
            CVLog.e(TAG, "init context is null ");
        }
        CVLog.d(TAG, "init");
        this.mAONManager = AONManager.getInstance();
        this.mAONManager.init(context, connectionCallback);
    }

    public void checkThread() {
        if (checkInWorkThread()) {
            return;
        }
        CVLog.e(TAG, "detect should do in work thread");
    }

    public String getVersionInfo() throws RemoteException {
        return this.mAONManager.getVersionInfo();
    }

    public int prepareService() {
        checkThread();
        AONManager aONManager = this.mAONManager;
        if (aONManager == null) {
            CVLog.e(TAG, "mAONManager == null");
            return AONError.ERR_SERVER_DISCONNECTED;
        }
        this.service = aONManager.getAONService();
        CVLog.e(TAG, "prepareService: this.service " + this.service);
        if (this.service != null) {
            return 0;
        }
        CVLog.e(TAG, "Bind service Failed.");
        return AONError.ERR_SERVER_DISCONNECTED;
    }

    public CVStatus release() throws RemoteException {
        CVLog.d(TAG, "release() engine type:" + getEngineType() + "thread" + Process.myTid());
        if (this.service != null) {
            return CVStatus.STATUS_OK;
        }
        CVLog.e(TAG, "Service disconnected : this.service is null ");
        return CVStatus.STATUS_ERROR_DISCONNECTED;
    }
}
