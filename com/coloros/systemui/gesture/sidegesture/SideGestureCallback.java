package com.coloros.systemui.gesture.sidegesture;

/* JADX INFO: loaded from: classes2.dex */
public interface SideGestureCallback {
    void onDownEvent(int i);

    void onGestureFinished(GesturePointContainer gesturePointContainer);

    void onPerformHapticFeedback();

    void onTransitionView(GesturePointContainer gesturePointContainer);

    void onUpEvent(int i);
}
