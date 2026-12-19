package com.realme.systemui.statusbar.widget;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import com.android.systemui.FontSizeUtils;
import com.android.systemui.R;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.statusbar.widget.OppoBatteryMeterView;
import com.coloros.systemui.statusbar.widget.RealmeChargeView;

/* JADX INFO: loaded from: classes.dex */
public class RealmeBatteryMeterView extends OppoBatteryMeterView {
    protected RealmeCircleProgressView mCirgleBatteryView;
    protected boolean mIsCircleBatteryShow;
    RealmeBatteryStyleObserver mRealmeBatteryStyleObserver;

    public RealmeBatteryMeterView(Context context) {
        this(context, null);
    }

    public RealmeBatteryMeterView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public RealmeBatteryMeterView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIsCircleBatteryShow = false;
        this.mRealmeBatteryStyleObserver = new RealmeBatteryStyleObserver() { // from class: com.realme.systemui.statusbar.widget.RealmeBatteryMeterView.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onRegister(Context context2) {
                super.onRegister(context2);
                onChange(true);
            }

            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                RealmeBatteryMeterView realmeBatteryMeterView = RealmeBatteryMeterView.this;
                realmeBatteryMeterView.mIsCircleBatteryShow = Settings.System.getIntForUser(realmeBatteryMeterView.mContext.getContentResolver(), RealmeBatteryStyleObserver.KEY_DISPLAY_RING_POWER, 0, ActivityManager.getCurrentUser()) == 1;
                if (!RealmeBatteryMeterView.this.mIsCircleBatteryShow) {
                    RealmeBatteryMeterView.this.mProgressBar.setVisibility(0);
                    RealmeBatteryMeterView.this.mCirgleBatteryView.setVisibility(8);
                    RealmeBatteryMeterView.this.mProgressBar.setProgress(RealmeBatteryMeterView.this.mLevel);
                } else {
                    RealmeBatteryMeterView.this.mCirgleBatteryView.setVisibility(0);
                    RealmeBatteryMeterView.this.mProgressBar.setVisibility(8);
                    RealmeBatteryMeterView.this.mCirgleBatteryView.updateProgress(RealmeBatteryMeterView.this.mLevel);
                }
                RealmeBatteryMeterView.this.requestLayout();
                RealmeBatteryMeterView realmeBatteryMeterView2 = RealmeBatteryMeterView.this;
                realmeBatteryMeterView2.updateRealmeShowPercent(realmeBatteryMeterView2.getShowPercentType());
            }
        };
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mRealmeBatteryStyleObserver.register(getContext().getApplicationContext(), false);
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void initViews(Context context) {
        this.mBatteryChargeReverse = new ImageView(context);
        addView(this.mBatteryChargeReverse, new LinearLayout.LayoutParams(-2, -1));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, getResources().getDimensionPixelSize(R.dimen.battery_background_height));
        layoutParams.gravity = 17;
        addView(loadExtraBatteryView(), layoutParams);
        loadInnerLayout();
        this.mBatteryCharge = new ImageView(context);
        addView(this.mBatteryCharge, new LinearLayout.LayoutParams(-2, -1));
        this.mCirgleBatteryView = (RealmeCircleProgressView) findViewById(R.id.circle_baterry_view);
        this.mBatteryRealmeCharge = new RealmeChargeView(context);
        addView(this.mBatteryRealmeCharge, new LinearLayout.LayoutParams(-2, -1));
        this.mBatteryRealmeCharge.setVisibility(8);
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected FrameLayout loadInnerLayout() {
        return (FrameLayout) LayoutInflater.from(getContext()).inflate(R.layout.status_bar_battery_layout, this).findViewById(R.id.battery_content);
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void scaleBatteryMeterViews() {
        Resources resources = getContext().getResources();
        TypedValue typedValue = new TypedValue();
        resources.getValue(R.dimen.status_bar_icon_scale_factor, typedValue, true);
        float f = typedValue.getFloat();
        View viewFindViewById = findViewById(R.id.battery_content);
        viewFindViewById.setScaleX(f);
        viewFindViewById.setScaleY(f);
        FontSizeUtils.updateFontSize(this.mBatteryPercentView, R.dimen.battery_percent_text_size);
        FontSizeUtils.updateFontSize(this.mBatteryPercentOutView, R.dimen.battery_percent_text_out_size);
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView, com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        super.onDarkChanged(rect, f, i);
        RealmeCircleProgressView realmeCircleProgressView = this.mCirgleBatteryView;
        if (realmeCircleProgressView != null) {
            realmeCircleProgressView.onDarkChanged(rect, f, i);
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void updateProgressColor(Drawable drawable) {
        super.updateProgressColor(drawable);
        if (this.mBatterySavingMode) {
            this.mCirgleBatteryView.updateProgressColor(this.mContext.getColor(R.color.battery_progress_bar_color_save_mode));
            return;
        }
        if (isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology) || isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology) || isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            updateProgressColorOnTechnologyCharging(this.mChargerTechnology);
        } else if (this.mPowerLowMode) {
            updateProgressColorOnLowPower();
        } else {
            updateProgressColorOnDarkChanged(this.mNonAdaptedSingleToneColor);
        }
    }

    protected void updateProgressColorOnLowPower() {
        if (this.mThemeMode > 0 || this.mBatterySavingMode) {
            return;
        }
        this.mCirgleBatteryView.updateProgressColor(this.mContext.getColor(R.color.battery_progress_bar_color_low_mode));
    }

    protected void updateProgressColorOnTechnologyCharging(int i) {
        if (this.mThemeMode > 0 || this.mBatterySavingMode) {
            return;
        }
        if (isSuperVooc2(this.mWirelessCharging, i)) {
            this.mCirgleBatteryView.updateProgressColor(this.mContext.getColor(R.color.battery_progress_bar_color_svooc2));
            return;
        }
        if (isSuperVooc1(this.mWirelessCharging, i)) {
            this.mCirgleBatteryView.updateProgressColor(this.mContext.getColor(R.color.battery_progress_bar_color_svooc1));
        } else if (isVooc(this.mWirelessCharging, i)) {
            this.mCirgleBatteryView.updateProgressColor(this.mContext.getColor(R.color.battery_progress_bar_color_vooc));
        } else {
            updateProgressColorOnDarkChanged(this.mNonAdaptedSingleToneColor);
        }
    }

    protected void updateProgressColorOnDarkChanged(int i) {
        if (this.mThemeMode > 0 || this.mBatterySavingMode || this.mPowerLowMode || isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology) || isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology) || isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            return;
        }
        this.mCirgleBatteryView.updateProgressColor(i);
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void updateProgressLevel(ProgressBar progressBar, int i) {
        super.updateProgressLevel(progressBar, i);
        this.mCirgleBatteryView.updateProgress(i);
        updateRealmeShowPercent(getShowPercentType());
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void updateProgressColorOnAlphaChanged(Drawable drawable, int i) {
        super.updateProgressColorOnAlphaChanged(drawable, i);
        if (this.mThemeMode > 0 || this.mPowerLowMode || i != 1) {
            return;
        }
        this.mCirgleBatteryView.setAlpha(38.0f);
        this.mCirgleBatteryView.invalidate();
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void updateRealmeShowPercent(int i) {
        super.updateRealmeShowPercent(i);
        if (this.mIsCircleBatteryShow) {
            FontSizeUtils.updateFontSize(this.mBatteryPercentView, this.mLevel == 100 ? R.dimen.circle_battery_percent_text_size_small : R.dimen.circle_battery_percent_text_size_large);
        } else {
            FontSizeUtils.updateFontSize(this.mBatteryPercentView, R.dimen.battery_percent_text_size);
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected void changeLayerDrawableInset(int i) {
        Drawable drawable;
        if (this.mProgressBar == null) {
            return;
        }
        if (this.mThemeMode > 0) {
            drawable = this.mContext.getDrawable(R.drawable.status_bar_battery_progress_rainbow_with_padding);
        } else {
            drawable = this.mContext.getDrawable(R.drawable.status_bar_battery_progress_with_padding);
        }
        if (drawable != null) {
            this.mProgressBar.setProgressDrawable(drawable);
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoBatteryMeterView
    protected int getShowPercentType() {
        int intForUser = Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 1, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "OppoBatteryMeterView", "settingsDisplayPowerPercent = " + intForUser);
        if (!this.mCharging || intForUser == 0) {
            return intForUser;
        }
        return 2;
    }
}
