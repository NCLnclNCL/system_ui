package com.coloros.systemui.gesture.sidegesture;

import android.graphics.PointF;

/* JADX INFO: loaded from: classes2.dex */
public class GesturePointContainer {
    private PointF mPoint;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private int mSide;
    private int mState;

    public GesturePointContainer(PointF pointF, int i, int i2, int i3, int i4, int i5) {
        this.mPoint = pointF;
        this.mState = i;
        this.mSide = i2;
        this.mRotation = i3;
        this.mScreenHeight = i4;
        this.mScreenWidth = i5;
    }

    public PointF getPoint() {
        return this.mPoint;
    }

    public int getState() {
        return this.mState;
    }

    public int getSide() {
        return this.mSide;
    }

    public int getRotation() {
        return this.mRotation;
    }

    public int getScreenHeight() {
        return this.mScreenHeight;
    }

    public int getScreenWidth() {
        return this.mScreenWidth;
    }
}
