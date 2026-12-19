package com.coloros.systemui.keyguard.combineunlock;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcel;
import android.view.WindowManager;
import android.widget.ImageView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.R;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCombineUnlockDozeViewCtrl extends KeyguardUpdateMonitorCallback {
    private static final String TAG = "KeyguardCombineUnlockDozeViewCtrl";
    private static final int TALK_TO_SF_CODE_21003 = 21003;
    public static final int TYPE_SYSTEM_DOZE_FACE_VIEW = 2315;
    private int mAlpha;
    private Runnable mAnimRunnable;
    protected boolean mCombineUnlockRunning;
    private boolean mCompose;
    protected Context mContext;
    private ImageView mDozeFaceView;
    private ColorAnimationDrawable mFaceDetectingDrawable;
    protected boolean mFaceFpCombineUnlock;
    private int mHeight;
    protected Handler mMainHandler;
    private int mMarginTop;
    private int mWidth;
    private WindowManager mWindowManager;

    public KeyguardCombineUnlockDozeViewCtrl(Context context) {
        this.mContext = context;
        if (!KeyguardFeatureOption.isSupportFaceUnlock() || KeyguardFeatureOption.isSupportMotorHardWare()) {
            return;
        }
        this.mMainHandler = new Handler(Looper.getMainLooper());
        this.mWindowManager = (WindowManager) context.getSystemService("window");
        initDisplaySize();
    }

    public void updateDozeFaceViewAnim(final boolean z) {
        if (KeyguardFeatureOption.isSupportFaceUnlock() && !KeyguardFeatureOption.isSupportMotorHardWare() && this.mFaceFpCombineUnlock) {
            Runnable runnable = this.mAnimRunnable;
            if (runnable != null) {
                this.mMainHandler.removeCallbacks(runnable);
            }
            this.mAnimRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.combineunlock.-$$Lambda$KeyguardCombineUnlockDozeViewCtrl$bXmAmdMmj_gSx9zche0InSSWwV0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateDozeFaceViewAnim$0$KeyguardCombineUnlockDozeViewCtrl(z);
                }
            };
            execInMainThread(this.mAnimRunnable);
        }
    }

    public /* synthetic */ void lambda$updateDozeFaceViewAnim$0$KeyguardCombineUnlockDozeViewCtrl(boolean z) {
        if (z && this.mCombineUnlockRunning && KeyguardUpdateMonitor.getInstance(this.mContext).isDreaming()) {
            startDozeFaceViewAnim();
        } else {
            stopDozeFaceViewAnim();
        }
    }

    private void startDozeFaceViewAnim() {
        KgdLogUtil.normal(TAG, "startDozeFaceViewAnim");
        composeDozeViewLayerImpl(true);
        if (this.mDozeFaceView == null) {
            this.mDozeFaceView = new ImageView(this.mContext);
        }
        if (this.mFaceDetectingDrawable == null) {
            this.mFaceDetectingDrawable = LockIconHelper.getInstance(this.mContext).getFaceDetectingAnim();
            setAlpha(this.mAlpha);
        }
        this.mDozeFaceView.setImageDrawable(this.mFaceDetectingDrawable);
        this.mDozeFaceView.setScaleType(ImageView.ScaleType.CENTER);
        if (!this.mDozeFaceView.isAttachedToWindow()) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.width = this.mWidth;
            layoutParams.height = this.mHeight;
            layoutParams.y = this.mMarginTop;
            layoutParams.gravity = 49;
            layoutParams.format = -2;
            layoutParams.windowAnimations = -1;
            layoutParams.type = 2315;
            layoutParams.flags = layoutParams.flags | 8 | 16 | 256 | 512;
            layoutParams.privateFlags |= 16;
            layoutParams.setTitle("OnScreenFingerprintFaceDozeView");
            try {
                this.mWindowManager.addView(this.mDozeFaceView, layoutParams);
            } catch (Exception unused) {
                KgdLogUtil.normal(TAG, "has already been added to the window manager.");
            }
        }
        this.mDozeFaceView.setAlpha(1.0f);
        this.mFaceDetectingDrawable.start();
    }

    private void stopDozeFaceViewAnim() {
        if (this.mDozeFaceView == null || this.mFaceDetectingDrawable == null) {
            return;
        }
        KgdLogUtil.normal(TAG, "stopDozeFaceViewAnim");
        if (this.mFaceDetectingDrawable.isRunning()) {
            this.mFaceDetectingDrawable.stop();
        }
        this.mDozeFaceView.setAlpha(0.0f);
    }

    public void resetDozeFaceView() {
        composeDozeViewLayerImpl(false);
        updateDozeFaceViewAnim(false);
        ColorAnimationDrawable colorAnimationDrawable = this.mFaceDetectingDrawable;
        if (colorAnimationDrawable != null && colorAnimationDrawable.isRunning()) {
            this.mFaceDetectingDrawable.stop();
        }
        ImageView imageView = this.mDozeFaceView;
        if (imageView != null) {
            imageView.setImageDrawable(null);
            try {
                this.mWindowManager.removeViewImmediate(this.mDozeFaceView);
                this.mDozeFaceView = null;
            } catch (Exception unused) {
                KgdLogUtil.normal(TAG, "DozeFaceView remove fails");
            }
        }
        this.mFaceDetectingDrawable = null;
    }

    protected void execInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            this.mMainHandler.postAtFrontOfQueue(runnable);
        }
    }

    public void setAlpha(int i) {
        this.mAlpha = i;
        ColorAnimationDrawable colorAnimationDrawable = this.mFaceDetectingDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.setAlpha(i);
        }
    }

    public void composeDozeViewLayerImpl(boolean z) {
        if (this.mCompose == z) {
            return;
        }
        try {
            KgdLogUtil.normal(TAG, "composeDozeViewLayerImpl " + z);
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInterfaceToken("android.ui.ISurfaceComposer");
            parcelObtain.writeString("OnScreenFingerprintFaceDozeView");
            parcelObtain.writeBoolean(!z);
            KeyguardUtils.talkToSurfaceFlinger(TALK_TO_SF_CODE_21003, parcelObtain);
            this.mCompose = z;
        } catch (Exception unused) {
        }
    }

    @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
    public void onResolutionChanged() {
        super.onResolutionChanged();
        initDisplaySize();
    }

    private void initDisplaySize() {
        Resources resources = this.mContext.getResources();
        KgdLogUtil.normal(TAG, "densityDpi=" + resources.getConfiguration().densityDpi);
        this.mWidth = resources.getDimensionPixelSize(R.dimen.keyguard_lock_width);
        this.mHeight = resources.getDimensionPixelSize(R.dimen.keyguard_lock_height);
        this.mMarginTop = resources.getDimensionPixelSize(R.dimen.status_bar_height);
    }
}
