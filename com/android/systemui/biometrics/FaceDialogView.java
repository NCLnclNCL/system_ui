package com.android.systemui.biometrics;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewOutlineProvider;
import com.android.systemui.R;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class FaceDialogView extends BiometricDialogView {
    private static final int GROW_DURATION = 150;
    private static final int HIDE_DIALOG_DELAY = 500;
    private static final int IMPLICIT_Y_PADDING = 16;
    private static final String KEY_DIALOG_ANIMATED_IN = "key_dialog_animated_in";
    private static final String KEY_DIALOG_SIZE = "key_dialog_size";
    private static final int SIZE_BIG = 3;
    private static final int SIZE_GROWING = 2;
    private static final int SIZE_SMALL = 1;
    private static final int SIZE_UNKNOWN = 0;
    private static final String TAG = "FaceDialogView";
    private static final int TEXT_ANIMATE_DISTANCE = 32;
    private boolean mDialogAnimatedIn;
    private final Runnable mErrorToIdleAnimationRunnable;
    private IconController mIconController;
    private float mIconOriginalY;
    private DialogOutlineProvider mOutlineProvider;
    private int mSize;

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getDelayAfterAuthenticatedDurationMs() {
        return 500;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getHintStringResourceId() {
        return R.string.face_dialog_looking_for_face;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getIconDescriptionResourceId() {
        return R.string.accessibility_face_dialog_face_icon;
    }

    private final class IconController extends Animatable2.AnimationCallback {
        private boolean mLastPulseDirection;
        int mState = 0;

        IconController() {
        }

        public void animateOnce(int i) {
            animateIcon(i, false);
        }

        public void showStatic(int i) {
            FaceDialogView.this.mBiometricIcon.setImageDrawable(FaceDialogView.this.mContext.getDrawable(i));
        }

        public void startPulsing() {
            this.mLastPulseDirection = false;
            animateIcon(R.drawable.face_dialog_pulse_dark_to_light, true);
        }

        public void showIcon(int i) {
            FaceDialogView.this.mBiometricIcon.setImageDrawable(FaceDialogView.this.mContext.getDrawable(i));
        }

        private void animateIcon(int i, boolean z) {
            AnimatedVectorDrawable animatedVectorDrawable = (AnimatedVectorDrawable) FaceDialogView.this.mContext.getDrawable(i);
            FaceDialogView.this.mBiometricIcon.setImageDrawable(animatedVectorDrawable);
            animatedVectorDrawable.forceAnimationOnUI();
            if (z) {
                animatedVectorDrawable.registerAnimationCallback(this);
            }
            animatedVectorDrawable.start();
        }

        private void pulseInNextDirection() {
            animateIcon(this.mLastPulseDirection ? R.drawable.face_dialog_pulse_dark_to_light : R.drawable.face_dialog_pulse_light_to_dark, true);
            this.mLastPulseDirection = !this.mLastPulseDirection;
        }

        @Override // android.graphics.drawable.Animatable2.AnimationCallback
        public void onAnimationEnd(Drawable drawable) {
            super.onAnimationEnd(drawable);
            if (this.mState == 1) {
                pulseInNextDirection();
            }
        }
    }

    private final class DialogOutlineProvider extends ViewOutlineProvider {
        float mY;

        private DialogOutlineProvider() {
        }

        @Override // android.view.ViewOutlineProvider
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, (int) this.mY, FaceDialogView.this.mDialog.getWidth(), FaceDialogView.this.mDialog.getBottom(), FaceDialogView.this.getResources().getDimension(R.dimen.biometric_dialog_corner_size));
        }

        int calculateSmall() {
            return (FaceDialogView.this.mDialog.getHeight() - FaceDialogView.this.mBiometricIcon.getHeight()) - (((int) FaceDialogView.this.dpToPixels(16.0f)) * 2);
        }

        void setOutlineY(float f) {
            this.mY = f;
        }
    }

    public /* synthetic */ void lambda$new$0$FaceDialogView() {
        updateState(0);
        this.mErrorText.setVisibility(4);
    }

    public FaceDialogView(Context context, DialogViewCallback dialogViewCallback) {
        super(context, dialogViewCallback);
        this.mOutlineProvider = new DialogOutlineProvider();
        this.mErrorToIdleAnimationRunnable = new Runnable() { // from class: com.android.systemui.biometrics.-$$Lambda$FaceDialogView$czD-cP2iyglsmecT6GyDucy4syc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$FaceDialogView();
            }
        };
        this.mIconController = new IconController();
    }

    private void updateSize(int i) {
        float height = (this.mDialog.getHeight() - this.mBiometricIcon.getHeight()) - dpToPixels(16.0f);
        if (i == 1) {
            this.mTitleText.setVisibility(4);
            this.mErrorText.setVisibility(4);
            this.mNegativeButton.setVisibility(4);
            if (!TextUtils.isEmpty(this.mSubtitleText.getText())) {
                this.mSubtitleText.setVisibility(4);
            }
            if (!TextUtils.isEmpty(this.mDescriptionText.getText())) {
                this.mDescriptionText.setVisibility(4);
            }
            this.mBiometricIcon.setY(height);
            this.mDialog.setOutlineProvider(this.mOutlineProvider);
            DialogOutlineProvider dialogOutlineProvider = this.mOutlineProvider;
            dialogOutlineProvider.setOutlineY(dialogOutlineProvider.calculateSmall());
            this.mDialog.setClipToOutline(true);
            this.mDialog.invalidateOutline();
            this.mSize = i;
            return;
        }
        if (this.mSize == 1 && i == 3) {
            this.mSize = 2;
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mOutlineProvider.calculateSmall(), 0.0f);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.biometrics.-$$Lambda$FaceDialogView$MYsjnJHs10NhJPXX4FLFafo9YY8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$updateSize$1$FaceDialogView(valueAnimator);
                }
            });
            ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(height, this.mIconOriginalY);
            valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.biometrics.-$$Lambda$FaceDialogView$sSRypCm7hC9Of8-MaBum8gJxI9Q
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$updateSize$2$FaceDialogView(valueAnimator);
                }
            });
            ValueAnimator valueAnimatorOfFloat3 = ValueAnimator.ofFloat(dpToPixels(32.0f), 0.0f);
            valueAnimatorOfFloat3.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.biometrics.-$$Lambda$FaceDialogView$6DWEWGhnaIhNrLSCCr7Op0b0jD4
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$updateSize$3$FaceDialogView(valueAnimator);
                }
            });
            ValueAnimator valueAnimatorOfFloat4 = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat4.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.biometrics.-$$Lambda$FaceDialogView$y85DatSeGK11aptJj_FqyvqURDw
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$updateSize$4$FaceDialogView(valueAnimator);
                }
            });
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.setDuration(150L);
            animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.biometrics.FaceDialogView.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    super.onAnimationStart(animator);
                    FaceDialogView.this.mTitleText.setVisibility(0);
                    FaceDialogView.this.mErrorText.setVisibility(0);
                    FaceDialogView.this.mNegativeButton.setVisibility(0);
                    FaceDialogView.this.mTryAgainButton.setVisibility(0);
                    if (!TextUtils.isEmpty(FaceDialogView.this.mSubtitleText.getText())) {
                        FaceDialogView.this.mSubtitleText.setVisibility(0);
                    }
                    if (TextUtils.isEmpty(FaceDialogView.this.mDescriptionText.getText())) {
                        return;
                    }
                    FaceDialogView.this.mDescriptionText.setVisibility(0);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    super.onAnimationEnd(animator);
                    FaceDialogView.this.mSize = 3;
                }
            });
            animatorSet.play(valueAnimatorOfFloat).with(valueAnimatorOfFloat2).with(valueAnimatorOfFloat4).with(valueAnimatorOfFloat3);
            animatorSet.start();
            return;
        }
        if (this.mSize == 3) {
            this.mDialog.setClipToOutline(false);
            this.mDialog.invalidateOutline();
            this.mBiometricIcon.setY(this.mIconOriginalY);
            this.mSize = i;
        }
    }

    public /* synthetic */ void lambda$updateSize$1$FaceDialogView(ValueAnimator valueAnimator) {
        this.mOutlineProvider.setOutlineY(((Float) valueAnimator.getAnimatedValue()).floatValue());
        this.mDialog.invalidateOutline();
    }

    public /* synthetic */ void lambda$updateSize$2$FaceDialogView(ValueAnimator valueAnimator) {
        this.mBiometricIcon.setY(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$updateSize$3$FaceDialogView(ValueAnimator valueAnimator) {
        this.mErrorText.setTranslationY(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$updateSize$4$FaceDialogView(ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        this.mTitleText.setAlpha(fFloatValue);
        this.mErrorText.setAlpha(fFloatValue);
        this.mNegativeButton.setAlpha(fFloatValue);
        this.mTryAgainButton.setAlpha(fFloatValue);
        if (!TextUtils.isEmpty(this.mSubtitleText.getText())) {
            this.mSubtitleText.setAlpha(fFloatValue);
        }
        if (TextUtils.isEmpty(this.mDescriptionText.getText())) {
            return;
        }
        this.mDescriptionText.setAlpha(fFloatValue);
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void onSaveState(Bundle bundle) {
        super.onSaveState(bundle);
        bundle.putInt(KEY_DIALOG_SIZE, this.mSize);
        bundle.putBoolean(KEY_DIALOG_ANIMATED_IN, this.mDialogAnimatedIn);
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected void handleResetMessage() {
        this.mErrorText.setText(getHintStringResourceId());
        this.mErrorText.setContentDescription(this.mContext.getString(getHintStringResourceId()));
        this.mErrorText.setTextColor(this.mTextColor);
        if (getState() == 1) {
            this.mErrorText.setVisibility(0);
        } else {
            this.mErrorText.setVisibility(4);
        }
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void restoreState(Bundle bundle) {
        super.restoreState(bundle);
        this.mSize = bundle.getInt(KEY_DIALOG_SIZE);
        this.mDialogAnimatedIn = bundle.getBoolean(KEY_DIALOG_ANIMATED_IN);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    public void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mIconOriginalY == 0.0f) {
            this.mIconOriginalY = this.mBiometricIcon.getY();
        }
        int i5 = this.mSize;
        if (i5 != 0) {
            if (i5 == 1) {
                updateSize(1);
            }
        } else if (!requiresConfirmation()) {
            updateSize(1);
        } else {
            updateSize(3);
        }
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void onErrorReceived(String str) {
        super.onErrorReceived(str);
        if (this.mSize == 1) {
            updateSize(3);
        }
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void onAuthenticationFailed(String str) {
        super.onAuthenticationFailed(str);
        showTryAgainButton(true);
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void showTryAgainButton(boolean z) {
        if (z && this.mSize == 1) {
            updateSize(3);
        } else if (z) {
            this.mTryAgainButton.setVisibility(0);
        } else {
            this.mTryAgainButton.setVisibility(8);
        }
        if (z) {
            this.mPositiveButton.setVisibility(8);
        }
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getAuthenticatedAccessibilityResourceId() {
        if (this.mRequireConfirmation) {
            return ResourceUtil.android_string_face_authenticated_confirmation_required;
        }
        return ResourceUtil.android_string_face_authenticated_no_confirmation_required;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected void updateIcon(int i, int i2) {
        IconController iconController = this.mIconController;
        iconController.mState = i2;
        if (i2 == 1) {
            this.mHandler.removeCallbacks(this.mErrorToIdleAnimationRunnable);
            if (this.mDialogAnimatedIn) {
                this.mIconController.startPulsing();
                this.mErrorText.setVisibility(0);
            } else {
                this.mIconController.showIcon(R.drawable.face_dialog_pulse_dark_to_light);
            }
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_authenticating));
        } else if (i == 3 && i2 == 4) {
            iconController.animateOnce(R.drawable.face_dialog_dark_to_checkmark);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_confirmed));
        } else if (i == 2 && i2 == 0) {
            this.mIconController.animateOnce(R.drawable.face_dialog_error_to_idle);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_idle));
        } else if (i == 2 && i2 == 4) {
            this.mHandler.removeCallbacks(this.mErrorToIdleAnimationRunnable);
            this.mIconController.animateOnce(R.drawable.face_dialog_dark_to_checkmark);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_authenticated));
        } else if (i2 == 2) {
            if (!this.mHandler.hasCallbacks(this.mErrorToIdleAnimationRunnable)) {
                this.mIconController.animateOnce(R.drawable.face_dialog_dark_to_error);
                this.mHandler.postDelayed(this.mErrorToIdleAnimationRunnable, 2000L);
            }
        } else if (i == 1 && i2 == 4) {
            this.mIconController.animateOnce(R.drawable.face_dialog_dark_to_checkmark);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_authenticated));
        } else if (i2 == 3) {
            this.mHandler.removeCallbacks(this.mErrorToIdleAnimationRunnable);
            this.mIconController.animateOnce(R.drawable.face_dialog_wink_from_dark);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_authenticated));
        } else if (i2 == 0) {
            this.mIconController.showStatic(R.drawable.face_dialog_idle_static);
            this.mBiometricIcon.setContentDescription(this.mContext.getString(R.string.biometric_dialog_face_icon_description_idle));
        } else {
            Log.w(TAG, "Unknown animation from " + i + " -> " + i2);
        }
        if (i == 2 && i2 == 2) {
            this.mHandler.removeCallbacks(this.mErrorToIdleAnimationRunnable);
            this.mHandler.postDelayed(this.mErrorToIdleAnimationRunnable, 2000L);
        }
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    public void onDialogAnimatedIn() {
        this.mDialogAnimatedIn = true;
        this.mIconController.startPulsing();
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected boolean shouldGrayAreaDismissDialog() {
        return this.mSize != 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float dpToPixels(float f) {
        return f * (this.mContext.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }

    private float pixelsToDp(float f) {
        return f / (this.mContext.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }
}
