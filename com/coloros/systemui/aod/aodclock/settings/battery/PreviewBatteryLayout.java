package com.coloros.systemui.aod.aodclock.settings.battery;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryStatus;
import com.coloros.systemui.aod.aodclock.off.battery.BatteryView;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewBatteryLayout extends LinearLayout {
    private static final String TAG = "BatteryLayout";
    private static final String WIRELESS_REVERSE_CHG_TYPE = "wireless_reverse_chg_type";
    private ContentObserver mAodClockModeObserver;
    private final BroadcastReceiver mBatteryChangedReceiver;
    private ImageView mBatteryChargeView;
    private TextView mBatteryLevelView;
    private BatteryStatus mBatteryStatus;
    private BatteryView mBatteryView;
    private Context mColorOSContext;
    private Locale mLocale;
    private boolean mShouldShowChargingIcon;
    private int mTextColor;

    public PreviewBatteryLayout(Context context) {
        this(context, null);
    }

    public PreviewBatteryLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewBatteryLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mBatteryChangedReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.settings.battery.PreviewBatteryLayout.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                int intExtra = intent.getIntExtra("plugged", 1);
                PreviewBatteryLayout.this.updateBatteryStatus(intExtra, intent.getIntExtra("status", -1), intent.getIntExtra("level", -1), intExtra == 4, intent.getIntExtra(PreviewBatteryLayout.WIRELESS_REVERSE_CHG_TYPE, 0) == 1);
            }
        };
        this.mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.settings.battery.PreviewBatteryLayout.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                PreviewBatteryLayout.this.updateTextColor();
            }
        };
        this.mColorOSContext = context;
        setOrientation(0);
        setPreviewVisiable();
    }

    public void setPreviewVisiable() {
        if (isNeedShowPreviewBattery()) {
            setVisibility(0);
            updateTextColor();
        } else {
            setVisibility(8);
        }
    }

    private boolean isNeedShowPreviewBattery() {
        return MultiUserContentHelper.getSecureIntValue(this.mColorOSContext, AodConstants.AOD_ENABLE_CLOCK_ONLY, 0) == 0;
    }

    private void init() {
        this.mLocale = Locale.getDefault();
        this.mBatteryStatus = new BatteryStatus(this.mColorOSContext);
        this.mBatteryView = new BatteryView(getContext());
        this.mBatteryLevelView = new TextView(getContext());
        this.mBatteryStatus.updateInfo();
        updateTextColor();
        addBatteryView();
        if (this.mShouldShowChargingIcon) {
            addBatteryChargeView();
        }
        addBatteryLevelView();
        updateBatteryLevel(this.mBatteryStatus);
    }

    private void addBatteryView() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 16;
        this.mBatteryView.setLayoutParams(layoutParams);
        addView(this.mBatteryView);
    }

    private void addBatteryChargeView() {
        if (this.mBatteryChargeView == null) {
            this.mBatteryChargeView = new ImageView(getContext());
        }
        if (this.mBatteryChargeView.getParent() != null) {
            return;
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginStart(getResources().getDimensionPixelSize(R.dimen.aod_battery_icon_left_margin));
        layoutParams.gravity = 16;
        this.mBatteryChargeView.setLayoutParams(layoutParams);
        this.mBatteryChargeView.setImageDrawable(getChargeIcon());
        addView(this.mBatteryChargeView, getChildCount() == 0 ? 0 : 1);
    }

    private void addBatteryLevelView() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        if (this.mShouldShowChargingIcon) {
            layoutParams.setMarginStart(getResources().getDimensionPixelSize(R.dimen.aod_battery_view_left_margin));
        } else {
            layoutParams.setMarginStart(getResources().getDimensionPixelSize(R.dimen.aod_battery_icon_left_margin));
        }
        this.mBatteryLevelView.setGravity(16);
        layoutParams.gravity = 16;
        this.mBatteryLevelView.setLayoutParams(layoutParams);
        addView(this.mBatteryLevelView);
    }

    private void registerBatteryBroadcast() {
        this.mColorOSContext.registerReceiver(this.mBatteryChangedReceiver, new IntentFilter("android.intent.action.BATTERY_CHANGED"), "oppo.permission.OPPO_COMPONENT_SAFE", null);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "registerAodBroadcast: with oppo safe permissions");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTextColor() {
        this.mTextColor = AodClockHelper.getInstance().getTextColor(this.mColorOSContext);
        BatteryView batteryView = this.mBatteryView;
        if (batteryView != null) {
            batteryView.setBatteryColor(this.mTextColor);
        }
        TextView textView = this.mBatteryLevelView;
        if (textView != null) {
            textView.setTextColor(this.mTextColor);
        }
        ImageView imageView = this.mBatteryChargeView;
        if (imageView != null) {
            imageView.setImageDrawable(getChargeIcon());
        }
    }

    private void updateBatteryLevel(BatteryStatus batteryStatus) {
        BatteryView batteryView;
        if (batteryStatus == null || (batteryView = this.mBatteryView) == null) {
            return;
        }
        batteryView.setBatteryLevel(batteryStatus.getLevel());
        this.mShouldShowChargingIcon = batteryStatus.shouldShowChargingIcon();
        if (!this.mShouldShowChargingIcon && this.mBatteryChargeView != null) {
            removeView(this.mBatteryLevelView);
            addBatteryLevelView();
        }
        updateBatteryChargeView(batteryStatus);
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols(this.mLocale);
        if (CommonUtils.isMyMMLanguage()) {
            this.mBatteryLevelView.setHeight(getResources().getDimensionPixelSize(R.dimen.aod_battery_text_for_rm_mm));
        }
        this.mBatteryLevelView.setTextSize(1, 12.0f);
        this.mBatteryLevelView.setTextColor(this.mTextColor);
        this.mBatteryLevelView.setText(String.format(this.mLocale, "%d%c", Integer.valueOf(batteryStatus.getLevel()), Character.valueOf(decimalFormatSymbols.getPercent())));
        this.mBatteryLevelView.setTypeface(CommonUtils.getCommonColorFont(this.mColorOSContext));
        this.mBatteryLevelView.setIncludeFontPadding(false);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateBatteryLevel: batteryStatus is " + batteryStatus.toString());
    }

    private void updateBatteryChargeView(BatteryStatus batteryStatus) {
        this.mShouldShowChargingIcon = batteryStatus.shouldShowChargingIcon();
        if (this.mShouldShowChargingIcon) {
            addBatteryChargeView();
        } else {
            removeView(this.mBatteryChargeView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatteryStatus(int i, int i2, int i3, boolean z, boolean z2) {
        BatteryStatus batteryStatus = new BatteryStatus(this.mColorOSContext);
        batteryStatus.setIsCharging(i != 0);
        batteryStatus.setIsFull(i2 == 5);
        batteryStatus.setLevel(i3);
        batteryStatus.setPluggedWireless(z);
        batteryStatus.setReverseChargeType(z2);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateBatteryStatus: batteryStatus is " + batteryStatus.toString());
        if (batteryStatus.equals(this.mBatteryStatus)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "battery status not change , so return");
        } else {
            this.mBatteryStatus = batteryStatus;
            updateBatteryLevel(this.mBatteryStatus);
        }
    }

    public void clear() {
        this.mBatteryView = null;
        this.mBatteryChargeView = null;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mColorOSContext.unregisterReceiver(this.mBatteryChangedReceiver);
        MultiUserContentHelper.unregister(this.mColorOSContext, this.mAodClockModeObserver);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        init();
        registerBatteryBroadcast();
        MultiUserContentHelper.registerAsSecure(this.mColorOSContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, true, this.mAodClockModeObserver);
    }

    private Drawable getChargeIcon() {
        if (this.mBatteryStatus.isPluggedWireless()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_plugged_wireless_icon), this.mTextColor);
        }
        if (this.mBatteryStatus.isCharging()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_clock_charging_icon), this.mTextColor);
        }
        if (this.mBatteryStatus.isReverseChargeType()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_reverse_charge_icon), this.mTextColor);
        }
        return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_clock_charging_icon), this.mTextColor);
    }
}
