package android.widget;

import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ViewConfiguration;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import androidx.core.view.animation.PathInterpolatorCompat;

/* JADX INFO: loaded from: classes.dex */
public class ColorOverScroller extends OverScroller {
    private static final boolean DBG = false;
    private static final int DEFAULT_DURATION = 250;
    private static final float DEFAULT_TIME_GAP = 16.0f;
    private static final int FLING_MODE = 1;
    private static final int MAXIMUM_FLING_VELOCITY_LIST = 2500;
    private static final int MAX_VELOCITY = 9000;
    private static final double PI = 3.1415926d;
    private static final int SCROLL_MODE = 0;
    private static final int SPRING_BACK_DURATION = 600;
    private static final String TAG = "ColorOverScroller";
    private static int sMaximumVelocity;
    private static int sOverscrollDistance;
    private final boolean mFlywheel;
    private Interpolator mInterpolator;
    private int mMode;
    private final ColorSplineOverScroller mScrollerX;
    private final ColorSplineOverScroller mScrollerY;

    public ColorOverScroller(Context context) {
        this(context, null);
    }

    public ColorOverScroller(Context context, Interpolator interpolator) {
        this(context, interpolator, true);
    }

    public ColorOverScroller(Context context, Interpolator interpolator, boolean z) {
        super(context, interpolator);
        if (interpolator == null) {
            this.mInterpolator = new ColorViscousFluidInterpolator();
        } else {
            this.mInterpolator = interpolator;
        }
        this.mFlywheel = z;
        this.mScrollerX = new ColorSplineOverScroller(context);
        this.mScrollerY = new ColorSplineOverScroller(context);
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        sOverscrollDistance = displayMetrics.heightPixels;
        sMaximumVelocity = (int) (displayMetrics.density * 2500.0f);
        if (sMaximumVelocity > MAX_VELOCITY) {
            sMaximumVelocity = MAX_VELOCITY;
        }
    }

    public ColorOverScroller(Context context, Interpolator interpolator, float f, float f2) {
        this(context, interpolator, true);
    }

    public ColorOverScroller(Context context, Interpolator interpolator, float f, float f2, boolean z) {
        this(context, interpolator, z);
    }

    public void setEnableScrollList(boolean z) {
        this.mScrollerX.mIsScrollList = z;
        this.mScrollerY.mIsScrollList = z;
    }

    void setInterpolator(Interpolator interpolator) {
        if (interpolator == null) {
            this.mInterpolator = new ColorViscousFluidInterpolator();
        } else {
            this.mInterpolator = interpolator;
        }
    }

    public void setColorFriction(float f) {
        this.mScrollerX.setFriction(f);
        this.mScrollerY.setFriction(f);
    }

    public boolean isColorFinished() {
        return this.mScrollerX.mFinished && this.mScrollerY.mFinished;
    }

    public final void colorForceFinished(boolean z) {
        this.mScrollerX.mFinished = z;
        this.mScrollerY.mFinished = z;
    }

    public int getColorCurrX() {
        return this.mScrollerX.mCurrentPosition;
    }

    public int getColorCurrY() {
        return this.mScrollerY.mCurrentPosition;
    }

    @Override // android.widget.OverScroller
    public float getCurrVelocity() {
        return (float) Math.sqrt((this.mScrollerX.mCurrVelocity * this.mScrollerX.mCurrVelocity) + (this.mScrollerY.mCurrVelocity * this.mScrollerY.mCurrVelocity));
    }

    public final int getColorStartX() {
        return this.mScrollerX.mStart;
    }

    public final int getColorStartY() {
        return this.mScrollerY.mStart;
    }

    public int getColorFinalX() {
        return this.mScrollerX.mFinal;
    }

    public int getColorFinalY() {
        return this.mScrollerY.mFinal;
    }

    @Deprecated
    public int getColorDuration() {
        return Math.max(this.mScrollerX.mDuration, this.mScrollerY.mDuration);
    }

    @Deprecated
    public void extendDuration(int i) {
        this.mScrollerX.extendDuration(i);
        this.mScrollerY.extendDuration(i);
    }

