package com.coloros.systemui.aod.aodclock.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.widget.RelativeLayout;
import androidx.core.view.ViewCompat;
import color.support.design.widget.blur.BlurInfo;
import color.support.design.widget.blur.ColorBlurObserver;
import com.android.systemui.R;
import com.color.support.util.ColorOSVersionUtil;

/* JADX INFO: loaded from: classes2.dex */
public class BlurBottomButtonLayout extends RelativeLayout implements ColorBlurObserver {
    private Bitmap mBitmap;
    private int mScale;

    public BlurBottomButtonLayout(Context context) {
        this(context, null);
    }

    public BlurBottomButtonLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BlurBottomButtonLayout(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public BlurBottomButtonLayout(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        setWillNotDraw(false);
    }

    @Override // color.support.design.widget.blur.ColorBlurObserver
    public void updateView(BlurInfo blurInfo) {
        this.mBitmap = blurInfo.getBlurBitmap();
        this.mScale = blurInfo.getScale();
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (ColorOSVersionUtil.getColorOSVersionCode() >= 12 && this.mBitmap != null && this.mScale != 0) {
            canvas.save();
            canvas.translate(0.0f, -getY());
            int i = this.mScale;
            canvas.scale(i, i);
            canvas.drawBitmap(this.mBitmap, 0.0f, 0.0f, (Paint) null);
            canvas.restore();
            canvas.drawColor(getResources().getColor(R.color.aod_blur_color));
        } else {
            canvas.drawColor(ViewCompat.MEASURED_STATE_MASK);
        }
        super.onDraw(canvas);
    }
}
