package com.coloros.systemui.statusbar.widget;

import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.android.systemui.Dependency;
import com.android.systemui.DualToneHandler;
import com.android.systemui.FontSizeUtils;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.BatteryControllerImpl;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.SysuiLifecycle;
import com.android.systemui.util.Utils;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.observer.BatteryEstimatesLastUpdateTimeObserver;
import com.coloros.systemui.statusbar.observer.PowerPercentObserver;
import com.coloros.systemui.statusbar.observer.PowerSavingModeObserver;
import com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.text.NumberFormat;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class OppoBatteryMeterView extends LinearLayout implements BatteryController.BatteryStateChangeCallback, TunerService.Tunable, DarkIconDispatcher.DarkReceiver, ConfigurationController.ConfigurationListener, ColorConfigurationHelper.OnConfigChangeListener {
    protected static final int BATTERY_NORMAL_ALPHA = 38;
    protected static final int BATTER_REMAIN_ALPHA_FULL = 255;
    protected static final int CHARGE_TECHNOLOGY_SUPERVOOC = 2;
    protected static final int CHARGE_TECHNOLOGY_SUPERVOOC2 = 20;
    protected static final int CHARGE_TECHNOLOGY_VOOC = 1;
    public static final int LEVEL_MAX = 100;
    public static final int LEVEL_MIN = 0;
    protected static final int LOW_BATTERY_PERCENTAGE = 20;
    public static final int MODE_DEFAULT = 0;
    public static final int MODE_ESTIMATE = 3;
    public static final int MODE_OFF = 2;
    public static final int MODE_ON = 1;
    protected static final String TAG = "OppoBatteryMeterView";
    protected static final int THEME_MODE_NORMAL = 0;
    protected static final int TRANSITION_DURATION = 200;
    protected static final int TYPE_NOT_SHOW_BATTERY_PERCENT = 0;
    protected static final int TYPE_SHOW_BATTERY_PERCENT_IN = 1;
    protected static final int TYPE_SHOW_BATTERY_PERCENT_OUT = 2;
    protected static final float VALUE_HALF = 0.5f;
    protected ImageView mBatteryCharge;
    protected ImageView mBatteryChargeReverse;
    protected FrameLayout mBatteryContent;
    protected BatteryController mBatteryController;
    private final BatteryEstimatesLastUpdateTimeObserver mBatteryEstimatesLastUpdateTimeObserver;
    protected TextView mBatteryPercentOutView;
    protected TextView mBatteryPercentView;
    protected RealmeChargeView mBatteryRealmeCharge;
    protected boolean mBatterySavingMode;
    protected int mChargerTechnology;
    protected boolean mCharging;
    protected IBatteryControllerHelper mControllerHelper;
    protected float mDarkIntensity;
    private Typeface mDefaultFont;
    protected DualToneHandler mDualToneHandler;
    protected boolean mIgnoreTunerUpdates;
    protected boolean mIsSubscribedForTunerUpdates;
    protected int mLayoutLeft;
    protected int mLevel;
    private final IMultiUserListener mMultiUserListener;
    protected int mNonAdaptedSingleToneColor;
    protected boolean mPowerLowMode;
    private final PowerPercentObserver mPowerPercentObserver;
    private final PowerSavingModeObserver mPowerSavingModeObserver;
    protected ProgressBar mProgressBar;
    protected boolean mShowDark;
    protected int mShowPercentMode;
    protected int mTextColor;
    protected int mThemeMode;
    protected Rect mTmpRect;
    private Consumer<Boolean> mUpdate;
    protected boolean mUseWallpaperTextColors;
    protected boolean mWirelessCharging;
    protected boolean mWirelessChargingReverse;

    @Retention(RetentionPolicy.SOURCE)
    public @interface BatteryPercentMode {
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public /* synthetic */ void lambda$new$0$OppoBatteryMeterView(Boolean bool) {
        final int showPercentType = getShowPercentType();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mUpdate ，showPercent = " + showPercentType);
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeShowPercent(showPercentType);
        } else {
            updateShowPercent(showPercentType);
        }
        if (this.mProgressBar != null) {
            post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.OppoBatteryMeterView.1
                @Override // java.lang.Runnable
                public void run() {
                    OppoBatteryMeterView.this.changeLayerDrawableInset(showPercentType);
                    OppoBatteryMeterView oppoBatteryMeterView = OppoBatteryMeterView.this;
                    oppoBatteryMeterView.updateProgressColor(oppoBatteryMeterView.mProgressBar.getProgressDrawable());
                    OppoBatteryMeterView oppoBatteryMeterView2 = OppoBatteryMeterView.this;
                    oppoBatteryMeterView2.updateProgressColorOnAlphaChanged(oppoBatteryMeterView2.mProgressBar.getProgressDrawable(), showPercentType);
                }
            });
        }
    }

    public OppoBatteryMeterView(Context context) {
        this(context, null, 0);
    }

    public OppoBatteryMeterView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OppoBatteryMeterView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mShowPercentMode = 0;
        this.mTmpRect = new Rect();
        this.mLayoutLeft = -1;
        this.mUpdate = new Consumer() { // from class: com.coloros.systemui.statusbar.widget.-$$Lambda$OppoBatteryMeterView$qNzCk1RLvYCFpKKVT4i099dcp04
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$0$OppoBatteryMeterView((Boolean) obj);
            }
        };
        this.mPowerPercentObserver = new PowerPercentObserver() { // from class: com.coloros.systemui.statusbar.widget.OppoBatteryMeterView.2
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                OppoBatteryMeterView.this.mUpdate.accept(Boolean.valueOf(z));
            }
        };
        this.mBatteryEstimatesLastUpdateTimeObserver = new BatteryEstimatesLastUpdateTimeObserver() { // from class: com.coloros.systemui.statusbar.widget.OppoBatteryMeterView.3
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                OppoBatteryMeterView.this.mUpdate.accept(Boolean.valueOf(z));
            }
        };
        this.mPowerSavingModeObserver = new PowerSavingModeObserver() { // from class: com.coloros.systemui.statusbar.widget.OppoBatteryMeterView.4
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                OppoBatteryMeterView oppoBatteryMeterView = OppoBatteryMeterView.this;
                oppoBatteryMeterView.mBatterySavingMode = CommonSettingsValueProxy.getPowerSavingModeState(oppoBatteryMeterView.getContext()) == 1;
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "onChange() mPowerSavingModeObserver mBatterySavingMode:" + OppoBatteryMeterView.this.mBatterySavingMode);
                if (OppoBatteryMeterView.this.mProgressBar != null) {
                    OppoBatteryMeterView oppoBatteryMeterView2 = OppoBatteryMeterView.this;
                    oppoBatteryMeterView2.updateProgressColor(oppoBatteryMeterView2.mProgressBar.getProgressDrawable());
                }
            }
        };
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.statusbar.widget.OppoBatteryMeterView.5
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i2) {
                OppoBatteryMeterView oppoBatteryMeterView = OppoBatteryMeterView.this;
                oppoBatteryMeterView.mThemeMode = oppoBatteryMeterView.getResources().getInteger(R.integer.stat_battery_theme_mode);
                int showPercentType = OppoBatteryMeterView.this.getShowPercentType();
                if (OppoBatteryMeterView.this.mProgressBar != null) {
                    OppoBatteryMeterView.this.changeLayerDrawableInset(showPercentType);
                    OppoBatteryMeterView oppoBatteryMeterView2 = OppoBatteryMeterView.this;
                    oppoBatteryMeterView2.updateProgressColor(oppoBatteryMeterView2.mProgressBar.getProgressDrawable());
                    OppoBatteryMeterView oppoBatteryMeterView3 = OppoBatteryMeterView.this;
                    oppoBatteryMeterView3.updateProgressColorOnAlphaChanged(oppoBatteryMeterView3.mProgressBar.getProgressDrawable(), showPercentType);
                }
            }
        };
        setOrientation(0);
        setGravity(8388627);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.OppoBatteryMeterView, i, 0);
        this.mShowDark = typedArrayObtainStyledAttributes.getBoolean(0, true);
        typedArrayObtainStyledAttributes.recycle();
        this.mThemeMode = getResources().getInteger(R.integer.stat_battery_theme_mode);
        this.mBatterySavingMode = CommonSettingsValueProxy.getPowerSavingModeState(getContext()) == 1;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mThemeMode = " + this.mThemeMode + ", mBatterySavingMode = " + this.mBatterySavingMode);
        addOnAttachStateChangeListener(new Utils.DisableStateTracker(0, 2));
        setupLayoutTransition();
        initViews(context);
        this.mDualToneHandler = new DualToneHandler(context);
        onDarkChanged(new Rect(), 0.0f, -1);
        setClipChildren(false);
        setClipToPadding(false);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).observe(SysuiLifecycle.viewAttachLifecycle(this), this);
        this.mDefaultFont = CommonUtils.getCommonNumFont(this.mContext);
    }

    protected void initViews(Context context) {
        this.mBatteryChargeReverse = new ImageView(context);
        addView(this.mBatteryChargeReverse, new LinearLayout.LayoutParams(-2, -1));
        if (RealmeFeatureOption.isRealme()) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, getResources().getDimensionPixelSize(R.dimen.battery_background_height));
            layoutParams.gravity = 17;
            addView(loadExtraBatteryView(), layoutParams);
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(getResources().getDimensionPixelSize(R.dimen.battery_background_width), getResources().getDimensionPixelSize(R.dimen.battery_background_height));
        layoutParams2.setMarginStart(getResources().getDimensionPixelOffset(R.dimen.battery_margin_start));
        addView(loadInnerLayout(), layoutParams2);
        this.mBatteryCharge = new ImageView(context);
        addView(this.mBatteryCharge, new LinearLayout.LayoutParams(-2, -1));
        if (RealmeFeatureOption.isRealme()) {
            this.mBatteryRealmeCharge = new RealmeChargeView(context);
            addView(this.mBatteryRealmeCharge, new LinearLayout.LayoutParams(-2, -1));
            this.mBatteryRealmeCharge.setVisibility(8);
        }
    }

    protected void scaleBatteryMeterViews() {
        Resources resources = getContext().getResources();
        TypedValue typedValue = new TypedValue();
        resources.getValue(R.dimen.status_bar_icon_scale_factor, typedValue, true);
        float f = typedValue.getFloat();
        int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.battery_background_height);
        int dimensionPixelSize2 = resources.getDimensionPixelSize(R.dimen.battery_background_width);
        int dimensionPixelSize3 = resources.getDimensionPixelSize(R.dimen.battery_margin_start);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams((int) (dimensionPixelSize2 * f), (int) (dimensionPixelSize * f));
        layoutParams.setMarginStart((int) (dimensionPixelSize3 * f));
        View viewFindViewById = findViewById(R.id.battery_content);
        if (viewFindViewById != null) {
            viewFindViewById.setLayoutParams(layoutParams);
        }
        FontSizeUtils.updateFontSize(this.mBatteryPercentView, R.dimen.battery_percent_text_size);
        TextView textView = this.mBatteryPercentOutView;
        if (textView != null) {
            FontSizeUtils.updateFontSize(textView, R.dimen.battery_percent_text_out_size);
        }
    }

    private void setupLayoutTransition() {
        LayoutTransition layoutTransition = new LayoutTransition();
        layoutTransition.setDuration(200L);
        layoutTransition.setAnimator(2, ObjectAnimator.ofFloat((Object) null, "alpha", 0.0f, 1.0f));
        layoutTransition.setInterpolator(2, Interpolators.ALPHA_IN);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat((Object) null, "alpha", 1.0f, 0.0f);
        layoutTransition.setInterpolator(3, Interpolators.ALPHA_OUT);
        layoutTransition.setAnimator(3, objectAnimatorOfFloat);
        setLayoutTransition(layoutTransition);
    }

    public void setForceShowPercent(boolean z) {
        setPercentShowMode(z ? 1 : 0);
    }

    public void setIgnoreTunerUpdates(boolean z) {
        this.mIgnoreTunerUpdates = z;
        updateTunerSubscription();
    }

    private void updateTunerSubscription() {
        if (this.mIgnoreTunerUpdates) {
            unsubscribeFromTunerUpdates();
        } else {
            subscribeForTunerUpdates();
        }
    }

    private void subscribeForTunerUpdates() {
        if (this.mIsSubscribedForTunerUpdates || this.mIgnoreTunerUpdates) {
            return;
        }
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, StatusBarIconController.ICON_BLACKLIST);
        this.mIsSubscribedForTunerUpdates = true;
    }

    private void unsubscribeFromTunerUpdates() {
        if (this.mIsSubscribedForTunerUpdates) {
            ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
            this.mIsSubscribedForTunerUpdates = false;
        }
    }

    public void useWallpaperTextColor(boolean z) {
        if (z == this.mUseWallpaperTextColors) {
            return;
        }
        this.mUseWallpaperTextColors = z;
        if (this.mUseWallpaperTextColors) {
            updateColors(com.android.settingslib.Utils.getColorAttrDefaultColor(this.mContext, R.attr.wallpaperTextColor), com.android.settingslib.Utils.getColorAttrDefaultColor(this.mContext, R.attr.wallpaperTextColorSecondary), com.android.settingslib.Utils.getColorAttrDefaultColor(this.mContext, R.attr.wallpaperTextColor));
        } else {
            updateColors(this.mNonAdaptedSingleToneColor);
        }
    }

    public void setColorsFromContext(Context context) {
        if (context == null) {
            return;
        }
        this.mDualToneHandler.setColorsFromContext(context);
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if (StatusBarIconController.ICON_BLACKLIST.equals(str)) {
            StatusBarIconController.getIconBlacklist(str2);
        }
    }

    public void setPercentShowMode(int i) {
        this.mShowPercentMode = i;
        int showPercentType = getShowPercentType();
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeShowPercent(showPercentType);
        } else {
            updateShowPercent(showPercentType);
        }
        if (this.mProgressBar != null) {
            changeLayerDrawableInset(showPercentType);
            updateProgressColorOnAlphaChanged(this.mProgressBar.getProgressDrawable(), showPercentType);
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBatteryPercentView = (TextView) findViewById(R.id.battery_text);
        this.mProgressBar = (ProgressBar) findViewById(R.id.oppo_battery_view);
        this.mBatteryContent = (FrameLayout) findViewById(R.id.battery_content);
        this.mBatteryPercentView.setTypeface(this.mDefaultFont);
        if (RealmeFeatureOption.isRealme()) {
            this.mBatteryPercentOutView = (TextView) findViewById(R.id.battery_text_out);
            this.mBatteryPercentOutView.setTypeface(this.mDefaultFont);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        ColorConfigurationHelper.INSTANCE.getInstance().addListener(this);
        this.mBatteryController = (BatteryController) Dependency.get(BatteryController.class);
        this.mBatteryController.addCallback(this);
        BatteryController batteryController = this.mBatteryController;
        if (batteryController instanceof BatteryControllerImpl) {
            this.mControllerHelper = ((BatteryControllerImpl) batteryController).mControllerHelper;
        }
        if (this.mShowDark) {
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
        }
        this.mPowerPercentObserver.registerForUserSwitch(getContext(), -1, false);
        this.mBatteryEstimatesLastUpdateTimeObserver.registerForUserSwitch(getContext(), -1, false);
        this.mPowerSavingModeObserver.register(getContext(), 0, true);
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        subscribeForTunerUpdates();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ColorConfigurationHelper.INSTANCE.getInstance().removeListener(this);
        this.mBatteryController.removeCallback(this);
        AbstractObserver.unregister(getContext(), this.mPowerPercentObserver, this.mBatteryEstimatesLastUpdateTimeObserver, this.mPowerSavingModeObserver);
        if (this.mShowDark) {
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
        }
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
        unsubscribeFromTunerUpdates();
    }

    private void updatePercentText() {
        TextView textView = this.mBatteryPercentView;
        if (textView != null && textView.getVisibility() == 0) {
            this.mBatteryPercentView.setText(NumberFormat.getIntegerInstance().format(this.mLevel));
        }
        TextView textView2 = this.mBatteryPercentOutView;
        if (textView2 == null || textView2.getVisibility() != 0) {
            return;
        }
        this.mBatteryPercentOutView.setText(getContext().getString(R.string.realme_battery_percent_symbols, Integer.valueOf(this.mLevel)));
    }

    protected int getShowPercentType() {
        int intForUser = Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 0, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "settingsDisplayPowerPercent = " + intForUser);
        if (this.mCharging && RealmeFeatureOption.isRealme() && intForUser != 0) {
            return 2;
        }
        return intForUser;
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
        IBatteryControllerHelper iBatteryControllerHelper = this.mControllerHelper;
        boolean z3 = iBatteryControllerHelper != null && iBatteryControllerHelper.getMWirelessCharging();
        IBatteryControllerHelper iBatteryControllerHelper2 = this.mControllerHelper;
        boolean z4 = iBatteryControllerHelper2 != null && iBatteryControllerHelper2.getMWirelessChargingReverse();
        IBatteryControllerHelper iBatteryControllerHelper3 = this.mControllerHelper;
        int mChargerTechnology = iBatteryControllerHelper3 != null ? iBatteryControllerHelper3.getMChargerTechnology() : 0;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onBatteryLevelChanged(), level = " + i + ", pluggedIn = " + z + ", charging = " + z2 + ", wirelessCharging = " + z3 + ", wirelessChargingReverse = " + z4 + ", chargerTechnology = " + mChargerTechnology);
        if (this.mLevel == i && this.mCharging == z2 && this.mWirelessCharging == z3 && this.mWirelessChargingReverse == z4 && this.mChargerTechnology == mChargerTechnology) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onBatteryLevelChanged(), nothing change, return");
            return;
        }
        this.mWirelessCharging = z3;
        this.mWirelessChargingReverse = z4;
        this.mChargerTechnology = mChargerTechnology;
        this.mCharging = z2;
        this.mLevel = Math.min(Math.max(i, 0), 100);
        if (!z2) {
            this.mChargerTechnology = 0;
            this.mWirelessCharging = false;
        }
        boolean z5 = !z2 && i <= 20;
        int showPercentType = getShowPercentType();
        if (this.mPowerLowMode != z5) {
            this.mPowerLowMode = z5;
            changeLayerDrawableInset(showPercentType);
        }
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeBatteryBg(this.mNonAdaptedSingleToneColor);
            updateRealmeChargeIconColor(this.mNonAdaptedSingleToneColor);
            updateWirelessChargeReverseIconColor(this.mNonAdaptedSingleToneColor);
        } else {
            updateChargeIconColor(this.mNonAdaptedSingleToneColor);
            updateWirelessChargeReverseIconColor(this.mNonAdaptedSingleToneColor);
        }
        if (this.mProgressBar != null && !isRealmeChargeingStyle()) {
            updateProgressLevel(this.mProgressBar, i);
            updateProgressColor(this.mProgressBar.getProgressDrawable());
            updateProgressColorOnAlphaChanged(this.mProgressBar.getProgressDrawable(), showPercentType);
        } else if (this.mBatteryRealmeCharge != null && isRealmeChargeingStyle()) {
            this.mBatteryRealmeCharge.setProgress(i);
        }
        updatePercentText();
        updateContentDesription();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDensityOrFontScaleChanged()");
        scaleBatteryMeterViews();
    }

    @Override // com.coloros.systemui.common.helper.ColorConfigurationHelper.OnConfigChangeListener
    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        TextView textView = this.mBatteryPercentView;
        if (textView != null) {
            textView.setTypeface(this.mDefaultFont);
        }
        TextView textView2 = this.mBatteryPercentOutView;
        if (textView2 != null) {
            textView2.setTypeface(this.mDefaultFont);
        }
    }

    public void updatePercentView() {
        int showPercentType = getShowPercentType();
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeShowPercent(showPercentType);
        } else {
            updateShowPercent(showPercentType);
        }
        if (this.mProgressBar != null) {
            changeLayerDrawableInset(showPercentType);
            updateProgressColorOnAlphaChanged(this.mProgressBar.getProgressDrawable(), showPercentType);
        }
    }

    protected void updateShowPercent(int i) {
        TextView textView = this.mBatteryPercentView;
        if (textView == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateShowPercent(boolean show), mBatteryPercentView = null");
            return;
        }
        if (i != 0) {
            textView.setVisibility(0);
            int i2 = this.mTextColor;
            if (i2 != 0) {
                this.mBatteryPercentView.setTextColor(i2);
            }
            updatePercentText();
            return;
        }
        textView.setVisibility(8);
    }

    protected void updateRealmeShowPercent(int i) {
        TextView textView;
        TextView textView2 = this.mBatteryPercentView;
        if (textView2 == null || (textView = this.mBatteryPercentOutView) == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateRealmeShowPercent(int showType), mBatteryPercentView = null or mBatteryPercentOutView ==null");
            return;
        }
        if (i != 0) {
            if (i == 1) {
                textView.setVisibility(8);
                this.mBatteryPercentView.setVisibility(0);
                int i2 = this.mTextColor;
                if (i2 != 0) {
                    this.mBatteryPercentView.setTextColor(i2);
                }
            } else {
                textView2.setVisibility(8);
                this.mBatteryPercentOutView.setVisibility(0);
                int i3 = this.mTextColor;
                if (i3 != 0) {
                    this.mBatteryPercentOutView.setTextColor(i3);
                }
            }
            updatePercentText();
            return;
        }
        textView2.setVisibility(8);
        this.mBatteryPercentOutView.setVisibility(8);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int[] locationOnScreen = getLocationOnScreen();
        if (locationOnScreen == null || locationOnScreen.length <= 0 || this.mLayoutLeft == locationOnScreen[0]) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged before onLayout");
        this.mLayoutLeft = locationOnScreen[0];
        onDarkChanged(this.mTmpRect, this.mDarkIntensity, 0);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mDarkIntensity = f;
        this.mTmpRect.set(rect);
        if (!DarkIconDispatcher.isInArea(rect, this)) {
            f = 0.0f;
        }
        this.mNonAdaptedSingleToneColor = this.mDualToneHandler.getSingleColor(f);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged()，mNonAdaptedSingleToneColor = " + this.mNonAdaptedSingleToneColor + ", mUseWallpaperTextColors = " + this.mUseWallpaperTextColors);
        if (this.mUseWallpaperTextColors) {
            return;
        }
        updateColors(this.mNonAdaptedSingleToneColor);
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        TextView textView = this.mBatteryPercentView;
        CharSequence text = textView == null ? null : textView.getText();
        printWriter.println("  BatteryMeterView:");
        printWriter.println("    mBatterySavingMode: " + this.mBatterySavingMode);
        printWriter.println("    mBatteryPercentView.getText(): " + ((Object) text));
        printWriter.println("    mTextColor: #" + Integer.toHexString(this.mTextColor));
        printWriter.println("    mLevel: " + this.mLevel);
    }

    private void updateColors(int i) {
        TextView textView = this.mBatteryPercentView;
        if (textView == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateColors(int singleToneColor), mBatteryPercentView = null or mBatteryPercentOutView = null");
            return;
        }
        textView.setTextColor(i);
        TextView textView2 = this.mBatteryPercentOutView;
        if (textView2 != null) {
            textView2.setTextColor(i);
        }
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeBatteryBg(i);
            updateRealmeChargeIconColor(i);
            ProgressBar progressBar = this.mProgressBar;
            if (progressBar == null || this.mCharging) {
                return;
            }
            updateProgressColorOnDarkChanged(progressBar.getProgressDrawable(), i);
            return;
        }
        updateBatteryBg(i);
        updateChargeIconColor(i);
        updateWirelessChargeReverseIconColor(i);
        ProgressBar progressBar2 = this.mProgressBar;
        if (progressBar2 != null) {
            updateProgressColorOnDarkChanged(progressBar2.getProgressDrawable(), i);
        }
    }

    private void updateColors(int i, int i2, int i3) {
        TextView textView = this.mBatteryPercentView;
        if (textView == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mBatteryPercentView = null");
            return;
        }
        this.mTextColor = i3;
        textView.setTextColor(i3);
        TextView textView2 = this.mBatteryPercentOutView;
        if (textView2 != null) {
            textView2.setTextColor(i3);
        }
        if (RealmeFeatureOption.isRealme()) {
            updateRealmeBatteryBg(i3);
            updateRealmeChargeIconColor(i3);
            updateWirelessChargeReverseIconColor(i3);
            ProgressBar progressBar = this.mProgressBar;
            if (progressBar == null || this.mCharging) {
                return;
            }
            updateProgressColorOnDarkChanged(progressBar.getProgressDrawable(), i);
            updateWirelessChargeReverseIconColor(i3);
            return;
        }
        updateBatteryBg(i3);
        updateChargeIconColor(i3);
        updateWirelessChargeReverseIconColor(i3);
        ProgressBar progressBar2 = this.mProgressBar;
        if (progressBar2 != null) {
            updateProgressColorOnDarkChanged(progressBar2.getProgressDrawable(), i);
        }
    }

    protected FrameLayout loadInnerLayout() {
        return (FrameLayout) LayoutInflater.from(getContext()).inflate(R.layout.status_bar_battery_layout, (ViewGroup) null);
    }

    protected TextView loadExtraBatteryView() {
        return (TextView) LayoutInflater.from(getContext()).inflate(R.layout.status_bar_battery_out_view, (ViewGroup) null);
    }

    private void updateBatteryBg(int i) {
        if (this.mProgressBar == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateBatteryBg(int color), mProgressBar = null");
            return;
        }
        Drawable drawable = this.mContext.getDrawable(R.drawable.stat_battery);
        if (drawable != null) {
            drawable.setTint(i);
            drawable.setAutoMirrored(true);
            this.mProgressBar.setForeground(drawable);
        }
    }

    private void updateRealmeBatteryBg(int i) {
        this.mUpdate.accept(true);
        if (this.mCharging) {
            this.mBatteryContent.setVisibility(8);
            return;
        }
        this.mBatteryContent.setVisibility(0);
        Drawable drawable = this.mContext.getDrawable(R.drawable.stat_battery);
        if (drawable != null) {
            drawable.setTint(i);
            drawable.setAutoMirrored(true);
            this.mProgressBar.setForeground(drawable);
        }
    }

    private void updateChargeIconColor(int i) {
        if (isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology)) {
            setChargeIconColorColor(this.mWirelessCharging, this.mContext.getColor(R.color.battery_progress_bar_color_svooc2));
            return;
        }
        if (isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology)) {
            setChargeIconColorColor(this.mWirelessCharging, this.mContext.getColor(R.color.battery_progress_bar_color_svooc1));
            return;
        }
        if (isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            setChargeIconColorColor(this.mWirelessCharging, this.mContext.getColor(R.color.battery_progress_bar_color_vooc));
        } else if (this.mCharging) {
            setChargeIconColorColor(this.mWirelessCharging, i);
        } else {
            this.mBatteryCharge.setImageDrawable(null);
        }
    }

    private void updateWirelessChargeReverseIconColor(int i) {
        if (this.mWirelessChargingReverse) {
            setWirelessChargeReverseIconColorColor(i);
        } else {
            this.mBatteryChargeReverse.setImageDrawable(null);
        }
    }

    private void setChargeIconColorColor(boolean z, int i) {
        Drawable drawable = this.mContext.getDrawable(z ? R.drawable.stat_charge_wireless_normal : R.drawable.stat_charge_normal);
        if (drawable != null) {
            drawable.setTint(i);
            drawable.setAutoMirrored(true);
            this.mBatteryCharge.setImageDrawable(drawable);
        }
    }

    private void setWirelessChargeReverseIconColorColor(int i) {
        Drawable drawable = this.mContext.getDrawable(R.drawable.stat_charge_wireless_reverse);
        if (drawable != null) {
            drawable.setTint(i);
            drawable.setAutoMirrored(true);
            this.mBatteryChargeReverse.setImageDrawable(drawable);
        }
    }

    private void updateRealmeChargeIconColor(int i) {
        this.mBatteryCharge.setImageDrawable(null);
        if (isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology)) {
            i = this.mContext.getColor(R.color.battery_progress_bar_color_svooc2);
        } else if (isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology)) {
            i = this.mContext.getColor(R.color.battery_progress_bar_color_svooc1);
        } else if (isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            i = this.mContext.getColor(R.color.battery_progress_bar_color_vooc);
        } else if (!this.mCharging) {
            this.mBatteryCharge.setImageDrawable(null);
        }
        RealmeChargeView realmeChargeView = this.mBatteryRealmeCharge;
        if (realmeChargeView != null) {
            if (this.mCharging || this.mWirelessCharging) {
                Context context = this.mContext;
                boolean z = this.mWirelessCharging;
                int i2 = R.drawable.stat_charge_realme;
                Drawable drawable = context.getDrawable(z ? R.drawable.stat_charge_wireless_realme : R.drawable.stat_charge_realme);
                Context context2 = this.mContext;
                if (this.mWirelessCharging) {
                    i2 = R.drawable.stat_charge_wireless_realme_progress;
                }
                this.mBatteryRealmeCharge.setDrawable(drawable, context2.getDrawable(i2));
                this.mBatteryRealmeCharge.setVisibility(0);
                this.mBatteryRealmeCharge.setColor(getAlphaColor(i), i);
                return;
            }
            realmeChargeView.setVisibility(8);
        }
    }

    protected void updateProgressLevel(ProgressBar progressBar, int i) {
        if (isRealmeChargeingStyle()) {
            RealmeChargeView realmeChargeView = this.mBatteryRealmeCharge;
            if (realmeChargeView != null) {
                realmeChargeView.setProgress(i);
                return;
            }
            return;
        }
        progressBar.setProgress(i);
    }

    protected void updateProgressColorOnAlphaChanged(Drawable drawable, int i) {
        if (this.mThemeMode > 0 || this.mPowerLowMode || isRealmeChargeingStyle() || i != 1) {
            return;
        }
        drawable.setAlpha(38);
        drawable.invalidateSelf();
    }

    protected void changeLayerDrawableInset(int i) {
        Drawable drawable;
        if (this.mProgressBar == null || isRealmeChargeingStyle()) {
            return;
        }
        if (this.mThemeMode > 0) {
            drawable = this.mContext.getDrawable(i == 1 ? R.drawable.status_bar_battery_progress_rainbow : R.drawable.status_bar_battery_progress_rainbow_with_padding);
        } else {
            drawable = this.mContext.getDrawable((i != 1 || this.mPowerLowMode) ? R.drawable.status_bar_battery_progress_with_padding : R.drawable.status_bar_battery_progress);
        }
        if (drawable != null) {
            this.mProgressBar.setProgressDrawable(drawable);
        }
    }

    protected void updateProgressColor(Drawable drawable) {
        if (this.mBatterySavingMode) {
            updateProgressColorOnPowerSavingMode(drawable);
            return;
        }
        if (isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology) || isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology) || isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            updateProgressColorOnTechnologyCharging(drawable, this.mChargerTechnology);
        } else if (this.mPowerLowMode) {
            updateProgressColorOnLowPower(drawable);
        } else {
            updateProgressColorOnDarkChanged(drawable, this.mNonAdaptedSingleToneColor);
        }
    }

    private void updateProgressColorOnPowerSavingMode(Drawable drawable) {
        if (this.mThemeMode > 0 || isRealmeChargeingStyle()) {
            return;
        }
        drawable.setTint(this.mContext.getColor(R.color.battery_progress_bar_color_save_mode));
        drawable.invalidateSelf();
    }

    private void updateProgressColorOnTechnologyCharging(Drawable drawable, int i) {
        if (this.mThemeMode > 0 || this.mBatterySavingMode || isRealmeChargeingStyle()) {
            return;
        }
        if (isSuperVooc2(this.mWirelessCharging, i)) {
            drawable.setTint(this.mContext.getColor(R.color.battery_progress_bar_color_svooc2));
        } else if (isSuperVooc1(this.mWirelessCharging, i)) {
            drawable.setTint(this.mContext.getColor(R.color.battery_progress_bar_color_svooc1));
        } else if (isVooc(this.mWirelessCharging, i)) {
            drawable.setTint(this.mContext.getColor(R.color.battery_progress_bar_color_vooc));
        } else {
            updateProgressColorOnDarkChanged(drawable, this.mNonAdaptedSingleToneColor);
        }
        drawable.invalidateSelf();
    }

    private void updateProgressColorOnLowPower(Drawable drawable) {
        if (this.mThemeMode > 0 || this.mBatterySavingMode || isRealmeChargeingStyle()) {
            return;
        }
        drawable.setTint(this.mContext.getColor(R.color.battery_progress_bar_color_low_mode));
        drawable.invalidateSelf();
    }

    private void updateProgressColorOnDarkChanged(Drawable drawable, int i) {
        if (this.mThemeMode > 0 || isRealmeChargeingStyle() || this.mBatterySavingMode || this.mPowerLowMode || isSuperVooc2(this.mWirelessCharging, this.mChargerTechnology) || isSuperVooc1(this.mWirelessCharging, this.mChargerTechnology) || isVooc(this.mWirelessCharging, this.mChargerTechnology)) {
            return;
        }
        drawable.setTint(i);
        drawable.invalidateSelf();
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
        StatusBarUtils.setContentDescription(this, string2, string3, string);
    }

    protected boolean isSuperVooc2(boolean z, int i) {
        return this.mCharging && !z && i == 20;
    }

    protected boolean isSuperVooc1(boolean z, int i) {
        return this.mCharging && !z && i == 2;
    }

    protected boolean isVooc(boolean z, int i) {
        if (z) {
            if (!this.mCharging) {
                return false;
            }
            if (i != 20 && i != 2) {
                return false;
            }
        } else if (!this.mCharging || i != 1) {
            return false;
        }
        return true;
    }

    private boolean isRealmeChargeingStyle() {
        return RealmeFeatureOption.isRealme() && this.mCharging;
    }

    private int getAlphaColor(int i) {
        Color colorValueOf = Color.valueOf(i);
        return Color.argb(colorValueOf.alpha() * 0.5f, colorValueOf.red(), colorValueOf.green(), colorValueOf.blue());
    }
}
