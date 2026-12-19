package com.coloros.systemui.gesture;

import android.content.Context;
import android.os.Handler;
import android.view.MotionEvent;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SystemGesturesPointerEventUtils {
    private static final int FIRST_MOVE_EVENT_GAP_TIME = 200;
    private static final int MAX_TRACKED_POINTERS = 32;
    private static final float MIN_ANGLE_SCALE = 1.2f;
    private static final float MIN_ANGLE_SCALE_FOR_SIDE_DOWN = 2.5f;
    private static final float MIN_ANGLE_SCALE_FOR_SIDE_UP = 1.0f;
    private static final long MIN_ANGLE_TIME = 80;
    private static final int SWIPE_FROM_BOTTOM = 2;
    private static final int SWIPE_FROM_FAIL = 6;
    private static final int SWIPE_FROM_LEFT = 4;
    private static final int SWIPE_FROM_RIGHT = 3;
    private static final int SWIPE_FROM_TOP = 1;
    private static final int SWIPE_MIN_DISTANCE = 4;
    private static final int SWIPE_NONE = 0;
    private static final long SWIPE_TIMEOUT_MS = 400;
    private static final int SWIPE_TIME_OUT = 5;
    private static final int SWIPE_TOUCH_EVENT_GAP_TIME = 50;
    private static final String TAG = "SystemGestures";
    private static final int UNTRACKED_POINTER = -1;
    private int mBottomSwipeStartThreshold;
    private final Callbacks mCallbacks;
    private int mDownPointers;
    private long mDownTime;
    private float mDownX;
    private float mDownY;
    private boolean mIsVerticalScreen;
    private float mScreenHeight;
    private float mScreenWidth;
    private int mSideSwipeStartThreshold;
    private boolean mSwipeFireable;
    private final int mTopSwipeStartThreshold;
    private final int[] mDownPointerId = new int[32];
    private Handler mHandler = new Handler();
    private Runnable mRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.1
        @Override // java.lang.Runnable
        public void run() {
            if (SystemGesturesPointerEventUtils.this.mSwipeFireable) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, SystemGesturesPointerEventUtils.TAG, "SIWPE_TOUCH_EVENT_GAP_TIME  TIME OUT");
                SystemGesturesPointerEventUtils.this.notifySwipeFail();
            }
        }
    };

    public interface Callbacks {
        void onDown();

        void onSwipeFail();

        void onSwipeFromBottom();

        void onSwipeFromLeft(MotionEvent motionEvent);

        void onSwipeFromRight(MotionEvent motionEvent);

        void onSwipeFromTop();

        void onSwipePointerFail();

        void onSwipeTimeOut();

        void onUpOrCancel();
    }

    public SystemGesturesPointerEventUtils(Context context, Callbacks callbacks) {
        this.mCallbacks = (Callbacks) checkNull("callbacks", callbacks);
        this.mTopSwipeStartThreshold = ((Context) checkNull("context", context)).getResources().getInteger(R.integer.color_config_top_gesture_area_height);
    }

    private static <T> T checkNull(String str, T t) {
        if (t != null) {
            return t;
        }
        throw new IllegalArgumentException(str + " must not be null");
    }

    public void addPointerEvent(MotionEvent motionEvent) {
        if (motionEvent.getPointerCount() > 1 && this.mSwipeFireable) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "addPointerEvent onSwipePointFail getPointerCount = " + motionEvent.getPointerCount());
            this.mSwipeFireable = false;
            this.mCallbacks.onSwipePointerFail();
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mSwipeFireable = true;
            this.mDownPointers = 0;
            captureDown(motionEvent);
            this.mCallbacks.onDown();
            if (this.mHandler.hasCallbacks(this.mRunnable)) {
                this.mHandler.removeCallbacks(this.mRunnable);
            }
            this.mHandler.postDelayed(this.mRunnable, 200L);
            return;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                if (this.mSwipeFireable) {
                    if (this.mHandler.hasCallbacks(this.mRunnable)) {
                        this.mHandler.removeCallbacks(this.mRunnable);
                    }
                    this.mHandler.postDelayed(this.mRunnable, 50L);
                    int iDetectSwipe = detectSwipe(motionEvent);
                    this.mSwipeFireable = iDetectSwipe == 0;
                    if (iDetectSwipe == 1) {
                        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Firing onSwipeFromTop");
                        this.mCallbacks.onSwipeFromTop();
                        return;
                    }
                    if (iDetectSwipe == 2) {
                        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Firing onSwipeFromBottom");
                        this.mCallbacks.onSwipeFromBottom();
                        return;
                    }
                    if (iDetectSwipe == 3) {
                        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Firing onSwipeFromRight");
                        this.mCallbacks.onSwipeFromRight(motionEvent);
                        return;
                    }
                    if (iDetectSwipe == 4) {
                        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Firing onSwipeFromLeft");
                        this.mCallbacks.onSwipeFromLeft(motionEvent);
                        return;
                    } else if (iDetectSwipe == 5) {
                        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Swipe Action Time out");
                        this.mCallbacks.onSwipeTimeOut();
                        return;
                    } else {
                        if (iDetectSwipe == 6) {
                            LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "Swipe Action fail");
                            this.mCallbacks.onSwipeFail();
                            return;
                        }
                        return;
                    }
                }
                if (this.mHandler.hasCallbacks(this.mRunnable)) {
                    this.mHandler.removeCallbacks(this.mRunnable);
                    return;
                }
                return;
            }
            if (actionMasked != 3) {
                if (actionMasked == 5) {
                    captureDown(motionEvent);
                    return;
                }
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Ignoring " + motionEvent);
                return;
            }
        }
        this.mSwipeFireable = false;
        this.mCallbacks.onUpOrCancel();
        if (this.mHandler.hasCallbacks(this.mRunnable)) {
            this.mHandler.removeCallbacks(this.mRunnable);
        }
    }

    private void captureDown(MotionEvent motionEvent) {
        this.mDownX = motionEvent.getX();
        this.mDownY = motionEvent.getY();
        this.mDownTime = motionEvent.getDownTime();
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "down x=" + this.mDownX + " y=" + this.mDownY);
    }

    private int detectSwipe(MotionEvent motionEvent) {
        int iDetectSwipe = detectSwipe(motionEvent.getEventTime(), motionEvent.getX(), motionEvent.getY());
        if (iDetectSwipe != 0) {
            return iDetectSwipe;
        }
        return 0;
    }

    private int detectSwipe(long j, float f, float f2) {
        float f3 = this.mDownX;
        float f4 = this.mDownY;
        long j2 = j - this.mDownTime;
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "moved (" + f3 + "->" + f + NavigationBarInflaterView.BUTTON_SEPARATOR + f4 + "->" + f2 + ") in " + j2);
        int i = this.mTopSwipeStartThreshold;
        if (f4 <= i && f2 > i + f4 && j2 < 400 && Math.abs(f4 - f2) > Math.abs(f3 - f)) {
            return 1;
        }
        float f5 = this.mScreenHeight;
        int i2 = this.mBottomSwipeStartThreshold;
        if (f4 < f5 - i2) {
            float f6 = this.mScreenWidth;
            int i3 = this.mSideSwipeStartThreshold;
            if (f3 > f6 - i3) {
                if (checkSwipeFailed(f3, f4, f, f2, j2, false)) {
                    return 6;
                }
                if (f3 - f > this.mSideSwipeStartThreshold && j2 < 400) {
                    return 3;
                }
            } else if (f3 < i3) {
                if (checkSwipeFailed(f3, f4, f, f2, j2, false)) {
                    return 6;
                }
                if (f - f3 > this.mSideSwipeStartThreshold && j2 < 400) {
                    return 4;
                }
            }
        } else {
            if (f2 < f4 - i2 && j2 < 400) {
                return 2;
            }
            if (checkSwipeFailed(f3, f4, f, f2, j2, true)) {
                return 6;
            }
        }
        return j2 >= 400 ? 5 : 0;
    }

    private boolean checkSwipeFailed(float f, float f2, float f3, float f4, long j, boolean z) {
        if (z) {
            float f5 = f2 - f4;
            return Math.abs(f5) * MIN_ANGLE_SCALE < Math.abs(f - f3) && j > MIN_ANGLE_TIME && Math.abs(f5) > 0.0f;
        }
        if (f2 > f4) {
            float f6 = f - f3;
            if (Math.abs(f6) * 1.0f < Math.abs(f2 - f4) && Math.abs(f6) > 0.0f) {
                return true;
            }
        }
        if (f2 > f4) {
            return false;
        }
        float f7 = f - f3;
        return Math.abs(f7) * MIN_ANGLE_SCALE_FOR_SIDE_DOWN < Math.abs(f4 - f2) && Math.abs(f7) > 0.0f;
    }

    public void setScreenSize(int i, int i2) {
        this.mScreenWidth = i;
        this.mScreenHeight = i2;
        if (this.mScreenHeight > this.mScreenWidth) {
            this.mIsVerticalScreen = true;
        } else {
            this.mIsVerticalScreen = false;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setScreenSize  mScreenWidth " + Integer.toString(i) + " mScreenHeight " + Integer.toString(i2));
    }

    public void notifySwipeFail() {
        if (this.mSwipeFireable) {
            this.mSwipeFireable = false;
            this.mCallbacks.onSwipeFail();
        }
    }

    public void setSwipeThreshold(int i, int i2) {
        this.mBottomSwipeStartThreshold = i;
        this.mSideSwipeStartThreshold = i2;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, " mBottomSwipeStartThreshold=" + this.mBottomSwipeStartThreshold + " mSideSwipeStartThreshold=" + this.mSideSwipeStartThreshold);
    }
}
