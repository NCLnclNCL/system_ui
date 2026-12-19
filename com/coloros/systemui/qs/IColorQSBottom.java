package com.coloros.systemui.qs;

import androidx.annotation.Nullable;
import com.android.systemui.qs.QSPanel;

/* JADX INFO: loaded from: classes2.dex */
public interface IColorQSBottom {
    default void disable(int i, int i2, boolean z) {
    }

    int getHeight();

    void setExpansion(float f);

    void setKeyguardShowing(boolean z);

    void setListening(boolean z);

    void setQSPanel(@Nullable QSPanel qSPanel);

    void setVisibility(int i);
}
