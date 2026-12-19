package com.android.systemui.qs;

import android.view.View;
import androidx.annotation.Nullable;
import com.coloros.systemui.qs.IColorBaseQSFooter;

/* JADX INFO: loaded from: classes2.dex */
public interface QSFooter extends IColorBaseQSFooter {
    default void disable(int i, int i2, boolean z) {
    }

    int getHeight();

    void setExpandClickListener(View.OnClickListener onClickListener);

    void setExpanded(boolean z);

    void setExpansion(float f);

    void setKeyguardShowing(boolean z);

    void setListening(boolean z);

    void setQSPanel(@Nullable QSPanel qSPanel);

    void setVisibility(int i);
}
