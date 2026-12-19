package com.coloros.systemui.blackscreen.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.common.util.LogUtil;
import java.text.NumberFormat;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenBattery extends LinearLayout implements BatteryController.BatteryStateChangeCallback {
    private static final String TAG = "BlackScreenBattery";
    private ImageView mBatteryCharge;
    private BatteryController mBatteryController;
    private ProgressBar mBatteryPercent;
    private TextView mBatteryText;
    private Context mContext;

    public BlackScreenBattery(Context context) {
        super(context);
        init(context);
    }

    public BlackScreenBattery(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        init(context);
    }

    public BlackScreenBattery(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        setOrientation(0);
        setGravity(1);
        addView((LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.black_screen_battery, (ViewGroup) null), new LinearLayout.LayoutParams(-1, -2));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onAttachedToWindow()");
        this.mBatteryPercent = (ProgressBar) findViewById(R.id.battery_percent);
        this.mBatteryText = (TextView) findViewById(R.id.battery_text);
        this.mBatteryCharge = (ImageView) findViewById(R.id.battery_charge);
        setColor(this.mContext.getColor(R.color.black_screen_overlay_widget));
        this.mBatteryController = (BatteryController) Dependency.get(BatteryController.class);
        this.mBatteryController.addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDetachedFromWindow()");
        BatteryController batteryController = this.mBatteryController;
        if (batteryController != null) {
            batteryController.removeCallback(this);
        }
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onBatteryLevelChanged(final int i, boolean z, final boolean z2) {
        post(new Runnable() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenBattery$jCDSL0HLYIpn7pJa-RkVr0JZwog
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onBatteryLevelChanged$0$BlackScreenBattery(i, z2);
            }
        });
    }

    public /* synthetic */ void lambda$onBatteryLevelChanged$0$BlackScreenBattery(int i, boolean z) {
        updatePercentText(i);
        updateProgressLevel(i);
        updateChargingState(z);
    }

    private void setColor(int i) {
        Drawable drawable;
        ProgressBar progressBar = this.mBatteryPercent;
        if (progressBar != null) {
            progressBar.getProgressDrawable().setTint(i);
        }
        if (this.mBatteryCharge == null || (drawable = this.mContext.getDrawable(R.drawable.stat_charge_normal)) == null) {
            return;
        }
        drawable.setTint(i);
        drawable.setAutoMirrored(true);
        this.mBatteryCharge.setImageDrawable(drawable);
    }

    private void updatePercentText(int i) {
        if (this.mBatteryText != null) {
            if (Locale.getDefault().getLanguage().equals("ar")) {
                this.mBatteryText.setText(NumberFormat.getIntegerInstance().format(i));
            } else {
                this.mBatteryText.setText(String.valueOf(i).concat("%"));
            }
        }
    }

    private void updateProgressLevel(int i) {
        ProgressBar progressBar = this.mBatteryPercent;
        if (progressBar != null) {
            progressBar.setProgress(i);
        }
    }

    private void updateChargingState(boolean z) {
        ImageView imageView = this.mBatteryCharge;
        if (imageView != null) {
            imageView.setVisibility(z ? 0 : 8);
        }
    }
}
