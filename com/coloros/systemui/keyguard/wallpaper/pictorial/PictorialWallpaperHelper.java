package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.content.Context;
import android.text.TextUtils;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper;
import com.coloros.systemui.keyguard.wallpaper.GaussDrawable;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialWallpaperHelper extends BaseWallpaperHelper {
    private static final int COVERINFO_SIZE_ONE = 1;
    private static final int COVERINFO_SIZE_THREE = 3;
    private static final int COVERINFO_SIZE_TWO = 2;
    private static final String TAG = "PictorialWallpaperHelper";
    private static volatile PictorialWallpaperHelper sInstance;
    private List<PictorialWallpaperInfo> mCoverInfoList;
    private GaussDrawable mCurrentLockScreenDrawable;
    private PictorialWallpaperInfo mCurrentLockScreenWallpaperInfo;
    private GaussDrawable mCurrentPreloadDrawable;
    private PictorialWallpaperInfo mCurrentPreloadWallpaperInfo;
    private boolean mEnable;
    private boolean mHasAlreadyFetchFromSlidePage;
    private boolean mHasFetchWallpaperWhenKeyguardShow;
    private final KeyguardMonitor mKeyguardMonitor;
    private HashMap<String, GaussDrawable> mLockScreenNextDrawableCache;
    private PictorialWallpaperInfo mNextLockScreenWallpaperInfo;
    private PictorialWallpaperInfo mNextPreloadWallpaperInfo;
    private final PictorialMediator mPictorialMediator;
    private PictorialMediator.IPictorialMediatorCallback mPictorialMediatorCallback;
    private PictorialStateWatcher.Observer mPictorialStateWatcherObserver;
    private IPictorialPreloadListener mPreloadChangeListener;
    private HashMap<String, GaussDrawable> mPreloadNextDrawableCache;
    private ScreenLifecycle.Observer mScreenObserver;
    private final KeyguardUpdateMonitor mUpdateMonitor;

    public interface IPictorialPreloadListener {
        void onWallpaperChange();
    }

    private PictorialWallpaperHelper(Context context) {
        super(context);
        this.mLockScreenNextDrawableCache = new HashMap<>(1);
        this.mPreloadNextDrawableCache = new HashMap<>(1);
        this.mCoverInfoList = new ArrayList();
        this.mEnable = true;
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper.1
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurningOn() {
                KgdLogUtil.normal(PictorialWallpaperHelper.TAG, "onScreenTurningOn");
                PictorialWallpaperHelper.this.mHasFetchWallpaperWhenKeyguardShow = false;
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() {
                boolean zIsShowing = PictorialWallpaperHelper.this.mKeyguardMonitor != null ? PictorialWallpaperHelper.this.mKeyguardMonitor.isShowing() : false;
                KgdLogUtil.normal(PictorialWallpaperHelper.TAG, "onScreenTurnedOff, mHasAlreadyFetchFromSlidePage = " + PictorialWallpaperHelper.this.mHasAlreadyFetchFromSlidePage + ", mHasFetchWallpaperWhenKeyguardShow = " + PictorialWallpaperHelper.this.mHasFetchWallpaperWhenKeyguardShow + ", isKeyguardShowing = " + zIsShowing);
                if (zIsShowing && !PictorialWallpaperHelper.this.mHasFetchWallpaperWhenKeyguardShow) {
                    PictorialWallpaperHelper.this.updateAndFetchWallpaper();
                }
                PictorialWallpaperHelper.this.mHasFetchWallpaperWhenKeyguardShow = false;
            }
        };
        this.mPictorialMediatorCallback = new PictorialMediator.IPictorialMediatorCallback() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper.2
            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.IPictorialMediatorCallback
            public void onWallpaperChanged(List<PictorialWallpaperInfo> list, boolean z) {
                if (list == null || list.isEmpty()) {
                    return;
                }
                PictorialWallpaperHelper.this.wallpaperChange(list, z);
            }
        };
        this.mPictorialStateWatcherObserver = new PictorialStateWatcher.Observer() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper.3
            @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
            public void onBackToKeyguard() {
                if (PictorialWallpaperHelper.this.mKeyguardMonitor.isShowing()) {
                    return;
                }
                PictorialWallpaperHelper.this.mHasAlreadyFetchFromSlidePage = false;
                KgdLogUtil.normal(PictorialWallpaperHelper.TAG, "onBackToKeyguard update wallpaper");
                PictorialWallpaperHelper.this.setCurrentAndPreloadNext();
                PictorialWallpaperHelper.this.mHasAlreadyFetchFromSlidePage = true;
            }
        };
        this.mPictorialMediator = PictorialMediator.getInstance(context);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mPictorialMediator.registerCallback(this.mPictorialMediatorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
    }

    public static PictorialWallpaperHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (PictorialWallpaperHelper.class) {
                if (sInstance == null) {
                    sInstance = new PictorialWallpaperHelper(context.getApplicationContext());
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public GaussDrawable getWallpaper() {
        if (!isEnableLockScreen()) {
            return null;
        }
        GaussDrawable gaussDrawable = this.mCurrentLockScreenDrawable;
        if (gaussDrawable != null) {
            return gaussDrawable;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCurrentLockScreenWallpaperInfo;
        if (pictorialWallpaperInfo == null) {
            KgdLogUtil.normal(TAG, "getWallpaper mCurrentLockScreenWallpaperInfo is null");
        } else {
            if (checkCurrentLockScreenDrawable(pictorialWallpaperInfo)) {
                KgdLogUtil.normal(TAG, "getWallpaper sync return drawable");
                return this.mCurrentLockScreenDrawable;
            }
            asyncUpdateWallpaper(this.mCurrentLockScreenWallpaperInfo, true, true);
        }
        return null;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public KeyguardWallpaperInfo getWallpaperInfo() {
        return this.mCurrentLockScreenWallpaperInfo;
    }

    public PictorialWallpaperInfo getPreloadWallpaperInfo() {
        return this.mCurrentPreloadWallpaperInfo;
    }

    public GaussDrawable getPreloadWallpaper() {
        if (!isEnable()) {
            return null;
        }
        GaussDrawable gaussDrawable = this.mCurrentPreloadDrawable;
        if (gaussDrawable != null) {
            return gaussDrawable;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCurrentPreloadWallpaperInfo;
        if (pictorialWallpaperInfo == null) {
            KgdLogUtil.normal(TAG, "getPreloadWallpaper mCurrentPreloadWallpaperInfo is null");
        } else {
            if (checkCurrentPreloadDrawable(pictorialWallpaperInfo)) {
                return this.mCurrentPreloadDrawable;
            }
            asyncUpdateWallpaper(this.mCurrentPreloadWallpaperInfo, true, false);
        }
        return null;
    }

    private PictorialWallpaperInfo getPreloadNextWallpaper() {
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mNextLockScreenWallpaperInfo;
        if (pictorialWallpaperInfo != null && pictorialWallpaperInfo.getPreloadWallpaper() != null) {
            return new PictorialWallpaperInfo(this.mNextLockScreenWallpaperInfo.getPreloadWallpaper());
        }
        boolean zIsEnableLockScreen = isEnableLockScreen();
        List<PictorialWallpaperInfo> list = this.mCoverInfoList;
        if (list == null) {
            return null;
        }
        if (list.size() <= 1) {
            return null;
        }
        int i = !zIsEnableLockScreen ? 1 : 0;
        if (this.mHasAlreadyFetchFromSlidePage && this.mCoverInfoList.size() >= 3) {
            i = zIsEnableLockScreen ? 1 : 2;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo2 = this.mCoverInfoList.get(i);
        if (pictorialWallpaperInfo2 != null) {
            return new PictorialWallpaperInfo(pictorialWallpaperInfo2);
        }
        return null;
    }

    public PictorialWallpaperInfo fetchPreloadWallpaperInfo() {
        List<PictorialWallpaperInfo> list;
        if (isEnable() && (list = this.mCoverInfoList) != null && !list.isEmpty()) {
            int size = this.mCoverInfoList.size();
            int i = 0;
            if (isEnableLockScreen()) {
                List<PictorialWallpaperInfo> list2 = this.mCoverInfoList;
                if (list2 != null) {
                    PictorialWallpaperInfo pictorialWallpaperInfo = list2.get(0);
                    if (this.mHasAlreadyFetchFromSlidePage && size > 1) {
                        pictorialWallpaperInfo = this.mCoverInfoList.get(1);
                    }
                    return pictorialWallpaperInfo.getPreloadWallpaper();
                }
            } else {
                if (this.mHasAlreadyFetchFromSlidePage && this.mCoverInfoList.size() >= 2) {
                    i = 1;
                }
                PictorialWallpaperInfo pictorialWallpaperInfo2 = this.mCoverInfoList.get(i);
                if (pictorialWallpaperInfo2 != null) {
                    KgdLogUtil.normal(TAG, "fetchPreloadWallpaperInfo : return current");
                    return new PictorialWallpaperInfo(pictorialWallpaperInfo2);
                }
            }
        }
        return null;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnable() {
        return this.mPictorialMediator.isMainSwitchOn() && KeyguardUpdateMonitor.getCurrentUser() == 0 && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnableLockScreen() {
        return this.mPictorialMediator.isPictorialExist() && this.mPictorialMediator.isAutoPlaySwitchOn() && KeyguardUpdateMonitor.getCurrentUser() == 0 && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned() && KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void enable() {
        this.mEnable = true;
        setCurrentAndPreloadNext();
        PictorialStateWatcher.getInstance().addCallback(this.mPictorialStateWatcherObserver);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void disable() {
        releaseDrawable();
        this.mLockScreenNextDrawableCache.clear();
        this.mPreloadNextDrawableCache.clear();
        this.mEnable = false;
        PictorialStateWatcher.getInstance().removeCallback(this.mPictorialStateWatcherObserver);
    }

    private void releaseDrawable() {
        this.mCurrentLockScreenDrawable = null;
        this.mCurrentPreloadDrawable = null;
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCurrentLockScreenWallpaperInfo;
        if (pictorialWallpaperInfo != null) {
            pictorialWallpaperInfo.setWallpaperDrawable(null);
            this.mCurrentLockScreenWallpaperInfo = null;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo2 = this.mCurrentPreloadWallpaperInfo;
        if (pictorialWallpaperInfo2 != null) {
            pictorialWallpaperInfo2.setWallpaperDrawable(null);
            this.mCurrentPreloadWallpaperInfo = null;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo3 = this.mNextLockScreenWallpaperInfo;
        if (pictorialWallpaperInfo3 != null) {
            pictorialWallpaperInfo3.setWallpaperDrawable(null);
            this.mNextLockScreenWallpaperInfo = null;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo4 = this.mNextPreloadWallpaperInfo;
        if (pictorialWallpaperInfo4 != null) {
            pictorialWallpaperInfo4.setWallpaperDrawable(null);
            this.mNextPreloadWallpaperInfo = null;
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void hide() {
        KeyguardMonitor keyguardMonitor = this.mKeyguardMonitor;
        boolean zIsShowing = keyguardMonitor != null ? keyguardMonitor.isShowing() : false;
        StringBuilder sb = new StringBuilder();
        sb.append("hide, isKeyguardHiding : ");
        sb.append(zIsShowing ? false : true);
        KgdLogUtil.normal(TAG, sb.toString());
        if (zIsShowing) {
            return;
        }
        releaseDrawable();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void show() {
        KeyguardMonitor keyguardMonitor = this.mKeyguardMonitor;
        boolean zIsShowing = keyguardMonitor != null ? keyguardMonitor.isShowing() : false;
        KeyguardUpdateMonitor keyguardUpdateMonitor = this.mUpdateMonitor;
        boolean z = (keyguardUpdateMonitor == null || keyguardUpdateMonitor.isScreenOn()) ? false : true;
        boolean z2 = this.mCurrentLockScreenWallpaperInfo == null;
        KgdLogUtil.normal(TAG, "show, keyguardShow : " + zIsShowing + ", infoIsNull : " + z2 + ", isScreenOff : " + z);
        if (zIsShowing && z2) {
            updateAndFetchWallpaper();
            this.mHasFetchWallpaperWhenKeyguardShow = z;
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void onSimStateChange(IccCardConstants.State state) {
        super.onSimStateChange(state);
        if (state == IccCardConstants.State.READY) {
            this.mHasFetchWallpaperWhenKeyguardShow = false;
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public BaseWallpaperHelper.Type type() {
        return BaseWallpaperHelper.Type.Pictorial;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAndFetchWallpaper() {
        if (isEnable()) {
            setCurrentAndPreloadNext();
            this.mPictorialMediator.obtainPictorialWallpaper(true, false);
            this.mHasAlreadyFetchFromSlidePage = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCurrentAndPreloadNext() {
        updateLockScreenWallpaper(true);
        updatePreloadWallpaper(true);
        preloadNextLockScreenWallpaper();
        preloadNextPreloadViewWallpaper();
    }

    private void preloadNextLockScreenWallpaper() {
        preloadNextWallpaper(true);
    }

    private void preloadNextPreloadViewWallpaper() {
        preloadNextWallpaper(false);
    }

    private boolean checkCurrentLockScreenDrawable(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null) {
            return false;
        }
        String filePath = pictorialWallpaperInfo.getFilePath();
        if (TextUtils.isEmpty(filePath)) {
            return false;
        }
        this.mCurrentLockScreenDrawable = pictorialWallpaperInfo.getWallpaperDrawable();
        if (this.mCurrentLockScreenDrawable == null) {
            this.mCurrentLockScreenDrawable = this.mLockScreenNextDrawableCache.get(filePath);
        }
        return this.mCurrentLockScreenDrawable != null;
    }

    private boolean checkCurrentPreloadDrawable(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null) {
            return false;
        }
        String filePath = pictorialWallpaperInfo.getFilePath();
        if (TextUtils.isEmpty(filePath)) {
            return false;
        }
        this.mCurrentPreloadDrawable = pictorialWallpaperInfo.getWallpaperDrawable();
        if (this.mCurrentPreloadDrawable == null) {
            this.mCurrentPreloadDrawable = this.mPreloadNextDrawableCache.get(filePath);
        }
        return this.mCurrentPreloadDrawable != null;
    }

    private PictorialWallpaperInfo fetchCurrentWallpaperInfo() {
        int size;
        List<PictorialWallpaperInfo> list = this.mCoverInfoList;
        if (list == null || (size = list.size()) <= 0) {
            return null;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCoverInfoList.get(0);
        return (!this.mHasAlreadyFetchFromSlidePage || size <= 1) ? pictorialWallpaperInfo : this.mCoverInfoList.get(1);
    }

    private void updateLockScreenWallpaper(boolean z) {
        PictorialWallpaperInfo pictorialWallpaperInfoFetchCurrentWallpaperInfo;
        if (isEnableLockScreen() && (pictorialWallpaperInfoFetchCurrentWallpaperInfo = fetchCurrentWallpaperInfo()) != null) {
            this.mCurrentLockScreenWallpaperInfo = null;
            if (checkCurrentLockScreenDrawable(pictorialWallpaperInfoFetchCurrentWallpaperInfo)) {
                KgdLogUtil.normal(TAG, "updateLockScreenWallpaper drawable is not null , sync update");
                this.mCurrentLockScreenWallpaperInfo = pictorialWallpaperInfoFetchCurrentWallpaperInfo;
                if (z) {
                    onWallpaperChange(1);
                    return;
                }
                return;
            }
            KgdLogUtil.normal(TAG, "updateLockScreenWallpaper drawable is null, async update");
            asyncUpdateWallpaper(pictorialWallpaperInfoFetchCurrentWallpaperInfo, z, true);
        }
    }

    private void updatePreloadWallpaper(boolean z) {
        PictorialWallpaperInfo pictorialWallpaperInfoFetchPreloadWallpaperInfo;
        IPictorialPreloadListener iPictorialPreloadListener;
        if (isEnable() && (pictorialWallpaperInfoFetchPreloadWallpaperInfo = fetchPreloadWallpaperInfo()) != null) {
            this.mCurrentPreloadWallpaperInfo = null;
            if (checkCurrentPreloadDrawable(pictorialWallpaperInfoFetchPreloadWallpaperInfo)) {
                KgdLogUtil.normal(TAG, "updatePreloadWallpaper : drawable is not null , sync update");
                this.mCurrentPreloadWallpaperInfo = pictorialWallpaperInfoFetchPreloadWallpaperInfo;
                if (!z || (iPictorialPreloadListener = this.mPreloadChangeListener) == null) {
                    return;
                }
                iPictorialPreloadListener.onWallpaperChange();
                return;
            }
            KgdLogUtil.normal(TAG, "updatePreloadWallpaper : drawable is null, async update");
            asyncUpdateWallpaper(pictorialWallpaperInfoFetchPreloadWallpaperInfo, z, false);
        }
    }

    private void asyncUpdateWallpaper(PictorialWallpaperInfo pictorialWallpaperInfo, final boolean z, final boolean z2) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        PictorialWallpaperLoader.getInstance().loadWallpaper(this.mContext, PictorialWallpaperLoader.createWallpaperRequest().setPictorialWallpaperInfo(pictorialWallpaperInfo).setGauss(false), new PictorialWallpaperLoader.WallpaperLoadListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialWallpaperHelper$NFfYXmpzm44Mq72H-nGJJLpDC7g
            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperLoader.WallpaperLoadListener
            public final void onLoadWallpaperFinished(PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, GaussDrawable gaussDrawable) {
                this.f$0.lambda$asyncUpdateWallpaper$1$PictorialWallpaperHelper(z2, z, wallpaperLoadRequest, gaussDrawable);
            }
        });
    }

    public /* synthetic */ void lambda$asyncUpdateWallpaper$1$PictorialWallpaperHelper(final boolean z, final boolean z2, final PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, final GaussDrawable gaussDrawable) {
        if (gaussDrawable == null) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "asyncUpdateWallpaper result is nul, key is " + wallpaperLoadRequest.getCacheKey());
            return;
        }
        if (!this.mEnable && z) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "asyncUpdateWallpaper mEnable is false and is in lock screen, key is" + wallpaperLoadRequest.getCacheKey());
            return;
        }
        KeyguardThreadUtil.runOnUiThreadAtFront(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialWallpaperHelper$1i1ovWCM3Ms9lNnf9_zAGWL3vZQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$0$PictorialWallpaperHelper(wallpaperLoadRequest, z2, z, gaussDrawable);
            }
        });
    }

    public /* synthetic */ void lambda$null$0$PictorialWallpaperHelper(PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, boolean z, boolean z2, GaussDrawable gaussDrawable) {
        IPictorialPreloadListener iPictorialPreloadListener;
        PictorialWallpaperInfo pictorialWallpaperInfo = wallpaperLoadRequest.getPictorialWallpaperInfo();
        KgdLogUtil.normal(TAG, "asyncUpdateWallpaper load success , requestInfo = " + pictorialWallpaperInfo.getFilePath() + ", needUpdateWallpaper = " + z + ", isLockScreen = " + z2);
        if (z2) {
            this.mCurrentLockScreenWallpaperInfo = pictorialWallpaperInfo;
            this.mCurrentLockScreenDrawable = gaussDrawable;
            if (z) {
                onWallpaperChange(1);
                return;
            }
            return;
        }
        this.mCurrentPreloadWallpaperInfo = pictorialWallpaperInfo;
        this.mCurrentPreloadDrawable = gaussDrawable;
        if (!z || (iPictorialPreloadListener = this.mPreloadChangeListener) == null) {
            return;
        }
        iPictorialPreloadListener.onWallpaperChange();
    }

    private void addToNextLockScreenDrawableCache(String str, GaussDrawable gaussDrawable) {
        this.mLockScreenNextDrawableCache.clear();
        this.mLockScreenNextDrawableCache.put(str, gaussDrawable);
    }

    private void addToNextPreloadDrawableCache(String str, GaussDrawable gaussDrawable) {
        this.mPreloadNextDrawableCache.clear();
        this.mPreloadNextDrawableCache.put(str, gaussDrawable);
    }

    private void preloadNextWallpaper(final boolean z) {
        PictorialWallpaperInfo preloadNextWallpaper;
        if (isEnableLockScreen() || !z) {
            if (z) {
                preloadNextWallpaper = getLockScreenNextWallpaper();
                this.mNextLockScreenWallpaperInfo = preloadNextWallpaper;
            } else {
                preloadNextWallpaper = getPreloadNextWallpaper();
                this.mNextPreloadWallpaperInfo = preloadNextWallpaper;
            }
            if (preloadNextWallpaper != null) {
                PictorialWallpaperLoader.getInstance().loadWallpaper(this.mContext, PictorialWallpaperLoader.createWallpaperRequest().setPictorialWallpaperInfo(new PictorialWallpaperInfo(preloadNextWallpaper)).setGauss(false), new PictorialWallpaperLoader.WallpaperLoadListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialWallpaperHelper$XVCSfD12E0O7qBZu9cBjpSkNMHM
                    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperLoader.WallpaperLoadListener
                    public final void onLoadWallpaperFinished(PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, GaussDrawable gaussDrawable) {
                        this.f$0.lambda$preloadNextWallpaper$3$PictorialWallpaperHelper(z, wallpaperLoadRequest, gaussDrawable);
                    }
                });
            }
        }
    }

    public /* synthetic */ void lambda$preloadNextWallpaper$3$PictorialWallpaperHelper(final boolean z, final PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, final GaussDrawable gaussDrawable) {
        StringBuilder sb = new StringBuilder();
        sb.append("preloadNextWallpaper, isLoadSuccess = ");
        sb.append(gaussDrawable != null);
        sb.append(", request = ");
        sb.append(wallpaperLoadRequest.getCacheKey());
        sb.append(", mEnable = ");
        sb.append(this.mEnable);
        sb.append(", isLockScreen = ");
        sb.append(z);
        KgdLogUtil.normal(TAG, sb.toString());
        if (gaussDrawable == null) {
            return;
        }
        if (this.mEnable || !z) {
            KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialWallpaperHelper$NCxO2Uq12rkrTaFEDnZctiIrJEc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$2$PictorialWallpaperHelper(z, wallpaperLoadRequest, gaussDrawable);
                }
            });
        }
    }

    public /* synthetic */ void lambda$null$2$PictorialWallpaperHelper(boolean z, PictorialWallpaperLoader.WallpaperLoadRequest wallpaperLoadRequest, GaussDrawable gaussDrawable) {
        if (z) {
            addToNextLockScreenDrawableCache(wallpaperLoadRequest.getCacheKey(), gaussDrawable);
        } else {
            addToNextPreloadDrawableCache(wallpaperLoadRequest.getCacheKey(), gaussDrawable);
        }
    }

    private PictorialWallpaperInfo getLockScreenNextWallpaper() {
        List<PictorialWallpaperInfo> list;
        int size;
        if (!isEnableLockScreen() || (list = this.mCoverInfoList) == null || (size = list.size()) <= 1) {
            return null;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCoverInfoList.get(1);
        return (!this.mHasAlreadyFetchFromSlidePage || size <= 2) ? pictorialWallpaperInfo : this.mCoverInfoList.get(2);
    }

    public void setPreloadWallpaperChangeListener(IPictorialPreloadListener iPictorialPreloadListener) {
        this.mPreloadChangeListener = iPictorialPreloadListener;
    }

    public void onKeyguardDone() {
        releaseDrawable();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wallpaperChange(List<PictorialWallpaperInfo> list, boolean z) {
        KgdLogUtil.normal(TAG, "wallpaperChange wallpapers = " + list.size() + ", updateViews = " + z + ", isShowing = " + this.mKeyguardMonitor.isShowing());
        this.mCoverInfoList.clear();
        this.mCoverInfoList = list;
        this.mHasAlreadyFetchFromSlidePage = false;
        if (z && this.mKeyguardMonitor.isShowing()) {
            setCurrentAndPreloadNext();
            this.mHasAlreadyFetchFromSlidePage = true;
        }
    }
}
