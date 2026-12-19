package com.coloros.systemui.keyguard.wallpaper;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialUtils;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher;
import com.oppo.statistics.util.TimeInfoUtil;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardWallpaperContainer extends FrameLayout {
    private static final int DISMISS_DELAY = 400;
    private static final int EXPOSE_START_END_MAX_DURATION = 200;
    private static final String LAST_STATISTIC_PICTORIAL_SWITCH_TIME = "last_statistic_pictorial_switch_time";
    private static final int SHOW_OR_HIDE_DURATION = 200;
    private static final String TAG = "KeyguardWallpaperContainer";
    private float mAlpha;
    private ValueAnimator mAnimator;
    private ImageView mBackdropBack;
    private ImageView mBackdropFront;
    private boolean mBouncer;
    private float mCurrentAlpha;
    private long mExposeStartTime;
    private Runnable mExposureStartRunnable;
    private boolean mHasStatisticExposeStart;
    private KeyguardMonitor mKeyguardMonitor;
    private boolean mKeyguardStateChange;
    private boolean mLastFocusState;
    private long mLastSendTime;
    private KeyguardUpdateMonitorCallback mMonitorCallback;
    private PictorialMediator mPictorialMediator;
    ScreenLifecycle.Observer mScreenLifecycleObserver;
    private PictorialWallpaperInfo mStatisticWallpaperInfo;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private KeyguardWallpaperInfo mWallpaperInfo;
    WallpaperChangeWatcher.Observer mWallpaperObserver;

    public KeyguardWallpaperContainer(Context context) {
        this(context, null);
    }

    public KeyguardWallpaperContainer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public KeyguardWallpaperContainer(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, -1);
    }

    public KeyguardWallpaperContainer(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mScreenLifecycleObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperContainer.1
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() {
                KeyguardWallpaperContainer.this.statisticExposeStart();
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() {
                KeyguardWallpaperContainer.this.statisticExposeEnd(6);
            }
        };
        this.mExposureStartRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$KeyguardWallpaperContainer$V8L662X8tzK5ETKikAm_EIhtLVQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$KeyguardWallpaperContainer();
            }
        };
        this.mWallpaperObserver = new WallpaperChangeWatcher.Observer() { // from class: com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperContainer.2
            @Override // com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher.Observer
            public void onWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo) {
                if (PictorialUtils.isSameWallpaperInfo(keyguardWallpaperInfo, KeyguardWallpaperContainer.this.mWallpaperInfo)) {
                    return;
                }
                KeyguardWallpaperContainer.this.mWallpaperInfo = keyguardWallpaperInfo;
                KeyguardWallpaperContainer.this.statisticExposeStart();
            }
        };
        this.mMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperContainer.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                super.onKeyguardVisibilityChanged(z);
                if (z) {
                    if (KeyguardWallpaperContainer.this.mUpdateMonitor.isScreenOn()) {
                        KeyguardWallpaperContainer.this.statisticExposeStart();
                    }
                } else if (KeyguardWallpaperContainer.this.mKeyguardMonitor == null || !KeyguardWallpaperContainer.this.mKeyguardMonitor.isShowing()) {
                    KeyguardWallpaperContainer.this.statisticExposeEnd(1);
                } else {
                    KeyguardWallpaperContainer.this.statisticExposeEnd(5);
                }
                KeyguardWallpaperContainer.this.mKeyguardStateChange = true;
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onScreenTurnedOn() {
                super.onScreenTurnedOn();
                KeyguardWallpaperContainer.this.statisticScreenState();
                KeyguardWallpaperContainer.this.statisticPictorialSwitchState();
            }
        };
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenLifecycleObserver);
        WallpaperChangeWatcher.getInstance().addCallback(this.mWallpaperObserver);
        this.mPictorialMediator = PictorialMediator.getInstance(context);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBackdropBack = (ImageView) findViewById(R.id.backdrop_back);
        this.mBackdropFront = (ImageView) findViewById(R.id.backdrop_front);
    }

    public void updateBackgroundAlpha(float f) {
        if (ColorOSFeatureOption.isColorOSStyle() && getVisibility() == 0) {
            if (f < 0.0f) {
                f = 0.0f;
            } else if (f > 1.0f) {
                f = 1.0f;
            }
            this.mAlpha = f;
            if (KeyguardUtils.isFloatEqual(f, 0.0f) && isAnimatorRunning()) {
                return;
            }
            if (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isChargingAnimatorShow() || this.mUpdateMonitor.getKeyguardUpdateMonitorExt().hasVisibleNotification() || this.mBouncer) {
                updateViewDrawableAlpha(this.mBackdropBack, 1.0f);
                updateViewDrawableAlpha(this.mBackdropFront, 1.0f);
            } else {
                if (f > 0.0f) {
                    stopAnimator();
                }
                updateViewDrawableAlpha(this.mBackdropBack, f);
                updateViewDrawableAlpha(this.mBackdropFront, f);
            }
        }
    }

    public void updateBackground() {
        float f = (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isChargingAnimatorShow() || this.mUpdateMonitor.getKeyguardUpdateMonitorExt().hasVisibleNotification() || this.mBouncer) ? 1.0f : 0.0f;
        updateViewDrawableAlpha(this.mBackdropBack, f);
        updateViewDrawableAlpha(this.mBackdropFront, f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateViewDrawableAlpha(ImageView imageView, float f) {
        Drawable drawable;
        if (ColorOSFeatureOption.isColorOSStyle() && imageView.getVisibility() == 0 && (drawable = imageView.getDrawable()) != null) {
            if (!(drawable instanceof GaussDrawable)) {
                KgdLogUtil.normal(TAG, "drawable is not GaussDrawable, return");
                return;
            }
            drawable.setAlpha((int) (255.0f * f));
            this.mCurrentAlpha = f;
            if (imageView == this.mBackdropBack) {
                if (KeyguardUtils.isFloatEqual(this.mCurrentAlpha, 1.0f)) {
                    statisticExposeEnd(4);
                } else if (KeyguardUtils.isFloatEqual(this.mCurrentAlpha, 0.0f)) {
                    statisticExposeStart();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void statisticExposeStart() {
        KeyguardWallpaperInfo keyguardWallpaperInfo = this.mWallpaperInfo;
        if (keyguardWallpaperInfo == null || this.mHasStatisticExposeStart || !keyguardWallpaperInfo.isPictorialType()) {
            return;
        }
        if (this.mBackdropBack.getVisibility() != 0) {
            KgdLogUtil.normal(TAG, "statisticExposeStart is not VISIBLE, return");
            return;
        }
        if (!this.mLastFocusState) {
            KgdLogUtil.normal(TAG, "statisticExposeStart is not focus, return");
            return;
        }
        if (this.mUpdateMonitor.isKeyguardVisible() && this.mUpdateMonitor.isScreenOn()) {
            if (!KeyguardUtils.isFloatEqual(this.mCurrentAlpha, 0.0f)) {
                KgdLogUtil.normal(TAG, "statisticExposeStart is not alpha 0, return");
                return;
            }
            this.mStatisticWallpaperInfo = new PictorialWallpaperInfo((PictorialWallpaperInfo) this.mWallpaperInfo);
            this.mExposeStartTime = SystemClock.elapsedRealtime();
            postDelayed(this.mExposureStartRunnable, 200L);
        }
    }

    public /* synthetic */ void lambda$new$0$KeyguardWallpaperContainer() {
        KeyguardWallpaperInfo keyguardWallpaperInfo = this.mWallpaperInfo;
        if (keyguardWallpaperInfo == null || !keyguardWallpaperInfo.isPictorialType()) {
            return;
        }
        this.mHasStatisticExposeStart = true;
        this.mPictorialMediator.exposureStart((PictorialWallpaperInfo) this.mWallpaperInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void statisticExposeEnd(int i) {
        removeCallbacks(this.mExposureStartRunnable);
        if (this.mHasStatisticExposeStart) {
            PictorialWallpaperInfo pictorialWallpaperInfo = this.mStatisticWallpaperInfo;
            if (pictorialWallpaperInfo == null) {
                this.mHasStatisticExposeStart = false;
                return;
            }
            if (!pictorialWallpaperInfo.isPictorialType()) {
                this.mHasStatisticExposeStart = false;
                return;
            }
            long jElapsedRealtime = SystemClock.elapsedRealtime() - this.mExposeStartTime;
            KgdLogUtil.normal(TAG, "statisticExposeEnd time = " + jElapsedRealtime + ", type = " + i);
            this.mPictorialMediator.exposureEnd(this.mStatisticWallpaperInfo, jElapsedRealtime, i);
            this.mHasStatisticExposeStart = false;
            this.mStatisticWallpaperInfo = null;
        }
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            if (!this.mLastFocusState && this.mUpdateMonitor.isKeyguardVisible()) {
                this.mLastFocusState = true;
                statisticExposeStart();
            }
        } else {
            statisticExposeEnd(4);
        }
        this.mLastFocusState = z;
    }

    private void startAnimator(boolean z, boolean z2) {
        if (!KeyguardUtils.isFloatEqual(this.mAlpha, 0.0f)) {
            KgdLogUtil.normal(TAG, "startAnimator return, because of sliding now");
        } else {
            showOrDismissGaussEffect(z, z2, !this.mKeyguardStateChange);
            this.mKeyguardStateChange = false;
        }
    }

    private boolean isAnimatorRunning() {
        ValueAnimator valueAnimator = this.mAnimator;
        return valueAnimator != null && (valueAnimator.isStarted() || this.mAnimator.isRunning());
    }

    private void stopAnimator() {
        if (isAnimatorRunning()) {
            this.mAnimator.cancel();
            this.mAnimator = null;
        }
    }

    private void showOrDismissGaussEffect(final boolean z, boolean z2, boolean z3) {
        if (this.mBackdropBack == null || isAnimatorRunning()) {
            return;
        }
        if (!z3) {
            updateViewDrawableAlpha(this.mBackdropBack, z ? 1.0f : 0.0f);
            return;
        }
        KgdLogUtil.normal(TAG, "showOrDismissGaussEffect mCurrentAlpha = " + this.mCurrentAlpha + ", show = " + z);
        float[] fArr = new float[2];
        fArr[0] = this.mCurrentAlpha;
        fArr[1] = z ? 1.0f : 0.0f;
        this.mAnimator = ValueAnimator.ofFloat(fArr);
        this.mAnimator.setInterpolator(new LinearInterpolator());
        this.mAnimator.setDuration(z ? (int) ((1.0f - this.mCurrentAlpha) * 200.0f) : (int) (this.mCurrentAlpha * 200.0f));
        this.mAnimator.setStartDelay((!z2 || z) ? 0L : 400L);
        this.mAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$KeyguardWallpaperContainer$qE5MldiWIDRo_PVspyuJMrbyyIU
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$showOrDismissGaussEffect$1$KeyguardWallpaperContainer(valueAnimator);
            }
        });
        this.mAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperContainer.4
            private boolean mCancel;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                this.mCancel = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                KgdLogUtil.normal(KeyguardWallpaperContainer.TAG, "showOrDismissGaussEffect onAnimationEnd mCancel = " + this.mCancel);
                if (!this.mCancel) {
                    KeyguardWallpaperContainer keyguardWallpaperContainer = KeyguardWallpaperContainer.this;
                    keyguardWallpaperContainer.updateViewDrawableAlpha(keyguardWallpaperContainer.mBackdropBack, z ? 1.0f : 0.0f);
                }
                KeyguardWallpaperContainer.this.mAnimator = null;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                KgdLogUtil.normal(KeyguardWallpaperContainer.TAG, "showOrDismissGaussEffect onAnimationStart");
                super.onAnimationStart(animator);
            }
        });
        this.mAnimator.start();
    }

    public /* synthetic */ void lambda$showOrDismissGaussEffect$1$KeyguardWallpaperContainer(ValueAnimator valueAnimator) {
        updateViewDrawableAlpha(this.mBackdropBack, ((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void statisticScreenState() {
        if (this.mWallpaperInfo == null) {
            return;
        }
        HashMap map = new HashMap();
        boolean z = false;
        if (this.mUpdateMonitor.isKeyguardOccluded() || !KeyguardUtils.isFloatEqual(this.mCurrentAlpha, 0.0f) || LockDeadUtil.isLockDeadState()) {
            map.put("type", "3");
            z = true;
        }
        if (this.mWallpaperInfo.isPictorialType()) {
            map.put(z ? KeyguardStatistic.CODE_KEYGUARD_PIC_TYPE : "type", "0");
            map.put("id", ((PictorialWallpaperInfo) this.mWallpaperInfo).getImageId());
            map.put(KeyguardStatistic.CODE_PICTORIAL_IMAGE_GROUP_ID, ((PictorialWallpaperInfo) this.mWallpaperInfo).getGroupId());
        } else if (this.mWallpaperInfo.isLocalType()) {
            map.put(z ? KeyguardStatistic.CODE_KEYGUARD_PIC_TYPE : "type", "1");
        } else {
            map.put(z ? KeyguardStatistic.CODE_KEYGUARD_PIC_TYPE : "type", "2");
        }
        if (map.isEmpty()) {
            return;
        }
        KeyguardStatistic.sendEventData(getContext(), KeyguardStatistic.EVENT_SCREEN_SHOW, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void statisticPictorialSwitchState() {
        if (System.currentTimeMillis() - getLastSendTime() >= TimeInfoUtil.MILLISECOND_OF_A_DAY) {
            HashMap map = new HashMap();
            String str = "1";
            Object obj = PictorialMediator.getInstance(this.mContext).isMainSwitchOn() ? "1" : "0";
            KeyguardWallpaperInfo keyguardWallpaperInfo = this.mWallpaperInfo;
            if (keyguardWallpaperInfo != null && keyguardWallpaperInfo.isLocalType()) {
                str = "0";
            }
            map.put(KeyguardStatistic.CODE_KEYGUARD_SWITCH_MAGAZINE, obj);
            map.put(KeyguardStatistic.CODE_KEYGUARD_LOCK_WALLPAPER_STATE, str);
            KeyguardStatistic.sendEventData(getContext(), KeyguardStatistic.EVENT_PICTORIAL_STATIC_SWITCH_OS, map);
            saveLastSendTime();
        }
    }

    private long getLastSendTime() {
        long j = this.mLastSendTime;
        if (j > 0) {
            return j;
        }
        this.mLastSendTime = KeyguardUtils.getLongFromSharedPreferences(this.mContext, LAST_STATISTIC_PICTORIAL_SWITCH_TIME, -1L);
        return this.mLastSendTime;
    }

    private void saveLastSendTime() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        KeyguardUtils.saveLongToSharedPreferences(this.mContext, LAST_STATISTIC_PICTORIAL_SWITCH_TIME, jCurrentTimeMillis);
        this.mLastSendTime = jCurrentTimeMillis;
    }
}
