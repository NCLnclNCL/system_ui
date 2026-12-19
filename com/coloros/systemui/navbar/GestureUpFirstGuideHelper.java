package com.coloros.systemui.navbar;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class GestureUpFirstGuideHelper {
    private static final String TAG = "FirstGuideHelper";
    private static volatile GestureUpFirstGuideHelper sHelper;
    private GestureUpFirstGuideDialog mDialog;

    private GestureUpFirstGuideHelper() {
    }

    public static GestureUpFirstGuideHelper getInstance() {
        if (sHelper == null) {
            synchronized (GestureUpFirstGuideHelper.class) {
                if (sHelper == null) {
                    sHelper = new GestureUpFirstGuideHelper();
                }
            }
        }
        return sHelper;
    }

    public synchronized void notifyRotationChanged(final int i, final Context context) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "notifyRotationChanged:");
        if (NavBarSettingsValueProxy.getUpGestureEnterLandScapeTipsNumber(context) == 0) {
            return;
        }
        ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureUpFirstGuideHelper$qQIMR0-rdZCSbv7fUzv-htMLB0A
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyRotationChanged$0$GestureUpFirstGuideHelper(i, context);
            }
        });
    }

    public /* synthetic */ void lambda$notifyRotationChanged$0$GestureUpFirstGuideHelper(int i, Context context) {
        if (i == 1 || i == 3) {
            if (this.mDialog == null) {
                this.mDialog = new GestureUpFirstGuideDialog(context, R.style.dialog_fullscreen);
            }
            this.mDialog.updateRotation(i);
            this.mDialog.show();
            return;
        }
        GestureUpFirstGuideDialog gestureUpFirstGuideDialog = this.mDialog;
        if (gestureUpFirstGuideDialog != null) {
            gestureUpFirstGuideDialog.dismiss();
            this.mDialog = null;
        }
    }
}
