package com.coloros.systemui.statusbar.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.EmbossMaskFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.TextView;
import androidx.annotation.IntRange;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class OppoSecurePaymentIconView extends View implements DarkIconDispatcher.DarkReceiver {
    private static final int ALPHA_FULLY_OPAQUE = 255;
    private static final int ALPHA_HALF_TRANSPARENT = 178;
    private static final float ANIMATION_ROTATION_SCALE = 2.0f;
    private static final int CIRCLE_STROKE_WIDTH = 3;
    private static final long DURATION_CHECKED_SHOW_RESULT = 200;
    private static final int INIT_LARGE_RADIAN_LENGTH = 140;
    private static final int INIT_LARGE_RADIAN_START = 110;
    private static final long INIT_SMALL_RADIAN_START = 170;
    private static final long LARGE_TIME = 600;
    private static final int MODE_DETECTED_NO_RISK = 3;
    private static final int MODE_DETECTED_RISK = 2;
    private static final int MODE_DETECTING_START = 1;
    private static final int MODE_NORMAL = 0;
    private static final long ROTATE_SCALE = 720;
    private static final long ROTATE_TIME = 1200;
    private static final int ROTATION_HALF_CIRCLE = 180;
    private static final float SCALE_ONE = 1.0f;
    private static final float SCALE_ZERO = 0.0f;
    public static final int STATE_NONE = 0;
    public static final int STATE_RISK = 1;
    private static final String TAG = "SecurePaymentIconView";
    private int mAnimationTextId;
    private CallBack mCallBack;
    private int mCircleAlpha;
    private ValueAnimator mCircleFadeAnimator;
    private Drawable mContentDrawable;
    private float mDarkIntensity;
    private int mDiameter;
    private boolean mDoCircleFadeAnimation;
    private boolean mDoCircleRotateAnimation;
    private boolean mDoRiskRecoveryAnimation;
    private Drawable mFillingRiskDrawable;
    private Drawable mFillingSafeDrawable;
    private int mHeight;
    private int mIconTint;
    private int mMode;
    private float mNoRiskSymbolScale;
    private Paint mPaint;
    private int mPaintColor;
    private Path mPath;
    private final Interpolator mPathInterpolator;
    private RectF mRectF;
    private int mRiskDetection;
    private float mRiskSymbolScale;
    private float mRotateAngle;
    private float mRotateRadian;
    private float mRotationX;
    private float mRotationY;
    private int mShieldAlpha;
    private Drawable mShieldDrawable;
    private long mStartTime;
    private ValueAnimator mSymbolScaleAnimator;
    private TextView mSyncAnimationTextView;
    private int mSyncAnimationTextVisible;
    private final Rect mTintArea;
    private int mWidth;

    public interface CallBack {
        void onAnimationClear();

        void onAnimationEnd();
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        boolean z = (i == this.mIconTint && f == this.mDarkIntensity && this.mTintArea.equals(rect)) ? false : true;
        this.mIconTint = i;
        this.mDarkIntensity = f;
        this.mTintArea.set(rect);
        if (z) {
            isAttachedToWindow();
        }
    }

    public OppoSecurePaymentIconView(Context context) {
        this(context, null);
    }

    public OppoSecurePaymentIconView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OppoSecurePaymentIconView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public OppoSecurePaymentIconView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mPathInterpolator = new PathInterpolator(0.2f, 0.0f, 0.3f, 1.0f);
        this.mTintArea = new Rect();
        this.mMode = 0;
        this.mIconTint = -1;
        this.mDiameter = 19;
        this.mRotateRadian = 0.0f;
        this.mRotateAngle = 0.0f;
        this.mDoCircleRotateAnimation = false;
        this.mDoCircleFadeAnimation = false;
        this.mDoRiskRecoveryAnimation = false;
        this.mCircleAlpha = 255;
        this.mRiskSymbolScale = 0.0f;
        this.mNoRiskSymbolScale = 0.0f;
        this.mShieldAlpha = ALPHA_HALF_TRANSPARENT;
        this.mAnimationTextId = 0;
        this.mSyncAnimationTextVisible = 8;
        this.mRiskDetection = 0;
        init();
    }

    private void init() {
        int i = this.mDiameter;
        float f = 3;
        this.mRectF = new RectF(f, f, i - 3, i - 3);
        float f2 = 0;
        this.mRotationX = ((i + 0) / ANIMATION_ROTATION_SCALE) + f2;
        this.mRotationY = ((i - 0) / ANIMATION_ROTATION_SCALE) + f2;
        this.mPath = new Path();
        this.mPaint = new Paint();
        float f3 = this.mRotationX;
        this.mPaint.setMaskFilter(new EmbossMaskFilter(new float[]{f3, f3, 200.0f}, 0.7f, 5.0f, ANIMATION_ROTATION_SCALE));
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeWidth(3.0f);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
        this.mShieldDrawable = getContext().getDrawable(R.drawable.stat_high_light_payment_outline);
        this.mFillingSafeDrawable = getContext().getDrawable(R.drawable.stat_high_light_payment_safe);
        this.mFillingRiskDrawable = getContext().getDrawable(R.drawable.stat_high_light_payment_risk);
        this.mContentDrawable = getContext().getDrawable(R.drawable.stat_high_light_payment_icon_symbol);
        this.mHeight = this.mShieldDrawable.getIntrinsicHeight();
        this.mWidth = this.mShieldDrawable.getIntrinsicWidth();
        initCheckedAnimation();
    }

    public void setSyncAnimationView(TextView textView) {
        this.mSyncAnimationTextView = textView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSyncAnimationTextView(float f) {
        TextView textView = this.mSyncAnimationTextView;
        if (textView != null) {
            textView.setAlpha(f);
        }
    }

    public void setSyncAnimationTextViewText(int i) {
        int i2;
        this.mAnimationTextId = i;
        TextView textView = this.mSyncAnimationTextView;
        if (textView == null || (i2 = this.mAnimationTextId) == 0) {
            return;
        }
        textView.setText(i2);
    }

    public void updateTextResources() {
        setSyncAnimationTextViewText(this.mAnimationTextId);
    }

    public void setSyncAnimationTextViewVisibility(int i) {
        TextView textView = this.mSyncAnimationTextView;
        if (textView == null || this.mSyncAnimationTextVisible == i) {
            return;
        }
        this.mSyncAnimationTextVisible = i;
        textView.setVisibility(i);
    }

    public void startDetectingAnimation() {
        this.mStartTime = System.currentTimeMillis();
        this.mCircleAlpha = 255;
        this.mShieldAlpha = ALPHA_HALF_TRANSPARENT;
        this.mMode = 1;
        this.mDoCircleRotateAnimation = true;
        setSyncAnimationTextViewText(R.string.oppo_secure_payment_start_checking);
        setSyncAnimationTextViewVisibility(0);
        invalidate();
    }

    private void initCheckedAnimation() {
        this.mSymbolScaleAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mSymbolScaleAnimator.setDuration(200L);
        this.mSymbolScaleAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mSymbolScaleAnimator onAnimationStart");
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mSymbolScaleAnimator onAnimationEnd 22 mMode=" + OppoSecurePaymentIconView.this.mMode + ", mDoRiskRecoveryAnimation=" + OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation);
                if (OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation) {
                    OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation = false;
                    OppoSecurePaymentIconView.this.mMode = 3;
                    OppoSecurePaymentIconView.this.setSyncAnimationTextViewText(R.string.oppo_secure_payment_checked_safe);
                }
                if (OppoSecurePaymentIconView.this.mCallBack != null && OppoSecurePaymentIconView.this.mMode == 3) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "callback onAnimationEnd mMode=" + OppoSecurePaymentIconView.this.mMode);
                    OppoSecurePaymentIconView.this.mCallBack.onAnimationEnd();
                }
                OppoSecurePaymentIconView.this.postInvalidate();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "onAnimationCancel");
                if (OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation) {
                    OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation = false;
                    OppoSecurePaymentIconView.this.mMode = 3;
                    OppoSecurePaymentIconView.this.setSyncAnimationTextViewText(R.string.oppo_secure_payment_checked_safe);
                }
                OppoSecurePaymentIconView.this.postInvalidate();
            }
        });
        this.mSymbolScaleAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mSymbolScaleAnimator onAnimationUpdate value=" + fFloatValue);
                if (OppoSecurePaymentIconView.this.mDoRiskRecoveryAnimation) {
                    OppoSecurePaymentIconView.this.mNoRiskSymbolScale = fFloatValue;
                } else if (OppoSecurePaymentIconView.this.mMode == 2) {
                    OppoSecurePaymentIconView.this.mRiskSymbolScale = fFloatValue;
                } else if (OppoSecurePaymentIconView.this.mMode == 3) {
                    OppoSecurePaymentIconView.this.mNoRiskSymbolScale = fFloatValue;
                }
                OppoSecurePaymentIconView.this.updateSyncAnimationTextView(fFloatValue);
                OppoSecurePaymentIconView.this.postInvalidate();
            }
        });
        this.mCircleFadeAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
        this.mCircleFadeAnimator.setDuration(200L);
        this.mCircleFadeAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mCircleFadeAnimator onAnimationStart");
                OppoSecurePaymentIconView.this.mDoCircleFadeAnimation = true;
                OppoSecurePaymentIconView.this.mDoCircleRotateAnimation = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mCircleFadeAnimator onAnimationEnd");
                OppoSecurePaymentIconView.this.mDoCircleFadeAnimation = false;
                if (OppoSecurePaymentIconView.this.mMode == 2) {
                    OppoSecurePaymentIconView.this.setSyncAnimationTextViewText(R.string.oppo_secure_payment_checked_unsafe);
                } else {
                    OppoSecurePaymentIconView.this.setSyncAnimationTextViewText(R.string.oppo_secure_payment_checked_safe);
                }
                OppoSecurePaymentIconView.this.mSymbolScaleAnimator.start();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "onAnimationCancel");
                OppoSecurePaymentIconView.this.mDoCircleFadeAnimation = false;
                OppoSecurePaymentIconView.this.mCircleAlpha = 0;
                OppoSecurePaymentIconView.this.mShieldAlpha = 255;
            }
        });
        this.mCircleFadeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentIconView.TAG, "mCircleFadeAnimator onAnimationUpdate value=" + fFloatValue);
                OppoSecurePaymentIconView.this.mCircleAlpha = (int) (((float) 255) * fFloatValue);
                OppoSecurePaymentIconView.this.mShieldAlpha = ((int) ((1.0f - fFloatValue) * 77.0f)) + OppoSecurePaymentIconView.ALPHA_HALF_TRANSPARENT;
                OppoSecurePaymentIconView.this.updateSyncAnimationTextView(fFloatValue);
                OppoSecurePaymentIconView.this.postInvalidate();
            }
        });
    }

    public void startRiskDiscoveryAnimation() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startRiskDiscoveryAnimation()");
        clearAnimations();
        this.mMode = 2;
        this.mRiskSymbolScale = 0.0f;
        this.mNoRiskSymbolScale = 0.0f;
        this.mDoRiskRecoveryAnimation = false;
        this.mCircleFadeAnimator.start();
    }

    public void startNoRiskDiscoveryAnimation() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startNoRiskDiscoveryAnimation()");
        clearAnimations();
        this.mMode = 3;
        this.mRiskSymbolScale = 0.0f;
        this.mNoRiskSymbolScale = 0.0f;
        this.mDoRiskRecoveryAnimation = false;
        this.mCircleFadeAnimator.start();
    }

    public void startRiskRecoveryAnimation() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startRiskRecoveryAnimation()");
        clearAnimations();
        this.mDoRiskRecoveryAnimation = true;
        this.mRiskSymbolScale = 1.0f;
        this.mNoRiskSymbolScale = 0.0f;
        this.mSymbolScaleAnimator.start();
    }

    private void clearAnimations() {
        if (this.mCircleFadeAnimator.isRunning()) {
            this.mCircleFadeAnimator.cancel();
        }
        if (this.mSymbolScaleAnimator.isRunning()) {
            this.mSymbolScaleAnimator.cancel();
        }
        CallBack callBack = this.mCallBack;
        if (callBack != null) {
            callBack.onAnimationClear();
        }
    }

    public void setCallBack(CallBack callBack) {
        this.mCallBack = callBack;
    }

    public void setRiskState(@IntRange(from = 0, to = 1) int i) {
        this.mRiskDetection = i;
        if (i == 0) {
            setVisibility(8);
        } else {
            if (i != 1) {
                return;
            }
            setVisibility(0);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(this.mWidth, this.mHeight);
    }

    @Override // android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mRiskDetection == 0) {
            return;
        }
        int width = ((View) getParent()).getWidth();
        if (i < 0 || i3 > width) {
            if (getVisibility() == 0) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setVisibility(View.INVISIBLE), left = " + i + ", right = " + i3 + ", parentRight = " + width);
                setVisibility(4);
                return;
            }
            return;
        }
        if (4 == getVisibility()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setVisibility(View.VISIBLE), left = " + i + ", right = " + i3 + ", parentRight = " + width);
            setVisibility(0);
        }
    }

    /* JADX WARN: Code duplicated, block: B:12:0x005d  */
    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        boolean z;
        super.onDraw(canvas);
        if (this.mDoCircleRotateAnimation || this.mDoCircleFadeAnimation) {
            this.mPaint.setColor(this.mPaintColor);
            if (this.mDoCircleRotateAnimation) {
                preparePathAndAngle();
            }
            this.mPaint.setAlpha(this.mCircleAlpha);
            canvas.save();
            int i = this.mWidth;
            int i2 = this.mDiameter;
            canvas.translate((i - i2) / 2, (this.mHeight - i2) / 2);
            canvas.rotate(this.mRotateAngle, this.mRotationX, this.mRotationY);
            canvas.drawPath(this.mPath, this.mPaint);
            canvas.rotate(180.0f, this.mRotationX, this.mRotationY);
            canvas.drawPath(this.mPath, this.mPaint);
            canvas.restore();
            if (this.mDoCircleRotateAnimation) {
                z = true;
            } else {
                z = false;
            }
        } else {
            z = false;
        }
        if (this.mFillingRiskDrawable != null && this.mMode == 2) {
            canvas.save();
            float f = this.mRiskSymbolScale;
            canvas.scale(f, f, this.mWidth / 2, this.mHeight / 2);
            this.mFillingRiskDrawable.setBounds(0, 0, this.mWidth, this.mHeight);
            this.mFillingRiskDrawable.draw(canvas);
            this.mContentDrawable.setBounds(0, 0, this.mWidth, this.mHeight);
            this.mContentDrawable.draw(canvas);
            canvas.restore();
        }
        if (this.mFillingSafeDrawable != null && (this.mMode == 3 || this.mDoRiskRecoveryAnimation)) {
            canvas.save();
            float f2 = this.mNoRiskSymbolScale;
            canvas.scale(f2, f2, this.mWidth / 2, this.mHeight / 2);
            this.mFillingSafeDrawable.setBounds(0, 0, this.mWidth, this.mHeight);
            this.mFillingSafeDrawable.draw(canvas);
            this.mContentDrawable.setBounds(0, 0, this.mWidth, this.mHeight);
            this.mContentDrawable.draw(canvas);
            canvas.restore();
        }
        Drawable drawable = this.mShieldDrawable;
        if (drawable != null) {
            drawable.setAlpha(this.mShieldAlpha);
            this.mShieldDrawable.setBounds(0, 0, this.mWidth, this.mHeight);
            this.mShieldDrawable.draw(canvas);
        }
        if (z) {
            postInvalidate();
        }
    }

    private void preparePathAndAngle() {
        long jCurrentTimeMillis = (System.currentTimeMillis() - this.mStartTime) % ROTATE_TIME;
        if (jCurrentTimeMillis <= ROTATE_TIME) {
            float f = jCurrentTimeMillis;
            this.mRotateAngle = this.mPathInterpolator.getInterpolation(constrain(0.0f, 1.0f, f / 1200.0f)) * 720.0f;
            if (jCurrentTimeMillis <= LARGE_TIME) {
                this.mRotateRadian = getFirstRotateRadian(constrain(0.0f, 1.0f, f / 600.0f));
            } else {
                this.mRotateRadian = getSecondRotateRadian(constrain(0.0f, 1.0f, (jCurrentTimeMillis - LARGE_TIME) / 600.0f));
            }
        }
        this.mPath.reset();
        Path path = this.mPath;
        RectF rectF = this.mRectF;
        float f2 = this.mRotateRadian;
        path.arcTo(rectF, 110.0f + f2, 140.0f - (f2 * ANIMATION_ROTATION_SCALE));
    }

    private float getFirstRotateRadian(float f) {
        return this.mPathInterpolator.getInterpolation(f) * 60.0f;
    }

    private float getSecondRotateRadian(float f) {
        return this.mPathInterpolator.getInterpolation(1.0f - f) * 60.0f;
    }

    private float constrain(float f, float f2, float f3) {
        return Math.max(f, Math.min(f2, f3));
    }

    public int getUnlimitedViewWidth() {
        return this.mWidth;
    }
}
