package com.coloros.systemui.phone.base;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.statusbar.AlphaOptimizedFrameLayout;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationIconContainerBase extends AlphaOptimizedFrameLayout {
    protected View mStowLayout;
    protected int mStowLayoutPadding;

    public NotificationIconContainerBase(Context context) {
        super(context);
        this.mStowLayout = null;
    }

    public NotificationIconContainerBase(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStowLayout = null;
    }

    public NotificationIconContainerBase(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mStowLayout = null;
    }
}
