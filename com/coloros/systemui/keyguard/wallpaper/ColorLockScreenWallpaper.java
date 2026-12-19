package com.coloros.systemui.keyguard.wallpaper;

import android.app.WallpaperColors;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.keyguard.pluginer.EngineWallpaperHelper;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialUtils;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLockScreenWallpaper implements ILockScreenWallpaper, PictorialStateWatcher.Observer {
    private static final String TAG = "ColorLockScreenWallpaper";
    private Context mContext;
    private BaseWallpaperHelper.Type mCurrentType;
    private EngineWallpaperHelper mEngineWallpaperHelper;
    private KeyguardMonitor mKeyguardMonitor;
    private KeyguardWallpaperInfo mLastWallpaperInfo;
    private LocalWallpaperHelper mLocalWallpaperHelper;
    private NotificationMediaManager mMediaManager;
    private PictorialMediator mPictorialMediator;
    private PictorialWallpaperHelper mPictorialWallpaperHelper;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private WallpaperChangeWatcher mWallpaperChangeWatch;
    private BaseWallpaperHelper mWallpaperHelper;
    private OnWallpaperChangeListener mWallpaperChangeListener = new OnWallpaperChangeListener() { // from class: com.coloros.systemui.keyguard.wallpaper.ColorLockScreenWallpaper.1
        @Override // com.coloros.systemui.keyguard.wallpaper.OnWallpaperChangeListener
        public void onWallpaperChange(int i) {
            boolean z = ColorLockScreenWallpaper.this.isPictorialType() && i == 1;
            boolean z2 = ColorLockScreenWallpaper.this.isLocalType() && i == 0;
            boolean z3 = ColorLockScreenWallpaper.this.isEngineType() && i == 2;
            KgdLogUtil.normal(ColorLockScreenWallpaper.TAG, "onWallpaperChange , pictorialCanChange = " + z + ", localCanChange = " + z2 + ", engineCanChange = " + z3 + ", type = " + i);
            if ((z3 || z2 || z) && ColorLockScreenWallpaper.this.mKeyguardMonitor.isShowing()) {
                ColorLockScreenWallpaper.this.mMediaManager.updateMediaMetaData(true, false);
            }
        }

        @Override // com.coloros.systemui.keyguard.wallpaper.OnWallpaperChangeListener
        public void onWallpaperColorChange(WallpaperColors wallpaperColors, int i, int i2) {
            ColorLockScreenWallpaper.this.mWallpaperChangeWatch.dispatchWallpaperColorChange(wallpaperColors, i, i2);
        }
    };
    private KeyguardUpdateMonitorCallback mKeyguardUpdateMonitorCallback = new AnonymousClass2();

    @Override // com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper
    public void setCurrentUser(int i) {
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper
    public void setSelectedUser(UserHandle userHandle) {
    }

    public ColorLockScreenWallpaper(Context context) {
        this.mContext = context;
        this.mPictorialMediator = PictorialMediator.getInstance(context);
        this.mPictorialMediator.openConnection();
        this.mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mKeyguardUpdateMonitorCallback);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mWallpaperChangeWatch = WallpaperChangeWatcher.getInstance();
        PictorialStateWatcher.getInstance().addCallback((PictorialStateWatcher.Observer) this);
        initWallpaperHelper(context);
    }

    private void initWallpaperHelper(Context context) {
        this.mPictorialWallpaperHelper = PictorialWallpaperHelper.getInstance(context);
        this.mLocalWallpaperHelper = new LocalWallpaperHelper(context);
        this.mEngineWallpaperHelper = new EngineWallpaperHelper(context);
        this.mPictorialWallpaperHelper.setWallpaperChangeListener(this.mWallpaperChangeListener);
        this.mLocalWallpaperHelper.setWallpaperChangeListener(this.mWallpaperChangeListener);
        this.mEngineWallpaperHelper.setWallpaperChangeListener(this.mWallpaperChangeListener);
        selectWallpaperHelper();
    }

    private void selectWallpaperHelper() {
        if (this.mPictorialWallpaperHelper == null || this.mLocalWallpaperHelper == null || this.mEngineWallpaperHelper == null) {
            return;
        }
        if (SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
            KgdLogUtil.normal(TAG, "selectWallpaperHelper ***isSuperPowerSave***");
            changeHelper(BaseWallpaperHelper.Type.Local, this.mLocalWallpaperHelper);
        } else if (isDefaultKeyguard()) {
            KgdLogUtil.normal(TAG, "selectWallpaperHelper ***isDefaultKeyguard***");
            if (isPictorialEnable()) {
                changeHelper(BaseWallpaperHelper.Type.Pictorial, this.mPictorialWallpaperHelper);
            } else {
                changeHelper(BaseWallpaperHelper.Type.Local, this.mLocalWallpaperHelper);
            }
        } else {
            changeHelper(BaseWallpaperHelper.Type.Engine, this.mEngineWallpaperHelper);
        }
        this.mCurrentType = this.mWallpaperHelper.type();
        KgdLogUtil.normal(TAG, "select wallpaper helper is : " + this.mCurrentType);
    }

    private void changeHelper(BaseWallpaperHelper.Type type, BaseWallpaperHelper baseWallpaperHelper) {
        if (this.mCurrentType != type) {
            BaseWallpaperHelper baseWallpaperHelper2 = this.mWallpaperHelper;
            if (baseWallpaperHelper2 != null) {
                baseWallpaperHelper2.disable();
            }
            this.mWallpaperHelper = baseWallpaperHelper;
            this.mWallpaperHelper.enable();
        }
    }

    private boolean isPictorialEnable() {
        return this.mPictorialWallpaperHelper.isEnableLockScreen();
    }

    private boolean isDefaultKeyguard() {
        return KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPictorialType() {
        return this.mWallpaperHelper instanceof PictorialWallpaperHelper;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isLocalType() {
        return this.mWallpaperHelper instanceof LocalWallpaperHelper;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEngineType() {
        return this.mWallpaperHelper instanceof EngineWallpaperHelper;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper
    public Drawable getDrawable() {
        Drawable drawableLoadBitmap = loadBitmap();
        this.mUpdateMonitor.setHasLockscreenWallpaper(drawableLoadBitmap != null);
        this.mWallpaperChangeWatch.dispatchWallpaperChange(loadWallpaperInfo());
        return drawableLoadBitmap;
    }

    private Drawable loadBitmap() {
        BaseWallpaperHelper baseWallpaperHelper = this.mWallpaperHelper;
        if (baseWallpaperHelper == null) {
            return null;
        }
        Drawable wallpaper = baseWallpaperHelper.getWallpaper();
        StringBuilder sb = new StringBuilder();
        sb.append("loadBitmap drawable ");
        sb.append(wallpaper != null);
        sb.append(", ");
        sb.append(this.mWallpaperHelper.type());
        KgdLogUtil.normal(TAG, sb.toString());
        return wallpaper;
    }

    private KeyguardWallpaperInfo loadWallpaperInfo() {
        BaseWallpaperHelper baseWallpaperHelper = this.mWallpaperHelper;
        if (baseWallpaperHelper == null) {
            return null;
        }
        KeyguardWallpaperInfo wallpaperInfo = baseWallpaperHelper.getWallpaperInfo();
        saveCurrentKeyguardWallpaperMode(wallpaperInfo);
        return wallpaperInfo;
    }

    private void saveCurrentKeyguardWallpaperMode(KeyguardWallpaperInfo keyguardWallpaperInfo) {
        if (keyguardWallpaperInfo == null) {
            return;
        }
        if (!PictorialUtils.isSameWallpaperInfo(this.mLastWallpaperInfo, keyguardWallpaperInfo)) {
            if (keyguardWallpaperInfo.isLocalType()) {
                KeyguardUtils.saveKeyguardPictorialUri(this.mContext, 0, null);
            } else if (keyguardWallpaperInfo.isEngineType()) {
                KeyguardUtils.saveKeyguardPictorialUri(this.mContext, 2, null);
            } else {
                KeyguardUtils.saveKeyguardPictorialUri(this.mContext, 1, ((PictorialWallpaperInfo) keyguardWallpaperInfo).getFileUri());
            }
        }
        this.mLastWallpaperInfo = keyguardWallpaperInfo;
    }

    @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
    public void onPictorialAutoSwitchChange(boolean z) {
        KgdLogUtil.normal(TAG, "onPictorialAutoSwitchChange");
        refreshHelperAndSetWallpaper();
        this.mMediaManager.updateMediaMetaData(true, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshHelperAndSetWallpaper() {
        selectWallpaperHelper();
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.wallpaper.ColorLockScreenWallpaper$2, reason: invalid class name */
    class AnonymousClass2 extends KeyguardUpdateMonitorCallback {
        private Runnable mRefreshHelperRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$ColorLockScreenWallpaper$2$CWFYqEVWiM8JlaKQ1ApPt5kZENE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$$0$ColorLockScreenWallpaper$2();
            }
        };

        AnonymousClass2() {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            if (ColorLockScreenWallpaper.this.mPictorialMediator == null || ColorLockScreenWallpaper.this.mUpdateMonitor == null) {
                return;
            }
            if (!z && ColorLockScreenWallpaper.this.mPictorialMediator.isAutoPlaySwitchOn() && ColorLockScreenWallpaper.this.mUpdateMonitor.isUserUnlock() && ColorLockScreenWallpaper.this.mUpdateMonitor.isDeviceProvisioned()) {
                KgdLogUtil.normal(ColorLockScreenWallpaper.TAG, "check pictorial connect!");
                KeyguardThreadUtil.removeCallbacksInUiThread(this.mRefreshHelperRunnable);
                this.mRefreshHelperRunnable.run();
            }
            if (ColorLockScreenWallpaper.this.mWallpaperHelper != null) {
                if (z) {
                    ColorLockScreenWallpaper.this.mWallpaperHelper.show();
                } else {
                    ColorLockScreenWallpaper.this.mWallpaperHelper.hide();
                }
            }
            if (ColorLockScreenWallpaper.this.mLocalWallpaperHelper != null && !z) {
                ColorLockScreenWallpaper.this.mLocalWallpaperHelper.hide();
            }
            if ((ColorLockScreenWallpaper.this.mWallpaperHelper instanceof PictorialWallpaperHelper) || ColorLockScreenWallpaper.this.mPictorialWallpaperHelper == null || !ColorLockScreenWallpaper.this.mPictorialWallpaperHelper.isEnable()) {
                return;
            }
            if (z) {
                ColorLockScreenWallpaper.this.mPictorialWallpaperHelper.show();
            } else {
                ColorLockScreenWallpaper.this.mPictorialWallpaperHelper.hide();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserUnlocked() {
            super.onUserUnlocked();
            KeyguardThreadUtil.removeCallbacksInUiThread(this.mRefreshHelperRunnable);
            if (!KeyguardVerifyManager.getInstance(ColorLockScreenWallpaper.this.mContext).isNeedDelayUnlock()) {
                ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
            } else {
                KeyguardThreadUtil.runOnUiThreadDelay(this.mRefreshHelperRunnable, 2000L);
            }
            if (ColorLockScreenWallpaper.this.mWallpaperHelper != null) {
                ColorLockScreenWallpaper.this.mWallpaperHelper.onUserUnlock();
            }
        }

        public /* synthetic */ void lambda$$0$ColorLockScreenWallpaper$2() {
            ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onDeviceProvisioned() {
            super.onDeviceProvisioned();
            ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
            if (ColorLockScreenWallpaper.this.mLocalWallpaperHelper != null) {
                ColorLockScreenWallpaper.this.mLocalWallpaperHelper.restoreWallpaper();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onColorKeyguardLoad(boolean z) {
            super.onColorKeyguardLoad(z);
            ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitching(int i) {
            super.onUserSwitching(i);
            ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
            updateLocalWallpaper();
        }

        private void updateLocalWallpaper() {
            if (ColorLockScreenWallpaper.this.mLocalWallpaperHelper == null) {
                return;
            }
            if (ColorLockScreenWallpaper.this.mWallpaperHelper instanceof LocalWallpaperHelper) {
                ColorLockScreenWallpaper.this.mLocalWallpaperHelper.postUpdateAndSetWallpaper();
            } else {
                ColorLockScreenWallpaper.this.mLocalWallpaperHelper.postUpdateWallpaper();
                ColorLockScreenWallpaper.this.mMediaManager.updateMediaMetaData(true, false);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            super.onSimStateChanged(i, i2, state);
            if (ColorLockScreenWallpaper.this.mWallpaperHelper != null) {
                ColorLockScreenWallpaper.this.mWallpaperHelper.onSimStateChange(state);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSuperPowerSaveChanged(boolean z) {
            ColorLockScreenWallpaper.this.refreshHelperAndSetWallpaper();
            updateLocalWallpaper();
        }
    }
}
