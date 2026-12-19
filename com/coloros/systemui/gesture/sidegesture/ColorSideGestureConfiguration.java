package com.coloros.systemui.gesture.sidegesture;

import android.content.res.Resources;
import android.graphics.Point;
import android.view.Display;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGestureConfiguration {
    public static final float ANIM_BACK_DISTANCE = 32.3f;
    private static final float ANIM_CANCEL_DISTANCE = 8.8f;
    private static final float ANIM_RADIUS = 104.5f;
    private static final float ANIM_SWITCH_DISTANCE = 38.6f;
    private static final float BEZIER_CONTROL_OFFSET_1 = 56.0f;
    private static final float BEZIER_CONTROL_OFFSET_BACK_2 = 33.3f;
    private static final float BRZIER_CONTROL_OFFSET_SWITCH_2 = 39.0f;
    public static final int BRZIER_VIEW_ALPHA = 180;
    public static final int BRZIER_VIEW_ALPHA_REALME = 25;
    public static final long BRZIER_VIEW_EXIT_ANIM_DURATION = 200;
    public static final int BRZIER_VIEW_PAINT_WIDTH = 12;
    public static final long BRZIER_VIEW_START_ANIM_DURATION = 200;
    public static final long DETECT_SWITCH_APP_DURATION = 500;
    private static final int EDGE_PANEL_HEIGHT = 100;
    private static final int EDGE_PANEL_WIDTH = 40;
    public static final float GESTURE_BACK_DISTANCE = 100.0f;
    public static final float GESTURE_SWITCH_APP_DISTANCE = 172.0f;
    public static final float GETURE_CANCEL_DISTANCE = 45.0f;
    public static final long ICON_EXIT_ANIM_DELAY = 0;
    public static final long ICON_EXIT_ANIM_DURATION = 20;
    public static final float ICON_SIZE = 18.0f;
    public static final long ICON_START_ANIM_DELAY = 0;
    public static final long ICON_START_ANIM_DURATION = 100;
    public static final int LANDSCAPE_DETECT_RANGE = 10;
    public static final float LANDSCAPE_NON_DETECT_SCALE = 0.3f;
    public static final int LEFT_SIDE = 0;
    public static final int LEFT_VIEW = 0;
    public static final int MSG_CONFIG_CHANGED = 1;
    public static final int MSG_GESTURE_FAILED = 0;
    public static final int NON_SIDE = -1;
    public static final float PORTRAIT_NON_DETECT_SCALE = 0.4f;
    public static final long RECYCLE_ANIM_DURATION = 500;
    public static final int RIGHT_SIDE = 1;
    public static final int RIGHT_VIEW = 1;
    public static final int SIDE_GESTURE_BACK = 2;
    public static final int SIDE_GESTURE_CANCEL = 1;
    public static final int SIDE_GESTURE_OUT_OF_RANGE = 4;
    public static final int SIDE_GESTURE_PRE_DETECT = 0;
    public static final int SIDE_GESTURE_STOPPED = -1;
    public static final int SIDE_GESTURE_SWITCH_APP = 3;
    public static final String TAG = "ColorSideGesture";
    public static final float TRANSLATE_SCALE = 0.32299998f;
    public static Display sDisplay;
    private static int sScreenHeight;
    private static int sScreenWidth;

    public ColorSideGestureConfiguration(Display display) {
        Point point = new Point();
        display.getRealSize(point);
        sScreenWidth = Math.min(point.x, point.y);
        sScreenHeight = Math.max(point.x, point.y);
        sDisplay = display;
    }

    public static int getCancelDistance() {
        return convertDpToPixel(45.0f);
    }

    public static int getBackDistance() {
        return convertDpToPixel(100.0f);
    }

    public static int getSwitchAppDistance() {
        return convertDpToPixel(172.0f);
    }

    public static int getWindowHeight(int i) {
        return (int) ((getScreenHeight(i) * 0.6f) + getAnimRadius());
    }

    public static int getWindowWidth() {
        return convertDpToPixel(ANIM_SWITCH_DISTANCE);
    }

    public static int getAnimRadius() {
        return convertDpToPixel(ANIM_RADIUS);
    }

    public static int getBezierControlOffset1() {
        return convertDpToPixel(BEZIER_CONTROL_OFFSET_1);
    }

    public static int getBezierControlOffsetBack2() {
        return convertDpToPixel(BEZIER_CONTROL_OFFSET_BACK_2);
    }

    public static int getBezierControlOffsetSwitch2() {
        return convertDpToPixel(BRZIER_CONTROL_OFFSET_SWITCH_2);
    }

    public static int getAnimBackDistance() {
        return convertDpToPixel(32.3f);
    }

    public static int getAnimSwitchDistance() {
        return convertDpToPixel(ANIM_SWITCH_DISTANCE);
    }

    public static int getAnimCancelDistance() {
        return convertDpToPixel(ANIM_CANCEL_DISTANCE);
    }

    private static int convertDpToPixel(float f) {
        return (int) (f * Resources.getSystem().getDisplayMetrics().density);
    }

    public static int getScreenHeight(int i) {
        if (i == 0 || i == 2) {
            return sScreenHeight;
        }
        if (i == 1 || i == 3) {
            return sScreenWidth;
        }
        return sScreenHeight;
    }

    public static int getScreenWidth(int i) {
        if (i == 0 || i == 2) {
            return sScreenWidth;
        }
        if (i == 1 || i == 3) {
            return sScreenHeight;
        }
        return sScreenWidth;
    }

    public static int boundToRange(int i, int i2, int i3) {
        return Math.max(i2, Math.min(i, i3));
    }

    public static int getIconSize() {
        return convertDpToPixel(18.0f);
    }

    public static int getMinIconOffset() {
        return -getIconSize();
    }

    public static int getMaxIconOffset() {
        return (getAnimBackDistance() - getAnimCancelDistance()) - getIconSize();
    }

    public static int getEdgePanelHeight() {
        return convertDpToPixel(100.0f);
    }

    public static int getEdgePanelWidth() {
        return convertDpToPixel(40.0f);
    }

    public static int getSide(int i, int i2) {
        return i < getScreenWidth(i2) / 2 ? 0 : 1;
    }

    public static void updateScreenSize() {
        Point point = new Point();
        sDisplay.getRealSize(point);
        sScreenWidth = Math.min(point.x, point.y);
        sScreenHeight = Math.max(point.x, point.y);
    }
}
