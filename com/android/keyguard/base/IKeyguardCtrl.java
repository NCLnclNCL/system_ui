package com.android.keyguard.base;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
public interface IKeyguardCtrl {
    public static final int APP_TYPE_CALL = 1;
    public static final int APP_TYPE_CAMERA = 4;
    public static final int APP_TYPE_DEFAULT = 0;
    public static final int APP_TYPE_INTENT = 100;
    public static final int APP_TYPE_LAUNCHER = 2;
    public static final int APP_TYPE_MESSAGE = 3;
    public static final int APP_TYPE_MUSIC = 5;
    public static final int APP_TYPE_NOTICE_INTENT = 101;
    public static final int KEYGUARD_EVERYTHING = 0;
    public static final int KEYGUARD_NOT_CHANGE_WALLPAPER = 1;
    public static final int KEYGUARD_NO_HARDWARE_ACCELERATED = 4;
    public static final int KEYGUARD_NO_WALLPAPER_ANIMATION = 2;
    public static final int KEYGUARD_TYPE_APK = 2;
    public static final int KEYGUARD_TYPE_DEFAULT = 1;
    public static final int KEYGUARD_TYPE_NONE = 0;
    public static final int KEYGUARD_TYPE_SECURITY = 3;
    public static final int KEYGUARD_TYPE_SLIDING = 1;

    int beInflated(Context context, ViewGroup viewGroup, int i);

    void checkNeedsInput();

    void cleanUp();

    void dismiss();

    void endMoving(float f, int i);

    View getExactLockView();

    Drawable getExtraWallpaper();

    KeyguardUpdateMonitorCallback getKeyguardUpdateMonitorCallback();

    void handleMoving(float f, int i);

    void hide();

    boolean inNotificationArea(MotionEvent motionEvent);

    int keygaurdType();

    void leatherOpen();

    void onFingerprintEvent(int i, int i2);

    void onFinishedWakingUp();

    void onFirstPointerUp();

    void onRemoveWhenDouble();

    void onRemoveWhenDouble(int i);

    void onScreenTurnedOff();

    void onScreenTurnedOn();

    void onStartedGoingToSleep();

    void onSystemRebooted();

    void readyMoving(int i);

    void reset();

    void setHostCallback(HostCallback hostCallback);

    void setKeyguardVisibility(int i);

    void setOccluded(boolean z);

    void show();

    void verifyUnlock();
}
