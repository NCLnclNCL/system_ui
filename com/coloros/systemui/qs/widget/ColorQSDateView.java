package com.coloros.systemui.qs.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.icu.text.DateFormat;
import android.icu.text.DisplayContext;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.keyguard.clock.WeatherInfoParseHelper;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSDateView extends TextView implements ColorConfigurationHelper.OnConfigChangeListener {
    private static final String TAG = "ColorQSDateView";
    private final Date mCurrentTime;
    private DateFormat mDateFormat;
    private String mDatePattern;
    private BroadcastReceiver mIntentReceiver;
    private String mLastText;

    /* JADX INFO: renamed from: com.coloros.systemui.qs.widget.ColorQSDateView$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.TIME_TICK".equals(action) || "android.intent.action.TIME_SET".equals(action) || "android.intent.action.TIMEZONE_CHANGED".equals(action) || "android.intent.action.LOCALE_CHANGED".equals(action)) {
                if ("android.intent.action.LOCALE_CHANGED".equals(action) || "android.intent.action.TIMEZONE_CHANGED".equals(action)) {
                    ColorQSDateView.this.getHandler().post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSDateView$1$3XyL8W72QSUU94eXKgRoPF_NUUs
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onReceive$0$ColorQSDateView$1();
                        }
                    });
                }
                ColorQSDateView.this.getHandler().post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSDateView$1$4IWxmHwPf7w7SYKSZZHQvOBGO3w
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onReceive$1$ColorQSDateView$1();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onReceive$0$ColorQSDateView$1() {
            ColorQSDateView.this.mDateFormat = null;
        }

        public /* synthetic */ void lambda$onReceive$1$ColorQSDateView$1() {
            ColorQSDateView.this.updateClock();
        }
    }

    public ColorQSDateView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCurrentTime = new Date();
        this.mIntentReceiver = new AnonymousClass1();
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.DateView, 0, 0);
        try {
            this.mDatePattern = typedArrayObtainStyledAttributes.getString(0);
            typedArrayObtainStyledAttributes.recycle();
            if (this.mDatePattern == null) {
                this.mDatePattern = getContext().getString(R.string.system_ui_date_pattern);
            }
            setTypeface(Util.getCommonColorFont());
            if (!ColorOSFeatureOption.isScreenStickingSupport() || ColorDarkModeUtil.isNightMode(this.mContext)) {
                return;
            }
            setTextColor(StatusBarUtils.getDefaultColorWithAlpha(getResources().getColor(R.color.status_bar_qs_footer_date_color, null)));
        } catch (Throwable th) {
            typedArrayObtainStyledAttributes.recycle();
            throw th;
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.TIME_TICK");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        intentFilter.addAction("android.intent.action.LOCALE_CHANGED");
        getContext().registerReceiver(this.mIntentReceiver, intentFilter, null, (Handler) Dependency.get(Dependency.TIME_TICK_HANDLER));
        ColorConfigurationHelper.INSTANCE.getInstance().addListener(this);
        updateClock();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mDateFormat = null;
        getContext().unregisterReceiver(this.mIntentReceiver);
        ColorConfigurationHelper.INSTANCE.getInstance().removeListener(this);
    }

    protected void updateClock() {
        WeatherInfoParseHelper.TimeInfo localTimeInfo;
        if (ColorOSFeatureOption.isColorOSQuickSettings() && (localTimeInfo = WeatherInfoParseHelper.getInstance().getLocalTimeInfo(this.mContext)) != null) {
            setText(localTimeInfo.getDateInfo());
            return;
        }
        if (this.mDateFormat == null) {
            DateFormat instanceForSkeleton = DateFormat.getInstanceForSkeleton(this.mDatePattern, Locale.getDefault());
            instanceForSkeleton.setContext(DisplayContext.CAPITALIZATION_FOR_STANDALONE);
            this.mDateFormat = instanceForSkeleton;
        }
        this.mCurrentTime.setTime(System.currentTimeMillis());
        String str = this.mDateFormat.format(this.mCurrentTime);
        if (str.equals(this.mLastText)) {
            return;
        }
        setText(str);
        this.mLastText = str;
    }

    public void setDatePattern(String str) {
        if (TextUtils.equals(str, this.mDatePattern)) {
            return;
        }
        this.mDatePattern = str;
        this.mDateFormat = null;
        if (isAttachedToWindow()) {
            updateClock();
        }
    }

    @Override // com.coloros.systemui.common.helper.ColorConfigurationHelper.OnConfigChangeListener
    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        if (configChangeResult.getIsFlipFontChanged()) {
            setTypeface(Util.getCommonColorFont());
        }
    }
}
