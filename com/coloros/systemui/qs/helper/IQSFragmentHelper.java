package com.coloros.systemui.qs.helper;

import com.android.systemui.qs.ColorQSAnimator;
import com.android.systemui.qs.QSFragment;
import com.coloros.systemui.qs.ColorQSBottomImpl;
import com.coloros.systemui.qs.ColorQSContainerImpl;
import com.coloros.systemui.qs.ColorQSExpandImpl;

/* JADX INFO: loaded from: classes2.dex */
public interface IQSFragmentHelper {
    ColorQSAnimator getQSAnimator();

    ColorQSBottomImpl getQSBottom();

    ColorQSContainerImpl getQsContainer();

    ColorQSExpandImpl getQsExpand();

    QSFragment getQsFragment();

    void setQsAnimator(ColorQSAnimator colorQSAnimator);

    void setQsBottom(ColorQSBottomImpl colorQSBottomImpl);

    void setQsContainer(ColorQSContainerImpl colorQSContainerImpl);

    void setQsExpand(ColorQSExpandImpl colorQSExpandImpl);

    void setQsFragment(QSFragment qSFragment);

    void updateBrightnessVisible(boolean z, boolean z2);
}
