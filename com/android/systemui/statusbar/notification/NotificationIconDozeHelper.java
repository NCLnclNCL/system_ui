package com.android.systemui.statusbar.notification;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import androidx.core.view.ViewCompat;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationIconDozeHelper extends NotificationDozeHelper {
    private final int mImageDarkAlpha;
    private final int mImageDarkColor = -1;
    private PorterDuffColorFilter mImageColorFilter = null;
    private int mColor = ViewCompat.MEASURED_STATE_MASK;

    public NotificationIconDozeHelper(Context context) {
        this.mImageDarkAlpha = context.getResources().getInteger(R.integer.doze_small_icon_alpha);
    }

    public void setColor(int i) {
        this.mColor = i;
    }

    public void setImageDark(ImageView imageView, boolean z, boolean z2, long j, boolean z3) {
        if (z2) {
            if (!z3) {
                fadeImageColorFilter(imageView, z, j);
                fadeImageAlpha(imageView, z, j);
                return;
            } else {
                fadeGrayscale(imageView, z, j);
                return;
            }
        }
        if (!z3) {
            updateImageColorFilter(imageView, z);
            updateImageAlpha(imageView, z);
        } else {
            updateGrayscale(imageView, z);
        }
    }

    private void fadeImageColorFilter(final ImageView imageView, boolean z, long j) {
        startIntensityAnimation(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationIconDozeHelper$htKSYpnoRyOwnqgE4CjirCuv6Lc
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$fadeImageColorFilter$0$NotificationIconDozeHelper(imageView, valueAnimator);
            }
        }, z, j, null);
    }

    public /* synthetic */ void lambda$fadeImageColorFilter$0$NotificationIconDozeHelper(ImageView imageView, ValueAnimator valueAnimator) {
        updateImageColorFilter(imageView, ((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    private void fadeImageAlpha(final ImageView imageView, boolean z, long j) {
        startIntensityAnimation(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.-$$Lambda$NotificationIconDozeHelper$BogTFxcTFjhpQeWXgJSk3UfaaEE
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$fadeImageAlpha$1$NotificationIconDozeHelper(imageView, valueAnimator);
            }
        }, z, j, null);
    }

    public /* synthetic */ void lambda$fadeImageAlpha$1$NotificationIconDozeHelper(ImageView imageView, ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        imageView.setImageAlpha((int) (((1.0f - fFloatValue) * 255.0f) + (this.mImageDarkAlpha * fFloatValue)));
    }

    private void updateImageColorFilter(ImageView imageView, boolean z) {
        updateImageColorFilter(imageView, z ? 1.0f : 0.0f);
    }

    private void updateImageColorFilter(ImageView imageView, float f) {
        int iInterpolateColors = NotificationUtils.interpolateColors(this.mColor, -1, f);
        PorterDuffColorFilter porterDuffColorFilter = this.mImageColorFilter;
        if (porterDuffColorFilter == null || porterDuffColorFilter.getColor() != iInterpolateColors) {
            this.mImageColorFilter = new PorterDuffColorFilter(iInterpolateColors, PorterDuff.Mode.SRC_ATOP);
        }
        Drawable drawable = imageView.getDrawable();
        if (drawable != null) {
            Drawable drawableMutate = drawable.mutate();
            drawableMutate.setColorFilter(null);
            drawableMutate.setColorFilter(this.mImageColorFilter);
        }
    }

    private void updateImageAlpha(ImageView imageView, boolean z) {
        imageView.setImageAlpha(z ? this.mImageDarkAlpha : 255);
    }
}
