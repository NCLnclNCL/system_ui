package com.coloros.anim.model.animatable;

import androidx.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableTextProperties {

    /* JADX INFO: renamed from: color, reason: collision with root package name */
    @Nullable
    public final AnimatableColorValue f23color;

    @Nullable
    public final AnimatableColorValue stroke;

    @Nullable
    public final AnimatableFloatValue strokeWidth;

    @Nullable
    public final AnimatableFloatValue tracking;

    public AnimatableTextProperties(@Nullable AnimatableColorValue animatableColorValue, @Nullable AnimatableColorValue animatableColorValue2, @Nullable AnimatableFloatValue animatableFloatValue, @Nullable AnimatableFloatValue animatableFloatValue2) {
        this.f23color = animatableColorValue;
        this.stroke = animatableColorValue2;
        this.strokeWidth = animatableFloatValue;
        this.tracking = animatableFloatValue2;
    }
}
