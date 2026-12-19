package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.helper.LockIconHelper;

/* JADX INFO: loaded from: classes2.dex */
public class LockIconTipsView extends View {
    private int mClipWidth;
    private Paint mPaint;
    private String mText;
    private int mTextHeight;
    private int mTextWidth;

    public LockIconTipsView(Context context) {
        super(context);
        init();
    }

    public LockIconTipsView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public LockIconTipsView(Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public LockIconTipsView(Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        init();
    }

    private void init() {
        this.mPaint = new Paint();
        this.mPaint.setColor(-1);
        this.mPaint.setAntiAlias(true);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateDisplaySize();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        String str = this.mText;
        if (str == null || str.equals("")) {
            return;
        }
        Paint.FontMetrics fontMetrics = this.mPaint.getFontMetrics();
        float f = ((fontMetrics.bottom - fontMetrics.top) / 2.0f) - fontMetrics.bottom;
        Rect rect = new Rect(0, 0, this.mClipWidth, this.mTextHeight);
        float fCenterY = rect.centerY() + f;
        canvas.clipRect(rect);
        String str2 = this.mText;
        canvas.drawText(str2, 0, str2.length(), 0.0f, fCenterY, this.mPaint);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        Paint paint = this.mPaint;
        if (paint != null) {
            paint.setTypeface(Typeface.DEFAULT);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        setMeasuredDimension(measureSpec(i, this.mTextWidth), measureSpec(i2, this.mTextHeight));
    }

    private int measureSpec(int i, int i2) {
        return View.MeasureSpec.getMode(i) == Integer.MIN_VALUE ? i2 : View.MeasureSpec.getSize(i);
    }

    public void setText(String str) {
        this.mText = str;
        String str2 = this.mText;
        if (str2 != null) {
            this.mTextWidth = (int) this.mPaint.measureText(str2);
            setContentDescription(this.mText);
            requestLayout();
        }
    }

    public String getText() {
        String str = this.mText;
        return str == null ? "" : str;
    }

    public int getTextWidth() {
        return this.mTextWidth;
    }

    public void setClipWidth(int i) {
        this.mClipWidth = i;
    }

    public void reset() {
        this.mText = "";
        this.mClipWidth = 0;
        this.mTextWidth = 0;
    }

    public void updateTextColor(ColorFilter colorFilter) {
        Paint paint = this.mPaint;
        if (paint != null) {
            paint.setColorFilter(colorFilter);
        }
    }

    public void updateDisplaySize() {
        Context defaultContext = LockIconHelper.getInstance(this.mContext).getDefaultContext();
        this.mTextHeight = (int) defaultContext.getResources().getDimension(R.dimen.keyguard_lock_height);
        this.mPaint.setTextSize(defaultContext.getResources().getDimension(R.dimen.keyguard_tips_textsize));
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) getLayoutParams();
        if (layoutParams != null) {
            layoutParams.leftMargin = defaultContext.getResources().getDimensionPixelSize(R.dimen.keyguard_tips_margin_left);
            setLayoutParams(layoutParams);
        }
    }
}
