package com.coloros.systemui.aod.aodclock.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/* JADX INFO: loaded from: classes2.dex */
public class BaseDigitalView extends FrameLayout {
    protected Context mContext;

    public BaseDigitalView(Context context) {
        this(context, null);
    }

    public BaseDigitalView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BaseDigitalView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mContext = context;
    }
}
