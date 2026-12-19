package com.coloros.systemui.keyguard.frontcamera.animator;

import android.os.SystemClock;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AsyncValueAnimatorManager {
    private List<AsyncValueAnimator> mAnimatorList = new ArrayList();
    private long mCurrentTime;
    private long mEndTime;
    private long mStartTime;
    private long mTotalTime;

    public void playTogether(AsyncValueAnimator[] asyncValueAnimatorArr) {
        if (asyncValueAnimatorArr == null || asyncValueAnimatorArr.length == 0) {
            return;
        }
        this.mAnimatorList.clear();
        for (AsyncValueAnimator asyncValueAnimator : asyncValueAnimatorArr) {
            if (asyncValueAnimator != null) {
                this.mAnimatorList.add(asyncValueAnimator);
            }
        }
        calculateTotalTime();
        start();
    }

    private void calculateTotalTime() {
        long jMax = 0;
        for (int i = 0; i < this.mAnimatorList.size(); i++) {
            AsyncValueAnimator asyncValueAnimator = this.mAnimatorList.get(i);
            jMax = Math.max(jMax, asyncValueAnimator.getDuration() + asyncValueAnimator.getStartDelay());
        }
        this.mTotalTime = jMax;
    }

    public boolean containsAnimator(AsyncValueAnimator asyncValueAnimator) {
        return this.mAnimatorList.contains(asyncValueAnimator);
    }

    public void updateCurrentTime() {
        this.mCurrentTime = SystemClock.elapsedRealtime();
    }

    public boolean isInAnimationTime() {
        return this.mCurrentTime <= this.mEndTime;
    }

    public long getCurrentTime() {
        return this.mCurrentTime;
    }

    public long getCurrentPlayTime() {
        return this.mCurrentTime - this.mStartTime;
    }

    public float getTimeFraction(AsyncValueAnimator asyncValueAnimator) {
        if (!containsAnimator(asyncValueAnimator)) {
            return 0.0f;
        }
        long startDelay = asyncValueAnimator.getStartDelay();
        long duration = asyncValueAnimator.getDuration();
        if (duration <= 0) {
            return 0.0f;
        }
        long j = this.mCurrentTime;
        long j2 = this.mStartTime;
        if (j - j2 < startDelay) {
            return 0.0f;
        }
        if ((j - j2) - startDelay <= duration) {
            return ((j - j2) - startDelay) / duration;
        }
        return 1.0f;
    }

    public void start() {
        List<AsyncValueAnimator> list = this.mAnimatorList;
        if (list == null || list.size() == 0) {
            return;
        }
        this.mStartTime = SystemClock.elapsedRealtime();
        this.mEndTime = this.mStartTime + this.mTotalTime;
    }
}
