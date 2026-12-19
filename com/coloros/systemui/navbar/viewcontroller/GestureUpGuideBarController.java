package com.coloros.systemui.navbar.viewcontroller;

import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.navbar.GestureGuideBarViewManager;
import com.coloros.systemui.navbar.GestureUpGuideBarView;
import com.coloros.systemui.navbar.observer.SwipeUpGestureBarTypeObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;
import com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy;

/* JADX INFO: loaded from: classes2.dex */
public class GestureUpGuideBarController extends AbstractNavController<GestureUpGuideBarView> implements IGestureUpGuideBarController {
    private final Point mDisplaySize;
    private GestureGuideBarViewManager mGuideBarViewManager;
    private int mNavGestureBarHeight;
    private RegionSamplingPolicy mRegionSamplingPolicy;

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onDestroy() {
    }

    public GestureUpGuideBarController(GestureUpGuideBarView gestureUpGuideBarView, Context context) {
        super(gestureUpGuideBarView, context);
        this.mDisplaySize = new Point();
        this.mRegionSamplingPolicy = new RegionSamplingPolicy() { // from class: com.coloros.systemui.navbar.viewcontroller.GestureUpGuideBarController.1
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public boolean shouldSamplingInOpaqueMode() {
                return true;
            }

            /* JADX WARN: Code duplicated, block: B:15:0x0026 A[DONT_INVERT] */
            /* JADX WARN: Code duplicated, block: B:16:0x0028  */
            /* JADX WARN: Code duplicated, block: B:17:0x0059 A[DONT_INVERT] */
            /* JADX WARN: Code duplicated, block: B:18:0x005b  */
            /* JADX WARN: Code duplicated, block: B:19:0x008b  */
            /* JADX WARN: Code duplicated, block: B:20:0x00a9  */
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public Rect getNavBarRect(int i) {
                Rect rect = new Rect();
                boolean z = SwipeUpGestureFollowRotationObserver.getInstance().getSwipeUpGestureFollowRotationType() == 1;
                if (GestureUpGuideBarController.this.mView != 0) {
                    if (i == 0) {
                        rect.left = 0;
                        rect.top = GestureUpGuideBarController.this.mDisplaySize.y - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = GestureUpGuideBarController.this.mDisplaySize.x;
                        rect.bottom = GestureUpGuideBarController.this.mDisplaySize.y - GestureUpGuideBarController.this.mNavGestureBarHeight;
                    } else if (i == 1) {
                        if (z) {
                            rect.left = 0;
                            rect.top = GestureUpGuideBarController.this.mDisplaySize.x - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                            rect.right = GestureUpGuideBarController.this.mDisplaySize.y;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x - GestureUpGuideBarController.this.mNavGestureBarHeight;
                        } else if (i == 1) {
                            rect.left = GestureUpGuideBarController.this.mDisplaySize.y - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                            rect.top = 0;
                            rect.right = GestureUpGuideBarController.this.mDisplaySize.y - GestureUpGuideBarController.this.mNavGestureBarHeight;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x;
                        } else {
                            rect.left = GestureUpGuideBarController.this.mNavGestureBarHeight;
                            rect.top = 0;
                            rect.right = GestureUpGuideBarController.this.mNavGestureBarHeight * 2;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x;
                        }
                    } else if (i == 2) {
                        rect.left = 0;
                        rect.top = GestureUpGuideBarController.this.mDisplaySize.y - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = GestureUpGuideBarController.this.mDisplaySize.x;
                        rect.bottom = GestureUpGuideBarController.this.mDisplaySize.y - GestureUpGuideBarController.this.mNavGestureBarHeight;
                    } else if (i == 3) {
                        if (z) {
                            rect.left = 0;
                            rect.top = GestureUpGuideBarController.this.mDisplaySize.x - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                            rect.right = GestureUpGuideBarController.this.mDisplaySize.y;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x - GestureUpGuideBarController.this.mNavGestureBarHeight;
                        } else if (i == 1) {
                            rect.left = GestureUpGuideBarController.this.mDisplaySize.y - (GestureUpGuideBarController.this.mNavGestureBarHeight * 2);
                            rect.top = 0;
                            rect.right = GestureUpGuideBarController.this.mDisplaySize.y - GestureUpGuideBarController.this.mNavGestureBarHeight;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x;
                        } else {
                            rect.left = GestureUpGuideBarController.this.mNavGestureBarHeight;
                            rect.top = 0;
                            rect.right = GestureUpGuideBarController.this.mNavGestureBarHeight * 2;
                            rect.bottom = GestureUpGuideBarController.this.mDisplaySize.x;
                        }
                    }
                }
                return rect;
            }

            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public void updateIcon(boolean z) {
                ((GestureUpGuideBarView) GestureUpGuideBarController.this.mView).setIconsDark(!z);
                GestureUpGuideBarController.this.mGuideBarViewManager.setHighlightWithAnim(true);
                GestureUpGuideBarController.this.mGuideBarViewManager.delaySetHighlight(false, GestureGuideBarViewManager.DELAY_CANCEL_HIGH_LIGHT);
            }
        };
        this.mNavGestureBarHeight = context.getResources().getDimensionPixelSize(R.dimen.color_systemui_gesture_bar_height);
        updateDisplaySize();
        this.mGuideBarViewManager = new GestureGuideBarViewManager(gestureUpGuideBarView);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onRotationChanged(int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "onRotationChanged, rotation = " + i);
        if (SwipeUpGestureBarTypeObserver.getInstance().getSwipeUpGestureBarType() != 1) {
            ((GestureUpGuideBarView) this.mView).onRotationChanged(i, true);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onPanelExpandChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "onPanelExpandChanged, isExpanded = " + z);
        boolean zIsScreenShotEditWindow = Util.isScreenShotEditWindow(this.mContext);
        if (SwipeUpGestureBarTypeObserver.getInstance().getSwipeUpGestureBarType() != 1 && z && !zIsScreenShotEditWindow) {
            setVisibility(4);
        } else {
            setVisibility(0);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public RegionSamplingPolicy getPolicy() {
        return this.mRegionSamplingPolicy;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IGestureUpGuideBarController
    public void updateView(int i, boolean z, boolean z2) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateView, rotation = " + i + ", isDark = " + z + ", isExpanded = " + z2);
        onPanelExpandChanged(z2);
        onRotationChanged(i);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IGestureUpGuideBarController
    public void startAnimation(int i, int i2, int i3) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "startAnimation, keyEvent = " + i + ", direction = " + i2 + ", gestureDirection = " + i3);
        if (isVisible()) {
            ((GestureUpGuideBarView) this.mView).startAnimation(i, i2, i3);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IGestureUpGuideBarController
    public void updateDisplaySize() {
        ((DisplayManager) this.mContext.getSystemService(DisplayManager.class)).getDisplay(this.mContext.getDisplayId()).getRealSize(this.mDisplaySize);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onNavStateChanged() {
        if (ColorOSNavigationBarManager.getInstance().getNavState() == 2) {
            updateDisplaySize();
        } else {
            ((GestureUpGuideBarView) this.mView).clearAnimation();
        }
    }
}
