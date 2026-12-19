package com.coloros.systemui.blackscreen.widget;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.Nullable;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.TimeReceiver;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenClock extends TextView {
    private static final String TAG = "BlackScreenClock";
    private Calendar mCalendar;
    private String mStrFormat;
    private final IReceiverListener mTimeListener;

    public /* synthetic */ void lambda$new$0$BlackScreenClock(Context context, Intent intent) {
        if ("android.intent.action.TIMEZONE_CHANGED".equals(intent.getAction())) {
            this.mCalendar = Calendar.getInstance();
        }
        updateTime();
    }

    public BlackScreenClock(Context context) {
        super(context);
        this.mTimeListener = new IReceiverListener() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenClock$_exiqcuthxWv4TG-Ts9aeLfoSws
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$BlackScreenClock(context2, intent);
            }
        };
        init(context);
    }

    public BlackScreenClock(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTimeListener = new IReceiverListener() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenClock$_exiqcuthxWv4TG-Ts9aeLfoSws
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$BlackScreenClock(context2, intent);
            }
        };
        init(context);
    }

    public BlackScreenClock(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mTimeListener = new IReceiverListener() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenClock$_exiqcuthxWv4TG-Ts9aeLfoSws
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$BlackScreenClock(context2, intent);
            }
        };
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        if (DateFormat.is24HourFormat(context, -2)) {
            this.mStrFormat = getContext().getString(R.string.twenty_four_hour_time_format);
        } else {
            this.mStrFormat = getContext().getString(R.string.twelve_hour_time_format);
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onAttachedToWindow()");
        TimeReceiver.getInstance().addListener(this.mTimeListener);
        updateTime();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDetachedFromWindow()");
        TimeReceiver.getInstance().removeListener(this.mTimeListener);
    }

    private void updateTime() {
        if (this.mCalendar == null) {
            this.mCalendar = Calendar.getInstance();
        }
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        final String str = new SimpleDateFormat(this.mStrFormat, Locale.getDefault()).format(this.mCalendar.getTime());
        post(new Runnable() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenClock$1X2Vhc7arAeB1npiXLrW_TJCl_Y
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateTime$1$BlackScreenClock(str);
            }
        });
    }

    public /* synthetic */ void lambda$updateTime$1$BlackScreenClock(String str) {
        setText(str);
    }
}
