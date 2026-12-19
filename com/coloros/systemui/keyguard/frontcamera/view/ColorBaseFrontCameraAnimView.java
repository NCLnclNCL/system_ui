package com.coloros.systemui.keyguard.frontcamera.view;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimator;
import com.coloros.systemui.keyguard.frontcamera.animator.AsyncValueAnimatorManager;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorBaseFrontCameraAnimView extends SurfaceView implements SurfaceHolder.Callback {
    private static final int DRAW_VSYNC_DELAY = 16;
    private static final float SCREEN_ROTATION_IN_ROTATION_270 = 90.0f;
    private static final float SCREEN_ROTATION_IN_ROTATION_90 = 270.0f;
    private static final String TAG = "ColorBaseFrontCameraAnimView";
    private AsyncValueAnimatorManager mAnimatorManager;
    protected int mBottom;
    protected int mCurScreenRotation;
    protected int mExpandSize;
    private boolean mFollowScreenRotation;
    private SurfaceHolder mHolder;
    protected boolean mIsFadingOut;
    protected int mLastScreenRotation;
    protected int mLeft;
    private Handler mMainHandler;
    protected int mRight;
    private boolean mRunning;
    protected boolean mStayOnWhenDrawEnd;
    protected int mTop;
    private Runnable mUpdateRunnable;
    private int mVerticalX;
    private int mVerticalY;
    private WindowManager.LayoutParams mWindowLayoutParams;
    protected WindowManager mWindowManager;
    protected Handler mWorkHandler;
    private HandlerThread mWorkThread;

    protected abstract AsyncValueAnimator[] getAnimators();

    protected abstract WindowManager.LayoutParams getWindowLayoutParams();

    public abstract void initView(Context context);

    protected abstract void onDrawFrame(Canvas canvas);

    protected void onFrontCameraAnimationStop() {
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
    }

    public ColorBaseFrontCameraAnimView(Context context) {
        this(context, true);
    }

    public ColorBaseFrontCameraAnimView(Context context, boolean z) {
        this(context, null, 0, 0, z);
    }

    public ColorBaseFrontCameraAnimView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, true);
    }

    public ColorBaseFrontCameraAnimView(Context context, AttributeSet attributeSet, int i, int i2, boolean z) {
        super(context, attributeSet, i, i2);
        this.mVerticalX = Integer.MIN_VALUE;
        this.mVerticalY = Integer.MIN_VALUE;
        if (z) {
            init();
        }
    }

    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        startAnimation();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        this.mHolder.removeCallback(this);
        this.mWorkHandler.removeCallbacksAndMessages(null);
        stopAnimation(true);
        this.mWorkThread.quitSafely();
    }

    private void init() {
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mMainHandler = new Handler(Looper.getMainLooper());
        this.mWorkThread = new HandlerThread("Pinhole Animation SurfaceView WorkThread");
        this.mWorkThread.setPriority(10);
        this.mWorkThread.start();
        this.mWorkHandler = new Handler(this.mWorkThread.getLooper());
        this.mAnimatorManager = new AsyncValueAnimatorManager();
        this.mHolder = getHolder();
        this.mHolder.addCallback(this);
        this.mHolder.setFormat(-2);
        setZOrderOnTop(true);
        this.mUpdateRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.view.-$$Lambda$ColorBaseFrontCameraAnimView$OBOlNmBeWZg0B99OcEiphMlZ4iA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.update();
            }
        };
    }

    protected void initPositionParamsIfNeed() {
        if (this.mLeft == 0 && this.mTop == 0 && this.mRight == 0 && this.mBottom == 0) {
            try {
                String[] strArrSplit = KeyguardFeatureOption.getPinholeFrontCameraPositon().split(":");
                String[] strArrSplit2 = strArrSplit[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR);
                String[] strArrSplit3 = strArrSplit[1].split(NavigationBarInflaterView.BUTTON_SEPARATOR);
                this.mLeft = Integer.parseInt(strArrSplit2[0]);
                this.mTop = Integer.parseInt(strArrSplit2[1]);
                this.mRight = Integer.parseInt(strArrSplit3[0]);
                this.mBottom = Integer.parseInt(strArrSplit3[1]);
                if (strArrSplit.length > 2) {
                    this.mExpandSize = Integer.parseInt(strArrSplit[2]);
                }
            } catch (Exception unused) {
                KgdLogUtil.normal(TAG, "get positon fails");
            }
        }
    }

    public void startAnimation() {
        synchronized (this) {
            if (!this.mRunning) {
                this.mRunning = true;
                this.mAnimatorManager.playTogether(getAnimators());
                this.mWorkHandler.post(this.mUpdateRunnable);
            }
        }
    }

    public void stopAnimation() {
        stopAnimation(false);
    }

    public void stopAnimation(boolean z) {
        synchronized (this) {
            if (this.mRunning || z) {
                if (this.mRunning) {
                    notifyAnimationStop();
                }
                this.mRunning = false;
                this.mWorkHandler.removeCallbacks(this.mUpdateRunnable);
                if (!this.mStayOnWhenDrawEnd || z || this.mIsFadingOut) {
                    execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.view.-$$Lambda$ColorBaseFrontCameraAnimView$VgwEB920OG1fpDGh6DHmaogA6Ks
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$stopAnimation$0$ColorBaseFrontCameraAnimView();
                        }
                    });
                }
            }
        }
    }

    public /* synthetic */ void lambda$stopAnimation$0$ColorBaseFrontCameraAnimView() {
        try {
            this.mWindowManager.removeViewImmediate(this);
        } catch (Exception unused) {
            Log.d(TAG, "removeViewImmediate fails");
        }
    }

    public void cancelAnimation() {
        stopAnimation();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update() {
        synchronized (this) {
            if (this.mRunning) {
                this.mAnimatorManager.updateCurrentTime();
                drawFrame();
                if (this.mAnimatorManager.isInAnimationTime()) {
                    this.mWorkHandler.postDelayed(this.mUpdateRunnable, Math.max(0L, 16 - Math.abs(SystemClock.elapsedRealtime() - this.mAnimatorManager.getCurrentTime())));
                } else {
                    stopAnimation();
                }
            }
        }
    }

    private void drawFrame() {
        Canvas canvasLockCanvas = this.mHolder.lockCanvas();
        if (canvasLockCanvas != null) {
            if (this.mFollowScreenRotation) {
                updateScreenRotation(canvasLockCanvas);
            }
            onDrawFrame(canvasLockCanvas);
            this.mHolder.unlockCanvasAndPost(canvasLockCanvas);
        }
    }

    public void addToWindow() {
        this.mWindowLayoutParams = getWindowLayoutParams();
        if (this.mWindowLayoutParams != null) {
            this.mCurScreenRotation = this.mWindowManager.getDefaultDisplay().getRotation();
            int i = this.mCurScreenRotation;
            if (i != this.mLastScreenRotation) {
                this.mLastScreenRotation = i;
                updateLayoutParams();
            }
            execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.view.-$$Lambda$ColorBaseFrontCameraAnimView$u2XhTawNaJxxQvmeo-GCmLGcMUY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$addToWindow$1$ColorBaseFrontCameraAnimView();
                }
            });
        }
    }

    public /* synthetic */ void lambda$addToWindow$1$ColorBaseFrontCameraAnimView() {
        try {
            this.mWindowManager.addView(this, this.mWindowLayoutParams);
        } catch (Exception unused) {
            Log.d(TAG, "add window fails");
        }
    }

    protected Number animateValue(AsyncValueAnimator asyncValueAnimator) {
        if (asyncValueAnimator != null && this.mAnimatorManager.containsAnimator(asyncValueAnimator)) {
            return asyncValueAnimator.getFractionValues(this.mAnimatorManager.getTimeFraction(asyncValueAnimator));
        }
        return 0;
    }

    protected Number animateValue(AsyncValueAnimator... asyncValueAnimatorArr) {
        if (asyncValueAnimatorArr == null) {
            return 0;
        }
        if (asyncValueAnimatorArr.length == 1) {
            return animateValue(asyncValueAnimatorArr[0]);
        }
        AsyncValueAnimator asyncValueAnimator = null;
        for (AsyncValueAnimator asyncValueAnimator2 : asyncValueAnimatorArr) {
            if (asyncValueAnimator2 != null && getCurrentPlayTime() >= asyncValueAnimator2.getStartDelay()) {
                if (getCurrentPlayTime() - asyncValueAnimator2.getStartDelay() <= asyncValueAnimator2.getDuration()) {
                    return animateValue(asyncValueAnimator2);
                }
                asyncValueAnimator = asyncValueAnimator2;
            }
        }
        if (asyncValueAnimator == null) {
            return 0;
        }
        return animateValue(asyncValueAnimator);
    }

    protected long getCurrentPlayTime() {
        return this.mAnimatorManager.getCurrentPlayTime();
    }

    protected void setStayOnWhenDrawEnd(boolean z) {
        this.mStayOnWhenDrawEnd = z;
    }

    public void setAsyncValueAnimatorManager(AsyncValueAnimatorManager asyncValueAnimatorManager) {
        this.mAnimatorManager = asyncValueAnimatorManager;
    }

    public AsyncValueAnimatorManager getAsyncValueAnimatorManager() {
        return this.mAnimatorManager;
    }

    public void setFollowScreenRotation(boolean z) {
        this.mFollowScreenRotation = z;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        KgdLogUtil.normal(TAG, "onConfigurationChanged");
        synchronized (this) {
            if (!this.mRunning && this.mFollowScreenRotation) {
                drawFrame();
            }
        }
    }

    private void updateScreenRotation(Canvas canvas) {
        WindowManager windowManager = this.mWindowManager;
        if (windowManager == null || this.mWindowLayoutParams == null) {
            return;
        }
        this.mCurScreenRotation = windowManager.getDefaultDisplay().getRotation();
        int i = this.mCurScreenRotation;
        if (i == 1) {
            canvas.rotate(SCREEN_ROTATION_IN_ROTATION_90, canvas.getWidth() / 2, canvas.getHeight() / 2);
        } else if (i == 3) {
            canvas.rotate(SCREEN_ROTATION_IN_ROTATION_270, canvas.getWidth() / 2, canvas.getHeight() / 2);
        }
        int i2 = this.mCurScreenRotation;
        if (i2 != this.mLastScreenRotation) {
            this.mLastScreenRotation = i2;
            updateLayoutParams();
            execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.view.-$$Lambda$ColorBaseFrontCameraAnimView$0qFX3pDGoRkFWsy6bNC-0Ma7BGk
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateScreenRotation$2$ColorBaseFrontCameraAnimView();
                }
            });
        }
    }

    public /* synthetic */ void lambda$updateScreenRotation$2$ColorBaseFrontCameraAnimView() {
        try {
            this.mWindowManager.updateViewLayout(this, this.mWindowLayoutParams);
        } catch (Exception unused) {
            Log.d(TAG, "update fails");
        }
    }

    protected void updateLayoutParams() {
        if (this.mVerticalX == Integer.MIN_VALUE && this.mVerticalY == Integer.MIN_VALUE) {
            this.mVerticalX = this.mWindowLayoutParams.x;
            this.mVerticalY = this.mWindowLayoutParams.y;
        }
        int i = this.mCurScreenRotation;
        if (i == 0) {
            WindowManager.LayoutParams layoutParams = this.mWindowLayoutParams;
            layoutParams.x = this.mVerticalX;
            layoutParams.y = this.mVerticalY;
        } else if (i == 1) {
            WindowManager.LayoutParams layoutParams2 = this.mWindowLayoutParams;
            layoutParams2.x = this.mVerticalY;
            layoutParams2.y = (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth() - this.mVerticalX) - this.mWindowLayoutParams.height;
        } else {
            if (i != 3) {
                return;
            }
            this.mWindowLayoutParams.x = (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayHeight() - this.mVerticalY) - this.mWindowLayoutParams.width;
            this.mWindowLayoutParams.y = this.mVerticalX;
        }
    }

    public void notifyAnimationStop() {
        onFrontCameraAnimationStop();
    }

    protected boolean isBitmapAvailable(Bitmap bitmap) {
        return (bitmap == null || bitmap.isRecycled()) ? false : true;
    }

    public void updateViewSize(int i, int i2, int i3, int i4) {
        this.mLeft = i;
        this.mTop = i2;
        this.mRight = i3;
        this.mBottom = i4;
    }

    protected void execInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            this.mMainHandler.post(runnable);
        }
    }
}
