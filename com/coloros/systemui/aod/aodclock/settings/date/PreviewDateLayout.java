package com.coloros.systemui.aod.aodclock.settings.date;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.helper.LunarHelper;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewDateLayout extends LinearLayout {
    private ContentObserver mAodClockModeObserver;
    private Context mColorOSContext;
    private int mDateMode;
    private TextView mDateText;
    private TextView mLunarTextView;

    public PreviewDateLayout(Context context) {
        this(context, null);
    }

    public PreviewDateLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewDateLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.settings.date.PreviewDateLayout.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                PreviewDateLayout.this.updateTextColor();
            }
        };
        this.mColorOSContext = context;
        setPreviewVisiable();
    }

    public void setPreviewVisiable() {
        this.mDateMode = MultiUserContentHelper.getSecureIntValue(this.mColorOSContext, AodConstants.AOD_ENABLE_DATE_MODE, 0);
        boolean z = MultiUserContentHelper.getSecureIntValue(this.mColorOSContext, AodConstants.AOD_ENABLE_CLOCK_ONLY, 0) == 1;
        if (!isNeedShowDate(this.mColorOSContext) || z) {
            setVisibility(8);
            return;
        }
        setVisibility(0);
        setOrientation(1);
        if (this.mDateMode == 1) {
            TextView textView = this.mLunarTextView;
            if (textView == null) {
                addLunarView();
            } else {
                textView.setVisibility(0);
                updateTextColor();
            }
        } else {
            TextView textView2 = this.mLunarTextView;
            if (textView2 != null) {
                textView2.setVisibility(8);
            }
        }
        if (isNeedShowDate(this.mColorOSContext)) {
            TextView textView3 = this.mDateText;
            if (textView3 == null) {
                addDateView();
                return;
            } else {
                textView3.setVisibility(0);
                updateTextColor();
                return;
            }
        }
        TextView textView4 = this.mDateText;
        if (textView4 != null) {
            textView4.setVisibility(8);
        }
    }

    private boolean isNeedShowDate(Context context) {
        if (!CalendarUtils.isChinese(context)) {
            return AodData.getInstance(context).getAodEnableClockOnly() == 0;
        }
        int i = this.mDateMode;
        return (i == 0 || i == 1) && AodData.getInstance(context).getAodEnableClockOnly() == 0;
    }

    private void addLunarView() {
        if (CalendarUtils.isChinese(getContext())) {
            this.mLunarTextView = new TextView(getContext());
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.gravity = 1;
            this.mLunarTextView.setLayoutParams(layoutParams);
            this.mLunarTextView.setGravity(16);
            this.mLunarTextView.setTextSize(1, 14.0f);
            this.mLunarTextView.setTypeface(CommonUtils.getCommonColorFont(this.mColorOSContext));
            this.mLunarTextView.setTextColor(AodClockHelper.getInstance().getTextColor(this.mColorOSContext));
            updateLunarText();
            addView(this.mLunarTextView, 0, layoutParams);
        }
    }

    private void addDateView() {
        this.mDateText = new TextView(getContext());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 1;
        if (CommonUtils.isMyMMLanguage()) {
            this.mDateText.setHeight(getResources().getDimensionPixelSize(R.dimen.aod_date_text_for_rm_mm));
        }
        this.mDateText.setLayoutParams(layoutParams);
        this.mDateText.setGravity(16);
        this.mDateText.setTextSize(1, 14.0f);
        this.mDateText.setTypeface(CommonUtils.getCommonColorFont(this.mColorOSContext));
        this.mDateText.setTextColor(AodClockHelper.getInstance().getTextColor(this.mColorOSContext));
        updateDateText();
        addView(this.mDateText, layoutParams);
    }

    private void updateLunarText() {
        if (this.mDateMode == 1) {
            this.mLunarTextView.setText(LunarHelper.getInstance(this.mColorOSContext).getDateToString(System.currentTimeMillis()));
        } else {
            removeView(this.mLunarTextView);
        }
    }

    private void updateDateText() {
        this.mDateText.setText(CalendarUtils.getDate(this.mColorOSContext));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        MultiUserContentHelper.registerAsSecure(this.mColorOSContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, true, this.mAodClockModeObserver);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        MultiUserContentHelper.unregister(this.mColorOSContext, this.mAodClockModeObserver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTextColor() {
        int textColor = AodClockHelper.getInstance().getTextColor(getContext());
        TextView textView = this.mDateText;
        if (textView != null) {
            textView.setTextColor(textColor);
        }
        TextView textView2 = this.mLunarTextView;
        if (textView2 != null) {
            textView2.setTextColor(textColor);
        }
    }
}
