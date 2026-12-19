package com.coloros.systemui.aod.aodclock.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import com.android.systemui.R;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodBaseClockView extends ImageView {
    private int mClockPager;
    private int mClockPosition;
    private int mClockTab;
    private int mClockType;
    private boolean mIsSelected;
    private Paint mPaint;

    public AodBaseClockView(Context context) {
        super(context);
    }

    public int getClockTab() {
        return this.mClockTab;
    }

    public void setClockTab(int i) {
        this.mClockTab = i;
    }

    public int getClockPager() {
        return this.mClockPager;
    }

    public void setClockPager(int i) {
        this.mClockPager = i;
    }

    public int getClockType() {
        return this.mClockType;
    }

    public void setClockType(int i) {
        this.mClockType = i;
    }

    public int getClockPosition() {
        return this.mClockPosition;
    }

    public void setClockPosition(int i) {
        this.mClockPosition = i;
    }

    public void setImageSrc(Drawable drawable) {
        setImageDrawable(drawable);
    }

    public int getPreviewSetting() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.mClockTab);
        sb.append(this.mClockPager);
        sb.append(this.mClockType);
        sb.append(this.mClockPosition);
        return Integer.parseInt(sb.toString());
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        Bitmap bitmapDecodeResource;
        super.onDraw(canvas);
        if (this.mIsSelected) {
            if (this.mPaint == null) {
                this.mPaint = new Paint();
                this.mPaint.setAntiAlias(true);
            }
            int measuredWidth = getMeasuredWidth();
            int measuredHeight = getMeasuredHeight();
            if (RealmeFeatureOption.isRealme()) {
                bitmapDecodeResource = BitmapFactory.decodeResource(getResources(), R.drawable.aod_clock_select_bg_realme);
            } else {
                bitmapDecodeResource = BitmapFactory.decodeResource(getResources(), R.drawable.aod_clock_select_bg);
            }
            if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
                float displayChangeProportion = ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion();
                if (displayChangeProportion != 1.0f) {
                    bitmapDecodeResource = KeyguardUtils.captureBitmap(bitmapDecodeResource, displayChangeProportion);
                }
                measuredWidth = getWidth();
                measuredHeight = getHeight();
            }
            canvas.drawBitmap(bitmapDecodeResource, new Rect(0, 0, bitmapDecodeResource.getWidth(), bitmapDecodeResource.getHeight()), new Rect(0, 0, measuredWidth, measuredHeight), this.mPaint);
        }
    }

    public void setCheck(boolean z) {
        if (this.mIsSelected == z) {
            return;
        }
        this.mIsSelected = z;
        invalidate();
    }
}
