package com.coloros.anim;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class TextDelegate {

    @Nullable
    private final EffectiveAnimationView animationView;
    private boolean cacheText;

    @Nullable
    private final EffectiveAnimationDrawable drawable;
    private final Map<String, String> stringMap;

    private String getText(String str) {
        return str;
    }

    @VisibleForTesting
    TextDelegate() {
        this.stringMap = new HashMap();
        this.cacheText = true;
        this.animationView = null;
        this.drawable = null;
    }

    public TextDelegate(EffectiveAnimationView effectiveAnimationView) {
        this.stringMap = new HashMap();
        this.cacheText = true;
        this.animationView = effectiveAnimationView;
        this.drawable = null;
    }

    public TextDelegate(EffectiveAnimationDrawable effectiveAnimationDrawable) {
        this.stringMap = new HashMap();
        this.cacheText = true;
        this.drawable = effectiveAnimationDrawable;
        this.animationView = null;
    }

    public void setText(String str, String str2) {
        this.stringMap.put(str, str2);
        invalidate();
    }

    public void setCacheText(boolean z) {
        this.cacheText = z;
    }

    public void invalidateText(String str) {
        this.stringMap.remove(str);
        invalidate();
    }

    public void invalidateAllText() {
        this.stringMap.clear();
        invalidate();
    }

    public final String getTextInternal(String str) {
        if (this.cacheText && this.stringMap.containsKey(str)) {
            return this.stringMap.get(str);
        }
        String text = getText(str);
        if (this.cacheText) {
            this.stringMap.put(str, text);
        }
        return text;
    }

    private void invalidate() {
        EffectiveAnimationView effectiveAnimationView = this.animationView;
        if (effectiveAnimationView != null) {
            effectiveAnimationView.invalidate();
        }
        EffectiveAnimationDrawable effectiveAnimationDrawable = this.drawable;
        if (effectiveAnimationDrawable != null) {
            effectiveAnimationDrawable.invalidateSelf();
        }
    }
}
