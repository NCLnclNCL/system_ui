package com.coloros.systemui.qs.customize;

/* JADX INFO: loaded from: classes2.dex */
public class TileAdapterExt {
    private static TileAdapterExt mInstance;
    private int mColume;

    private TileAdapterExt() {
    }

    public static TileAdapterExt getInstance() {
        if (mInstance == null) {
            mInstance = new TileAdapterExt();
        }
        return mInstance;
    }

    public void updateColume(int i) {
        this.mColume = i;
    }

    public int getSpanSize(int i) {
        if (i == 1 || i == 3) {
            return this.mColume;
        }
        return 1;
    }
}
