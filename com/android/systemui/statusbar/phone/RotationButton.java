package com.android.systemui.statusbar.phone;

import android.view.View;
import com.android.systemui.statusbar.policy.KeyButtonDrawable;

/* JADX INFO: loaded from: classes2.dex */
interface RotationButton {
    View getCurrentView();

    KeyButtonDrawable getImageDrawable();

    boolean hide();

    boolean isVisible();

    default void setCanShowRotationButton(boolean z) {
    }

    void setDarkIntensity(float f);

    void setOnClickListener(View.OnClickListener onClickListener);

    void setOnHoverListener(View.OnHoverListener onHoverListener);

    void setRotationButtonController(RotationButtonController rotationButtonController);

    boolean show();

    void updateIcon();

    default boolean acceptRotationProposal() {
        return getCurrentView() != null;
    }
}
