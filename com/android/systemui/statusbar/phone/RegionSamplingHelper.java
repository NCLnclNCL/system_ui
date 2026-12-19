package com.android.systemui.statusbar.phone;

import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Handler;
import android.os.IBinder;
import android.view.CompositionSamplingListener;
import android.view.SurfaceControl;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.ViewTreeObserver;
import com.android.systemui.R;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
public class RegionSamplingHelper implements View.OnAttachStateChangeListener, View.OnLayoutChangeListener {
    private final SamplingCallback mCallback;
    private float mCurrentMedianLuma;
    private boolean mFirstSamplingAfterStart;
    private float mLastMedianLuma;
    private final float mLuminanceChangeThreshold;
    private final float mLuminanceThreshold;
    private final CompositionSamplingListener mSamplingListener;
    private boolean mWaitingOnDraw;
    private WeakReference<View> mWeakSampledView;
    private final Handler mHandler = new Handler();
    private final Runnable mUpdateSamplingListener = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$RegionSamplingHelper$pSsfVRzQ1H9WUV0xYw9vQmpq4Cw
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.updateSamplingListener();
        }
    };
    private final Rect mSamplingRequestBounds = new Rect();
    private final Rect mRegisteredSamplingBounds = new Rect();
    private boolean mSamplingEnabled = false;
    private volatile boolean mSamplingListenerRegistered = false;
    private SurfaceControl mRegisteredStopLayer = null;
    private ViewTreeObserver.OnDrawListener mUpdateOnDraw = new ViewTreeObserver.OnDrawListener() { // from class: com.android.systemui.statusbar.phone.RegionSamplingHelper.1
        @Override // android.view.ViewTreeObserver.OnDrawListener
        public void onDraw() {
            RegionSamplingHelper.this.mHandler.post(RegionSamplingHelper.this.mRemoveDrawRunnable);
            RegionSamplingHelper.this.onDraw();
        }
    };
    private Runnable mRemoveDrawRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.RegionSamplingHelper.2
        @Override // java.lang.Runnable
        public void run() {
            if (RegionSamplingHelper.this.mWeakSampledView.get() == null) {
                return;
            }
            ((View) RegionSamplingHelper.this.mWeakSampledView.get()).getViewTreeObserver().removeOnDrawListener(RegionSamplingHelper.this.mUpdateOnDraw);
        }
    };

    public interface SamplingCallback {
        Rect getSampledRegion(View view);

        default boolean isSamplingEnabled() {
            return true;
        }

        void onRegionDarknessChanged(boolean z);
    }

    public RegionSamplingHelper(View view, SamplingCallback samplingCallback) {
        this.mSamplingListener = new CompositionSamplingListener(view.getContext().getMainExecutor()) { // from class: com.android.systemui.statusbar.phone.RegionSamplingHelper.3
            public void onSampleCollected(float f) {
                if (RegionSamplingHelper.this.mSamplingEnabled) {
                    RegionSamplingHelper.this.updateMediaLuma(f);
                }
            }
        };
        this.mWeakSampledView = new WeakReference<>(view);
        this.mWeakSampledView.get().addOnAttachStateChangeListener(this);
        this.mWeakSampledView.get().addOnLayoutChangeListener(this);
        Resources resources = view.getResources();
        this.mLuminanceThreshold = resources.getFloat(R.dimen.navigation_luminance_threshold);
        if (ColorOSFeatureOption.isColorOSStyle() && isNightMode()) {
            this.mLuminanceChangeThreshold = resources.getFloat(R.dimen.navigation_luminance_change_threshold_night);
        } else {
            this.mLuminanceChangeThreshold = resources.getFloat(R.dimen.navigation_luminance_change_threshold);
        }
        this.mCallback = samplingCallback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDraw() {
        if (this.mWaitingOnDraw) {
            this.mWaitingOnDraw = false;
            updateSamplingListener();
        }
    }

    public void start(Rect rect) {
        if (this.mCallback.isSamplingEnabled()) {
            if (rect != null) {
                this.mSamplingRequestBounds.set(rect);
            }
            this.mSamplingEnabled = true;
            this.mLastMedianLuma = -1.0f;
            this.mFirstSamplingAfterStart = true;
            updateSamplingListener();
        }
    }

    public void stop() {
        this.mSamplingEnabled = false;
        updateSamplingListener();
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewAttachedToWindow(View view) {
        updateSamplingListener();
    }

    @Override // android.view.View.OnAttachStateChangeListener
    public void onViewDetachedFromWindow(View view) {
        postUpdateSamplingListener();
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        updateSamplingRect();
    }

    private void postUpdateSamplingListener() {
        this.mHandler.removeCallbacks(this.mUpdateSamplingListener);
        this.mHandler.post(this.mUpdateSamplingListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSamplingListener() {
        if (this.mWeakSampledView.get() == null) {
            return;
        }
        if (this.mSamplingEnabled && !this.mSamplingRequestBounds.isEmpty() && (this.mWeakSampledView.get().isAttachedToWindow() || this.mFirstSamplingAfterStart)) {
            ViewRootImpl viewRootImpl = this.mWeakSampledView.get().getViewRootImpl();
            IBinder handle = null;
            SurfaceControl surfaceControl = viewRootImpl != null ? viewRootImpl.getSurfaceControl() : null;
            if (surfaceControl == null || !surfaceControl.isValid()) {
                if (!this.mWaitingOnDraw) {
                    this.mWaitingOnDraw = true;
                    if (this.mHandler.hasCallbacks(this.mRemoveDrawRunnable)) {
                        this.mHandler.removeCallbacks(this.mRemoveDrawRunnable);
                    } else {
                        this.mWeakSampledView.get().getViewTreeObserver().addOnDrawListener(this.mUpdateOnDraw);
                    }
                }
                surfaceControl = null;
            }
            if (!this.mSamplingRequestBounds.equals(this.mRegisteredSamplingBounds) || this.mRegisteredStopLayer != surfaceControl) {
                unregisterSamplingListener();
                this.mSamplingListenerRegistered = true;
                CompositionSamplingListener compositionSamplingListener = this.mSamplingListener;
                if (surfaceControl != null && surfaceControl.isValid()) {
                    handle = surfaceControl.getHandle();
                }
                CompositionSamplingListener.register(compositionSamplingListener, 0, handle, this.mSamplingRequestBounds);
                this.mRegisteredSamplingBounds.set(this.mSamplingRequestBounds);
                this.mRegisteredStopLayer = surfaceControl;
            }
            this.mFirstSamplingAfterStart = false;
            return;
        }
        unregisterSamplingListener();
    }

    private void unregisterSamplingListener() {
        if (this.mSamplingListenerRegistered) {
            this.mSamplingListenerRegistered = false;
            this.mRegisteredStopLayer = null;
            this.mRegisteredSamplingBounds.setEmpty();
            CompositionSamplingListener.unregister(this.mSamplingListener);
        }
    }

    private boolean isNightMode() {
        KeyguardHelper keyguardHelper = (KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class);
        if (keyguardHelper != null) {
            return keyguardHelper.isNightMode();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMediaLuma(float f) {
        this.mCurrentMedianLuma = f;
        if (Math.abs(this.mCurrentMedianLuma - this.mLastMedianLuma) > this.mLuminanceChangeThreshold) {
            this.mLastMedianLuma = f;
            this.mCallback.onRegionDarknessChanged(f < this.mLuminanceThreshold);
        }
    }

    public void setCurrentMedianLuma(float f) {
        this.mLastMedianLuma = f;
    }

    public void updateSamplingRect() {
        if (this.mWeakSampledView.get() == null) {
            return;
        }
        Rect sampledRegion = this.mCallback.getSampledRegion(this.mWeakSampledView.get());
        if (this.mSamplingRequestBounds.equals(sampledRegion)) {
            return;
        }
        this.mSamplingRequestBounds.set(sampledRegion);
        updateSamplingListener();
    }
}
