package com.coloros.systemui.statusbar.policy;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.TrafficStats;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.UserHandle;
import android.provider.Settings;
import com.android.systemui.Dependency;
import com.color.util.ColorUnitConversionUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.statusbar.phone.StatusBarStatistic;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkSpeedMonitorController extends BroadcastReceiver {
    private static final int MSG_UPDATE_NETWORTSPEED = 0;
    private static final long NETWORK_SPEED_DELAY = 3000;
    private static final int REFRESH_INTERVAL_SECONDS = 4;
    public static final String SHOW_NETWORK_SPEED = "show_network_speed";
    private static final String TAG = "NetworkSpeedMonitorCtrl";
    private static final long TIME_UNIT = 1000;
    private Context mContext;
    private boolean mIsSwitchOpening;
    private CopyOnWriteArrayList<NetworkSpeedChanged> mNetworkSpeedChangedCallbacks;
    private long mSpeed;
    private Timer mTimer;
    private ColorUnitConversionUtils mUtils;
    private MyTimerTask myTimerTask;
    private boolean mIsFirstLoad = true;
    private Handler mHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER)) { // from class: com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 0) {
                return;
            }
            NetworkSpeedMonitorController networkSpeedMonitorController = NetworkSpeedMonitorController.this;
            networkSpeedMonitorController.notifyChanged(networkSpeedMonitorController.mSpeed);
        }
    };
    private final IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController.2
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            NetworkSpeedMonitorController.this.isSwitchOpening();
            NetworkSpeedMonitorController.this.mIsFirstLoad = true;
            NetworkSpeedMonitorController.this.refreshSpeedStatus();
        }
    };
    private ContentObserver mNetworkSpeedObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            NetworkSpeedMonitorController.this.isSwitchOpening();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, NetworkSpeedMonitorController.TAG, "mNetworkSpeedObserver_refreshSpeedView");
            NetworkSpeedMonitorController.this.refreshSpeedStatus();
        }
    };

    public interface NetworkSpeedChanged {
        void onChanged(long j, int i);
    }

    public NetworkSpeedMonitorController(Context context) {
        this.mIsSwitchOpening = false;
        this.mContext = context;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        context.registerReceiverAsUser(this, UserHandle.ALL, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        this.mTimer = new Timer();
        this.mUtils = new ColorUnitConversionUtils(this.mContext);
        this.mNetworkSpeedChangedCallbacks = new CopyOnWriteArrayList<>();
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        this.mIsSwitchOpening = Settings.System.getIntForUser(this.mContext.getContentResolver(), SHOW_NETWORK_SPEED, 0, ActivityManager.getCurrentUser()) != 0;
    }

    private String getNetworkSpeedStr(long j) {
        return this.mUtils.getSpeedValue(j);
    }

    private boolean isNetworkConnected() {
        NetworkInfo activeNetworkInfoForUid = ((ConnectivityManager) this.mContext.getSystemService("connectivity")).getActiveNetworkInfoForUid(ActivityManager.getCurrentUser(), true);
        boolean z = activeNetworkInfoForUid != null && activeNetworkInfoForUid.isConnected();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isNetworkConnected = " + z);
        return z;
    }

    public boolean shouldShowNetworkSpeed() {
        return this.mIsSwitchOpening && isNetworkConnected();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void isSwitchOpening() {
        this.mIsSwitchOpening = Settings.System.getIntForUser(this.mContext.getContentResolver(), SHOW_NETWORK_SPEED, 0, ActivityManager.getCurrentUser()) != 0;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isSwitchOpened = " + this.mIsSwitchOpening);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action.equals("android.net.conn.CONNECTIVITY_CHANGE") || action.equals("android.intent.action.TIME_SET") || action.equals("android.intent.action.TIMEZONE_CHANGED")) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "receive action : " + action);
            refreshSpeedStatus();
            this.mIsFirstLoad = true;
        }
    }

    public void refreshSpeedStatus() {
        if (shouldShowNetworkSpeed()) {
            notifyChanged(0L);
            if (this.myTimerTask != null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "before schedule_myTimerTask.cancel()");
                this.myTimerTask.cancel();
                this.mTimer.purge();
            }
            this.myTimerTask = new MyTimerTask();
            this.mTimer.schedule(this.myTimerTask, NETWORK_SPEED_DELAY, 4000L);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mTimer.schedule()");
        } else {
            notifyChanged(0L);
            this.mIsFirstLoad = true;
            if (this.myTimerTask != null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "refreshSpeedView_myTimerTask.cancel()");
                this.myTimerTask.cancel();
                this.mTimer.purge();
            }
        }
        StatusBarStatistic.collectStatusBarIconStatus(this.mContext, "NetSpeed", "0", shouldShowNetworkSpeed() ? "1" : "0");
    }

    public void registerNetworkSpeedObserver(Context context) {
        context.getContentResolver().registerContentObserver(Settings.System.getUriFor(SHOW_NETWORK_SPEED), false, this.mNetworkSpeedObserver, -1);
    }

    public void unRegisterNetworkSpeedObserver(Context context) {
        context.getContentResolver().unregisterContentObserver(this.mNetworkSpeedObserver);
    }

    public void registerNetworkSpeedChanged(NetworkSpeedChanged networkSpeedChanged) {
        CopyOnWriteArrayList<NetworkSpeedChanged> copyOnWriteArrayList = this.mNetworkSpeedChangedCallbacks;
        if (copyOnWriteArrayList != null) {
            copyOnWriteArrayList.add(networkSpeedChanged);
        }
    }

    public void unRegisterNetworkSpeedChanged(NetworkSpeedChanged networkSpeedChanged) {
        CopyOnWriteArrayList<NetworkSpeedChanged> copyOnWriteArrayList = this.mNetworkSpeedChangedCallbacks;
        if (copyOnWriteArrayList != null) {
            copyOnWriteArrayList.remove(networkSpeedChanged);
        }
    }

    public void initNetworkSpeed() {
        isSwitchOpening();
        CopyOnWriteArrayList<NetworkSpeedChanged> copyOnWriteArrayList = this.mNetworkSpeedChangedCallbacks;
        if (copyOnWriteArrayList != null) {
            Iterator<NetworkSpeedChanged> it = copyOnWriteArrayList.iterator();
            while (it.hasNext()) {
                it.next().onChanged(0L, shouldShowNetworkSpeed() ? 0 : 8);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyChanged(long j) {
        int i = shouldShowNetworkSpeed() ? 0 : 8;
        CopyOnWriteArrayList<NetworkSpeedChanged> copyOnWriteArrayList = this.mNetworkSpeedChangedCallbacks;
        if (copyOnWriteArrayList != null) {
            Iterator<NetworkSpeedChanged> it = copyOnWriteArrayList.iterator();
            while (it.hasNext()) {
                it.next().onChanged(j, i);
            }
        }
    }

    private class MyTimerTask extends TimerTask {
        long mIncrementRxBytes;
        long mOldRxBytes;

        private MyTimerTask() {
            this.mOldRxBytes = 0L;
            this.mIncrementRxBytes = 0L;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (!NetworkSpeedMonitorController.this.shouldShowNetworkSpeed()) {
                if (NetworkSpeedMonitorController.this.myTimerTask != null) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, NetworkSpeedMonitorController.TAG, "run_myTimerTask.cancel()");
                    NetworkSpeedMonitorController.this.myTimerTask.cancel();
                    NetworkSpeedMonitorController.this.mTimer.purge();
                }
                NetworkSpeedMonitorController.this.mIsFirstLoad = true;
            } else {
                long totalRxBytes = ((TrafficStats.getTotalRxBytes() + TrafficStats.getTotalTxBytes()) - TrafficStats.getLoopbackTxBytes()) - TrafficStats.getLoopbackRxBytes();
                this.mIncrementRxBytes = totalRxBytes - this.mOldRxBytes;
                this.mOldRxBytes = totalRxBytes;
                if (NetworkSpeedMonitorController.this.mIsFirstLoad) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, NetworkSpeedMonitorController.TAG, "NetWorkSpeed is first load.");
                    this.mIncrementRxBytes = 0L;
                    NetworkSpeedMonitorController.this.mIsFirstLoad = false;
                }
                if (this.mIncrementRxBytes < 0) {
                    this.mIncrementRxBytes = 0L;
                }
                long j = this.mIncrementRxBytes / 4;
                NetworkSpeedMonitorController.this.mSpeed = j;
                LogUtil.internal(LogUtil.TAG_STATUSBAR, NetworkSpeedMonitorController.TAG, "NetWorkSpeed refresh totalBytes=" + totalRxBytes + ", incrementPs=" + j + ", mSpeed=" + NetworkSpeedMonitorController.this.mSpeed);
            }
            Message messageObtainMessage = NetworkSpeedMonitorController.this.mHandler.obtainMessage();
            messageObtainMessage.what = 0;
            NetworkSpeedMonitorController.this.mHandler.sendMessage(messageObtainMessage);
            LogUtil.internal(LogUtil.TAG_STATUSBAR, NetworkSpeedMonitorController.TAG, "send MSG_UPDATE_NETWORTSPEED");
        }
    }
}
