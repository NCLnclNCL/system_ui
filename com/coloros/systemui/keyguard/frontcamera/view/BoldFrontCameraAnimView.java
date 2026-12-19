package com.coloros.systemui.keyguard.frontcamera.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.view.SurfaceHolder;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import androidx.core.view.ViewCompat;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimator;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class BoldFrontCameraAnimView extends ColorBaseFrontCameraAnimView {
    private static final int CAMERA_BOLD_FADEIN_ANIM = 180;
    private static final int CAMERA_BOLD_FADEOUT_ANIM = 100;
    private static final int CAMERA_BOLD_FADEOUT_ANIM_DELAY = 150;
    private static final int CAMERA_PINHOLE_ALPHA_MAX = 255;
    private static final float INTERPOLATOR_PARAM_0_33 = 0.33f;
    private static final float INTERPOLATOR_PARAM_0_67 = 0.67f;
    private static final String TAG = "BoldFrontCameraAnimView";
    private ColorBaseFrontCameraAnimView mAnimView;
    private Paint mBlackPaint;
    private AsyncValueAnimator mBoldExpandAnimator;
    private AsyncValueAnimator mBoldShrinkAnimator;
    private Method mDrawFrameMethod;
    private AsyncValueAnimator mFadeInAlphaAnimator;
    private int mPinholeRealHeight;
    private int mPinholeRealWidth;

    public BoldFrontCameraAnimView(Context context, ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView) {
        super(context);
        this.mAnimView = colorBaseFrontCameraAnimView;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView, android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        super.surfaceCreated(surfaceHolder);
        ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView = this.mAnimView;
        if (colorBaseFrontCameraAnimView != null) {
            colorBaseFrontCameraAnimView.setAsyncValueAnimatorManager(getAsyncValueAnimatorManager());
        }
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public void initView(Context context) {
        if (this.mAnimView == null) {
            return;
        }
        setStayOnWhenDrawEnd(true);
        this.mBlackPaint = new Paint(1);
        this.mBlackPaint.setColor(ViewCompat.MEASURED_STATE_MASK);
        initPositionParamsIfNeed();
        this.mPinholeRealWidth = this.mRight - this.mLeft;
        this.mPinholeRealHeight = this.mBottom - this.mTop;
        this.mAnimView.updateViewSize(this.mLeft - this.mExpandSize, this.mTop - this.mExpandSize, this.mRight + this.mExpandSize, this.mBottom + this.mExpandSize);
        this.mAnimView.initView(context);
        PathInterpolator pathInterpolator = new PathInterpolator(INTERPOLATOR_PARAM_0_33, 0.0f, INTERPOLATOR_PARAM_0_67, 1.0f);
        this.mBoldExpandAnimator = AsyncValueAnimator.ofInt(0, Integer.valueOf(this.mExpandSize)).setDuration(180L).setInterpolator(pathInterpolator);
        this.mFadeInAlphaAnimator = AsyncValueAnimator.ofFloat(Float.valueOf(0.0f), Float.valueOf(1.0f)).setDuration(180L).setInterpolator(pathInterpolator);
        setFollowScreenRotation(true);
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public AsyncValueAnimator[] getAnimators() {
        if (this.mAnimView == null) {
            return null;
        }
        if (this.mIsFadingOut) {
            return new AsyncValueAnimator[]{this.mBoldShrinkAnimator};
        }
        ArrayList arrayList = new ArrayList(Arrays.asList(this.mAnimView.getAnimators()));
        arrayList.add(this.mFadeInAlphaAnimator);
        arrayList.add(this.mBoldExpandAnimator);
        return (AsyncValueAnimator[]) arrayList.toArray(new AsyncValueAnimator[0]);
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public WindowManager.LayoutParams getWindowLayoutParams() {
        ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView = this.mAnimView;
        if (colorBaseFrontCameraAnimView != null) {
            return colorBaseFrontCameraAnimView.getWindowLayoutParams();
        }
        return null;
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onDrawFrame(Canvas canvas) {
        int iIntValue = ((Integer) animateValue(this.mIsFadingOut ? this.mBoldShrinkAnimator : this.mBoldExpandAnimator)).intValue();
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        canvas.setDrawFilter(new PaintFlagsDrawFilter(0, 3));
        RectF rectF = new RectF(((canvas.getWidth() - this.mPinholeRealWidth) / 2) - iIntValue, ((canvas.getHeight() - this.mPinholeRealHeight) / 2) - iIntValue, ((canvas.getWidth() + this.mPinholeRealWidth) / 2) + iIntValue, ((canvas.getHeight() + this.mPinholeRealHeight) / 2) + iIntValue);
        int i = (this.mPinholeRealHeight + (iIntValue * 2)) / 2;
        if (this.mIsFadingOut) {
            float f = i;
            canvas.drawRoundRect(rectF, f, f, this.mBlackPaint);
            return;
        }
        this.mBlackPaint.setAlpha((int) (((Float) animateValue(this.mFadeInAlphaAnimator)).floatValue() * 255.0f));
        float f2 = i;
        canvas.drawRoundRect(rectF, f2, f2, this.mBlackPaint);
        int iSaveLayer = canvas.saveLayer(null, null);
        doDrawFrame(canvas);
        canvas.restoreToCount(iSaveLayer);
    }

    private void doDrawFrame(Canvas canvas) {
        if (this.mDrawFrameMethod == null) {
            this.mDrawFrameMethod = getDrawFrameMethod();
        }
        try {
            if (this.mDrawFrameMethod == null || this.mAnimView == null) {
                return;
            }
            this.mDrawFrameMethod.invoke(this.mAnimView, canvas);
        } catch (IllegalAccessException unused) {
            KgdLogUtil.normal(TAG, "doDrawFrame illegal access");
        } catch (InvocationTargetException unused2) {
            KgdLogUtil.normal(TAG, "doDrawFrame invocation target");
        }
    }

    private Method getDrawFrameMethod() {
        try {
            if (this.mAnimView != null) {
                return this.mAnimView.getClass().getDeclaredMethod("onDrawFrame", Canvas.class);
            }
            return null;
        } catch (NoSuchMethodException unused) {
            KgdLogUtil.normal(TAG, "expandPinholeSize no such method");
            return null;
        }
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    public void cancelAnimation() {
        stopAnimation();
        this.mIsFadingOut = true;
        this.mBoldShrinkAnimator = AsyncValueAnimator.ofInt(Integer.valueOf(this.mExpandSize), 0).setStartDelay(150L).setDuration(100L);
        this.mWorkHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.view.-$$Lambda$BoldFrontCameraAnimView$2vcc8L6j6ojpNhX3bAWYo6VW8kE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$cancelAnimation$0$BoldFrontCameraAnimView();
            }
        });
    }

    public /* synthetic */ void lambda$cancelAnimation$0$BoldFrontCameraAnimView() {
        startAnimation();
    }

    @Override // com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView
    protected void onFrontCameraAnimationStop() {
        ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView = this.mAnimView;
        if (colorBaseFrontCameraAnimView != null) {
            colorBaseFrontCameraAnimView.notifyAnimationStop();
        }
    }
}
