package com.realme.systemui.statusbar.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.ArraySet;
import android.util.AttributeSet;
import com.android.systemui.DemoMode;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.multiluser.MultiUserReceiver;
import com.coloros.systemui.statusbar.widget.ColorClock;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import libcore.icu.LocaleData;

/* JADX INFO: loaded from: classes.dex */
public class RealmeClock extends ColorClock implements TunerService.Tunable {
    public static final String CLOCK_SECONDS = "clock_seconds";
    public static final String CLOCK_SECONDS_SUPPORT = "clock_seconds_support";
    public static final int CLOCK_SECONDS_SUPPORT_VALUE = 1;
    private static final String CLOCK_SUPER_PARCELABLE = "clock_super_parcelable";
    private static final String CURRENT_USER_ID = "current_user_id";
    private static final String DEFAULT = "0";
    private static final String DISABLED = "2";
    private static final String SECONDS = "1";
    private static final String SHOW_SECONDS = "show_seconds";
    private static final String TAG = "realmeColco";
    private static final String VISIBILITY = "visibility";
    private static final String VISIBLE_BY_POLICY = "visible_by_policy";
    private static final String VISIBLE_BY_USER = "visible_by_user";
    private String clockPref;
    private boolean isLightStyle;
    private boolean mAttached;
    private ArraySet<String> mBlacklist;
    private Calendar mCalendar;
    protected String mClock;
    private boolean mClockEnabled;
    private SimpleDateFormat mClockFormat;
    private String mClockFormatString;
    private boolean mClockVisibleByPolicy;
    private boolean mClockVisibleByUser;
    private SimpleDateFormat mContentDescriptionFormat;
    private Locale mLocale;
    private final BroadcastReceiver mScreenReceiver;
    private final Runnable mSecondTick;
    private Handler mSecondsHandler;
    private boolean mShowSeconds;

    public RealmeClock(Context context) {
        this(context, null);
    }

    public RealmeClock(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public RealmeClock(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mClockVisibleByPolicy = true;
        this.mClockVisibleByUser = true;
        this.mShowSeconds = false;
        this.clockPref = "0";
        this.mScreenReceiver = new BroadcastReceiver() { // from class: com.realme.systemui.statusbar.widget.RealmeClock.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                String action = intent.getAction();
                if ("android.intent.action.SCREEN_OFF".equals(action)) {
                    if (RealmeClock.this.mSecondsHandler != null) {
                        RealmeClock.this.mSecondsHandler.removeCallbacks(RealmeClock.this.mSecondTick);
                    }
                } else {
                    if (!"android.intent.action.SCREEN_ON".equals(action) || RealmeClock.this.mSecondsHandler == null) {
                        return;
                    }
                    RealmeClock.this.mSecondsHandler.postAtTime(RealmeClock.this.mSecondTick, ((SystemClock.uptimeMillis() / 1000) * 1000) + 1000);
                }
            }
        };
        this.mSecondTick = new Runnable() { // from class: com.realme.systemui.statusbar.widget.RealmeClock.2
            @Override // java.lang.Runnable
            public void run() {
                RealmeClock.this.updateClock();
                RealmeClock.this.mSecondsHandler.postAtTime(this, ((SystemClock.uptimeMillis() / 1000) * 1000) + 1000);
            }
        };
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.RealmeClock, i, 0);
        this.isLightStyle = typedArrayObtainStyledAttributes.getBoolean(0, false);
        typedArrayObtainStyledAttributes.recycle();
        this.mClock = context.getString(ResourceUtil.android_string_status_bar_clock);
        if (Settings.Secure.getInt(context.getContentResolver(), CLOCK_SECONDS_SUPPORT, -1) == -1) {
            Settings.Secure.putInt(context.getContentResolver(), CLOCK_SECONDS_SUPPORT, 1);
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        if (!this.mAttached) {
            this.mAttached = true;
            ((TunerService) Dependency.get(TunerService.class)).addTunable(this, "clock_seconds", StatusBarIconController.ICON_BLACKLIST);
        }
        super.onAttachedToWindow();
        updateShowSeconds();
        onTuningChanged(StatusBarIconController.ICON_BLACKLIST, ((TunerService) Dependency.get(TunerService.class)).getValue(StatusBarIconController.ICON_BLACKLIST, ""));
        onTuningChanged("clock_seconds", ((TunerService) Dependency.get(TunerService.class)).getValue("clock_seconds", "0"));
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mAttached) {
            this.mAttached = false;
            ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.ColorClock, com.coloros.systemui.statusbar.widget.OppoClock, com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mTint = i;
        this.mTmpRect.set(rect);
        if (this.isLightStyle) {
            setTextColor(DarkIconDispatcher.getTint(rect, this, i));
        } else {
            super.onDarkChanged(rect, f, i);
        }
    }

