package com.coloros.systemui.aod.aodclock.off;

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
import android.widget.LinearLayout;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.helper.NotificationMediaHelper;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryLayout;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryStatus;
import com.coloros.systemui.aod.aodclock.off.clock.ClockLayout;
import com.coloros.systemui.aod.aodclock.off.date.DateLayout;
import com.coloros.systemui.aod.aodclock.off.media.AodMediaLayout;
import com.coloros.systemui.aod.aodclock.off.notification.NotificationLayout;
import com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.aod.common.DreamHelper;
import com.coloros.systemui.common.manager.ColorOSAodManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodClockLayout extends LinearLayout implements IAodClockPolicy {
    private static final String TAG = "AodClockLayout";
    private static final long WAKE_EXTRA_HOLD = 100;
    private AlarmManager mAlarmManager;
    private AodMediaLayout mAodMediaLayout;
    private int mAodPreventUpdateCount;
    private int[] mAodUpdatePosition;
    private BatteryLayout mBatteryLayout;
    private BatteryStatus mBatteryStatus;
    private LinearLayout mClockExtraLayout;
    private ClockLayout mClockLayout;
    private Context mContext;
    private DateLayout mDateLayout;
    private boolean mFirstShowFromHide;
    private boolean mFirstShowFromSleep;
    private int mFirstSuspendDelay;
    private Handler mHandler;
    private boolean mHasRegisterAodBroadcast;
    private boolean mIsSupportRamLessAod;
    private int mLastTopMargin;
    private int mNextUpdatePositionCount;
    private NotificationLayout mNotificationLayout;
    private boolean mOnNearState;
    private boolean mShowClockFromAwake;
    private int mSuspendDelay;
    private final Runnable mSuspendSetRunnable;
    private int mTotalUpdateCount;
    private Runnable mUpdateAodArea;
    private int mUpdateCount;
    private final BroadcastReceiver mWakeAodReceiver;
    private PendingIntent mWakeIntent;

    public void onAodDreamingStarted() {
    }

    public /* synthetic */ void lambda$new$0$AodClockLayout() throws Throwable {
        if (!this.mClockLayout.isAttachedToWindow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "mClockLayout not attach to window");
            return;
        }
        ColorOSAodManager.getInstance().updateAodClockArea(this.mClockLayout.getClockPosition());
        ColorOSAodManager.getInstance().updateAodExtraArea(this.mClockExtraLayout.getLocationOnScreen());
        ColorOSAodManager.getInstance().updateAodArea(this.mContext);
        updateAodDozeStateAndStart(3);
    }

    public AodClockLayout(Context context) {
        this(context, null);
    }

    public AodClockLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodClockLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mUpdateCount = -1;
        this.mAodPreventUpdateCount = -1;
        this.mNextUpdatePositionCount = -1;
        this.mTotalUpdateCount = -1;
        this.mFirstShowFromSleep = true;
        this.mUpdateAodArea = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.-$$Lambda$AodClockLayout$Jgz-aDrU1ez1vWWFKnVTqgrRDu4
            @Override // java.lang.Runnable
            public final void run() throws Throwable {
                this.f$0.lambda$new$0$AodClockLayout();
            }
        };
        this.mSuspendSetRunnable = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.AodClockLayout.1
            @Override // java.lang.Runnable
            public void run() {
                if (AodData.getInstance(AodClockLayout.this.mContext).isShowingCurvedDisplay()) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_AOD, AodClockLayout.TAG, "postDelayed: STATE_DOZE_SUSPEND ");
                if (AodData.getInstance(AodClockLayout.this.mContext).isAodIsInShow()) {
                    AodClockLayout.this.updateAodDozeStateAndStart(4);
                } else {
                    AodClockLayout.this.updateAodDozeStateAndStart(1);
                }
                if (AodData.getInstance(AodClockLayout.this.mContext).isFirstTimeInAod()) {
                    AodData.getInstance(AodClockLayout.this.mContext).setFirstTimeInAod(false);
                }
                AodManager.getInstance(AodClockLayout.this.mContext).releaseWakeLock();
            }
        };
        this.mWakeAodReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.off.AodClockLayout.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                LogUtil.normal(LogUtil.TAG_AOD, AodClockLayout.TAG, "wake Aod up");
                AodClockLayout.this.mShowClockFromAwake = true;
                DreamHelper.getInstance().onDreamingStarted();
            }
        };
        this.mContext = getContext();
        LayoutInflater.from(this.mContext).inflate(R.layout.aod_clock_layout, (ViewGroup) this, true);
        this.mClockLayout = (ClockLayout) findViewById(R.id.clock_layout);
        this.mClockExtraLayout = (LinearLayout) findViewById(R.id.clock_extra_layout);
        this.mDateLayout = (DateLayout) findViewById(R.id.date_layout);
        this.mAodMediaLayout = (AodMediaLayout) findViewById(R.id.media_layout);
        this.mBatteryLayout = (BatteryLayout) findViewById(R.id.battery_layout);
        this.mNotificationLayout = (NotificationLayout) findViewById(R.id.notification_layout);
        this.mHandler = new Handler();
        AodClockHelper.getInstance().initAodClockHelper(this);
        if (!AodFeatureOptions.isSupportAod() || AodData.getInstance(context).isAodClose()) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "AOD switch: ON ");
        initAodData();
        registerAodBroadcast();
    }

    private void initAodData() {
        this.mBatteryStatus = new BatteryStatus(this.mContext);
        this.mIsSupportRamLessAod = AodFeatureOptions.isSupportRamLessAod();
        this.mFirstSuspendDelay = AodFeatureOptions.isMtkPlatform() ? 400 : 2000;
        AodFeatureOptions.isMtkPlatform();
        this.mSuspendDelay = 1000;
        this.mUpdateCount = 0;
        this.mAodPreventUpdateCount = 0;
        this.mNextUpdatePositionCount = 0;
        this.mTotalUpdateCount = 0;
        this.mAodUpdatePosition = AodData.getInstance(this.mContext).getDefaultAreaOrderNum();
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
    }

    public void onAodClockLayoutDestroy() {
        if (AodFeatureOptions.isSupportAod() && !AodData.getInstance(this.mContext).isAodClose()) {
            unregisterAodBroadcast();
        }
        ClockLayout clockLayout = this.mClockLayout;
        if (clockLayout != null) {
            clockLayout.onClockLayoutDestroy();
        }
        BatteryLayout batteryLayout = this.mBatteryLayout;
        if (batteryLayout != null) {
            batteryLayout.onBatteryLayoutDestroy();
        }
        NotificationLayout notificationLayout = this.mNotificationLayout;
        if (notificationLayout != null) {
            notificationLayout.onNotificationLayoutDestroy();
        }
        AodMediaLayout aodMediaLayout = this.mAodMediaLayout;
        if (aodMediaLayout != null) {
            aodMediaLayout.onMediaLayoutDestroy();
        }
    }

    public void startShowAod() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "startShowAod");
        AodData.getInstance(this.mContext).setFirstTimeInAod(true);
        AodData.getInstance(this.mContext).setAodDelayState(false);
        AodData.getInstance(this.mContext).updateAodPreventBurn();
        AodData.getInstance(this.mContext).updateCurrentDayHideTime();
        AodData.getInstance(this.mContext).updateCurrentDayDisplayTime();
        if (AodManager.getInstance(this.mContext).isCurrentNearState()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "startShowAod: return because aod is on near state");
            return;
        }
        setAlpha(AodData.getInstance(this.mContext).getAodClockAlpha());
        performTimeUpdate();
        this.mNotificationLayout.updateCurrentNotification();
    }

    private void updateLayout() {
        if (RealmeFeatureOption.isRealme()) {
            this.mClockLayout.setVisibility(AodSignatureData.getInstance(this.mContext).isShowClock() ? 0 : 8);
        } else {
            this.mClockLayout.setVisibility(0);
        }
        if (AodData.getInstance(this.mContext).getAodEnableDateMode() != 2 && AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0) {
            this.mDateLayout.setVisibility(0);
        }
        if (AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0) {
            this.mBatteryLayout.setVisibility(0);
        }
        if (AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0) {
            this.mNotificationLayout.setVisibility(0);
        }
        if (AodData.getInstance(this.mContext).getAodEnableClockOnly() != 0 || this.mIsSupportRamLessAod || !NotificationMediaHelper.getInstance().hasMediaSessionNotification() || AodData.getInstance(this.mContext).isAodClose()) {
            return;
        }
        this.mAodMediaLayout.addMetadataCallBack();
        this.mAodMediaLayout.setMediaVisibleListener(this.mDateLayout);
        this.mAodMediaLayout.setVisibility(0);
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void performTimeUpdate() {
        if (!isNeedUpdateClock()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "performTimeUpdate: return");
            return;
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(AodData.getInstance(this.mContext).isFirstTimeInAod() ? 10000L : 2000L);
        if (!AodData.getInstance(this.mContext).isAodIsInShow()) {
            AodData.getInstance(this.mContext).setAodIsInShow(true);
        }
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            AodData.getInstance(this.mContext).updateCurrentDayTotalDisplayTime(true);
            updateLayout();
        }
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.-$$Lambda$AodClockLayout$8G9WMk9WfkX4zmanWDI7zl6sXg4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateContentAndPosition();
            }
        }, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContentAndPosition() {
        if (this.mBatteryLayout == null || this.mClockLayout == null || this.mDateLayout == null) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: mUpdateCount = " + this.mUpdateCount + " mNextUpdatePositionCount = " + this.mNextUpdatePositionCount + " mAodPreventUpdateCount " + this.mAodPreventUpdateCount + " mTotalUpdateCount " + this.mTotalUpdateCount + " mFirstShowFromHide " + this.mFirstShowFromHide);
        if (!this.mFirstShowFromHide) {
            this.mAodPreventUpdateCount++;
            this.mTotalUpdateCount++;
        }
        updateNextPosition();
        if (!this.mIsSupportRamLessAod) {
            updateAodDozeStateAndStart(3);
        }
        setVisibility(0);
        this.mBatteryLayout.updateBatteryLevel(this.mBatteryStatus);
        this.mClockLayout.updateClock();
        this.mDateLayout.updateDate();
        this.mUpdateCount++;
        setAodSuspendState();
        if (this.mIsSupportRamLessAod) {
            updateAodDozeStateAndStart(4);
            this.mHandler.postDelayed(this.mUpdateAodArea, 100L);
        }
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void setAodSuspendState() {
        this.mHandler.removeCallbacks(this.mSuspendSetRunnable);
        this.mHandler.postDelayed(this.mSuspendSetRunnable, getAodSuspendState());
    }

    private long getAodSuspendState() {
        int i;
        BatteryStatus batteryStatus;
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            i = this.mFirstSuspendDelay;
        } else {
            if (!AodFeatureOptions.isMtkPlatform() && (batteryStatus = this.mBatteryStatus) != null && batteryStatus.isCharging()) {
                this.mSuspendDelay = 1000;
            }
            i = this.mSuspendDelay;
        }
        return i;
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
        this.mHandler.removeCallbacks(this.mUpdateAodArea);
        this.mHandler.removeCallbacks(this.mSuspendSetRunnable);
        this.mUpdateCount = 0;
        this.mNextUpdatePositionCount = 0;
        this.mAodPreventUpdateCount = 0;
        this.mTotalUpdateCount = 0;
        AodData.getInstance(this.mContext).setAodIsInShow(false);
        AodData.getInstance(this.mContext).updateCurrentDayTotalDisplayTime(false);
        AodData.getInstance(this.mContext).setHideFromReset(false);
        AodData.getInstance(this.mContext).setCurrentHideTime(0L);
        AodData.getInstance(this.mContext).setCurrentTime(0L);
        AodManager.getInstance(this.mContext).setCurrentNearState(false);
    }

    public void showClock() {
        if (AodData.getInstance(this.mContext).isAodIsInShow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "return because aod is already displayed");
            return;
        }
        AodData.getInstance(this.mContext).updateCurrentHideTime(true);
        AodData.getInstance(this.mContext).updateCurrentDayTotalDisplayTime(true);
        this.mOnNearState = false;
        this.mFirstShowFromHide = true;
        performTimeUpdate();
        this.mNotificationLayout.updateCurrentNotification();
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void hideClock() {
        this.mOnNearState = true;
        hideDisplay();
    }

    private void hideDisplay() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "hideDisplay: ");
        if (!AodData.getInstance(this.mContext).isAodIsInShow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "return because aod is not displayed");
            return;
        }
        this.mUpdateCount = 0;
        this.mNextUpdatePositionCount = 0;
        AodData.getInstance(this.mContext).setAodIsInShow(false);
        AodData.getInstance(this.mContext).updateCurrentHideTime(false);
        AodData.getInstance(this.mContext).updateCurrentDayTotalDisplayTime(false);
        PendingIntent pendingIntent = this.mWakeIntent;
        if (pendingIntent != null) {
            this.mAlarmManager.cancel(pendingIntent);
        }
        this.mNotificationLayout.clearNotificationView();
        AodManager.getInstance(this.mContext).acquireWakeLock(getAodSuspendState() + 100);
        updateAodDozeStateAndStart(3);
        setVisibility(8);
        setAodSuspendState();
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

    private boolean isNeedUpdateClock() {
        if (AodData.getInstance(this.mContext).isAodClose()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: return because aod is closed");
            return false;
        }
        if (AodData.getInstance(this.mContext).isAodEnableTimeOpen() && !CommonUtils.checkInDuration(this.mContext)) {
            long millisToBeginTime = CommonUtils.getMillisToBeginTime(this.mContext);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: suspend and make a alarm to wake up. timeToStartInMillis is " + millisToBeginTime);
            this.mAlarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + millisToBeginTime, this.mWakeIntent);
            AodManager.getInstance(this.mContext).acquireWakeLock(2000L);
            updateAodDozeStateAndStart(3);
            this.mFirstShowFromSleep = true;
            setVisibility(8);
            AodData.getInstance(this.mContext).setAodIsInShow(false);
            setAodSuspendState();
            return false;
        }
        if (this.mOnNearState) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock:  return because aod is on near state");
            return false;
        }
        BatteryStatus batteryStatus = this.mBatteryStatus;
        if (batteryStatus == null) {
            return false;
        }
        batteryStatus.updateInfo();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock-Battery Status: " + this.mBatteryStatus);
        if (this.mBatteryStatus.isLowBattery()) {
            hideDisplay();
            return false;
        }
        if (AodFeatureOptions.isIsPreventedScreenBurn()) {
            if (this.mShowClockFromAwake) {
                resetForceData();
                this.mShowClockFromAwake = false;
                return true;
            }
            if (!AodData.getInstance(this.mContext).isAodIsInShow()) {
                AodData.getInstance(this.mContext).updateCurrentHideTime(true);
            }
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: currentHideTime " + AodData.getInstance(this.mContext).getCurrentHideTime() + " minimumHideTime " + AodData.getInstance(this.mContext).getMinimumHideTime() + " maxUpdateTimes " + AodData.getInstance(this.mContext).getMaxUpdateTimes());
            if (AodData.getInstance(this.mContext).getCurrentHideTime() >= AodData.getInstance(this.mContext).getMinimumHideTime()) {
                if (AodData.getInstance(this.mContext).getIsMoving()) {
                    resetForceData();
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: show clock when moving");
                    return true;
                }
                if (AodData.getInstance(this.mContext).isHideFromReset()) {
                    this.mClockLayout.setExactTimeForAlarm(CalendarUtils.getNextRtcTime());
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: clock not display when hide from reset");
                    return false;
                }
            }
            if (this.mTotalUpdateCount >= AodData.getInstance(this.mContext).getMaxUpdateTimes() && AodData.getInstance(this.mContext).getCurrentHideTime() < AodData.getInstance(this.mContext).getMinimumHideTime()) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: hide display. it's not reached the minimum time forceHideTime " + (AodData.getInstance(this.mContext).getMinimumHideTime() - AodData.getInstance(this.mContext).getCurrentHideTime()));
                AodData.getInstance(this.mContext).setHideFromReset(true);
                AodData.getInstance(this.mContext).updateForceDisappearCount();
                AodData.getInstance(this.mContext).updateForceDisappearTime();
                this.mClockLayout.setExactTimeForAlarm(CalendarUtils.getNextRtcTime());
                hideDisplay();
                return false;
            }
            if (this.mAodPreventUpdateCount >= AodData.getInstance(this.mContext).getResetUpdateTimes()) {
                if (!AodData.getInstance(this.mContext).getIsMoving()) {
                    AodData.getInstance(this.mContext).setHideFromReset(true);
                    this.mClockLayout.setExactTimeForAlarm(CalendarUtils.getNextRtcTime());
                    hideDisplay();
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "isNeedUpdateClock: hide display to reset update times");
                    return false;
                }
                this.mAodPreventUpdateCount = 0;
            }
        }
        return true;
    }

    private void resetForceData() {
        this.mAodPreventUpdateCount = 0;
        this.mTotalUpdateCount = 0;
        AodData.getInstance(this.mContext).setCurrentHideTime(0L);
    }

    private void updateNextPosition() {
        boolean z = this.mUpdateCount % 2 == 0;
        boolean z2 = !AodManager.getInstance(this.mContext).isCurrentNearState();
        if ((z && z2) || this.mFirstShowFromSleep) {
            int length = this.mNextUpdatePositionCount % this.mAodUpdatePosition.length;
            if (this.mLastTopMargin == 0) {
                this.mLastTopMargin = AodData.getInstance(this.mContext).getAodUpdateArea()[0];
            }
            int i = this.mFirstShowFromHide ? this.mLastTopMargin : AodData.getInstance(this.mContext).getAodUpdateArea()[this.mAodUpdatePosition[length]];
            this.mLastTopMargin = i;
            updateNextPosition(i);
            this.mNextUpdatePositionCount++;
            this.mFirstShowFromSleep = false;
            this.mFirstShowFromHide = false;
        }
    }
}
