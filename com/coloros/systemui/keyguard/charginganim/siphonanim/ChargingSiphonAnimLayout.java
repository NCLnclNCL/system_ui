package com.coloros.systemui.keyguard.charginganim.siphonanim;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Handler;
import android.os.LocaleList;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback;
import com.coloros.systemui.keyguard.charginganim.siphonanim.wired.WiredChargingLiziAnimationView;
import com.coloros.systemui.keyguard.charginganim.siphonanim.wired.WiredChargingNormalAnimationView;
import com.coloros.systemui.keyguard.charginganim.siphonanim.wired.WiredChargingVoocAnimationView;
import com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.WirelessChargingAnimationView;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ChargingSiphonAnimLayout extends FrameLayout implements IUpdateChargingAnimCallback {
    public static final int CANCEL_WIRED_CHARGING_DELAY = 500;
    private static final int NORMAL_TRANSITION_OUT_ANIM_DELAY = 500;
    public static final int SCREEN_FINGERPRINT_BOTTOM = 400;
    public static final int SIPHON_ANIM_LAYOUT_HEIGHT_OFFSET = 350;
    private static final String TAG = "ChargingSiphonAnimLayout";
    private static final int TRANSITION_ANIM_DURATION = 1000;
    private WiredChargingNormalAnimationView mAnimationView;
    private final Runnable mCancelAnimationRunnable;
    private boolean mChargingAnimRunning;
    private ChargingAnimationImpl mChargingAnimationImpl;
    private String mCurrentLanguage;
    private Handler mHandler;
    private String mLanguageTag;
    private ChargingLevelAndLogoView mLevelAndLogoView;
    private WiredChargingLiziAnimationView mLiziAnimationView;
    private ValueAnimator mNormalAlphaFadeoutAnim;
    private AnimatorSet mTransitionAnimSet;
    private ValueAnimator mVoocAlphaFadeinAnim;
    private WiredChargingVoocAnimationView mVoocAnimationView;
    private WirelessChargingAnimationView mWirelessAnimationView;

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public boolean resumeWhenStartedWakingUp() {
        return true;
    }

    public ChargingSiphonAnimLayout(Context context) {
        this(context, null);
    }

    public ChargingSiphonAnimLayout(Context context, AttributeSet attributeSet) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet);
        this.mCancelAnimationRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout.1
            @Override // java.lang.Runnable
            public void run() {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, ChargingSiphonAnimLayout.TAG, "mCancelAnimationRunnable, run");
                ChargingSiphonAnimLayout.this.mChargingAnimationImpl.cancelChargingAnim();
            }
        };
        this.mHandler = new Handler();
        this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(getContext());
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "onFinishInflate()");
        this.mAnimationView = (WiredChargingNormalAnimationView) findViewById(R.id.wired_charging_normal_animation_view);
        this.mVoocAnimationView = (WiredChargingVoocAnimationView) findViewById(R.id.wired_charging_vooc_animation_view);
        this.mLiziAnimationView = (WiredChargingLiziAnimationView) findViewById(R.id.wired_charging_lizi_animation_view);
        this.mLevelAndLogoView = (ChargingLevelAndLogoView) findViewById(R.id.charge_level_and_logo);
        this.mWirelessAnimationView = (WirelessChargingAnimationView) findViewById(R.id.wireless_charging_animation_view);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onUpdateLevel(int i) {
        updateBatteryLevelView(i);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onResume() {
        startChargingAnimation();
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onPause() {
        pauseChargingAnimation();
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onCancel() {
        cancelChargingAnimation();
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onChargingAnimChanged() {
        ChargingLevelAndLogoView chargingLevelAndLogoView = this.mLevelAndLogoView;
        if (chargingLevelAndLogoView != null) {
            chargingLevelAndLogoView.onWiredChargingAnimChanged();
        }
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            this.mLiziAnimationView.stopAllAnimation(true);
        }
        layoutView();
        this.mChargingAnimRunning = false;
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (getVisibility() != i) {
            super.setVisibility(i);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Configuration configuration = getResources().getConfiguration();
        LocaleList locales = configuration.getLocales();
        Locale locale = locales.get(0);
        this.mLanguageTag = locales.toLanguageTags();
        this.mCurrentLanguage = locale != null ? locale.getLanguage() : null;
        this.mLevelAndLogoView.onLocaleChanged(this.mCurrentLanguage, this.mLanguageTag, configuration.getLayoutDirection());
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        LocaleList locales = configuration.getLocales();
        Locale locale = locales.get(0);
        String languageTags = locales.toLanguageTags();
        String language = locale != null ? locale.getLanguage() : null;
        if (this.mLanguageTag == languageTags && this.mCurrentLanguage == language) {
            return;
        }
        this.mLanguageTag = languageTags;
        this.mCurrentLanguage = language;
        this.mLevelAndLogoView.onLocaleChanged(language, languageTags, configuration.getLayoutDirection());
    }

    private void layoutView() {
        Resources resources = getResources();
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) getLayoutParams();
        int siphonAnimLayoutHeightOffset = getSiphonAnimLayoutHeightOffset();
        if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
            siphonAnimLayoutHeightOffset = (int) (siphonAnimLayoutHeightOffset * ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion());
        }
        layoutParams.height = resources.getDimensionPixelOffset(R.dimen.charging_anim_height) + siphonAnimLayoutHeightOffset;
        setLayoutParams(layoutParams);
        int dimensionPixelOffset = 0;
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_vooc_logo_height);
        } else if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.wired_charging_siphon_anim_supervooc_logo_height);
        } else if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() && !KeyguardFeatureOption.isSupportGundamAnimation()) {
            dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.wired_charging_alita_level_and_logo_offset);
        }
        if (dimensionPixelOffset != 0) {
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mLevelAndLogoView.getLayoutParams();
            layoutParams2.topMargin = dimensionPixelOffset / 2;
            this.mLevelAndLogoView.setLayoutParams(layoutParams2);
        }
    }

    private int getSiphonAnimLayoutHeightOffset() {
        int i = OnScreenFingerprintControl.sIconMarginBottom >= 400 ? 350 : 0;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "Anim layout height offset=" + i);
        return i;
    }

    private void updateBatteryLevelView(int i) {
        ChargingLevelAndLogoView chargingLevelAndLogoView = this.mLevelAndLogoView;
        if (chargingLevelAndLogoView != null) {
            chargingLevelAndLogoView.updateBatteryLevelView(i);
        }
    }

    private void startChargingAnimation() {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "startChargingAnimation, mChargingAnimRunning=" + this.mChargingAnimRunning);
        if (this.mChargingAnimRunning) {
            return;
        }
        if (this.mChargingAnimationImpl.isWiredNormalChargingType()) {
            this.mAnimationView.startAnimation();
        } else if (this.mChargingAnimationImpl.isWiredVoocChargingType()) {
            this.mVoocAnimationView.startAnimation();
            startTransitionAnim();
        } else if (this.mChargingAnimationImpl.isWirelessNormalChargingType() || this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            this.mWirelessAnimationView.startAnimation();
        }
        if (!this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() && !this.mChargingAnimationImpl.isWirelessNormalChargingType() && !this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            this.mLiziAnimationView.startAnimation();
        }
        this.mChargingAnimRunning = true;
    }

    private void pauseChargingAnimation() {
        setVisibility(8);
        boolean z = false;
        this.mChargingAnimRunning = false;
        if (!this.mChargingAnimationImpl.isKeyguardShowing() && !KeyguardUpdateMonitor.getInstance(getContext()).isKeyguardOccluded() && this.mChargingAnimationImpl.isScreenOn()) {
            z = true;
        }
        if (this.mChargingAnimationImpl.isWiredNormalChargingType()) {
            this.mAnimationView.pauseAnimation(z);
        } else if (this.mChargingAnimationImpl.isWiredVoocChargingType()) {
            this.mVoocAnimationView.pauseAnimation(z);
        } else if (this.mChargingAnimationImpl.isWirelessNormalChargingType() || this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            this.mWirelessAnimationView.pauseAnimation(z);
        }
        if (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWirelessNormalChargingType() || this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            return;
        }
        this.mLiziAnimationView.pauseAnimation(z);
    }

    private void cancelChargingAnimation() {
        this.mChargingAnimRunning = false;
        if (!this.mChargingAnimationImpl.isColorOSThemeChanged()) {
            KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().updateVisibleWiredChargingAnimator(false);
        }
        this.mLevelAndLogoView.startLevelAndLogoFadeoutAnimation();
        if (this.mChargingAnimationImpl.isWiredNormalChargingType()) {
            this.mAnimationView.cancelAnimation();
        } else if (this.mChargingAnimationImpl.isWiredVoocChargingType()) {
            this.mVoocAnimationView.cancelAnimation();
        } else if (this.mChargingAnimationImpl.isWirelessNormalChargingType() || this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            this.mWirelessAnimationView.cancelAnimation();
        }
        if (!this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() && !this.mChargingAnimationImpl.isWirelessNormalChargingType() && !this.mChargingAnimationImpl.isWirelessVoocChargingType()) {
            this.mLiziAnimationView.cancelAnimation();
        }
        ValueAnimator valueAnimator = this.mNormalAlphaFadeoutAnim;
        if (valueAnimator != null) {
            valueAnimator.end();
            this.mNormalAlphaFadeoutAnim = null;
        }
        ValueAnimator valueAnimator2 = this.mVoocAlphaFadeinAnim;
        if (valueAnimator2 != null) {
            valueAnimator2.end();
            this.mVoocAlphaFadeinAnim = null;
        }
        AnimatorSet animatorSet = this.mTransitionAnimSet;
        if (animatorSet != null) {
            animatorSet.end();
            this.mTransitionAnimSet = null;
        }
    }

    public void showChargingAnimLayout() {
        if (getVisibility() != 0) {
            setVisibility(0);
            KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().updateVisibleWiredChargingAnimator(true);
            ChargingLevelAndLogoView chargingLevelAndLogoView = this.mLevelAndLogoView;
            if (chargingLevelAndLogoView != null) {
                chargingLevelAndLogoView.startLevelAndLogoFadeinAnimation();
            }
        }
    }

    public void hideChargingAnimLayout() {
        if (this.mHandler.hasCallbacks(this.mCancelAnimationRunnable)) {
            return;
        }
        this.mHandler.postDelayed(this.mCancelAnimationRunnable, 500L);
    }

    public void removeCancelAnimationRunnable() {
        this.mHandler.removeCallbacks(this.mCancelAnimationRunnable);
        this.mCancelAnimationRunnable.run();
    }

    public void stopAllAnimation() {
        this.mAnimationView.stopAllAnimation(true);
        this.mVoocAnimationView.stopAllAnimation(true);
        this.mLiziAnimationView.stopAllAnimation(true);
        this.mWirelessAnimationView.stopAllAnimation(true);
    }

    public void startTransitionAnim() {
        if (this.mTransitionAnimSet == null && this.mNormalAlphaFadeoutAnim == null && this.mVoocAlphaFadeinAnim == null) {
            this.mNormalAlphaFadeoutAnim = createNormalTransitionOutAnim();
            this.mVoocAlphaFadeinAnim = createVoocTransitionInAnim();
            this.mTransitionAnimSet = new AnimatorSet();
            this.mTransitionAnimSet.playTogether(this.mNormalAlphaFadeoutAnim, this.mVoocAlphaFadeinAnim);
            this.mTransitionAnimSet.start();
        }
    }

    private ValueAnimator createNormalTransitionOutAnim() {
        ValueAnimator valueAnimator = this.mNormalAlphaFadeoutAnim;
        if (valueAnimator != null) {
            return valueAnimator;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
        valueAnimatorOfFloat.setStartDelay(500L);
        valueAnimatorOfFloat.setDuration(1000L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                ChargingSiphonAnimLayout.this.mAnimationView.setAlpha(((Float) valueAnimator2.getAnimatedValue()).floatValue());
            }
        });
        valueAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ChargingSiphonAnimLayout.this.mAnimationView.stopAllAnimation(true);
                ChargingSiphonAnimLayout.this.mAnimationView.setVisibility(8);
            }
        });
        return valueAnimatorOfFloat;
    }

    private ValueAnimator createVoocTransitionInAnim() {
        ValueAnimator valueAnimator = this.mVoocAlphaFadeinAnim;
        if (valueAnimator != null) {
            return valueAnimator;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(1000L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                ChargingSiphonAnimLayout.this.mVoocAnimationView.setAlpha(((Float) valueAnimator2.getAnimatedValue()).floatValue());
            }
        });
        valueAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingSiphonAnimLayout.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ChargingSiphonAnimLayout.this.mVoocAnimationView.setVisibility(0);
            }
        });
        return valueAnimatorOfFloat;
    }
}
