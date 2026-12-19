package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.app.ActivityOptions;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.keyguard.slider.IKeyguardSliderPager;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.GaussDrawable;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialPreloadView extends ImageView implements IKeyguardSliderPager, PictorialWallpaperHelper.IPictorialPreloadListener {
    private static final String ENTER_REFERER = "enterReferer";
    private static final int FLAG_ACTIVITY_KEEP_RESUME_WHEN_SLEEPING = 2048;
    private static final int FORBID_MAX_TIME = 1000;
    private static final String IMAGE_ID = "imageId";
    private static final float MIN_OFFSET = 0.01f;
    private static final String PICTORIAL_SLIDE_ACTION = "com.heytap.pictorial.action.START_PICTURE_MODE";
    private static final String PICTORIAL_SLIDE_CLASS_NAME = "com.heytap.pictorial.ui.slide.PictorialSlideActivity";
    private static final String TAG = "PictorialPreloadView";
    private Context mContext;
    private KeyguardMonitor mKeyguardMonitor;
    private float mOffset;
    private PictorialMediator mPictorialMediator;
    private PictorialWallpaperHelper mPictorialWallpaperHelper;
    private int mPositionOffsetPixels;
    private Runnable mResetStartedPictorialSlidePageRunnable;
    private int mScreenWidth;
    private boolean mSelected;
    private boolean mStartedPictorialSlidePage;
    private final KeyguardUpdateMonitor mUpdateMonitor;
    private PictorialWallpaperInfo mWallpaperInfo;

    private boolean endScroll(float f, int i) {
        return i == 0 || f < MIN_OFFSET;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int direction() {
        return 2;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public View getView() {
        return this;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrollStateChanged(int i) {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int pagerType() {
        return 103;
    }

    public PictorialPreloadView(Context context) {
        super(context);
        this.mSelected = false;
        this.mResetStartedPictorialSlidePageRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialPreloadView$i4bo-MTglz_O3-DEGwVSskZtyvI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$PictorialPreloadView();
            }
        };
        this.mContext = context;
        this.mPictorialWallpaperHelper = PictorialWallpaperHelper.getInstance(context);
        this.mPictorialWallpaperHelper.setPreloadWallpaperChangeListener(this);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mPictorialMediator = PictorialMediator.getInstance(context);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mScreenWidth = KeyguardUtils.getKeyguardUtils(this.mContext).getScreenSize()[0];
        initView();
    }

    private void initView() {
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(-1, -1);
        setScaleType(ImageView.ScaleType.CENTER_CROP);
        setImageDrawable(null);
        setLayoutParams(layoutParams);
        setTag(Integer.valueOf(pagerType()));
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void attached() {
        this.mPictorialWallpaperHelper.setPreloadWallpaperChangeListener(this);
        PictorialStateWatcher.getInstance().dispatchPictorialPreloadViewLoad(getDrawable() != null);
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void detached() {
        this.mPictorialWallpaperHelper.setPreloadWallpaperChangeListener(null);
        PictorialStateWatcher.getInstance().dispatchPictorialPreloadViewLoad(false);
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageSelected(boolean z) {
        this.mSelected = z;
        KgdLogUtil.normal(TAG, "onPageSelected : mSelected = " + this.mSelected);
        checkAndStartPictorialSlide(this.mOffset, this.mPositionOffsetPixels);
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrolled(float f, int i) {
        this.mOffset = f;
        this.mPositionOffsetPixels = i;
        checkAndStartPictorialSlide(f, i);
    }

    private void checkAndStartPictorialSlide(float f, int i) {
        if (endScroll(f, i) && this.mSelected) {
            startPictorialSlidePage();
        }
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public boolean readyToShow() {
        return (getDrawable() == null || this.mStartedPictorialSlidePage) ? false : true;
    }

    public boolean isPictorialSlidePagerStarting() {
        return this.mStartedPictorialSlidePage;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void hide() {
        KgdLogUtil.normal(TAG, NavigationBarInflaterView.NAV_HIDE);
        setImageDrawable(null);
        if (this.mStartedPictorialSlidePage && this.mUpdateMonitor.isKeyguardOccluded()) {
            this.mPictorialMediator.notifyEntryPictorialSlidePage(true);
        }
        PictorialStateWatcher.getInstance().dispatchPictorialPreloadViewLoad(false);
        this.mStartedPictorialSlidePage = false;
        removeCallbacks(this.mResetStartedPictorialSlidePageRunnable);
        this.mOffset = 0.0f;
        this.mPositionOffsetPixels = 0;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void show() {
        KgdLogUtil.normal(TAG, TestModeReceiver.EXTRA_TEST_MODE_SHOW);
        onWallpaperChange();
        this.mPictorialMediator.notifyEntryPictorialSlidePage(false);
        this.mOffset = 1.0f;
        this.mPositionOffsetPixels = this.mScreenWidth;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperHelper.IPictorialPreloadListener
    public void onWallpaperChange() {
        this.mWallpaperInfo = this.mPictorialWallpaperHelper.getPreloadWallpaperInfo();
        GaussDrawable preloadWallpaper = this.mPictorialWallpaperHelper.getPreloadWallpaper();
        StringBuilder sb = new StringBuilder();
        sb.append("onWallpaperChange drawable = ");
        sb.append(preloadWallpaper != null);
        KgdLogUtil.normal(TAG, sb.toString());
        setImageDrawable(preloadWallpaper);
        PictorialStateWatcher.getInstance().dispatchPictorialPreloadViewLoad(preloadWallpaper != null);
    }

    private void startPictorialSlidePage() {
        if (this.mWallpaperInfo == null) {
            KgdLogUtil.normal(TAG, "startPictorialSlidePage mWallpaperInfo is null");
            return;
        }
        if (!this.mUpdateMonitor.isKeyguardVisible()) {
            KgdLogUtil.normal(TAG, "startPictorialSlidePage not showing, so return");
            return;
        }
        if (this.mStartedPictorialSlidePage) {
            return;
        }
        if ((this.mUpdateMonitor.isBiometricAuthenticationSucceeded() || this.mKeyguardMonitor.isKeyguardGoingAway()) && KeyguardFeatureOption.isSupportMotorHardWare()) {
            KgdLogUtil.normal(TAG, "startPictorialSlidePage is already unlock, so return");
            return;
        }
        PictorialUtils.printWallInfo(TAG, "startPictorialSlidePage info ", this.mWallpaperInfo);
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.addFlags(268470272);
        intent.setClassName(PictorialMediator.PICTORIAL_PACKAGE_NAME, PICTORIAL_SLIDE_CLASS_NAME);
        intent.setAction(PICTORIAL_SLIDE_ACTION);
        intent.putExtra(ENTER_REFERER, 0);
        intent.putExtra(IMAGE_ID, this.mWallpaperInfo.getImageId());
        try {
            this.mContext.startActivity(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle());
            this.mStartedPictorialSlidePage = true;
            KeyguardStatistic.sendEventData(getContext(), KeyguardStatistic.EVENT_COUNTS_SLIDE_ENTER_SLIDE_PAGE, null);
        } catch (ActivityNotFoundException unused) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "seePictorialDetails. Fail to start pictorial details activity! intent = " + intent);
            this.mStartedPictorialSlidePage = false;
        }
        resetStartedPictorialSlidePage();
    }

    private void resetStartedPictorialSlidePage() {
        postDelayed(this.mResetStartedPictorialSlidePageRunnable, 1000L);
    }

    public /* synthetic */ void lambda$new$0$PictorialPreloadView() {
        KgdLogUtil.normal(TAG, "resetStartedPictorialSlidePage");
        this.mStartedPictorialSlidePage = false;
    }
}
