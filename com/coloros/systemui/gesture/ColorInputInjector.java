package com.coloros.systemui.gesture;

import android.graphics.RectF;
import android.hardware.input.InputManager;
import android.os.SystemClock;
import android.util.Singleton;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.OppoScreenDragUtil;
import com.android.systemui.recents.OverviewProxyService;
import com.coloros.common.util.LogUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorInputInjector implements OverviewProxyService.OverviewProxyListener {
    private static final String TAG = "ColorInputInjector";
    private static final Singleton<ColorInputInjector> sColorInputInjectorSingleton = new Singleton<ColorInputInjector>() { // from class: com.coloros.systemui.gesture.ColorInputInjector.1
        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX INFO: renamed from: create, reason: merged with bridge method [inline-methods] */
        public ColorInputInjector m30create() {
            return new ColorInputInjector();
        }
    };
    private int mScreenHeight;
    private int mScreenWidth;
    private RectF mScreenRegion = new RectF();
    private boolean mShouldInject = true;

    public static ColorInputInjector getInstance() {
        return (ColorInputInjector) sColorInputInjectorSingleton.get();
    }

    public void injectMotionEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.mShouldInject = checkDownEventInScreen(motionEvent);
        }
        if (!this.mShouldInject) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "sourceEvent:" + motionEvent);
            return;
        }
        MotionEvent motionEventResetEvent = resetEvent(motionEvent);
        motionEventResetEvent.setDownTime(motionEventResetEvent.getDownTime() - 1);
        boolean zInjectInputEvent = false;
        try {
            zInjectInputEvent = InputManager.getInstance().injectInputEvent(motionEventResetEvent, 0);
        } catch (Exception e) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "injectMotionEvent error " + e);
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "injectMotionEvent result " + zInjectInputEvent + "event = " + motionEventResetEvent);
    }

    public void injectAllEvent(MotionEvent motionEvent, MotionEvent motionEvent2, List<MotionEvent> list) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "injectAllEvent down: " + motionEvent + " up: " + motionEvent2);
        if (motionEvent != null) {
            injectMotionEvent(motionEvent);
        }
        while (!list.isEmpty()) {
            injectMotionEvent(list.remove(0));
        }
        if (motionEvent2 != null) {
            injectMotionEvent(motionEvent2);
        }
    }

    public void injectKeyEvent(int i) {
        sendEvent(0, i);
        sendEvent(1, i);
    }

    public void setScreenSize(int i, int i2) {
        this.mScreenWidth = i;
        this.mScreenHeight = i2;
        this.mScreenRegion.set(0.0f, 0.0f, this.mScreenWidth, this.mScreenHeight);
    }

    private void sendEvent(int i, int i2) {
        long jUptimeMillis = SystemClock.uptimeMillis();
        InputManager.getInstance().injectInputEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, i, i2, 0, 0, -1, 0, 72, 257), 0);
    }

    @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
    public void notifyInjectAllEvent(MotionEvent motionEvent, MotionEvent motionEvent2, List<MotionEvent> list) {
        injectAllEvent(motionEvent, motionEvent2, list);
    }

    @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
    public void notifyInjectEvent(MotionEvent motionEvent, MotionEvent motionEvent2) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "notifyInjectEvent down: " + motionEvent + " up: " + motionEvent2);
        if (motionEvent != null) {
            injectMotionEvent(motionEvent);
        }
        if (motionEvent2 != null) {
            injectMotionEvent(motionEvent2);
        }
    }

    @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
    public void notifyKeyEvent(int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "notifyKeyEvent key: = " + i);
        injectKeyEvent(i);
    }

    private MotionEvent resetEvent(MotionEvent motionEvent) {
        if (!OppoScreenDragUtil.isOffsetState()) {
            return motionEvent;
        }
        float scale = OppoScreenDragUtil.getScale();
        int offsetX = OppoScreenDragUtil.getOffsetX();
        int offsetY = OppoScreenDragUtil.getOffsetY();
        long downTime = motionEvent.getDownTime();
        long eventTime = motionEvent.getEventTime();
        int action = motionEvent.getAction();
        int pointerCount = motionEvent.getPointerCount();
        MotionEvent.PointerProperties[] pointerPropertiesArr = new MotionEvent.PointerProperties[pointerCount];
        MotionEvent.PointerCoords[] pointerCoordsArr = new MotionEvent.PointerCoords[pointerCount];
        int metaState = motionEvent.getMetaState();
        int buttonState = motionEvent.getButtonState();
        float xPrecision = motionEvent.getXPrecision();
        float yPrecision = motionEvent.getYPrecision();
        int deviceId = motionEvent.getDeviceId();
        int edgeFlags = motionEvent.getEdgeFlags();
        int source = motionEvent.getSource();
        int flags = motionEvent.getFlags();
        int i = 0;
        while (i < pointerCount) {
            pointerPropertiesArr[i] = new MotionEvent.PointerProperties();
            pointerCoordsArr[i] = new MotionEvent.PointerCoords();
            motionEvent.getPointerProperties(i, pointerPropertiesArr[i]);
            motionEvent.getPointerCoords(i, pointerCoordsArr[i]);
            pointerCoordsArr[i].x = (motionEvent.getX(i) * scale) + offsetX;
            pointerCoordsArr[i].y = (motionEvent.getY(i) * scale) + offsetY;
            i++;
            xPrecision = xPrecision;
            buttonState = buttonState;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "offsetEvent scale:" + scale + " offsetX:" + offsetX + " offsetY:" + offsetY);
        motionEvent.recycle();
        return MotionEvent.obtain(downTime, eventTime, action, pointerCount, pointerPropertiesArr, pointerCoordsArr, metaState, buttonState, xPrecision, yPrecision, deviceId, edgeFlags, source, flags);
    }

    private boolean checkDownEventInScreen(MotionEvent motionEvent) {
        if (this.mScreenRegion.contains(motionEvent.getX(), motionEvent.getY())) {
            return true;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "checkDownEventInScreen mScreenRegion:" + this.mScreenRegion + "contains:" + this.mScreenRegion.contains(motionEvent.getX(), motionEvent.getY()) + " event:" + motionEvent);
        return false;
    }
}
