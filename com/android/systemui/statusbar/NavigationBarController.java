package com.android.systemui.statusbar;

import android.app.Fragment;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;
import android.util.SparseArray;
import android.view.Display;
import android.view.WindowManagerGlobal;
import androidx.annotation.Nullable;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.statusbar.RegisterStatusBarResult;
import com.android.systemui.Dependency;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.AutoHideController;
import com.android.systemui.statusbar.phone.LightBarController;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.systemui.navbar.IColorNavigationBarController;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NavigationBarController implements CommandQueue.Callbacks {
    private static final String TAG = "NavigationBarController";
    private final Context mContext;
    private final DisplayManager mDisplayManager;
    private final Handler mHandler;

    @VisibleForTesting
    SparseArray<NavigationBarFragment> mNavigationBars = new SparseArray<>();
    IColorNavigationBarController mColorNavigationBarController = null;

    @Inject
    public NavigationBarController(Context context, @Named(Dependency.MAIN_HANDLER_NAME) Handler handler) {
        this.mContext = context;
        this.mHandler = handler;
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        CommandQueue commandQueue = (CommandQueue) SysUiServiceProvider.getComponent(this.mContext, CommandQueue.class);
        if (commandQueue != null) {
            commandQueue.addCallback((CommandQueue.Callbacks) this);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onDisplayRemoved(int i) {
        removeNavigationBar(i);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onDisplayReady(int i) {
        createNavigationBar(this.mDisplayManager.getDisplay(i), null);
    }

    public void createNavigationBars(boolean z, RegisterStatusBarResult registerStatusBarResult, IColorNavigationBarController iColorNavigationBarController) {
        for (Display display : this.mDisplayManager.getDisplays()) {
            if (z || display.getDisplayId() != 0) {
                createNavigationBar(display, registerStatusBarResult);
            }
        }
        this.mColorNavigationBarController = iColorNavigationBarController;
    }

    @VisibleForTesting
    void createNavigationBar(final Display display, final RegisterStatusBarResult registerStatusBarResult) {
        Context contextCreateDisplayContext;
        if (display == null) {
            return;
        }
        final int displayId = display.getDisplayId();
        final boolean z = displayId == 0;
        try {
            if (WindowManagerGlobal.getWindowManagerService().hasNavigationBar(displayId)) {
                if (z) {
                    contextCreateDisplayContext = this.mContext;
                } else {
                    contextCreateDisplayContext = this.mContext.createDisplayContext(display);
                }
                final Context context = contextCreateDisplayContext;
                NavigationBarFragment.create(context, new FragmentHostManager.FragmentListener() { // from class: com.android.systemui.statusbar.-$$Lambda$NavigationBarController$oyTONslWMHHQSXiga3Vs0njIek8
                    @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
                    public final void onFragmentViewCreated(String str, Fragment fragment) {
                        this.f$0.lambda$createNavigationBar$0$NavigationBarController(z, context, displayId, registerStatusBarResult, display, str, fragment);
                    }
                });
            }
        } catch (RemoteException unused) {
            Log.w(TAG, "Cannot get WindowManager.");
        }
    }

    public /* synthetic */ void lambda$createNavigationBar$0$NavigationBarController(boolean z, Context context, int i, RegisterStatusBarResult registerStatusBarResult, Display display, String str, Fragment fragment) {
        LightBarController lightBarController;
        NavigationBarFragment navigationBarFragment = (NavigationBarFragment) fragment;
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            navigationBarFragment.setColorNavigationBarController(iColorNavigationBarController);
        }
        if (z) {
            lightBarController = (LightBarController) Dependency.get(LightBarController.class);
        } else {
            lightBarController = new LightBarController(context, (DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class), (BatteryController) Dependency.get(BatteryController.class));
        }
        navigationBarFragment.setLightBarController(lightBarController);
        navigationBarFragment.setAutoHideController(z ? (AutoHideController) Dependency.get(AutoHideController.class) : new AutoHideController(context, this.mHandler));
        navigationBarFragment.restoreSystemUiVisibilityState();
        this.mNavigationBars.append(i, navigationBarFragment);
        if (registerStatusBarResult != null) {
            navigationBarFragment.setImeWindowStatus(display.getDisplayId(), registerStatusBarResult.mImeToken, registerStatusBarResult.mImeWindowVis, registerStatusBarResult.mImeBackDisposition, registerStatusBarResult.mShowImeSwitcher);
        }
    }

    private void removeNavigationBar(int i) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            WindowManagerGlobal.getInstance().removeView(navigationBarFragment.getView().getRootView(), true);
            this.mNavigationBars.remove(i);
        }
    }

    public void checkNavBarModes(int i) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            navigationBarFragment.checkNavBarModes();
        }
    }

    public void finishBarAnimations(int i) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            navigationBarFragment.finishBarAnimations();
        }
    }

    public void touchAutoDim(int i) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            navigationBarFragment.touchAutoDim();
        }
    }

    public void transitionTo(int i, int i2, boolean z) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            navigationBarFragment.transitionTo(i2, z);
        }
    }

    public void disableAnimationsDuringHide(int i, long j) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment != null) {
            navigationBarFragment.disableAnimationsDuringHide(j);
        }
    }

    @Nullable
    public NavigationBarView getDefaultNavigationBarView() {
        return getNavigationBarView(0);
    }

    @Nullable
    public NavigationBarView getNavigationBarView(int i) {
        NavigationBarFragment navigationBarFragment = this.mNavigationBars.get(i);
        if (navigationBarFragment == null) {
            return null;
        }
        return (NavigationBarView) navigationBarFragment.getView();
    }

    public NavigationBarFragment getDefaultNavigationBarFragment() {
        return this.mNavigationBars.get(0);
    }
}
