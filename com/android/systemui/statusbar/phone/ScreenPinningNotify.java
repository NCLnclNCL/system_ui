package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.os.SystemClock;
import android.util.Slog;
import android.widget.Toast;
import com.android.systemui.R;
import com.android.systemui.SysUIToast;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenPinningNotify {
    private static final long SHOW_TOAST_MINIMUM_INTERVAL = 1000;
    private static final String TAG = "ScreenPinningNotify";
    private final Context mContext;
    private long mLastShowToastTime;
    private Toast mLastToast;

    public ScreenPinningNotify(Context context) {
        this.mContext = context;
    }

    public void showPinningStartToast() {
        makeAllUserToastAndShow(R.string.screen_pinning_start);
    }

    public void showPinningExitToast() {
        makeAllUserToastAndShow(R.string.screen_pinning_exit);
    }

    public void showEscapeToast(boolean z) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.mLastShowToastTime < 1000) {
            Slog.i(TAG, "Ignore toast since it is requested in very short interval.");
            return;
        }
        Toast toast = this.mLastToast;
        if (toast != null) {
            toast.cancel();
        }
        this.mLastToast = makeAllUserToastAndShow(z ? R.string.screen_pinning_toast : R.string.screen_pinning_toast_recents_invisible);
        this.mLastShowToastTime = jElapsedRealtime;
    }

    private Toast makeAllUserToastAndShow(int i) {
        Toast toastMakeText = SysUIToast.makeText(this.mContext, i, 1);
        toastMakeText.show();
        return toastMakeText;
    }
}
