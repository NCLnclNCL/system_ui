package com.coloros.systemui.keyguard.frontcamera.animator;

import android.animation.ArgbEvaluator;
import android.animation.FloatEvaluator;
import android.animation.IntEvaluator;
import android.animation.TimeInterpolator;
import android.animation.TypeEvaluator;
import android.view.animation.LinearInterpolator;

/* JADX INFO: loaded from: classes2.dex */
public class AsyncValueAnimator {
    private long mDuration;
    private TypeEvaluator mEvaluator;
    private TimeInterpolator mInterpolator = new LinearInterpolator();
    private long mStartDelay;
    private Number[] mValues;

    private AsyncValueAnimator() {
    }

    public static AsyncValueAnimator ofFloat(Number number, Number number2) {
        AsyncValueAnimator asyncValueAnimator = new AsyncValueAnimator();
        asyncValueAnimator.setValues(number, number2);
        asyncValueAnimator.setEvaluator(new FloatEvaluator());
        return asyncValueAnimator;
    }

    public static AsyncValueAnimator ofInt(Number number, Number number2) {
        AsyncValueAnimator asyncValueAnimator = new AsyncValueAnimator();
        asyncValueAnimator.setValues(number, number2);
        asyncValueAnimator.setEvaluator(new IntEvaluator());
        return asyncValueAnimator;
    }

    public static AsyncValueAnimator ofArgb(Number number, Number number2) {
        AsyncValueAnimator asyncValueAnimator = new AsyncValueAnimator();
        asyncValueAnimator.setValues(number, number2);
        asyncValueAnimator.setEvaluator(new ArgbEvaluator());
        return asyncValueAnimator;
    }

    public AsyncValueAnimator setEvaluator(TypeEvaluator typeEvaluator) {
        this.mEvaluator = typeEvaluator;
        return this;
    }

    public TypeEvaluator getEvaluator() {
        return this.mEvaluator;
    }

    public AsyncValueAnimator setInterpolator(TimeInterpolator timeInterpolator) {
        this.mInterpolator = timeInterpolator;
        return this;
    }

    public TimeInterpolator getInterpolator() {
        return this.mInterpolator;
    }

    public AsyncValueAnimator setDuration(long j) {
        this.mDuration = j;
        return this;
    }

    public long getDuration() {
        return Math.max(0L, this.mDuration);
    }

    public AsyncValueAnimator setStartDelay(long j) {
        this.mStartDelay = j;
        return this;
    }

    public long getStartDelay() {
        return Math.max(0L, this.mStartDelay);
    }

    public void setValues(Number... numberArr) {
        if (numberArr == null || numberArr.length == 0) {
            return;
        }
        Number[] numberArr2 = this.mValues;
        if (numberArr2 == null || numberArr2.length == 0) {
            this.mValues = new Number[numberArr.length];
            for (int i = 0; i < numberArr.length; i++) {
                this.mValues[i] = numberArr[i];
            }
        }
    }

    public Number getFractionValues(float f) {
        Number[] numberArr = this.mValues;
        if (numberArr == null || numberArr.length == 0 || this.mEvaluator == null) {
            return 0;
        }
        float interpolation = this.mInterpolator.getInterpolation(f);
        TypeEvaluator typeEvaluator = this.mEvaluator;
        Number[] numberArr2 = this.mValues;
        return (Number) typeEvaluator.evaluate(interpolation, numberArr2[0], numberArr2[1]);
    }
}
