package com.android.systemui.statusbar.policy;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.util.SparseArray;
import com.android.internal.annotations.VisibleForTesting;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.google.android.collect.Lists;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import org.codeaurora.internal.Client;
import org.codeaurora.internal.IExtTelephony;
import org.codeaurora.internal.INetworkCallback;
import org.codeaurora.internal.NetworkCallbackBase;
import org.codeaurora.internal.NrConfigType;
import org.codeaurora.internal.NrIconType;
import org.codeaurora.internal.ServiceUtil;
import org.codeaurora.internal.SignalStrength;
import org.codeaurora.internal.Status;
import org.codeaurora.internal.Token;

/* JADX INFO: loaded from: classes2.dex */
public class FiveGServiceClient {
    private static final boolean DEBUG;
    private static final int DELAY_INCREMENT = 2000;
    private static final int DELAY_MILLISECOND = 3000;
    private static final int MAX_RETRY = 4;
    private static final int MESSAGE_NOTIFIY_MONITOR_CALLBACK = 1026;
    private static final int MESSAGE_REBIND = 1024;
    private static final int MESSAGE_REINIT = 1025;
    private static final int SIGNAL_GOOD_THRESHOLD = -105;
    private static final int SIGNAL_GREAT_THRESHOLD = -95;
    private static final int SIGNAL_MODERATE_THRESHOLD = -115;
    private static final String TAG = "FiveGServiceClient";
    private static FiveGServiceClient sInstance;
    private Client mClient;
    private Context mContext;
    private IExtTelephony mNetworkService;
    private String mPackageName;
    private boolean mServiceConnected;
    private final ArrayList<WeakReference<KeyguardUpdateMonitorCallback>> mKeyguardUpdateMonitorCallbacks = Lists.newArrayList();

