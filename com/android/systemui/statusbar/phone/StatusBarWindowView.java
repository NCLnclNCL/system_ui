package com.android.systemui.statusbar.phone;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.hardware.display.AmbientDisplayConfiguration;
import android.media.session.MediaSessionLegacyHelper;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.ActionMode;
import android.view.DisplayCutout;
import android.view.GestureDetector;
import android.view.InputQueue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.view.FloatingActionMode;
import com.android.internal.widget.FloatingToolbar;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.DragDownHelper;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.KeyguardMonitorImpl;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.edgepanel.EdgePanelUI;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.phone.IStatusBarWindowViewEx;
import com.coloros.systemui.statusbar.policy.ColorSystemPromptController;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarWindowView extends FrameLayout implements IStatusBarWindowViewEx {
    public static final boolean DEBUG = false;
    public static final String TAG = "StatusBarWindowView";
    private View mBrightnessMirror;
    private boolean mDoubleTapEnabled;
    private DragDownHelper mDragDownHelper;
    private boolean mExpandAnimationPending;
    private boolean mExpandAnimationRunning;
    private boolean mExpandingBelowNotch;
    private Window mFakeWindow;
    private FalsingManager mFalsingManager;
    private ActionMode mFloatingActionMode;
    private View mFloatingActionModeOriginatingView;
    private FloatingToolbar mFloatingToolbar;
    private ViewTreeObserver.OnPreDrawListener mFloatingToolbarPreDrawListener;
    private final GestureDetector mGestureDetector;
    private final GestureDetector.SimpleOnGestureListener mGestureListener;
    private float mInitDownX;
    private float mInitDownY;
    private boolean mLastNightMode;
    private int mLeftInset;
    private LockIcon mLockIcon;
    private NotificationPanelView mNotificationPanel;
    private int mRightInset;
    protected StatusBar mService;
    private boolean mSingleTapEnabled;
    private NotificationStackScrollLayout mStackScrollLayout;
    private final StatusBarStateController mStatusBarStateController;
    private PhoneStatusBarView mStatusBarView;
    private StatusBarWindowController mStatusBarWindowController;
    private boolean mSuppressingWakeUpGesture;
    private boolean mTouchActive;
    private boolean mTouchCancelled;
    private int mTouchSlop;
    private final Paint mTransparentSrcPaint;
    private final TunerService.Tunable mTunable;

    /* JADX WARN: Code duplicated, block: B:13:0x002b  */
    public /* synthetic */ void lambda$new$0$StatusBarWindowView(String str, String str2) {
        byte b;
        AmbientDisplayConfiguration ambientDisplayConfiguration = new AmbientDisplayConfiguration(this.mContext);
        int iHashCode = str.hashCode();
        if (iHashCode != 417936100) {
            if (iHashCode == 1073289638 && str.equals("doze_pulse_on_double_tap")) {
                b = 0;
            } else {
                b = -1;
            }
        } else if (str.equals("doze_tap_gesture")) {
            b = 1;
        } else {
            b = -1;
        }
        if (b == 0) {
            this.mDoubleTapEnabled = ambientDisplayConfiguration.doubleTapGestureEnabled(-2);
        } else {
            if (b != 1) {
                return;
            }
            this.mSingleTapEnabled = ambientDisplayConfiguration.tapGestureEnabled(-2);
        }
    }

    public StatusBarWindowView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mRightInset = 0;
        this.mLeftInset = 0;
        this.mTransparentSrcPaint = new Paint();
        this.mGestureListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.android.systemui.statusbar.phone.StatusBarWindowView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
                if (!StatusBarWindowView.this.mSingleTapEnabled || StatusBarWindowView.this.mSuppressingWakeUpGesture) {
                    return false;
                }
                StatusBarWindowView.this.mService.wakeUpIfDozing(SystemClock.uptimeMillis(), StatusBarWindowView.this, "SINGLE_TAP");
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onDoubleTap(MotionEvent motionEvent) {
                if (!StatusBarWindowView.this.mDoubleTapEnabled && !StatusBarWindowView.this.mSingleTapEnabled) {
                    return false;
                }
                StatusBarWindowView.this.mService.wakeUpIfDozing(SystemClock.uptimeMillis(), StatusBarWindowView.this, "DOUBLE_TAP");
                return true;
            }
        };
        this.mTunable = new TunerService.Tunable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarWindowView$pvQm7Ibp9l08TX9BBh0oKl-Se-E
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public final void onTuningChanged(String str, String str2) {
                this.f$0.lambda$new$0$StatusBarWindowView(str, str2);
            }
        };
        this.mFakeWindow = new Window(this.mContext) { // from class: com.android.systemui.statusbar.phone.StatusBarWindowView.4
            @Override // android.view.Window
            public void addContentView(View view, ViewGroup.LayoutParams layoutParams) {
            }

            public void alwaysReadCloseOnTouchAttr() {
            }

            public void clearContentView() {
            }

            @Override // android.view.Window
            public void closeAllPanels() {
            }

            @Override // android.view.Window
            public void closePanel(int i) {
            }

            @Override // android.view.Window
            public View getCurrentFocus() {
                return null;
            }

            @Override // android.view.Window
            public WindowInsetsController getInsetsController() {
                return null;
            }

            @Override // android.view.Window
            public LayoutInflater getLayoutInflater() {
                return null;
            }

            @Override // android.view.Window
            public int getNavigationBarColor() {
                return 0;
            }

            @Override // android.view.Window
            public int getStatusBarColor() {
                return 0;
            }

            @Override // android.view.Window
            public int getVolumeControlStream() {
                return 0;
            }

            @Override // android.view.Window
            public void invalidatePanelMenu(int i) {
            }

            @Override // android.view.Window
            public boolean isFloating() {
                return false;
            }

            @Override // android.view.Window
            public boolean isShortcutKey(int i, KeyEvent keyEvent) {
                return false;
            }

            @Override // android.view.Window
            protected void onActive() {
            }

            @Override // android.view.Window
            public void onConfigurationChanged(Configuration configuration) {
            }

            public void onMultiWindowModeChanged() {
            }

            public void onPictureInPictureModeChanged(boolean z) {
            }

            @Override // android.view.Window
            public void openPanel(int i, KeyEvent keyEvent) {
            }

            @Override // android.view.Window
            public View peekDecorView() {
                return null;
            }

            @Override // android.view.Window
            public boolean performContextMenuIdentifierAction(int i, int i2) {
                return false;
            }

            @Override // android.view.Window
            public boolean performPanelIdentifierAction(int i, int i2, int i3) {
                return false;
            }

            @Override // android.view.Window
            public boolean performPanelShortcut(int i, int i2, KeyEvent keyEvent, int i3) {
                return false;
            }

            public void reportActivityRelaunched() {
            }

            @Override // android.view.Window
            public void restoreHierarchyState(Bundle bundle) {
            }

            @Override // android.view.Window
            public Bundle saveHierarchyState() {
                return null;
            }

            @Override // android.view.Window
            public void setBackgroundDrawable(Drawable drawable) {
            }

            @Override // android.view.Window
            public void setChildDrawable(int i, Drawable drawable) {
            }

            @Override // android.view.Window
            public void setChildInt(int i, int i2) {
            }

            @Override // android.view.Window
            public void setContentView(int i) {
            }

            @Override // android.view.Window
            public void setContentView(View view) {
            }

            @Override // android.view.Window
            public void setContentView(View view, ViewGroup.LayoutParams layoutParams) {
            }

            @Override // android.view.Window
            public void setDecorCaptionShade(int i) {
            }

            @Override // android.view.Window
            public void setFeatureDrawable(int i, Drawable drawable) {
            }

            @Override // android.view.Window
            public void setFeatureDrawableAlpha(int i, int i2) {
            }

            @Override // android.view.Window
            public void setFeatureDrawableResource(int i, int i2) {
            }

            @Override // android.view.Window
            public void setFeatureDrawableUri(int i, Uri uri) {
            }

            @Override // android.view.Window
            public void setFeatureInt(int i, int i2) {
            }

            @Override // android.view.Window
            public void setNavigationBarColor(int i) {
            }

            @Override // android.view.Window
            public void setResizingCaptionDrawable(Drawable drawable) {
            }

            @Override // android.view.Window
            public void setStatusBarColor(int i) {
            }

            @Override // android.view.Window
            public void setTitle(CharSequence charSequence) {
            }

            @Override // android.view.Window
            public void setTitleColor(int i) {
            }

            @Override // android.view.Window
            public void setVolumeControlStream(int i) {
            }

            @Override // android.view.Window
            public boolean superDispatchGenericMotionEvent(MotionEvent motionEvent) {
                return false;
            }

            @Override // android.view.Window
            public boolean superDispatchKeyEvent(KeyEvent keyEvent) {
                return false;
            }

            @Override // android.view.Window
            public boolean superDispatchKeyShortcutEvent(KeyEvent keyEvent) {
                return false;
            }

            @Override // android.view.Window
            public boolean superDispatchTouchEvent(MotionEvent motionEvent) {
                return false;
            }

            @Override // android.view.Window
            public boolean superDispatchTrackballEvent(MotionEvent motionEvent) {
                return false;
            }

            @Override // android.view.Window
            public void takeInputQueue(InputQueue.Callback callback) {
            }

            @Override // android.view.Window
            public void takeKeyEvents(boolean z) {
            }

            @Override // android.view.Window
            public void takeSurface(SurfaceHolder.Callback2 callback2) {
            }

            @Override // android.view.Window
            public void togglePanel(int i, KeyEvent keyEvent) {
            }

            @Override // android.view.Window
            public View getDecorView() {
                return StatusBarWindowView.this;
            }
        };
        setMotionEventSplittingEnabled(false);
        this.mTransparentSrcPaint.setColor(0);
        this.mTransparentSrcPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC));
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mGestureDetector = new GestureDetector(context, this.mGestureListener);
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this.mTunable, "doze_pulse_on_double_tap", "doze_tap_gesture");
        initTouchSlop();
        this.mLastNightMode = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isNightMode();
    }

    @Override // android.view.View
    protected boolean fitSystemWindows(Rect rect) {
        int safeInsetRight;
        int safeInsetLeft;
        boolean z = true;
        if (getFitsSystemWindows()) {
            if (rect.top == getPaddingTop() && rect.bottom == getPaddingBottom()) {
                z = false;
            }
            DisplayCutout displayCutout = getRootWindowInsets().getDisplayCutout();
            if (displayCutout != null) {
                safeInsetLeft = displayCutout.getSafeInsetLeft();
                safeInsetRight = displayCutout.getSafeInsetRight();
            } else {
                safeInsetRight = 0;
                safeInsetLeft = 0;
            }
            int iMax = Math.max(rect.left, safeInsetLeft);
            int iMax2 = Math.max(rect.right, safeInsetRight);
            if (iMax2 != this.mRightInset || iMax != this.mLeftInset) {
                this.mRightInset = getRightInset(iMax2, safeInsetRight);
                this.mLeftInset = getLeftInset(iMax, safeInsetLeft);
                applyMargins();
            }
            if (z) {
                setPadding(0, 0, 0, 0);
            }
            rect.left = 0;
            rect.top = 0;
            rect.right = 0;
        } else {
            if (this.mRightInset != 0 || this.mLeftInset != 0) {
                this.mRightInset = 0;
                this.mLeftInset = 0;
                applyMargins();
            }
            if (getPaddingLeft() == 0 && getPaddingRight() == 0 && getPaddingTop() == 0 && getPaddingBottom() == 0) {
                z = false;
            }
            if (z) {
                setPadding(0, 0, 0, 0);
            }
            rect.top = 0;
        }
        return false;
    }

    private void applyMargins() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt.getLayoutParams() instanceof LayoutParams) {
                LayoutParams layoutParams = (LayoutParams) childAt.getLayoutParams();
                if (!layoutParams.ignoreRightInset && (layoutParams.rightMargin != this.mRightInset || layoutParams.leftMargin != this.mLeftInset)) {
                    layoutParams.rightMargin = this.mRightInset;
                    layoutParams.leftMargin = this.mLeftInset;
                    childAt.requestLayout();
                }
            }
        }
    }

    @VisibleForTesting
    protected NotificationStackScrollLayout getStackScrollLayout() {
        return this.mStackScrollLayout;
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup
    public FrameLayout.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new LayoutParams(getContext(), attributeSet);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.widget.FrameLayout, android.view.ViewGroup
    public FrameLayout.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(-1, -1);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mStackScrollLayout = (NotificationStackScrollLayout) findViewById(R.id.notification_stack_scroller);
        this.mNotificationPanel = (NotificationPanelView) findViewById(R.id.notification_panel);
        this.mBrightnessMirror = findViewById(R.id.brightness_mirror);
        this.mLockIcon = (LockIcon) findViewById(R.id.lock_icon);
    }

    @Override // android.view.ViewGroup
    public void onViewAdded(View view) {
        super.onViewAdded(view);
        if (view.getId() == R.id.brightness_mirror) {
            this.mBrightnessMirror = view;
        }
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        StatusBarWindowController statusBarWindowController;
        super.onLayout(z, i, i2, i3, i4);
        if (Math.abs(i4 - i2) < KeyguardUtils.getKeyguardUtils(getContext()).getRealScreenHeight() || ((statusBarWindowController = this.mStatusBarWindowController) != null && statusBarWindowController.isUnlockAndPanelExpanded())) {
            post(new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBarWindowView.2
                @Override // java.lang.Runnable
                public void run() {
                    KeyguardUtils.setStatusBarShow(true);
                }
            });
        }
    }

    public void setPulsing(boolean z) {
        LockIcon lockIcon = this.mLockIcon;
        if (lockIcon != null) {
            lockIcon.setPulsing(z);
        }
    }

    public void onBiometricAuthModeChanged(boolean z) {
        LockIcon lockIcon = this.mLockIcon;
        if (lockIcon != null) {
            lockIcon.onBiometricAuthModeChanged(z);
        }
    }

    public void setStatusBarView(PhoneStatusBarView phoneStatusBarView) {
        this.mStatusBarView = phoneStatusBarView;
    }

    public void setService(StatusBar statusBar) {
        this.mService = statusBar;
        NotificationStackScrollLayout stackScrollLayout = getStackScrollLayout();
        setDragDownHelper(new DragDownHelper(getContext(), this, stackScrollLayout.getExpandHelperCallback(), stackScrollLayout.getDragDownCallback()));
    }

    @VisibleForTesting
    void setDragDownHelper(DragDownHelper dragDownHelper) {
        this.mDragDownHelper = dragDownHelper;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mStatusBarWindowController = (StatusBarWindowController) Dependency.get(StatusBarWindowController.class);
    }

    /* JADX WARN: Code duplicated, block: B:47:0x0099  */
    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        int keyCode = keyEvent.getKeyCode();
        if (((keyCode >= 7 && keyCode <= 16) || keyCode == 66) && this.mService.getStatusBarKeyguardViewManager() != null && this.mService.getStatusBarKeyguardViewManager().mBouncer != null && this.mService.getStatusBarKeyguardViewManager().isBouncerShowing() && this.mService.getStatusBarKeyguardViewManager().mBouncer.mKeyguardView != null) {
            this.mService.getStatusBarKeyguardViewManager().mBouncer.mKeyguardView.dispatchKeyEvent(keyEvent);
            return false;
        }
        if (this.mService.interceptMediaKey(keyEvent) || super.dispatchKeyEvent(keyEvent)) {
            return true;
        }
        boolean z = keyEvent.getAction() == 0;
        int keyCode2 = keyEvent.getKeyCode();
        if (keyCode2 == 4) {
            if (!z) {
                this.mService.onBackPressed();
            }
            return true;
        }
        if (keyCode2 == 62) {
            if (!z) {
                return this.mService.onSpacePressed();
            }
        } else if (keyCode2 == 82) {
            if (!z) {
                return this.mService.onMenuPressed();
            }
            if (!z) {
                return this.mService.onSpacePressed();
            }
        } else if ((keyCode2 == 24 || keyCode2 == 25) && this.mService.isDozing()) {
            MediaSessionLegacyHelper.getHelper(this.mContext).sendVolumeKeyEvent(keyEvent, Integer.MIN_VALUE, true);
            return true;
        }
        return false;
    }

    public void setTouchActive(boolean z) {
        this.mTouchActive = z;
    }

    void suppressWakeUpGesture(boolean z) {
        this.mSuppressingWakeUpGesture = z;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        EdgePanelUI edgePanelUI;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--dispatchTouchEvent--shouldIgnoreTouch: " + this.mService.shouldIgnoreTouch() + "--mBottom: " + this.mBottom + "--mExpandingBelowNotch: " + this.mExpandingBelowNotch + "--mTouchCancelled: " + this.mTouchCancelled + "--mExpandAnimationRunning: " + this.mExpandAnimationRunning + "--mExpandAnimationPending: " + this.mExpandAnimationPending + "--ev: " + motionEvent);
        }
        boolean z = true;
        boolean z2 = motionEvent.getActionMasked() == 0;
        boolean z3 = motionEvent.getActionMasked() == 1;
        boolean z4 = motionEvent.getActionMasked() == 3;
        boolean z5 = this.mExpandingBelowNotch;
        if (z3 || z4) {
            if (ColorOSFeatureOption.isColorOSStyle() && this.mStatusBarStateController.getState() == 1 && !this.mNotificationPanel.isQsExpanded()) {
                ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).onTouchEvent(motionEvent, this.mContext);
            }
            this.mExpandingBelowNotch = false;
            this.mNotificationPanel.resetEventFlag();
        }
        initDownState(motionEvent);
        if (!z4 && this.mService.shouldIgnoreTouch()) {
            return false;
        }
        if (z2 && this.mNotificationPanel.isFullyCollapsed()) {
            this.mNotificationPanel.startExpandLatencyTracking();
        }
        if (z2) {
            if (ColorOSFeatureOption.isColorOSEdgePanel() && (edgePanelUI = (EdgePanelUI) SysUiServiceProvider.getComponent(this.mContext, EdgePanelUI.class)) != null) {
                edgePanelUI.onMinimize(true);
            }
            setTouchActive(true);
            this.mTouchCancelled = false;
        } else if (motionEvent.getActionMasked() == 1 || motionEvent.getActionMasked() == 3) {
            setTouchActive(false);
        }
        if (this.mTouchCancelled || this.mExpandAnimationRunning || this.mExpandAnimationPending) {
            return false;
        }
        this.mFalsingManager.onTouchEvent(motionEvent, getWidth(), getHeight());
        this.mGestureDetector.onTouchEvent(motionEvent);
        View view = this.mBrightnessMirror;
        if (view != null && view.getVisibility() == 0 && motionEvent.getActionMasked() == 5) {
            return false;
        }
        if (z2) {
            getStackScrollLayout().closeControlsIfOutsideTouch(motionEvent);
        }
        if (this.mService.isDozing()) {
            this.mService.mDozeScrimController.extendPulse();
        }
        if (isBlockWhenPictorialSliding(motionEvent)) {
            LogUtil.normal(LogUtil.TAG, TAG, "isBlockWhenPictorialSliding return super");
            return super.dispatchTouchEvent(motionEvent);
        }
        if (!z2 || motionEvent.getY() < this.mBottom) {
            z = z5;
        } else {
            this.mExpandingBelowNotch = true;
        }
        if (z) {
            return this.mStatusBarView.dispatchTouchEvent(motionEvent);
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        NotificationStackScrollLayout stackScrollLayout = getStackScrollLayout();
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mService.isDozing(): " + this.mService.isDozing() + "--mService.isPulsing(): " + this.mService.isPulsing() + "--ev: " + motionEvent);
        }
        if (this.mService.isDozing() && !this.mService.isPulsing()) {
            return true;
        }
        boolean zIsBlockWhenPictorialSliding = false;
        if (this.mNotificationPanel.isFullyExpanded() && stackScrollLayout.getVisibility() == 0 && this.mStatusBarStateController.getState() == 1 && !this.mService.isBouncerShowing() && !ChildrenModeObserver.getInstance().isChildrenMode() && !FeatureOption.isAtoVersion() && !this.mService.isDozing()) {
            zIsBlockWhenPictorialSliding = this.mDragDownHelper.onInterceptTouchEvent(motionEvent);
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode() && ColorSystemPromptController.isPromptMode()) {
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).onInterceptTouchEvent(motionEvent, this.mContext);
        }
        if (!zIsBlockWhenPictorialSliding) {
            zIsBlockWhenPictorialSliding = isBlockWhenPictorialSliding(motionEvent);
        }
        if (!zIsBlockWhenPictorialSliding) {
            super.onInterceptTouchEvent(motionEvent);
        }
        if (zIsBlockWhenPictorialSliding) {
            MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
            motionEventObtain.setAction(3);
            stackScrollLayout.onInterceptTouchEvent(motionEventObtain);
            this.mNotificationPanel.onInterceptTouchEvent(motionEventObtain);
            motionEventObtain.recycle();
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--intercept: " + zIsBlockWhenPictorialSliding);
        }
        return zIsBlockWhenPictorialSliding;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        boolean zOnTouchEvent = this.mService.isDozing() ? !this.mService.isPulsing() : false;
        if ((this.mStatusBarStateController.getState() == 1 && !zOnTouchEvent) || this.mDragDownHelper.isDraggingDown()) {
            zOnTouchEvent = this.mDragDownHelper.onTouchEvent(motionEvent);
        }
        if (!zOnTouchEvent) {
            zOnTouchEvent = super.onTouchEvent(motionEvent);
        }
        int action = motionEvent.getAction();
        if (!zOnTouchEvent && (action == 1 || action == 3)) {
            this.mService.setInteracting(1, false);
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--handled: " + zOnTouchEvent);
        }
        return zOnTouchEvent;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEventPreIme(KeyEvent keyEvent) {
        if (RealmeFeatureOption.isRealme() && keyEvent.getKeyCode() == 289 && keyEvent.getAction() == 0) {
            KeyguardMonitorImpl keyguardMonitorImpl = (KeyguardMonitorImpl) Dependency.get(KeyguardMonitor.class);
            ActivityStarter activityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
            Intent intent = new Intent();
            intent.setAction("android.media.action.STILL_IMAGE_CAMERA");
            intent.addFlags(872415232);
            try {
                if (keyguardMonitorImpl.isShowing()) {
                    if (keyguardMonitorImpl.isSecure()) {
                        intent.setAction("android.media.action.STILL_IMAGE_CAMERA_SECURE");
                        intent.addFlags(8388608);
                        intent.putExtra("comeFrom", "SecureKeyguard");
                        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "openCamera  comeFrom  SecureKeyguard");
                        this.mContext.startActivity(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle());
                    } else {
                        intent.putExtra("comeFrom", LogUtil.TAG_KEYGUARD);
                        activityStarter.postStartActivityDismissingKeyguard(intent, 0);
                    }
                }
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Exception: " + e.getMessage(), e);
            }
        }
        return super.dispatchKeyEventPreIme(keyEvent);
    }

    public void cancelExpandHelper() {
        NotificationStackScrollLayout stackScrollLayout = getStackScrollLayout();
        if (stackScrollLayout != null) {
            stackScrollLayout.cancelExpandHelper();
        }
    }

    public void cancelCurrentTouch() {
        if (this.mTouchActive) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            MotionEvent motionEventObtain = MotionEvent.obtain(jUptimeMillis, jUptimeMillis, 3, 0.0f, 0.0f, 0);
            motionEventObtain.setSource(4098);
            dispatchTouchEvent(motionEventObtain);
            motionEventObtain.recycle();
            this.mTouchCancelled = true;
        }
    }

    public void setExpandAnimationRunning(boolean z) {
        this.mExpandAnimationRunning = z;
    }

    public void setExpandAnimationPending(boolean z) {
        this.mExpandAnimationPending = z;
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print("  mExpandAnimationPending=");
        printWriter.println(this.mExpandAnimationPending);
        printWriter.print("  mExpandAnimationRunning=");
        printWriter.println(this.mExpandAnimationRunning);
        printWriter.print("  mTouchCancelled=");
        printWriter.println(this.mTouchCancelled);
        printWriter.print("  mTouchActive=");
        printWriter.println(this.mTouchActive);
    }

    public void onScrimVisibilityChanged(int i) {
        LockIcon lockIcon = this.mLockIcon;
        if (lockIcon != null) {
            lockIcon.onScrimVisibilityChanged(i);
        }
    }

    public void onShowingLaunchAffordanceChanged(boolean z) {
        LockIcon lockIcon = this.mLockIcon;
        if (lockIcon != null) {
            lockIcon.onShowingLaunchAffordanceChanged(z);
        }
    }

    public class LayoutParams extends FrameLayout.LayoutParams {
        public boolean ignoreRightInset;

        public LayoutParams(int i, int i2) {
            super(i, i2);
        }

        public LayoutParams(Context context, AttributeSet attributeSet) {
            super(context, attributeSet);
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.StatusBarWindowView_Layout);
            this.ignoreRightInset = typedArrayObtainStyledAttributes.getBoolean(0, false);
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public ActionMode startActionModeForChild(View view, ActionMode.Callback callback, int i) {
        if (i == 1) {
            return startActionMode(view, callback, i);
        }
        return super.startActionModeForChild(view, callback, i);
    }

    private ActionMode createFloatingActionMode(View view, ActionMode.Callback2 callback2) {
        ActionMode actionMode = this.mFloatingActionMode;
        if (actionMode != null) {
            actionMode.finish();
        }
        cleanupFloatingActionModeViews();
        this.mFloatingToolbar = new FloatingToolbar(this.mFakeWindow);
        final FloatingActionMode floatingActionMode = new FloatingActionMode(this.mContext, callback2, view, this.mFloatingToolbar);
        this.mFloatingActionModeOriginatingView = view;
        this.mFloatingToolbarPreDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.phone.StatusBarWindowView.3
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                floatingActionMode.updateViewLocationInWindow();
                return true;
            }
        };
        return floatingActionMode;
    }

    private void setHandledFloatingActionMode(ActionMode actionMode) {
        this.mFloatingActionMode = actionMode;
        this.mFloatingActionMode.invalidate();
        this.mFloatingActionModeOriginatingView.getViewTreeObserver().addOnPreDrawListener(this.mFloatingToolbarPreDrawListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cleanupFloatingActionModeViews() {
        FloatingToolbar floatingToolbar = this.mFloatingToolbar;
        if (floatingToolbar != null) {
            floatingToolbar.dismiss();
            this.mFloatingToolbar = null;
        }
        View view = this.mFloatingActionModeOriginatingView;
        if (view != null) {
            if (this.mFloatingToolbarPreDrawListener != null) {
                view.getViewTreeObserver().removeOnPreDrawListener(this.mFloatingToolbarPreDrawListener);
                this.mFloatingToolbarPreDrawListener = null;
            }
            this.mFloatingActionModeOriginatingView = null;
        }
    }

    private ActionMode startActionMode(View view, ActionMode.Callback callback, int i) {
        ActionModeCallback2Wrapper actionModeCallback2Wrapper = new ActionModeCallback2Wrapper(callback);
        ActionMode actionModeCreateFloatingActionMode = createFloatingActionMode(view, actionModeCallback2Wrapper);
        if (actionModeCreateFloatingActionMode == null || !actionModeCallback2Wrapper.onCreateActionMode(actionModeCreateFloatingActionMode, actionModeCreateFloatingActionMode.getMenu())) {
            return null;
        }
        setHandledFloatingActionMode(actionModeCreateFloatingActionMode);
        return actionModeCreateFloatingActionMode;
    }

    private class ActionModeCallback2Wrapper extends ActionMode.Callback2 {
        private final ActionMode.Callback mWrapped;

        public ActionModeCallback2Wrapper(ActionMode.Callback callback) {
            this.mWrapped = callback;
        }

        @Override // android.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
            return this.mWrapped.onCreateActionMode(actionMode, menu);
        }

        @Override // android.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            StatusBarWindowView.this.requestFitSystemWindows();
            return this.mWrapped.onPrepareActionMode(actionMode, menu);
        }

        @Override // android.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
            return this.mWrapped.onActionItemClicked(actionMode, menuItem);
        }

        @Override // android.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode actionMode) {
            this.mWrapped.onDestroyActionMode(actionMode);
            if (actionMode == StatusBarWindowView.this.mFloatingActionMode) {
                StatusBarWindowView.this.cleanupFloatingActionModeViews();
                StatusBarWindowView.this.mFloatingActionMode = null;
            }
            StatusBarWindowView.this.requestFitSystemWindows();
        }

        @Override // android.view.ActionMode.Callback2
        public void onGetContentRect(ActionMode actionMode, View view, Rect rect) {
            ActionMode.Callback callback = this.mWrapped;
            if (callback instanceof ActionMode.Callback2) {
                ((ActionMode.Callback2) callback).onGetContentRect(actionMode, view, rect);
            } else {
                super.onGetContentRect(actionMode, view, rect);
            }
        }
    }

    private void initTouchSlop() {
        this.mTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
    }

    private void initDownState(MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == 0) {
            this.mInitDownX = motionEvent.getX();
            this.mInitDownY = motionEvent.getY();
        }
    }

    private boolean isBlockWhenPictorialSliding(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float y = motionEvent.getY() - this.mInitDownY;
        return this.mNotificationPanel.isEnterPictorialSlidePage() && ((Math.abs(y) > ((float) this.mTouchSlop) ? 1 : (Math.abs(y) == ((float) this.mTouchSlop) ? 0 : -1)) > 0 && (Math.abs(y) > Math.abs(x - this.mInitDownX) ? 1 : (Math.abs(y) == Math.abs(x - this.mInitDownX) ? 0 : -1)) > 0);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean z = (configuration.uiMode & 48) == 32;
        if (z != this.mLastNightMode) {
            KeyguardFeatureOption.updateGlobalThemeFeature(this.mContext);
            this.mLastNightMode = z;
        }
    }
}
