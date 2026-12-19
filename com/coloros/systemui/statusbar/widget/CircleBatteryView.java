package com.coloros.systemui.statusbar.widget;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.DualToneHandler;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.BatteryControllerImpl;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.statusbar.observer.PowerSavingModeObserver;
import com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class CircleBatteryView extends LinearLayout implements BatteryController.BatteryStateChangeCallback, DarkIconDispatcher.DarkReceiver {
    private static final float ALPHA_ONE = 1.0f;
    private static final float ALPHA_ZERO = 0.0f;
    private static final int ANIMATION_DURATION = 200;
    private static final int CHARGE_TECHNOLOGY_SUPERVOOC = 2;
    private static final int CHARGE_TECHNOLOGY_SUPERVOOC2 = 20;
    private static final int CHARGE_TECHNOLOGY_VOOC = 1;
    private static final String LANGUAGE_ARABIC = "ar";
    private static final String LANGUAGE_FARSI = "fa";
    private static final int LOW_BATTERY_PERCENTAGE = 20;
    private static final int NUM_TWO = 2;
    private static final int OFFSET_OF_RESOLUTION = 1;
    private static final String TAG = "CircleBatteryView";
    private ObjectAnimator mAlphaAnimator;
    private boolean mBatterPercentShow;
    private BatteryController mBatteryController;
    private boolean mBatterySavingMode;
    private BatteryChangeListener mBatteryVisibiltyChangeListener;
    private int mBoundaryMargin;
    private ImageView mChargeIconView;
    private boolean mCharging;
    private int mCircleHeight;
    private CircleBatteryProgressView mCircleProgressView;
    private int mCircleWidth;
    private Context mContext;
    private IBatteryControllerHelper mControllerHelper;
    private DualToneHandler mDualToneHandler;
    private boolean mFromQsPanel;
    private int mHoleHeight;
    private int mHoleLeft;
    private int mHoleTop;
    private int mHoleWidth;
    private boolean mIsLeftHole;
    private boolean mIsRegister;
    private int mLastBaseScreenWidth;
    private boolean mLastCharging;
    private int mLevel;
    private Locale mLocal;
    private int mNonAdaptedSingleToneColor;
    private TextView mPercentTextView;
    private int mPhysicScreenWidth;
    private boolean mPowerLowMode;
    private PowerSavingModeObserver mPowerSavingModeObserver;
    private int mQsSingleToneColor;
    private int mTopMargin;

    public interface BatteryChangeListener {
        void onBatteryVisibilityChanged();
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onPowerSaveChanged(boolean z) {
    }

    public CircleBatteryView(Context context) {
        this(context, null);
    }

    public CircleBatteryView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CircleBatteryView(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPowerSavingModeObserver = new PowerSavingModeObserver() { // from class: com.coloros.systemui.statusbar.widget.CircleBatteryView.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                CircleBatteryView circleBatteryView = CircleBatteryView.this;
                circleBatteryView.mBatterySavingMode = CommonSettingsValueProxy.getPowerSavingModeState(circleBatteryView.getContext()) == 1;
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "onChange() mPowerSavingModeObserver mBatterySavingMode:" + CircleBatteryView.this.mBatterySavingMode);
                if (CircleBatteryView.this.mCircleProgressView != null) {
                    CircleBatteryView circleBatteryView2 = CircleBatteryView.this;
                    circleBatteryView2.updateProgressColor(circleBatteryView2.mNonAdaptedSingleToneColor);
                }
            }
        };
        this.mContext = context;
        this.mDualToneHandler = new DualToneHandler(context);
        initData();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateViewParams();
        if (this.mPercentTextView != null) {
            if (configuration.locale != this.mLocal) {
                this.mLocal = configuration.locale;
                this.mPercentTextView.setTypeface(CommonUtils.getCommonNumFont(this.mContext));
                updatePercentText();
            }
            this.mPercentTextView.setTextSize(0, getResources().getDimension(R.dimen.circle_battery_percent_size));
        }
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onBatteryLevelChanged(), level = " + i + " pluggedIn = " + z + " charging = " + z2 + " mLevel = " + this.mLevel + " mCharging = " + this.mCharging);
        this.mCharging = z2;
        this.mLevel = i;
        boolean z3 = !z2 && i <= 20;
        if (this.mPowerLowMode != z3) {
            this.mPowerLowMode = z3;
        }
        updateChargeIconColor(this.mFromQsPanel ? this.mQsSingleToneColor : this.mNonAdaptedSingleToneColor);
        updateProgressColor(this.mFromQsPanel ? this.mQsSingleToneColor : this.mNonAdaptedSingleToneColor);
        updateContentDesription();
        updateProgressLevel(i);
        updatePercentText();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        notifyBatteryLayoutChange();
    }

    public void updateCircleProgressAnimation(boolean z) {
        if (this.mCircleProgressView == null) {
            return;
        }
        ObjectAnimator objectAnimator = this.mAlphaAnimator;
        if (objectAnimator != null && objectAnimator.isRunning()) {
            this.mAlphaAnimator.cancel();
        }
        if (z) {
            this.mAlphaAnimator = ObjectAnimator.ofFloat(this.mCircleProgressView, "alpha", 0.0f, 1.0f);
            this.mAlphaAnimator.setDuration(200L);
        } else {
            this.mAlphaAnimator = ObjectAnimator.ofFloat(this.mCircleProgressView, "alpha", 1.0f, 0.0f);
            this.mAlphaAnimator.setDuration(200L);
        }
        this.mAlphaAnimator.start();
    }

    private void updatePercentText() {
        if (this.mPercentTextView == null) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updatePercentText: mBatterPercentShow = " + this.mPercentTextView.getVisibility() + " mLevel = " + this.mLevel);
        if (this.mPercentTextView.getVisibility() == 0) {
            String language = Locale.getDefault().getLanguage();
            if (language.equals(LANGUAGE_ARABIC) || language.equals(LANGUAGE_FARSI)) {
                this.mPercentTextView.setText(getContext().getString(R.string.circle_battery_percent_symbols_rtl, Integer.valueOf(this.mLevel)));
            } else {
                this.mPercentTextView.setText(getContext().getString(R.string.realme_battery_percent_symbols, Integer.valueOf(this.mLevel)));
            }
            invalidate();
        }
    }

    public void setBatteryChangeListener(BatteryChangeListener batteryChangeListener) {
        this.mBatteryVisibiltyChangeListener = batteryChangeListener;
        notifyBatteryLayoutChange();
    }

    public void removeBatterChangeListener(BatteryChangeListener batteryChangeListener) {
        if (batteryChangeListener == this.mBatteryVisibiltyChangeListener) {
            this.mBatteryVisibiltyChangeListener = null;
        }
    }

    private void updateProgressLevel(int i) {
        CircleBatteryProgressView circleBatteryProgressView = this.mCircleProgressView;
        if (circleBatteryProgressView != null) {
            circleBatteryProgressView.updateProgress(i);
        }
    }

    private void updateChargeIconColor(int i) {
        if (this.mCharging) {
            setChargeIconColorColor(i);
        } else {
            this.mChargeIconView.setImageDrawable(null);
        }
        this.mChargeIconView.setVisibility(this.mCharging ? 0 : 8);
        this.mLastCharging = this.mCharging;
    }

    private void setChargeIconColorColor(int i) {
        Drawable drawable = this.mContext.getDrawable(R.drawable.stat_charge_normal);
        if (drawable != null) {
            drawable.setTint(i);
            drawable.setAutoMirrored(true);
            this.mChargeIconView.setImageDrawable(drawable);
        }
    }

    private boolean isSuperVooc2(int i) {
        return Util.isSupportSupervooc2() && this.mCharging && i == 20;
    }

    private boolean isSuperVooc1(boolean z, int i) {
        if (Util.isSupportSupervooc2()) {
            if (!this.mCharging || i != 2) {
                return false;
            }
        } else if (!Util.isSupportSupervooc() || !this.mCharging || !z) {
            return false;
        }
        return true;
    }

    private boolean isVooc(boolean z, int i) {
        if (Util.isSupportSupervooc2()) {
            if (!this.mCharging || i != 1) {
                return false;
            }
        } else if (!this.mCharging || !z) {
            return false;
        }
        return true;
    }

    private void notifyBatteryLayoutChange() {
        BatteryChangeListener batteryChangeListener = this.mBatteryVisibiltyChangeListener;
        if (batteryChangeListener != null) {
            batteryChangeListener.onBatteryVisibilityChanged();
        }
    }

    private void initData() {
        this.mPhysicScreenWidth = ((ScreenSizeHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class)).getStableDisplayWidthSize();
        this.mHoleWidth = StatusBarUtils.getScreenHoleWidth();
        this.mHoleTop = StatusBarUtils.getScreenHoleTop();
        this.mHoleLeft = StatusBarUtils.getScreenHoleLeft();
        this.mHoleHeight = StatusBarUtils.getScreenHoleHeight();
        this.mIsLeftHole = this.mHoleLeft < this.mContext.getResources().getDisplayMetrics().widthPixels / 2;
    }

    private void updateParamsData() {
        int baseDisplayWidthSize = ((ScreenSizeHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class)).getBaseDisplayWidthSize();
        if (this.mLastBaseScreenWidth == baseDisplayWidthSize) {
            return;
        }
        this.mLastBaseScreenWidth = baseDisplayWidthSize;
        this.mTopMargin = (((this.mHoleTop * baseDisplayWidthSize) / this.mPhysicScreenWidth) - getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width)) - getResources().getDimensionPixelSize(R.dimen.circle_power_progress_space_width);
        this.mBoundaryMargin = (((this.mHoleLeft * baseDisplayWidthSize) / this.mPhysicScreenWidth) - getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width)) - getResources().getDimensionPixelSize(R.dimen.circle_power_progress_space_width);
        this.mCircleWidth = ((this.mHoleWidth * baseDisplayWidthSize) / this.mPhysicScreenWidth) + ((getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width) + getResources().getDimensionPixelSize(R.dimen.circle_power_progress_space_width)) * 2);
        this.mCircleHeight = ((this.mHoleHeight * baseDisplayWidthSize) / this.mPhysicScreenWidth) + ((getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width) + getResources().getDimensionPixelSize(R.dimen.circle_power_progress_space_width)) * 2);
        if (this.mLastBaseScreenWidth < this.mPhysicScreenWidth) {
            this.mTopMargin++;
            this.mBoundaryMargin++;
            this.mCircleWidth++;
            this.mCircleHeight++;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateParamsData: mTopMargin = " + this.mTopMargin + " baseScreenWidth = " + baseDisplayWidthSize + " mBoundaryMargin = " + this.mBoundaryMargin + " mCircleWidth = " + this.mCircleWidth);
    }

    public void updateViewParams() {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) getLayoutParams();
        if (layoutParams == null) {
            return;
        }
        updateParamsData();
        this.mCircleProgressView = (CircleBatteryProgressView) findViewById(R.id.circle_baterry_progress);
        ViewGroup.LayoutParams layoutParams2 = this.mCircleProgressView.getLayoutParams();
        layoutParams.topMargin = this.mTopMargin;
        if (this.mIsLeftHole) {
            layoutParams.rightMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.circle_power_view_margin);
            layoutParams.leftMargin = this.mBoundaryMargin;
        } else {
            layoutParams.leftMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.circle_power_view_margin);
            layoutParams.rightMargin = this.mBoundaryMargin;
        }
        layoutParams2.width = this.mCircleWidth;
        layoutParams2.height = this.mCircleHeight;
        this.mCircleProgressView.invalidate();
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProgressColor(int i) {
        if (this.mCircleProgressView == null) {
            return;
        }
        if (this.mBatterySavingMode) {
            i = this.mContext.getColor(R.color.battery_progress_bar_color_save_mode);
        } else if (this.mPowerLowMode) {
            i = this.mContext.getColor(R.color.battery_progress_bar_color_low_mode);
        }
        this.mCircleProgressView.updateProgressColor(i);
    }

    public boolean isLeftHole() {
        return this.mIsLeftHole;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.circle_power_margin_percent_view);
        layoutParams.gravity = 16;
        this.mChargeIconView = new ImageView(this.mContext);
        this.mPercentTextView = new TextView(this.mContext);
        if (this.mIsLeftHole) {
            addView(this.mChargeIconView, layoutParams);
            addView(this.mPercentTextView, layoutParams);
        } else {
            addView(this.mPercentTextView, 0, layoutParams);
            addView(this.mChargeIconView, 1, layoutParams);
        }
        this.mPercentTextView.setTextSize(0, getResources().getDimension(R.dimen.circle_battery_percent_size));
        this.mPercentTextView.setTextColor(getResources().getColor(R.color.status_bar_clock_color));
        this.mPercentTextView.setTypeface(CommonUtils.getCommonNumFont(this.mContext));
        this.mChargeIconView.setImageResource(R.drawable.stat_charge_normal);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateViewParams();
        registerListener();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        unRegisterListener();
    }

    public void unRegisterListener() {
        if (this.mIsRegister) {
            this.mBatteryController.removeCallback(this);
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
            AbstractObserver.unregister(getContext().getApplicationContext(), this.mPowerSavingModeObserver);
            this.mIsRegister = false;
        }
    }

    public void registerListener() {
        if (this.mIsRegister) {
            return;
        }
        this.mBatteryController = (BatteryController) Dependency.get(BatteryController.class);
        this.mBatteryController.addCallback(this);
        BatteryController batteryController = this.mBatteryController;
        if (batteryController instanceof BatteryControllerImpl) {
            this.mControllerHelper = ((BatteryControllerImpl) batteryController).mControllerHelper;
        }
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
        this.mPowerSavingModeObserver.register(getContext(), true);
        this.mIsRegister = true;
    }

    public void setCircleBatteryPercentVisible(int i) {
        this.mBatterPercentShow = i == 0;
        TextView textView = this.mPercentTextView;
        if (textView != null) {
            textView.setVisibility(i);
            updatePercentText();
        }
    }

    public boolean isCharging() {
        return this.mCharging;
    }

    public void setCircleBatterChargeVisible(int i) {
        ImageView imageView = this.mChargeIconView;
        if (imageView == null || !this.mCharging) {
            return;
        }
        imageView.setVisibility(i);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        if (this.mChargeIconView == null || this.mPercentTextView == null) {
            return;
        }
        if (!DarkIconDispatcher.isInArea(rect, this)) {
            f = 0.0f;
        }
        this.mNonAdaptedSingleToneColor = this.mDualToneHandler.getSingleColor(f);
        this.mPercentTextView.setTextColor(this.mNonAdaptedSingleToneColor);
        updateChargeIconColor(this.mNonAdaptedSingleToneColor);
        updateProgressColor(this.mNonAdaptedSingleToneColor);
    }

    private void updateContentDesription() {
        String string;
        String string2 = this.mContext.getString(R.string.accessibility_battery);
        String string3 = this.mContext.getString(R.string.accessibility_type_statubar);
        if (this.mBatterySavingMode) {
            string2 = string2 + this.mContext.getString(R.string.accessibility_battery_save_mode);
        }
        if (this.mCharging) {
            string = this.mContext.getString(R.string.accessibility_battery_charging) + ", " + this.mContext.getString(R.string.accessibility_battery_remain, Integer.valueOf(this.mLevel));
        } else {
            string = this.mContext.getString(R.string.accessibility_battery_remain, Integer.valueOf(this.mLevel));
        }
        com.coloros.systemui.common.util.StatusBarUtils.setContentDescription(this, string2, string3, string);
    }

    public void changeDisplayColor(Rect rect, float f, int i, boolean z) {
        if (!DarkIconDispatcher.isInArea(rect, this)) {
            f = 0.0f;
        }
        this.mQsSingleToneColor = this.mDualToneHandler.getSingleColor(f);
        this.mFromQsPanel = z;
        int i2 = this.mNonAdaptedSingleToneColor;
        int i3 = this.mQsSingleToneColor;
        if (i2 != i3) {
            this.mPercentTextView.setTextColor(i3);
            updateChargeIconColor(this.mQsSingleToneColor);
            updateProgressColor(this.mQsSingleToneColor);
            updateProgressBgColor(this.mQsSingleToneColor);
        }
    }

    private void updateProgressBgColor(int i) {
        CircleBatteryProgressView circleBatteryProgressView = this.mCircleProgressView;
        if (circleBatteryProgressView != null) {
            circleBatteryProgressView.updateProgressBgColor(i);
        }
    }

    public void resetDisplayColor() {
        this.mFromQsPanel = false;
        this.mPercentTextView.setTextColor(this.mNonAdaptedSingleToneColor);
        updateChargeIconColor(this.mNonAdaptedSingleToneColor);
        updateProgressColor(this.mNonAdaptedSingleToneColor);
        updateProgressBgColor(this.mNonAdaptedSingleToneColor);
    }

    public void setQsListening(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setQsListening : listening = " + z + " mBatterPercentShow =  " + this.mBatterPercentShow);
        if (this.mBatterPercentShow && this.mPercentTextView.getVisibility() == 0) {
            this.mPercentTextView.setAlpha(z ? 0.0f : 1.0f);
        }
    }
}
