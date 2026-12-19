package com.coloros.systemui.gesture.sidegesture;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.support.annotation.NonNull;
import android.util.FloatProperty;
import android.util.IntProperty;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import androidx.core.view.ViewCompat;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGestureNavView extends View {
    private static final int DEGREE_DIRECTION_RTL = 180;
    private AnimatorSet mAnimatorSet;
    private Bitmap mAppIcon;
    private AnimatorListenerAdapter mAppIconAnimListener;
    private ObjectAnimator mAppIconAnimator;
    private Matrix mAppIconMatrix;
    private boolean mAppIconProcessing;
    private FloatProperty<ColorSideGestureNavView> mAppIconProperty;
    private float mAppIconScale;
    private Bitmap mBackIcon;
    private AnimatorListenerAdapter mBackIconAnimListener;
    private ObjectAnimator mBackIconAnimator;
    private Matrix mBackIconMatrix;
    private boolean mBackIconProcessing;
    private FloatProperty<ColorSideGestureNavView> mBackIconProperty;
    private float mBackIconScale;
    private int mBezierControlOffset1;
    private int mBezierControlOffset2;
    private PointF mBezierControlPoint1;
    private PointF mBezierControlPoint2;
    private PointF mBezierControlPoint3;
    private PointF mBezierControlPoint4;
    private Paint mBezierPaint;
    private SideGestureCallback mCallback;
    private PointF mCurrentPoint;
    private Bitmap mDisableIcon;
    private PointF mEndPoint;
    private AnimatorListenerAdapter mEnterAnimListener;
    private boolean mEnterAnimProcessing;
    private ObjectAnimator mEnterAnimator;
    private IntProperty<ColorSideGestureNavView> mEnterProperty;
    private AnimatorListenerAdapter mExitAnimListener;
    private boolean mExitAnimProcessing;
    private ObjectAnimator mExitAnimator;
    private IntProperty<ColorSideGestureNavView> mExitProperty;
    private boolean mFinished;
    private int mGestureState;
    private boolean mHasDownEvent;
    private Paint mIconPaint;
    private int mLastGestureState;
    private int mPosition;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private PointF mStartPoint;
    private PointF mTargetPoint;
    private int mViewOffsetX;
    private int mViewOffsetY;
    public static final Interpolator BEZIER_ANIMATION_INTERPOLATOR = new PathInterpolator(0.2f, 0.0f, 0.0f, 1.0f);
    public static final Interpolator ICON_ENTER_ANIMATION_INTERPOLATOR = new PathInterpolator(0.2f, 0.0f, 0.0f, 1.0f);
    public static final Interpolator ICON_EXIT_ANIMATION_INTERPOLATOR = new PathInterpolator(0.35f, 0.41f, 0.24f, 1.11f);

    public ColorSideGestureNavView(@NonNull Context context, int i, int i2, SideGestureCallback sideGestureCallback) {
        super(context);
        this.mEnterAnimProcessing = false;
        this.mExitAnimProcessing = false;
        this.mBackIconProcessing = false;
        this.mBackIconMatrix = new Matrix();
        this.mBackIconScale = 1.0f;
        this.mAppIconProcessing = false;
        this.mAppIconMatrix = new Matrix();
        this.mAppIconScale = 0.0f;
        this.mLastGestureState = -1;
        this.mGestureState = -1;
        this.mCurrentPoint = new PointF();
        this.mTargetPoint = new PointF();
        this.mStartPoint = new PointF();
        this.mEndPoint = new PointF();
        this.mBezierControlPoint1 = new PointF();
        this.mBezierControlPoint2 = new PointF();
        this.mBezierControlPoint3 = new PointF();
        this.mBezierControlPoint4 = new PointF();
        this.mBezierControlOffset1 = ColorSideGestureConfiguration.getBezierControlOffset1();
        this.mBezierControlOffset2 = ColorSideGestureConfiguration.getBezierControlOffsetSwitch2();
        this.mFinished = true;
        this.mHasDownEvent = false;
        this.mAnimatorSet = new AnimatorSet();
        this.mEnterProperty = new IntProperty<ColorSideGestureNavView>("EnterAnimation") { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.1
            @Override // android.util.Property
            public Integer get(ColorSideGestureNavView colorSideGestureNavView) {
                return null;
            }

            @Override // android.util.IntProperty
            public void setValue(ColorSideGestureNavView colorSideGestureNavView, int i3) {
                ColorSideGestureNavView.this.mCurrentPoint.x = i3;
                ColorSideGestureNavView.this.mCurrentPoint.y = ColorSideGestureNavView.this.mTargetPoint.y;
                ColorSideGestureNavView.this.updateView();
            }
        };
        this.mEnterAnimListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                ColorSideGestureNavView.this.mEnterAnimProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                ColorSideGestureNavView.this.mEnterAnimProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                if (ColorSideGestureNavView.this.mExitAnimProcessing) {
                    ColorSideGestureNavView.this.mExitAnimator.cancel();
                }
                ColorSideGestureNavView.this.mEnterAnimProcessing = true;
            }
        };
        this.mExitProperty = new IntProperty<ColorSideGestureNavView>("ExitAnimation") { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.3
            @Override // android.util.Property
            public Integer get(ColorSideGestureNavView colorSideGestureNavView) {
                return null;
            }

            @Override // android.util.IntProperty
            public void setValue(ColorSideGestureNavView colorSideGestureNavView, int i3) {
                ColorSideGestureNavView.this.mCurrentPoint.x = i3;
                ColorSideGestureNavView.this.mCurrentPoint.y = ColorSideGestureNavView.this.mTargetPoint.y;
                ColorSideGestureNavView.this.updateView();
            }
        };
        this.mExitAnimListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                ColorSideGestureNavView.this.mExitAnimProcessing = false;
                if (ColorSideGestureNavView.this.mFinished) {
                    ColorSideGestureNavView.this.setVisibility(8);
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                ColorSideGestureNavView.this.mExitAnimProcessing = false;
                if (ColorSideGestureNavView.this.mFinished) {
                    ColorSideGestureNavView.this.setVisibility(8);
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                if (ColorSideGestureNavView.this.mEnterAnimProcessing) {
                    ColorSideGestureNavView.this.mEnterAnimator.cancel();
                }
                ColorSideGestureNavView.this.mExitAnimProcessing = true;
                ColorSideGestureNavView.this.mBackIconScale = 1.0f;
                ColorSideGestureNavView.this.mAppIconScale = 0.0f;
            }
        };
        this.mBackIconProperty = new FloatProperty<ColorSideGestureNavView>("BackIconAnimation") { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.5
            @Override // android.util.Property
            public Float get(ColorSideGestureNavView colorSideGestureNavView) {
                return null;
            }

            @Override // android.util.FloatProperty
            public void setValue(ColorSideGestureNavView colorSideGestureNavView, float f) {
                ColorSideGestureNavView.this.mBackIconScale = f;
                ColorSideGestureNavView.this.updateView();
            }
        };
        this.mBackIconAnimListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.6
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                ColorSideGestureNavView.this.mBackIconProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                ColorSideGestureNavView.this.mBackIconProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                ColorSideGestureNavView.this.mBackIconProcessing = true;
            }
        };
        this.mAppIconProperty = new FloatProperty<ColorSideGestureNavView>("AppIconAnimation") { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.7
            @Override // android.util.Property
            public Float get(ColorSideGestureNavView colorSideGestureNavView) {
                return null;
            }

            @Override // android.util.FloatProperty
            public void setValue(ColorSideGestureNavView colorSideGestureNavView, float f) {
                ColorSideGestureNavView.this.mAppIconScale = f;
                ColorSideGestureNavView.this.updateView();
            }
        };
        this.mAppIconAnimListener = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureNavView.8
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                ColorSideGestureNavView.this.mAppIconProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                ColorSideGestureNavView.this.mAppIconProcessing = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                ColorSideGestureNavView.this.mAppIconProcessing = true;
            }
        };
        this.mPosition = i;
        this.mCallback = sideGestureCallback;
        calculateOffset(i2);
        initPaint();
    }

    public void onUpdateGestureView(GesturePointContainer gesturePointContainer) {
        if (this.mHasDownEvent) {
            this.mFinished = false;
            this.mRotation = gesturePointContainer.getRotation();
            this.mScreenHeight = gesturePointContainer.getScreenHeight();
            this.mScreenWidth = gesturePointContainer.getScreenWidth();
            this.mLastGestureState = this.mGestureState;
            this.mGestureState = gesturePointContainer.getState();
            calculateTargetPoint(gesturePointContainer.getPoint(), this.mScreenWidth, this.mScreenHeight);
            if ((this.mLastGestureState != 4 || this.mGestureState == 4) && this.mGestureState != 4 && !this.mEnterAnimProcessing && !this.mExitAnimProcessing) {
                this.mCurrentPoint.x = this.mTargetPoint.x;
                this.mCurrentPoint.y = this.mTargetPoint.y;
            }
            if (this.mLastGestureState != 4 && this.mGestureState == 4) {
                int i = this.mPosition;
                if (i == 0) {
                    startExitAnimation((int) this.mCurrentPoint.x, 0, 200L);
                } else if (i == 1) {
                    startExitAnimation((int) this.mCurrentPoint.x, this.mScreenWidth, 200L);
                }
            } else if (this.mLastGestureState == 4 && this.mGestureState != 4) {
                startEnterAnimation((int) this.mCurrentPoint.x, (int) this.mTargetPoint.x, 200L);
            }
            if (this.mGestureState == 3 && this.mLastGestureState == 2) {
                this.mAnimatorSet.playTogether(getBackIconAnimation(false, 20L, 0L), getAppIconAnimation(true, 100L, 0L));
                this.mAnimatorSet.start();
                this.mCallback.onPerformHapticFeedback();
            } else if (this.mGestureState == 2 && this.mLastGestureState == 3) {
                this.mAnimatorSet.playTogether(getBackIconAnimation(true, 100L, 0L), getAppIconAnimation(false, 20L, 0L));
                this.mAnimatorSet.start();
            }
            if (this.mEnterAnimProcessing || this.mExitAnimProcessing) {
                return;
            }
            updateView();
        }
    }

    public void onGestureFinished(GesturePointContainer gesturePointContainer) {
        if (this.mHasDownEvent) {
            this.mFinished = true;
            int i = this.mPosition;
            if (i == 0) {
                startExitAnimation((int) this.mCurrentPoint.x, 0, 200L);
            } else if (i == 1) {
                startExitAnimation((int) this.mCurrentPoint.x, this.mScreenWidth, 200L);
            }
        }
    }

    public void onDownEvent() {
        resetState();
        this.mHasDownEvent = true;
        setVisibility(0);
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureNavView : onDownEvent mPosition : " + this.mPosition);
    }

    public void onUpEvent() {
        this.mHasDownEvent = false;
        if (!this.mExitAnimProcessing) {
            setVisibility(8);
        }
        postDelayed(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureNavView$2E-ZX8I-sXII0nGG6yFyiplmy0Q
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onUpEvent$0$ColorSideGestureNavView();
            }
        }, 500L);
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGestureNavView : onUpEvent mPosition : " + this.mPosition);
    }

    public /* synthetic */ void lambda$onUpEvent$0$ColorSideGestureNavView() {
        if (this.mHasDownEvent || getVisibility() == 8) {
            return;
        }
        setVisibility(8);
    }

    public void onConfigChanged(int i) {
        calculateOffset(i);
        resetState();
    }

    public boolean isExitAnimFinished() {
        return !this.mExitAnimProcessing;
    }

    public void setBackIcon(Bitmap bitmap) {
        this.mBackIcon = bitmap;
    }

    public void setDisableIcon(Bitmap bitmap) {
        this.mDisableIcon = bitmap;
    }

    public void setAppIcon(Bitmap bitmap) {
        this.mAppIcon = bitmap;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(getBezierDrawingPath(), this.mBezierPaint);
        if (this.mGestureState == 2 || this.mBackIconProcessing) {
            canvas.drawBitmap(this.mBackIcon, this.mBackIconMatrix, this.mIconPaint);
        }
        if (this.mAppIcon == null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "onDraw, mAppIcon is null");
        } else if (this.mGestureState == 3 || this.mAppIconProcessing) {
            canvas.drawBitmap(this.mAppIcon, this.mAppIconMatrix, this.mIconPaint);
        }
    }

    private void initPaint() {
        this.mBezierPaint = new Paint();
        this.mBezierPaint.setStyle(Paint.Style.FILL);
        this.mBezierPaint.setStrokeWidth(12.0f);
        this.mBezierPaint.setColor(ViewCompat.MEASURED_STATE_MASK);
        if (RealmeFeatureOption.isRealme()) {
            this.mBezierPaint.setAlpha(25);
        } else {
            this.mBezierPaint.setAlpha(180);
        }
        this.mBezierPaint.setAntiAlias(true);
        this.mIconPaint = new Paint();
        this.mIconPaint.setAntiAlias(true);
    }

    private void startEnterAnimation(int i, int i2, long j) {
        this.mEnterAnimator = ObjectAnimator.ofInt(this, this.mEnterProperty, i, i2);
        this.mEnterAnimator.setInterpolator(BEZIER_ANIMATION_INTERPOLATOR);
        this.mEnterAnimator.setDuration(j);
        this.mEnterAnimator.addListener(this.mEnterAnimListener);
        this.mEnterAnimator.start();
    }

    private void startExitAnimation(int i, int i2, long j) {
        this.mExitAnimator = ObjectAnimator.ofInt(this, this.mExitProperty, i, i2);
        this.mExitAnimator.setInterpolator(BEZIER_ANIMATION_INTERPOLATOR);
        this.mExitAnimator.setDuration(j);
        this.mExitAnimator.addListener(this.mExitAnimListener);
        this.mExitAnimator.start();
    }

    private ObjectAnimator getBackIconAnimation(boolean z, long j, long j2) {
        ObjectAnimator objectAnimator = this.mBackIconAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        if (z) {
            this.mBackIconAnimator = ObjectAnimator.ofFloat(this, this.mBackIconProperty, 0.0f, 1.0f);
            this.mBackIconAnimator.setInterpolator(ICON_ENTER_ANIMATION_INTERPOLATOR);
        } else {
            this.mBackIconAnimator = ObjectAnimator.ofFloat(this, this.mBackIconProperty, 1.0f, 0.0f);
            this.mBackIconAnimator.setInterpolator(ICON_EXIT_ANIMATION_INTERPOLATOR);
        }
        this.mBackIconAnimator.addListener(this.mBackIconAnimListener);
        this.mBackIconAnimator.setDuration(j);
        this.mBackIconAnimator.setStartDelay(j2);
        return this.mBackIconAnimator;
    }

    private ObjectAnimator getAppIconAnimation(boolean z, long j, long j2) {
        ObjectAnimator objectAnimator = this.mAppIconAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        if (z) {
            this.mAppIconAnimator = ObjectAnimator.ofFloat(this, this.mAppIconProperty, 0.0f, 1.0f);
            this.mAppIconAnimator.setInterpolator(ICON_ENTER_ANIMATION_INTERPOLATOR);
        } else {
            this.mAppIconAnimator = ObjectAnimator.ofFloat(this, this.mAppIconProperty, 1.0f, 0.0f);
            this.mAppIconAnimator.setInterpolator(ICON_EXIT_ANIMATION_INTERPOLATOR);
        }
        this.mAppIconAnimator.addListener(this.mAppIconAnimListener);
        this.mAppIconAnimator.setDuration(j);
        this.mAppIconAnimator.setStartDelay(j2);
        return this.mAppIconAnimator;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateView() {
        calculateControlPoint();
        calculateMatrix();
        invalidate();
    }

    private Path getBezierDrawingPath() {
        Path path = new Path();
        path.moveTo(this.mStartPoint.x - this.mViewOffsetX, this.mStartPoint.y - this.mViewOffsetY);
        addCurveToPoint(path);
        return path;
    }

    private void addCurveToPoint(Path path) {
        path.cubicTo(this.mBezierControlPoint1.x - this.mViewOffsetX, this.mBezierControlPoint1.y - this.mViewOffsetY, this.mBezierControlPoint2.x - this.mViewOffsetX, this.mBezierControlPoint2.y - this.mViewOffsetY, this.mCurrentPoint.x - this.mViewOffsetX, this.mCurrentPoint.y - this.mViewOffsetY);
        path.cubicTo(this.mBezierControlPoint3.x - this.mViewOffsetX, this.mBezierControlPoint3.y - this.mViewOffsetY, this.mBezierControlPoint4.x - this.mViewOffsetX, this.mBezierControlPoint4.y - this.mViewOffsetY, this.mEndPoint.x - this.mViewOffsetX, this.mEndPoint.y - this.mViewOffsetY);
    }

    private void calculateTargetPoint(PointF pointF, int i, int i2) {
        pointF.y = ColorSideGestureConfiguration.boundToRange((int) pointF.y, (int) (i2 * 0.4f), i2 - ColorSideGestureConfiguration.getAnimRadius());
        int i3 = this.mPosition;
        if (i3 == 0) {
            this.mTargetPoint.x = ColorSideGestureConfiguration.boundToRange((int) (pointF.x * 0.32299998f), 0, ColorSideGestureConfiguration.getAnimSwitchDistance());
            this.mTargetPoint.y = pointF.y;
            return;
        }
        if (i3 == 1) {
            float f = i;
            this.mTargetPoint.x = ColorSideGestureConfiguration.boundToRange((int) (f - ((f - pointF.x) * 0.32299998f)), i - ColorSideGestureConfiguration.getAnimSwitchDistance(), i);
            this.mTargetPoint.y = pointF.y;
        }
    }

    private void calculateControlPoint() {
        int i = this.mPosition;
        if (i == 0) {
            PointF pointF = this.mStartPoint;
            pointF.x = 0.0f;
            pointF.y = this.mCurrentPoint.y - ColorSideGestureConfiguration.getAnimRadius();
            PointF pointF2 = this.mEndPoint;
            pointF2.x = 0.0f;
            pointF2.y = this.mCurrentPoint.y + ColorSideGestureConfiguration.getAnimRadius();
            PointF pointF3 = this.mBezierControlPoint1;
            pointF3.x = 0.0f;
            pointF3.y = this.mCurrentPoint.y - (ColorSideGestureConfiguration.getAnimRadius() - this.mBezierControlOffset1);
            this.mBezierControlPoint2.x = this.mCurrentPoint.x;
            this.mBezierControlPoint2.y = this.mCurrentPoint.y - this.mBezierControlOffset2;
            this.mBezierControlPoint3.x = this.mCurrentPoint.x;
            this.mBezierControlPoint3.y = this.mCurrentPoint.y + this.mBezierControlOffset2;
            PointF pointF4 = this.mBezierControlPoint4;
            pointF4.x = 0.0f;
            pointF4.y = this.mCurrentPoint.y + (ColorSideGestureConfiguration.getAnimRadius() - this.mBezierControlOffset1);
            return;
        }
        if (i == 1) {
            PointF pointF5 = this.mStartPoint;
            pointF5.x = this.mScreenWidth;
            pointF5.y = this.mCurrentPoint.y - ColorSideGestureConfiguration.getAnimRadius();
            PointF pointF6 = this.mEndPoint;
            pointF6.x = this.mScreenWidth;
            pointF6.y = this.mCurrentPoint.y + ColorSideGestureConfiguration.getAnimRadius();
            PointF pointF7 = this.mBezierControlPoint1;
            pointF7.x = this.mScreenWidth;
            pointF7.y = this.mCurrentPoint.y - (ColorSideGestureConfiguration.getAnimRadius() - this.mBezierControlOffset1);
            this.mBezierControlPoint2.x = this.mCurrentPoint.x;
            this.mBezierControlPoint2.y = this.mCurrentPoint.y - this.mBezierControlOffset2;
            this.mBezierControlPoint3.x = this.mCurrentPoint.x;
            this.mBezierControlPoint3.y = this.mCurrentPoint.y + this.mBezierControlOffset2;
            PointF pointF8 = this.mBezierControlPoint4;
            pointF8.x = this.mScreenWidth;
            pointF8.y = this.mCurrentPoint.y + (ColorSideGestureConfiguration.getAnimRadius() - this.mBezierControlOffset1);
        }
    }

    private void calculateMatrix() {
        this.mBackIconMatrix.reset();
        this.mAppIconMatrix.reset();
        int i = this.mPosition;
        if (i == 0) {
            float fBoundToRange = ColorSideGestureConfiguration.boundToRange((int) ((this.mCurrentPoint.x - ColorSideGestureConfiguration.getAnimCancelDistance()) - ColorSideGestureConfiguration.getIconSize()), -ColorSideGestureConfiguration.getIconSize(), ColorSideGestureConfiguration.getAnimCancelDistance());
            this.mBackIconMatrix.setTranslate(fBoundToRange, (this.mCurrentPoint.y - this.mViewOffsetY) - (ColorSideGestureConfiguration.getIconSize() / 2));
            Matrix matrix = this.mBackIconMatrix;
            float f = this.mBackIconScale;
            matrix.preScale(f, f, ColorSideGestureConfiguration.getIconSize() / 2, ColorSideGestureConfiguration.getIconSize() / 2);
            this.mAppIconMatrix.setTranslate(fBoundToRange, (this.mCurrentPoint.y - this.mViewOffsetY) - (ColorSideGestureConfiguration.getIconSize() / 2));
            Matrix matrix2 = this.mAppIconMatrix;
            float f2 = this.mAppIconScale;
            matrix2.preScale(f2, f2, ColorSideGestureConfiguration.getIconSize() / 2, ColorSideGestureConfiguration.getIconSize() / 2);
        } else if (i == 1) {
            float fBoundToRange2 = ColorSideGestureConfiguration.boundToRange((int) ((this.mCurrentPoint.x - this.mViewOffsetX) + ColorSideGestureConfiguration.getAnimCancelDistance()), (ColorSideGestureConfiguration.getWindowWidth() - ColorSideGestureConfiguration.getAnimCancelDistance()) - ColorSideGestureConfiguration.getIconSize(), ColorSideGestureConfiguration.getWindowWidth());
            this.mBackIconMatrix.setTranslate(fBoundToRange2, (this.mCurrentPoint.y - this.mViewOffsetY) - (ColorSideGestureConfiguration.getIconSize() / 2));
            Matrix matrix3 = this.mBackIconMatrix;
            float f3 = this.mBackIconScale;
            matrix3.preScale(f3, f3, ColorSideGestureConfiguration.getIconSize() / 2, ColorSideGestureConfiguration.getIconSize() / 2);
            this.mAppIconMatrix.setTranslate(fBoundToRange2, (this.mCurrentPoint.y - this.mViewOffsetY) - (ColorSideGestureConfiguration.getIconSize() / 2));
            Matrix matrix4 = this.mAppIconMatrix;
            float f4 = this.mAppIconScale;
            matrix4.preScale(f4, f4, ColorSideGestureConfiguration.getIconSize() / 2, ColorSideGestureConfiguration.getIconSize() / 2);
        }
        if (getLayoutDirection() == 1) {
            this.mBackIconMatrix.preRotate(180.0f, ColorSideGestureConfiguration.getIconSize() / 2, ColorSideGestureConfiguration.getIconSize() / 2);
        }
    }

    private void calculateOffset(int i) {
        int i2 = this.mPosition;
        if (i2 == 0) {
            this.mViewOffsetX = 0;
            this.mViewOffsetY = ColorSideGestureConfiguration.getScreenHeight(i) - ColorSideGestureConfiguration.getWindowHeight(i);
        } else if (i2 == 1) {
            this.mViewOffsetX = ColorSideGestureConfiguration.getScreenWidth(i) - ColorSideGestureConfiguration.getWindowWidth();
            this.mViewOffsetY = ColorSideGestureConfiguration.getScreenHeight(i) - ColorSideGestureConfiguration.getWindowHeight(i);
        }
    }

    public void resetState() {
        this.mFinished = true;
        this.mLastGestureState = -1;
        this.mGestureState = -1;
        if (this.mEnterAnimProcessing) {
            this.mEnterAnimator.cancel();
        }
        if (this.mExitAnimProcessing) {
            this.mExitAnimator.cancel();
        }
        if (this.mBackIconProcessing) {
            this.mBackIconAnimator.cancel();
        }
        if (this.mAppIconProcessing) {
            this.mAppIconAnimator.cancel();
        }
        setVisibility(8);
        PointF pointF = new PointF(0.0f, 0.0f);
        int i = this.mPosition;
        if (i == 0) {
            pointF.set(0.0f, 0.0f);
        } else if (i == 1) {
            pointF.set(this.mScreenWidth, 0.0f);
        }
        calculateTargetPoint(pointF, this.mScreenWidth, this.mScreenHeight);
        this.mCurrentPoint.x = this.mTargetPoint.x;
        this.mCurrentPoint.y = this.mTargetPoint.y;
        calculateControlPoint();
        calculateMatrix();
    }
}
