package com.android.systemui.statusbar.notification;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* JADX INFO: loaded from: classes2.dex */
@Retention(RetentionPolicy.SOURCE)
public @interface ShadeViewRefactor {

    public enum RefactorComponent {
        ADAPTER,
        LAYOUT_ALGORITHM,
        STATE_RESOLVER,
        DECORATOR,
        INPUT,
        COORDINATOR,
        SHADE_VIEW
    }

    RefactorComponent value();
}
