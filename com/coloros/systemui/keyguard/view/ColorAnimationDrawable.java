package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.BlendMode;
import android.graphics.BlendModeColorFilter;
import android.graphics.ColorFilter;
import android.graphics.drawable.AnimationDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.Log;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAnimationDrawable extends AnimationDrawable {
    public static final int CACHE_SIZE = 4;
    public static final boolean FORCE_RELEASE_BITMAP_AFTER_DRAW = false;
    private static final String TAG = "ColorAnimationDrawable";
    private BlendModeColorFilter mBlendModeColorFilter;
    private ColorFilter mColorFilter;
    private ColorAnimationDrawableDecorator mDecorator;
    private OnAnimationDrawableListener mOnAnimationDrawableListener;
    private ColorStateList mTint;

    public interface ColorAnimationDrawableDecorator {
        void addDrawableFrame(Resources resources, int i, int i2);

        void onStart();

        void onStop();
    }

    public interface OnAnimationDrawableListener {
        void oAnimationDrawableStart();

        void onAnimationDrawableEnd();

        void onAnimationDrawableStop();
    }

    public ColorAnimationDrawable(Context context, @NonNull Options options) {
        if (options == null) {
            Log.e(TAG, "cannot initial by a null option");
        } else if (options.isOneshot()) {
            this.mDecorator = new OneshotDrawableDecorator(context, options, this);
        } else {
            this.mDecorator = new LoopAnimationDrawableDecorator(context, options, this);
        }
    }

    @Override // android.graphics.drawable.AnimationDrawable, android.graphics.drawable.Animatable
    public void start() {
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (colorAnimationDrawableDecorator != null) {
            colorAnimationDrawableDecorator.onStart();
        }
        OnAnimationDrawableListener onAnimationDrawableListener = this.mOnAnimationDrawableListener;
        if (onAnimationDrawableListener != null) {
            onAnimationDrawableListener.oAnimationDrawableStart();
        }
        super.start();
    }

    @Override // android.graphics.drawable.AnimationDrawable, android.graphics.drawable.Animatable
    public void stop() {
        super.stop();
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (colorAnimationDrawableDecorator != null) {
            colorAnimationDrawableDecorator.onStop();
        }
        OnAnimationDrawableListener onAnimationDrawableListener = this.mOnAnimationDrawableListener;
        if (onAnimationDrawableListener != null) {
            onAnimationDrawableListener.onAnimationDrawableStop();
        }
    }

    @Override // android.graphics.drawable.DrawableContainer, android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (colorAnimationDrawableDecorator instanceof SyncLoadingDrawableDecorator) {
            ((SyncLoadingDrawableDecorator) colorAnimationDrawableDecorator).mOptions.setAlpha(i);
        }
    }

    public void scale(float f) {
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (colorAnimationDrawableDecorator instanceof SyncLoadingDrawableDecorator) {
            ((SyncLoadingDrawableDecorator) colorAnimationDrawableDecorator).mOptions.setScaleRate(f);
        }
    }

    public static class Options {
        private static final int DUARTION_42_MS = 42;
        public static final int DURATION_16_MS = 16;
        public static final int DURATION_32_MS = 32;
        private static final int DURATION_48_MS = 48;
        private static final int DURATION_64_MS = 64;
        public static final int FRAME_RATE_HIGH = 2;
        public static final int FRAME_RATE_HIGH_X = 3;
        public static final int FRAME_RATE_LOW = 0;
        public static final int FRAME_RATE_MEDIUM = 1;
        public static final int FRAME_RATE_REALME_ANIM = 4;
        private int mAlpha;
        private int mDuration;
        private int mFrames;
        private boolean mIsReverse;
        private String mName;
        private boolean mOneshot;
        private float mScaleRate;

        private int getDurationByRate(int i) {
            if (i == 0) {
                return 64;
            }
            if (i == 1) {
                return 48;
            }
            if (i == 2) {
                return 32;
            }
            if (i != 3) {
                return i != 4 ? 32 : 42;
            }
            return 16;
        }

        public Options(String str, int i, int i2) {
            this(str, i, i2, true);
        }

        public Options(String str, int i, int i2, boolean z) {
            this(str, i, i2, z, false);
        }

        public Options(String str, int i, int i2, boolean z, boolean z2) {
            this.mScaleRate = 1.0f;
            this.mAlpha = 255;
            this.mName = str;
            this.mFrames = i;
            this.mDuration = getDurationByRate(i2);
            this.mOneshot = z;
            this.mIsReverse = z2;
        }

        public String getName() {
            return this.mName;
        }

        public int getFrames() {
            return this.mFrames;
        }

        public int getDuration() {
            return this.mDuration;
        }

        public boolean isOneshot() {
            return this.mOneshot;
        }

        public boolean isReverse() {
            return this.mIsReverse;
        }

        public float getScaleRate() {
            return this.mScaleRate;
        }

        public void setScaleRate(float f) {
            this.mScaleRate = f;
        }

        public int getAlpha() {
            return this.mAlpha;
        }

        public void setAlpha(int i) {
            this.mAlpha = i;
        }
    }

    public void notifyAnimationDrawableEnd() {
        OnAnimationDrawableListener onAnimationDrawableListener = this.mOnAnimationDrawableListener;
        if (onAnimationDrawableListener != null) {
            onAnimationDrawableListener.onAnimationDrawableEnd();
        }
    }

    public void setOnAnimationDrawableListener(OnAnimationDrawableListener onAnimationDrawableListener) {
        this.mOnAnimationDrawableListener = onAnimationDrawableListener;
    }

    public int[] getDrawableWH() {
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (!(colorAnimationDrawableDecorator instanceof SyncLoadingDrawableDecorator)) {
            return null;
        }
        SyncLoadingDrawableDecorator syncLoadingDrawableDecorator = (SyncLoadingDrawableDecorator) colorAnimationDrawableDecorator;
        return new int[]{syncLoadingDrawableDecorator.mWidth, syncLoadingDrawableDecorator.mHeight};
    }

    public Options getOptions() {
        ColorAnimationDrawableDecorator colorAnimationDrawableDecorator = this.mDecorator;
        if (colorAnimationDrawableDecorator instanceof SyncLoadingDrawableDecorator) {
            return ((SyncLoadingDrawableDecorator) colorAnimationDrawableDecorator).mOptions;
        }
        return null;
    }

    @Override // android.graphics.drawable.DrawableContainer, android.graphics.drawable.Drawable
    public void setTintList(ColorStateList colorStateList) {
        super.setTintList(colorStateList);
        if (this.mTint != colorStateList) {
            this.mTint = colorStateList;
            this.mBlendModeColorFilter = updateBlendModeFilter(this.mBlendModeColorFilter, colorStateList, BlendMode.SRC_IN);
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.DrawableContainer, android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        super.setColorFilter(colorFilter);
        this.mColorFilter = colorFilter;
    }

    @Override // android.graphics.drawable.Drawable
    @Nullable
    public ColorFilter getColorFilter() {
        if (!KeyguardFeatureOption.isKeyguardIconShouldTint()) {
            return null;
        }
        ColorFilter colorFilter = this.mColorFilter;
        return colorFilter == null ? this.mBlendModeColorFilter : colorFilter;
    }

    private BlendModeColorFilter updateBlendModeFilter(@Nullable BlendModeColorFilter blendModeColorFilter, @Nullable ColorStateList colorStateList, @Nullable BlendMode blendMode) {
        if (colorStateList == null || blendMode == null) {
            return null;
        }
        int colorForState = colorStateList.getColorForState(getState(), 0);
        return (blendModeColorFilter != null && blendModeColorFilter.getColor() == colorForState && blendModeColorFilter.getMode() == blendMode) ? blendModeColorFilter : new BlendModeColorFilter(colorForState, blendMode);
    }
}
