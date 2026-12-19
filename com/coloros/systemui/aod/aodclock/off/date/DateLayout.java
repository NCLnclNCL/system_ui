package com.coloros.systemui.aod.aodclock.off.date;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.helper.LunarHelper;
import com.coloros.systemui.aod.aodclock.helper.NotificationMediaHelper;
import com.coloros.systemui.aod.aodclock.off.media.AodMediaLayout;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class DateLayout extends LinearLayout implements AodMediaLayout.MediaVisibleListener {
    private static final String TAG = "DateLayout";
    private Context mContext;
    private TextView mDateText;
    private int mDateTextColor;
    private boolean mHasMediaNotification;
    private TextView mLunarTextView;

    public DateLayout(Context context) {
        this(context, null);
    }

    public DateLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public DateLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mContext = context;
        setOrientation(1);
        if (!AodFeatureOptions.isSupportAod() || AodData.getInstance(context).isAodClose()) {
            return;
        }
        this.mHasMediaNotification = hasMediaNotification();
        if (shouldHideDateLayout()) {
            setVisibility(8);
        } else {
            initDateLunarView(context);
            setVisibility(0);
        }
    }

    private boolean shouldHideDateLayout() {
        if (RealmeFeatureOption.isRealme()) {
            return !AodSignatureData.getInstance(getContext()).isShowDate() || this.mHasMediaNotification;
        }
        return !isNeedShowDate(this.mContext) || this.mHasMediaNotification;
    }

    private void initDateLunarView(Context context) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initDateLunarView");
        this.mDateTextColor = AodClockHelper.getInstance().getTextColorForLockScreen(this.mContext);
        removeDateLunarView();
        if (RealmeFeatureOption.isRealme()) {
            if (AodSignatureData.getInstance(getContext()).showDateWay() == 0) {
                addDateView();
                return;
            } else {
                addLunarView();
                addDateView();
                return;
            }
        }
        if (AodData.getInstance(context).getAodEnableDateMode() == 1) {
            addLunarView();
        }
        if (isNeedShowDate(this.mContext)) {
            addDateView();
        }
    }

    private void removeDateLunarView() {
        TextView textView = this.mDateText;
        if (textView != null) {
            removeView(textView);
        }
        TextView textView2 = this.mLunarTextView;
        if (textView2 != null) {
            removeView(textView2);
        }
    }

    private boolean hasMediaNotification() {
        return !AodFeatureOptions.isSupportRamLessAod() && NotificationMediaHelper.getInstance().hasMediaSessionNotification();
    }

    private boolean isNeedShowDate(Context context) {
        if (CalendarUtils.isChinese(context)) {
            return (AodData.getInstance(context).getAodEnableDateMode() == 0 || AodData.getInstance(context).getAodEnableDateMode() == 1) && AodData.getInstance(context).getAodEnableClockOnly() == 0;
        }
        return AodData.getInstance(context).getAodEnableClockOnly() == 0;
    }

    private void addLunarView() {
        if (CalendarUtils.isChinese(getContext())) {
            this.mLunarTextView = new TextView(getContext());
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.gravity = 1;
            this.mLunarTextView.setLayoutParams(layoutParams);
            this.mLunarTextView.setGravity(16);
            this.mLunarTextView.setTextSize(1, 14.0f);
            this.mLunarTextView.setTypeface(CommonUtils.getCommonColorFont(this.mContext));
            this.mLunarTextView.setTextColor(this.mDateTextColor);
            updateLunarText();
            addView(this.mLunarTextView, layoutParams);
        }
    }

    private void addDateView() {
        this.mDateText = new TextView(getContext());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 1;
        if (AodData.getInstance(this.mContext).isShowSamllFontLanaguage()) {
            this.mDateText.setHeight(getResources().getDimensionPixelSize(R.dimen.aod_date_text_for_rm_mm));
        }
        this.mDateText.setLayoutParams(layoutParams);
        this.mDateText.setGravity(16);
        this.mDateText.setTextSize(1, 14.0f);
        this.mDateText.setTypeface(CommonUtils.getCommonColorFont(this.mContext));
        this.mDateText.setTextColor(this.mDateTextColor);
        updateDateText();
        addView(this.mDateText, layoutParams);
    }

    private void updateLunarText() {
        if (this.mLunarTextView == null) {
            return;
        }
        if (RealmeFeatureOption.isRealme() && AodSignatureData.getInstance(getContext()).showDateWay() == 1) {
            this.mLunarTextView.setText(LunarHelper.getInstance(this.mContext).getDateToString(System.currentTimeMillis()));
        } else if (AodData.getInstance(this.mContext).getAodEnableDateMode() == 1) {
            this.mLunarTextView.setText(LunarHelper.getInstance(this.mContext).getDateToString(System.currentTimeMillis()));
        } else {
            removeView(this.mLunarTextView);
        }
    }

    private void updateDateText() {
        if (this.mDateText == null) {
            return;
        }
        if (RealmeFeatureOption.isRealme() && AodSignatureData.getInstance(getContext()).showDateWay() == 0) {
            this.mDateText.setText(CalendarUtils.getDate(this.mContext));
        } else if (isNeedShowDate(this.mContext)) {
            this.mDateText.setText(CalendarUtils.getDate(this.mContext));
        } else {
            removeView(this.mDateText);
        }
    }

    public void updateDate() {
        if (this.mHasMediaNotification) {
            setVisibility(8);
            return;
        }
        setVisibility(0);
        updateLunarText();
        updateDateText();
    }

    @Override // com.coloros.systemui.aod.aodclock.off.media.AodMediaLayout.MediaVisibleListener
    public void onMediaVisibleChanged(int i) {
        this.mHasMediaNotification = hasMediaNotification();
        boolean z = (getVisibility() == 0 && shouldHideDateLayout()) || (getVisibility() == 8 && !shouldHideDateLayout());
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onMediaVisibleChanged, visibility: " + i + ",mHasMediaNotification:" + this.mHasMediaNotification + ",isNeedUpdate:" + z);
        if (z) {
            AodManager.getInstance(this.mContext).acquireWakeLock(1000L);
            AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
            initDateLunarView(this.mContext);
            updateDate();
            AodClockHelper.getInstance().setAodSuspendState();
        }
    }
}
