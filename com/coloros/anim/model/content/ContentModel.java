package com.coloros.anim.model.content;

import androidx.annotation.Nullable;
import com.coloros.anim.EffectiveAnimationDrawable;
import com.coloros.anim.animation.content.Content;
import com.coloros.anim.model.layer.BaseLayer;

/* JADX INFO: loaded from: classes2.dex */
public interface ContentModel {
    @Nullable
    Content toContent(EffectiveAnimationDrawable effectiveAnimationDrawable, BaseLayer baseLayer);
}
