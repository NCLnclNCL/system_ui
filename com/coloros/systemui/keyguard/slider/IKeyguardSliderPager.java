package com.coloros.systemui.keyguard.slider;

import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
public interface IKeyguardSliderPager {
    public static final int LEFT = 0;
    public static final int MAIN = 1;
    public static final int MAIN_PAGE = 102;
    public static final int MINUS_ONE = 101;
    public static final int PICTORIAL_PRELOAD = 103;
    public static final int RIGHT = 2;

    void attached();

    void detached();

    int direction();

    View getView();

    void hide();

    void onPageScrollStateChanged(int i);

    void onPageScrolled(float f, int i);

    void onPageSelected(boolean z);

    int pagerType();

    default boolean readyToShow() {
        return false;
    }

    default void setProcessY(float f) {
    }

    default void setQsExpanded(boolean z) {
    }

    void show();
}