    @Deprecated
    public void setFinalX(int i) {
        this.mScrollerX.setFinalPosition(i);
    }

    @Deprecated
    public void setFinalY(int i) {
        this.mScrollerY.setFinalPosition(i);
    }

    @Override // android.widget.OverScroller
    public boolean computeScrollOffset() {
        if (isColorFinished()) {
            return false;
        }
        int i = this.mMode;
        if (i == 0) {
            long jCurrentAnimationTimeMillis = AnimationUtils.currentAnimationTimeMillis() - this.mScrollerX.mStartTime;
            int i2 = this.mScrollerX.mDuration;
            if (jCurrentAnimationTimeMillis < i2) {
                float interpolation = this.mInterpolator.getInterpolation(jCurrentAnimationTimeMillis / i2);
                this.mScrollerX.updateScroll(interpolation);
                this.mScrollerY.updateScroll(interpolation);
            } else {
                abortAnimation();
            }
        } else if (i == 1) {
            if (!this.mScrollerX.mFinished && !this.mScrollerX.update() && !this.mScrollerX.continueWhenFinished()) {
                this.mScrollerX.finish();
            }
            if (!this.mScrollerY.mFinished && !this.mScrollerY.update() && !this.mScrollerY.continueWhenFinished()) {
                this.mScrollerY.finish();
            }
        }
        return true;
    }

    @Override // android.widget.OverScroller
    public void startScroll(int i, int i2, int i3, int i4) {
        startScroll(i, i2, i3, i4, 250);
    }

    @Override // android.widget.OverScroller
    public void startScroll(int i, int i2, int i3, int i4, int i5) {
        this.mMode = 0;
        this.mScrollerX.startScroll(i, i3, i5);
        this.mScrollerY.startScroll(i2, i4, i5);
    }

    @Override // android.widget.OverScroller
    public boolean springBack(int i, int i2, int i3, int i4, int i5, int i6) {
        this.mMode = 1;
        return this.mScrollerX.springback(i, i3, i4) || this.mScrollerY.springback(i2, i5, i6);
    }

    @Override // android.widget.OverScroller
    public void fling(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        fling(i, i2, i3, i4, i5, i6, i7, i8, 0, 0);
    }

