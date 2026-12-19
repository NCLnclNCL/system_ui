package com.coloros.systemui.aod.focusmode;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextClock;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryStatus;
import com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.aod.common.DreamHelper;
import com.coloros.systemui.common.manager.ColorOSAodManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class FocusAodLayout extends RelativeLayout implements IAodClockPolicy {
    private static final int DATE_HEIGHT = 40;
    private static final int MARGINS = 42;
    private static final int RAMLESS_CIRCLE_PROGRESS_VIEW_HEIGHT = 500;
    private static final String TAG = "FocusAodLayout";
    private static final int TEXT_SIZE = 36;
    private static final int TITLE_HEIGHT = 50;
    private static final int ZERO = 0;
    private final BroadcastReceiver mAlarmReceiver;
    private BatteryStatus mBatteryStatus;
    private CircleProgressView mCircleProgressView;
    private AlarmManager mClockAlarmManager;
    private PendingIntent mClockIntent;
    private Context mContext;
    private long mDurationMillis;
    private int mFirstSetDozeDelay;
    private boolean mFirstShowFromSleep;
    private boolean mFirstTimeInAod;
    private long mHadFocusMillis;
    private Handler mHandler;
    private int mLastShowPosition;
    private long mLastUpdateMillis;
    private long mNextUpdateMillis;
    private int mSetDozeDelay;
    private boolean mStop;
    private final Runnable mSuspendSetRunnable;
    private TextClock mTextClock;
    private TextView mTvDate;
    private TextView mTvFocusStop;
    private TextView mTvFocusTime;
    private int mUpdateCount;

    public FocusAodLayout(Context context) {
        this(context, null);
    }

    public FocusAodLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public FocusAodLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mFirstShowFromSleep = true;
        this.mAlarmReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.focusmode.FocusAodLayout.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                FocusAodLayout.this.setClockAlarm();
                FocusAodLayout.this.performTimeUpdate();
            }
        };
        this.mSuspendSetRunnable = new Runnable() { // from class: com.coloros.systemui.aod.focusmode.FocusAodLayout.2
            @Override // java.lang.Runnable
            public void run() {
                FocusAodLayout.this.updateAodDozeStateAndStart(4);
                AodManager.getInstance(FocusAodLayout.this.mContext).releaseWakeLock();
            }
        };
        this.mContext = getContext();
        initAodData();
        initFocusData();
        initView();
        registerAlarmBroadcast();
    }

    private void initAodData() {
        AodManager.getInstance(this.mContext).acquireWakeLock(3000L);
        this.mHandler = new Handler();
        this.mBatteryStatus = new BatteryStatus(this.mContext);
        this.mFirstSetDozeDelay = 2000;
        this.mSetDozeDelay = 1000;
        this.mUpdateCount = 0;
    }

    private void initFocusData() {
        Cursor cursorQuery = null;
        try {
            cursorQuery = this.mContext.getContentResolver().query(Uri.parse(FocusConstants.FOCUS_URI), null, null, null, null);
            if (cursorQuery != null && cursorQuery.moveToNext()) {
                this.mDurationMillis = cursorQuery.getLong(cursorQuery.getColumnIndex("duration"));
                this.mHadFocusMillis = cursorQuery.getLong(cursorQuery.getColumnIndex(FocusConstants.KEY_HAD_FOCUS_MILLIS));
                boolean z = true;
                if (cursorQuery.getInt(cursorQuery.getColumnIndex("stop")) != 1) {
                    z = false;
                }
                this.mStop = z;
            }
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "Exception: " + e.getMessage());
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    private void initView() {
        LayoutInflater.from(this.mContext).inflate(R.layout.focus_mode_layout, (ViewGroup) this, true);
        this.mTvFocusTime = (TextView) findViewById(R.id.tv_focus_time);
        this.mTvFocusStop = (TextView) findViewById(R.id.tv_focus_stop);
        this.mTvDate = (TextView) findViewById(R.id.tv_date);
        this.mTextClock = (TextClock) findViewById(R.id.tv_date_time);
        this.mCircleProgressView = (CircleProgressView) findViewById(R.id.circle_progress);
        if (AodFeatureOptions.isSupportRamLessAod()) {
            LinearLayout linearLayout = (LinearLayout) findViewById(R.id.ll_focus_title);
            ViewGroup.LayoutParams layoutParams = linearLayout.getLayoutParams();
            layoutParams.height = 50;
            linearLayout.setLayoutParams(layoutParams);
            RelativeLayout relativeLayout = (RelativeLayout) findViewById(R.id.rl_focus_time);
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) relativeLayout.getLayoutParams();
            marginLayoutParams.width = 500;
            marginLayoutParams.height = 500;
            marginLayoutParams.setMargins(0, 42, 0, 42);
            relativeLayout.setLayoutParams(marginLayoutParams);
            ViewGroup.LayoutParams layoutParams2 = this.mCircleProgressView.getLayoutParams();
            layoutParams2.width = 500;
            layoutParams2.height = 500;
            this.mCircleProgressView.setLayoutParams(layoutParams2);
            LinearLayout linearLayout2 = (LinearLayout) findViewById(R.id.ll_focus_date);
            ViewGroup.LayoutParams layoutParams3 = linearLayout2.getLayoutParams();
            layoutParams3.height = 40;
            linearLayout2.setLayoutParams(layoutParams3);
            this.mTvFocusTime.setTextSize(1, 36.0f);
            findViewById(R.id.tv_minute_right).setVisibility(8);
            findViewById(R.id.tv_minute_below).setVisibility(0);
        }
    }

    @SuppressLint({"NewApi"})
    public void registerAlarmBroadcast() {
        this.mClockAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        Intent intent = new Intent(AodConstants.AOD_UPDATE_TIME_ACTION);
        intent.setPackage(this.mContext.getPackageName());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(intent.getAction());
        this.mContext.registerReceiver(this.mAlarmReceiver, intentFilter);
        this.mClockIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456);
        this.mLastUpdateMillis = SystemClock.elapsedRealtime();
        setClockAlarm();
    }

    /* JADX INFO: Access modifiers changed from: private */
    @SuppressLint({"NewApi"})
    public void setClockAlarm() {
        if (this.mStop) {
            this.mNextUpdateMillis = CalendarUtils.getNextRtcTime();
            this.mClockAlarmManager.setExactAndAllowWhileIdle(0, this.mNextUpdateMillis, this.mClockIntent);
        } else {
            refreshFocusTime();
            this.mClockAlarmManager.setExactAndAllowWhileIdle(2, this.mNextUpdateMillis, this.mClockIntent);
        }
    }

    public void refreshFocusTime() {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        this.mHadFocusMillis += jElapsedRealtime - this.mLastUpdateMillis;
        long j = this.mHadFocusMillis;
        long j2 = this.mDurationMillis;
        if (j > j2) {
            this.mHadFocusMillis = j2;
        }
        this.mLastUpdateMillis = jElapsedRealtime;
        this.mNextUpdateMillis = jElapsedRealtime + (60000 - (this.mHadFocusMillis % 60000));
    }

    private void unregisterAodBroadcast() {
        PendingIntent pendingIntent;
        AlarmManager alarmManager = this.mClockAlarmManager;
        if (alarmManager != null && (pendingIntent = this.mClockIntent) != null) {
            alarmManager.cancel(pendingIntent);
        }
        this.mContext.unregisterReceiver(this.mAlarmReceiver);
    }

    public void startShowFocus() {
        this.mFirstTimeInAod = true;
        performTimeUpdate();
    }

    public void onFocusDreamingStopped() {
        this.mHandler.removeCallbacks(this.mSuspendSetRunnable);
        this.mUpdateCount = 0;
        FocusAodData.getInstance(this.mContext).setFocusIsInShow(false);
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void performTimeUpdate() {
        this.mBatteryStatus.updateInfo();
        if (this.mBatteryStatus.isLowBattery()) {
            hideClock();
            return;
        }
        if (!FocusAodData.getInstance(this.mContext).isFocusIsInShow()) {
            FocusAodData.getInstance(this.mContext).setFocusIsInShow(true);
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(10000L);
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.focusmode.-$$Lambda$FocusAodLayout$TBF1fQNWwBd9kgH6XL2efb3h6VE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateContentAndPosition();
            }
        }, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @SuppressLint({"NewApi"})
    public void updateContentAndPosition() {
        int nextFocusPosition;
        boolean zIsSupportRamLessAod = AodFeatureOptions.isSupportRamLessAod();
        boolean z = this.mUpdateCount % 2 == 0;
        boolean z2 = (zIsSupportRamLessAod && AodManager.getInstance(this.mContext).getScreenState() == 3) ? false : true;
        if ((z && z2) || this.mFirstShowFromSleep) {
            int nextPosition = AodManager.getInstance(this.mContext).getNextPosition();
            while (Math.abs(this.mLastShowPosition - nextPosition) < 2) {
                nextPosition = AodManager.getInstance(this.mContext).getNextPosition();
            }
            if (zIsSupportRamLessAod || this.mFirstShowFromSleep) {
                nextFocusPosition = AodManager.getInstance(this.mContext).getNextFocusPosition(0);
                this.mLastShowPosition = 0;
            } else {
                nextFocusPosition = AodManager.getInstance(this.mContext).getNextFocusPosition(nextPosition);
                this.mLastShowPosition = nextPosition;
            }
            updateNextPosition(nextFocusPosition);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: position = " + nextFocusPosition);
            if (zIsSupportRamLessAod) {
                updateAodDozeStateAndStart(4);
                ColorOSAodManager.getInstance().updateFocusAodArea(this.mContext, nextFocusPosition);
            }
            this.mFirstShowFromSleep = false;
        }
        updateAodDozeStateAndStart(3);
        this.mUpdateCount++;
        updateView();
        if (zIsSupportRamLessAod) {
            setAlpha(1.0f);
        }
        setAodSuspendState();
    }

    private void updateView() {
        this.mTvDate.setText(DateUtils.dateFormat(this.mContext));
        this.mTextClock.refresh();
        this.mTvFocusTime.setText(String.valueOf(this.mHadFocusMillis / 60000));
        long j = this.mDurationMillis;
        if (j > 0) {
            this.mCircleProgressView.setProgress(this.mHadFocusMillis / j);
        }
        if (!this.mStop) {
            this.mTvFocusStop.setVisibility(8);
        } else {
            this.mTvFocusStop.setVisibility(0);
        }
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void setAodSuspendState() {
        if (this.mFirstTimeInAod) {
            this.mHandler.postDelayed(this.mSuspendSetRunnable, this.mFirstSetDozeDelay);
            this.mFirstTimeInAod = false;
        } else {
            if (!AodFeatureOptions.isMtkPlatform() && this.mBatteryStatus.isCharging()) {
                this.mSetDozeDelay = 1000;
            }
            this.mHandler.postDelayed(this.mSuspendSetRunnable, this.mSetDozeDelay);
        }
    }

    public void showClock() {
        if (FocusAodData.getInstance(this.mContext).isFocusIsInShow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "return because focus is already displayed");
            return;
        }
        this.mUpdateCount = 0;
        this.mFirstShowFromSleep = true;
        AodManager.getInstance(this.mContext).acquireWakeLock(1000L);
        setVisibility(0);
        performTimeUpdate();
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void updateAodDozeStateAndStart(int i) {
        DreamHelper.getInstance().setAodDozeScreenState(i);
        DreamHelper.getInstance().onStartDozing();
    }

    @Override // com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy
    public void hideClock() {
        if (!FocusAodData.getInstance(this.mContext).isFocusIsInShow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "return because focus is not displayed");
            return;
        }
        this.mUpdateCount = 0;
        FocusAodData.getInstance(this.mContext).setFocusIsInShow(false);
        setVisibility(8);
        updateAodDozeStateAndStart(1);
    }

    public void onFocusClockLayoutDestroy() {
        unregisterAodBroadcast();
    }

    public void updateNextPosition(int i) {
        DreamHelper.getInstance().updateNextPosition(i);
    }

    public void setFocusDozeScreenState(int i) {
        DreamHelper.getInstance().setAodDozeScreenState(i);
    }
}
