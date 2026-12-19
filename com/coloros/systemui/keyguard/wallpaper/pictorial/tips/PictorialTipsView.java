package com.coloros.systemui.keyguard.wallpaper.pictorial.tips;

import android.content.Context;
import android.widget.ImageView;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMessageViewInfo;

/* JADX INFO: loaded from: classes2.dex */
public abstract class PictorialTipsView extends ImageView {
    private static final String TAG = "TipsView";
    protected boolean mAllowState;
    protected boolean mCreate;
    protected OnTipsListener mOnTipsListener;
    protected boolean mShow;
    protected PictorialMessageViewInfo mViewInfo;

    protected abstract void init(Context context);

    protected abstract boolean isNeedShow();

    public void markShow() {
    }

    public abstract void updateTipsState();

    public PictorialTipsView(Context context) {
        super(context, null, -1, -1);
        init(context);
    }

    public void setOnTipsListener(OnTipsListener onTipsListener) {
        this.mOnTipsListener = onTipsListener;
    }

    public void updateMessageViewInfo(PictorialMessageViewInfo pictorialMessageViewInfo) {
        this.mViewInfo = pictorialMessageViewInfo;
    }

    public void create() {
        this.mCreate = true;
    }

    public void destroy() {
        this.mCreate = false;
    }

    public void setAllowStates(boolean z) {
        this.mAllowState = z;
    }
}
