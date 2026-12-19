package com.coloros.systemui.navbar.regionsampling;

import android.graphics.Rect;
import android.os.Handler;
import android.view.OppoScreenDragUtil;
import android.view.View;
import com.android.systemui.statusbar.phone.RegionSamplingHelper;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.utils.DelaySyncUtil;
import com.coloros.systemui.statusbar.phone.LightBarControllerEx;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarRegionSampling {
    private static final long DELAY_DURATION = 200;
    public static final String TAG = "NavBarRegionSampling";
    private static final NavBarRegionSampling sNavBarRegionSampling = new NavBarRegionSampling();
    private RegionSamplingHelper mRegionSamplingHelper;
    private RegionSamplingPolicy mRegionSamplingPolicy;
    private View mView;
    private final float MEDIAN_LUMA_WHITE = 1.0f;
    private final float MEDIAN_LUMA_BLACK = 0.0f;
    private boolean mHasSampling = false;
    private Rect mNavBarRect = new Rect();
    private int mRotation = 0;
    private int mLastMode = -1;
    private boolean mIsOpaqueMode = false;
    private boolean mIsRegionDark = false;
    private int mNavigationBarWindowState = 0;
    private DelaySyncUtil mDelaySyncUtil = new DelaySyncUtil(new Handler(), 200);

    private NavBarRegionSampling() {
    }

    public static NavBarRegionSampling getInstance() {
        return sNavBarRegionSampling;
    }

    public void updateView(View view) {
        this.mView = view;
        releaseRegionSamplingHelper();
        initRegionSamplingHelper();
        endColorSampling();
        if (isNavStateEnableSampling()) {
            beginColorSampling();
        }
    }

    public boolean isNavStateEnableSampling() {
        View view = this.mView;
        if (view == null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "isNavStateEnableSampling: mView is null.");
            return false;
        }
        int navState = NavBarSettingsValueProxy.getNavState(view.getContext());
        if (navState == 3 || navState == 2) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "isNavStateEnableSampling navState:" + navState);
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "isNavStateEnableSampling: enable sampling");
        return true;
    }

    public void updateSamplingState(RegionSamplingPolicy regionSamplingPolicy) {
        if (!isNavStateEnableSampling()) {
            endColorSampling();
        } else {
            updatePolicy(regionSamplingPolicy);
            beginColorSampling();
        }
    }

    public void updatePolicy(RegionSamplingPolicy regionSamplingPolicy) {
        this.mRegionSamplingPolicy = regionSamplingPolicy;
        this.mRegionSamplingPolicy.updateIcon(this.mIsRegionDark);
    }

    public void onRotationChanged(int i) {
        this.mRotation = i;
        if (this.mHasSampling) {
            this.mNavBarRect.set(this.mRegionSamplingPolicy.getNavBarRect(this.mRotation));
            this.mRegionSamplingHelper.updateSamplingRect();
        }
    }

    public void onBarTransition(int i) {
        if (this.mLastMode == i) {
            return;
        }
        this.mLastMode = i;
        if (i == 0) {
            this.mIsOpaqueMode = true;
        } else {
            this.mIsOpaqueMode = false;
        }
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "newMode:" + i);
    }

    public void onFragmentWindowStateChanged(int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onFragmentWindowStateChanged:" + i);
        if (isNavStateEnableSampling()) {
            this.mNavigationBarWindowState = i;
            if (this.mNavigationBarWindowState == 0) {
                beginColorSampling();
            } else {
                endColorSampling();
            }
        }
    }

    public void onVisibilityChanged(int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onVisibilityChanged:" + i);
        if (i == 0 && isNavStateEnableSampling()) {
            beginColorSampling();
        } else {
            endColorSampling();
        }
    }

    public void onNavStateChanged() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onNavStateChanged");
        if (isNavStateEnableSampling()) {
            beginColorSampling();
        } else {
            endColorSampling();
        }
    }

    private void releaseRegionSamplingHelper() {
        RegionSamplingHelper regionSamplingHelper = this.mRegionSamplingHelper;
        if (regionSamplingHelper != null) {
            regionSamplingHelper.stop();
            this.mRegionSamplingHelper = null;
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.navbar.regionsampling.NavBarRegionSampling$1, reason: invalid class name */
    class AnonymousClass1 implements RegionSamplingHelper.SamplingCallback {
        AnonymousClass1() {
        }

        @Override // com.android.systemui.statusbar.phone.RegionSamplingHelper.SamplingCallback
        public void onRegionDarknessChanged(final boolean z) {
            NavBarRegionSampling.this.mIsRegionDark = z;
            if (!NavBarRegionSampling.this.mIsOpaqueMode || NavBarRegionSampling.this.mRegionSamplingPolicy.shouldSamplingInOpaqueMode()) {
                NavBarRegionSampling.this.mDelaySyncUtil.addCallback(new Runnable() { // from class: com.coloros.systemui.navbar.regionsampling.-$$Lambda$NavBarRegionSampling$1$2p17cDk_PclmnzO8Go6Yck1xjoc
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onRegionDarknessChanged$0$NavBarRegionSampling$1(z);
                    }
                });
                LogUtil.normal(LogUtil.TAG_NAVBAR, NavBarRegionSampling.TAG, "onRegionDarknessChanged, isRegionDark = " + z);
                return;
            }
            LightBarControllerEx.getInstance().setNavIconLight(true);
            NavBarRegionSampling.this.mRegionSamplingHelper.setCurrentMedianLuma(1.0f);
            NavBarRegionSampling.this.mIsRegionDark = false;
            LogUtil.normal(LogUtil.TAG_NAVBAR, NavBarRegionSampling.TAG, "don't change icon color because in opaque mode");
        }

        public /* synthetic */ void lambda$onRegionDarknessChanged$0$NavBarRegionSampling$1(boolean z) {
            NavBarRegionSampling.this.mRegionSamplingPolicy.updateIcon(z);
        }

        @Override // com.android.systemui.statusbar.phone.RegionSamplingHelper.SamplingCallback
        public Rect getSampledRegion(View view) {
            return NavBarRegionSampling.this.mNavBarRect;
        }
    }

    private void initRegionSamplingHelper() {
        this.mRegionSamplingHelper = new RegionSamplingHelper(this.mView, new AnonymousClass1());
    }

    private void beginColorSampling() {
        if (this.mHasSampling) {
            return;
        }
        setNavBarRect();
        this.mRegionSamplingHelper.start(this.mNavBarRect);
        this.mHasSampling = true;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "beginColorSampling");
    }

    private void endColorSampling() {
        if (this.mHasSampling) {
            this.mRegionSamplingHelper.stop();
            this.mHasSampling = false;
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "endColorSampling");
        }
    }

    public void updateRect() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateRect");
        setNavBarRect();
        this.mRegionSamplingHelper.updateSamplingRect();
    }

    private void setNavBarRect() {
        if (OppoScreenDragUtil.isOffsetState()) {
            Rect navBarRect = this.mRegionSamplingPolicy.getNavBarRect(this.mRotation);
            navBarRect.left = (int) (navBarRect.right * (1.0f - OppoScreenDragUtil.getScale()));
            navBarRect.right = (int) (navBarRect.right * OppoScreenDragUtil.getScale());
            this.mNavBarRect.set(navBarRect);
            return;
        }
        this.mNavBarRect.set(this.mRegionSamplingPolicy.getNavBarRect(this.mRotation));
    }
}
