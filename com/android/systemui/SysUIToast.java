package com.android.systemui;

import android.content.Context;
import android.widget.Toast;
import com.coloros.common.thread.ThreadManager;

/* JADX INFO: loaded from: classes2.dex */
public class SysUIToast {
    public static Toast makeText(Context context, int i, int i2) {
        return makeText(context, context.getString(i), i2);
    }

    public static Toast makeText(Context context, CharSequence charSequence, int i) {
        Toast toastMakeText = Toast.makeText(context, charSequence, i);
        toastMakeText.getWindowParams().privateFlags |= 16;
        return toastMakeText;
    }

    public static void showToastInMainThread(Context context, int i, int i2) {
        showToastInMainThread(context, context.getString(i), i2);
    }

    public static void showToastInMainThread(final Context context, final CharSequence charSequence, final int i) {
        ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.android.systemui.-$$Lambda$SysUIToast$l-xuBA48ZkF1d_qv5UTE1ace47M
            @Override // java.lang.Runnable
            public final void run() {
                SysUIToast.makeText(context, charSequence, i).show();
            }
        });
    }
}
