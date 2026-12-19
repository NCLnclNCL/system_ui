package com.coloros.systemui.airview;

import android.app.ActivityManager;
import android.app.IProcessObserver;
import android.content.Context;
import android.os.RemoteException;
import androidx.slice.core.SliceHints;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.stackdivider.Divider;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.stackdivider.ISplitScreenListener;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class AirViewObserverManager {
    private static final String TAG = "AirViewObserverManager";
    private static volatile AirViewObserverManager sInstance;
    private Context mContext;
    private boolean mIsAVToggleOffBySuperPower;
    private boolean mIsSettingObserversRegistered;
    private boolean mIsSystemObserversRegistered;
    private Set<String> mSupportGameSet = new HashSet();
    private Set<String> mAliveGameSet = new HashSet();
    private AirViewServiceHelper mAirViewServiceHelper = AirViewServiceHelper.getInstance();
    private IProcessObserver mIProcessObserver = new IProcessObserver.Stub() { // from class: com.coloros.systemui.airview.AirViewObserverManager.1
        public void onForegroundServicesChanged(int i, int i2, int i3) throws RemoteException {
        }

        public void onForegroundActivitiesChanged(int i, int i2, boolean z) throws RemoteException {
            if (z) {
                String nameForUid = AirViewObserverManager.this.mContext.getPackageManager().getNameForUid(i2);
                LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onForegroundActivitiesChanged: pkg name->" + nameForUid);
                if (nameForUid == null || !AirViewObserverManager.this.mSupportGameSet.contains(nameForUid)) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onForegroundActivitiesChanged: the activative process->" + nameForUid);
                AirViewObserverManager.this.mAliveGameSet.add(nameForUid);
                AirViewObserverManager.this.mAirViewServiceHelper.bindService(AirViewObserverManager.this.mContext);
            }
        }

        public void onProcessDied(int i, int i2) throws RemoteException {
            String nameForUid = AirViewObserverManager.this.mContext.getPackageManager().getNameForUid(i2);
            LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onProcessDied: pkg name->" + nameForUid);
            if (nameForUid == null || !AirViewObserverManager.this.mSupportGameSet.contains(nameForUid)) {
                return;
            }
            if (!AirViewObserverManager.this.isMainProcessAlive(nameForUid)) {
                AirViewObserverManager.this.mAliveGameSet.remove(nameForUid);
                LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "the supported app " + nameForUid + " is dead, alive game size->" + AirViewObserverManager.this.mAliveGameSet.size());
                if (AirViewObserverManager.this.mAliveGameSet.isEmpty()) {
                    AirViewObserverManager.this.mAirViewServiceHelper.unBindService();
                    return;
                }
                return;
            }
            LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onProcessDied: the main process of " + nameForUid + " is still alive");
        }
    };
    private ISplitScreenListener mSplitScreenObserver = new ISplitScreenListener() { // from class: com.coloros.systemui.airview.AirViewObserverManager.2
        @Override // com.coloros.systemui.stackdivider.ISplitScreenListener
        public void onDockedStackExistsChanged(boolean z) {
            LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onDockedStackExistsChanged: split screen is open " + z);
            AirViewSettingsValueProxy.setSplitScreenToggleState(AirViewObserverManager.this.mContext, z ? 1 : 0);
        }
    };
    private final IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.airview.AirViewObserverManager.3
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onUnlocked() {
            LogUtil.normal(LogUtil.TAG_AV, AirViewObserverManager.TAG, "onUserSwitchComplete: user switch completed and execute unbind service");
            AirViewObserverManager.this.mAirViewServiceHelper.unBindService();
        }
    };
    private IObserverListener mIObserverListener = new IObserverListener() { // from class: com.coloros.systemui.airview.-$$Lambda$AirViewObserverManager$_ilHy0FvtJDeupHQvZ25j7M6ckk
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$AirViewObserverManager(z);
        }
    };

    public /* synthetic */ void lambda$new$0$AirViewObserverManager(boolean z) {
        boolean zIsSuperPowerSaveState = SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState();
        int globalToggleState = AirViewSettingsValueProxy.getGlobalToggleState(this.mContext);
        if (zIsSuperPowerSaveState && globalToggleState == 1) {
            this.mIsAVToggleOffBySuperPower = true;
            AirViewSettingsValueProxy.setGlobalToggleState(this.mContext, 0);
        } else if (this.mIsAVToggleOffBySuperPower) {
            this.mIsAVToggleOffBySuperPower = false;
            AirViewSettingsValueProxy.setGlobalToggleState(this.mContext, 1);
        }
    }

    private AirViewObserverManager() {
    }

    public static AirViewObserverManager getInstance() {
        if (sInstance == null) {
            synchronized (AirViewObserverManager.class) {
                if (sInstance == null) {
                    sInstance = new AirViewObserverManager();
                }
            }
        }
        return sInstance;
    }

    public void registerSettingObservers(Context context) {
        if (context == null || this.mIsSettingObserversRegistered) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AV, TAG, "register Setting Observers");
        this.mContext = context;
        this.mIsSettingObserversRegistered = true;
        GlobalToggleObserver.getInstance().registerForUserSwitch(this.mContext, -1, false);
        SuperPowerSaveSettingsObserver.getInstance().addListener(this.mIObserverListener);
    }

    public void registerSystemObservers(Context context) {
        if (context == null || this.mIsSystemObserversRegistered) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AV, TAG, "register System Observers");
        this.mContext = context;
        this.mIsSystemObserversRegistered = true;
        this.mSupportGameSet = RomUpdateParserUtils.getGamePackageNameList(this.mContext);
        ((Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class)).addCallback(this.mSplitScreenObserver);
        try {
            ActivityManager.getService().registerProcessObserver(this.mIProcessObserver);
        } catch (RemoteException e) {
            LogUtil.wraning(LogUtil.TAG_AV, TAG, "registerProcessObserver exception: " + e.toString());
        }
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
    }

    public void unRegisterSystemObservers() {
        if (this.mContext == null || !this.mIsSystemObserversRegistered) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AV, TAG, "unregister System Observers");
        this.mIsSystemObserversRegistered = false;
        ((Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class)).removeCallback(this.mSplitScreenObserver);
        try {
            ActivityManager.getService().unregisterProcessObserver(this.mIProcessObserver);
        } catch (RemoteException e) {
            LogUtil.wraning(LogUtil.TAG_AV, TAG, "unregisterProcessObserver exception: " + e.toString());
        }
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
    }

    public boolean isAirViewEnabled() {
        return GlobalToggleObserver.getInstance().isGlobalToggleOn();
    }

    public void onAirViewTogglesChanged(Context context) {
        if (isAirViewEnabled()) {
            getInstance().registerSystemObservers(context);
        } else {
            AirViewServiceHelper.getInstance().unBindService();
            getInstance().unRegisterSystemObservers();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isMainProcessAlive(String str) {
        ActivityManager activityManager = (ActivityManager) this.mContext.getSystemService(SliceHints.HINT_ACTIVITY);
        if (activityManager == null) {
            return false;
        }
        Iterator<ActivityManager.RunningAppProcessInfo> it = activityManager.getRunningAppProcesses().iterator();
        while (it.hasNext()) {
            if (it.next().processName.equals(str)) {
                return true;
            }
        }
        return false;
    }

    public void setSupportGameSet(Set<String> set) {
        this.mSupportGameSet = set;
    }
}
