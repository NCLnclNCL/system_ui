package com.coloros.systemui.keyguard.charginganim.siphonanim;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.util.wakelock.WakeLock;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ChargingLevelAndLogoView extends LinearLayout implements ConfigurationController.ConfigurationListener {
    private static final float ALITA_LETTER_SPACEING = -0.085f;
    private static final int FADE_ANIM_DURATION = 200;
    private static final int HIDE_DECIMAL_LEVEL_DELAY = 20000;
    private static final float LETTER_SPACEING = -0.045f;
    private static final int POWER_VALUE_100 = 100;
    private static final String TAG = "ChargingLevelAndLogoView";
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
    private String mDot;
    private boolean mFadeinAnimating;
    private boolean mHideDecimalLevel;
    private Runnable mHideDecimalLevelRunnable;
    private int mLevel;
    private ValueAnimator mLevelAndLogoAlphaFadeAnimation;
    private BatteryLevelToDecimalHelper mLevelToDecimalHelper;
    private ObjectAnimator mLogoAlphaFadeinAnimation;

    public ChargingLevelAndLogoView(Context context) {
        this(context, null);
    }

    public ChargingLevelAndLogoView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCustomizeDotLocales = new String[]{"es-AR", "es-CL", "ar-AE", "cs-CZ", "nl-NL", "fa-IR", "fr-FR", "de-DE", "el-GR", "hu-HU", "in-ID", "it-IT", "ka-KA", "nb-NO", "pl-PL", "pt-BR", "pt-PT", "ro-RO", "es-ES", "sv-SE", "tr-TR", "vi-VN", "gl-ES", "rw-RW", "ru-RU"};
        this.mCustomizePercentOffset = new String[]{"ar", "as", "bn", "fa", "mr", "ne", "my"};
        this.mCustomizePercentLocales = new String[]{"ar", "fa", "ks"};
        this.mCustomizeLevelRTLLocales = new String[]{"ug", "ur", "iw"};
        this.mLevel = -1;
        this.mHideDecimalLevelRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingLevelAndLogoView.1
            @Override // java.lang.Runnable
            public void run() {
                ChargingLevelAndLogoView.this.mHideDecimalLevel = true;
                ChargingLevelAndLogoView.this.mBatteryDecimalLevelView.setVisibility(8);
            }
        };
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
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
        return this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || (RealmeFeatureOption.isRealme() && this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) || (KeyguardFeatureOption.isSherry() && (this.mChargingAnimationImpl.isWiredVoocChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()));
    }

    public void onWiredChargingAnimChanged() {
        updateLogoResource();
        if (isShowBatteryDecimalLevelView()) {
            startCalculateBatteryRate();
            layoutView();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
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
        int dimensionPixelOffset;
        int dimensionPixelOffset2;
        int dimensionPixelOffset3;
        int dimensionPixelOffset4;
        Typeface typefaceCreateFromAsset;
        Resources resources = getResources();
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mBatteryIntegerLevelView.getLayoutParams();
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mBatteryDecimalLevelView.getLayoutParams();
        boolean zIsShowBatteryDecimalLevelView = isShowBatteryDecimalLevelView();
        String str = "OPPOSANS_Number_Regular.ttf";
        float f = LETTER_SPACEING;
        if (!zIsShowBatteryDecimalLevelView) {
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_percent_offset);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_percent_size);
            dimensionPixelOffset3 = resources.getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_level_font_size);
            layoutParams.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_level_font_height);
            if (RealmeFeatureOption.isRealme()) {
                dimensionPixelOffset4 = getResources().getDimensionPixelOffset(R.dimen.realme_wired_charging_siphon_anim_decimal_size);
                layoutParams2.topMargin = getResources().getDimensionPixelOffset(R.dimen.realme_wired_charging_siphon_anim_decimal_margin_top);
            } else {
                dimensionPixelOffset4 = 0;
            }
        } else if (KeyguardFeatureOption.isSupportGundamAnimation() && this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_percent_offset);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_percent_size);
            dimensionPixelOffset3 = resources.getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_level_font_size);
            int dimensionPixelOffset5 = resources.getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_level_small_font_size);
            layoutParams.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_level_font_height);
            layoutParams2.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_level_small_font_height);
            layoutParams2.topMargin = !this.mCustomSmallItemOffset ? getResources().getDimensionPixelOffset(R.dimen.wired_charging_gundam_anim_decimal_level_offset) : 0;
            str = "gundam_type.otf";
            dimensionPixelOffset4 = dimensionPixelOffset5;
        } else {
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_percent_offset);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_percent_size);
            f = ALITA_LETTER_SPACEING;
            dimensionPixelOffset3 = resources.getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_level_font_size);
            layoutParams.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_level_font_height);
            layoutParams2.height = resources.getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_level_font_height);
            dimensionPixelOffset4 = dimensionPixelOffset3;
        }
        try {
            typefaceCreateFromAsset = Typeface.createFromAsset(getContext().getAssets(), str);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "can't find the typeface " + str);
            typefaceCreateFromAsset = null;
        }
        if (typefaceCreateFromAsset != null) {
            this.mBatteryIntegerLevelView.setTypeface(typefaceCreateFromAsset);
            this.mBatteryDecimalLevelView.setTypeface(typefaceCreateFromAsset);
            this.mBatteryLevelPercent.setTypeface(typefaceCreateFromAsset);
        }
        if (dimensionPixelOffset != 0) {
            LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) this.mBatteryLevelPercent.getLayoutParams();
            if (this.mCustomSmallItemOffset) {
                dimensionPixelOffset = 0;
            }
            layoutParams3.topMargin = dimensionPixelOffset;
            this.mBatteryLevelPercent.setLayoutParams(layoutParams3);
        }
        if (dimensionPixelOffset2 != 0) {
            this.mBatteryLevelPercent.setTextSize(0, dimensionPixelOffset2);
        }
        if (dimensionPixelOffset3 != 0) {
            this.mBatteryIntegerLevelView.setTextSize(0, dimensionPixelOffset3);
        }
        if (dimensionPixelOffset4 != 0) {
            this.mBatteryDecimalLevelView.setTextSize(0, dimensionPixelOffset4);
        }
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            this.mBatteryDecimalLevelView.setLetterSpacing(f);
            this.mBatteryDecimalLevelView.setLayoutParams(layoutParams2);
        }
        this.mBatteryIntegerLevelView.setLetterSpacing(f);
        this.mBatteryIntegerLevelView.setLayoutParams(layoutParams);
    }

    public void updateBatteryLevelView(int i) {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateBatteryLevelView level=" + i);
        this.mLevel = i;
        if (isShowBatteryDecimalLevelView()) {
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
        if (!this.mHideDecimalLevel && this.mBatteryDecimalLevelView.getVisibility() != 0 && i != 100) {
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
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            i = R.drawable.alita_charging_supervooc2;
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_logo_width);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_alita_anim_logo_height);
        } else if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            i = R.drawable.kgd_wired_charging_siphon_supervooc_logo;
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_supervooc_logo_width);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_supervooc_logo_height);
        } else if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            i = R.drawable.kgd_wired_charging_siphon_vooc_logo;
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_vooc_logo_width);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_vooc_logo_height);
        } else if (this.mChargingAnimationImpl.isWirelessSuperVoocChargerTechnology() || this.mChargingAnimationImpl.isWirelessSuperVooc2ChargerTechnology()) {
            i = R.drawable.kgd_wireless_charging_airvooc_logo;
            dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.wireless_charging_airvooc_logo_width);
            dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.wireless_charging_airvooc_logo_height);
        } else {
            i = 0;
            dimensionPixelOffset = 0;
            dimensionPixelOffset2 = 0;
        }
        if (i != 0) {
            this.mChargeTypeLogo.setVisibility(0);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mChargeTypeLogo.getLayoutParams();
            layoutParams.width = dimensionPixelOffset;
            layoutParams.height = dimensionPixelOffset2;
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

    public void startCalculateBatteryRate() {
        this.mLevelToDecimalHelper = BatteryLevelToDecimalHelper.getInstance(getContext());
        this.mLevelToDecimalHelper.setLevelAndLogoView(this);
        this.mLevelToDecimalHelper.setLevelFromBroadcast(this.mLevel);
        this.mLevelToDecimalHelper.startCalculateBatteryRate();
        if (RealmeFeatureOption.isRealme()) {
            return;
        }
        if (!this.mLevelToDecimalHelper.getHideDecimalLevel()) {
            postDelayed(this.mHideDecimalLevelRunnable, WakeLock.DEFAULT_MAX_TIMEOUT);
            this.mLevelToDecimalHelper.setHideDecimalLevel(true);
        } else {
            this.mHideDecimalLevelRunnable.run();
        }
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
        BatteryLevelToDecimalHelper batteryLevelToDecimalHelper = this.mLevelToDecimalHelper;
        if (batteryLevelToDecimalHelper != null) {
            batteryLevelToDecimalHelper.stopCalculateBatteryRate();
            removeCallbacks(this.mHideDecimalLevelRunnable);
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
        this.mLevelAndLogoAlphaFadeAnimation.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingLevelAndLogoView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                ChargingLevelAndLogoView.this.setAlpha(((Float) valueAnimator2.getAnimatedValue()).floatValue());
            }
        });
        this.mLevelAndLogoAlphaFadeAnimation.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingLevelAndLogoView.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                if (z) {
                    ChargingLevelAndLogoView.this.setVisibility(0);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (!z) {
                    ChargingLevelAndLogoView.this.setVisibility(8);
                    ChargingLevelAndLogoView.this.mFadeinAnimating = false;
                }
                ChargingLevelAndLogoView.this.mLevelAndLogoAlphaFadeAnimation = null;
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
}
