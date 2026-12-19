package com.android.systemui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.RectF;
import android.os.Handler;
import android.util.ArrayMap;
import android.util.Property;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin;
import com.android.systemui.statusbar.FlingAnimationUtils;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorDeleteSoundManager;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeHelper implements Gefingerpoken {
    private static final boolean CONSTRAIN_SWIPE = true;
    private static final boolean DEBUG = false;
    private static final boolean DEBUG_INVALIDATE = false;
    private static final int DEFAULT_ESCAPE_ANIMATION_DURATION = 200;
    private static final boolean DISMISS_IF_SWIPED_FAR_ENOUGH = true;
    private static final boolean FADE_OUT_DURING_SWIPE = true;
    private static final int MAX_DISMISS_VELOCITY = 4000;
    private static final int MAX_ESCAPE_ANIMATION_DURATION = 400;
    static final float MAX_SCROLL_SIZE_FRACTION = 0.3f;
    private static final boolean SLOW_ANIMATIONS = false;
    private static final int SNAP_ANIM_LEN = 150;
    public static final float SWIPED_FAR_ENOUGH_SIZE_FRACTION = 0.6f;
    private static final float SWIPE_ESCAPE_VELOCITY = 500.0f;
    static final float SWIPE_PROGRESS_FADE_END = 0.5f;
    static final String TAG = "com.android.systemui.SwipeHelper";
    public static final int X = 0;
    public static final int Y = 1;
    private final Callback mCallback;
    private boolean mCanCurrViewBeDimissed;
    private final Context mContext;
    private View mCurrView;
    private float mDensityScale;
    private boolean mDisableHwLayers;
    private boolean mDragging;
    private final boolean mFadeDependingOnAmountSwiped;
    private final FalsingManager mFalsingManager;
    private final int mFalsingThreshold;
    private final FlingAnimationUtils mFlingAnimationUtils;
    private float mInitialTouchPos;
    private boolean mLongPressSent;
    private boolean mMenuRowIntercepting;
    private float mPagingTouchSlop;
    private float mPerpendicularInitialTouchPos;
    private boolean mSnappingChild;
    private final int mSwipeDirection;
    private boolean mTouchAboveFalsingThreshold;
    private Runnable mWatchLongPress;
    private float mMinSwipeProgress = 0.0f;
    private float mMaxSwipeProgress = 1.0f;
    private float mTranslation = 0.0f;
    private final int[] mTmpPos = new int[2];
    private final ArrayMap<View, Animator> mDismissPendingMap = new ArrayMap<>();
    protected final Handler mHandler = new Handler();
    private final VelocityTracker mVelocityTracker = VelocityTracker.obtain();
    private final long mLongPressTimeout = (long) (ViewConfiguration.getLongPressTimeout() * 1.5f);

    protected long getMaxEscapeAnimDuration() {
        return 400L;
    }

    protected float getUnscaledEscapeVelocity() {
        return SWIPE_ESCAPE_VELOCITY;
    }

    protected boolean handleUpEvent(MotionEvent motionEvent, View view, float f, float f2) {
        return false;
    }

    protected void onChildSnappedBack(View view, float f) {
    }

    public void onDownUpdate(View view, MotionEvent motionEvent) {
    }

    protected void onMoveUpdate(View view, MotionEvent motionEvent, float f, float f2) {
    }

    protected void prepareDismissAnimation(View view, Animator animator) {
    }

    protected void prepareSnapBackAnimation(View view, Animator animator) {
    }

    public SwipeHelper(int i, Callback callback, Context context) {
        this.mContext = context;
        this.mCallback = callback;
        this.mSwipeDirection = i;
        this.mPagingTouchSlop = ViewConfiguration.get(context).getScaledPagingTouchSlop();
        Resources resources = context.getResources();
        this.mDensityScale = resources.getDisplayMetrics().density;
        this.mFalsingThreshold = resources.getDimensionPixelSize(R.dimen.swipe_helper_falsing_threshold);
        this.mFadeDependingOnAmountSwiped = resources.getBoolean(R.bool.config_fadeDependingOnAmountSwiped);
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mFlingAnimationUtils = new FlingAnimationUtils(context, getMaxEscapeAnimDuration() / 1000.0f);
        ColorDeleteSoundManager.getInstance().init();
    }

    public void setDensityScale(float f) {
        this.mDensityScale = f;
    }

    public void setPagingTouchSlop(float f) {
        this.mPagingTouchSlop = f;
    }

    public void setDisableHardwareLayers(boolean z) {
        this.mDisableHwLayers = z;
    }

    private float getPos(MotionEvent motionEvent) {
        return this.mSwipeDirection == 0 ? motionEvent.getX() : motionEvent.getY();
    }

    private float getPerpendicularPos(MotionEvent motionEvent) {
        return this.mSwipeDirection == 0 ? motionEvent.getY() : motionEvent.getX();
    }

    protected float getTranslation(View view) {
        return this.mSwipeDirection == 0 ? view.getTranslationX() : view.getTranslationY();
    }

    private float getVelocity(VelocityTracker velocityTracker) {
        return this.mSwipeDirection == 0 ? velocityTracker.getXVelocity() : velocityTracker.getYVelocity();
    }

    protected ObjectAnimator createTranslationAnimation(View view, float f) {
        return ObjectAnimator.ofFloat(view, (Property<View, Float>) (this.mSwipeDirection == 0 ? View.TRANSLATION_X : View.TRANSLATION_Y), f);
    }

    private float getPerpendicularVelocity(VelocityTracker velocityTracker) {
        return this.mSwipeDirection == 0 ? velocityTracker.getYVelocity() : velocityTracker.getXVelocity();
    }

    protected Animator getViewTranslationAnimator(View view, float f, ValueAnimator.AnimatorUpdateListener animatorUpdateListener) {
        ObjectAnimator objectAnimatorCreateTranslationAnimation = createTranslationAnimation(view, f);
        if (animatorUpdateListener != null) {
            objectAnimatorCreateTranslationAnimation.addUpdateListener(animatorUpdateListener);
        }
        return objectAnimatorCreateTranslationAnimation;
    }

    protected void setTranslation(View view, float f) {
        if (view == null) {
            return;
        }
        if (this.mSwipeDirection == 0) {
            view.setTranslationX(f);
        } else {
            view.setTranslationY(f);
        }
    }

    protected float getSize(View view) {
        return this.mSwipeDirection == 0 ? view.getMeasuredWidth() : view.getMeasuredHeight();
    }

    public void setMinSwipeProgress(float f) {
        this.mMinSwipeProgress = f;
    }

    public void setMaxSwipeProgress(float f) {
        this.mMaxSwipeProgress = f;
    }

    private float getSwipeProgressForOffset(View view, float f) {
        return Math.min(Math.max(this.mMinSwipeProgress, Math.abs(f / getSize(view))), this.mMaxSwipeProgress);
    }

    private float getSwipeAlpha(float f) {
        if (this.mFadeDependingOnAmountSwiped) {
            return Math.max(1.0f - f, 0.0f);
        }
        return 1.0f - Math.max(0.0f, Math.min(1.0f, f / 0.5f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSwipeProgressFromOffset(View view, boolean z) {
        updateSwipeProgressFromOffset(view, z, getTranslation(view));
    }

    private void updateSwipeProgressFromOffset(View view, boolean z, float f) {
        float swipeProgressForOffset = getSwipeProgressForOffset(view, f);
        if (!this.mCallback.updateSwipeProgress(view, z, swipeProgressForOffset) && z) {
            if (!this.mDisableHwLayers) {
                if (swipeProgressForOffset != 0.0f && swipeProgressForOffset != 1.0f) {
                    view.setLayerType(2, null);
                } else {
                    view.setLayerType(0, null);
                }
            }
            view.setAlpha(getSwipeAlpha(swipeProgressForOffset));
        }
        invalidateGlobalRegion(view);
    }

    public static void invalidateGlobalRegion(View view) {
        invalidateGlobalRegion(view, new RectF(view.getLeft(), view.getTop(), view.getRight(), view.getBottom()));
    }

    public static void invalidateGlobalRegion(View view, RectF rectF) {
        while (view.getParent() != null && (view.getParent() instanceof View)) {
            view = (View) view.getParent();
            view.getMatrix().mapRect(rectF);
            view.invalidate((int) Math.floor(rectF.left), (int) Math.floor(rectF.top), (int) Math.ceil(rectF.right), (int) Math.ceil(rectF.bottom));
        }
    }

    public void cancelLongPress() {
        Runnable runnable = this.mWatchLongPress;
        if (runnable != null) {
            this.mHandler.removeCallbacks(runnable);
            this.mWatchLongPress = null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:30:0x00b9  */
    /* JADX WARN: Code duplicated, block: B:38:0x00c8  */
    /* JADX WARN: Code duplicated, block: B:41:0x00d7 A[RETURN] */
    @Override // com.android.systemui.Gefingerpoken
    public boolean onInterceptTouchEvent(final MotionEvent motionEvent) {
        boolean z;
        NotificationMenuRowPlugin provider;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mDragging: " + this.mDragging + "--mLongPressSent: " + this.mLongPressSent + "--mMenuRowIntercepting--mCurrView: " + this.mCurrView + "--ev: " + motionEvent);
        }
        View view = this.mCurrView;
        if ((view instanceof ExpandableNotificationRow) && (provider = ((ExpandableNotificationRow) view).getProvider()) != null) {
            this.mMenuRowIntercepting = provider.onInterceptTouchEvent(this.mCurrView, motionEvent);
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mTouchAboveFalsingThreshold = false;
            this.mDragging = false;
            this.mSnappingChild = false;
            this.mLongPressSent = false;
            this.mVelocityTracker.clear();
            this.mCurrView = this.mCallback.getChildAtPosition(motionEvent);
            View view2 = this.mCurrView;
            if (view2 != null) {
                onDownUpdate(view2, motionEvent);
                this.mCanCurrViewBeDimissed = this.mCallback.canChildBeDismissed(this.mCurrView);
                this.mVelocityTracker.addMovement(motionEvent);
                this.mInitialTouchPos = getPos(motionEvent);
                this.mPerpendicularInitialTouchPos = getPerpendicularPos(motionEvent);
                this.mTranslation = getTranslation(this.mCurrView);
                if (this.mWatchLongPress == null) {
                    this.mWatchLongPress = new Runnable() { // from class: com.android.systemui.SwipeHelper.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SwipeHelper.this.mCurrView == null || SwipeHelper.this.mLongPressSent) {
                                return;
                            }
                            SwipeHelper.this.mLongPressSent = true;
                            SwipeHelper.this.mCurrView.getLocationOnScreen(SwipeHelper.this.mTmpPos);
                            int rawX = ((int) motionEvent.getRawX()) - SwipeHelper.this.mTmpPos[0];
                            int rawY = ((int) motionEvent.getRawY()) - SwipeHelper.this.mTmpPos[1];
                            if (SwipeHelper.this.mCurrView instanceof ExpandableNotificationRow) {
                                SwipeHelper.this.mCurrView.sendAccessibilityEvent(2);
                                ((ExpandableNotificationRow) SwipeHelper.this.mCurrView).doLongClickCallback(rawX, rawY);
                            }
                        }
                    };
                }
                this.mHandler.postDelayed(this.mWatchLongPress, this.mLongPressTimeout);
            }
        } else if (action == 1) {
            if (!this.mDragging || this.mLongPressSent || this.mMenuRowIntercepting) {
                z = true;
            } else {
                z = false;
            }
            this.mDragging = false;
            this.mCurrView = null;
            this.mLongPressSent = false;
            this.mMenuRowIntercepting = false;
            cancelLongPress();
            if (z) {
                return true;
            }
        } else if (action != 2) {
            if (action == 3) {
                if (this.mDragging) {
                    z = true;
                } else {
                    z = true;
                }
                this.mDragging = false;
                this.mCurrView = null;
                this.mLongPressSent = false;
                this.mMenuRowIntercepting = false;
                cancelLongPress();
                if (z) {
                    return true;
                }
            }
        } else if (this.mCurrView != null && !this.mLongPressSent) {
            this.mVelocityTracker.addMovement(motionEvent);
            float pos = getPos(motionEvent);
            float perpendicularPos = getPerpendicularPos(motionEvent);
            float f = pos - this.mInitialTouchPos;
            float f2 = perpendicularPos - this.mPerpendicularInitialTouchPos;
            if (Math.abs(f) > this.mPagingTouchSlop && Math.abs(f) > Math.abs(f2)) {
                if (this.mCallback.canChildBeDragged(this.mCurrView)) {
                    this.mCallback.onBeginDrag(this.mCurrView);
                    this.mDragging = true;
                    this.mInitialTouchPos = getPos(motionEvent);
                    this.mTranslation = getTranslation(this.mCurrView);
                }
                cancelLongPress();
            }
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mDragging: " + this.mDragging + "--mLongPressSent: " + this.mLongPressSent + "--mMenuRowIntercepting: " + this.mMenuRowIntercepting + "--return--");
        }
        return this.mDragging || this.mLongPressSent || this.mMenuRowIntercepting;
    }

    public void dismissChild(View view, float f, boolean z) {
        dismissChild(view, f, null, 0L, z, 0L, false);
    }

    public void dismissChild(final View view, float f, final Runnable runnable, long j, boolean z, long j2, boolean z2) {
        float size;
        long jMin;
        final boolean zCanChildBeDismissed = this.mCallback.canChildBeDismissed(view);
        boolean z3 = false;
        boolean z4 = view.getLayoutDirection() == 1;
        boolean z5 = f == 0.0f && (getTranslation(view) == 0.0f || z2) && this.mSwipeDirection == 1;
        boolean z6 = f == 0.0f && (getTranslation(view) == 0.0f || z2) && z4;
        if ((Math.abs(f) > getEscapeVelocity() && f < 0.0f) || (getTranslation(view) < 0.0f && !z2)) {
            z3 = true;
        }
        if (z3 || z6 || z5) {
            size = -getSize(view);
        } else {
            size = getSize(view);
        }
        float f2 = size;
        if (j2 == 0) {
            jMin = f != 0.0f ? Math.min(400L, (int) ((Math.abs(f2 - getTranslation(view)) * 1000.0f) / Math.abs(f))) : 200L;
        } else {
            jMin = j2;
        }
        if (!this.mDisableHwLayers) {
            view.setLayerType(2, null);
        }
        Animator viewTranslationAnimator = getViewTranslationAnimator(view, f2, new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.SwipeHelper.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                SwipeHelper.this.onTranslationUpdate(view, ((Float) valueAnimator.getAnimatedValue()).floatValue(), zCanChildBeDismissed);
            }
        });
        if (viewTranslationAnimator == null) {
            return;
        }
        if (z) {
            viewTranslationAnimator.setInterpolator(Interpolators.FAST_OUT_LINEAR_IN);
            viewTranslationAnimator.setDuration(jMin);
        } else {
            this.mFlingAnimationUtils.applyDismissing(viewTranslationAnimator, getTranslation(view), f2, f, getSize(view));
        }
        if (j > 0) {
            viewTranslationAnimator.setStartDelay(j);
        }
        viewTranslationAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.SwipeHelper.3
            private boolean mCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.mCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                SwipeHelper.this.updateSwipeProgressFromOffset(view, zCanChildBeDismissed);
                SwipeHelper.this.mDismissPendingMap.remove(view);
                View view2 = view;
                boolean zIsRemoved = view2 instanceof ExpandableNotificationRow ? ((ExpandableNotificationRow) view2).isRemoved() : false;
                if (!this.mCancelled || zIsRemoved) {
                    SwipeHelper.this.mCallback.onChildDismissed(view);
                }
                Runnable runnable2 = runnable;
                if (runnable2 != null) {
                    runnable2.run();
                }
                if (SwipeHelper.this.mDisableHwLayers) {
                    return;
                }
                view.setLayerType(0, null);
            }
        });
        prepareDismissAnimation(view, viewTranslationAnimator);
        this.mDismissPendingMap.put(view, viewTranslationAnimator);
        viewTranslationAnimator.start();
        if (z2) {
            ColorDeleteSoundManager.getInstance().playBackground();
        }
    }

    public void snapChild(final View view, final float f, float f2) {
        final boolean zCanChildBeDismissed = this.mCallback.canChildBeDismissed(view);
        Animator viewTranslationAnimator = getViewTranslationAnimator(view, f, new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.SwipeHelper.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                SwipeHelper.this.onTranslationUpdate(view, ((Float) valueAnimator.getAnimatedValue()).floatValue(), zCanChildBeDismissed);
            }
        });
        if (viewTranslationAnimator == null) {
            return;
        }
        viewTranslationAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.SwipeHelper.5
            boolean wasCancelled = false;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.wasCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                SwipeHelper.this.mSnappingChild = false;
                if (this.wasCancelled) {
                    return;
                }
                SwipeHelper.this.updateSwipeProgressFromOffset(view, zCanChildBeDismissed);
                SwipeHelper.this.onChildSnappedBack(view, f);
                SwipeHelper.this.mCallback.onChildSnappedBack(view, f);
            }
        });
        prepareSnapBackAnimation(view, viewTranslationAnimator);
        this.mSnappingChild = true;
        this.mFlingAnimationUtils.apply(viewTranslationAnimator, getTranslation(view), f, f2, Math.abs(f - getTranslation(view)));
        viewTranslationAnimator.start();
    }

    public void onTranslationUpdate(View view, float f, boolean z) {
        updateSwipeProgressFromOffset(view, z, f);
    }

    private void snapChildInstantly(View view) {
        boolean zCanChildBeDismissed = this.mCallback.canChildBeDismissed(view);
        setTranslation(view, 0.0f);
        updateSwipeProgressFromOffset(view, zCanChildBeDismissed);
    }

    public void snapChildIfNeeded(View view, boolean z, float f) {
        if ((this.mDragging && this.mCurrView == view) || this.mSnappingChild) {
            return;
        }
        Animator animator = this.mDismissPendingMap.get(view);
        boolean z2 = true;
        if (animator != null) {
            animator.cancel();
        } else if (getTranslation(view) == 0.0f) {
            z2 = false;
        }
        if (z2) {
            if (z) {
                snapChild(view, f, 0.0f);
            } else {
                snapChildInstantly(view);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:29:0x0082  */
    /* JADX WARN: Code duplicated, block: B:31:0x0086  */
    /* JADX WARN: Code duplicated, block: B:33:0x009a  */
    /* JADX WARN: Code duplicated, block: B:36:0x00a4  */
    /* JADX WARN: Code duplicated, block: B:39:0x00ab  */
    /* JADX WARN: Code duplicated, block: B:41:0x00b9 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:42:0x00bb  */
    /* JADX WARN: Code duplicated, block: B:43:0x00bd  */
    /* JADX WARN: Code duplicated, block: B:44:0x00bf  */
    /* JADX WARN: Code duplicated, block: B:46:0x00ca  */
    /* JADX WARN: Code duplicated, block: B:48:0x00fa  */
    /* JADX WARN: Code duplicated, block: B:51:0x00ff  */
    /* JADX WARN: Code duplicated, block: B:53:0x011c  */
    /* JADX WARN: Code duplicated, block: B:55:0x0122  */
    /* JADX WARN: Code duplicated, block: B:56:0x012d  */
    @Override // com.android.systemui.Gefingerpoken
    public boolean onTouchEvent(MotionEvent motionEvent) {
        float velocity;
        View view;
        float pos;
        float fAbs;
        float size;
        float f;
        float constrainSwipeStartPosition;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--mLongPressSent: " + this.mLongPressSent + "--mMenuRowIntercepting: " + this.mMenuRowIntercepting + "--mDragging: " + this.mDragging + "--mCallback.getChildAtPosition(ev): " + this.mCallback.getChildAtPosition(motionEvent) + "--ev: " + motionEvent);
        }
        if (this.mLongPressSent && !this.mMenuRowIntercepting) {
            return true;
        }
        if (!this.mDragging && !this.mMenuRowIntercepting) {
            if (this.mCallback.getChildAtPosition(motionEvent) != null) {
                onInterceptTouchEvent(motionEvent);
                return true;
            }
            cancelLongPress();
            return false;
        }
        this.mVelocityTracker.addMovement(motionEvent);
        int action = motionEvent.getAction();
        if (action == 1) {
            if (this.mCurrView != null) {
                this.mVelocityTracker.computeCurrentVelocity(1000, getMaxVelocity());
                velocity = getVelocity(this.mVelocityTracker);
                view = this.mCurrView;
                if (!handleUpEvent(motionEvent, view, velocity, getTranslation(view))) {
                    if (isDismissGesture(motionEvent)) {
                        dismissChild(this.mCurrView, velocity, !swipedFastEnough());
                    } else {
                        this.mCallback.onDragCancelled(this.mCurrView);
                        snapChild(this.mCurrView, 0.0f, velocity);
                    }
                    this.mCurrView = null;
                }
                this.mDragging = false;
            }
        } else if (action == 2) {
            if (this.mCurrView != null) {
                pos = getPos(motionEvent) - this.mInitialTouchPos;
                fAbs = Math.abs(pos);
                if (fAbs >= getFalsingThreshold()) {
                    this.mTouchAboveFalsingThreshold = true;
                }
                if (!this.mCallback.canChildBeDismissedInDirection(this.mCurrView, pos > 0.0f)) {
                    size = getSize(this.mCurrView);
                    f = 0.3f * size;
                    if (fAbs >= size) {
                        constrainSwipeStartPosition = this.mCallback.getConstrainSwipeStartPosition();
                        if (fAbs > constrainSwipeStartPosition) {
                            float fSignum = (int) (constrainSwipeStartPosition * Math.signum(pos));
                            pos = fSignum + (f * ((float) Math.sin(((double) ((pos - fSignum) / size)) * 1.5707963267948966d)));
                        }
                    } else if (pos > 0.0f) {
                        pos = f;
                    } else {
                        pos = -f;
                    }
                }
                setTranslation(this.mCurrView, this.mTranslation + pos);
                updateSwipeProgressFromOffset(this.mCurrView, this.mCanCurrViewBeDimissed);
                onMoveUpdate(this.mCurrView, motionEvent, this.mTranslation + pos, pos);
            }
        } else if (action != 3) {
            if (action == 4) {
                if (this.mCurrView != null) {
                    pos = getPos(motionEvent) - this.mInitialTouchPos;
                    fAbs = Math.abs(pos);
                    if (fAbs >= getFalsingThreshold()) {
                        this.mTouchAboveFalsingThreshold = true;
                    }
                    if (!this.mCallback.canChildBeDismissedInDirection(this.mCurrView, pos > 0.0f)) {
                        size = getSize(this.mCurrView);
                        f = 0.3f * size;
                        if (fAbs >= size) {
                            constrainSwipeStartPosition = this.mCallback.getConstrainSwipeStartPosition();
                            if (fAbs > constrainSwipeStartPosition) {
                                float fSignum2 = (int) (constrainSwipeStartPosition * Math.signum(pos));
                                pos = fSignum2 + (f * ((float) Math.sin(((double) ((pos - fSignum2) / size)) * 1.5707963267948966d)));
                            }
                        } else if (pos > 0.0f) {
                            pos = f;
                        } else {
                            pos = -f;
                        }
                    }
                    setTranslation(this.mCurrView, this.mTranslation + pos);
                    updateSwipeProgressFromOffset(this.mCurrView, this.mCanCurrViewBeDimissed);
                    onMoveUpdate(this.mCurrView, motionEvent, this.mTranslation + pos, pos);
                }
            }
        } else if (this.mCurrView != null) {
            this.mVelocityTracker.computeCurrentVelocity(1000, getMaxVelocity());
            velocity = getVelocity(this.mVelocityTracker);
            view = this.mCurrView;
            if (!handleUpEvent(motionEvent, view, velocity, getTranslation(view))) {
                if (isDismissGesture(motionEvent)) {
                    dismissChild(this.mCurrView, velocity, !swipedFastEnough());
                } else {
                    this.mCallback.onDragCancelled(this.mCurrView);
                    snapChild(this.mCurrView, 0.0f, velocity);
                }
                this.mCurrView = null;
            }
            this.mDragging = false;
        }
        return true;
    }

    private int getFalsingThreshold() {
        return (int) (this.mFalsingThreshold * this.mCallback.getFalsingThresholdFactor());
    }

    private float getMaxVelocity() {
        return this.mDensityScale * 4000.0f;
    }

    protected float getEscapeVelocity() {
        return getUnscaledEscapeVelocity() * this.mDensityScale;
    }

    protected boolean swipedFarEnough() {
        return Math.abs(getTranslation(this.mCurrView)) > getSize(this.mCurrView) * 0.6f;
    }

    public boolean isDismissGesture(MotionEvent motionEvent) {
        float translation = getTranslation(this.mCurrView);
        if (motionEvent.getActionMasked() != 1 || this.mFalsingManager.isUnlockingDisabled() || isFalseGesture(motionEvent)) {
            return false;
        }
        if (swipedFastEnough() || swipedFarEnough()) {
            return this.mCallback.canChildBeDismissedInDirection(this.mCurrView, (translation > 0.0f ? 1 : (translation == 0.0f ? 0 : -1)) > 0);
        }
        return false;
    }

    public boolean isFalseGesture(MotionEvent motionEvent) {
        boolean zIsAntiFalsingNeeded = this.mCallback.isAntiFalsingNeeded();
        if (this.mFalsingManager.isClassiferEnabled()) {
            if (zIsAntiFalsingNeeded && this.mFalsingManager.isFalseTouch()) {
                return true;
            }
        } else if (zIsAntiFalsingNeeded && !this.mTouchAboveFalsingThreshold) {
            return true;
        }
        return false;
    }

    protected boolean swipedFastEnough() {
        float velocity = getVelocity(this.mVelocityTracker);
        float translation = getTranslation(this.mCurrView);
        if (Math.abs(velocity) > getEscapeVelocity()) {
            if ((velocity > 0.0f) == (translation > 0.0f)) {
                return true;
            }
        }
        return false;
    }

    public interface Callback {
        boolean canChildBeDismissed(View view);

        default boolean canChildBeDragged(View view) {
            return true;
        }

        View getChildAtPosition(MotionEvent motionEvent);

        default int getConstrainSwipeStartPosition() {
            return 0;
        }

        float getFalsingThresholdFactor();

        boolean isAntiFalsingNeeded();

        void onBeginDrag(View view);

        void onChildDismissed(View view);

        void onChildSnappedBack(View view, float f);

        void onDragCancelled(View view);

        boolean updateSwipeProgress(View view, boolean z, float f);

        default boolean canChildBeDismissedInDirection(View view, boolean z) {
            return canChildBeDismissed(view);
        }
    }
}
