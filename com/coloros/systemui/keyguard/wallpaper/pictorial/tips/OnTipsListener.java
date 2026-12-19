package com.coloros.systemui.keyguard.wallpaper.pictorial.tips;

/* JADX INFO: loaded from: classes2.dex */
public interface OnTipsListener {
    void onClickEntry();

    void onSlideEnd(boolean z);

    void onSlideStart();

    void onSlideUpdate(int i, float f);

    boolean otherProcessForbidTips();
}
