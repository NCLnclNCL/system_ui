package com.coloros.systemui.navbar;

import android.content.Context;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.Toast;
import com.android.systemui.R;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;

/* JADX INFO: loaded from: classes2.dex */
public class FirstLandScapeManager {
    private static FirstLandScapeManager sFirstLandScapeManager;
    private Context mContext;
    private int mToastLocationMarginTop;
    private final Handler mUIHandler = new Handler(Looper.getMainLooper());

    private FirstLandScapeManager(Context context) {
        this.mContext = context;
        initToastLocation();
    }

    public static synchronized FirstLandScapeManager getInstance(Context context) {
        if (sFirstLandScapeManager == null) {
            sFirstLandScapeManager = new FirstLandScapeManager(context);
        }
        return sFirstLandScapeManager;
    }

    private void initToastLocation() {
        Point point = new Point();
        ((WindowManager) this.mContext.getSystemService("window")).getDefaultDisplay().getSize(point);
        this.mToastLocationMarginTop = (point.y * 3) / 4;
    }

    public synchronized void notifyRotationChanged(int i) {
        int upGestureEnterLandScapeTipsNumber;
        if (ColorOSNavigationBarManager.getInstance().isNavGestureMode()) {
            if ((i == 1 || i == 3) && (upGestureEnterLandScapeTipsNumber = NavBarSettingsValueProxy.getUpGestureEnterLandScapeTipsNumber(this.mContext)) > 0) {
                this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$FirstLandScapeManager$fToI_a3WOR8dCGXp36OnrRwAkDI
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$notifyRotationChanged$0$FirstLandScapeManager();
                    }
                });
                NavBarSettingsValueProxy.setUpGestureEnterLandScapeTipsNumber(this.mContext, upGestureEnterLandScapeTipsNumber - 1);
            }
        }
    }

    public /* synthetic */ void lambda$notifyRotationChanged$0$FirstLandScapeManager() {
        Toast toastMakeText = Toast.makeText(this.mContext, SwipeUpGestureFollowRotationObserver.getInstance().isGestureUpRangePinningMode() ? R.string.navigation_first_pinned_landscape_tips : R.string.navigation_first_landscape_tips, 0);
        toastMakeText.setGravity(48, 0, this.mToastLocationMarginTop);
        toastMakeText.getWindowParams().privateFlags |= 16;
        toastMakeText.show();
    }
}
