package com.coloros.systemui.blackscreen.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.StatusBarManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.UserHandle;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.KeyguardMonitorImpl;
import com.color.compat.view.WindowManagerNative;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.blackscreen.controller.BrightnessController;
import com.coloros.systemui.blackscreen.controller.IBrightness;
import com.coloros.systemui.blackscreen.controller.INotification;
import com.coloros.systemui.blackscreen.controller.NotificationController;
import com.coloros.systemui.blackscreen.observers.HighTempeProtectObserver;
import com.coloros.systemui.blackscreen.receivers.EmergencyReceiver;
import com.coloros.systemui.blackscreen.receivers.ShutdownReceiver;
import com.coloros.systemui.blackscreen.utils.BlackScreenAnimatorUtil;
import com.coloros.systemui.blackscreen.utils.BlackScreenSettingsValueProxy;
import com.coloros.systemui.blackscreen.utils.BlackScreenStatisticUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.common.receiver.AbstractReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.SystemDialogReceiver;
import com.coloros.systemui.notification.smallApp.SmallApp;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenOverlay extends RelativeLayout implements IOverlay {
    private static final String TAG = "BlackScreenOverlay";
    private static final float THRESHOLD_EXIT = 0.3f;
    private Animator mAnimExit;
    private Animator mAnimRestore;
    private IBrightness mBrightness;
    private View mClockView;
    private Context mContext;
    private final EmergencyReceiver mEmergencyReceiver;
    private final HighTempeProtectObserver mHighTempeProtectObserver;
    private final KeyguardMonitor.Callback mKeyguardCallback;
    private final KeyguardMonitorImpl mKeyguardMonitor;
    private final IMultiUserListener mMultiUserListener;
    private INotification mNotification;
    private int mOrientation;
    private int mPtrId;
    private float mRawX;
    private float mRawY;
    private Point mScreenSize;
    private final ShutdownReceiver mShutdownReceiver;
    private long mStartTime;
    private StatusBarManager mStatusBarManager;
    private final IReceiverListener mSystemDialogListener;
    private View mTipsView;
    private String mTopPkg;
    private WindowManager mWindowManager;
    private WindowManager.LayoutParams mWindowParams;

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public View getComponent() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$BlackScreenOverlay() {
        if (this.mKeyguardMonitor.isShowing()) {
            BlackScreenController.getInstance().stopBlackScreenMode();
        }
    }

    static /* synthetic */ void lambda$new$1(Context context, Intent intent) {
        if ("call".equals(intent.getStringExtra("reason"))) {
            BlackScreenController.getInstance().stopBlackScreenMode();
        }
    }

    public BlackScreenOverlay(Context context) {
        super(context);
        this.mShutdownReceiver = new ShutdownReceiver();
        this.mEmergencyReceiver = new EmergencyReceiver();
        this.mHighTempeProtectObserver = new HighTempeProtectObserver();
        this.mKeyguardMonitor = (KeyguardMonitorImpl) Dependency.get(KeyguardMonitor.class);
        this.mKeyguardCallback = new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenOverlay$bGj6hDVO6q0uzSri3tFqEzzbiMY
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public final void onKeyguardShowingChanged() {
                this.f$0.lambda$new$0$BlackScreenOverlay();
            }
        };
        this.mSystemDialogListener = $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc.INSTANCE;
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.blackscreen.widget.BlackScreenOverlay.1
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i) {
                BlackScreenController.getInstance().stopBlackScreenMode();
            }
        };
        init(context);
    }

    public BlackScreenOverlay(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShutdownReceiver = new ShutdownReceiver();
        this.mEmergencyReceiver = new EmergencyReceiver();
        this.mHighTempeProtectObserver = new HighTempeProtectObserver();
        this.mKeyguardMonitor = (KeyguardMonitorImpl) Dependency.get(KeyguardMonitor.class);
        this.mKeyguardCallback = new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenOverlay$bGj6hDVO6q0uzSri3tFqEzzbiMY
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public final void onKeyguardShowingChanged() {
                this.f$0.lambda$new$0$BlackScreenOverlay();
            }
        };
        this.mSystemDialogListener = $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc.INSTANCE;
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.blackscreen.widget.BlackScreenOverlay.1
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i) {
                BlackScreenController.getInstance().stopBlackScreenMode();
            }
        };
        init(context);
    }

    public BlackScreenOverlay(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mShutdownReceiver = new ShutdownReceiver();
        this.mEmergencyReceiver = new EmergencyReceiver();
        this.mHighTempeProtectObserver = new HighTempeProtectObserver();
        this.mKeyguardMonitor = (KeyguardMonitorImpl) Dependency.get(KeyguardMonitor.class);
        this.mKeyguardCallback = new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenOverlay$bGj6hDVO6q0uzSri3tFqEzzbiMY
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public final void onKeyguardShowingChanged() {
                this.f$0.lambda$new$0$BlackScreenOverlay();
            }
        };
        this.mSystemDialogListener = $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc.INSTANCE;
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.blackscreen.widget.BlackScreenOverlay.1
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i2) {
                BlackScreenController.getInstance().stopBlackScreenMode();
            }
        };
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        this.mStatusBarManager = (StatusBarManager) context.getSystemService(SmallApp.SHOW_ICON);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mClockView = findViewById(R.id.clockView);
        this.mTipsView = findViewById(R.id.tipsView);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onAttachedToWindow()");
        init();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDetachedFromWindow()");
        destroy();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        int i;
        super.onConfigurationChanged(configuration);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onConfigurationChanged()");
        if (this.mWindowManager == null || this.mOrientation == (i = configuration.orientation)) {
            return;
        }
        this.mOrientation = i;
        updateWindowParams();
        this.mWindowManager.updateViewLayout(this, this.mWindowParams);
    }

    /* JADX WARN: Code duplicated, block: B:24:0x0064  */
    /* JADX WARN: Code duplicated, block: B:26:0x006e  */
    /* JADX WARN: Code duplicated, block: B:27:0x0072  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        float translationY;
        int actionMasked = motionEvent.getActionMasked();
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        float f = rawY - this.mRawY;
        int pointerId = motionEvent.getPointerId(motionEvent.getActionIndex());
        if (actionMasked == 0) {
            this.mRawX = rawX;
            this.mRawY = rawY;
            this.mPtrId = motionEvent.getPointerId(0);
            touch();
        } else if (actionMasked == 1) {
            if (pointerId == this.mPtrId) {
                translationY = getTranslationY();
                if (checkThreshold(translationY)) {
                    exit(translationY);
                } else {
                    restore(translationY);
                }
            }
        } else if (actionMasked != 2) {
            if (actionMasked != 3) {
                if (actionMasked != 6) {
                    return super.onTouchEvent(motionEvent);
                }
                if (pointerId == this.mPtrId) {
                    translationY = getTranslationY();
                    if (checkThreshold(translationY)) {
                        exit(translationY);
                    } else {
                        restore(translationY);
                    }
                }
            } else if (pointerId == this.mPtrId) {
                restore(getTranslationY());
            }
        } else if (pointerId == this.mPtrId) {
            if (rawY < 0.0f) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ignore error event:" + motionEvent);
            } else {
                move(rawX - this.mRawX, f);
            }
        }
        return true;
    }

    private boolean checkThreshold(float f) {
        return Math.abs(f) / ((float) getResources().getDisplayMetrics().heightPixels) > 0.3f;
    }

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public void init(WindowManager windowManager) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "init()");
        this.mWindowManager = windowManager;
        this.mScreenSize = new Point();
        setVisibility();
        initWindowParams();
        updateWindowParams();
    }

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public void setVisibility() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setVisibility()");
        setSystemUiVisibility(7942);
    }

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public void initWindowParams() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "initWindowParams()");
        this.mWindowParams = new WindowManager.LayoutParams();
        WindowManager.LayoutParams layoutParams = this.mWindowParams;
        layoutParams.type = 2314;
        layoutParams.flags = -2130639232;
        layoutParams.privateFlags |= 80;
        WindowManager.LayoutParams layoutParams2 = this.mWindowParams;
        layoutParams2.format = -3;
        layoutParams2.layoutInDisplayCutoutMode = 1;
        layoutParams2.gravity = 8388659;
        layoutParams2.x = 0;
        layoutParams2.y = 0;
        layoutParams2.setTitle(TAG);
        WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(this.mWindowParams, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
    }

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public void updateWindowParams() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateWindowParams()");
        Resources resources = this.mContext.getResources();
        this.mWindowManager.getDefaultDisplay().getRealSize(this.mScreenSize);
        this.mOrientation = resources.getConfiguration().orientation;
        this.mWindowParams.width = this.mScreenSize.x;
        this.mWindowParams.height = this.mScreenSize.y;
        boolean z = this.mOrientation == 1;
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mClockView.getLayoutParams();
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mTipsView.getLayoutParams();
        layoutParams.topMargin = resources.getDimensionPixelOffset(z ? R.dimen.black_screen_overlay_clock_margin_top_vertical : R.dimen.black_screen_overlay_clock_margin_top_horizontal);
        layoutParams2.bottomMargin = resources.getDimensionPixelOffset(z ? R.dimen.black_screen_overlay_gesture_tips_margin_bottom_vertical : R.dimen.black_screen_overlay_gesture_tips_margin_bottom_horizontal);
    }

    @Override // com.coloros.systemui.blackscreen.widget.IOverlay
    public WindowManager.LayoutParams getWindowParams() {
        return this.mWindowParams;
    }

    private void init() {
        BlackScreenSettingsValueProxy.setBlackScreenModeState(this.mContext, 1);
        this.mShutdownReceiver.register(this.mContext, UserHandle.ALL, null);
        this.mEmergencyReceiver.register(this.mContext, UserHandle.ALL, null);
        this.mHighTempeProtectObserver.registerForUserSwitch(this.mContext, -1, false);
        this.mKeyguardMonitor.addCallback(this.mKeyguardCallback);
        SystemDialogReceiver.getInstance().addListener(this.mSystemDialogListener);
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        this.mBrightness = new BrightnessController(this.mContext);
        this.mBrightness.onInit();
        this.mNotification = new NotificationController();
        this.mNotification.init(this.mContext, this.mBrightness);
        this.mStatusBarManager.disable(65536);
        this.mStartTime = System.currentTimeMillis();
        this.mTopPkg = Util.getCurrentTopAppPackageName();
    }

    private void destroy() {
        cancelAllAnim();
        INotification iNotification = this.mNotification;
        if (iNotification != null) {
            iNotification.release();
        }
        IBrightness iBrightness = this.mBrightness;
        if (iBrightness != null) {
            iBrightness.onDestroy();
        }
        AbstractReceiver.unregister(this.mContext, this.mShutdownReceiver, this.mEmergencyReceiver);
        this.mHighTempeProtectObserver.unregister(this.mContext);
        this.mKeyguardMonitor.removeCallback(this.mKeyguardCallback);
        SystemDialogReceiver.getInstance().removeListener(this.mSystemDialogListener);
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
        BlackScreenSettingsValueProxy.setBlackScreenModeState(this.mContext, 0);
        this.mStatusBarManager.disable(0);
        BlackScreenStatisticUtil.onEnable(getContext(), this.mTopPkg, (System.currentTimeMillis() - this.mStartTime) / 1000);
    }

    private void touch() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "touch()");
        Animator animator = this.mAnimRestore;
        if (animator != null) {
            animator.removeAllListeners();
        }
        this.mBrightness.onLight();
    }

    private void move(float f, float f2) {
        if (f2 > 0.0f) {
            return;
        }
        setTranslationY(f2);
    }

    private void exit(float f) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "exit() start = " + f);
        if (f > 0.0f) {
            return;
        }
        this.mAnimExit = BlackScreenAnimatorUtil.getExitAnimator(this, f, -this.mScreenSize.y);
        this.mAnimExit.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.blackscreen.widget.BlackScreenOverlay.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                BlackScreenController.getInstance().stopBlackScreenMode();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                BlackScreenController.getInstance().stopBlackScreenMode();
            }
        });
        this.mAnimExit.start();
    }

    private void restore(float f) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "restore() start = " + f);
        if (f >= 0.0f) {
            this.mBrightness.onDark();
            return;
        }
        this.mAnimRestore = BlackScreenAnimatorUtil.getRestoreAnimator(this, f, 0.0f);
        this.mAnimRestore.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.blackscreen.widget.BlackScreenOverlay.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                BlackScreenOverlay.this.mBrightness.onDark();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                BlackScreenOverlay.this.mBrightness.onDark();
            }
        });
        this.mAnimRestore.start();
    }

    private void cancelAllAnim() {
        Animator animator = this.mAnimExit;
        if (animator != null) {
            animator.cancel();
        }
        Animator animator2 = this.mAnimRestore;
        if (animator2 != null) {
            animator2.cancel();
        }
    }
}
