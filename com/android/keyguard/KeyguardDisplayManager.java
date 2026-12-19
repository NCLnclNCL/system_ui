package com.android.keyguard;

import android.app.Presentation;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.media.MediaRouter;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SparseArray;
import android.view.Display;
import android.view.DisplayInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.keyguard.clock.ClockSwitchHelper;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes.dex */
public class KeyguardDisplayManager {
    private static boolean DEBUG = true;
    protected static final String TAG = "KeyguardDisplayManager";
    private final Context mContext;
    private final DisplayManager mDisplayService;
    private final InjectionInflationController mInjectableInflater;
    private int mLastDensity;
    private int mLastHeight;
    private int mLastWidth;
    private final MediaRouter mMediaRouter;
    private boolean mShowing;
    private final DisplayInfo mTmpDisplayInfo = new DisplayInfo();
    private final SparseArray<Presentation> mPresentations = new SparseArray<>();
    private final NavigationBarController mNavBarController = (NavigationBarController) Dependency.get(NavigationBarController.class);
    private final DisplayManager.DisplayListener mDisplayListener = new DisplayManager.DisplayListener() { // from class: com.android.keyguard.KeyguardDisplayManager.1
        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
            Display display = KeyguardDisplayManager.this.mDisplayService.getDisplay(i);
            if (KeyguardDisplayManager.this.mShowing) {
                KeyguardDisplayManager.this.updateNavigationBarVisibility(i, false);
                KeyguardDisplayManager.this.showPresentation(display);
            }
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            Display display;
            Presentation presentation;
            if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
                KeyguardDisplayManager.this.dispatchDisplayChanged(i);
            }
            if (i == 0 || (display = KeyguardDisplayManager.this.mDisplayService.getDisplay(i)) == null || !KeyguardDisplayManager.this.mShowing || (presentation = (Presentation) KeyguardDisplayManager.this.mPresentations.get(i)) == null || presentation.getDisplay().equals(display)) {
                return;
            }
            KeyguardDisplayManager.this.hidePresentation(i);
            KeyguardDisplayManager.this.showPresentation(display);
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
            KeyguardDisplayManager.this.hidePresentation(i);
        }
    };
    private final MediaRouter.SimpleCallback mMediaRouterCallback = new MediaRouter.SimpleCallback() { // from class: com.android.keyguard.KeyguardDisplayManager.2
        @Override // android.media.MediaRouter.SimpleCallback, android.media.MediaRouter.Callback
        public void onRouteSelected(MediaRouter mediaRouter, int i, MediaRouter.RouteInfo routeInfo) {
            if (KeyguardDisplayManager.DEBUG) {
                Log.d(KeyguardDisplayManager.TAG, "onRouteSelected: type=" + i + ", info=" + routeInfo);
            }
            KeyguardDisplayManager keyguardDisplayManager = KeyguardDisplayManager.this;
            keyguardDisplayManager.updateDisplays(keyguardDisplayManager.mShowing);
        }

        @Override // android.media.MediaRouter.SimpleCallback, android.media.MediaRouter.Callback
        public void onRouteUnselected(MediaRouter mediaRouter, int i, MediaRouter.RouteInfo routeInfo) {
            if (KeyguardDisplayManager.DEBUG) {
                Log.d(KeyguardDisplayManager.TAG, "onRouteUnselected: type=" + i + ", info=" + routeInfo);
            }
            KeyguardDisplayManager keyguardDisplayManager = KeyguardDisplayManager.this;
            keyguardDisplayManager.updateDisplays(keyguardDisplayManager.mShowing);
        }

        @Override // android.media.MediaRouter.Callback
        public void onRoutePresentationDisplayChanged(MediaRouter mediaRouter, MediaRouter.RouteInfo routeInfo) {
            if (KeyguardDisplayManager.DEBUG) {
                Log.d(KeyguardDisplayManager.TAG, "onRoutePresentationDisplayChanged: info=" + routeInfo);
            }
            KeyguardDisplayManager keyguardDisplayManager = KeyguardDisplayManager.this;
            keyguardDisplayManager.updateDisplays(keyguardDisplayManager.mShowing);
        }
    };

    public KeyguardDisplayManager(Context context, InjectionInflationController injectionInflationController) {
        this.mContext = context;
        this.mInjectableInflater = injectionInflationController;
        this.mMediaRouter = (MediaRouter) this.mContext.getSystemService(MediaRouter.class);
        this.mDisplayService = (DisplayManager) this.mContext.getSystemService(DisplayManager.class);
        this.mDisplayService.registerDisplayListener(this.mDisplayListener, null);
        if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
            initMetricsInfo();
        }
    }

    private boolean isKeyguardShowable(Display display) {
        if (display == null) {
            if (DEBUG) {
                Log.i(TAG, "Cannot show Keyguard on null display");
            }
            return false;
        }
        if (display.getDisplayId() == 0) {
            if (DEBUG) {
                Log.i(TAG, "Do not show KeyguardPresentation on the default display");
            }
            return false;
        }
        display.getDisplayInfo(this.mTmpDisplayInfo);
        if ((this.mTmpDisplayInfo.flags & 4) == 0) {
            return true;
        }
        if (DEBUG) {
            Log.i(TAG, "Do not show KeyguardPresentation on a private display");
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean showPresentation(Display display) {
        if (!isKeyguardShowable(display)) {
            return false;
        }
        if (DEBUG) {
            Log.i(TAG, "Keyguard enabled on display: " + display);
        }
        final int displayId = display.getDisplayId();
        if (this.mPresentations.get(displayId) == null) {
            KeyguardPresentation keyguardPresentation = new KeyguardPresentation(this.mContext, display, this.mInjectableInflater);
            keyguardPresentation.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.android.keyguard.-$$Lambda$KeyguardDisplayManager$aDNbCRMbiN2e5OjkGdRkys94554
                @Override // android.content.DialogInterface.OnDismissListener
                public final void onDismiss(DialogInterface dialogInterface) {
                    this.f$0.lambda$showPresentation$0$KeyguardDisplayManager(displayId, dialogInterface);
                }
            });
            try {
                keyguardPresentation.show();
            } catch (WindowManager.InvalidDisplayException e) {
                Log.w(TAG, "Invalid display:", e);
                keyguardPresentation = null;
            }
            if (keyguardPresentation != null) {
                this.mPresentations.append(displayId, keyguardPresentation);
                return true;
            }
        }
        return false;
    }

    public /* synthetic */ void lambda$showPresentation$0$KeyguardDisplayManager(int i, DialogInterface dialogInterface) {
        if (this.mPresentations.get(i) != null) {
            this.mPresentations.remove(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hidePresentation(int i) {
        Presentation presentation = this.mPresentations.get(i);
        if (presentation != null) {
            presentation.dismiss();
            this.mPresentations.remove(i);
        }
    }

    public void show() {
        if (!this.mShowing) {
            if (DEBUG) {
                Log.v(TAG, TestModeReceiver.EXTRA_TEST_MODE_SHOW);
            }
            this.mMediaRouter.addCallback(4, this.mMediaRouterCallback, 8);
            updateDisplays(true);
        }
        this.mShowing = true;
    }

    public void hide() {
        if (this.mShowing) {
            if (DEBUG) {
                Log.v(TAG, NavigationBarInflaterView.NAV_HIDE);
            }
            this.mMediaRouter.removeCallback(this.mMediaRouterCallback);
            updateDisplays(false);
        }
        this.mShowing = false;
    }

    protected boolean updateDisplays(boolean z) {
        boolean zShowPresentation;
        if (z) {
            zShowPresentation = false;
            for (Display display : this.mDisplayService.getDisplays()) {
                updateNavigationBarVisibility(display.getDisplayId(), false);
                zShowPresentation |= showPresentation(display);
            }
        } else {
            zShowPresentation = this.mPresentations.size() > 0;
            for (int size = this.mPresentations.size() - 1; size >= 0; size--) {
                updateNavigationBarVisibility(this.mPresentations.keyAt(size), true);
                this.mPresentations.valueAt(size).dismiss();
            }
            this.mPresentations.clear();
        }
        return zShowPresentation;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNavigationBarVisibility(int i, boolean z) {
        NavigationBarView navigationBarView;
        if (i == 0 || (navigationBarView = this.mNavBarController.getNavigationBarView(i)) == null) {
            return;
        }
        if (z) {
            navigationBarView.getRootView().setVisibility(0);
        } else {
            navigationBarView.getRootView().setVisibility(8);
        }
    }

    @VisibleForTesting
    static final class KeyguardPresentation extends Presentation {
        private static final int MOVE_CLOCK_TIMEOUT = 10000;
        private static final int VIDEO_SAFE_REGION = 80;
        private KeyguardStatusView mClock;
        private Context mContext;
        private final InjectionInflationController mInjectableInflater;
        private View mKeyguardLockIcon;
        private int mMarginLeft;
        private int mMarginTop;
        Runnable mMoveTextRunnable;
        private int mUsableHeight;
        private int mUsableWidth;

        KeyguardPresentation(Context context, Display display, InjectionInflationController injectionInflationController) {
            super(context, display, R.style.Theme_SystemUI_KeyguardPresentation);
            this.mMoveTextRunnable = new Runnable() { // from class: com.android.keyguard.KeyguardDisplayManager.KeyguardPresentation.1
                @Override // java.lang.Runnable
                public void run() {
                    int iRandom = KeyguardPresentation.this.mMarginLeft + ((int) (Math.random() * ((double) (KeyguardPresentation.this.mUsableWidth - KeyguardPresentation.this.mClock.getWidth()))));
                    int iRandom2 = KeyguardPresentation.this.mMarginTop + ((int) (Math.random() * ((double) (KeyguardPresentation.this.mUsableHeight - KeyguardPresentation.this.mClock.getHeight()))));
                    KeyguardPresentation.this.mClock.setTranslationX(iRandom);
                    KeyguardPresentation.this.mClock.setTranslationY(iRandom2);
                    KeyguardPresentation.this.mClock.refreshTime();
                    KeyguardPresentation.this.mClock.postDelayed(KeyguardPresentation.this.mMoveTextRunnable, 10000L);
                }
            };
            this.mContext = context;
            this.mInjectableInflater = injectionInflationController;
            getWindow().setType(2009);
            setCancelable(false);
        }

        @Override // android.app.Dialog, android.view.Window.Callback
        public void onDetachedFromWindow() {
            this.mClock.removeCallbacks(this.mMoveTextRunnable);
        }

        @Override // android.app.Dialog
        protected void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            Point point = new Point();
            getDisplay().getSize(point);
            this.mUsableWidth = (point.x * 80) / 100;
            this.mUsableHeight = (point.y * 80) / 100;
            this.mMarginLeft = (point.x * 20) / 200;
            this.mMarginTop = (point.y * 20) / 200;
            setContentView(this.mInjectableInflater.injectable(LayoutInflater.from(getContext())).inflate(R.layout.keyguard_presentation, (ViewGroup) null));
            getWindow().getDecorView().setSystemUiVisibility(1792);
            getWindow().setNavigationBarContrastEnforced(false);
            getWindow().setNavigationBarColor(0);
            this.mClock = (KeyguardStatusView) findViewById(R.id.clock);
            this.mKeyguardLockIcon = findViewById(R.id.keyguard_lock_icon);
            Context context = this.mContext;
            if (context != null) {
                ClockSwitchHelper.getInstance(context).refreshClockType(true);
                if (!ClockSwitchHelper.getInstance(this.mContext).shouldShowDualClock()) {
                    this.mKeyguardLockIcon.post(new Runnable() { // from class: com.android.keyguard.KeyguardDisplayManager.KeyguardPresentation.2
                        @Override // java.lang.Runnable
                        public void run() {
                            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) KeyguardPresentation.this.mKeyguardLockIcon.getLayoutParams();
                            layoutParams.leftMargin = KeyguardPresentation.this.mKeyguardLockIcon.getLeft() / 2;
                            layoutParams.gravity = 0;
                            KeyguardPresentation.this.mKeyguardLockIcon.setLayoutParams(layoutParams);
                        }
                    });
                }
            }
            this.mClock.post(this.mMoveTextRunnable);
        }
    }

    public void initMetricsInfo() {
        this.mLastDensity = KeyguardUtils.getInitialDisplayDensity();
        Display display = this.mDisplayService.getDisplay(0);
        if (display != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            display.getMetrics(displayMetrics);
            this.mLastWidth = displayMetrics.widthPixels;
            this.mLastHeight = displayMetrics.heightPixels;
        }
    }

    public void dispatchDisplayChanged(int i) {
        int i2;
        int i3;
        Display display = this.mDisplayService.getDisplay(i);
        if (display != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            display.getMetrics(displayMetrics);
            i2 = displayMetrics.widthPixels;
            i3 = displayMetrics.heightPixels;
        } else {
            i2 = 0;
            i3 = 0;
        }
        boolean z = this.mLastWidth == i3 && this.mLastHeight == i2;
        boolean z2 = (this.mLastWidth == i2 && this.mLastHeight == i3) ? false : true;
        int initialDisplayDensity = KeyguardUtils.getInitialDisplayDensity();
        KgdLogUtil.normal(TAG, "dispatchDisplayChanged width = " + i2 + " height = " + i3 + " density = " + initialDisplayDensity);
        if (this.mLastDensity != initialDisplayDensity) {
            this.mLastDensity = initialDisplayDensity;
            KgdLogUtil.normal(TAG, "setInitialDisplayDensity " + initialDisplayDensity);
            KeyguardUtils.setInitialDisplayDensity(initialDisplayDensity);
        }
        if (!z2 || z) {
            return;
        }
        this.mLastWidth = i2;
        this.mLastHeight = i3;
        ScreenResolutionHelper.getInstance(this.mContext).updateBaseDisplaySize();
        KgdLogUtil.normal(TAG, "handleResolutionChanged");
        KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().handleResolutionChanged();
    }
}
