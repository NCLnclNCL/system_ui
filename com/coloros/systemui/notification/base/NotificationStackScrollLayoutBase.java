package com.coloros.systemui.notification.base;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes2.dex */
public abstract class NotificationStackScrollLayoutBase extends ViewGroup {
    protected boolean mFooterShowDismissView;

    public NotificationStackScrollLayoutBase(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
    }

    public boolean isFooterShowDismiss() {
        return this.mFooterShowDismissView;
    }
}
