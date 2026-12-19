package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.support.annotation.NonNull;

/* JADX INFO: loaded from: classes2.dex */
public class LoopAnimationDrawableDecorator extends SyncLoadingDrawableDecorator {
    public LoopAnimationDrawableDecorator(Context context, @NonNull ColorAnimationDrawable.Options options, AnimationDrawable animationDrawable) {
        super(context, options, animationDrawable);
    }

    @Override // com.coloros.systemui.keyguard.view.SyncLoadingDrawableDecorator, com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStart() {
        super.onStart();
        updateCache(null);
    }

    @Override // com.coloros.systemui.keyguard.view.SyncLoadingDrawableDecorator, com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStop() {
        super.onStop();
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:9:0x001c -> B:10:0x0029). Please report as a decompilation issue!!! */
    @Override // com.coloros.systemui.keyguard.view.SyncLoadingDrawableDecorator
    public void updateCache(SyncLoadingDrawableDecorator.SyncLoadingDrawableItem syncLoadingDrawableItem) {
        int iIndexOf;
        boolean zIsRunning = this.mAnimationDrawable.isRunning();
        int size = this.mItems.size();
        int i = 0;
        if (zIsRunning) {
            iIndexOf = this.mItems.indexOf(syncLoadingDrawableItem);
        } else {
            iIndexOf = 0;
            if (iIndexOf < size || i >= 4) {
            }
            this.mItems.get(iIndexOf).update(zIsRunning);
            i++;
        }
        iIndexOf++;
        if (iIndexOf < size) {
        }
    }
}
