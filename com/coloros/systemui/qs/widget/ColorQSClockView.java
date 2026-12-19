package com.coloros.systemui.qs.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.UserHandle;
import android.support.annotation.Nullable;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.settings.CurrentUserTracker;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.notification.usb.UsbService;
import com.coloros.systemui.qs.helper.QsStatisticUtil;
import com.coloros.systemui.statusbar.widget.ColorClock;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSClockView extends LinearLayout implements View.OnClickListener {
    private static final String ACTION_CLOCK = "com.oppo.alarmclock.AlarmClock";
    private static final int HOUR_0 = 0;
    private static final int HOUR_10 = 10;
    private static final int HOUR_12 = 12;
    private static final int[] NUMBERS = {R.drawable.status_bar_qs_clock_zero, R.drawable.status_bar_qs_clock_one, R.drawable.status_bar_qs_clock_two, R.drawable.status_bar_qs_clock_three, R.drawable.status_bar_qs_clock_four, R.drawable.status_bar_qs_clock_five, R.drawable.status_bar_qs_clock_six, R.drawable.status_bar_qs_clock_seven, R.drawable.status_bar_qs_clock_eight, R.drawable.status_bar_qs_clock_nine};
    private static final String TAG = "ColorQSClockLayout";
    private ActivityStarter mActivityStarter;
    private boolean mAttached;
    private ImageView mColon;
    private int mCurrentUserId;
    private final CurrentUserTracker mCurrentUserTracker;
    private LinearLayout mGlobalClockView;
    private int mHour1;
    private int mHour2;
    private ImageView mHourOne;
    private ImageView mHourTwo;
    private final BroadcastReceiver mIntentReceiver;
    private boolean mIs24HourFormat;
    private boolean mIsGlobalTheme;
    private int mMin1;
    private int mMin2;
    private ImageView mMinuteOne;
    private ImageView mMinuteTwo;
    private ColorClock mTextClockView;

    public ColorQSClockView(Context context) {
        this(context, null);
    }

    public ColorQSClockView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorQSClockView(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIntentReceiver = new AnonymousClass2();
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
        LayoutInflater.from(context).inflate(R.layout.status_bar_qs_clock_layout, (ViewGroup) this, true);
        this.mCurrentUserTracker = new CurrentUserTracker(context) { // from class: com.coloros.systemui.qs.widget.ColorQSClockView.1
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i2) {
                ColorQSClockView.this.mCurrentUserId = i2;
            }
        };
        this.mTextClockView = (ColorClock) findViewById(R.id.color_clock);
        this.mTextClockView.setDefaultFont(CommonUtils.getClockNumFont(context));
        this.mTextClockView.setOnClickListener(this);
        this.mGlobalClockView = (LinearLayout) findViewById(R.id.global_clock_layout);
        this.mGlobalClockView.setOnClickListener(this);
        this.mHourOne = (ImageView) findViewById(R.id.clock_hour_1);
        this.mHourTwo = (ImageView) findViewById(R.id.clock_hour_2);
        this.mColon = (ImageView) findViewById(R.id.clock_colon);
        this.mMinuteOne = (ImageView) findViewById(R.id.clock_min_1);
        this.mMinuteTwo = (ImageView) findViewById(R.id.clock_min_2);
        checkTheme();
        updateEverything();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.mAttached) {
            this.mAttached = true;
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.TIME_TICK");
            intentFilter.addAction("android.intent.action.TIME_SET");
            intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
            intentFilter.addAction(UsbService.ACTION_CONFIGURATION_CHANGED);
            intentFilter.addAction("android.intent.action.USER_SWITCHED");
            getContext().registerReceiverAsUser(this.mIntentReceiver, UserHandle.ALL, intentFilter, null, (Handler) Dependency.get(Dependency.TIME_TICK_HANDLER));
            this.mCurrentUserTracker.startTracking();
            this.mCurrentUserId = this.mCurrentUserTracker.getCurrentUserId();
        }
        updateEverything();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mAttached) {
            getContext().unregisterReceiver(this.mIntentReceiver);
            this.mAttached = false;
            this.mCurrentUserTracker.stopTracking();
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.widget.ColorQSClockView$2, reason: invalid class name */
    class AnonymousClass2 extends BroadcastReceiver {
        AnonymousClass2() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (ColorQSClockView.this.isAttachedToWindow()) {
                ColorQSClockView.this.getHandler().post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSClockView$2$VZBzN4XCaOpl_bRTnUSAbTgUhio
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onReceive$0$ColorQSClockView$2();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onReceive$0$ColorQSClockView$2() {
            ColorQSClockView.this.updateEverything();
        }
    }

    private void checkTheme() {
        this.mIsGlobalTheme = getResources().getBoolean(R.bool.status_bar_qs_clock_global_theme);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "checkTheme mIsGlobalTheme is " + this.mIsGlobalTheme);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateEverything() {
        post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSClockView$e1bLyxlXYWBwKeIaXJN61NGabWU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateEverything$0$ColorQSClockView();
            }
        });
    }

    public /* synthetic */ void lambda$updateEverything$0$ColorQSClockView() {
        updateIs24HourFormat();
        updateVisibilities();
        updateClock();
    }

    private void updateIs24HourFormat() {
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, this.mCurrentUserId);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateIs24HourFormat mIs24HourFormat is " + this.mIs24HourFormat);
    }

    private void updateVisibilities() {
        this.mTextClockView.setVisibility(this.mIsGlobalTheme ? 8 : 0);
        this.mGlobalClockView.setVisibility(this.mIsGlobalTheme ? 0 : 8);
        if (this.mIs24HourFormat) {
            this.mHourOne.setVisibility(0);
            return;
        }
        int i = Calendar.getInstance().get(10);
        if (i > 0 && i < 10) {
            this.mHourOne.setVisibility(8);
        } else {
            this.mHourOne.setVisibility(0);
        }
    }

    private void updateClock() {
        if (this.mIsGlobalTheme) {
            getTime();
            updateGlobalTime();
            updateContentDescription(this.mTextClockView.getTimeString());
        }
    }

    private void getTime() {
        int i;
        if (this.mIs24HourFormat) {
            i = Calendar.getInstance().get(11);
        } else {
            i = Calendar.getInstance().get(10);
            if (i == 0) {
                i = 12;
            }
        }
        this.mHour1 = i / 10;
        this.mHour2 = i % 10;
        int i2 = Calendar.getInstance().get(12);
        this.mMin1 = i2 / 10;
        this.mMin2 = i2 % 10;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, ": Hour = " + this.mHour1 + " : " + this.mHour2 + " minute = " + this.mMin1 + " : " + this.mMin2);
    }

    private void updateGlobalTime() {
        this.mHourOne.setBackground(getResources().getDrawable(NUMBERS[this.mHour1], null));
        this.mHourTwo.setBackground(getResources().getDrawable(NUMBERS[this.mHour2], null));
        this.mColon.setImageDrawable(getResources().getDrawable(R.drawable.status_bar_qs_clock_colon, null));
        this.mMinuteOne.setBackground(getResources().getDrawable(NUMBERS[this.mMin1], null));
        this.mMinuteTwo.setBackground(getResources().getDrawable(NUMBERS[this.mMin2], null));
    }

    private void updateContentDescription(CharSequence charSequence) {
        this.mGlobalClockView.setContentDescription(charSequence);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mGlobalClockView || view == this.mTextClockView) {
            Intent intent = new Intent();
            intent.setAction(ACTION_CLOCK);
            intent.addFlags(603979776);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "clock_click");
        }
    }
}
