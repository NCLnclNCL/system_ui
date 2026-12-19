package com.android.systemui.classifier.brightline;

import android.provider.DeviceConfig;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import com.android.internal.config.sysui.SystemUiDeviceConfigFlags;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
class DistanceClassifier extends FalsingClassifier {
    private static final float HORIZONTAL_FLING_THRESHOLD_DISTANCE_IN = 1.0f;
    private static final float HORIZONTAL_SWIPE_THRESHOLD_DISTANCE_IN = 3.0f;
    private static final float SCREEN_FRACTION_MAX_DISTANCE = 0.8f;
    private static final float VELOCITY_TO_DISTANCE = 80.0f;
    private static final float VERTICAL_FLING_THRESHOLD_DISTANCE_IN = 1.0f;
    private static final float VERTICAL_SWIPE_THRESHOLD_DISTANCE_IN = 3.0f;
    private DistanceVectors mCachedDistance;
    private boolean mDistanceDirty;
    private final float mHorizontalFlingThresholdPx;
    private final float mHorizontalSwipeThresholdPx;
    private final float mVelocityToDistanceMultiplier;
    private final float mVerticalFlingThresholdPx;
    private final float mVerticalSwipeThresholdPx;

    DistanceClassifier(FalsingDataProvider falsingDataProvider) {
        super(falsingDataProvider);
        this.mVelocityToDistanceMultiplier = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_DISTANCE_VELOCITY_TO_DISTANCE, VELOCITY_TO_DISTANCE);
        float f = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_DISTANCE_HORIZONTAL_FLING_THRESHOLD_IN, 1.0f);
        float f2 = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_DISTANCE_VERTICAL_FLING_THRESHOLD_IN, 1.0f);
        float f3 = DeviceConfig.getFloat("systemui", "brightline_falsing_distance_horizontal_swipe_threshold_in", 3.0f);
        float f4 = DeviceConfig.getFloat("systemui", "brightline_falsing_distance_horizontal_swipe_threshold_in", 3.0f);
        float f5 = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_DISTANCE_SCREEN_FRACTION_MAX_DISTANCE, 0.8f);
        this.mHorizontalFlingThresholdPx = Math.min(getWidthPixels() * f5, f * getXdpi());
        this.mVerticalFlingThresholdPx = Math.min(getHeightPixels() * f5, f2 * getYdpi());
        this.mHorizontalSwipeThresholdPx = Math.min(getWidthPixels() * f5, f3 * getXdpi());
        this.mVerticalSwipeThresholdPx = Math.min(getHeightPixels() * f5, f4 * getYdpi());
        this.mDistanceDirty = true;
    }

    private DistanceVectors getDistances() {
        if (this.mDistanceDirty) {
            this.mCachedDistance = calculateDistances();
            this.mDistanceDirty = false;
        }
        return this.mCachedDistance;
    }

    private DistanceVectors calculateDistances() {
        VelocityTracker velocityTrackerObtain = VelocityTracker.obtain();
        List<MotionEvent> recentMotionEvents = getRecentMotionEvents();
        if (recentMotionEvents.size() < 3) {
            logDebug("Only " + recentMotionEvents.size() + " motion events recorded.");
            return new DistanceVectors(0.0f, 0.0f, 0.0f, 0.0f);
        }
        Iterator<MotionEvent> it = recentMotionEvents.iterator();
        while (it.hasNext()) {
            velocityTrackerObtain.addMovement(it.next());
        }
        velocityTrackerObtain.computeCurrentVelocity(1);
        float xVelocity = velocityTrackerObtain.getXVelocity();
        float yVelocity = velocityTrackerObtain.getYVelocity();
        velocityTrackerObtain.recycle();
        float x = getLastMotionEvent().getX() - getFirstMotionEvent().getX();
        float y = getLastMotionEvent().getY() - getFirstMotionEvent().getY();
        logInfo("dX: " + x + " dY: " + y + " xV: " + xVelocity + " yV: " + yVelocity);
        return new DistanceVectors(x, y, xVelocity, yVelocity);
    }

    @Override // com.android.systemui.classifier.brightline.FalsingClassifier
    public void onTouchEvent(MotionEvent motionEvent) {
        this.mDistanceDirty = true;
    }

    @Override // com.android.systemui.classifier.brightline.FalsingClassifier
    public boolean isFalseTouch() {
        return !getDistances().getPassedFlingThreshold();
    }

    boolean isLongSwipe() {
        boolean passedDistanceThreshold = getDistances().getPassedDistanceThreshold();
        logDebug("Is longSwipe? " + passedDistanceThreshold);
        return passedDistanceThreshold;
    }

    private class DistanceVectors {
        final float mDx;
        final float mDy;
        private final float mVx;
        private final float mVy;

        DistanceVectors(float f, float f2, float f3, float f4) {
            this.mDx = f;
            this.mDy = f2;
            this.mVx = f3;
            this.mVy = f4;
        }

        boolean getPassedDistanceThreshold() {
            if (DistanceClassifier.this.isHorizontal()) {
                FalsingClassifier.logDebug("Horizontal swipe distance: " + Math.abs(this.mDx));
                FalsingClassifier.logDebug("Threshold: " + DistanceClassifier.this.mHorizontalSwipeThresholdPx);
                return Math.abs(this.mDx) >= DistanceClassifier.this.mHorizontalSwipeThresholdPx;
            }
            FalsingClassifier.logDebug("Vertical swipe distance: " + Math.abs(this.mDy));
            FalsingClassifier.logDebug("Threshold: " + DistanceClassifier.this.mVerticalSwipeThresholdPx);
            return Math.abs(this.mDy) >= DistanceClassifier.this.mVerticalSwipeThresholdPx;
        }

        boolean getPassedFlingThreshold() {
            float f = this.mDx + (this.mVx * DistanceClassifier.this.mVelocityToDistanceMultiplier);
            float f2 = this.mDy + (this.mVy * DistanceClassifier.this.mVelocityToDistanceMultiplier);
            if (DistanceClassifier.this.isHorizontal()) {
                FalsingClassifier.logDebug("Horizontal swipe and fling distance: " + this.mDx + ", " + (this.mVx * DistanceClassifier.this.mVelocityToDistanceMultiplier));
                StringBuilder sb = new StringBuilder();
                sb.append("Threshold: ");
                sb.append(DistanceClassifier.this.mHorizontalFlingThresholdPx);
                FalsingClassifier.logDebug(sb.toString());
                return Math.abs(f) >= DistanceClassifier.this.mHorizontalFlingThresholdPx;
            }
            FalsingClassifier.logDebug("Vertical swipe and fling distance: " + this.mDy + ", " + (this.mVy * DistanceClassifier.this.mVelocityToDistanceMultiplier));
            StringBuilder sb2 = new StringBuilder();
            sb2.append("Threshold: ");
            sb2.append(DistanceClassifier.this.mVerticalFlingThresholdPx);
            FalsingClassifier.logDebug(sb2.toString());
            return Math.abs(f2) >= DistanceClassifier.this.mVerticalFlingThresholdPx;
        }
    }
}
