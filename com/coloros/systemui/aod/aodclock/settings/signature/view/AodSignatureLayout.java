package com.coloros.systemui.aod.aodclock.settings.signature.view;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryStatus;
import com.coloros.systemui.aod.aodclock.off.notification.CurvedViewController;
import com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.aod.common.DreamHelper;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodSignatureLayout extends FrameLayout implements IAodClockPolicy {
    private static final String TAG = "AodSignatureLayout";
    private PendingIntent mAlarmIntent;
    private AlarmManager mAlarmManager;
    private final BroadcastReceiver mAlarmReceiver;
    private BatteryStatus mBatteryStatus;
    private Context mContext;
    private CurvedViewController mCurvedViewController;
    private boolean mFirstShowFromSleep;
    private int mFirstSuspendDelay;
    private Handler mHandler;
    private boolean mHasRegisterAodBroadcast;
    private boolean mHasRegisterReceiver;
    private int mLastPosition;
    private SignatureLayout mSignatureLayout;
    private int mSuspendDelay;
    private final Runnable mSuspendSetRunnable;
    private int mTopOffset;
    private int mUpdateCount;
    private final BroadcastReceiver mWakeAodReceiver;
    private PendingIntent mWakeIntent;

    public void onAodDreamingStarted() {
    }

    public AodSignatureLayout(Context context) {
        this(context, null);
    }

    public AodSignatureLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodSignatureLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mLastPosition = -2;
        this.mUpdateCount = -1;
        this.mFirstShowFromSleep = true;
        this.mTopOffset = 0;
        this.mSuspendSetRunnable = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.AodSignatureLayout.1
            @Override // java.lang.Runnable
            public void run() {
                if (AodData.getInstance(AodSignatureLayout.this.mContext).isShowingCurvedDisplay()) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_AOD, AodSignatureLayout.TAG, "postDelayed: STATE_DOZE_SUSPEND ");
                if (AodData.getInstance(AodSignatureLayout.this.mContext).isAodIsInShow()) {
                    AodSignatureLayout.this.updateAodDozeStateAndStart(4);
                } else {
                    AodSignatureLayout.this.updateAodDozeStateAndStart(1);
                }
                if (AodData.getInstance(AodSignatureLayout.this.mContext).isFirstTimeInAod()) {
                    AodData.getInstance(AodSignatureLayout.this.mContext).setFirstTimeInAod(false);
                }
                AodManager.getInstance(AodSignatureLayout.this.mContext).releaseWakeLock();
            }
        };
        this.mWakeAodReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.AodSignatureLayout.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                LogUtil.normal(LogUtil.TAG_AOD, AodSignatureLayout.TAG, "wake Aod up");
                DreamHelper.getInstance().onDreamingStarted();
            }
        };
        this.mAlarmReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.AodSignatureLayout.3
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                AodClockHelper.getInstance().performTimeUpdate();
            }
        };
        this.mContext = getContext();
        LayoutInflater.from(this.mContext).inflate(R.layout.aod_signature_layout, (ViewGroup) this, true);
        this.mSignatureLayout = (SignatureLayout) findViewById(R.id.signature);
        this.mHandler = new Handler();
        if (!KeyguardFeatureOption.isSupportMotorHardWare()) {
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.keyguard_lock_height);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
            this.mTopOffset = dimensionPixelSize + dimensionPixelSize2;
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "mLockIconHeight-->" + dimensionPixelSize + "  mStatusBarHeight-->" + dimensionPixelSize2 + "  mTopOffset-->" + this.mTopOffset);
        }
        AodClockHelper.getInstance().initAodClockHelper(this);
        if (AodFeatureOptions.isSupportAod() && !AodData.getInstance(context).isAodClose()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "AOD switch: ON ");
            initAodData();
            registerAodBroadcast();
            registerAlarmBroadcast();
        }
        this.mCurvedViewController = new CurvedViewController(this.mContext);
    }

    private void initAodData() {
        this.mBatteryStatus = new BatteryStatus(this.mContext);
        this.mFirstSuspendDelay = AodFeatureOptions.isMtkPlatform() ? 400 : 2000;
        AodFeatureOptions.isMtkPlatform();
        this.mSuspendDelay = 1000;
        this.mUpdateCount = 0;
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
    }

    public void onAodClockLayoutDestroy() {
        if (AodFeatureOptions.isSupportAod() && !AodData.getInstance(this.mContext).isAodClose()) {
            unregisterAodBroadcast();
        }
        if (this.mHasRegisterReceiver) {
            this.mContext.unregisterReceiver(this.mAlarmReceiver);
        }
        this.mCurvedViewController.onViewDestroy();
    }

    public void startShowAod() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "startShowAod");
        AodData.getInstance(this.mContext).setAodIsInShow(true);
        AodData.getInstance(this.mContext).setFirstTimeInAod(true);
        AodData.getInstance(this.mContext).setAodDelayState(false);
        performTimeUpdate();
    }

    private void updateLayout() {
        this.mSignatureLayout.updateSignature();
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void performTimeUpdate() {
        if (AodData.getInstance(this.mContext).isAodClose()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "performTimeUpdate : return because aod is closed");
            return;
        }
        if (AodData.getInstance(this.mContext).isAodEnableTimeOpen() && !CommonUtils.checkInDuration(this.mContext)) {
            long millisToBeginTime = CommonUtils.getMillisToBeginTime(this.mContext);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "performTimeUpdate: suspend and make a alarm to wake up. timeToStartInMillis is " + millisToBeginTime);
            this.mAlarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + millisToBeginTime, this.mWakeIntent);
            AodManager.getInstance(this.mContext).acquireWakeLock(2000L);
            updateAodDozeStateAndStart(3);
            this.mFirstShowFromSleep = true;
            setVisibility(8);
            AodData.getInstance(this.mContext).setAodIsInShow(false);
            setAodSuspendState();
            return;
        }
        this.mBatteryStatus.updateInfo();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "performTimeUpdate-Battery Status: " + this.mBatteryStatus);
        if (this.mBatteryStatus.isLowBattery()) {
            hideClock();
            return;
        }
        setVisibility(0);
        if (this.mFirstShowFromSleep) {
            updateLayout();
            this.mFirstShowFromSleep = false;
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(10000L);
        updateAodDozeStateAndStart(3);
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.-$$Lambda$AodSignatureLayout$24jj9x9xtq6P_WDO3FHHRKFEUe0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateContentAndPosition();
            }
        }, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContentAndPosition() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: mUpdateCount is " + this.mUpdateCount);
        if (this.mUpdateCount % 2 == 0) {
            int nextPosition = AodManager.getInstance(this.mContext).getNextPosition();
            while (Math.abs(this.mLastPosition - nextPosition) < 2) {
                nextPosition = AodManager.getInstance(this.mContext).getNextPosition();
            }
            this.mLastPosition = nextPosition;
            int nextNormalPosition = AodManager.getInstance(this.mContext).getNextNormalPosition(nextPosition);
            int i = this.mTopOffset;
            if (nextNormalPosition < i) {
                nextNormalPosition = i;
            }
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: mTopOffset-->" + this.mTopOffset + "   topMargin-->" + nextNormalPosition);
            updateNextPosition(nextNormalPosition);
            StringBuilder sb = new StringBuilder();
            sb.append("updateContentAndPosition: position = ");
            sb.append(nextPosition);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, sb.toString());
        }
        this.mUpdateCount++;
        setExactTimeForAlarm(CalendarUtils.getNextRtcTime());
        setAodSuspendState();
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void setAodSuspendState() {
        BatteryStatus batteryStatus;
        this.mHandler.removeCallbacks(this.mSuspendSetRunnable);
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            this.mHandler.postDelayed(this.mSuspendSetRunnable, this.mFirstSuspendDelay);
            return;
        }
        if (!AodFeatureOptions.isMtkPlatform() && (batteryStatus = this.mBatteryStatus) != null && batteryStatus.isCharging()) {
            this.mSuspendDelay = 1000;
        }
        this.mHandler.postDelayed(this.mSuspendSetRunnable, this.mSuspendDelay);
    }

    private void registerAodBroadcast() {
        Intent intent = new Intent(AodConstants.AOD_WAKEUP_TIME_ACTION);
        intent.setPackage(this.mContext.getPackageName());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(intent.getAction());
        this.mContext.registerReceiver(this.mWakeAodReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        this.mWakeIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456);
        this.mHasRegisterAodBroadcast = true;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "registerAodBroadcast: with oppo safe permissions");
    }

    private void unregisterAodBroadcast() {
        PendingIntent pendingIntent = this.mWakeIntent;
        if (pendingIntent != null) {
            this.mAlarmManager.cancel(pendingIntent);
        }
        if (this.mHasRegisterAodBroadcast) {
            this.mContext.unregisterReceiver(this.mWakeAodReceiver);
            this.mHasRegisterAodBroadcast = false;
        }
    }

    public void onAodDreamingStopped() {
        this.mHandler.removeCallbacks(this.mSuspendSetRunnable);
        AodData.getInstance(this.mContext).setAodIsInShow(false);
    }

    public void showClock() {
        this.mFirstShowFromSleep = true;
        this.mUpdateCount = 1;
        AodManager.getInstance(this.mContext).acquireWakeLock(1000L);
        setVisibility(0);
        performTimeUpdate();
        AodData.getInstance(this.mContext).setAodIsInShow(true);
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void hideClock() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "hideClock");
        AodData.getInstance(this.mContext).setAodIsInShow(false);
        PendingIntent pendingIntent = this.mWakeIntent;
        if (pendingIntent != null) {
            this.mAlarmManager.cancel(pendingIntent);
        }
        setVisibility(8);
        updateAodDozeStateAndStart(1);
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void updateAodDozeStateAndStart(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateAodDozeStateAndStart: state is " + i);
        DreamHelper.getInstance().setAodDozeScreenState(i);
        DreamHelper.getInstance().onStartDozing();
    }

    public void updateNextPosition(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNextPosition: position is " + i);
        DreamHelper.getInstance().updateNextPosition(i);
    }

    public void setAodDozeScreenState(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "setAodDozeScreenState: state is " + i);
        DreamHelper.getInstance().setAodDozeScreenState(i);
    }

    private void cancelAlarmIntent() {
        PendingIntent pendingIntent;
        AlarmManager alarmManager = this.mAlarmManager;
        if (alarmManager == null || (pendingIntent = this.mAlarmIntent) == null) {
            return;
        }
        alarmManager.cancel(pendingIntent);
    }

    public void setExactTimeForAlarm(long j) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "setExactTimeForAlarm: timeToAlarm is " + j);
        this.mAlarmManager.setExactAndAllowWhileIdle(0, j, this.mAlarmIntent);
    }

    public void registerAlarmBroadcast() {
        Intent intent = new Intent(AodConstants.AOD_UPDATE_TIME_ACTION);
        intent.setPackage(this.mContext.getPackageName());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(intent.getAction());
        this.mContext.registerReceiver(this.mAlarmReceiver, intentFilter);
        this.mHasRegisterReceiver = true;
        this.mAlarmIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456);
    }
}
