package com.coloros.systemui.keyguard.frontcamera.view;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimator;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCameraMotorUpAnimView extends ColorBaseFrontCameraAnimView {
    private static final int ANIM_DURATION = 560;
    private static final int INIT_TRANSLATION_Y = 1600;
    private static final int OFFSET = 5;
    private static final float PATH_INTERPOLATOR_PARAM_3 = 0.07f;
    private static final float PATH_INTERPOLATOR_PARAM_4 = 0.89f;
    private static final float SCREEN_ROTATION_IN_ROTATION_270 = 90.0f;
    private static final float SCREEN_ROTATION_IN_ROTATION_90 = 270.0f;
    private static final String TAG = "ColorCameraMotorUpAnimView";
    private static final int TRANSLATION_Y = 3260;
    private AsyncValueAnimator mAnimator;
    private Bitmap mMaskCenter;
    private Bitmap mMaskLeft;
    private Bitmap mMaskRight;
    private int mMaskSideHeight;
    private PorterDuffXfermode mPDXferMode;
    private Paint mPaint;
    private float mTranslationY;
    private Bitmap mViewLeft;
    private Bitmap mViewRight;
    private int mViewRightX;
    private int mViewSideHeight;
    private int mViewSideWidth;
    private Bitmap mViewTop;
    private int mViewTopHeight;
    private int mViewTopWidth;
    private int mViewTopX;

    public ColorCameraMotorUpAnimView(Context context) {
        this(context, null);
    }

    public ColorCameraMotorUpAnimView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorCameraMotorUpAnimView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPaint = new Paint();
        this.mPaint.setFlags(1);
        this.mPDXferMode = new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY);
        this.mTranslationY = 1600.0f;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public void initView(Context context) {
        Resources resources = context.getResources();
        this.mViewLeft = BitmapFactory.decodeResource(resources, R.drawable.kgd_line_left);
        this.mViewRight = BitmapFactory.decodeResource(resources, R.drawable.kgd_line_right);
        this.mViewTop = BitmapFactory.decodeResource(resources, R.drawable.kgd_line_top);
        this.mMaskLeft = BitmapFactory.decodeResource(resources, R.drawable.kgd_mask_left);
        this.mMaskRight = BitmapFactory.decodeResource(resources, R.drawable.kgd_mask_right);
        this.mMaskCenter = BitmapFactory.decodeResource(resources, R.drawable.kgd_mask_center);
        int baseDisplayWidth = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth();
        this.mViewTopX = (int) ((baseDisplayWidth - this.mViewTop.getWidth()) / 2.0f);
        this.mViewRightX = baseDisplayWidth - this.mViewRight.getWidth();
        this.mViewSideWidth = this.mViewLeft.getWidth();
        this.mViewSideHeight = this.mViewLeft.getHeight();
        this.mViewTopWidth = this.mViewTop.getWidth();
        this.mViewTopHeight = this.mViewTop.getHeight();
        this.mMaskSideHeight = this.mMaskLeft.getHeight();
        this.mAnimator = AsyncValueAnimator.ofFloat(Float.valueOf(0.0f), Float.valueOf(1.0f)).setInterpolator(new PathInterpolator(0.0f, 0.0f, PATH_INTERPOLATOR_PARAM_3, PATH_INTERPOLATOR_PARAM_4)).setDuration(560L);
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected AsyncValueAnimator[] getAnimators() {
        return new AsyncValueAnimator[]{this.mAnimator};
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected WindowManager.LayoutParams getWindowLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.format = -2;
        layoutParams.type = 2015;
        layoutParams.setTitle(TAG);
        layoutParams.flags |= 1304;
        layoutParams.flags &= -16777217;
        return layoutParams;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onDrawFrame(Canvas canvas) {
        int rotation = this.mWindowManager.getDefaultDisplay().getRotation();
        if (rotation == 1) {
            float baseDisplayWidth = (int) (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth() / 2.0f);
            canvas.rotate(SCREEN_ROTATION_IN_ROTATION_90, baseDisplayWidth, baseDisplayWidth);
        } else if (rotation == 3) {
            int baseDisplayWidth2 = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth();
            int baseDisplayHeight = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayHeight();
            float f = (int) (baseDisplayWidth2 / 2.0f);
            canvas.rotate(SCREEN_ROTATION_IN_ROTATION_270, f, f);
            canvas.translate(0.0f, baseDisplayWidth2 - baseDisplayHeight);
        }
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        this.mTranslationY = 1600.0f - (((Float) animateValue(this.mAnimator)).floatValue() * 3260.0f);
        float f2 = this.mTranslationY;
        int i = this.mViewSideHeight;
        if (f2 > i) {
            return;
        }
        if (f2 > this.mViewTopHeight && f2 < i) {
            Rect rect = new Rect(0, ((int) f2) + 5, this.mViewSideWidth, (int) Math.min(i, f2 + this.mMaskSideHeight));
            this.mPaint.setXfermode(null);
            canvas.save();
            canvas.clipRect(rect);
            canvas.drawBitmap(this.mViewLeft, 0.0f, 0.0f, this.mPaint);
            this.mPaint.setXfermode(this.mPDXferMode);
            canvas.drawBitmap(this.mMaskLeft, 0.0f, this.mTranslationY, this.mPaint);
            canvas.restore();
            rect.offset(this.mViewRightX, 0);
            this.mPaint.setXfermode(null);
            canvas.save();
            canvas.clipRect(rect);
            canvas.drawBitmap(this.mViewRight, this.mViewRightX, 0.0f, this.mPaint);
            this.mPaint.setXfermode(this.mPDXferMode);
            canvas.drawBitmap(this.mMaskRight, this.mViewRightX, this.mTranslationY, this.mPaint);
            canvas.restore();
            return;
        }
        float f3 = this.mTranslationY;
        int iMax = (int) Math.max(f3, Math.max(5.0f + f3, 0.0f));
        Rect rect2 = new Rect(0, iMax, this.mViewSideWidth, (int) Math.min(this.mViewSideHeight, this.mTranslationY + this.mMaskSideHeight));
        this.mPaint.setXfermode(null);
        canvas.save();
        canvas.clipRect(rect2);
        canvas.drawBitmap(this.mViewLeft, 0.0f, 0.0f, this.mPaint);
        this.mPaint.setXfermode(this.mPDXferMode);
        canvas.drawBitmap(this.mMaskLeft, 0.0f, this.mTranslationY, this.mPaint);
        canvas.restore();
        rect2.offset(this.mViewRightX, 0);
        this.mPaint.setXfermode(null);
        canvas.save();
        canvas.clipRect(rect2);
        canvas.drawBitmap(this.mViewRight, this.mViewRightX, 0.0f, this.mPaint);
        this.mPaint.setXfermode(this.mPDXferMode);
        canvas.drawBitmap(this.mMaskRight, this.mViewRightX, this.mTranslationY, this.mPaint);
        canvas.restore();
        int iMin = (int) Math.min(this.mViewTopHeight, this.mTranslationY + this.mMaskSideHeight);
        int i2 = this.mViewTopX;
        Rect rect3 = new Rect(i2, iMax, this.mViewTopWidth + i2, iMin);
        this.mPaint.setXfermode(null);
        canvas.save();
        canvas.clipRect(rect3);
        canvas.drawBitmap(this.mViewTop, this.mViewTopX, 0.0f, this.mPaint);
        this.mPaint.setXfermode(this.mPDXferMode);
        canvas.drawBitmap(this.mMaskCenter, this.mViewTopX, this.mTranslationY, this.mPaint);
    }
}
