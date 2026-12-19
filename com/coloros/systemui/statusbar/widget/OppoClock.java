package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.text.Layout;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.common.multiluser.MultiUserReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.TimeReceiver;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class OppoClock extends TextView implements DarkIconDispatcher.DarkReceiver, ColorConfigurationHelper.OnConfigChangeListener {
    protected static final int AM_PM_STYLE_GONE = 2;
    protected static final int AM_PM_STYLE_NORMAL = 0;
    protected static final int AM_PM_STYLE_SMALL = 1;
    protected static final String CLOCK_SUPER_PARCELABLE = "clock_super_parcelable";
    protected static final String CURRENT_USER_ID = "current_user_id";
    protected static final int MSG_UPDATE_CLOCK = 0;
    protected static final int MSG_UPDATE_CONTENT_DESCRIPTION = 1;
    private static final String TAG = "OppoClock";
    protected static final int TIMEZONE_CHANGED_UPDATE_DELAY = 300;
    protected int mAmPmStyle;
    protected Calendar mCalendar;
    protected String mContentDescriptionType;
    protected int mCurrentUserId;
    private Typeface mDefaultFont;
    private int mLayoutLeft;
    private final IMultiUserListener mMultiUserListener;
    protected OnClockVisibilityChangeListener mOnClockVisibilityChangeListener;
    private final IReceiverListener mTimeListener;
    protected int mTint;
    protected Rect mTmpRect;
    protected ClockUpdateHandler mUpdateHandler;

    public interface OnClockVisibilityChangeListener {
        void onClockVisibilityChanged(int i);
    }

    protected static class ClockUpdateHandler extends Handler {
        private final WeakReference<OppoClock> mClock;

        public ClockUpdateHandler(OppoClock oppoClock) {
            this.mClock = new WeakReference<>(oppoClock);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            OppoClock oppoClock = this.mClock.get();
            if (oppoClock != null) {
                int i = message.what;
                if (i != 0) {
                    if (i != 1) {
                        return;
                    }
                    oppoClock.setContentDescription(String.valueOf(message.obj));
                    return;
                } else {
                    String timeString = oppoClock.getTimeString();
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoClock.TAG, "getTimeString: timeStr = " + timeString);
                    oppoClock.setText(timeString);
                    return;
                }
            }
            LogUtil.trace(LogUtil.TAG_STATUSBAR, OppoClock.TAG, "week reference cleared while updating clock", new Exception());
        }
    }

    public OppoClock(Context context) {
        this(context, null);
    }

    public OppoClock(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OppoClock(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mUpdateHandler = new ClockUpdateHandler(this);
        this.mTmpRect = new Rect();
        this.mLayoutLeft = -1;
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.statusbar.widget.OppoClock.1
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i2) {
                OppoClock.this.updateClock(0);
                OppoClock.this.updateContentDescription(OppoClock.this.getTimeString() + " " + OppoClock.this.mContentDescriptionType);
            }
        };
        this.mTimeListener = new IReceiverListener() { // from class: com.coloros.systemui.statusbar.widget.OppoClock.2
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public void onReceive(Context context2, Intent intent) {
                int i2;
                String action = intent.getAction();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoClock.TAG, "receive: " + action);
                if ("android.intent.action.TIMEZONE_CHANGED".equals(action)) {
                    OppoClock.this.mCalendar = Calendar.getInstance();
                    i2 = 300;
                } else {
                    i2 = 0;
                }
                OppoClock.this.updateClock(i2);
                OppoClock.this.updateContentDescription(OppoClock.this.getTimeString() + " " + OppoClock.this.mContentDescriptionType);
            }
        };
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.Clock);
        this.mAmPmStyle = typedArrayObtainStyledAttributes.getInt(0, 0);
        typedArrayObtainStyledAttributes.recycle();
        this.mDefaultFont = CommonUtils.getCommonNumFont(this.mContext);
    }

    public void setDefaultFont(@NonNull Typeface typeface) {
        this.mDefaultFont = typeface;
    }

    public void setOnClockVisibilityChangeListener(OnClockVisibilityChangeListener onClockVisibilityChangeListener) {
        this.mOnClockVisibilityChangeListener = onClockVisibilityChangeListener;
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ColorConfigurationHelper.INSTANCE.getInstance().addListener(this);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
        TimeReceiver.getInstance().addListener(this.mTimeListener);
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        this.mCurrentUserId = MultiUserReceiver.getInstance().getCurrentUserId();
        setTypeface(this.mDefaultFont);
        updateClock();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ColorConfigurationHelper.INSTANCE.getInstance().removeListener(this);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
        TimeReceiver.getInstance().removeListener(this.mTimeListener);
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
        this.mUpdateHandler.removeCallbacksAndMessages(null);
    }

    public void updateClock() {
        updateClock(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContentDescription(CharSequence charSequence) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 1;
        messageObtain.obj = charSequence;
        this.mUpdateHandler.sendMessage(messageObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateClock(int i) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateClock()");
        this.mUpdateHandler.sendEmptyMessageDelayed(0, i);
    }

    public String getTimeString() {
        if (this.mCalendar == null) {
            this.mCalendar = Calendar.getInstance();
        }
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        if (this.mAmPmStyle == 0) {
            String str = DateFormat.getTimeFormat(getContext()).format(this.mCalendar.getTime());
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "update time mAmPmStyle:" + this.mAmPmStyle + ", getTime:" + this.mCalendar.getTime() + " showTime:" + str);
            return str;
        }
        Context context = getContext();
        return new SimpleDateFormat(context.getString(DateFormat.is24HourFormat(context, MultiUserReceiver.getInstance().getCurrentUserId()) ? R.string.twenty_four_hour_time_format : R.string.twelve_hour_time_format), Locale.getDefault()).format(this.mCalendar.getTime());
    }

    public void setContentDescriptionType(String str) {
        this.mContentDescriptionType = str;
    }

    public int getUnlimitedViewWidth() {
        return (int) Layout.getDesiredWidth(getText(), getPaint());
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateClock();
    }

    @Override // android.widget.TextView, android.view.View
    public Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(CLOCK_SUPER_PARCELABLE, super.onSaveInstanceState());
        bundle.putInt(CURRENT_USER_ID, this.mCurrentUserId);
        return bundle;
    }

    @Override // android.widget.TextView, android.view.View
    public void onRestoreInstanceState(Parcelable parcelable) {
        if (parcelable == null || !(parcelable instanceof Bundle)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        Bundle bundle = (Bundle) parcelable;
        super.onRestoreInstanceState(bundle.getParcelable(CLOCK_SUPER_PARCELABLE));
        if (bundle.containsKey(CURRENT_USER_ID)) {
            this.mCurrentUserId = bundle.getInt(CURRENT_USER_ID);
        }
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        super.setVisibility(i);
        OnClockVisibilityChangeListener onClockVisibilityChangeListener = this.mOnClockVisibilityChangeListener;
        if (onClockVisibilityChangeListener != null) {
            onClockVisibilityChangeListener.onClockVisibilityChanged(i);
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int[] locationOnScreen = getLocationOnScreen();
        if (locationOnScreen == null || locationOnScreen.length <= 0 || this.mLayoutLeft == locationOnScreen[0]) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged before onLayout");
        this.mLayoutLeft = locationOnScreen[0];
        onDarkChanged(this.mTmpRect, 0.0f, this.mTint);
    }

    public void onDarkChanged(Rect rect, float f, int i) {
        this.mTint = i;
        this.mTmpRect.set(rect);
        setTextColor(DarkIconDispatcher.getTint(rect, this, i));
    }

    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        setTypeface(this.mDefaultFont);
    }
}
