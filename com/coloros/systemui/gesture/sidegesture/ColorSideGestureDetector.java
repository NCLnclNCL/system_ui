package com.coloros.systemui.gesture.sidegesture;

import android.content.Context;
import android.graphics.PointF;
import android.os.Handler;
import android.os.Message;
import android.view.Display;
import android.view.MotionEvent;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.navbar.observer.SwipeSideGestureSwitchAppObserver;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGestureDetector {
    private SideGestureCallback mCallback;
    private Context mContext;
    private Display mDisplay;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private int mGestureState = -1;
    private boolean mSwipeSuccess = false;
    private int mSwipeSide = -1;
    private boolean mSwitchAppState = false;
    private boolean mInterceptGesture = false;
    private Handler mHandler = new Handler() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureDetector.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                ColorSideGestureDetector.this.mInterceptGesture = true;
                ColorSideGestureDetector.this.resetGestureState();
            } else {
                if (i != 1) {
                    return;
                }
                ColorSideGestureDetector.this.mInterceptGesture = true;
                ColorSideGestureDetector.this.resetGestureState();
                ColorSideGestureDetector colorSideGestureDetector = ColorSideGestureDetector.this;
                colorSideGestureDetector.mRotation = colorSideGestureDetector.mDisplay.getRotation();
            }
        }
    };
    private Runnable mSwitchAppRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureDetector$-8SVmspPmncCTkgDa79lqeZSdss
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$ColorSideGestureDetector();
        }
    };

    public /* synthetic */ void lambda$new$0$ColorSideGestureDetector() {
        this.mSwitchAppState = true;
    }

    public ColorSideGestureDetector(Context context, Display display, SideGestureCallback sideGestureCallback) {
        this.mContext = context;
        this.mDisplay = display;
        this.mCallback = sideGestureCallback;
        this.mRotation = this.mDisplay.getRotation();
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0048  */
    public void handleTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            resetGestureState();
            this.mScreenHeight = ColorSideGestureConfiguration.getScreenHeight(this.mRotation);
            this.mScreenWidth = ColorSideGestureConfiguration.getScreenWidth(this.mRotation);
            this.mInterceptGesture = false;
            this.mGestureState = 0;
            this.mSwipeSide = ColorSideGestureConfiguration.getSide((int) motionEvent.getX(), this.mRotation);
            this.mCallback.onDownEvent(this.mSwipeSide);
        } else if (actionMasked == 1) {
            if (this.mSwipeSuccess && !this.mInterceptGesture) {
                int x = (int) motionEvent.getX();
                int y = (int) motionEvent.getY();
                this.mGestureState = detectGestureState(x, y, this.mSwipeSide);
                this.mCallback.onGestureFinished(new GesturePointContainer(new PointF(x, y), this.mGestureState, this.mSwipeSide, this.mRotation, this.mScreenHeight, this.mScreenWidth));
            }
            this.mCallback.onUpEvent(this.mSwipeSide);
        } else if (actionMasked != 2) {
            if (actionMasked == 3) {
                if (this.mSwipeSuccess) {
                    int x2 = (int) motionEvent.getX();
                    int y2 = (int) motionEvent.getY();
                    this.mGestureState = detectGestureState(x2, y2, this.mSwipeSide);
                    this.mCallback.onGestureFinished(new GesturePointContainer(new PointF(x2, y2), this.mGestureState, this.mSwipeSide, this.mRotation, this.mScreenHeight, this.mScreenWidth));
                }
                this.mCallback.onUpEvent(this.mSwipeSide);
            }
        } else if (this.mSwipeSuccess && !this.mInterceptGesture) {
            int x3 = (int) motionEvent.getX();
            int y3 = (int) motionEvent.getY();
            this.mGestureState = detectGestureState(x3, y3, this.mSwipeSide);
            this.mCallback.onTransitionView(new GesturePointContainer(new PointF(x3, y3), this.mGestureState, this.mSwipeSide, this.mRotation, this.mScreenHeight, this.mScreenWidth));
        }
        LogUtil.internal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureDetector : MotionEvent : " + motionEvent + " mGestureState : " + this.mGestureState + " mSwipeSuccess : " + this.mSwipeSuccess + " mSwipeSide : " + this.mSwipeSide + " mRotation : " + this.mRotation + " mScreenHeight : " + this.mScreenHeight + " mScreenWidth : " + this.mScreenWidth + " mSwitchAppState : " + this.mSwitchAppState + " mInterceptGesture : " + this.mInterceptGesture);
    }

    public void onSwipeSuccess() {
        this.mSwipeSuccess = true;
    }

    public void onGestureFailed() {
        this.mHandler.obtainMessage(0).sendToTarget();
    }

    public int getGestureState() {
        return this.mGestureState;
    }

    public void onConfigChanged() {
        this.mHandler.obtainMessage(1).sendToTarget();
    }

    private int detectGestureState(int i, int i2, int i3) {
        if (i2 < this.mScreenHeight * 0.4f) {
            cancelSwitchApp();
            return 4;
        }
        if (i3 == 0) {
            if (i >= 0 && i <= ColorSideGestureConfiguration.getCancelDistance()) {
                cancelSwitchApp();
                return 1;
            }
            if (i > ColorSideGestureConfiguration.getCancelDistance() && i <= ColorSideGestureConfiguration.getBackDistance()) {
                cancelSwitchApp();
                return 2;
            }
            if (i > ColorSideGestureConfiguration.getBackDistance() && i <= this.mScreenWidth) {
                if (SwipeSideGestureSwitchAppObserver.getInstance().getSwipeSideGestureSwitchApp() == 0) {
                    return 2;
                }
                if (!this.mHandler.hasCallbacks(this.mSwitchAppRunnable) && !this.mSwitchAppState) {
                    this.mHandler.postDelayed(this.mSwitchAppRunnable, 500L);
                }
                return this.mSwitchAppState ? 3 : 2;
            }
        } else if (i3 == 1) {
            int i4 = this.mScreenWidth;
            if (i < i4 && i >= i4 - ColorSideGestureConfiguration.getCancelDistance()) {
                cancelSwitchApp();
                return 1;
            }
            if (i < this.mScreenWidth - ColorSideGestureConfiguration.getCancelDistance() && i >= this.mScreenWidth - ColorSideGestureConfiguration.getBackDistance()) {
                cancelSwitchApp();
                return 2;
            }
            if (i < this.mScreenWidth - ColorSideGestureConfiguration.getBackDistance() && i >= 0) {
                if (SwipeSideGestureSwitchAppObserver.getInstance().getSwipeSideGestureSwitchApp() == 0) {
                    return 2;
                }
                if (!this.mHandler.hasCallbacks(this.mSwitchAppRunnable) && !this.mSwitchAppState) {
                    this.mHandler.postDelayed(this.mSwitchAppRunnable, 500L);
                }
                return this.mSwitchAppState ? 3 : 2;
            }
        }
        return 1;
    }

    private void cancelSwitchApp() {
        if (this.mHandler.hasCallbacks(this.mSwitchAppRunnable)) {
            this.mHandler.removeCallbacks(this.mSwitchAppRunnable);
        }
        this.mSwitchAppState = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetGestureState() {
        if (this.mHandler.hasCallbacks(this.mSwitchAppRunnable)) {
            this.mHandler.removeCallbacks(this.mSwitchAppRunnable);
        }
        this.mGestureState = -1;
        this.mSwipeSuccess = false;
        this.mSwipeSide = -1;
        this.mSwitchAppState = false;
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureDetector : resetGestureState");
    }
}