    @VisibleForTesting
    final SparseArray<IFiveGStateListener> mStatesListeners = new SparseArray<>();
    private final SparseArray<FiveGServiceState> mCurrentServiceStates = new SparseArray<>();
    private final SparseArray<FiveGServiceState> mLastServiceStates = new SparseArray<>();
    private int mBindRetryTimes = 0;
    private int mInitRetryTimes = 0;
    private Handler mHandler = new Handler() { // from class: com.android.systemui.statusbar.policy.FiveGServiceClient.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            switch (message.what) {
                case 1024:
                    FiveGServiceClient.this.binderService();
                    break;
                case 1025:
                    FiveGServiceClient.this.initFiveGServiceState();
                    break;
                case FiveGServiceClient.MESSAGE_NOTIFIY_MONITOR_CALLBACK /* 1026 */:
                    FiveGServiceClient.this.notifyMonitorCallback();
                    break;
            }
        }
    };
    private ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.android.systemui.statusbar.policy.FiveGServiceClient.2
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Log.d(FiveGServiceClient.TAG, "onServiceConnected:" + iBinder);
            try {
                FiveGServiceClient.this.mNetworkService = IExtTelephony.Stub.asInterface(iBinder);
                FiveGServiceClient.this.mClient = FiveGServiceClient.this.mNetworkService.registerCallback(FiveGServiceClient.this.mPackageName, FiveGServiceClient.this.mCallback);
                FiveGServiceClient.this.mServiceConnected = true;
                FiveGServiceClient.this.initFiveGServiceState();
                Log.d(FiveGServiceClient.TAG, "Client = " + FiveGServiceClient.this.mClient);
            } catch (Exception e) {
                Log.d(FiveGServiceClient.TAG, "onServiceConnected: Exception = " + e);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Log.d(FiveGServiceClient.TAG, "onServiceDisconnected:" + componentName);
            cleanup();
        }

        @Override // android.content.ServiceConnection
        public void onBindingDied(ComponentName componentName) {
            Log.d(FiveGServiceClient.TAG, "onBindingDied:" + componentName);
            cleanup();
            if (FiveGServiceClient.this.mBindRetryTimes < 4) {
                Log.d(FiveGServiceClient.TAG, "try to re-bind");
                FiveGServiceClient.this.mHandler.sendEmptyMessageDelayed(1024, (FiveGServiceClient.this.mBindRetryTimes * 2000) + 3000);
            }
        }

        private void cleanup() {
            Log.d(FiveGServiceClient.TAG, "cleanup");
            FiveGServiceClient.this.mServiceConnected = false;
            FiveGServiceClient.this.mNetworkService = null;
            FiveGServiceClient.this.mClient = null;
        }
    };

    @VisibleForTesting
    protected INetworkCallback mCallback = new NetworkCallbackBase() { // from class: com.android.systemui.statusbar.policy.FiveGServiceClient.3
        @Override // org.codeaurora.internal.NetworkCallbackBase, org.codeaurora.internal.INetworkCallback
        public void onSignalStrength(int i, Token token, Status status, SignalStrength signalStrength) throws RemoteException {
            if (FiveGServiceClient.DEBUG) {
                Log.d(FiveGServiceClient.TAG, "onSignalStrength: slotId=" + i + " token=" + token + " status=" + status + " signalStrength=" + signalStrength);
            }
            if (status.get() != 1 || signalStrength == null) {
                return;
            }
            FiveGServiceClient.this.updateLevel(signalStrength.getRsrp(), FiveGServiceClient.this.getCurrentServiceState(i));
            FiveGServiceClient.this.notifyListenersIfNecessary(i);
        }

        @Override // org.codeaurora.internal.NetworkCallbackBase, org.codeaurora.internal.INetworkCallback
        public void on5gConfigInfo(int i, Token token, Status status, NrConfigType nrConfigType) throws RemoteException {
            Log.d(FiveGServiceClient.TAG, "on5gConfigInfo: slotId = " + i + " token = " + token + " status" + status + " NrConfigType = " + nrConfigType);
            if (status.get() == 1) {
                FiveGServiceClient.this.getCurrentServiceState(i).mNrConfigType = nrConfigType.get();
                FiveGServiceClient.this.notifyListenersIfNecessary(i);
            }
        }

        @Override // org.codeaurora.internal.NetworkCallbackBase, org.codeaurora.internal.INetworkCallback
        public void onNrIconType(int i, Token token, Status status, NrIconType nrIconType) throws RemoteException {
            Log.d(FiveGServiceClient.TAG, "onNrIconType: slotId = " + i + " token = " + token + " status" + status + " NrIconType = " + nrIconType);
            if (status.get() == 1) {
                FiveGServiceState currentServiceState = FiveGServiceClient.this.getCurrentServiceState(i);
                currentServiceState.mNrIconType = nrIconType.get();
                FiveGServiceClient.this.update5GIcon(currentServiceState, i);
                FiveGServiceClient.this.notifyListenersIfNecessary(i);
            }
        }
    };

    public interface IFiveGStateListener {
        void onStateChanged(FiveGServiceState fiveGServiceState);
    }

    static {
        Log.isLoggable(TAG, 3);
        DEBUG = true;
    }

    public static class FiveGServiceState {
        private int mLevel = 0;
        private int mNrConfigType = 0;
        private int mNrIconType = -1;
        private MobileSignalController.MobileIconGroup mIconGroup = TelephonyIcons.UNKNOWN;

        public boolean isNrIconTypeValid() {
            int i = this.mNrIconType;
            return (i == -1 || i == 0) ? false : true;
        }

        @VisibleForTesting
        public MobileSignalController.MobileIconGroup getIconGroup() {
            return this.mIconGroup;
        }

        @VisibleForTesting
        public int getSignalLevel() {
            return this.mLevel;
        }

        @VisibleForTesting
        int getNrConfigType() {
            return this.mNrConfigType;
        }

        @VisibleForTesting
        int getNrIconType() {
            return this.mNrIconType;
        }

        public void copyFrom(FiveGServiceState fiveGServiceState) {
            this.mLevel = fiveGServiceState.mLevel;
            this.mNrConfigType = fiveGServiceState.mNrConfigType;
            this.mIconGroup = fiveGServiceState.mIconGroup;
            this.mNrIconType = fiveGServiceState.mNrIconType;
        }

        public boolean equals(FiveGServiceState fiveGServiceState) {
            return this.mLevel == fiveGServiceState.mLevel && this.mNrConfigType == fiveGServiceState.mNrConfigType && this.mIconGroup == fiveGServiceState.mIconGroup && this.mNrIconType == fiveGServiceState.mNrIconType;
        }

        public String toString() {
            return "mLevel=" + this.mLevel + ", mNrConfigType=" + this.mNrConfigType + ", mNrIconType=" + this.mNrIconType + ", mIconGroup=" + this.mIconGroup;
        }
    }

    public FiveGServiceClient(Context context) {
        this.mContext = context;
        this.mPackageName = this.mContext.getPackageName();
    }

    public static FiveGServiceClient getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new FiveGServiceClient(context);
        }
        return sInstance;
    }

    public void registerCallback(KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback) {
        this.mKeyguardUpdateMonitorCallbacks.add(new WeakReference<>(keyguardUpdateMonitorCallback));
    }

    public void registerListener(int i, IFiveGStateListener iFiveGStateListener) {
        Log.d(TAG, "registerListener phoneId=" + i);
        this.mStatesListeners.put(i, iFiveGStateListener);
        if (!isServiceConnected()) {
            binderService();
        } else {
            initFiveGServiceState(i);
        }
    }

    public void unregisterListener(int i) {
        Log.d(TAG, "unregisterListener phoneId=" + i);
        this.mStatesListeners.remove(i);
        this.mCurrentServiceStates.remove(i);
        this.mLastServiceStates.remove(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void binderService() {
        boolean zBindService = ServiceUtil.bindService(this.mContext, this.mServiceConnection);
        Log.d(TAG, " bind service " + zBindService);
        if (zBindService || this.mBindRetryTimes >= 4 || this.mHandler.hasMessages(1024)) {
            return;
        }
        this.mHandler.sendEmptyMessageDelayed(1024, (this.mBindRetryTimes * 2000) + 3000);
        this.mBindRetryTimes++;
    }

    public boolean isServiceConnected() {
        return this.mServiceConnected;
    }

    @VisibleForTesting
    public FiveGServiceState getCurrentServiceState(int i) {
        return getServiceState(i, this.mCurrentServiceStates);
    }

    private FiveGServiceState getLastServiceState(int i) {
        return getServiceState(i, this.mLastServiceStates);
    }

    private static FiveGServiceState getServiceState(int i, SparseArray<FiveGServiceState> sparseArray) {
        FiveGServiceState fiveGServiceState = sparseArray.get(i);
        if (fiveGServiceState != null) {
            return fiveGServiceState;
        }
        FiveGServiceState fiveGServiceState2 = new FiveGServiceState();
        sparseArray.put(i, fiveGServiceState2);
        return fiveGServiceState2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyListenersIfNecessary(int i) {
        FiveGServiceState currentServiceState = getCurrentServiceState(i);
        FiveGServiceState lastServiceState = getLastServiceState(i);
        if (currentServiceState.equals(lastServiceState)) {
            return;
        }
        if (DEBUG) {
            Log.d(TAG, "phoneId(" + i + ") Change in state from " + lastServiceState + " \n\tto " + currentServiceState);
        }
        lastServiceState.copyFrom(currentServiceState);
        IFiveGStateListener iFiveGStateListener = this.mStatesListeners.get(i);
        if (iFiveGStateListener != null) {
            iFiveGStateListener.onStateChanged(currentServiceState);
        }
        this.mHandler.sendEmptyMessage(MESSAGE_NOTIFIY_MONITOR_CALLBACK);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initFiveGServiceState() {
        Log.d(TAG, "initFiveGServiceState size=" + this.mStatesListeners.size());
        for (int i = 0; i < this.mStatesListeners.size(); i++) {
            initFiveGServiceState(this.mStatesListeners.keyAt(i));
        }
    }

    private void initFiveGServiceState(int i) {
        Log.d(TAG, "mNetworkService=" + this.mNetworkService + " mClient=" + this.mClient);
        if (this.mNetworkService == null || this.mClient == null) {
            return;
        }
        Log.d(TAG, "query 5G service state for phoneId " + i);
        try {
            queryNrSignalStrength(i);
            Log.d(TAG, "query5gConfigInfo result:" + this.mNetworkService.query5gConfigInfo(i, this.mClient));
            Log.d(TAG, "queryNrIconType result:" + this.mNetworkService.queryNrIconType(i, this.mClient));
        } catch (DeadObjectException e) {
            Log.e(TAG, "initFiveGServiceState: Exception = " + e);
            Log.d(TAG, "try to re-binder service");
            this.mInitRetryTimes = 0;
            this.mServiceConnected = false;
            this.mNetworkService = null;
            this.mClient = null;
            binderService();
        } catch (Exception e2) {
            Log.d(TAG, "initFiveGServiceState: Exception = " + e2);
            if (this.mInitRetryTimes >= 4 || this.mHandler.hasMessages(1025)) {
                return;
            }
            this.mHandler.sendEmptyMessageDelayed(1025, (this.mInitRetryTimes * 2000) + 3000);
            this.mInitRetryTimes++;
        }
    }

    public void queryNrSignalStrength(int i) {
        if (this.mNetworkService != null && this.mClient != null) {
            Log.d(TAG, "query queryNrSignalStrength for phoneId " + i);
            try {
                Log.d(TAG, "queryNrSignalStrength result:" + this.mNetworkService.queryNrSignalStrength(i, this.mClient));
                return;
            } catch (Exception e) {
                Log.e(TAG, "queryNrSignalStrength " + e);
                return;
            }
        }
        Log.e(TAG, "query queryNrSignalStrength for phoneId " + i);
    }

    @VisibleForTesting
    void update5GIcon(FiveGServiceState fiveGServiceState, int i) {
        fiveGServiceState.mIconGroup = getNrIconGroup(fiveGServiceState.mNrIconType, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLevel(int i, FiveGServiceState fiveGServiceState) {
        if (i == Integer.MAX_VALUE) {
            fiveGServiceState.mLevel = 0;
            return;
        }
        if (i >= SIGNAL_GREAT_THRESHOLD) {
            fiveGServiceState.mLevel = 4;
            return;
        }
        if (i >= SIGNAL_GOOD_THRESHOLD) {
            fiveGServiceState.mLevel = 3;
        } else if (i >= SIGNAL_MODERATE_THRESHOLD) {
            fiveGServiceState.mLevel = 2;
        } else {
            fiveGServiceState.mLevel = 1;
        }
    }

    private MobileSignalController.MobileIconGroup getNrIconGroup(int i, int i2) {
        MobileSignalController.MobileIconGroup mobileIconGroup = TelephonyIcons.UNKNOWN;
        if (i != 1) {
            return i != 2 ? mobileIconGroup : TelephonyIcons.FIVE_G_UWB;
        }
        return TelephonyIcons.FIVE_G_BASIC;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyMonitorCallback() {
        for (int i = 0; i < this.mKeyguardUpdateMonitorCallbacks.size(); i++) {
            KeyguardUpdateMonitorCallback keyguardUpdateMonitorCallback = this.mKeyguardUpdateMonitorCallbacks.get(i).get();
            if (keyguardUpdateMonitorCallback != null) {
                keyguardUpdateMonitorCallback.onRefreshCarrierInfo();
            }
        }
    }
}
