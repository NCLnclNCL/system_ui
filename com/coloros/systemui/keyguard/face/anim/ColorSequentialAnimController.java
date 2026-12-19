package com.coloros.systemui.keyguard.face.anim;

import android.graphics.drawable.Drawable;
import com.android.systemui.statusbar.phone.LockIcon;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSequentialAnimController {
    private static final String TAG = "ColorSequentialAnimController";
    private Drawable[] mDrawables;
    private LockIcon mLockIcon;

    public ColorSequentialAnimController(LockIcon lockIcon) {
        this.mLockIcon = lockIcon;
    }

    public void setDrawableAndStart(Drawable... drawableArr) {
        if (this.mLockIcon == null || drawableArr == null || drawableArr.length <= 0) {
            return;
        }
        stopAllAnimation();
        this.mDrawables = drawableArr;
        startAnim(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnim(final int i) {
        Drawable drawable;
        Drawable[] drawableArr = this.mDrawables;
        if (drawableArr == null || drawableArr.length <= i || (drawable = drawableArr[i]) == null) {
            return;
        }
        this.mLockIcon.setImageDrawable(drawable);
        if (drawable instanceof ColorAnimationDrawable) {
            KgdLogUtil.normal(TAG, "animation start, index = " + i);
            ColorAnimationDrawable colorAnimationDrawable = (ColorAnimationDrawable) drawable;
            colorAnimationDrawable.start();
            colorAnimationDrawable.setOnAnimationDrawableListener(new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.face.anim.ColorSequentialAnimController.1
                @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
                public void oAnimationDrawableStart() {
                }

                @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
                public void onAnimationDrawableStop() {
                }

                @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
                public void onAnimationDrawableEnd() {
                    ColorSequentialAnimController.this.startAnim(i + 1);
                }
            });
        }
    }

    private void stopAllAnimation() {
        Drawable[] drawableArr = this.mDrawables;
        if (drawableArr == null || drawableArr.length <= 0) {
            return;
        }
        for (Drawable drawable : drawableArr) {
            if (drawable instanceof ColorAnimationDrawable) {
                ColorAnimationDrawable colorAnimationDrawable = (ColorAnimationDrawable) drawable;
                if (colorAnimationDrawable.isRunning()) {
                    colorAnimationDrawable.stop();
                }
            }
        }
    }

    public boolean isFirsDrawableRunning() {
        Drawable[] drawableArr = this.mDrawables;
        if (drawableArr != null && drawableArr.length > 0) {
            Drawable drawable = drawableArr[0];
            if (drawable instanceof ColorAnimationDrawable) {
                return ((ColorAnimationDrawable) drawable).isRunning();
            }
        }
        return false;
    }
}
