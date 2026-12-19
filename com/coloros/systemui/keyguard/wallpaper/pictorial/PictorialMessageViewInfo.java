package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.graphics.drawable.Drawable;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialMessageViewInfo {
    private Drawable mEntryDrawable;
    private int mEntryDrawableRes;
    private boolean mEntryShow;
    private boolean mFirstAnimationShow;
    private boolean mMessageViewShow;
    private boolean mPromptAnimationShow;
    private boolean mRedDotShow;
    private int mRedPointMarginLeft;
    private int mRedPointMarginTop;
    private int mRedPointR;

    public PictorialMessageViewInfo() {
    }

    public PictorialMessageViewInfo(PictorialMessageViewInfo pictorialMessageViewInfo) {
        setMessageViewShow(pictorialMessageViewInfo.isMessageViewShow());
        setEntryShow(pictorialMessageViewInfo.isEntryShow());
        setRedDotShow(pictorialMessageViewInfo.isRedDotShow());
        setPromptAnimationShow(pictorialMessageViewInfo.isPromptAnimationShow());
        setFirstAnimationShow(pictorialMessageViewInfo.isFirstAnimationShow());
        setEntryDrawable(pictorialMessageViewInfo.getEntryDrawable());
        setRedPointMarginLeft(pictorialMessageViewInfo.getRedPointMarginLeft());
        setRedPointMarginTop(pictorialMessageViewInfo.getRedPointMarginTop());
        setRedPointR(pictorialMessageViewInfo.getRedPointR());
        setEntryDrawableRes(pictorialMessageViewInfo.getEntryDrawableRes());
    }

    public boolean isMessageViewShow() {
        return this.mMessageViewShow;
    }

    public void setMessageViewShow(boolean z) {
        this.mMessageViewShow = z;
    }

    public boolean isEntryShow() {
        return this.mEntryShow;
    }

    public void setEntryShow(boolean z) {
        this.mEntryShow = z;
    }

    public boolean isFirstAnimationShow() {
        return this.mFirstAnimationShow;
    }

    public void setFirstAnimationShow(boolean z) {
        this.mFirstAnimationShow = z;
    }

    public boolean isPromptAnimationShow() {
        return this.mPromptAnimationShow;
    }

    public void setPromptAnimationShow(boolean z) {
        this.mPromptAnimationShow = z;
    }

    public int getRedPointMarginLeft() {
        return this.mRedPointMarginLeft;
    }

    public void setRedPointMarginLeft(int i) {
        this.mRedPointMarginLeft = i;
    }

    public int getRedPointMarginTop() {
        return this.mRedPointMarginTop;
    }

    public void setRedPointMarginTop(int i) {
        this.mRedPointMarginTop = i;
    }

    public boolean isRedDotShow() {
        return this.mRedDotShow;
    }

    public void setRedDotShow(boolean z) {
        this.mRedDotShow = z;
    }

    public Drawable getEntryDrawable() {
        return this.mEntryDrawable;
    }

    public void setEntryDrawable(Drawable drawable) {
        this.mEntryDrawable = drawable;
    }

    public int getEntryDrawableRes() {
        return this.mEntryDrawableRes;
    }

    public void setEntryDrawableRes(int i) {
        this.mEntryDrawableRes = i;
    }

    public int getRedPointR() {
        return this.mRedPointR;
    }

    public void setRedPointR(int i) {
        this.mRedPointR = i;
    }

    public String toString() {
        return "PictorialMessageViewInfo { mMessageViewShow=" + this.mMessageViewShow + ", mRedDotShow=" + this.mRedDotShow + ", mEntryShow=" + this.mEntryShow + ", mFirstAnimationShow=" + this.mFirstAnimationShow + ", mPromptAnimationShow=" + this.mPromptAnimationShow + ", mEntryDrawable=" + this.mEntryDrawable + ", mEntryDrawableRes=" + this.mEntryDrawableRes + ", mRedPointMarginLeft=" + this.mRedPointMarginLeft + ", mRedPointMarginTop=" + this.mRedPointMarginTop + '}';
    }

    public static class SkipStrategy implements ExclusionStrategy {
        @Override // com.google.gson.ExclusionStrategy
        public boolean shouldSkipClass(Class<?> cls) {
            return false;
        }

        @Override // com.google.gson.ExclusionStrategy
        public boolean shouldSkipField(FieldAttributes fieldAttributes) {
            return fieldAttributes.getName().equals("mEntryDrawable");
        }
    }
}
