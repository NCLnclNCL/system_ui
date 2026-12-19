package com.android.systemui.classifier.brightline;

import android.hardware.SensorEvent;
import android.view.MotionEvent;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
abstract class FalsingClassifier {
    private final FalsingDataProvider mDataProvider;

    abstract boolean isFalseTouch();

    /* JADX INFO: Access modifiers changed from: package-private */
    public void onSensorEvent(SensorEvent sensorEvent) {
    }

    void onSessionEnded() {
    }

    void onSessionStarted() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void onTouchEvent(MotionEvent motionEvent) {
    }

    FalsingClassifier(FalsingDataProvider falsingDataProvider) {
        this.mDataProvider = falsingDataProvider;
    }

    List<MotionEvent> getRecentMotionEvents() {
        return this.mDataProvider.getRecentMotionEvents();
    }

    MotionEvent getFirstMotionEvent() {
        return this.mDataProvider.getFirstRecentMotionEvent();
    }

    MotionEvent getLastMotionEvent() {
        return this.mDataProvider.getLastMotionEvent();
    }

    boolean isHorizontal() {
        return this.mDataProvider.isHorizontal();
    }

    boolean isRight() {
        return this.mDataProvider.isRight();
    }

    boolean isVertical() {
        return this.mDataProvider.isVertical();
    }

    boolean isUp() {
        return this.mDataProvider.isUp();
    }

    float getAngle() {
        return this.mDataProvider.getAngle();
    }

    int getWidthPixels() {
        return this.mDataProvider.getWidthPixels();
    }

    int getHeightPixels() {
        return this.mDataProvider.getHeightPixels();
    }

    float getXdpi() {
        return this.mDataProvider.getXdpi();
    }

    float getYdpi() {
        return this.mDataProvider.getYdpi();
    }

    final int getInteractionType() {
        return this.mDataProvider.getInteractionType();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public final void setInteractionType(int i) {
        this.mDataProvider.setInteractionType(i);
    }

    static void logDebug(String str) {
        BrightLineFalsingManager.logDebug(str);
    }

    static void logInfo(String str) {
        BrightLineFalsingManager.logInfo(str);
    }

    static void logError(String str) {
        BrightLineFalsingManager.logError(str);
    }
}
