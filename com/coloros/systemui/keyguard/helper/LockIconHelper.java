package com.coloros.systemui.keyguard.helper;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.LockIcon;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;
import com.coloros.systemui.keyguard.view.LockIconTipsView;

/* JADX INFO: loaded from: classes2.dex */
public class LockIconHelper {
    private static final int COLOR_LOCKICON_IN_BOUNCER = -1;
    private static final float EXPANSION_HIDDEN = 1.0f;
    private static final float EXPANSION_VISIBLE = 0.0f;
    private static final long HORIZONTAL_MOVING_APPEAR_DURATION = 300;
    private static final int STATE_BIOMETRICS_ERROR = 3;
    private static final int STATE_BIOMETRICS_FAILED = 4;
    private static final int STATE_LOCKED = 0;
    private static final int STATE_LOCK_OPEN = 1;
    private static final int STATE_SCANNING_FACE = 2;
    private static final String TAG = "LockIconHelper";
    private static final long TIPS_ALPHA_APPEAR_DURATION = 400;
    private static final long TIPS_CLIP_APPEAR_DURATION = 400;
    private static final long TIPS_DISAPPEAR_DURATION = 250;
    private static final int TYPE_FACE_DETECTING = 5;
    private static final int TYPE_FACE_ERROR = 1;
    private static final int TYPE_FACE_FAILED = 2;
    private static final int TYPE_FACE_TO_PADLOCK_TRANSITION = 6;
    private static final int TYPE_LOCK_NORMAL = 4;
    private static final int TYPE_PADLOCK_TO_FACE_TRANSITION = 7;
    private static final int TYPE_UNLOCK_NORMAL = 3;
    private static final long VERTICAL_FAST_MOVING_ANIM_DURATION = 200;
    private static volatile LockIconHelper sInstance;
    private boolean mAnimHide;
    private ArgbEvaluator mArgbEvaluator;
    private LinearLayout mContainer;
    private Context mContext;
    private Context mDefaultContext;
    private float mDistanceY;
    private AnimatorSet mHideTipsAnimSet;
    private ObjectAnimator mHorizontalIconMoveAnim;
    private ObjectAnimator mHorizontalTipsMoveAnim;
    private LockIcon mIcon;
    private ViewMediatorCallback mKeyguardViewMediatorCallback;
    private int mLockIconColorInBouncer = -1;
    private Rect mRect;
    private AnimatorSet mShowTipsAnimSet;
    private RelativeLayout mTextContainer;
    private ObjectAnimator mTipsAlphaAnim;
    private ValueAnimator mTipsClipAnim;
    private LockIconTipsView mTipsView;
    private int mTranslationX;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private ObjectAnimator mVerticalMoveAnim;

