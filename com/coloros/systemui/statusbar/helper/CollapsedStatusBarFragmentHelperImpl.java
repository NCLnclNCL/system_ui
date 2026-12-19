package com.coloros.systemui.statusbar.helper;

import android.view.View;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper;
import com.coloros.systemui.statusbar.widget.OppoClock;

/* JADX INFO: loaded from: classes2.dex */
public class CollapsedStatusBarFragmentHelperImpl implements ICollapsedStatusBarFragmentHelper {
    private static final String TAG = "CollapsedStatusBarFragmentHelperImpl";
    private static volatile ICollapsedStatusBarFragmentHelper sInstance;
    private View mCustomOperatorName;
    private KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    private boolean mShowNotificationIconAreaDelay;

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public int animateHiddenState() {
        return 8;
    }

    private CollapsedStatusBarFragmentHelperImpl() {
    }

    public static ICollapsedStatusBarFragmentHelper getInstance() {
        if (sInstance == null) {
            synchronized (CollapsedStatusBarFragmentHelperImpl.class) {
                if (sInstance == null) {
                    sInstance = new CollapsedStatusBarFragmentHelperImpl();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void setContentDescriptionType(View view, String str) {
        if (view instanceof OppoClock) {
            ((OppoClock) view).setContentDescriptionType(str);
        }
    }

    private boolean isKeyguardShowing(StatusBar statusBar) {
        return statusBar != null && statusBar.isKeyguardShowing();
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void showNotificationIconAreaDelayOrNot(StatusBar statusBar, View view, View view2, boolean z, KeyguardMonitor keyguardMonitor) {
        if (!isKeyguardShowing(statusBar)) {
            showNotificationIconArea(view, view2, z, keyguardMonitor);
        } else {
            setNotificationIconAreaDelay(true);
        }
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void showNotificationIconArea(View view, View view2, boolean z, KeyguardMonitor keyguardMonitor) {
        animateShow(view, z, keyguardMonitor);
        animateShow(view2, z, keyguardMonitor);
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void setNotificationIconAreaDelay(boolean z) {
        this.mShowNotificationIconAreaDelay = z;
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public boolean isSureShowNotificationIconAreaDelay() {
        return this.mShowNotificationIconAreaDelay;
    }

    private void animateShow(View view, boolean z, KeyguardMonitor keyguardMonitor) {
        if (view == null || keyguardMonitor == null) {
            return;
        }
        view.animate().cancel();
        view.setVisibility(0);
        if (!z) {
            view.setAlpha(1.0f);
            return;
        }
        view.animate().alpha(1.0f).setDuration(320L).setInterpolator(Interpolators.ALPHA_IN).setStartDelay(50L).withEndAction(null);
        if (keyguardMonitor.isKeyguardFadingAway()) {
            view.animate().setDuration(keyguardMonitor.getKeyguardFadingAwayDuration()).setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN).setStartDelay(keyguardMonitor.getKeyguardFadingAwayDelay()).start();
        }
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void setCustomOperatorNameView(View view) {
        this.mCustomOperatorName = view;
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void setCustomOperatorNameVisibility(int i, int i2, boolean z) {
        if ((i & 8388608) != 0) {
            if ((i2 & 8388608) != 0) {
                View view = this.mCustomOperatorName;
                if (view != null) {
                    animateHiddenState(view, animateHiddenState(), z);
                    return;
                }
                return;
            }
            View view2 = this.mCustomOperatorName;
            if (view2 != null) {
                animateShow(view2, z, this.mKeyguardMonitor);
            }
        }
    }

    private void animateHiddenState(final View view, final int i, boolean z) {
        view.animate().cancel();
        if (!z) {
            view.setAlpha(0.0f);
            view.setVisibility(i);
        } else {
            view.animate().alpha(0.0f).setDuration(160L).setStartDelay(0L).setInterpolator(Interpolators.ALPHA_OUT).withEndAction(new Runnable() { // from class: com.coloros.systemui.statusbar.helper.-$$Lambda$CollapsedStatusBarFragmentHelperImpl$rcOB7BJ-ft_D_sfbiLaYSLQysiM
                @Override // java.lang.Runnable
                public final void run() {
                    view.setVisibility(i);
                }
            });
        }
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public int adjustDisableFlags(int i, boolean z) {
        KeyguardHelper keyguardHelper = (KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class);
        if (keyguardHelper == null) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "adjustDisableFlags--> state = " + i + ", helper = null, return");
            return i;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "adjustDisableFlags--> state = " + i + ", bouncerShowing = " + z + ", mKeyguardMonitor.isShowing() = " + this.mKeyguardMonitor.isShowing() + ", helper.isKeyguardOccluded() = " + keyguardHelper.isKeyguardOccluded());
        return (z || !this.mKeyguardMonitor.isShowing() || keyguardHelper.isKeyguardOccluded()) ? i : i | 8388608;
    }

    private static void resetInstance() {
        sInstance = null;
    }

    @Override // com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper
    public void onDestroy() {
        resetInstance();
    }
}
