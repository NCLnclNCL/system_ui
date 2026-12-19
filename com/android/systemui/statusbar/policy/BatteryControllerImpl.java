package com.android.systemui.statusbar.policy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.util.Log;
import androidx.annotation.Nullable;
import com.android.internal.annotations.VisibleForTesting;
import com.android.settingslib.fuelgauge.BatterySaverUtils;
import com.android.settingslib.fuelgauge.Estimate;
import com.android.settingslib.utils.PowerUtil;
import com.android.systemui.DemoMode;
import com.android.systemui.Dependency;
import com.android.systemui.power.EnhancedEstimates;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.statusbar.observer.LowPowerSaveModeObserver;
import com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class BatteryControllerImpl extends BroadcastReceiver implements BatteryController {
    public static final String ACTION_LEVEL_TEST = "com.android.systemui.BATTERY_LEVEL_TEST";
    private static final int UPDATE_GRANULARITY_MSEC = 60000;
    protected boolean mAodPowerSave;
    private final ArrayList<BatteryController.BatteryStateChangeCallback> mChangeCallbacks;
    protected boolean mCharged;
    protected boolean mCharging;
    private final Context mContext;
    public IBatteryControllerHelper mControllerHelper;
    private boolean mDemoMode;
    private Estimate mEstimate;
    private final EnhancedEstimates mEstimates;
    private final ArrayList<BatteryController.EstimateFetchCompletion> mFetchCallbacks;
    private boolean mFetchingEstimate;
    private final Handler mHandler;
    private boolean mHasReceivedBattery;
    protected int mLevel;
    protected boolean mPluggedIn;
    private final PowerManager mPowerManager;
    protected boolean mPowerSave;
    private boolean mTestmode;
    private static final String TAG = "BatteryController";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    @Inject
    public BatteryControllerImpl(Context context, EnhancedEstimates enhancedEstimates) {
        this(context, enhancedEstimates, (PowerManager) context.getSystemService(PowerManager.class));
    }

    @VisibleForTesting
    BatteryControllerImpl(Context context, EnhancedEstimates enhancedEstimates, PowerManager powerManager) {
        this.mChangeCallbacks = new ArrayList<>();
        this.mFetchCallbacks = new ArrayList<>();
        this.mTestmode = false;
        this.mHasReceivedBattery = false;
        this.mFetchingEstimate = false;
        this.mControllerHelper = (IBatteryControllerHelper) ColorOSSystemUiManager.getInstance().getComponent(IBatteryControllerHelper.class);
        this.mContext = context;
        this.mHandler = new Handler();
        this.mPowerManager = powerManager;
        this.mEstimates = enhancedEstimates;
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            new LowPowerSaveModeObserver() { // from class: com.android.systemui.statusbar.policy.BatteryControllerImpl.1
                @Override // com.coloros.systemui.common.observer.AbstractObserver
                protected void onChange(boolean z) {
                    super.onChange(z);
                    BatteryControllerImpl.this.updatePowerSave();
                }
            }.registerForUserSwitch(this.mContext, false);
        }
        registerReceiver();
        updatePowerSave();
        updateEstimate();
    }

    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        intentFilter.addAction("android.os.action.POWER_SAVE_MODE_CHANGED");
        intentFilter.addAction("android.os.action.POWER_SAVE_MODE_CHANGING");
        intentFilter.addAction(ACTION_LEVEL_TEST);
        IBatteryControllerHelper iBatteryControllerHelper = this.mControllerHelper;
        if (iBatteryControllerHelper != null) {
            iBatteryControllerHelper.addBroadcastAction(intentFilter);
        }
        this.mContext.registerReceiver(this, intentFilter);
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController, com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("BatteryController state:");
        printWriter.print("  mLevel=");
        printWriter.println(this.mLevel);
        printWriter.print("  mPluggedIn=");
        printWriter.println(this.mPluggedIn);
        printWriter.print("  mCharging=");
        printWriter.println(this.mCharging);
        printWriter.print("  mCharged=");
        printWriter.println(this.mCharged);
        printWriter.print("  mPowerSave=");
        printWriter.println(this.mPowerSave);
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController
    public void setPowerSaveMode(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setPowerSaveMode " + z);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            BatterySaverUtils.setPowerSaveMode(this.mContext, z, false);
        } else {
            BatterySaverUtils.setPowerSaveMode(this.mContext, z, true);
        }
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(BatteryController.BatteryStateChangeCallback batteryStateChangeCallback) {
        synchronized (this.mChangeCallbacks) {
            this.mChangeCallbacks.add(batteryStateChangeCallback);
        }
        if (this.mHasReceivedBattery) {
            batteryStateChangeCallback.onBatteryLevelChanged(this.mLevel, this.mPluggedIn, this.mCharging);
            batteryStateChangeCallback.onPowerSaveChanged(this.mPowerSave);
        }
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(BatteryController.BatteryStateChangeCallback batteryStateChangeCallback) {
        synchronized (this.mChangeCallbacks) {
            this.mChangeCallbacks.remove(batteryStateChangeCallback);
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, Intent intent) {
        String action = intent.getAction();
        boolean z = true;
        if (action.equals("android.intent.action.BATTERY_CHANGED")) {
            if (!this.mTestmode || intent.getBooleanExtra("testmode", false)) {
                this.mHasReceivedBattery = true;
                this.mLevel = (int) ((intent.getIntExtra("level", 0) * 100.0f) / intent.getIntExtra("scale", 100));
                this.mPluggedIn = intent.getIntExtra("plugged", 0) != 0;
                int intExtra = intent.getIntExtra("status", 1);
                this.mCharged = intExtra == 5;
                IBatteryControllerHelper iBatteryControllerHelper = this.mControllerHelper;
                if (iBatteryControllerHelper != null) {
                    this.mCharging = iBatteryControllerHelper.isCharging(intent);
                    this.mControllerHelper.handleWirelessBroadcast(intent);
                } else {
                    if (!this.mCharged && intExtra != 2) {
                        z = false;
                    }
                    this.mCharging = z;
                }
                fireBatteryLevelChanged();
                return;
            }
            return;
        }
        if (action.equals("android.os.action.POWER_SAVE_MODE_CHANGED")) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onReceive ACTION_POWER_SAVE_MODE_CHANGED");
            updatePowerSave();
            return;
        }
        if (action.equals("android.os.action.POWER_SAVE_MODE_CHANGING")) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onReceive ACTION_POWER_SAVE_MODE_CHANGING");
            setPowerSave(intent.getBooleanExtra("mode", false));
        } else {
            if (action.equals(ACTION_LEVEL_TEST)) {
                this.mTestmode = true;
                this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.policy.BatteryControllerImpl.2
                    int saveLevel;
                    boolean savePlugged;
                    int curLevel = 0;
                    int incr = 1;
                    Intent dummy = new Intent("android.intent.action.BATTERY_CHANGED");

                    {
                        this.saveLevel = BatteryControllerImpl.this.mLevel;
                        this.savePlugged = BatteryControllerImpl.this.mPluggedIn;
                    }

                    @Override // java.lang.Runnable
                    public void run() {
                        int i = this.curLevel;
                        if (i < 0) {
                            BatteryControllerImpl.this.mTestmode = false;
                            this.dummy.putExtra("level", this.saveLevel);
                            this.dummy.putExtra("plugged", this.savePlugged);
                            this.dummy.putExtra("testmode", false);
                        } else {
                            this.dummy.putExtra("level", i);
                            this.dummy.putExtra("plugged", this.incr > 0 ? 1 : 0);
                            this.dummy.putExtra("testmode", true);
                        }
                        context.sendBroadcast(this.dummy);
                        if (BatteryControllerImpl.this.mTestmode) {
                            int i2 = this.curLevel;
                            int i3 = this.incr;
                            this.curLevel = i2 + i3;
                            if (this.curLevel == 100) {
                                this.incr = i3 * (-1);
                            }
                            BatteryControllerImpl.this.mHandler.postDelayed(this, 200L);
                        }
                    }
                });
                return;
            }
            IBatteryControllerHelper iBatteryControllerHelper2 = this.mControllerHelper;
            if (iBatteryControllerHelper2 != null) {
                iBatteryControllerHelper2.handleBroadcast(intent);
                fireBatteryLevelChanged();
            }
        }
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController
    public boolean isPowerSave() {
        return this.mPowerSave;
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController
    public boolean isAodPowerSave() {
        return this.mAodPowerSave;
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController
    public void getEstimatedTimeRemainingString(BatteryController.EstimateFetchCompletion estimateFetchCompletion) {
        synchronized (this.mFetchCallbacks) {
            this.mFetchCallbacks.add(estimateFetchCompletion);
        }
        updateEstimateInBackground();
    }

    @Nullable
    private String generateTimeRemainingString() {
        synchronized (this.mFetchCallbacks) {
            if (this.mEstimate == null) {
                return null;
            }
            NumberFormat.getPercentInstance().format(((double) this.mLevel) / 100.0d);
            return PowerUtil.getBatteryRemainingShortStringFormatted(this.mContext, this.mEstimate.getEstimateMillis());
        }
    }

    private void updateEstimateInBackground() {
        if (this.mFetchingEstimate) {
            return;
        }
        this.mFetchingEstimate = true;
        ((Handler) Dependency.get(Dependency.BG_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$BatteryControllerImpl$Q2m5_jQFbUIrN5-x5MkihyCoos8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateEstimateInBackground$0$BatteryControllerImpl();
            }
        });
    }

    public /* synthetic */ void lambda$updateEstimateInBackground$0$BatteryControllerImpl() {
        synchronized (this.mFetchCallbacks) {
            this.mEstimate = null;
            if (this.mEstimates.isHybridNotificationEnabled()) {
                updateEstimate();
            }
        }
        this.mFetchingEstimate = false;
        ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.statusbar.policy.-$$Lambda$BatteryControllerImpl$xVvPxv9usTpbGvWx3jH4_VH1nvI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.notifyEstimateFetchCallbacks();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyEstimateFetchCallbacks() {
        synchronized (this.mFetchCallbacks) {
            String strGenerateTimeRemainingString = generateTimeRemainingString();
            Iterator<BatteryController.EstimateFetchCompletion> it = this.mFetchCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onBatteryRemainingEstimateRetrieved(strGenerateTimeRemainingString);
            }
            this.mFetchCallbacks.clear();
        }
    }

    private void updateEstimate() {
        this.mEstimate = Estimate.getCachedEstimateIfAvailable(this.mContext);
        if (this.mEstimate == null) {
            this.mEstimate = this.mEstimates.getEstimate();
            Estimate estimate = this.mEstimate;
            if (estimate != null) {
                Estimate.storeCachedEstimate(this.mContext, estimate);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePowerSave() {
        setPowerSave(this.mPowerManager.isPowerSaveMode());
    }

    private void setPowerSave(boolean z) {
        if (z == this.mPowerSave) {
            return;
        }
        this.mPowerSave = z;
        this.mAodPowerSave = this.mPowerManager.getPowerSaveState(14).batterySaverEnabled;
        StringBuilder sb = new StringBuilder();
        sb.append("Power save is ");
        sb.append(this.mPowerSave ? "on" : "off");
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
        if (DEBUG) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append("Power save is ");
            sb2.append(this.mPowerSave ? "on" : "off");
            Log.d(TAG, sb2.toString());
        }
        firePowerSaveChanged();
    }

    protected void fireBatteryLevelChanged() {
        synchronized (this.mChangeCallbacks) {
            int size = this.mChangeCallbacks.size();
            for (int i = 0; i < size; i++) {
                this.mChangeCallbacks.get(i).onBatteryLevelChanged(this.mLevel, this.mPluggedIn, this.mCharging);
            }
        }
    }

    private void firePowerSaveChanged() {
        synchronized (this.mChangeCallbacks) {
            int size = this.mChangeCallbacks.size();
            for (int i = 0; i < size; i++) {
                this.mChangeCallbacks.get(i).onPowerSaveChanged(this.mPowerSave);
            }
        }
    }

    @Override // com.android.systemui.DemoMode
    public void dispatchDemoCommand(String str, Bundle bundle) {
        if (!this.mDemoMode && str.equals(DemoMode.COMMAND_ENTER)) {
            this.mDemoMode = true;
            this.mContext.unregisterReceiver(this);
            return;
        }
        if (this.mDemoMode && str.equals(DemoMode.COMMAND_EXIT)) {
            this.mDemoMode = false;
            registerReceiver();
            updatePowerSave();
        } else if (this.mDemoMode && str.equals(DemoMode.COMMAND_BATTERY)) {
            String string = bundle.getString("level");
            String string2 = bundle.getString("plugged");
            String string3 = bundle.getString("powersave");
            if (string != null) {
                this.mLevel = Math.min(Math.max(Integer.parseInt(string), 0), 100);
            }
            if (string2 != null) {
                this.mPluggedIn = Boolean.parseBoolean(string2);
            }
            if (string3 != null) {
                this.mPowerSave = string3.equals("true");
                firePowerSaveChanged();
            }
            fireBatteryLevelChanged();
        }
    }
}
