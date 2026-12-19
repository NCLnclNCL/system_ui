package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.AnimationDrawable;
import android.support.annotation.NonNull;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class GlobalThemeAnimationDrawableDecorator implements ColorAnimationDrawable.ColorAnimationDrawableDecorator {
    private static final String TAG = "GlobalThemeAnimationDrawableDecorator";
    protected AnimationDrawable mAnimationDrawable;
    protected Context mContext;

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStart() {
    }

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStop() {
    }

    public GlobalThemeAnimationDrawableDecorator(Context context, @NonNull ColorAnimationDrawable.Options options, AnimationDrawable animationDrawable) {
        this.mContext = context;
        this.mAnimationDrawable = animationDrawable;
        String name = options.getName();
        int frames = options.getFrames();
        int duration = options.getDuration();
        boolean zIsReverse = options.isReverse();
        animationDrawable.setOneShot(options.isOneshot());
        Resources resources = context.getResources();
        String packageName = context.getPackageName();
        if (zIsReverse) {
            for (int i = frames - 1; i >= 0; i--) {
                int identifier = resources.getIdentifier(name + '_' + i, "drawable", packageName);
                if (identifier > 0) {
                    addDrawableFrame(resources, identifier, duration);
                } else {
                    KgdLogUtil.normal(TAG, "cannot find drawable " + name + '_' + i);
                }
            }
            return;
        }
        for (int i2 = 0; i2 < frames; i2++) {
            int identifier2 = resources.getIdentifier(name + '_' + i2, "drawable", packageName);
            if (identifier2 > 0) {
                addDrawableFrame(resources, identifier2, duration);
            } else {
                KgdLogUtil.normal(TAG, "cannot find drawable " + name + '_' + i2);
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void addDrawableFrame(Resources resources, int i, int i2) {
        this.mAnimationDrawable.addFrame(resources.getDrawable(i, null), i2);
    }
}
