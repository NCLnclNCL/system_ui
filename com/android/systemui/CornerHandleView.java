package com.android.systemui;

import android.animation.ArgbEvaluator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.ContextThemeWrapper;
import android.view.View;
import com.android.settingslib.Utils;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.util.NavBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class CornerHandleView extends View {
    private static final float ARC_LENGTH_DP = 31.0f;
    private static final int FALLBACK_RADIUS_DP = 15;
    private static final float MARGIN_DP = 8.0f;
    private static final int MAX_ARC_DEGREES = 90;
    private static final float STROKE_DP_LARGE = 2.0f;
    private static final float STROKE_DP_SMALL = 1.95f;
    private int mDarkColor;
    private int mLightColor;
    private Paint mPaint;
    private Path mPath;

    public CornerHandleView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mPaint.setStrokeWidth(getStrokePx());
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mPaint.setColor(NavBarUtils.INSTANCE.getColorNavBarRgb());
        } else {
            int themeAttr = Utils.getThemeAttr(this.mContext, R.attr.darkIconTheme);
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.mContext, Utils.getThemeAttr(this.mContext, R.attr.lightIconTheme));
            ContextThemeWrapper contextThemeWrapper2 = new ContextThemeWrapper(this.mContext, themeAttr);
            this.mLightColor = Utils.getColorAttrDefaultColor(contextThemeWrapper, R.attr.singleToneColor);
            this.mDarkColor = Utils.getColorAttrDefaultColor(contextThemeWrapper2, R.attr.singleToneColor);
        }
        updatePath();
    }

    private void updatePath() {
        this.mPath = new Path();
        float marginPx = getMarginPx();
        float innerRadiusPx = getInnerRadiusPx();
        float strokePx = getStrokePx() / STROKE_DP_LARGE;
        float angle = getAngle();
        float f = ((90.0f - angle) / STROKE_DP_LARGE) + 180.0f;
        float f2 = marginPx + strokePx;
        float f3 = innerRadiusPx * STROKE_DP_LARGE;
        float f4 = (marginPx + f3) - strokePx;
        RectF rectF = new RectF(f2, f2, f4, f4);
        if (angle >= 90.0f) {
            float f5 = marginPx + innerRadiusPx;
            float fConvertDpToPixel = convertDpToPixel(((ARC_LENGTH_DP - ((convertPixelToDp(f3 * 3.1415927f, this.mContext) * getAngle()) / 360.0f)) - MARGIN_DP) / STROKE_DP_LARGE, this.mContext) + f5;
            this.mPath.moveTo(f2, fConvertDpToPixel);
            this.mPath.lineTo(f2, f5);
            this.mPath.arcTo(rectF, f, angle);
            this.mPath.moveTo(f5, f2);
            this.mPath.lineTo(fConvertDpToPixel, f2);
            return;
        }
        this.mPath.arcTo(rectF, f, angle);
    }

    public void updateDarkness(float f) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        this.mPaint.setColor(((Integer) ArgbEvaluator.getInstance().evaluate(f, Integer.valueOf(this.mLightColor), Integer.valueOf(this.mDarkColor))).intValue());
        invalidate();
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(this.mPath, this.mPaint);
    }

    private static float convertDpToPixel(float f, Context context) {
        return f * (context.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }

    private static float convertPixelToDp(float f, Context context) {
        return (f * 160.0f) / context.getResources().getDisplayMetrics().densityDpi;
    }

    private float getAngle() {
        float fConvertPixelToDp = (ARC_LENGTH_DP / convertPixelToDp((getOuterRadiusPx() * STROKE_DP_LARGE) * 3.1415927f, this.mContext)) * 360.0f;
        if (fConvertPixelToDp > 90.0f) {
            return 90.0f;
        }
        return fConvertPixelToDp;
    }

    private float getMarginPx() {
        return convertDpToPixel(MARGIN_DP, this.mContext);
    }

    private float getInnerRadiusPx() {
        float outerRadiusPx;
        float marginPx;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            outerRadiusPx = getOuterRadiusPx();
            marginPx = getStrokePx() / STROKE_DP_LARGE;
        } else {
            outerRadiusPx = getOuterRadiusPx();
            marginPx = getMarginPx();
        }
        return outerRadiusPx - marginPx;
    }

    private float getOuterRadiusPx() {
        int dimensionPixelSize = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius_bottom);
        if (dimensionPixelSize == 0) {
            dimensionPixelSize = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius);
        }
        if (dimensionPixelSize == 0) {
            dimensionPixelSize = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius_top);
        }
        if (dimensionPixelSize == 0) {
            dimensionPixelSize = (int) convertDpToPixel(15.0f, this.mContext);
        }
        return ColorOSFeatureOption.isColorOSStyle() ? 94.0f - getMarginPx() : dimensionPixelSize;
    }

    private float getStrokePx() {
        return convertDpToPixel(getAngle() < 90.0f ? STROKE_DP_LARGE : STROKE_DP_SMALL, getContext());
    }
}
