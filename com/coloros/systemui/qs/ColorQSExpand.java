package com.coloros.systemui.qs;

import androidx.annotation.Nullable;
import com.android.systemui.qs.QSDetail;
import com.android.systemui.qs.QSPanel;

/* JADX INFO: loaded from: classes2.dex */
public interface ColorQSExpand {
    default void disable(int i, int i2, boolean z) {
    }

    int getHeight();

    void setExpanded(boolean z);

    void setExpansion(float f);

    void setKeyguardShowing(boolean z);

    void setListening(boolean z);

    void setQSPanel(@Nullable QSPanel qSPanel);

    void setQsDetail(@Nullable QSDetail qSDetail);

    void setVisibility(int i);
}
