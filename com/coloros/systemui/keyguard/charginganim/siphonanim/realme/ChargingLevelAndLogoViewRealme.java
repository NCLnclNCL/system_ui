package com.coloros.systemui.keyguard.charginganim.siphonanim.realme;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.util.wakelock.WakeLock;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;
import java.lang.ref.WeakReference;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ChargingLevelAndLogoViewRealme extends LinearLayout implements ConfigurationController.ConfigurationListener {
    private static final float ALITA_LETTER_SPACEING = -0.085f;
    private static final int DECIMAL_SHOW_TIME_LENGTH = 20000;
    private static final int FADE_ANIM_DURATION = 200;
    private static final float LETTER_SPACEING = -0.045f;
    private static final int MSG_CHARGE_ANIM_STOP = 2;
    private static final int MSG_DECIMAL_SHOW_TIME_LENGTH = 1;
    private static final int POWER_VALUE_100 = 100;
    private static final String TAG = "ChargingLevelAndLogoViewRealme";
    private TextView mBatteryDecimalLevelView;
    private TextView mBatteryIntegerLevelView;
    private TextView mBatteryLevelPercent;
    private ImageView mChargeTypeLogo;
    private ChargingAnimationImpl mChargingAnimationImpl;
    private boolean mCustomSmallItemOffset;
    private final String[] mCustomizeDotLocales;
    private final String[] mCustomizeLevelRTLLocales;
    private final String[] mCustomizePercentLocales;
    private final String[] mCustomizePercentOffset;
    private boolean mDecimalLevelIsShowing;
    private String mDot;
    private boolean mFadeinAnimating;
    private boolean mIsStopCharging;
    KeyguardMonitor.Callback mKeyguardShowingCallBack;
    private int mLevel;
    private ValueAnimator mLevelAndLogoAlphaFadeAnimation;
    private BatteryLevelToDecimalHelperRealme mLevelToDecimalHelper;
    private ObjectAnimator mLogoAlphaFadeinAnimation;
    ScreenLifecycle.Observer mScreenCallBack;
    private WorkHandler mWorkHandler;

    public ChargingLevelAndLogoViewRealme(Context context) {
        this(context, null);
    }

    public ChargingLevelAndLogoViewRealme(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCustomizeDotLocales = new String[]{"es-AR", "es-CL", "ar-AE", "cs-CZ", "nl-NL", "fa-IR", "fr-FR", "de-DE", "el-GR", "hu-HU", "in-ID", "it-IT", "ka-KA", "nb-NO", "pl-PL", "pt-BR", "pt-PT", "ro-RO", "es-ES", "sv-SE", "tr-TR", "vi-VN", "gl-ES", "rw-RW", "ru-RU"};
        this.mCustomizePercentOffset = new String[]{"ar", "as", "bn", "fa", "mr", "ne", "my"};
        this.mCustomizePercentLocales = new String[]{"ar", "fa", "ks"};
        this.mCustomizeLevelRTLLocales = new String[]{"ug", "ur", "iw"};
        this.mLevel = -1;
        this.mDecimalLevelIsShowing = false;
        this.mIsStopCharging = false;
        this.mKeyguardShowingCallBack = new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingLevelAndLogoViewRealme.1
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public void onKeyguardShowingChanged() throws Throwable {
                ChargingLevelAndLogoViewRealme.this.handleDecimalShow();
            }
        };
        this.mScreenCallBack = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingLevelAndLogoViewRealme.2
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() throws Throwable {
                ChargingLevelAndLogoViewRealme.this.handleDecimalShow();
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() throws Throwable {
                ChargingLevelAndLogoViewRealme.this.handleDecimalShow();
            }
        };
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mWorkHandler = new WorkHandler();
        this.mLevelToDecimalHelper = BatteryLevelToDecimalHelperRealme.getInstance(getContext());
        this.mBatteryIntegerLevelView = (TextView) findViewById(R.id.battery_integer_level);
        this.mBatteryDecimalLevelView = (TextView) findViewById(R.id.battery_decimal_level);
        this.mChargeTypeLogo = (ImageView) findViewById(R.id.charge_type_logo);
        this.mBatteryLevelPercent = (TextView) findViewById(R.id.battery_level_percent);
        this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(getContext());
        layoutView();
        updateLevelAndLogoColor();
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (getVisibility() != i) {
            super.setVisibility(i);
        }
    }

    private boolean isShowBatteryDecimalLevelView() {
        return this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology() || (RealmeFeatureOption.isSupportDartDecimal() && this.mChargingAnimationImpl.isWiredVoocChargerTechnology());
    }

    public void onWiredChargingAnimChanged() {
        updateLogoResource();
        if (isShowBatteryDecimalLevelView() && isKeyguardShowingAndScreenOn()) {
            startCalculateBatteryRate();
            layoutView();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenCallBack);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(this.mKeyguardShowingCallBack);
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "onAttachedToWindow");
    }

    private boolean isKeyguardShowingAndScreenOn() {
        return ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isShowing() && ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).getScreenState() == 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDecimalShow() throws Throwable {
        if (isShowBatteryDecimalLevelView()) {
            if (isKeyguardShowingAndScreenOn()) {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "handleDecimalShow mDecimalLevelIsShowing = " + this.mDecimalLevelIsShowing);
                if (!this.mDecimalLevelIsShowing) {
                    this.mLevelToDecimalHelper.setLevelAndLogoView(this);
                    this.mLevelToDecimalHelper.setLevelFromBroadcast(this.mLevel);
                    this.mLevelToDecimalHelper.startCalculateBatteryRate();
                    this.mDecimalLevelIsShowing = true;
                }
                if (this.mWorkHandler.hasMessages(1)) {
                    this.mWorkHandler.removeMessages(1);
                    return;
                }
                return;
            }
            this.mWorkHandler.removeMessages(1);
            WorkHandler workHandler = this.mWorkHandler;
            workHandler.sendMessageDelayed(workHandler.obtainMessage(1), WakeLock.DEFAULT_MAX_TIMEOUT);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenCallBack);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).removeCallback(this.mKeyguardShowingCallBack);
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "onDetachedFromWindow");
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        updateLevelAndLogoColor();
    }

    public void onLocaleChanged(String str, String str2, int i) {
        int i2 = this.mLevel;
        if (i2 >= 0) {
            updateBatteryLevelView(i2);
        }
        checkCustomizeLocale(str, str2, i);
    }

    private void checkCustomizeLocale(String str, String str2, int i) {
        boolean zEquals;
        boolean zEquals2;
        boolean zEquals3;
        boolean zEquals4;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "checkCustomizeLocale, languageTags=" + str2 + ", currentLanguage=" + str);
        if (str != null) {
            zEquals = false;
            for (String str3 : this.mCustomizePercentLocales) {
                zEquals = str3.equals(str);
                if (zEquals) {
                    break;
                }
            }
            zEquals2 = false;
            for (String str4 : this.mCustomizeLevelRTLLocales) {
                zEquals2 = str4.equals(str);
                if (zEquals2) {
                    break;
                }
            }
            zEquals3 = false;
            for (String str5 : this.mCustomizePercentOffset) {
                zEquals3 = str5.equals(str);
                if (zEquals3) {
                    break;
                }
            }
        } else {
            zEquals = false;
            zEquals2 = false;
            zEquals3 = false;
        }
        if (str2 != null) {
            zEquals4 = false;
            for (String str6 : this.mCustomizeDotLocales) {
                zEquals4 = str6.equals(str2);
                if (zEquals4) {
                    break;
                }
            }
        } else {
            zEquals4 = false;
        }
        this.mDot = zEquals4 ? NavigationBarInflaterView.BUTTON_SEPARATOR : ".";
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.battery_level);
        if (i == 1 && zEquals2) {
            linearLayout.setLayoutDirection(0);
        } else {
            linearLayout.setLayoutDirection(i);
        }
        this.mBatteryLevelPercent.setText(getResources().getString(zEquals ? R.string.keyguard_charging_animation_arab_percent : R.string.keyguard_charging_animation_percent));
        this.mCustomSmallItemOffset = zEquals3;
        layoutView();
    }

    private void layoutView() {
        float f;
        int dimensionPixelOffset;
        int i;
        Typeface typefaceCreateFromAsset;
        Resources resources = getResources();
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mBatteryIntegerLevelView.getLayoutParams();
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mBatteryDecimalLevelView.getLayoutParams();
        int dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_percent_offset);
        int dimensionPixelOffset3 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_percent_size);
        int dimensionPixelOffset4 = resources.getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_font_size);
        layoutParams.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_level_font_height);
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_percent_offset);
            dimensionPixelOffset3 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_percent_size);
            f = ALITA_LETTER_SPACEING;
            dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_font_size);
            i = dimensionPixelOffset;
        } else {
            i = 0;
            f = -0.045f;
            dimensionPixelOffset = dimensionPixelOffset4;
        }
        try {
            typefaceCreateFromAsset = Typeface.createFromAsset(getContext().getAssets(), "OPPOSANS_Number_Regular.ttf");
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "can't find the typeface OPPOSANS_Number_Regular.ttf");
            typefaceCreateFromAsset = null;
        }
        if (typefaceCreateFromAsset != null) {
            this.mBatteryIntegerLevelView.setTypeface(typefaceCreateFromAsset);
            this.mBatteryDecimalLevelView.setTypeface(typefaceCreateFromAsset);
            this.mBatteryLevelPercent.setTypeface(typefaceCreateFromAsset);
        }
        if (dimensionPixelOffset2 != 0) {
            LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) this.mBatteryLevelPercent.getLayoutParams();
            if (this.mCustomSmallItemOffset) {
                dimensionPixelOffset2 = 0;
            }
            layoutParams3.topMargin = dimensionPixelOffset2;
            this.mBatteryLevelPercent.setLayoutParams(layoutParams3);
        }
        if (dimensionPixelOffset3 != 0) {
            this.mBatteryLevelPercent.setTextSize(0, dimensionPixelOffset3);
        }
        if (dimensionPixelOffset != 0) {
            this.mBatteryIntegerLevelView.setTextSize(0, dimensionPixelOffset);
        }
        if (i != 0) {
            this.mBatteryDecimalLevelView.setTextSize(0, i);
        }
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            this.mBatteryDecimalLevelView.setLetterSpacing(f);
            this.mBatteryDecimalLevelView.setLayoutParams(layoutParams2);
        }
        this.mBatteryIntegerLevelView.setLetterSpacing(f);
        this.mBatteryIntegerLevelView.setLayoutParams(layoutParams);
    }

    public void updateBatteryLevelView(int i) {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateBatteryLevelView level=" + i);
        this.mLevel = i;
        if (isShowBatteryDecimalLevelView() && this.mDecimalLevelIsShowing) {
            return;
        }
        if (this.mBatteryLevelPercent.getVisibility() != 0) {
            this.mBatteryLevelPercent.setVisibility(0);
        }
        if (this.mBatteryIntegerLevelView.getVisibility() != 0) {
            this.mBatteryIntegerLevelView.setVisibility(0);
        }
        this.mBatteryIntegerLevelView.setText(String.format(Locale.getDefault(), "%d", Integer.valueOf(i)));
    }

    public void updateBatteryLevelView(int i, int i2, int i3) {
        if (this.mBatteryLevelPercent.getVisibility() != 0) {
            this.mBatteryLevelPercent.setVisibility(0);
        }
        if (this.mBatteryIntegerLevelView.getVisibility() != 0) {
            this.mBatteryIntegerLevelView.setVisibility(0);
        }
        if (this.mBatteryDecimalLevelView.getVisibility() != 0 && i != 100) {
            this.mBatteryDecimalLevelView.setVisibility(0);
        } else if (i == 100) {
            this.mBatteryDecimalLevelView.setVisibility(8);
        }
        String str = String.format(Locale.getDefault(), "%d", Integer.valueOf(i));
        String str2 = String.format(Locale.getDefault(), "%d", Integer.valueOf(i2));
        String str3 = String.format(Locale.getDefault(), "%d", Integer.valueOf(i3));
        this.mBatteryIntegerLevelView.setText(str);
        this.mBatteryDecimalLevelView.setText(this.mDot + str2 + str3);
    }

    private void updateLogoResource() {
        int i;
        int dimensionPixelOffset;
        int dimensionPixelOffset2;
        int dimensionPixelOffset3;
        int dimensionPixelOffset4;
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            if (RealmeFeatureOption.isShowVoocLogo()) {
                i = R.drawable.kgd_wired_charging_siphon_supervooc_logo;
                dimensionPixelOffset3 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_supervooc_logo_width);
                dimensionPixelOffset4 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_supervooc_logo_height);
            } else {
                i = R.drawable.kgd_wired_charging_siphon_superdart_logo;
                dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_logo_width);
                dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_logo_height);
                int i2 = dimensionPixelOffset;
                dimensionPixelOffset4 = dimensionPixelOffset2;
                dimensionPixelOffset3 = i2;
            }
        } else if (!this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            i = 0;
            dimensionPixelOffset3 = 0;
            dimensionPixelOffset4 = 0;
        } else if (RealmeFeatureOption.isShowVoocLogo()) {
            i = R.drawable.kgd_wired_charging_siphon_vooc_logo;
            dimensionPixelOffset3 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_vooc_logo_width);
            dimensionPixelOffset4 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_vooc_logo_height);
        } else {
            i = R.drawable.kgd_wired_charging_siphon_dart_logo;
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_logo_width);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_realme_anim_logo_height);
            int i3 = dimensionPixelOffset;
            dimensionPixelOffset4 = dimensionPixelOffset2;
            dimensionPixelOffset3 = i3;
        }
        if (i != 0) {
            this.mChargeTypeLogo.setVisibility(0);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mChargeTypeLogo.getLayoutParams();
            layoutParams.width = dimensionPixelOffset3;
            layoutParams.height = dimensionPixelOffset4;
            this.mChargeTypeLogo.setLayoutParams(layoutParams);
            this.mChargeTypeLogo.setScaleType(ImageView.ScaleType.FIT_XY);
            this.mChargeTypeLogo.setImageResource(i);
            startLogoAlphaFadeinAnimation();
            return;
        }
        this.mChargeTypeLogo.setVisibility(8);
    }

    private void updateLevelAndLogoColor() {
        int wallpaperTextColor = KeyguardUtils.getWallpaperTextColor(this.mContext.getApplicationContext());
        this.mBatteryLevelPercent.setTextColor(wallpaperTextColor);
        this.mBatteryIntegerLevelView.setTextColor(wallpaperTextColor);
        this.mBatteryDecimalLevelView.setTextColor(wallpaperTextColor);
        this.mChargeTypeLogo.setColorFilter(wallpaperTextColor);
        ShadowController.setShadowLayer(this.mBatteryLevelPercent, this.mBatteryIntegerLevelView, this.mBatteryDecimalLevelView);
    }

    public void startCalculateBatteryRate() throws Throwable {
        this.mLevelToDecimalHelper.setLevelAndLogoView(this);
        this.mLevelToDecimalHelper.setLevelFromBroadcast(this.mLevel);
        this.mLevelToDecimalHelper.startCalculateBatteryRate();
        this.mDecimalLevelIsShowing = true;
    }

    public void startLevelAndLogoFadeinAnimation() {
        if (this.mFadeinAnimating) {
            return;
        }
        createLevelAndLogoFadeAnimation(true);
        this.mLevelAndLogoAlphaFadeAnimation.start();
        this.mFadeinAnimating = true;
    }

    public void startLevelAndLogoFadeoutAnimation() {
        createLevelAndLogoFadeAnimation(false);
        this.mLevelAndLogoAlphaFadeAnimation.start();
        if (this.mDecimalLevelIsShowing) {
            this.mLevelToDecimalHelper.stopCalculateBatteryRate(true);
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "anim stop so stopCalculateBatteryRate");
            this.mDecimalLevelIsShowing = false;
            this.mWorkHandler.removeMessages(2);
            WorkHandler workHandler = this.mWorkHandler;
            workHandler.sendMessage(workHandler.obtainMessage(2));
        }
        ObjectAnimator objectAnimator = this.mLogoAlphaFadeinAnimation;
        if (objectAnimator != null) {
            objectAnimator.end();
            this.mLogoAlphaFadeinAnimation = null;
        }
    }

    public ValueAnimator createLevelAndLogoFadeAnimation(final boolean z) {
        ValueAnimator valueAnimator = this.mLevelAndLogoAlphaFadeAnimation;
        if (valueAnimator != null) {
            return valueAnimator;
        }
        if (z) {
            this.mLevelAndLogoAlphaFadeAnimation = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.mLevelAndLogoAlphaFadeAnimation.setDuration(200L);
        } else {
            this.mLevelAndLogoAlphaFadeAnimation = ValueAnimator.ofFloat(1.0f, 0.0f);
            this.mLevelAndLogoAlphaFadeAnimation.setDuration(200L);
        }
        this.mLevelAndLogoAlphaFadeAnimation.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingLevelAndLogoViewRealme.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                ChargingLevelAndLogoViewRealme.this.setAlpha(((Float) valueAnimator2.getAnimatedValue()).floatValue());
            }
        });
        this.mLevelAndLogoAlphaFadeAnimation.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingLevelAndLogoViewRealme.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                if (z) {
                    ChargingLevelAndLogoViewRealme.this.setVisibility(0);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (!z) {
                    ChargingLevelAndLogoViewRealme.this.setVisibility(8);
                    ChargingLevelAndLogoViewRealme.this.mFadeinAnimating = false;
                }
                ChargingLevelAndLogoViewRealme.this.mLevelAndLogoAlphaFadeAnimation = null;
            }
        });
        return this.mLevelAndLogoAlphaFadeAnimation;
    }

    public void startLogoAlphaFadeinAnimation() {
        if (this.mLogoAlphaFadeinAnimation == null) {
            this.mLogoAlphaFadeinAnimation = ObjectAnimator.ofFloat(this.mChargeTypeLogo, "alpha", 0.0f, 1.0f);
            this.mLogoAlphaFadeinAnimation.setDuration(200L);
            this.mLogoAlphaFadeinAnimation.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDecimalShowLength() throws Throwable {
        this.mDecimalLevelIsShowing = false;
        if (!this.mIsStopCharging) {
            this.mLevelToDecimalHelper.stopCalculateBatteryRate(false);
        }
        TextView textView = this.mBatteryDecimalLevelView;
        if (textView != null) {
            textView.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleChargeAnimeStop() {
        this.mIsStopCharging = true;
        if (this.mWorkHandler.hasMessages(1)) {
            this.mWorkHandler.removeMessages(1);
        }
    }

    private static class WorkHandler extends Handler {
        private final WeakReference<ChargingLevelAndLogoViewRealme> mLogeView;

        private WorkHandler(ChargingLevelAndLogoViewRealme chargingLevelAndLogoViewRealme) {
            this.mLogeView = new WeakReference<>(chargingLevelAndLogoViewRealme);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) throws Throwable {
            super.handleMessage(message);
            ChargingLevelAndLogoViewRealme chargingLevelAndLogoViewRealme = this.mLogeView.get();
            if (chargingLevelAndLogoViewRealme != null) {
                int i = message.what;
                if (i == 1) {
                    chargingLevelAndLogoViewRealme.handleDecimalShowLength();
                } else {
                    if (i != 2) {
                        return;
                    }
                    chargingLevelAndLogoViewRealme.handleChargeAnimeStop();
                }
            }
        }
    }
}
