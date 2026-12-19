package com.coloros.systemui.aod.aodclock.off.widget;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import com.android.systemui.R;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCurvedDisplayView extends View {
    public static final String BLUE = "blue";
    private static final int FADE_OUT_ALPHA_END = 0;
    private static final int FADE_OUT_ALPHA_START = 255;
    private static final int MASK_MOVE_START = 0;
    private static final float NOTIFICATION_FADEOUT_BEZIER_CONTROL_ONE_X = 0.5f;
    private static final float NOTIFICATION_FADEOUT_BEZIER_CONTROL_ONE_Y = 0.0f;
    private static final float NOTIFICATION_FADEOUT_BEZIER_CONTROL_TWO_X = 0.85f;
    private static final float NOTIFICATION_FADEOUT_BEZIER_CONTROL_TWO_Y = 1.0f;
    private static final int NOTIFICATION_FADE_OUT_DELAY = 1800;
    private static final int NOTIFICATION_FADE_OUT_DURATION = 2200;
    private static final float NOTIFICATION_MASK_BEZIER_CONTROL_ONE_X = 0.37f;
    private static final float NOTIFICATION_MASK_BEZIER_CONTROL_ONE_Y = 0.37f;
    private static final float NOTIFICATION_MASK_BEZIER_CONTROL_TWO_X = 0.16f;
    private static final float NOTIFICATION_MASK_BEZIER_CONTROL_TWO_Y = 0.77f;
    private static final int NOTIFICATION_MASK_MOVE_DURATION = 4000;
    private static final int NOTIFICATION_MASK_MOVE_END = 3200;
    private static final int NOTIFICATION_MASK_MOVE_START = 0;
    private static final int NUM_0 = 0;
    private static final int NUM_1 = 1;
    private static final int NUM_2 = 2;
    private static final int NUM_3 = 3;
    private static final int NUM_4 = 4;
    private static final int NUM_MINUS_1 = -1;
    public static final String ORANGE = "orange";
    public static final String RED = "red";
    private int mAnimRepeatCount;
    private String mColor;
    private int[] mEdgeIds;
    private int mNotificationOffsetY;
    private int mNotificationPositionY;
    private PorterDuffXfermode mPDXferMode;
    private Paint mPaint;
    private float mScaleHeight;
    private float mScaleWidth;
    private int mScreenHeight;
    private int mScreenWidth;
    private Bitmap mViewBottom;
    private int mViewBottomY;
    private Bitmap mViewLeft;
    private Bitmap mViewMask;
    private Bitmap mViewRight;
    private int mViewRightX;
    private Bitmap mViewTop;
    private int mViewTopX;

    static /* synthetic */ int access$008(ColorCurvedDisplayView colorCurvedDisplayView) {
        int i = colorCurvedDisplayView.mAnimRepeatCount;
        colorCurvedDisplayView.mAnimRepeatCount = i + 1;
        return i;
    }

    public ColorCurvedDisplayView(Context context, String str) {
        super(context);
        this.mAnimRepeatCount = 0;
        this.mScaleWidth = 1.0f;
        this.mScaleHeight = 1.0f;
        setAlpha(1.0f);
        Point point = new Point();
        ((WindowManager) context.getSystemService("window")).getDefaultDisplay().getRealSize(point);
        this.mScreenWidth = Math.min(point.x, point.y);
        this.mScreenHeight = Math.max(point.x, point.y);
        this.mColor = str;
        if (this.mColor == null) {
            this.mColor = "red";
        }
        this.mPaint = new Paint(1);
        this.mPDXferMode = new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY);
        initResource(context);
    }

    private void initResource(Context context) {
        int iIntValue;
        Resources resources = context.getResources();
        HashMap map = new HashMap();
        map.put("red", Integer.valueOf(R.array.color_curved_display_pic_names_blue_purple));
        map.put("blue", Integer.valueOf(R.array.color_curved_display_pic_names_blue_green));
        map.put("orange", Integer.valueOf(R.array.color_curved_display_pic_names_orange));
        if (this.mColor.equals("red")) {
            iIntValue = ((Integer) map.get("red")).intValue();
        } else if (this.mColor.equals("blue")) {
            iIntValue = ((Integer) map.get("blue")).intValue();
        } else if (this.mColor.equals("orange")) {
            iIntValue = ((Integer) map.get("orange")).intValue();
        } else {
            iIntValue = ((Integer) map.get("red")).intValue();
        }
        TypedArray typedArrayObtainTypedArray = getResources().obtainTypedArray(iIntValue);
        this.mEdgeIds = new int[4];
        for (int i = 0; i < 4; i++) {
            this.mEdgeIds[i] = typedArrayObtainTypedArray.getResourceId(i, -1);
        }
        typedArrayObtainTypedArray.recycle();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        this.mViewTop = BitmapFactory.decodeResource(resources, this.mEdgeIds[0], options);
        this.mViewBottom = BitmapFactory.decodeResource(resources, this.mEdgeIds[1], options);
        this.mViewLeft = BitmapFactory.decodeResource(resources, this.mEdgeIds[2], options);
        this.mViewRight = BitmapFactory.decodeResource(resources, this.mEdgeIds[3], options);
        this.mScaleHeight = (this.mScreenHeight * 1.0f) / this.mViewLeft.getHeight();
        this.mScaleWidth = (this.mScreenWidth * 1.0f) / ((this.mViewLeft.getWidth() + this.mViewRight.getWidth()) + this.mViewBottom.getWidth());
        this.mViewLeft = convertBitmap(this.mViewLeft);
        this.mViewRight = convertBitmap(this.mViewRight);
        this.mViewTop = convertBitmap(this.mViewTop);
        this.mViewBottom = convertBitmap(this.mViewBottom);
        this.mViewMask = BitmapFactory.decodeResource(resources, R.drawable.color_curved_display_mask_notify);
        this.mViewRightX = this.mScreenWidth - this.mViewRight.getWidth();
        this.mViewBottomY = this.mScreenHeight - this.mViewBottom.getHeight();
        this.mViewTopX = (this.mScreenWidth - this.mViewTop.getWidth()) / 2;
    }

    private Bitmap convertBitmap(Bitmap bitmap) {
        if (this.mScaleHeight == 1.0f) {
            return bitmap;
        }
        try {
            Matrix matrix = new Matrix();
            matrix.postScale(this.mScaleWidth, this.mScaleHeight);
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (bitmapCreateBitmap != null) {
                bitmap.recycle();
            }
            return bitmapCreateBitmap;
        } catch (Exception unused) {
            return bitmap;
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.mScreenWidth + this.mScreenHeight);
        valueAnimatorOfInt.setDuration(4000L);
        valueAnimatorOfInt.setInterpolator(new PathInterpolator(0.37f, 0.37f, NOTIFICATION_MASK_BEZIER_CONTROL_TWO_X, NOTIFICATION_MASK_BEZIER_CONTROL_TWO_Y));
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.aod.aodclock.off.widget.-$$Lambda$ColorCurvedDisplayView$MlKQ8267kKk1xt3cf6ZtdLwxdsg
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$onAttachedToWindow$0$ColorCurvedDisplayView(valueAnimator);
            }
        });
        ValueAnimator valueAnimatorOfInt2 = ValueAnimator.ofInt(255, 0);
        valueAnimatorOfInt2.setInterpolator(new PathInterpolator(0.5f, 0.0f, NOTIFICATION_FADEOUT_BEZIER_CONTROL_TWO_X, 1.0f));
        valueAnimatorOfInt2.setDuration(2200L);
        valueAnimatorOfInt2.setStartDelay(1800L);
        valueAnimatorOfInt2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.aod.aodclock.off.widget.-$$Lambda$ColorCurvedDisplayView$SU4szPvrAlDioZltDc5a15WFiok
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$onAttachedToWindow$1$ColorCurvedDisplayView(valueAnimator);
            }
        });
        final AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(valueAnimatorOfInt).with(valueAnimatorOfInt2);
        animatorSet.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.aod.aodclock.off.widget.ColorCurvedDisplayView.1
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (ColorCurvedDisplayView.this.mAnimRepeatCount < 1) {
                    animatorSet.start();
                } else {
                    animatorSet.cancel();
                }
                ColorCurvedDisplayView.access$008(ColorCurvedDisplayView.this);
            }
        });
        animatorSet.start();
    }

    public /* synthetic */ void lambda$onAttachedToWindow$0$ColorCurvedDisplayView(ValueAnimator valueAnimator) {
        int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        this.mNotificationPositionY = this.mScreenHeight - iIntValue;
        this.mNotificationOffsetY = iIntValue;
        invalidate();
    }

    public /* synthetic */ void lambda$onAttachedToWindow$1$ColorCurvedDisplayView(ValueAnimator valueAnimator) {
        this.mPaint.setAlpha(((Integer) valueAnimator.getAnimatedValue()).intValue());
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Bitmap bitmap = this.mViewTop;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.mViewTop.recycle();
            this.mViewTop = null;
        }
        Bitmap bitmap2 = this.mViewBottom;
        if (bitmap2 != null && !bitmap2.isRecycled()) {
            this.mViewBottom.recycle();
            this.mViewTop = null;
        }
        Bitmap bitmap3 = this.mViewLeft;
        if (bitmap3 != null && !bitmap3.isRecycled()) {
            this.mViewLeft.recycle();
            this.mViewTop = null;
        }
        Bitmap bitmap4 = this.mViewRight;
        if (bitmap4 != null && !bitmap4.isRecycled()) {
            this.mViewRight.recycle();
            this.mViewTop = null;
        }
        Bitmap bitmap5 = this.mViewMask;
        if (bitmap5 == null || bitmap5.isRecycled()) {
            return;
        }
        this.mViewMask.recycle();
        this.mViewMask = null;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int iSaveLayer = canvas.saveLayer(0.0f, 0.0f, getWidth(), getHeight(), null, 31);
        Rect rect = new Rect(0, this.mNotificationPositionY, this.mScreenWidth, this.mScreenHeight);
        this.mPaint.setXfermode(null);
        canvas.clipRect(rect);
        float height = this.mScreenHeight - this.mViewLeft.getHeight();
        canvas.drawBitmap(this.mViewLeft, 0.0f, height, this.mPaint);
        canvas.drawBitmap(this.mViewRight, this.mViewRightX, height, this.mPaint);
        canvas.drawBitmap(this.mViewBottom, this.mViewTopX, this.mViewBottomY, this.mPaint);
        canvas.drawBitmap(this.mViewTop, this.mViewTopX, 0.0f, this.mPaint);
        this.mPaint.setXfermode(this.mPDXferMode);
        canvas.drawBitmap(this.mViewMask, new Rect(0, 0, 1, this.mScreenHeight), new Rect(0, this.mNotificationPositionY, this.mScreenWidth, this.mScreenHeight), this.mPaint);
        canvas.restoreToCount(iSaveLayer);
    }
}
