package com.coloros.systemui.keyguard.frontcamera.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimator;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCameraDoublePinholeAnimView extends ColorBaseFrontCameraAnimView {
    protected static final int CAMERA_DOUBLE_PINHOLE_ALPHA_MAX = 255;
    private static final int CAMERA_DOUBLE_PINHOLE_FADEIN_ANIM_DELAY = 922;
    private static final int CAMERA_DOUBLE_PINHOLE_FADEIN_ANIM_DURATION = 306;
    private static final int CAMERA_DOUBLE_PINHOLE_FADEOUT_ANIM_DURATION = 567;
    private static final int CAMERA_DOUBLE_PINHOLE_MOTION_ANIM_DURATION = 2539;
    protected static final float INTERPOLATOR_PARAM_1 = 0.17f;
    protected static final float INTERPOLATOR_PARAM_2 = 0.33f;
    protected static final float INTERPOLATOR_PARAM_3 = 0.67f;
    protected static final float MOTION_PATH_SCALE = 1.78f;
    protected static final int PATH_SIZE = 6;
    private static final String TAG = "ColorCameraDoublePinholeAnimView";
    protected AsyncValueAnimator mAntiMotionAnimator;
    protected Bitmap mAntiMovingBitmap;
    private PathMeasure mAntiPathMeasure;
    protected AsyncValueAnimator mFadeInAnimator;
    protected AsyncValueAnimator mFadeOutAnimator;
    protected int mHeight;
    protected AsyncValueAnimator mMotionAnimator;
    private Path mMotionAntiPath;
    private Path mMotionPath;
    protected RectF mMotionRectF;
    protected int mMotionYRadius;
    protected Bitmap mMovingBitmap;
    private PorterDuffXfermode mPDXferMode;
    private Paint mPaint;
    private PathMeasure mPathMeasure;
    private Path mPinholeActualPath;
    protected RectF mPinholeActualRectF;
    protected int mPinholeYRadius;
    protected int mWidth;

    public ColorCameraDoublePinholeAnimView(Context context) {
        super(context);
    }

    public ColorCameraDoublePinholeAnimView(Context context, boolean z) {
        super(context, z);
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public void initView(Context context) {
        KgdLogUtil.normal(TAG, "initView");
        initPositionParamsIfNeed();
        this.mPaint = new Paint(1);
        this.mPDXferMode = new PorterDuffXfermode(PorterDuff.Mode.SRC_IN);
        setLayerType(1, null);
        this.mMovingBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.kgd_double_pinhole_anim);
        this.mAntiMovingBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.kgd_double_pinhole_anim);
        this.mWidth = this.mMovingBitmap.getWidth();
        this.mHeight = this.mMovingBitmap.getHeight();
        int i = this.mRight - this.mLeft;
        int i2 = this.mBottom - this.mTop;
        this.mPinholeActualPath = new Path();
        int i3 = this.mWidth;
        int i4 = this.mHeight;
        this.mPinholeActualRectF = new RectF((i3 - i) / 2, (i4 - i2) / 2, (i3 + i) / 2, (i4 + i2) / 2);
        this.mPinholeYRadius = (this.mBottom - this.mTop) / 2;
        Path path = this.mPinholeActualPath;
        RectF rectF = this.mPinholeActualRectF;
        int i5 = this.mPinholeYRadius;
        path.addRoundRect(rectF, i5, i5, Path.Direction.CCW);
        this.mMotionPath = new Path();
        int i6 = this.mWidth;
        int i7 = this.mHeight;
        this.mMotionRectF = new RectF(((i6 - i) / 2) - 6, ((i7 - i2) / 2) - 6, ((i6 + i) / 2) + 6, ((i7 + i2) / 2) + 6);
        this.mMotionYRadius = ((this.mBottom - this.mTop) + 12) / 2;
        Path path2 = this.mMotionPath;
        RectF rectF2 = this.mMotionRectF;
        int i8 = this.mMotionYRadius;
        path2.addRoundRect(rectF2, i8, i8, Path.Direction.CW);
        this.mPathMeasure = new PathMeasure(this.mMotionPath, true);
        this.mMotionAntiPath = new Path();
        Path path3 = this.mMotionAntiPath;
        RectF rectF3 = this.mMotionRectF;
        int i9 = this.mMotionYRadius;
        path3.addRoundRect(rectF3, i9, i9, Path.Direction.CCW);
        this.mAntiPathMeasure = new PathMeasure(this.mMotionAntiPath, true);
        this.mMotionAnimator = AsyncValueAnimator.ofFloat(0, Float.valueOf(this.mPathMeasure.getLength() * MOTION_PATH_SCALE)).setDuration(2539L).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_1, INTERPOLATOR_PARAM_1, 0.0f, 1.0f));
        this.mAntiMotionAnimator = AsyncValueAnimator.ofFloat(0, Float.valueOf(this.mAntiPathMeasure.getLength())).setDuration(2539L).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_1, INTERPOLATOR_PARAM_1, 0.0f, 1.0f));
        this.mFadeInAnimator = AsyncValueAnimator.ofInt(0, 255).setDuration(306L).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_2, 0.0f, INTERPOLATOR_PARAM_3, 1.0f));
        this.mFadeOutAnimator = AsyncValueAnimator.ofInt(255, 0).setStartDelay(922L).setDuration(567L).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_2, 0.0f, INTERPOLATOR_PARAM_3, 1.0f));
        setBackgroundColor(0);
        setFollowScreenRotation(true);
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected AsyncValueAnimator[] getAnimators() {
        return new AsyncValueAnimator[]{this.mMotionAnimator, this.mAntiMotionAnimator, this.mFadeInAnimator, this.mFadeOutAnimator};
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected WindowManager.LayoutParams getWindowLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.x = ((this.mLeft + this.mRight) - this.mWidth) / 2;
        int i = this.mTop + this.mBottom;
        int i2 = this.mHeight;
        layoutParams.y = (i - i2) / 2;
        layoutParams.width = this.mWidth;
        layoutParams.height = i2;
        layoutParams.format = -2;
        layoutParams.type = 2015;
        layoutParams.gravity = 8388659;
        layoutParams.setTitle("ColorFrontCameraDoublePinholeView");
        layoutParams.flags |= 1816;
        layoutParams.flags &= -16777217;
        layoutParams.privateFlags |= 16;
        return layoutParams;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onDrawFrame(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        canvas.setDrawFilter(new PaintFlagsDrawFilter(0, 3));
        if (isBitmapAvailable(this.mMovingBitmap) && isBitmapAvailable(this.mAntiMovingBitmap)) {
            float fFloatValue = ((Float) animateValue(this.mMotionAnimator)).floatValue();
            if (fFloatValue >= this.mPathMeasure.getLength()) {
                fFloatValue -= this.mPathMeasure.getLength();
            }
            float[] fArr = new float[2];
            this.mPathMeasure.getPosTan(fFloatValue, fArr, null);
            float[] fArr2 = new float[2];
            this.mAntiPathMeasure.getPosTan(((Float) animateValue(this.mAntiMotionAnimator)).floatValue(), fArr2, null);
            this.mPaint.setAlpha(((Integer) animateValue(this.mFadeInAnimator, this.mFadeOutAnimator)).intValue());
            RectF rectF = this.mMotionRectF;
            int i = this.mMotionYRadius;
            float f = i;
            float f2 = i;
            RectF rectF2 = this.mPinholeActualRectF;
            int i2 = this.mPinholeYRadius;
            canvas.drawDoubleRoundRect(rectF, f, f2, rectF2, i2, i2, this.mPaint);
            this.mPaint.setXfermode(this.mPDXferMode);
            Bitmap bitmap = this.mMovingBitmap;
            int i3 = this.mWidth;
            float f3 = (i3 - fArr[0]) - (i3 / 2);
            int i4 = this.mHeight;
            canvas.drawBitmap(bitmap, f3, (i4 - fArr[1]) - (i4 / 2), this.mPaint);
            this.mPaint.setXfermode(null);
            int iSaveLayer = canvas.saveLayer(this.mMotionRectF, this.mPaint);
            RectF rectF3 = this.mMotionRectF;
            int i5 = this.mMotionYRadius;
            float f4 = i5;
            float f5 = i5;
            RectF rectF4 = this.mPinholeActualRectF;
            int i6 = this.mPinholeYRadius;
            canvas.drawDoubleRoundRect(rectF3, f4, f5, rectF4, i6, i6, this.mPaint);
            this.mPaint.setXfermode(this.mPDXferMode);
            Bitmap bitmap2 = this.mAntiMovingBitmap;
            int i7 = this.mWidth;
            float f6 = (i7 - fArr2[0]) - (i7 / 2);
            int i8 = this.mHeight;
            canvas.drawBitmap(bitmap2, f6, (i8 - fArr2[1]) - (i8 / 2), this.mPaint);
            this.mPaint.setXfermode(null);
            canvas.restoreToCount(iSaveLayer);
        }
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onFrontCameraAnimationStop() {
        if (isBitmapAvailable(this.mMovingBitmap)) {
            this.mMovingBitmap.recycle();
        }
        if (isBitmapAvailable(this.mAntiMovingBitmap)) {
            this.mAntiMovingBitmap.recycle();
        }
    }
}
