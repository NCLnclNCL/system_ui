package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenDimLayer extends ImageView {
    private static final int DIM_LAYER_INITIAL_COLOR = -16777216;
    private static final String TAG = "OnScreenDimLayer";
    private int mFillLightState;
    private Handler mHandler;
    private OnScreenBrightnessUtils mOnScreenBrightnessUtils;
    private OnScreenFingerprintControl mOnScreenFingerprintControl;

    public OnScreenDimLayer(Context context) {
        this(context, null);
    }

    public OnScreenDimLayer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OnScreenDimLayer(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mHandler = new Handler();
        setImageDrawable(new ColorDrawable(-16777216));
        this.mOnScreenBrightnessUtils = OnScreenBrightnessUtils.getInstance(context);
        this.mOnScreenBrightnessUtils.setOnScreenDimLayer(this);
        OnScreenBrightnessUtils onScreenBrightnessUtils = this.mOnScreenBrightnessUtils;
        onScreenBrightnessUtils.updateScreenDimLayerAlpha(onScreenBrightnessUtils.getScreenBrightness());
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mOnScreenBrightnessUtils.setOnScreenDimLayer(null);
    }

    public void updateDimLayerAlpha(final float f) {
        this.mHandler.postAtFrontOfQueue(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenDimLayer.1
            @Override // java.lang.Runnable
            public void run() {
                LogUtil.internal(LogUtil.TAG_KEYGUARD, OnScreenDimLayer.TAG, "Set dimlayer alpha: " + f);
                OnScreenDimLayer.this.setAlpha(f);
            }
        });
    }
}
