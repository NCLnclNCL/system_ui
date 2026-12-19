package com.coloros.systemui.navbar.settings;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.color.widget.ColorViewPager;

/* JADX INFO: loaded from: classes2.dex */
public class CarouselViewPager extends ColorViewPager {
    private static final float RATIO_1 = 100.0f;
    private static final float RATIO_2 = 5.0f;
    public static final String TAG = "CarouselViewPager";
    private static final int UNLOCK_EVENT_DELAY = 300;
    private boolean mCanListViewScroll;
    private Handler mHandler;
    private boolean mIsCarouselPlayed;
    private boolean mIsEventLock;
    private float mLastMotionX;
    private float mLastMotionY;
    private int mMaxPageHeight;
    private ViewGroup mParent;
    private OnViewChangedListener mViewChangedListener;

    interface OnViewChangedListener {
        void onViewMoved();
    }

    public CarouselViewPager(Context context) {
        super(context);
        this.mIsCarouselPlayed = true;
        this.mIsEventLock = false;
        this.mCanListViewScroll = true;
        init(context);
    }

    public CarouselViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsCarouselPlayed = true;
        this.mIsEventLock = false;
        this.mCanListViewScroll = true;
        init(context);
    }

    private void init(Context context) {
        this.mHandler = new Handler(Looper.getMainLooper());
    }

    public void setNestedParent(ViewGroup viewGroup) {
        this.mParent = viewGroup;
    }

    public void setViewChangedListener(OnViewChangedListener onViewChangedListener) {
        this.mViewChangedListener = onViewChangedListener;
    }

    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int childCount = getChildCount();
        for (int i3 = 0; i3 < childCount; i3++) {
            View childAt = getChildAt(i3);
            childAt.measure(i, View.MeasureSpec.makeMeasureSpec(0, 0));
            if (childAt.getMeasuredHeight() > this.mMaxPageHeight) {
                this.mMaxPageHeight = childAt.getMeasuredHeight();
            }
        }
        if (this.mMaxPageHeight > 0) {
            setMeasuredDimension(getMeasuredWidth(), this.mMaxPageHeight);
        }
    }

    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        OnViewChangedListener onViewChangedListener;
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mLastMotionX = motionEvent.getX() * 100.0f;
            this.mLastMotionY = motionEvent.getY() * 100.0f;
            if (this.mCanListViewScroll) {
                ViewGroup viewGroup = this.mParent;
                if (viewGroup != null) {
                    viewGroup.requestDisallowInterceptTouchEvent(false);
                }
            } else {
                ViewGroup viewGroup2 = this.mParent;
                if (viewGroup2 != null) {
                    viewGroup2.requestDisallowInterceptTouchEvent(true);
                }
            }
        } else if (action == 2) {
            float x = motionEvent.getX() * 100.0f;
            float y = motionEvent.getY() * 100.0f;
            if (!this.mIsEventLock) {
                this.mCanListViewScroll = Math.abs(y - this.mLastMotionY) > Math.abs(x - this.mLastMotionX) * RATIO_2;
                this.mIsEventLock = true;
            }
            if (this.mCanListViewScroll) {
                return false;
            }
            if (this.mIsCarouselPlayed && (onViewChangedListener = this.mViewChangedListener) != null) {
                onViewChangedListener.onViewMoved();
                this.mIsCarouselPlayed = false;
            }
        } else {
            this.mHandler.removeCallbacksAndMessages(null);
            if (this.mCanListViewScroll) {
                unlockEvent();
            } else {
                this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$CarouselViewPager$6IlFbdSahYW-GOPHkivvV4AGADk
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.unlockEvent();
                    }
                }, 300L);
            }
            this.mCanListViewScroll = true;
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unlockEvent() {
        this.mIsEventLock = false;
    }
}