    public static LockIconHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (LockIconHelper.class) {
                if (sInstance == null) {
                    sInstance = new LockIconHelper(context);
                }
            }
        }
        return sInstance;
    }

    private LockIconHelper(Context context) {
        this.mAnimHide = true;
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mAnimHide = true;
        updateDefaultContext(this.mContext);
        this.mArgbEvaluator = new ArgbEvaluator();
        this.mRect = new Rect();
    }

    public void setView(LinearLayout linearLayout) {
        this.mContainer = linearLayout;
        this.mTextContainer = (RelativeLayout) this.mContainer.findViewById(R.id.text_container);
        this.mTipsView = (LockIconTipsView) this.mContainer.findViewById(R.id.tips);
        this.mIcon = (LockIcon) this.mContainer.findViewById(R.id.lock_icon);
        updateDisplaySize();
    }

    public View getIconView() {
        return this.mIcon;
    }

    public void setExpansion(float f, float f2) {
        if ((f != 0.0f || f2 != 1.0f) && f != f2) {
            setVerticalExpansion(f);
        }
        updateColor(f);
    }

    private void setVerticalExpansion(float f) {
        if (this.mContainer == null || this.mIcon == null) {
            return;
        }
        ObjectAnimator objectAnimator = this.mVerticalMoveAnim;
        if (objectAnimator != null && objectAnimator.isRunning()) {
            this.mVerticalMoveAnim.cancel();
        }
        this.mTextContainer.setTranslationY((1.0f - f) * this.mDistanceY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateColor(float f) {
        int blendColor;
        int colorInBouncer;
        LockIcon lockIcon = this.mIcon;
        if (lockIcon == null || (blendColor = lockIcon.getBlendColor()) == (colorInBouncer = this.mIcon.getColorInBouncer()) || !KeyguardFeatureOption.isKeyguardIconShouldTint() || this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
            return;
        }
        this.mIcon.setColorFilter(new PorterDuffColorFilter(((Integer) this.mArgbEvaluator.evaluate(1.0f - f, Integer.valueOf(blendColor), Integer.valueOf(colorInBouncer))).intValue(), PorterDuff.Mode.SRC_ATOP));
    }

    public void setBouncerVisible(boolean z) {
        startFastMovingAnim(z);
    }

    private void startFastMovingAnim(boolean z) {
        if (this.mTextContainer == null) {
            return;
        }
        boolean z2 = false;
        ObjectAnimator objectAnimator = this.mVerticalMoveAnim;
        if (objectAnimator != null && objectAnimator.isRunning()) {
            z2 = true;
        }
        KgdLogUtil.normal(TAG, "startFastMovingAnim, isBouncer=" + z + ", isRunning=" + z2);
        if (z) {
            if (this.mTextContainer.getTranslationY() != this.mDistanceY || (z2 && this.mTextContainer.getTranslationY() == this.mDistanceY)) {
                startAnimatorTranslationY(this.mTextContainer, 0.0f, this.mDistanceY);
                return;
            }
            return;
        }
        if (this.mTextContainer.getTranslationY() != 0.0f || (z2 && this.mTextContainer.getTranslationY() == 0.0f)) {
            startAnimatorTranslationY(this.mTextContainer, this.mDistanceY, 0.0f);
        }
    }

    private void startAnimatorTranslationY(View view, float f, final float f2) {
        ObjectAnimator objectAnimator = this.mVerticalMoveAnim;
        if (objectAnimator != null && objectAnimator.isRunning()) {
            KgdLogUtil.normal(TAG, "fast moving anim is running, reverse");
            this.mVerticalMoveAnim.reverse();
            return;
        }
        KgdLogUtil.normal(TAG, "startAnimatorTranslationY, startY=" + f + ", endY=" + f2);
        if (!this.mUpdateMonitor.isScreenOn() || !this.mUpdateMonitor.isKeyguardVisible() || this.mIcon.getVisibility() != 0) {
            view.setTranslationY(f2);
            return;
        }
        this.mVerticalMoveAnim = ObjectAnimator.ofFloat(view, "translationY", f, f2);
        this.mVerticalMoveAnim.setDuration(200L);
        this.mVerticalMoveAnim.setInterpolator(new LinearInterpolator());
        this.mVerticalMoveAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.helper.LockIconHelper.1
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
                LockIconHelper lockIconHelper = LockIconHelper.this;
                lockIconHelper.updateColor(f2 == lockIconHelper.mDistanceY ? 0.0f : 1.0f);
            }
        });
        this.mVerticalMoveAnim.start();
    }

    public void showTips(final String str) {
        KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$LockIconHelper$oFeAPXcb4QETj8JO3IZ19OYQ3dw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showTips$1$LockIconHelper(str);
            }
        });
    }

    public /* synthetic */ void lambda$showTips$1$LockIconHelper(String str) {
        if (str == null || this.mTipsView == null) {
            return;
        }
        if (this.mUpdateMonitor.isBouncer() && !this.mUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
            KgdLogUtil.normal(TAG, "showTips, in bouncer, don't show tips");
            return;
        }
        AnimatorSet animatorSet = this.mShowTipsAnimSet;
        if (animatorSet != null && animatorSet.isRunning()) {
            KgdLogUtil.normal(TAG, "showTips, show tips animation is running");
            return;
        }
        if (!this.mAnimHide && str.equals(this.mTipsView.getText())) {
            KgdLogUtil.normal(TAG, "showTips, not hide and have same text");
            return;
        }
        AnimatorSet animatorSet2 = this.mHideTipsAnimSet;
        if (animatorSet2 != null && animatorSet2.isRunning()) {
            KgdLogUtil.normal(TAG, "showTips, hide tips animation is running");
            this.mHideTipsAnimSet.end();
        }
        KgdLogUtil.normal(TAG, "showTips, text=" + str);
        this.mTipsView.setText(str);
        this.mTranslationX = this.mTipsView.getTextWidth() / 2;
        if (!this.mUpdateMonitor.isScreenOn() || !this.mUpdateMonitor.isKeyguardVisible() || this.mUpdateMonitor.isKeyguardGoingAway()) {
            this.mIcon.setTranslationX(-this.mTranslationX);
            this.mTipsView.setTranslationX(-this.mTranslationX);
            this.mTipsView.setAlpha(1.0f);
            LockIconTipsView lockIconTipsView = this.mTipsView;
            lockIconTipsView.setClipWidth(lockIconTipsView.getTextWidth());
            this.mTipsView.invalidate();
            this.mAnimHide = false;
            return;
        }
        this.mHorizontalIconMoveAnim = ObjectAnimator.ofFloat(this.mIcon, "translationX", 0.0f, -this.mTranslationX);
        this.mHorizontalIconMoveAnim.setDuration(300L);
        this.mHorizontalIconMoveAnim.setInterpolator(new LinearInterpolator());
        this.mHorizontalTipsMoveAnim = ObjectAnimator.ofFloat(this.mTipsView, "translationX", 0.0f, -this.mTranslationX);
        this.mHorizontalTipsMoveAnim.setDuration(300L);
        this.mHorizontalTipsMoveAnim.setInterpolator(new LinearInterpolator());
        this.mTipsAlphaAnim = ObjectAnimator.ofFloat(this.mTipsView, "alpha", 0.0f, 1.0f);
        this.mTipsAlphaAnim.setDuration(400L);
        this.mTipsAlphaAnim.setInterpolator(new AccelerateInterpolator());
        this.mTipsClipAnim = ValueAnimator.ofInt(0, this.mTipsView.getTextWidth());
        this.mTipsClipAnim.setDuration(400L);
        this.mTipsClipAnim.setInterpolator(new AccelerateInterpolator());
        this.mTipsClipAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$LockIconHelper$hzRrZdOcyMB3V-q8-IJidPp_p1c
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$null$0$LockIconHelper(valueAnimator);
            }
        });
        this.mShowTipsAnimSet = new AnimatorSet();
        this.mShowTipsAnimSet.playTogether(this.mHorizontalIconMoveAnim, this.mHorizontalTipsMoveAnim, this.mTipsAlphaAnim, this.mTipsClipAnim);
        this.mShowTipsAnimSet.start();
        this.mAnimHide = false;
    }

    public /* synthetic */ void lambda$null$0$LockIconHelper(ValueAnimator valueAnimator) {
        this.mTipsView.setClipWidth(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.mTipsView.invalidate();
    }

    public void hideTips() {
        KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$LockIconHelper$9RAyZRQharxg_Pn2rJlyHh1TpSc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$hideTips$2$LockIconHelper();
            }
        });
    }

    public /* synthetic */ void lambda$hideTips$2$LockIconHelper() {
        if (this.mAnimHide) {
            KgdLogUtil.normal(TAG, "hideTips, tips is hided");
            return;
        }
        AnimatorSet animatorSet = this.mHideTipsAnimSet;
        if (animatorSet != null && animatorSet.isRunning()) {
            KgdLogUtil.normal(TAG, "hideTips, hide tips animation is running");
            return;
        }
        AnimatorSet animatorSet2 = this.mShowTipsAnimSet;
        if (animatorSet2 != null && animatorSet2.isRunning()) {
            this.mShowTipsAnimSet.reverse();
            this.mAnimHide = true;
            KgdLogUtil.normal(TAG, "hideTips, show tips animation is running, reverse");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("hideTips, TranslationX=");
        sb.append(this.mTranslationX);
        sb.append(", !mUpdateMonitor.isScreenOn() = ");
        sb.append(!this.mUpdateMonitor.isScreenOn());
        sb.append(", !mUpdateMonitor.isKeyguardVisible() = ");
        sb.append(!this.mUpdateMonitor.isKeyguardVisible());
        KgdLogUtil.normal(TAG, sb.toString());
        if (!this.mUpdateMonitor.isScreenOn() || !this.mUpdateMonitor.isKeyguardVisible() || this.mUpdateMonitor.isKeyguardGoingAway()) {
            this.mIcon.setTranslationX(0.0f);
            this.mTipsView.setTranslationX(0.0f);
            this.mTipsView.setAlpha(0.0f);
            this.mTipsView.setClipWidth(0);
            this.mTipsView.reset();
            this.mTipsView.invalidate();
            this.mAnimHide = true;
            return;
        }
        this.mHorizontalIconMoveAnim = ObjectAnimator.ofFloat(this.mIcon, "translationX", -this.mTranslationX, 0.0f);
        this.mHorizontalIconMoveAnim.setDuration(TIPS_DISAPPEAR_DURATION);
        this.mHorizontalIconMoveAnim.setInterpolator(new LinearInterpolator());
        this.mHorizontalTipsMoveAnim = ObjectAnimator.ofFloat(this.mTipsView, "translationX", -this.mTranslationX, 0.0f);
        this.mHorizontalTipsMoveAnim.setDuration(TIPS_DISAPPEAR_DURATION);
        this.mHorizontalTipsMoveAnim.setInterpolator(new LinearInterpolator());
        this.mTipsAlphaAnim = ObjectAnimator.ofFloat(this.mTipsView, "alpha", 1.0f, 0.0f);
        this.mTipsAlphaAnim.setDuration(TIPS_DISAPPEAR_DURATION);
        this.mTipsAlphaAnim.setInterpolator(new LinearInterpolator());
        this.mTipsClipAnim = ValueAnimator.ofInt(-this.mTipsView.getTextWidth(), 0);
        this.mTipsClipAnim.setDuration(TIPS_DISAPPEAR_DURATION);
        this.mTipsClipAnim.setInterpolator(new LinearInterpolator());
        this.mTipsClipAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.helper.LockIconHelper.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                LockIconHelper.this.mTipsView.setClipWidth(-((Integer) valueAnimator.getAnimatedValue()).intValue());
                LockIconHelper.this.mTipsView.invalidate();
            }
        });
        this.mTipsClipAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.helper.LockIconHelper.3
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
                LockIconHelper.this.mTipsView.reset();
            }
        });
        this.mHideTipsAnimSet = new AnimatorSet();
        this.mHideTipsAnimSet.playTogether(this.mHorizontalIconMoveAnim, this.mHorizontalTipsMoveAnim, this.mTipsAlphaAnim, this.mTipsClipAnim);
        this.mHideTipsAnimSet.start();
        this.mAnimHide = true;
    }

    public ColorAnimationDrawable.Options getAnimationOptions(int i, int i2, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6) {
        if (z4 && !z2 && !z6) {
            return null;
        }
        boolean z7 = i != 3 && i2 == 3;
        boolean z8 = i != 1 && i2 == 1;
        boolean z9 = i == 1 && i2 == 0;
        boolean z10 = i != 4 && i2 == 4;
        StringBuilder sb = new StringBuilder();
        sb.append("getAnimationRes, isError=");
        sb.append(z7);
        sb.append(", isFaceAuthSucceed=");
        sb.append(this.mUpdateMonitor.isFaceAuthSucceed());
        sb.append(", isBiometricAuthSucceeded=");
        sb.append(this.mUpdateMonitor.isBiometricAuthenticationSucceeded());
        sb.append(", justUnlocked=");
        sb.append(z8);
        sb.append(", justLocked=");
        sb.append(z9);
        sb.append(", isFailed=");
        sb.append(z10);
        sb.append(", isFaceDetecting=");
        sb.append(i2 == 2);
        KgdLogUtil.normal(TAG, sb.toString());
        if (z7) {
            return getColorAnimationDrawableOptions(1);
        }
        if (z10) {
            return getColorAnimationDrawableOptions(2);
        }
        if (z8) {
            if (!this.mUpdateMonitor.isBiometricAuthenticationSucceeded() || (this.mUpdateMonitor.isFaceAuthSucceed() && !KeyguardFeatureOption.isSupportMotorHardWare() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard())) {
                return getColorAnimationDrawableOptions(3);
            }
        } else {
            if (z9) {
                ColorAnimationDrawable.Options colorAnimationDrawableOptions = getColorAnimationDrawableOptions(4);
                if (colorAnimationDrawableOptions != null) {
                    return colorAnimationDrawableOptions;
                }
                KgdLogUtil.normal(TAG, "locked anim is null, load the unlock anim in reverse");
                return getColorAnimationDrawableOptions(3, true);
            }
            if (i2 == 2) {
                return getColorAnimationDrawableOptions(5);
            }
        }
        return null;
    }

    public Drawable getIconForState(int i) {
        int i2 = R.drawable.padlock_unlock_anim_0;
        if (i != 0) {
            if (i != 1) {
                if (i == 2) {
                    i2 = R.drawable.faceunlock_detecting_anim_0;
                } else if (i != 3) {
                    if (i != 4) {
                        throw new IllegalArgumentException();
                    }
                    i2 = R.drawable.faceunlock_failed_anim_0;
                }
            } else {
                if (getColorAnimationDrawableOptions(4) == null) {
                    if (getColorAnimationDrawableOptions(3) != null) {
                        return getMaxFrameDrawable(this.mDefaultContext, 3);
                    }
                    return null;
                }
                i2 = R.drawable.padlock_lock_anim_0;
            }
        }
        return this.mDefaultContext.getDrawable(i2);
    }

    private Drawable getMaxFrameDrawable(Context context, int i) {
        ColorAnimationDrawable.Options colorAnimationDrawableOptions = getColorAnimationDrawableOptions(i);
        if (colorAnimationDrawableOptions != null) {
            Resources resources = context.getResources();
            String packageName = context.getPackageName();
            String name = colorAnimationDrawableOptions.getName();
            int frames = colorAnimationDrawableOptions.getFrames() - 1;
            int identifier = resources.getIdentifier(name + '_' + frames, "drawable", packageName);
            if (identifier > 0) {
                return resources.getDrawable(identifier, null);
            }
            KgdLogUtil.normal(TAG, "cannot find drawable " + name + '_' + frames);
        }
        return null;
    }

    public ColorAnimationDrawable getTransitionAnimation(int i) {
        ColorAnimationDrawable.Options colorAnimationDrawableOptions;
        if (i == 6) {
            colorAnimationDrawableOptions = getColorAnimationDrawableOptions(6);
        } else if (i != 7) {
            colorAnimationDrawableOptions = null;
        } else {
            colorAnimationDrawableOptions = getColorAnimationDrawableOptions(7);
            if (colorAnimationDrawableOptions == null) {
                KgdLogUtil.normal(TAG, "padlock to face anim is null, load the face to padlock anim in reverse");
                colorAnimationDrawableOptions = getColorAnimationDrawableOptions(6, true);
            }
        }
        if (colorAnimationDrawableOptions != null) {
            return new ColorAnimationDrawable(this.mDefaultContext, colorAnimationDrawableOptions);
        }
        return null;
    }

    private ColorAnimationDrawable.Options getColorAnimationDrawableOptions(int i) {
        return getColorAnimationDrawableOptions(i, false);
    }

    private ColorAnimationDrawable.Options getColorAnimationDrawableOptions(int i, boolean z) {
        int i2;
        int i3;
        String str;
        String string;
        int integer;
        int integer2;
        boolean z2 = true;
        switch (i) {
            case 1:
            default:
                i2 = -1;
                i3 = -1;
                str = null;
                break;
            case 2:
                string = this.mContext.getResources().getString(R.string.kgd_faceunlock_failed_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_failed_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_failed_anim_rate);
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
            case 3:
                string = this.mContext.getResources().getString(R.string.kgd_padlock_unlock_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_padlock_unlock_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_padlock_unlock_anim_rate);
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
            case 4:
                string = this.mContext.getResources().getString(R.string.kgd_padlock_lock_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_padlock_lock_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_padlock_lock_anim_rate);
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
            case 5:
                string = this.mContext.getResources().getString(R.string.kgd_faceunlock_detecting_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_detecting_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_detecting_anim_rate);
                z2 = false;
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
            case 6:
                string = this.mContext.getResources().getString(R.string.kgd_faceunlock_face_to_padlock_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_face_to_padlock_anim_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_face_to_padlock_anim_anim_rate);
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
            case 7:
                string = this.mContext.getResources().getString(R.string.kgd_faceunlock_padlock_to_face_anim_name);
                integer = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_padlock_to_face_anim_anim_frames);
                integer2 = this.mContext.getResources().getInteger(R.integer.kgd_faceunlock_padlock_to_face_anim_anim_rate);
                i3 = integer2;
                str = string;
                i2 = integer;
                break;
        }
        boolean z3 = z2;
        if (str == null || i2 < 0 || i3 < 0) {
            return null;
        }
        return new ColorAnimationDrawable.Options(str, i2, i3, z3, z);
    }

    public ColorAnimationDrawable getFaceDetectingAnim() {
        ColorAnimationDrawable.Options colorAnimationDrawableOptions = getColorAnimationDrawableOptions(5);
        KgdLogUtil.normal(TAG, "densityDpi=" + this.mDefaultContext.getResources().getConfiguration().densityDpi);
        return new ColorAnimationDrawable(this.mDefaultContext, colorAnimationDrawableOptions);
    }

    public void updateDarkTint(ColorFilter colorFilter) {
        LockIconTipsView lockIconTipsView = this.mTipsView;
        if (lockIconTipsView != null) {
            lockIconTipsView.updateTextColor(colorFilter);
        }
    }

    public void setViewMediatorCallback(ViewMediatorCallback viewMediatorCallback) {
        this.mKeyguardViewMediatorCallback = viewMediatorCallback;
    }

    public void onClickLockIcon(LockIcon lockIcon) {
        lockIcon.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$LockIconHelper$xhImS-Icz4yzo-jPoZpMmKmn2t0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onClickLockIcon$3$LockIconHelper(view);
            }
        });
        lockIcon.setClickable(true);
    }

    public /* synthetic */ void lambda$onClickLockIcon$3$LockIconHelper(View view) {
        KgdLogUtil.normal(TAG, "call onClickLockIcon");
        if (this.mUpdateMonitor.isUnlockWithFacePossible(KeyguardUpdateMonitor.getCurrentUser()) && KeyguardFaceUnlockHelper.getInstance(this.mContext).canExecuteFaceUnlock(2)) {
            KgdLogUtil.normal(TAG, "onClickLockIcon startListeningForFaceUnlock");
            this.mUpdateMonitor.startListeningForFaceUnlock(2);
        } else if (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isDismissKeyguardByPressedLockIcon()) {
            KgdLogUtil.normal(TAG, "onClickLockIcon dismissKeyguard");
            ViewMediatorCallback viewMediatorCallback = this.mKeyguardViewMediatorCallback;
            if (viewMediatorCallback != null) {
                viewMediatorCallback.dismissKeyguard();
            }
        } else {
            this.mUpdateMonitor.getKeyguardUpdateMonitorExt().processLockWhenTrustEnable(1);
        }
        ViewMediatorCallback viewMediatorCallback2 = this.mKeyguardViewMediatorCallback;
        if (viewMediatorCallback2 != null) {
            viewMediatorCallback2.userActivity();
        }
    }

    public Context getDefaultContext() {
        return this.mDefaultContext;
    }

    public void updateDefaultContext(Context context) {
        this.mDefaultContext = KeyguardUtils.updateDisplayConfiguration(context);
    }

    public void updateDisplaySize() {
        LinearLayout.LayoutParams layoutParams;
        ViewGroup.LayoutParams layoutParams2;
        hideTips();
        LockIcon lockIcon = this.mIcon;
        if (lockIcon != null && (layoutParams2 = lockIcon.getLayoutParams()) != null) {
            layoutParams2.width = this.mDefaultContext.getResources().getDimensionPixelSize(R.dimen.keyguard_lock_width);
            layoutParams2.height = this.mDefaultContext.getResources().getDimensionPixelSize(R.dimen.keyguard_lock_height);
            this.mIcon.setLayoutParams(layoutParams2);
            int dimensionPixelSize = this.mDefaultContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
            int iMax = Math.max(0, (KeyguardUtils.getKeyguardUtils(this.mDefaultContext).getRealScreenWidth() - layoutParams2.width) / 2);
            this.mRect.set(iMax, dimensionPixelSize, layoutParams2.width + iMax, layoutParams2.height + dimensionPixelSize);
        }
        RelativeLayout relativeLayout = this.mTextContainer;
        if (relativeLayout != null && (layoutParams = (LinearLayout.LayoutParams) relativeLayout.getLayoutParams()) != null) {
            layoutParams.topMargin = this.mDefaultContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
            this.mTextContainer.setLayoutParams(layoutParams);
        }
        LockIconTipsView lockIconTipsView = this.mTipsView;
        if (lockIconTipsView != null) {
            lockIconTipsView.updateDisplaySize();
        }
        this.mDistanceY = this.mDefaultContext.getResources().getDimension(R.dimen.keyguard_lock_icon_moving_distance_height);
    }

    public Rect getLockIconRect() {
        return this.mRect;
    }
}
