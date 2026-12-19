package com.coloros.systemui.navbar;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.system.RotationWatcher;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.viewcontroller.AbstractNavController;
import com.coloros.systemui.navbar.viewcontroller.GestureSideGuideBarController;
import com.coloros.systemui.navbar.viewcontroller.GestureUpGuideBarController;
import com.coloros.systemui.navbar.viewcontroller.IController;
import com.coloros.systemui.navbar.viewcontroller.IGestureSideGuideBarController;
import com.coloros.systemui.navbar.viewcontroller.IGestureUpGuideBarController;
import com.coloros.systemui.navbar.viewcontroller.INavigationBarController;
import com.coloros.systemui.navbar.viewcontroller.IVirtualKeyController;
import com.coloros.systemui.navbar.viewcontroller.NavigationBarViewController;
import com.coloros.systemui.navbar.viewcontroller.VirtualKeyController;
import com.coloros.systemui.stackdivider.ISplitScreenListener;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNavigationBarController extends RotationWatcher implements IColorNavigationBarController, ISplitScreenListener {
    private Context mContext;
    private IReceiverListener mDragStateReceiver;
    private IGestureSideGuideBarController mGestureSideGuideBarController;
    private IGestureUpGuideBarController mGestureUpGuideBarController;
    private Handler mMainHandler;
    private INavigationBarController mNavigationBarController;
    private IVirtualKeyController mVirtualKeyController;

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void onDestroy() {
    }

    public ColorNavigationBarController(Context context) {
        super(context);
        this.mDragStateReceiver = new IReceiverListener() { // from class: com.coloros.systemui.navbar.ColorNavigationBarController.1
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public void onReceive(Context context2, Intent intent) {
                String action = intent.getAction();
                if (ColorNavigationBarController.this.mNavigationBarController == null || DragStateReceiver.SUCCESS_DRAG_WINDOW_ACTION.equals(action)) {
                    return;
                }
                ColorNavigationBarController.this.mNavigationBarController.onDragStateChanged(DragStateReceiver.START_DRAG_WINDOW_ACTION.equals(action));
            }
        };
        this.mContext = context;
        ((Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class)).addCallback(this);
        this.mMainHandler = ColorOSSystemUiManager.getInstance().getHandler();
        DragStateReceiver.getInstance().addListener(this.mDragStateReceiver);
        enable();
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void setNavigationBar(NavigationBarView navigationBarView) {
        if (navigationBarView == null || this.mContext == null) {
            return;
        }
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.onDestroy();
        }
        this.mNavigationBarController = new NavigationBarViewController(navigationBarView, this.mContext);
        NavigationBarInflaterView virtualKeyView = navigationBarView.getVirtualKeyView();
        IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
        if (iVirtualKeyController != null) {
            iVirtualKeyController.onDestroy();
        }
        this.mVirtualKeyController = new VirtualKeyController(virtualKeyView, this.mContext);
        GestureUpGuideBarView gestureUpGuideBarView = navigationBarView.getGestureUpGuideBarView();
        IGestureUpGuideBarController iGestureUpGuideBarController = this.mGestureUpGuideBarController;
        if (iGestureUpGuideBarController != null) {
            iGestureUpGuideBarController.onDestroy();
        }
        this.mGestureUpGuideBarController = new GestureUpGuideBarController(gestureUpGuideBarView, this.mContext);
        GestureSideGuideBarView gestureSideGuideBarView = navigationBarView.getGestureSideGuideBarView();
        IGestureSideGuideBarController iGestureSideGuideBarController = this.mGestureSideGuideBarController;
        if (iGestureSideGuideBarController != null) {
            iGestureSideGuideBarController.onDestroy();
        }
        this.mGestureSideGuideBarController = new GestureSideGuideBarController(gestureSideGuideBarView, this.mContext);
        this.mNavigationBarController.setVirtualKeyController(this.mVirtualKeyController);
        this.mNavigationBarController.setGestureUpGuideBarController(this.mGestureUpGuideBarController);
        this.mNavigationBarController.setGestureSideGuideBarController(this.mGestureSideGuideBarController);
        this.mNavigationBarController.init(navigationBarView);
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void onTopWindowChanged() {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.dispatchTopWindowChanged();
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void onPanelExpandChanged(boolean z) {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.dispatchPanelExpandChanged(z);
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void updateNavBarVisibility(int i) {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.updateNavBarVisibility(i);
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void updateNavBarVisibility(int i, String str) {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.updateNavBarVisibility(i, str);
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void toggleVirtualKeyImmersive() {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.toggleVirtualKeyImmersive();
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void startGestureUpGuideBarAnimation(int i, int i2) {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.startGestureUpGuideBarAnimation(i, i2);
        }
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public boolean isGestureUpGuideBarShown() {
        return ColorOSNavigationBarManager.getInstance().getNavState() == 2 && NavBarSettingsValueProxy.getSwipeUpGestureBarType(this.mContext) != 1;
    }

    @Override // com.coloros.systemui.stackdivider.ISplitScreenListener
    public void onDockedStackExistsChanged(final boolean z) {
        if (this.mNavigationBarController != null) {
            this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$ColorNavigationBarController$KAS925lR8o3lJoRpbYRErjF0LVc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDockedStackExistsChanged$0$ColorNavigationBarController(z);
                }
            });
        }
    }

    public /* synthetic */ void lambda$onDockedStackExistsChanged$0$ColorNavigationBarController(boolean z) {
        this.mNavigationBarController.dispatchSplitScreenChanged(z);
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void onBarTransition(int i) {
        this.mNavigationBarController.onBarTransition(i);
    }

    @Override // com.coloros.systemui.navbar.IColorNavigationBarController
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        IController iController = this.mNavigationBarController;
        if (iController instanceof AbstractNavController) {
            ((AbstractNavController) iController).dump(fileDescriptor, printWriter, strArr);
        }
        IController iController2 = this.mVirtualKeyController;
        if (iController2 instanceof AbstractNavController) {
            ((AbstractNavController) iController2).dump(fileDescriptor, printWriter, strArr);
        }
    }

    @Override // com.android.systemui.shared.system.RotationWatcher
    public void onRotationChanged(int i) {
        INavigationBarController iNavigationBarController = this.mNavigationBarController;
        if (iNavigationBarController != null) {
            iNavigationBarController.dispatchRotationChanged(i);
        }
    }
}
