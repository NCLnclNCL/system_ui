package com.coloros.systemui.keyguard.view;

import android.app.ActivityTaskManager;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Trace;
import android.provider.Settings;
import android.view.IWallpaperVisibilityListener;
import android.view.IWindowManager;
import android.view.WindowManager;
import android.widget.ImageView;
import androidx.core.view.ViewCompat;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.glwallpaper.ImageWallpaperRenderer;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.systemui.aod.AodService;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.gesture.GestureSettingsValueProxy;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.stackdivider.ISplitScreenListener;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFakeAppLayer {
    public static final int HIDE_FAKE_LAYER_DELAY = 200;
    private static final int HIDE_FAKE_LAYER_VSYNC_DELAY = 16;
    private static final int RESET_TIMEOUT_AFTER_LAYER_COMPOSE = 1500;
    private static final int RESET_TIMEOUT_AFTER_VIEW_SHOW = 5000;
    private static final String TAG = "KeyguardFakeAppLayer";
    private static final int WALLPAPER_TYPE_DYNAMIC = 2;
    private static final int WALLPAPER_TYPE_IMAGE = 1;
    private static final int WALLPAPER_TYPE_NONE = 0;
    private static KeyguardFakeAppLayer sInstance;
    public static Handler sWorkHandler;
    private volatile int mAccepts;
    private volatile boolean mAppLayerShown;
    private Context mContext;
    private volatile ImageView mFakeAppLayer;
    private boolean mInDockStackMode;
    private KeyguardMonitor mKeyguardMonitor;
    private volatile BitmapDrawable mScreenShot;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private Runnable mVisibilityTask;
    private WallpaperManager mWallpaperManager;
    private int mWallpaperType;
    private boolean mWallpaperVisible;
    private WindowManager mWindowManager;
    private volatile boolean mComposed = true;
    private Runnable mResetTask = new Runnable() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.1
        @Override // java.lang.Runnable
        public void run() {
            KeyguardFakeAppLayer.this.hideImpl();
        }
    };
    private final IWallpaperVisibilityListener mWallpaperVisibilityListener = new IWallpaperVisibilityListener.Stub() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.2
        public void onWallpaperVisibilityChanged(boolean z, int i) throws RemoteException {
            KeyguardFakeAppLayer.this.mWallpaperVisible = z;
        }
    };
    private final ISplitScreenListener mDockedStackListener = new ISplitScreenListener() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.3
        @Override // com.coloros.systemui.stackdivider.ISplitScreenListener
        public void onDockedStackExistsChanged(boolean z) {
            KgdLogUtil.normal(KeyguardFakeAppLayer.TAG, "onDockedStackExistsChanged, exists=" + z);
            KeyguardFakeAppLayer.this.mInDockStackMode = z;
        }
    };
    private Handler mHandler = new Handler(Looper.getMainLooper());

    public static synchronized KeyguardFakeAppLayer getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new KeyguardFakeAppLayer(context);
        }
        return sInstance;
    }

    private KeyguardFakeAppLayer(Context context) {
        this.mContext = context;
        HandlerThread handlerThread = new HandlerThread(TAG);
        handlerThread.start();
        sWorkHandler = new Handler(handlerThread.getLooper());
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mWindowManager = (WindowManager) context.getSystemService("window");
        this.mWallpaperManager = (WallpaperManager) context.getSystemService("wallpaper");
        initWithDependency();
    }

    private void initWithDependency() {
        this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KeyguardFakeAppLayer.this.mWallpaperVisible = ((IWindowManager) Dependency.get(IWindowManager.class)).registerWallpaperVisibilityListener(KeyguardFakeAppLayer.this.mWallpaperVisibilityListener, 0);
                } catch (Exception e) {
                    KgdLogUtil.normal(KeyguardFakeAppLayer.TAG, "RegisterWallpaperVisibilityListener Exception" + e.getMessage());
                }
                ((Divider) SysUiServiceProvider.getComponent(KeyguardFakeAppLayer.this.mContext, Divider.class)).addCallback(KeyguardFakeAppLayer.this.mDockedStackListener);
                KeyguardFakeAppLayer.this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
            }
        });
    }

    public void onStartGoingToSleep() {
        this.mAppLayerShown = false;
        setFakeAppLayerVisibility(false, 0);
        boolean zIsKeyguardShowing = this.mUpdateMonitor.isKeyguardShowing();
        if (KeyguardVerifyManager.getInstance(this.mContext).needVerify()) {
            KgdLogUtil.normal(TAG, "onStartGoingToSleep, need verify");
            this.mAccepts = 0;
        } else if (skipForOppoLauncher()) {
            KgdLogUtil.normal(TAG, "onStartGoingToSleep, recents");
            this.mAccepts = 0;
        } else if (this.mInDockStackMode) {
            KgdLogUtil.normal(TAG, "onStartGoingToSleep, in DockStackMode");
            this.mAccepts = 0;
        } else if (zIsKeyguardShowing) {
            KgdLogUtil.normal(TAG, "onStartGoingToSleep, showing");
            this.mAccepts = 0;
        } else if (this.mContext.getResources().getConfiguration().orientation == 1) {
            this.mAccepts = 2;
        } else {
            this.mAccepts = 1;
        }
        if (zIsKeyguardShowing) {
            return;
        }
        if (this.mWallpaperVisible) {
            if (this.mWallpaperManager.getWallpaperInfo(KeyguardUpdateMonitor.getCurrentUser()) == null) {
                this.mWallpaperType = 1;
                return;
            } else {
                this.mWallpaperType = 2;
                return;
            }
        }
        this.mWallpaperType = 0;
        if (this.mAccepts == 2) {
            this.mAccepts = 1;
        }
    }

    private Drawable processWallpaperDrawable() {
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        Bitmap bitmapAsUser = this.mWallpaperManager.getBitmapAsUser(currentUser, false);
        if (bitmapAsUser != null && !bitmapAsUser.isRecycled()) {
            int baseDisplayWidth = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth();
            int baseDisplayHeight = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayHeight();
            int width = bitmapAsUser.getWidth();
            int height = bitmapAsUser.getHeight();
            if (width <= baseDisplayWidth && height <= baseDisplayHeight) {
                return new BitmapDrawable(this.mContext.getResources(), bitmapAsUser);
            }
            Rect rect = new Rect(ImageWallpaperRenderer.mScissor);
            if (rect.width() <= 0 || rect.height() <= 0 || width < rect.width() || height < rect.height() || currentUser != 0) {
                return null;
            }
            KgdLogUtil.normal(TAG, "processWallpaperDrawable w=" + width + ", height=" + height + ", scissor=" + rect);
            return new BitmapDrawable(this.mContext.getResources(), Bitmap.createBitmap(bitmapAsUser, rect.left, rect.top, rect.width(), rect.height()));
        }
        return null;
    }

    public synchronized void setScreenshot(Bitmap bitmap) {
        try {
            if (bitmap != null) {
                if (this.mAccepts <= 0) {
                    KgdLogUtil.normal(TAG, "setScreenshot, cancel");
                    return;
                }
                this.mAccepts--;
                this.mScreenShot = new BitmapDrawable(bitmap);
                KgdLogUtil.normal(TAG, "setScreenshot, type=" + this.mWallpaperType + " " + this.mScreenShot.getIntrinsicWidth() + "x" + this.mScreenShot.getIntrinsicHeight());
            } else {
                if (this.mScreenShot != null) {
                    KgdLogUtil.normal(TAG, "setScreenshot, clear");
                }
                this.mScreenShot = null;
                this.mAccepts = 0;
            }
            setFakeAppLayerVisibility(false, 0);
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void setFakeAppLayerVisibility(final boolean z, int i) {
        boolean z2 = this.mFakeAppLayer != null;
        boolean zIsTouchDownNow = KeyguardFeatureOption.isSupportOnScreenFingerprint() ? OnScreenFingerprintControl.getInstanace(this.mContext).isTouchDownNow() : this.mUpdateMonitor.isFingerTouchDownNow();
        if (z == z2) {
            return;
        }
        if (z) {
            if (!this.mUpdateMonitor.isFaceDetectionRunning() && !zIsTouchDownNow) {
                KgdLogUtil.normal(TAG, "setFakeAppLayerVisibility, skip show");
                return;
            }
        } else {
            if (!this.mUpdateMonitor.isFaceDetectionRunning()) {
                if (!zIsTouchDownNow) {
                    if (!this.mUpdateMonitor.isBiometricAuthenticationSucceeded()) {
                        if (this.mComposed && !this.mAppLayerShown) {
                        }
                    }
                }
            }
            KgdLogUtil.normal(TAG, "setFakeAppLayerVisibility, skip hide");
            if (!this.mHandler.hasCallbacks(this.mResetTask)) {
                resetVisibility(1500L);
            }
            if (KeyguardFeatureOption.isSupportSideFingerprint() && !this.mUpdateMonitor.isKeyguardShowing()) {
                resetVisibility(200L);
            }
            return;
        }
        KgdLogUtil.normal(TAG, "setFakeAppLayerVisibility, show=" + z + ", delay=" + i);
        this.mHandler.removeCallbacks(this.mVisibilityTask);
        this.mVisibilityTask = new Runnable() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.5
            @Override // java.lang.Runnable
            public void run() {
                if (z) {
                    KeyguardFakeAppLayer.this.showImpl();
                } else {
                    KeyguardFakeAppLayer.this.hideImpl();
                }
            }
        };
        if (!z && i > 0) {
            this.mHandler.postDelayed(this.mVisibilityTask, i);
        } else if (Looper.myLooper() == Looper.getMainLooper()) {
            this.mVisibilityTask.run();
        } else {
            this.mHandler.postAtFrontOfQueue(this.mVisibilityTask);
        }
    }

    public synchronized void composeFakeAppLayer(boolean z) {
        try {
            if (z) {
                if (this.mFakeAppLayer != null) {
                    this.mHandler.removeCallbacks(this.mVisibilityTask);
                    KeyguardUtils.setStatusBarShow(false);
                    composeFakeAppLayerImpl(true);
                } else if (!this.mUpdateMonitor.isHasWakingUp()) {
                    KeyguardUtils.setStatusBarShow(false);
                } else {
                    KgdLogUtil.normal(TAG, "No screenshot and has waking-up");
                }
                if (!this.mInDockStackMode) {
                    resumeActivityForBiometricsUnlock();
                }
                finishDreamService();
            } else {
                this.mAppLayerShown = true;
                sWorkHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.6
                    @Override // java.lang.Runnable
                    public void run() {
                        if (KeyguardFakeAppLayer.this.mFakeAppLayer == null) {
                            if (KeyguardFakeAppLayer.this.mKeyguardMonitor != null && KeyguardFakeAppLayer.this.mKeyguardMonitor.isKeyguardFadingAway()) {
                                KeyguardUtils.setStatusBarShow(false);
                            }
                        } else {
                            KeyguardFakeAppLayer.this.composeFakeAppLayerImpl(false);
                        }
                        KeyguardFakeAppLayer.this.setScreenshot(null);
                    }
                }, 16L);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public boolean unlockWithoutTransition() {
        return this.mUpdateMonitor.isKeyguardGoingAway() || (this.mFakeAppLayer != null && this.mComposed);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showImpl() {
        if (this.mFakeAppLayer != null) {
            return;
        }
        boolean zIsSupportSideFingerprint = KeyguardFeatureOption.isSupportSideFingerprint();
        if (this.mScreenShot != null || this.mWallpaperType == 2) {
            if ((this.mUpdateMonitor.isKeyguardShowing() || this.mUpdateMonitor.isFaceDetectionRunning() || (zIsSupportSideFingerprint && this.mUpdateMonitor.isFingerTouchDownNow())) && !this.mUpdateMonitor.isKeyguardOccluded()) {
                Trace.traceBegin(8L, "FakeAppLayer#showImpl");
                KgdLogUtil.normal(TAG, "showImpl");
                composeFakeAppLayerImpl(false);
                this.mFakeAppLayer = new ImageView(this.mContext);
                if (this.mWallpaperType != 2) {
                    this.mFakeAppLayer.setImageDrawable(this.mScreenShot);
                }
                WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
                layoutParams.format = -2;
                layoutParams.type = 2015;
                layoutParams.setTitle(TAG);
                layoutParams.flags |= 1296;
                int i = this.mWallpaperType;
                if (i == 2) {
                    layoutParams.flags |= 1048576;
                } else if (i == 1) {
                    Drawable drawableProcessWallpaperDrawable = processWallpaperDrawable();
                    if (drawableProcessWallpaperDrawable == null) {
                        this.mFakeAppLayer = null;
                        KgdLogUtil.normal(TAG, "showImpl skip...");
                        return;
                    } else {
                        this.mFakeAppLayer.setBackground(drawableProcessWallpaperDrawable);
                        layoutParams.flags |= 8;
                    }
                } else {
                    this.mFakeAppLayer.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
                    layoutParams.flags |= 8;
                }
                layoutParams.privateFlags |= 16;
                this.mWindowManager.addView(this.mFakeAppLayer, layoutParams);
                resetVisibility(5000L);
                Trace.traceEnd(8L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideImpl() {
        composeFakeAppLayerImpl(false);
        if (this.mFakeAppLayer != null) {
            Trace.traceBegin(8L, "FakeAppLayer#hideImpl");
            KgdLogUtil.normal(TAG, "hideImpl");
            this.mHandler.removeCallbacks(this.mResetTask);
            this.mWindowManager.removeViewImmediate(this.mFakeAppLayer);
            this.mFakeAppLayer.setImageDrawable(null);
            this.mFakeAppLayer = null;
            Trace.traceEnd(8L);
        }
    }

    private void resetVisibility(long j) {
        KgdLogUtil.normal(TAG, "resetVisibility delay=" + j);
        this.mHandler.removeCallbacks(this.mResetTask);
        this.mHandler.postDelayed(this.mResetTask, j);
    }

    private boolean skipForOppoLauncher() {
        return Settings.Secure.getIntForUser(this.mContext.getContentResolver(), GestureSettingsValueProxy.KEY_LAUNCHER_STATE, -1, KeyguardUpdateMonitor.getCurrentUser()) == 2;
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer$7] */
    private void resumeActivityForBiometricsUnlock() {
        new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.7
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public Void doInBackground(Void... voidArr) {
                Trace.traceBegin(8L, "BiometricsUnlock.ResumeActivity");
                try {
                    KgdLogUtil.normal(KeyguardFakeAppLayer.TAG, "BiometricsUnlock, onAuthenticationSucceeded resume activity");
                    ActivityTaskManager.getService().keyguardGoingAway(1000);
                } catch (Exception unused) {
                }
                Trace.traceEnd(8L);
                return null;
            }
        }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer$8] */
    private void finishDreamService() {
        new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer.8
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public Void doInBackground(Void... voidArr) {
                AodService service = AodService.getService();
                if (service == null) {
                    return null;
                }
                Trace.traceBegin(8L, "BiometricsUnlock.finishDreamService");
                KgdLogUtil.normal(KeyguardFakeAppLayer.TAG, "BiometricsUnlock, onAuthenticationSucceeded finishDreamService");
                service.finish();
                Trace.traceEnd(8L);
                return null;
            }
        }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void composeFakeAppLayerImpl(boolean z) {
        if (this.mComposed == z) {
            return;
        }
        this.mComposed = z;
        if (this.mComposed) {
            resetVisibility(1500L);
        }
        if (z) {
            try {
                OnScreenFingerprintControl.highlightControl(this.mContext, false);
                OnScreenFingerprintControl.composeFpIconLayerImpl(false);
            } catch (Exception unused) {
            }
        }
        Trace.traceBegin(8L, z ? "Compose FKAppLayer" : "Uncompose FKAppLayer");
        KgdLogUtil.normal(TAG, "composeFakeAppLayerImpl " + z);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInterfaceToken("android.ui.ISurfaceComposer");
        parcelObtain.writeString(TAG);
        parcelObtain.writeBoolean(z ? false : true);
        KeyguardUtils.talkToSurfaceFlinger(21003, parcelObtain);
        Trace.traceEnd(8L);
    }

    public boolean isFakeAppLayerComposed() {
        return this.mComposed;
    }
}
