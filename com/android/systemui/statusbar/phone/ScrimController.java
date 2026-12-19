package com.android.systemui.statusbar.phone;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.AlarmManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Trace;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.util.MathUtils;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import androidx.core.view.ViewCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.internal.graphics.ColorUtils;
import com.android.internal.util.function.TriConsumer;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.statusbar.ScrimView;
import com.android.systemui.statusbar.notification.stack.ViewState;
import com.android.systemui.util.AlarmTimeout;
import com.android.systemui.util.wakelock.DelayedWakeLock;
import com.android.systemui.util.wakelock.WakeLock;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class ScrimController implements ViewTreeObserver.OnPreDrawListener, ColorExtractor.OnColorsChangedListener, Dumpable {
    public static final long ANIMATION_DURATION = 220;
    public static final long ANIMATION_DURATION_LONG = 1000;
    private static final float FLOAT_DIFFERENCE = 1.0E-6f;
    public static final float GRADIENT_BEHIND_SCRIM_SHADE_ALPHA = 0.7f;
    public static final float GRADIENT_BOUNCER_SCRIM_ALPHA = 0.9f;
    public static final float GRADIENT_SCRIM_ALPHA = 0.0f;
    public static final float GRADIENT_SCRIM_ALPHA_BUSY = 0.9f;
    private static final float NOT_INITIALIZED = -1.0f;
    protected static final float SCRIM_BEHIND_ALPHA_KEYGUARD = 0.0f;
    private static final int TAG_END_ALPHA = 2131363081;
    static final int TAG_KEY_ANIM = 2131363080;
    private static final int TAG_START_ALPHA = 2131363082;
    public static final int VISIBILITY_FULLY_OPAQUE = 2;
    public static final int VISIBILITY_FULLY_TRANSPARENT = 0;
    public static final int VISIBILITY_SEMI_TRANSPARENT = 1;
    public static final float WAKE_SENSOR_SCRIM_ALPHA = 0.6f;
    protected boolean mAnimateChange;
    private long mAnimationDelay;
    private boolean mBackFromPictorial;
    private ColorExtractor.GradientColors mBehindScrimColors;
    private boolean mBlankScreen;
    private Runnable mBlankingTransitionRunnable;
    private Callback mCallback;
    private final SysuiColorExtractor mColorExtractor;
    private ColorExtractor.GradientColors mColors;
    private final Context mContext;
    private int mCurrentBehindTint;
    private int mCurrentInFrontTint;
    private boolean mDarkenWhileDragging;
    private boolean mDeferFinishedListener;
    private final DozeParameters mDozeParameters;
    private final Handler mHandler;
    private boolean mKeyguardOccluded;
    private final KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private boolean mNeedsDrawableColorUpdate;
    private Runnable mOnAnimationFinished;
    private Runnable mPendingFrameCallback;
    private boolean mScreenBlankingCallbackCalled;
    private boolean mScreenOn;
    protected final ScrimView mScrimBehind;
    protected float mScrimBehindAlpha;
    protected float mScrimBehindAlphaResValue;
    protected final ScrimView mScrimInFront;
    private final TriConsumer<ScrimState, Float, ColorExtractor.GradientColors> mScrimStateListener;
    private final Consumer<Integer> mScrimVisibleListener;
    private int mScrimsVisibility;
    private boolean mSlideHorizontal;
    private final AlarmTimeout mTimeTicker;
    private boolean mTracking;
    private final UnlockMethodCache mUnlockMethodCache;
    private boolean mUpdatePending;
    private final WakeLock mWakeLock;
    private boolean mWakeLockHeld;
    private boolean mWallpaperSupportsAmbientMode;
    private boolean mWallpaperVisibilityTimedOut;
    static final String TAG = "ScrimController";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);
    private ScrimState mState = ScrimState.UNINITIALIZED;
    protected float mScrimBehindAlphaKeyguard = 0.0f;
    private float mExpansionFraction = 1.0f;
    private boolean mExpansionAffectsAlpha = true;
    protected long mAnimationDuration = -1;
    private final Interpolator mInterpolator = new DecelerateInterpolator();
    private float mCurrentInFrontAlpha = -1.0f;
    private float mCurrentBehindAlpha = -1.0f;
    private final KeyguardVisibilityCallback mKeyguardVisibilityCallback = new KeyguardVisibilityCallback();

    public interface Callback {
        default void onCancelled() {
        }

        default void onDisplayBlanked() {
        }

        default void onFinished() {
        }

        default void onStart() {
        }

        default boolean shouldSkipScrimEffect() {
            return false;
        }

        default boolean shouldTimeoutWallpaper() {
            return false;
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface ScrimVisibility {
    }

    public void setCurrentUser(int i) {
    }

    public ScrimController(ScrimView scrimView, ScrimView scrimView2, TriConsumer<ScrimState, Float, ColorExtractor.GradientColors> triConsumer, Consumer<Integer> consumer, DozeParameters dozeParameters, AlarmManager alarmManager) {
        this.mScrimBehind = scrimView;
        this.mScrimInFront = scrimView2;
        this.mScrimStateListener = triConsumer;
        this.mScrimVisibleListener = consumer;
        this.mContext = scrimView.getContext();
        this.mUnlockMethodCache = UnlockMethodCache.getInstance(this.mContext);
        this.mDarkenWhileDragging = !this.mUnlockMethodCache.canSkipBouncer();
        this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mKeyguardVisibilityCallback);
        this.mScrimBehindAlphaResValue = this.mContext.getResources().getFloat(R.dimen.scrim_behind_alpha);
        this.mHandler = getHandler();
        this.mTimeTicker = new AlarmTimeout(alarmManager, new AlarmManager.OnAlarmListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$ZxOK9HbkOUnaEI0FKoidLb2saOY
            @Override // android.app.AlarmManager.OnAlarmListener
            public final void onAlarm() {
                this.f$0.onHideWallpaperTimeout();
            }
        }, "hide_aod_wallpaper", this.mHandler);
        this.mWakeLock = createWakeLock();
        this.mScrimBehindAlpha = this.mScrimBehindAlphaResValue;
        this.mDozeParameters = dozeParameters;
        this.mColorExtractor = (SysuiColorExtractor) Dependency.get(SysuiColorExtractor.class);
        this.mColorExtractor.addOnColorsChangedListener(this);
        this.mColors = this.mColorExtractor.getNeutralColors();
        this.mNeedsDrawableColorUpdate = true;
        ScrimState[] scrimStateArrValues = ScrimState.values();
        for (int i = 0; i < scrimStateArrValues.length; i++) {
            scrimStateArrValues[i].init(this.mScrimInFront, this.mScrimBehind, this.mDozeParameters);
            scrimStateArrValues[i].setScrimBehindAlphaKeyguard(this.mScrimBehindAlphaKeyguard);
        }
        this.mScrimBehind.setDefaultFocusHighlightEnabled(false);
        this.mScrimInFront.setDefaultFocusHighlightEnabled(false);
        updateScrims();
    }

    public void transitionTo(ScrimState scrimState) {
        transitionTo(scrimState, null);
    }

    public void transitionTo(ScrimState scrimState, Callback callback) {
        if (scrimState == this.mState) {
            if (callback == null || this.mCallback == callback) {
                return;
            }
            callback.onFinished();
            return;
        }
        if (scrimState == ScrimState.UNINITIALIZED) {
            throw new IllegalArgumentException("Cannot change to UNINITIALIZED.");
        }
        ScrimState scrimState2 = this.mState;
        this.mState = scrimState;
        Trace.traceCounter(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, "scrim_state", this.mState.getIndex());
        Callback callback2 = this.mCallback;
        if (callback2 != null) {
            callback2.onCancelled();
        }
        this.mCallback = callback;
        scrimState.prepare(scrimState2);
        this.mScreenBlankingCallbackCalled = false;
        this.mAnimationDelay = 0L;
        this.mBlankScreen = scrimState.getBlanksScreen();
        if (scrimState == ScrimState.UNLOCKED && KeyguardFakeAppLayer.getInstance(this.mContext).unlockWithoutTransition()) {
            this.mAnimationDuration = 0L;
            this.mAnimateChange = false;
            callback.onFinished();
        } else if (scrimState == ScrimState.KEYGUARD) {
            if (isBackFromPictorialStarted()) {
                this.mAnimateChange = false;
            }
        } else {
            this.mAnimateChange = scrimState.getAnimateChange();
            this.mAnimationDuration = scrimState.getAnimationDuration();
        }
        this.mCurrentInFrontTint = scrimState.getFrontTint();
        this.mCurrentBehindTint = scrimState.getBehindTint();
        this.mCurrentInFrontAlpha = scrimState.getFrontAlpha();
        this.mCurrentBehindAlpha = scrimState.getBehindAlpha();
        applyExpansionToAlpha();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "state:" + scrimState + " alpha:" + this.mCurrentBehindAlpha + "---" + scrimState.getBehindAlpha());
        this.mScrimInFront.setFocusable(scrimState.isLowPowerState() ^ true);
        this.mScrimBehind.setFocusable(scrimState.isLowPowerState() ^ true);
        Runnable runnable = this.mPendingFrameCallback;
        if (runnable != null) {
            this.mScrimBehind.removeCallbacks(runnable);
            this.mPendingFrameCallback = null;
        }
        if (this.mHandler.hasCallbacks(this.mBlankingTransitionRunnable)) {
            this.mHandler.removeCallbacks(this.mBlankingTransitionRunnable);
            this.mBlankingTransitionRunnable = null;
        }
        this.mNeedsDrawableColorUpdate = scrimState != ScrimState.BRIGHTNESS_MIRROR;
        if (this.mState.isLowPowerState()) {
            holdWakeLock();
        }
        this.mWallpaperVisibilityTimedOut = false;
        if (shouldFadeAwayWallpaper()) {
            this.mTimeTicker.schedule(this.mDozeParameters.getWallpaperAodDuration(), 1);
        } else {
            this.mTimeTicker.cancel();
        }
        if (this.mKeyguardUpdateMonitor.needsSlowUnlockTransition() && this.mState == ScrimState.UNLOCKED) {
            Log.d(TAG, "State changed to: " + scrimState + " SlowUnlockTransition");
            this.mScrimInFront.postOnAnimationDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$5DY8P9cXHTvbVZZOVB_VSCJUZk0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.scheduleUpdate();
                }
            }, 16L);
            this.mAnimationDelay = 100L;
        } else if ((!this.mDozeParameters.getAlwaysOn() && scrimState2 == ScrimState.AOD) || (this.mState == ScrimState.AOD && !this.mDozeParameters.getDisplayNeedsBlanking())) {
            Log.d(TAG, "State changed to: " + scrimState + " onPreDraw");
            onPreDraw();
        } else {
            Log.d(TAG, "State changed to: " + scrimState + " scheduleUpdate");
            scheduleUpdate();
        }
        dispatchScrimState(this.mScrimBehind.getViewAlpha());
    }

    private boolean shouldFadeAwayWallpaper() {
        Callback callback;
        if (!this.mWallpaperSupportsAmbientMode) {
            return false;
        }
        if (this.mState == ScrimState.AOD && this.mDozeParameters.getAlwaysOn()) {
            return true;
        }
        return this.mState == ScrimState.PULSING && (callback = this.mCallback) != null && callback.shouldTimeoutWallpaper();
    }

    public ScrimState getState() {
        return this.mState;
    }

    protected void setScrimBehindValues(float f) {
        this.mScrimBehindAlphaKeyguard = f;
        for (ScrimState scrimState : ScrimState.values()) {
            scrimState.setScrimBehindAlphaKeyguard(f);
        }
        scheduleUpdate();
    }

    public void onTrackingStarted() {
        this.mTracking = true;
        this.mDarkenWhileDragging = !this.mUnlockMethodCache.canSkipBouncer();
        StringBuilder sb = new StringBuilder();
        sb.append("onTrackingStarted : ");
        sb.append(!this.mKeyguardUpdateMonitor.isKeyguardVisible());
        KgdLogUtil.normal(TAG, sb.toString());
        if (this.mKeyguardUpdateMonitor.isKeyguardVisible()) {
            return;
        }
        setExpansionAffectsAlpha(true);
    }

    public void onExpandingFinished() {
        this.mTracking = false;
    }

    @VisibleForTesting
    protected void onHideWallpaperTimeout() {
        if (this.mState == ScrimState.AOD || this.mState == ScrimState.PULSING) {
            holdWakeLock();
            this.mWallpaperVisibilityTimedOut = true;
            this.mAnimateChange = true;
            this.mAnimationDuration = this.mDozeParameters.getWallpaperFadeOutDuration();
            scheduleUpdate();
        }
    }

    private void holdWakeLock() {
        if (this.mWakeLockHeld) {
            return;
        }
        WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null) {
            this.mWakeLockHeld = true;
            wakeLock.acquire(TAG);
        } else {
            Log.w(TAG, "Cannot hold wake lock, it has not been set yet");
        }
    }

    public void setPanelExpansion(float f) {
        if (this.mExpansionFraction != f) {
            this.mExpansionFraction = f;
            if ((this.mState == ScrimState.UNLOCKED || this.mState == ScrimState.KEYGUARD || this.mState == ScrimState.PULSING) && this.mExpansionAffectsAlpha) {
                applyExpansionToAlpha();
                if (this.mUpdatePending) {
                    return;
                }
                setOrAdaptCurrentAnimation(this.mScrimBehind);
                setOrAdaptCurrentAnimation(this.mScrimInFront);
                dispatchScrimState(this.mScrimBehind.getViewAlpha());
                if (this.mWallpaperVisibilityTimedOut) {
                    this.mWallpaperVisibilityTimedOut = false;
                    this.mTimeTicker.schedule(this.mDozeParameters.getWallpaperAodDuration(), 1);
                }
            }
        }
    }

    private void setOrAdaptCurrentAnimation(View view) {
        if (!isAnimating(view)) {
            updateScrimColor(view, getCurrentScrimAlpha(view), getCurrentScrimTint(view));
            return;
        }
        ValueAnimator valueAnimator = (ValueAnimator) view.getTag(R.id.scrim);
        float currentScrimAlpha = getCurrentScrimAlpha(view);
        view.setTag(R.id.scrim_alpha_start, Float.valueOf(((Float) view.getTag(R.id.scrim_alpha_start)).floatValue() + (currentScrimAlpha - ((Float) view.getTag(R.id.scrim_alpha_end)).floatValue())));
        view.setTag(R.id.scrim_alpha_end, Float.valueOf(currentScrimAlpha));
        valueAnimator.setCurrentPlayTime(valueAnimator.getCurrentPlayTime());
    }

    private void applyExpansionToAlpha() {
        Callback callback;
        if (this.mExpansionAffectsAlpha) {
            if (this.mState == ScrimState.UNLOCKED) {
                this.mCurrentBehindAlpha = ((ColorOSFeatureOption.isColorOSStyle() && (callback = this.mCallback) != null && callback.shouldSkipScrimEffect() && this.mKeyguardUpdateMonitor.isKeyguardOccluded()) ? 0.0f : (float) Math.pow(getInterpolatedFraction(), 0.800000011920929d)) * 0.7f;
                this.mCurrentInFrontAlpha = 0.0f;
                return;
            }
            if (this.mState == ScrimState.KEYGUARD || this.mState == ScrimState.PULSING) {
                float interpolatedFraction = getInterpolatedFraction();
                float behindAlpha = this.mState.getBehindAlpha();
                if (this.mSlideHorizontal) {
                    float f = this.mExpansionFraction;
                    this.mCurrentBehindAlpha = behindAlpha * (1.0f - f);
                    this.mCurrentInFrontAlpha = 0.0f;
                    interpolatedFraction = 1.0f - f;
                } else if (this.mDarkenWhileDragging) {
                    this.mCurrentBehindAlpha = MathUtils.lerp(0.9f, behindAlpha, interpolatedFraction);
                    this.mCurrentInFrontAlpha = 0.0f;
                } else {
                    this.mCurrentBehindAlpha = MathUtils.lerp(0.0f, behindAlpha, interpolatedFraction);
                    this.mCurrentInFrontAlpha = 0.0f;
                }
                this.mCurrentBehindTint = ColorUtils.blendARGB(ScrimState.BOUNCER.getBehindTint(), this.mState.getBehindTint(), interpolatedFraction);
            }
        }
    }

    public void setScrimBehindDrawable(Drawable drawable) {
        this.mScrimBehind.setDrawable(drawable);
    }

    public void setAodFrontScrimAlpha(float f) {
        if (this.mState == ScrimState.AOD && this.mDozeParameters.getAlwaysOn() && this.mCurrentInFrontAlpha != f) {
            this.mCurrentInFrontAlpha = f;
            updateScrims();
        }
        ScrimState scrimState = this.mState;
        ScrimState.AOD.setAodFrontScrimAlpha(f);
    }

    public void setWakeLockScreenSensorActive(boolean z) {
        for (ScrimState scrimState : ScrimState.values()) {
            scrimState.setWakeLockScreenSensorActive(z);
        }
        if (this.mState == ScrimState.PULSING) {
            float behindAlpha = this.mState.getBehindAlpha();
            if (Math.abs(this.mCurrentBehindAlpha - behindAlpha) > FLOAT_DIFFERENCE) {
                this.mCurrentBehindAlpha = behindAlpha;
                updateScrims();
            }
        }
    }

    protected void scheduleUpdate() {
        if (this.mUpdatePending) {
            return;
        }
        this.mScrimBehind.invalidate();
        this.mScrimBehind.getViewTreeObserver().addOnPreDrawListener(this);
        this.mUpdatePending = true;
    }

    protected void updateScrims() {
        if (this.mNeedsDrawableColorUpdate) {
            this.mNeedsDrawableColorUpdate = false;
            boolean z = (this.mScrimInFront.getViewAlpha() == 0.0f || this.mBlankScreen) ? false : true;
            boolean z2 = (this.mScrimBehind.getViewAlpha() == 0.0f || this.mBlankScreen) ? false : true;
            this.mScrimInFront.setColors(this.mColors, z);
            ScrimState state = getState();
            ScrimState scrimState = ScrimState.UNLOCKED;
            int i = ViewCompat.MEASURED_STATE_MASK;
            if (state == scrimState) {
                if (this.mBehindScrimColors == null) {
                    this.mBehindScrimColors = new ColorExtractor.GradientColors();
                }
                this.mBehindScrimColors.set(this.mColors);
                this.mBehindScrimColors.setMainColor(ViewCompat.MEASURED_STATE_MASK);
                this.mScrimBehind.setColors(this.mBehindScrimColors, z2);
            } else {
                this.mScrimBehind.setColors(this.mColors, z2);
            }
            if (!this.mColors.supportsDarkText()) {
                i = -1;
            }
            this.mScrimBehindAlpha = Math.max(this.mScrimBehindAlphaResValue, ColorUtils.calculateMinimumBackgroundAlpha(i, this.mColors.getMainColor(), 4.5f) / 255.0f);
            dispatchScrimState(this.mScrimBehind.getViewAlpha());
        }
        boolean z3 = (this.mState == ScrimState.AOD || this.mState == ScrimState.PULSING) && this.mWallpaperVisibilityTimedOut;
        boolean z4 = (this.mState == ScrimState.PULSING || this.mState == ScrimState.AOD) && this.mKeyguardOccluded;
        if (z3 || z4) {
            this.mCurrentBehindAlpha = 1.0f;
        }
        setScrimInFrontAlpha(this.mCurrentInFrontAlpha);
        setScrimBehindAlpha(this.mCurrentBehindAlpha);
        dispatchScrimsVisible();
    }

    private void dispatchScrimState(float f) {
        this.mScrimStateListener.accept(this.mState, Float.valueOf(f), this.mScrimInFront.getColors());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchScrimsVisible() {
        int i;
        if (this.mScrimInFront.getViewAlpha() == 1.0f || this.mScrimBehind.getViewAlpha() == 1.0f) {
            i = 2;
        } else {
            i = (this.mScrimInFront.getViewAlpha() == 0.0f && this.mScrimBehind.getViewAlpha() == 0.0f) ? 0 : 1;
        }
        if (this.mScrimsVisibility != i) {
            this.mScrimsVisibility = i;
            this.mScrimVisibleListener.accept(Integer.valueOf(i));
        }
    }

    private float getInterpolatedFraction() {
        float f = (this.mExpansionFraction * 1.2f) - 0.2f;
        if (f <= 0.0f) {
            return 0.0f;
        }
        return (float) (1.0d - ((1.0d - Math.cos(Math.pow(1.0f - f, 2.0d) * 3.141590118408203d)) * 0.5d));
    }

    private void setScrimBehindAlpha(float f) {
        setScrimAlpha(this.mScrimBehind, f);
    }

    private void setScrimInFrontAlpha(float f) {
        setScrimAlpha(this.mScrimInFront, f);
    }

    private void setScrimAlpha(ScrimView scrimView, float f) {
        if (f == 0.0f) {
            scrimView.setClickable(false);
        } else {
            scrimView.setClickable(this.mState != ScrimState.AOD);
        }
        updateScrim(scrimView, f);
    }

    private void updateScrimColor(View view, float f, int i) {
        float fMax = Math.max(0.0f, Math.min(1.0f, f));
        if (view instanceof ScrimView) {
            ScrimView scrimView = (ScrimView) view;
            Trace.traceCounter(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, view == this.mScrimInFront ? "front_scrim_alpha" : "back_scrim_alpha", (int) (255.0f * fMax));
            Trace.traceCounter(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, view == this.mScrimInFront ? "front_scrim_tint" : "back_scrim_tint", Color.alpha(i));
            scrimView.setTint(i);
            scrimView.setViewAlpha(fMax);
        } else {
            view.setAlpha(fMax);
        }
        dispatchScrimsVisible();
    }

    private void startScrimAnimation(final View view, float f) {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        final int tint = view instanceof ScrimView ? ((ScrimView) view).getTint() : 0;
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$ScrimController$RfJJyPt1cPl4hraLjBCUJgqPhOM
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$startScrimAnimation$0$ScrimController(view, tint, valueAnimator);
            }
        });
        valueAnimatorOfFloat.setInterpolator(this.mInterpolator);
        valueAnimatorOfFloat.setStartDelay(this.mAnimationDelay);
        valueAnimatorOfFloat.setDuration(this.mAnimationDuration);
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.ScrimController.1
            private Callback lastCallback;

            {
                this.lastCallback = ScrimController.this.mCallback;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ScrimController.this.onFinished(this.lastCallback);
                view.setTag(R.id.scrim, null);
                ScrimController.this.dispatchScrimsVisible();
                if (ScrimController.this.mDeferFinishedListener || ScrimController.this.mOnAnimationFinished == null) {
                    return;
                }
                ScrimController.this.mOnAnimationFinished.run();
                ScrimController.this.mOnAnimationFinished = null;
            }
        });
        view.setTag(R.id.scrim_alpha_start, Float.valueOf(f));
        view.setTag(R.id.scrim_alpha_end, Float.valueOf(getCurrentScrimAlpha(view)));
        view.setTag(R.id.scrim, valueAnimatorOfFloat);
        valueAnimatorOfFloat.start();
    }

    public /* synthetic */ void lambda$startScrimAnimation$0$ScrimController(View view, int i, ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) view.getTag(R.id.scrim_alpha_start)).floatValue();
        float fFloatValue2 = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        updateScrimColor(view, MathUtils.constrain(MathUtils.lerp(fFloatValue, getCurrentScrimAlpha(view), fFloatValue2), 0.0f, 1.0f), ColorUtils.blendARGB(i, getCurrentScrimTint(view), fFloatValue2));
        dispatchScrimsVisible();
    }

    private float getCurrentScrimAlpha(View view) {
        if (view == this.mScrimInFront) {
            return this.mCurrentInFrontAlpha;
        }
        if (view == this.mScrimBehind) {
            return this.mCurrentBehindAlpha;
        }
        throw new IllegalArgumentException("Unknown scrim view");
    }

    private int getCurrentScrimTint(View view) {
        if (view == this.mScrimInFront) {
            return this.mCurrentInFrontTint;
        }
        if (view == this.mScrimBehind) {
            return this.mCurrentBehindTint;
        }
        throw new IllegalArgumentException("Unknown scrim view");
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        this.mScrimBehind.getViewTreeObserver().removeOnPreDrawListener(this);
        this.mUpdatePending = false;
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onStart();
        }
        updateScrims();
        if (this.mOnAnimationFinished == null || isAnimating(this.mScrimInFront) || isAnimating(this.mScrimBehind)) {
            return true;
        }
        this.mOnAnimationFinished.run();
        this.mOnAnimationFinished = null;
        return true;
    }

    private void onFinished() {
        onFinished(this.mCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFinished(Callback callback) {
        if (this.mWakeLockHeld) {
            this.mWakeLock.release(TAG);
            this.mWakeLockHeld = false;
        }
        if (callback != null) {
            callback.onFinished();
            if (callback == this.mCallback) {
                this.mCallback = null;
            }
        }
        if (this.mState == ScrimState.UNLOCKED) {
            this.mCurrentInFrontTint = 0;
            this.mCurrentBehindTint = 0;
        }
    }

    private boolean isAnimating(View view) {
        return view.getTag(R.id.scrim) != null;
    }

    @VisibleForTesting
    void setOnAnimationFinished(Runnable runnable) {
        this.mOnAnimationFinished = runnable;
    }

    private void updateScrim(ScrimView scrimView, float f) {
        Callback callback;
        float viewAlpha = scrimView.getViewAlpha();
        ValueAnimator valueAnimator = (ValueAnimator) ViewState.getChildTag(scrimView, R.id.scrim);
        if (valueAnimator != null) {
            if (this.mAnimateChange) {
                this.mDeferFinishedListener = true;
            }
            cancelAnimator(valueAnimator);
            this.mDeferFinishedListener = false;
        }
        if (this.mPendingFrameCallback != null) {
            return;
        }
        if (this.mBlankScreen) {
            blankDisplay();
            return;
        }
        if (!this.mScreenBlankingCallbackCalled && (callback = this.mCallback) != null) {
            callback.onDisplayBlanked();
            this.mScreenBlankingCallbackCalled = true;
        }
        if (scrimView == this.mScrimBehind) {
            dispatchScrimState(f);
        }
        boolean z = f != viewAlpha;
        boolean z2 = scrimView.getTint() != getCurrentScrimTint(scrimView);
        if (z || z2) {
            if (this.mAnimateChange) {
                startScrimAnimation(scrimView, viewAlpha);
                return;
            }
            updateScrimColor(scrimView, f, getCurrentScrimTint(scrimView));
            onFinished();
            onBackFromPictorialFinished();
            return;
        }
        onFinished();
    }

    @VisibleForTesting
    protected void cancelAnimator(ValueAnimator valueAnimator) {
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
    }

    private void blankDisplay() {
        updateScrimColor(this.mScrimInFront, 1.0f, ViewCompat.MEASURED_STATE_MASK);
        this.mPendingFrameCallback = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$ScrimController$kDQtFE2BFSUNax7wJ8UgLaBZyEo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$blankDisplay$2$ScrimController();
            }
        };
        doOnTheNextFrame(this.mPendingFrameCallback);
    }

    public /* synthetic */ void lambda$blankDisplay$2$ScrimController() {
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onDisplayBlanked();
            this.mScreenBlankingCallbackCalled = true;
        }
        this.mBlankingTransitionRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$ScrimController$cAxAUEGwT5FnaJDX1pZOD4noICc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$1$ScrimController();
            }
        };
        int i = this.mScreenOn ? 32 : 500;
        if (DEBUG) {
            Log.d(TAG, "Fading out scrims with delay: " + i);
        }
        this.mHandler.postDelayed(this.mBlankingTransitionRunnable, i);
    }

    public /* synthetic */ void lambda$null$1$ScrimController() {
        this.mBlankingTransitionRunnable = null;
        this.mPendingFrameCallback = null;
        this.mBlankScreen = false;
        updateScrims();
    }

    @VisibleForTesting
    protected void doOnTheNextFrame(Runnable runnable) {
        this.mScrimBehind.postOnAnimationDelayed(runnable, 32L);
    }

    @VisibleForTesting
    protected Handler getHandler() {
        return new Handler();
    }

    public int getBackgroundColor() {
        int mainColor = this.mColors.getMainColor();
        return Color.argb((int) (this.mScrimBehind.getViewAlpha() * Color.alpha(mainColor)), Color.red(mainColor), Color.green(mainColor), Color.blue(mainColor));
    }

    public void setScrimBehindChangeRunnable(Runnable runnable) {
        this.mScrimBehind.setChangeRunnable(runnable);
    }

    public void onColorsChanged(ColorExtractor colorExtractor, int i) {
        this.mColors = this.mColorExtractor.getNeutralColors();
        this.mNeedsDrawableColorUpdate = true;
        scheduleUpdate();
    }

    @VisibleForTesting
    protected WakeLock createWakeLock() {
        return new DelayedWakeLock(this.mHandler, WakeLock.createPartial(this.mContext, "Scrims"));
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println(" ScrimController: ");
        printWriter.print("  state: ");
        printWriter.println(this.mState);
        printWriter.print("  frontScrim:");
        printWriter.print(" viewAlpha=");
        printWriter.print(this.mScrimInFront.getViewAlpha());
        printWriter.print(" alpha=");
        printWriter.print(this.mCurrentInFrontAlpha);
        printWriter.print(" tint=0x");
        printWriter.println(Integer.toHexString(this.mScrimInFront.getTint()));
        printWriter.print("  backScrim:");
        printWriter.print(" viewAlpha=");
        printWriter.print(this.mScrimBehind.getViewAlpha());
        printWriter.print(" alpha=");
        printWriter.print(this.mCurrentBehindAlpha);
        printWriter.print(" tint=0x");
        printWriter.println(Integer.toHexString(this.mScrimBehind.getTint()));
        printWriter.print("   mTracking=");
        printWriter.println(this.mTracking);
    }

    public void setWallpaperSupportsAmbientMode(boolean z) {
        this.mWallpaperSupportsAmbientMode = z;
        for (ScrimState scrimState : ScrimState.values()) {
            scrimState.setWallpaperSupportsAmbientMode(z);
        }
    }

    public void onScreenTurnedOn() {
        this.mScreenOn = true;
        if (this.mHandler.hasCallbacks(this.mBlankingTransitionRunnable)) {
            if (DEBUG) {
                Log.d(TAG, "Shorter blanking because screen turned on. All good.");
            }
            this.mHandler.removeCallbacks(this.mBlankingTransitionRunnable);
            this.mBlankingTransitionRunnable.run();
        }
    }

    public void onScreenTurnedOff() {
        this.mScreenOn = false;
    }

    public void setExpansionAffectsAlpha(boolean z) {
        this.mExpansionAffectsAlpha = z;
    }

    public void setKeyguardOccluded(boolean z) {
        this.mKeyguardOccluded = z;
        updateScrims();
    }

    public void setHasBackdrop(boolean z) {
        for (ScrimState scrimState : ScrimState.values()) {
            scrimState.setHasBackdrop(z);
        }
        if (this.mState == ScrimState.AOD || this.mState == ScrimState.PULSING) {
            float behindAlpha = this.mState.getBehindAlpha();
            if (Math.abs(this.mCurrentBehindAlpha - behindAlpha) > FLOAT_DIFFERENCE) {
                this.mCurrentBehindAlpha = behindAlpha;
                updateScrims();
            }
        }
    }

    public void setLaunchingAffordanceWithPreview(boolean z) {
        for (ScrimState scrimState : ScrimState.values()) {
            scrimState.setLaunchingAffordanceWithPreview(z);
        }
    }

    private class KeyguardVisibilityCallback extends KeyguardUpdateMonitorCallback {
        private KeyguardVisibilityCallback() {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            ScrimController.this.mNeedsDrawableColorUpdate = true;
            ScrimController.this.scheduleUpdate();
        }
    }

    public void onSlidingStarted() {
        this.mSlideHorizontal = true;
    }

    public boolean isSlidingStarted() {
        return this.mSlideHorizontal;
    }

    public void onSlidingFinished() {
        this.mSlideHorizontal = false;
    }

    public void onBackFromPictorialStarted() {
        this.mBackFromPictorial = true;
    }

    public void onBackFromPictorialFinished() {
        this.mBackFromPictorial = false;
    }

    public boolean isBackFromPictorialStarted() {
        return this.mBackFromPictorial;
    }
}
