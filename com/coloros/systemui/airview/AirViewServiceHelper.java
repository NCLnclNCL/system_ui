package com.coloros.systemui.airview;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.UserHandle;
import com.coloros.airview.IAirViewProxy;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AirViewServiceHelper {
    private static final String AIR_VIEW_ACTION = "coloros.intent.action.AIR_VIEW_SERVICE";
    private static final String AIR_VIEW_PKG = "com.coloros.floatassistant";
    private static final String TAG = "AirViewServiceHelper";
    private static volatile AirViewServiceHelper sInstance;
    private Context mContext;
    private IAirViewProxy mIAirViewProxy;
    private boolean mIsBind;
    private ServiceConnection mAirViewConnection = new ServiceConnection() { // from class: com.coloros.systemui.airview.AirViewServiceHelper.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LogUtil.normal(LogUtil.TAG_AV, AirViewServiceHelper.TAG, "onServiceConnected");
            AirViewServiceHelper.this.mIsBind = true;
            AirViewServiceHelper.this.mIAirViewProxy = IAirViewProxy.Stub.asInterface(iBinder);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.normal(LogUtil.TAG_AV, AirViewServiceHelper.TAG, "onServiceDisconnected");
            AirViewServiceHelper.this.mIsBind = false;
        }
    };
    private Intent mIntent = new Intent(AIR_VIEW_ACTION);

    private AirViewServiceHelper() {
        this.mIntent.setPackage(AIR_VIEW_PKG);
    }

    public static AirViewServiceHelper getInstance() {
        if (sInstance == null) {
            synchronized (AirViewServiceHelper.class) {
                if (sInstance == null) {
                    sInstance = new AirViewServiceHelper();
                }
            }
        }
        return sInstance;
    }

    public void bindService(Context context) {
        if (context == null || this.mIsBind) {
            return;
        }
        this.mContext = context;
        int currentUser = ActivityManager.getCurrentUser();
        UserHandle userHandle = new UserHandle(currentUser);
        LogUtil.normal(LogUtil.TAG_AV, TAG, "bind airview service, and userId = " + currentUser + "; userHandle = " + userHandle);
        this.mContext.bindServiceAsUser(this.mIntent, this.mAirViewConnection, 1, userHandle);
        LogUtil.normal(LogUtil.TAG_AV, TAG, "bind airview service successfully");
    }

    public void unBindService() {
        Context context = this.mContext;
        if (context == null || !this.mIsBind) {
            return;
        }
        this.mIsBind = false;
        try {
            context.unbindService(this.mAirViewConnection);
            LogUtil.normal(LogUtil.TAG_AV, TAG, "unbind airview service successfully");
        } catch (Throwable unused) {
            LogUtil.wraning(LogUtil.TAG_AV, TAG, "Service is killed or unbind.");
        }
    }
}
