package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.systemui.aod.aodclock.helper.LunarHelper;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class LunarCalendarTextView extends TextView {
    private static final String KEY_IS_SHOW_LUNAR_CALENDAR = "key_is_show_lunar_calendar";
    private static final String LANGUAGE_CHINESE_HONGKONG = "zh_HK";
    private static final String LANGUAGE_CHINESE_SIMPLE = "zh_CN";
    private static final String LANGUAGE_CHINESE_TAIWAN = "zh_TW";
    private static final String TAG = "LunarCalendarTextView";
    private boolean mIsCanShowLunarCalendar;
    private boolean mIsShowingLunarCalendar;
    private ContentObserver mShowLunarObserver;

    public LunarCalendarTextView(Context context) {
        this(context, null);
    }

    public LunarCalendarTextView(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShowLunarObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.LunarCalendarTextView.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                super.onChange(z);
                LunarCalendarTextView lunarCalendarTextView = LunarCalendarTextView.this;
                lunarCalendarTextView.mIsShowingLunarCalendar = TextUtils.equals("true", Settings.System.getStringForUser(lunarCalendarTextView.mContext.getContentResolver(), LunarCalendarTextView.KEY_IS_SHOW_LUNAR_CALENDAR, -2));
                KgdLogUtil.normal(LunarCalendarTextView.TAG, "mShowLunarObserver onChange:" + LunarCalendarTextView.this.mIsShowingLunarCalendar);
                LunarCalendarTextView.this.updateTextState();
            }
        };
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(KEY_IS_SHOW_LUNAR_CALENDAR), false, this.mShowLunarObserver, KeyguardUpdateMonitor.getCurrentUser());
        this.mIsShowingLunarCalendar = TextUtils.equals("true", Settings.System.getStringForUser(this.mContext.getContentResolver(), KEY_IS_SHOW_LUNAR_CALENDAR, -2));
        this.mIsCanShowLunarCalendar = isCanShowLunarCalendar();
        updateTextState();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mContext.getContentResolver().unregisterContentObserver(this.mShowLunarObserver);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mIsCanShowLunarCalendar = isCanShowLunarCalendar();
        updateTextState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTextState() {
        if (this.mIsCanShowLunarCalendar && this.mIsShowingLunarCalendar) {
            setVisibility(0);
            setText(LunarHelper.getInstance(this.mContext).getDateToString(System.currentTimeMillis()));
        } else {
            setVisibility(8);
        }
    }

    private boolean isCanShowLunarCalendar() {
        String string = Locale.getDefault().toString();
        return TextUtils.equals(LANGUAGE_CHINESE_SIMPLE, string) || TextUtils.equals(LANGUAGE_CHINESE_HONGKONG, string) || TextUtils.equals(LANGUAGE_CHINESE_TAIWAN, string);
    }
}
