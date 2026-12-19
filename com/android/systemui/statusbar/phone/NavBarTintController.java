package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Handler;
import android.view.CompositionSamplingListener;
import android.view.View;
import com.android.systemui.R;
import com.android.systemui.shared.system.QuickStepContract;
import com.coloros.common.util.ResourceUtil;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarTintController implements View.OnAttachStateChangeListener, View.OnLayoutChangeListener {
    public static final int DEFAULT_COLOR_ADAPT_TRANSITION_TIME = 1700;
    public static final int MIN_COLOR_ADAPT_TRANSITION_TIME = 400;
    private float mCurrentMedianLuma;
    private float mLastMedianLuma;
    private final LightBarTransitionsController mLightBarController;
    private final float mLuminanceChangeThreshold;
    private final float mLuminanceThreshold;
    private final int mNavBarHeight;
    private final int mNavColorSampleMargin;
    private final NavigationBarView mNavigationBarView;
    private CompositionSamplingListener mSamplingListener;
    private boolean mUpdateOnNextDraw;
    private boolean mWindowVisible;
    private final Handler mHandler = new Handler();
    private int mNavBarMode = 0;
    private final Runnable mUpdateSamplingListener = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavBarTintController$2EUeUMrCltge35I4yojwTXFosWM
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.updateSamplingListener();
        }
    };
    private final Rect mSamplingBounds = new Rect();
    private boolean mSamplingEnabled = false;
    private boolean mSamplingListenerRegistered = false;

    private void requestUpdateSamplingListener() {
    }

    public NavBarTintController(NavigationBarView navigationBarView, LightBarTransitionsController lightBarTransitionsController) {
        this.mNavigationBarView = navigationBarView;
        this.mNavigationBarView.addOnAttachStateChangeListener(this);
        this.mNavigationBarView.addOnLayoutChangeListener(this);
        this.mLightBarController = lightBarTransitionsController;
        Resources resources = navigationBarView.getResources();
        this.mNavBarHeight = resources.getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height);
        this.mNavColorSampleMargin = resources.getDimensionPixelSize(R.dimen.navigation_handle_sample_horizontal_margin);
        this.mLuminanceThreshold = resources.getFloat(R.dimen.navigation_luminance_threshold);
        this.mLuminanceChangeThreshold = resources.getFloat(R.dimen.navigation_luminance_change_threshold);
    }

    void onDraw() {
        if (this.mUpdateOnNextDraw) {
            this.mUpdateOnNextDraw = false;
            requestUpdateSamplingListener();
        }
    }

    void start() {
        if (isEnabled(this.mNavigationBarView.getContext(), this.mNavBarMode)) {
            this.mSamplingEnabled = true;
            requestUpdateSamplingListener();
        }
    }

    void stop() {
        this.mSamplingEnabled = false;
        requestUpdateSamplingListener();
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewAttachedToWindow(View view) {
        requestUpdateSamplingListener();
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewDetachedFromWindow(View view) {
        requestUpdateSamplingListener();
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.mSamplingBounds.setEmpty();
        View currentView = this.mNavigationBarView.getHomeHandle().getCurrentView();
        if (currentView != null) {
            int[] iArr = new int[2];
            currentView.getLocationOnScreen(iArr);
            Point point = new Point();
            currentView.getContext().getDisplay().getRealSize(point);
            Rect rect = new Rect(iArr[0] - this.mNavColorSampleMargin, point.y - this.mNavBarHeight, iArr[0] + currentView.getWidth() + this.mNavColorSampleMargin, point.y);
            if (rect.equals(this.mSamplingBounds)) {
                return;
            }
            this.mSamplingBounds.set(rect);
            requestUpdateSamplingListener();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSamplingListener() {
        if (this.mSamplingListenerRegistered) {
            this.mSamplingListenerRegistered = false;
            CompositionSamplingListener.unregister(this.mSamplingListener);
        }
        if (this.mSamplingEnabled && this.mWindowVisible && !this.mSamplingBounds.isEmpty() && this.mNavigationBarView.isAttachedToWindow()) {
            if (!this.mNavigationBarView.getViewRootImpl().getSurfaceControl().isValid()) {
                this.mUpdateOnNextDraw = true;
            } else {
                this.mSamplingListenerRegistered = true;
                CompositionSamplingListener.register(this.mSamplingListener, 0, this.mNavigationBarView.getViewRootImpl().getSurfaceControl().getHandle(), this.mSamplingBounds);
            }
        }
    }

    private void updateTint(float f) {
        this.mLastMedianLuma = f;
        if (Math.abs(this.mCurrentMedianLuma - this.mLastMedianLuma) > this.mLuminanceChangeThreshold) {
            if (f > this.mLuminanceThreshold) {
                this.mLightBarController.setIconsDark(true, true);
            } else {
                this.mLightBarController.setIconsDark(false, true);
            }
            this.mCurrentMedianLuma = f;
        }
    }

    public void setWindowVisible(boolean z) {
        this.mWindowVisible = z;
        requestUpdateSamplingListener();
    }

    public void onNavigationModeChanged(int i) {
        this.mNavBarMode = i;
    }

    void dump(PrintWriter printWriter) {
        printWriter.println("NavBarTintController:");
        printWriter.println("  navBar isAttached: " + this.mNavigationBarView.isAttachedToWindow());
        StringBuilder sb = new StringBuilder();
        sb.append("  navBar isScValid: ");
        sb.append(this.mNavigationBarView.isAttachedToWindow() ? Boolean.valueOf(this.mNavigationBarView.getViewRootImpl().getSurfaceControl().isValid()) : "false");
        printWriter.println(sb.toString());
        printWriter.println("  mSamplingListenerRegistered: " + this.mSamplingListenerRegistered);
        printWriter.println("  mSamplingBounds: " + this.mSamplingBounds);
        printWriter.println("  mLastMedianLuma: " + this.mLastMedianLuma);
        printWriter.println("  mCurrentMedianLuma: " + this.mCurrentMedianLuma);
        printWriter.println("  mWindowVisible: " + this.mWindowVisible);
    }

    public static boolean isEnabled(Context context, int i) {
        return context.getDisplayId() == 0 && QuickStepContract.isGesturalMode(i);
    }
}
