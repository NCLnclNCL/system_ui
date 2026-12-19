package com.coloros.systemui.qs.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.util.StatusBarUtils;
import java.text.NumberFormat;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSBatteryPercentView extends AppCompatTextView implements BatteryController.BatteryStateChangeCallback, ColorConfigurationHelper.OnConfigChangeListener {
    private BatteryController mBatteryController;
    private boolean mCharging;
    private int mLevel;

    public ColorQSBatteryPercentView(Context context) {
        this(context, null);
    }

    public ColorQSBatteryPercentView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorQSBatteryPercentView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mBatteryController = (BatteryController) Dependency.get(BatteryController.class);
        this.mBatteryController.addCallback(this);
        ColorConfigurationHelper.INSTANCE.getInstance().addListener(this);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        this.mBatteryController.removeCallback(this);
        ColorConfigurationHelper.INSTANCE.getInstance().removeListener(this);
        super.onDetachedFromWindow();
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
        this.mLevel = i;
        this.mCharging = z2;
        updatePercentText();
        updateContentDescription();
    }

    @Override // com.coloros.systemui.common.helper.ColorConfigurationHelper.OnConfigChangeListener
    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        if (configChangeResult.getIsFlipFontChanged()) {
            setTypeface(CommonUtils.getCommonNumFont(this.mContext));
        }
    }

    private void updatePercentText() {
        if (Locale.getDefault().getLanguage().equals("ar")) {
            setText(NumberFormat.getIntegerInstance().format(this.mLevel));
        } else {
            setText(getContext().getString(R.string.realme_battery_percent_symbols, Integer.valueOf(this.mLevel)));
        }
    }

    @SuppressLint({"StringFormatInvalid"})
    private void updateContentDescription() {
        String string;
        String string2 = this.mContext.getString(R.string.accessibility_battery);
        String string3 = this.mContext.getString(R.string.accessibility_type_statubar);
        if (this.mCharging) {
            string = this.mContext.getString(R.string.accessibility_battery_charging) + ", " + this.mContext.getString(R.string.accessibility_battery_remain, Integer.valueOf(this.mLevel));
        } else {
            string = this.mContext.getString(R.string.accessibility_battery_remain, Integer.valueOf(this.mLevel));
        }
        StatusBarUtils.setContentDescription(this, string2, string3, string);
    }
}
