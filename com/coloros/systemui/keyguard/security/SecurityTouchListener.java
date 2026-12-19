package com.coloros.systemui.keyguard.security;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;
import androidx.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public class SecurityTouchListener implements View.OnTouchListener {
    private static final int MESSAGE_REPEAT = 1;
    private static final int REPEAT_INTERVAL = 50;
    private static final int REPEAT_START_DELAY = 400;
    private Handler mHandler;
    private boolean mIsTouchDown;
    private OnRepeatListener mOnRepeatListener;

    public interface OnRepeatListener {
        default boolean consumeTouchEvent() {
            return false;
        }

        default boolean needRepeat() {
            return true;
        }

        void onRepeated();

        default void onTouchDown() {
        }
    }

    public SecurityTouchListener(@Nullable OnRepeatListener onRepeatListener) {
        if (onRepeatListener == null) {
            return;
        }
        this.mHandler = new Handler(new Handler.Callback() { // from class: com.coloros.systemui.keyguard.security.-$$Lambda$SecurityTouchListener$XuXoYBDnPHVyvUaXqSGfb9UFkPU
            @Override // android.os.Handler.Callback
            public final boolean handleMessage(Message message) {
                return this.f$0.lambda$new$0$SecurityTouchListener(message);
            }
        });
        this.mOnRepeatListener = onRepeatListener;
    }

    public /* synthetic */ boolean lambda$new$0$SecurityTouchListener(Message message) {
        OnRepeatListener onRepeatListener;
        if (message.what != 1 || (onRepeatListener = this.mOnRepeatListener) == null || !onRepeatListener.needRepeat() || !this.mIsTouchDown) {
            return false;
        }
        this.mOnRepeatListener.onRepeated();
        sendRepeatMessage(50L);
        return true;
    }

    @Override // android.view.View.OnTouchListener
    @SuppressLint({"ClickableViewAccessibility"})
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mIsTouchDown = true;
            view.animate().cancel();
            view.animate().alpha(0.3f).setInterpolator(new LinearInterpolator()).setDuration(66L);
            OnRepeatListener onRepeatListener = this.mOnRepeatListener;
            if (onRepeatListener != null) {
                onRepeatListener.onTouchDown();
                if (this.mOnRepeatListener.needRepeat()) {
                    this.mOnRepeatListener.onRepeated();
                }
            }
            sendRepeatMessage(400L);
        } else if (action == 1 || action == 3) {
            view.animate().cancel();
            view.animate().alpha(1.0f).setInterpolator(new LinearInterpolator()).setDuration(150L);
            this.mIsTouchDown = false;
        }
        OnRepeatListener onRepeatListener2 = this.mOnRepeatListener;
        return onRepeatListener2 != null && onRepeatListener2.consumeTouchEvent();
    }

    private void sendRepeatMessage(long j) {
        Handler handler;
        if (!this.mIsTouchDown || (handler = this.mHandler) == null) {
            return;
        }
        handler.sendEmptyMessageDelayed(1, j);
    }

    public void removeCallbacksAndMessages() {
        Handler handler = this.mHandler;
        if (handler == null || !handler.hasMessagesOrCallbacks()) {
            return;
        }
        this.mHandler.removeCallbacksAndMessages(null);
    }
}
