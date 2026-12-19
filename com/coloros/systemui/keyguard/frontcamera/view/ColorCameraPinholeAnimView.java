package com.coloros.systemui.keyguard.frontcamera.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import com.android.systemui.R;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimator;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCameraPinholeAnimView extends ColorBaseFrontCameraAnimView {
    private static final int CAMERA_DOUBLE_PINHOLE_ALPHA_MAX = 255;
    private static final int CAMERA_PINHOLE_ANIM_DURATION = 900;
    private static final float CAMERA_PINHOLE_BLUE_ANIM_ROTATION = 360.0f;
    private static final int CAMERA_PINHOLE_COLOR_ANIM_DURATION = 350;
    private static final int CAMERA_PINHOLE_COLOR_ANIM_START_DELAY = 330;
    private static final float CAMERA_PINHOLE_CYAN_ANIM_ROTATION = 540.0f;
    private static final int CAMERA_PINHOLE_FADEIN_ANIM_DURATION = 483;
    private static final int CAMERA_PINHOLE_FADEOUT_ANIM_DURATION = 267;
    private static final int CAMERA_PINHOLE_FADEOUT_ANIM_START_DELAY = 633;
    private static final float DEFAULT_PINHOLE_SIZE = 63.0f;
    private static final float INTERPOLATOR_PARAM_1 = 0.3f;
    private static final float INTERPOLATOR_PARAM_2 = 0.27f;
    private static final float INTERPOLATOR_PARAM_3 = 0.34f;
    private static final float INTERPOLATOR_PARAM_4 = 0.17f;
    private static final float INTERPOLATOR_PARAM_5 = 0.2f;
    private static final String TAG = "ColorCameraPinholeAnimView";
    private Bitmap mBlueBitmap;
    private AsyncValueAnimator mBlueRotationAnimator;
    private AsyncValueAnimator mColorAnimator;
    private Bitmap mCyanBitmap;
    private AsyncValueAnimator mCyanRotationAnimator;
    private AsyncValueAnimator mFadeInAnimator;
    private AsyncValueAnimator mFadeOutAnimator;
    private Paint mPaint;
    private int mPinholeSize;
    private float mPinholeStableSize;
    private int mSize;

    public ColorCameraPinholeAnimView(Context context) {
        super(context);
        this.mPinholeSize = 63;
    }

    public ColorCameraPinholeAnimView(Context context, boolean z) {
        super(context, z);
        this.mPinholeSize = 63;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public void initView(Context context) {
        KgdLogUtil.normal(TAG, "initView");
        initPositionParamsIfNeed();
        this.mPinholeSize = this.mRight - this.mLeft;
        this.mPinholeStableSize = this.mPinholeSize;
        float displayChangeProportion = ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion();
        this.mLeft = (int) (this.mLeft * displayChangeProportion);
        this.mTop = (int) (this.mTop * displayChangeProportion);
        this.mPinholeSize = (int) (this.mPinholeSize * displayChangeProportion);
        this.mPaint = new Paint(1);
        this.mCyanBitmap = getBitmap(context, R.drawable.kgd_pinhole_anim_cyan);
        this.mBlueBitmap = getBitmap(context, R.drawable.kgd_pinhole_anim_blue);
        this.mSize = this.mCyanBitmap.getWidth();
        this.mCyanRotationAnimator = AsyncValueAnimator.ofFloat(0, Float.valueOf(CAMERA_PINHOLE_CYAN_ANIM_ROTATION)).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_4, INTERPOLATOR_PARAM_4, 0.3f, 1.0f)).setDuration(900L);
        this.mBlueRotationAnimator = AsyncValueAnimator.ofFloat(0, Float.valueOf(CAMERA_PINHOLE_BLUE_ANIM_ROTATION)).setInterpolator(new PathInterpolator(INTERPOLATOR_PARAM_4, INTERPOLATOR_PARAM_4, 0.2f, 1.0f)).setDuration(900L);
        this.mFadeInAnimator = AsyncValueAnimator.ofInt(0, 255).setInterpolator(new PathInterpolator(0.3f, 0.0f, INTERPOLATOR_PARAM_2, 1.0f)).setDuration(483L);
        this.mFadeOutAnimator = AsyncValueAnimator.ofInt(255, 0).setInterpolator(new PathInterpolator(0.3f, 0.0f, INTERPOLATOR_PARAM_3, 1.0f)).setStartDelay(633L).setDuration(267L);
        this.mColorAnimator = AsyncValueAnimator.ofArgb(-1, 0).setInterpolator(new LinearInterpolator()).setStartDelay(330L).setDuration(350L);
        setFollowScreenRotation(true);
    }

    private Bitmap getBitmap(Context context, int i) {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(context.getResources(), i);
        if (this.mPinholeStableSize == DEFAULT_PINHOLE_SIZE) {
            return bitmapDecodeResource;
        }
        float displayChangeProportion = ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion();
        if (displayChangeProportion <= 0.0f) {
            displayChangeProportion = 1.0f;
        }
        float f = this.mPinholeStableSize / DEFAULT_PINHOLE_SIZE;
        if (f <= 0.0f) {
            f = 1.0f;
        }
        KgdLogUtil.normal(TAG, "updateBitmapSize, displayChangeProportion=" + displayChangeProportion + ",pinholeSizeProportion=" + f);
        Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeResource, (int) (((float) bitmapDecodeResource.getWidth()) * f * displayChangeProportion), (int) (((float) bitmapDecodeResource.getHeight()) * f * displayChangeProportion), true);
        bitmapDecodeResource.recycle();
        return bitmapCreateScaledBitmap;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected WindowManager.LayoutParams getWindowLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.x = this.mLeft - ((this.mSize - this.mPinholeSize) / 2);
        int i = this.mTop;
        int i2 = this.mSize;
        layoutParams.y = i - ((i2 - this.mPinholeSize) / 2);
        layoutParams.width = i2;
        layoutParams.height = i2;
        layoutParams.format = -2;
        layoutParams.type = 2015;
        layoutParams.gravity = 8388659;
        layoutParams.setTitle("ColorFrontCameraPinholeView");
        layoutParams.flags |= 1816;
        layoutParams.flags &= -16777217;
        layoutParams.privateFlags |= 16;
        return layoutParams;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected AsyncValueAnimator[] getAnimators() {
        return new AsyncValueAnimator[]{this.mCyanRotationAnimator, this.mBlueRotationAnimator, this.mFadeInAnimator, this.mFadeOutAnimator, this.mColorAnimator};
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).updateCircleProgressAnimation(false);
        }
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).updateCircleProgressAnimation(true);
        }
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onDrawFrame(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        if (isBitmapAvailable(this.mCyanBitmap) && isBitmapAvailable(this.mBlueBitmap)) {
            float fFloatValue = ((Float) animateValue(this.mCyanRotationAnimator)).floatValue();
            float fFloatValue2 = ((Float) animateValue(this.mBlueRotationAnimator)).floatValue();
            int iIntValue = ((Integer) animateValue(this.mColorAnimator)).intValue();
            this.mPaint.setAlpha(((Integer) animateValue(this.mFadeInAnimator, this.mFadeOutAnimator)).intValue());
            this.mPaint.setColorFilter(new PorterDuffColorFilter(iIntValue, PorterDuff.Mode.SRC_ATOP));
            Matrix matrix = new Matrix();
            int i = this.mSize;
            matrix.postRotate(fFloatValue, i / 2, i / 2);
            canvas.drawBitmap(this.mCyanBitmap, matrix, this.mPaint);
            Matrix matrix2 = new Matrix();
            int i2 = this.mSize;
            matrix2.postRotate(fFloatValue2, i2 / 2, i2 / 2);
            canvas.drawBitmap(this.mBlueBitmap, matrix2, this.mPaint);
        }
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onFrontCameraAnimationStop() {
        if (isBitmapAvailable(this.mCyanBitmap)) {
            this.mCyanBitmap.recycle();
        }
        if (isBitmapAvailable(this.mBlueBitmap)) {
            this.mBlueBitmap.recycle();
        }
    }
}