    private void updateShowSeconds() {
        if (this.mShowSeconds) {
            if (this.mSecondsHandler != null || getDisplay() == null) {
                return;
            }
            this.mSecondsHandler = new Handler();
            if (getDisplay().getState() == 2) {
                this.mSecondTick.run();
            }
            IntentFilter intentFilter = new IntentFilter("android.intent.action.SCREEN_OFF");
            intentFilter.addAction("android.intent.action.SCREEN_ON");
            this.mContext.registerReceiver(this.mScreenReceiver, intentFilter);
            return;
        }
        if (this.mSecondsHandler != null) {
            this.mContext.unregisterReceiver(this.mScreenReceiver);
            this.mSecondsHandler.removeCallbacks(this.mSecondTick);
            this.mSecondsHandler = null;
            updateClock();
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock
    public String getTimeString() {
        String str;
        if (this.mShowSeconds) {
            if (this.mCalendar == null) {
                this.mCalendar = Calendar.getInstance();
            }
            this.mCalendar.setTimeInMillis(System.currentTimeMillis());
            SimpleDateFormat simpleDateFormat = this.mClockFormat;
            if (this.mAmPmStyle == 0) {
                Context context = getContext();
                boolean zIs24HourFormat = DateFormat.is24HourFormat(context, this.mCurrentUserId);
                LocaleData localeData = LocaleData.get(context.getResources().getConfiguration().locale);
                if (this.mShowSeconds) {
                    str = zIs24HourFormat ? localeData.timeFormat_Hms : localeData.timeFormat_hms;
                } else {
                    str = zIs24HourFormat ? localeData.timeFormat_Hm : localeData.timeFormat_hm;
                }
                if (!TextUtils.equals(this.mClockFormatString, str)) {
                    simpleDateFormat = new SimpleDateFormat(str);
                    this.mClockFormat = simpleDateFormat;
                    this.mClockFormatString = str;
                }
            } else {
                Context context2 = getContext();
                simpleDateFormat = new SimpleDateFormat(context2.getString(DateFormat.is24HourFormat(context2, MultiUserReceiver.getInstance().getCurrentUserId()) ? R.string.twenty_four_hour_time_format_with_seconds : R.string.twelve_hour_time_format_with_seconds), Locale.getDefault());
            }
            String str2 = simpleDateFormat.format(this.mCalendar.getTime());
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "update time mAmPmStyle:" + this.mAmPmStyle + ", getTime:" + this.mCalendar.getTime() + " showTime:" + str2);
            return str2;
        }
        return super.getTimeString();
    }

    /* JADX WARN: Code duplicated, block: B:31:0x0075  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        String str3 = "1";
        if (StatusBarIconController.ICON_BLACKLIST.equals(str)) {
            this.mBlacklist = StatusBarIconController.getIconBlacklist(str2);
            this.mClockEnabled = !this.mBlacklist.contains(DemoMode.COMMAND_CLOCK);
            setClockVisibleByUser(this.mClockEnabled);
            updateClockVisibility();
        } else if ("clock_seconds".equals(str) && !this.clockPref.equals(str2)) {
            boolean z = this.mClockEnabled;
            if (str2 == null) {
                str2 = "0";
            }
            persistString(str2);
            byte b = -1;
            switch (str2.hashCode()) {
                case 48:
                    if (str2.equals("0")) {
                        b = 1;
                    }
                    break;
                case 49:
                    if (str2.equals("1")) {
                        b = 0;
                    }
                    break;
                case 50:
                    if (str2.equals("2")) {
                        b = 2;
                    }
                    break;
            }
            if (b == 0 || b == 1) {
                this.mShowSeconds = TunerService.parseIntegerSwitch(str2, true);
                updateShowSeconds();
                if (!z) {
                    setClockVisibleByUser(this.mClockEnabled);
                    updateClockVisibility();
                }
            } else if (b == 2) {
                setClockVisibleByUser(this.mClockEnabled);
                updateClockVisibility();
            }
        }
        if (!this.mClockEnabled) {
            str3 = "2";
        } else if (!this.mShowSeconds) {
            str3 = "0";
        }
        this.clockPref = str3;
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, android.widget.TextView, android.view.View
    public Parcelable onSaveInstanceState() {
        Bundle bundle = (Bundle) super.onSaveInstanceState();
        bundle.putBoolean(SHOW_SECONDS, this.mShowSeconds);
        bundle.putBoolean(VISIBLE_BY_POLICY, this.mClockVisibleByPolicy);
        bundle.putBoolean(VISIBLE_BY_USER, this.mClockVisibleByUser);
        bundle.putInt(VISIBILITY, getVisibility());
        return bundle;
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, android.widget.TextView, android.view.View
    public void onRestoreInstanceState(Parcelable parcelable) {
        super.onRestoreInstanceState(parcelable);
        if (parcelable == null || !(parcelable instanceof Bundle)) {
            return;
        }
        Bundle bundle = (Bundle) parcelable;
        this.mShowSeconds = bundle.getBoolean(SHOW_SECONDS, true);
        this.mClockVisibleByPolicy = bundle.getBoolean(VISIBLE_BY_POLICY, true);
        this.mClockVisibleByUser = bundle.getBoolean(VISIBLE_BY_USER, true);
        if (bundle.containsKey(VISIBILITY)) {
            super.setVisibility(bundle.getInt(VISIBILITY));
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, android.view.View
    public void setVisibility(int i) {
        if (i == 0 && !shouldBeVisible()) {
            super.setVisibility(8);
        } else {
            super.setVisibility(i);
        }
    }

    public void setClockVisibleByUser(boolean z) {
        this.mClockVisibleByUser = z;
        updateClockVisibility();
    }

    public void setClockVisibilityByPolicy(boolean z) {
        this.mClockVisibleByPolicy = z;
        updateClockVisibility();
    }

    private boolean shouldBeVisible() {
        return this.mClockVisibleByPolicy && this.mClockVisibleByUser;
    }

    private void updateClockVisibility() {
        setVisibility(shouldBeVisible() ? 0 : 8);
    }

    protected boolean persistString(String str) {
        boolean z = false;
        if ("2".equals(str)) {
            this.mClockEnabled = false;
            ArraySet<String> arraySet = this.mBlacklist;
            if (arraySet != null && !arraySet.contains(DemoMode.COMMAND_CLOCK)) {
                this.mBlacklist.add(DemoMode.COMMAND_CLOCK);
                z = true;
            }
        } else {
            ((TunerService) Dependency.get(TunerService.class)).setValue("clock_seconds", "1".equals(str) ? 1 : 0);
            this.mClockEnabled = true;
            ArraySet<String> arraySet2 = this.mBlacklist;
            if (arraySet2 != null && arraySet2.contains(DemoMode.COMMAND_CLOCK)) {
                this.mBlacklist.remove(DemoMode.COMMAND_CLOCK);
                z = true;
            }
        }
        if (z) {
            ((TunerService) Dependency.get(TunerService.class)).setValue(StatusBarIconController.ICON_BLACKLIST, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, this.mBlacklist));
        }
        return true;
    }
}
