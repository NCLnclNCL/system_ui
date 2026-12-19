package com.android.systemui.classifier.brightline;

import android.graphics.Point;
import android.provider.DeviceConfig;
import android.view.MotionEvent;
import com.android.internal.config.sysui.SystemUiDeviceConfigFlags;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
class ZigZagClassifier extends FalsingClassifier {
    private static final float MAX_X_PRIMARY_DEVIANCE = 0.05f;
    private static final float MAX_X_SECONDARY_DEVIANCE = 0.3f;
    private static final float MAX_Y_PRIMARY_DEVIANCE = 0.05f;
    private static final float MAX_Y_SECONDARY_DEVIANCE = 0.3f;
    private final float mMaxXPrimaryDeviance;
    private final float mMaxXSecondaryDeviance;
    private final float mMaxYPrimaryDeviance;
    private final float mMaxYSecondaryDeviance;

    ZigZagClassifier(FalsingDataProvider falsingDataProvider) {
        super(falsingDataProvider);
        this.mMaxXPrimaryDeviance = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_ZIGZAG_X_PRIMARY_DEVIANCE, 0.05f);
        this.mMaxYPrimaryDeviance = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_ZIGZAG_Y_PRIMARY_DEVIANCE, 0.05f);
        this.mMaxXSecondaryDeviance = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_ZIGZAG_X_SECONDARY_DEVIANCE, 0.3f);
        this.mMaxYSecondaryDeviance = DeviceConfig.getFloat("systemui", SystemUiDeviceConfigFlags.BRIGHTLINE_FALSING_ZIGZAG_Y_SECONDARY_DEVIANCE, 0.3f);
    }

    @Override // com.android.systemui.classifier.brightline.FalsingClassifier
    boolean isFalseTouch() {
        List<Point> listRotateVertical;
        float xdpi;
        float f;
        float ydpi;
        if (getRecentMotionEvents().size() < 3) {
            return false;
        }
        if (isHorizontal()) {
            listRotateVertical = rotateHorizontal();
        } else {
            listRotateVertical = rotateVertical();
        }
        float fAbs = Math.abs(listRotateVertical.get(0).x - listRotateVertical.get(listRotateVertical.size() - 1).x);
        float fAbs2 = Math.abs(listRotateVertical.get(0).y - listRotateVertical.get(listRotateVertical.size() - 1).y);
        logDebug("Actual: (" + fAbs + NavigationBarInflaterView.BUTTON_SEPARATOR + fAbs2 + NavigationBarInflaterView.KEY_CODE_END);
        float fAbs3 = 0.0f;
        boolean z = true;
        float fAbs4 = 0.0f;
        float f2 = 0.0f;
        float f3 = 0.0f;
        for (Point point : listRotateVertical) {
            if (z) {
                f2 = point.x;
                f3 = point.y;
                z = false;
            } else {
                fAbs3 += Math.abs(point.x - f2);
                fAbs4 += Math.abs(point.y - f3);
                f2 = point.x;
                f3 = point.y;
                logDebug("(x, y, runningAbsDx, runningAbsDy) - (" + f2 + ", " + f3 + ", " + fAbs3 + ", " + fAbs4 + NavigationBarInflaterView.KEY_CODE_END);
            }
        }
        float f4 = fAbs3 - fAbs;
        float f5 = fAbs4 - fAbs2;
        float xdpi2 = fAbs / getXdpi();
        float ydpi2 = fAbs2 / getYdpi();
        float fSqrt = (float) Math.sqrt((xdpi2 * xdpi2) + (ydpi2 * ydpi2));
        if (fAbs > fAbs2) {
            xdpi = this.mMaxXPrimaryDeviance * fSqrt * getXdpi();
            f = this.mMaxYSecondaryDeviance * fSqrt;
            ydpi = getYdpi();
        } else {
            xdpi = this.mMaxXSecondaryDeviance * fSqrt * getXdpi();
            f = this.mMaxYPrimaryDeviance * fSqrt;
            ydpi = getYdpi();
        }
        float f6 = f * ydpi;
        logDebug("Straightness Deviance: (" + f4 + NavigationBarInflaterView.BUTTON_SEPARATOR + f5 + ") vs (" + xdpi + NavigationBarInflaterView.BUTTON_SEPARATOR + f6 + NavigationBarInflaterView.KEY_CODE_END);
        return f4 > xdpi || f5 > f6;
    }

    private float getAtan2LastPoint() {
        MotionEvent firstMotionEvent = getFirstMotionEvent();
        MotionEvent lastMotionEvent = getLastMotionEvent();
        return (float) Math.atan2(lastMotionEvent.getY() - firstMotionEvent.getY(), lastMotionEvent.getX() - firstMotionEvent.getX());
    }

    private List<Point> rotateVertical() {
        double atan2LastPoint = 1.5707963267948966d - ((double) getAtan2LastPoint());
        logDebug("Rotating to vertical by: " + atan2LastPoint);
        return rotateMotionEvents(getRecentMotionEvents(), -atan2LastPoint);
    }

    private List<Point> rotateHorizontal() {
        double atan2LastPoint = getAtan2LastPoint();
        logDebug("Rotating to horizontal by: " + atan2LastPoint);
        return rotateMotionEvents(getRecentMotionEvents(), atan2LastPoint);
    }

    private List<Point> rotateMotionEvents(List<MotionEvent> list, double d) {
        ArrayList arrayList = new ArrayList();
        double dCos = Math.cos(d);
        double dSin = Math.sin(d);
        MotionEvent motionEvent = list.get(0);
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        for (Iterator<MotionEvent> it = list.iterator(); it.hasNext(); it = it) {
            MotionEvent next = it.next();
            double x2 = next.getX() - x;
            double y2 = next.getY() - y;
            arrayList.add(new Point((int) ((dCos * x2) + (dSin * y2) + ((double) x)), (int) (((-dSin) * x2) + (y2 * dCos) + ((double) y))));
            motionEvent = motionEvent;
        }
        MotionEvent motionEvent2 = motionEvent;
        MotionEvent motionEvent3 = list.get(list.size() - 1);
        Point point = (Point) arrayList.get(0);
        Point point2 = (Point) arrayList.get(arrayList.size() - 1);
        logDebug("Before: (" + motionEvent2.getX() + NavigationBarInflaterView.BUTTON_SEPARATOR + motionEvent2.getY() + "), (" + motionEvent3.getX() + NavigationBarInflaterView.BUTTON_SEPARATOR + motionEvent3.getY() + NavigationBarInflaterView.KEY_CODE_END);
        logDebug("After: (" + point.x + NavigationBarInflaterView.BUTTON_SEPARATOR + point.y + "), (" + point2.x + NavigationBarInflaterView.BUTTON_SEPARATOR + point2.y + NavigationBarInflaterView.KEY_CODE_END);
        return arrayList;
    }
}
