package com.coloros.systemui.notification.envelope.view;

import android.content.Context;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeHeadUpView extends LinearLayout {
    private static final long CLICK_TIMEOUT_MS = 500;
    private static final float LANDSCAPE_DISTANCE_THRESHOLD = 15.0f;
    private static final float PORTRAIT_DISTANCE_THRESHOLD = 30.0f;
    private static final int SWIPE_FAILED = 2;
    private static final int SWIPE_HOVER = -1;
    private static final int SWIPE_NONE = -1;
    private static final int SWIPE_RIGHT = 1;
    private static final int SWIPE_RUNNING = 1;
    private static final int SWIPE_SUCCESS = 0;
    private static final long SWIPE_TIMEOUT_MS = 400;
    private static final int SWIPE_UP = 0;
    private CallBack mCallBack;
    private float mDistanceThreshold;
    private SparseArray<EventInfo> mDownEventList;
    private long mDownTime;
    private boolean mIsSwipeGesture;
    private int mSwipeDirection;
    private int mSwipeStatus;
    private int mTouchDownX;
    private int mTouchDownY;
    private WindowManager.LayoutParams mWindowParams;

    public interface CallBack {
        void onClick();

        void onSwipeRight();

        void onSwipeUp();
    }

    public EnvelopeHeadUpView(Context context) {
        super(context);
        this.mDownEventList = new SparseArray<>();
        this.mSwipeStatus = -1;
        this.mSwipeDirection = -1;
        this.mIsSwipeGesture = false;
    }

    public EnvelopeHeadUpView(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mDownEventList = new SparseArray<>();
        this.mSwipeStatus = -1;
        this.mSwipeDirection = -1;
        this.mIsSwipeGesture = false;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0075  */
    /* JADX WARN: Code duplicated, block: B:42:0x0082  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        CallBack callBack;
        int i;
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mIsSwipeGesture = false;
            this.mTouchDownX = (int) motionEvent.getRawX();
            this.mTouchDownY = (int) motionEvent.getRawY();
            this.mDownTime = SystemClock.uptimeMillis();
            this.mDownEventList.clear();
            this.mSwipeStatus = 1;
            captureDown(motionEvent, 0);
        } else if (actionMasked == 1) {
            if ((SystemClock.uptimeMillis() - this.mDownTime < 500) && !this.mIsSwipeGesture && this.mSwipeStatus != 0) {
                this.mCallBack.onClick();
            }
            this.mDownEventList.clear();
            this.mSwipeStatus = -1;
        } else if (actionMasked == 2) {
            int rawX = (int) motionEvent.getRawX();
            int rawY = (int) motionEvent.getRawY();
            boolean z = ((float) Math.abs(rawX - this.mTouchDownX)) > this.mDistanceThreshold;
            boolean z2 = ((float) Math.abs(rawY - this.mTouchDownY)) > this.mDistanceThreshold;
            if (z || z2) {
                this.mIsSwipeGesture = true;
            }
            int i2 = this.mSwipeStatus;
            if (i2 == 2 || i2 == 0) {
                return true;
            }
            this.mSwipeStatus = detectSwipeStatus(motionEvent);
            if (this.mSwipeStatus == 0 && (callBack = this.mCallBack) != null && this.mSwipeDirection == 0) {
                callBack.onSwipeUp();
            }
        } else if (actionMasked == 3) {
            if (SystemClock.uptimeMillis() - this.mDownTime < 500) {
                this.mCallBack.onClick();
            }
            this.mDownEventList.clear();
            this.mSwipeStatus = -1;
        } else {
            if (actionMasked != 5 || (i = this.mSwipeStatus) == 2 || i == 0) {
                return true;
            }
            captureDown(motionEvent, motionEvent.getActionIndex());
        }
        return true;
    }

    private int detectSwipeStatus(MotionEvent motionEvent) {
        int pointerCount = motionEvent.getPointerCount();
        int iDetect = 1;
        for (int i = 0; i < pointerCount; i++) {
            int pointerId = motionEvent.getPointerId(i);
            int iFindPointerIndex = motionEvent.findPointerIndex(pointerId);
            if (iFindPointerIndex == -1) {
                return 2;
            }
            iDetect = detect(pointerId, new EventInfo(motionEvent.getX(iFindPointerIndex), motionEvent.getY(iFindPointerIndex), motionEvent.getEventTime()));
        }
        return iDetect;
    }

    private int detect(int i, EventInfo eventInfo) {
        float f = this.mDownEventList.get(i).mX;
        float f2 = this.mDownEventList.get(i).mY;
        long j = eventInfo.mTime - this.mDownEventList.get(i).mTime;
        this.mDistanceThreshold = getContext().getResources().getConfiguration().orientation == 1 ? PORTRAIT_DISTANCE_THRESHOLD : LANDSCAPE_DISTANCE_THRESHOLD;
        if (f2 - eventInfo.mY <= this.mDistanceThreshold || j >= 400) {
            return j > 400 ? 2 : 1;
        }
        this.mSwipeDirection = 0;
        return 0;
    }

    private void captureDown(MotionEvent motionEvent, int i) {
        this.mDownEventList.put(motionEvent.getPointerId(i), new EventInfo(motionEvent.getX(i), motionEvent.getY(i), motionEvent.getEventTime()));
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        setVisibility(8);
        super.onConfigurationChanged(configuration);
    }

    public void setCallBack(CallBack callBack) {
        this.mCallBack = callBack;
    }

    class EventInfo {
        long mTime;
        float mX;
        float mY;

        EventInfo(float f, float f2, long j) {
            this.mX = f;
            this.mY = f2;
            this.mTime = j;
        }
    }
}
