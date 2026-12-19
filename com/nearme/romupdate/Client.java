package com.nearme.romupdate;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class Client {
    public static final String BUGLY_FILTERNAME = "sys_bugly_logconfig_switch";
    public static final String DEBUGLOG_FILTERNAME = "sys_debug_log_config";
    private static final int MSG_INIT_BUGLY = 102;
    private static final int MSG_ISDEBUG = 101;
    public static String TAG = "com.nearme.romupdate--";
    private static Client mIns;
    private CallBack mBuglyCallBack;
    private String mBuglyPackageName;
    private Context mContext;
    private DebugCallback mDebugCallBack;
    private String mDebugPackageName;
    private Handler mHandler = new Handler() { // from class: com.nearme.romupdate.Client.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 101) {
                Log.d(Client.TAG, "debug bindservice begin");
                if (Client.this.mContext == null || Client.this.mDebugCallBack == null || Client.this.mDebugPackageName == null) {
                    return;
                }
                Client client = Client.this;
                client.bindToService(client.debugConn);
                return;
            }
            if (i != 102) {
                return;
            }
            Log.d(Client.TAG, "bugly bindservice begin");
            if (Client.this.mContext == null || Client.this.mBuglyCallBack == null || Client.this.mBuglyPackageName == null) {
                return;
            }
            Client client2 = Client.this;
            client2.bindToService(client2.buglyConn);
        }
    };
    private ServiceConnection buglyConn = new ServiceConnection() { // from class: com.nearme.romupdate.Client.2
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Log.d(Client.TAG, "bugly service disconnected");
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Log.d(Client.TAG, "bugly service connected");
            ISwitchControl iSwitchControlAsInterface = ISwitchControl.Stub.asInterface(iBinder);
            boolean zIsEnableBuglyLog = false;
            try {
                zIsEnableBuglyLog = iSwitchControlAsInterface.isEnableBuglyLog(Client.this.mBuglyPackageName);
                Log.d(Client.TAG, "service: isBugly? " + zIsEnableBuglyLog);
            } catch (RemoteException e) {
                Log.d(Client.TAG, "bugly remote exception");
                e.printStackTrace();
            }
            Log.d(Client.TAG, "bugly callback begin");
            Client.this.mBuglyCallBack.isEnableBugly(zIsEnableBuglyLog);
            Client.this.mContext.unbindService(Client.this.buglyConn);
            Client.this.mBuglyCallBack = null;
            Client.this.mBuglyPackageName = null;
        }
    };
    private ServiceConnection debugConn = new ServiceConnection() { // from class: com.nearme.romupdate.Client.3
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Log.d(Client.TAG, "debug service disconnected");
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Log.d(Client.TAG, "debug service connected");
            ISwitchControl iSwitchControlAsInterface = ISwitchControl.Stub.asInterface(iBinder);
            boolean zIsDebug = false;
            try {
                zIsDebug = iSwitchControlAsInterface.isDebug(Client.this.mDebugPackageName);
                Log.d(Client.TAG, "service: isDebug? " + zIsDebug);
            } catch (RemoteException e) {
                Log.d(Client.TAG, "debug remote exception");
                e.printStackTrace();
            }
            Log.d(Client.TAG, "debug callback begin");
            Client.this.mDebugCallBack.isDebug(zIsDebug);
            Client.this.mContext.unbindService(Client.this.debugConn);
            Client.this.mDebugPackageName = null;
            Client.this.mDebugCallBack = null;
        }
    };

    public interface CallBack {
        void isEnableBugly(boolean z);
    }

    public interface DebugCallback {
        void isDebug(boolean z);
    }

    private static Client getInstance(Context context) {
        if (mIns == null) {
            mIns = new Client();
            mIns.mContext = context.getApplicationContext();
            TAG = "com.nearme.romupdate--" + context.getPackageName();
        }
        return mIns;
    }

    public static void setBuglyCallBack(Context context, CallBack callBack) {
        setBuglyCallBack(context, "", callBack);
    }

    public static void setBuglyCallBack(Context context, String str, CallBack callBack) {
        if (context == null || callBack == null || getInstance(context) == null) {
            return;
        }
        if (str == null || str.isEmpty()) {
            Client client = mIns;
            client.mBuglyPackageName = client.mContext.getPackageName();
        } else {
            mIns.mBuglyPackageName = str;
        }
        Client client2 = mIns;
        client2.mBuglyCallBack = callBack;
        Handler handler = client2.mHandler;
        handler.sendMessageDelayed(handler.obtainMessage(102), 0L);
    }

    public static void setDebugCallBack(Context context, DebugCallback debugCallback) {
        setDebugCallBack(context, "", debugCallback);
    }

    public static void setDebugCallBack(Context context, String str, DebugCallback debugCallback) {
        if (context == null || debugCallback == null || getInstance(context) == null) {
            return;
        }
        if (str == null || str.isEmpty()) {
            Client client = mIns;
            client.mDebugPackageName = client.mContext.getPackageName();
        } else {
            mIns.mDebugPackageName = str;
        }
        Client client2 = mIns;
        client2.mDebugCallBack = debugCallback;
        Handler handler = client2.mHandler;
        handler.sendMessageDelayed(handler.obtainMessage(101), 0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bindToService(ServiceConnection serviceConnection) {
        Intent intentWrapIntent = wrapIntent(this.mContext, new Intent("action.com.nearme.romupdate.RomUpdateSwitchService"));
        if (intentWrapIntent != null) {
            this.mContext.bindService(intentWrapIntent, serviceConnection, 1);
        }
    }

    public static Intent wrapIntent(Context context, Intent intent) {
        List<ResolveInfo> listQueryIntentServices = context.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            return null;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        return intent2;
    }
}
