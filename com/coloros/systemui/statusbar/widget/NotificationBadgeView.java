package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.support.annotation.NonNull;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import java.text.NumberFormat;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationBadgeView extends View implements DarkIconDispatcher.DarkReceiver {
    private static final int MAX_COUNT = 99;
    private static final int MIN_COUNT = 1;
    private static final float SCALE = 0.5f;
    private Paint mBgPaint;
    private float mCircleRadius;
    private float mCircleTextSize;
    private int mDarkModeBackgroundColor;
    private int mDarkModeTextColor;
    private int mDensityDpi;
    private int mHeight;
    private int mLightModeBackgroundColor;
    private int mLightModeTextColor;
    private Locale mLocale;
    private RectF mRectF;
    private float mRoundRectHeight;
    private float mRoundRectWith;
    private float mRoundTxtSize;
    private boolean mShowMaxNumber;
    private String mText;
    private int mTextNum;
    private TextPaint mTextPaint;
    private int mWidth;

    public NotificationBadgeView(Context context) {
        this(context, null);
    }

    public NotificationBadgeView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public NotificationBadgeView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mText = NumberFormat.getIntegerInstance().format(1L);
        this.mDensityDpi = context.getResources().getDisplayMetrics().densityDpi;
        initColorsFromContext(context);
        intPaint();
        reloadDimens();
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
    }

    private void intPaint() {
        this.mBgPaint = new Paint();
        this.mBgPaint.setAntiAlias(true);
        this.mBgPaint.setStyle(Paint.Style.FILL);
        this.mTextPaint = new TextPaint();
        this.mTextPaint.setAntiAlias(true);
        this.mTextPaint.setStyle(Paint.Style.FILL);
        this.mTextPaint.setTextAlign(Paint.Align.CENTER);
        this.mTextPaint.setTypeface(Typeface.createFromFile("system/fonts/Roboto-Bold.ttf"));
        this.mTextPaint.setColor(this.mLightModeTextColor);
        this.mBgPaint.setColor(this.mLightModeBackgroundColor);
        this.mRectF = new RectF();
    }

    private void reloadDimens() {
        Resources resources = getResources();
        this.mCircleTextSize = resources.getDimension(R.dimen.status_bar_notification_badge_circle_text_size);
        this.mRoundTxtSize = resources.getDimension(R.dimen.status_bar_notification_badge_round_text_size);
        this.mCircleRadius = resources.getDimension(R.dimen.status_bar_notification_badge_circle_radius);
        this.mRoundRectWith = resources.getDimension(R.dimen.status_bar_notification_badge_round_width);
        this.mRoundRectHeight = resources.getDimension(R.dimen.status_bar_notification_badge_round_height);
    }

    private void setRectF(float f, float f2, float f3, float f4) {
        RectF rectF = this.mRectF;
        rectF.left = f;
        rectF.top = f2;
        rectF.right = f3;
        rectF.bottom = f4;
    }

    private void initColorsFromContext(Context context) {
        this.mLightModeTextColor = context.getColor(R.color.notification_badge_color_black);
        this.mLightModeBackgroundColor = context.getColor(R.color.notification_badge_color_white);
        this.mDarkModeTextColor = context.getColor(R.color.notification_badge_color_white);
        this.mDarkModeBackgroundColor = context.getColor(R.color.notification_badge_color_black);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        int i = this.mContext.getResources().getDisplayMetrics().densityDpi;
        if (this.mDensityDpi != i) {
            this.mDensityDpi = i;
            reloadDimens();
            invalidate();
        }
        Locale locale = configuration.locale;
        Locale locale2 = this.mLocale;
        if (locale2 == null || locale2.equals(locale)) {
            return;
        }
        setText(this.mTextNum);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        if (this.mShowMaxNumber) {
            this.mWidth = (int) this.mRoundRectWith;
            this.mHeight = (int) this.mRoundRectHeight;
        } else {
            this.mHeight = (int) (this.mCircleRadius * 2.0f);
            this.mWidth = this.mHeight;
        }
        setMeasuredDimension(this.mWidth, this.mHeight);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mShowMaxNumber) {
            this.mTextPaint.setTextSize(this.mRoundTxtSize);
            setRectF(0.0f, 0.0f, this.mRoundRectWith, this.mRoundRectHeight);
            canvas.save();
            float f = this.mRoundRectHeight * 0.5f;
            canvas.drawRoundRect(this.mRectF, f, f, this.mBgPaint);
            canvas.restore();
            canvas.save();
            canvas.drawText(this.mText + "+", this.mRoundRectWith * 0.5f, getTextY(this.mTextPaint), this.mTextPaint);
            canvas.restore();
            return;
        }
        this.mTextPaint.setTextSize(this.mCircleTextSize);
        float f2 = this.mCircleRadius;
        canvas.drawCircle(f2, f2, f2, this.mBgPaint);
        canvas.save();
        canvas.drawText(this.mText, this.mCircleRadius, getTextY(this.mTextPaint), this.mTextPaint);
        canvas.restore();
    }

    private int getTextY(Paint paint) {
        Paint.FontMetricsInt fontMetricsInt = paint.getFontMetricsInt();
        return ((getMeasuredHeight() - fontMetricsInt.bottom) - fontMetricsInt.top) / 2;
    }

    public void setText(@NonNull int i) {
        if (i < 1) {
            setVisibility(8);
        }
        if (i > 99) {
            this.mShowMaxNumber = true;
            this.mText = NumberFormat.getIntegerInstance().format(99L);
        } else {
            this.mShowMaxNumber = false;
            this.mText = NumberFormat.getIntegerInstance().format(i);
        }
        invalidate();
    }

    public void saveTextNum(int i) {
        this.mTextNum = i;
    }

    public void getCurrentLocale() {
        this.mLocale = this.mContext.getResources().getConfiguration().locale;
    }

    public void updateTint(int i) {
        if (i == -1) {
            this.mTextPaint.setColor(this.mLightModeTextColor);
            this.mBgPaint.setColor(this.mLightModeBackgroundColor);
        } else {
            this.mTextPaint.setColor(this.mDarkModeTextColor);
            this.mBgPaint.setColor(this.mDarkModeBackgroundColor);
        }
        invalidate();
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        updateTint(i);
    }
}
