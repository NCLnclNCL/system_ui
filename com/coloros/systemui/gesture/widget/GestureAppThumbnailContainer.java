package com.coloros.systemui.gesture.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/* JADX INFO: loaded from: classes2.dex */
public class GestureAppThumbnailContainer extends FrameLayout {
    public GestureAppThumbnailContainer(Context context) {
        this(context, null);
    }

    public GestureAppThumbnailContainer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public GestureAppThumbnailContainer(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public GestureAppThumbnailContainer(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
    }
}
