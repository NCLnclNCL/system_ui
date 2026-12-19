package com.android.systemui.settings;

import com.coloros.systemui.qs.IColorBaseToggleSlider;

/* JADX INFO: loaded from: classes2.dex */
public interface ToggleSlider extends IColorBaseToggleSlider {

    public interface Listener {
        void onChanged(ToggleSlider toggleSlider, boolean z, boolean z2, int i, boolean z3);

        void onInit(ToggleSlider toggleSlider);
    }

    int getValue();

    default boolean isChecked() {
        return false;
    }

    default void setChecked(boolean z) {
    }

    void setMax(int i);

    void setOnChangedListener(Listener listener);

    void setValue(int i);
}
