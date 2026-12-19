package com.coloros.systemui.qs.qstileimpl;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileBaseViewExt {
    private static QSTileBaseViewExt mInstance;

    public void initView() {
    }

    private QSTileBaseViewExt() {
    }

    public static QSTileBaseViewExt getInstance() {
        if (mInstance == null) {
            mInstance = new QSTileBaseViewExt();
        }
        return mInstance;
    }
}
