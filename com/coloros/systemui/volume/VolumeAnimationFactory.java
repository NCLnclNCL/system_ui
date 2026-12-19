package com.coloros.systemui.volume;

import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeAnimationFactory {
    private View view;

    public void setWidth(int i) {
        this.view.getLayoutParams().width = i;
        this.view.requestLayout();
    }

    public void setView(View view) {
        this.view = view;
    }

    public void setHeight(int i) {
        this.view.getLayoutParams().height = i;
        this.view.requestLayout();
    }
}