    @Override // android.widget.OverScroller
    public void fling(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {
        int i11;
        int i12;
        int i13;
        int i14;
        if (this.mFlywheel && !isColorFinished()) {
            float f = this.mScrollerX.mCurrVelocity;
            float f2 = this.mScrollerY.mCurrVelocity;
            i11 = i3;
            float f3 = i11;
            if (Math.signum(f3) == Math.signum(f)) {
                i12 = i4;
                float f4 = i12;
                if (Math.signum(f4) == Math.signum(f2)) {
                    i13 = (int) (f4 + f2);
                    i14 = (int) (f3 + f);
                }
                this.mMode = 1;
                this.mScrollerX.fling(i, i14, i5, i6, i9);
                this.mScrollerY.fling(i2, i13, i7, i8, i10);
            }
            i13 = i12;
            i14 = i11;
            this.mMode = 1;
            this.mScrollerX.fling(i, i14, i5, i6, i9);
            this.mScrollerY.fling(i2, i13, i7, i8, i10);
        }
        i11 = i3;
        i12 = i4;
        i13 = i12;
        i14 = i11;
        this.mMode = 1;
        this.mScrollerX.fling(i, i14, i5, i6, i9);
        this.mScrollerY.fling(i2, i13, i7, i8, i10);
    }

    @Override // android.widget.OverScroller
    public void notifyHorizontalEdgeReached(int i, int i2, int i3) {
        this.mScrollerX.notifyEdgeReached(i, i2, i3);
    }

    @Override // android.widget.OverScroller
    public void notifyVerticalEdgeReached(int i, int i2, int i3) {
        this.mScrollerY.notifyEdgeReached(i, i2, i3);
    }

    @Override // android.widget.OverScroller
    public boolean isOverScrolled() {
        return ((this.mScrollerX.mFinished || this.mScrollerX.mState == 0) && (this.mScrollerY.mFinished || this.mScrollerY.mState == 0)) ? false : true;
    }

    @Override // android.widget.OverScroller
    public void abortAnimation() {
        this.mScrollerX.finish();
        this.mScrollerY.finish();
    }

    public int timePassed() {
        return (int) (AnimationUtils.currentAnimationTimeMillis() - Math.min(this.mScrollerX.mStartTime, this.mScrollerY.mStartTime));
    }

    public boolean isScrollingInDirection(float f, float f2) {
        return !isColorFinished() && Math.signum(f) == Math.signum((float) (this.mScrollerX.mFinal - this.mScrollerX.mStart)) && Math.signum(f2) == Math.signum((float) (this.mScrollerY.mFinal - this.mScrollerY.mStart));
    }

    static class ColorSplineOverScroller {
        private static final int BALLISTIC = 2;
        private static final float BALLISTIC_THRESHOLD = 0.91f;
        private static final float BASE_DENSITY_FACTOR = 160.0f;
        private static final int CUBIC = 1;
        private static final float END_TENSION = 1.0f;
        private static final float FLING_CONTROL_ONE_X = 0.0f;
        private static final float FLING_CONTROL_ONE_Y = 0.17f;
        private static final float FLING_CONTROL_TWO_X = 0.25f;
        private static final float FLING_CONTROL_TWO_Y = 0.85f;
        private static final int FLING_SPLINE = 3;
        private static final float FLOAT_1 = 1.0f;
        private static final float FLOAT_2 = 2.0f;
        private static final float FLOAT_6 = 6.0f;
        private static final float GRAVITY = 2000.0f;
        private static final float INCH_METER = 39.37f;
        private static final float INFLEXION = 0.35f;
        private static final int NB_SAMPLES = 100;
        private static final int NUM_10 = 10;
        private static final int NUM_100 = 100;
        private static final int NUM_1000 = 1000;
        private static final int NUM_800 = 800;
        private static final int OVER_SPLINE = 4;
        private static final float P1 = 0.175f;
        private static final float P2 = 0.35000002f;
        private static final float PHYSICAL_COFF_FACTOR = 0.84f;
        private static final double SOLVER_TIMESTEP_SEC = 0.016d;
        private static final int SPLINE = 0;
        private static final float START_TENSION = 0.5f;
        private static final float VISCOUS_FLUID_SCALE = 14.0f;
        private static float sViscousFluidNormalize;
        private float mCurrVelocity;
        private int mCurrentPosition;
        private float mDeceleration;
        private int mDuration;
        private double mEndValue;
        private int mFinal;
        private Interpolator mFlingInterpolator;
        private int mLastPosition;
        private double mLastVelocity;
        private int mOver;
        private boolean mOverSplineStart;
        private float mPhysicalCoeff;
        private int mScrollerDistance;
        private int mSplineDistance;
        private int mSplineState;
        private int mStart;
        private long mStartTime;
        private int mVelocity;
        private static final float DECELERATION_RATE = (float) (Math.log(0.78d) / Math.log(0.9d));
        private static final float[] SPLINE_POSITION = new float[101];
        private static final float[] SPLINE_TIME = new float[101];
        private int mOppoCount = 1;
        private float mStartV = 0.0f;
        private double mLastDetla = 0.0d;
        private boolean mIsScrollList = false;
        private boolean mOverSpring = false;
        private float mFlingFriction = ViewConfiguration.getScrollFriction();
        private int mState = 0;
        private float mReboundTension = 0.0f;
        private float mReboundFriction = 3.6f;
        private int mRestThreshold = 20;
        private boolean mFinished = true;

        private static float getDeceleration(int i) {
            if (i > 0) {
                return -2000.0f;
            }
            return GRAVITY;
        }

        void setFriction(float f) {
            this.mFlingFriction = f;
        }

        ColorSplineOverScroller(Context context) {
            this.mPhysicalCoeff = context.getResources().getDisplayMetrics().density * BASE_DENSITY_FACTOR * 386.0878f * PHYSICAL_COFF_FACTOR;
            sViscousFluidNormalize = 1.0f;
            sViscousFluidNormalize = 1.0f / viscousFluid(1.0f, VISCOUS_FLUID_SCALE);
            this.mFlingInterpolator = PathInterpolatorCompat.create(0.0f, FLING_CONTROL_ONE_Y, 0.25f, FLING_CONTROL_TWO_Y);
        }

        void updateScroll(float f) {
            int i = this.mStart;
            this.mCurrentPosition = i + Math.round(f * (this.mFinal - i));
        }

        private void adjustDuration(int i, int i2, int i3) {
            float fAbs = Math.abs((i3 - i) / (i2 - i));
            int i4 = (int) (fAbs * 100.0f);
            if (i4 < 100) {
                float f = i4 / 100.0f;
                int i5 = i4 + 1;
                float[] fArr = SPLINE_TIME;
                float f2 = fArr[i4];
                this.mDuration = (int) (this.mDuration * (f2 + (((fAbs - f) / ((i5 / 100.0f) - f)) * (fArr[i5] - f2))));
            }
        }

        void startScroll(int i, int i2, int i3) {
            this.mFinished = false;
            this.mCurrentPosition = i;
            this.mStart = i;
            this.mFinal = i + i2;
            this.mStartTime = AnimationUtils.currentAnimationTimeMillis();
            this.mDuration = i3;
            this.mDeceleration = 0.0f;
            this.mVelocity = 0;
        }

        void finish() {
            this.mCurrentPosition = this.mFinal;
            this.mFinished = true;
        }

        void setFinalPosition(int i) {
            this.mFinal = i;
            this.mFinished = false;
        }

        void extendDuration(int i) {
            this.mDuration = ((int) (AnimationUtils.currentAnimationTimeMillis() - this.mStartTime)) + i;
            this.mFinished = false;
        }

        boolean springback(int i, int i2, int i3) {
            this.mFinished = true;
            this.mCurrentPosition = i;
            this.mStart = i;
            this.mFinal = i;
            this.mVelocity = 0;
            this.mStartTime = AnimationUtils.currentAnimationTimeMillis();
            this.mDuration = 0;
            if (i < i2) {
                startSpringback(i, i2, 0);
            } else if (i > i3) {
                startSpringback(i, i3, 0);
            }
            return !this.mFinished;
        }

        private void startSpringback(int i, int i2, int i3) {
            this.mOppoCount = 1;
            this.mFinished = false;
            this.mState = 1;
            this.mCurrentPosition = i;
            this.mStart = i;
            this.mFinal = i2;
            int i4 = i - i2;
            this.mDeceleration = getDeceleration(i4);
            this.mVelocity = -i4;
            this.mOver = Math.abs(i4);
            this.mDuration = (int) (Math.sqrt((((double) i4) * (-2.0d)) / ((double) this.mDeceleration)) * 1000.0d);
        }

        void fling(int i, int i2, int i3, int i4, int i5) {
            this.mOppoCount = 1;
            this.mOver = i5;
            this.mFinished = false;
            if (i2 > ColorOverScroller.sMaximumVelocity || i2 < (-ColorOverScroller.sMaximumVelocity)) {
                i2 = ((int) Math.signum(i2)) * ColorOverScroller.sMaximumVelocity;
            }
            float f = i2;
            this.mCurrVelocity = f;
            this.mVelocity = i2;
            this.mDuration = 0;
            this.mStartTime = AnimationUtils.currentAnimationTimeMillis();
            this.mCurrentPosition = i;
            this.mStart = i;
            this.mStartV = f;
            this.mLastPosition = this.mStart;
            this.mOverSpring = false;
            if (i > i4 || i < i3) {
                this.mOverSpring = true;
                startAfterEdge(i, i3, i4, i2);
                return;
            }
            this.mState = 0;
            double splineFlingDistance = 0.0d;
            if (i2 != 0) {
                this.mDuration = getSplineFlingDuration(i2) + 100;
                splineFlingDistance = getSplineFlingDistance(i2);
                this.mEndValue = splineFlingDistance;
                this.mLastVelocity = i2;
            }
            this.mSplineDistance = (int) (splineFlingDistance * ((double) Math.signum(f)));
            this.mFinal = i + this.mSplineDistance;
            if (this.mFinal < i3) {
                this.mFinal = i3;
            }
            if (this.mFinal > i4) {
                this.mFinal = i4;
            }
            if (i5 == 0 || this.mIsScrollList) {
                return;
            }
            this.mFinal = this.mStart;
            if (this.mFinal > ColorOverScroller.sOverscrollDistance || this.mFinal < (-ColorOverScroller.sOverscrollDistance)) {
                this.mFinal = ((int) Math.signum(f)) * ColorOverScroller.sOverscrollDistance;
            }
            this.mStart = 0;
            this.mSplineState = 3;
            this.mState = 2;
        }

        private double getSplineDeceleration(int i) {
            return Math.log((Math.abs(i) * INFLEXION) / (this.mPhysicalCoeff * 0.006f));
        }

        private double getSplineFlingDistance(int i) {
            double splineDeceleration = getSplineDeceleration(i);
            float f = DECELERATION_RATE;
            return ((double) (this.mFlingFriction * this.mPhysicalCoeff)) * Math.exp((((double) f) / (((double) f) - 1.0d)) * splineDeceleration);
        }

        private int getSplineFlingDuration(int i) {
            return (int) (Math.exp(getSplineDeceleration(i) / (((double) DECELERATION_RATE) - 1.0d)) * 1000.0d);
        }

        private void fitOnBounceCurve(int i, int i2, int i3) {
            float f = this.mDeceleration;
            float fSqrt = (float) Math.sqrt((((double) ((((i3 * i3) / FLOAT_2) / Math.abs(f)) + Math.abs(i2 - i))) * 2.0d) / ((double) Math.abs(this.mDeceleration)));
            this.mStartTime -= (long) ((int) ((fSqrt - ((-i3) / f)) * 1000.0f));
            this.mStart = i2;
            this.mVelocity = (int) ((-this.mDeceleration) * fSqrt);
        }

        private void startBounceAfterEdge(int i, int i2, int i3) {
            this.mScrollerDistance = i;
            this.mDeceleration = getDeceleration(i3 == 0 ? i - i2 : i3);
            fitOnBounceCurve(i, i2, i3);
            onEdgeReached();
        }

        private void startAfterEdge(int i, int i2, int i3, int i4) {
            if (i > i2 && i < i3) {
                Log.e("OverScroller", "startAfterEdge called from a valid position");
                this.mFinished = true;
                return;
            }
            boolean z = i > i3;
            int i5 = z ? i3 : i2;
            int i6 = i - i5;
            if (i6 * i4 >= 0) {
                startBounceAfterEdge(i, i5, i4);
            } else if (getSplineFlingDistance(i4) > Math.abs(i6)) {
                fling(i, i4, z ? i2 : i, z ? i : i3, this.mOver);
            } else {
                startSpringback(i, i5, i4);
            }
        }

        void notifyEdgeReached(int i, int i2, int i3) {
            if (this.mState == 0) {
                this.mOver = i3;
                this.mStartTime = AnimationUtils.currentAnimationTimeMillis();
                this.mState = 1;
                startAfterEdge(i, i2, i2, (int) (this.mCurrVelocity / 1000.0f));
            }
        }

        private void onEdgeReached() {
            float fSignum = Math.signum(this.mVelocity);
            int i = this.mVelocity;
            float f = (i * i) / 1600.0f;
            int i2 = this.mOver;
            if (f > i2) {
                this.mDeceleration = (((-fSignum) * i) * i) / (i2 * FLOAT_2);
                f = i2;
            }
            this.mOppoCount = 1;
            this.mOver = (int) f;
            this.mState = 2;
            int i3 = this.mStart;
            if (this.mVelocity <= 0) {
                f = -f;
            }
            this.mFinal = i3 + ((int) f);
            this.mDuration = -((this.mVelocity * 1000) / (this.mVelocity > 0 ? -800 : 800));
            this.mSplineState = 4;
            this.mOverSplineStart = true;
        }

        boolean continueWhenFinished() {
            int i = this.mState;
            if (i != 0) {
                if (i == 1) {
                    return false;
                }
                if (i == 2) {
                    this.mStartTime += (long) this.mDuration;
                    startSpringback(this.mFinal, this.mStart, 0);
                }
            } else {
                if (!this.mIsScrollList || this.mOver == 0) {
                    return false;
                }
                int i2 = this.mFinal;
                this.mCurrentPosition = i2;
                this.mStart = i2;
                this.mVelocity = ((int) this.mCurrVelocity) / 10;
                this.mScrollerDistance = 0;
                onEdgeReached();
            }
            update();
            return true;
        }

        boolean update() {
            double d;
            int i;
            AnimationUtils.currentAnimationTimeMillis();
            long j = this.mStartTime;
            int i2 = (int) (this.mOppoCount * ColorOverScroller.DEFAULT_TIME_GAP);
            int i3 = this.mState;
            if (i3 == 0) {
                int i4 = this.mLastPosition;
                double d2 = i4;
                double d3 = this.mLastVelocity;
                float f = this.mReboundTension;
                double d4 = this.mEndValue;
                double d5 = ((double) f) * (d4 - ((double) i4));
                float f2 = this.mReboundFriction;
                double d6 = d5 - (((double) f2) * d3);
                double d7 = ((d3 * SOLVER_TIMESTEP_SEC) / 2.0d) + d2;
                double d8 = d3 + ((d6 * SOLVER_TIMESTEP_SEC) / 2.0d);
                double d9 = (((double) f) * (d4 - d7)) - (((double) f2) * d8);
                double d10 = d2 + ((d8 * SOLVER_TIMESTEP_SEC) / 2.0d);
                double d11 = ((d9 * SOLVER_TIMESTEP_SEC) / 2.0d) + d3;
                double d12 = (((double) f) * (d4 - d10)) - (((double) f2) * d11);
                float f3 = (float) (d3 + ((d6 + ((d9 + d12) * 2.0d) + ((((double) f) * (d4 - (d2 + (d11 * SOLVER_TIMESTEP_SEC)))) - (((double) f2) * (d3 + (d12 * SOLVER_TIMESTEP_SEC))))) * 0.1666666716337204d * SOLVER_TIMESTEP_SEC));
                double d13 = f3;
                double d14 = d13 * SOLVER_TIMESTEP_SEC;
                if (Math.abs(d14) <= this.mLastDetla || this.mOppoCount <= 1) {
                    float f4 = this.mCurrVelocity;
                    int i5 = this.mRestThreshold;
                    if (f4 <= (-i5) || f4 >= i5) {
                        int iRound = (int) Math.round(d14);
                        if (iRound == 0) {
                            iRound = (int) (Math.abs(d14) / d14);
                        }
                        this.mCurrentPosition = this.mLastPosition + iRound;
                        this.mLastDetla = Math.abs(d14);
                        this.mLastPosition = this.mCurrentPosition;
                        this.mOppoCount++;
                        this.mCurrVelocity = f3;
                        this.mLastVelocity = d13;
                        Log.d("TestColorScroller", "update: " + this.mCurrVelocity);
                        if (!this.mIsScrollList) {
                            return true;
                        }
                        if ((iRound <= 0 || this.mCurrentPosition < this.mFinal) && (iRound >= 0 || this.mCurrentPosition > this.mFinal)) {
                            return true;
                        }
                        this.mCurrentPosition = this.mFinal;
                        return false;
                    }
                }
                this.mFinal = this.mCurrentPosition;
                finish();
                return false;
            }
            if (i3 == 1) {
                float interpolation = this.mFlingInterpolator.getInterpolation(Math.min(i2 * 0.0016666667f, 1.0f));
                int i6 = this.mFinal;
                int i7 = this.mStart;
                d = interpolation * (i6 - i7);
                this.mCurrentPosition = i7 + ((int) Math.round(d));
                int i8 = this.mCurrentPosition;
                int i9 = this.mFinal;
                if (i8 == i9) {
                    this.mCurrentPosition = i9;
                    finish();
                    return false;
                }
            } else if (i3 != 2) {
                d = 0.0d;
            } else if (this.mSplineState == 4 && (!this.mIsScrollList || !this.mOverSpring)) {
                float fViscousFluid = viscousFluid(i2 * (1.0f / this.mDuration), VISCOUS_FLUID_SCALE);
                double d15 = (this.mFinal - this.mStart) * fViscousFluid;
                while (true) {
                    if (((this.mFinal >= 0 || d15 < this.mScrollerDistance) && (this.mFinal <= 0 || d15 > this.mScrollerDistance)) || this.mIsScrollList) {
                        break;
                    }
                    this.mOppoCount++;
                    fViscousFluid = viscousFluid(((int) (this.mOppoCount * ColorOverScroller.DEFAULT_TIME_GAP)) * (1.0f / this.mDuration), VISCOUS_FLUID_SCALE);
                    d15 = (this.mFinal - this.mStart) * fViscousFluid;
                    this.mOverSplineStart = true;
                }
                if (this.mOverSplineStart) {
                    fViscousFluid = viscousFluid(((int) ((this.mOppoCount + 1) * ColorOverScroller.DEFAULT_TIME_GAP)) * (1.0f / this.mDuration), VISCOUS_FLUID_SCALE);
                    int i10 = this.mFinal;
                    double d16 = (i10 - this.mStart) * fViscousFluid;
                    if ((i10 < 0 && d16 - d15 < d15 - ((double) this.mScrollerDistance)) || (this.mFinal > 0 && d16 - d15 > d15 - ((double) this.mScrollerDistance))) {
                        this.mOppoCount++;
                        d15 = d16;
                    }
                    this.mOverSplineStart = false;
                }
                float f5 = fViscousFluid;
                d = d15;
                int i11 = this.mFinal;
                if ((i11 < 0 && this.mCurrentPosition <= i11) || (((i = this.mFinal) > 0 && this.mCurrentPosition >= i) || f5 > BALLISTIC_THRESHOLD || Math.round(d) == 0)) {
                    this.mFinal = this.mStart + ((int) Math.round(d));
                    return false;
                }
            } else {
                this.mFinal = this.mCurrentPosition;
                return false;
            }
            this.mOppoCount++;
            this.mCurrentPosition = this.mStart + ((int) Math.round(d));
            return true;
        }

        private static float viscousFluid(float f, float f2) {
            return (((1.0f - ((float) Math.exp(1.0f - ((((1.0f - ((float) Math.log(1.5819768f))) / f2) + f) * f2)))) * 0.63212055f) + 0.36787945f) * sViscousFluidNormalize;
        }
    }

    static class ColorViscousFluidInterpolator implements Interpolator {
        private static final float VISCOUS_FLUID_NORMALIZE = 1.0f / viscousFluid(1.0f);
        private static final float VISCOUS_FLUID_OFFSET = 1.0f - (VISCOUS_FLUID_NORMALIZE * viscousFluid(1.0f));
        private static final float VISCOUS_FLUID_SCALE = 8.0f;

        ColorViscousFluidInterpolator() {
        }

        private static float viscousFluid(float f) {
            float f2 = f * VISCOUS_FLUID_SCALE;
            if (f2 < 1.0f) {
                return f2 - (1.0f - ((float) Math.exp(-f2)));
            }
            return ((1.0f - ((float) Math.exp(1.0f - f2))) * 0.63212055f) + 0.36787945f;
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float f) {
            float fViscousFluid = VISCOUS_FLUID_NORMALIZE * viscousFluid(f);
            return fViscousFluid > 0.0f ? fViscousFluid + VISCOUS_FLUID_OFFSET : fViscousFluid;
        }
    }
}
