package com.coloros.systemui.keyguard.security;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFlingDetector {
    private OnKeyguardFlingListener mFlingListener;
    private GestureDetector mGestureDetector;
    private float mMinFlingSlopSquare;

    public interface OnKeyguardFlingListener {
        void onKeyguardFling(float f, float f2);
    }

    public void setOnKeyguardFlingListener(OnKeyguardFlingListener onKeyguardFlingListener) {
        this.mFlingListener = onKeyguardFlingListener;
    }

    public KeyguardFlingDetector(Context context) {
        float dimensionPixelOffset = context.getResources().getDimensionPixelOffset(R.dimen.kgd_min_fling_slop);
        this.mMinFlingSlopSquare = dimensionPixelOffset * dimensionPixelOffset;
        this.mGestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() { // from class: com.coloros.systemui.keyguard.security.KeyguardFlingDetector.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
                if (KeyguardFlingDetector.this.mFlingListener != null && KeyguardFlingDetector.this.canFling(motionEvent, motionEvent2)) {
                    KeyguardFlingDetector.this.mFlingListener.onKeyguardFling(f, f2);
                }
                return super.onFling(motionEvent, motionEvent2, f, f2);
            }
        });
    }

    public void onTouchEvent(MotionEvent motionEvent) {
        this.mGestureDetector.onTouchEvent(motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean canFling(MotionEvent motionEvent, MotionEvent motionEvent2) {
        if (motionEvent == null || motionEvent2 == null) {
            return false;
        }
        float x = motionEvent.getX() - motionEvent2.getX();
        float y = motionEvent.getY() - motionEvent2.getY();
        return (x * x) + (y * y) > this.mMinFlingSlopSquare;
    }
}
