package com.android.systemui.assist.ui;

import androidx.annotation.ColorInt;

/* JADX INFO: loaded from: classes2.dex */
public final class EdgeLight {

    @ColorInt
    private int mColor;
    private float mLength;
    private float mOffset;

    public static EdgeLight[] copy(EdgeLight[] edgeLightArr) {
        EdgeLight[] edgeLightArr2 = new EdgeLight[edgeLightArr.length];
        for (int i = 0; i < edgeLightArr.length; i++) {
            edgeLightArr2[i] = new EdgeLight(edgeLightArr[i]);
        }
        return edgeLightArr2;
    }

    public EdgeLight(@ColorInt int i, float f, float f2) {
        this.mColor = i;
        this.mOffset = f;
        this.mLength = f2;
    }

    public EdgeLight(EdgeLight edgeLight) {
        this.mColor = edgeLight.getColor();
        this.mOffset = edgeLight.getOffset();
        this.mLength = edgeLight.getLength();
    }

    @ColorInt
    public int getColor() {
        return this.mColor;
    }

    public void setColor(@ColorInt int i) {
        this.mColor = i;
    }

    public float getLength() {
        return this.mLength;
    }

    public void setLength(float f) {
        this.mLength = f;
    }

    public float getOffset() {
        return this.mOffset;
    }

    public void setOffset(float f) {
        this.mOffset = f;
    }

    public float getCenter() {
        return this.mOffset + (this.mLength / 2.0f);
    }
}
