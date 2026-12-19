package com.coloros.systemui.navbar.viewcontroller;

import android.content.Context;
import android.graphics.Rect;
import android.util.Size;
import com.android.systemui.R;
import com.android.systemui.SysUIToast;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy;
import com.coloros.systemui.statusbar.phone.LightBarControllerEx;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class VirtualKeyController extends AbstractNavController<NavigationBarInflaterView> implements IVirtualKeyController {
    public static final int KEY_EVENT_LONG_PRESS_TIMEOUT = 750;
    private boolean mIsImmersiveEnable;
    private boolean mIsTempExited;
    private int mNavBarHeight;
    private RegionSamplingPolicy mRegionSamplingPolicy;

    @Override // com.coloros.systemui.navbar.viewcontroller.AbstractNavController
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController
    public void onBarTransition(int i) {
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onDestroy() {
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onNavStateChanged() {
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onPanelExpandChanged(boolean z) {
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onRotationChanged(int i) {
    }

    public VirtualKeyController(NavigationBarInflaterView navigationBarInflaterView, Context context) {
        super(navigationBarInflaterView, context);
        this.mRegionSamplingPolicy = new RegionSamplingPolicy() { // from class: com.coloros.systemui.navbar.viewcontroller.VirtualKeyController.1
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public boolean shouldSamplingInOpaqueMode() {
                return false;
            }

            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public void updateIcon(boolean z) {
                LightBarControllerEx.getInstance().setNavIconLight(!z);
            }

            /* JADX WARN: Code duplicated, block: B:15:0x0047  */
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public Rect getNavBarRect(int i) {
                int height;
                int width;
                int height2;
                Rect rect = new Rect();
                if (VirtualKeyController.this.mView != 0) {
                    Size screenSize = VirtualKeyController.this.getScreenSize();
                    int i2 = 0;
                    if (i == 0) {
                        height = screenSize.getHeight() - VirtualKeyController.this.mNavBarHeight;
                        width = screenSize.getWidth();
                        height2 = screenSize.getHeight();
                    } else if (i == 1) {
                        int height3 = screenSize.getHeight() - VirtualKeyController.this.mNavBarHeight;
                        width = screenSize.getHeight();
                        height2 = screenSize.getWidth();
                        i2 = height3;
                        height = 0;
                    } else if (i == 2) {
                        height = screenSize.getHeight() - VirtualKeyController.this.mNavBarHeight;
                        width = screenSize.getWidth();
                        height2 = screenSize.getHeight();
                    } else if (i != 3) {
                        height = 0;
                        width = 0;
                        height2 = 0;
                    } else {
                        int i3 = VirtualKeyController.this.mNavBarHeight;
                        height2 = screenSize.getWidth();
                        width = i3;
                        height = 0;
                    }
                    rect.set(i2, height, width, height2);
                }
                return rect;
            }
        };
        this.mNavBarHeight = context.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height);
        this.mIsImmersiveEnable = NavBarSettingsValueProxy.getNavBarImmersiveEnable(context) == 1;
        this.mIsTempExited = false;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public RegionSamplingPolicy getPolicy() {
        return this.mRegionSamplingPolicy;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController
    public void setImmersiveEnable(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "setImmersiveEnable, enable = " + z);
        this.mIsTempExited = false;
        this.mIsImmersiveEnable = z;
        NavBarSettingsValueProxy.setNavBarImmersiveEnable(this.mContext, z ? 1 : 0);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController
    public boolean isImmersiveEnable() {
        return !this.mIsTempExited && this.mIsImmersiveEnable;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController
    public void toggleImmersive(boolean z) {
        setImmersiveEnable(z);
        int displayAutoHideVirtualKeyToastTimes = NavBarSettingsValueProxy.getDisplayAutoHideVirtualKeyToastTimes(this.mContext);
        if (displayAutoHideVirtualKeyToastTimes >= 0) {
            SysUIToast.showToastInMainThread(this.mContext, z ? R.string.oppo_navigation_bar_immersive_enable : R.string.oppo_navigation_bar_immersive_disable, 0);
            NavBarSettingsValueProxy.setDisplayAutoHideVirtualKeyToastTimes(this.mContext, displayAutoHideVirtualKeyToastTimes - 1);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController
    public void updateImmersiveStatus(boolean z) {
        this.mIsTempExited = z;
        NavBarSettingsValueProxy.setNavBarImmersiveEnable(this.mContext, (z || !this.mIsImmersiveEnable) ? 0 : 1);
    }
}
