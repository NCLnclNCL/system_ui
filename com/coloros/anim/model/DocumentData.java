package com.coloros.anim.model;

import androidx.annotation.ColorInt;

/* JADX INFO: loaded from: classes2.dex */
public class DocumentData {
    public final double baselineShift;

    /* JADX INFO: renamed from: color, reason: collision with root package name */
    @ColorInt
    public final int f22color;
    public final String fontName;
    public final Justification justification;
    public final double lineHeight;
    public final double size;

    @ColorInt
    public final int strokeColor;
    public final boolean strokeOverFill;
    public final double strokeWidth;
    public final String text;
    public final int tracking;

    public enum Justification {
        LEFT_ALIGN,
        RIGHT_ALIGN,
        CENTER
    }

    public DocumentData(String str, String str2, double d, Justification justification, int i, double d2, double d3, @ColorInt int i2, @ColorInt int i3, double d4, boolean z) {
        this.text = str;
        this.fontName = str2;
        this.size = d;
        this.justification = justification;
        this.tracking = i;
        this.lineHeight = d2;
        this.baselineShift = d3;
        this.f22color = i2;
        this.strokeColor = i3;
        this.strokeWidth = d4;
        this.strokeOverFill = z;
    }

    public int hashCode() {
        int iHashCode = (((((int) (((double) (((this.text.hashCode() * 31) + this.fontName.hashCode()) * 31)) + this.size)) * 31) + this.justification.ordinal()) * 31) + this.tracking;
        long jDoubleToLongBits = Double.doubleToLongBits(this.lineHeight);
        return (((iHashCode * 31) + ((int) (jDoubleToLongBits ^ (jDoubleToLongBits >>> 32)))) * 31) + this.f22color;
    }
}
