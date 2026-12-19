package com.android.keyguard.base;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.net.URISyntaxException;

/* JADX INFO: loaded from: classes.dex */
public class ColorKeyguardCtrl implements IKeyguardCtrl {
    private static final float ANIMATION_HALF_INTERPOLATION = 0.5f;
    private static final int FADE_OUT_ANIM_DURATION = 200;
    private static final int SHOW_SECURITY_REASON_BY_FACEUNLOCK_EVENT = 3;
    private static final int SHOW_SECURITY_REASON_BY_FINGERPRINT_EVENT = 2;
    private static final int SHOW_SECURITY_REASON_BY_TOUCH_EVENT = 1;
    private static final int SHOW_SECURITY_REASON_FOR_FBE = 4;
    private static final int SHOW_SECURITY_REASON_IGNORE = 0;
    private static final String TAG = "ColorKeyguardCtrl";
    private static final float VIEW_OPAQUE = 1.0f;
    private static final int ZOOM_IN_ANIM_DURATION = 1000;
    private Drawable mBackground;
    private int mBackgroundId;
    private int mContentViewId;
    protected final Context mContext;
    private AnimatorSet mFadeOutAnimatorSet;
    private HostCallback mHostCallback;
    private KeyguardUtils mKeyguardUtils;
    private FrameLayout.LayoutParams mLockViewLayoutParam;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private View mView;
    private AnimatorSet mZoomInAnimSet;
    private Interpolator mFadeInterpolator = new DecelerateInterpolator();
    private Interpolator mZoomInterpolator = new Interpolator() { // from class: com.android.keyguard.base.ColorKeyguardCtrl.1
        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float f) {
            double dCos;
            if (f < 0.5f) {
                dCos = Math.cos(((double) (f + 1.0f)) * 3.141592653589793d);
            } else {
                dCos = Math.cos(((double) f) * 3.141592653589793d);
            }
            return (float) (dCos + 1.0d);
        }
    };
    private KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);

    public boolean checkNeedsChangeWallpaper(boolean z) {
        return false;
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void checkNeedsInput() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void cleanUp() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void dismiss() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void endMoving(float f, int i) {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void handleMoving(float f, int i) {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void hide() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public boolean inNotificationArea(MotionEvent motionEvent) {
        return false;
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public int keygaurdType() {
        return 2;
    }

    public void onFinishInflate() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onFinishedWakingUp() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onFirstPointerUp() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onStartedGoingToSleep() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onSystemRebooted() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void readyMoving(int i) {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void setKeyguardVisibility(int i) {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void setOccluded(boolean z) {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void show() {
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void verifyUnlock() {
    }

    public ColorKeyguardCtrl(Context context) {
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mKeyguardUtils = KeyguardUtils.getKeyguardUtils(context);
    }

    public Context getContext() {
        return this.mContext;
    }

    public View findViewById(int i) {
        View view = this.mView;
        if (view != null) {
            return view.findViewById(i);
        }
        return null;
    }

    public Resources getResources() {
        Context context = this.mContext;
        if (context != null) {
            return context.getResources();
        }
        return null;
    }

    public void setContentView(int i) {
        this.mContentViewId = i;
    }

    public void setContentView(View view) {
        this.mView = view;
    }

    public void setBackground(int i) {
        this.mBackgroundId = i;
    }

    public void setBackground(Drawable drawable) {
        this.mBackground = drawable;
    }

    public void onVisibilityChanged(int i) {
        this.mView.setVisibility(i);
    }

    public void deliverIntent(Intent intent) {
        HostCallback hostCallback = this.mHostCallback;
        if (hostCallback != null) {
            hostCallback.deliverIntent(intent, null);
        }
    }

    public void keyguardDone(int i) {
        KgdLogUtil.normal(TAG, "keyguardDone actionAfterKeyguardDonec = " + i);
        HostCallback hostCallback = this.mHostCallback;
        if (hostCallback != null) {
            hostCallback.keyguardDone(true, i);
        }
    }

    public void initLayoutParam() {
        this.mLockViewLayoutParam = new FrameLayout.LayoutParams(this.mKeyguardUtils.getRealScreenWidth(), this.mKeyguardUtils.getRealScreenHeight());
        this.mLockViewLayoutParam.gravity = 80;
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public int beInflated(Context context, ViewGroup viewGroup, int i) {
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(getContext());
        KgdLogUtil.normal(TAG, "beInflated mContentViewId  = " + this.mContentViewId);
        int i2 = this.mContentViewId;
        if (i2 != 0) {
            this.mView = layoutInflaterFrom.inflate(i2, viewGroup, false);
        }
        initLayoutParam();
        viewGroup.addView(this.mView, this.mLockViewLayoutParam);
        onFinishInflate();
        checkStatusBarClockVisibility(false);
        return 0;
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public View getExactLockView() {
        return this.mView;
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public KeyguardUpdateMonitorCallback getKeyguardUpdateMonitorCallback() {
        return new KeyguardUpdateMonitorCallback();
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void setHostCallback(HostCallback hostCallback) {
        this.mHostCallback = hostCallback;
    }

    public boolean isVisible() {
        View view = this.mView;
        if (view != null) {
            return view.getVisibility() == 0 && this.mView.isShown();
        }
        KgdLogUtil.wraning(TAG, "isVisible return false as mView == null");
        return false;
    }

    public void doErrorAnim(int i) {
        zoomInAnim(i);
    }

    public void doDismissNormalAnim() {
        fadeOutAnim();
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onFingerprintEvent(int i, int i2) {
        if (i > 0) {
            KgdLogUtil.normal(TAG, "onFingerprintEvent Fingerprint unLock failed, failedCount = " + i + ", failedReason = " + i2);
            if (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().shouldStayInNormalKgd(i, i2)) {
                if (this.mView == null || !isVisible()) {
                    return;
                }
                doErrorAnim(1000);
                return;
            }
            if (isVisible()) {
                onRemoveWhenDouble(i2 == 100 ? 3 : 2);
            }
        }
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onRemoveWhenDouble() {
        onRemoveWhenDouble(0);
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onRemoveWhenDouble(int i) {
        KgdLogUtil.normal(TAG, "onRemoveWhenDouble reason = " + i);
        if (hasSecurityKeyguard()) {
            doDismissNormalAnim();
        } else {
            KgdLogUtil.wraning(TAG, "onRemoveWhenDouble something wrong must happened,so SecurityKeyguard is null ");
        }
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onScreenTurnedOff() {
        AnimatorSet animatorSet = this.mFadeOutAnimatorSet;
        if (animatorSet != null) {
            animatorSet.end();
        }
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void onScreenTurnedOn() {
        AnimatorSet animatorSet = this.mFadeOutAnimatorSet;
        if (animatorSet != null && animatorSet.isRunning()) {
            KgdLogUtil.normal(TAG, "onScreenTurnedOn  mFadeOutAnimatorSet isRunning, cancel!");
            this.mFadeOutAnimatorSet.cancel();
        }
        resetState();
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void reset() {
        KgdLogUtil.normal(TAG, "reset");
        AnimatorSet animatorSet = this.mFadeOutAnimatorSet;
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        resetState();
    }

    private void resetState() {
        KgdLogUtil.normal(TAG, "reset default operation");
        if (this.mView != null) {
            onVisibilityChanged(0);
            checkStatusBarClockVisibility(false);
        }
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public Drawable getExtraWallpaper() {
        if (this.mBackgroundId != 0 && getResources() != null) {
            return getResources().getDrawable(this.mBackgroundId);
        }
        Drawable drawable = this.mBackground;
        if (drawable != null) {
            return drawable;
        }
        return null;
    }

    public static int getActionFromCpName(ComponentName componentName) {
        if (componentName == null) {
            return 0;
        }
        if (componentNameEqual(KeyguardUtils.DAIL_INTENT, componentName) || componentNameEqual(KeyguardUtils.DAIL_INTENT_MR2, componentName)) {
            return 1;
        }
        if (componentNameEqual(KeyguardUtils.MESSAGE_INTENT, componentName)) {
            return 3;
        }
        return componentNameEqual(KeyguardUtils.CAMERA_INTENT_OPPO, componentName) ? 4 : 100;
    }

    private static boolean componentNameEqual(String str, ComponentName componentName) {
        try {
            ComponentName component = Intent.parseUri(str, 0).getComponent();
            return component.getClassName().equals(componentName.getClassName()) && component.getPackageName().equals(componentName.getPackageName());
        } catch (NullPointerException unused) {
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }

    private void zoomInAnim(int i) {
        if (this.mView == null) {
            KgdLogUtil.wraning(TAG, "zoomInAnim disable as mView == null");
            return;
        }
        if (this.mZoomInAnimSet == null) {
            this.mZoomInAnimSet = new AnimatorSet();
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mView, "scaleX", 1.0f, 1.03f);
            objectAnimatorOfFloat.setInterpolator(this.mZoomInterpolator);
            long j = i;
            objectAnimatorOfFloat.setDuration(j);
            ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this.mView, "scaleY", 1.0f, 1.03f);
            objectAnimatorOfFloat2.setInterpolator(this.mZoomInterpolator);
            objectAnimatorOfFloat2.setDuration(j);
            this.mZoomInAnimSet.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        }
        if (this.mZoomInAnimSet.isStarted()) {
            return;
        }
        this.mZoomInAnimSet.start();
    }

    private void fadeOutAnim() {
        if (this.mView == null) {
            KgdLogUtil.wraning(TAG, "fadeOutAnim disable as mView == null");
            return;
        }
        if (this.mFadeOutAnimatorSet == null) {
            this.mFadeOutAnimatorSet = new AnimatorSet();
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mView, "scaleX", 1.0f, 1.03f);
            objectAnimatorOfFloat.setInterpolator(this.mFadeInterpolator);
            objectAnimatorOfFloat.setDuration(200L);
            ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this.mView, "scaleY", 1.0f, 1.03f);
            objectAnimatorOfFloat2.setInterpolator(this.mFadeInterpolator);
            objectAnimatorOfFloat2.setDuration(200L);
            ObjectAnimator objectAnimatorOfFloat3 = ObjectAnimator.ofFloat(this.mView, "alpha", 1.0f, 0.0f);
            objectAnimatorOfFloat3.setInterpolator(this.mFadeInterpolator);
            objectAnimatorOfFloat3.setDuration(200L);
            this.mFadeOutAnimatorSet.addListener(new Animator.AnimatorListener() { // from class: com.android.keyguard.base.ColorKeyguardCtrl.2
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
                    ColorKeyguardCtrl.this.mView.setAlpha(1.0f);
                    ColorKeyguardCtrl.this.mView.setScaleX(1.0f);
                    ColorKeyguardCtrl.this.mView.setScaleY(1.0f);
                    ColorKeyguardCtrl.this.onVisibilityChanged(8);
                    ColorKeyguardCtrl.this.checkStatusBarClockVisibility(true);
                }
            });
            this.mFadeOutAnimatorSet.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2, objectAnimatorOfFloat3);
        }
        if (this.mFadeOutAnimatorSet.isStarted()) {
            return;
        }
        this.mFadeOutAnimatorSet.start();
    }

    public void checkStatusBarClockVisibility(boolean z) {
        View view = this.mView;
        if (view != null) {
            if (z) {
                view.setSystemUiVisibility(view.getSystemUiVisibility() & (-8388609));
            } else {
                view.setSystemUiVisibility(view.getSystemUiVisibility() | 8388608);
            }
        }
    }

    private boolean hasSecurityKeyguard() {
        return this.mKeyguardMonitor.isSecure();
    }

    @Override // com.android.keyguard.base.IKeyguardCtrl
    public void leatherOpen() {
        if (isVisible()) {
            onRemoveWhenDouble();
        }
    }
}
