package com.coloros.systemui.aod.aodclock.off.clock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleHorizontalOne;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleHorizontalTwo;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleVerticalOne;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ClockLayout extends FrameLayout {
    private static final String TAG = "ClockLayout";
    private PendingIntent mAlarmIntent;
    private AlarmManager mAlarmManager;
    private final BroadcastReceiver mAlarmReceiver;
    private int mClockDigitalType;
    private int mClockMode;
    private int mClockPage;
    private int mClockPosition;
    private ClockStyleHorizontalOne mClockStyleHorizontalOne;
    private ClockStyleHorizontalTwo mClockStyleHorizontalTwo;
    private ClockStyleVerticalOne mClockStyleVerticalOne;
    private int mClockTab;
    private Context mContext;
    private DefaultClockView mDefaultClockView;
    private DialClockView mDialClockView;
    private int mGlobalClockType;
    private boolean mHasRegisterReceiver;
    private boolean mIsDefaultTheme;

    public ClockLayout(Context context) {
        this(context, null);
    }

    public ClockLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mAlarmReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.off.clock.ClockLayout.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                AodClockHelper.getInstance().performTimeUpdate();
            }
        };
        this.mContext = context;
        if (!AodFeatureOptions.isSupportAod() || AodData.getInstance(context).isAodClose()) {
            return;
        }
        checkTheme();
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        LayoutInflater.from(getContext()).inflate(R.layout.aod_off_clock_style, (ViewGroup) this, true);
        this.mDefaultClockView = (DefaultClockView) findViewById(R.id.aod_default_clock_view);
        this.mDialClockView = (DialClockView) findViewById(R.id.aod_analog_clock_view);
        this.mClockStyleHorizontalOne = (ClockStyleHorizontalOne) findViewById(R.id.aod_horizontal_clock_one_view);
        this.mClockStyleHorizontalTwo = (ClockStyleHorizontalTwo) findViewById(R.id.aod_horizontal_clock_two_view);
        this.mClockStyleVerticalOne = (ClockStyleVerticalOne) findViewById(R.id.aod_vertical_clock_one_view);
        registerAlarmBroadcast();
        if (this.mIsDefaultTheme) {
            initDefaultTheme();
        } else {
            initGlobalTheme();
        }
    }

    private void initClockData(int i) {
        if (i / 1000 == 0) {
            i = 1000;
        }
        this.mClockTab = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(0)));
        this.mClockPage = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(1)));
        this.mClockDigitalType = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(2)));
        this.mClockPosition = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initClockData: clockMode is " + i);
    }

    private void checkTheme() {
        this.mGlobalClockType = getResources().getInteger(R.integer.aod_clock_theme_type);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "checkTheme: mGlobalClockType is " + this.mGlobalClockType);
        this.mIsDefaultTheme = this.mGlobalClockType == 0 || AodFeatureOptions.isSupportRamLessAod();
    }

    private void initDefaultTheme() {
        if (AodFeatureOptions.isSupportRamLessAod()) {
            addDefaultClock(this.mClockPage == 1);
            return;
        }
        this.mClockMode = AodData.getInstance(this.mContext).getAodClockMode();
        initClockData(this.mClockMode);
        if (this.mClockTab == 2) {
            addDialClock();
            return;
        }
        int i = this.mClockDigitalType;
        if (i == 0) {
            addDefaultClock(this.mClockPage == 1);
            return;
        }
        if (i == 1) {
            addVerticalOneClock(this.mClockMode);
            return;
        }
        if (i == 2) {
            addHorizontalOneClock(this.mClockMode);
        } else if (i == 3) {
            addHorizontalTwoClock(this.mClockMode);
        } else {
            addDefaultClock(this.mClockPage == 1);
        }
    }

    private void initGlobalTheme() {
        int i = this.mGlobalClockType;
        if (i == 1) {
            addGlobalClock(false);
            return;
        }
        if (i == 2) {
            addGlobalClock(true);
        } else if (i == 3) {
            addDialClock();
        } else {
            initDefaultTheme();
        }
    }

    public void onClockLayoutDestroy() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onClockLayoutDestroy: ");
        cancelAlarmIntent();
        if (this.mHasRegisterReceiver) {
            this.mContext.unregisterReceiver(this.mAlarmReceiver);
        }
    }

    private void addDefaultClock(boolean z) {
        if (checkStatus()) {
            return;
        }
        this.mClockStyleVerticalOne.setVisibility(8);
        this.mClockStyleHorizontalTwo.setVisibility(8);
        this.mClockStyleHorizontalOne.setVisibility(8);
        this.mDialClockView.setVisibility(8);
        this.mDefaultClockView.setVisibility(0);
        if (z) {
            setBackground(getResources().getDrawable(R.drawable.aod_clock_horizontal_bg_1));
        } else {
            setBackground(getResources().getDrawable(R.drawable.aod_clock_digital_bg_1));
        }
        this.mDefaultClockView.updateTime(z, this.mIsDefaultTheme);
    }

    private void addGlobalClock(boolean z) {
        if (checkStatus()) {
            return;
        }
        this.mDialClockView.setVisibility(8);
        this.mDefaultClockView.setVisibility(0);
        if (z) {
            setBackground(getResources().getDrawable(R.drawable.aod_clock_drawable_horizontal_bg));
        } else {
            setBackground(getResources().getDrawable(R.drawable.aod_clock_drawable_vertical_bg));
        }
        this.mDefaultClockView.updateTime(z, this.mIsDefaultTheme);
    }

    private void addDialClock() {
        if (checkStatus()) {
            return;
        }
        this.mDefaultClockView.setVisibility(8);
        this.mClockStyleVerticalOne.setVisibility(8);
        this.mClockStyleHorizontalTwo.setVisibility(8);
        this.mClockStyleHorizontalOne.setVisibility(8);
        this.mDialClockView.setVisibility(0);
        this.mDialClockView.initClock(this.mClockPosition, this.mIsDefaultTheme);
    }

    private void addVerticalOneClock(int i) {
        if (checkStatus()) {
            return;
        }
        this.mDialClockView.setVisibility(8);
        this.mDefaultClockView.setVisibility(8);
        this.mClockStyleHorizontalOne.setVisibility(8);
        this.mClockStyleHorizontalTwo.setVisibility(8);
        this.mClockStyleVerticalOne.setVisibility(0);
        this.mClockStyleVerticalOne.refreshTime(i);
    }

    private void addHorizontalOneClock(int i) {
        if (checkStatus()) {
            return;
        }
        this.mDialClockView.setVisibility(8);
        this.mDefaultClockView.setVisibility(8);
        this.mClockStyleVerticalOne.setVisibility(8);
        this.mClockStyleHorizontalTwo.setVisibility(8);
        this.mClockStyleHorizontalOne.setVisibility(0);
        this.mClockStyleHorizontalOne.refreshTime(i);
    }

    private void addHorizontalTwoClock(int i) {
        if (checkStatus()) {
            return;
        }
        this.mDialClockView.setVisibility(8);
        this.mDefaultClockView.setVisibility(8);
        this.mClockStyleHorizontalOne.setVisibility(8);
        this.mClockStyleVerticalOne.setVisibility(8);
        this.mClockStyleHorizontalTwo.setVisibility(0);
        this.mClockStyleHorizontalTwo.refreshTime(i);
    }

    private boolean checkStatus() {
        return this.mDialClockView == null || this.mDefaultClockView == null || this.mClockStyleHorizontalOne == null || this.mClockStyleHorizontalTwo == null || this.mClockStyleVerticalOne == null;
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

    public void updateClock() {
        if (this.mIsDefaultTheme) {
            if (this.mClockTab == 2) {
                this.mDialClockView.updateTime();
            } else {
                int i = this.mClockDigitalType;
                if (i == 0) {
                    this.mDefaultClockView.updateTime(this.mClockPage == 1, true);
                } else if (i == 1) {
                    this.mClockStyleVerticalOne.refreshTime(this.mClockMode);
                } else if (i == 2) {
                    this.mClockStyleHorizontalOne.refreshTime(this.mClockMode);
                } else if (i == 3) {
                    this.mClockStyleHorizontalTwo.refreshTime(this.mClockMode);
                }
            }
        } else {
            int i2 = this.mGlobalClockType;
            if (i2 == 1) {
                this.mDefaultClockView.updateTime(false, false);
            } else if (i2 == 2) {
                this.mDefaultClockView.updateTime(true, false);
            } else if (i2 == 3) {
                this.mDialClockView.updateTime();
            }
        }
        setExactTimeForAlarm(CalendarUtils.getNextRtcTime());
    }

    public int[] getClockPosition() {
        return this.mDefaultClockView.getClockPosition();
    }

    public void registerAlarmBroadcast() {
        Intent intent = new Intent(AodConstants.AOD_UPDATE_TIME_ACTION);
        intent.setPackage(this.mContext.getPackageName());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(intent.getAction());
        this.mContext.registerReceiver(this.mAlarmReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        this.mHasRegisterReceiver = true;
        this.mAlarmIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456);
    }
}
